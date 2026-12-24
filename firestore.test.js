const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_wizard_1";
const BOB_UID = "bob_wizard_2";
const CHARLIE_UID = "charlie_wizard_3";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, overrides = {}) {
  const past = new Date(Date.now() - 5000);
  return {
    userId: uid,
    wizardName: "Ember Mage",
    school: "FIRE",
    deckCardIds: [
      "fire_cat", "fire_cat", "fire_blade", "fire_blade",
      "meteor_strike", "tower_shield", "fairy_heal", "elemental_trap"
    ],
    wins: 0,
    losses: 0,
    soloCleared: 0,
    xp: 0,
    createdAt: past,
    updatedAt: past,
    ...overrides,
  };
}

function validRoom(roomCode, hostUid, overrides = {}) {
  const past = new Date(Date.now() - 5000);
  return {
    roomCode,
    status: "waiting",
    hostUid,
    hostName: "Ember Mage",
    hostSchool: "FIRE",
    hostHp: 460,
    hostMaxHp: 460,
    hostPips: 1,
    hostPowerPips: 0,
    hostEffects: [],
    guestUid: "",
    guestName: "",
    guestSchool: "",
    guestHp: 0,
    guestMaxHp: 0,
    guestPips: 1,
    guestPowerPips: 0,
    guestEffects: [],
    memberUids: [hostUid],
    turnUid: hostUid,
    round: 1,
    winnerUid: "",
    lastActionText: "Waiting for a friend to join...",
    lastActionSchool: "FIRE",
    lastActionType: "SYSTEM",
    createdAt: past,
    updatedAt: past,
    ...overrides,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write users or duel_rooms", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID)));
  await assertFails(unauthDb.collection("duel_rooms").doc("ARC123").get());
  await assertFails(unauthDb.collection("duel_rooms").doc("ARC123").set(validRoom("ARC123", ALICE_UID)));
  await assertFails(unauthDb.collection("duel_rooms").get());
});

test("Wizard profile: owner CRUD succeeds, cross-user access and bad payloads fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Partial update preserves createdAt and userId
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      wizardName: "Archon Ember",
      school: "STORM",
      wins: 1,
      xp: 120,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject cross-user read/write
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ wins: 99, updatedAt: new Date(Date.now() - 1000) }));

  // Reject ghost field / @DocumentId 'id' key / immutable createdAt mutation / future timestamp
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({ isAdmin: true, updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({ createdAt: new Date(Date.now() - 500), updatedAt: new Date(Date.now() - 500) }));
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({ updatedAt: new Date(Date.now() + 60000) }));
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      ...validProfile(BOB_UID),
      id: BOB_UID,
    })
  );
  // Deck too small (< 8)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      deckCardIds: ["fire_cat", "fire_blade"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Duel rooms: create, join, turn play, list alignment, forfeit, and terminal lock", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();

  // Host creates room
  await assertSucceeds(aliceDb.collection("duel_rooms").doc("ARC74K").set(validRoom("ARC74K", ALICE_UID)));

  // Waiting room can be read by Bob to join, and listed by Alice via array-contains
  await assertSucceeds(bobDb.collection("duel_rooms").doc("ARC74K").get());
  await assertSucceeds(aliceDb.collection("duel_rooms").where("memberUids", "array-contains", ALICE_UID).get());
  await assertFails(aliceDb.collection("duel_rooms").get());

  // Bad room code fails
  await assertFails(aliceDb.collection("duel_rooms").doc("bad").set(validRoom("bad", ALICE_UID)));

  // Bob joins room
  await assertSucceeds(
    bobDb.collection("duel_rooms").doc("ARC74K").update({
      guestUid: BOB_UID,
      guestName: "Frost Knight",
      guestSchool: "ICE",
      guestHp: 560,
      guestMaxHp: 560,
      guestEffects: [],
      memberUids: [ALICE_UID, BOB_UID],
      status: "active",
      turnUid: ALICE_UID,
      round: 1,
      lastActionText: "Frost Knight joined the duel circle!",
      lastActionSchool: "ICE",
      lastActionType: "SYSTEM",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Charlie (non-member) cannot read or alter active room
  await assertFails(charlieDb.collection("duel_rooms").doc("ARC74K").get());
  await assertFails(
    charlieDb.collection("duel_rooms").doc("ARC74K").update({
      hostHp: 0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot act on Alice's turn
  await assertFails(
    bobDb.collection("duel_rooms").doc("ARC74K").update({
      hostHp: 300,
      turnUid: ALICE_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Alice plays her turn and hands turn to Bob
  await assertSucceeds(
    aliceDb.collection("duel_rooms").doc("ARC74K").update({
      hostHp: 460,
      hostPips: 0,
      hostPowerPips: 0,
      hostEffects: [],
      guestHp: 470,
      guestPips: 1,
      guestPowerPips: 0,
      guestEffects: ["DOT:FIRE:40:2"],
      turnUid: BOB_UID,
      round: 1,
      status: "active",
      winnerUid: "",
      lastActionText: "Ember Mage casts Fire Cat for 90 DMG!",
      lastActionSchool: "FIRE",
      lastActionType: "DAMAGE",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob finishes game (forfeit or lethal)
  await assertSucceeds(
    bobDb.collection("duel_rooms").doc("ARC74K").update({
      status: "finished",
      winnerUid: ALICE_UID,
      lastActionText: "Frost Knight left the duel.",
      lastActionSchool: "ICE",
      lastActionType: "SYSTEM",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Terminal state lock: no further updates allowed after finished
  await assertFails(
    aliceDb.collection("duel_rooms").doc("ARC74K").update({
      hostHp: 100,
      status: "active",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
