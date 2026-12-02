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

