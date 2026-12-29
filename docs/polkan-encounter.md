# Polkan — savanna tier 7

- Death budgets and in-place recovery (owner update): [regional boss attempts](regional-boss-attempts.md). Solo: four deaths; party: six pooled deaths. Recovery never creates another Polkan.

- 1400 HP, 18 armor, 6 toughness, 90% knockback resistance. Leader-only bossbar.
- Neutral roaming encounter: 8 persistent guards (50 HP each); no attack on mere approach. Retaliation against actual aggressors only.
- Phases: >70%, 35–70%, <=35% or six guard losses. Last phase +20% damage, +15% navigation speed and 25% shorter ordinary cooldowns.
- Thrust 26, sweep 32, charge 40, bow 16, triple volley 3×16, rune arrow 24, returning spear up to 3×34, stomp 30, kick 24. Damage before protection.
- Throw series cooldown 40 seconds; projectile cannot damage on return or be picked up.
- Future rewards: leader kill plus participant credit, not forced extermination of the herd. Boss spear, bow and armor remain unimplemented as player rewards.
- Test checklist: natural spawn/egg success and failure, 1400 real HP on spawn/save/load, neutral approach, multiple attackers, no friendly fire, three throws with return, terrain collision, guard persistence and release, phase thresholds, movement speed measured on flat ground vs vanilla sprint, renderer/hand attachment, no rewards. Run Java 21 build and in-game verification before release.
