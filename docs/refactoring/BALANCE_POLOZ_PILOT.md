# Balance source inventory — pilot 01: Great Poloz
Baseline: 094c9a2 / 2026-12-05. Registry ID: slavicmyths:great_poloz (unchanged).
Source of truth for migrated parameters: org.slavicmyths.poloz.PolozRules. Static bootstrap values remain Java constants until a safe registry/reload lifecycle exists.

| Parameter | Value / units | Before | Consumer after |
|---|---|---|---|
| Max HP | 3000 HP | constructor, attributes, getMaxHealth, bossbar denominator | PolozRules.MAX_HEALTH |
| Base damage | 26 HP | attributes + PolozRules.damage literal | PolozRules.BASE_DAMAGE |
| Land movement | 0.23 | attributes + runtime movement | PolozRules.BASE_MOVEMENT_SPEED |
| Water movement | 0.18 | runtime movement | PolozRules.WATER_MOVEMENT_SPEED |
| Knockback resistance | 1 | attributes | PolozRules.KNOCKBACK_RESISTANCE |
| Follow range | 80 blocks | attributes | PolozRules.FOLLOW_RANGE |
| Phase thresholds | 2100 / 900 HP (inclusive) | PolozRules.phase | same rule, named constants |
| Phase movement multiplier | 1 / 1.1 / 1.2 | GreatPoloz.aiStep | PolozRules.movementSpeed |
| Skill cooldowns | unchanged ticks by skill and phase | PolozRules.cooldown allocated arrays | private static tables |
| Attack multipliers | unchanged float | PolozRules.damage | unchanged calculation, shared base |

Phase test HP values (2700/1500/600), attack selection, recovery, collision, NBT, rewards and combat mechanics outside this slice intentionally not changed. Values in historical specs or other modules are not assumed equivalent. No datapack loading introduced here; a reloadable schema, validation and server/client sync require a separate design. This is a pilot, not a complete global balance matrix.
