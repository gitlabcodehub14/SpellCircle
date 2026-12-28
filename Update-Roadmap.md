# SpellCircle — Complete Chronological Update Roadmap

A complete record of every addition, change, update, and removal made to **SpellCircle** (`com.aistudio.spellcircle.qvrkzm`) from its initial foundation to its current state.

---

## Phase 1 — Core Foundation, 7-School Combat & Cloud Persistence

### Added
- **7-School Dual-Triad Magic System (`School.kt`)**:
  - **Elemental Triad**: *Pyromancy* (Fire) → *Cryomancy* (Ice) → *Electromancy* (Storm) → *Pyromancy*.
  - **Spiritual Triad**: *Chronomancy* (Life) → *Necromancy* (Death) → *Mythomancy* (Myth) → *Chronomancy*.
  - **Neutral Hub**: *Arcane* (Balance) — neutral against all seven schools.
  - **Combat Triangle & Matchup Multipliers**: `+25%` Boost, `-15%` Weak, `-15%` Same-School Resist, and `1.0x` Neutral.
- **56-Card Core Spell Catalog (`SpellCard.kt`, `SpellEngine.kt`)**:
  - 8 balanced cards per school across 10 categories (`ATTACK`, `ATTACK_DOT`, `HEAL`, `HEAL_OVER_TIME`, `BLADE`, `TRAP`, `SHIELD`, `TEMPORAL_SURGE`, `PIERCE_ATTACK`, `DRAIN`), including single-target finishers and 3-pip/4-pip AOE spells.
  - Turn-based pip & Power Pip economy (`MAX_PIPS = 7`, school-specific power pip chance, Fizzles, Critical strikes).
  - **11 Elemental & Spiritual Combat Reactions (`HangingEffect.kt`, `SpellEngine.kt`)**: *Melt*, *Shatter*, *Superconduct*, *Overload*, *Purify*, *Soul Rend*, *Shattered Will*, *Blight*, *Stun Quake*, *Time Echo*, and *Equilibrium* triggered from school Primes (`BURNING`, `CHILLED`, `CHARGED`, `ECHOED`, `MARKED`, `CURSED`, `SEALED`).
- **PvE Modes & Progression**:
  - **8-Stage Solo Campaign (`CampaignCatalog`)**: *Hearthspire Gate* (Ignis) → *Glacier Watchtower* (Glacia & Rime) → *Tempest Belfry* (Vespera & Coil Wisp) → *Hourglass Sanctum* (Spore Guardian & Echo) → *Colossus Foundry* (Talos & Golem) → *Obsidian Crypt* (Hollow Queen & Thrall) → *Sands of Equilibrium* (Zahira, Kestrel & Vesper) → *The Convergence Spire* (Archon Solis, Boreas & Astrid), with 8 distinct `BossArchetype` AI behaviors.
  - **Towers & Dungeons (`DungeonTowerModels.kt`)**: 4 multi-floor scaling runs (*Embervault Dungeon* 5F, *Crypt of Echoes* 6F, *Sands of Eternity Tower* 8F, *The Astral Spire* 12F) with milestone gear drops (`boots_astral_steppers`, `tome_chrono_hourglass`, `tome_arcane_equinox`, `robe_obsidian_archon`, `staff_spire_sovereign`).
  - **Arcane Shop & Armory (`GearModels.kt`, `ShopArmoryScreen.kt`)**: 5 gear slots (`Hat`, `Robe`, `Boots`, `Weapon` [Staff/Wand], `Mage Book`/Tome) across 5 tiers (`Apprentice` → `Mythic`) plus 12 item-granted spells (`ItemSpellCatalog`).
  - **Card Upgrades & Perks (`CardUpgrades.kt`)**: Rank 1–3 (`★`–`★★★`) power/accuracy upgrades and 5 forgeable perks (*Keen Edge*, *Rune Pierce*, *Soul Siphon*, *Pip Echo*, *True Aim*) purchased with Astral Shards.
  - **School Mastery (`SchoolMastery.kt`)**: Ranks 1–5 (`Novice` → `Archmaster`) per school granting passive HP, damage, accuracy, crit, power pip, pierce, drain, DoT duration, and `+1 Starting Pip` bonuses.
  - **Daily Quests & Career Achievements (`QuestsAndAchievements.kt`, `QuestsScreen.kt`)**: Rotating daily quests seeded by UTC date and 8 permanent career achievements.
- **Multiplayer & Backend (`auth/`, `SpellCircleRepository.kt`, `FriendsLobbyScreen.kt`)**:
  - Firebase Authentication (`Email/Password` & account creation/reset) and cloud-synced `users/{userId}` wizard profiles.
  - Real-time 1v1 PvP Duel Rooms (`duel_rooms/{roomCode}`) with 6-character join codes and Firestore transaction-backed turn resolution.
  - Adaptive Material 3 navigation (`NavigationBar` on phones, `NavigationRail` on wide screens) across *Citadel*, *Campaign*, *Quests*, *Duels*, and *Deck*.

---

## Phase 2 — Deck Builder Advanced Filters & Sorting

### Added
- **Collapsible Advanced Filter & Sort Panel (`DeckBuilderScreen.kt`)**:
  - Toggleable `Filters` chip with live active-filter badge count and `Reset` control.
  - **Pip Cost Filter**: `All`, `0`, `1`, `2`, `3`, `4`, `5+`.
  - **Minimum Accuracy Filter**: `All`, `80%+`, `90%+`, `100%`.
  - **Category Filter**: Attack, DoT, Heal/HoT, Blade, Trap, Shield, Surge, Pierce, Drain.
  - **Meta Ownership/Progress Filter**: `All`, `In Deck`, `Upgraded`, `Mastery R2+`.
  - **Sorting Modes**: `Default`, `Pip ↑`, `Power ↓`, `Acc ↓`, `Name`, layered alongside existing School chips and `AOE Only` toggle.

---

## Phase 3 — Pet Guild, Minigames & Companion Pet System

### Added
- **Pet Guild Unlock Gate & Progression (`PetModels.kt`, `PetGuildScreen.kt`)**:
  - 3-trial unlock gate (`PetGuildRules`): (1) Win at least 1 duel, (2) Clear Stage I or reach Level 2, (3) Upgrade a card, buy gear, or trigger 2 combat reactions.
  - Grants `50` starter **Pet Shards** upon unlocking the guild.
- **2 Skill-Based Pet Shard Minigames (`PetGuildScreen.kt`)**:
  - **Rune Memory Match**: 4-pair elemental glyph board awarding `20–40` Pet Shards based on move efficiency.
  - **Arcane Pip Timing**: 3-round moving timing bar awarding `18–42` Pet Shards (`Perfect +14`, `Good +10`, `Glancing +6`).
- **6 Initial Adoptable Companion Pets & Pet Spells (`PetCatalog`, `PetSpellCatalog`)**:
  - *Goggled Octo-Pet* (`Electromancy` — *Octo Volt Bubble* / *Bubble Arc Pulse*).
  - *Stitched Winged Doll* (`Mythomancy` — *Stitchbreak Hex* / *Button-Stitch Pierce*).
  - *Cheshire Web-Cat* (`Necromancy` — *Cheshire Siphon* / *Grin Feast*).
  - *Sporeling Sprite* (`Chronomancy` — *Spore Mending* / *Lantern Dew Bloom*).
  - *All-Seeing Watcher* (`Arcane` — *All-Seeing Gaze* / *Oracle Equilibrium*).
  - *Rising Phoenix* (`Pyromancy` — *Rising Phoenix* / *Solar Rebirth*).
- **Pet Combat Stats & Active Pip-Channeling**:
  - Passive `PetMagicStats` (`+HP`, `+DMG%`, `+WARD%`, `+ACC%`, `+CRIT%`, `+P.PIP%`) applied in combat alongside Gear and Mastery bonuses.
  - Pet-granted cards injected into battle hands plus active `PetAbility` casts that consume the player's pips with per-round cooldowns (`SpellEngine.canAffordPetAbility`).

---

## Phase 4 — Custom Animated GIF Sprites, Artwork & Detail Inspectors

### Added
- **Custom Sprite & Artwork Pipeline (`app/src/main/assets/sprites/`, `res/drawable/`, `CustomArtRegistry`)**:
  - Added cropped animated GIF sprites (`anim_pet_octo.gif`, `anim_pet_winged_doll.gif`, `anim_pet_cheshire_cat.gif`, `anim_enemy_spore_guardian.gif`, `anim_boss_hollow_queen.gif`, `anim_spell_all_seeing_eye.gif`, `anim_spell_phoenix.gif`, and `showcase_sheet.gif`).
  - Paired still fallback drawables (`img_pet_octo.jpg`, `img_pet_winged_doll.jpg`, `img_pet_cheshire_cat.jpg`, `img_enemy_spore_guardian.jpg`, `img_boss_hollow_queen.jpg`, `img_boss_ember.jpg`, `img_boss_tempest.jpg`, `img_spell_all_seeing_eye.jpg`, `img_spell_phoenix.jpg`, `img_custom_assets_sheet.jpg`).
  - Built `AnimatedSpriteView.kt` using `ImageDecoder` + `AnimatedImageDrawable` (API 28+) with static drawable fallback on older APIs.
- **Full Detail & Inspector Dialogs (`DetailDialogs.kt`)**:
  - `SpellDetailDialog`: Inspects card power/accuracy/pip cost, upgrade rank & forged perk, school mastery perks, reaction combos, and animated summon previews.
  - `EnemyDetailDialog`: Inspects combatant HP, pips, school matchups (`+25%` / `-15%`), active wards/effects, and AI deck cards (accessible in battle and Campaign/Tower previews).
  - `StatusEffectsDetailDialog`: Explains every hanging Blade, Trap, Shield, DoT, HoT, and Prime on the duel circle.
  - `PetDetailDialog`: Shows full pet lore, all passive `PetMagicStats`, active pip ability, and bonus spell card.
  - `CustomAssetsShowcaseDialog`: Reference gallery of all imported animated GIFs and blueprint sheet.
- **Accessibility & Touch Targets**:
  - Replaced `IconButton` `.size(< 48.dp)` overrides and added `Modifier.minimumInteractiveComponentSize()` where needed so all interactive buttons meet `48.dp` accessibility guidelines.

---

## Phase 5 — Duel Circle HUD Declutter & Same-Turn Pet Bonus Action

### Changed / Updated
- **Duel Arena Visual Hierarchy & Layout (`DuelArenaScreen.kt`)**:
  - Opened up the central duel arena canvas (`img_arena_bg`) so bosses, minions, player, and companion pet sprites stand out cleanly without UI overlap.
  - Added a collapsible spell hand (`toggle_hand_button`) so players can hide/show their hand to inspect the arena freely.
  - Replaced stacked persistent banners with compact top/bottom HUD strips and a modal **Combat Log** viewer.
  - Fixed narrow-screen and long-title overlapping/clipping on player/enemy info chips and action bars.
- **Pet Cast Changed to Same-Turn Bonus Action (`MainViewModel.kt`, `DuelArenaScreen.kt`)**:
  - Updated `invokePetAbility` (`executePvEPetBonusAction` & `executeOnlinePetBonusAction`, tracked via `petUsedThisTurn`) so triggering a pet's pip-consuming ability resolves immediately **without ending the player's turn** — allowing wizards to spend pips on a Pet Assist and still cast a deck spell in the same turn (once per turn, subject to pet cooldown).

---

## Phase 6 — 2.5D Joystick Exploration Hub, Minimap & Multiplayer Presence

### Added
- **2.5D Joystick-Controlled Exploration Hub (`ExplorationHubScreen.kt`, `VirtualJoystick.kt`)**:
  - Interactive Citadel Plaza (`1600 × 1220` world coordinates) featuring a smooth floating `VirtualJoystick`, depth-sorted 2.5D architectural portals/buildings, trailing equipped companion pet physics (`petX`/`petY`), walking bob animations, and directional facing.
  - **Direct World Portal Connections (`HubDestination`)**:
    - *Campaign Gate* (`CAMPAIGN`)
    - *Towers & Dungeons* (`TOWERS`)
    - *Arcane Shop* (`SHOP`)
    - *Pet Guild* (`PET_GUILD`)
    - *Friends Duel Circle* (`FRIENDS`)
    - *Deck Forge* (`DECK_FORGE`)
  - Proximity triggers automatically surface contextual `"Enter ..."` portal prompts when walking near any landmark.
- **Interactive Minimap UI Overlay (`HubMinimapOverlay.kt`)**:
  - Live top-right corner **Minimap Radar** with animated sweep, landmark glyphs, monster beacons, player heading cone, and nearby wizard dots.
  - Tapping the corner radar opens **`ExpandedMinimapOverlay`** with category filter chips (`All`, `Landmarks`, `Monsters`, `Players`) and walk-to compass distance/direction cards.
- **Real-Time Hub Multiplayer Presence (`HubPresence.kt`, `SpellCircleRepository.kt`, `firestore.rules`)**:
  - Added `/hub_presence/{userId}` Firestore collection synced with throttled position updates and filtered by recent heartbeat (`STALE_THRESHOLD_MS = 90_000L`) so nearby online players appear in both the 2.5D plaza and the minimap.

---

## Phase 7 — Roaming Monster Battle Trigger Zones

### Added
- **Roaming Monsters & Real-Time Battle Initiation (`ExplorationHubScreen.kt`)**:
  - Added patrolling world monsters (`ROAMING_MONSTERS`) orbiting plaza zones:
    - *Spore Guardian* (`Stage IV • Life Patrol` → `stage_4_chrono`)
    - *Hollow Queen* (`Stage VI • Death Shade` → `stage_6_necro`)
  - **Trigger Zone Visuals & Feedback**:
    - 2.5D pulsing crimson aggro rings around monsters, proximity tether beam when closing in, screen-edge red warning vignette, haptic pulse alert, and a `0.85s` lock-on countdown banner that launches directly into a real-time wizard card duel.
    - Added a `2.8s` spawn/return grace shield (`INITIAL_GRACE_SECONDS`) after entering or returning from battle so players aren't instantly re-triggered.

---

## Phase 8 — Dynamic Day/Night Cycle & Weather Effects

### Added
- **Continuous Day/Night & Weather Engine (`HubAtmosphere.kt`, `ExplorationHubScreen.kt`)**:
  - **96-Second Full Day/Night Cycle**: Smooth interpolation across **Dawn**, **Day**, **Dusk**, and **Night** sky gradients, orbital sun & crescent moon trajectories, twinkling starfield (`starAlpha`), ambient color tinting, and automatic night/dusk boost (`nightGlowBoost`) on plaza lanterns, runes, and portal glows.
  - **28-Second Rotating Dynamic Weather (`HubWeather`)**:
    - **Clear**: Crisp skies and warm ambient glow.
    - **Rain**: Slanted multi-layer rain streaks, ground splash ripples, and occasional distant atmospheric lightning flashes.
    - **Magical Fog**: Drifting layered mist bands and arcane haze.
    - **Starfall**: Diagonal shooting-star meteors with glowing trails across the sky.

---

## Phase 9 — Pet Breeding & Hatching Sanctuary

### Added
- **Pet Breeding / Hatching Screen (`PetBreedingScreen.kt`, `PetGuildScreen.kt`, `PetModels.kt`)**:
  - Replaced placeholder hatchery teaser with a full interactive **Breeding & Hatching Altar** (`PetBreedingContent`, accessible directly from Pet Guild's `Hatch` tab).
  - **2-Parent Pedestal Selection**: Pick any 2 owned pets into Parent A and Parent B pedestals (`BREED_COST_SHARDS = 40` Pet Shards).
  - **Animated Arcane Egg Incubation & Reveal**: Floating energy streams between parents, pulsing crack-animated incubation egg, haptic hatch burst, and reveal modal with **Instant Equip** action.
  - **6 New Hatch-Only Mystical & Celestial Companions (`PetCatalog.mysticalPets`)**:
    - *Tempest Phoenix* (Electromancy Mystical Hybrid — *Tempest Ember* / *Thunder-Ash Nova*)
    - *Astral Cheshire* (Necromancy Mystical Hybrid — *Void Prophecy* / *Star-Grin Rift*)
    - *Gossamer Dryad* (Chronomancy Mystical Hybrid — *Sylvan Stitch* / *Dew-Silk Blessing*)
    - *Eclipse Oracle* (Pyromancy Mystical Hybrid — *Umbral Corona* / *Umbral Corona* drain)
    - *Glacier Kraken* (Cryomancy Mystical Hybrid — *Abyssal Frost Wall* / *Rime Tide Shield*)
    - *Celestial Archon* (Arcane Celestial — *Starlight Apotheosis*)
  - **Smart Fusion Rules (`PetBreedingRules`)**: 6 exact discovery recipes (*Fire+Storm*, *Death+Arcane*, *Life+Myth*, *Fire+Death*, *Storm+Life*, *Fire+Arcane* or 2 Mysticals), school-affinity discovery fallback, and `+20` Pet Shard duplicate refund once all 12 pets are owned.

---

## Phase 10 — Hidden Passcode-Gated Developer Console & UI Cleanup

### Removed / Hidden from Player-Facing UI
- **Citadel Home (`CitadelHomeScreen.kt`)**: Removed the visible *"Sprites"* / *"Custom Models"* quick-action card (`card_custom_models`) and direct `CustomAssetsShowcaseDialog` launcher.
- **Pet Guild (`PetGuildScreen.kt`)**: Removed the visible `Art` tab (`PetGuildTab.CUSTOM_ART`) and the *"Preview Custom Models & Sprites"* / asset-preview buttons from player tabs (`Explore` / `Pets` / `Hatch` / `Games` only).
- **Exploration Hub (`ExplorationHubScreen.kt`, `HubAtmosphere.kt`)**: Removed all visible developer/testing overlays from the player HUD—specifically the `Aggro On` / `Safe` toggle pill (`hub_aggro_toggle`), the clickable atmosphere control pill (`hub_atmosphere_pill`), and the player-accessible `HubAtmosphereDialog`.

### Added & Consolidated
- **Hidden Passcode-Gated Developer Console (`DevMenu.kt`, `MainActivity.kt`)**:
  - **Secret Unlock Gesture**: Rapidly tapping the Wizard's `SchoolEmblemCircle` on Citadel Home or the `"Citadel Plaza"` pill in Exploration Hub **7 times** opens a 6-digit PIN keypad (`DevPasscodeDialog`).
  - **Consolidated 3-Tab Console (`DevMenuOverlay`)**:
    - **World Tab**: Monster trigger zone aggro toggle, Auto Day/Night toggle + manual `Dawn`/`Day`/`Dusk`/`Night` locks, Auto Weather toggle + manual `Clear`/`Rain`/`Fog`/`Starfall` locks, `Open Hub`, and `Reset Pos`.
    - **Profile Tab**: `+500 Astral Shards`, `+500 Pet Shards`, `+1000 Wizard XP`, `Unlock Pet Guild`, `Unlock All Pets (12)`, `Unlock All Gear (30)`, `Next Stage`, and `All Stages`.
    - **Assets Tab**: Houses the hidden `CustomAssetsShowcaseDialog` (*Model & Sprite Reference* viewer).
  - Includes a `Lock Dev Mode` action to re-lock the session immediately.

### Changed / Updated
- **Passcode Security & Passcode Change (`DevMenu.kt`)**:
  - Stored the developer passcode strictly as a SHA-256 hash (`DEV_PASSCODE_SHA256`) rather than plaintext in Kotlin source.
  - **Updated the 6-digit passcode from `314159` to `081795`** (`SHA-256: 21048a554e0a36c60f2f0b5ee9f393682ea10756af8fd9165e53671b9eedb31b`).

---

## Phase 11 — Weekly Ranked Tournament Mode & Collectible Card Backs

### Added
- **Weekly Ranked Tournament Mode (`TournamentModels.kt`, `TournamentScreen.kt`)**:
  - **4 Rotating Weekly Cups (ISO UTC Week Seeded)**: *Astral Equinox Cup*, *Ember Eclipse Open*, *Tempest Crown Invitational*, and *Hollow Veil Championship*, each with weekly modifiers and reset countdowns.
  - **3-Round 8-Wizard Elimination Bracket**: *Quarterfinal (QF)* → *Semifinal (SF)* → *Grand Final (FINAL)* against rotated seeded rivals (*Lyra Vance*, *Kael Ember*, *Vespera*, *Spore Sage*, *Talos*, *Hollow Queen*, *Zahira*). Supports retry/re-enter after elimination and auto-resets weekly bracket state on new week transitions.
  - **5 Ranked Ladder Tiers (`TournamentTier`)**: *Bronze Initiate* (`0+`), *Silver Duelist* (`250+`), *Gold Archmage* (`500+`), *Diamond Sovereign* (`800+`), and *Mythic Grandmaster* (`1100+`) with per-tier bonus Astral Shards per win, ELO-style rating gains/losses, and **Tournament Crowns** for Grand Final champions.
  - **Claimable Weekly Milestone Chests**: *Quarterfinal Chest* (`1` win), *Semifinal Cache* (`2` wins), and *Champion Crown Chest* (`3` wins) granting Astral Shards, Pet Shards, XP, Rating bonuses, and exclusive Card Backs.
- **Exclusive Procedural Collectible Card Backs (`CardBackArt.kt`, `TournamentModels.kt`)**:
  - 6 collectible motifs rendered via custom Compose `Canvas` artwork (`CardBackTile`):
    1. *Citadel Crest* (Classic — unlocked by default)
    2. *Aurora Spire* (Rare — Weekly Quarterfinal clear)
    3. *Solar Phoenix* (Epic — Weekly Semifinal clear)
    4. *Void Eclipse* (Mythic — Weekly Grand Final champion)
    5. *Prism Archon* (Mythic — `500+` Tournament Rating)
    6. *Starlight Oracle* (Celestial — `3+` Crowns or `1000+` Rating)
- **Cross-App Tournament & Card Back Integrations**:
  - **Citadel Home (`CitadelHomeScreen.kt`)**: Added Weekly Ranked Tournament banner card displaying current Cup, Tier, Rating, Crowns, and claimable chest badge.
  - **Exploration Hub (`ExplorationHubScreen.kt`, `HubMinimapOverlay.kt`)**: Added the **`Tournament Arena`** landmark (`x=1080, y=855`, `"W"` gold minimap pin) connecting straight into the Weekly Bracket.
  - **Deck Forge (`DeckBuilderScreen.kt`)**: Added a `Backs` quick-switcher dialog to preview and equip unlocked Card Backs directly beside deck editing.
  - **Live Duel Circle (`DuelArenaScreen.kt`)**: Displays the wizard's equipped `CardBackTile` (`live_deck_card_back`) next to the draw pile / spell hand in active matches.
  - **Profile Schema (`DuelModels.kt`, `SpellCircleRepository.kt`, `MainViewModel.kt`)**: Added `tournamentWeekId`, `tournamentRound`, `tournamentEliminated`, `tournamentRating`, `tournamentCrowns`, `ownedCardBackIds`, `equippedCardBackId`, and `tournamentClaimedRewardIds` with cloud persistence and duel/chest transactions.

### Changed / Updated
- **Firestore Security Rules Optimization (`firestore.rules`, `firestore.test.js`)**:
  - Refactored `isValidWizardProfile()` and `isValidDuelRoom()` using compact `.get(field, default)` lookups, `isBoundedInt` / `isBoundedStr` helpers, and regex `isValidSchool(s)` validation to validate all new Pet, Breeding, Tournament, and Card Back fields cleanly while staying well under Firestore's 1,000-expression limit.
  - Added automated verification tests in `firestore.test.js` (`5/5` passing against local Firebase emulator) and deployed updated security rules to the live Firebase project.
