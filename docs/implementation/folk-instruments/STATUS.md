# Folk instruments — first implementation
Six approved concepts: gusli, balalaika, domra, gudok, svirel, tambourine. The original magical gusli and boss trophy remain independent.
- Six new craftable registry items, creative catalog entries, ru/en names and shaped recipes.
- Six actual 16x16 pixel textures bound to six cuboid models, plus separate gudok bow geometry. Inventory uses the baked 3D geometry with GUI transform, not a separate flat sprite.
- Six original synthesized, mono 12 kHz Vorbis note samples, 0.25 s each, individually registered. Three short modal/rhythm phrases loop while RMB is held; Shift+RMB cycles phrase. These are short note sequences, not three finished 20–40 s recordings. The old magical gusli keeps its original loop and mob pacification.
- Server broadcasts spatial note events; no persistent loop for new instruments. Require main hand and empty offhand. Two-hand carry and playing poses, mirrored by dominant hand; separate gudok bow.
- No new boss or combat balance changes.
- Build, actual client rendering, audio audition and multiplayer tests are NOT yet verified. Do not mark this patch fully complete before those checks. Ensemble synchronization and the remaining six instruments are out of this first implementation.

## Follow-up — sound identity and third-person flute
- Replaced four note samples with 16 kHz mono Vorbis: gusli resonant pluck, balalaika multi-string dry strum, domra picked tremolo, gudok sustained bowed timbre. Each has three independent original phrases and differentiated timing/dynamics. Svirel and tambourine audio unchanged. No existing song was used. Synthetic approximations, not live recordings.
- Svirel in third person: mouthpiece uses the actual head-part transform and the same axis as two calculated grip targets. Head look is limited only visually while carrying the flute; first-person rendering unchanged. Other models/poses untouched.
- Static asset and source checks only. Gradle and client verification still pending; the user must be able to check mouth/hand contact with both skins, handedness, crouch and movement, plus listen to all three tunes per instrument.
