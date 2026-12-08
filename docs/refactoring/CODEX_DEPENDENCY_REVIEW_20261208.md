# Codex dependency review, 2026-12-08

Baseline: 749c007974a9e444cbf246c355ff700e17addf55 on main. Working tree was clean before fast-forward. No manual build, test, or Minecraft run.

Read-only `architecture_inventory.py --root src/main/java` found 2,601 Java sources, 1,114 heuristic cross-module edges and one large SCC containing combat, content, rpg, industry, brewing, storage, item, equipment and client. This coarse top-level SCC does not identify a safe local rewrite by itself. Running the inventory at repository root also counts nested work copies, so use the source root.

`CombatTargeting.controlResistant` directly queries `ClassControl.resistant` and `RareRuneRuntime.IMMUNE`. `ClassXpService` and `ClassUltimateRuntime` call CombatTargeting; RareRuneRuntime uses combat damage sources. The combat/RPG/rune cycle is therefore concrete. ClassControl owns class-specific resistance and its existing tag, while RareRuneRuntime owns the rune immunity tag. Moving either rule into CombatTargeting would transfer ownership and risk precedence or public contracts. A narrow common resistance contract needs coordinated review of all callers and registry loading before an implementation change.

Other cross-owner edges remain: weapon projectile and skill execution call CombatTargeting; rune runtime calls RPG state/network and combat damage sources; production and storage modules participate in the large SCC. The inventory is lexical and cannot prove runtime class loading, mixins, reflection or event registration safety. No balance, IDs, save formats, packets or APIs changed in this review.

Resource finding: `winter_armor_ingot.json` referenced absent `textures/item/winter_steel_ingot.png`; the existing `winter_steel_ingot.json` is an approved native 3D model whose textures are Minecraft resources. The tempered ingot now inherits that existing model. Its recipe, item ID and the 3D model itself remain unchanged. Automatic CI result at this checkpoint is pending.

## Follow-up boundary slice

The rune immunity tag is now declared in the shared combat policy under the same `slavicmyths:rune_death_immune` entity-type ID. `RareRuneRuntime.IMMUNE` remains a public alias to the same `TagKey`, preserving callers and tag data. `CombatTargeting.controlResistant` keeps the original short-circuit order but no longer loads `RareRuneRuntime` to query that tag. The direct CombatTargeting-to-rune-runtime source edge is removed. CombatTargeting-to-ClassControl and the wider combat/content/RPG SCC remain; this is not a global acyclicity claim. No manual build or tests run; automatic CI pending.
