# Temple of the Axolotl — V34: Charon Underworld / Starry Seas Coming Back

**MASTER ROADMAP & RECONCILED DEVELOPMENT HANDOFF**  
**Snapshot:** December 5, 2026 (U.S. Eastern; late-session artifacts dated December 6 UTC)  
**Platform:** Minecraft 1.21.1 · NeoForge 21.1.x · Java 21 · GeckoLib 4.7.x (historical dependency baseline)  
**Predecessor:** V34 — Limbo, December 4, 2026  
**Latest delivered source:** `TOTA_V34_Starry_Seas_Full_SRC.zip` (full replacement, not an overlay).  
**Milestone:** V34 development continues; no public release or Gradle version change implied. Subtitle reflects the latest checkpoint names, not a new version number.

> **Authority and preservation:** This December 5 front section overrides conflicting historical design, baseline and status statements. The complete December 4 master roadmap, including all its original V33/V32/V31/V30 appendices and 123-quest catalog, is preserved byte-for-byte in Appendix A. New delivery manifests/checklists are retained separately below. This is a documentation update, not a new source patch. Never equate delivery, static checks, compilation, in-game acceptance and multiplayer certification.

## 0. Executive handoff

| Workstream | Latest evidence | Next action |
|---|---|---|
| Latest source | Full `src` replacement delivered after CU-21; 14,521 files, obsolete water mixins/shaders removed. | Replace old src entirely; clean Gradle compile and client startup. No result yet for this full replacement. |
| Earlier build | Repair 02 user-reported `:compileJava` succeeded with one `Mob.finalizeSpawn` deprecation warning. | CU-21 hotfix uses NeoForge EventHooks; verify warning-free compile, native spawn behavior. |
| Morning V34 ledger | 26 tests: 11 Pass / 5 Review / 10 Untested (recovered earlier checkpoint). | Keep separate from Underworld ledger; exact ID-by-ID morning results not recovered. |
| Underworld | Replaces timed Limbo recovery; persistent ferry, five regions, three trials, keys, soul fragments, Elysium. | End-to-end death, trial, payment, sanctuary, return, Temple redemption and multiplayer tests. |
| Initial Underworld playtest | 34/34 tested: 17 Pass / 17 Review / 0 Untested. | Preserve original passes; retest affected behavior after Repair 02. |
| Pig & Preacher | Bluebelle species restoration (η) and Moai orientation (θ) both user-confirmed Pass. | Smoke test after latest integration; no reset required for these fixes. |
| Repair 02 | CU-01–20 delivered; static checks passed; user compile completed with one warning. | 0 Pass / 0 Review / 20 Untested on new repair acceptance matrix; known partial requirements remain. |
| CU-21 + compiler hotfix | Native animated Starry Seas resource pack, optional accessibility toggle, warning API replacement, five legacy files deleted. | 9 hotfix tests untested; no claim of Vulkan or gameplay pass. |
| Progression | Latest full source inspected: 123 unique quest IDs, exactly 0–122. | Preserve saved flags and prior catalog order; no new quest acceptance inferred. |
| Other systems | Previous roadmap remains in Appendix A; earlier pending items not silently closed. | Reef.IO hand-break recovery, companion Academy, boss/Palace, health/relog, enchanted loot, multiplayer and all other outstanding tests remain individually tracked. |

**Status discipline:** 34-entry initial ledger, 20-entry repair matrix, 9-entry CU-21 hotfix matrix and 26-entry morning ledger overlap in purpose. Do not add these as unique features or combine passes into a global completion percentage. Underworld original 17 passes are historical confirmed behaviors, not a guarantee that Repair 02 preserves them. Known implementation gaps remain open even when their new acceptance rows are Untested.

## 1. December 5 development lineage and safe installation

- Morning V34 playtest followed the December 4 Limbo Refinement compile hotfix. Recovered earlier conversation records report Startup Hotfix 01 removed a stale empty `@EventBusSubscriber` on the retired molten-glass anvil handler, preserving the shapeless recipe. Hotfix 02 addressed a quest-toast crash (123 quests vs 121 icons; added Rivet/Gills and fallback), 52 malformed stonecutting recipes, two leaf loot conditions, optional Noodle tag, Enchanter textures and subtitles. User required every Reef.IO block to break by hand or any tool and drop its item after a loss incident; HF-03 reportedly reintegrated 25 files (9 Java, 16 loot tables). These are recovered prior delivery reports, not freshly verified individual acceptance results. Exact morning 26-row disposition was not recovered; do not assign arbitrary statuses to those IDs.
- The earlier Underworld master docket `TOTA_V34_The_Underworld_Master_Docket_2026-12-05.md` established a new canonical afterlife design. `TOTA_V34_Elysium_Preplaythrough_32_Complete_Repair_Candidate.zip` was subsequently reported delivered. Follow-up H/J/P addressed confinement, terrain repair and Hellfire surges. The actual 32-entry checklist is archived in Appendix B. Earlier master docket and initial candidate ZIP bytes are not available in this session; their full original contracts cannot be reconstructed verbatim.
- User supplied `Checkpoint  - Charon Underworld.zip`. Hotfix 01 addressed Bluebelle becoming a pig and the backward Moai. 8 Java files + two docs; both fixed behaviors later passed in-game.
- Initial 34-entry playtest completed. Interim tally 17 Pass / 12 Review / 5 Untested; subsequent W/X/Y moved to Review; A/γ also moved to Review after final tests. Final tally 17/17/0. CU-01–20 consolidated, user greenlit all.
- Repair 02 overlay delivered 40 modified/new source/resource files. Java syntax, modified JSON/PNG, mesh and ZIP checks reported passed. User then posted one compiler deprecation warning and no error in `UnderworldSpectres.java:41` (direct `Mob.finalizeSpawn`). This is user-reported compile evidence for Repair 02, not full integrated QA.
- CU-21 approved: retire custom Starry Seas water shader in favor of native animated water texture replacement with original-water accessibility toggle. Compiler warning fix bundled. User could not run `.cmd` cleanup, so supplied `Checkpoint - Starry Seas Coming Back.zip`; full replacement delivered with five legacy files deleted, all 13 hotfix source/resource files retained.

| Artifact | Current application rule |
|---|---|
| `TOTA_V34_Charon_Underworld_Hotfix_01.zip` | Historical after integration; do not reapply over newest source. |
| `TOTA_V34_Charon_Underworld_Repair_02.zip` | Historical 20-entry overlay; included in latest local checkpoint lineage. |
| `TOTA_V34_Starry_Seas_CU21_Hotfix.zip` | Historical overlay plus deletion script; superseded for this installation by full replacement. |
| `TOTA_V34_Starry_Seas_Full_SRC.zip` | Latest delivered baseline: back up existing src, DELETE old src, extract replacement to project root, clean build. Do not merge or replay older overlays. No script or world reset needed. |

Full replacement archive: 14,521 files; 194.57 MiB; SHA-256 `8825f71e77c0f953a648a666540438682e04dc37479545769871be51ccba1d10`. For this roadmap I inspected its entry list, checked absence of all five legacy files, checked the EventHooks call and native water sprite presence, and counted the current quest IDs. No new Gradle build or gameplay test was performed.

## 2. Underworld — authoritative death-recovery direction

### 2.1 Supersession and current source behavior

The December 4 timed grayscale Limbo, five-minute grave decay, randomized distance-separated checkpoint route and death-scaled zombie horde are **superseded as the current death-recovery path**. Keep their contracts/history in Appendix A, not as instructions to reintroduce the old behavior. The new Underworld is untimed. Internal dimension registry ID remains `temple_of_the_axolotl:limbo`; `LimboRecovery.java` still manages sessions, so names in old code do not imply old gameplay. Current source bypasses Hardcore and Temple deaths, and uses a version-2 session for ordinary death. Hardcore policy is recorded as source behavior (not independently recovered as an explicit user-approved change from Dec 4). Old session migration, exact item/XP conservation, death-event priority and crash atomicity need verification.

- Dead entrants are sent to the first Shores dock with inventory confiscation; Adventure Mode and infinite **You Are Not Alone...** marker; no countdown. Equipped armor/modules and classified weapons go to the existing protected Temple redemption mechanism; ordinary possessions and vanilla-capped XP are queued as physical Overworld drops at original death coordinates. No instant restoration at Elysium. Current source stores original mode/death position, blocks item pickup/toss/container interaction for active death sessions, maintains stage flags and physical keys. Keep existing one-shot Temple redemption and protected inventory contracts from Appendix A wherever still applicable; retest after system replacement. Temple death handling remains separate.
- Living Watergate visitors are not deceased-session players: no confiscation, no trial payment; they can visit Elysium. Home Watergate exits to personal safe Overworld respawn or shared spawn fallback (not original exact cross-dimensional death coordinate). Deceased exit requires crossing authorization and retrieval of every lost soul fragment; clears death marker/session, restores previous game mode/max-health modifier and full health. Do not confuse exit with protected gear redemption.
- Three sequential trials award unique physical keys: **Key of the Forgotten**, **Key of Misery**, **Key of Pain**. Charon consumes the three keys for Elysium passage; no future-stop access for unfinished trials. Persistent server stage flags authoritative; keys reconciled against flags to avoid duplicates. Test death/relog/payment, unauthorized transit, and one-shot consumption.
- Repeated Underworld deaths return player to first dock and scatter a soul fragment. Source currently caps missing fragments at three; each reduces original maximum health by 25%; fragments are owner-tagged, near trial regions, flee within proximity, and recovered with an empty-hand direct punch by the owner. Heal recovered capacity and short regeneration. Current fragment proxy is a named vanilla zombie (distinct from general spectral populations); exact player-shaped visual remains unverified. Test persistence, no other-owner recovery, no orphan proxies, no normal loot, and restoration across retries.

### 2.2 Canonical geography, travel and regional identity

Current `UnderworldGeography.java` is seed-independent, uses winding river centerline/borders, water Y=62 and fixed stops. The preferred rectangle was X ±500, Z 0–2500; approved square fallback implemented X [-1250,1250), Z [0,2500), center (0,1250). The numerical endpoint convention is source-derived. Prevent out-of-bounds painting, spawning/ticking and river tickets; native border appearance and other dimensions unchanged. Existing outside chunks may remain on disk. Do not expand Z.

| Region | Nominal Z range | Dock Z | Population / terrain identity |
|---|---|---:|---|
| Shores of the Forgotten (earlier artifacts call Shores of the Lost) | 0–240 | 80 | Peaceful souls, Forsaken soil, Hollowbark Hallow family. |
| Asphodel Meadows | 240–640 | 480 | Overworld creatures, Asphodel soil, Memory wood. |
| Fields of Mourning | 640–1040 | 880 | End/night creatures, Anguished soil, Weeping Willow wood. |
| Tartarus | 1040–1600 | 1280 | Nether souls, Scorched soil/trees, Hellfire and lava. |
| Elysium | 1600–2500 | 1920 | Golden sanctuary, Elysian soil, Soulwood, lake and island. |

The first three boundaries wind with X; Z=1600 is gate line. Styx widens into lake around Z=1920, island near center. Eight bank stops + island (nine total), bells on both banks of first four regions. Bell requests summons only; explicit interaction/route selection for boarding. Charon is a single persistent 4-block-tall ferryman with custom robe, eyes and oar, seated/anchored to 7-block canoe visual hull (2.2-block collider originally specified), actual physical travel, no teleporting ferry. CU-01 speed 0.45→0.27 blocks/tick (60%), smoothly curved departure/centerline/arrival, face tangent with boat, no sideways travel, proper docking even bank-to-bank within same biome. Persistent UUIDs/queue/tickets across restart; CU-02 currently discovers canonical water footprint on chunk load and forces up to four new chunks/tick. Measure memory/TPS and prevent ticket escape. Disembark player still teleports to dock in candidate; obstacle avoidance and restart path continuity require testing.

Water of the Styx is swimmable by Spectrolotls and boat-compatible; source freezing damage 1 HP every 2 ticks when submerged at eye level for non-Creative/Spectator players not riding Charon. Ambrosia bottle source: fill from source fluid, drink applies instant health II, returns glass bottle. Native Spectrolotl spawning near Styx uses a separate path; test population cap and no drowning. Fluid rendering/masking is CU-19, not a physics rewrite.

### 2.3 Trials and recovery safeguards

| Trial / region | Current source puzzle | Key |
|---|---|---|
| Silent Circuit / Asphodel | 4 switches normally, 5 hard; XOR wiring, light all lamps. | Forgotten |
| Forgotten Order / Mourning | 5 of 8 chiseled face blocks normally, all 8 hard; Starry Pedestals, logical signs, submit; 4 HP each wrong slot. | Misery |
| Broken Transmission / Tartarus | 5×5 buttons/copper bulbs, 5 signals; hard 9×9 and 8 signals; one at a time, wrong press resets/reshuffles and deals 2 HP. | Pain |

Source chooses hard variant at 1/4 chance per puzzle, persists puzzle state; trial site temporary ownership/snapshot restoration and site protection; clear loaned faces on exit/death. These are source observations, not independently recovered exact user-approved probability/balance. Test physical interactions, unique clue solutions, blocked sites, multiplayer owner contention, logout restoration and keys. Old Limbo puzzle passes are useful historical evidence, not new Underworld trial certification.

### 2.4 Souls of the Damned and Elysium sanctuary (CU-13)

- All eligible passive, neutral and hostile creatures preserve native species, models, movement and special abilities, not generic zombie AI. Asphodel = Overworld; Mourning = night/End; Tartarus = Nether. Initial species chance 1/N for N eligible species. Player kills increase relative representation of that species, decrease others' shares, without increasing overall pool beyond regional variety. Persistent counts; no recursive soul generation from spectral kills. Current candidate uses explicit vanilla category sets and equal baseline + cumulative kill weight; cap based on variety of loaded regional mobs. Exact complete eligibility, modded species, special movement and global population cap remain incomplete. Shores currently villagers only; all spectral souls except peaceful Shores become hostile, even originally passive mobs. Retain natural combat (creepers, phantoms, Endermen, ghasts, etc.) while enforcing region boundaries. No arbitrary replacement pig on unknown registry IDs.
- Elysium is a sanctuary for **both deceased and living unsummoned companions**. They freely wander, sit, lie down, idle, fly, swim, dive and leap dolphin-style from shores where their native capabilities allow; no following, guarding or combat duties. Preserve original species/name/appearance/personality/progression; no environmental damage, hunger, hostile targeting or unwanted despawning; keep within sanctuary. Currently summoned companions must not duplicate in Elysium; dismissing returns sanctuary proxy, deceased companions still require revival before summoning. Existing Registry identity and data authoritative; proxy UUID separate. Initial safe wandering/rest/royal flight implemented, comprehensive native play behavior not done. Confirm offline owners, unloaded entities, revivals, summons, deaths, and no dupe or lost data.
- **η Operation Unpigification:** registry lookup previously fell through to default pig when legacy NBT omitted type; fixed known legacy noodles and valid mod entity resolution, stale incorrect proxy replacement, new type metadata. Unknown types stay in registry without substitute. Basic appearance fields copied, not complete original snapshot; Axoluthu proxy autonomous construction disabled. User confirmed Bluebelle restored. **θ Reverend Moai:** both halves face south toward lectern, intact canonical shrine migrated in place preserving book. Missing/damaged existing pairs not forcibly reconstructed. User confirmed corrected orientation. Both protected.

## 3. Worldgen, architecture and audiovisual contracts

- Axoloto AxoVinci canonical restoration should prioritize nearby/visible unfinished chunks before distant work, bounded ticking, no visual gaps or destructive player-build overwrite; preserve protected paths/docks/trial sites/gates and renewable ore/trees. Canonical tree regeneration 600 ticks after most recent harvesting, max 64 replacement blocks per tick; Elysian Iron ore one below eligible lake-bank columns (6% in initial candidate), 30-second restoration. Earlier user confirmed renewable trees, sand, iron and stone bricks. Organic tree shape planner shared by wild/sapling/restore, current cross-chunk rejection may limit size/density; root on corresponding solid grass/soil, not decorative grass. All ordinary regional flowers survival-harvestable; no mandatory shears/Silk Touch; bonemeal and double-height drops tested separately. No trees intersect water/hazards/docks/trials/wall. Preserve Scorched Grass lit/dormant 80-tick expiry, survival 5%/s Hellfire chance, tall Hellfire two halves and 60-tick duration, surges 4–8 pairs, punch immunity and fire flower. Disable ordinary fire spread only in Underworld, preserve custom Hellfire, damage and lava. No eternal sandbar beyond Z=2500; naturally graded docks, no repeated trenches. Fix leaf white seams and blue emissive strips, preserve colors and glow accents; Vulkan check required.
- **CU-09:** Gates of Elysium existing beautiful artwork retained (7×8 canonical assembly); painter interference diagnosed by user, upper wall panel filled, door leaves physically rotate, actual open/close animation, no disappearing sections, zero z-fighting, collision synchronized and ferry clearance. Preserve trial restrictions for naturally generated gate. AxoVinci must not overwrite animated states; repair genuinely missing segments safely. **CU-17:** separate 3×3 Elysian Doors, one item places exactly two 1.5×3-block leaves (24×48 model pixels each), no permanent cabinet pillars, no tiny central hatch. Open/close visible physical hinge animation, synchronized nine cells, full clearance, obstruction validation, one-item dismantle. Both assemblies use one authoritative renderer and non-overlapping geometry in candidate; collision approximated by stages and extended open tips incomplete. Test rotation/facings, old saves, interruption/reversal, overlapping trim, all distances and Vulkan. **NO Z-FIGHTING** is mandatory, not presumed passed.
- **CU-18:** all Elysian doors/trapdoors/multiblock doors etc accept redstone. Power any assembly cell → open, falling edge → close, manual unpowered, reverse smoothly, adjacent assemblies independent, persist across reload. Canonical progression gate ignores redstone to prevent bypass; player-built gates may automate normally. This safeguard was chosen during implementation; verify desired behavior. **CU-15:** Elysian Glass and panes were nearly invisible (two gold dots in icon, effectively transparent block); use existing glass family style, subtle champagne-gold borders/sparkles, recognizable item, connected faces, level 10, no separate full emissive overlay. **CU-16:** Elysian Iron Bars retain silhouette/connectivity and become ethereal metallic gold, not pastel cream, use contrast and highlights, not bronze or painted wood. Texture-only metal, no PBR requirement. Recipe 6 ingots→16 bars retained; Survival recovery and all connections unverified in repair.
- **CU-14:** thrown Ring of the One with Treecapitator must harvest all TOTA tree types including leafless Scorched Trees, branches and foliage without mandatory leaf condition, vanilla trees unaffected. Preserve enchantments/drops and renewable restoration, don't destroy buildings/unrelated trees. Deterministic canonical footprint and heuristic scorched fallback delivered; arbitrary TOTA trees still need completeness/structure-safety checks.

### 3.1 Ambient music and Reunion

All five regional soundtracks route through Ambient, not Music. True simultaneous spatial crossfade approaching actual winding borders; reversible, no delayed 10-block switch or track restart when turning around; candidate equal-power ±32 blocks (64 total), local normal approximation, two independently fading streams. Keep track priorities and exit fade; player may turn Music off. Shallows now **Beneath the Surface** (existing Lost City of Atlantis asset), Cosmic ambient **Reunion** (The Jungle Citadel). Keep other themed tracks and Celestial Skies independent. Soundtrack names: Shores **The Forgotten Kingdom**, Asphodel **Shadow of the Forsaken**, Mourning **Whisper of the Willows**, Tartarus **The Iron Gate**, Elysium **The Eternal Compass**. Previous Temple Hidden Passage, Abyssal Echo, Eldritch Dominion, Fractured Origin Don of Shadows and Wrath Rage retain their established scopes. All 14 music credits archived in Appendix F, Field Guide Special Thanks user-confirmed Pass initially.

Reunion disc must be localized vanilla jukebox/Records playback, positional attenuation, stops on eject; separate sound event from Cosmic ambient even with same audio asset. Actual item translation **Reunion**, match existing Rage / The Cosmic and the Seas tooltip conventions and disc family (not generic Music Disc plus artist heading). Registry ID remains `disc_reunion`. HD family portrait: Axoluthu with trident, Cluckles, Axolotl Wrath, Axolotl Above All, Axolotl Allfather; ornate angled circular vinyl, gold filigree/rim, gemstones, grooves, gold center hole, transparent background, peaceful homecoming composition. Candidate new 512×512 art is a stylized interpretation, not exact model silhouettes. User supplied earlier disc references; final appearance/tooltip/audio acceptance pending; survival acquisition undecided. Credits preserved.

## 4. Initial Underworld ledger (final pre-Repair 02)

**34 total — 17 Pass / 17 Review / 0 Untested.** Results below are user-reported in-game observations. Original acceptance detail preserved in Appendix B and Hotfix 01 checklist in Appendix C. Review does not invalidate confirmed sub-behaviors (e.g. ordinary boat physics, bell summons, reset itself).

| ID | Test | Result | Evidence / disposition |
|---|---|---|---|
| A | Styx boat locomotion | Review | Boat moves correctly; Styx water renders inside hull → CU-19. |
| B | Charon route GUI | Review | Charon leaves ferry, too fast and sideways, both facing travel; curved routes and Styx tickets → CU-01/02. |
| C | Spectrolotl Styx swimming | Pass | Protected. |
| D | Spectral clothing | Pass | Protected. |
| E | Bell summons only | Review | Summon-only passes; insist physical travel and 60% speed → CU-01/02. |
| F | Flora shading | Pass | Protected. |
| G | Organic tree generation | Review | White missing-texture-like Elysian leaf borders → CU-03. |
| H | Spectre confinement | Pass | Protected; new AI changes require regression. |
| I | Regional borders | Pass | Protected. |
| J | AxoVinci repainter | Review | Nearby throttling, visual gaps, infinite sandbar/border → CU-04/05. |
| K | Renewable trees | Pass | Protected. |
| L | Regional sand | Pass | Protected. |
| M | Reactive Scorched Grass | Review | Blue strip on emissive layer → CU-06. |
| N | Tall Hellfire | Pass | Protected. |
| O | Hazard exclusions | Review | Trees rooted on decorative short grass → CU-07. |
| P | Hellfire surges | Pass | Protected. |
| Q | Surface lava | Review | Fire spread burns Fire Flowers → CU-08. |
| R | Punch immunity | Pass | Protected. |
| S | Fire Flower | Pass | Protected; normal harvest addition CU-12. |
| T | Gates of Elysium | Review | Missing panels/doors, painter interference, z-fighting → CU-09/18. |
| U | Elysian Iron | Pass | Protected. |
| V | Elysian Stone Bricks | Pass | Protected. |
| W | Elysian Glass | Review | Almost invisible icon and placed glass/panes → CU-15. |
| X | Elysian Iron Bars | Review | Pastel not metallic → CU-16. |
| Y | Elysian Doors | Review | Cabinets/tiny hatch, disappears on open, z-fighting → CU-17/18. |
| Z | Charon custom entity | Review | Ferry/Charon positioning, orientation screenshots → CU-01. |
| α | Persistent canoe | Review | Sideways movement, hull sections, physical travel → CU-01/02. |
| β | Biome music | Review | Ambient not Music, border blend, Shallows → CU-10. |
| γ | Reunion disc | Review | Global jukebox playback, artwork/translation formatting → CU-20. |
| δ | Music credits | Pass | Protected. |
| ε | Underworld reset | Review | Reset works; repeated dock terrain defects, ordinary flora harvest → CU-04/11/12. |
| ζ | Cosmic reset | Pass | Protected. |
| η | Operation Unpigification | Pass | Bluebelle restored. |
| θ | Reverend Moai | Pass | Moai facing fixed. |

## 5. Repair Docket 02 — active acceptance matrix

**20 source/resource entries addressed; not 20 completed features.** The last delivered manifest and checklist are reproduced verbatim in Appendices D/E (their original pre-compile status is historical; user subsequently compiled with one warning). All new acceptance rows remain Untested. Known partial areas explicitly retained. See §§2–3 for locked design vs candidate behavior.

| ID | Target | Required retest / remaining limitation | Status |
|---|---|---|---|
| CU-01 | Gondola locomotion | 60% speed, facing, anchored Charon, all 9 stops, physical curve; restart replan, dock disembark teleport and obstacle avoidance limitations. | Untested |
| CU-02 | Styx tickets | Corridor discovery, persistent physical travel, restart and memory/TPS; canonical footprint not actual fluid scan. | Untested |
| CU-03 | Leaf seams | Removed expanded emissive shell, cutout_mipped; check no white borders and sparkle. | Untested |
| CU-04 | Painter priority | Near completion first, two operations/tick, far 64 columns; no gaps or excessive workload. | Untested |
| CU-05 | Finite dimension | X ±1250, Z 0–2500; isolation, no exterior paint/spawn/tick/tickets. | Untested |
| CU-06 | Scorched texture | Inset glow planes/UV margins; atlas hypothesis, blue strip root cause not confirmed. | Untested |
| CU-07 | Tree roots | Solid soil, remove interfering BushBlock; fresh trees/saplings/regrowth, old floating trees may need reset. | Untested |
| CU-08 | Fire spread | Dimension-specific mixins; flowers safe; lava/Hellfire and Overworld unchanged; verify injection. | Untested |
| CU-09 | Large gate | Existing art, wall panel, physical animation, protection and no z-fight; staged collision and extended tip limitation. | Untested (known partial) |
| CU-10 | Ambient/crossfade | Five themes, ±32 blocks blend, Shallows, Cosmic; local-normal approximation. | Untested |
| CU-11 | Dock terrain | All banks in reset copy; no trenches; old terrain not wholesale repainted. | Untested |
| CU-12 | Flora harvest | Normal Survival drops, double plants, replant/bonemeal. | Untested |
| CU-13 | Spectral ecosystem/sanctuary | Equal species baseline, kill weighting, native abilities, aggression, peaceful Shores; incomplete modded/native AI/free-roam coverage. | Untested (known partial) |
| CU-14 | Ring Treecapitator | All trees incl leafless Scorched, structures safe; arbitrary grown trees not fully covered/proven. | Untested (known partial) |
| CU-15 | Elysian Glass | Visible world/item and panes, connected and Vulkan. | Untested |
| CU-16 | Elysian Bars | Metallic gold, connected, recipe, recovery. | Untested |
| CU-17 | 3×3 doors | Exact two leaves, continuous animation, no z-fight, collision and migration; extended tip limitations. | Untested (known partial) |
| CU-18 | Redstone | All relevant openables, power transitions, independent neighbors, no canonical bypass. | Untested |
| CU-19 | Styx masking | Vanilla boat/chest boat/canoe dry interiors, native masking and physics; Vulkan unverified. | Untested |
| CU-20 | Reunion | Five-character HD artwork, translation, localized jukebox, independent ambient; survival acquisition pending. | Untested |

## 6. CU-21 — Starry Seas native texture migration and compile hotfix

User explicitly approved replacing the problematic custom shader with Minecraft's native animated vanilla water assets, keeping the Celestial Waters accessibility toggle to return to vanilla. Current delivered optional built-in resource pack `resourcepacks/starry_seas` overrides `water_still.png` (64×64 per frame) and `water_flow.png` (128×128 per frame), both 64 frames, 2 ticks/frame, 6.4-second cycle, interpolation. Procedural bioluminescent highlights, stars and ebb-and-flow; vanilla tint/lightmap/physics/masking remain, no actual emission or geometric waves. May tile visibly, other resource packs may override. Custom Styx/Ambrosia/other fluid textures remain separate. Previous extra water sparkle particles retired, Styx particles retained. Abyss depth fog separate; old custom surface-only opacity effect retired. Celestial Skies independent. Previous roadmap's native Vulkan water shader port requirement is superseded by this migration, not marked shader implementation complete.

- Client-local setting persists via pack selection in options.txt; migrate existing preference once, new clients default enabled. Field Guide > Accessibility > Celestial Waters and `/tota accessibility celestialwaters enable` / `disable` (also true/false/status). Switch triggers resource reload. Other packs remain selected. Disabled restores vanilla water when no other pack overrides it.
- `UnderworldSpectres.java` deprecated `Mob.finalizeSpawn(ServerLevelAccessor,DifficultyInstance,MobSpawnType,SpawnGroupData)` replaced with `EventHooks.finalizeMobSpawn(m,l,l.getCurrentDifficultyAt(pos),MobSpawnType.MOB_SUMMONED,null)`; preserve native initialization, no warning suppression. Final compile not yet reported. Do not discard native variant/equipment initialization to silence warning.
- User cannot run cleanup `.cmd`; full `src` replacement is authoritative installation. Delete old `src` completely (backup first), extract to project root, `gradlew.bat clean compileJava`, launch. No dimension reset required. Five files removed: `LiquidBlockRendererCelestialWaterMixin.java`, `WaterShaderCameraMixin.java`, `assets/minecraft/shaders/core/rendertype_translucent.fsh`, `.vsh`, `.json`. Retired mixin registrations removed; unrelated Limbo/armor/sky shaders retained. Do not merge replacement or replay old shader files. Old overlay README and script preserved as historical evidence, not current installation instructions.

| ID | Acceptance | Status |
|---|---|---|
| HF-01 | Clean compile without finalizeSpawn deprecation, no new errors. | Untested |
| CU-21A | Native still water: starry surface, bioluminescent animation, gentle ebb/flow. | Untested |
| CU-21B | Native flowing water and waterfalls match still appearance. | Untested |
| CU-21C | Field Guide/commands toggle correctly, full reload and vanilla restoration. | Untested |
| CU-21D | Preference persists across restart, manual pack changes reflected. | Untested |
| CU-21E | Vulkan + normal renderer, boats, waterlogged blocks, underwater visibility, biome tint, translucent blocks. | Untested |
| CU-21F | Custom fluids Styx/Ambrosia unaffected; Styx masking separate CU-19. | Untested |
| CU-21G | Celestial Skies independent, Abyss fog unaffected within current contract. | Untested |
| HF-02 | Native spectral spawn variants, gear, limits, abilities still initialize. | Untested |

## 7. Next-session acceptance order / unresolved scope

1. Install latest full src, clean compile and launch (no .cmd); verify HF-01, data/resource loading and client/server Mixin application. Back up actual project and valuable worlds. The source archive has no Gradle build environment; no independent type checking beyond user compile report for Repair 02.
2. CU-21 toggle, restart, still/flow, boat interiors and Vulkan; ensure no regressions in first-person model, crane, glass, Limbo/death loading or celestial skies. CU-19 Styx mask tested independently.
3. In backed-up existing world, smoke-test η/θ, sanctuary lifecycle and door/gate migration; no reset before checking migration. Check CU-09/17/18 complete shape, collision, redstone, no z-fighting and gate progression. Test all open/close stages, reversal and restart.
4. Charon ride and summon all 9 stops, no sideways motion or disappearing ferry, test crossing restrictions and key consumption, unload/restart and queue with multiple players; measure corridor forced-chunk count, TPS, RAM and FPS before/after. Test two or more passengers/requests without dupes or stranding. 
5. Disposable Underworld reset: OP-only confirmation, guard active deceased sessions, evacuate and restart; preserve offline session handling and other dimensions. Compare region borders/terrain, dock slopes, vegetation, resources, repairs, bounds, Hellfire and fire isolation. Cosmic reset previously passed (ζ); protect palace backups and seed regeneration. No old terrain migration guaranteed.
6. Death journey end-to-end: ordinary death confiscation/XP, Adventure marker, all three trials including hard modes, keys, repeat deaths/fragment penalties, safe return, living visitor bypass, Temple redemption and forced-ejection failure, full data conservation across restart/MP. Hardcore source behavior differs from old Dec 4 initial entry contract; verify before calling final design accepted. Test revised population weights, real native mob abilities, passive aggression, sanctuary voluntary flight/swimming/rest and no recursive soul farm. CU-13 requires further implementation for complete scope, not merely testing.
7. Harvest all regional flora and tree types, including Scorched with thrown Ring. Verify no wooden build damage, exact drops and 600-tick tree restoration. Glass, bars, doors recipes and icon/art review; Reunion disc positional audio and credits; CU-10 crossfade on foot and ferry with Music off.
8. Resume separate morning 26-entry ledger with known 11/5/10 aggregate; recover exact row statuses before reclassifying. Earlier V34 refinement, Country Gills, original protected passes, 123 quests, Reef.IO recovery, Academy, Allfather mount/landing, boss loot/ordinary enchanted books, Palace and other outstanding items in Appendix A continue unless explicitly superseded. Missing prior test details are not new failures or passes. Old timed Limbo R-13/14/15/16 acceptance needs mapping to new Underworld mechanics, not blind replay of obsolete horde tests.
9. Dedicated server/2–3 player, save/crash safety, performance and Vulkan+Essential compatibility. Keep unresolved old Treedome/missing books/Palace final art/armor-display GeckoLib, quest flag expansion and data-conservation items open; no release certification.

## 8. Evidence appendix index

- A: complete December 4 master roadmap, unchanged bytes, including nested historical documents and full quest catalog. SHA-256 `582ec636fc516bc025467dc53d01361e570f41b26a4d2a7805bc2aba40ca93a0`.
- B: original 32-entry Elysium pre-playthrough checklist, unchanged.
- C: Hotfix 01 manifest and 34-entry initial checklist (historical pre-test state).
- D: Repair 02 implementation manifest, unchanged.
- E: Repair 02 acceptance checklist, unchanged (original delivery status).
- F: original 14-track credits from latest source, unchanged.
- G: CU-21 original hotfix README, unchanged (old cleanup instruction superseded by full src replacement).

Historical status statements are not current authority. Earlier morning artifacts/detailed Underworld master docket unavailable; recovered summaries and inspected source distinguished above. New source facts are not substituted for user approval where a design discrepancy exists. No new code changes in this documentation handoff.


---

# Appendix A — December 4 master roadmap (verbatim)

# Temple of the Axolotl — V34: Limbo

**MASTER ROADMAP & RECONCILED DEVELOPMENT HANDOFF**  
**Snapshot:** December 4, 2026 (U.S. Eastern; artifacts may be dated December 5 UTC)  
**Platform:** Minecraft 1.21.1 · NeoForge 21.1.x · Java 21 · GeckoLib 4.7.x (historical dependency baseline)  
**Predecessor:** V33 — The Celestial Renaissance, updated November 30, 2026  
**Current baseline:** user's integrated Limbo Refinement project, including Compile Hotfix 01, reported compiling successfully.  
**Milestone name:** V34 — Limbo (working subtitle chosen for this handoff). V34 is a development milestone, NOT a public release or a change to Gradle mod version.

> **Authority:** The current V34 sections below override conflicting older decisions and statuses. The complete uploaded V33 roadmap is preserved byte-for-byte as Appendix A, including its nested V32/V31/V30 history. Later V33 dockets and delivery manifests are also archived, not discarded. Use the newest actual working source, not old overlay chronology, for future code work. This is a documentation-only update; no source modifications or new compilation performed.

## 0. Executive handoff

| Workstream | Current evidence | Next action |
|---|---|---|
| V34 build | Limbo Refinement + one-file ingredient registry hotfix: user says “happi gradle.” | Client launch and targeted playtest; check warning-free output separately. |
| Limbo | Initial 28-package playtest complete; three puzzles, sequential navigation and one-shot redemption passed. Zombie combat reopened for balance. | Test revised horde, aquatic traversal, sealed gravestone, loading overlay, retries and persistence. |
| Refinement | 18 packages, all touched in source; 59 files in overlay; compile hotfix changes one of those files. | 0 in-game passes on this newest patch; 2 Review (known incomplete) / 16 Untested. |
| Progression | 123 registered catalog IDs (0–122); previous 121-node roadmap reported PASS. | Rivet ID 121 and U8 Gills ID 122; preserve save flags. Five unused flags remain. |
| Reef.IO | Unified wired/wireless GUI, aggregation, grid clearing reported PASS in initial Limbo. | Verify new OowoO Furnace and preserve previous owner/channel/transfer rules. |
| Temple | Boss loot injection previously passed; duplicate Fallen Wrath later observed. | Test singleton guard, eye-lamp extraction, repeat expeditions and ejection. |
| Rendering | Water effect absent in initial playtest, crane geometry fragmented, duplicate vehicle preview observed. | Candidate repairs require runtime confirmation. Native Vulkan shader implementation remains incomplete. |
| Companions | Prior Baby Noodle/Registry work preserved; new Academy talents not yet tested. | Eight carryover tests including Academy; Allfather head seat and landing remain open. |
| Palace and Cosmic | Architectural assets reported PASS at broad playtest level. | Preserve user's six-throne build; separate art, worldgen and multiplayer gates remain. |

**Evidence discipline:** Design locked ≠ source delivered ≠ static parse ≠ user-reported compilation ≠ targeted in-game pass ≠ multiplayer acceptance. A previous pass is protected, but a subsequent change requires a regression test. Do not sum overlapping dockets as unique features or claim release certification.

## 1. Development lineage since November 30

- **Zoro-Proof:** earlier partial integration and continuation followed by 22-entry overlay. Active test matrix comprised 35 entries plus 13 protected completions. December 3 checkpoint reported 17 Pass / 10 Review / 8 Untested. The detailed original contracts are retained in Appendix B; later test results take priority.
- **Country Gills Take Me Home:** 19-entry integration candidate, 58 modified + 14 new source files reported (plus delivery metadata); compile hotfix addressed duplicate `e` in `GluttonousEvents.tick(Post)` and API compatibility corrections. Local build and selected gameplay subsequently confirmed. The 27-entry checklist reached 15 Pass / 2 Review / 10 Untested before Limbo. The latest reconciled status is in §6.
- **Limbo initial:** fresh `Checkpoint - Limbo....zip` used as baseline. 28 packages (A-01–21, L-01–07); 45 modified + 28 new files, 774 Java / 10,520 JSON parsed, 121 quest IDs. User compiled successfully with three deprecation warnings and tested all 28 entries. Original 17 Pass / 11 Review became 16 Pass / 12 Review after L-04 reopened.
- **Limbo Refinement:** 18 packages (R-01–17, N-01); 37 modified + 22 new files, 785 Java / 10,530 JSON parsed; 123 unique IDs/display positions. All packages touched, not all requirements complete. Initial compile failed at `U8ArmorIngredient.java:13`, `NeoForgeRegistries.Keys.INGREDIENT_TYPE`; hotfix changes it to `INGREDIENT_TYPES`. User subsequently confirmed successful Gradle compilation. No gameplay result reported after this hotfix as of this snapshot.

### 1.1 Delivery lineage and baseline safety

| Artifact | Application rule |
|---|---|
| `TOTA_V33_Zoro-Proof_Continued_Overlay.zip`, `TOTA_V33_Zoro-Proof_22_Overlay.zip` | Historical; later fresh checkpoints supersede these. |
| `TOTA_V33_Country_Gills_19_Entry_Overlay.zip` and `TOTA_V33_Country_Gills_Compile_Hotfix_01.zip` | Historical integrated checkpoint; not to be replayed on newer Limbo files. |
| `TOTA_V33_Limbo_28_Package_Overlay.zip` | Initial Limbo implementation against fresh Limbo checkpoint. |
| `TOTA_V33_Limbo_Refinement_18_Package_Overlay.zip` | Apply over already integrated initial Limbo. |
| `TOTA_V33_Limbo_Refinement_Compile_Hotfix_01.zip` | Apply after refinement; newest single-file ingredient registry correction. |

The user's currently compiled local project is authoritative. No need to reapply historical patches. For the next implementation session, request the current `src` checkpoint if not already supplied. Changed/new-files-only ZIP overlays, paths preserved, one final consolidated delivery; explicitly disclose deletions, compile limitations and remaining review issues. Backup worlds before death/recovery, dimension resets, migration and inventory tests.

## 2. Current V34 Limbo specification (overrides Spirit Walker and earlier zombie plans)

### 2.1 Entry, dimension and atmosphere

- Ordinary deaths enter Limbo, including Hardcore initial death; normal Temple fatal interception/ejection takes priority and does not grant Limbo recovery. Increment vanilla death statistic exactly once per applicable death. Preserve valid Totem priority. Actual death in Limbo is terminal in Hardcore.
- Same world seed and Overworld terrain, no ordinary structures or natural creature spawning, no player-built structures carried across. Arrival uses original death X/Z 1:1 regardless of original dimension, safe surface Y. Original dimension and exact death position persist independently; resurrection returns there. Five-second grace is an implementation safeguard, not a separately approved balancing contract.
- Grayscale visuals, mandatory Alpha-style ~48-block/3-chunk fog independent of render distance; fixed time, Adventure mode, no natural regeneration or hunger depletion. Cave sounds above/below ground, occasional vanilla Disc 13, no ordinary music, stop ambience upon exit. Native Vulkan visual parity not complete.
- Dedicated death loading presentation: “You died. Welcome to Limbo.” Source draws on actual ReceivingLevelScreen; timer is not yet gated on a client-ready handshake. Loading-time pause is unfinished, not a confirmed pass.
- Conduit Power I and Dolphin's Grace I while submerged, regardless of gear or current trial. Refresh with short duration, expire after surfacing/exit (candidate ~15 ticks), preserve stronger legitimate effects. This addresses the observed ocean crossing that left ~15 seconds on the clock.

### 2.2 Recovery trial sequence

- Five minutes / 6,000 active ticks; pause offline. Separate four segments 100–150 blocks each: arrival → trial I → II → III → grave, random safe locations, not original death spot. Current trial alone manifests; grave only after all three. Pulse targets current trial then grave; persistent action bar shows time/progress/coordinates. Reveal one coordinate per trial.
- Silent Circuit: physical lever/lantern puzzle; freely experiment, no wrong-input damage. Initial tuning four switches. Forgotten Order: five existing custom chiseled face blocks on Starry Pedestals, signs explain order; 4 HP per wrong slot, no natural regen. Broken Transmission: 5×5 buttons/copper bulbs, row-column numbers (15 = row 1 column 5), sequential signals; wrong press 2 HP, clear all bulbs, reset and reshuffle sequence. Initial tuning five signals. Existing three puzzles user-reported PASS; preserve them.
- Successful pre-decay grave claim restores original inventory/hotbar, armor, offhand, module slots, Registry data, XP and saved components. Initial pre-decay re-equipping observed working. No external storage exploits or puzzle item export.

### 2.3 Decay, confiscation and Temple redemption

- Expiry permanently removes grave and disables trials; ordinary items and vanilla death XP scatter physically at original X/Z/Y in Overworld regardless of original dimension, not at puzzle grave. Vanilla XP drop cap min(7 × level, 100) raw points. Pending unloaded drops require exact-once delivery; crash atomicity still unproven.
- Equipped armor, weapons, equipped modules including Companion Registry are protected in owner-bound sealed gravestone, visible in Locked Temple Lootbag. Preserve original slot identity, upgrades, enchantments, components and ownership. Ordinary tools and spare unequipped armor remain ordinary drops unless classified as weapons. Hybrid classification still needs verification.
- Sealed gravestone is exempt from the ordinary unclaimed-reward Temple entry restriction. Once horde defeated, resurrect without confiscated gear. Completing even Layer 1 and voluntarily extracting is sufficient. On successful extraction receive sealed gravestone, crack at stonecutter, right-click cracked form to reclaim. Restore empty original equipment/module slots where possible, inventory otherwise; retain overflow, never overwrite new gear. Legacy entries may lack slot metadata. Actual player's companions are not duplicated or transferred.
- Temple death/forced ejection permanently clears **entire** locked bag including gravestone; no second redemption chance. Normal early extraction uses shared successful post-boss extraction without false boss-exclusive rewards/credit. Existing decorative wall-axolotl eyes are the exit, not cache claim/chat or new blocks.

### 2.4 Final horde model — R-16

Old `20 + 5D` HP and `+0.5D` attack damage zombie is retired. User observed unavoidable two-shot damage and knockback allowing attacks even from a hole. New model consolidates lifetime deaths D into three enemy tiers:

| Tier | Count | Health | Equipment | Mount |
|---|---|---|---|---|
| Ordinary adult zombie | D mod 5 | 20 HP | Wooden Sword, no armor | None |
| Baby zombie jockey | floor((D mod 25)/5) | 20 HP | Iron Sword, Diamond Helmet | Encounter Cluckles |
| Leader Zombie | floor(D/25) | 60–100 HP (30–50 hearts), centered at 80 HP / 40 hearts | Diamond Sword, Diamond Helmet, Gold Chestplate | None |

Leader health uses triangular distribution `60 + 20*(U1+U2)` with independent uniform [0,1) samples; spawn at full rolled health, persist it, no additional lifetime scaling. 75% fall within 35–45 hearts. No extra random gear/enchantments; no reinforcement spawning or loot/XP/egg farming. 6 deaths = 1 jockey + 1 ordinary; 25 = 1 Leader; 31 = 1 of each; 100 = 4 Leaders. Count mounts as separate entities when profiling. This is consolidation, not a hard global cap.

All three tiers have innate Frost Walker placing **Blue Ice**, not temporary frosted ice, on exposed water source surfaces; no natural melting. Jockey freezes under Cluckles. Horde drowning immunity and ice navigation required. Adventure-mode players cannot break ice and may need to find another opening beneath a frozen surface; Conduit Power keeps underwater breathing available. Generated ice persists in current implementation with no automatic rollback. Avoid freezing entire water columns or suffocating mobs. Track performance and accumulation in multiplayer/long sessions.

All zombie riders/leaders/ordinary enemies must die for resurrection; environmental kills count. Rider death clears its encounter mount; never alter player's real Cluckles. On Survival death replace the old horde including mounts, increment death stat and regenerate correct composition. Hardcore death terminal. Owner-tagged roster and action bar count, reconnect persistence, cleanup/no orphan mobs are required; unloaded entities and crash-safe multiplayer still need tests. Current implementation uses untamed encounter Cluckles; verify no unintended companion abilities or farming. Survival puzzle death expiring grave into horde is prior implementation choice requiring review, not newly approved behavior.

## 3. Latest 18-package refinement docket (compiled, not playtested)

All rows refer to the final refinement overlay plus compile hotfix. Previous in-game reports are not promoted to newest-patch passes.

| ID | Requirement / implementation | Current status | Acceptance focus |
|---|---|---|---|
| R-01 | Three deprecations: remove old JEI anvil registration, replace isEyeInFluid, remove WorldGenRegion.getLevel dependency | Untested runtime; build pass | Confirm warnings gone, Gills and structure suppression unchanged. |
| R-02 | Actual U8-only custom ingredient with U8 display, merge highest existing enchant levels; original recipes retained | Untested | U8 visible in JEI/EMI; reject U7; enchants inherited on chest/legs/boots and Allfather helmet. Registry plural-key hotfix compiles. |
| R-03 | Raw NBT health captured before vanilla clamp; refresh modifiers, bounded 40-tick restore, real damage subtraction, suspend Gluttonous consumption during restore | Untested | Full/partial HP >20 relog, restart, no healing/death bypass or seven rice bowls. |
| R-04 | Permanent shorter labels separate from state buttons | Untested | Physical Drops, Celestial Waters, Celestial Skies, First-Person Model visible ON/OFF. |
| R-05 | Candidate water marker argument hook correction; original descriptor already alpha-aware | Review | OpenGL starry water toggle, normal water, glass/crane/sky; native Vulkan shader port incomplete. |
| R-06 | Eldritch arm shaped mining up to 3×3×2 (18 blocks per arm; 144 nonoverlapping across eight); selected queued valid targets only, player horizontal facing | Untested | No dupe or lower-tier regression; uncapped connected vein and ore vacuum remain separate. |
| R-07 | Replace Molten Sand + Glass Mold anvil process with 1+1 shapeless → 1 Molten Glass in a Mold, no XP | Untested | Normal crafting/JEI, no old anvil operation, quest acquisition intact. |
| R-08 | Crane candidate cutout/no-cull render layer correction; original model retained | Untested | No stippled geometry, flicker or missing faces; moving parts work. Root cause unconfirmed. |
| R-09 | Suppress bobbing item when actual Shorkolotl-100 geometry preview present | Untested | Single vehicle preview, real output claim once, ordinary cargo still bobs. |
| R-10 | Fallen Wrath same-origin server join guard, stale cleanup preserved | Untested | Exactly one Sanctum boss across repeated expeditions/ejection; RNG trap not proven cause; Second Fall and companion Wrath unaffected. |
| R-11 | Actual chest atop lore block, guaranteed placeable Watergate Portal | Untested | New Treedome chest and portal; old chunks not retrofitted; preserve disc activation and lore. |
| R-12 | Existing pre-lit decorative wall-axolotl redstone eye lamps invoke shared extraction | Untested | No new decor; intended 4/8 eyes per user description; actual templates contain 6/12 lit blocks, all registered by candidate. Verify intended eyes vs other lamps, old room regeneration, no false boss victory. |
| R-13 | Dedicated Limbo death loading overlay | Review | Display during actual load, no frozen screen; client-ready timer pause incomplete. |
| R-14 | Sealed/cracked owner-bound gravestone recovery | Untested | Temple entry exemption, successful extraction, stonecut preserving data, open/equip/overflow, failure clears. |
| R-15 | Submerged Conduit Power I + Dolphin's Grace I | Untested | Faster traversal and breathing; short expiration on exit; no other effects overwritten. |
| R-16 | Three-tier horde, Cluckles, Leader stats, permanent Blue Ice | Untested | Test D=1,6,25,31, full health/equipment, water pursuit, environmental kills, retries, save/reload and no loot/dupe. |
| R-17 | 123 quests, append Rivet and U8 Gills IDs | Untested | Exact quips/display, U8 acquisition alone, U7 no trigger, old flags preserved. |
| N-01 | OowoO Furnace | Untested | Parallel inputs, fuel, capacity, mixed recipes, remote menu/power, persistence, XP. |

### 3.1 OowoO Furnace — intended design versus delivered candidate

- Nine independent input slots, process up to four per slot simultaneously, 36 items maximum full batch; 27 normal output slots. Three times normal furnace speed, normal furnace recipes and burnables or OowoO network energy. User's explicit target: 36 raw iron → ingots per coal when all nine slots process four, 576 items / 16 coal at full utilization. This is 4.5× vanilla 8-items-per-coal yield, so the separate 2× fuel-efficiency wording is not an additional multiplier. Partial/mixed recipes supported by candidate.
- Delivered provisional accounting: duration `ceil(longest normal recipe ticks/3)`, shared fuel credit cost `min(1600, ceil(sum(cooking ticks * count)/2))`; full ordinary iron batch ~67 ticks and one coal. This is candidate balancing, not user-approved final fuel model. Powered Reef.IO supplies energy without consuming a physical OowoO; physical OowoO fuel value remains undecided. Stop when output cannot fit, persist progress, XP accrued upon output collection.
- Provisional shaped recipe `PFP/FMF/PCP`: P reinforced iron plating (4), F vanilla furnace (3), M machining block (1), C Aquarium Cable (1). New block/entity/menu/textures/loot/guide and native remote workstation interface delivered. **No direct automatic network item transfers or hopper capability yet.** Preserve wireless mode without workstation controls and existing pooled channels/owner checks. No in-game acceptance yet.

## 4. Current cross-system contracts since November 30

### 4.1 Equipment, combat and progression

- Ring of the One multitool restored; U1–U8 supported, actual suffix on eligible equipment. Ring enhancement material/XP/reach choices from Country Gills manifest are provisional unless independently approved; retain the passed gameplay. Ring prioritizes hostile targets, then harvest; no allied damage. Lower-tier Promise dynamic per-activation mining cap retained (base 24), cannot refresh by climbing; Eldritch alone uncapped connected vein, no recursive activations, performance batching valid. Eldritch auto-veins visible ore during mining/combat tentacles, guarantees applicable drops with Fortune III regardless of held tool; doubles land and both swim modes. Shaped selection minimum removed, full selection allowed; R-06 local 18-block burst not global vein limit. Base Promise armor-piercing; collection toggle inventory/Repository or feet. Above-water water X-ray deferred at user request; preserve underwater behavior and first-person lasers.
- Celestial armor alternate recipes consume actual U8 corresponding Axolite chest/legs/boots instead of Netherite; Axolotl Allfather Helmet accepts U8 Axolite Helmet instead of Ring of the One. R-02 inheritance highest valid levels, U8 display. Original recipes remain. Cosmic Enchanter transmutation: Celestial Enchanter + Celestial Key in Item 2 + Diamond Block catalyst, 20,000 raw XP. Six exclusive enchants Supernova, Lucky Stars, Event Horizon, Celestial Convergence, Above All's Grace, Celestial Grace, each 20,000 raw XP per level, retain existing compatibility and caps. Prior loot-only cosmic enchantment plan superseded. **Missing ordinary and Celestial enchanted books in loot remains OPEN**, not addressed by refinement.
- Gills U1–U8 using Jelly Membranes; odd tiers respiration-equivalent I–IV, even tiers underwater mining Aqua Affinity progression, additive efficiency n²+1 at U2/4/6/8 = 2/5/10/17, equipped only. Existing enhancement economy candidate one membrane per tier; no new ten-membrane quest counter. Alchemical status effects do not apply to bosses/companions, base damage unaffected (initial pass). Blessing of Seas, Kelp Wrap, Tsunami and Eldritch effective +1 retain earlier detailed contracts (Appendix B).
- Axolite Compass Navigation slot, direction needle + coordinates, biome ribbon upgrade at Celestial Anvil 1,000 raw XP + sapling Item 2 + Diamond Block catalyst; teal-green upgraded name. Home defaults Overworld spawn, Nether scaled spawn, Cosmic (0,0), End fountain, disabled in Ethereal Abyss. Auto disengage within five blocks and return Home. Older temple seeker/index retired; current structure-first bounded locate probes not exhaustive. Abyss Lore max one per structure, ordinary eligible structures 40%, Treedome 100% at base, jellyfish 5%, village/Atlantis pearls eligible where present. Placeable portal guaranteed chest above Treedome lore, old chunks not retrofitted.
- Axolite ore harvest valid with Golden Pickaxe, all three Axolite pickaxes and Ring of the One; supersedes older gold-only wording. Preserve pressure exception for strip-mine puddles outside qualifying wet environments, shoreline AI improvements and prior valid harvest rules. Piglin Brutes −50% damage as previously specified; verify individual behavior before claiming a pass.

### 4.2 Repository, Reef.IO, loot and convenience

- Repository quick deposit without module; base page usable. Click withdraw one / shift stack, sort descending actual counts. Gluttonous Pantry separate food inventory (candidate 56 slots), automatic consumption only from Pantry, highest saturation for healing, otherwise least hunger waste, earliest tie. Keep harmful-food exclusion. Celestial Magnets immediate collection to inventory/Repository, full destination drops at feet on 10-tick interval per prior design.
- Lootbag has Locked Temple Lootbag and Unlocked World Drop Cache, latter no stack limit but unique-item cap. Within six-block radius player drops bundle, pickup unpacks; overflow routed to cache without loss. Accessibility `dropPhysicalItems` toggle and celestialwaters/celestialskies, first-person player model toggles; Field Guide Accessibility always available, DEBUG only OP per prior design; command consolidation still a verification item. RNG curse subtraction never reduces occupied stack below one; boss shulker reward direct injection into locked bag with auto-claim extraction (prior pass, not singleton guarantee).
- Reef.IO wired Dashboard and wireless full scrollable exact-variant aggregation; actual counts with compact K/M format and exact hover, same existing storage controls, wireless no crafting/workstation space. Clearing crafting grid → network → World Drop Cache → player inventory; if all full retain remainder. Two physical drives per Reef, pooled +4 endpoints/+2 Reefs per legitimate Noodle-powered Conduit, exact components and owner security; preserve archived V32 channel rules. OowoO Furnace adds connected workstation, not wireless controls.
- Aquarium Cable recipe `GGG/GCG/GGG` G Glow Strip, C cyan stained glass **block**, output 4. Aquarium Block `G G/P P/GPG` G Glow Strip, P cyan stained glass **pane**, output 1. Bulk raw ore block smelting 9 ingots with 10% +1, eight normal smelt durations, one coal-equivalent; verify in actual build. KelpDrive Chest XP collection prior pass; separate old acquisition quest corrected to possession, no placement needed.

### 4.3 Baby Noodle, companions, architecture and finale

- Fetch survival acquisition/held discovery only; two-minute base cooldown scaling with amount/rarity; progression through combat/guard/tasks, medals give specialty bonus XP and Registry diploma displays level. `/hey "name" come` 60-second cooldown, spaces quoted correctly. Active companion passive regen, ownership and recall/summon persistence protected. New Academy talents and unified fetch still untested; Driller, Gill Knowledge, Green Flippers specs retained in Appendix B. No claim that past Academy UI pass certifies new talents.
- Allfather stable head anchor using Above All ride logic, no sliding, heading follows player look; true mount collision lands immediately into grounded walking. Four independent horn-rooted curved lasers inherit weapon effects, default Netherite Sword. Allfather mount retest outstanding. Preserve previous taming, companion models and existing six-throne palace. AxoCthulu no Megolotls in waves, rings 1→4, final 240 HP / Cosmic Trident only / max 24 HP per hit, tentacles offensive not invulnerability shields. Do not confuse Fallen Wrath Sanctum with AxoCthulu.
- Keep 18 physical paintings (17 3×3, one 5×3, thickness 3/16, light 15 across footprint), original diary art and full redraw/finale placement/reward work as remaining where not verified. Chiseled shapes legacy IDs retained but hidden/recipes disabled; preserve all eight exact portrait blocks. Cosmic Sand silver-white; Celestial Sand golden (1 Cosmic Sand + Stardust → 8), glass lavender/cyan/gold (Celestial/Abyssal/Cosmic), light 10. Cosmic plant growth restricted to Cosmic Sand, manual placement/support/bone meal exceptions, potted Hibiscus, Lunar Blossom, coral/vines/moss/moth particles. Architectural assets broadly passed, not blanket all-shape/MP/final art acceptance. Deterministic worldgen and Cosmic ecosystem remain carryover tests. Palace finale, reward placement and final release not yet certified.

## 5. Current 123-quest progression catalog — authoritative actual saved IDs and display order

The tables below are extracted directly from `QuestCatalog.java` in the refinement overlay, not guessed from chapter order. Chapter totals: 42 + 29 + 41 + 11 = 123. IDs 0–120 unchanged; 121 Rivet, 122 U8 Abyssal Gills. Source uses two 64-bit flag words; capacity 128, five free IDs (123–127). Plan scalable save/network storage before crossing the limit; do not renumber or reset older completion flags. First 57 quests previously reported working; user reported 121 roadmap pass, not exhaustive testing of every operation edge case.

**Trigger authority:** ID 57 KelpDrive Chest = acquisition, not placement. ID 86 Molten Glass in a Mold = acquisition (now shapeless recipe); not anvil event. ID 46 full Axolite armor challenge toast. IDs 63–66 cache-opening milestones, ID 67 real Fallen Wrath victory plus safe extraction; ID 76 Temple Lootbag claim, including auto-claim, not World Drop Cache. ID 122 solely acquiring U8 Abyssal Gills (including stored/equipped), **no separate membrane collection count**. Rivet acquired at ID 121. Some processing quests currently use acquisition-based fallback; preserve exact user requirements for later event audit. Source ID 43 title lacks final period from user-authored “Nah Nah. Run it back.”; recorded verbatim from source below, minor text discrepancy pending if desired, not silently changed in code.

### Chapter 1 — Introduction (19)

| Saved ID | Requirement (current catalog) | Title quip (current catalog) |
|---:|---|---|
| 0 | Join the world with the mod in it | Welcome To The Temple! |
| 1 | Open the Field Guide for the first time | A First Glance |
| 2 | Open the starter bundle | OOO! A Goodie Bag? |
| 3 | Open the repository for the first time | Wait... I got pockets? |
| 4 | Open the Celestial Quick Access Wheel for the first time | Waaait a minute. this a wheel. |
| 5 | Open HUD Module gui for the first time | Ooo fancy stuff. |
| 6 | Right Click the Abyssal Charm | AAH! A NOODLE! |
| 7 | Tame and Name your first Abyssal Axolotl with an abyssal moai | Awww its a baby noodle! |
| 8 | Open the Book of Axoluthu for the first time | Wait. Why is all this empty? |
| 9 | Get your first training medal | Baby Noodle Academy Is in Session |
| 10 | First protection of an abyssal axolotl | You my hewo |
| 11 | Complete your first fetch | Who's a Gud noodle? |
| 12 | insert a crafting table into the hud and craft in the repository gui | Wait... does this mean i dont have to place it always? |
| 13 | have an abyssal axolotl cure your bends | Now you a noodle medic? |
| 14 | catch your first axolotl in a bucket | You're My Friend Now |
| 15 | Craft and equip a Companion Registry | All my friends in one place |
| 44 | seek out and obtain a Heart of the Sea | The Seas.. i feel its heartbeat |
| 45 | Craft a strange diary with a book and a heart of the seas | Should i be reading this?? |
| 57 | Obtain a KelpDrive Chest | No more hopper spaghetti |

### Chapter 1 — Branch 1: The Sushi Cuisine Adventure Begins (10)

| Saved ID | Requirement (current catalog) | Title quip (current catalog) |
|---:|---|---|
| 16 | punch vegetation until you Obtain Rice Grains | This looks sus |
| 17 | shuck your first Rice grain | Ooo. now to cook this |
| 18 | make an uncooked rice bowl and cook it | Yummi rice |
| 19 | craft a saltwater bucket and smelt it | Hmm.. this salt tastes funni. |
| 20 | get your first koji | wait. now this sus thing too? |
| 21 | Make a fillet knife | Careful. this is sharp and fragile |
| 22 | make a meat tenderizer | Bonk |
| 23 | make your first fillet | Ooo.. now we getting somewhere |
| 24 | make your first Sushi Rice | hehe. balls. |
| 25 | make your first tropical fish sushi | An Axolotl's simplest meal. |

### Chapter 1 — Branch 2: The Axolite Adventure Begins (13)

| Saved ID | Requirement (current catalog) | Title quip (current catalog) |
|---:|---|---|
| 26 | Craft/gain a golden pickaxe | Finally... This thing has a purpose. |
| 27 | Gain your first raw axolite dust | Wait. this aint the right ore... |
| 28 | Process and get your first refined axolite dust | Huh? wasn't this pink before? |
| 29 | craft your first axolite ingot | This an ingot or a fish tank? |
| 30 | upgrade your iron armor into axolite | This is great. but could be greater |
| 46 | Get a full set of axolite armor | One With the Seas |
| 31 | get an axolite pickaxe | ooo fancy iron pick |
| 32 | get an upgraded axolite pickaxe | wait. this better now? |
| 33 | get an enhanced axolite pickaxe | aight. no way this has more |
| 47 | make a axolite prong | Fork? |
| 48 | make a axolite handle | hmm. fancy stick |
| 49 | make a axolite pommel | ooo shiny |
| 50 | Combine all three trident parts to craft the Axolite Trident | The Treasure of the Seas |

### Chapter 2 — The Shallows (10)

| Saved ID | Requirement (current catalog) | Title quip (current catalog) |
|---:|---|---|
| 34 | locate your first lore block and right click it | Oops... i think i broke it. |
| 35 | Find your first Shallows Portal structure | Hmm. this seems suspicious |
| 36 | Right click and enter the Shallows | Wait QwQ I wasn't ready yet! |
| 37 | Kill your first sentinel | HOW IS THIS ON EASY MODE |
| 38 | Get your first Ominous Trap Stone | Hmm. this guy dropped this... |
| 39 | Successfully find the Shallows Exit and exit safely | "HOW IS THIS EASY ANYONE?? HELLO?" |
| 40 | Crack your first trap stone in a stonecutter and open it | Ooo. Treasure... maybe i should try again |
| 41 | combine 8 of 1 trap stone to upgrade it | wait. does this make it better? |
| 42 | Open a cracked tier 2 or higher | Les go gambling! |
| 43 | Die in a dungeon for the first time | Nah Nah. Run it back |

### Chapter 2 — Branch 1: The Upgrading Path (7)

| Saved ID | Requirement (current catalog) | Title quip (current catalog) |
|---:|---|---|
| 51 | obtain cosmic essence | This.. seems wrong.. but its shiny |
| 52 | Craft/obtain a celestial anvil | Reality Bends for the Stars |
| 58 | Craft/obtain a celestial enchanter | Powered through the stars |
| 53 | upgrade any valid gear to U1 | Wait. I thought there wasn't any more than this |
| 54 | Upgrade any valid gear to U8 | Oh my flippers hurt with how much it took |
| 55 | wear a full set of U8 armor | At what cost.. does style be too much.. |
| 56 | equip a celestial anvil as a module | Kelp? Bleh.. just XP balls. |

### Chapter 2 — Branch 2: The Temple Begins (12)

| Saved ID | Requirement (current catalog) | Title quip (current catalog) |
|---:|---|---|
| 59 | Craft an Axolite Compass | Now to find where to go.. |
| 60 | Discover a Temple | Why so tall o-o? |
| 61 | Climb to the summit and click the emerald | Ooo Sparkly green boi.. |
| 62 | Enter the Temple of the Axolotl | Wait... this is so much bigger o-o |
| 63 | Open the first loot-to-layer Celestial Caches | Yaay treasureee! |
| 64 | Open the second loot-to-layer Celestial Caches | Oh boi... that last level was so tough.. |
| 65 | Open the third loot-to-layer Celestial Caches | groaaan... this is painful.. is this the end yet? |
| 66 | Open the loot-to-sanctum Celestial Caches | why the music change? |
| 67 | Defeat Fallen Wrath and extract safely | HE MUNCHED ME.. HOW DARE HE! |
| 68 | Die in a Temple and get ejected | Nooo.. now i need to find another one :( |
| 76 | Claim your first Lootbag | after All that... finally. i got it.. |
| 77 | Get a shard of divinity | Wait... this was in my pocket? |

### Chapter 3 — The Watergate (7)

| Saved ID | Requirement (current catalog) | Title quip (current catalog) |
|---:|---|---|
| 69 | Obtain The Cosmic and the Seas disc | The Cosmic and the Seas... now to play it somewhere special |
| 70 | Obtain and equip a pressure gauge | Oh. this would have been handier for swimming |
| 71 | Obtain and equip a pair of gills | An axolotl's statement is so true to fashion |
| 72 | Discover Merolotl Ruins | Atlantis? Wha happened? |
| 73 | Insert The Cosmic and the Seas disc at the Watergate | The Sea... She calls to me... |
| 74 | Enter the Ethereal Abyss | A sea of stars, or starry seas? |
| 75 | Use the extraction anchor once | Country Gillsss... Take me hooome... |

### Chapter 3 — Branch 1: Glass and Metals (20)

| Saved ID | Requirement (current catalog) | Title quip (current catalog) |
|---:|---|---|
| 78 | Make/Obtain a Handheld Hydraulic Press | Grip Strength Check :3 |
| 79 | Make Reinforced Iron Plating | Four into Two... |
| 80 | Make Malleable Sheetmetal | Plate and a plate and a plate and a plate again |
| 81 | Make a Scalding Plate | Watch your flippers. it is hot |
| 82 | Press an Axolite ingot and make an axolite plating | Hmmm this aint the same as regular plating... |
| 83 | Make an Annealing Kiln | Cool down your flippers |
| 84 | Blast sand to make it molten | Whoops.. Shoulda used a furnace... |
| 85 | Craft your first glass mold | Maybe this'll help with the hot stuff |
| 86 | Acquire Molten Glass in a Mold (acquisition, not anvil operation) | Yay its holdin the hot goo. |
| 87 | Cool down the Molten Glass into Pressure treated Acrylic | I thought we were making glass... |
| 88 | Make some metal rods | Metal Sticks |
| 89 | Make some springs | Sproinngggg |
| 90 | make a boom truss | Im a little crane arm, short and stout |
| 91 | make a machining block | The heart of the machines |
| 92 | make some washers | Get some space, ya flipper... |
| 93 | make some metal gears | Nom nom nom. teeth on a wheel |
| 94 | make a bolt | Not the fast kind... |
| 121 | Make a rivet | Brattatatata |
| 95 | Make a crane hook | Hook, Line, and Crafter.... |
| 96 | Make a shipyard crane | One Flippering Big Crafting Table.... |

### Chapter 3 — Branch 2: Advanced Sushi Cuisine (14)

| Saved ID | Requirement (current catalog) | Title quip (current catalog) |
|---:|---|---|
| 97 | Make golden paper | Bougie foil |
| 98 | Make Golden Tropical Fish Sushi | It has gold on it. it has to be better. |
| 99 | Make/obtain Axolotl's Dream Sushi | Its so dreamy... |
| 100 | Make/obtain Axolotl's Oasis Sushi | An axolotl's wagyu |
| 101 | Make a bento box (triggerable by either making Dream bento or oasis bento) | Im gonna pack this to-go |
| 102 | Make a White Axolotl Trophy | The Power of a Dream |
| 103 | Make a Black Axolotl Trophy | The Power of Serenity |
| 104 | Make a Yang Singularity | Death is not the end... but only the beginning |
| 105 | Make a Yin Singularity | The power of the Cosmos... in my flippers. |
| 106 | Craft the Ring of the One | Half awake.. Half Asleep... Something Slumbers Deep Within |
| 107 | Craft the Cosmic Enchanter | From Celestials.. to Untapped Cosmos... |
| 108 | Acquire Supernova on the Ring of the One | Star Blasting the Unbreakable |
| 109 | Right click bedrock with a Supernova | Wait. this might be possible |
| 110 | Acquire your first bedrock | The Power of the Unbreakable... Its only the beginning |

### Chapter 4 — The Abyss (11)

| Saved ID | Requirement (current catalog) | Title quip (current catalog) |
|---:|---|---|
| 111 | Craft a cockpit glass | I wanna see... |
| 112 | Craft your first air jet thruster | Bubble Power |
| 113 | Craft a tail rudder | gotta keep my tail fins pretty |
| 114 | Craft a shorkolotl cockpit | a seat just for me~ |
| 115 | Craft your first flipper stabilizer | flippers up! |
| 116 | Craft a shorkolotl hull | a hug in a metal glowy thingie |
| 117 | Craft a shorkolotl tail | now i can swim! |
| 118 | Craft some glow strips | Get some neon underglows in here |
| 119 | Assemble the Shorkolotl-100 | Varoom.. or.. Glub Glub Blub... |
| 120 | Descend into the Lower Abyss | Beware of what goes bump in the dark... |
| 122 | Acquire U8 Abyssal Gills | Five more minutes daaad! Im Explorriiing |

## 6. Reconciled playtest ledger

### 6.1 Initial Limbo — historical result, before refinement

28 entries: **16 Pass / 12 Review / 0 Untested**, all tested or reviewed; L-04 reopened after initial pass. Preserve the passed results as historical evidence, not the current refinement acceptance.

| ID | Result | Detail / disposition |
|---|---|---|
| A-01 | Review | Alternate armor recipe works; U8 preview and enchant inheritance missing → R-02. |
| A-02 | Pass | Cosmic Enchanter. |
| A-03 | Pass | Cosmic enchantment availability. |
| A-04 | Pass | Vanilla anvil JEI; intentionally replaced by R-07. |
| A-05 | Pass | 121 quests; expansion R-17. |
| A-06 | Pass | Aquarium Cable. |
| A-07 | Pass | Aquarium Block. |
| A-08 | Pass | KelpDrive Chest acquisition. |
| A-09 | Review | Above-water Promise beam X-ray; deferred. |
| A-10 | Review | Relog health still lost, seven rice bowls → R-03. |
| A-11 | Pass | Alchemical immunity. |
| A-12 | Pass | Gills U1–U8. |
| A-13 | Review | Starry water missing → R-05. |
| A-14 | Review | Actual Treedome chest requested → R-11. |
| A-15 | Review | Two blank accessibility labels → R-04. |
| A-16 | Review | Renderer unknown; starry water absent → R-05. |
| A-17 | Pass | Unified Reef.IO. |
| A-18 | Pass | Aggregate quantities. |
| A-19 | Pass | Crafting grid clearing. |
| A-20 | Pass | Last-item curse protection. |
| A-21 | Review | Replace chat/claim trigger with wall-eye lamps → R-12. |
| L-01 | Review | Loading freeze, ocean traversal → R-13/R-15. |
| L-02 | Pass | Sequential trials, navigation and timer. |
| L-03 | Pass | Three puzzles. |
| L-04 | Review | Initially passed, reopened due to impossible scaled zombie → R-16. |
| L-05 | Review | Pre-decay equipment restoration works; post-decay items dumped to inventory → R-14. |
| L-06 | Pass | One-shot Temple redemption. |
| L-07 | Review | No specific new defect identified; persistence/anti-exploit retest still needed. |

### 6.2 Country Gills — updated 27-entry reconciliation

Previously 15 Pass / 2 Review / 10 Untested. A-08 now passes and closes F-19's acquisition issue; F-02 and G-15 newly passed; F-03 superseded by Limbo. Result: **18 Pass / 1 Review (deferred) / 7 Untested / 1 Superseded**. This is a cross-docket reconciliation, not 18 new tests; overlapping A/R entries are not added as unique features.

**Protected passes:** G-01 compiler warnings (historical), G-03 Ring U1–U8, G-14 panes, G-20 harvesting/cobwebs, G-23 boss rewards, G-24 lore altar NBT, G-25 Reef.IO connectivity, Q-01 docs, Q-05 Pantry, Q-06 sorting, Q-07 U suffixes, Q-08 bundle overflow, F-01 KelpDrive XP, F-02 Celestial Enchanter legacy, F-14 Compass, F-18 Eldritch Promise, F-19 acquisition, G-15 architectural assets.

**Review/deferred:** G-21 Promise water X-ray. **Superseded:** F-03 Spirit Walker standalone death system; Limbo now owns this progression (not falsely marked pass).

| ID | Outstanding carryover | Status | Focus |
|---|---|---|---|
| G-07 | Unified fetch eligibility | Untested | Chat, commands, autocomplete, whitelist/discovery, cooldown and quantity restrictions. |
| G-16 | Allfather mounting | Untested | Head seat, turns, flight, collision landing, Above All parity. |
| F-05 | Driller | Untested | Mining beam, veins, Fortune, smelting, synergies, routing, performance. |
| F-06 | Gill Knowledge | Untested | Recipe charges, batches, cooldown, levels and delivery. |
| F-07 | Green Flippers | Untested | Composter 9×9, crops, replant/fertilize, persistence. |
| F-12 | Cosmic ecosystem | Untested | Plants, shears, lighting, natural growth, moths. |
| F-13 | Deterministic generation | Untested | Identical seed/reset, different seed isolation, cache. |
| PT-01 | Baby Noodle Academy new talents | Untested | Acquisition, activation, progression, persistence, recall/resummon. |

Additional earlier protected completions: preserve the original 13 (G-02/05/06/08/10/11/12/13/17/18/19, F-08/10) plus subsequently confirmed G-04 rice overflow, G-09 shoreline, G-22 armor piercing, Q-02 chiseled cleanup, Q-03 Shallows lifecycle, Q-04 scrollable tooltips, B-01–05, F-04 Blessing, F-09 armor display, F-11 gallery, F-15 Alchemical, F-16 Kelp Wrap, F-17 Tsunami. These are historical user-reported specific passes, not exhaustive release QA; old F/G IDs are docket-local and sometimes reused. Preserve earlier precise contracts and do not count overlapping IDs as independent current tests.

## 7. Next session acceptance order and known limits

1. Snapshot the freshly compiled V34 project and disposable test world. Confirm client launch, mixins, recipe loading and warning count. Compile pass is already user-reported; no need to reopen as compile failure unless new error occurs.
2. Priority R-02/R-03/R-04/R-05/R-08/R-09: recipes, enchant preservation, health relog, labels, water, crane and vehicle preview. Test OpenGL first; Vulkan separately, with Essential compatibility retained.
3. R-10/R-11/R-12: repeat Sanctum, Treedome new generation, all intended decorative eye lamps, normal cache progression and legitimate extraction/no boss credit. Existing rooms may need regeneration; use backups.
4. Limbo R-13–16: death/loading, aquatic travel, all three puzzles unchanged, decay and sealed recovery. Test horde at D=1,6,25,31, including ice over water, environmental kills, reconnect, no loot, Survival retry and disposable Hardcore. Test first-layer redemption and forced ejection as distinct scenarios; exact items/XP and owner isolation before risking valuable inventory.
5. R-06/R-07/R-17 and N-01: 18-block local burst plus old Eldritch paths, shapeless mold recipe, 123 quests, 36 ingots per coal, mixed inputs, full output, fuel remainder, XP, network connection and restart. Confirm no old quest flags lost.
6. Eight carryover tests in §6.2, particularly Baby Noodle Academy. Preserve prior PASS statuses unless a regression is observed.
7. Dedicated server and multiplayer (2–3 players), restart/crash safety, no loss/dupe, unauthorized access, stale entities, dimension/worldgen resets, render and performance gates. Do not claim release readiness merely because Gradle is happy.

**Outstanding implementation / design:** native Vulkan shader port; client-ready countdown handshake; true root causes of water/crane/duplicate Wrath; old Treedome/transition room migration; actual eye vs all lit lamp counts; exhaustive Limbo cleanup and crash-safe cross-save transactions; possible hybrid weapon classification; persistent Blue Ice growth; furnace final recipe/fuel/XP values and direct transfer/hopper support; missing ordinary/Celestial enchanted book loot; future quest flag expansion; broader Palace finale and multiplayer acceptance. A-09 remains intentionally deferred. No further source patch made for this roadmap.

## 8. Evidence appendix index

Appendix A is the entire original uploaded November 30 V33 document, unmodified including nested history. Appendices B–H preserve later detailed contracts, implementation records and checklists exactly as delivered; their outdated status statements are historical and are overridden by §§0–7. In particular, a manifest's original “compile unverified” remains a true historical delivery statement, whereas the latest user reports compilation succeeds. All original filenames retained in headings for traceability.



---

# Appendix A — Historical source: `Temple_of_the_Axolotl_V33_Master_Roadmap_Updated_2026-11-30.md`

**Preserved verbatim.** SHA-256: `887fe97d879ff63783f2bb36b28beebba6d3a9507b53da791e632bd2be38d243`. Current V34 authority above supersedes conflicts.

# Temple of the Axolotl — V33: The Celestial Renaissance

**Updated master roadmap — November 30, 2026 (Eastern; session may cross December 1 UTC)**

**Authority:** This new front section supersedes conflicting historical decisions/status below. The complete November 29 roadmap is retained verbatim after this update, including all nested historical appendices. V33 is a development milestone, not a shipped release. Current baseline is the user's integrated Cosmic Green project; do not replay older overlays indiscriminately.

## NEW-1. 0.2.0 Alpha progression tree — active documentation

42 checkpoints: Chapter 1 introduction (16), Sushi branch (10), Axolite branch (8), Chapter 2 first third (8). User-authored requirements and quips are preserved verbatim. IDs and technical trigger descriptions are proposed implementation contracts, not registered code or verified existing event names. Order is the documented playthrough order, not a locked dependency graph. Rewards, exact prerequisites, recipe gates, migration/backfill and remaining chapters are pending. No quest implementation is claimed. Use persistent per-player one-time completion, server-authoritative successful gameplay events; client-only UI opens require a validated owner event. Track compound requirements separately; avoid granting on failed actions or repeated packets. Survival/Creative eligibility for quests generally is pending (fetch discovery is explicitly Survival-only). Preserve technical hidden advancements until migration is designed.

### Chapter 1 — Introduction

| ID | Requirement | Exact quest title | Proposed trigger |
|---|---|---|---|
| I-01 | Join the world with the mod in it | Welcome To The Temple! | First successful server player join with mod active |
| I-02 | Open the Field Guide for the first time | A First Glance | Successful Field Guide open |
| I-03 | Open the starter bundle | OOO! A Goodie Bag? | Successful starter bundle opening |
| I-04 | Open the repository for the first time | Wait... I got pockets? | Repository screen successfully opened |
| I-05 | Open the Celestial Quick Access Wheel for the first time | Waaait a minute. this a wheel. | Client wheel open, validated player event |
| I-06 | Open HUD Module gui for the first time | Ooo fancy stuff. | HUD Module GUI open, validated player event |
| I-07 | Right Click the Abyssal Charm | AAH! A NOODLE! | Successful charm use |
| I-08 | Tame and Name your first Abyssal Axolotl with an abyssal moai | Awww its a baby noodle! | Owned noodle successfully tamed using moai and named; both conditions required |
| I-09 | Open the Book of Axoluthu for the first time | Wait. Why is all this empty? | Successful book open |
| I-10 | Get your first training medal | Baby Noodle Academy Is in Session | Training Medal acquired |
| I-11 | First protection of an abyssal axolotl | You my hewo | First successful owner-protection action by owned noodle |
| I-12 | Complete your first fetch | Who's a Gud noodle? | Successful fetch delivery to owner |
| I-13 | insert a crafting table into the hud and craft in the repository gui | Wait... does this mean i dont have to place it always? | Crafting table module installed AND successful Repository craft |
| I-14 | have an abyssal axolotl cure your bends | Now you a noodle medic? | Owned noodle successfully removes owner's bends effect |
| I-15 | catch your first axolotl in a bucket | You're My Friend Now | Successful axolotl bucket capture |
| I-16 | Craft and equip a Companion Registry | All my friends in one place | Registry crafted AND equipped |

### Chapter 1 — Branch 1: The Sushi Cuisine Adventure Begins

| ID | Requirement | Exact quest title | Proposed trigger |
|---|---|---|---|
| S-01 | Obtain Rice Grains | This looks sus | Rice Grains acquired |
| S-02 | shuck your first Rice grain | Ooo. now to cook this | Successful rice shucking |
| S-03 | make an uncooked rice bowl and cook it | Yummi rice | Uncooked bowl crafted AND cooked rice output obtained |
| S-04 | craft a saltwater bucket and smelt it | Hmm.. this salt tastes funni. | Saltwater bucket crafted AND its smelting output obtained |
| S-05 | get your first koji | wait. now this sus thing too? | Koji acquired |
| S-06 | Make a fillet knife | Careful. this is sharp and fragile | Fillet knife crafted |
| S-07 | make a meat tenderizer | Bonk | Meat tenderizer crafted |
| S-08 | make your first fillet | Ooo.. now we getting somewhere | Successful fillet preparation |
| S-09 | make your first Sushi Rice | hehe. balls. | Sushi Rice prepared |
| S-10 | make your first tropical fish sushi | An Axolotl's simplest meal. | Tropical fish sushi prepared |

### Chapter 1 — Branch 2: The Axolite Adventure Begins

| ID | Requirement | Exact quest title | Proposed trigger |
|---|---|---|---|
| A-01 | Craft/gain a golden pickaxe | Finally... This thing has a purpose. | Golden Pickaxe acquired; existing Easter egg repair required |
| A-02 | Gain your first raw axolite dust | Wait. this aint the right ore... | Raw Axolite Dust acquired |
| A-03 | Process and get your first refined axolite dust | Huh? wasn't this pink before? | Refining completed and Refined Axolite Dust obtained |
| A-04 | craft your first axolite ingot | This an ingot or a fish tank? | Axolite Ingot crafted |
| A-05 | upgrade your iron armor into axolite | This is great. but could be greater | Successful iron-to-Axolite armor upgrade; piece versus full set pending |
| A-06 | get an axolite pickaxe | ooo fancy iron pick | Axolite Pickaxe acquired |
| A-07 | get an upgraded axolite pickaxe | wait. this better now? | Upgraded Axolite Pickaxe acquired |
| A-08 | get an enhanced axolite pickaxe | aight. no way this has more | Enhanced Axolite Pickaxe acquired |

### Chapter 2 — The Shallows (first third)

| ID | Requirement | Exact quest title | Proposed trigger |
|---|---|---|---|
| H-01 | locate your first lore block and right click it | Oops... i think i broke it. | Successful lore block interaction; whether new fragment required pending |
| H-02 | Find your first Shallows Portal structure | Hmm. this seems suspicious | First verified discovery of portal structure; detection radius pending |
| H-03 | Right click and enter the Shallows | Wait QwQ I wasn't ready yet! | Successful Shallows entry via portal |
| H-04 | Kill your first sentinel | HOW IS THIS ON EASY MODE | First credited Sentinel kill |
| H-05 | Get your first Ominous Trap Stone | Hmm. this guy dropped this... | Ominous Trap Stone acquired |
| H-06 | Successfully find the Shallows Exit and exit safely | "HOW IS THIS EASY ANYONE?? HELLO?" | Successful exit via intended Shallows exit, not arbitrary teleport |
| H-07 | Crack your first trap stone in a stonecutter and open it | Ooo. Treasure... maybe i should try again | Stonecutter cracking AND successful opening of cracked stone |
| H-08 | combine 8 of 1 trap stone to upgrade it | wait. does this make it better? | Successful upgrade recipe using eight matching trap stones |

## NEW-2. Survival repair docket — 20 open entries

All entries below are pending implementation; observations are user-reported. Four compiler warnings are counted as four gremlins, not four independent root causes. Prioritize profiling and progression blockers before resuming extended playtesting. Deliver changed/new files only, relative paths preserved, with tests and explicit migration instructions.

### Gremlins (13)

- GREMLIN-01 / DEP-01: CosmicGardenPlants.java:91 deprecated hasChunkAt(BlockPos). Replace with supported loaded-chunk check without forcing loads.
- GREMLIN-02 / DEP-02: PalaceCanvasBlock.java:62 same warning; preserve delayed validation of unloaded footprint.
- GREMLIN-03 / DEP-03: PalacePaintingItem.java:23 placement-position hasChunkAt warning; preserve safe placement rejection.
- GREMLIN-04 / DEP-04: PalacePaintingItem.java:23 backing-position hasChunkAt warning; preserve support validation.
- GREMLIN-05: All swimming custom mobs struggle to exit water. Repair shore pathfinding and aquatic/land navigation transitions; test accessible banks and resumed walking.
- GREMLIN-06: /hey autocomplete inserts every companion name with surrounding quotes, including single-word names; escape embedded quotes, avoid doubled quotes, retain existing unquoted single-word support across applicable commands.
- GREMLIN-07: JEI recognizes Repository crafting GUI but transfers no ingredients from inventory or Repository. Restore mixed-source recipe fill, normal/bulk transfer and exact item conservation; check EMI too. Recognition PASS, transfer FAIL.
- GREMLIN-08: Fetch requests cause intermittent stutter. Profile searches, chunk loading, pathfinding and server tick work; bound/stagger expensive operations without changing correctness.
- GREMLIN-09: Acquiring Golden Pickaxe did not trigger existing Easter egg. Repair acquisition trigger and original presentation; coordinate with A-01 quest without double rewards.
- GREMLIN-10: Broader Baby Noodle AI performance audit; normal thinking also causes lag spikes. Profile goals, target scans, pathfinding, redundant tick work, multiple active noodles; preserve responsiveness and ownership. Related to but broader than 08.
- GREMLIN-11: First-person model rendering FPS audit. Profile custom held items, hands, armor, GeckoLib, emissive passes, Promise tentacles, allocations and invisible geometry; compare identical first/third-person views, standard/Vulkan. Preserve visual quality and animations. Thermal throttling confounds measurement; no confirmed code root cause.
- GREMLIN-12: Pressure shreds player in shallow underground puddles (reported Y -56). Restrict pressure to valid aquatic environments/designated underwater dimensions, not caves/aquifers/flooded tunnels. Biome alone insufficient beneath oceans; actual connected water depth rather than absolute elevation. Preserve intended ocean/Abyss mechanics; exact environment detection pending.
- GREMLIN-13: Golden Pickaxe failed to harvest naturally generated Deepslate Axolite Ore. Both regular/deepslate ore must yield drops exclusively with Golden Pickaxe; preserve Fortune/Silk Touch behavior on valid tool. Audit tier tags, custom restrictions and loot conditions; cause unconfirmed. Other pickaxes must not yield Axolite drops.

### Balancing (3)

- BALANCE-01 — Noodle XP/levels: persistent individual XP and level displayed on existing Registry Diplomas, alongside medal slots. Earn XP through meaningful combat, active guarding, exploration and successful tasks/commands including fetch. Medal-specific successful actions earn bonus XP (Berserker combat, Tank damage absorption, Prospector bonus gathering, Ghost specialized fetch, Demi constituent specialties are proposed examples). Higher levels unlock greater resource variety and quantities. No command spam, cancelled/failed tasks or idle/docked/AFK farming; exact eligibility, XP curve, cap, thresholds and multipliers pending. Persist through Recall/Summon/Revive, dimension changes and restart. Medals remain specializations, not replacements for experience.
- BALANCE-02 — Fetch cooldown: base minimum 120 seconds, increasing with rarity and requested amount. Per noodle across item types; start on successful delivery, show remaining time, persist across lifecycle/relog. Exact scaling pending. Enforce server-side alongside level and quantity caps; prevent concurrent requests bypassing limits.
- BALANCE-03 — Survival-only owner discovery: only resources personally acquired/held in Survival count; Creative/Spectator acquisitions and JEI browsing do not. Persistent per-player discovery shared by their noodles. Require discovered item + required level + permitted amount + expired cooldown; filter autocomplete accordingly. Acquisition edge cases (e.g. mode switching with existing inventory) require explicit handling; do not unlock merely by switching mode.

### QoL (4)

- QoL-01 — Natural regeneration: all tamed Registry companions while summoned and out of combat, including peaceful sitting/following/guarding/docking. Approved 1 HP per 5 seconds after 10 seconds out of combat; pause immediately in combat, cap at max HP, no recalled/dead regeneration.
- QoL-02 — /hey "name" come: owner-only safe emergency teleport near owner for summoned companions, 60-second cooldown per companion; show remaining cooldown, no consumption on failed teleport, preserve health/equipment/inventory/mode. Same-dimension restriction proposed, not explicitly approved; avoid bypassing Recall/Summon. Persist cooldown against relog bypass.
- QoL-03 — Bulk raw ore smelting: raw iron/gold/copper blocks produce 9 individual ingots (90%) or 10 (10%). Eight normal smelt durations per block: furnace 1600 ticks (80 s), blast furnace 800 ticks (40 s); one coal-equivalent fuel per block. Hopper compatibility; roll bonus once per completed operation, safe output capacity and no loss/dupe. Verify blast-furnace fuel accounting and alternate fuels rather than assuming recipe JSON alone implements exact behavior.
- QoL-04 — Treasure-only mod items: JEI information pages enumerate every actual loot source, dimension/biome/structure and special acquisition conditions; audit registered loot tables, equivalent EMI support where possible. Do not invent locations or imply a craftable path for treasure-only items.

## NEW-3. November 30 development reconciliation

### Session evidence

- Cosmic Green Subdocket 01 compile reported successful, then consolidated patch delivered. Latest integrated compileJava completed with four deprecation warnings listed above; no compile error reported. Survival client launched and played. Dedicated server, full Gradle task suite and multiplayer not certified.
- Natural Deepslate Axolite Ore generation PASS; Golden Pickaxe harvesting FAIL; Golden Pickaxe Easter egg FAIL. JEI GUI recognition PASS / autofill FAIL. Fetch delivers resources but balance FAIL (reported 99 raw iron, 100 diamonds, 100 gunpowder, 100 glowstone; instant full diamond gear). Fetch/AI stutter, first-person FPS struggle, water-exit AI and puddle pressure reported. No root cause proven.
- Playthrough stopped due to user-reported thermal throttling. Vanilla cave ambience scare is not a mod defect; accidental anvil instead of smithing table is not a bug. Chapter 1 and first third of Chapter 2 documented, not blanket gameplay acceptance. Remaining gameplay untested in this run. Keep future chat checklists compact.
- Historical eight corrective passes retained: Pearl z-fighting, stair orientations, golden Celestial Sand blockset, eight emblems, pearly Essence gradients, Repository icon, Seed Two symmetry/grounds, compatibility (specific prior observations only; not full Vulkan certification).
- Current patch supersedes older 3x2 Diary painting sizes and entity-based placement: 17 physical 3x3 canvases plus one 5x3, 3/16 thickness, light 15 throughout. Golden Cosmic Glass is additional to prior 19 glass bases; Celestial Glass remains lavender, Abyssal Glass cyan. Chiseled shapes hidden/recipes disabled, legacy IDs retained; not fully unregistered. Existing full chiseled blocks and palace preserved. Quest painting rewards/placement tracking and finale remain deferred; quest documentation itself is now active.
- Preserve existing V32 two-drive-per-Reef and pooled network rules, not older six-drive designs. No new claims of Allfather, boss, armor display or multiplayer acceptance today.

### Current artifacts and source delivery evidence

- Cosmic_Green_Pre_Palace_Consolidated_Patch.zip: 1013 archive entries, 1007 source/resource files; SHA-256 `49db33315237a6f87963e2df55911e72c43be08fefb2116d7fdc9ee552dd7aec`. Includes Subdocket 01; do not overlay older versions afterward.
- Cosmic_Green_Subdocket_01_Corrective_Candidate.zip: earlier subset.
- Cosmic_Green_Painting_Preview.png: candidate art, not final redraw.

### Delivered patch README (historical delivery report, verbatim)

# Cosmic Green — Pre-Palace consolidated patch candidate

NeoForge 1.21.1 | Baseline: Checkpoint - Cosmic Green.zip

## Installation
1. Back up your project and world, particularly the handcrafted palace.
2. Extract the included `src/` directory over the matching Cosmic Green project. This bundle already includes Subdocket 01; applying it again is harmless. Do not separately overwrite this patch with the older Subdocket 01 overlay.
3. Run your usual Gradle build/runClient. The supplied checkpoint is source-only, so the later subdockets have not been type-checked against the complete Gradle project here.
4. Test in a disposable save before moving the palace to the Cosmic. Existing generated chunks retain their old terrain. New worldgen is applied on new chunks or an intentional reset. **Do not run a destructive dimension reset in your palace save without a backup.**

## Subdocket 01 — corrective candidate (included)
- User confirmed Gradle is happy with the prior Subdocket 01. Its glass model/culling changes and bark textures are carried forward. FIX-06 recipe already yields 8 Celestial Sand; no change needed.
- Standalone vanilla cyan-pane z-fighting has not been isolated or verified; unlike-shape glass interfaces need visual testing. Existing water shader untouched.
- 52 chiseled shapes kept as legacy block/item IDs for save safety; 130 associated recipes disabled and Creative inventory, JEI and EMI hiding added. Old shapes remain usable if already obtained; no destructive unregistration. Actual palace save not supplied; no migration performed. Full removal remains open. See SUBDOCKET_01_README.md for legacy IDs and baseline details.
- No original chiseled artwork, accepted full blocks, or eight passed fixes intentionally overwritten.

## Subdocket 02 — VIS-17 canvas candidate
- Existing 18 painting item IDs now place actual wall-backed multiblock canvases. 17 are 3x3 and the ScreenSaver (moonlit_axolotl_reefscape) is 5x3; all are 3/16 blocks thick, actual light level 15 at each tile. Same shape for collision and selection. Item consumed once; indexed tiles carry facing and coordinate. Placement validates all positions and backing support; removal tears down the matching footprint, and invalid orphan tiles are scheduled for validation. Pistons blocked; rotate/mirror supported in source.
- Art direction chosen for this candidate: 16 pixels per block, 48-color quantized original art, gold frame and dark mat. Wider Diary compositions are fitted without stretching or cropping. All existing originals remain in place. This is an intentional pixel-art conversion/reframing pass, **not a hand-redrawn or newly illustrated set**; the requested full artistic redesign is still open. Preview included.
- Old vanilla painting entities can remain in existing worlds; their variants are retained but no longer injected into the random painting selection tag. They are not migrated automatically. Existing recipe/item acquisition remains; palace display coordinates, quest rewards and complete ending sequence deferred per docket. No palace placement tracking hook is implemented yet.
- Runtime multiblock breaking/explosion/creative, placement protection, cross-chunk and lighting tests are still required. Third-party claim/protection mods have not been tested.

## Subdocket 03 — deterministic generation and Axovinci
- Cosmic feature uses world seed, separate stable salt, chunk coordinate random stream and continuous seed-offset terrain/vegetation functions.
- Abyss painter initializes a world-seed-specific geography and hash at server startup. Lower/upper biome assignments and lower/upper floor elevations cached per column in each chunk, CRC-checked. Cache path is `<world>/tota_generation_cache/ethereal_abyss_v1_<seed>/` (seed stored as salted hexadecimal). Cache sits outside reset-deleted dimension storage. Misses/corruption recompute. Existing landmark geography uses the same painter helpers; Abyss village placement variation receives the world seed. Existing Overworld ruin seed formula preserved.
- This caches decisions, not old blocks; painting still needs to apply those decisions. Cache speeds are not measured. Some individual legacy structure internal layout and loot routines are still coordinate-derived; full all-feature determinism is not certified. Existing already-painted chunks are not automatically migrated, so expect seams if exploring from old terrain into new terrain. Reset only with backup.

## Subdocket 04 — flora, materials, harvest
- Cosmic Glass uses existing celestial glass alpha/pattern with a golden-yellow hue, light 10, smelt Cosmic Sand. Matching horizontal/vertical stairs and slabs added using existing family geometry and recipe paths. This variant coverage was selected for parity with the two existing glass families.
- Lunar coral trio reuses existing animated geometry with original-size recolored texture atlas and separate item icons; terrestrial support and normal environmental light. Abyss originals retained. Large coral requires 2x2 full-block backing, as the source geometry does.
- Lunar Blossom has day/night OPEN blockstate and a potted form; chosen fallback in no-skylight dimensions is closed. Open/closed flower drops the same item. Scheduled and random ticks support resynchronization. No additional light.
- Potted Hibiscus internal block remains, separate BlockItem registration removed. Existing placed pots retained. If you have the obsolete standalone potted Hibiscus item in inventory, back it up/use the flower first; old item registry references are not migrated. Old unused item model resources intentionally retained to avoid destructive deletion.
- Astral Vines use vanilla Twisting Vines head/body growth and vanilla max-age shearing. Natural growth only on Cosmic Sand; climbable, bone meal elsewhere, max-age trimming prevents further growth. Break with shears for vine items. Need verify vanilla trim interaction on custom head and body paths in-game.
- Stardust Grass (short and tall), Astral Fern, Mooncap included as first-pass candidate assets for the proposed ecosystem; working names and pixel palettes chosen here. Grass natural growth only on Cosmic Sand, bone meal works on supported alternate substrates. Static plants can be placed on full supporting blocks.
- Cosmic Moss block/carpet with irregular natural patches and manual bone meal spread using an explicit replaceable tag. Eligible blocks include basic natural terrain materials, not sandstone/glass/machinery/containers. Like vanilla moss, eligible player-placed stone/dirt can also be replaced; do not bone meal on a valuable eligible stone floor. Cosmic Moss is NOT added to automatic plant-growth substrates; manual moss bone meal may decorate its surface with plants. No added block light.
- Shears loot for new grasses, fern and vines; flower/coral/moss/mushrooms also yield corresponding plant items without requiring shears. Existing leaves already support shears. Double-plant loot restricted to lower half to follow vanilla convention; verify upper-half harvest in-game. Hibiscus and potted Hibiscus no longer emit light, in line with the approved natural-light rules. Existing Lunawood, Cosmic/Celestial Sand family and Blossom sparkles retained as in checkpoint.

## Subdocket 05 — ecological integration
- Five provisional seed-noise vegetation regions, with stronger undulations, crater rims, planted craters, trees, moss patches, coral, grasses, ferns, mushrooms, vines and flowers. Safe arrival area preserved. Existing sky, gravity, Watergate and palace builder unchanged. First-pass density/region thresholds need visual tuning.
- Client-only lunar moth particles: 4 pixel sprite wing frames, sparse nearby ambient spawning in Cosmic, several tints, no entities or extra lights. Coral-specific density boost not added; base distribution is dimension-wide.

## Subdocket 06 — test checklist
- Clean Gradle build, then datapack/registry load and item/creative tabs; verify JEI/EMI legacy hiding and no new chiseled shape recipes.
- Isolated cyan panes, connections and glass shapes under Vulkan and regular renderer; bark visual test.
- Place all 18 paintings on flat wall, in all 4 rotations, at chunk boundaries; check 3/16 collision and light on all 9/15 cells. Try blocked footprint, break center/edge/backing wall, Creative, explosion, piston, save/reload and two-player placement/removal. Compare preview artwork with intended scenes; approve or request true redraws.
- Check Lunar Blossom at day/night/time changes in pots and on full blocks; Hibiscus pot interaction and tall flowers harvested from either half.
- Shears drops for every new plant; vine trimming and persistence, bone meal on sandstone/wood/glass, no auto-growth off Cosmic Sand. Moss spread only eligible material; confirm light behavior and full-block supports.
- New worlds with same seed should match selected coordinates regardless of chunk order; compare different seed. Check Cosmic biome-like vegetation and safe spawn; reset Abyss in disposable copy, verify cache persists and map matches; profile timings, confirm existing structures and client sync. Test multiplayer and Vulkan.
- Full Gradle compile and playtest not done here. Static verification report included; no claims of full acceptance or feature completion.


### Static verification report (verbatim)

# Static verification report

- Baseline: Checkpoint - Cosmic Green.zip, SHA-256 de390a4e73656c3536fdfabea42ad8a87f8ef8a6c203af7470b3666cc41a3b68
- Changed/new source files: 1007 (513 new, 494 modified).
- Java syntax parse with JDK 21: 22 source files, 0 parser errors. This is NOT Gradle compilation or type checking.
- JSON parse: 776 changed JSON files, 0 failures.
- PNG decode: 209 changed PNG files, 0 failures.
- Mod-local references from changed blockstates/models: 0 unresolved model/texture references in the merged source tree.
- Canvas geometry: 18 artworks, 168 actual footprint tiles, 3/16 thickness, all 4 rotations resolve to matching models. Extra unused column blockstates on square art have safe model fallback.
- Existing FIX-06 recipe source confirmed: celestial_sand_from_cosmic_sand_stardust.json.
- No original source paths deleted.
- ZIP CRC check performed after assembly.

Not validated: NeoForge API type checking, Gradle compilation, datapack load, collision/lighting in game, JEI/EMI runtime, dedicated server, Vulkan, seed reproducibility across actual generated chunks, cache timings, existing save migration, artwork approval. User reported Subdocket 01 compiles; this does not certify the new combined overlay.


### Original Cosmic Green requirements (verbatim; later decisions above prevail)

# Temple of the Axolotl — Cosmic Green Patch Docket
NeoForge 1.21.1 | November 30, 2026
Baseline: Checkpoint - Cosmic Green.zip (source-only archive, 12,681 entries).
Status: PREPARED REQUIREMENTS — no source changes, compilation or in-game testing performed.
Scope: active priority patch, not a replacement for the historical master roadmap. Preserve earlier accepted features.

## 1. Priority corrections
- FIX-01: Fix glass and glass-pane z-fighting (including cyan panes); diagnose geometry/layer conflicts, preserve intended transparency, connections and Vulkan compatibility.
- FIX-03: Restore proper bark textures to custom wood families; preserve plank, foliage and illumination identities.
- FIX-06: Verify existing shapeless Cosmic Sand + Stardust recipe yields 8; status unconfirmed, not a confirmed defect.
- BUILD-FIX-01: Chiseled blocks are full decorative blocks only. Remove generated horizontal slabs, stairs, vertical slabs and vertical stairs for vanilla-derived and custom chiseled blocks. Preserve full originals, emblems, throne docking and all non-chiseled shape families.

### Checkpoint evidence: BUILD-FIX-01
PalaceArchitecture.java contains 201 explicit family calls; 13 use chiseled source IDs, all requesting four new shapes (52 total). 52 matching shape blockstate files exist.
Affected source families:
- minecraft:chiseled_stone_bricks
- minecraft:chiseled_tuff
- minecraft:chiseled_tuff_bricks
- minecraft:chiseled_deepslate
- minecraft:chiseled_sandstone
- minecraft:chiseled_red_sandstone
- minecraft:chiseled_quartz_block
- minecraft:chiseled_nether_bricks
- minecraft:chiseled_polished_blackstone
- temple_of_the_axolotl:chiseled_abyssal_sandstone
- temple_of_the_axolotl:chiseled_cosmic_sandstone
- temple_of_the_axolotl:chiseled_celestial_sandstone
- temple_of_the_axolotl:chiseled_polished_emerald

Audit other registries and resource generators for additional affected entries; 52 is the verified count in this registry, not an assertion that every other registry has been audited.
Remove associated BlockItems, creative entries, recipes/stonecutting outputs, loot, models, blockstates, tags, translations and integration references. Preserve save compatibility: check placed blocks, inventories and structure templates (including the user's palace); arrange an explicit migration or legacy compatibility strategy before unregistering IDs. Exact migration policy is pending; do not silently destroy blocks or guess replacements. A changed/new-files overlay alone cannot delete existing resources: include an explicit deletion manifest or safe cleanup script when delivering the patch.

## 2. VIS-17 — Painting overhaul (P0)
- ART-FIX-01: Redesign all 11 Diary paintings as proper standalone artwork.
- ART-FIX-02: Refine the six dramatic paintings.
- ART-FIX-03: One ScreenSaver panorama, 5 wide × 3 tall.
- ART-FIX-04: All 18 paintings become physically framed decorative blocks, not painting entities. Seventeen are 3×3; all are 3/16 block thick. Total footprint 168 block positions.
- Artwork: intentionally crisp pixel art OR genuinely HD, not blurry intermediate resolution. Preserve source assets; avoid distorted compositions. Final art direction not locked.
- ART-FIX-05: Light level 15 throughout the entire physical footprint, not only at the origin.
- ART-FIX-06: Validate placement, rotation, thin collision, breaking, single-item recovery, no duplicates/orphan parts, cross-chunk behavior, persistence, multiplayer and Vulkan compatibility. Controller/footprint blocks are a proposed architecture, not a requirement.
- PAL-ART: All 18 eventually awarded throughout progression quests; designated palace placements count toward the mod ending. Correct artwork and locations tracked; not the sole ending requirement.
- Quest reward distribution and complete ending logic deferred to eventual 0.2.0 progression design. Do not gate existing acquisition on nonexistent quests. Exact coordinates, reward milestones and other ending conditions pending.

## 3. Cosmic ecosystem
COS-ECO: Replace empty, flat-looking terrain with varied elevations, crater gardens, natural vegetation regions and contrasting sparse lunar areas. Preserve existing sky, gravity, moon lighting, safe spawn and accepted Watergate behavior.
- Proposed vegetation regions: Starlit Meadows, Crater Gardens, Lunawood Groves, Blossom Woodlands, Silent Wastes. Region names/compositions and registered-biome approach not finalized.
- Preserve Lunawood and Star-Speckled Blossom trees and Hibiscus. Additional candidate plants: short/tall Stardust Grass, Astral Fern, Mooncaps (individual designs still proposed).
- FLORA-11: Lunar variants of existing three coral flora models, with distinct Cosmic textures and seed-driven clusters. Preserve Abyssal originals.
- FLORA-12: Eyeblossom-inspired flower (working name Lunar Blossom): closed by day, open at night, unique models/textures, potting, state synchronization and persistence; changes state even off Cosmic Sand. No extra block light. Timeless-dimension behavior pending.
- FLORA-13: Hibiscus is pottable through normal vanilla interactions. Keep internal potted block, remove separate obtainable BlockItem and creative entry. Preserve potted assets and standard drops. Apply to future applicable flowers.
- FLORA-14: Upward-growing Astral Vines based on Twisting Vines, distinct tip/body textures, climbable, varied-height natural clusters, bone meal. Right-click tip with shears to stunt growth, reuse vanilla trim sound/durability, persist across reload. Breaking with shears harvests vines.
- FLORA-15: All applicable new flora naturally generates and automatically grows/spreads only on Cosmic Sand. Players may plant on any full supporting block; plants stay planted, no automatic growth off Cosmic Sand. Bone meal explicitly works off Cosmic Sand where applicable. Multi-segment plants check rooted substrate. Day/night state changes are independent of substrate. Respect valid support and available space. Do not regress existing tree behavior. Cosmic Moss as additional automatic-growth substrate remains proposed, not approved.
- FLORA-16: Cosmic Moss full block and carpet; both naturally generate in patches. Bone meal converts surrounding valid terrain and spreads like vanilla moss. Dedicated replacement tag proposed; protect architecture, machines and containers. Moss-generated flora and substrate interaction must respect approved rules; exact eligibility and generation weights pending. No actual light.
- FLORA-17: All applicable Cosmic flora harvestable with shears, including grasses, ferns, flowers in both states, coral trio, vines, mushrooms, moss block/carpet and leaves. Guarantee corresponding plant drop under normal Survival; preserve other accepted harvesting methods; avoid duplicate drops for tall/multipart plants. Distinguish right-click trimming from breaking to harvest.

## 4. Glass and lighting
- Cosmic Glass: matching Abyssal and Celestial glass design, soft golden yellow, translucent, level 10, smelt Cosmic Sand (recovered specification; verify recipe and family scope). AE2-inspired visual language; preserve glass connections and avoid FIX-01 regression. Full architectural shape coverage not finalized.
- Natural actual light sources: Lunawood (existing moon-phase illumination) and Cosmic Sand block palette (existing approved light). Preserve Star-Speckled Blossom sparkle effects without adding block light. All new natural flora and moths emit no actual block light.
- Architectural exceptions: Cosmic Glass level 10; paintings level 15 across footprint.
- FAUNA-12: Dimension-wide lunar moth pixel-sprite particles, sparse, client-side, animated, noninteractive, no entity AI/collision/light. Proposed silver/lavender/cyan/occasional gold palette, 4–6 pixel sprites and more near coral; exact density/lifetime/art pending.

## 5. Deterministic worldgen and Axovinci
- WORLDGEN-01: Realm of the Cosmic AND Ethereal Abyss derive natural generation from original world seed, dimension identity and stable worldgen settings. Same seed/version/coordinates => same terrain, biome assignments, natural structures, vegetation/geology/resource placement where applicable. Different seeds vary. Avoid chunk generation order dependence. Preserve multiplayer, restarts and resets.
- WORLDGEN-02: Axovinci retains seed-specific biome painting instructions across Abyss resets to avoid redundant calculations. Proposed persistent chunk/region cache outside reset-deleted dimension storage, keyed by seed, dimension and worldgen revision; generate missing areas on demand; invalidate incompatible entries on deliberate algorithm changes. Preserve reset semantics; do not restore previous player modifications. Profile calculation vs application time; no promised speedup.
- WORLDGEN-03: Integrate seed-driven Cosmic vegetation regions and natural feature placement. Preserve established generation and dimension mechanics unless explicitly changed.

## 6. Confirmed passes — preserve
FIX-02 Pearl z-fighting; FIX-04 stair orientations; FIX-05 golden Celestial Sand blockset; FIX-07 eight chiseled emblems; FIX-08 pearly Essence gradients; FIX-09 Repository icon; FIX-10 Palace Seed Two symmetry/grounds; FIX-11 compatibility. All eight user-confirmed passes. FIX-01 and FIX-03 confirmed outstanding; FIX-06 unconfirmed.

## 7. Proposed implementation sequence
1. Priority glass/bark fixes; chiseled registration/resource cleanup with safe migration plan; verify FIX-06.
2. VIS-17 artwork and physical blocks (P0, not demoted by sequencing).
3. Deterministic worldgen foundation, Axovinci cache and shared substrate/harvesting mechanics.
4. Cosmic Glass, Lunar Coral, reactive flower, Hibiscus potting, vines and moss; remaining flora after individual design approval.
5. Vegetation regions, moth particles, density/terrain tuning.
6. Palace collection support; final display/reward/ending integration only when required layout and progression inputs are available.
7. Compile NeoForge 1.21.1, check resources/recipes/registries, test in singleplayer and multiplayer, Vulkan regression, placement/harvesting, identical-seed generation before/after resets, cache persistence and performance. Test existing world/structure compatibility before removal.

## Delivery boundary
Changed and newly added files only in a small ZIP overlay with original relative project paths. Explicit safe cleanup instructions for removed files/registrations. The uploaded baseline contains src/ only, so a standalone full Gradle build is not established by the archive alone. No implementation, migration, compile or playtest is claimed here. Earlier unresolved historical docket items remain tracked separately.


---

# Preserved November 29 V33 master roadmap (historical)

# Temple of the Axolotl — V33: The Celestial Renaissance

**MASTER ROADMAP & RECONCILED DEVELOPMENT HANDOFF**  
**Platform:** Minecraft 1.21.1 · NeoForge 21.1.x · GeckoLib 4.7.x  
**Snapshot:** Late November 29, 2026, U.S. Eastern (some generated assets/ZIPs have November 30 UTC timestamps)  
**Predecessor:** V32 Master Roadmap & Development Reconciliation, November 23, 2026  
**Development focus:** The Realm of the Cosmic and Celestial Palace finale; source-level architecture/material/painting/armor-display expansion; Allfather and AxoCthulu stabilization; Vulkan + Essential compatibility; preservation of Reef.IO, Ethereal Abyss, companions, and multiplayer gates.  
**Release interpretation:** **V33 is a master roadmap / development milestone, not a declaration of a shipped public mod version.** The November 29 crash log identifies a local `0.2.0-PRERELEASE` mod build; this roadmap does not automatically change the Gradle mod version or mark 0.2.0 released.

> **AUTHORITY / READING RULE.** Sections 0–17 are the **current V33 authority** for decisions made after November 23. They explicitly override conflicting V32, V31, and older proposals (for example Celestial Sand's former lavender color, old Reef drive counts, old Megolotl boss waves, the rejected chiseled artwork, and outdated palace layouts). **Appendix V32 reproduces the supplied November 23 roadmap verbatim** for complete historical traceability; do not promote historical design or test claims over this V33 reconciliation.

> **Evidence discipline.** A generated overlay, source-level static validation, the user's successful local Gradle build, in-game observation, and multiplayer acceptance are distinct achievements. The newest **Windows-safe Celestial Palace Expansion** was reported by the user to **compile with Gradle**. This does **not** by itself confirm all vertical shapes, paintings, connected glass, GeckoLib armor geometry, performance, worldgen, or multiplayer behavior. Never claim these passed without targeted in-game evidence.

---

## 0. Executive handoff — what V33 means

The November 24–29 stretch brought a new final-dimension/palace direction, a playable Allfather with observed taming and ridden flight, extensive decorative-resource and rendering work, the replacement of seven then eight chiseled emblems with the user's own pixel art, the golden Celestial Sand/Cosmic Sand separation, an 18-painting gallery, hundreds of architectural building-material families, and a block-based armor mannequin. It also generated concrete integration and packaging risks; this handoff tracks both achievements and remaining defects.

| Workstream | Latest evidence / status | Most important next check |
|---|---|---|
| **V33 build baseline** | User said **“Gradle's happi”** after applying the Windows-safe Palace Expansion. **USER-REPORTED COMPILE PASS**, not a complete client/server or multiplayer certification. | Run the compiled client, inspect Creative inventory, glass and stairs, paintings, armor display, save/reload, FPS. |
| **Palace architectural shapes** | Source overlay generated for **201 eligible material families**, including **19 glass types**, with horizontal/vertical slabs and normal/vertical stairs. Static resources checked; latest integrated build reportedly compiles. | Validate orientation, all stair corners, collisions, merging, drops, waterlogging, recipes and CTM; measure registry/model-load cost. |
| **Palace art gallery** | **18 paintings** packaged: **11 diary 3×2**, **6 grand 3×3**, **1 ScreenSaver 5×3**. Distinct textures and variant definitions in overlay. | Ensure all paintings select/place at correct size and render legible, undistorted artwork. |
| **Entity-free armor exhibition** | Block, block entity, 4-slot menu/swap, save/drop and stationary humanoid render path delivered; **no armor-stand entity**. | Test full survival lifecycle and renderer. **GeckoLib-specific 3D armor geometry remains unimplemented/unverified**, despite ordinary/custom armor textures. |
| **Materials / 8 chiseled carvings** | High-priority overlay delivered; 411 static checks. Golden Celestial Sand, Cosmic lunar sand, Celestial sandstone family, Pearl z-fight model correction, 26 existing stair maps, bark textures, 8 exact artworks. | Inspect fresh Cosmic chunks, ingredient crafting, block visuals, every stair orientation; existing vanilla glass/pane flicker still unresolved. |
| **Celestial Palace Seed One / Seed Two** | User explicitly confirmed **Seed Two placement now works** and later showed/refined a **six-throne** layout. Both seed implementations preserved by recent overlays. | Preserve already-working trigger and user-crafted throne design; test only if other features impact them. |
| **Allfather** | Taming, sit/stand, gills, crown orbit, and **ridden flight** specifically observed working. Original UV restored; 0.8×/opaque/no-full-glow hotfixes packaged. | Stable head seat, hitbox/root-flight sync, walking/landing transitions, weapon-driven four horn beams, ownership, MP, FPS. |
| **Vulkan + Essential** | One observed `VK_ERROR_DEVICE_LOST` crash near an F1 screenshot/focus/exit sequence; existing COMPAT-01–03 preserved; COMPAT-04 diagnostic overlay delivered. | Reproduce before attributing cause; inspect `latest.log` timeline and GPU/driver condition. Keep **both mods supported**. |
| **AxoCthulu / Eldritch Waters** | New gameplay decisions supersede earlier V32 boss roster/Phase V protection plans. | **No Megolotls in boss waves**; verify full four-ring fight, vulnerable final boss independent of tentacles, trident gate, 240 HP, performance. |
| **Reef.IO, Ethereal Abyss, Promise, companions** | V32 source, tests and unresolved ledger retained. The new palace work does not certify these systems. | Continue V32 P0 tests: pooled Noodle controller channels, item conservation/ownership, bestiary, boss/companion, MP. |
| **Content progression / documentation** | Additional materials and paintings greatly increase Survival/JEI/Field Guide workload. | Full catalog acquisition audit, no missing paths, correct recipe yields/crafting and user-facing labels. |

### Status vocabulary — mandatory for all workstreams

- **DESIGN LOCKED:** user approved exact behavior or visual direction; implementation may not exist.
- **SOURCE DELIVERED:** actual changed/new files packaged; not proof of compilation or in-game correctness.
- **STATIC CHECK PASS:** file/reference/format checks passed; no runtime behavior implied.
- **COMPILE PASS (USER-REPORTED):** the user observed Gradle succeeding on their integrated project; scopes beyond that build are not proven.
- **IN-GAME PASS (USER-REPORTED):** a precise observed behavior, not the entire associated workstream.
- **BUG OBSERVED:** direct screenshot, crash log or user report; do not relabel fixed just because source was modified.
- **TEST PENDING / BLOCKED:** checks not yet demonstrated; explicitly state the blocker where applicable.
- **DEFERRED:** deliberately postponed feature, not a missing part of the current accepted patch.

---

## 1. V33 chronology and overlay lineage — November 24–29

| Period | Development / decisions | Evidence standard |
|---|---|---|
| **Nov 24–25** | Ethereal Abyss seafloor/thermocline/biome visual work, amethyst reefs, Jellyfish Fields/Bubble Groves landscaping, coral luminescence, wrecks, Atlantean details, celestial material texture and music/Watergate polish; various combat pursuit corrections specified. | Mix of designed, packaged and selectively checked work; **no blanket ecological runtime pass**. |
| **Nov 26–28** | Realm of the Cosmic terrain and reset/extraction work; Tesseract and Allfather finale; 4 Essence families, initial chiseled and flora corrections; early large Celestial Palace seed versions and six-throne plan. | Several overlays delivered; specific Allfather taming, riding, sit/gills/crown behavior observed. |
| **Nov 28–29** | Allfather texture regression, restored original UV; 0.8× scale, head-targeted collision, fully opaque/no-glow renderer, atlas sprite reductions; emissive-detox alpha correction; Pearl/crown and stained-glass z-fighting investigations. | Source delivered; some symptoms observed; visual performance and physics still pending. |
| **Nov 29 afternoon/evening** | Seed Two courtyard remix, odd/even centering complaint, stair-facing fixes and reuse fixes; user later confirmed Seed Two trigger already works. High-priority materials and art patch; 8 user-authored chiseled emblems. | Seed Two activation **in-game user-confirmed**; most other work source/static only. |
| **Nov 29 evening** | User showed new throne arrangement; Vulkan `VK_ERROR_DEVICE_LOST` crash; COMPAT-04 screenshot/focus diagnostics overlay. | Screenshot demonstrates layout; crash log proves GPU device loss during command buffer submit, **not initiating operation**. |
| **Nov 29 late (UTC Nov 30 files)** | Architectural expansion: vertical slabs/stairs, glass shapes, 18 paintings and non-entity armor display. First ZIP failed Windows extraction due long path; replacement shortened 771 recipe IDs. | ZIP/static checks, followed by user's **Gradle compile success**. In-game BUILD/ART acceptance pending. |

**Do not indiscriminately reapply historical ZIPs.** Start from the user's *current, Gradle-passing integrated project*. The latest replacements supersede older overlays of the same resource paths. See §16 for patch history.

---

## 2. V33 architectural expansion — BUILD-01 to BUILD-04 and PAL-01

**Product vision:** Give the player genuine architectural control for the Celestial Palace: sideways slabs, sideways stairs, half-height glass, large framed paintings, and full-set armor exhibitions without hordes of ticking entities.

### 2.1 BUILD-01 — horizontal and vertical slabs

| Rule | V33 requirement |
|---|---|
| Family coverage | Every **eligible** vanilla and TOTA building material; the generated overlay reports **201 material families** (glass included), not functional container/furnace analogues. |
| Existing slabs | Keep vanilla/TOTA slab IDs, appearances and conventional recipes intact. |
| Missing slabs | Add horizontal slabs for supported materials where absent; add a distinct vertical slab block/item for supported materials. |
| Conversion | **1 horizontal slab ⇄ 1 vertical slab**, shapeless and reversible, no extra ingredient, no loss. |
| Placement | Wall-oriented vertical half with correct local left/right orientation and bounding boxes. |
| Combination | Two compatible halves combine into the intended full block; no ghost material, dupe or lost item. |
| World behavior | Waterlogging where appropriate, correct light/occlusion, survival mining, dropped count and multiplayer synchronization. |
| Asset behavior | Blockstate, item model, block model, loot, recipe, translation, Creative tab, JEI. |

**Technical note:** Extremely broad generated materials must be audited for duplicate IDs, unnecessary shape additions, and misleading material families. One file-per-blockstate/model/recipe explains much of the generated file count; its existence does not prove every material was a sensible addition.

### 2.2 BUILD-02 — vertical stairs

- New sideways stair block/item for eligible existing normal stairs and newly supported horizontal stairs.
- **1 normal stair ⇄ 1 vertical stair**, shapeless, reversible and ingredient-free.
- Correct facing/vertical orientation and use on walls, floors or ceilings as supported by the placement system.
- Proper **straight, `inner_left`, `inner_right`, `outer_left`, `outer_right`** visual and physical states; adjacent corner connections must not flip unexpectedly.
- Collision, ambient occlusion, face culling, selection outline, waterlogging where appropriate, pickup/break drops, rotation and save/reload correctness.
- **Preserve the existing Lunawood/stair orientation repairs**; never fix a model by making the visual rotation disagree with the actual collision/facing.
- Validate all facings and upside-down/mirrored combinations in-world. Generated JSON and compile success do not prove corner logic.

### 2.3 BUILD-03 — architectural glass

**Exactly 19 glass base materials:** vanilla clear (1), vanilla stained glass (16 colors), Temple Celestial Glass (1), Temple Abyssal Glass (1). **Tinted Glass is explicitly excluded.**

| Shape | Rule |
|---|---|
| Existing full glass | Retain original blocks and existing transparency/color/light behavior. |
| Horizontal glass slab | 1 whole glass block → **2 slabs at a stonecutter**. |
| Vertical glass slab | 1 horizontal glass slab ⇄ 1 vertical glass slab shapeless. |
| Conventional glass stair | Added as its own glass building block; keep valid initial acquisition/recipe. |
| Vertical glass stair | 1 conventional stair ⇄ 1 vertical stair shapeless. |
| Celestial glass | Soft lavender, light level **10** for intended relevant shapes. |
| Abyssal glass | Soft cyan, light level **10** for intended relevant shapes. |
| Panes | **No new Temple Celestial/Abyssal glass panes.** Existing vanilla panes are unchanged by this architectural feature. |

**Renderer requirement:** Maintain real translucent faces, sensible same-material hidden-face handling, correct glass slab/stair faces and boundaries, no opaque emissive impostor or coplanar duplicate layer. Adjacent seamless/borderless models were prepared but **full connected-texture compatibility under VulkanMod and mixed shape joins is NOT tested**. Earlier vanilla stained-glass/pane flickering is a *separate outstanding defect*; do not call it cured by this new glass family.

### 2.4 BUILD-04 — block-based full-armor mannequin

- Decorative **block + block entity + Block Entity Renderer**, **not** a world armor-stand entity and not a summoned proxy entity. No AI, wandering, or regular entity tick overhead.
- Exactly four equipment slots: **helmet, chestplate, leggings, boots**; validate slot category and preserve complete ItemStack components/enchantments/damage.
- Right-click opens a real server-backed equipment GUI; a full-set quick swap exchanges the user's set with displayed set without loss/dupe.
- Rotatable display and themed pedestal; equipment persists across save, reload, break, player change and server/client sync; breaking must return stored gear safely exactly once.
- **Vanilla/normal humanoid armor rendering** is represented in the delivered source. Axolite/custom texture routing may work where standard texture layers are used.
- **Unfinished acceptance item:** full GeckoLib custom 3D armor/model geometry rendering is **not implemented or not demonstrated by the static humanoid renderer**. Do not claim R6 Axolite armor geometry is visible just because the mannequin uses its texture. Design a dedicated safe GeckoLib-compatible adapter if required; avoid generating a fake entity just to satisfy the renderer.
- Avoid redundant render work, unnecessary animation updates or dangerous OpenGL assumptions under Vulkan; measure when many mannequins are in one room.

### 2.5 PAL-01 — palace integration and preservation

- The original Palace Seed and `celestial_palace_seed_two` remain **separate playable choices**. The user's latest report explicitly says **Seed Two's trigger worked**; do not reapply an older broken-trigger correction or replace it with the compact-only test piece.
- Both seeds/builder files were intentionally **unchanged in the expansion overlay**. Preserve Seed Two's front-center unfolding/start and reusable activation; avoid trapping the player at the geometric center.
- Palace architecture should keep the **semicircular compound**, functional exterior walls, walkway floors, courtyard area, outer pillars and decorative pools, **not** an isolated floating throne chamber.
- The dome/major hall's grid needs a common **odd-numbered central axis**; avoid mixing odd- and even-centered symmetry and drifting the dome one block sideways.
- User has since created and approved a **six-throne semicircular arrangement**. Preserve this hand-built result; do not automatically replace it with an assistant-authored schematic. Throne-related companion docking remains a separate server-authoritative implementation/QA target.
- Run Creative, Survival, JEI, multiplayer and Vulkan/Essential tests against the actual palace test world; do not mistake successful blueprint placement for complete building geometry QA.

### 2.6 Last-delivered expansion packaging facts

- Baseline stated in overlay README: `Checkpoint - Axoloto Returns for Texturing.zip` + `TOTA_Axoloto_High_Priority_Visual_Materials_Overlay_8_Chiseled.zip`.
- **Correct replacement ZIP:** `TOTA_Celestial_Palace_Expansion_Windows_Safe_Paths.zip`. Do **not** overlay both it and the earlier overlong `TOTA_Celestial_Palace_Building_Gallery_Armory_Expansion_Overlay.zip` as separate additive patches.
- Source/repack report: roughly **6,693 files** (of which the substantive source/asset count was variously reported as **6,692**). **6,659 JSON files**, **19 PNG files**, **14 Java files** in the repack's archive listing; support metadata included. Numbers count file entries, not new gameplay features.
- **771 recipe paths renamed**; maximum internal ZIP path reduced **206 → 142 characters**. Fixed the observed Windows Explorer **0x80010135 Path too long** extraction failure. Renames changed recipe resource IDs, **not recipe JSON ingredient/output contents**; a partial old extraction may leave stale long-named recipes that must be identified and removed carefully.
- User reports **Gradle compile succeeded** with this expansion in the latest local project. Integrated runtime, multiplayer, CTM and renderer performance still require tests.

---

## 3. ART-01 — eighteen-painting Celestial Gallery

**Art direction:** Approved fantasy scenes and adapted Diary illustrations are displayed via Minecraft's normal data-driven painting registry; **no unnecessary custom painting entities or extra emissive render layers**. Canvas should preserve source composition without nonuniform stretching. Include identifiable/selectable artwork items, Creative catalog, Survival recipes/acquisition and JEI visibility.

### 3.1 The eleven Diary of an Axolotl paintings — ALL 3 wide × 2 tall

**Approved diary source images:** `01.png`, `02.png`, `08.png`, `14.png`, `17.png`, `20.png`, `21.png`, `22.png`, `24.png`, `32.png`, `36.png` (11). They come from the Diary's `textures/gui/diary_notes/` collection, not the Patchouli Field Guide.

| ID | Required subject / adaptation |
|---|---|
| **01** | Radiant combined-wing / fused celestial imagery; retain key symbolic figure. |
| **02** | Dark rose / purple companion portrait with affectionate warmth. |
| **08** | Bright crowned Above All and cosmic construction/crystal composition. |
| **14** | **Violet-lit arched corridor with purple flame torches and barred gate**. No randomly inserted axolotl. |
| **17** | Light-colored companion enjoying a flower. |
| **20** | **Two little pastel axolotls nuzzling beneath a heart**, not a solo portrait. |
| **21** | Dark silhouette beneath an ominous gold-violet sky; retain dramatic mood. |
| **22** | Spiral galaxy / luminous planetary sunrise. |
| **24** | Above All and Wrath confronting each other across a world/energy rift. |
| **32** | Tender embrace of the two contrasting companions. |
| **36** | The two companions sharing an affectionate seated moment. |

**Important:** The numbers are the authoritative asset identities. Each painting must get its **own texture and registry entry**, not a crop-dependent montage or a single giant 3×3 image. Remove paper, tape, notebook punch holes, torn borders, and sticky-note backgrounds; **keep the characters, smiles, gestures, and central lore meaning**. Preserve the original 256×256 diary PNGs untouched. The approved generated artwork is a design reference; confirm the in-game landscape 3:2 compositions against it. Vanilla-style 16 px/block final target **48×32** (or a consistent integer multiple of that base ratio) with nearest-neighbor pixel alignment.

### 3.2 Six dramatic paintings — ALL 3 wide × 3 tall

1. **AxoCthulu — Beneath the Cosmic Temple:** immense, intimidating eldritch presence; one-eye/celestial aura and abyssal surroundings.
2. **Axoleviathan — The Hunting Grounds:** great abyssal predator amid its natural deep-water ecosystem.
3. **Realm of the Cosmic:** expansive lunar/celestial scenery, celestial structures and cosmic sky.
4. **Ethereal Abyss:** mystical, bioluminescent underwater world.
5. **Atlantis:** grand underwater city/architecture.
6. **Smiling Abyssal Axolotl — Temple Adventure:** adorable happy smiling Baby Noodle / Abyssal Axolotl; **3×3**, not the panorama.

Canvas at 16 px/block: **48×48**. Preserve each approved individual scene; don't repaint into inconsistent art styles or silently use the original diary note instead. Note that the art is stylized fantasy imagery; final in-game selection/legibility still requires review.

### 3.3 One panoramic painting — 5 wide × 3 tall

**Moonlit Axolotl Reefscape**, based on the user's **actual supplied `ScreenSaver.png`**: dark night sky, moon, far horizon, luminous underwater reef/coral and turquoise sea. **Do not replace it with a generic cosmic sky**. Required frame: **5 blocks wide × 3 blocks tall** (80×48 at 16 px/block, or corresponding higher-resolution multiple). Keep landscape panoramic framing and visible horizon.

### 3.4 Painting QA

- Eighteen distinct variant IDs, individual textures and targeted selection items, and correct width/height in each `painting_variant` resource.
- Actual placement on 3×2, 3×3 and 5×3 unobstructed walls; correct placement/rotation and item return/drop behavior.
- Pixelation, aspect ratio, framing and no unintended stretching/duplicate sheets; `14` and `20` must show their correct distinct subjects.
- Gallery loaded in one Palace hall with Vulkan+Essential: check FPS/atlas usage, no emissive overlays, no rendering flicker; reload and multiplayer observation.
- **SOURCE DELIVERED + USER-REPORTED INTEGRATED COMPILE**; *placement and visual sign-off remain pending*.

---

## 4. MAT / VIS / CHISEL — materials and texture identity overhaul

### 4.1 Cosmic Sand vs Celestial Sand — decisive V33 supersession

**The older plan for lavender Celestial Sand is retired.** The current, user-approved material distinction is:

| Material | Current identity | Acquisition / use |
|---|---|---|
| **Cosmic Sand** | **Pale lunar-white/silver-white** natural terrain sand. | Naturally found on the newly generated surface of the **Realm of the Cosmic**. |
| **Celestial Sand** | **Soft golden-yellow** Stardust-infused lunar material, visually and functionally different. | **Shapeless: 1 Cosmic Sand + 1 Stardust → 8 Celestial Sand.** |
| **Abyssal Sand** | Distinct abyssal cyan/light-blue sand. | Ethereal Abyss material; preserve its matching sandstone family. |
| **Celestial Glass** | **Soft lavender** despite the **gold** Celestial Sand input. | Smelt Celestial Sand; transparent, light level 10; full block and architectural shapes, **no new panes**. |
| **Abyssal Glass** | **Soft cyan**. | Smelt Abyssal Sand; transparent, light level 10; full block and architectural shapes, **no new panes**. |

The Realm terrain/worldgen and impact landscape source were patched to use **Cosmic Sand** as natural lunar surface. Trees/saplings were adjusted to accept the corrected substrate. **Existing generated chunks do not automatically convert to the new material**, so verify only new chunks or controlled reset worlds. The Cosmic world remains distinct from the Ethereal Abyss and Eldritch Waters.

**Full golden Celestial Sandstone family:** base Celestial Sandstone, smooth, cut, **chiseled**, associated stairs/slabs/walls and all required models, item assets, loot, stonecutting, smelting and crafting. Chiseled **Celestial Sandstone** must have the **Abyssal Axolotl** side portrait, not old cross-family Cosmic Sandstone output. Verify old invalid cross-material recipe references are not left alongside newer recipes.

### 4.2 Eight authoritative 16×16 chiseled-character portraits

All eight portraits are the user's **exact original 16×16 binary-alpha PNG artwork**, not AI remakes. Preserve every color and pixel placement. Overlay each onto the appropriate solid material surface (transparent regions reveal material); character art on **north, south, east and west** faces upright and non-mirrored; top and bottom stay the corresponding material.

| Chiseled block | Character |
|---|---|
| Chiseled Abyssal Sandstone | **AxoCthulu** |
| Chiseled Cosmic Sandstone | **Cluckles** |
| Chiseled Celestial Sandstone | **Abyssal Axolotl / Baby Noodle** |
| Chiseled Above All Essence | **Above All** |
| Chiseled Wrath Essence | **Wrath** |
| Chiseled Axothulu Essence | **Axothulu** |
| Chiseled Allfather Essence | **Allfather** (Above All + Wrath visual union) |
| Chiseled Polished Emerald | **Merolotl** (the eighth, added in final updated priority overlay) |

Do not substitute the original ugly/rejected symbols. **Chiseled Polished Emerald was restored to the Creative inventory**; the previous overlay mentioned hiding Chiseled Pearl pending a separately approved texture. Chiseled art is decorative, not a duplicate translucent emissive layer.

### 4.3 Four complete Essence material families

| Essence | Pearlescent base / highlights |
|---|---|
| **Above All** | Radiant ivory-white, **clean bright golden-yellow**, celestial pearl. |
| **Wrath** | Burgundy, deep crimson, vivid ruby/red, bright deep-red accents. |
| **Axothulu** | Soft lavender, violet, subtle pink/lilac iridescence. |
| **Allfather** | **Interwoven** Above All ivory-gold AND Wrath crimson/ruby, not flat half-block split or diagonal slash. |

Each family receives base/polished/bricks and appropriate stairs/slabs/walls plus its character chiseled face. The **Block of Pearl** texture is the material-language foundation; use animated pearlescent gradients and controlled sparkles. Don't use full opaque/emissive coplanar overlays to fake shine. Some related acquisition is still unresolved: `/hey <companion> request "block of essence" <amount>` is planned for Above All/Wrath/Allfather; Axothulu's source/acquisition is not finalized. **Source-level textures do not equal completed Survival progression.**

### 4.4 Block of Pearl and emissive z-fighting

- The high-priority visual overlay removed a **duplicate oversized cube** from Block of Pearl and 80 other decorative overlaid full-face models, avoiding a known coplanar render conflict.
- Block of Pearl remains the **only decorative block family approved for intentionally full-surface emission**. Ordinary decorative Pearl bricks, sands, stones and Essence materials should use limited sparkles/local accent emission rather than a full duplicated glow layer.
- Emissive masks must use **fully opaque lit pixels (alpha 255) and fully transparent unlit pixels (alpha 0)**; no unintended translucent mask veil. Bright cyan/gold/red selective areas and crowns should stay intentionally distinct.
- Prior VIS-12 detox report audited **211 emissive masks**, changed **203** and preserved eight full-surface Pearl masks; a later opaque-mask correction was packaged to avoid partial-alpha translucency. The large reduction in emissive mask pixels is **NOT** an equal percentage FPS increase, and doesn't necessarily reduce atlas dimensions.
- Allfather's later accepted performance-oriented renderer specification remains **fully opaque, with no whole-model glow or translucency (including central gemstone)**. A future horn-only localized pass must be explicitly developed/verified; do not silently re-enable global glow.
- **Open incident:** The source checkpoint had **no identifiable separate vanilla stained-glass or stained-glass-pane emissive model** to remove. Despite previous attempts, the user reported glass/pane unwanted translucent/glowing visuals and z-fighting. Treat glass and **all affected pane variants** as a **high-priority diagnosis**, not a verified fix.

### 4.5 Flora, stair and icon assets

- Restore proper **bark on both non-stripped log and wood variants**, for Lunawood and Star-Speckled Blossom; stripped log/wood must remain visually distinct. The latest visual overlay contains source corrections.
- Earlier 26 existing stair blockstate files were matched to Minecraft 1.21.1 rotation mappings, including `inner_right` and `outer_right`, horizontal facings and both halves. Source correction needs actual visual/collision QA across new BUILD-02 geometry too.
- Lunawood baby-cyan/white identity, Star-Speckled Blossom lavender Cherry-style identity, proper five-petal Pearlescent Hibiscus, foliage visibility and moon-phase light behavior remain requirements. Doors, paired double doors, 1-door drop, player-only pressure plates, signs and sapling loot need real gameplay tests.
- The Netherite Celestial Repository Module icon was remodeled/repainted to charcoal/netherite metal and gold accenting with restrained cyan; ensure it is not a glow-squid-cyan splatter again. Functional Repository behavior unchanged.
- Preserve celestial Tesseract 3D orbital warble/spin on dropped item and Starry Pedestal; original magenta/black texture bug needs a stable visual acceptance check. Celestial Blueprint and Homing Medal texture identities remain separate pending tests.

**Latest priority patch:** `TOTA_Axoloto_High_Priority_Visual_Materials_Overlay_8_Chiseled.zip`, reported **272 changed/new source files**, **411 static checks**. The later Palace Expansion is applied *after* this; the source checkpoint did not include a Gradle wrapper when the patch was originally built. Subsequent integrated Gradle pass belongs to the user's latest project, not a newly conducted independent build.

---

## 5. Realm of the Cosmic and Celestial Palace finale

### 5.1 Realm of the Cosmic — accepted direction

- Distinct high-altitude lunar hills, impact craters with rims and varied size, special ore/glass impact structures, safe spawning around **X=0, Z=0**; don't flatten the landscape into one uniform sand shelf.
- Keep accepted cosmic sky, gravity, moonlight and Watergate transition sequence. The Watergate should retain the violet→cyan staged activation visual, reverse off, and later shorter activation; its special Rage state remains a separate cinematic visual.
- **Cosmic Extraction Anchor** at protected spawn platform, upper Realm placement guard: durable/permanent, not normally craftable/breakable, teleport **each interacting player to that player's own Overworld respawn**, safe world spawn fallback. Do not send everyone to the same arbitrary portal.
- Controlled `/tota_cosmic reset confirm` regeneration system was packaged; backup/restart and singleplayer/multiplayer safety are required before any destructive reset trial.
- **Golden Celestial Sand supersedes lavender stage-5 sand**. Keep the **separate lavender Celestial Glass** color, and keep natural surface as **Cosmic Sand** as described in §4.
- Check Cosmic trees, craters, moon flora, extraction anchor and travel after a new chunk/world or deliberate developer reset. No inference about old chunks changing.

### 5.2 Palace generation, geometry and the user's build

- Two distinct palace seed items: original Seed One preserved; reusable `celestial_palace_seed_two` preserved with the working activation fix. User reports Seed Two **now works**. Do not reintroduce the formerly missing registration/tick wiring or the too-compact throne-only prototype.
- **Semicircular** grandeur with exterior perimeter walls, walkways, central dome/palace room, outer pillars/pools, and sufficient courtyard room for the user to custom-build. The user's six-throne screenshot is a positive in-game architectural result.
- Core centerline should be **odd-centered throughout**, dome and flooring inclusive, so symmetry tools align to an actual center block rather than one side of an even-grid axis.
- Six thrones are reserved for **player, Axothulu, Allfather, Wrath, Above All, and Cluckles**. Preserve the selected arrangement; companion docking, chiseled anchors, teleports/restrictions, seating and server persistence require separate QA.
- **Palace's final handcrafted schematic is user-authored.** Treat seed structures as prototypes/building tools rather than overwrite the player's design without approval. Structure import/replace should happen only after exact finished NBT/schematic supplied and reviewed.
- The new vertical architectural slabs/stairs, glass and painting collection are specifically intended to let the user build the Palace personally.

---

## 6. Allfather — companion homecoming, flight, combat and renderer

### 6.1 Confirmed user observations

- **Taming succeeded in-game**, with canonical on-tame line locked as: **“I watched you from the beginning. I am finally home”**.
- **Sit/stand, gill movement and passive orbital crown** were observed working.
- **Player-ridden flight** is operational in-game. This is distinct from rider position, autonomous flight navigation or landing correctness.
- A ridden screenshot showed the player **clipping inside the Allfather's model** rather than seating on the head. Treat this as a confirmed separate regression; do not rewrite working flight control to solve it.

### 6.2 Current design and delivered assets

- Full six-wing Allfather model built from the established axolotl identity; later renderer changed to **0.8×** with original UV texture restored. Packaged hitbox approximately **1.76 blocks wide** and **~0.976 blocks high to top of head**, excluding wings/orbital crown. **In-game collision geometry/visual alignment still needs check**.
- No global Allfather emissive or translucency, including gem; avoid over-aggressive recoloring of original PNG or reintroducing black/magenta missing texture.
- Head-mounted `rider_anchor` lives under Blockbench `Reference Anchors` → `Skull`. Reuse Above All's established riding/passenger code; correct parent-bone transforms, Y axis, scale, yaw, camera/first-vs-third-person; stable head-top seating with **no sliding when turning**.
- Walking/idle transition, takeoff, flying and landing animation clips exist. Whole-model root moves vertically (e.g. flight root offsets **−3 to +13 Blockbench model units**). Physical hitbox/passenger location must be synchronized intentionally rather than relying on client-only animation geometry; no double Y offset.
- **Shared MOUNT-01 rule:** on first valid ground contact of the **mount's own hitbox**, both Allfather and Above All immediately leave player-ridden flight state; stop → idle, moving → walking. Test slabs, uneven terrain, partial blocks and multiplayer.
- Four distinct independent curved/Bezier-like head-horn lasers, each from its **crystal horn anchor bone**, follow animated head aim, carry individual damage, and inherit applicable equipped-weapon properties/effects. **Default Netherite Sword**. Don't anchor to crown, wing, or arbitrary fixed coordinates; no Boss-Wrath-style scaling animation.
- Allfather may wield the **Ring of the One** safely as per lore, in contrast to the two sons. Preserve existing Above All + Wrath companion capability inheritance, weapon handling and allied immunity; no accidental duplicate special-effect callbacks.
- Finale ritual: crafted **Tesseract = Seeker Compass + four Eyes**, uses Starry Pedestal, Above All and redeemed Wrath within three blocks, potted Pearlescent Hibiscus, rear Abyssal Moai and charge sequence; does **not** sacrifice the sons. Ten medal slots and full companion lifecycle remain requirements unless later source confirms/changes them.

### 6.3 Allfather release gate

**Pass only after:** tame/ritual/item consume, return text, mount seat, look direction, ground/takeoff/landing physics, full combat and weapon effects, companion immunity, save/reload, multiplayer, and Vulkan GPU performance. Previous screenshot-level successes are not full acceptance.

---

## 7. AxoCthulu / Eldritch Waters — later boss design overrides

**Keep exact dimension names:** Ethereal Abyss = underwater world/biomes; Eldritch Waters = instanced AxoCthulu boss arena. The boss is **AxoCthulu** and daughter companion is **Axothulu**.

- **Four shield rings** named **Ring 1, Ring 2, Ring 3, Ring 4** break visibly and strictly **1→2→3→4**. Do not weaken shield progression just to work around combat bugs.
- Arena **512×512**, wave mobs spread across arena rather than crowding the boss, user-facing cinematic **11 seconds / 220 ticks** with typewriter center title “Fine... I'll Drag You to the Depths Myself”, music, red atmosphere and multiplayer synchronization.
- **MEGOLOTLS EXCLUDED FROM ALL BOSS WAVES.** The user established a severe historical lag spike precisely when the first Megolotl spawns. They deliberately chose to **remove Megolotls from the boss encounter**, not require a costly Megolotl initialization/render optimization before the encounter can work. Megolotls remain regular creatures in their intended environment unless separately changed. **The earlier V32 wave rosters that include Megolotls are superseded.** Rebalance other existing creatures without inventing unapproved exact counts.
- Phase V after cinematic: boss has **240 HP**, only the **Cosmic Trident** may damage it, **24 HP maximum per accepted hit**. Strict immunity before the intended final phase remains.
- **Final phase tentacles are offensive threats, NOT boss invulnerability shields**. **AxoCthulu must stay damageable with valid Cosmic Trident hits while tentacles live.** A proposed rule that forced paired tentacle waves and a mandatory 10-second clear-time was **rejected** and must **not** be treated as approved.
- AxoCthulu and all floating attack tentacles are **unconditionally immune to Event Horizon execution and Shellshocked**, in dormant/fight/all phases. Allied companion auto-targeting and Axoluthu's Promise must not bypass boss safeguards; Promise **never selects AxoCthulu** as target.
- Preserve 1-tick Cosmic/Axolite trident use-path fix and correct Riptide/Loyalty, projectile cleanup and final legitimate last-hit Eye award once.
- Portal/arena singleton, no natural mob spawns, pressure/fog suppression, debug cleanup, owner return, restart/save, and multiplayer encounter flow remain V32/P0 carry-forward checks—not certified by the newer materials expansion.

---

## 8. Ethereal Abyss, worldgen, ecology, music and existing gameplay

This section adds the later art/worldgen decisions **without deleting the precise V32 ecological rules** in Appendix V32.

### 8.1 Worldgen and decorative identity

- Remove heavy global wave displacement; preserve shader-compatible subtle drift. Upper Abyss seafloor should have gentle varied slopes integrating the thermocline painter.
- Keep defined upper biomes: Jellyfish Fields, Coral Bloom Isles, Bubble Groves, Atlantis Gardens plus older six Abyss biomes. Build richer amethyst reefs (buds/clusters), tall kelp, living luminous coral attached correctly, sea-lantern cyan-glass-stem trees, giant jellyfish sculptures, appropriate anemones, glass bubbles and clearer seafloor composition.
- Floating/lower shipwreck variants: above-layer galleons with treasure/metal scatter; deeper broken submarines in ravines. Rare Bubble Groves treedome can exist in appropriate large flat area; no forced common placement.
- Atlantean architecture should vary house/island shape and scale; Merolotl settlements may remain staged/planned pending actual jigsaw pools, pathing and loot. Avoid asserting finished villages based on concept art.
- Aquarium Blocks and Aquarium Cables remain **distinct block systems**; connected decorations/fish movement must not imply electrical networking. Geothermal vents use suitable geyser particle set where integrated.

### 8.2 Environmental effects and music

- Ambient tracks: **Abyssal Echo** (Abyss), **Don of Shadows** (Origin), **Dominion** (Eldritch Waters), **Hidden Passage** (Temple), **Rage** (Wrath encounter). AxoCthulu uses its established Eldritch Dominion theme; keep intentional soundtrack selection and music slider behavior.
- Watergate activation staged violet→cyan 1–13 beams; later cycles shorter, reversing on off. Rage state blood-red with first-time shake and hidden “Oops.. Wrong Disc...” advancement.
- Disc artwork requested to match Temple disc art language; Dominion silhouette of AxoCthulu and Rage silhouette of **The One Who Fell Twice**. Sound/disc acceptance needs gameplay validation, not just asset existence.

### 8.3 Creature/companion carry-forward

- V32's **18 bestiary temperament split 6 passive/4 neutral/4 territorial/4 hunter** and depth behavior persist unless individually changed. Subthermal species cross thermocline; natural dolphin/tropical-fish Abyss spawn at **Y≥111**. Jellyfish close-range Shellshocked 5 seconds / 7-second cooldown, except boss/tentacles immune.
- Baby Noodle **40 HP baseline** with existing Innates; tameable Wrath **100 HP**; Above All **100 HP**; legacy save migrations need correctness. Noodle accepted **0.45× render size**, separate hitbox/muzzle tests.
- Promise may borrow **genuinely idle** combat/locomotion arms for mining and idle mining arms for combat, while respecting locomotion and owner/allied safety. Mining assistance was personally reported useful in-game. First-person torso roots/clip, curved tentacles, 200-tick cache and eight-arm visual sync remain regressions.
- Reef.IO Noodle-powered network rules from V32 remain **two physical drives per Reef**, side+bottom Conduit cable and underside Reef cable, **+4 machine endpoints / +2 Reefs per legitimately powered Conduit**, aggregated unique physical endpoints; never regress to old 6-socket/direct-only designs. Preserve OFF/INPUT/OUTPUT chest controls and owner-secure drive persistence.

---

## 9. VulkanMod Reforged + Essential — COMPAT-01 through COMPAT-04

### 9.1 Observed device loss

An actual crash report dated November 29, 2026 records:

`Failed to submit draw command buffer: VK_ERROR_DEVICE_LOST`

at `vulkanmod@0.3.5-ALPHA+1.21.1`'s `Renderer.submitFrame`, with NeoForge 21.1.259 and Essential 1.5.1 installed. Environment shown: **Intel Core i5-12450H**, **Intel UHD Graphics**, **32 GB RAM**, window **2560×1440**, **12 render distance**, driver reported as `32.0.101.7088`. The user recalls **F1 → screenshot → click back into game → exit**, but does **not** know exactly when it failed.

**Causality rule:** `VK_ERROR_DEVICE_LOST` establishes loss of the Vulkan device when submitting a frame; it **does not prove** the screenshot, Essential preview, focus restoration, palace geometry, or driver temperature caused the loss. Thermal throttling was suggested as a possibility, **not measured or confirmed**.

### 9.2 Already present Temple-specific compatibility

- **COMPAT-01:** guard against unsafe asynchronous Essential OpenGL screenshot uploads under Vulkan.
- **COMPAT-02:** select/redirect to safer synchronous Essential texture upload backend.
- **COMPAT-03:** CPU brush painting/export fallback in screenshot editor to avoid unsafe GPU readback.
- **COMPAT-04:** new diagnostics/hardening to record screenshot capture, HUD hidden state, window focus and screen transitions near capture; verify which uploader was selected and emit a limited timeline in `latest.log`. **Three changed/new Java files delivered.**

**Keep both VulkanMod and Essential enabled/supported** as compatibility targets. Do not solve this by simply removing them. New diagnostics should not add framebuffers, GPU readbacks, render thread stalls or unsafe OpenGL/Vulkan cross-API calls.

### 9.3 Performance and rendering gate

- Observe repeat screenshot workflows: F1→F2, normal HUD→F2, gallery, editor, focus loss/return and exit with `latest.log` around any recurrence.
- Compare same view with and without numerous transparent glass shapes, emissive Pearl, 18 paintings, armor displays and large building family registries, watching frametime spikes and chunk reload behavior.
- Previous item-atlas stitch failure (`item/washer`) prompted downsizing/optimization of **108 oversized item sprites** in a dedicated hotfix; verify no atlas regression.
- The user's computer is a mini PC with Intel UHD iGPU and dual 16 GB DDR4 RAM; **optimization of the existing machine is the goal**, not purchasing hardware. Control resolution/render distance during A/B tests, but don't silently change the user's permanent preferences.
- **COMPAT-04 is diagnostic**, not a proven GPU-device-loss repair. Preserve the three earlier guards and do not claim the cause was isolated without actual reproduction/log evidence.

---

## 10. Reef.IO and Celestial automation — preserved V32 authority

The user's supplied November 23 V32 master document is retained verbatim in Appendix V32. For new V33 work **these requirements remain binding**:

- Two drives per Reef, real item-bound contents and owner UUID protection, no loss across unplug/replug/reload; accurately group item variants without collapsing exact components or duping items.
- Aquarium Cables are full physical blocks; no ghost/pane sliver at joints; pulses along cyan edge geometry, red on overload. Reefs attach **only from underside**; valid Conduit cable faces are four sides and underside, not top.
- Shared connected-graph capacity: for **N legitimately powered Noodle-topped Conduits**, maximum **4N total machine endpoints and 2N Reef endpoints**, deduplicated by actual position/identity. Overload disables power but preserves inventory and recovers.
- Reef Dashboard compact GUI, dynamic workstation panels, centered 3×3 crafting, JEI/EMI fill; proper 2-controller drive dedup; OFF/INPUT/OUTPUT Abyssal Chest directions.
- Celestial Grindstone manual and auto modes, curse removal, XP-point storage, safe extraction; Cosmic Brewing Stand Ichor **16,000 mB capacity / 8,000 mB replenishment threshold**, filters and no resource-voiding, 10% existing Shard return.
- Decorative Aquarium separate from cable; cod/salmon/tropical fish/pufferfish buckets retain original item data. Future **2×2×2 aquarium axolotl habitat remains planned**, not magically finished by new glass shapes.
- The user's earlier confirmed multi-controller power and visible aquarium fish plus Promise mining are **specific in-game observations**, not global Reef.IO acceptance. Multiplayer and data-conservation tests in the V32 matrix remain P0.

---

## 11. Full-Survival acquisition, JEI, Field Guide and recipe rules

- Audit every newly supported building family and original TOTA content for proper BlockItem, creative catalog, loot, tool tags, recipes and stonecutter entries. The **201-family** expansion increases this burden materially.
- Verify all slab/stair reversible **shapeless 1:1** recipes and glass **1 whole block → 2 slabs** stonecutting. Avoid collisions with legacy recipes or long-stale JSON resource IDs from the failed Windows extraction.
- Verify **Cosmic Sand + Stardust → 8 gold Celestial Sand** and glass smelting Celestial/Abyssal Sand to corresponding **lavender/cyan** glass. For the fuller Celestial sandstone line, ensure all cut/smooth/chiseled/stairs/slabs/walls have obtainable recipes, correct output and ingredient material family.
- Every one of the **18 paintings** must be selectable rather than random-only; provide obtainable painting items (recipe details depend on the delivered source) and JEI. No opaque unapproved resource cost changes.
- Armor display must have Survival acquisition, item drops (including stored armor), no item deletion or duplicates during quick-swap/break, and appropriately displayed armor from the user's actual item pool.
- Existing technical/debug-only blocks, protected ritual platforms and special palace generation items are exceptions; don't invent survival recipes for intentionally Creative-only systems. In particular, the Cosmic Extraction Anchor is not craftable.
- Update **An Axolotl's Field Guide** pages for Cosmic vs Celestial Sand, new glass, connected architecture, Essence families, the eight chiseled emblems, painting collection, armor block, palace progression, plus retained Aquarium/Reef.IO/companions. Keep existing chapters and user-facing UX intact.
- Preserve separate **Diary of an Axolotl** visual assets when adapting selected paintings. Do not relocate/overwrite `textures/gui/diary_notes/` originals or confuse Diary with Field Guide.
- The 0.2.0 quest/progression and hidden advancement overhaul remains **deferred until alpha playthrough** rather than merged into this ornamental patch by surprise.

---

## 12. V33 risk and regression ledger — priority, owner action, evidence

| ID | Priority | Problem / acceptance condition | Current status |
|---|---|---|---|
| **V33-CMP-00** | P0 | Compile latest source with all intended overlays, `processResources`, NeoForge client and dedicated server launch. | **Gradle compile reported PASS** by user; full runtime/server pending. |
| **BUILD-T01** | P0 | Normal→vertical→normal slab conversion for vanilla + Temple, exact item count and distinct IDs. | Pending gameplay. |
| **BUILD-T02** | P0 | Merge two matching slab halves; correct waterlog/shape/collision/drop/save. | Pending gameplay. |
| **BUILD-T03** | P0 | Vertical stair right/left, four facings, straight/inner/outer, top/bottom or wall/ceiling modes, rendered = collider. | Pending gameplay. |
| **BUILD-T04** | P1 | Missing horizontal slabs/stairs and all 201 families produce valid user-facing models, sensible catalog and correct loot. | Static reference checks reported; gameplay pending. |
| **GLASS-T01** | P0 | Clear + 16 stained + 2 Temple glass types have horizontal/vertical slabs/stairs, correct light and real translucency. | Pending gameplay. |
| **GLASS-T02** | P0 | No opaque/emissive duplicate z-fight on new glass; correct culling/joins in mixed glass and Vulkan. | Pending gameplay. |
| **GLASS-T03** | P0 | **Existing vanilla glass and panes** no longer show reported mysterious overlay/flicker; diagnose source/renderer, not assumed fixed. | **OPEN, unresolved.** |
| **ART-T01** | P0 | Place each of 11 Diary paintings at exactly **3×2**; subjects right, no tape or paper, no stretch. | Source present, in-game pending. |
| **ART-T02** | P0 | Place six grand paintings at exactly **3×3**, distinct art. | Source present, in-game pending. |
| **ART-T03** | P0 | Moonlit `ScreenSaver.png` panorama exactly **5×3** with recognizable moon/reef/horizon. | Source present, in-game pending. |
| **ART-T04** | P1 | All 18 painting items/recipes/Creative search/JEI; survive world reload and multiplayer. | Pending gameplay. |
| **ARM-T01** | P0 | Place equipment block, 4 slots valid, GUI opens, persistence and safe break returns. | Source delivered, test pending. |
| **ARM-T02** | P0 | Full-set player↔display exchange no dupes/loss, including enchantments/components and MP. | Source delivered, test pending. |
| **ARM-T03** | P0 | R6/Axolite **full GeckoLib 3D geometry**, not only flat texture on standard biped; camera and Vulkan safe. | **OPEN LIMITATION.** |
| **PAL-T01** | P0 | Seed Two reusable front-center trigger remains working; no unexpected changes to either seed or user's throne hall. | **Seed Two trigger USER-REPORTED PASS**; regression check after latest merge. |
| **PAL-T02** | P1 | Odd-centered dome + walkable semi-circle, usable courtyard, correct all stair facings. | User actively building; QA pending. |
| **MAT-T01** | P0 | Newly generated Cosmic Realm uses white Cosmic Sand; 1+Stardust gives 8 gold Celestial Sand; no relic lavender sand. | Source delivered; worldgen/recipe gameplay pending. |
| **MAT-T02** | P0 | Eight precise chiseled artworks on four sides and correct top/bottom, including Merolotl emerald. | Pixel/static checks PASS; in-game pending. |
| **MAT-T03** | P0 | Pearl single surface + opaque alpha masks, no Z-fight; pure gold/cyan/red selective glow; Allfather opaque. | Source corrections delivered, Vulkan test pending. |
| **MAT-T04** | P1 | Proper non-stripped bark and stair inner_right/outer_right in every state, no regressed double doors. | Source corrections delivered, gameplay pending. |
| **AF-T01** | P0 | Allfather head seat stable in flight and when looking around; physical hitbox and animations aligned. | **Seat clipping bug observed.** |
| **AF-T02** | P0 | Shared Above All/Allfather mounted touchdown on true mount collision and correct idle/walk state. | Design locked; test pending. |
| **AF-T03** | P0 | Four horn-rooted Bézier lasers inherit equipped weapon, no friend harm or special duplication. | Test pending. |
| **BOS-T01** | P0 | No Megolotl in encounter waves; full four rings, Phase V and 240 HP/Cosmic-only/24 cap. | New rules locked; runtime pending. |
| **BOS-T02** | P0 | Boss always vulnerable to valid Cosmic hits while offensive tentacles live; no rejected quiet-window gating. | New rule locked; runtime pending. |
| **COMPAT-T01** | P0 | Vulkan/Essential F1/F2, editor, gallery, focus, exit stable; use logs to isolate any GPU loss. | One GPU loss observed; diagnostic source delivered; **not fixed/confirmed**. |
| **PERF-T01** | P0 | Compare Palace FPS/frametime, transparent rendering, emissive, paintings/armor displays and loading on Intel UHD. | Pending controlled test; thermals not proven. |
| **NET/MP-T01** | P0 | V32 pooled channels, drive exact-item ownership and item conservation, multiplayer, automation; don't regress through new registries. | V32 in-game subset only; full testing pending. |
| **REL-T01** | P0 | Save/reload/remote chunks, dedicated server, 2–3 players, client-only renderer isolation, no crashes. | Pending. |

### Hard release blockers vs ordinary polish

- **Hard P0:** no compile/client/server crash, no item duplication or loss, no unauthorized owner access, no corruption from partial extraction, no incorrect collision preventing building, no catastrophic GPU/render crash attributable to custom code, no broken worldgen reset.
- **Required features still unfinished:** verified full GeckoLib 3D armor on display (unless explicitly rescoped), existing glass/pane z-fighting diagnosis, complete in-game glass CTM, Allfather mount grounding/seat and major boss encounter acceptance.
- **Not a valid blocker workaround:** simply disable VulkanMod or Essential when the goal is compatibility with both, replace all custom model geometry with flat biped textures without noting downgrade, or destroy existing palace seeds/diary art.

---

## 13. Recommended first build-session checklist — after the user begins palace construction

1. **Snapshot Gradle-passing project and backup the actual world** before testing break/drop and map-reset actions. Keep current working files as source of truth; do not replay every older overlay.
2. Open a disposable Creative test scene with a short sample row of **normal/vertical slabs and stairs** (stone, Lunawood, Pearl, Essence, Polished Emerald, Cosmic and Celestial sandstone), test facing and collision, and check crafting in JEI.
3. Put **clear, each stained color, Celestial and Abyssal glass** into side-by-side partial-shape test arrays. Test day/night, waterlogging, face seams and Vulkan without inventing an emissive pane override.
4. Place **all 18 paintings** on designated **3×2, 3×3, 5×3 wall panels** and check their actual subjects/ratios. Ensure the #14 corridor and #20 paired axolotls are not mixed up.
5. Place one armor display and test four items/swap/break/reload. Observe Axolite R6 geometry; if only vanilla biped geometry renders, log **ARM-T03 FAIL/INCOMPLETE**, not a false PASS.
6. Visit **both seeds** and protect the user's six-throne layout. Test new blocks in courtyard/walls; no automatic schematic rebuild.
7. Then investigate visual legacy glass and Pearl z-fighting, Allfather seat/collision and screenshot crash if reproducible, while preserving the passing Gradle state.
8. Separately resume V32 Reef.IO P0 and boss/companion/MP tests; avoid collapsing these major systems into a decorative art acceptance check.

### Evidence log template

Use `[DATE | BUILD/ZIP | TEST ID | WORLD/CONFIG | OBSERVED RESULT | PASS/FAIL | FILE/SCREENSHOT]`. Screenshot evidence should include block ID, facing/state, render backend and comparison case. **A successful compile never silently marks runtime rows green.**

---

## 14. Active patch inventory and application safeguards

These filenames represent **handoffs or superseded versions**, not a list to apply indiscriminately. Always diff against the user's currently compiled working source.

| Source family / artifact | Status and caution |
|---|---|
| `TOTA_PrePalace_Integrated_Overlay_2026-11-29_80pct_NO_GLOW_NO_TRANSLUCENCY.zip` | Latest early pre-palace Allfather base in that series: 0.8× and no whole-model glow/translucency. Older variants should not overwrite it. |
| `TOTA_VIS12_Full_Emissive_Detox_OPAQUE_MASKS_FIX.zip`, related alpha correction overlays | Replaces earlier half-transparent glowmask mistake; correct alpha/mask criteria. Confirm against current actual source before reapplying. |
| `TOTA_Celestial_Palace_Seed_Two_Courtyard_Remix_Overlay.zip`, `TOTA_Seed_Two_Odd_Axis_Stairs_Overlay.zip`, reuse/trigger diagnostic overlays | Palace prototype lineage. **Seed Two already works** in the user's test. Don't overwrite with an earlier broken/compact seed. |
| `TOTA_Axoloto_High_Priority_Visual_Materials_Overlay_8_Chiseled.zip` | Authoritative eight-character, golden sand, stair/bark/Pearl/material source set; supersedes initial 7-character priority ZIP. |
| `TOTA_COMPAT04_Vulkan_Essential_Screenshot_Focus_Refinement.zip` | Three-Java-file logging/safety refinement; preserve existing COMPAT-01–03. No proven GPU device-loss fix. |
| `TOTA_Celestial_Palace_Expansion_Windows_Safe_Paths.zip` | **Current palace expansion replacement**: 201 supported material families, glass shapes, 18 paintings, armor display. Supersedes overlong recipe-name ZIP. |
| `TOTA_Celestial_Palace_Building_Gallery_Armory_Expansion_Overlay.zip` | **Superseded / DO NOT reapply atop Windows-safe version.** 206-character paths caused 0x80010135. |
| `TOTA_Master_Patch_Docket_2026-11-28_Full_Updated.md` | Historical requirements and Allfather in-game observations; superseded by V33 where decisions changed. |
| Uploaded **Nov 23 V32 Master Roadmap** | Complete authoritative **pre-V33 history**, preserved below. |

### Merge collision / stale-data cautions

- Many new registry blocks/materials and item resources touch central Creative tab, client setup, block registration and language files; **a newer compilation is good evidence for syntax/wiring, not necessarily complete multiplayer correctness**.
- Windows extraction may partially copy files before `0x80010135`; search and remove only stale *generated long recipe IDs* from the earlier version, not unrelated content or the updated shortened IDs. Confirm no duplicate conversion recipes or ghost JEI entries.
- Avoid touching the user's restored Allfather base UV, the current chiseled artworks, the active Cosmic Sand worldgen migration, and Seed Two's successful activation when patching new systems.
- Packaging preference: **only changed and newly added files, with original `src/...` relative paths**, preferably one subdocket at a time and **one final ZIP**. Include report/checks/manifest and explicit unsupported/unverified items.

---

## 15. Deferred and future features (not silently completed)

- **Quests / progression:** FTB-Quests-like Temple quest and recipe-unlock chain, Ominous Stone tiers, technical invisible advancements, Easter eggs, thematic golden pickaxe joke — hold for alpha playthrough and migration design.
- **Merolotl village / Atlantis settlement generation:** Jigsaw pools, authored house/market/shrine structures, loot, trading/pathing and biome suitability. The high-quality Atlantis painting does not magically create the city in worldgen.
- **2×2×2 Aquarium Block axolotl habitat:** One bucketed axolotl per valid minimum habitat, safe storage/retrieval/pathing. Still separate from existing visual fish tanks and Reef cables.
- **Full Survival/Field Guide catalog audit:** may be larger than newest shape patch; do not assume registry items have valid progression simply because Creative placement works.
- **Allfather final entity/renderer acceptance**, complete AxoCthulu four-ring boss fight, multiplayer stabilization and dedicated server tests remain separate from the Palace decoration milestone.
- **Performance/atlas/thermal diagnostics:** keep ongoing so the integrated art and thousands of generated models remain playable on a modest integrated GPU.

---

## 16. V33 closeout criterion — when to say it's ready

For this development milestone's architecture to be called **accepted**, require at minimum: integrated Gradle/client/server load; shape-by-shape functional behavior in the Palace test world; glass correctly transparent and not fighting itself; all 18 selectable painting scenes visible at specified dimensions; armor display safely stores/renders/switches gear without spawned entities, with full custom 3D GeckoLib requirements either implemented or explicitly tracked as an unclosed requirement; no item loss/duplication, no Seed One/Two regression, and stable Vulkan+Essential use. Preserve Reef.IO V32 safety tests rather than assuming they've been rerun.

**As of this handoff:** **latest expansion reportedly COMPILES**, high-priority and architectural resources are **packaged**, many visual/gameplay checks are **pending**, and **V33 is not a multiplayer-certified release**. This is the truthful state to hand into the next development session.

---

## 17. Historical preservation index

**Appendix V32 below reproduces the user's uploaded November 23 V32 master roadmap in full, including its own November 20, V31, V30 and original Reef.IO appendices.** The nested document headings may restart numbering; that is historical content, not a newer instruction to ignore V33.

Major **explicit V33 overrides of archived text**:

| Archived material | V33 authoritative replacement |
|---|---|
| Lavender Celestial Sand / stage-5 lavender terrain | **Silver-white Cosmic Sand** is natural Cosmic Realm surface; **gold Celestial Sand** comes from Cosmic Sand+Stardust at **8 output**. Lavender applies to Celestial **Glass** instead. |
| Old sample/rejected chiseled faces | **8 user-authored 16×16** character silhouettes, including Merolotl on Chiseled Polished Emerald. |
| 6 drive slots per Reef / direct-only hookups | **2 drives per Reef**, aquarium cable network and pooled 4/2 per powered Conduit. |
| Wave Megolotls in AxoCthulu fight | **Remove Megolotls from boss waves completely.** |
| Phase V tentacles shield boss HP | **Final boss is vulnerable to valid Cosmic Trident hits while tentacles live.** |
| Mandatory tentacle pair clearing / 10s downtime proposal | **Rejected**; not a binding requirement. |
| Original palette/recolored Allfather full glowing entity | Original UV restored; latest **0.8×, opaque, no model glow** until verified targeted change. |
| Old palace/seed as final map | Preserve working Seed One/Two, user's own **six-throne semicircle** and architectural courtyard design; final hand-built schematic not overwritten. |
| 7 chiseled designs | **8**, including Merolotl. |
| No architectural vertical shapes / no paintings | V33 BUILD-01–04 and ART-01: 201 material families, 19 glass types, **18 paintings**, block mannequin. |
| Old overlong Palace ZIP | **Windows-safe replacement** with 771 shortened recipe paths. |

---

## Appendix V32 — Complete preserved November 23 master roadmap

> **Historical source reproduced verbatim below.** Source: `Temple_of_the_Axolotl_V32_Master_Roadmap_Updated_2026-11-23(1).md`. V33 sections above supersede conflicts; V32's historical observations and unresolved items otherwise remain archived for continuity. SHA-256 of the original upload: `6374e0c8a0c39e8cb50fe7308b89d65d40c7ce060de6b8630b19f89060d27ea3`.

# Temple of the Axolotl — V32 Master Roadmap & Development Reconciliation

**Platform:** Minecraft 1.21.1 · NeoForge 21.1.x · GeckoLib 4.7.x  
**Current snapshot:** 2026-11-23 (U.S. Eastern; some source archive timestamps cross into 2026-11-24 UTC)  
**Previous roadmap:** V32 Master Roadmap, 2026-11-20  
**Current workstreams:** Reef.IO Aquarium Network + Celestial Automation; Ethereal Abyss biome/wildlife expansion; Promise/companion/cinematic stabilization; release and multiplayer gates.  
**Evidence basis:** The supplied November 20 roadmap, the project discussion and screenshots from November 21–23, the delivered overlay ZIPs and their READMEs, and user-reported Gradle/in-game results. **This is a roadmap reconciliation, not an independent full integrated source build.**

> **Reading rule:** Sections 0–15 below are the CURRENT source of truth for changes discussed since the November 20 snapshot. Older direct-adjacency, six-drive, exclusive-tentacle-role, controller-count and V31/V32 plans in the preserved historical appendix are superseded where explicitly contradicted below. Appendix H preserves the November 20 master roadmap unchanged for traceability; *historical status must never override this update*.

---

## 0. Executive handoff — where development stands

| Workstream | Updated status (as of this conversation) | Critical next action |
|---|---|---|
| **V32 Aquarium Network** | Major source overlay delivered; user reported a successful Gradle compile. **Multi-controller power fix observed working in-game** (two occupied Conduits and powered Reefs/cables). Visual seam and channel-pooling follow-ups delivered. | Verify pooled caps, deliberate overload/recovery, multi-owner drive access, and chunkloading. |
| **Reef.IO drives and Dashboard** | Six-socket design superseded by **two sockets per Reef**. Drive-item persistence/owner locks source prepared. Dynamic Dashboard, JEI/EMI and Input/Output/Off controls delivered. Multi-controller visual-duplication correction delivered. | Verify exact item conservation, deduplicated counts, capacity, recipes, all machine panels and MP permissions. |
| **Celestial Grindstone** | New block, menu, filters, stored XP, curse removal, enchantment extraction and network automation source delivered. | Test crafting, each mode, XP valuation, items with components/treasure enchantments, automated filtering and full drives. |
| **Cosmic Brewing Stand** | Network recycle filters, output export, demand-based Ichor reserve production source delivered. | Verify 8,000/16,000 mB reserve, finite charge withdrawal, duplicate CDs across drives, no void/dupe. |
| **Decorative Aquarium** | Fish-bucket tank overlay delivered; user reported **Gradle compile with one warning**, and showed fish visually in-game. Direction-facing/pitch hotfix delivered. | In-game test steering, multiple independent tanks, reload/retrieve/break. 2×2×2 axolotl habitat **planned only**. |
| **Promise** | Idle tentacle mining assistance patch delivered and **user reported it helpful in-game**. Idle mining-arm combat patch delivered. | Validate combat borrowing, cooldowns, locomotion/swim priority, server/client visuals, MP. |
| **Companions / health** | Noodle 40 HP, Wrath 100 HP and Revival Lectern + Moai full-heal overlays delivered; shared target logic, wing masks, Noodle 0.45× render scale, docked non-push overlay delivered. | Recheck health/Innates, all three renderers, collision, owner defense and reloaded saves. |
| **AxoCthulu / Eldritch Waters** | Cinematic, arena-wide wave distribution, Promise boss exclusion and 1-tick Cosmic Trident hotfixes delivered. | Full four-ring fight, letter-by-letter center TITLE, Cosmic Trident Riptide/Loyalty, 240 HP Phase V, MP. |
| **Ethereal Abyss surface** | Four new biome resources + 18 wildlife dispositions and Jelly Shellshocked overlay delivered. Initial 42 compile errors fixed; **user reports Gradle works after compatibility hotfix**. | Verify biome placement in *new* chunks, natural spawns, hunting/thermocline AI and stings. |
| **Merolotl / Atlantis settlements** | Concept approved and developed; **no settlement structure-pool patch yet**. | Design modular structures, palettes, loot, settlement generation rules and NPC behavior. |
| **Release / multiplayer** | Not certified. User's test evidence is selective; several overlays compile only after local fixes and most features have not undergone full integrated gameplay regression. | Build latest combined source on backed-up dev world; run P0 matrix in §12 and 2–3 player tests. |

### Status and evidence terminology

- **DESIGNED / PLANNED:** requirement established or suggested; *no implemented source asserted*.
- **OVERLAY DELIVERED:** changed/new source or assets packaged; **not** a Gradle/in-game pass.
- **COMPILE PASS (user-reported):** user explicitly reported a successful local Gradle compilation after a given integration point. Does not validate later overlays or runtime mechanics.
- **IN-GAME PASS (user-reported):** particular behavior visibly observed, not blanket subsystem approval.
- **FIX DELIVERED / RETEST:** regression diagnosed and a hotfix produced; user has not yet confirmed the result.
- **OPEN / REGRESSION:** known bug, unimplemented requirement or unresolved check. No status is promoted without evidence.

**Evidence highlights:** (a) user reported “Gradle's happi” after the major aquarium automation overlay; (b) screenshot + statement confirmed two Conduits sharing a cable network delivered OowoOs after controller conflict fix; (c) user found that two powered Conduits with three Reefs still overloaded under unpooled limits, and a pooling fix was delivered, **not yet confirmed in-game**; (d) user reported the aquarium fish patch compiling with only `AquariumBlockEntity.java:72` `hasChunkAt` deprecation; (e) user found a 42-error AbyssBestiarySpecies method regression and later said the single-file compatibility hotfix works; (f) Promise mining borrowing was reported genuinely helpful while dismantling a Temple. None of these is an integrated multiplayer acceptance result.

---

## 1. Three-day development chronology (Nov 21–23)

### A. Reef.IO / storage modernization and UI

- Prepared/refined **physical item-bound Reef drive storage**: mixed tiers and exact components, per-drive byte/unique-type limits, owner UUID binding at validated first deposit, safe removal/reinsertion, no accidental storage rebind on Noodle swap. This replaces the older frequency-only storage lifecycle concept. **Keep physical drive contents protected regardless of network-power changes.**
- Expanded Reef.IO Dashboard recipe transfer: real 3×3 JEI selection, inventory-first ingredient selection, optional Reef storage fill, craft-result shift-click routing, input-restock and clearing controls. Compact GUI and dynamic workstation tabs only when connected; no permanent blank panels; closing Dashboard collapses open workstation panel.
- Added/updated Abyssal Chest **OFF → INPUT → OUTPUT** controls both per chest and centrally in Dashboard. INPUT means Repository → Reef drives; OUTPUT means Reef drives → Repository; MIXED means different connected chest settings. Safety and rollback required. Legacy ON maps to INPUT, OFF remains OFF.
- Companion Registry **UNDOCK** action, no duplicate ownership, plus Quick Pockets locked-slot right-click return and wheel blur repair. The existing multi-action wheel must remain open until explicitly closed; physical quickswap ring is item stacks, not armor auto-equip.
- Fixed release GUI double-blur regression for Celestial wheel, Book of Axoluthu and Companion Registry; added Reef Dashboard to Creative tab; corrected full-color custom spawn eggs and Temple Seeker compass 180° rendering.

### B. Visual / GeckoLib and Noodle regressions

- Replaced unsatisfactory reef/Divine Cluster OBJ rendering with GeckoLib-themed cute Coral Reef model and directional Divine Cluster model. Major selective/full emissive pass across creatures, equipment, weapons, Anvil, Cosmic Brewing, Watergate, lore blocks and Promise.
- GeckoLib 4.7.1 crash from **empty AutoGlowingGeoLayer glowmasks** addressed (Axolotl leggings, Bigfin Squid, Cluckles, Giant Basket Star); Noodle gills/fins were visually missing and major emissive masks rebuilt from original diffuse artwork, without geometry edits.
- Full emissive texture correction requested/delivered for all four Axolotl armor pieces, all Promise tentacles, Ghostfish, Glowing Sucker Octopus, Abyssal Jellyfish; red/jewel highlights on tameable Wrath; Above All and tameable Wrath **wing masks** rebuilt to avoid black holes. Confirm appearance on all animations at night.
- Baby Noodle **render-only size settled at 0.45×**, after 0.25× / 1.0× / 0.65× experiments. Goal: visually small, about **1.5 blocks long maximum**. Render scaling alone does **not** resize collision hitbox; verify actual length, laser muzzle and culling.
- Promise inventory mannequin locomotion spazzing isolated from world-space IK in the delivered patch. Earlier desire to preserve animated-torso roots, 200-tick mining cache and no first-person tentacle clipping remains a regression gate.

### C. Companions, combat, Eldritch Waters

- Corrected tameable Wrath from **60 to 100 HP**, including migration for old 60 HP saves; Above All baseline remains 100. Corrected wild/tamed Abyssal Axolotls from **24 to 40 HP**, including legacy 24 HP migration and Tank/Berserker scaling. Already injured companions must not be accidentally healed by a generic data migration.
- **Revival Lectern + Abyssal Torch Moai:** a valid summon from the shrine must fully heal the companion **even if it was alive when recalled**. Normal non-shrine summons preserve injury; ownership and true revival requirements remain enforced.
- Unified Abyssal Axolotl, Above All and tameable Wrath “auto-angy” targeting/owner defense; protected allied/tamed targets never attacked; Above All avoids auto-engagement while ridden, sitting prevents autonomous targets. AxoCthulu and shield tentacles retain immunity/target restrictions.
- AxoCthulu Crimson Awakening: existing **11 seconds / 220 ticks** with letter-by-letter **large center-screen TITLE** “Fine... I'll Drag You to the Depths Myself,” a Phase V title, crimson presentation, existing Cosmic Seas music; server-synchronized timing, no camera takeover. Four shield rings break **1→2→3→4**, boss remains invulnerable until Phase V.
- Fight waves distributed throughout the **512×512 Eldritch Waters arena** instead of being clustered; 5×4 spread with staggered spawns, tentacles nearer boss. Keep canonical four waves, Cosmic Trident shield interactions, **240 HP** final boss, max **24 HP per accepted hit**, only Cosmic Trident damages final boss, one Eye award per legitimate kill.
- Cosmic Trident bugfix prepared for failure to fire/return after charging: **1-tick** minimum for Cosmic/Axolite custom throw/Riptide path and stale thrown-projectile UUID cleanup. Vanilla trident unaffected; Riptide water/rain condition retained. **No post-fix user gameplay PASS yet.**
- Promise intentionally **cannot select AxoCthulu as combat target**, even in Phase V. Mining initially had two designated arms; idle combat/locomotion arms may now assist mining when actually free (up to eight arms). The complementary patch allows mining arms to assist combat when idle, with role priorities and separate cooldowns. **Latest idle borrowing supersedes V31’s strict ‘no cross-role borrowing’ rule.**

### D. Aquarium physical network and machine automation

- Built full-block, full-collision cyan framed **Aquarium Cable** with connected transparent water-like panels and traveling cyan border pulses; overload displays red. Interior glass faces should disappear against same cable blocks; glowing edge geometry split to avoid Z-fighting. Creative-tab entry repaired; held cable model 50% smaller in both perspectives. No survival cable recipe specified.
- OowoO Conduit now functions as controller: may connect aquarium cables from **four sides or beneath**, NOT above (top belongs to Noodle). Reefs connect **from beneath only**. Workstations generally accept sides/bottom; distinguish decorative aquariums from power cables.
- Coral Reef Drive console reduced from **six** to **two sockets**, one either side of animated pixel coral; old installed six-socket setup was dismantled before redesign. No retroactive six-slot placed-block migration required, but never wipe drive-item contents.
- A controller initially overloaded upon sharing a graph with another controller; hotfix allowed multiple. User demonstrated powered two-controller/two-Reef network. Follow-up capacity pooling makes **each actively Noodle-powered Conduit add 4 unique endpoint channels and 2 Reef slots** to the shared cable component, with no endpoint count for cables or controllers. Count **unique BlockPos**, not touching faces; an aquarium wrap counts one machine. Overload of either capacity shuts the component down and recovers when corrected.
- After two controllers showed phantom duplicate Dashboard item variants, a one-file read-aggregation hotfix deduplicated physical **Reef drive socket identities**; stored data wasn't actually copied. Retest multi-controller display/withdrawal and owner authorization.
- Third Celestial Workstation, **Celestial Grindstone**, introduced by smithing upgrade (base vanilla Grindstone, same established workstation upgrade ingredients). Manual grindstone-style repair/disenchant; **curses can be removed**; XP point refund weighted by enchantment type, rarity, treasure status and level following Infuser-*style principles* (the implementation is **not** a verbatim copy of Enchanting Infuser’s formula). Extract all enchantments/curses into an empty book by destroying equipment and awarding no XP. Internal XP store, filtered automation default OFF, automatic safe output transfer.
- **Cosmic Brewing Stand** now has filtered automatic celestial module/CD duplicate recycling, automatic output transfers, and **demand-driven** Diluted Ichor production. Tank capacity **16,000 mB**, reserve threshold **8,000 mB**; below reserve, withdraw only needed heat/water/catalyst sources, produce until ≥8,000 mB, then stop input drains. Do **not** constantly refill heat/water/catalyst banks. Existing 10% shard return maintained; no auto-processing when filters exclude an item.
- Decorative, **non-powered Aquarium Block** separate from cable added: connected glass, bucket-storage per block, one cod/salmon/tropical fish/pufferfish, visual fish swimming through connected Aquarium Blocks; retrieve fish bucket or recover on break. Aquarium fish yaw/pitch follow direction patch delivered; tank is visual fish display, not free world mob simulation. Docked Noodle non-push collision restoration patch delivered.

### E. Ethereal Abyss ecosystems and new worldgen concepts

- Thermocline fixes: all **18 new bestiary species** in subthermal tag; thermocline behaves like swimmable water for permitted species without negating the barrier for unauthorized mobs. Path-segment checks reduce circling; Angler/other language entry supplied. Natural dolphins and tropical fish in **Ethereal Abyss** restricted to **Y≥111**; not a rule for other dimensions or manual spawn/bucket use.
- Four new above-thermocline biome resources: **Jellyfish Fields**, **Coral Bloom Isles**, **Bubble Groves**, **Atlantis Gardens**. They supplement six existing Abyss biomes and have themed distribution/vegetation and wildlife spawns. Existing painted chunks aren't automatically repainted.
- All 18 bestiary creatures assigned distinct **PASSIVE / NEUTRAL / TERRITORIAL / HUNTER** temperaments, with depth/biome spawn preferences and appropriate pursuit. Jellyfish remain non-hunting but apply **Shellshocked I for 5 seconds** at close range with a **7-second per-player sting cooldown per jelly**. Existing boss/tentacle immunity unchanged.
- First biome patch accidentally dropped six `AbyssBestiarySpecies` visual/hitbox accessors, producing **42 missing-symbol errors**; one-file compatibility hotfix restored the original geometry/hitbox values, and user reported compilation now working.
- **Future (not implemented):** modular whimsical **Merolotl village / abyssal Atlantis settlements** on above-thermocline islands, plus larger aquarium habitats (minimum **2×2×2 connected Aquarium Blocks → one bucketed axolotl**). No new town pools, NPCs or axolotl tank housing were in the delivered biome/decoration patches.

---

## 2. V32 active network specification — latest authoritative rules

### 2.1 Physical network layout and visually connected cables

| Component | Connection / purpose | Channel use |
|---|---|---:|
| **Aquarium Cable** (`aquarium_cable`) | Full **16×16×16 collision**, six-direction branch/loop propagation; water-looking clear center; solid cyan emissive border; continuous pulse follows border from active Conduit toward endpoints. Same-cable adjoining transparent faces disappear; external outline remains. Red overload warning. | **0** |
| **OowoO Conduit** | Magic-powered controller, assigned real Noodle seated on top. Cable attaches **N/S/E/W or bottom**, never top. A Conduit is not a machine endpoint. | **0** |
| **Coral Reef Drive** | Physical storage and animated coral centerpiece; **only bottom-facing cable** counts. **Exactly 2 drive sockets**, left/right of coral. | **1 Reef + 1 endpoint** |
| **Reef.IO Dashboard** | Central terminal for storage/crafting, machine interfaces, chest modes. | **1 endpoint** |
| **Abyssal Chest** | Local Celestial Repository + automatic INPUT/OUTPUT/OFF port. Many may be connected; ownership enforced. | **1 endpoint each** |
| **Celestial Anvil / Grindstone / Cosmic Brewing Stand** | Workstation capabilities as integrated in dynamic Dashboard. Workstations use lateral/bottom cable faces unless their particular machine implementation requires special handling. | **1 endpoint each** |
| **Divine Cluster** | Bounded chunkloading associated with powered graph; verify actual channel assignment and ticket scope in current source. | **VERIFY** (do not silently assume free) |
| **Decorative Aquarium Block** | Fish habitat/display. May visually adjoin other decorative aquarium blocks, but **never** connects electrically to OowoO cables. | **0, not a cable** |

**One unique physical endpoint counts once** even if five cable faces touch it, if branches rejoin into a loop, or if two Conduits reach the same Reef. Build a set of endpoint positions/identities, **not a sum of face connections**. Invalid faces do not connect visually or logically.

### 2.2 Controller channel pooling and overload

**LATEST RULE: per ACTIVE Conduit, +4 total machine endpoint channels and +2 Reef channels.** The pool is shared by all powered Conduits attached to one physical cable component. A Conduit contributes only if its legitimately assigned/tamed Noodle is physically seated and qualifies to produce OowoOs. A controller with no valid docked Noodle contributes **0** capacity. The previous rule treating a second controller as automatic overload is **obsolete**. So is the intermediate non-pooled 4/2 cap for an arbitrary number of controllers.

| Powered Conduits in connected graph | Max distinct total endpoints (Reefs + workstations) | Max Reef endpoints | Examples / validity |
|---:|---:|---:|---|
| 0 | 0 | 0 | Offline, no free capacity |
| 1 | 4 | 2 | 2 Reefs + 2 workstations; 4 workstations only; **3 Reefs invalid** |
| 2 | 8 | 4 | **3 Reefs + 1 Dashboard valid**; 4 Reefs + 4 workstations valid |
| 3 | 12 | 6 | Pool grows linearly with valid seated Noodles |

If **either** distinct-endpoint count exceeds total capacity **or** Reef count exceeds Reef capacity, shut down OowoO power to the affected connected cable component (all attached Reefs and network automation), display overload, **preserve data**, and automatically recover when count/power is valid again. An overloaded controller must not recursively erase its own contribution merely because output power is disabled: count independently verified seated sources.

**Important real-world finding:** Dual-Conduit operation was demonstrated after the controller-conflict hotfix; subsequent case “2 Conduits, 3 Reefs” found a network-wide hardcoded limit and caused an overload. Pooling correction was delivered, but that exact configuration needs a fresh gameplay pass.

### 2.3 Drive persistence, owner controls and inventory safety

- Physical drive ItemStack retains its **own** contents, unique/type and byte limits, and immutable verified owner on first valid deposit. Reef sockets use only two slots; physical drives may be moved/reinstalled without losing contents. Distinct enchantments/damage/components and collapsed grouping must survive.
- Controller frequencies stay Noodle-UUID keyed for assignment/display/authorization, **but frequency discovery cannot cause the same physical Reef drive to be counted twice**. Two controllers pointing to a shared cable graph must see one real item count and perform a single authoritative withdrawal.
- Owner-only operations: install, withdraw, carry/remove, dropped-drive pickup and wireless need server checks. Network power, connectivity and channel budgets must not silently rewrite drive ownership or wipe an inventory.
- Chest export/import operations are transactional and prevent duplication; if destination full/offline/unauthorized, leave or restore items at source. Workstation automation must stop safely without discarding products.
- Final installation has **2 drives per Reef**; Stage II references to 6 drives per Reef, 12/18 drives per Noodle, or front-of-Conduit chest reservation describe a historical design only.
- **Tier data from prior V32 Stage II:** Tropical Fish 112 entries ×32 native stack; Jellyfish 168 ×32; Ghostfish 168 ×64; Angler 224 ×128. These were prepared source capacities; regression-test against current item-bound storage and the two-socket model. Historical 32/32/64/128 item group allowances still need actual gameplay confirmation.
- Dashboard compact **3×3** crafting, JEI/EMI recipe transfer, local inventory first, network filler second, output routing and refresh must remain correct after multi-controller deduplication.
- Wireless slot 13 and Homing gating remain from earlier docket: same-dimension access while loaded/powered; cross-dimension only if the relevant seated Noodle has Homing, without granting chunkloading. Test against cable graphs and pooled controllers.

### 2.4 Aquarium cable visual acceptance

1. One block: full cyan framed silhouette, transparent water interior, solid full-block collision, proper Creative appearance.
2. Two touching cables: **the shared clear faces disappear**, not a floating blue sheet or 1-pixel sliver; corners don't Z-fight.
3. Straight runs, elbows, T/cross junctions, closed loops and **2×2×2 / 3×3×3** assemblies: connected outer silhouette continuous, no flicker, exposed end faces correct.
4. Powered: pulses move **along cyan border paths** from valid controller toward connected Reefs/workstations. Unpowered: no powered pulse. Overloaded: red warning (rather than pretending to be powered).
5. Held item: 50% first/third-person model scale. **Placed block remains full-sized**; collision and network graph unaffected.
6. Creative tab item visible. **No survival recipe currently specified**; leave recipe open until approved.

---

## 3. Celestial Workstation Expansion — concrete mechanics

### 3.1 Celestial Grindstone (new third Celestial Workstation)

**Creation:** Same established cosmic workstation Smithing Table upgrade pattern as Celestial Anvil and Cosmic Brewing Stand, with the **vanilla Grindstone** as base. Source overlay includes a recipe, block/menu/screen, render assets and Creative entry; exact recipe must be tested against actual registration.

| Operation | Player inputs | Output and XP |
|---|---|---|
| **Manual disenchant + purify** | Enchanted/cursed item | Return unenchanted item; remove regular enchants **and curses**, store XP points based on each removed enchantment's **rarity/type, treasure status, and level**. |
| **Manual enchant extraction** | Enchanted/cursed item + ordinary empty book | Destroy equipment immediately upon successful operation, output enchanted book carrying **all** recovered enchantments/curses; **0 XP reward**. |
| **Repair** | Matching damaged unenchanted gear | Vanilla-style durability combination; no fabricated enchant XP when nothing removed. |
| **Filtered auto recycle** | Eligible items from authorized connected Reef drives | Server-side intake, disenchant/repair, accumulate XP, return completed outputs automatically. Default OFF; **destructive book extraction not automatically enabled**. |
| **XP collection** | User action in real workstation GUI | Grant stored XP points safely; persist stored value; avoid level/point confusion or repeated collection. |

**Accuracy caveat:** Current overlay claims an **Infuser-inspired** rarity/treasure/level valuation, *not actual reuse of Enchanting Infuser implementation*. Requirement is to mirror its pricing principles and ideally reconcile exact values against installed dependency in a dedicated comparison test. Do **not** record exact Infuser parity as proven.

**Filter requirements:** whitelist/blacklist and item-type eligibility, default automation OFF, preservation of valuable/unfiltered enchanted items, safe server-authoritative transactions. When Reef drives are full, completed outputs stay in the machine and new processing pauses. A filter edit mid-cycle must not destroy unrelated items. Cursed equipped armor restrictions should not be bypassed merely by adding this machine.

### 3.2 Cosmic Brewing Stand (existing workstation, automated via Reef.IO)

- Keep all preexisting manual alchemy and celestial recycling mechanics. Network automation is additional and OFF by default.
- Four filter specimens each for eligible **Celestial Modules** and **custom CDs**, independently toggled ON/OFF. Respect duplicate eligibility across all distinct physical drives (two duplicates on different drives count). Existing **10% Shard of Divinity recovery** chance retained; preserve returned components and unconsumed input on failure.
- **Ichor reservoir:** 16,000 mB total; **minimum replenishment target 8,000 mB** (50%). Only while connected/powered and actual Ichor **below 8,000 mB**, fetch valid heat/water/catalyst supplies as needed and manufacture enough Ichor to reach at least target. Stop manufacturing and input withdrawal **as soon as target is met**. Do not continuously top up the three charges. Any leftover charges are retained.
- Existing manufacture ratio: **2 heat + 1 water + 1 catalyst → 1,000 mB Diluted Ichor**. Validate exact source conversions, no excessive stack consumption, cycle alignment near threshold, and survival of a manually filled larger tank.
- Recycling outputs, including recovered shards, automatically extract to connected Reef drives. Output blocked = keep item, stop; no drops/voids/duplications. Manual mode can still use the reservoir independently of the automatic reserve threshold.
- On overload, loss of Noodle power, unloaded chunk or owner mismatch, stop automation but keep liquid, supplies and all items saved.

### 3.3 Dashboard/machine integration

- Existing compact Dashboard tabs remain **dynamic**: only show connected workstation types; clicking active tab toggles panel; selecting another swaps panels; closing Dashboard resets closed; losing selected machine connections closes that panel. Do **not** reserve blank permanent GUI width.
- Machine tabs for Grindstone and Cosmic Brewing must provide real server menus/inventories and authorized automation/filter controls, not client-only imitations. Centralized Abyssal Chest Input / Output / Off stays available, with MIXED when multiple connected chests disagree.
- Preserve Celestial Anvil's separate inscription/transmutation functions, dye/XP slots, font formats and established workstation behaviors.

---

## 4. Aquarium environment — cable vs decorative tank vs future axolotl habitat

### Implemented/prepared decorative Aquarium Block (`aquarium_block`)

- Full-block decorative connected cyan-glass housing that **does not carry OowoO power** and uses no channels. Can join **other decorative Aquarium Blocks**, not automatically the cable graph.
- Right-click with **cod, salmon, tropical fish or pufferfish bucket**: store one original bucket item/components in each block entity. Vanilla fish model swims visually through connected tank volume, including adjoining blocks, without creating a real autonomous world fish entity; visual movement bounded to a local connected region (first overlay stated up to 12 blocks from home).
- Right-click with empty bucket retrieves original bucketed fish. Breaking occupied block must return fish bucket; ensure item save, variants, names, transfers, ownership, and chunk reload don't duplicate or erase it.
- Fish-model animation now has follow-path yaw and vertical pitch smoothing, independently cached per tank, and should appear underwater (no vanilla out-of-water flopping). **Fix delivered, runtime steering test pending.**
- The user reported local Gradle compile with one warning and posted a screenshot of aquarium fish. `LevelReader.hasChunkAt(BlockPos)` in `AquariumBlockEntity.java:72` is a **deprecation warning**, intentionally deferred, not a blocking error.

### Next aquarium habitat feature — PLANNED ONLY

- When a complete **2×2×2 connected Aquarium Block cube** exists (eight valid blocks), allow inserting **one bucketed vanilla axolotl** into that multiblock. Preserve original axolotl variant/data and let it swim through all eight blocks, turning/pitching with its trajectory.
- Need decide anchor block/entity for storage, exact multiblock detection and invalidation, ownership/retrieval when shape changes, coexistence with per-block fish, capacity of larger volumes, bucket retrieval, and unloaded-chunk safety. **Do not mark implemented.**

---

## 5. Companions, Axoluthu's Promise, health and visuals

### 5.1 Health and revival

| Entity / system | Current intended behavior | Verification |
|---|---|---|
| Wild Abyssal Axolotl | **40 base HP** (20 hearts) | Legacy code had 24; hotfix source delivered; verify spawn/reload. |
| Tamed Abyssal Axolotl | **40 base HP** before innate modifiers | Legacy 24 migrated, retain Berserker/Tank; verify Noodle Registry/bucket migration. |
| Tameable Wrath | **100 max HP** (50 hearts) | Legacy 60 migrated; Above All and Fallen Wrath unaffected. |
| Above All | **100 max HP** | Existing baseline, verify no regression. |
| Revival Lectern + Moai | Successful authorized shrine **Summon = full heal**, even when alive but injured | Verify companion species, current modified max, owner, no free resurrection via ordinary Summon. |

**Innates rebase:** Berserker -20 flat HP with established multiplier logic, Tank ×2 maximum and other innate effects calculated using new 40 baseline; use correct attribute ordering, no duplication on reload. Original V31 24HP-based arithmetic in Appendix H is historical, not a new baseline test result.

### 5.2 Promise: role sharing and protection

- Eight tentacles still have original preferences: **combat pair**, **mining pair**, **four locomotion arms**. Roles are not destroyed; **idle borrowing is now explicitly permitted**.
- Mining: both dedicated mining arms and unused combat/locomotion arms may work; only arms genuinely idle may borrow; active combat, anchors and swimming strokes have higher priority. Up to eight mining-assist limbs; original mining validation, tool enchantments, oremining and **200-tick target cache** remain.
- Combat: idle mining arms (source IDs **1 and 5**) can assist after confirming not actively mining, anchoring or swimming. Keep own per-arm attack cooldown (at least 20 ticks), hit immunity and target policy; don't multiply a held weapon's special effects with auxiliary tentacles. Combat helpers use existing innate baseline (8 damage) rather than repeated weapon strikes.
- **Hard exclusion:** Promise must **never lock onto AxoCthulu**, including owner-selected target, automated combat, cinematic or Phase V. Legitimate Cosmic Trident-only boss damage remains.
- Existing first-person clipping, torso-root transforms, locomotion world-anchor synchronization and multiplayer remain high-risk regressions; don't claim the visual system finished because mining was helpful.
- User-reported evidence: **idle mining assist is useful in-game** for tearing down a used Temple. The later mining-arm combat assist overlay still needs specific in-game trial.

### 5.3 Companions and emissive regression gates

- Above All, tameable Wrath and Noodles share target eligibility/owner-defense. No allied tamed companion/friendly fire; honor sitting/riding and boss immunities.
- Tameable Wrath/Above All wing masks must not create black/transparent holes. Original texture/gill geometry not modified. Axolotl armor all parts, Promise all arms, Ghostfish, Glowing Octopus, Abyssal Jellies expected full diffuse-aligned emissive; ensure masks nonempty, dimensions and alpha respected, animated frames remain synchronized.
- **Abyssal Axolotl renderer scale 0.45×** latest accepted design; earlier 1× and 0.65× files are obsolete. Physical hitbox/interaction should align with a roughly 1.5-block-long appearance.
- Docked Noodle collision: proper owner-assigned seated Noodle must be **non-pushable even during temporary power loss or overload**, still interactable; undocking restores ordinary pushing. Overlay prepared; in-game regression test pending.

---

## 6. Eldritch Waters / AxoCthulu — current follow-up docket

**Keep dimension names separate:** **Ethereal Abyss** = thermocline / biome / wildlife world. **Eldritch Waters** = AxoCthulu encounter arena. “Eldritch Abyss” is not the correct name for either.

### Delivered encounter source changes (runtime verification pending)

1. All four shield rings must break sequentially **Ring 1 → 2 → 3 → 4**. Ring loss corresponds to the correct visible ring bone. Preserve the established four waves and the Cosmic Trident shield-hit interactions.
2. Wave mobs spawned **across** 512×512 arena using a jittered 5×4 distribution and throttled four per tick. Don’t bunch wave mobs at boss center; attack tentacles stay appropriately reachable near boss; maintain accurate remaining-enemies counters.
3. **Crimson Awakening:** 220 ticks / 11 seconds, existing animation. Center-screen Minecraft-style title appears **character by character**, not a boss-bar label; cinematic red atmosphere, Cosmic Seas soundtrack, server synchronization, Phase V display. No hijacked player camera.
4. Boss has **240 HP** in Phase V, accepts **Cosmic Trident-only damage** after cinematic, max **24 HP/hit**. Boss and floating attack tentacles remain immune to Shellshocked and Event Horizon execution, in every phase. Do not let Promise or companion auto-target bypass ring/phase guards.
5. Cosmic Trident custom use path gets **1-tick minimum** for throw/Riptide; Loyalty projectile state recovers from stale UUID only when genuine projectile no longer exists. Vanilla tridents retain their default behavior. Riptide normal rain/water requirement remains; actual Riptide launch/throw/return need in-game PASS.
6. Preserve legitimate boss defeat and one Eye of the Abyss per winning attempt for last-hit player, once-only awards, owner return handling and repeatability; check multiplayer synchronization and /kill admin cleanup (no rewards).

**Still open from historical B59–B71:** Verify portal Creative item and return, dimension pressure/fog suppression, true finite Void Sea arena, no natural spawns, one durable boss instance, disconnect/restart behavior, debug clearing unloaded entities, threat AI and attack tentacles, boss rendering scale/hitbox, portal return, persistent arena generation, trident projectiles and MP. Delivered source over the last three days is **not** proof of a complete B59–B71 end-to-end fight.

---

## 7. Ethereal Abyss surface biomes, spawns and 18-creature temperament matrix

### 7.1 Biome registration and terrain layers

**Four NEW ABOVE-THERMOCLINE biome definitions** from the latest overlay, intended from **Y=111 upward**:

| Biome ID | Surface/ecology identity | Spawn intent |
|---|---|---|
| `jellyfish_fields` | Lavender/cyan jelly meadows, coral and soft ambient life | **Much denser Abyssal Jellyfish** population than other surface biomes, compatible vanilla fish. |
| `coral_bloom_isles` | Bright whimsical coral island/shelf habitats | Peaceful/neutral reef fauna, fish, colorful plantings. |
| `bubble_groves` | Water/bubble-like blue-green flora, unusual shallow wildlife | Unusual marine species and decorative bubbles. |
| `atlantis_gardens` | Ornamental, calmer prismarine/amethyst-style gardens | Gentler wildlife; future Merolotl settlement-compatible region. |

**Existing six biome resources retained:** `abyssal_coral_shelves`, `abyssal_kelp_seas`, `abyssal_plateaus`, `abyssal_ravines`, `abyssal_sandbars`, `abyssal_seafloor`. The new set is a biome/terrain/spawn groundwork, **not** a finished city worldgen or an automatic conversion of already-generated chunks. Verify F3 biome IDs, terrain painter selection, feature scatter and population in **new/unpainted chunks**; test `/tota abyss reset` only in expendable backup worlds.

### 7.2 Every new bestiary species — disposition, purpose and tests

| Disposition | Species (18 total, names preserved) | Required behavior |
|---|---|---|
| **PASSIVE** (6) | Barrel Amphipod; Bigfin Squid; Giant Basket Star; Giant Oarfish; Leedsichthys; Vampire Squid | No auto-hunting player, ordinary ambient movement; sensible escape/survival if threatened. |
| **NEUTRAL** (4) | Cetus; Giant Isopod; Glowing Sucker Octopus; Supergiant Amphipod | Do not initiate attack; retaliate when genuinely attacked; cease pursuit after threat passes. |
| **TERRITORIAL / proximity-aggressive** (4) | Lusca; Sawtooth Eel; Seven-arm Octopus; Yeti Crab | Attack intruders at appropriate radius; disengage when distance/territory conditions end. |
| **HUNTER / active predator** (4) | Deep-sea Lizardfish; Jormungandr; Pacific Blackdragon; Pacific Viperfish | Track/hunt valid players and vanilla fish; do not circle endlessly at thermocline boundary. |

Preserve existing 18 species' model visual scales, head-only hitboxes, dimensions, head pivots, animation and individual spawn height/biome preferences; **these six source accessors were accidentally dropped then restored**: `visualScale`, `headOnlyHitbox`, `hitboxWidth`, `hitboxHeight`, `headPivotY`, `headPivotZ`. No further geometry retuning is authorized by the biome patch.

### 7.3 Thermocline, vanilla spawns and jelly sting

- The Ethereal Abyss thermocline spans its established boundary (earlier movement tests focused on **Y=101–110**). Permitted all **18 subthermal species** need true water-like swimming movement, fluid recognition, navigable path segments and full-speed, non-staggering traversal. The water behavior must **not** turn off collision/access restrictions for entities lacking the subthermal tag.
- Natural **dolphin and tropical fish** spawns must occur **only above the thermocline** in Ethereal Abyss, i.e. **Y≥111**. Do not affect regular Overworld spawning, manual buckets/spawn eggs or existing creatures.
- **Abyssal Jellyfish sting:** passive jelly cannot auto-hunt, but being within roughly **0.65 blocks of bounding surface** gives **Shellshocked I for 5 seconds**; proximity checked periodically and **7-second per-jelly/per-player** cooldown. Creative/spectator players ignored. Use the existing effect, not a second status-effect registry; protect boss/tentacle unconditional immunities.
- Spawn weight/presence, neutral retaliation and thermocline crossing all need **observed** tests; current evidence is supplied JSON/Java and a successful user compile following compatibility hotfix.

---

## 8. Merolotl / Atlantis-themed Ethereal Abyss settlement overhaul (FUTURE PHASE)

**Status: DESIGNED / NOT BUILT.** The upper layer should feel like an original **whimsical, owo-themed abyssal Atlantis**, not a directly copied cartoon town. A lively bright zone above the thermocline contrasts with the threatening deeper world. Jellyfish Fields is already prepared as a biome; actual settlement features/pools are still open.

**Settlements:** Modular jigsaw-style **Merolotl Village** structures on above-thermocline islands. Proposed variants: **Coral Hamlet**, **Reef Borough**, **Jelly Market**, **Shrine Village**, **Atlantis District**, with natural island/biome placement restrictions. Use user-authored or original thematic houses, shell/coral homes, sea-lantern lighting, bubble fountains, shops, sushi stalls, gardens, small shrines and Atlantis-style plazas; no copyrighted location/character replica dependency.

**Natural habitat:** Strengthen Jellyfish Fields as a visibly jelly-heavy biome; Coral Bloom Isles/Bubble Groves/Atlantis Gardens provide architecture/ecology variety. Spawn selection must respect upper-layer depth, island clearance and existing natural fauna. Whimsical structures must not intersect the thermocline barrier or break major portal/ruins placements.

**Pending implementation decisions:** intended Merolotl NPC behavior/trades, authored NBT/jigsaw pieces, structure spacing/separation and weighted pools, loot tables, land/water placements, pathing, structure protection vs existing region painter, decorative flora block set, village-specific sounds/music, multiplayer worldgen and performance. No new settlement patch was part of the 20-file biome/wildlife overlay.

---

## 9. Other recent features, assets, UX and deferred maintenance

### 9.1 Registration / item / model work prepared

- Reef model and Divine Cluster have GeckoLib assets after OBJ presentation was rejected; Reef front title “Reef.IO,” player inventory label placement and coral centerpiece retained. Visual scale ~two blocks of reef model is **not** two-block collision.
- R6 Axolite armor geometry/assets and complete emissive passes prepared; preserve the chosen R6 model and the custom original texture art instead of remodeling.
- 18 abyssal bestiary species received renderer scale/hitbox work in Nov 23 mega patch; Isopod and Yeti Crab movement and Vampire Squid emissive tips patched. Their later dispositions must not regress dimensions.
- Custom spawn eggs no longer washed out by vanilla tint for registered full-color artworks. Celestial Registry/Book, wheel UI Bones font, animations and dynamic visible actions preserved through fixes.
- Third-person held Aquarium Cable item size reduced to half; world block untouched. Creative tab contains cable and Celestial Grindstone after correction. The separate Aquarium Block also has Creative entry; test both.
- Cosmetic water/sky features (Starry Seas, celestial sky overlay toggle, Abyssal Lantern oscillating dynamic light) remain earlier docket commitments and should not be marked complete from this series.

### 9.2 Warning cleanup ledger — DEFERRED, not required for runtime PASS

1. `src/main/java/com/devaxo/templeoftheaxolotl/reef/AquariumBlockEntity.java:72`: `LevelReader.hasChunkAt(BlockPos)` deprecated; user observed exactly one warning after aquarium build.
2. `src/main/java/com/devaxo/templeoftheaxolotl/abyss/AbyssTerrainEvents.java` lines ~195/204/209: earlier `hasChunkAt` warnings; line numbers may change after wildlife/worldgen edits; re-find rather than blind edit.
3. `SecondFallCorruption` / `WaifuAxoluthuPlayerLessons`: additional `hasChunkAt` deprecations previously noted. Check actual current positions before modifying.
4. `DivineClusterBlock.java` old `BlockState.rotate(Rotation)` deprecation; cosmetic code cleanup only after functional block facing tested.
5. EnchantmentHelper deprecations and other Java-21/NeoForge API warnings as reported in earlier source docket. Avoid doing warning churn in high-risk gameplay patches.

### 9.3 Regressions to keep on release radar

- GeckoLib “glowmask must have at least one pixel” crash on fully transparent masks; verify all registered auto-glowing textures have nonzero alpha and correct sizes/frames.
- Noodle geometry/scale vs hitbox/laser alignment; Wrath and Above All wing alpha cutouts; character inventory-preview locomotion spazzing.
- Aquarium cable exposed corner Z-fighting, interior transparent slivers, Creative registration; red overload state and cyan pulse flow in multiplayer.
- Two Conduits show duplicated Dashboard quantities/variants; patched aggregation needs re-test with two owners and exact item components.
- Any automated workstation must never run with an unauthorized drive, power lost, output full or unknown recipe. Recipe/XP book extraction must not consume input twice on UI refresh.
- Worldgen status: older painted Ethereal Abyss land won't inherit new biome assignments without controlled regeneration; new spawn tables and village plans are not retroactive.
- Older Vanilla/Modded versions, resource-pack shader compatibility, LAN/Essential and multiplayer ownership remain release gates.

---

## 10. Patch/overlay lineage and application cautions

**Important:** This is an *evidence / source history*, not a recommendation to reapply every overlay indiscriminately. Later overlays replace earlier versions of the **same Java file**. Since the user has already integrated and compiled some local fixes, start from the actual **latest working project state**, not the old November 20 source, and diff before applying anything.

| Relative order / family | Delivered source overlay(s) | Current authority / supersession |
|---|---|---|
| Reef storage + initial UX | `Temple_of_the_Axolotl_11-23_MegaPatch_Overlay.zip`; Dashboard crafting/JEI hotfixes; Quick Pockets / Registry UNDOCK | Historical six-drive logic superseded by aquarium network; item-bound drives, Recipe/QoL and permissions retained. |
| GUI / models | `Temple_Release_GUI_Blur_Creative_Tab_Hotfix.zip`; `Temple_Visual_Emissive_GeckoLib_Overhaul_11-23.zip`; R6 armor overlay | Preserve latest blur suppression and GeckoLib model assets; avoid reverting to OBJ. |
| Emissive crash/regressions | `Temple_GeckoLib_Empty_Glowmask_Crash_Hotfix.zip`; `Temple_Noodle_Glow_Ethereal_Abyss_Thermocline_Fixes.zip`; `Noodle_045x_AboveAll_Wrath_WingGlow_Hotfix.zip` | **0.45× Noodle scale** latest; 1× and 0.65× ZIPs obsolete. |
| HP/ritual/targets | `Tameable_Wrath_100HP_Health_Fix.zip`; `Noodle_40HP_and_Revival_Shrine_Full_Heal_Hotfix.zip`; `Shared_Companion_Whitelist_AxoCthulu_Cinematic_Overlay.zip` | Preserve migration/owner checks; old 60/24 HP targets obsolete. |
| Boss/trident/Promise | `Temple_AxoCthulu_Title_Arena_Waves_Promise_Trident_1Tick_Hotfix.zip`; `Promise_Idle_Tentacles_Mining_Assist_Overlay.zip`; `Promise_Idle_Mining_Arms_Combat_Assist_Overlay.zip` | Latest combat-arm borrow patch applied **after** mining-assist and boss-exclusion files. |
| Main network and machines | `Temple_OowoO_Aquarium_Network_Celestial_Automation_Overlay.zip` | Retires six Reef drive sockets, provides cables and Grindstone + Brewing automation. |
| Aquarium cable rendering | `Temple_Aquarium_Cable_Seam_Corner_Creative_Hotfix.zip` | New nonoverlap corner models, hidden shared glass faces, Creative entries. |
| Dual controllers and pool | `Oowoo_Multiple_Controllers_Power_Hotfix.zip`; `OowoO_Pooled_Channels_Aquarium_Cable_Held_50pct_Hotfix.zip` | The **pooled channels + half-size item ZIP replaces standalone `OowoO_Pooled_Channel_Capacity_Hotfix.zip`**. Do not revert to nonpooled two-Reef cap. |
| Dashboard duplication | `ReefIO_MultiController_Dashboard_Display_Dedup_Hotfix.zip` | Count each physical Reef socket once; preserve the real storage backend. |
| Decorative aquarium | `Temple_Decorative_Aquarium_Fish_Block_Overlay.zip`; `Aquarium_Fish_Orientation_Docked_Noodle_NoPush_Hotfix.zip` | Latest combined two-file patch supersedes standalone fish direction hotfix; applies docked no-push too. |
| Biomes / wildlife | `Temple_Ethereal_Abyss_Surface_Biomes_18_Wildlife_Jelly_Sting_Overlay.zip`; `Temple_Ethereal_Abyss_42_Gremlins_Species_Compatibility_Hotfix.zip` | **Compatibility ZIP must be on top**; restores six hitbox/scale accessor methods while preserving dispositions. |

**Known possible merge collisions:** `TempleOfTheAxolotl.java` (Creative tabs/registrations); `AbyssalAxolotlEntity.java` (40 HP/targeting/no-push); `PromiseActions.java` (boss exclusion + both idle-borrowing patches); `ReefDashboardMenu.java` (JEI/QoL/network/dedup); `AbyssBestiarySpecies.java` (old physical dimensions vs dispositions). **Patch by content/diff, not merely ZIP date.**

---

## 11. Updated test matrix — acceptance by subsystem

**All status cells below are PENDING unless a specific user-reported result appears in Section 0.** Run on a backed-up developer save. Never run destructive worldgen reset on the valuable gameplay world.

| ID | Priority | Acceptance test | Status |
|---|---|---|---|
| **NET-01** | P0 | Noodle docks, owner/UUID validated, powers controller; cable pulse and Reef power | **Observed two-controller power in-game**; other variants pending |
| **NET-02** | P0 | One powered Conduit: 4 total endpoints incl ≤2 Reefs; 3 Reefs triggers red overload | Pending |
| **NET-03** | P0 | Two powered Conduits: 8 endpoints incl ≤4 Reefs; **3 Reefs + Dashboard works** | **Previous hard-cap failed; pooling fix delivered, retest** |
| **NET-04** | P0 | Unpowered / empty Conduit contributes 0 pool; no phantom power | Pending |
| **NET-05** | P0 | Wrapped workstation/five cable faces uses exactly 1 channel; loop 0 | Pending |
| **NET-06** | P0 | Reef accepts cable from underside ONLY; controller from sides/bottom NOT top | Pending |
| **NET-07** | P0 | Add/remove endpoint or Noodle: all-or-nothing overload/recovery, no lost inventory | Pending |
| **NET-08** | P1 | Full block collision, glass joins, no Z-fight/slivers, animated cyan edges/red overload | Early visual defects observed; hotfix delivered, retest |
| **NET-09** | P1 | Cable/Grindstone in Creative, cable held size half, placed size full | Pending |
| **NET-10** | P0 | Divine Cluster loads/releases bounded chunks on powered graph, save/restart safe | Pending |
| **STO-01** | P0 | Every Reef presents 2 distinct drives left/right of coral; removal/persistence across reload | Pending |
| **STO-02** | P0 | Tier capacity/type/byte accounting, full indicators, variant grouping, no overflow/void | Pending |
| **STO-03** | P0 | Multi-controller Dashboard one real drive count, no phantom duplicated variants | **Bug observed; dedup hotfix delivered, retest** |
| **STO-04** | P0 | Drive owner-bound, unauthorized access/pickup denied, Noodle swap keeps drive contents | Pending |
| **STO-05** | P0 | Chest OFF/INPUT/OUTPUT, per-chest & Dashboard mixed control, no transfer loops | Pending |
| **STO-06** | P1 | Dashboard real connected workstation tabs, no permanent empty panels, collapses on loss | Pending |
| **STO-07** | P1 | 3×3 crafting + JEI/EMI autofill inventory-first, quick-withdraw, shift-output | Pending |
| **STO-08** | P0 | Wireless authorization/Homing, loaded/powered and cross-dimensional gating | Pending |
| **GRD-01** | P0 | Celestial Grindstone smithing upgrade from vanilla Grindstone and proper Creative GUI | Pending |
| **GRD-02** | P0 | Disenchant curse + ordinary enchants, preserve item, correct stored XP-point values | Pending |
| **GRD-03** | P0 | Book extraction preserves enchants/curses, destroys equipment exactly once, 0 XP | Pending |
| **GRD-04** | P0 | Repair matching worn items; no invented XP on enchant-free merge | Pending |
| **GRD-05** | P0 | Auto filters whitelist/blacklist default OFF, no valuable item consumed unexpectedly | Pending |
| **GRD-06** | P0 | Output to real drives; full/offline/owner mismatch stalls safely | Pending |
| **BRE-01** | P0 | Brewing Ichor below 8,000 triggers only needed ingredients and stops at half | Pending |
| **BRE-02** | P0 | Separate module/CD filter toggles, only eligible duplicates recycled | Pending |
| **BRE-03** | P0 | Two duplicate CDs on distinct drives recognized only once each as ingredients | Pending |
| **BRE-04** | P0 | 10% shard process, output auto-extracted; full network retains output | Pending |
| **AQU-01** | P0 | Fish bucket insert/retrieve/break/save components and no duplicate items | Build/in-game fish shown; detailed behavior pending |
| **AQU-02** | P1 | Fish yaw/pitch follow path for multiple separate tanks, no flopping | Orientation fix delivered, retest |
| **AQU-03** | P1 | Decorative Aquarium Blocks connect only to each other, no OowoO/hidden channels | Pending |
| **AQU-04** | P2 | **2×2×2 axolotl** insertion, safe housing, variant and removal | **PLANNED ONLY** |
| **CMP-01** | P0 | New Noodle 40 HP, Wrath 100 HP, reload/Registry/bucket migration, innates | Hotfix delivered, retest |
| **CMP-02** | P0 | Shrine Summon heals living/recalled companion to real max; ordinary Summon doesn't | Hotfix delivered, retest |
| **CMP-03** | P1 | Docked Noodle non-push even when overloaded; undocked push works | Hotfix delivered, retest |
| **CMP-04** | P1 | Above All/Wrath/Noodle shared hostile whitelist without ally harm | Hotfix delivered, retest |
| **PRM-01** | P1 | Idle combat/locomotion arms assist mining; true busy arms reserved | **Mining usefulness observed; full matrix pending** |
| **PRM-02** | P1 | Idle mining arms assist combat only when free, valid targets/cooldowns | Hotfix delivered, retest |
| **PRM-03** | P0 | Promise cannot target AxoCthulu; no illegal boss damage | Hotfix delivered, retest |
| **PRM-04** | P1 | First-person rig, swimming IK, inventory mannequin, 200-tick target cache, multiplayer | Pending |
| **BOS-01** | P0 | Ring 1→2→3→4, wave rosters, 512×512 spread, tentacles near boss | Pending |
| **BOS-02** | P0 | 11s center title typewriter and Phase V; multiplayer sync and Crimson fog/music | Pending |
| **BOS-03** | P0 | Final 240 HP, Cosmic-only, 24 HP hit cap, Eye reward exactly once | Pending |
| **BOS-04** | P0 | Cosmic Trident 1-tick throw/Riptide/Loyalty actually fires/returns | Regression fix delivered, retest |
| **BIO-01** | P0 | Four new Ethereal Abyss upper biomes generate Y≥111 in new chunks | Biome source present, runtime pending |
| **BIO-02** | P1 | Jellyfish Fields jellies markedly denser; Shellshocked 5 s / 7 s cooldown | Pending |
| **BIO-03** | P0 | All 18 dispositions and spawn/depth preferences correct; 6/4/4/4 split | Compile corrected, runtime pending |
| **BIO-04** | P0 | 18 subthermal-tagged creatures swim thermocline at water-like speed, no donuts | Pending |
| **BIO-05** | P1 | Dolphin/tropical fish natural spawn ONLY Y≥111 in Ethereal Abyss | Pending |
| **BIO-06** | P2 | Village / Atlantis jigsaw pools, NPC and loot | **PLANNED ONLY** |
| **REL-01** | P0 | Latest integrated Java/resources compile and client/server launch | **Individual compile reports only; full latest integration pending** |
| **REL-02** | P0 | Save/reload, NBT/item/XP/fluids conservation, no chunk-ticket leaks | Pending |
| **REL-03** | P0 | 2–3 player power ownership, Dashboard permissions, companions, boss, wildlife | Pending |
| **REL-04** | P1 | GeckoLib emissives/armor/wing alpha, Noodle render scale, render culling | Pending |

---

## 12. Recommended next implementation and testing order

### Phase V32-F — stabilize the already-delivered aquarium/automation sources

1. Snapshot and back up user's newest **working full Gradle project + test world**. Build directly from that project; a random old source checkpoint will not contain later fixes.
2. Compile once with all current overlays integrated; treat the user-reported latest biome compile as a good sign, not final release certification.
3. **NET-01–NET-09** with the user's cyan-glass demo: one/two/three powered controllers, exactly 4/8/12 endpoints, Reef limits, empty controller, loops and workstation wrapping. Check pulse continuity, red overloaded indication and recovery.
4. **STO-01–08** using tiny distinct item stacks, mixed items/components, two controllers + shared drives; check aggregate quantities, exact variants, owner restrictions, power loss and rollback before trusting large inventories.
5. **GRD-01–06 + BRE-01–04** using expendable enchanted items and small catalyst stocks. Include deliberately full drives and altered filters during processing.
6. **AQU-01–03**: two fish displays near each other, retrieving buckets, save/reload and directional swimming; **CMP-03** Noodle dock collision.
7. Run visual/companion/Promise/boss/bestiarian P0/P1 checks and then multiplayer, chunk unload/reload, and performance profiling.

### Phase V32-G — next design/implementation features

- **Axolotl aquarium multiblock:** complete 2×2×2 tank, original axolotl bucket/variant, smooth movement and safe invalidation. Decisions on larger tanks and per-volume stocking required.
- **Ethereal Abyss Merolotl / Atlantis structures:** jigsaw village building pools and island-placement rules, optional markets/shrines, ecology-specific architecture, actual gameplay/loot. Four upper-biome foundations already prepared; no structures currently.
- **Aquarium Cable survival recipe:** source ingredients and yield **not approved**; solicit user-designed pattern before adding.
- **Celestial Grindstone pricing fidelity:** compare Infuser's rarity/treasure/level values to current independent formula and tune only after tested numbers.
- **Optional QoL:** machine UI explanatory tooltips, frequency/channel diagnostic panel, per-machine filter preview and clear error messages; do not change existing user-approved compact Dashboard layout without a reason.

### Release boundary

No V32 release candidate until:
- complete integrated compilation and launch with dependencies;
- no P0 item/drive duplication, data loss, unauthorized cross-owner storage, miscounted power channels or crashes;
- major boss/companion mechanics and Abyss biomes pass the reported runtime acceptance matrix;
- performance stable with many cable branches, chunkloaders and ecological mob populations;
- multiplayer ownership, render, network sync and companion returns verified;
- lore, Field Guide, recipes, translations and progression documentation updated to actual behavior.

**Reminder:** Do not confuse V32's improvements with V31 or V30 release certification. Earlier incomplete multiplayer/Origin/Shallows/AI work stays open unless independently accepted.

---

## 13. Historical roadmap preservation policy

The November 20 master roadmap has substantial original work: V31 Baby Noodle Stages I–IV, training medals, Eldritch Waters B59–B71, V30 static audit, prior Reel.IO Stage I/II capacities and recipes, exact 9×9 Shipyard Crane patterns, Field Guide/JEI, Origin/Shallows, Axoluthu village AI and multiplayer tasks. **It is preserved in full below**, rather than silently replacing or compressing it.

**Supersession quick-reference:**

| Historical statement in appendix | Latest status above |
|---|---|
| Directly adjacent Coral Reef modules, 3 Reefs/18 drives and six sockets per Reef | **Full-block aquarium cable graphs; two sockets per Reef; pooled per-controller capacity**. |
| One controller or one Noodle frequency defines exclusive physical Reef network | Multiple powered Conduits can share a connected cable component; capacity pooled, drive identities counted once, ownership still enforced. |
| OowoO Conduit front face dedicated to Chest; only three free module faces | Conduit **sides + bottom** accept aquarium cables; top is Noodle seat. Reefs accept bottom only. |
| Chest Deposit To Reef ON/OFF | Central **OFF / INPUT / OUTPUT**, including per-chest control and MIXED. |
| V31 original Promise “exclusive role isolation, no cross-role borrowing” | **Idle-only bidirectional role borrowing** explicitly approved; active assigned work always wins. |
| Noodle base HP implicit 24 from earlier Berserker/Tank calculations | **40 HP** new baseline, migration and recalculated modifiers. |
| Tameable Wrath 60 HP | **100 HP** and migration. |
| AxoCthulu earlier 120 HP final / wave-clumped spawn | Latest intended **240 HP**, spread waves, 11-second title cinematic. |
| Earlier “Eternal/Eldritch Abyss” casual names | **Ethereal Abyss** biome world; **Eldritch Waters** arena. |
| Reef biome/settlement concepts not implemented | **Four upper-biome resources and temperament overlay delivered**; **Merolotl settlement structures and 2×2×2 axolotl habitat still planned**. |

---

# Appendix H — Full November 20 V32 Master Roadmap (preserved verbatim)

> **Historical archival content begins below.** It was written before the November 21–23 development work and contains now-obsolete assumptions. Read §§0–13 above first for the authoritative current state. The original body is included unchanged to preserve its historical source audit, exact recipes, test IDs and older plans.

# Temple of the Axolotl — V32 Master Roadmap & Reconciled Development Docket

**Platform:** Minecraft NeoForge 1.21.1  
**Roadmap snapshot:** 2026-11-20, end-of-session  
**Active development:** V32 — Reef.IO  
**Basis:** Uploaded V31 reconciled roadmap, uploaded V32 Reef.IO design docket, and the Stage I/II patch and compile-test reports in this conversation.  
**Status discipline:** "Prepared" means source overlay delivered, not a gameplay pass. "Compile reported PASS" is a user-reported local result for a specific patch set, not a full V32 build or runtime acceptance. The last Stage II GUI overlay has **no reported compile result** yet.

## 1. Executive status and next-session launch point

| Workstream | Current status | Next action |
|---|---|---|
| V31 Baby Noodle stages I–IV | Essentially complete in reported single-player tests; multiplayer outstanding | Preserve existing PASS results; test MP and remaining polish separately |
| V31 Eldritch Waters / AxoCthulu | Source present; substantial B59–B71 encounter docket open | Do not mark complete; resume after V32 test priorities |
| V31 Promise / first-person / arm targeting | Partial; known visual and targeting regressions | Revisit dedicated V31 carry-forward workstream |
| V32 Stage I — registries, recipes, aquatic loot | Overlays prepared; iterative compilation fixes reportedly passed | In-game crafting/loot/registration validation |
| V32 Stage II — Repository grouping, Noodle frequencies, Reef.IO storage/network | Feature overlays prepared; preceding integration patches reportedly compiled after fixes | **Compile final GUI overlay, then Stage I+II gameplay test** |
| V32 Stage III — integrated behavior/polish | Not separately scheduled as complete | Address gameplay findings and outstanding implementation gaps |
| V32 release / multiplayer | Not certified | Regression, MP ownership, persistence, and performance gates |

**Recommended first action tomorrow:** apply the final Stage II expandable/paginated storage overlay to the latest checkpoint if not already applied; compile; back up a test world; run the focused Stage I+II acceptance checklist in §6. Do not promote any test to PASS without an observed result.

## 2. What V32 Stage I delivered (source prepared; gameplay pending)

- Registered Reef.IO item/block families: OowoO Conduit, Coral Reef, Divine Cluster, Anemone Bundle, Coral Base, four fish drives, Jellyfish Stinger, Jelly Membrane, Ghostfish Scale, Angler Bulb, and OowoO Wireless Networking.
- Shipyard Crane 9×9 recipes for Conduit and Divine Cluster; ordinary shaped 3×3 recipes for drives and Coral Reef chain.
- Aquatic drop handler: Jellyfish Stingers 70% ×1 / 25% ×2 / 5% ×3 before Looting changes; Membrane 10% base, Angler Bulb 10% base; Ghostfish Scale 1–2 base. Looting and Lucky Stars exclusions/bonuses per current implementation, with gameplay distribution still unverified.
- **Important correction to older design docket:** The six-sided blue Nether wood block is **Warped Hyphae** (`minecraft:warped_hyphae`, Java `Blocks.WARPED_HYPHAE`), **not** `Blocks.WARPED_WOOD`. Preserve this correction in both block properties and crafting ingredient mappings.
- Multiple compile hotfixes were applied during development; user most recently reported no remaining compilation errors before the final GUI overlay.

## 3. What V32 Stage II delivered (source prepared; final compile and gameplay pending)

| Subsystem | Prepared functionality | Remaining qualification |
|---|---|---|
| Celestial Repository grouping | Same registry ID + exact stored display name group equipment; preserve distinct damage/enchantments/components | Test migration, exact withdrawals, crafting and group overflow |
| Bundle-style unstackable capacity | Each collapsed equipment group consumes **one real entry**, with a **shared** single-stack-item count limit: 32/32/64/128 by tier | Test groups at limit, splitting and all tier upgrades |
| Noodle frequency registry | UUID-keyed frequency, owner UUID access, Noodle-name display/rename sync | Test same-name Noodles, ownership and persistence |
| Persistent frequency inventory | Saved contents independent of seat/chunk power; exact variant transfers | Test reload, unload, rollback and item conservation |
| Fish drives | Tier definitions and mixed-tier capacity validation; six drive sockets per Reef | Test installed/removal/over-capacity behavior and actual UI |
| Conduit assembly | Horizontal front reserved for Abyssal Chest; three remaining sides for Reefs/Cluster | Test facing rotations, direct adjacency, 18/12 drive limits |
| Noodle power | Detect owned seated Noodle, register/refresh frequency, deny access when unpowered | Test actual assignment/pathfinding and seated combat |
| Abyssal Chest export | `Deposit To Reef` toggle and export integration prepared | Test initial flush, ongoing export, OFF, offline/full, no dupes |
| Wireless module | Slot 13, radial-wheel action, owner-verified same-dimension access | Test live wheel, menu, multi-frequency selection |
| Homing | Medal recognition and Conduit check for cross-dimensional access | Test actual trait on the seated Noodle, removal and offline denial |
| Divine Cluster | Per-assembly NeoForge chunk tickets with release logic | Test boundary spans and ticket cleanup; **no eager restart reloading** |
| Visuals | Cyan top-to-side power ripple; Soul Torch temporary wireless-item sprite | Verify visual appearance and performance |
| Final storage GUI | Repository group expansion/variant view; Reef.IO 45-position pages, navigation, deposit/withdraw controls; revision-based refresh | **Last overlay uncompiled/unplayed**; validate control item safety and exact-variant operations |

**Last overlay delivered:** `V32_Stage2_Final_Expandable_Paginated_Storage_Overlay.zip` (4 changed Java files + README). It passed ZIP integrity checks; local Gradle result was not yet reported. Prior source errors (including missing item registrations and `Blocks.WARPED_WOOD`) were resolved in iterative hotfixes according to user reports.

### Capacity reference (implemented design)

| Tier | Fish drive | Entries per drive | Native-stack multiplier | Shared capacity for an unstackable equipment group |
|---|---|---:|---:|---:|
| I | Tropical Fish | 112 | ×32 | 32 items |
| II | Jellyfish | 168 | ×32 | 32 items |
| III | Ghostfish | 168 | ×64 | 64 items |
| IV | Angler | 224 | ×128 | 128 items |

For normal 64-stack items, per-entry count is 64×multiplier; for unstackable variants, the **entire same-ID-and-name group** shares the tier's 32/32/64/128 allowance. Multiple full groups may occupy additional entries. Expanding the UI must not change storage consumption. Mixed-tier drives require actual per-drive capacity enforcement; the UI may present a simplified grouping view, which is a known verification point.

## 4. Locked V32 architecture and decisions (supersede historical drafts)

1. **One real Noodle per Conduit seat**; preserve UUID, owner, medals and innates. Power only while validly seated; maintain ranged sniping while seated without standing or chasing enemies. Assignment/pathfinding and unassignment controls still require gameplay confirmation and may require additional implementation.
2. **Four horizontal sides:** one front face for existing Abyssal Chest; remaining three faces accept only directly adjacent Coral Reefs or Divine Cluster. **3 Reefs = 18 drives**; **2 Reefs + 1 Cluster = 12 drives**. Old 4-Reef/24-drive statements are obsolete.
3. **Frequency = Noodle UUID**; display follows Noodle name; owner UUID exclusively controls access. Different Noodles do not silently share a network.
4. **Wireless:** slot 13 uses the existing registered OowoO Wireless Networking item, with temporary **Soul Torch** item texture. Same-dimension access needs loaded/powered Conduit. Cross-dimensional access requires **Homing on that specific seated Noodle**, with the same loaded/powered condition. Homing does not chunkload.
5. **Divine Cluster:** direct attachment only, load only chunks occupied by its own assembly, release on invalidation. **User-approved lightweight restart policy:** tickets are released/cleared on restart and restored only when the Conduit naturally loads and validates power; do not automatically wake all remote workstations on server start. This supersedes any blanket 'restore all on restart' implication in the original docket.
6. **Deposit To Reef:** exact label; ON transfers eligible existing items first then incoming items; OFF leaves local Repository alone. Failed/offline/full transfers leave items safely in the Repository. No destructive transfer or dupe.
7. **Repository and Reef.IO both support collapsed equipment groups:** same item registry ID + exact stored display name, ignoring differing damage/enchantments for grouping only; preserve exact item variants. Shared per-group capacity is the single-stack-item limit for the tier, **not** a separate allowance per variant.
8. **No electrical/fuel system.** Magic powered by the real seated Noodle; animated cyan ripple from top down sides.
9. **Recipe correction:** Conduit 9×9 uses Warped Hyphae, not `warped_wood` despite old V32 docket wording. Preserve exact full 81-slot pattern. Divine Cluster exact user grid has 14 direct Shards, 24 Stardust, 3 Hearts and 1 Orb (18 Shards total including Orb cost).

## 5. Outstanding implementation decisions / follow-through (not gameplay PASS)

- **Noodle assignment UI and pathfinding:** Verify the intended owner-initiated assignment, walk/perch/sit, unassignment, recall/summon/revive interactions. Detection of an already seated Noodle is not equivalent to full assignment automation.
- **Seated sniping:** Existing attack AI was intentionally left intact, but maintaining active ranged combat while seated has not been proven in-game.
- **Drive lifecycle:** Current backend keeps frequency contents separate from drive items; validate what happens when removing/replacing drives and whether a removed drive should physically carry data. The original docket marked data-bearing removable drives as a proposal, not an approved feature. Never silently destroy overflow.
- **Final GUI:** Verify group expansion, page transitions, 45-item Reef pages, group counters, variant selection, control-slot protection, inventory deposits and exact withdrawals. Final overlay compilation still pending.
- **Homing medal recipe:** No agreed crafting ingredients; do not invent recipe. Verify the existing Homing innate and medal registry integration.
- **Wireless module acquisition:** Item is registered with temporary Soul Torch appearance; final recipe and artwork remain open.
- **Final models/GUI polish:** Placeholder/basic blocks and menus may remain; dedicated Conduit/Reef/Cluster assets and visual presentation are not confirmed final.
- **Capacity consistency:** Test safe deposits after removal of drives; preserve items and permit safe withdrawal even when stored contents exceed current installed capacity. Investigate mixed-tier grouping presentation versus real capacity.
- **Performance:** Keep chunkloading per-assembly, no mass restart restoration; monitor MSPT, chunk ticket count, storage scans and repeated GUI refreshes.
- **Multiplayer:** Ownership, authorization, simultaneous transfers, player-specific frequencies, chunkloading and cross-dimensional checks are unverified.

## 6. Tomorrow's V32 Stage I + II gameplay test matrix

| ID | Priority | Test | Acceptance |
|---|---|---|---|
| V32-00 | P0 | Compile latest source; launch with dependencies | No errors; final GUI overlay included; no lost item registrations |
| RIO-T01 | P0 | Shipyard recipes | Exact 9×9 patterns, Conduit 81/81 slots, Warped Hyphae ingredient; Cluster correct totals |
| RIO-T02 | P0 | Facing/assembly | Chest on front; three valid module faces; 18-drive/12-drive maxima; invalid sides rejected |
| RIO-T03 | P0 | Drive tiers and capacity | 112/168/168/224 entries, ×32/×32/×64/×128; native stack behavior, mixed tiers, overflow |
| RIO-T04 | P1 | Aquatic loot | Jellyfish 70/25/5 baseline, Membrane/Bulb 10%, Ghostfish 1–2; Looting/Lucky Stars exclusions and bonuses |
| RIO-T05 | P0 | Noodle seat/power/combat | Owner assignment, UUID preservation, seated sniping, ripple on/off, no standing/chasing |
| RIO-T06 | P0 | Frequency identity | Same-name Noodles stay distinct, rename preserves data, owner-only access, multiple frequencies |
| RIO-T07 | P0 | Wireless/Homing | Slot 13 wheel and Soul Torch sprite; same-dimension works loaded/powered; cross-dimension only with seated Homing; offline denied |
| RIO-T08 | P0 | Divine Cluster | Only own assembly chunks, chunk-boundary coverage, power-loss release, no restart mass-loading |
| RIO-T09 | P0 | Deposit To Reef | Initial flush, ongoing export, OFF stops, full/offline retains items, no duplicates |
| RIO-T10 | P0 | Save/lifecycle | Save/reload, unload/reload, Noodle Recall/Summon/Revive, exact item conservation |
| RIO-T11 | P1 | Repository regression | Existing crafting, JEI/EMI, upgrade capacities, collapsed group limits, old-save migration |
| RIO-T12 | P1 | Multiplayer/performance | 2–3 players when available, ownership isolation, large inventories, stable chunk ticket/MSPT |
| RIO-T13 | P0 | New group GUI | Expand/collapse, paginate, exact enchant/damage variant withdrawal, navigation controls never enter storage |
| RIO-T14 | P0 | Drive removal | No deletion when capacity shrinks; withdrawals allowed; further deposits refused until room available |

**Suggested testing order:** V32-00 → T01/T02/T03 → T05/T06 → T13 → T09/T14 → T07/T08 → T10/T11 → T04 → T12. Back up the world before testing existing Repository save migrations and storage transfers.

## 7. V31 carry-forward and release gates

- **Baby Noodle V31:** Reported single-player passes for flight parity, Fetch landing, Heavenly Lamplighter, Phantom Prospector, Academy UI, ownership/Recall/Summon/Revive, and spent-trap breadcrumb visuals. Multiplayer remains open.
- **V31 residuals:** Cosmic and the Seas disc loot (S3-Q02); RNGesus curse exit/death isolation (S3-Q03); Fractured Origin gong (S3-Q04); broader per-Innate and Field Guide/JEI regression.
- **Eldritch Waters B59–B71:** Creative portal item, pressure/fog, wave aggro, boss spawn distance, trident damage gates, projectile speed investigation, HUD, tentacle behavior, renderer 3×, singleton persistence, finite 512×512 arena, debug clear, Void Sea biome. **All remain planned in the V31 source roadmap unless later separately tested.**
- **Promise:** First-person helmet/body clipping, mining target-to-arm correspondence, curved locomotion tethers, all four locomotion tentacles, multiplayer and underwater regressions; preserve finalized role isolation and motion rules.
- **Other historical V30/V31 work:** Merolotl equipment visuals/Axolite trident homing, Eternal Void XP/items, Axoluthu village AI, celestial skies/Abyssal Lantern, endgame rituals, progression/guide/JEI/EMI and release notes remain tracked in full in Appendix A.
- **Release boundary:** No V32 release candidate until Stage I+II runtime P0 checks, item conservation, save migration, owner authorization, performance and multiplayer gates have evidence. Do not infer V31 release certification from V32 success.

---

# Appendix A — Original V31 reconciled roadmap (historical source, preserved)

> The following is the complete uploaded V31 roadmap retained for traceability. Its older V32 boundary is superseded by §§1–6 above.

# Temple of the Axolotl --- V31: Eldritch Miseries

**Platform:** Minecraft NeoForge 1.21.1\
**Baseline:** Checkpoint - Eldrich Miseries.zip (unchanged uploaded source checkpoint)\
**SHA-256:** 3674c6e6b5dc7729c141e84f8a316170cc87d0f5c880ba3f090441ab0d14a464\
**Archive validation:** ZIP CRC check passed; 2,010 entries, 491 Java, 901 JSON, 363 PNG. Compared to original V30 source audit: 45 new files, 28 modified files, no deleted files (CRC comparison). Contains src only; no Gradle build or gameplay run performed for this audit. V31 is a development baseline, not a release candidate.

## 0A. Latest V31 field-test reconciliation — 2026-11-20

**Status authority:** This is a later user-reported single-player testing update, **not a fresh source-code audit or full multiplayer regression**. It supersedes the older 2026-11-19 Stage III/IV *status summaries and pending-test descriptions* where the newer results explicitly establish PASS. The historical audit, baseline SHA-256, earlier observations, and unrelated workstreams remain unchanged. The project has reached **Stage III and Stage IV essentially complete in single-player**, with multiplayer compatibility and a small residual polish docket still outstanding. **Do not label V31 fully released or multiplayer-certified.**

### Current stage roll-up

| Stage | Latest reported status | Qualification |
|---|---|---|
| I — Baby Noodle foundation | PASS (reported) | Preserve and regression-test foundation behavior |
| II — Training Medals | Functional progression and capacity/persistence behavior PASS (reported) | Prior nine recipe/guide PASS results retained; not every historical rejection test has been independently re-reported |
| III — Innates, synergies, dungeon QoL | **Essentially complete; selected mechanics PASS (reported)** | Remaining disc, curse, sound and broader per-innate verification are not silently closed |
| IV — Academy UI, companion polish, flight, persistence | **Essentially complete in single-player; selected mechanics PASS (reported)** | Multiplayer synchronization, final documentation, release checks remain |

### Latest confirmed single-player PASS results

- **Flight/movement parity:** Angelic Baby Noodles and Wrath match Above All's movement profile; normal flight speed **0.32**, catch-up flight **0.48**; walking and swimming parity observed.
- **Fetch/landing:** Noodles land and stay grounded during Fetch, then resume flight afterward. Angelic sitting descent is safe; Angelic fall immunity observed.
- **Heavenly Lamplighter:** Ghost + Angelic synergy scouts up to **10 blocks ahead**, hanging Soul Lanterns beneath suitable dark ceilings.
- **Phantom Prospector:** Prospector's bonus completed-Fetch-order roll remains **15%** base and increases to **30%** with Ghost synergy; lucky-find handoff produces gold particles and an **owner-only chat message**.
- **Medal packing and persistence:** A standard Innate occupies **one of five slots**; a **Demi** combines two normally incompatible Innates into **three slots**; the secret **Quasi** combines four Innates into **three slots**. Thus Quasi plus two ordinary one-slot Innates can represent **six Innates across five slots**. Synergy stacking and persistence were reported PASS.
- **Noodle Academy interface:** The existing Abyssal Companion Registry now exposes an Academy diploma/profile view, with a clickable **red-and-gold icon-only ribbon**, a pixel graduation cap on the left and a symmetrical gold five-point star on the right. The profile reads real server companion roster/saved entity data, including recalled companions, instead of displaying placeholder plus icons. It shows current/max HP, five capacity slots, applied Innates, learned count, Demi/Quasi grouping and synergy names/descriptions. Quasi is represented with a yin-yang icon plus two Demi medal icons; each Demi shows its pair. The established Registry categories, permissions and **Bones font** remain part of the design. User confirmed the final interface presentation working.
- **Companion ownership and lifecycle:** Owner permissions, Registry **Recall / Summon / Revive**, and companion persistence across world save/reload reported PASS.
- **Spent spawn traps:** Exhausted traps display **vanilla Red Nether Bricks** breadcrumbs; single-player visual behavior reported PASS. This does **not** establish multiplayer synchronization or every old-world migration edge case.

### Stage III/IV follow-through — not closed by these passes

- **Multiplayer (primary outstanding gate):** Test at least two and preferably three players for companion ownership, Academy/medal roster synchronization, Recall/Summon/Revive, Fetch and owner-only messages, Noodle flight rendering, trap breadcrumbs/loot ownership, per-player RNGesus cleanup, and portal/dimension return behavior. No multiplayer PASS is claimed; user currently lacks a multiplayer testing partner.
- **Field Guide and JEI/EMI:** Review Training Medal, Demi/Quasi and synergy descriptions against the actual implemented behavior; retain prior Stage II recipe/guide PASS without implying the final updated documentation was retested.
- **Cosmic and the Seas disc (S3-Q02):** Investigate missing/rare loot entry and distribution; no resolution reported.
- **RNGesus curse (S3-Q03):** Verify exit/death cleanup and player isolation; retain 5% proc chance; no final fix PASS reported.
- **Fractured Origin gong/bang (S3-Q04):** Identify the sound source before altering it; investigation remains open.
- **Broader regression:** Preserve prior per-Innate design requirements (Creeper Sense, Blink, Impervious, Devilish, Angelic, Berserker, Tank, Prospector, Ghost), fusion rejection/compatibility rules, no duplicated attributes, crafting/UI integration and cross-world persistence. The confirmed subset above is not proof of every historical acceptance checkbox.
- **Other V31 carry-forward:** Promise first-person/render/aim work, Eldritch Waters/AxoCthulu encounter docket, older V30 checks and release gates remain tracked under their original sections unless separately verified. Do not infer their completion from the Baby Noodle progress.

### V32 boundary — Reef.IO (design only; NOT implemented in V31)

The next proposed workstream is **Reef.IO**, an Abyssal, Mekanism-QIO-inspired storage network with wireless frequencies and tiered **tropical-fish-shaped storage drives**. There is **no electrical energy or fuel system**: an owner-assigned **Abyssal Axolotl** travels to and sits atop a new interactive **OowoO workstation**, continuously activating it. While active, animated luminous ripples emerge from the top center and flow down the workstation's sides. A workstation powers at most **four Coral Reef** storage blocks, each **directly adjacent on one of its four horizontal faces**. Each Coral Reef holds **six fish drives**, yielding **24 drives maximum per assigned Noodle/workstation cluster**. Frequency access and drive tiers are intended; exact capacities, recipes, GUI, permissions and inter-cluster aggregation remain to be finalized. **Do not count these design decisions as V31 source accomplishments.**

---

## 0. Latest development continuation — Baby Noodle Stages I–IV

**Update:** 2026-11-19. This section records subsequent reported trials and overlay descriptions, not a new source audit. The original checkpoint hash and historical findings below remain unchanged. Earlier planned work is not implicitly closed by this update.

### Stage status

| Stage | Status | Next action |
|---|---|---|
| I — Baby Noodle foundation | PASS (reported) | Preserve existing behavior; regression test |
| II — Training Medal infrastructure | 9 PASS reported, 8 tests carried forward | Integrated validation in Stage III |
| III — Innate abilities and dungeon QoL | Experimental overlay delivered; compile fix delivered | Finish mechanics, add Registry display, compile and test |
| IV — Final polish | PLANNED | Documentation, remaining UI polish and multiplayer/release regression |

### Stage I — retained baseline

- Oxygen capacity 9,600 ticks; recharge 50 oxygen ticks per second.
- Abyssal Egg recipe: Nether Star / Heart of the Abyss / Nether Star; Glow Ink Sac / Dragon Egg / Glow Ink Sac; three Kraken Limbs. Use at fully powered active conduit in Ethereal Abyss.
- Noodle ranged attack: 9 HP, 25-tick cooldown, 8-block range, five-tick dark-blue/cyan pulse anchored at snoot. Guard within 10 blocks of owner; Follow trails 3–8 blocks in 3D; Stay sits; no random wandering in Follow.
- Universal `/hey <name> fetch <minecraft:item> <amount>`: raw vanilla resource whitelist shared with autocomplete, excludes crafted/processed/stonecut materials; suspend previous mode during Fetch and restore on delivery.

### Stage II — Training Medals (retain)

Single existing item ID with data components for base, specialized, Demi and fused medals. Keep programmable command-book behavior. Base crafting grid: lapis block / empty / lapis block; string / glowstone block / string; gold ingot / feather / gold ingot. One base medal in starter bundle; creative availability. Five innate slots per noodle, standard innate costs one, fused pair costs three. Owner-only application; reject duplicates, incompatible combinations and excess capacity before consumption; persistence across reload and Registry Recall/Summon/Revive.

| Variant | Smithing template | Addition (base is Training Medal) |
|---|---|---|
| Creeper Sense | TNT | Gunpowder |
| Blink | Eye of Ender | Ender Pearl |
| Impervious | Netherite Block | Enchanted Golden Apple |
| Devilish | Magma Block | Blaze Rod |
| Angelic | Glowstone Block | Phantom Membrane |
| Berserker | Blaze Rod | Iron Sword |
| Tank | Iron Block | Diamond Chestplate |
| Prospector | Diamond | Iron Pickaxe |
| Ghost | Ghast Tear | Soul Lantern |
| Demi | Nether Star | Nether Star |

Demi catalyst occupies the template slot; specialized medals occupy base and addition in either order. Six incompatible but fusable pairs: Blink + Impervious; Devilish + Impervious; Angelic + Impervious; Devilish + Angelic; Berserker + Impervious; Tank + Impervious. Berserker + Tank naturally compatible. Ghost incompatible with combat innates (Creeper Sense, Berserker, Tank, Devilish), including those contained in fused medals; no Ghost fusion. Utility combinations still obey their individual incompatibilities.

Field Guide: one Training Medals entry directly below Companion Commands in Celestial Companions; 14 internal pages in tested overlay, not separate chapters for variants. JEI R shows base crafting recipe; U refers players to An Axolotl's Field Guide. Hide specialized smithing listings without disabling actual recipes.

**Reported PASS (9):** compilation/launch of Stage II; medal visible in JEI; R base recipe; U referral; hidden specialized listings; correct chapter position; all 14 pages render; all nine specialized recipes; Demi catalyst recipe.

**Pending (8):** all six fusions; invalid fusion rejection; five-slot capacity; duplicates/incompatibilities; non-owner rejection; consumption only on success; world reload persistence; Registry Recall/Summon/Revive persistence. These are carried into Stage III integrated testing, not marked passed.

### Stage III — completion docket

Experimental overlay and Compile Fix 01 delivered. Initial compile failed because LivingEntity.getMaxHealth() is final. Fix reportedly moves penalty into MAX_HEALTH attributes; successful recompilation has not been explicitly reported. No fresh source audit or runtime verification of the fixes was performed for this roadmap update.

| Innate | Intended behavior / completion criterion |
|---|---|
| Creeper Sense | Guaranteed one-shot against creepers only; accelerated attacks; verify targeting and cooldown |
| Blink | Long-distance teleport; rescue owner from lava/void by exchanging positions; noodle remains revivable. Finish safe destination handling |
| Impervious | Total damage immunity; verify all relevant damage paths |
| Devilish | Offensive damage/speed buffs and fire immunity; verify exact agreed values against source/prior design before tuning |
| Angelic | Full flight AI, fall immunity, temporary yellow stars with light level 7; finish flight and temporary lighting |
| Berserker | +100% damage, +100% attack speed, −20 max HP; verify attributes |
| Tank | +50% damage, +100% max HP, 30 armor, 20 toughness, −10% movement and attack speed |
| Prospector | 15% chance to double entire completed Fetch order, one roll per order, no extra time |
| Ghost | Peaceful utility, autonomous soul lantern placement at dark spots, 20% slower Fetch; no attack or Guard. Exact light threshold and conjure/placement constraints remain to confirm |

Additive percentages relative to base, flat changes applied after percentage changes. Berserker + Tank: 22.5 HP per hit, +90% attack speed, max HP = base HP × 2 − 20 (minimum valid health). Test all six fused effects and ensure neither effects nor stat modifiers duplicate after reload or Registry operations.

#### Stage III Registry display — moved forward from Stage IV

Use the existing Companion Registry. Provide a readable representation of applied innates, used/available capacity (five slots), fused pairs and their three-slot cost, synchronized with authoritative companion data. Must permit visual confirmation during innate application and persistence tests. Exact visual layout and interaction design await the user's idea; do not invent a new screen or finalize slot layout yet. Preserve existing Registry categories, permissions, recall/summon/revive and typography.

#### Dungeon field-test additions

| ID | Requirement | Status |
|---|---|---|
| S3-Q01 | Spent spawn traps visually become vanilla Red Nether Bricks, including empty rolls and older exhausted traps; retain block identity, one-use mechanics, 60/25/15 distribution and loot ownership. Shallows, Decoy and Origin; reload/chunk/MP persistence. | Experimental implementation reported; test pending |
| S3-Q02 | Cosmic and the Seas disc never observed in loot despite plentiful other discs. Inspect registry ID, loot entries, weights, tier and custom treasure pool; restore comparable rarity if missing, do not blindly increase odds. | Investigate |
| S3-Q03 | RNGesus curse observed persisting after escape. Inspect intended lifetime and cleanup; remove on Temple exit/death return, clear timers, prevent out-of-dimension triggering, per-player isolation. Preserve 5% chance unless explicitly rebalanced. | Investigate/fix |
| S3-Q04 | Intermittent gong/bang in Fractured Origin. Trace sound event and trigger; do not remove or tune before identifying. | Investigate |

Origin expedition took roughly 45 minutes even with cheats; user eventually used Spectator to traverse floors. Ricochet bouncing through hordes trapped at one-block corners was enjoyable; retain unless infinite loops or performance issues are demonstrated. Reassess navigation after breadcrumbs rather than immediately nerfing the dungeon.

### Recommended next implementation order

1. Confirm Stage III Compile Fix 01 builds and launches; inspect existing experimental changes before modifying.
2. Obtain user's Registry display design; implement and test display against real innate data.
3. Finish Blink, Angelic and Ghost; verify remaining six innate behaviors, attribute stacking and fused effects.
4. Finish dungeon investigations and breadcrumb regression; consolidate changed/new files only into one overlay with relative source paths preserved.
5. Complete Stage III acceptance checks below. Stage IV then focuses on final presentation, Field Guide accuracy, multiplayer regressions and release gates.

### Stage III acceptance checklist (pending unless explicitly reported)

- [ ] Compile/launch after Compile Fix 01 and completion overlay
- [ ] Registry shows actual innate identity, capacity and fused cost; updates on application and lifecycle changes
- [ ] All six Demi recipes and effects; both ingredient orientations; invalid fusions rejected
- [ ] Five-slot cap; duplicates/incompatibilities; non-owner rejection; consume only on success
- [ ] World reload and Registry Recall/Summon/Revive persistence
- [ ] Creeper Sense, Blink, Impervious, Devilish, Angelic, Berserker, Tank, Prospector and Ghost individually
- [ ] Berserker + Tank stacking; no duplicate modifiers; Ghost restrictions including fused combat innates
- [ ] Spent trap texture for empty/single/double; old traps; reload/chunk persistence; multiplayer sync; no respawn or loot regression
- [ ] Cosmic and the Seas loot investigation and corrected distribution if necessary
- [ ] RNGesus exit/death cleanup and multiplayer isolation
- [ ] Identify Fractured Origin gong source
- [ ] Stage II JEI and Field Guide regression

### Stage IV — remaining work

Finalize Registry visuals as needed after Stage III functional display, revise Field Guide from planned to verified effects, test multiplayer ownership and synchronization, complete regressions and release gates. The earlier Promise, Eldritch Waters and V30 carry-forward sections below remain tracked; their historical statuses are not overwritten without new evidence.

---

## 1. Status conventions

-   PASS (reported): user observed behavior during today's iterative trials; not a fresh test of this final checkpoint.
-   PARTIAL / FAIL (reported): observed defects or incomplete tests; later overlays do not establish a pass.
-   SOURCE PRESENT: confirmed source/resource in archive, not runtime verification.
-   PLANNED: no claim of implementation. Earlier requirements remain unless explicitly superseded.

## 2. Today's progress and lessons

  ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------
  Workstream                          Result and remaining checks
  ----------------------------------- ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------
  Ring of the One                     Multitool netherrack mining reported PASS after correction; retain Oreminer and vegetation behavior; ricochet/return and multiplayer retest.

  Axolite pickaxe                     Fortune III, Oreminer reuse and Wrath's Special independent bonus discovery; reward behavior reported PASS, including Ancient Debris. Preserve exact prior pools and iron harvesting tier for T1.

  Cosmic Trident                      Static appearance restored, reported PASS. Do not reintroduce animated texture plan. Third-person Axolite charging correction reported PASS; Cosmic and other perspectives retest.

  Starfall                            ConcurrentModificationException in StarfallBurst corrected by detaching due bursts before executing callbacks; source confirms two-pass queue processing. Simultaneous proc trial reported PASS.

  Magnet and Celestial Anvil          Dynamic item attraction no longer orbiting, reported PASS. XP attraction, both modules' independent reach, upgrades and persistence still need regression checks.

  Promise modules                     Dashboard, input, sync, rig, controller, anchor planner, actions, upgrades, wearable model/texture/animation and first-person mixins present. Not a completed end-to-end gameplay system.

  Promise locomotion                  Floor/wall/ceiling/End underside, sprint, fall catch, altitude and anchor spacing reported PASS in earlier trial. Later first-person and visually mirrored arm issues; subsequent trial described as much closer, not final PASS.

  Promise role isolation              L1/R1 combat; L2/R2 mining; L3/R3/L4/R4 locomotion. Earlier role tests passed, but L4 participation later questioned. Enabled idle and disabled dormant poses reported PASS; retain independent state.

  Promise targeting/render            Mining target-to-arm correspondence failed; mirrored visuals affected mining and locomotion. Straight mining/combat beams and curved locomotion beams initially passed, later locomotion curvature artifacts observed. Follow-up transfer/pose/adhesion corrections present in source; retest.

  Promise first person                Combat visible; mining first-person not verified. Severe body/helmet clipping observed. Later armor/equipment/head mixins present, but latest fix not accepted by field test.

  Armor compatibility                 Axolite vanilla armor slot and enchantability tag changes present; verify actual enchanting, durability, helmet hiding and third-person rendering.

  Credits                             Field Guide Special Thanks entries for BillBodkin and tr7zw present; firstpersonmodel license resource present. Verify required attribution/redistribution notices against actual reused code.

  Eldritch Waters                     Portal entry reported working via setblock, but no Creative inventory portal. Boss and tentacles visible. Encounter fails expected mechanics; see tomorrow's docket.
  ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

### Final Promise design to retain

-   Eight physical tentacles: exclusive combat L1/R1, mining L2/R2, locomotion L3/R3/L4/R4. No cross-role borrowing. Dormant Eternal Embrace only when function disabled; enabled idle and working poses independent.
-   Shift+Space with fresh Space edge activates locomotion; ordinary walking/jumping before engagement, Space ascend, Shift descend, neutral altitude hold. Keep Off Ground defaults OFF. Preserve one-anchor support, 3.5-block spacing, acquire replacement before releasing previous anchor, forward preference about five blocks and rotating reserve.
-   Curved locomotion tethers with cyan spectral suction cups aligned to surface; straight mining/combat beams; correct transform and world endpoint in first/third person, no duplicate arms. Beam diameter three times earlier thin beam. Hide all dormant tentacles and all head/helmet geometry in first person, retain body, arms, held items and non-head armor; third person unchanged.
-   Combat baseline for nonweapon held: unenchanted Netherite sword damage/speed (8 HP, 1.6 attacks/s); recognized weapon inherits its own properties, not additive. Ally immunity, no durability consumption, no duplicated Starfall callbacks. Shared cooldown remains a code/design verification point.
-   Mining rolling cubic volume, exact broken-block targets, tool/enchantment/Oreminer behavior, no durability or Supernova/bedrock bypass. Base reach 5, max 13; base volume 3×4×2 to 6×6×5 over eight upgrades. Kraken Limb one per tier, +1 reach and +3% base visual scale; XP costs 2500/3125/3907/4883/6104/7630/9537/11921 (49,607 total). Magnet Stardust upgrades, +25% base strength/tier; item reach 10--18, XP only with Anvil equipped, independent base reach 10.
-   Gift Promise on first bond; owner-controlled sharing, replacement policy still open. Preserve equipped-only module wheel and dashboard toggles.

## 3. Baseline source findings for tomorrow

-   EldritchWatersPortalBlock uses a loaded-entity AABB lookup before spawning at (0.5, 2, 42.5), with arrival (0,12,0). This is not durable singleton state; unloaded bosses can be missed. User reports a new boss every portal entry; exact trigger requires runtime reproduction. Per-player return data exists.
-   EldritchArenaBuilder stores perimeter progress on each boss, writes four columns/tick, x/z -256..255, y 5..89. This can repeat per duplicate boss. Move progress to dimension-level persistence. Generator is infinite flat deep_ocean with bedrock/stone/water layers; finite terrain is not implemented. No Void Sea biome definition found in mod worldgen/biome directory.
-   Renderer explicitly scales 5× and expands frustum by 120 blocks. Scale target 3×; retain physical hitbox, recalculate visual alignment/culling. Measured old ring radius \~56 blocks, estimated new \~33.6.
-   AttackTentacleEntity has empty goal registration but custom server tick logic: 66-tick emergence, nearest player within 64, excludes Creative/Spectator, blink and strike timing, 120 HP, 24 damage. Damage filter accepts thrown vanilla or Axolite-family tridents only; melee not accepted. Investigate actual projectile identity, synced animation state, ownership and test mode rather than assuming no AI code exists.
-   AxoCthuluEntity has persistent per-entity stage, roster and timers, cosmic damage gate, shield strike after wave roster clear and final HP 120 / damage cap 24. Roster removes only loaded dead entities; disappeared dead entities may leave stale UUIDs. Verify robust death accounting. No final phase completion test yet.
-   Existing wave schedule in source (preserve unless explicitly changed):

  ---------------------------------------------------------------------------------------------
  Wave          Merolotl     Megolotl    Axokraken   Axoleviathan   Attack tentacles after mobs
  --------- ------------ ------------ ------------ -------------- -----------------------------
  1                   20            0            0              0                             1

  2                   15            5            0              0                             2

  3                   10            5            5              0                             3

  4                    8            5            5              2                             4
  ---------------------------------------------------------------------------------------------

Existing source requires Cosmic Trident shield strikes after each wave's mobs and tentacles, then crimson awakening and final battle. Preserve shield strikes as progression actions, not HP damage, while implementing the explicit rule that boss HP is invulnerable until all four waves are beaten and final vulnerability is Cosmic-only. Confirm exact intended transition with user if needed; do not silently remove prior shield mechanics.

## 4. Tomorrow morning: GL-B59--71 (all PLANNED)

  ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------
  ID                                  Requirement and acceptance criterion
  ----------------------------------- ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------
  B59                                 Portal accessible as item in Creative/search; verify BlockItem, translation and model, entry and individual return. Do not invent survival recipe.

  B60                                 Eldritch Waters only: disable Abyss pressure, damage/penalties and pressure HUD, remove underwater fog; retain water physics and Starry Seas.

  B61                                 Wave Merolotls auto-aggro to valid arena participants, reacquire after death/exit; preserve normal mobs outside arena; avoid costly global scans.

  B62                                 Distant boss spawn; proposed \~150 horizontal blocks from arrival, verify geometry, visibility and encounter trigger range.

  B63                                 No trident auto-homing on boss in any phase; shielded HP immune to all damage, only Cosmic Trident accepted after four waves cleared. Preserve legitimate shield progression.

  B64                                 Investigate slow charge (including vanilla) and projectile travel; duplicate cleanup first, measure TPS/MSPT and projectile motion before changing physics.

  B65                                 Server-authoritative shield cracking bar, wave number and live enemies remaining; same for all participants, cleanup on exit/completion. 25% per wave illustrative only.

  B66                                 Functional attack tentacle behavior and animation; vulnerable to vanilla, Axolite and Cosmic tridents, immune to other attacks; verify hitbox, projectile/melee interpretation, roster death notifications and phase cleanup.

  B67                                 Renderer 5× → 3×, not 15×; unchanged physical hitbox, collision, health, damage, movement. Recheck eye alignment and attack visual origins.

  B68                                 One active dimension encounter, persisted UUID/state; join/rejoin/death/restart do not duplicate or reset. Handle unloaded boss and duplicate roster cleanup without rewards. Completion allows legitimate new encounter per existing rules.

  B69                                 Actual 512×512 generated arena x/z -256..255, exterior void, no water/terrain/structures outside; containment and one-time dimension-level generation, avoid unnecessary chunk loads.

  B70                                 OP/debug-only dimension entity clear, provisional /tota_dev eldritchwaters clearentities; all non-player entities including unloaded, reset encounter state/HUD, no rewards, retain terrain/portals/players and other dimensions. Report removal count, no immediate auto-respawn.

  B71                                 Void Sea biome everywhere in Eldritch Waters, zero natural spawns; scripted encounter spawning remains, Celestial HUD shows Void Sea.
  ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

### Suggested implementation order and migration

B68/B70 → B69/B71/B60 → B59/B62/B67 → B61/B63/B65/B66 → B64. Back up test world before migration or entity clear. Existing generated exterior chunks and biome data need migration or developer arena reset; unloaded entity cleanup needs explicit storage/load strategy, not a loaded-entity query alone. Debug clear is intentionally destructive to non-player entities/items in that dimension. No changes applied today to this pending docket.

### Acceptance tests (all pending on V31)

-   [ ] Build and launch with dependencies
-   [ ] Creative portal search and return coordinates
-   [ ] Repeated entry, two/three players, death/rejoin and restart preserve one encounter
-   [ ] Unloaded boss never duplicated; existing duplicate cleanup preserves valid state
-   [ ] Debug clear removes unloaded entities, no rewards, other dimensions unaffected
-   [ ] 512×512 finite water/terrain and exterior void; existing save migration
-   [ ] Void Sea at every altitude; no natural aquatic mobs
-   [ ] No pressure or underwater fog; Ethereal Abyss unaffected
-   [ ] Distant boss spawn, 3× renderer, unchanged hitbox
-   [ ] Wave counts, arena-wide Merolotl targeting, tentacle behavior and all three trident vulnerabilities
-   [ ] Shield HUD, remaining enemy counts, four-wave progression and crimson transition
-   [ ] Boss HP immune until final phase; only Cosmic damage thereafter; no homing
-   [ ] Normal charge and underwater projectile movement; measure TPS/MSPT
-   [ ] Exactly one Eye reward and legitimate repeat encounter
-   [ ] Promise first-person all helmets hidden, dormant arms hidden, held items and body correct
-   [ ] Promise mining/locomotion aim, all four locomotion arms, MP and underwater movement
-   [ ] Armor enchanting/table/books, Starfall regression, module upgrades and magnet XP

## 5. Carry-forward V30 roadmap (historical source audit)

The original roadmap follows verbatim as a historical reference, not current status. V31 sections above supersede conflicting plans, particularly static Cosmic texture, axolite equipment and encounter work. All untested or unresolved V30 items remain tracked; Merolotl visible equipment, Axolite homing, broader armor pool and Eternal Void require explicit verification. Historical release gates remain applicable, with V31 baseline substituted.

------------------------------------------------------------------------

# Temple of the Axolotl --- V30 Source-Audited Roadmap

**Platform:** Minecraft NeoForge 1.21.1\
**Audit input:** `Checkpoint - v30 Source Audit.zip` (1,963 ZIP entries; 461 Java, 889 JSON, 361 PNG)\
**Audit status:** Static source inspection only. No Gradle wrapper/build files were present in this ZIP; no compilation or gameplay verification was performed.

## Status key

-   **SOURCE PRESENT:** Relevant source/resources confirmed in V30, not a gameplay PASS.
-   **PARTIAL / GAP:** Source exists but a requirement is demonstrably incomplete or narrower than specified.
-   **TEST:** Specific acceptance check needed before release.
-   **PLANNED:** Intended feature or redesign not verified as implemented in V30.

## 1. Source-confirmed V30 systems

  -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------
  Workstream                              V30 evidence                                                                                                                                                                                    Status / next action
  --------------------------------------- ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- ---------------------------------------------------------------------------------------------------------------------------------------
  Merolotl equipment                      `entity/MerolotlEntity.java` assigns weapons at 1% Netherite sword, 2% diamond axe, 3% vanilla trident, 1% Axolite trident; each armor slot has a 5% roll, choosing diamond or Axolite armor.   SOURCE PRESENT; TEST spawn distribution, visible models, persistence and drops.

  Merolotl targeting and ranged attacks   `MerolotlEntity.java` targets non-Creative/non-Spectator players and fires `ThrownTrident` projectiles for both trident types.                                                                  PARTIAL: Axolite throws currently use the same generic projectile path; targeted homing integration not demonstrated.

  Merolotl dust                           `data/temple_of_the_axolotl/loot_table/entities/merolotl.json`: independent 10% roll yielding 1--2 `raw_axolite_dust`.                                                                          SOURCE PRESENT; TEST loot table triggering, counts and independence from equipment.

  Merolotl renderer                       `client/renderer/MerolotlRenderer.java` is a basic `GeoEntityRenderer` with extended frustum bounds.                                                                                            PARTIAL: no armor/held-item render layers in this renderer; visible equipment is outstanding.

  Starfall                                `combat/StarfallBurst.java` executes one burst immediately and queues a second 5 ticks later; reads Sharpness, Smite, Bane, Impaling, Fire Aspect, Knockback from the weapon stack.             SOURCE PRESENT; TEST double damage events, hit invulnerability, entity immunity and multiplayer.

  Eternal Void                            `trident/EternalVoid.java` resolves enchantment level and radii 5/7/9/12/20 for I--V; enchantment JSON exists.                                                                                  SOURCE PRESENT; TEST attraction of items **and XP**, void recovery and return on all supported tridents.

  AxoCthulu                               `entity/AxoCthuluEntity.java` includes encounter/shield wave and final-phase routines, tentacle spawning, laser, and Eye award code.                                                            SOURCE PRESENT; TEST encounter from portal entry through legitimate final kill. Note `registerGoals()` says encounter AI comes later.

  Tentacles                               `entity/AttackTentacleEntity.java` exists.                                                                                                                                                      SOURCE PRESENT; TEST trident-only vulnerability and boss phase ownership.

  Cosmic/Axolite trident assets           Both `.geo.json`, textures, item models, and mesh binaries exist.                                                                                                                               SOURCE PRESENT; TEST first/third-person charging orientation, thrown and inventory visuals.

  Shallows                                `block/ShallowsPortalBlock.java`, `maze/ShallowsExpedition.java`, ruins structures and advancements exist.                                                                                      SOURCE PRESENT; TEST dimension access, generation, loot tiers, exit/return.

  Origin Temple                           Origin maze commands, portal registry, sanctum code/resources exist.                                                                                                                            SOURCE PRESENT; TEST 13×13 generation, 5 modules/tick, beam and portal persistence.

  Field Guide                             `guide/FieldGuideDelivery.java`, `guide/FieldGuideItem.java` and Patchouli book resources exist.                                                                                                SOURCE PRESENT; TEST first-entry delivery, recipe, chapter visibility.

  Axoluthu village AI                     Numerous `WaifuAxoluthu*` build, approval, navigation and learning classes exist.                                                                                                               SOURCE PRESENT; TEST actual full autonomous workflow; do not mark complete based on filenames.

  Companion Registry                      `entity/AbyssalCompanionRegistry.java` and registry item resources exist.                                                                                                                       SOURCE PRESENT; TEST registry UI, permissions, wheel and ownership.

  JEI/EMI Repository                      `compat/RepositoryJeiPlugin.java`, `RepositoryEmiPlugin.java`, `network/RepositoryRecipeFillPayload.java` exist.                                                                                SOURCE PRESENT; TEST server validation, bulk fill and crafting GUI.

  Second Fall                             `entity/SecondFallResurrection.java` exists.                                                                                                                                                    SOURCE PRESENT; TEST owner-only campfire ritual, ring return, duplicate prevention.
  -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

## 2. Highest-priority outstanding implementation

1.  **Merolotl Axolite homing:** Connect Merolotl-fired Axolite Tridents to the existing Axolite guided projectile logic; track the targeted player, not the Merolotl or another entity. Vanilla tridents must remain unguided.
2.  **Merolotl equipment visuals:** Add appropriate GeckoLib held-item and armor rendering. Current `MerolotlRenderer.java` does not expose the equipment in visible render layers.
3.  **Merolotl armor breadth:** Current natural spawn armor selection is only Diamond or Axolite, not the full vanilla/compatible armor pool previously discussed. Confirm intended pool and support pickup/equip behavior if desired.
4.  **Trident charging orientation:** Verify third-person-only pose for Axolite and Cosmic, preserving first-person/idle/inventory/thrown poses.
5.  **Cosmic Trident texture animation:** Preserve cyan accents while implementing planned moving effects in dark-purple UV regions, if still desired.
6.  **AxoCthulu encounter AI:** Validate boss navigation, wave transitions, tentacle targeting, damage caps, final-phase mechanics, Eye award, and multiplayer. `registerGoals()` still contains an explicit 'Encounter AI comes later' comment.
7.  **Eternal Void behavior:** Verify actual pickup of both item entities and XP orbs, voidproof recovery and correct Loyalty/innate return rather than treating the helper class as proof.

## 3. V30 testing matrix

  ------------------------------------------------------------------------------------------------------------------------------------------------------------
  Priority                Test                                 Pass criterion
  ----------------------- ------------------------------------ -----------------------------------------------------------------------------------------------
  P0                      Compile/build                        Full mod compiles and launches with required dependencies; no fatal errors.

  P0                      Merolotl player aggression           Targets Survival/Adventure; excludes Creative/Spectator; multiplayer selects correct player.

  P0                      Merolotl Axolite throw               Guided projectile homes on selected player; vanilla trident stays ballistic.

  P0                      Merolotl visuals                     Held sword/axe/tridents and equipped armor are visible, aligned, and animated.

  P0                      AxoCthulu full encounter             All waves, shield strikes, final phase, tentacles, and Eye reward operate end to end.

  P1                      Merolotl spawn rolls                 Weapon frequencies approximate 1/2/3/1%; armor 5% per slot; no unexpected equipment clearing.

  P1                      Merolotl dust loot                   10% success, 1--2 dust, independent of equipment; test large sample.

  P1                      Merolotl equipment drops             Validate vanilla-like drop rules and whether thrown tridents duplicate.

  P1                      Third-person trident charge          Correct both tridents; no regressions to other perspectives.

  P1                      Starfall double burst                Exactly two explosions 5 ticks apart, intended enchantment damage, allies protected.

  P1                      Eternal Void I--V                    Verify 5/7/9/12/20 radii, XP + item attraction, voidproof recovery and return.

  P1                      Origin/Shallows portal regressions   Correct access, generation, return coordinates, persistence and multiplayer.

  P1                      Companion ownership                  Registry permissions, Axoluthu owner-only approval, Wrath ritual ownership.

  P2                      Book/JEI/EMI/UI regressions          Patchouli grant, chapters, Repository autofill, Celestial Anvil, module wheel.
  ------------------------------------------------------------------------------------------------------------------------------------------------------------

## 4. Longer-term planned work

-   **Axoluthu autonomous settlement:** blueprint approval/rotation, plot clearance and owner safety, resource gathering and crafting, workstation learning, furnishing inspection, building catalog, and hologram cleanup. Source exists for multiple submodules, but complete behavior is not yet established by this audit.
-   **Celestial skies / Abyssal Lantern:** combined celestial overlay toggle, sky visuals and lantern breathing/dynamic lighting; verify against actual code before marking complete.
-   **Endgame rituals:** four Eyes of the Abyss, Tesseract summoning of the Allfather, Abyssal Egg/Conduit summoning of Axothulu, and father ritual details.
-   **Axolite gear redesign:** Pickaxe built-in Fortune III, Ring Oreminer reuse and Wrath's Special proc distribution; other equipment changes per latest design docket.
-   **Multiplayer stabilization:** portal restrictions and player-specific returns, allied immunity, spawn-trap ownership, combat balance, and third-player rendering regression checks.
-   **Documentation/polish:** localized item names, tooltip clarity, progression/advancements, UI icons, warning cleanup and final release notes.

## 5. Historical test results (not V30 retests)

Earlier field-test snapshot recorded PASS for launch/world load, Supernova transform, 30-second mining, bedrock drop, tool restriction, teleport, RNGesus 5%, spawn trap distribution, Sentinel damage, and lifesteal. Legacy resurrection failed and was superseded by the new ritual. These results **must not** be presented as V30 regression passes until repeated on V30.

## 6. Suggested release gates

1.  **V30-A --- Build and integration:** obtain full build project; compile; address Merolotl homing/visuals and any blocker failures.
2.  **V30-B --- Gameplay verification:** run P0/P1 tests, log actual results and screenshots/videos for visual bugs.
3.  **V30-C --- Multiplayer regression:** repeat 2--3-player portal, combat, companion and boss tests.
4.  **V30-RC --- Candidate release:** all P0 passing, no unresolved critical duplication/ownership issues, roadmap statuses updated from test evidence.

**Audit caution:** This is a static, selective source audit, not an exhaustive line-by-line review of all 1,963 ZIP entries. 'Source present' means code/assets were found, not that all intended mechanics are fully wired or correct.


---

# Appendix B — Original V32 Reef.IO design docket (historical source, preserved)

> The following is the complete uploaded V32 design docket. Its original “not implemented” status, older 24-drive references in V31, `warped_wood` wording and restart restoration language are superseded by §§1–6 above. It remains useful for exact crafting grids and original requirement IDs.

# Temple of the Axolotl — V32: Reef.IO

**Platform:** Minecraft NeoForge 1.21.1  
**Status:** Reconciled design docket — not implemented or tested  
**Updated:** 2026-11-20  
**Predecessor:** V31 *Eldritch Miseries*; V31 multiplayer verification remains separate/outstanding.

## 1. Vision and finalized architecture

Reef.IO is an original Abyssal-themed, frequency-based mass-storage system inspired conceptually by Mekanism QIO, but with its own blocks, interfaces and logic. Its power comes from a real, owned Abyssal Axolotl (Baby Noodle) seated on an **OowoO Conduit**, generating continuous magical **Abyssal OowoOs**. No electricity, generator or consumable fuel is needed.

| ID | Locked requirement |
|---|---|
| RIO-01 | A real owned Noodle is assigned through the OowoO Conduit's UI, travels to it, perches and sits. The Noodle retains its entity UUID, owner, training medals and innate abilities; never spawn a duplicate proxy. |
| RIO-02 | Active Conduit emits cyan ripples from its top center, spreading outward and cascading down the sides. Inactive Conduit stops the animation. |
| RIO-03 | The Conduit's **front horizontal face** is reserved for an adjacent **Abyssal Chest** (existing Netherite Repository interface). The **other three horizontal faces** are module faces. Top is Noodle seat; bottom is floor/support. |
| RIO-04 | Each of three module faces may hold a directly adjacent **Coral Reef** or **Divine Cluster**. No diagonal/indirect attachment or module piggybacking. |
| RIO-05 | Each Coral Reef contains **six fish-drive slots**. Maximum without Cluster: **3 Reefs / 18 drives**. With one Cluster: **2 Reefs / 12 drives**. |
| RIO-06 | While seated, the Noodle retains existing **ranged home-defense/sniping** behavior. It does **not** stand, pursue hostiles, interrupt storage power or release chunk tickets to attack. |
| RIO-07 | Server validates all assignment, storage, permissions and module operations; prevent item/entity duplication and persist storage independently of chunkloading. |

### Top-down layout example (front facing south)

```text
                  [ Coral Reef ]
[ Coral Reef ] [ OowoO Conduit ] [ Divine Cluster ]
                  [ Abyssal Chest ]
                        FRONT
```

The example has two Reefs (12 drives) and one Divine Cluster. The Conduit front is **always** the Chest side; orientation rotates the valid faces accordingly. A second or third Reef can replace the Cluster if chunkloading is not required.

## 2. Noodle-owned frequency and permissions

| ID | Locked requirement |
|---|---|
| RIO-08 | Assigning an owned Noodle establishes its Reef.IO frequency. The **visible frequency name is the Noodle's name** and follows renames. |
| RIO-09 | **Only that Noodle's owner** can access the frequency. Server-side permission checks use the owner UUID; never trust display names. |
| RIO-10 | Use the Noodle's **entity UUID as the internal frequency identity**, so same-named Noodles do not collide and renaming does not lose data. |
| RIO-11 | The owner may have multiple Noodle frequencies. Each Conduit remains independently powered, and each must independently qualify for chunkloading. A shared owner does **not** make one Cluster load other workstations. |

**Design clarification to resolve during implementation:** Earlier brainstorming mentioned several Conduits sharing a frequency; the later finalized rule makes each frequency Noodle-identified. Do not automatically merge different Noodles' networks. If a future shared-network feature is desired, specify it separately.

## 3. Fish drives — repository-equivalent capacity

**The previous arbitrary numeric capacities (16,000 / 128,000 / 1,024,000 / 8,192,000) are superseded.** Each drive's effective storage is based on the existing Celestial Repository tier's actual capacity and inherited upgrades. Source-audit the Repository's slot count, stack-size perks and upgrade calculations; do not invent or hardcode numbers before inspecting code.

| Tier | Drive | Capacity reference |
|---|---|---|
| I | **Tropical Fish Drive** | Normal/base Celestial Repository capacity, alone. |
| II | **Jellyfish Drive** | Iron-tier Repository, including all relevant stacking perks and added slots. |
| III | **Ghostfish Drive** | Diamond-tier Repository, including Gold-tier improvements. |
| IV | **Angler Drive** | Netherite-tier Repository, with inherited lower-tier improvements. |

Six drives fit each Reef; capacity is pooled by the frequency while preserving per-drive storage accounting and safe removal.

### Drive recipes — ordinary shaped 3×3 crafting

```text
Tier I: Tropical Fish Drive       Tier II: Jellyfish Drive
F F F                             M I M
F H F                             I L I
F F F                             M I M
F = Tropical Fish                 M = Jelly Membrane
H = Heart of the Sea              I = Tier I Drive; L = Sea Lantern

Tier III: Ghostfish Drive         Tier IV: Angler Drive
G J G                             A B A
J S J                             B K B
G J G                             A B A
G = Ghostfish Scale               A = Angler Bulb
J = Tier II Drive                 B = Tier III Drive
S = Stardust                      K = Kraken Limb
```

One Tier IV drive recursively consumes **64 Tier I drives**. Full material expansion: **512 Tropical Fish, 64 Hearts of the Sea, 64 Jelly Membranes, 16 Sea Lanterns, 16 Ghostfish Scales, 4 Stardust, 4 Angler Bulbs and 1 Kraken Limb**.

## 4. Aquatic mob loot rules

| Material | Drop rule | Looting | Lucky Stars |
|---|---|---|---|
| Jellyfish Stinger | 1–3 per jellyfish, **strongly weighted toward 1** | Improves odds of 2 or 3, max 3 | **No effect** |
| Jelly Membrane | Chance-based, **maximum one** per jellyfish | **No effect** | A couple extra chance rerolls; still max one |
| Ghostfish Scale | Base **1–2** per ghostfish | Helps | Helps |
| Angler Bulb | Chance-based, **maximum one** per anglerfish | **No effect** | Extra chance rerolls; still max one |

Ghostfish are nearly transparent and particularly difficult to spot against thermoclines. Exact probability weights and bonus scaling remain open. Do not assume Lucky Stars can raise a one-drop cap or invent a Ghostfish bonus cap.

## 5. Coral Reef crafting chain — ordinary shaped 3×3

```text
Anemone Bundle                 Coral Base                  Coral Reef
J J J                          A A A                       T N T
J J J                          A H A                       D C D
J J J                          A A A                       S D S

J = Jellyfish Stinger          A = Anemone Bundle          T = Tropical Fish
                               H = Heart of the Sea        N = Nether Star
                                                            D = Stardust
                                                            C = Coral Base
                                                            S = Sand
```

One **Anemone Bundle** = 9 Stingers. One **Coral Base** = 8 Bundles + 1 Heart. One **Coral Reef** = **72 Jellyfish Stingers, 2 Tropical Fish, 1 Heart of the Sea, 1 Nether Star, 3 Stardust and 2 Sand**.

## 6. Divine Cluster — per-workstation chunkloading

**Crafting station:** existing **Shipyard Crane 9×9 crafting grid**. No new 9×9 workstation.

### Exact user-submitted shaped 9×9 recipe

```text
. . . . . . . . .
. . . . S . . . .
. . . D S D . . .
. . . D O D . . .
. D . D S D . D .
D S D D S D D S D
D S D D H D D S D
. D S H S H S D .
. . D S S S D . .
```

**S** = Shard of Divinity; **D** = Stardust; **O** = Orb of Envy; **H** = Heart of the Sea; **.** = intentionally empty.

**Verified exact-grid totals:** **14 direct Shards of Divinity, 24 Stardust, 3 Hearts of the Sea, 1 Orb of Envy.** The Orb of Envy costs **4 additional Shards of Divinity**, for **18 Shards total**. This corrects the earlier conversational miscount of 13 direct / 25 Stardust / 17 total; the user's original grid and submitted totals agree at **14 / 24**.

### Appearance, placement and operation

| ID | Locked requirement |
|---|---|
| RIO-12 | Divine Cluster resembles a vanilla amethyst cluster, with an appropriately divine crystal visual. It behaves like an attached crystal, protruding from the face to which it is fixed. |
| RIO-13 | The Cluster must be attached **directly to a horizontal side of its own OowoO Conduit**. Placement against a Reef, Chest, neighboring Conduit or any intermediary does not activate it. |
| RIO-14 | It chunkloads **only the chunks containing its own assembly**: Conduit, attached Abyssal Chest, Reef(s) and Cluster, including assemblies spanning chunk boundaries. |
| RIO-15 | Chunkloading requires a **valid assigned Noodle actively sitting on the Conduit**. Removal of Cluster/Conduit, Noodle departure or invalidation releases tickets. |
| RIO-16 | Persist storage independently; on restart, revalidate attachment, entity ownership and seat before restoring any tickets. No ticket leaks or network-wide piggybacking. |

## 7. OowoO Conduit — full 81-slot Shipyard Crane recipe

**Crafting station:** existing **Shipyard Crane 9×9**. **Every slot is filled.** The user's original blank dots become Warped Wood.

```text
S S W I I I W S S
S S W W W W W S S
W W E K K K E W W
I W G D D D G W I
I W G D H D G W I
I W G D D D G W I
W W E K K K E W W
S S W W W W W S S
S S W I I I W S S
```

| Symbol | Material | Count |
|---|---|---:|
| S | Sea Lantern | 16 |
| W | **Warped Wood** (`minecraft:warped_wood`), six-sided blue Nether wood with bark on all faces | 28 |
| I | Glow Ink Sac | 12 |
| G | Ghostfish Scale | 6 |
| E | Orb of Envy | 4 |
| K | Kraken Limb | 6 |
| D | Stardust | 8 |
| H | Heart of the Sea | 1 |
| | **Total slots** | **81** |

Each Orb of Envy costs four Shards of Divinity, so this recipe indirectly consumes **16 Shards**. The 28 Warped Wood blocks require **112 Warped Stems** if crafted from four stems per block (rather than obtained through another mechanism). This produces **one OowoO Conduit**.

## 8. Abyssal Chest / Netherite Repository integration

| ID | Locked requirement |
|---|---|
| RIO-17 | The adjacent existing Abyssal Chest is the physical interface to the existing Netherite Repository system. Preserve its current local storage/crafting behavior. |
| RIO-18 | Add a side toggle labeled **exactly `Deposit To Reef`**. Turning ON exports **eligible existing chest items first**, then automatically exports newly arriving items. |
| RIO-19 | Turning OFF stops auto-export without emptying the chest or deleting network contents. If storage is full or offline, untransferred items remain safely in the chest. |
| RIO-20 | Deposits, withdrawals, capacity/type limits and auto-export must be server-authoritative, transactional and duplication-resistant, including unload/reload and restart. |

## 9. Celestial Modules slot 13 — OowoO Wireless Networking

| ID | Locked requirement |
|---|---|
| RIO-21 | Use **previously empty Celestial Modules slot 13** for the new **OowoO Wireless Networking** module. Preserve existing wheel behavior: show only equipped/valid entries, evenly distribute visible icons, single hover label, direct action. |
| RIO-22 | Wireless module allows the owner to open their Reef.IO storage remotely, selecting among their own Noodle-named frequencies if more than one exists. Owner UUID validation is mandatory. |
| RIO-23 | **Normal range:** same dimension as the Conduit, provided the Conduit is **loaded and powered**. No arbitrary distance cap has been specified. |
| RIO-24 | **Homing innate bonus:** if the **specific Noodle seated on that Conduit** possesses Homing, wireless access becomes **cross-dimensional/multiversal**, provided that Conduit is still loaded and powered. |
| RIO-25 | Homing extends **range only**. It does **not** load chunks. A Divine Cluster can keep the local assembly loaded, but every Conduit must qualify independently. |
| RIO-26 | Recheck the Noodle's current innate configuration server-side; removing Homing removes cross-dimensional eligibility without deleting stored items. |

## 10. Persistence, removal and offline behavior

**Locked safety principles:** Never duplicate Noodles, drives or stored items. Preserve stored contents across power loss, chunk unloading and server restart. An unpowered or unloaded workstation is **not remotely accessible** through the wireless module. Existing Abyssal Chest local functions must continue to work offline.

**Implementation proposals, not yet approved:** drives retain their contents as item data when removed; safe transactional drive insertion/removal; network item distribution across drives; whether direct GUI access is available on each Coral Reef; handling a drive removal when its contents exceed remaining network capacity. Define and test before coding those flows.

## 11. Implementation phases and test docket

### V32-A — Registries, crafting and loot
- [ ] Register Conduit, Coral Reef, Divine Cluster, Anemone Bundle, Coral Base, four drives, aquatic drops and wireless module.
- [ ] Integrate the **exact two shaped 9×9 recipes** with the existing Shipyard Crane recipe handler; verify ingredient counts and no unintended mirroring/offset behavior.
- [ ] Implement all standard 3×3 recipes and aquatic loot/enchantment rules.
- [ ] Source-audit Repository tiers to derive exact per-drive effective capacities and stack/slot inheritance.

### V32-B — Storage and frequencies
- [ ] Implement Noodle UUID-based frequency identity, Noodle-name display and strict owner-only access.
- [ ] Implement three-module-face Conduit adjacency, six drive slots per Reef, and effective capacity accounting.
- [ ] Implement storage persistence, safe transfers, type limits, and duplicate-proof operations.
- [ ] Integrate existing Abyssal Chest/Netherite Repository and exact **Deposit To Reef** behavior.

### V32-C — Companion power, visuals and defense
- [ ] Owner-authorized Noodle assignment, pathfinding, perching, seated power and safe unassignment.
- [ ] Preserve Noodle UUID, ownership, medals and innates across all lifecycle transitions.
- [ ] Render cyan activation ripples on top and sides without excessive render cost.
- [ ] Preserve stationary ranged sniping while seated; confirm no power interruption.

### V32-D — Divine Cluster and wireless module
- [ ] Implement direct Conduit-face crystal attachment and reject indirect/piggyback attachment.
- [ ] Load only own assembly's chunks, including chunk-spanning structures; release/restore tickets safely.
- [ ] Implement Celestial Modules **slot 13**, dynamic wheel integration and owner frequency selection.
- [ ] Enforce same-dimension default and Homing-enabled cross-dimensional access, only when loaded/powered.

### V32-E — Validation and regression
- [ ] **RIO-T01:** Exact 9×9 Shipyard Crane patterns and complete 81-slot Conduit recipe.
- [ ] **RIO-T02:** 3 Reefs = 18 drives; 2 Reefs + Cluster = 12 drives; front Chest side enforced.
- [ ] **RIO-T03:** Repository-tier capacity equivalence, stack perks, slots, overflow and unique types.
- [ ] **RIO-T04:** Jellyfish/Ghostfish/Angler loot rules with Looting and Lucky Stars.
- [ ] **RIO-T05:** Noodle assignment, seated sniping, ripple start/stop and innate persistence.
- [ ] **RIO-T06:** Same-name Noodles, rename, owner-only access, multiple owner frequencies.
- [ ] **RIO-T07:** Slot 13 wireless same-dimension, Homing cross-dimension, offline denial.
- [ ] **RIO-T08:** Chunk boundary loading, no neighbor piggyback, ticket release and restart restore.
- [ ] **RIO-T09:** Deposit To Reef initial flush, ongoing export, disable, full/offline and rollback.
- [ ] **RIO-T10:** Save/reload, chunk unload/reload, companion Recall/Summon/Revive, item conservation.
- [ ] **RIO-T11:** Existing Repository local crafting, JEI/EMI autofill, Celestial Modules wheel regressions.
- [ ] **RIO-T12:** Multiple workstations, large item counts, and multiplayer ownership tests when testers are available. Never mark multiplayer PASS based only on single-player results.

## 12. Remaining decisions and source-audit items

1. **Exact numeric Repository capacities** per tier and inherited upgrade behavior: extract from actual source; the tier mapping itself is finalized.
2. **Loot weights and scaling:** exact Jellyfish Stinger 1/2/3 distribution, Membrane/Bulb chances, Lucky Stars reroll counts and Ghostfish modifiers.
3. **Storage data lifecycle:** precise drive removal, item distribution, direct Reef GUI, and what happens to drive contents while detached.
4. **Noodle workstation UI:** exact owner assignment/release controls and handling of temporary Recall/Summon/Revive transitions.
5. **Wireless module acquisition:** crafting recipe and item presentation not yet specified; slot 13 and behavior are finalized.
6. **Visual assets:** final Conduit/Reef/Cluster models, textures, animations and GUI styling.
7. **Code integration:** inspect actual Shipyard Crane recipe implementation, Repository tiers, companion innates, Celestial Modules slot mapping, and chunk-ticket facilities before patching.

**Release boundary:** This is a reconciled design docket, **not** an implementation patch. When coding begins, inspect the current source checkpoint and deliver only changed/new files in a small ZIP overlay with preserved relative paths. Do not claim unrun tests as PASS.



---

# Appendix B — Historical source: `TOTA_V33_Remaining_Implementation_Docket.md`

**Preserved verbatim.** SHA-256: `fe5e126519d3aa37b68aad0200b5150787baba9c6c20b07c0e7f652e6e5bbcba`. Current V34 authority above supersedes conflicts.

# Temple of the Axolotl — V33 Remaining Implementation Docket

**Consolidated:** December 3, 2026  
**Platform:** Minecraft 1.21.1 · NeoForge · Java 21  
**Continuation baseline:** `TOTA_V33_Zoro-Proof_PARTIAL_Integration.zip` (if accepted as working baseline; a newer user-supplied checkpoint supersedes it). Original backup: `Checkpoint - Zoro-Proof.zip`.  
**Status:** Greenlight previously granted; partial delivery only. Continue all unfinished work, with one integrated ZIP and individual verification.

## Corrected accounting

| Category | Partial | Open | Candidate (validation) | Closed in-game | Original total |
|---|---:|---:|---:|---:|---:|
| Gremlins | 4 | 5 | 2 | 11 | 22 |
| Quality of Life | 2 | 1 | 1 | 0 | 4 |
| Balancing | 3 | 0 | 2 | 0 | 5 |
| Features | 7 | 8 | 0 | 2 | 17 |
| **Total** | **16** | **14** | **5** | **13** | **48** |

**30 entries require substantive implementation; 5 additional candidates need validation.** All 35 remain unconfirmed in-game. The previous summary incorrectly counted 6 candidates and 13 open; the actual manifest rows establish 5 and 14. Do not mistake partial source changes for completion. Closed items are protected against regressions.

This docket retains each original specification in full as the acceptance contract, alongside the latest manifest evidence and explicit remaining work. For partial entries, reconcile and preserve existing code rather than blindly reimplementing it. Open means no new completed patch for that entry, not necessarily no baseline code.



# Gremlins — 9


## G-03 — Celestial Anvil JEI integration

**Status:** Partial

**Integration manifest:** `ProcessingJeiPlugin` adds compass upgrade display; full audit of all Celestial Anvil operations, incompatibility overrides and new enchantments remains.

**Remaining work:** Retain the compass upgrade display; finish the authoritative operation audit, including U1–U8, oxygen/module upgrades, Overdrive, level breaking, incompatibility overrides and all new enchantments. Validate every recipe against actual anvil behavior.

### Original requirements and acceptance contract

Complete JEI recipe and upgrade information for every supported Celestial Anvil operation.

Required coverage:

- Standard U1–U8 equipment enhancements.
- Armor enhancements, including Cosmic Oxygen upgrades.
- Applicable module enhancements.
- Celestial Overdrive progression.
- Enchantment level breaking.
- Enchantment incompatibility overrides.
- Newly introduced enchantments.
- Other specialized operations supported by the actual implementation.

Display required equipment, materials, raw XP cost, resulting equipment and upgrade benefits.

Use the authoritative Celestial Anvil mechanics as the source of truth. Preserve the previously implemented upgrade displays.

**Acceptance:** Players can discover every valid Celestial Anvil upgrade operation through JEI without consulting external documentation.


## G-07 — Unified Baby Noodle fetch eligibility

**Status:** Partial

**Integration manifest:** `NoodleFetchRules`: survival knowledge gate, ore/storage tags, permanent blacklist including actual `star_blasted_bedrock`, removal of no-recipe inference, raw/refined dust and recipe pricing. Full authoritative natural-source classification and autocomplete/path parity not established.

**Remaining work:** Complete positive natural-source classification and unify commands, natural-language requests, autocomplete and other fetch pathways. Enforce blacklist precedence, Survival knowledge, valid crafted recipes, cooldowns and World Loot Cache delivery. Test all exclusions and synergy exceptions.

### Original requirements and acceptance contract

Replace inconsistent fetch whitelists, recipe heuristics and command-specific restrictions with one authoritative eligibility system.

Apply the same rules to `/hey` commands, natural-language requests, autocomplete and other fetch pathways.

### **Final resource eligibility**

| Resource                                    | Fetch eligibility                             |
| ------------------------------------------- | --------------------------------------------- |
| Naturally obtainable resources              | Allowed                                       |
| Individual raw ore resources                | Allowed                                       |
| Individual processed ore resources          | Allowed                                       |
| Raw Axolite Dust                            | Allowed                                       |
| Refined Axolite Dust                        | Allowed                                       |
| Axolite Ingot                               | Forbidden                                     |
| All ore blocks                              | Forbidden                                     |
| All compressed raw ore blocks               | Forbidden                                     |
| Mineral and metal storage blocks            | Forbidden                                     |
| Bedrock                                     | Forbidden                                     |
| Star-Shocked Bedrock                        | Forbidden                                     |
| Trap Stones, all tiers                      | Forbidden                                     |
| Cracked Trap Stones, all tiers              | Forbidden                                     |
| Essence Blocks, all variants                | Forbidden                                     |
| Other manufactured items                    | Require Gill Knowledge and an eligible recipe |
| Items never personally obtained in Survival | Forbidden                                     |

Examples of forbidden blocks include Iron Ore, Deepslate Iron Ore, Blocks of Raw Iron, Iron Blocks, Diamond Blocks and equivalent modded mineral storage blocks.

These restrictions apply to fetching, not legitimate physical mining by Driller.

### **Additional requirements**

- Evaluate permanent blacklists before Innate and synergy exceptions.
- Gill Knowledge cannot override permanent blacklists.
- Preserve Devilish + Prospector automatic smelting.
- Allow naturally obtainable items that also happen to have crafting recipes.
- Do not assume an item is naturally obtainable merely because no crafting recipe was detected.
- Preserve level-based maximum quantities and rarity/quantity-based cooldowns.
- Preserve previously established Survival discovery requirements.
- Deliver all fetched items directly into World Loot Cache.
- Preserve the now-confirmed noodle performance improvements.

**Acceptance:** All fetch pathways enforce identical restrictions, without blacklist bypasses or unnecessary exclusions of legitimate resources.


## G-09 — Aquatic mob shoreline navigation

**Status:** Open

**Integration manifest:** Shoreline navigation has not been repaired or validated.

**Remaining work:** Complete the original requirements below, auditing and preserving any existing baseline implementation.

### Original requirements and acceptance contract

Repair remaining swimming-to-land navigation failures.

- Aquatic mobs and applicable companions must successfully reach shore.
- Prevent endless swimming against shorelines or obstacles.
- Correct transitions between aquatic and grounded movement.
- Preserve ordinary swimming behavior and land pathfinding.
- Avoid expensive repeated pathfinding searches.

**Acceptance:** Affected mobs reliably leave water when pursuing valid reachable destinations on land.


## G-14 — Glass rendering

**Status:** Open

**Integration manifest:** No further glass geometry/depth audit completed.

**Remaining work:** Complete the original requirements below, auditing and preserving any existing baseline implementation.

### Original requirements and acceptance contract

Audit remaining transparency, z-fighting and connected-shape rendering defects.

- Preserve removal of unnecessary glass and pane emissive overlays.
- Correct remaining overlapping faces and transparency issues.
- Inspect horizontal and vertical glass slabs and applicable decorative variants.
- Preserve intended connected textures.
- Avoid replacing working assets unnecessarily.

**Acceptance:** Glass and applicable panes render correctly without opaque emissive overlays, flickering surfaces or incorrect connected geometry.


## G-15 — Architectural asset cleanup

**Status:** Open

**Integration manifest:** No full architectural defect repair completed. Q-02 recipe cleanup is not an asset repair.

**Remaining work:** Complete the original requirements below, auditing and preserving any existing baseline implementation.

### Original requirements and acceptance contract

Reconcile outstanding architectural model, texture and orientation defects.

Inspect applicable:

- Stairs and vertical stairs.
- Slabs and vertical slabs.
- Signs, wall signs and hanging signs.
- Doors and trapdoors.
- Fences and fence gates.
- Logs and wood bark textures.
- Other architectural variants with reported defects.

Preserve original approved artwork, registered IDs, recipes, collision geometry and functional behavior.

The earlier local model-reference audit passed. Focus on actual remaining defects rather than indiscriminately regenerating the entire architectural asset library.

**Acceptance:** Architectural variants have correct textures, inventory models, orientations and in-world geometry.


## G-16 — Allfather mounting

**Status:** Open

**Integration manifest:** Existing Allfather implementation retained. Head-anchor/passenger interpolation and animation collider work not completed.

**Remaining work:** Complete the original requirements below, auditing and preserving any existing baseline implementation.

### Original requirements and acceptance contract

Complete remaining rider positioning and animated collision alignment.

### **Rider position**

- Rider sits on top of Allfather's head.
- Use the existing `rider_anchor` under `Reference Anchors → Skull`.
- Seat position must be local to the model and rotate with Allfather.
- Reuse Above All's established passenger handling, steering, camera, dismount and synchronization logic.
- Prevent the rider from sliding along Allfather's back when looking around.

### **Movement and collision**

- Allfather's heading follows rider camera direction smoothly.
- Preserve approved 0.8× scale.
- Collider height reaches the top of his head.
- Collider follows vertical translation during takeoff and landing animations.
- Transition immediately from flight to walking when the actual mount collider touches supportive ground.
- Preserve the equivalent immediate grounding behavior for Above All.
- Prevent AI movement from fighting passenger steering.

Do not regress the now-confirmed companion rendering fixes.

**Acceptance:** Riding, turning, taking off, landing and dismounting work without seat drift, floating hitboxes or delayed grounding.


## G-20 — Celestial harvesting compatibility

**Status:** Partial

**Integration manifest:** `AxoliteSmithingMixin` retains target tool component instead of copying previous tier; `RingOfTheOneItem` attempts Netherite pickaxe tool component. Constructor precedence and existing-stack migration unresolved; Supernova behavior retained, not tested.

**Remaining work:** Resolve constructor tool-component precedence and migrate existing stacks without losing unrelated components. Verify actual drop eligibility for Enhanced Axolite Pickaxe and Ring, safe workstation dismantling and Supernova-only special bedrock harvesting.

### Original requirements and acceptance contract

Correct actual harvesting eligibility and proper drops for high-tier equipment.

| Equipment                | Required harvesting capability                                     |
| ------------------------ | ------------------------------------------------------------------ |
| Enhanced Axolite Pickaxe | Diamond-tier and higher mineable Celestial workstations            |
| Ring of the One          | Netherite+ harvesting tier                                         |
| Supernova-enchanted Ring | Existing special Bedrock and Star-Shocked Bedrock mining mechanics |

- Correct harvesting tags and tool eligibility, not merely mining speed.
- Preserve workstation inventory data and safe dismantling behavior.
- Preserve ordinary tool-tier restrictions where applicable.
- Do not accidentally disable the intentional Supernova bedrock-mining mechanic.
- Ordinary mining must not bypass Bedrock restrictions.

Bedrock and Star-Shocked Bedrock remain permanently blacklisted from noodle fetching.

**Acceptance:** The specified equipment harvests its intended blocks with proper drops, while the existing Supernova progression remains functional.


## G-21 — Promise tentacle laser water-xray

**Status:** Open

**Integration manifest:** Promise laser depth and water rendering not repaired.

**Remaining work:** Complete the original requirements below, auditing and preserving any existing baseline implementation.

### Original requirements and acceptance contract

Repair the glow and emissive rendering of Axoluthu's Promise tentacle lasers.

- Water must properly obscure or attenuate laser glow.
- Prevent glow from appearing as a full-bright x-ray overlay through water.
- Correct relevant depth handling and translucent rendering order.
- Preserve beam color, animation, appearance and first-person visibility.
- Preserve the now-working spine attachment and tentacle animation.
- Inspect behavior through glass and other translucent surfaces.
- Do not simply disable glow as a workaround.

**Acceptance:** Lasers remain visually impressive without revealing submerged geometry through inappropriate emissive rendering.


## G-22 — Universal Promise armor piercing

**Status:** Partial

**Integration manifest:** `PromiseActions` scopes removal of ordinary armor reduction to assisted held-weapon attack; existing innate damage type retained. All special paths and boss immunity interactions require verification.

**Remaining work:** Audit all damage entry points (melee, tentacles, lasers, specials, upgraded/Overdrive); ensure ordinary armor bypass without bypassing explicit boss immunities or other protections. Check assisted weapon attacks for unintended side effects.

### Original requirements and acceptance contract

Every offensive attack performed by Axoluthu's Promise must be armor-piercing.

Required coverage:

- Base melee attacks.
- Tentacle attacks.
- Laser attacks.
- Special attacks.
- Applicable upgraded and Overdrive attacks.

Audit all actual damage pathways and use appropriate armor-bypassing damage types.

Preserve existing damage values, attack intervals, enchantment effects, upgrade scaling and explicit boss encounter immunities.

Armor piercing must not automatically bypass unrelated damage protections.

**Acceptance:** Every offensive Promise attack consistently bypasses ordinary armor protection.


# Quality of Life — 3


## Q-01 — Acquisition documentation

**Status:** Partial

**Integration manifest:** Compass guide entry updated; complete acquisition/JEI/EMI and guide audit remains.

**Remaining work:** Complete acquisition/recipe documentation across JEI, EMI and Field Guide for every original listed system and all newly added features. Use actual implemented recipes and costs; retain compass entry and add remaining upgrade/Navigation details as needed.

### Original requirements and acceptance contract

Complete and reconcile JEI/EMI information and An Axolotl's Field Guide with the actual implemented mechanics.

Include:

- Cosmic Essence: 1% chance per mineshaft chest minecart and buried treasure chest.
- New Training Medals and Innates.
- New companion synergies.
- Noodle XP progression and expenditure.
- Fetch restrictions and Gill Knowledge recipe pricing.
- Celestial Enchanter.
- KelpDrive Chest.
- Axolite Compass.
- New enchantments and their acquisition methods.
- Celestial Anvil upgrade and overclocking requirements.
- Eldritch enchantment bonuses.

Preserve existing documentation. Derive recipes and mechanical descriptions from the actual source rather than inventing unsupported information.

**Acceptance:** Players can discover accurate acquisition methods, recipes and functionality through the mod's own documentation and supported recipe viewers.


## Q-03 — Shallows portal lifecycle and full entity cleanup

**Status:** Partial

**Integration manifest:** `ShallowsExpedition` retires tracked entrances after last crawler and clears loaded entities. Restart persistence, unloading entity data and multi-instance isolation not guaranteed.

**Remaining work:** Persist entrance/expedition tracking across unloads and restarts. Retire only the last crawler’s entrance, clean all entities including unloaded persisted entities, isolate multiplayer instances, reset encounter data and immediately invalidate compass targets. Preserve structures and protected ejection.

### Original requirements and acceptance contract

Make Shallows entrance portals follow the same lifecycle as normal Temple Portals.

### **Portal lifecycle**

- Keep the entrance active while at least one dungeon crawler remains inside.
- Remove the entrance portal when the last crawler exits.
- Apply regardless of whether the expedition was completed, abandoned or ended through death ejection.
- Preserve the surrounding portal structure.
- Prevent premature removal during multiplayer expeditions.
- Immediately invalidate retired entrances as Axolite Compass destinations.

### **Instance reset**

When the expedition is retired, completely clear its remaining entities:

- Sentinels and all other mobs.
- Dropped items.
- Experience orbs.
- Projectiles.
- Temporary encounter and effect entities.
- Entities persisted in unloaded expedition chunks.
- Associated spawn and encounter tracking data.

Never clear another active expedition's entities or reset an instance while players remain inside.

Reuse the normal Temple lifecycle and cleanup infrastructure wherever applicable. Preserve the existing maze connectivity repairs and Temple inventory protection.

**Acceptance:** The last crawler's departure retires the entrance, cleans the instance and leaves no entities that can reappear in a subsequent expedition.


## Q-04 — Scrollable item tooltips

**Status:** Open

**Integration manifest:** Scrollable tooltip integration not implemented.

**Remaining work:** Complete the original requirements below, auditing and preserving any existing baseline implementation.

### Original requirements and acceptance contract

Allow overflowing item tooltips to be vertically scrollable while hovering over an item.

- Mouse wheel scrolls the tooltip.
- Keep tooltip content within the screen boundaries.
- Consume scroll input when scrolling the tooltip, rather than scrolling the underlying inventory simultaneously.
- Reset scroll position when the hovered item changes.
- Preserve colors, formatting, enchantments, descriptions and equipment statistics.
- Support vanilla inventories, Repository, JEI, EMI and applicable custom GUIs.
- Leave ordinary tooltips that fit on-screen unaffected.

Especially important for fully enchanted Eldritch equipment.

**Acceptance:** Even exceptionally long equipment tooltips can be read in their entirety without moving the item or changing inventory pages.


# Balancing — 3


## B-02 — Dynamic Promise vein-mining limiter

**Status:** Partial

**Integration manifest:** `PromiseActions` captures origin/reach and limits candidate traversal to configuration-derived budget, protecting existing connectivity. Candidate count may underfill successful block budget; moving and upgraded configurations need testing.

**Remaining work:** Verify and finish one activation-wide budget including initial successful break; distinguish traversal candidates from actual broken blocks so valid candidates can fill the budget. Test movement, auto-break recursion, reach boundary, all 26 neighbors, crop/flower grouping, U1–U8 and Overdrive dimensions.

### Original requirements and acceptance contract

Limit the number of blocks broken during one vein-mining activation to the maximum number of blocks that can be broken through the corresponding shaped-mining configuration.

### **Base Promise capacity**

- Width: 3 blocks.
- Height: 4 blocks.
- Depth: 1 additional block beyond the initial layer.
- Total layers: 2.

\\[ 3\times4\times2=24\text{ blocks} \\]

The base Promise can therefore break a maximum of **24 blocks per vein-mining activation**.

### **Dynamic scaling**

- Calculate the limit using the actual shaped-mining dimensions.
- Scale automatically with relevant equipment enhancements and Overdrive.
- Do not introduce arbitrary separate limits for upgraded equipment.
- Include the initial manually broken block in the total.

### **Confirmed playtest defect**

Excessive mining chains specifically occur during vertical player movement. One manually broken Deepslate block resulted in over a thousand blocks being mined while the player moved vertically.

### **Required repair**

- Maintain one persistent block-breaking budget per activation.
- Player movement must never replenish the budget.
- Automatically broken blocks must never initiate fresh activations.
- Investigate the vertically moving search boundary.
- Anchor the original search boundary to the activation.
- Prioritize connected blocks near the original target.
- Stop at the block limit or existing reach boundary, whichever comes first.
- Require another manual activation before mining additional blocks.

### **Preserve confirmed working connectivity**

- All 26 neighboring positions, including faces, edges and corners.
- Same-block connectivity for ordinary blocks.
- Shared grass vegetation connectivity.
- Shared short-flower connectivity.
- Shared tall-flower connectivity.
- Shared mature-crop connectivity, including melons, pumpkins and sweet berry bushes.
- Exclusion of immature crops and pumpkin/melon stems.
- Existing loot routing and harvesting safeguards.

G-05 is already confirmed complete and must not be unnecessarily rewritten.

**Acceptance:** Jumping, falling, flying, ascending, descending or moving horizontally cannot cause a single activation to exceed its dynamically calculated block budget.


## B-04 — RNGesus Curse Trap revamp

**Status:** Partial

**Integration manifest:** `TrapRuntime`, `RngesusTrapBlock`, consumed-state model and blockstate: tribute calculation, title and single-use block property. Retains prior activation chance. Reset/restart, visuals and exact loot behavior require game tests.

**Remaining work:** Verify or repair exact per-stack rounded tribute deduction, title, charged top visual, consumed state persistence and rearm only on expedition reset. Ensure no teleport, no other inventories affected, no repeated activation or loot drops. Retain existing trigger probability unless user changes it.

### Original requirements and acceptance contract

Replace the existing teleportation punishment with a single-use Temple loot tribute trap.

### **Activation**

When the trap successfully triggers:

1. Roll one random whole percentage between 10% and 50%.
2. Remove that percentage from every nonempty stack in the affected player's locked Temple Lootbag.
3. Round each deducted quantity upward.
4. Display the tribute announcement as a large centered Minecraft title.
5. Change the trap's top appearance to the animated top texture of a lit/charged Respawn Anchor.
6. Permanently deactivate that trap for the remainder of the expedition.

The same rolled percentage applies to every affected stack.

\\[ \text{Removed quantity}= \left\lceil\frac{\text{Stack quantity}\times\text{Tribute percentage}}{100}\right\rceil \\]

| Original quantity | Tribute        | Removed | Remaining |
| ----------------- | -------------- | ------- | --------- |
| 3                 | 50%            | 2       | 1         |
| 7                 | 25%            | 2       | 5         |
| 64                | 10%            | 7       | 57        |
| 100               | 35%            | 35      | 65        |
| 1                 | Any valid roll | 1       | 0         |

Every nonempty stack loses at least one item.

### **Exact title format**

`He Demanded Tribute of <percentage>%`

Example: **He Demanded Tribute of 35%**

### **Trap persistence**

| State            | Appearance                 | Behavior              |
| ---------------- | -------------------------- | --------------------- |
| Armed            | Original trap texture      | Can activate          |
| Consumed         | Charged Respawn Anchor top | Cannot activate again |
| Expedition reset | Original trap texture      | Rearmed               |

- Consumed state persists across chunk unloads, relogs and server restarts.
- Do not inherit Respawn Anchor explosion or respawning mechanics.
- Destroy deducted loot rather than spawning physical drops.
- Do not affect player inventory, equipment, Repository or World Loot Cache.
- Remove the previous teleportation punishment entirely.

**Acceptance:** Each trap can levy tribute only once per expedition, deducts the correctly rounded quantities, announces the percentage and visibly indicates its consumed state.


## B-05 — Eldritch Overdrive enchantment ascension

**Status:** Partial

**Integration manifest:** `EldritchEnchantments`: dynamic +1 via enchantment-level event and purple tooltip suffix; stored smithing enchantments retained. Raw-level reads and hard-coded enchantment caps elsewhere still require audit.

**Remaining work:** Audit every raw enchantment-level read, cap, attribute and custom damage/repair calculation. Ensure effective +1 is used universally without mutating stored levels or double-applying; verify exact purple suffix and existing incompatibility overrides.

### Original requirements and acceptance contract

Every enchantment on Eldritch-tier Overdrive equipment receives an inherent **+1 effective enchantment level**.

This bonus bypasses both natural enchantment limits and Celestial Anvil overclocked limits.

| Stored enchantment      | Effective Eldritch enchantment |
| ----------------------- | ------------------------------ |
| Sharpness VI            | Sharpness VII                  |
| Fortune IV              | Fortune V                      |
| Alchemical IV           | Alchemical V                   |
| Kelp Wrap VI            | Kelp Wrap VII                  |
| Tsunami IV              | Tsunami V                      |
| Blessing of the Seas II | Blessing of the Seas III       |

### **Implementation rules**

- Keep underlying stored enchantment levels unchanged.
- Apply the effective bonus dynamically.
- Newly added enchantments also receive the bonus.
- Remove the bonus if the item no longer has Eldritch-tier status.
- Prevent repeated application through relogging, repairing, crafting or workstation interactions.
- Preserve legitimate overclocked enchantment incompatibilities.
- Ensure applicable vanilla and TOTA enchantment calculations recognize the effective level.

### **Tooltip display**

Display the original enchantment level followed by a separate `(+1)` suffix.

Eldritch Overdrive

Sharpness VI

(+1)

Fortune IV

(+1)

Alchemical IV

(+1)

Unbreaking IV

(+1)

Mending I

(+1)

The actual suffix must reuse the **exact existing purple color used for the Eldritch Overdrive status tooltip**, rather than introducing a new color.

**Acceptance:** Eldritch equipment visibly displays the inherent bonus, and actual enchantment effects use the increased effective level without permanently altering stored enchantments.


# Features — 15


## F-01 — KelpDrive Chest

**Status:** Open

**Integration manifest:** Complete KelpDrive workstation not implemented.

**Remaining work:** Complete the original requirements below, auditing and preserving any existing baseline implementation.

### Original requirements and acceptance contract

**Status:** Outstanding implementation carried forward from the Lucky Noodle repair docket.

Implement the complete workstation, including registration, recipe, block entity, GUI, model, textures, automation and JEI integration.

### **Shapeless crafting recipe**

| Ingredient                 | Quantity |
| -------------------------- | -------- |
| Axolite Ingot              | 1        |
| Chest                      | 2        |
| Hopper                     | 1        |
| **KelpDrive Chest output** | **1**    |

### **GUI**

Two independent 27-slot inventories displayed side by side.

### **KelpDrive Chest**

Ingredients

Push: ON

Outputs

Pull: ON

54 total storage slots

### **Workstation compatibility**

| KelpDrive placement | Supported workstation |
| ------------------- | --------------------- |
| Above               | Furnace               |
| Above               | Blast Furnace         |
| Above               | Smoker                |
| Below               | Campfire              |
| Below               | Soul Campfire         |

**Annealing Kiln is explicitly excluded.**

### **Automation**

- Left inventory supplies valid processing ingredients.
- Right inventory receives processed outputs.
- Push and Pull are independently toggleable.
- Support simultaneous Push and Pull.
- Respect actual workstation recipe eligibility.
- Pause transfers safely when relevant storage is full.
- Intercept campfire products before unnecessary physical item spawning.
- Preserve inventories and toggle settings across saves and restarts.
- Prevent item duplication and loss.

Fuel handling, transfer speed, external hopper access and physical block artwork remain open implementation decisions.

**Acceptance:** The workstation is craftable, placeable and functional with every approved workstation type, with independent persistent automation toggles.


## F-02 — Celestial Enchanter

**Status:** Open

**Integration manifest:** Complete Celestial Enchanter not implemented.

**Remaining work:** Complete the original requirements below, auditing and preserving any existing baseline implementation.

### Original requirements and acceptance contract

**Status:** Outstanding implementation carried forward from the Lucky Noodle repair docket.

Create TOTA's native replacement for Enchanting Infuser. Remove reliance on the optional Enchanting Infuser dependency.

### **Required functionality**

| Function                      | Requirement                              |
| ----------------------------- | ---------------------------------------- |
| Enchantment selection         | Manual selection                         |
| Enchantment levels            | Individually adjustable                  |
| Ordinary enchantments         | Supported                                |
| Treasure enchantments         | Supported                                |
| Payment                       | Raw XP points                            |
| Preview                       | Resulting enchantments and total XP cost |
| Equipment compatibility       | Eligible vanilla and TOTA gear           |
| Ring of the One               | Fully supported                          |
| Level breaking                | Celestial Anvil exclusive                |
| New incompatibility overrides | Celestial Anvil exclusive                |

### **Integration requirements**

- Preserve existing legitimate incompatibility overrides.
- Preserve equipment upgrades, Overdrive status and all unrelated item components.
- Support effective Eldritch enchantment levels without storing the inherent bonus as a normal enchantment.
- Respect normal enchantment caps during ordinary enchanting.
- Provide custom Celestial-themed GUI, block model, textures and recipe.
- Include JEI and Field Guide documentation.
- Support newly introduced enchantments.

Recipe, progression gate, XP pricing formula, enchantment reduction refunds and final artwork remain unspecified.

**Acceptance:** Players can perform precision XP-point-based enchanting, including treasure enchantments, without installing Enchanting Infuser.


## F-03 — Spirit Walker

**Status:** Partial

**Integration manifest:** Existing grave implementation retained; recovery XP transfer bypass added. Full expiry, offline/death/multiple-grave edge cases not reconciled.

**Remaining work:** Reconcile expiration across inventory/container/dropped/transferred keys, offline time and restarts, multiple graves, death interception and exactly-once scattering at unloaded graves. Verify XP and item overflow, milk removal and 10-second recovery grace. Preserve GraveLedger and temple death protection.

### Original requirements and acceptance contract

Complete the outstanding grave recovery, protection and expiration mechanics.

### **Initial death**

For ordinary grave-generating deaths:

- Preserve the existing Pearlescent Grave system.
- Respawn the player with their Hibiscus Grave Key.
- Grant Spirit Walker death immunity for up to five minutes (6,000 ticks).
- Maintain the expiration countdown on the key independently of the status effect.

Preserve the existing `GraveLedger` world SavedData architecture. The key references the persistent grave record rather than being the only location containing the player's belongings.

### **Recovery**

- Successful grave recovery returns stored belongings and XP.
- Consume the Grave Key.
- Transition remaining Spirit Walker protection into a ten-second grace period.
- Do not automatically restore protection that has already been removed through milk.

### **Milk interaction**

- Milk can remove Spirit Walker normally.
- Do not automatically reapply the effect.
- Milk does not invalidate the key or reset its countdown.

### **Expiration**

When the countdown expires:

- Invalidate the key.
- End any associated remaining Spirit Walker protection.
- Scatter stored belongings at the grave location exactly once.
- Preserve recovery data until scattering successfully completes.
- Handle unloaded grave locations without forcibly loading chunks.
- Prevent duplication or repeated scattering.

### **Remaining edge cases**

- Keys held inside containers.
- Dropped, transferred or otherwise inaccessible keys.
- Multiple grave records.
- Server restarts.
- Offline countdown semantics.
- Inventory overflow during recovery.
- XP handling during expiration.
- Exact lethal-damage interception behavior.

Dropping, storing or transferring the key must never extend its lifetime.

Preserve Temple-specific death interception, inventory retention and expedition ejection mechanics.

**Acceptance:** Recovery and expiration remain deterministic and conserve items without duplication, accidental loss or indefinite protection exploits.


## F-04 — Blessing of the Seas complete overhaul

**Status:** Partial

**Integration manifest:** `BlessingOfTheSeasEvents` reworked for three effective levels, five underwater allocations with redistribution and rain priority; default enchantment preservation. Acquisition tier gating and mixed-level scheduler validation remain.

**Remaining work:** Finish default-enchantment/acquisition pathways, Librarian tier gating, treasure/level-30 enchanting and Enchanter integration. Validate three effective-level intervals and repair amounts, five underwater allocations, redistribution, rain order and mixed-level/offhand decisions. Preserve G-01 and existing incompatible-enchantment overrides.

### Original requirements and acceptance contract

A treasure enchantment for all Axolite tools, weapons, armor and tridents, allowing durability restoration through water and rain.

### **Default Axolite enchantment**

Apply Blessing of the Seas I automatically when equipment is initially crafted or converted into Axolite.

| Original equipment            | Required result                             |
| ----------------------------- | ------------------------------------------- |
| No enchantments               | Add Blessing of the Seas I                  |
| Mending                       | Replace Mending with Blessing of the Seas I |
| Other enchantments            | Preserve them                               |
| Existing Blessing of the Seas | Preserve existing enchantment               |

Subsequent equipment upgrades preserve legitimate enchantments and incompatibility overrides.

### **Acquisition**

- Default enchantment on newly crafted Axolite equipment.
- Treasure loot.
- Librarians at tier three or higher.
- Rare level-30 enchanting availability.
- Applicable Celestial Enchanter integration.

### **Incompatibilities**

- Mending.
- Kelp Wrap.

Both may coexist through legitimate Celestial Anvil incompatibility overrides.

### **Final enchantment scaling**

| Effective level  | Restoration per allocation | Interval  | Relative repair rate |
| ---------------- | -------------------------- | --------- | -------------------- |
| I — Natural      | 1 durability               | 100 ticks | 1×                   |
| II — Overclocked | 2 durability               | 75 ticks  | 2.67×                |
| III — Eldritch   | 3 durability               | 50 ticks  | 6×                   |

Higher enchantment levels increase durability restored per allocation and reduce the repair interval. They do not create additional repair allocations.

### **Underwater restoration**

While submerged, use the established **five-allocation repair allowance**.

- Eligible equipped gear receives its normal restoration.
- An empty slot, unenchanted item or fully repaired item does not waste its allocation.
- Redirect unused allocations toward eligible equipment with the greatest percentage of durability lost.
- Reevaluate relative damage as restoration occurs.
- Use the receiving item's effective enchantment level to determine durability restored per allocation.
- Never repair beyond maximum durability.

Example: A level-I main-hand item has no Blessing of the Seas, while the boots are already fully repaired. Their unused allocations can restore the most proportionally damaged eligible armor instead.

### **Rain restoration**

When the player is exposed to actual rain, apply the following priority:

1. Main hand.
2. Helmet.
3. Chestplate.
4. Offhand.
5. Leggings.
6. Boots.

Skip unenchanted and fully repaired equipment. Shelter prevents rain-based repair.

Neither underwater nor rain restoration consumes XP.

### **Integration**

- Use effective Eldritch enchantment levels from B-05.
- Complete missing Librarian and treasure acquisition pathways.
- Resolve the deprecated fluid detection call under G-01.
- Preserve other applicable item components and enchantment functionality.

The exact mixed-level allocation scheduler and offhand participation in the five underwater allocations require an explicitly documented implementation decision.

**Acceptance:** The enchantment works during submersion and rain, scales at all three effective levels, redistributes unused underwater allocations and correctly participates in enchanting and Axolite crafting.


## F-05 — Driller and mining synergies

**Status:** Open

**Integration manifest:** Baseline Driller has mining and preliminary synergy implementation; continuous lasers, correct Axolite harvesting, routing and complete synergy audit remain. No new Driller patch.

**Remaining work:** Complete the original requirements below, auditing and preserving any existing baseline implementation.

### Original requirements and acceptance contract

Complete the Driller Innate and all approved synergy behavior.

### **Smithing recipe**

| Smithing slot | Ingredient             |
| ------------- | ---------------------- |
| Template      | Diamond Pickaxe        |
| Base          | Blank Training Medal   |
| Addition      | Redstone Block         |
| Result        | Driller Training Medal |

### **Command**

`/hey "<name>" drill`

The noodle automatically assists the player with mining ores and raw ore blocks.

- Use visible laser beams.
- Mine alongside the player.
- Support ore-veining.
- Target deposits within effective range.
- Require visibility through the player's field of view and line of sight, or the noodle's own line of sight.
- Support applicable vanilla and modded ores.
- Respect special harvesting requirements, including Axolite Ore.
- Complete proper continuous laser rendering.

### **Synergies**

| Synergy                       | Required Innates               | Effect                                                      |
| ----------------------------- | ------------------------------ | ----------------------------------------------------------- |
| Lucky Noodle Co.              | Driller + Prospector           | Fortune III                                                 |
| Haunted Driller               | Driller + Ghost                | Removes line-of-sight requirements                          |
| Workaholic                    | Driller + Angelic              | Fortune IV, automatic smelting, automatic lantern placement |
| Lucky Noodle Co. + Workaholic | Driller + Prospector + Angelic | Fortune V                                                   |

### **Workaholic restrictions**

- Cannot Attack or Guard while the synergy is active.
- Automatically smelts harvested ores.
- Places normal standing and hanging lanterns.
- Calculates Fortune before smelting.
- Remains compatible with Haunted Driller.

A noodle possessing Driller, Prospector, Angelic and Ghost can therefore mine concealed deposits with Fortune V, automatically smelt the resulting resources and illuminate its surroundings, but cannot Attack or Guard.

### **Universal noodle loot routing**

All noodle-generated drops must enter the owner's World Loot Cache directly.

This includes:

- Mining drops.
- Fortune bonus drops.
- Smelted products.
- Combat loot.
- Fetch rewards.
- Gardening harvests.

Preserve owner-addressed persistent overflow handling and compatibility with the existing World Loot Cache auto-deposit setting.

### **Implementation considerations**

The previous candidate used provisional defaults of six-block mining range, ten-tick scan interval and a sixteen-block vein limit. These were not independently finalized as permanent balancing values.

Lantern spacing, placement frequency and resource costs remain open.

Preserve the confirmed noodle performance improvements.

**Acceptance:** Driller mining, lasers, Fortune III/IV/V combinations, auto-smelting, wall-penetrating mining, lantern placement and combat restrictions all function as specified.


## F-06 — Gill Knowledge

**Status:** Partial

**Integration manifest:** `NoodleFetchRules` updates whitelist/blacklist and existing full-batch pricing pathway; recipe choice uses lowest XP then smallest output. Full fetch pathway consistency, cooldown and XP integration not verified.

**Remaining work:** Complete authoritative G-07 integration, all recipe classification and full-batch pricing, cooldown, XP spending/regression, Registry Diploma updates, capacity recalculation and refusal behavior. Verify all examples and permanent exclusions. Recipe selection remains provisional.

### Original requirements and acceptance contract

Complete the manufactured-item fetching Innate and its XP economy.

### **Smithing recipe**

| Smithing slot | Ingredient                    |
| ------------- | ----------------------------- |
| Template      | Book and Quill                |
| Base          | Blank Training Medal          |
| Addition      | Nether Star                   |
| Result        | Gill Knowledge Training Medal |

### **Ability**

Allows noodles to fetch otherwise restricted crafted items, provided they have an eligible recipe and the player has previously acquired the requested item in Survival.

Eligible recipes:

- Shaped crafting up to 3×3.
- Shapeless crafting up to 3×3.
- Stonecutter recipes.

Other manufactured-item recipe categories do not automatically qualify.

The permanent fetch blacklist under G-07 applies without exception.

### **XP pricing**

Five base noodle XP per occupied crafting ingredient slot, multiplied according to recipe type.

| Recipe             | XP cost per complete operation |
| ------------------ | ------------------------------ |
| Shapeless crafting | 10 × occupied ingredient slots |
| Shaped crafting    | 20 × occupied ingredient slots |
| Stonecutting       | 5 × output quantity            |

### **Examples**

| Request           | Delivered quantity | Noodle XP cost |
| ----------------- | ------------------ | -------------- |
| 1 Crafting Table  | 1                  | 80             |
| 3 Crafting Tables | 3                  | 240            |
| 1 Chest           | 1                  | 160            |
| 1 Diamond Pickaxe | 1                  | 100            |
| 3 Quartz Slabs    | 4                  | 20             |
| 64 Quartz Slabs   | 64                 | 320            |

Stonecutting examples assume the recipe yields two slabs per operation.

Always execute complete recipe batches. Round the number of operations upward to satisfy the requested quantity.

### **Restrictions and expenditure**

- Crafted-item fetching takes twice the normal fetch cooldown.
- Deduct XP from total accumulated noodle XP.
- Level regression is allowed.
- Recalculate the noodle's level and XP progress immediately.
- Update Registry Diploma data.
- Recalculate level-dependent fetch capacity.
- Refuse requests if available XP cannot cover the complete operation.
- Do not charge partial XP or initiate cooldown for an unaffordable request.
- Prevent negative XP balances.
- Normal resource fetching retains its ordinary cooldown and does not incur Gill Knowledge crafting charges.
- Deliver products into World Loot Cache.

The previous implementation contains recipe-classification and exclusion loopholes. Reconcile these together with G-07.

Recipe selection when multiple valid recipes produce the same output remains unspecified.

**Acceptance:** Gill Knowledge reliably prices complete recipe batches, respects permanent blacklists, charges the correct XP, permits level regression and refuses unaffordable requests.


## F-07 — Green Flippers

**Status:** Open

**Integration manifest:** Baseline gardening retained; modded farmland/crops, replanting reserve and persistence edge cases not completed.

**Remaining work:** Complete the original requirements below, auditing and preserving any existing baseline implementation.

### Original requirements and acceptance contract

Complete the persistent farming Innate and support modded farmland crops.

### **Smithing recipe**

| Smithing slot | Ingredient                    |
| ------------- | ----------------------------- |
| Template      | Poisonous Potato              |
| Base          | Blank Training Medal          |
| Addition      | Composter                     |
| Result        | Green Flippers Training Medal |

### **Command**

`/hey "<name>" garden`

When the player stands near a Composter and issues the command, the noodle establishes the Composter as its persistent home point.

### **Farming area**

A 9×9 horizontal square centered on the Composter, extending four blocks in each horizontal direction.

**9×9 farming area**

Central Composter · one plot checked every 40 ticks

### **Farming cycle**

Perform one action every 40 ticks (two seconds). Check one planted plot at a time.

| Crop condition   | Action                          | XP change |
| ---------------- | ------------------------------- | --------- |
| Mature           | Harvest and replant             | +5        |
| Immature         | Conjure and apply bonemeal once | −2        |
| Empty farmland   | Skip                            | 0         |
| Unsupported crop | Skip                            | 0         |

Advance to the next planted plot after each action rather than repeatedly fertilizing the same crop.

### **XP economy**

- Conjured bonemeal consumes noodle XP rather than physical bonemeal.
- Award five XP per successfully harvested crop, not per dropped item.
- Spending XP can cause level regression.
- If XP is insufficient, skip fertilization and continue tending the remaining plots.
- Naturally matured crops allow the noodle to recover XP.
- Preserve necessary replanting resources and send harvested surplus directly to World Loot Cache.

### **Crop compatibility**

Only crops planted on farmland or supported modded farmland equivalents qualify.

Include:

- Vanilla wheat, carrots, potatoes and beetroot.
- Applicable Farmer's Delight crops.
- Applicable MCA farmstead add-on crops.
- Doggy Talents Next rice paddy crops.
- Other compatible modded farmland crops.

Exclude:

- Melons and pumpkins.
- Melon and pumpkin stems.
- Sweet berry bushes.
- Sugar cane, bamboo and cactus.
- Trees and ordinary vegetation.

Use appropriate growth-stage detection, harvesting and replanting mechanics for supported modded crops rather than relying solely on vanilla `CropBlock` and `FarmBlock`.

### **Persistence**

- Preserve the home point across relogs and restarts.
- Do not automatically recall gardening noodles when the player logs out.
- Preserve farming assignment and scan progress.
- Resume when the assigned area is loaded.
- Do not forcibly load farming chunks.

Handling destruction of the assigned Composter remains open.

**Acceptance:** A gardening noodle persistently tends eligible crops within its assigned 9×9 farm, maintains the correct action interval and XP economy, and does not interfere with excluded vegetation.


## F-09 — Custom armor display

**Status:** Open

**Integration manifest:** Custom armor display geometry not implemented in this candidate.

**Remaining work:** Complete the original requirements below, auditing and preserving any existing baseline implementation.

### Original requirements and acceptance contract

Replace the existing standard humanoid armor approximation with the actual custom GeckoLib armor geometry.

- Use the supplied Axolite armor models.
- Support the existing custom Celestial armor geometry.
- Preserve textures and approved emissive accents.
- Correct display orientation and positioning.
- Support individual armor pieces and complete armor sets.
- Preserve existing equipped-player armor rendering.

**Acceptance:** Armor displayed through the applicable armor-display system uses the actual custom equipment models rather than vanilla biped approximations.


## F-11 — Celestial Gallery progression

**Status:** Open

**Integration manifest:** Gallery reward assignments, placement tracking and ending integration not completed.

**Remaining work:** Complete the original requirements below, auditing and preserving any existing baseline implementation.

### Original requirements and acceptance contract

Complete painting reward assignments and Celestial Palace gallery integration.

- Preserve all 18 registered physical paintings.
- Preserve the artwork overhaul already confirmed complete under F-10.
- Assign guaranteed thematic paintings as appropriate progression rewards.
- Track placement within designated Celestial Palace painting slots.
- Count correct placements toward gallery completion.
- Prevent duplicate placement credit and repeated reward claims.
- Preserve existing painting lighting, geometry and placement behavior.
- Integrate gallery completion with the eventual ending requirements.

The exact painting-to-chapter assignments, remaining reward sources and final ending requirements have not all been specified. Do not invent permanent progression requirements without documenting those decisions.

**Acceptance:** Painting rewards and designated Palace placements contribute reliably to persistent gallery progression.


## F-12 — Realm of the Cosmic ecosystem

**Status:** Open

**Integration manifest:** Cosmic flora reconciliation not completed.

**Remaining work:** Complete the original requirements below, auditing and preserving any existing baseline implementation.

### Original requirements and acceptance contract

Reconcile the remaining implementation and compatibility requirements for Cosmic flora.

### **Required flora**

| Flora        | Required behavior                                          |
| ------------ | ---------------------------------------------------------- |
| Eyeblossom   | Open and closed variants follow day/night                  |
| Hibiscus     | Pottable; no unnecessary separate potted creative-tab item |
| Lunar Coral  | Applicable variants of the coral trio                      |
| Cosmic Vines | Floor-grown, twisted growth; shear tip to stunt            |
| Cosmic Moss  | Full block and carpet; bonemeal spreading                  |
| Lunar moths  | Ambient pixel-sprite particles                             |

### **Growth and placement**

- Natural growth restricted to Cosmic Sand.
- Allow player placement on appropriate full blocks.
- Support applicable bonemeal growth.
- Support shearing and intended resource drops.
- Integrate relevant vegetation with bulk harvesting.
- Preserve already functional flora.

### **Lighting**

- Only the approved Lunawood and Cosmic Sand palettes emit their intended decorative lighting.
- Blossom trees produce sparkle effects.
- Sea Lanterns retain standard behavior.
- Avoid unintended additional emissive overlays.

**Acceptance:** All approved Cosmic vegetation follows its intended growth, placement, lighting, shearing and harvesting rules.


## F-13 — Deterministic world generation

**Status:** Open

**Integration manifest:** Seed-dependent generation cache audit not completed.

**Remaining work:** Complete the original requirements below, auditing and preserving any existing baseline implementation.

### Original requirements and acceptance contract

Complete reconciliation of seed-dependent Realm of the Cosmic and Abyss generation.

- Preserve the existing Axovinci procedural caching foundation.
- Preserve seed-dependent generation plans outside resettable dimension data.
- Ensure dimension resets reproduce the intended seed-specific terrain and generation.
- Verify cache validity and seed isolation.
- Prevent unrelated worlds from sharing incorrect cached generation plans.
- Preserve existing saved worlds.
- Avoid unnecessary regeneration and repeated expensive procedural calculations.
- Preserve seed-dependent painting behavior where already implemented.

Previous inspection identified a `tota_generation_cache` mechanism in the Abyss generation implementation. Verify and extend the existing system where necessary rather than implementing a competing cache.

**Acceptance:** Resetting either applicable dimension produces consistent seed-dependent generation without invalid cache reuse or excessive generation overhead.


## F-14 — Axolite Compass

**Status:** Partial

**Integration manifest:** `AxoliteCompassNavigation`, `AxoliteCompassScreen`, `AxoliteCompassPayload`, `TempleSeekerItem`, `EclipseMenu`, `TempleHudModules`, `CelestialHud`, `CelestialRadialWheel`: original item ID retained, recipe, navigation slot, upgrade via sapling/diamond catalyst/1000 XP, teal name, separate structure/biome tabs, per-stack target, registry search, wheel shortcut and stationary face/rotating needle. Dynamic destinations limited to loaded nearby blocks; true global active portal/lore tracking, migration, dedicated-server safety, search performance and all GUI/slot integrations still require build and game verification.

**Remaining work:** Replace limited loaded-block scan with reliable active portal/intact lore tracking and invalidation across valid search scope; check legacy item migration, dedicated-server safety, registry coverage, search performance, per-stack persistence and all slot/GUI/wheel integrations. Validate upgrade, teal name, biome ribbon and fixed face/rotating needle HUD. No duplicate direction/coordinate readouts.

### Original requirements and acceptance contract

Replace the Temple Seeker Compass with a universal structure and dynamic-destination navigation tool.

### **Identity and migration**

- Rename the item to Axolite Compass.
- Replace obsolete Temple Seeker references with Axolite Compass references.
- Preserve the existing compass appearance and animations.
- Safely migrate existing Temple Seeker Compasses in inventories, storage and saved worlds.
- Reuse the existing Temple Seeker active-portal tracking infrastructure.

### **Shaped crafting recipe**

Stardust

Axolite Ingot

Stardust

Gold Ingot

Compass

Gold Ingot

Stardust

Gold Ingot

Stardust

**Axolite Compass ×1**

| Ingredient    | Quantity |
| ------------- | -------- |
| Stardust      | 4        |
| Gold Ingot    | 3        |
| Axolite Ingot | 1        |
| Compass       | 1        |

### **Exact recipe layout**

```
S A S
G C G
S G S

S = Stardust
A = Axolite Ingot
G = Gold Ingot
C = Compass
```

### **Navigation GUI**

Right-clicking opens a searchable destination selection interface.

| Destination            | Search behavior                                 |
| ---------------------- | ----------------------------------------------- |
| Active Shallows Portal | Nearest valid active entrance                   |
| Active Temple Portal   | Nearest valid active entrance                   |
| Unclaimed Lore Block   | Nearest intact Lore Block or Abyssal Lore Block |
| Merolotl Ruins         | Nearest registered structure                    |
| Merolotl Village       | Nearest registered structure                    |
| Atlantean Village      | Nearest registered structure                    |
| Vanilla structures     | Dynamically populated from registry             |
| Modded structures      | Dynamically populated from registry             |
| Other TOTA structures  | Dynamically populated from registry             |

Support any applicable registered structure rather than maintaining a fixed list of vanilla destinations.

### **Unclaimed lore tracking**

Search for the actual registered intact blocks:

| Block                     | Valid destination |
| ------------------------- | ----------------- |
| Lore Block                | Yes               |
| Abyssal Lore Block        | Yes               |
| Broken Lore Block         | No                |
| Broken Abyssal Lore Block | No                |

The nearest of either intact variant qualifies. Once claimed, its registered block identity changes, so separate claimed-lore tracking is unnecessary.

### **Active portal tracking**

- Validate actual active portal state.
- Exclude retired and invalid portals.
- Integrate with Q-03 Shallows lifecycle changes.
- Preserve existing Temple Seeker functionality.

### **Destination behavior**

- Store the selected destination on the compass itself.
- Make the needle point toward the located destination.
- Invalidate claimed Lore Blocks and retired portals.
- Use bounded, cached searches.
- Avoid scanning extensive areas or registries every tick.
- Populate available structures dynamically.

### **Celestial Quick Access Wheel**

Give the Axolite Compass a dedicated utility button.

- Open its destination selection GUI directly.
- Display when the player has an available Axolite Compass.
- No need to physically hold it.
- Preserve its selected destination.
- Avoid overlapping existing wheel controls.
- Do not consume one of the nine item quickswap slots.
- Preserve existing wheel persistence and deliberate-close behavior.

Search radius, cross-dimensional navigation, coordinate visibility and possible XP search costs remain unspecified.

**Acceptance:** The Axolite Compass replaces Temple Seeker safely, locates registered structures and valid dynamic destinations, and provides functional navigation through both its item interaction and Quick Access Wheel button.


### Approved current-chat addenda (mandatory)

- Accept standard and upgraded Axolite Compass in the Navigation Slot; preserve selected destination on insertion/removal.
- Celestial Anvil: Item 1 Axolite Compass; Item 2 any valid sapling; Diamond Block catalyst; exactly 1,000 raw XP points. Unlock biome searching persistently on the same item, retaining existing components and structure search.
- Upgraded item name is teal-green. Secondary ribbon tab switches to biome search, like Nature’s Compass; registry-populated vanilla and modded biomes; no external dependency required.
- Navigation data and coordinates are displayed in the existing CelestialHUD Navigation Module. Replace `< ^ > v` glyphs with a fixed compass face and smoothly rotating needle, with full 360-degree accuracy and wraparound. The face itself must not rotate.
- Preserve the Quick Access Wheel shortcut and all original destination types. Integrate with G-03/Q-01.

**Acceptance extension:** Both compass variants fit the slot; upgrade requires correct ingredients/catalyst/XP, persists across relog, unlocks biome ribbon, retains structure search and targets the located biome; HUD face stays fixed as the needle moves. Retired entrances and claimed lore never remain valid destinations.


## F-15 — Alchemical enchantment

**Status:** Partial

**Integration manifest:** Alchemical enchantment JSON, item tag and damage event handler added. Projectile pickup item may not identify bow/crossbow; Promise/Ring custom attacks and acquisition paths incomplete.

**Remaining work:** Complete weapon-source resolution for projectiles and custom attacks (Promise/Ring), all ordinary acquisition sources excluding Piglin bartering, correct probability, harmful pool plus Shellshocked, stacking/duration/instant damage and immunity handling. Verify no duplicate proc per event.

### Original requirements and acceptance contract

A universal offensive weapon enchantment applying randomized negative status effects.

### **Enchantment scaling**

| Effective level  | Activation chance per hit | Effect-level cap |
| ---------------- | ------------------------- | ---------------- |
| I                | 5%                        | I                |
| II               | 10%                       | II               |
| III              | 15%                       | III              |
| IV — Overclocked | 20%                       | IV               |
| V — Eldritch     | 25%                       | V                |

Natural maximum III, Celestial Anvil maximum IV and effective Eldritch maximum V.

### **Effect behavior**

On successful activation:

- Randomly choose one negative vanilla status effect or TOTA's Shellshocked.
- Apply timed effects for five seconds (100 ticks).
- If the target already has the selected effect, increase its level by one.
- Refresh the effect duration.
- Cap stacking at the weapon's effective Alchemical level.
- Different effects may coexist.
- Instant Damage is dealt immediately rather than applied as a timed effect.
- Preserve explicit boss and entity effect immunities.

### **Weapon compatibility**

Universal offensive weapon support, including:

- Swords and applicable melee weapons.
- Ranged weapons.
- Tridents.
- Ring of the One.
- Axoluthu's Promise.
- Applicable special TOTA weapon attacks.

Avoid multiple unintended activations from the same damage event.

### **Acquisition**

Regular, non-treasure enchantment available through all applicable ordinary enchantment sources.

Include enchanting tables, Librarians, enchanted loot and Celestial Enchanter.

**Piglin bartering is explicitly excluded.**

**Acceptance:** Alchemical triggers at the correct probability, applies randomized effects, stacks and refreshes correctly, and scales through overclocking and Eldritch bonuses.


## F-16 — Kelp Wrap enchantment

**Status:** Partial

**Integration manifest:** Kelp Wrap enchantment, additive player XP event, upward rounding and selected transfer exclusions added. Master librarian and specific treasure loot not implemented; all XP pathways not audited.

**Remaining work:** Implement Master Librarian and level-30 Stronghold/End City treasure paths, Enchanter support and incompatibility overrides. Audit all genuine XP acquisition and transfer exclusions to avoid multiplication of existing XP. Verify 5% per effective level per piece and final upward rounding.

### Original requirements and acceptance contract

A universal armor enchantment providing an overall player XP gain bonus.

### **Scaling**

Each equipped armor piece provides **+5% XP gain per effective enchantment level**.

| Effective level  | Bonus per piece | Full-set bonus |
| ---------------- | --------------- | -------------- |
| I                | +5%             | +20%           |
| II               | +10%            | +40%           |
| III              | +15%            | +60%           |
| IV               | +20%            | +80%           |
| V                | +25%            | +100%          |
| VI — Overclocked | +30%            | +120%          |
| VII — Eldritch   | +35%            | +140%          |

Natural maximum V, Celestial Anvil maximum VI and effective Eldritch maximum VII.

A complete Eldritch Kelp Wrap set provides 2.4× normal XP before rounding.

### **XP formula**

\\[ XP\_{\text{final}}= \left\lceil XP\_{\text{base}}\times \left(1+0.05\sum L\right) \right\rceil \\]

Here, \\(L\\) is the effective Kelp Wrap level of each equipped armor piece.

- Combine armor bonuses additively.
- Round the final XP award upward to the nearest whole number.
- Do not maintain fractional XP balances.
- Apply to overall player XP acquisition.
- Prevent recursive XP multiplication.
- Do not multiply XP merely because it is transferred between storage systems.

### **Treasure acquisition**

| Source              | Requirement                      |
| ------------------- | -------------------------------- |
| Celestial Enchanter | Treasure enchantment access      |
| Librarian           | Master tier                      |
| Stronghold chests   | Level-30 enchanted treasure loot |
| End City chests     | Level-30 enchanted treasure loot |

### **Incompatibilities**

- Mending.
- Blessing of the Seas.

Celestial Anvil incompatibility overrides can legitimately combine these enchantments.

The purpose is to support the expensive Celestial Anvil upgrade economy, rather than reducing existing upgrade costs.

Exact treasure loot probabilities remain unspecified.

**Acceptance:** All equipped armor bonuses stack correctly, XP is rounded upward, acquisition restrictions are enforced and overclocked/Eldritch bonuses function.


## F-17 — Tsunami enchantment

**Status:** Partial

**Integration manifest:** Tsunami enchantment and player max-health transient modifier with health clamping added. Equipment compatibility, acquisition and interaction tests pending.

**Remaining work:** Verify all eligible armor including modded gear, additive attributes, Eldritch levels, equipment swap/clamp behavior and no free healing. Finalize or document acquisition and incompatibility defaults; verify coexistence with other health modifiers.

### Original requirements and acceptance contract

A universal armor enchantment increasing maximum health.

### **Final approved scaling**

Natural maximum III, Celestial Anvil maximum IV and effective Eldritch maximum V.

Each equipped armor piece grants **+2 maximum HP per effective enchantment level**.

| Effective level  | HP per piece | Full-set bonus | Total player hearts\* |
| ---------------- | ------------ | -------------- | --------------------- |
| I                | +2           | +8             | 14                    |
| II               | +4           | +16            | 18                    |
| III              | +6           | +24            | 22                    |
| IV — Overclocked | +8           | +32            | 26                    |
| V — Eldritch     | +10          | +40            | 30                    |

*Assuming vanilla base health of 20 HP and no other health modifiers.*

- Support all applicable vanilla and modded armor.
- Stack bonuses additively across equipped pieces.
- Recalculate maximum health upon equipment changes.
- Use effective Eldritch enchantment levels.
- Prevent repeated armor swapping from granting free healing.
- Correctly clamp current health when maximum health decreases.
- Preserve unrelated health modifiers.

Acquisition sources and enchantment incompatibilities remain unspecified.

**Acceptance:** All equipped pieces grant the correct additive health bonuses, with no attribute duplication or equipment-swapping healing exploit.


# Implementation candidates — 5 (validation queue, not closed)

Do not unnecessarily redo these source changes. Compile, test and repair any failures before declaring passed.


## G-01 — Blessing of the Seas compiler deprecation

**Status:** Candidate — uncompiled and untested.

**Integration manifest:** `BlessingOfTheSeasEvents`: removed deprecated fluid call, underwater detection uses `isUnderWater`; rain exposure checked. Compile and water/rain tests pending.

**File:** `BlessingOfTheSeasEvents.java`, reported line 16.

- Replace deprecated `Entity.isEyeInFluid(TagKey<Fluid>)` with a supported NeoForge 1.21.1 alternative.
- Do not merely suppress the warning.
- Preserve correct water detection.
- Integrate with the complete Blessing of the Seas overhaul under F-04.

**Acceptance:** No corresponding compiler deprecation warning; underwater and rain repair function correctly.


## G-04 — Cooked Rice Bowl consumption overflow

**Status:** Candidate — uncompiled and untested.

**Integration manifest:** `RiceBowlItem` and `ModItems`: manual consumption returns bowl and routes overflow via persistent loot delivery; Gluttonous path preserved. Test full inventory, stacked items and automatic consumption.

The cooked rice bowl returns one empty wooden bowl when consumed.

Finish the remaining manual-consumption overflow behavior:

- Return exactly one bowl.
- Send it to the player's inventory if space is available.
- Otherwise, deliver it to the World Loot Cache.
- Preserve the working Gluttonous automatic-consumption behavior.
- Do not duplicate bowls or alter existing food statistics.

**Acceptance:** Manual and automatic consumption conserve containers, including when the player's inventory is completely full.


## Q-02 — Chiseled architectural cleanup

**Status:** Candidate — uncompiled and untested.

**Integration manifest:** Removed 130 obsolete chiseled-shape output recipe JSONs; old registrations/models retained for saves. Audit loot and external acquisition paths in game.

Chiseled blocks should not have slab, stair or vertical architectural variants.

- Complete safe handling of obsolete chiseled variants.
- Preserve existing worlds and previously placed blocks during migration.
- Remove obsolete variants from active crafting and acquisition pathways.
- Preserve the original full chiseled blocks and their artwork.
- Avoid unnecessary missing-registry errors or destructive world changes.

The current source reportedly retains obsolete variants as hidden legacy registrations. Reconcile that implementation before deciding how to finish migration.

**Acceptance:** No obsolete chiseled shape variants are normally obtainable, and existing worlds remain safe.


## B-01 — Nether Star crafting cost

**Status:** Candidate — uncompiled and untested.

**Integration manifest:** `nether_star_from_stardust.json` changed to 9 Stardust. Recipe viewer and actual crafting test pending.

Increase the existing Nether Star crafting recipe from four Stardust to nine Stardust.

| Input      | Output        |
| ---------- | ------------- |
| 9 Stardust | 1 Nether Star |

Preserve all other Nether Star acquisition methods.

**Acceptance:** The old four-Stardust recipe is no longer available, and nine Stardust produces one Nether Star.


## B-03 — Ring of the One ricochet targeting priority

**Status:** Candidate — uncompiled and untested.

**Integration manifest:** `RingBoomerangCombat`: hostile target search before harvest target search; ordinary trajectory retained. Test passive exclusions, ricochets and Treecapitator.

Change bounce-homing target selection to prioritize hostile mobs.

| Priority | Target                                      |
| -------- | ------------------------------------------- |
| 1        | Valid hostile mob within homing range       |
| 2        | Valid harvestable block within homing range |
| 3        | Ordinary ricochet trajectory                |

- Reevaluate target priorities after each ricochet.
- Hostile mobs take priority even when a harvestable block is closer.
- Never intentionally target passive mobs, friendly companions or the owner.
- Only pursue harvesting when no valid hostile target exists.
- Preserve established homing range, damage values and bounce limits.
- Preserve Treecapitator behavior, harvesting chains, successful-harvest cooldown resets and momentum.

**Acceptance:** The Ring attacks available hostile mobs before attempting to harvest nearby vegetation or other resources.


# **SECTION V — CLOSED ENTRIES: DO NOT REIMPLEMENT**

The following 13 entries were explicitly confirmed complete and present in-game by the user on December 3, 2026.

| ID   | Entry                                       | Status               |
| ---- | ------------------------------------------- | -------------------- |
| G-02 | Axolite Pickaxe first-person grip           | ✅ Confirmed complete |
| G-05 | Promise vegetation vein-mining connectivity | ✅ Confirmed complete |
| G-06 | Repository visual consolidation             | ✅ Confirmed complete |
| G-08 | JEI/EMI recipe transfers                    | ✅ Confirmed complete |
| G-10 | Golden Pickaxe Easter egg                   | ✅ Confirmed complete |
| G-11 | Baby Noodle performance                     | ✅ Confirmed complete |
| G-12 | First-person rendering performance          | ✅ Confirmed complete |
| G-13 | Vulkan stability                            | ✅ Confirmed complete |
| G-17 | Companion rendering                         | ✅ Confirmed complete |
| G-18 | Promise animation and locomotion            | ✅ Confirmed complete |
| G-19 | Reef.IO                                     | ✅ Confirmed complete |
| F-08 | Progression tree                            | ✅ Confirmed complete |
| F-10 | Painting artwork overhaul                   | ✅ Confirmed complete |

These are regression-protection requirements, not outstanding implementation tasks.

In particular:

- Preserve all 57 progression quests and their saved completion states.
- Preserve the completed painting artwork.
- Preserve Repository consolidation and recipe transfers.
- Preserve existing Reef.IO functionality.
- Preserve the corrected pickaxe grip.
- Preserve vegetation connectivity while introducing B-02's mining budget.
- Preserve Promise locomotion and animation while repairing G-21 and G-22.
- Preserve the existing companion rendering and performance improvements.

Only modify closed systems where integration with an active entry genuinely requires it.


# **SECTION VI — REMAINING DESIGN DECISIONS**

The following details were not explicitly finalized. They remain attached to their existing entries and do not increase the docket count.

| Entry | Open decision                                                                              |
| ----- | ------------------------------------------------------------------------------------------ |
| F-01  | KelpDrive fuel automation, transfer rate, external hopper access and block artwork         |
| F-02  | Celestial Enchanter recipe, progression gate, XP pricing, refunds and artwork              |
| F-03  | Offline expiration, multiple graves, exact damage interception and XP scattering           |
| F-04  | Mixed-level repair scheduling and offhand participation in the five underwater allocations |
| F-05  | Lantern placement cost, frequency and spacing; final Driller range and speed               |
| F-06  | Selection between multiple eligible recipes producing the same item                        |
| F-07  | Behavior when assigned Composter is destroyed                                              |
| F-11  | Exact painting reward assignments and eventual ending requirements                         |
| F-14  | Search radius, cross-dimensional behavior and search costs; HUD coordinates already approved          |
| F-16  | Exact treasure loot probabilities                                                          |
| F-17  | Acquisition sources and incompatibilities                                                  |

Where a reasonable implementation default is necessary, explicitly record it in the patch report. Do not silently convert provisional decisions into permanent approved specifications.

Previously deferred future-development concepts remain outside this active repair scope unless separately greenlighted.


## Decisions and known limitations

- No changes to the 13 entries' intended closed status. Related shared files were modified for active integrations, so regression tests remain necessary. Do not treat them as freshly verified.
- Preserve original compass registry ID `temple_seeker` and existing art. Compass search currently uses 64-chunk structure radius and 6,400-block biome radius, one dimension at a time; dynamic portal/lore scan is a 32-block cube of loaded chunks. 100-tick request cooldown, no per-search XP charge. These are provisional, not user-approved balance decisions. Teal color `#28C5A2`. Biome tab uses registry keys. Existing shift-use behavior retained.
- Blessing underwater primary allocation slots are main hand and four armor slots; offhand may receive redirected unused allocations. Scheduling uses each item's own effective-level interval. Rain prioritizes the first eligible damaged item. These are provisional choices.
- Gill Knowledge selects the lowest calculated XP cost, then least batch output. Natural classification is still incomplete. Existing Driller and gardening defaults retained.
- Alchemical uses a harmful vanilla effect pool plus Shellshocked; Tsunami currently ordinary acquisition. Kelp Wrap specified loot restrictions remain open. XP transfer exemptions cover the patched anvil/grave transfers only.
- Trap retains old trigger probability and changes punishment only on a successful trigger. Persistent consumed block state relies on normal template reset; not validated.
- The Ring tool component may be overridden by SwordItem construction. This candidate does not establish the desired harvesting tier in-game.
- This is not a fully implemented release. The original docket and compass addenda remain authoritative, including acceptance tests for every entry. Remaining open design decisions in that docket are not silently resolved.


# **SECTION VII — IMPLEMENTATION AND PACKAGING CONTRACT**

## **Authoritative baseline**

Use the newest complete source checkpoint supplied by the user when implementation is greenlighted.

Continue from the Zoro-Proof partial integration source tree if accepted; preserve the original Zoro-Proof archive as backup. A newer user-supplied benchmark supersedes this baseline. Do not stack the replacement archive as an overlay.

Preserve existing saves, registered IDs, item components, persistent data and confirmed working behavior.

## **Individual-entry workflow**

**Work through the 30 outstanding implementation entries one at a time, and verify the 5 candidates separately.**

For each entry:

1. Inspect the actual source and identify existing implementations.
2. Reconcile the original requirement and every subsequent approved addendum.
3. Implement the missing functionality or repair the actual defect.
4. Verify Java, JSON, assets, registrations, persistence and integration as applicable.
5. Record changed files and implementation evidence against that docket identifier.
6. Record any unresolved blockers or unapproved implementation decisions.
7. Define the corresponding in-game acceptance test.
8. Proceed to the next entry.

Shared dependencies may be implemented in dependency order rather than strict numerical order, provided every entry receives individual verification.

## **Suggested implementation order**

| Phase | Scope                                                                           |
| ----- | ------------------------------------------------------------------------------- |
| 1     | Critical integrity: grave recovery, Shallows reset, crafting remainder handling |
| 2     | Shared enchantment infrastructure and Eldritch effective-level calculation      |
| 3     | Blessing of the Seas, Alchemical, Kelp Wrap and Tsunami                         |
| 4     | Complete both outstanding workstations                                          |
| 5     | Unified fetch eligibility, Gill Knowledge, Driller and Green Flippers           |
| 6     | Promise mining limiter, armor piercing and Ring targeting                       |
| 7     | Axolite Compass and active-destination tracking                                 |
| 8     | Remaining rendering, harvesting, mounting and architectural repairs             |
| 9     | Gallery, ecological and deterministic-generation reconciliation                 |
| 10    | JEI, Field Guide, tooltips and final integration validation                     |

This ordering is proposed for dependency management, not an alteration of the approved scope.

## **Completion status definitions**

| Status                   | Meaning                                                         |
| ------------------------ | --------------------------------------------------------------- |
| Pending                  | Implementation not started                                      |
| In progress              | Implementation incomplete                                       |
| Blocked                  | Cannot complete due to an identified prerequisite or limitation |
| Implemented              | Required source functionality implemented                       |
| Awaiting in-game testing | Implementation complete and available validation performed      |
| Passed                   | User-confirmed successful in-game testing                       |
| Failed                   | Playtesting revealed a remaining defect                         |

**Target delivery status: Awaiting in-game testing for all 35 active entries.**

Do not label an incomplete implementation as finished simply because it has been included in a ZIP. Any genuine blocker must remain explicitly identified.

## **Packaging requirements**

- Deliver one consolidated ZIP containing the integrated implementation.
- Do not distribute individual mini-patches for separate entries.
- Prefer a changed/new-file `src` overlay preserving original directory paths.
- If actual file deletions are necessary, use one complete `src` replacement archive and document the replacement requirement.
- Include a detailed per-entry implementation manifest.
- Identify any files added, modified or deleted.
- Document compilation and validation results accurately.
- Explicitly distinguish static validation from successful NeoForge compilation.
- Preserve the original checkpoint as a backup.

A source-only checkpoint may not contain the Gradle build environment or dependencies required for a full compilation. This limitation must be disclosed rather than claiming an unperformed build passed.


# Portable tracking checklist


## Partial — 16


- [ ] G-03 — Celestial Anvil JEI integration

- [ ] G-07 — Unified Baby Noodle fetch eligibility

- [ ] G-20 — Celestial harvesting compatibility

- [ ] G-22 — Universal Promise armor piercing

- [ ] Q-01 — Acquisition documentation

- [ ] Q-03 — Shallows portal lifecycle and full entity cleanup

- [ ] B-02 — Dynamic Promise vein-mining limiter

- [ ] B-04 — RNGesus Curse Trap revamp

- [ ] B-05 — Eldritch Overdrive enchantment ascension

- [ ] F-03 — Spirit Walker

- [ ] F-04 — Blessing of the Seas complete overhaul

- [ ] F-06 — Gill Knowledge

- [ ] F-14 — Axolite Compass

- [ ] F-15 — Alchemical enchantment

- [ ] F-16 — Kelp Wrap enchantment

- [ ] F-17 — Tsunami enchantment

## Open — 14


- [ ] G-09 — Aquatic mob shoreline navigation

- [ ] G-14 — Glass rendering

- [ ] G-15 — Architectural asset cleanup

- [ ] G-16 — Allfather mounting

- [ ] G-21 — Promise tentacle laser water-xray

- [ ] Q-04 — Scrollable item tooltips

- [ ] F-01 — KelpDrive Chest

- [ ] F-02 — Celestial Enchanter

- [ ] F-05 — Driller and mining synergies

- [ ] F-07 — Green Flippers

- [ ] F-09 — Custom armor display

- [ ] F-11 — Celestial Gallery progression

- [ ] F-12 — Realm of the Cosmic ecosystem

- [ ] F-13 — Deterministic world generation

## Candidate — 5


- [ ] G-01 — Blessing of the Seas compiler deprecation

- [ ] G-04 — Cooked Rice Bowl consumption overflow

- [ ] Q-02 — Chiseled architectural cleanup

- [ ] B-01 — Nether Star crafting cost

- [ ] B-03 — Ring of the One ricochet targeting priority


**END OF PORTABLE DOCKET**


---

# Appendix C — Historical source: `TOTA_V33_Country_Gills_Implementation_Manifest.md`

**Preserved verbatim.** SHA-256: `084e456f9af3a111d5efee5d8452242ec47d4c3c58cfa2e2ef6b40e39cb38073`. Current V34 authority above supersedes conflicts.

# Country Gills — 19-entry integration candidate
Source-only baseline: Checkpoint - Country Gills Take Me Home.zip. Overlay; merge paths and overwrite. No source files deleted. Retired NavigationIndex.java replaced with an inert package/comment source to avoid a full replacement. Run Gradle clean before compiling.
**Not a confirmed complete release.** Every entry has source changes; limitations and provisional design choices below. Runtime tests and dependency-aware compilation not performed.
## Per-entry report
### G-01 — Four compiler warnings
Replaced deprecated clone-stack call, mod bus annotation and effect eligibility call. Full compilation unverified.
Acceptance: Compile and verify no warnings for NoodleGardening, HarvestComponents or ProgressionEnchantments. Test replanting and Alchemical immunities.

### G-03 — Ring U1–U8
Added Ring to shared enhancement recipe and JEI. Provisional: 1 Stardust per tier, shared Promise raw XP curve, no catalyst, +1 block/entity interaction reach per tier while held. No prior exact Ring tier recipe found.
Acceptance: View all eight JEI recipes; transmute a Ring through U1–U8, check held reach and correct XP/reagent cost.

### G-14 — Glass panes
Overrode three vanilla pane templates to cull horizontal faces against adjacent full blocks, preserving UVs. Source-based candidate; Vulkan and connected-texture behavior needs visual testing.
Acceptance: Place stained panes on sand, view lower edge at shallow angle, also test suspended panes, vertical connections and other glass shapes.

### G-20 — Harvesting and cobwebs
Added actual workstation IDs to pickaxe mining tag, cobweb target in Ring vegetation path. Runtime tier and existing stack behavior unverified.
Acceptance: Use existing enhanced Axolite pick on Celestial Anvil and other workstations; confirm proper drops; Ring harvest cobwebs, retain multitool and hostile targeting.

### G-21 — Promise water-xray
Core uses depth-aware geometry and explicit water attenuation for Promise beam vertices above-water view. No GPU test; translucency ordering and glass interactions not proven.
Acceptance: Above water and underwater, first/third-person; compare clear air and glass; check beam glow/spine attachment.

### G-23 — Boss Wrath rewards
Reuses one roll of phase62 shulker loot table directly in locked inventory, with persistent overflow for a full bag; existing extraction packaging preserved. Overflow is secured and announced but not individually displayed in the 54-slot GUI. Extraction timer remains existing in-memory session; restart during timer needs testing.
Acceptance: Defeat boss; inspect locked lootbag, test full 54-slot bag, successful extraction, death/ejection, multiplayer.

### G-24 — Lore altar NBT
Actual template 11x5x11 had absent x=3..7, y=2, z=7 row. Added five stone brick records (196->201), preserved palette, dimensions and other records. Verify intended appearance.
Acceptance: Generate altar at every rotation; inspect back row.

### G-25 — Reef.IO network
Targeted free endpoint discovery and six-side adjacency; did not rewrite conduits/drives. Exact in-game cause and endpoint access still require confirmation.
Acceptance: Connect Dashboard and Abyssal Chest directly and through cables; inventory/workstations accessible after reconnection/relog.

### Q-01 — Documentation
Added four guide entries and Ring JEI listings. Complete EMI coverage is not independently verified; no separate exhaustive EMI rewrite.
Acceptance: Compare JEI/EMI and Field Guide with actual ring, pantry, compass, Promise and exclusive book mechanics.

### Q-05 — Gluttonous Pantry
Independent 56-slot counted pantry, food tab, dynamic stack capacity, persistent contents, Gluttonous exclusively uses it. Provisional 56 slots; existing exclusion for harmful/raw foods retained; direct one-click Repository-to-Pantry bulk transfer not added.
Acceptance: Move foods from Repository via inventory or cursor, verify freed storage, capacity scales, hunger least waste, healing highest saturation, tie earliest, empty pantry consumes nothing, reserve Oasis Sushi.

### Q-06 — Repository sort
Sorted displayed repository list descending actual quantity, stable ties, no physical relocation of stored slots.
Acceptance: Deposit and withdraw unequal quantities across pages, filter/search, tie order and rapid clicks. Pantry must not sort.

### Q-07 — Universal U suffix
Hover-name mixin reads actual existing stored enhancement tier. No duplicate exact suffix; exact legacy color formatting across every renderer not confirmed.
Acceptance: Inspect U1/U8 existing and upgraded eligible items, custom names, Overdrive/Eldritch, JEI.

### Q-08 — World Loot Bundle overflow
Held bundle sends inventory overflow to counted World Drop Cache; retains bundle remainder if both storage destinations full. Physical pickup uses existing path.
Acceptance: Fill inventory, open bundle; cache receives overflow; full cache retains remaining bundle; no duplicates.

### F-01 — KelpDrive XP
Tracks furnace recipe-use counters and fractional XP, Claim XP control. Provisional manual claim; breaking chest drops whole stored XP. Recipe accessor and client sync require compilation/runtime test.
Acceptance: Smelt varied recipes, pull output, claim XP, ensure fractional accumulation, no double claims, persistence/break.

### F-02 — Enchanter
Server and UI compatibility controls, six enchant exclusions, dedicated Cosmic Book reward tag and loot pools. Provisional independent rolls: 10% tier IV, 25% Sanctum/boss. Loot-function codec and other modded acquisition paths unverified.
Acceptance: Select mutually incompatible enchants; dark and disabled, reversible; six exclusive enchants absent from direct enchanting/trades/random loot; Cosmic Book from eligible rewards.

### F-03 — Spirit Walker
Target-change guard, clears existing mob targets, cancels LivingFallEvent, spectral vignette. Custom AI which does not use Mob target may need further integration; grave ledger retained.
Acceptance: Die/recover, hostile targets clear, no fall damage, overlay only active first-person, milk/expiry/grace. Test custom bosses.

### F-14 — Axolite Compass + Abyss lore
Retired failed index implementation/hooks, structure-first actual block validation, bounded alternate locate probes (not exhaustive nearest enumeration), Home/arrival. 40% registered ordinary Abyss landmarks/villages, Treedom 100%, jellyfish 5%, max1. Jellyfish discovery currently checks loaded candidates only. Unloaded procedural jellyfish and already generated lore placement are not fully migrated. Other procedural structure variants not comprehensively enumerated. User HUD tweaks not specified.
Acceptance: Locate active portals/lore (including consumed and old structures); structure/biome search; Home all dimensions, arrival within 5; lore probabilities and placement.

### F-18 — Eldritch Promise
Separated selected offsets from upgrade bonuses, unlimited total vein count only Eldritch, incremental auto scan and virtual Fortune III enhanced Axolite pick, land horizontal speed and both swim modes doubled. Manual vein uses existing held tool; auto jobs use virtual Fortune III (no Silk Touch/higher Fortune interaction). Land vertical acceleration and exact speed measurement not independently verified. Unloaded blocks are not generated to continue a vein.
Acceptance: U8 all offsets zero and max14x14x5; Eldritch automatic visible ore with empty hand, Fortune III, combat suspension, unlimited connected vertical chain; lower tier cap and 2x movement modes.

### F-19 — 76 quest roadmap
IDs 0–56 retained; new 57–75, high 64-bit word and packet, Temple/Watergate ribbons, gameplay hooks. New cache milestones assigned on freshly generated Temple modules; old existing caches not migrated. Watergate quest detects correct disc playing near gate rather than only actual inserter. New chapters use existing zero-reward default; Chapter 3 Glass and Metals not supplied. No old IDs reset.
Acceptance: Old 57 remain completed; test 19 new quests including IDs >63, event triggers, cache transitions, victory plus extraction, death, Watergate and anchor.

## Validation
- Java 21 compiler parser: 764 Java files, zero parse errors (JavacTask.parse; no type attribution or dependency resolution).
- JSON syntax: 10,505 files parsed.
- Quest IDs 0–75 unique and contiguous; original low word preserved.
- Lore Altar NBT checked; 196 to 201 block records, five restored coordinates.
- No Gradle build or runtime present in source checkpoint. No claim of NeoForge compile, mixin application, codec validity, rendering, balance or gameplay success.
- Diff: 58 modified, 14 added, 0 deleted.
## References for pane repair
Vanilla 1.21.1 post/side/side_alt model definitions: https://github.com/misode/mcmeta/tree/1.21.1-assets/assets/minecraft/models/block . UV geometry retained, added directional culling.
## Scope accounting
19 next-patch entries, 8 previous untested; 29 prior passes protected. No new in-game confirmations.


---

# Appendix D — Historical source: `TOTA_V33_Master_Fix_and_Feature_Docket.md`

**Preserved verbatim.** SHA-256: `c9f66918f8e5044c03d4d9bd981e96d5b4ebc05df57a3a44624d4f47a86676be`. Current V34 authority above supersedes conflicts.

# Temple of the Axolotl — V33 Master Fix & Feature Docket

Baseline: Country Gills Take Me Home | NeoForge 1.21.1 | December 4, 2026
Status: Planning, awaiting implementation greenlight. No source changes or new runtime tests performed in this consolidation.
Scope: A-01–A-21 (21 repair/features) + L-01–L-07 (7 Limbo packages) = 28 work packages. Roadmap: 121 quests, 45 beyond the implemented 76. Preserve confirmed passes and existing saved progression. Later user decisions supersede earlier proposals.

## Part I — Repair and feature packages

### A-01 — Alternate Celestial armor recipes
- Celestial chestplate, leggings and boots accept corresponding U8 Axolite armor in place of Netherite armor; Axolotl Allfather Helmet accepts U8 Axolite Helmet in place of Ring of the One.
- Retain originals; validate actual U8 data, not name; U1–7 invalid, no overdrive required. Preserve existing component inheritance and other ingredients; JEI/EMI visibility.

### A-02 — Cosmic Enchanter
- Celestial Anvil: Item 1 Celestial Enchanter, Item 2 Celestial Key, Diamond Block catalyst, 20,000 raw XP points -> Cosmic Enchanter.
- Appropriate model, texture, GUI, guide and JEI/EMI support. Replaces planned loot-exclusive Cosmic acquisition route. Ordinary/Celestial enchanted-book loot regression is separate and open (see Part IV).

### A-03 — Cosmic enchantment availability
- Cosmic Enchanter offers Supernova, Lucky Stars, Event Horizon, Celestial Convergence, Above All's Grace, Celestial Grace, each 20,000 raw XP points per level.
- Normal enchanting costs unchanged; preserve compatibility, caps and Celestial Anvil-exclusive overrides. Ordinary Celestial Enchanter/vanilla enchanting do not directly offer Cosmic enchants.

### A-04 — Vanilla anvil JEI/EMI recipe
- Molten Sand + Glass Mold + 1 XP LEVEL -> 1 Molten Glass in a Mold. VANILLA anvil, not Celestial. Expose existing mechanics without unnecessary changes.

### A-05 — 121-quest roadmap
- Expand 76 implemented to 121, adding 45. Preserve existing IDs, completion flags, first 57 confirmed quests, exact quips and layout ordering. See Appendix A for full authoritative roadmap.
- KelpDrive Chest and Molten Glass in a Mold trigger on acquisition rather than placement/anvil use. Full Axolite armor is challenge toast. Temple Lootbag claim includes auto claim after successful extraction, not World Loot Cache. Shard of Divinity acquisition. Keep existing quest triggers and add new ones without renumbering.
- Expandable flag storage proposed, not approved; existing 128 capacity leaves 7 spare flags. If changed, migrate old data losslessly.

### A-06 — OowoO Aquarium Cable
- 3×3 recipe `GGG/GCG/GGG`, G Glow Strip, C Cyan Stained Glass BLOCK, output 4. JEI/EMI.

### A-07 — OowoO Aquarium Block
- 3×3 recipe `G G/P P/GPG`, G Glow Strip, P Cyan Stained Glass PANE, spaces empty, output 1. JEI/EMI.

### A-08 — KelpDrive Chest quest correction
- F-19: craft/acquire chest, no workstation placement requirement. Preserve completion flags.

### A-09 — Promise water X-ray
- G-21: fix submerged laser/tentacle rendering viewed from outside water. Preserve underwater-camera rendering, ordinary occlusion, curves, anchors and first-person accessibility; investigate translucent/depth ordering.

### A-10 — Max-health relog correction
- Preserve exact saved current HP across reconnect/restart and restore after legitimate equipment/attributes initialize; clamp only to real max, no free healing, death bypass or reset to 20. Compatible with other legitimate health modifiers where feasible; prevent wasted Gluttonous food.

### A-11 — Alchemical immunity
- All bosses and companions immune to Alchemical instantaneous and duration-based effects. Ordinary weapon damage and unrelated effects unchanged.

### A-12 — Abyssal Gills U1–U8
- Jelly Membranes upgrade material, existing Celestial Anvil progression. Odd tiers extend breathing (Respiration equivalent); evens improve underwater mining (Aqua Affinity equivalent). Intrinsic properties, not applied enchantments, only while equipped.
- U0 0/0/+0; U1 1/0/+0; U2 1/1/+2; U3 2/1/+2; U4 2/2/+5; U5 3/2/+5; U6 3/3/+10; U7 4/3/+10; U8 4/4/+17 (breathing/mining level/additive mining bonus). Efficiency-style n²+1 for n>0. Previously proposed interpretation: remove ordinary underwater penalty at U2, add bonus to existing tool speed including Efficiency, underwater only. Preserve land mining. XP/material quantities follow existing economy only if applicable; exact costs not expressly set. Upgrade suffixes, JEI/EMI, guide.

### A-13 — Starry Water shader regression
- Celestial Waters enabled yet effect missing; auroras still work. Investigate vertex marker, translucent shader, camera/depth injection in actual source. Restore starry effect, respect accessibility toggle and ordinary water. Do not assume root cause.

### A-14 — Placeable Watergate Portal reward
- Treedome chest contains placeable Watergate Portal for bringing home and accessing Abyss from base. Preserve initial Merolotl Ruins progression. Guaranteed placement is intended/proposed; activation requirements and retrofit of existing generated structures remain undecided.

### A-15 — Accessibility toggle labels
- Permanently label Physical Item Drops, Celestial Waters, Celestial Skies, First-Person Player Model. Labels independent of opposite-page selection. Preserve values and behavior.

### A-16 — OpenGL/Vulkan compatibility
- Make custom water, skies, auroras, Promise beams, emissives, Limbo grayscale and fog, and other backend-sensitive visuals work with OpenGL and supported Vulkan environment. Optional integration, no mandatory Vulkan dependency. Verify actual NeoForge 1.21.1 renderer availability/APIs and test both; do not claim support from source inspection alone. Respect toggles, avoid crashes and preserve vanilla rendering.

### A-17 — Unified Reef.IO Dashboard and wireless GUI
- Wireless uses main Dashboard's entire scrollable storage UI and underlying authoritative network: search, sort, filter, quantities and identical storage controls. No vanilla double-chest interface or 54-stack truncation. Wireless omits crafting and all connected workstation module panels, without empty reserved space; enforce remotely restricted operations server-side. Preserve connectivity, access restrictions and local dynamic workstation panels.

### A-18 — Reef.IO aggregate quantities
- Aggregate exact item variants across network (components, enchantments, upgrades distinguish variants). Reuse Repository compact quantity formatter e.g. 1.7K, 63K, 1.3M. Exact hover counts; sort by actual quantity; synchronize deposit/withdraw in both interfaces. Preserve capacity/search/filter/workstations. Reuse Dashboard storage controls; do not invent a separate wireless interaction model.

### A-19 — Reef.IO clear crafting grid
- Clear returns all ingredients to network storage first, then World Loot Cache, then player inventory if cache full. Preserve components/counts and update UI. If all destinations full, proposed safeguard: leave unaccepted items in grid, no loss or duplication. Wireless has no crafting grid.

### A-20 — RNG Curse Trap last-item protection
- Item-subtraction curse never reduces occupied slot below 1: removed = min(requested, max(0, count-1)). Unstackables naturally protected. Other curse effects unchanged.

### A-21 — Loot-to-Layer voluntary extraction
- After completing layer's existing requirements, offer Claim Loot & Exit or Proceed to Next Layer; at Loot-to-Layer 2/3/4 and Loot-to-Sanctum before boss. Early exit immediately invokes shared existing successful post-boss extraction method to auto-claim entire Locked Temple Lootbag (including Limbo protected items), return player and clean up instance. Separate boss-only reward/credit/quest logic if coupled; no Fallen Wrath victory credit or boss-exclusive loot on early exit.
- Existing fatal-damage interception and forced ejection remain; failure clears entire Locked Temple Lootbag, including Limbo gear. First successful Layer 1 exit suffices for redemption. No second attempt at a cleared cache.

## Part II — Limbo and Spirit Walker

### L-01 — Dimension, death entry and return
- Ordinary fatal death in any applicable dimension sends player to Limbo instead of normal death/Hardcore lockout. Preserve Totem/other legitimate death prevention ordering (proposed safeguard); do not trigger if fatal damage already intercepted by Temple ejection. Existing Temple failure clears cache and ejects, not a Limbo entry. Do not count intercepted ejection as a Limbo death.
- Increment vanilla player death statistic exactly once per applicable death via simulated death handling; no separate accidental double count. Use normal statistic for zombie scaling. Hardcore actual death within Limbo is terminal; future ordinary death after successful resurrection again enters Limbo.
- Limbo: same seed and Overworld terrain generation, all grayscale/ghostly, no ordinary generated structures or copied player structures, only puzzle structures and manifested grave. No natural creatures; deliberate zombie exception. No day/night cycle. Adventure Mode throughout; no hunger loss and no natural regeneration. No normal gathering/building; allow authorized puzzle interactions. Preserve necessary Spirit Walker abilities but allow puzzle/zombie damage; exact other environmental immunity interactions need verification. Lava/fall damage may aid combat against zombie.
- Mandatory Alpha-Minecraft-style dense grayscale distance fog throughout Limbo, regardless of player render-distance settings. Approximate visual horizon: three chunks (48 blocks), with gradual fog falloff rather than a hard clipping edge. Override dimension-local fog only; do not change global client render distance, server view/simulation distance, or the pulse homing range. Restore normal fog immediately on departure. Validate OpenGL and supported Vulkan paths; keep nearby puzzle clues and controls legible. Exact fog start/falloff values are implementation tuning, not fixed requirements.
- At arrival use original death X/Z 1:1 across dimensions (no Nether scale), adjusted to safe surface Y, not inside strip mines. Store original dimension and exact death X/Y/Z separately from arrival and randomized grave. Resurrection returns to original death spot/dimension, previous game mode, as if a bad dream. Brief protection for immediately lethal return is proposed, not locked.

### L-02 — Sequential trials, pulse navigation and five-minute decay
- 5 minutes active play (6,000 ticks at 20 TPS if tick-based); starts on entry, continues through travel, puzzles and grave retrieval. Pause while disconnected; reconnect in Limbo with remaining time/progress. Persist across restarts. Persistent action bar countdown/info (proposed format includes active checkpoint and revealed coordinates).
- Generate each checkpoint 100–150 blocks from previous: arrival→I→II→III→grave, 400–600 total nominal leg distance. Grave is NOT original death spot. Select safe reachable positions, retain target before revealing coordinates. Each of three trials reveals one grave coordinate (proposed X,Y,Z order); next trial physically manifests only after prior completed. Grave manifests only after all three solved. No coordinate-memory bypass, no early interaction. Pulse homing points to current trial, then final grave after Trial III; never reveal future checkpoint early. No separate timer per trial, no resets of overall timer on errors.
- Ordinary drop coordinates remain original death X/Y/Z in Overworld, not randomized Limbo grave coordinates.

### L-03 — Three physical ARG puzzles
General: solvable within five-minute total recovery budget including travel; randomized solutions and guaranteed valid puzzles recommended/accepted in principle, exact difficulty parameters playtest. No external research or color dependency. Server-authoritative, individual trial state. No natural regeneration, so actual damage penalties accumulate.

**I — Silent Circuit:** physical redstone puzzle box with levers and lanterns. Light required number of lanterns by correct lever arrangement. Free experimentation, NO damage penalty for any wrong configuration. Four to six levers/unique solution are proposed, not fixed. Complete to reveal first coordinate and manifest Trial II.

**II — Forgotten Order:** on arrival issue corresponding placeable TOTA chiseled sandstone blocks using EXISTING custom pixel-face assets, not generic symbols. At least five distinct blocks to arrange on/interact with Starry Pedestals. Clue signs scattered around puzzle area; collectively determine one valid order. Incorrect answer deals 4 HP per incorrect filled slot; five incorrect slots can deal 20 HP. Correct sequence reveals next coordinate and manifests Trial III. Allow puzzle block retrieval/rearrangement, only designated placements in Adventure Mode, no duplicates or retained puzzle items. Proposed evaluation upon submitting full sequence; exact validation trigger not yet locked. Use actual registered assets (examples Axocthulu, Cluckles, Abyssal Axolotl, Axoluthu, Above All, Wrath, Allfather, random Axolotl); verify source names.

**III — Broken Transmission:** 5×5 physical floor buttons and copper bulbs. Numbers appear one at a time; first digit row, second column (15 = row 1 column 5, 32 = row 3 column 2; valid digits 1–5). Correct press lights corresponding bulb, advances number. Incorrect press inflicts 2 HP, extinguishes ALL 25 bulbs, resets progress and shuffles numerical sequence (different order from previous where possible). Timer continues. Correct full sequence reveals final grave coordinate, manifests grave, redirects pulse to grave. Fixed grid orientation marker recommended; sequence length/timing not set (five demonstrated, not locked). No mandatory audio/color cues.

### L-04 — Grave decay, zombie escape and difficulty
- Timer expiry: grave disappears or never manifests, trials terminate, countdown ends; distribute snapshot exactly once per L-05. Player stays in Limbo, one solitary zombie manifests. Immune to sunlight burning; no natural reinforcements. Player unarmed/unequipped; can use lava and fall damage against zombie. Defeat it without dying to return to original death spot, without expired belongings. Do not award ordinary zombie loot/XP as proposed anti-bypass safeguard.
- Base vanilla zombie health/damage plus 5 HP and 0.5 damage per recorded player death. First recorded death adds +5 HP and +0.5 damage; at D deaths health = vanilla base +5D, damage = vanilla base +0.5D. Normal speed and all other attributes unchanged. No cap/reset specified. Death stat persists across resurrection. Ensure actual targeting/damage works despite Spirit Walker protections.
- Non-Hardcore death to zombie: respawn in Limbo, vanilla death count increments once, old zombie vanishes, new stronger zombie manifests. Hardcore death in Limbo: real permanent death/vanilla lockout. No new ARG after zombie retry. Preserve encounter state on disconnect (proposed safeguard). Survival death during ARG before expiry remains edge case; proposed immediate grave decay and zombie path, not locked.

### L-05 — Slot-exact inventory, modules and grave decay distribution
- On initial death capture full slot-indexed snapshot: main inventory/hotbar, armor, offhand, all equipped modules, Companion Registry data, XP; preserve counts, durability, enchantments, upgrades, components. Selected hotbar slot/configuration recommended. Remove all captured possessions from active player, cancel associated effects/attribute bonuses, suspend companion access. No module loopholes (all current/future module types). Block Repository, Quick Access Wheel, Reef.IO and other alternative inventory access while dead as proposed anti-bypass safeguard; do not duplicate or erase persistent contents. Spirit Walker pulse remains innate.
- Successful grave claim: restore exact original slots, armor auto-equipped, module slots, offhand and full XP. No shuffled inventory. Restore legitimate game mode; return original death spot. No duplicate vanilla drops/XP.
- Grave expiry: all equipped modules (including Companion Registry), equipped armor and weapons go into player's owner-bound LOCKED TEMPLE LOOTBAG. Preserve item data; append without overwriting existing contents. Ordinary tools, spare unequipped armor, food, materials, miscellaneous inventory physically drop at original death X/Y/Z in Overworld. Protect weapons regardless of slot under current interpretation; hybrid weapon classification (Ring of the One etc.) proposed, exact registry/tag rules need confirmation. Ordinary tools not protected. Owner-bound Registry prevents theft/summoning by others.
- XP released at original Overworld death coordinates using vanilla death drop, not all XP: min(7× death level,100) raw points, subject to relevant vanilla behavior. Ordinary items released once even if destination chunk unloaded; queue persistent pending drops; avoid auto-collect by deceased player and bypass World Loot Cache for deliberate physical release. Temporary puzzle items never enter grave/lootbag or living world.

### L-06 — One-shot Temple redemption
- After zombie victory, player returns with no confiscated gear. May rebuild basic equipment. Survive Layer 1 and use A-21 early extraction to automatically reclaim entire Locked Temple Lootbag including protected weapons, equipped armor, modules and Registry. No full boss victory necessary. Later successful extraction also claims all; greed risks all.
- Existing Temple death interception/ejection clears ENTIRE Locked Temple Lootbag, including all Limbo-confiscated equipment; no exemption, no restore, no second attempt. Temple failure itself does not trigger ordinary Limbo death. Preserve normal boss extraction and rewards.

### L-07 — Persistence, multiplayer, anti-duplication, testing
- Server-authoritative player/session state, ownership, trial placement/visibility, answer validation, damage, active checkpoint, timer, snapshot, revealed coordinates, zombie ID/health, pending drops and transitions. Save/reload and logout must not reset timer/health/answers or duplicate rewards. Separate owner sessions/structures so other players cannot bypass, interfere or steal protected assets; cleanup temporary trial structures and items safely. Exact physical implementation architecture to be determined from source.
- Transactional or idempotent transitions: one snapshot -> successful restore OR expiry split, never both. Do not count simulated death twice or run normal death drops simultaneously. Preserve existing Temple fatal interception and lootbag clearing order. Validate extraction prerequisites server-side; no boss rewards on early exit. Restore game mode/equipment safely after resurrection. Ensure Hardcore actual terminal death in Limbo does not recurse into another Limbo session.
- Test standard, Hardcore, reconnect, server restart, multiple deaths, concurrent multiplayer, cross-dimensional coordinates, inaccessible terrain, missing chunks, inventory restoration, puzzle damage and ordering, expiry routing, zombie retries, Temple recovery and terminal cache loss. Test OpenGL/Vulkan separately where available.

## Part III — Country Gills protected checkpoint
27 entries: 15 PASS, 2 REVIEW, 10 UNTESTED. 17/27 tested = 63.0%; 15/17 pass = 88.2% among tested. Preserve older confirmed regressions too.

PASS: G-01 compiler warnings; G-03 Ring U1–U8; G-14 glass pane Z-fighting; G-20 harvesting/cobwebs; G-23 Boss Wrath rewards; G-24 Lore Altar NBT; G-25 Reef.IO connectivity; Q-01 documentation; Q-05 Gluttonous Pantry; Q-06 repository sorting; Q-07 universal upgrade suffixes; Q-08 World Loot Bundle overflow; F-01 KelpDrive smelting XP; F-14 Axolite Compass; F-18 Eldritch Promise.

REVIEW: G-21 above-water Promise X-ray (A-09); F-19 KelpDrive Chest quest acquisition (A-08).

UNTESTED: F-02 Celestial Enchanter; F-03 Spirit Walker; G-07 unified fetch eligibility; G-15 architectural assets; G-16 Allfather mounting; F-05 Driller; F-06 Gill Knowledge; F-07 Green Flippers; F-12 Cosmic ecosystem; F-13 deterministic generation.

## Part IV — Outstanding details and implementation boundaries
- No major Limbo design questionnaire items unanswered, but edge cases: Survival death during ARG before decay (proposed immediate decay/zombie path); safe resurrection at exact lethal coordinates (proposed brief protection); safe surface arrival/trial placement across ocean or world border; puzzle evaluation trigger, lever count, sequence length/timing, hint system, and temporary item handling; no arbitrary extra game mechanics. Preserve approved damage and five-minute budget. Exact non-zombie environmental damage immunities and health/food initialization were not expressly finalized.
- A-12 upgrade XP/material quantities, A-14 portal activation and retrofit, A-05 expandable flag migration, A-19 full-all-destinations overflow safeguard, A-16 renderer availability, hybrid weapon classification are implementation details/proposals, not silently approved. Verify source/API compatibility before implementation.
- Separate reported regression: Celestial and ordinary enchanted books not appearing in loot tables. Cosmic Enchanter changes Cosmic acquisition but does not repair ordinary loot. Still open and not silently counted as fixed or added to 28 approved packages; needs explicit inclusion/verification.
- No new source edits performed in planning; no compile/runtime test claims. At greenlight, use latest supplied source, implement each approved package individually, produce one changed/new source ZIP overlay, include implementation manifest and Pass/Review/Untested checklist; disclose any blockers and assumptions. Preserve all existing confirmed functionality. Do not claim untested features pass.

## Appendix A — Authoritative 121-quest roadmap
Exact title quips retained; two explicit acquisition-trigger corrections supersede repeated original wording. Quest entries below are ordered visually, not newly assigned internal IDs.

### Chapter 1 — Introduction (19)
1. Join the world with the mod in it: Welcome To The Temple!
2. Open the Field Guide for the first time: A First Glance
3. Open the starter bundle: OOO! A Goodie Bag?
4. Open the repository for the first time: Wait... I got pockets?
5. Open the Celestial Quick Access Wheel for the first time: Waaait a minute. this a wheel.
6. Open HUD Module gui for the first time: Ooo fancy stuff.
7. Right Click the Abyssal Charm: AAH! A NOODLE!
8. Tame and Name your first Abyssal Axolotl with an abyssal moai: Awww its a baby noodle!
9. Open the Book of Axoluthu for the first time: Wait. Why is all this empty?
10. Get your first training medal: Baby Noodle Academy Is in Session
11. First protection of an abyssal axolotl: You my hewo
12. Complete your first fetch: Who's a Gud noodle?
13. insert a crafting table into the hud and craft in the repository gui: Wait... does this mean i dont have to place it always?
14. have an abyssal axolotl cure your bends: Now you a noodle medic?
15. catch your first axolotl in a bucket: You're My Friend Now
16. Craft and equip a Companion Registry: All my friends in one place
17. seek out and obtain a Heart of the Sea: The Seas.. i feel its heartbeat
18. Craft a strange diary with a book and a heart of the seas: Should i be reading this??
19. Craft or obtain a KelpDrive Chest (acquisition, not placement): No more hopper spaghetti

### Chapter 1 — Branch 1: The Sushi Cuisine Adventure Begins (10)
1. punch vegetation until you Obtain Rice Grains: This looks sus
2. shuck your first Rice grain: Ooo. now to cook this
3. make an uncooked rice bowl and cook it: Yummi rice
4. craft a saltwater bucket and smelt it: Hmm.. this salt tastes funni.
5. get your first koji: wait. now this sus thing too?
6. Make a fillet knife: Careful. this is sharp and fragile
7. make a meat tenderizer: Bonk
8. make your first fillet: Ooo.. now we getting somewhere
9. make your first Sushi Rice: hehe. balls.
10. make your first tropical fish sushi: An Axolotl's simplest meal.

### Chapter 1 — Branch 2: The Axolite Adventure Begins (13)
1. Craft/gain a golden pickaxe: Finally... This thing has a purpose.
2. Gain your first raw axolite dust: Wait. this aint the right ore...
3. Process and get your first refined axolite dust: Huh? wasn't this pink before?
4. craft your first axolite ingot: This an ingot or a fish tank?
5. upgrade your iron armor into axolite: This is great. but could be greater
6. Get a full set of axolite armor: One With the Seas (challenge toast)
7. get an axolite pickaxe: ooo fancy iron pick
8. get an upgraded axolite pickaxe: wait. this better now?
9. get an enhanced axolite pickaxe: aight. no way this has more
10. make a axolite prong: Fork?
11. make a axolite handle: hmm. fancy stick
12. make a axolite pommel: ooo shiny
13. Combine all three trident parts to craft the Axolite Trident: The Treasure of the Seas

### Chapter 2 — The Shallows (10)
1. locate your first lore block and right click it: Oops... i think i broke it.
2. Find your first Shallows Portal structure: Hmm. this seems suspicious
3. Right click and enter the Shallows: Wait QwQ I wasn't ready yet!
4. Kill your first sentinel: HOW IS THIS ON EASY MODE
5. Get your first Ominous Trap Stone: Hmm. this guy dropped this...
6. Successfully find the Shallows Exit and exit safely: "HOW IS THIS EASY ANYONE?? HELLO?"
7. Crack your first trap stone in a stonecutter and open it: Ooo. Treasure... maybe i should try again
8. combine 8 of 1 trap stone to upgrade it: wait. does this make it better?
9. Open a cracked tier 2 or higher: Les go gambling!
10. Die in a dungeon for the first time: Nah Nah. Run it back.

### Chapter 2 — Branch 1: The Upgrading Path (7)
1. obtain cosmic essence: This.. seems wrong.. but its shiny
2. Craft/obtain a celestial anvil: Reality Bends for the Stars
3. Craft/obtain a celestial enchanter: Powered through the stars
4. upgrade any valid gear to U1: Wait. I thought there wasn't any more than this
5. Upgrade any valid gear to U8: Oh my flippers hurt with how much it took
6. wear a full set of U8 armor: At what cost.. does style be too much..
7. equip a celestial anvil as a module: Kelp? Bleh.. just XP balls.

### Chapter 2 — Branch 2: The Temple Begins (12)
1. Craft an Axolite Compass: Now to find where to go..
2. Stumble across/seek out a temple: Why so tall o-o?
3. climb to the summit and click the emerald: Ooo Sparkly green boi..
4. Enter the Temple of the Axolotl: Wait... this is so much bigger o-o
5. make it to layer 2 for the first time (trigger is opening the first loot-to-layer's celestial caches): Yaay treasureee!
6. make it to layer 3 for the first time (trigger is opening the second loot-to-layer's celestial caches): Oh boi... that last level was so tough..
7. make it to layer 4 for the first time (trigger is opening the third loot-to-layer's celestial caches): groaaan... this is painful.. is this the end yet?
8. make it to the boss layer (trigger is opening the celestial caches on the loot-to-sanctum module.): why the music change?
9. Defeat Fallen Wrath and get extracted safely: HE MUNCHED ME.. HOW DARE HE!
10. Die in an temple and get ejected once: Nooo.. now i need to find another one :(
11. Claim your first Lootbag: after All that... finally. i got it..
12. Get a shard of divinity: Wait... this was in my pocket?

### Chapter 3 — The Watergate (7)
1. Obtain the disc The Cosmic and the Seas: The Cosmic and the Seas... now to play it somewhere special
2. Obtain and equip a pressure gauge: Oh. this would have been handier for swimming
3. Obtain and equip a pair of gills: An axolotl's statement is so true to fashion
4. Stumble upon/seek out an Merolotl Ruins: Atlantis? Wha happened?
5. find a way to light the portal in the center (trigger is inserting the Cosmic and the Seas disc): The Sea... She calls to me...
6. enter the Ethereal Abyss: A sea of stars, or starry seas?
7. use the extraction anchor once: Country Gillsss... Take me hooome...

### Chapter 3 — Branch 1: Glass and Metals (19)
1. Make/Obtain a Handheld Hydraulic Press: Grip Strength Check :3
2. Make Reinforced Iron Plating: Four into Two...
3. Make Malleable Sheetmetal: Plate and a plate and a plate and a plate again
4. Make a Scalding Plate: Watch your flippers. it is hot
5. Press an Axolite ingot and make an axolite plating: Hmmm this aint the same as regular plating...
6. Make an Annealing Kiln: Cool down your flippers
7. Blast sand to make it molten: Whoops.. Shoulda used a furnace...
8. Craft your first glass mold: Maybe this'll help with the hot stuff
9. Acquire Molten Glass in a Mold (acquisition, not anvil operation): Yay its holdin the hot goo.
10. Cool down the Molten Glass into Pressure treated Acrylic: I thought we were making glass...
11. Make some metal rods: Metal Sticks
12. Make some springs: Sproinngggg
13. make a boom truss: Im a little crane arm, short and stout
14. make a machining block: The heart of the machines
15. make some washers: Get some space, ya flipper...
16. make some metal gears: Nom nom nom. teeth on a wheel
17. make a bolt: Not the fast kind...
18. Make a crane hook: Hook, Line, and Crafter....
19. Make a shipyard crane: One Flippering Big Crafting Table....

### Chapter 3 — Branch 2: Advanced Sushi Cuisine (14)
1. Make golden paper: Bougie foil
2. Make Golden Tropical Fish Sushi: It has gold on it. it has to be better.
3. Make/obtain Axolotl's Dream Sushi: Its so dreamy...
4. Make/obtain Axolotl's Oasis Sushi: An axolotl's wagyu
5. Make a bento box (triggerable by either making Dream bento or oasis bento): Im gonna pack this to-go
6. Make a White Axolotl Trophy: The Power of a Dream
7. Make a Black Axolotl Trophy: The Power of Serenity
8. Make a Yang Singularity: Death is not the end... but only the beginning
9. Make a Yin Singularity: The power of the Cosmos... in my flippers.
10. Craft the Ring of the One: Half awake.. Half Asleep... Something Slumbers Deep Within
11. Craft the Cosmic Enchanter: From Celestials.. to Untapped Cosmos...
12. Acquire Supernova on the Ring of the One: Star Blasting the Unbreakable
13. Right click bedrock with a Supernova: Wait. this might be possible
14. Acquire your first bedrock: The Power of the Unbreakable... Its only the beginning

### Chapter 4 — The Abyss (10)
1. Craft a cockpit glass: I wanna see...
2. Craft your first air jet thruster: Bubble Power
3. Craft a tail rudder: gotta keep my tail fins pretty
4. Craft a shorkolotl cockpit: a seat just for me~
5. Craft your first flipper stabilizer: flippers up!
6. Craft a shorkolotl hull: a hug in a metal glowy thingie
7. Craft a shorkolotl tail: now i can swim!
8. Craft some glow strips: Get some neon underglows in here
9. Assemble the Shorkolotl-100: Varoom.. or.. Glub Glub Blub...
10. Descend into the Lower Abyss: Beware of what goes bump in the dark...

## Appendix B — Initial implementation acceptance checklist
All entries awaiting implementation/test; no assumed passes. Mark Pass / Review / Untested after actual validation.

| ID | Package | Status |
|---|---|---|
| A-01 | Alternate Celestial armor recipes | Untested — not implemented |
| A-02 | Cosmic Enchanter | Untested — not implemented |
| A-03 | Cosmic enchantment availability | Untested — not implemented |
| A-04 | Vanilla anvil JEI/EMI recipe | Untested — not implemented |
| A-05 | 121-quest roadmap | Untested — not implemented |
| A-06 | OowoO Aquarium Cable | Untested — not implemented |
| A-07 | OowoO Aquarium Block | Untested — not implemented |
| A-08 | KelpDrive Chest quest correction | Untested — not implemented |
| A-09 | Promise water X-ray | Untested — not implemented |
| A-10 | Max-health relog correction | Untested — not implemented |
| A-11 | Alchemical immunity | Untested — not implemented |
| A-12 | Abyssal Gills U1–U8 | Untested — not implemented |
| A-13 | Starry Water shader regression | Untested — not implemented |
| A-14 | Placeable Watergate Portal reward | Untested — not implemented |
| A-15 | Accessibility toggle labels | Untested — not implemented |
| A-16 | OpenGL/Vulkan compatibility | Untested — not implemented |
| A-17 | Unified Reef.IO Dashboard and wireless GUI | Untested — not implemented |
| A-18 | Reef.IO aggregate quantities | Untested — not implemented |
| A-19 | Reef.IO clear crafting grid | Untested — not implemented |
| A-20 | RNG Curse Trap last-item protection | Untested — not implemented |
| A-21 | Loot-to-Layer voluntary extraction | Untested — not implemented |
| L-01 | Dimension, death entry and return | Untested — not implemented |
| L-02 | Sequential trials, pulse navigation and five-minute decay | Untested — not implemented |
| L-03 | Three physical ARG puzzles | Untested — not implemented |
| L-04 | Grave decay, zombie escape and difficulty | Untested — not implemented |
| L-05 | Slot-exact inventory, modules and grave decay distribution | Untested — not implemented |
| L-06 | One-shot Temple redemption | Untested — not implemented |
| L-07 | Persistence, multiplayer, anti-duplication, testing | Untested — not implemented |


---

# Appendix E — Historical source: `TOTA_V33_Limbo_Implementation_Manifest.md`

**Preserved verbatim.** SHA-256: `5b5bf2cdbb2400a4d6391c543c9ca58bc5ec747b6e4ef092807f5ea6f45a19d3`. Current V34 authority above supersedes conflicts.

# TOTA V33 — Limbo initial implementation manifest

**Baseline:** Checkpoint - Limbo....zip (fresh src only).
**Overlay:** TOTA_V33_Limbo_28_Package_Overlay.zip

All 28 packages have source changes. This is an initial implementation, not a completed or verified 28/28 release. A-16 is incomplete and other caveats are listed below. No in-game test or dependency-aware compilation has been performed.

- Modified: 45; new: 28; deleted: 0.
- Java 21 parser: 774 files, zero syntax errors (syntax only).
- JSON parsing: 10520 files, 0 errors.
- Quest catalog: IDs 0–120 present exactly once.
- ZIP CRC verification and byte-for-byte changed file comparison: passed.
- Baseline SHA-256: `74df30682804d4fe4a66518f96771aebda14e91c700c284d4aebee0612f94fd9`
- Overlay SHA-256: `f7c28d25ec798593de369728f645cc8a0b59bf7ef31546734c8ff123ad677607`

## Entry-by-entry report

### A-01 — Alternate Celestial armor recipes
**Status:** Partial / Review
Four alternate U8 recipes; ShapedRecipe matching checks actual tier 8; original variants preserved.

**Test:** Craft with U8, reject U7 and unupgraded; test each original recipe; inspect JEI/EMI.
**Limitation / decision:** Recipe viewer shows generic Axolite input; component-specific U8 preview not implemented.

### A-02 — Cosmic Enchanter
**Status:** Partial / Review
Registered workstation block/item, gold recolored textures, menu theme, Celestial Anvil transmutation, 20,000 raw XP, Key and diamond catalyst; guide and recipe information.

**Test:** Upgrade at anvil, verify exact cost/catalyst, place/use/break, inspect recipe viewers.
**Limitation / decision:** Reuses Celestial Enchanter model/menu structure rather than entirely new geometry.

### A-03 — Cosmic enchantment acquisition
**Status:** Partial / Review
New menu exposes six cosmic enchantments at 20,000 raw XP per level; ordinary Celestial menu cannot increase cosmic levels.

**Test:** Try all six; check compatibility, max levels, cost, insufficient XP and ordinary enchanter restrictions.
**Limitation / decision:** Separate ordinary enchanted-book loot regression remains open.

### A-04 — Vanilla anvil JEI
**Status:** Partial / Review
JEI anvil recipe and recipe information for molten sand + mold, one XP level.

**Test:** Check vanilla anvil recipe and JEI/EMI display; verify actual output and XP.
**Limitation / decision:** Direct native EMI recipe not added; EMI info/JEI bridge only.

### A-05 — 121 quest roadmap
**Status:** Partial / Review
Appended 45 quest IDs, 76–120; chapters 3/4, UI navigation, icons, possession/crafting triggers and Temple lootbag claim. Existing flag storage preserved.

**Test:** Check all 121 nodes and exact titles; keep old completion flags; test each new trigger, especially Supernova/bedrock and Lower Abyss.
**Limitation / decision:** Some processing/assembly quests use item acquisition rather than strict operation detection; expandable quest flags beyond 128 not implemented.

### A-06 — Aquarium Cable
**Status:** Implemented in source / Untested
Shaped GGG/GCG/GGG, cyan stained glass block, output four.

**Test:** Craft and check viewers; pane must not substitute.

### A-07 — Aquarium Block
**Status:** Implemented in source / Untested
Shaped G G/P P/GPG, cyan stained glass panes, output one.

**Test:** Craft and check viewers; empty north/center.

### A-08 — KelpDrive quest
**Status:** Implemented in source / Untested
Acquisition triggers quest without placement.

**Test:** Acquire by craft or pickup; no workstation placement needed.

### A-09 — Promise water X-ray
**Status:** Partial / Review
Outside-water Promise core uses translucent path; preserves underwater path.

**Test:** Compare above-water view of submerged beams, underwater camera, terrain occlusion, locomotion and combat.
**Limitation / decision:** Candidate fix; visual confirmation required. Companion beam path unchanged.

### A-10 — Relog health
**Status:** Partial / Review
Persistent current HP recorded; first post-login tick restores saved HP within legitimate max.

**Test:** Relog at high/partial HP; restart server; remove gear; test actual death and no free healing.
**Limitation / decision:** Late initialization of other mods’ modifiers not verified.

### A-11 — Alchemical immunity
**Status:** Partial / Review
Guard against tamed animals, named TOTA bosses/companions and vanilla Wither/Dragon; ordinary damage retained.

**Test:** Test every TOTA boss and companion and vanilla bosses; normal mobs still receive effects; unrelated potions work.
**Limitation / decision:** Class coverage requires in-game confirmation.

### A-12 — Gills U1–U8
**Status:** Partial / Review
Jelly Membrane upgrade; odd oxygen bonus; even underwater mining penalty removal and additive 2/5/10/17 underwater mining efficiency; guide/JEI.

**Test:** Upgrade all eight tiers; test breathing, mining wet/dry, equip/unequip and Efficiency stacking.
**Limitation / decision:** Existing upgrade economy with one membrane per tier; exact material/XP costs not separately specified.

### A-13 — Starry water
**Status:** Partial / Review
Water vertex marker applied at alpha argument with scoped tessellation context; flat varying shader.

**Test:** Toggle water effect, above/below surface, depth, ordinary water when disabled; test other translucent blocks.
**Limitation / decision:** Candidate shader repair, not visually verified.

### A-14 — Placeable Watergate
**Status:** Partial / Review
New Treedome chest loot guarantees Watergate portal.

**Test:** Generate fresh Treedome, retrieve and place portal; activate with music disc, enter and exit.
**Limitation / decision:** Existing disc activation retained; no retrofit of already generated Treedomes.

### A-15 — Accessibility labels
**Status:** Partial / Review
Four labels added to toggle controls.

**Test:** Check all four labels, narrow GUI scaling, toggle persistence and corresponding effects.
**Limitation / decision:** Check label fit in actual guide.

### A-16 — Renderer compatibility
**Status:** Partial / Review
Optional renderer detection and fallback: avoid incompatible vanilla shader hooks/postprocessing on detected alternate backend.

**Test:** OpenGL visual regression suite; Vulkan launch/fog/fallback and custom rendering checks.
**Limitation / decision:** INCOMPLETE: native Vulkan shader port not implemented; no verified parity. Grayscale/water shader effect unavailable through fallback.

### A-17 — Reef.IO unified interfaces
**Status:** Partial / Review
Wireless reuses Dashboard menu/screen; owner-authorized remote network; no crafting/workstation operations; shared storage presentation.

**Test:** Compare both UIs, remote access, unauthorized users, across dimensions, workstation removal and search/scroll.
**Limitation / decision:** Network synchronization and access restrictions require multiplayer test.

### A-18 — Reef.IO aggregation
**Status:** Partial / Review
Group exact item variants by item/components; shared compact quantity formatter, exact tooltip, sorted counts.

**Test:** Multiple stacks/drives, distinct enchantments/upgrade/durability; K/M formatting; deposit/withdraw, remote sync.
**Limitation / decision:** Existing storage interaction semantics preserved rather than new withdrawal rules.

### A-19 — Craft grid clearing
**Status:** Partial / Review
Reef network → World Loot Cache → inventory; retain leftovers in grid if all full.

**Test:** Test each overflow boundary and exact item component retention; no duplicate or lost items.
**Limitation / decision:** Final all-full fallback is the proposed non-loss safeguard.

### A-20 — Curse last item
**Status:** Implemented in source / Untested
Clamp subtraction to stack count minus one.

**Test:** Test stacks 1,2,8,64 and unstackable gear; other curses unchanged.

### A-21 — Voluntary extraction
**Status:** Partial / Review
Clickable chat exit option at milestone caches, validated command shares successful post-boss extraction with reward delivery/cleanup; no boss credit.

**Test:** Extract after each layer and sanctum; verify lootbag claim, no false Wrath credit, old boss path, ejection clears cache.
**Limitation / decision:** Chat action rather than new dedicated module GUI. Gate timing needs confirmation against layer requirements.

### L-01 — Limbo dimension/transition
**Status:** Partial / Review
Overworld noise/seed, structure suppression, fixed time, Adventure, safe surface X/Z arrival, original position/dimension return, intercept ordinary death/stat increment; 48-block fog, grayscale post shader, cave sounds and occasional Disc 13.

**Test:** Test normal/Hardcore deaths, totem, cross-dimension 1:1, no natural mobs/structures, fog at 3/32 chunks, sound stop, restoration and dungeon ejection.
**Limitation / decision:** OpenGL grayscale only; fog/runtime audio not verified; custom separate wind/metal effects not added. Uses five-second resurrection grace as provisional safeguard.

### L-02 — Trials and timer
**Status:** Partial / Review
6,000 active ticks; offline pause; action bar and existing pulse through final grave; 100–150 block spacing; stage-gated manifestation, persistent progress.

**Test:** Measure checkpoint distances; logout/restart; try skipping; verify timer and pulse target; five-minute expiry.
**Limitation / decision:** Terrain accessibility and five-minute playability not yet balanced. Completed trial structures can remain.

### L-03 — Physical ARG puzzles
**Status:** Partial / Review
Four lever circuit, 5 custom chiseled blocks on Starry Pedestals with signs and submit, 5×5 copper bulb/button row-column sequence; no circuit penalty, 4 HP per wrong slot, 2 HP decoder reset + reshuffle.

**Test:** Solve all three; wrong circuit free, order errors 4HP each, decoder 15 row1 col5, wrong reset/reorder, no natural regen; verify puzzle assets and cleanup.
**Limitation / decision:** Four switches/five signals are initial tuning; simple physical platforms, no decorative visible wiring; face-name mapping and actual mechanics untested.

### L-04 — Zombie trial
**Status:** Partial / Review
One persistent zombie, health 20+5D and base damage+.5D, environmental kills valid, survival retry removes old zombie and increments stat, Hardcore terminal death.

**Test:** Allow grave decay; check stats, no equipment, lava/fall kill, defeat/retry, actual Hardcore death in disposable world; no reinforcements/loot.
**Limitation / decision:** Survival ARG death expires grave and enters zombie path (proposed). Fixed midnight prevents usual sunlight burning; no independent custom sun-immunity implementation.

### L-05 — Snapshot and distribution
**Status:** Partial / Review
Capture inventory slots including armor/offhand, 18 HUD module slots, selected slot, raw XP; exact restoration; ordinary items and vanilla XP queued to original Overworld coordinates; protected weapons/equipped armor/modules to owner locked cache.

**Test:** Snapshot mixed upgraded gear and Registry; solve grave, compare every slot and XP; decay and check item split, unloaded chunk, other player access.
**Limitation / decision:** Hybrid weapon classification requires review; direct custom packet/storage bypass coverage not exhaustive.

### L-06 — One-shot redemption
**Status:** Partial / Review
Protected rewards separated from expedition staging so Temple entry remains possible; extraction combines rewards; forced ejection clears cache.

**Test:** Decay, defeat zombie, enter Temple, extract at first layer; repeat and die/eject, verify all confiscated items lost; Registry owner protection.
**Limitation / decision:** Full multiplayer/restart verification required.

### L-07 — Persistence and safeguards
**Status:** Partial / Review
Player NBT session state, pending drop SavedData, owner-only reward cache, zombie UUID and position, module/GUI guards, restore mode.

**Test:** Restart each stage; simultaneous players; disconnect mid-zombie; attempt packet/UI/storage bypass; verify no duplicate drops or restore.
**Limitation / decision:** Not crash-atomic across all saves; strong multiplayer structure isolation/cleanup and exhaustive packet protections incomplete.

## Source inventory

### Modified
- `src/main/java/com/devaxo/templeoftheaxolotl/TempleOfTheAxolotl.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/TempleOfTheAxolotlClient.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/client/CelestialRepositoryScreen.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/client/GraveBeamRenderer.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/client/PromiseWearableRender.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/client/QuestScreen.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/client/guide/GuideControlsComponent.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/compass/TempleHudModules.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/compat/ProcessingJeiPlugin.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/compat/ProgressionInfo.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/eclipse/EclipseMenu.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/event/ProgressionEnchantments.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/event/TrapLootOwnershipEvents.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/grave/GraveEvents.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/grave/SpiritWalkerProtection.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/item/ModItems.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/item/RingOfTheOneItem.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/item/TempleLootbagItem.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/loot/DungeonRewardDevCommands.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/loot/DungeonRewardInventory.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/loot/WorldLoot.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/maze/TempleTravel.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/mixin/LiquidBlockRendererCelestialWaterMixin.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/mixin/WaterShaderCameraMixin.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/pre07/CelestialCacheEntity.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/quest/QuestCatalog.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/quest/QuestProgress.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/reef/ReefDashboardMenu.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/reef/ReefDashboardMenuTypes.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/reef/ReefDashboardScreen.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/reef/ReefWirelessAccess.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/reef/ReefWirelessCommands.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/traps/TrapRuntime.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/workstation/CelestialEnchanterBlock.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/workstation/CelestialEnchanterMenu.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/workstation/CelestialEnchanterScreen.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/workstation/Workstations.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/worldgen/AbyssLandmarkPiece.java`
- `src/main/resources/assets/minecraft/shaders/core/rendertype_translucent.fsh`
- `src/main/resources/assets/minecraft/shaders/core/rendertype_translucent.vsh`
- `src/main/resources/assets/temple_of_the_axolotl/lang/en_us.json`
- `src/main/resources/assets/temple_of_the_axolotl/patchouli_books/axolotls_field_guide/en_us/entries/module_abyssal_gills.json`
- `src/main/resources/assets/temple_of_the_axolotl/patchouli_books/axolotls_field_guide/en_us/entries/utilities_cosmic_enchantment_rewards.json`
- `src/main/resources/assets/temple_of_the_axolotl/patchouli_books/axolotls_field_guide/en_us/entries/utilities_enchanter.json`
- `src/main/resources/temple_of_the_axolotl.mixins.json`

### New
- `src/main/java/com/devaxo/templeoftheaxolotl/client/LimboAtmosphere.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/client/RenderBackendCompat.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/event/GillUpgradeEvents.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/event/RelogHealthEvents.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/grave/LimboDrops.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/grave/LimboRecovery.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/mixin/LimboPostEffectInvoker.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/mixin/LimboStructuresMixin.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/mixin/U8ArmorRecipeMixin.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/repository/CompactQuantity.java`
- `src/main/resources/assets/minecraft/shaders/program/tota_limbo_gray.fsh`
- `src/main/resources/assets/minecraft/shaders/program/tota_limbo_gray.json`
- `src/main/resources/assets/temple_of_the_axolotl/blockstates/cosmic_enchanter.json`
- `src/main/resources/assets/temple_of_the_axolotl/models/block/cosmic_enchanter.json`
- `src/main/resources/assets/temple_of_the_axolotl/models/item/cosmic_enchanter.json`
- `src/main/resources/assets/temple_of_the_axolotl/patchouli_books/axolotls_field_guide/en_us/entries/utilities_cosmic_enchanter.json`
- `src/main/resources/assets/temple_of_the_axolotl/shaders/post/limbo_gray.json`
- `src/main/resources/assets/temple_of_the_axolotl/textures/block/cosmic_enchanter_side.png`
- `src/main/resources/assets/temple_of_the_axolotl/textures/block/cosmic_enchanter_top.png`
- `src/main/resources/data/temple_of_the_axolotl/dimension/limbo.json`
- `src/main/resources/data/temple_of_the_axolotl/dimension_type/limbo.json`
- `src/main/resources/data/temple_of_the_axolotl/loot_table/chests/treedome_watergate.json`
- `src/main/resources/data/temple_of_the_axolotl/recipe/aquarium_block.json`
- `src/main/resources/data/temple_of_the_axolotl/recipe/aquarium_cable.json`
- `src/main/resources/data/temple_of_the_axolotl/recipe/axolotl_absolute_from_u8.json`
- `src/main/resources/data/temple_of_the_axolotl/recipe/axolotl_boots_from_u8.json`
- `src/main/resources/data/temple_of_the_axolotl/recipe/axolotl_chestplate_from_u8.json`
- `src/main/resources/data/temple_of_the_axolotl/recipe/axolotl_leggings_from_u8.json`

## Verification boundary
The checkpoint contains src only; no Gradle wrapper/build configuration/dependency classpath. Java parsing does not verify method signatures, mixin targets, registration, shaders, datapack codecs or runtime behavior. Compile locally first and use a disposable world for Limbo/Hardcore. No previous overlays need to be reapplied to this baseline.


---

# Appendix F — Historical source: `TOTA_V33_Limbo_Refinement_Implementation_Manifest.md`

**Preserved verbatim.** SHA-256: `06c4e2d0eb26d832ab2ba5943955c2b0bb2ad1ebe31c4e36fbff9211e0a17a2e`. Current V34 authority above supersedes conflicts.

# TOTA V33 — Limbo Refinement: consolidated docket and implementation manifest

Baseline: `Checkpoint - Limbo....zip` + previously applied `TOTA_V33_Limbo_28_Package_Overlay.zip`. Apply this changed-files-only overlay on top of the already compiled/playtested initial Limbo source.

18 work packages; 37 modified files, 22 new files, no deletions. Java 21 parsing: 785 files, zero syntax errors. JSON parsing: 10,530 files. Quest IDs and display order: exactly 123 unique IDs 0–122. ZIP integrity passed. No dependency-aware Gradle compile or game launch performed here.

All entries have source changes; R-05 and R-13 contain explicitly incomplete portions, and N-01 uses provisional balancing/integration. None is an in-game pass yet.

## R-01 — Compiler warnings

Removed obsolete JEI anvil registration; isUnderWater replaces isEyeInFluid; Limbo worldgen structure check resolves the dimension type through its registry instead of WorldGenRegion.getLevel().

**Acceptance test:** Compile with your NeoForge/JEI dependencies; confirm all three original warnings are gone. Verify Gills mining/breathing and structure-free new Limbo chunks.

## R-02 — U8 Celestial recipes and enchantment inheritance

Registered a custom U8-only ingredient with an actual U8 display stack; crafted Celestial gear merges existing enchantments at their highest levels. Existing alternate recipes retained.

**Acceptance test:** Inspect JEI/EMI U8 tooltip; reject U7; craft enchanted U8 armor into each corresponding output and verify enchantments retained.

## R-03 — Maximum health relog

Capture raw health from entity NBT before the loaded equipment clamp becomes permanent; refresh progression modifiers and restore after attribute initialization, with a bounded 40-tick wait; subtract real damage while pending. Suppress Gluttonous healing consumption while restoration is pending.

**Acceptance test:** Relog at full and partial HP above 20; confirm exact health and no food consumed unnecessarily. Test restart and actual damage. Candidate repair; no runtime confirmation.

## R-04 — Accessibility labels

Render permanent shortened labels separately from state buttons.

**Acceptance test:** Toggle all four settings in both states; confirm all labels fit and remain visible.

## R-05 — Starry water and renderer compatibility

Moved water-alpha marker injection to the actual vertex call argument. The checked method descriptor was already the NeoForge alpha-aware one, so a signature mismatch is not established. This is a candidate hook correction, not a proven root cause. Native Vulkan shader implementation is still incomplete.

**Acceptance test:** Test OpenGL starry water enabled/disabled, ordinary translucent blocks, auroras, crane, and separate Vulkan runtime. Do not pass full compatibility based only on the fallback.

## R-06 — Eldritch Promise local excavation

Each successful shaped-mining arm may consume up to 17 additional eligible queued blocks in a 3×3×2 volume. Direction uses player horizontal facing; only valid unexpired queued targets within reach are consumed. Existing uncapped connected vein and ore paths remain separate.

**Acceptance test:** Test 3×3×2 volume in sufficiently large shaped selection; verify drops, overlapping arms, lower tiers, vein mining, and ore vacuum. The burst is confined to the selected shaped volume; no guarantee of 18 blocks outside it.

## R-07 — Molten Glass shapeless crafting

Retired the anvil interaction and JEI registration; normal shapeless Molten Sand + Glass Mold → 1 Molten Glass in a Mold. Updated Field Guide recipe.

**Acceptance test:** Craft without XP or anvil, JEI shows crafting, no old anvil recipe; acquisition quest still works.

## R-08 — Shipyard Crane renderer

Changed crane geometry render type to entity cutout/no cull, retaining existing model. Candidate repair, not a confirmed cause.

**Acceptance test:** Inspect crane angles and animation; no stippled fragments, missing faces, or shader regressions.

## R-09 — Shorkolotl preview

Suppress redundant floating item while full vehicle cargo preview renders; preserve separate normal output collection path.

**Acceptance test:** Assemble vehicle; only model displayed; collect real vehicle exactly once; ordinary cargo still bobs.

## R-10 — Duplicate Fallen Wrath

Added server join guard keyed to Sanctum origin; retain existing stale boss cleanup. RNG trap selection was not found to directly list Fallen Wrath. Guard targets same-origin duplicates; other stale boss origins and the actual root cause still need in-game investigation.

**Acceptance test:** Run consecutive Sanctums, including failure/reset; one intended boss, no trap boss, legitimate Second Fall preserved.

## R-11 — Treedome Watergate chest

Place guaranteed portal reward chest directly above the lore block in newly generated Treedomes. No old-chunk retrofit.

**Acceptance test:** Generate new Treedome; verify physical chest directly above lore, guaranteed Watergate, no lore loss.

## R-12 — Lit wall-axolotl eye extraction

Register original lit lamps during transition/Sanctum placement; clear position registry on new build or reset. Right-click calls shared successful extraction, with no boss credit; remove clickable chat path. Actual NBT templates contain 6 lit lamp blocks in the ordinary transition and 12 in Sanctum, not 4/8; all authored lit positions are retained. Existing generated rooms require regeneration to register positions.

**Acceptance test:** Test all authored lamp positions, first layer and Sanctum; ordinary lamps elsewhere do nothing; automatic claim; no false boss victory; forced ejection clears cache.

## R-13 — Limbo loading screen

Render dedicated “You died. Welcome to Limbo.” overlay on the actual ReceivingLevelScreen once client detects Limbo. No fixed added delay. Server-side countdown does not yet have a client-ready handshake, so dimension-loading time may still count.

**Acceptance test:** Death into new/unloaded Limbo and reconnect; verify loading text, no permanent screen, timer behavior. Loading-time pause remains incomplete.

## R-14 — Crackable gravestone

Owner-bound sealed gravestone preview in Locked Temple Lootbag; confiscated rewards do not block entry; extraction grants sealed gravestone, stonecutter copies owner/contents to cracked form. Open restores empty original equipment/module slots when possible, uses inventory otherwise, retains overflow. Both forms reuse grave model.

**Acceptance test:** Decay → inspect cache → enter Temple → exit → stonecut → right-click; verify gear, components, modules, original empty slots, no overwrites, ownership, overflow and failure clearing. Legacy stored entries may only restore into inventory because original slot metadata was absent.

## R-15 — Limbo aquatic traversal

Refresh Conduit Power I and Dolphin’s Grace I while submerged. Short duration expires within 15 ticks on resurfacing or leaving; avoid replacing stronger/longer effects.

**Acceptance test:** Swim across sea; breathing and speed; no lasting effect after leaving; timer continues.

## R-16 — Limbo horde and Cluckles cavalry

Lifetime deaths decomposed into leaders D/25, jockeys (D%25)/5, ordinary D%5. Adult wooden sword; baby rider iron sword + diamond helmet on Cluckles; leader diamond sword, diamond helmet, gold chestplate, 60–100 HP with triangular distribution centered 80 HP, starts full. No extra stat scaling, reinforcements or loot. Persistent owner-tagged rider UUIDs, action bar count, environmental kills, survival replacement and Hardcore terminal death. Blue Ice freezes exposed surface sources, never naturally melts; no automatic ice rollback. Mounts are untamed encounter Cluckles; navigation explicitly targets owner.

**Acceptance test:** Test 1, 6, 25, 31 deaths; verify composition, 60–100 HP full, items, mount movement, frost above swimmers, drowning immunity, environmental kills, retry, offline/reconnect, no drops and no orphan mobs. Stress-test entity count and chunk unloads; exhaustive multiplayer/crash safety not established.

## R-17 — 123-quest roadmap

Append IDs 121 Rivet and 122 U8 Gills. Rivet displayed between Bolt and Crane Hook. Gills quest immediately after Lower Abyss, exact title “Five more minutes daaad! Im Explorriiing”. Sole trigger is acquiring U8 Abyssal Gills, including equipped or stored items. No membrane count requirement. Existing IDs unchanged.

**Acceptance test:** Acquire rivet, acquire U7 (no completion), acquire U8 (completion), test with fewer than ten membranes and existing progression flags.

## N-01 — OowoO Furnace

New block, block entity, menu, textures, loot, shaped recipe, Field Guide and Reef.IO native remote workstation. Nine inputs × up to four per simultaneous batch, 27 outputs. Cycle duration ceil(longest normal recipe ticks/3). Provisional shared fuel credits cost min(1600, ceil(sum(cooking ticks × count)/2)), using conventional burn times; 36 normal iron items cost exactly one coal, partial loads are more efficient. Powered OowoO conduit supplies power without consuming a physical noodle. Mixed recipes supported, whole batch waits for output capacity, XP accrued and awarded upon taking output. Recipe provisional: 4 reinforced iron platings, 3 furnaces, 1 machining block, 1 Aquarium Cable. No direct automatic network input/output transfer or hopper capability was added; remote menu and powered connection are implemented.

**Acceptance test:** Load 9×64 raw iron and one coal; expect 36 ingots after ~67 ticks at 20 TPS; 16 full batches for 576 with 16 coal. Test partial stacks, mixed recipes, fuel remainders, no fuel, full output, powered/disconnected Reef.IO, remote menu, wireless exclusion, chunk reload and XP. Verify recipe balance.

## Protected and carryover scope

Initial Limbo checkpoint: 16 Pass / 12 Review / 0 Untested after reopening L-04. F-02 and G-15 passed; F-03 superseded. Preserve five-minute active-play deadline, offline pause, existing trial mechanics and penalties, grayscale/fog/audio, exact pre-decay snapshots, one-shot Temple redemption, and all previously passed systems except intended revisions. A-09 Promise water X-ray deferred per user. Ordinary/Celestial enchanted-book loot regression remains outside this 18-package scope.

## Changed-file inventory

- MOD: `src/main/java/com/devaxo/templeoftheaxolotl/TempleOfTheAxolotl.java`
- MOD: `src/main/java/com/devaxo/templeoftheaxolotl/TempleOfTheAxolotlClient.java`
- MOD: `src/main/java/com/devaxo/templeoftheaxolotl/client/LimboAtmosphere.java`
- MOD: `src/main/java/com/devaxo/templeoftheaxolotl/client/guide/GuideControlsComponent.java`
- MOD: `src/main/java/com/devaxo/templeoftheaxolotl/compat/ProcessingJeiPlugin.java`
- NEW: `src/main/java/com/devaxo/templeoftheaxolotl/compat/U8ArmorIngredient.java`
- MOD: `src/main/java/com/devaxo/templeoftheaxolotl/event/GillUpgradeEvents.java`
- MOD: `src/main/java/com/devaxo/templeoftheaxolotl/event/GlassMoldingAnvilEvents.java`
- MOD: `src/main/java/com/devaxo/templeoftheaxolotl/event/GluttonousEvents.java`
- MOD: `src/main/java/com/devaxo/templeoftheaxolotl/event/ProgressionEnchantments.java`
- MOD: `src/main/java/com/devaxo/templeoftheaxolotl/event/RelogHealthEvents.java`
- NEW: `src/main/java/com/devaxo/templeoftheaxolotl/event/SanctumWrathGuard.java`
- NEW: `src/main/java/com/devaxo/templeoftheaxolotl/furnace/FurnaceRegistries.java`
- NEW: `src/main/java/com/devaxo/templeoftheaxolotl/furnace/OowooFurnaceBlock.java`
- NEW: `src/main/java/com/devaxo/templeoftheaxolotl/furnace/OowooFurnaceEntity.java`
- NEW: `src/main/java/com/devaxo/templeoftheaxolotl/furnace/OowooFurnaceMenu.java`
- NEW: `src/main/java/com/devaxo/templeoftheaxolotl/furnace/OowooFurnaceScreen.java`
- MOD: `src/main/java/com/devaxo/templeoftheaxolotl/grave/LimboRecovery.java`
- NEW: `src/main/java/com/devaxo/templeoftheaxolotl/item/LimboGravestoneItem.java`
- MOD: `src/main/java/com/devaxo/templeoftheaxolotl/item/ModItems.java`
- MOD: `src/main/java/com/devaxo/templeoftheaxolotl/loot/DungeonRewardDevCommands.java`
- MOD: `src/main/java/com/devaxo/templeoftheaxolotl/loot/DungeonRewardInventory.java`
- NEW: `src/main/java/com/devaxo/templeoftheaxolotl/loot/TempleExtractionEyes.java`
- MOD: `src/main/java/com/devaxo/templeoftheaxolotl/loot/TempleRewardMenu.java`
- MOD: `src/main/java/com/devaxo/templeoftheaxolotl/maze/AxoMazeCommands.java`
- NEW: `src/main/java/com/devaxo/templeoftheaxolotl/mixin/LimboGravestoneStonecuttingMixin.java`
- MOD: `src/main/java/com/devaxo/templeoftheaxolotl/mixin/LimboStructuresMixin.java`
- MOD: `src/main/java/com/devaxo/templeoftheaxolotl/mixin/LiquidBlockRendererCelestialWaterMixin.java`
- NEW: `src/main/java/com/devaxo/templeoftheaxolotl/mixin/RelogRawHealthMixin.java`
- MOD: `src/main/java/com/devaxo/templeoftheaxolotl/mixin/U8ArmorRecipeMixin.java`
- MOD: `src/main/java/com/devaxo/templeoftheaxolotl/promise/PromiseActions.java`
- MOD: `src/main/java/com/devaxo/templeoftheaxolotl/quest/QuestCatalog.java`
- MOD: `src/main/java/com/devaxo/templeoftheaxolotl/quest/QuestProgress.java`
- MOD: `src/main/java/com/devaxo/templeoftheaxolotl/reef/ReefDashboardMenu.java`
- MOD: `src/main/java/com/devaxo/templeoftheaxolotl/reef/ReefDashboardNetwork.java`
- MOD: `src/main/java/com/devaxo/templeoftheaxolotl/reef/ReefDashboardScreen.java`
- MOD: `src/main/java/com/devaxo/templeoftheaxolotl/registry/ModBlocks.java`
- MOD: `src/main/java/com/devaxo/templeoftheaxolotl/shipyard/ShipyardCraneBlockEntity.java`
- MOD: `src/main/java/com/devaxo/templeoftheaxolotl/shipyard/ShipyardCraneRenderer.java`
- MOD: `src/main/java/com/devaxo/templeoftheaxolotl/worldgen/AbyssLandmarkPiece.java`
- NEW: `src/main/resources/assets/temple_of_the_axolotl/blockstates/oowoo_furnace.json`
- MOD: `src/main/resources/assets/temple_of_the_axolotl/lang/en_us.json`
- NEW: `src/main/resources/assets/temple_of_the_axolotl/models/block/oowoo_furnace.json`
- NEW: `src/main/resources/assets/temple_of_the_axolotl/models/item/cracked_limbo_gravestone.json`
- NEW: `src/main/resources/assets/temple_of_the_axolotl/models/item/oowoo_furnace.json`
- NEW: `src/main/resources/assets/temple_of_the_axolotl/models/item/sealed_limbo_gravestone.json`
- MOD: `src/main/resources/assets/temple_of_the_axolotl/patchouli_books/axolotls_field_guide/en_us/entries/metals_molten_glass_in_a_mold.json`
- NEW: `src/main/resources/assets/temple_of_the_axolotl/patchouli_books/axolotls_field_guide/en_us/entries/oowoo_furnace.json`
- NEW: `src/main/resources/assets/temple_of_the_axolotl/textures/block/oowoo_furnace_front.png`
- MOD: `src/main/resources/data/minecraft/tags/block/mineable/pickaxe.json`
- NEW: `src/main/resources/data/temple_of_the_axolotl/loot_table/blocks/oowoo_furnace.json`
- MOD: `src/main/resources/data/temple_of_the_axolotl/recipe/axolotl_absolute_from_u8.json`
- MOD: `src/main/resources/data/temple_of_the_axolotl/recipe/axolotl_boots_from_u8.json`
- MOD: `src/main/resources/data/temple_of_the_axolotl/recipe/axolotl_chestplate_from_u8.json`
- MOD: `src/main/resources/data/temple_of_the_axolotl/recipe/axolotl_leggings_from_u8.json`
- NEW: `src/main/resources/data/temple_of_the_axolotl/recipe/cracked_limbo_gravestone.json`
- NEW: `src/main/resources/data/temple_of_the_axolotl/recipe/molten_glass_in_a_mold.json`
- NEW: `src/main/resources/data/temple_of_the_axolotl/recipe/oowoo_furnace.json`
- MOD: `src/main/resources/temple_of_the_axolotl.mixins.json`


---

# Appendix G — Historical source: `TOTA_V33_Limbo_Refinement_Playtest.md`

**Preserved verbatim.** SHA-256: `c33936b46b74c4471095724265f94bd309b5bb26f7b57a5bbc5410f412c1f249`. Current V34 authority above supersedes conflicts.

# TOTA V33 — Limbo Refinement playtest

Compile first. Use a disposable backup world for death, Hardcore, boss, and item-transfer tests. Pass = verified in game; Review = problem or partial; Untested = not yet tested.

## R-01 — Compiler warnings
Status: Untested

Compile with your NeoForge/JEI dependencies; confirm all three original warnings are gone. Verify Gills mining/breathing and structure-free new Limbo chunks.

Notes:

## R-02 — U8 Celestial recipes and enchantment inheritance
Status: Untested

Inspect JEI/EMI U8 tooltip; reject U7; craft enchanted U8 armor into each corresponding output and verify enchantments retained.

Notes:

## R-03 — Maximum health relog
Status: Untested

Relog at full and partial HP above 20; confirm exact health and no food consumed unnecessarily. Test restart and actual damage. Candidate repair; no runtime confirmation.

Notes:

## R-04 — Accessibility labels
Status: Untested

Toggle all four settings in both states; confirm all labels fit and remain visible.

Notes:

## R-05 — Starry water and renderer compatibility
Status: Review

Test OpenGL starry water enabled/disabled, ordinary translucent blocks, auroras, crane, and separate Vulkan runtime. Do not pass full compatibility based only on the fallback.

Notes:

## R-06 — Eldritch Promise local excavation
Status: Untested

Test 3×3×2 volume in sufficiently large shaped selection; verify drops, overlapping arms, lower tiers, vein mining, and ore vacuum. The burst is confined to the selected shaped volume; no guarantee of 18 blocks outside it.

Notes:

## R-07 — Molten Glass shapeless crafting
Status: Untested

Craft without XP or anvil, JEI shows crafting, no old anvil recipe; acquisition quest still works.

Notes:

## R-08 — Shipyard Crane renderer
Status: Untested

Inspect crane angles and animation; no stippled fragments, missing faces, or shader regressions.

Notes:

## R-09 — Shorkolotl preview
Status: Untested

Assemble vehicle; only model displayed; collect real vehicle exactly once; ordinary cargo still bobs.

Notes:

## R-10 — Duplicate Fallen Wrath
Status: Untested

Run consecutive Sanctums, including failure/reset; one intended boss, no trap boss, legitimate Second Fall preserved.

Notes:

## R-11 — Treedome Watergate chest
Status: Untested

Generate new Treedome; verify physical chest directly above lore, guaranteed Watergate, no lore loss.

Notes:

## R-12 — Lit wall-axolotl eye extraction
Status: Untested

Test all authored lamp positions, first layer and Sanctum; ordinary lamps elsewhere do nothing; automatic claim; no false boss victory; forced ejection clears cache.

Notes:

## R-13 — Limbo loading screen
Status: Review

Death into new/unloaded Limbo and reconnect; verify loading text, no permanent screen, timer behavior. Loading-time pause remains incomplete.

Notes:

## R-14 — Crackable gravestone
Status: Untested

Decay → inspect cache → enter Temple → exit → stonecut → right-click; verify gear, components, modules, original empty slots, no overwrites, ownership, overflow and failure clearing. Legacy stored entries may only restore into inventory because original slot metadata was absent.

Notes:

## R-15 — Limbo aquatic traversal
Status: Untested

Swim across sea; breathing and speed; no lasting effect after leaving; timer continues.

Notes:

## R-16 — Limbo horde and Cluckles cavalry
Status: Untested

Test 1, 6, 25, 31 deaths; verify composition, 60–100 HP full, items, mount movement, frost above swimmers, drowning immunity, environmental kills, retry, offline/reconnect, no drops and no orphan mobs. Stress-test entity count and chunk unloads; exhaustive multiplayer/crash safety not established.

Notes:

## R-17 — 123-quest roadmap
Status: Untested

Acquire rivet, acquire U7 (no completion), acquire U8 (completion), test with fewer than ten membranes and existing progression flags.

Notes:

## N-01 — OowoO Furnace
Status: Untested

Load 9×64 raw iron and one coal; expect 36 ingots after ~67 ticks at 20 TPS; 16 full batches for 576 with 16 coal. Test partial stacks, mixed recipes, fuel remainders, no fuel, full output, powered/disconnected Reef.IO, remote menu, wireless exclusion, chunk reload and XP. Verify recipe balance.

Notes:

## Carryover tests

- G-07 — Unified fetch eligibility: Untested
- G-16 — Allfather mounting: Untested
- F-05 — Driller: Untested
- F-06 — Gill Knowledge: Untested
- F-07 — Green Flippers: Untested
- F-12 — Cosmic ecosystem: Untested
- F-13 — Deterministic generation: Untested
- PT-01 — Baby Noodle Academy — new talents (acquisition, activation, progression, persistence, recall/resummon): Untested

## Regression protection

- Initial Limbo: 16 Pass / 12 Review / 0 Untested (before refinement).
- F-02 Celestial Enchanter and G-15 architectural assets: Pass.
- F-03 legacy Spirit Walker: superseded by Limbo.
- A-09 Promise water X-ray: deferred.
- Check existing quest progression, Reef.IO wireless and workshop, normal health, all trial mechanics, exact pre-decay recovery, temple failure cache clearing and successful extraction.


---

# Appendix H — Historical source: `TOTA_V33_Country_Gills_Testing_Checklist.md`

**Preserved verbatim.** SHA-256: `41325a994c234df2cf0d850be605700cf2c7d72bcce06c1f55af6f64da40c69f`. Current V34 authority above supersedes conflicts.

# V33 Country Gills — playtest checklist
Baseline: fresh Country Gills checkpoint plus this overlay. Compile first. All statuses begin Untested. Use Pass / Review (notes) / Untested.
## Build gate
- Status: Untested — Gradle compileJava, four original warnings gone.
- Status: Untested — dedicated server/client startup, mixins, reload data, JEI/EMI.
## 19 next-patch entries
### G-01 — Four compiler warnings
Status: Untested
Test: Compile and verify no warnings for NoodleGardening, HarvestComponents or ProgressionEnchantments. Test replanting and Alchemical immunities.
Review notes:

### G-03 — Ring U1–U8
Status: Untested
Test: View all eight JEI recipes; transmute a Ring through U1–U8, check held reach and correct XP/reagent cost.
Review notes:

### G-14 — Glass panes
Status: Untested
Test: Place stained panes on sand, view lower edge at shallow angle, also test suspended panes, vertical connections and other glass shapes.
Review notes:

### G-20 — Harvesting and cobwebs
Status: Untested
Test: Use existing enhanced Axolite pick on Celestial Anvil and other workstations; confirm proper drops; Ring harvest cobwebs, retain multitool and hostile targeting.
Review notes:

### G-21 — Promise water-xray
Status: Untested
Test: Above water and underwater, first/third-person; compare clear air and glass; check beam glow/spine attachment.
Review notes:

### G-23 — Boss Wrath rewards
Status: Untested
Test: Defeat boss; inspect locked lootbag, test full 54-slot bag, successful extraction, death/ejection, multiplayer.
Review notes:

### G-24 — Lore altar NBT
Status: Untested
Test: Generate altar at every rotation; inspect back row.
Review notes:

### G-25 — Reef.IO network
Status: Untested
Test: Connect Dashboard and Abyssal Chest directly and through cables; inventory/workstations accessible after reconnection/relog.
Review notes:

### Q-01 — Documentation
Status: Untested
Test: Compare JEI/EMI and Field Guide with actual ring, pantry, compass, Promise and exclusive book mechanics.
Review notes:

### Q-05 — Gluttonous Pantry
Status: Untested
Test: Move foods from Repository via inventory or cursor, verify freed storage, capacity scales, hunger least waste, healing highest saturation, tie earliest, empty pantry consumes nothing, reserve Oasis Sushi.
Review notes:

### Q-06 — Repository sort
Status: Untested
Test: Deposit and withdraw unequal quantities across pages, filter/search, tie order and rapid clicks. Pantry must not sort.
Review notes:

### Q-07 — Universal U suffix
Status: Untested
Test: Inspect U1/U8 existing and upgraded eligible items, custom names, Overdrive/Eldritch, JEI.
Review notes:

### Q-08 — World Loot Bundle overflow
Status: Untested
Test: Fill inventory, open bundle; cache receives overflow; full cache retains remaining bundle; no duplicates.
Review notes:

### F-01 — KelpDrive XP
Status: Untested
Test: Smelt varied recipes, pull output, claim XP, ensure fractional accumulation, no double claims, persistence/break.
Review notes:

### F-02 — Enchanter
Status: Untested
Test: Select mutually incompatible enchants; dark and disabled, reversible; six exclusive enchants absent from direct enchanting/trades/random loot; Cosmic Book from eligible rewards.
Review notes:

### F-03 — Spirit Walker
Status: Untested
Test: Die/recover, hostile targets clear, no fall damage, overlay only active first-person, milk/expiry/grace. Test custom bosses.
Review notes:

### F-14 — Axolite Compass + Abyss lore
Status: Untested
Test: Locate active portals/lore (including consumed and old structures); structure/biome search; Home all dimensions, arrival within 5; lore probabilities and placement.
Review notes:

### F-18 — Eldritch Promise
Status: Untested
Test: U8 all offsets zero and max14x14x5; Eldritch automatic visible ore with empty hand, Fortune III, combat suspension, unlimited connected vertical chain; lower tier cap and 2x movement modes.
Review notes:

### F-19 — 76 quest roadmap
Status: Untested
Test: Old 57 remain completed; test 19 new quests including IDs >63, event triggers, cache transitions, victory plus extraction, death, Watergate and anchor.
Review notes:

## Eight previous untested entries
### G-07 — Unified fetch eligibility
Status: Untested
Test: All fetch routes, discovery, blacklist, delivery and crafted-item integration.
Review notes:

### G-15 — Architectural assets
Status: Untested
Test: Models, texture orientation and shapes.
Review notes:

### G-16 — Allfather mounting
Status: Untested
Test: Seat anchor, collider and grounding; exact animated collider previously incomplete.
Review notes:

### F-05 — Driller
Status: Untested
Test: Lasers, ores, synergy Fortune, smelting, lanterns.
Review notes:

### F-06 — Gill Knowledge
Status: Untested
Test: Recipes, batch pricing, XP, level regression.
Review notes:

### F-07 — Green Flippers
Status: Untested
Test: 9x9 gardening, persistence and modded crop adapters.
Review notes:

### F-12 — Cosmic ecosystem
Status: Untested
Test: Flora, growth, light, particles and shearing.
Review notes:

### F-13 — Deterministic generation
Status: Untested
Test: Seed isolation and resets.
Review notes:

## Protected regressions (29 prior passes; do not reopen without evidence)
G-02, G-04, G-05, G-06, G-08, G-09, G-10, G-11, G-12, G-13, G-17, G-18, G-22; Q-02, Q-03, Q-04; B-01–B-05; F-04, F-08, F-09, F-10, F-11, F-15, F-16, F-17.
Check existing 57 completed quests, gallery flags, Ring mining mode, ordinary compass structures, HUD dial, prior loot handling and Reef cable/drive/conduit.


---

# Appendix B — Elysium pre-playthrough 32 checklist (verbatim)

# Elysium pre-playthrough repairs — test checklist

Pass 0 | Review 0 | Untested 32

All 32 are untested; H/J/P have follow-up changes with remaining limitations documented in the addendum manifest. Keep prior 26-entry checklist separate. Use fresh disposable test world.

| ID | Test | Status | Acceptance / notes |
|---|---|---|---|
| A | Styx boat locomotion | Untested | FluidType explicitly supports boating; verify normal rowing acceleration, velocity and buoyancy against ordinary water. |
| B | Charon route GUI | Untested | Client screen and server-validated selection; test all eight bank stops plus Elysium island, denied future stops and key payment. |
| C | Spectrolotl Styx swimming | Untested | Shared thermocline-water movement recognizes Styx for spectral noodles; drowning exemption. Test wild, tamed, lure and shoreline transition. |
| D | Spectral clothing | Untested | Translucent colored-cutout layer Mixin in addition to prior body rendering. Check villager professions, eyes and other layers; unsupported render paths may still be opaque. |
| E | Bell summons only | Untested | Bell queues travel request; no boarding until interaction and confirmation; both Shores docks have bells. |
| F | Flora shading | Untested | Reworked existing pixel assets, ambient-occlusion/model flags. In-game shading and transparency need visual review. |
| G | Organic tree generation | Untested | Seeded branch and foliage planner shared by wild trees and saplings; tapered spruce-like shapes, varied bare trunks, hanging willow vines. Custom approximation, not literal vanilla configured tree features. Current canonical planner rejects cross-chunk trees, which can reduce canopy sizes and density. |
| H | Spectre confinement | Untested | Native random-position and MoveControl destination rejection, movement clipping, path and target validation. Test all native AI types and teleport fallback. |
| I | Regional borders | Untested | Winding region boundaries, elevation changes and rocky border features. Transition planting still uses region palettes, not fully blended gradients. |
| J | AxoVinci repainter | Untested | 32 columns per background paint step, persistent canonical terrain repair, rotating missing-block audit, bounded water and tree restoration. Mine natural grass, soil, sands, ore, wall materials and docks; preserve trial sites and solid player builds. |
| K | Renewable trees | Untested | Persistent 600-tick break-triggered restoration jobs, original deterministic shapes, maximum 64 replacement blocks per tick, no overwriting solid structures or living entities. Delay resets on subsequent harvesting; unloaded chunks deferred. |
| L | Regional sand | Untested | Five falling sand blocks, loot/tags/textures and variable-width banks; verify ordinary lake shoreline and Ambrosia pool edges. |
| M | Reactive Scorched Grass | Untested | Dormant and lit blockstate, 80-tick expiry, players/spectral souls trigger lit; survival players 5% per second Hellfire chance. Check state update and emissive behavior. No gradual intensity fade. |
| N | Tall Hellfire | Untested | Two-block lower/upper halves and crossed planes, 60-tick transient duration, contact damage, coordinated expiry. Test both halves and obstruction checks. |
| O | Hazard exclusions | Untested | Canonical tree footprint checked against water, hazards, docks, paths, trial regions and wall. Verify all structures and restoration. |
| P | Hellfire surges | Untested | Actual 4–8-pair transient Hellfire columns with variable height and staggered expiry. Test rim clearance, natural flame persistence and normal eruptions. |
| Q | Surface lava | Untested | Deterministic scattered vanilla lava pools outside protected paths and structures. Verify slopes and no leakage into Styx. |
| R | Punch immunity | Untested | Hellfire hardness -1, no loot, temporary self-expiry; natural repair. Verify survival and Adventure behavior; water behavior unspecified. |
| S | Fire Flower | Untested | Two-block custom DoublePlantBlock and flower model, animated fiery assets, particles and pit/lava rim placement. Check survival harvesting and renewable behavior; additional propagation recipe not added. |
| T | Gates of Elysium | Untested | Finite pillar/panel/topper wall, mineable material, canonical 7x8 assembly with stepwise opening, server progression checks. Shared physical gate state prioritizes nearby living visitors/ferry, not individualized rendering. Verify gate clearance, dismantling, restart and bypass prevention. |
| U | Elysian Iron | Untested | Lake-bank ore deposits at one block below surface; six percent of eligible bank columns. Test mining, processing and 30-second canonical ore restoration. |
| V | Elysian Stone Bricks | Untested | Obsidian-derived properties, stone brick variants, shapes, architectural blocks, recipes/tags/loot. Verify mining requirements and every shape. |
| W | Elysian Glass | Untested | Clear gold-sparkle glass, existing connected-glass block implementation, panes, recipe. Full connected texture behavior and sparkle visibility need testing, especially Vulkan. |
| X | Elysian Iron Bars | Untested | Connected bars and 6 ingot -> 16 recipe; test shape and recovery. |
| Y | Elysian Doors | Untested | Single item places 3x3 double gate, orientation, clearance check and stepwise animation; exact corner/door/ingot recipe. Verify synchronization, collision and one-item dismantling. |
| Z | Charon custom entity | Untested | 4-block-tall dedicated reaper entity with custom hooded robe, glowing eyes, oar, idle/row animations. First-pass editable GeckoLib art, not final polished sculpt. Charon stays with his ferry; separate foot-walk/summoning animation intentionally not used for persistent ferry design. |
| α | Persistent canoe | Untested | Custom 7-block visual hull, 2.2-block-wide entity collider, stern and passenger anchors, curved prow with animated lantern, deterministic UUIDs, SavedData logical singleton, queued summons, simulated travel through unobserved unloaded chunks. Full hull collision, exact seat pose, entity interpolation, lighting and restart recovery need playtest. Physical arrival in observed loaded chunks, no instant bell teleport. |
| β | Biome music | Untested | All five supplied OGG soundtracks, Reunion Cosmic ambient, existing client controller with 40-tick region debounce and sequential fade-out/fade-in on Music slider. Not simultaneous true crossfade. Check old music priorities and biome transitions. |
| γ | Reunion disc | Untested | Registered disc, texture, jukebox song and shared Cosmic audio. Acquisition route not finalized. |
| δ | Music credits | Untested | 14 original credits included at project root, resource root, and namespaced asset location; confirm Field Guide Special Thanks. |
| ε | Underworld reset | Untested | OP only; deceased-session guard; evacuate; close/restart; preserve other dimensions and offline player sessions. |
| ζ | Cosmic reset | Untested | OP only; direct and confirm aliases; evacuate; close/restart; palace regeneration and same-seed terrain; preserve other dimensions. |

## Recommended first checks

- [ ] Gradle compile and client startup; report compiler warnings or Mixin crash logs.
- [ ] Living Underworld entry; both Shores docks and bells; singleton Charon travels from prior location without auto-boarding.
- [ ] Dead entry with expendable items; complete trial keys, ferry across gates and Home Watergate return.
- [ ] Restart while Charon is in transit; no duplication, stranded passenger, or inventory loss.
- [ ] Compare frame rate/chunk painting performance before and after.


---

# Appendix C1 — Pig & Preacher Hotfix 01 manifest (verbatim)

TOTA V34 — Charon Underworld Hotfix 01 (Pig & Preacher)
Base: Checkpoint  - Charon Underworld.zip
Install: back up src and world; extract overlay into project root, merging src and replacing the eight changed Java files. No other source/assets are included. The checklist and this manifest are documentation only.

ELYS-BUG-01 / eta: Legacy Abyssal/Spectral records often have no EntityType because saveWithoutId omits id. The old code allowed blank/unknown Minecraft registry keys to resolve to the default pig, and rejected valid mod namespaces. Resolve known legacy categories and AxoluthuBond, then validate explicit registered types. Unknown types produce no substitute; the authoritative registry record remains untouched. New noodle observations/storage/death captures record type metadata. Stale proxies of incorrect type or spectral state are discarded and regenerated on sanctuary ticks; only proxies are affected. The display entity has its own UUID; it never receives the original ownership, inventory, death data, or job snapshot. Basic vanilla appearance fields and noodle age/spectral state are copied; arbitrary custom visual metadata is not cloned. Custom companion server tick logic bypasses sanctuary proxies, and Axoluthu proxy uses NoAI to prevent autonomous construction. Noodles use the existing island land spawn path; vanilla axolotls retain the previous special spawn path. Existing sanctuary interaction and damage protection retained. Supported registered companions are tameable mobs, Axoluthu, and vanilla axolotls; unsupported/unknown types remain in registry without display proxy.

ELYS-BUG-02 / theta: Canonical Moai north of lectern now explicitly faces south on both halves; existing intact canonical south-facing lectern/Moai pairs are rotated in place without replacing the lectern or its book. No global Moai model or player placement rules changed. Missing/damaged pairs with an existing lectern are not forcibly rebuilt by this hotfix.

Validation: changed paths compared against exact uploaded ZIP, ZIP integrity verified, static source review. Source-only checkpoint contains no Gradle wrapper/build scripts or dependencies; compile and runtime checks NOT performed. All 34 playtests remain Untested; prior 26-entry ledger remains separate. Use a disposable copy of existing world to verify automatic migration, and fresh world for generation.

Changed paths:
src/main/java/com/devaxo/templeoftheaxolotl/entity/AbyssalAxolotlEntity.java
src/main/java/com/devaxo/templeoftheaxolotl/entity/AbyssalCompanionRegistry.java
src/main/java/com/devaxo/templeoftheaxolotl/entity/AxolotlAbsoluteEntity.java
src/main/java/com/devaxo/templeoftheaxolotl/entity/AxolotlAllfatherEntity.java
src/main/java/com/devaxo/templeoftheaxolotl/entity/TameableWrathEntity.java
src/main/java/com/devaxo/templeoftheaxolotl/entity/WaifuAxoluthuEntity.java
src/main/java/com/devaxo/templeoftheaxolotl/underworld/ElysiumSanctuary.java
src/main/java/com/devaxo/templeoftheaxolotl/underworld/UnderworldJourney.java


---

# Appendix C2 — Initial 34-entry checklist (verbatim)

# Elysium pre-playthrough repairs — test checklist

Pass 0 | Review 0 | Untested 34

All 34 are untested; original 32 entries retained, two hotfix entries appended; H/J/P have follow-up changes with remaining limitations documented in the addendum manifest. Keep prior 26-entry checklist separate. Use fresh disposable test world.

| ID | Test | Status | Acceptance / notes |
|---|---|---|---|
| A | Styx boat locomotion | Untested | FluidType explicitly supports boating; verify normal rowing acceleration, velocity and buoyancy against ordinary water. |
| B | Charon route GUI | Untested | Client screen and server-validated selection; test all eight bank stops plus Elysium island, denied future stops and key payment. |
| C | Spectrolotl Styx swimming | Untested | Shared thermocline-water movement recognizes Styx for spectral noodles; drowning exemption. Test wild, tamed, lure and shoreline transition. |
| D | Spectral clothing | Untested | Translucent colored-cutout layer Mixin in addition to prior body rendering. Check villager professions, eyes and other layers; unsupported render paths may still be opaque. |
| E | Bell summons only | Untested | Bell queues travel request; no boarding until interaction and confirmation; both Shores docks have bells. |
| F | Flora shading | Untested | Reworked existing pixel assets, ambient-occlusion/model flags. In-game shading and transparency need visual review. |
| G | Organic tree generation | Untested | Seeded branch and foliage planner shared by wild trees and saplings; tapered spruce-like shapes, varied bare trunks, hanging willow vines. Custom approximation, not literal vanilla configured tree features. Current canonical planner rejects cross-chunk trees, which can reduce canopy sizes and density. |
| H | Spectre confinement | Untested | Native random-position and MoveControl destination rejection, movement clipping, path and target validation. Test all native AI types and teleport fallback. |
| I | Regional borders | Untested | Winding region boundaries, elevation changes and rocky border features. Transition planting still uses region palettes, not fully blended gradients. |
| J | AxoVinci repainter | Untested | 32 columns per background paint step, persistent canonical terrain repair, rotating missing-block audit, bounded water and tree restoration. Mine natural grass, soil, sands, ore, wall materials and docks; preserve trial sites and solid player builds. |
| K | Renewable trees | Untested | Persistent 600-tick break-triggered restoration jobs, original deterministic shapes, maximum 64 replacement blocks per tick, no overwriting solid structures or living entities. Delay resets on subsequent harvesting; unloaded chunks deferred. |
| L | Regional sand | Untested | Five falling sand blocks, loot/tags/textures and variable-width banks; verify ordinary lake shoreline and Ambrosia pool edges. |
| M | Reactive Scorched Grass | Untested | Dormant and lit blockstate, 80-tick expiry, players/spectral souls trigger lit; survival players 5% per second Hellfire chance. Check state update and emissive behavior. No gradual intensity fade. |
| N | Tall Hellfire | Untested | Two-block lower/upper halves and crossed planes, 60-tick transient duration, contact damage, coordinated expiry. Test both halves and obstruction checks. |
| O | Hazard exclusions | Untested | Canonical tree footprint checked against water, hazards, docks, paths, trial regions and wall. Verify all structures and restoration. |
| P | Hellfire surges | Untested | Actual 4–8-pair transient Hellfire columns with variable height and staggered expiry. Test rim clearance, natural flame persistence and normal eruptions. |
| Q | Surface lava | Untested | Deterministic scattered vanilla lava pools outside protected paths and structures. Verify slopes and no leakage into Styx. |
| R | Punch immunity | Untested | Hellfire hardness -1, no loot, temporary self-expiry; natural repair. Verify survival and Adventure behavior; water behavior unspecified. |
| S | Fire Flower | Untested | Two-block custom DoublePlantBlock and flower model, animated fiery assets, particles and pit/lava rim placement. Check survival harvesting and renewable behavior; additional propagation recipe not added. |
| T | Gates of Elysium | Untested | Finite pillar/panel/topper wall, mineable material, canonical 7x8 assembly with stepwise opening, server progression checks. Shared physical gate state prioritizes nearby living visitors/ferry, not individualized rendering. Verify gate clearance, dismantling, restart and bypass prevention. |
| U | Elysian Iron | Untested | Lake-bank ore deposits at one block below surface; six percent of eligible bank columns. Test mining, processing and 30-second canonical ore restoration. |
| V | Elysian Stone Bricks | Untested | Obsidian-derived properties, stone brick variants, shapes, architectural blocks, recipes/tags/loot. Verify mining requirements and every shape. |
| W | Elysian Glass | Untested | Clear gold-sparkle glass, existing connected-glass block implementation, panes, recipe. Full connected texture behavior and sparkle visibility need testing, especially Vulkan. |
| X | Elysian Iron Bars | Untested | Connected bars and 6 ingot -> 16 recipe; test shape and recovery. |
| Y | Elysian Doors | Untested | Single item places 3x3 double gate, orientation, clearance check and stepwise animation; exact corner/door/ingot recipe. Verify synchronization, collision and one-item dismantling. |
| Z | Charon custom entity | Untested | 4-block-tall dedicated reaper entity with custom hooded robe, glowing eyes, oar, idle/row animations. First-pass editable GeckoLib art, not final polished sculpt. Charon stays with his ferry; separate foot-walk/summoning animation intentionally not used for persistent ferry design. |
| α | Persistent canoe | Untested | Custom 7-block visual hull, 2.2-block-wide entity collider, stern and passenger anchors, curved prow with animated lantern, deterministic UUIDs, SavedData logical singleton, queued summons, simulated travel through unobserved unloaded chunks. Full hull collision, exact seat pose, entity interpolation, lighting and restart recovery need playtest. Physical arrival in observed loaded chunks, no instant bell teleport. |
| β | Biome music | Untested | All five supplied OGG soundtracks, Reunion Cosmic ambient, existing client controller with 40-tick region debounce and sequential fade-out/fade-in on Music slider. Not simultaneous true crossfade. Check old music priorities and biome transitions. |
| γ | Reunion disc | Untested | Registered disc, texture, jukebox song and shared Cosmic audio. Acquisition route not finalized. |
| δ | Music credits | Untested | 14 original credits included at project root, resource root, and namespaced asset location; confirm Field Guide Special Thanks. |
| ε | Underworld reset | Untested | OP only; deceased-session guard; evacuate; close/restart; preserve other dimensions and offline player sessions. |
| ζ | Cosmic reset | Untested | OP only; direct and confirm aliases; evacuate; close/restart; palace regeneration and same-seed terrain; preserve other dimensions. |

| η | Elysium companion species / Bluebelle | Untested | Existing pig proxy is discarded and rebuilt as the original Abyssal Axolotl; legacy missing type ID, Spectrolotl, vanilla named pet, supported Celestial companion, no duplicate or lost registry data, safe exit/re-entry and revival/summon. Unknown IDs must not spawn pigs. |
| θ | Elysium Moai orientation | Untested | Fresh and existing canonical shrine: both Moai halves face south toward lectern, lectern and inserted registry book preserved, revival shrine works, orientation persists after restart. |

## Recommended first checks

- [ ] Gradle compile and client startup; report compiler warnings or Mixin crash logs.
- [ ] Living Underworld entry; both Shores docks and bells; singleton Charon travels from prior location without auto-boarding.
- [ ] Dead entry with expendable items; complete trial keys, ferry across gates and Home Watergate return.
- [ ] Restart while Charon is in transit; no duplication, stranded passenger, or inventory loss.
- [ ] Compare frame rate/chunk painting performance before and after.


---

# Appendix D — Repair 02 implementation manifest (verbatim)

# TOTA V34 — Charon Underworld Repair Docket 02

Baseline: supplied Charon Underworld source + Pig & Preacher Hotfix 01. Overlay contains changed files only; extract at project root after Hotfix 01. Back up worlds and use disposable test world. Source-only archive has no Gradle wrapper/build scripts/dependency classpath. Java syntax parse, resource validation and archive integrity are checked; compile, startup and gameplay are not.

Original playtest: 17 Pass | 17 Review | 0 Untested (34 total). The 17 confirmed passes remain protected; all 20 new repair tests start Untested. Source changes address all IDs, but known partial areas are described below.

## Per-entry implementation and limitations

### CU-01 — Charon gondola locomotion

Speed .45 → .27 blocks/tick; sampled cubic departure/arrival and centerline, physical ferry movement, seated Charon and repaired hull gaps. Test all nine stops, facing, interpolation and dock approach.

**Limitations:** Route re-plans from current saved position on restart; original dock disembark still teleports player to dock, not ferry. Collision/routing around player-built obstacles not guaranteed.

### CU-02 — Persistent Styx chunkloading

Canonical river/lake-containing chunks discovered on load; vanilla persistent forced chunk tickets, four new per tick; ferry waits for chunks rather than simulating unloaded traversal.

**Limitations:** Tickets can expand as neighboring corridor chunks load; measure memory/TPS. Uses canonical water footprint, not scanning actual placed fluid blocks.

### CU-03 — Elysian leaf seams

Removed expanded soulwood leaf emissive shell; changed to cutout_mipped and corrected overly bright edge pixels.

**Limitations:** Sparkle now relies on base texture; Vulkan visual check needed.

### CU-04 — Painter priority

Near chunks completed in one bounded paint operation; two selected operations per tick, farther chunks 64 columns; bounds filtering.

**Limitations:** No guarantee of zero visible gaps during extremely rapid travel; performance not measured.

### CU-05 — Finite Underworld

Approved square fallback X [-1250,1250), Z [0,2500), center (0,1250); dimension-local world border; painting and non-player join/tick guards; river tickets bounded.

**Limitations:** Vanilla square fallback used. Outside already-generated terrain remains on disk; border packet and dimension isolation need testing.

### CU-06 — Scorched emissive strips

Per-face inset glow planes and UV margins for scorched log/wood/grass models.

**Limitations:** Blue artifact was not found in source pixel colors; atlas/render hypothesis, not confirmed.

### CU-07 — Tree foundations

Canonical planner rejects border rocks; painter and restoration replace obstructing BushBlock vegetation; saplings require full support and accept regional soil/grass.

**Limitations:** Existing floating trees may require reset or replanting; saplings are also allowed on normal dirt.

### CU-08 — Underworld fire spread

Dimension-local FireBlock tick and LavaFluid randomTick cancellation; no global gamerule changes.

**Limitations:** Suppresses vanilla fire ticking (not custom Hellfire); optional injections must be verified against real mappings.

### CU-09 — Generated Gates of Elysium

Original 7×8 closed model unioned into nonoverlapping mesh, hinged animation, root block entity, upper panels and canonical repair preserving state.

**Limitations:** Collision is staged voxel approximation, not exact moving mesh; broad-phase may miss extended leaf ends. Canonical progression gate ignores redstone. Check physical ferry clearance, blocked passage and old save migration.

### CU-10 — Ambient music & crossfade

Two regional streams with equal-power crossfade ±32 blocks along local border normal; ambient volume; Shallows Beneath the Surface; separate Cosmic Reunion event.

**Limitations:** Local-normal distance approximation; no compile/audio playtest. Playback continuity maintained while streams active.

### CU-11 — Dock terrain

Dry-bank dock grading and short path blending; no long dock-area air carving; new terminal sand behavior.

**Limitations:** Recommend a disposable Underworld reset for terrain; no retroactive wholesale repaint of existing worlds.

### CU-12 — Harvestable regional flora

Audited flower loot; fire flower lower-half self drop; expanded bonemeal flora pool, including double flower placement; retained dawnberry harvest table.

**Limitations:** Survival drop and replant behavior untested.

### CU-13 — Spectral populations & sanctuary

Explicit vanilla regional species pools, equal baseline + cumulative kill weights, loaded regional cap based on variety, native finalizeSpawn, basic aggro, aquatic/air spawn selection; sanctuary safe roaming/rest and royal flight, UUID-scoped proxy identity.

**Limitations:** Not complete all-mob AI parity: excluded bosses and unclassified modded types; Shores villagers only; native combat/equipment, brain AI, special aquatic/strider movement, all idle/lay/jump animations, offline/unloaded proxy uniqueness, and global population persistence require verification/further work. No kill counts consumed at spawn.

### CU-14 — Thrown Ring Treecapitator

Deterministic Underworld tree footprint including persistent foliage and leafless scorched logs; fallback for plausible scorched sapling trees; existing vanilla logic unchanged.

**Limitations:** Universal detection for arbitrary player-grown TOTA trees and structures is not proven; scorched fallback is heuristic. Test restoration and nearby builds.

### CU-15 — Elysian glass

Used existing Cosmic glass family texture as base; champagne tint, translucent surface, gold flecks, level 10 emission, existing connected face culling.

**Limitations:** Pane connected model and Vulkan rendering still need verification; icon uses updated common surface.

### CU-16 — Elysian metallic bars

Recolored original bar alpha/silhouette with contrast and metallic warm highlights.

**Limitations:** Texture-based material, not actual PBR metallic reflection.

### CU-17 — 3×3 Elysian Doors

Two 1.5×3-block leaves, no permanent cabinet pillars, full 3×3 closed assembly; single root renderer and interpolated 0/30/60/90-degree stages, one-item placement and dismantling.

**Limitations:** Collision is stage-based approximation; fully open leaf tips outside occupied cells may not collide exactly. Existing player-placed assemblies need migration testing.

### CU-18 — Redstone architectural control

Multiblock neighbor signal aggregation, opens on power / closes on falling edge; manual when unpowered; standard wooden doors/trapdoors/fence gates retain vanilla control.

**Limitations:** Generated canonical gate remains progression-controlled. Check repeated toggles, adjacent assemblies, loaded save state and mid-animation reversal.

### CU-19 — Styx boat fluid mask

Explicit translucent fluid render layer for source/flowing Styx, custom ferry depth mask; preserve supportsBoating and physics.

**Limitations:** Vanilla boat and chest boat rely on native depth mask. Vulkan alternate renderer may differ; verify in-game.

### CU-20 — Reunion disc

New transparent 512×512 family portrait artwork; Reunion item translation and song tooltip; separate disc and ambience events and vanilla attenuation distance.

**Limitations:** Art is stylized interpretation of five characters, not exact model renders. Survival disc acquisition remains unfinalized; jukebox localization requires in-game test.

## Changed source/resource files

- `src/main/java/com/devaxo/templeoftheaxolotl/TempleOfTheAxolotlClient.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/client/DimensionMusicController.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/client/renderer/CharonFerryRenderer.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/client/renderer/ElysianGateRenderer.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/combat/RingTreeHarvest.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/entity/AxolotlAbsoluteEntity.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/entity/AxolotlAllfatherEntity.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/entity/TameableWrathEntity.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/mixin/UnderworldFireBlockMixin.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/mixin/UnderworldLavaFluidMixin.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/sound/CelestialMusicSounds.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/underworld/CharonEntity.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/underworld/ElysianGateBlock.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/underworld/ElysianGateEntity.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/underworld/ElysiumSanctuary.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/underworld/UnderworldBlocks.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/underworld/UnderworldBounds.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/underworld/UnderworldGeography.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/underworld/UnderworldGrass.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/underworld/UnderworldJourney.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/underworld/UnderworldRestoration.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/underworld/UnderworldSapling.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/underworld/UnderworldSpectres.java`
- `src/main/java/com/devaxo/templeoftheaxolotl/underworld/UnderworldTerrain.java`
- `src/main/resources/assets/temple_of_the_axolotl/gate_mesh/elysian_doors.bin`
- `src/main/resources/assets/temple_of_the_axolotl/gate_mesh/gates_of_elysium.bin`
- `src/main/resources/assets/temple_of_the_axolotl/geo/charon_ferry.geo.json`
- `src/main/resources/assets/temple_of_the_axolotl/lang/en_us.json`
- `src/main/resources/assets/temple_of_the_axolotl/models/block/scorched_grass.json`
- `src/main/resources/assets/temple_of_the_axolotl/models/block/scorched_log.json`
- `src/main/resources/assets/temple_of_the_axolotl/models/block/scorched_wood.json`
- `src/main/resources/assets/temple_of_the_axolotl/models/block/soulwood_leaves.json`
- `src/main/resources/assets/temple_of_the_axolotl/sounds.json`
- `src/main/resources/assets/temple_of_the_axolotl/textures/block/elysian_glass.png`
- `src/main/resources/assets/temple_of_the_axolotl/textures/block/elysian_iron_bars.png`
- `src/main/resources/assets/temple_of_the_axolotl/textures/block/soulwood_leaves.png`
- `src/main/resources/assets/temple_of_the_axolotl/textures/item/disc_reunion.png`
- `src/main/resources/data/temple_of_the_axolotl/jukebox_song/disc_reunion.json`
- `src/main/resources/data/temple_of_the_axolotl/loot_table/blocks/fire_flower.json`
- `src/main/resources/temple_of_the_axolotl.mixins.json`


---

# Appendix E — Repair 02 acceptance checklist (verbatim)

# TOTA V34 — Charon Underworld Repair Docket 02

Baseline: supplied Charon Underworld source + Pig & Preacher Hotfix 01. Overlay contains changed files only; extract at project root after Hotfix 01. Back up worlds and use disposable test world. Source-only archive has no Gradle wrapper/build scripts/dependency classpath. Java syntax parse, resource validation and archive integrity are checked; compile, startup and gameplay are not.

Original playtest: 17 Pass | 17 Review | 0 Untested (34 total). The 17 confirmed passes remain protected; all 20 new repair tests start Untested. Source changes address all IDs, but known partial areas are described below.

## New repair tests — Pass / Review / Untested

| ID | Test | Original | Status | Acceptance / source change | Known limitations |
|---|---|---|---|---|---|
| CU-01 | Charon gondola locomotion | B, E, Z, α | Untested | Speed .45 → .27 blocks/tick; sampled cubic departure/arrival and centerline, physical ferry movement, seated Charon and repaired hull gaps. Test all nine stops, facing, interpolation and dock approach. | Route re-plans from current saved position on restart; original dock disembark still teleports player to dock, not ferry. Collision/routing around player-built obstacles not guaranteed. |
| CU-02 | Persistent Styx chunkloading | B, E, α | Untested | Canonical river/lake-containing chunks discovered on load; vanilla persistent forced chunk tickets, four new per tick; ferry waits for chunks rather than simulating unloaded traversal. | Tickets can expand as neighboring corridor chunks load; measure memory/TPS. Uses canonical water footprint, not scanning actual placed fluid blocks. |
| CU-03 | Elysian leaf seams | G | Untested | Removed expanded soulwood leaf emissive shell; changed to cutout_mipped and corrected overly bright edge pixels. | Sparkle now relies on base texture; Vulkan visual check needed. |
| CU-04 | Painter priority | J, ε | Untested | Near chunks completed in one bounded paint operation; two selected operations per tick, farther chunks 64 columns; bounds filtering. | No guarantee of zero visible gaps during extremely rapid travel; performance not measured. |
| CU-05 | Finite Underworld | J | Untested | Approved square fallback X [-1250,1250), Z [0,2500), center (0,1250); dimension-local world border; painting and non-player join/tick guards; river tickets bounded. | Vanilla square fallback used. Outside already-generated terrain remains on disk; border packet and dimension isolation need testing. |
| CU-06 | Scorched emissive strips | M | Untested | Per-face inset glow planes and UV margins for scorched log/wood/grass models. | Blue artifact was not found in source pixel colors; atlas/render hypothesis, not confirmed. |
| CU-07 | Tree foundations | O | Untested | Canonical planner rejects border rocks; painter and restoration replace obstructing BushBlock vegetation; saplings require full support and accept regional soil/grass. | Existing floating trees may require reset or replanting; saplings are also allowed on normal dirt. |
| CU-08 | Underworld fire spread | Q | Untested | Dimension-local FireBlock tick and LavaFluid randomTick cancellation; no global gamerule changes. | Suppresses vanilla fire ticking (not custom Hellfire); optional injections must be verified against real mappings. |
| CU-09 | Generated Gates of Elysium | T | Untested | Original 7×8 closed model unioned into nonoverlapping mesh, hinged animation, root block entity, upper panels and canonical repair preserving state. | Collision is staged voxel approximation, not exact moving mesh; broad-phase may miss extended leaf ends. Canonical progression gate ignores redstone. Check physical ferry clearance, blocked passage and old save migration. |
| CU-10 | Ambient music & crossfade | β | Untested | Two regional streams with equal-power crossfade ±32 blocks along local border normal; ambient volume; Shallows Beneath the Surface; separate Cosmic Reunion event. | Local-normal distance approximation; no compile/audio playtest. Playback continuity maintained while streams active. |
| CU-11 | Dock terrain | ε | Untested | Dry-bank dock grading and short path blending; no long dock-area air carving; new terminal sand behavior. | Recommend a disposable Underworld reset for terrain; no retroactive wholesale repaint of existing worlds. |
| CU-12 | Harvestable regional flora | ε | Untested | Audited flower loot; fire flower lower-half self drop; expanded bonemeal flora pool, including double flower placement; retained dawnberry harvest table. | Survival drop and replant behavior untested. |
| CU-13 | Spectral populations & sanctuary | New | Untested | Explicit vanilla regional species pools, equal baseline + cumulative kill weights, loaded regional cap based on variety, native finalizeSpawn, basic aggro, aquatic/air spawn selection; sanctuary safe roaming/rest and royal flight, UUID-scoped proxy identity. | Not complete all-mob AI parity: excluded bosses and unclassified modded types; Shores villagers only; native combat/equipment, brain AI, special aquatic/strider movement, all idle/lay/jump animations, offline/unloaded proxy uniqueness, and global population persistence require verification/further work. No kill counts consumed at spawn. |
| CU-14 | Thrown Ring Treecapitator | New | Untested | Deterministic Underworld tree footprint including persistent foliage and leafless scorched logs; fallback for plausible scorched sapling trees; existing vanilla logic unchanged. | Universal detection for arbitrary player-grown TOTA trees and structures is not proven; scorched fallback is heuristic. Test restoration and nearby builds. |
| CU-15 | Elysian glass | W | Untested | Used existing Cosmic glass family texture as base; champagne tint, translucent surface, gold flecks, level 10 emission, existing connected face culling. | Pane connected model and Vulkan rendering still need verification; icon uses updated common surface. |
| CU-16 | Elysian metallic bars | X | Untested | Recolored original bar alpha/silhouette with contrast and metallic warm highlights. | Texture-based material, not actual PBR metallic reflection. |
| CU-17 | 3×3 Elysian Doors | Y | Untested | Two 1.5×3-block leaves, no permanent cabinet pillars, full 3×3 closed assembly; single root renderer and interpolated 0/30/60/90-degree stages, one-item placement and dismantling. | Collision is stage-based approximation; fully open leaf tips outside occupied cells may not collide exactly. Existing player-placed assemblies need migration testing. |
| CU-18 | Redstone architectural control | New, T, Y | Untested | Multiblock neighbor signal aggregation, opens on power / closes on falling edge; manual when unpowered; standard wooden doors/trapdoors/fence gates retain vanilla control. | Generated canonical gate remains progression-controlled. Check repeated toggles, adjacent assemblies, loaded save state and mid-animation reversal. |
| CU-19 | Styx boat fluid mask | A | Untested | Explicit translucent fluid render layer for source/flowing Styx, custom ferry depth mask; preserve supportsBoating and physics. | Vanilla boat and chest boat rely on native depth mask. Vulkan alternate renderer may differ; verify in-game. |
| CU-20 | Reunion disc | γ | Untested | New transparent 512×512 family portrait artwork; Reunion item translation and song tooltip; separate disc and ambience events and vanilla attenuation distance. | Art is stylized interpretation of five characters, not exact model renders. Survival disc acquisition remains unfinalized; jukebox localization requires in-game test. |

## Protected baseline passes

- [x] C — Spectrolotl Styx swimming
- [x] D — Spectral clothing
- [x] F — Flora shading
- [x] H — Spectre confinement
- [x] I — Regional borders
- [x] K — Renewable trees
- [x] L — Regional sand
- [x] N — Tall Hellfire
- [x] P — Hellfire surges
- [x] R — Punch immunity
- [x] S — Fire Flower
- [x] U — Elysian Iron
- [x] V — Elysian Stone Bricks
- [x] δ — Music credits
- [x] ζ — Cosmic reset
- [x] η — Operation Unpigification
- [x] θ — Reverend Moai

## Original Review entries awaiting retest

- [ ] A — Styx boat locomotion
- [ ] B — Charon route GUI
- [ ] E — Bell summons only
- [ ] G — Organic tree generation
- [ ] J — AxoVinci repainter
- [ ] M — Reactive Scorched Grass
- [ ] O — Hazard exclusions
- [ ] Q — Surface lava
- [ ] T — Gates of Elysium
- [ ] W — Elysian Glass
- [ ] X — Elysian Iron Bars
- [ ] Y — Elysian Doors
- [ ] Z — Charon custom entity
- [ ] α — Persistent canoe
- [ ] β — Biome music
- [ ] γ — Reunion disc
- [ ] ε — Underworld reset

## Startup checks

- [ ] Gradle compile, Mixin application and client startup.
- [ ] Existing-world migration (backup); do not reset until gate and sanctuary tested.
- [ ] Fresh Underworld reset and verify finite border and dock terrain.
- [ ] Restart mid-ferry journey and mid-door animation; check no duplicate or stranded passenger.
- [ ] Underworld and Overworld world-border/fire isolation.
- [ ] Performance and Vulkan render checks.
- [ ] Regression smoke tests for the 17 protected passes.


---

# Appendix F — Music credits (verbatim)

Temple of the Axolotl — Soundtrack Credits

The Cosmic and the Seas (Oceanic Trench) — ONECinematicStudio
    https://pixabay.com/music/orchestral-oceanic-trench-deep-sea-dark-ambient-amp-abyssal-cinematic-music-529094/
Beneath the Surface (The Lost City of Atlantis) — ONECinematicStudio
    https://pixabay.com/music/orchestral-the-lost-city-of-atlantis-mystical-underwater-cinematic-music-529056/
Out of Reach (Cosmic Starfighter) — Psychronic
    https://pixabay.com/music/techno-trance-cosmic-starfighter-314414/

Abyssal Echo by Pulsemachinist (Ethereal Abyss) — akm624
    https://pixabay.com/music/techno-trance-abyssal-echo-by-pulsemachinist-254597/
Don of Shadows (Fractured Origin) — INFINITENCSMUSIC
    https://pixabay.com/music/adventure-don-of-shadows-crossed_swords-ultimate-mafia-boss-bgm-no-copyright-366559/
Dominion (Eldritch Waters) — Ancient_Echoes
    https://pixabay.com/music/adventure-dominion-519384/
The Hidden Passage (Temple Dimension) — ONECinematicStudio
    https://pixabay.com/music/adventure-the-hidden-passage-tense-stealth-amp-mystery-escape-orchestral-531987/
Rage (The Knights of Obsidian — Wrath Encounters and Music Disc) — ONECinematicStudio
    https://pixabay.com/music/adventure-the-knights-of-obsidian-epic-dark-medieval-march-amp-combat-music-531985/
The Forgotten Kingdom (Shores of the Lost) — ONECinematicStudio
    https://pixabay.com/music/orchestral-the-forgotten-kingdom-melancholic-amp-grand-ancient-ruins-music-529059/
Shadow of the Forsaken (Asphodel Meadows) — ONECinematicStudio
    https://pixabay.com/music/orchestral-shadow-of-the-forsaken-dark-gothic-fantasy-music-529037/
Whisper of the Willows (Fields of Mourning) — ONECinematicStudio
    https://pixabay.com/music/orchestral-whisper-of-the-willows-ethereal-celtic-fantasy-orchestral-music-529092/
The Iron Gate (Tartarus) — ONECinematicStudio
    https://pixabay.com/music/adventure-the-iron-gate-epic-imperial-amp-siege-orchestral-music-531980/
The Eternal Compass (Elysium) — ONECinematicStudio
    https://pixabay.com/music/orchestral-the-eternal-compass-epic-cinematic-radio-amp-ambient-journey-529043/
The Jungle Citadel (Reunion / Realm of the Cosmic) — ONECinematicStudio
    https://pixabay.com/music/orchestral-the-jungle-citadel-epic-tribal-amp-adventure-music-529077/

Music credited to its respective original creators.

Source: Pixabay
License: Pixabay Content License

These tracks are included as part of the Temple of the Axolotl Minecraft mod. The original music remains the property of its respective rights holders and is not covered by the mod's All Rights Reserved copyright notice.

Please do not extract or redistribute the music as standalone audio files.

If any original creator or rights holder has concerns about the inclusion or attribution of their work, please reach out through the official Temple of the Axolotl GitHub repository. I am happy to discuss the matter and make appropriate corrections.

Thank you to the talented artists whose music helps bring the cosmic seas to life! 💙


---

# Appendix G — CU-21 original README (verbatim; historical installation)

# V34 — Starry Seas Native Hotfix (CU-21)
Apply on top of Charon Underworld Repair 02. No world reset required.

1. Extract into the project root (merge src).
2. **Run REMOVE_LEGACY_STARRY_SEAS.cmd from the project root.** Overlay extraction cannot delete the old shader files. The script removes only the three old translucent shader overrides and two retired mixin classes. Alternatively delete the five exact files listed in the script manually.
3. Run `gradlew clean compileJava` (Windows: `gradlew.bat clean compileJava`) and launch. A clean build is important so old shader resources are not retained in build output.
4. Toggle via Field Guide > Accessibility > Celestial Waters, or `/tota accessibility celestialwaters enable` / `disable` (also `true` / `false` / `status`). The setting selects an optional built-in resource pack and reloads client resources. Existing preference is migrated once, new clients default to enabled; Minecraft saves the selection in options.txt. Other resource packs remain selected.

## Changes
- Direct deprecated Mob.finalizeSpawn call replaced by NeoForge EventHooks.finalizeMobSpawn (same spawn parameters; event hooks retained).
- Native 64-frame RGBA still and flow sprites, 64x64 and 128x128 respectively; 2 ticks/frame, interpolated, periodic animation. Procedural bioluminescent highlights and wave fronts. Native biome tint and lightmap still apply. No real emission or geometric waves.
- Starry Seas pack affects only vanilla water still and flow sprites. Existing custom fluid textures, water overlay sprite, armor/limbo shaders and physics are untouched. Removed extra vanilla-water sparkle particle loop; preserved Styx particle effect.
- Removed old ordinary-water custom fog dependency. Existing Abyss depth fog and pressure-specific exceptions remain independent; Celestial Skies controls its sky pass and previous End atmosphere rule separately.

## Retest
- [ ] Compile: no finalizeSpawn warning, no new errors.
- [ ] Toggle on/off via Field Guide and commands; resource reload completes, original water returns when no other pack overrides it.
- [ ] Restart with each setting; selection persists. Manually toggle via Options > Resource Packs and verify guide status.
- [ ] Check still/flowing/waterlogged water, surface and underwater, several biome tints, day/night.
- [ ] Check native boats and chest boats on ordinary water. Styx masking is separate CU-19, not guaranteed fixed here.
- [ ] Check Styx, Ambrosia and other custom fluids unchanged.
- [ ] Check skies independently, Abyss depth fog, glass/other translucent blocks, Vulkan and normal rendering.
- [ ] Verify spectral mob spawning still initializes native variants/equipment and obeys existing limits.

Source-only patch: Java syntax and resource format checked, no Gradle build or in-game rendering available in this environment. Other Repair 02 items retain their existing status. Native textures can tile visibly at long distances and cannot reproduce shader-based world-space glints, true glow, or the old Abyss surface-only opacity override. Third-party resource packs may supersede water textures. No other gameplay changes intended.
