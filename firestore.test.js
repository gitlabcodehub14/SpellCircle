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
    school: "PYROMANCY",
    deckCardIds: [
      "fire_cat", "fire_cat", "fire_blade", "fire_blade",
      "meteor_strike", "tower_shield", "fairy_heal", "elemental_trap"
    ],
    wins: 0,
    losses: 0,
    soloCleared: 0,
    xp: 0,
    shards: 80,
    cardUpgrades: [],
    dailyDate: "2026-12-26",
    dailyCounters: [],
    claimedDailyIds: [],
    careerCounters: [],
    claimedAchievementIds: [],
    ownedGearIds: [],
    equippedHatId: "",
    equippedRobeId: "",
    equippedBootsId: "",
    equippedWeaponId: "",
    equippedTomeId: "",
    towerRecords: [],
    petGuildUnlocked: false,
    petShards: 0,
    ownedPetIds: [],
    equippedPetId: "",
    petMinigamesWon: 0,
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
    hostSchool: "PYROMANCY",
    hostHp: 460,
    hostMaxHp: 460,
    hostPips: 2,
    hostPowerPips: 1,
    hostEffects: [],
    guestUid: "",
    guestName: "",
    guestSchool: "",
    guestHp: 0,
    guestMaxHp: 0,
    guestPips: 2,
    guestPowerPips: 1,
    guestEffects: [],
    memberUids: [hostUid],
    turnUid: hostUid,
    round: 1,
    winnerUid: "",
    lastActionText: "Waiting for a friend to join...",
    lastActionSchool: "PYROMANCY",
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

test("Wizard profile: owner CRUD succeeds, progression & legacy schools work, bad payloads fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Legacy profile without new optional fields still passes
  const past = new Date(Date.now() - 5000);
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      wizardName: "Legacy Mage",
      school: "FIRE",
      deckCardIds: [
        "fire_cat", "fire_cat", "fire_blade", "fire_blade",
        "meteor_strike", "tower_shield", "fairy_heal", "elemental_trap"
      ],
      wins: 2,
      losses: 1,
      soloCleared: 1,
      xp: 200,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Partial update with new arcane school, shards, upgrades, quests, achievements
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      wizardName: "Archon Volt",
      school: "ELECTROMANCY",
      wins: 1,
      xp: 120,
      shards: 140,
      cardUpgrades: ["meteor_strike:1:PIERCE"],
      dailyDate: "2026-12-26",
      dailyCounters: ["reactions:1", "aoe:1"],
      claimedDailyIds: ["daily_reaction_1"],
      careerCounters: ["reactions:1", "upgrades:1"],
      claimedAchievementIds: ["ach_first_win"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Verify CHRONOMANCY, CRYOMANCY, MYTHOMANCY, NECROMANCY, and ARCANE are accepted
  for (const s of ["CHRONOMANCY", "MYTHOMANCY", "NECROMANCY", "ARCANE"]) {
    await assertSucceeds(
      aliceDb.collection("users").doc(ALICE_UID).update({
        school: s,
        updatedAt: new Date(Date.now() - 800),
      })
    );
  }

  // Reject cross-user read/write
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ wins: 99, updatedAt: new Date(Date.now() - 1000) }));

  // Reject ghost field / immutable createdAt mutation / future timestamp
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({ isAdmin: true, updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({ createdAt: new Date(Date.now() - 500), updatedAt: new Date(Date.now() - 500) }));
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({ updatedAt: new Date(Date.now() + 60000) }));

  // Reject invalid shards bounds (< 0 and > 1000000)
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({ shards: -1, updatedAt: new Date(Date.now() - 500) }));
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({ shards: 1000001, updatedAt: new Date(Date.now() - 500) }));

  // Reject oversized cardUpgrades list (> 64)
  const tooManyUpgrades = Array.from({ length: 65 }, (_, i) => `card_${i}:1:NONE`);
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      cardUpgrades: tooManyUpgrades,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Allow buying/equipping gear, weapons, mage books, and recording tower floors
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      ownedGearIds: ["hat_traveler_hood", "staff_pyro_cinder", "tome_adept_codex"],
      equippedHatId: "hat_traveler_hood",
      equippedWeaponId: "staff_pyro_cinder",
      equippedTomeId: "tome_adept_codex",
      towerRecords: ["dungeon_embervault:3", "tower_astral_spire:6"],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject oversized ownedGearIds (> 80) and towerRecords (> 16)
  const tooManyGear = Array.from({ length: 81 }, (_, i) => `gear_${i}`);
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      ownedGearIds: tooManyGear,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  const tooManyTowers = Array.from({ length: 17 }, (_, i) => `run_${i}:1`);
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      towerRecords: tooManyTowers,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Allow unlocking Pet Guild, earning Pet Shards, and buying/equipping a Pet
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      petGuildUnlocked: true,
      petShards: 120,
      ownedPetIds: ["pet_goggled_octo", "pet_phoenix_chick"],
      equippedPetId: "pet_phoenix_chick",
      petMinigamesWon: 3,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject negative petShards and oversized ownedPetIds (> 32)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      petShards: -5,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  const tooManyPets = Array.from({ length: 33 }, (_, i) => `pet_${i}`);
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      ownedPetIds: tooManyPets,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject @DocumentId 'id' key
  await assertFails(
    bobDb.collection("users").doc("extra_bob").set({
      ...validProfile("extra_bob"),
      id: "extra_bob",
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

test("Duel rooms: create, join, turn play with reactions, list alignment, forfeit, and terminal lock", async () => {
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

  // Bob joins room as CRYOMANCY
  await assertSucceeds(
    bobDb.collection("duel_rooms").doc("ARC74K").update({
      guestUid: BOB_UID,
      guestName: "Frost Knight",
      guestSchool: "CRYOMANCY",
      guestHp: 560,
      guestMaxHp: 560,
      guestEffects: [],
      memberUids: [ALICE_UID, BOB_UID],
      status: "active",
      turnUid: ALICE_UID,
      round: 1,
      lastActionText: "Frost Knight joined the duel circle!",
      lastActionSchool: "CRYOMANCY",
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

  // Alice plays her turn with PRIME token and REACTION actionType
  await assertSucceeds(
    aliceDb.collection("duel_rooms").doc("ARC74K").update({
      hostHp: 460,
      hostPips: 1,
      hostPowerPips: 0,
      hostEffects: [],
      guestHp: 420,
      guestPips: 2,
      guestPowerPips: 1,
      guestEffects: ["PRIME:PYROMANCY:2:0", "DOT:PYROMANCY:40:2"],
      turnUid: BOB_UID,
      round: 1,
      status: "active",
      winnerUid: "",
      lastActionText: "MELT! Ember Mage deals 140 DMG!",
      lastActionSchool: "PYROMANCY",
      lastActionType: "REACTION",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob finishes game (forfeit or lethal)
  await assertSucceeds(
    bobDb.collection("duel_rooms").doc("ARC74K").update({
      status: "finished",
      winnerUid: ALICE_UID,
      lastActionText: "Frost Knight left the duel.",
      lastActionSchool: "CRYOMANCY",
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

test("Hub presence: owner writes own coords, signed-in players can list, bad payloads fail", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 2000);

  const validAlice = {
    userId: ALICE_UID,
    wizardName: "Ember Mage",
    school: "PYROMANCY",
    x: 800,
    y: 620,
    facingX: 0.0,
    facingY: 1.0,
    updatedAt: past,
  };

  // Unauthenticated access denied
  await assertFails(unauthDb.collection("hub_presence").get());
  await assertFails(unauthDb.collection("hub_presence").doc(ALICE_UID).set(validAlice));

  // Owner can write & update own presence
  await assertSucceeds(aliceDb.collection("hub_presence").doc(ALICE_UID).set(validAlice));
  await assertSucceeds(
    aliceDb.collection("hub_presence").doc(ALICE_UID).update({
      x: 1240,
      y: 360,
      facingX: 0.8,
      facingY: -0.6,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Another signed-in player can read/list hub presence, but cannot modify Alice's doc
  await assertSucceeds(bobDb.collection("hub_presence").get());
  await assertFails(
    bobDb.collection("hub_presence").doc(ALICE_UID).update({
      x: 100,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Out-of-bounds coordinates & ghost fields rejected
  await assertFails(
    aliceDb.collection("hub_presence").doc(ALICE_UID).update({
      x: 9999,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("hub_presence").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Owner can clean up presence on exit
  await assertSucceeds(aliceDb.collection("hub_presence").doc(ALICE_UID).delete());
});

test("Weekly ranked tournament fields: owner updates succeed, cross-user and out-of-bounds fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  const aliceProfile = validProfile(ALICE_UID, {
    tournamentWeekId: "2026-W53",
    tournamentRound: 0,
    tournamentEliminated: false,
    tournamentRating: 100,
    tournamentCrowns: 0,
    ownedCardBackIds: ["classic_obsidian"],
    equippedCardBackId: "classic_obsidian",
    tournamentClaimedRewardIds: [],
  });
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(aliceProfile));

  // Owner can advance bracket, claim reward, unlock & equip exclusive card back
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      tournamentRound: 3,
      tournamentEliminated: false,
      tournamentRating: 280,
      tournamentCrowns: 1,
      ownedCardBackIds: ["classic_obsidian", "week_void_eclipse"],
      equippedCardBackId: "week_void_eclipse",
      tournamentClaimedRewardIds: ["qf_chest", "sf_chest", "champ_chest"],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Another player cannot modify Alice's tournament progress
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      tournamentRating: 9999,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Out-of-bounds rating rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      tournamentRating: 500000,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
