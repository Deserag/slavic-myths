# Weapon cooldown ledger map — source inventory for next migration
Verified snapshot: ecee0a54b543cc7ff044cb8d3f0856ce8e6ce077 (2026-12-05). This is a read-only first-pass inventory of actual HUD readers and inspected production writers, not a new game balance specification. Do not silently normalize clocks, slot numbers, scopes, names or stored key values. All deadlines remain game ticks.

## HUD measurements
WeaponSkillHud.java builds the skill list with 170 static skills.add() call sites and 122 tag.getLong() occurrences in the 339-line selection block (including already migrated definitions and composite reads). These are source occurrences, not the number of registered abilities. Some rows read vanilla cooldown percent, mode flags, or remote views; not all are cooldown deadlines.

## Verified ledger families
| Protocol / HUD read | Authoritative source and clock | Writer / reader ownership |
|---|---|---|
| LegendaryExtraReady_<icon> | PathData.data(player); player.level().getGameTime() | LegendaryExtraSkills; shared LegendaryAbilityCatalog; item CustomData mirror |
| SlavicSkillReady_<weapon>_normal/_shift | PathData.data(player); player.level().getGameTime() | IndependentWeaponCooldowns; shared IndependentCooldownState; aliases for Lomeya offhand and both healing staffs; extra harpoon key is separate |
| CD_desert_<weapon>_<slot> | PathData.data(player); server.overworld().getGameTime() | DesertWeaponItem, MirageBowItem; DesertWeaponSpec. Mirage slot 1 = Shift+LMB, 2 = Shift+RMB, not generic action IDs. Hala uses independent ledger |
| SteppeCD_<kind.id>_<Action.id()> | Player.getPersistentData() directly; server.overworld().getGameTime() | savanna/SteppeWeaponSkills: key, ready, commit and syncHud; savanna/SteppeWeapons owns split/poison state. Delayed action task scheduling uses serverLevel time, distinct purpose |
| CD_winter_<Kind.name()>_<action> | PathData.data(player); overworld time | winter/WinterMeleeItem |
| CD_winter_captain_/hammers_ + action | PathData.data(player); overworld time for readiness and commit | winter/WinterPairItem |
| CD_winter_staff_/spear_/silence_/mode | PathData.data(player); overworld time | winter/WinterLegendItem; mode flag on stack; do not merge forms |
| CD_winter_bow_/crossbow_ keys | PathData.data(player); overworld time | winter/WinterRanged; also stack charge state / special ready fields; WinterSkillSync mirrors CD_winter_* and Kalin keys |
| BadlandsCD_<kind.id>_<slot> | PathData.data(player); overworld time | badlands/rewards/BadlandsCombat, BadlandsWeapons.Kind; HUD bow/crossbow rows also use vanilla cooldown |
| MarineWeapon_staffShot/bubble/vortex/wave/slam/anchor | Player.getPersistentData(); serverLevel time | marine/MarineWeaponAbilities; separate state for delayed anchor impact/bubble/vortex; sync to held stack |
| MarineHarpoonReady + MarineHarpoonHits | Player.getPersistentData(); serverLevel time, set at successful tether impact | marine/MarineHarpoons, IndependentWeaponCooldowns mirror. HUD takes maximum of independent and impact cooldown; preserve hit counter |
| MarineGuardReady | Stack mirror; exact authoritative shield trigger to finish auditing | marine/ZhelvaShield; independent offhand HUD row |
| MorStaff25_bolt/flock/area | Player.getPersistentData(); serverLevel time | morovoy/MorovoyStaff; stack mode and key sync; switch action displays 0 |
| GneteyaSkillSlamReady/FractureReady/SentenceReady | PathData.data(player); player level time | sisters/GneteyaGreatHammer; client guard also reads item mirror |
| NetherHudReady + slavicmyths_skill_<id> | PathData.data(player).NetherSkills compound + item key; overworld time; readyAt is maximum | nethersmithing/NetherSkills. HUD takes maximum; shadow knife also independent ledger |
| KalinWaveReady/KalinSummonReady/KalinThrustReady | WinterSkillSync mirrors PathData data; exact writer to locate in next audit | HUD trophy_kalin_sabre; separate passive row |
| SlavicNineMorDomeReady | ninemor/NineMorRewardAbilities writes item mirror; serverLevel time on activation | NineMorRewardAbilities; exact readiness/storage path to finish reviewing |
| FrostClient.skillRemaining / NightClient.skillRemaining | Remote view deadline minus synchronized server Now plus elapsed client ticks | FrostClient, NightClient; not raw item-NBT ledgers |
| VANILLA sentinel (Long.MIN_VALUE) / zero | player.getCooldowns().getCooldownPercent or always-ready/mode presentation | HUD/native bow, crossbow, ordinary passives and other items |

PathData.data stores under player persisted NBT via RpgNbt.player; it is not equivalent to direct getPersistentData. HUD generally subtracts current client world getGameTime() from mirrored deadlines, while several writers use overworld time; do not change clock semantics during structural migration. Clock migration, if needed, requires separate dimension-change/relog tests and owner acceptance.

## Migration order (next large slice)
1. Steppe: inspect all Kind IDs, intercepts/dispatch and HUD mode-specific rows; introduce pure shared ledger/key contract and data-driven HUD metadata; preserve native bow/crossbow behavior and SteppeSplit/SteppePoison. Verify slot mapping 0/1/2/3, exact old keys, special aliases, icon IDs, server overwrite/expiry and no duplicate vanilla action.
2. Winter: extract distinct key policies and preserve mode, charge, paired slots, Kalin mirroring and old item NBT. Migrate family-by-family; do not assume rank implies action support.
3. Marine, Morovoy and Gneteya: preserve impact-start/remote view/alternate semantics, resource costs and client guards. Keep composite deadline policies explicit.
4. Badlands and Nether: preserve vanilla/native clocks, mode/heat flags and max(player,stack) rules. Add shared deadline reader only where semantics are actually identical.
5. Remaining remote views and vanilla readiness: separate data types for deadline, vanilla, mode/passive and synced-view; avoid encoding all readiness as a single number.

Acceptance for each family: static baseline of exact slot/key/icon values, source-equivalence checks, Java 21 clean build, offline NBT and action tests; actual GameTests/dedicated/multiplayer when authorized. Never replace a live ledger with another simply because its keys look similar.

## Winter handoff (inspected at 9098d53)
13 winter registry paths in HUD: seven WinterMeleeItem kinds (SWORD, AXE, MACE, HALBERD, SCYTHE, BLADES, CLAWS), two pairs (ice_captain_axes, snow_wanderer_hammers), two WinterLegendItem variants (absolute_silence_sword, ice_queen_spear_staff), two WinterRanged types (winter_hunt_bow, ice_crossbow). Do not combine queen spear/staff deadlines; WinterStaffMode controls LMB interception, and RMB is a separate CD_winter_mode deadline. Crossbow Shift+RMB uses crossbow_charge; Shift+LMB uses crossbow_fire; WinterCharged and WinterChargeReady remain distinct stack state. Both native ranged HUD draw/load rows intentionally display zero, not the VANILLA sentinel used by steppe. WinterPairItem stores cooldowns in PathData with overworld time, but spinning tasks use serverLevel time. WinterSkillSync copies and removes all matching CD_winter_* and Kalin keys from held stack, including unrelated family keys; preserve cleanup behavior until targeted tests prove equivalence. KalinSabreCombo.Sabre uses PathData and serverLevel time (R 140, Shift+R 240, Shift+L 160 ticks); separate sync also exists. Preserve this distinction and do not silently eliminate either sync owner before reviewing event timing. Migrate with exact input/slot/key baseline, mode fixture and sync stale-key tests.

## Winter first migration (after integration at 1b362b8)
Pure WinterWeaponSpec owns 14 registry paths (13 winter items plus Kalin sabre), 35 baseline slot rows including both queen modes, input acceptance and legacy deadline keys. WinterWeaponState owns three mode/charge keys, prefix and Kalin keys. Server writers and HUD use the same contract. Existing clocks, unknown-prefix sync, stale-key removal, direct Kalin mirroring, accessory cooldown modifiers, native draw/load zero HUD state and skill ordering preserved. Offline fixture tests exact former HUD keys/icons/order and accepted inputs. Four bilingual weapon tooltip literals migrated from JVM default locale to game language resources; values unchanged. No tuning/cooldown changes, no runtime clock migration. CI pending.
