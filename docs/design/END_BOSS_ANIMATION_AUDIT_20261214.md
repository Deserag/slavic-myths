# End boss animation follow-up

Scope: five latest revised bosses on main. Preserve approved mesh, registration and combat rules.

- Mor: 14 non-idle tracks (13 abilities and death), actual server ticks, smooth interpolation, six-leg gait, independent jaws, graft and tail. Split fragment rendering targets server orbit positions with smooth attachment/release. Death collapses instead of sinking 2.7 blocks into ground. 64 nodes retained.
- Sirin: strike pulses use existing hits(tick), including repeat attacks. Wings follow strike pulses, dives ramp in/out.
- Architect: independent stances and timed gestures; wings react on shot tick, weapon orbit untouched.
- Magister: sustained casts and periodic recoil aligned to windup and pulse intervals, rift release.
- Mentor: existing 26 authored tracks retained; carry stance now breathes gently; existing attack choreography retained. Native visual verification still needed.
- Offline sampling: 4150 quarter-tick Mor pose samples, 14 unique tracks, all named joints exist and offsets finite. No claim about collisions, foot sliding, FPS or native rendering.
- No server changes. Gradle/native client not run here.

Grounding follow-up: sampled mesh vertex positions for all 93 authored keyframes; corrected downward tail pitch where it crossed the floor relative to the paws. Worst remaining authored-pose vertex offset below lowest paw: -5.10 model pixels. Runtime planted-foot floor compensation; fully detached fragments exempt. Existing geometry verifier now invokes animation validator. No claim of continuous collision-free motion.

Death follow-up: six legs splay and fold outward, heads drop independently, jaws close during the collapse. Floor compensation includes mouth/tail and, at death, the entire collapsed mesh. The contact calculation excludes split fragments. The earlier authored-pose mouth offset is covered by the additional support points, not by deleting the belly mouth.

Final attachment review: Sirin and Architect torso rotations now carry shoulder and hip pivots, and Architect jacket/sleeves/trousers are copied from the modified pose. Mor SHED now has a distinct recoil at each of its six actual pulse ticks. The authored track count remains 14; keyframe count is 95.

Split correction: individual bite, leg strike and tail whip at the six server fragment impact ticks 55, 64, 73, 82, 91 and 100. The fragment attack keyframes add windup, impact and recovery to the orbit pose. Total 113 authored poses.
