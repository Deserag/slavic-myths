# CLASS-REWORK-01 — proposal for owner review

Status: design proposal only. No class, weapon, armor, rune or boss balance values changed. Source: current `ClassDefinitions`, `ClassBalance`, `ClassUltimates`, `ClassControl` and [entity combat contracts](ENTITY_COMBAT_CONTRACT_MAP.md) on main. The boss comparison is a planning frame, not measured in-game DPS.

## Current class constraints

| Role | Current strengths | Limiting boss interaction |
| --- | --- | --- |
| Druzhinnik | Melee burst, shield ram, knockback resistance and personal defense | Short ranges (roughly 2–3.5 blocks); shield ram requires a shield, many high-HP bosses resist hard control. |
| Vedun | Ward, cleanse, signs, debuffs and group support | Base ward is 4/6/8 absorption; large bosses are control-resistant and convert root to a shorter slow. |
| Razboinik | Dash, marking, ranged focus and escape | Key damage windows rely on a marked target or first hit; long boss phases and armor dilute the benefit while the class has little direct group protection. |

Current cooldowns are long relative to short punish windows: rank-three ward 400 ticks, slumber 360, smoke 420, aerial strike 360, and keen eye 220. Class ultimates are defined separately with 80–150 second base cooldowns. These are definition values; equipment modifiers and effective windows must be measured before final tuning.

## Boss-stage matrix for balancing

| Stage/example | Effective HP / internal base | Armor and interaction | Class design question |
| --- | --- | --- | --- |
| Hala / Sand King | 800 / 800 | 14 armor, multipart/phase rules | Can each role contribute to a phase window without relying on hard root? |
| Indrik | 1100 / 1024 | 16 armor, underground reduction and part gating | Do mobility and support remain useful while the target is temporarily inaccessible? |
| Lamya | 2000 / 1024 | 20 armor, part multipliers and phase transitions | Can sustained class value survive a long fight without one passive dominating? |
| Aspid | 2200 + 200 per extra participant | 20 initial armor, flight and multiplayer scaling | Are ranged access, group protection and cooldown cadence viable in solo and party play? |
| Great Poloz | 3000 fixed effective max | Per-hit and per-window damage caps, source gating | Do bonus hits and burst respect caps and still provide class utility? |

Use effective health, armor, immunities, part multipliers and phase availability separately. These values do not imply a DPS target: weapon tier, movement, player armor, boss scripts and party size must be fixed in a comparable scenario first.

## Proposed class directions

1. **Druzhinnik:** prioritize a predictable defensive response to one boss attack and a reliable short punish after a successful block or gap close. Improve uptime through a class-specific recovery rule rather than a blanket damage multiplier. Keep shield play distinct from weapon skills.
2. **Vedun:** make the ward and cleanse meaningful against boss burst and status effects in solo and party play. Convert resisted hard control into a visible short debuff or vulnerability window with explicit boss immunity handling; do not extend root locks on bosses.
3. **Razboinik:** let mark and escape cycles create repeatable ranged or melee windows across long phases. Reward position and target selection, with a limited party benefit, rather than only increasing first-hit damage.

The next design gate is an owner-approved target table for each class at levels 1, 10, 25 and 40: sustained and burst damage, prevented damage/healing, mobility uptime, control window, resource costs and cooldowns, in solo and 2–4-player fights. Include at least the five boss-stage examples above and ordinary mobs. After that approval, change `ClassDefinitions`/`ClassBalance` and execution together, then verify existing characters, saved NBT, keys, HUD, network protocol and multiplayer. No numerical implementation is authorized yet.
