# End boss animation follow-up

Scope: five latest revised bosses on main. Preserve approved mesh, registration and combat rules.

- Mor: 14 non-idle tracks (13 abilities and death), actual server ticks, smooth interpolation, six-leg gait, independent jaws, graft and tail. Split fragment rendering targets server orbit positions with smooth attachment/release. Death collapses instead of sinking 2.7 blocks into ground. 64 nodes retained.
- Sirin: strike pulses use existing hits(tick), including repeat attacks. Wings follow strike pulses, dives ramp in/out.
- Architect: independent stances and timed gestures; wings react on shot tick, weapon orbit untouched.
- Magister: sustained casts and periodic recoil aligned to windup and pulse intervals, rift release.
- Mentor: existing 26 authored tracks retained; no redesign justified by source inspection. Native visual verification still needed.
- Offline sampling: 4150 quarter-tick Mor pose samples, 14 unique tracks, all named joints exist and offsets finite. No claim about collisions, foot sliding, FPS or native rendering.
- No server changes. Gradle/native client not run here.
