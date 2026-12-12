# Buyan final survival quest

Implemented in the main branch: nine existing marine victory tokens and seals, one-time per-player survival hand-in, shared temple construction, return stone, crown and support staff. Creative-only placeholder hand-in removed. Administrative temple generation does not grant player rewards.

## Rewards
- sea_lord_crown: head Curio, +15% maximum health and received healing, +20% swimming speed, +10% damage to aquatic enemies, underwater breathing/vision, protection against depth pressure and the Dead Sea curse. No body model.
- seven_seas_staff: LMB healing 8 HP / 15s, RMB water prison 20 blocks / 5s (2s susceptible bosses) / 25s, Shift+LMB slowing tide 15 by 8 / 8s / 20s, Shift+RMB allied healing aura radius 8 / 15s / 45s. Aura boosts received healing by 30% and heals 1 HP per 3s. No damage. Healing cooldowns share the existing healing staff ledger. Crown and aura healing bonuses add together.
- Return stone travels to Buyan; gate goes to current respawn point. Legacy stone claims retain their stone and receive remaining rewards upon full hand-in.

## Verification
Static asset checks and offline catalog expectations are included. Actual NeoForge compilation, in-game appearance, combat interactions and multiplayer persistence must be verified; no runtime validation is implied by these source changes.
