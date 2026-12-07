# Entity combat contracts — first family comparison

Source snapshot 7e7d23d5d043e049bcb38e2884be213f920337c5. Values from production
attribute builders and rules, not an instruction to rebalance. Damage below is base
attribute, not every skill's raw damage. HP and internal attributes are not interchangeable.

| Entity | HP / internal base | Damage | Armor / toughness | Speed / follow | Phase rules |
| --- | --- | --- | --- | --- | --- | --- |
| Hala | 800 / 800 | 14 | 14 / 5 | .23 / 64 | ratio > .70, > .35 |
| Indrik | 1100 / 1024 | 18 | 16 / 6 | .25 / 64 | same ratio |
| Lamya | 2000 / 1024 | 32 | 20 / 8 | .29 / 64 | same ratio, seenPhase transition state |
| Sand King | 800 / 800 | 12 | 14 / 8 | .27 / 48 | ratio <= .35, <= .70; synced |
| Aspid | 2200 + 200 per extra participant (1–6) / uncapped | 32 | 20 / 8 initially | .26 ground, .75 initial flight / 96 | cross multiply at 70/30%, monotonic |
| Great Poloz | 3000 fixed max override | 26 | not explicitly set in builder | .23 land, .18 water / 80 | absolute 2100/900 HP, monotonic in entity |

All six explicitly add knockback resistance 1. Aspid also adds step height 1.
Do not collapse different health systems: Indrik/Lamya convert raw damage before
super.hurt, Aspid uncaps attribute modifiers, Poloz overrides getMaxHealth. Hala,
Indrik, Lamya, Sand King restore legacy armor base only on exact old value
(16->14, 18->16, 28->20, 20->14 respectively).

## Damage order boundaries

- Hala: part group multiplier head 1.15, wings .75, staff .5, otherwise 1, then parent hurt.
- Indrik: active part only, head 1.15; underground .6 then internalDamage(amount,max)
  = amount * max / 1100; native hurt follows.
- Lamya: head part 1.1 then amount * max / 2000; successful head hit adds raw
  part damage pressure on server; threshold 110 starts stun 100.
- Sand King: amount * part multiplier * (projectile ? .8F : 1F) before super.hurt.
- Aspid: reject dead, nonpositive/nonfinite and invulnerable (including IN_WALL).
  Server credits eligible participant, scales maximum and health, then native hurt with
  cooling multiplier 1.25; rollback new participant and health when hit rejected.
- Poloz: reject client/dead/nonfinite/nonpositive/ally, fire/fall or absent source position;
  attacker/direct UUID + 6-tick hit gate and projectile dedup before ordinary mob cap
  (4 per hit, 12 per 20-tick window). Clear invulnerability time, native hurt,
  then credit participants and update phase only after accepted hit.
  Existing immunity, dedup mutation order and reward credit are not touched.

## Threat family policies (BossThreat)

| Concern | LivingThreatBoss path | Player-only fallback |
| --- | --- | --- |
| Ledger | weak encounter keys, UUID entries | same |
| Decay | score * pow(.5,max(0,now-last)/160D), last=now | same |
| Damage credit | post damage, projectile *1.5, cap 100000 | post damage, owner affiliation, cap 100000 |
| Acquisition | adapter.canPursue/validThreatTarget/acceptThreatTarget | boss tag/mode, IceQueen participant, player validity, 48-block distance |
| Proximity credit | none | current player within 6 blocks and visible: 5 blocking, otherwise 2 |
| Re-evaluation | every 10 ticks if current valid; otherwise immediately | every 10 ticks with current player |
| Expiry | age >400 or invalid living attacker | age >400 or invalid player |
| Switch lock | <60 ticks while current valid | <60 ticks |
| Alternative | age <=120, score >=4, exclude current; LOS if keeping current | age <=120, outside 6 blocks, LOS, exclude current |
| Diversion | current valid, >=240 ticks, alternate exists | >=240 ticks, alternate score >=12 |
| Normal switch | highest > max(4,baseline*1.3+2) | highest > max(12,baseline*1.3+5) |
| Side effects | switch/diversion timestamps after adapter accepts | diversion timestamp before setTarget; event HIGH can keep focus |
| Attack lock | explicit adapter before swing/legacy dispatch | fallback swing/legacy boss actions |

The two paths deliberately differ in target validity, decay scheduling, ties,
LOS, clock update order and callback acceptance. Preserve strict comparisons and
HashMap iteration, short-circuit evaluation, priorities, and weak-key lifecycle.
Hala/Indrik use <=96-block pursuit and <=80-block home range; Hala adds temple
ownership. Lamya uses <64 and <48 with oasis permission, accepts canPursue;
Sand King excludes removed entities, has distinct acquisition and alert behavior.
Do not replace all adapters with one implementation.

## Next slice

BossThreatScoring is a package-local pure helper staged without callers until the
previous clean build is confirmed. Five methods preserve the original numeric
expressions, including float-to-double promotion and NaN/signed-zero/overflow.
The isolated Java 21 differential fixture passed 801914 assertions; no gameplay,
event wiring, encounter mutation or persistence changed. Next wire only scoring
expressions into BossThreat and compare exact source restoration against baseline.
Afterward consider ledger state extraction, then family-specific selection policy.
