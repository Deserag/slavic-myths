# Clay Ivanushka animation smoothing
- Continuous shape-preserving cubic interpolation between authored key poses, with finite sub-frame sampling independent of rendering FPS.
- Six-tick crossfade from the actual outgoing joint pose, synchronized on action changes including interruption and death.
- Client playback advances locally with bounded correction toward the server action age, avoiding backward jumps when AGE packets arrive unevenly. Server collision pose still uses authoritative time. Attack contact poses are remapped to the original locked release tick; damage, cooldowns and health are unchanged.
- Smooth idle/walk blending and bounded turning before attacks.
- Renderer and hitboxes share precomputed rigid group transforms; no trigonometry per cuboid vertex. 251 approved cuboids unchanged.
- Offline regression checks: 240 Hz continuity, contact synchronization, monotonic playback, affine parity, crossfade endpoints. In-game visual verification is still required.
