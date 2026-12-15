# Weapon visual audit: incomplete checkpoint

Baseline discovery: 198 catalog IDs plus the copper crown accessory, not a current registry acceptance count. Two broad 1592-frame passes were triage only; the early pass included dark, unsettled or invalid side views. Later per-batch captures corrected those test conditions. Individual batch-01.json through batch-10.json record scope and evidence paths.

Batches 1-10 cover the first 100 catalog entries for initial idle/hand/side inspection. Production orientation corrections were committed and pushed, including named staff/sword forms and Ilya shield. Corrected items received targeted real-client retests. This does not mean complete acceptance of 100 weapons: full skills, projectile flight, slim models, movement, FOV variants and some animation/transform transitions remain open. The remaining catalog batches have not been completed.

Tools: tools/full-weapon-visual.init.gradle, tools/full-weapon-visual/FullWeaponVisualProbe.java and inventory.py. The development source set is opt-in and does not ship in the production mod. It creates fresh disposable worlds, uses volume 10%, and does not send OS mouse or keyboard input. Runtime enumeration derives from WeaponDefinitionCatalog. Ring and queen forms are additional rendering cases, not extra registered IDs.

Run example (PowerShell):

    .\gradlew.bat -I tools/full-weapon-visual.init.gradle '-PweaponVisualIds=colony_scepter' '-PweaponVisualOutput=build/visual-qa/weapons/retest' runClient

Default scene duration is 60 client ticks; crossbow checks hold and release use, then assert charged state. A completion marker records capture completion, not visual acceptance. Inspect stdout for failures: caught probe errors can stop the client while Gradle itself still succeeds. Framebuffer recovery uses development mapping field names and must be revalidated if Minecraft mappings change. Always validate image dimensions and content.

Large captures, contact sheets and draft generated manifests are local under build/visual-qa/. Original legacy captures were moved there without deletion. Commit concise batch reports and source tools only. inventory.py emits its generated inventory under build/visual-qa/weapons/inventory and does not grant visual PASS from screenshot existence.
