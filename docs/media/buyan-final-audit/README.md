Native Minecraft 1.21.1 / NeoForge client framebuffer captures, source 6b0e86ce223ac2f0d8430be57411d032270b3b2a.

Evidence: https://github.com/Deserag/slavic-myths/actions/runs/49008557401

No desktop automation or system input. Four real NeoForge client input events reached registered server payload handlers. Both separate native client JVMs used the same disposable saved world. visual-lifecycle-result.json is the actual checked result; visual-checkpoint.json contains the first client baseline.

The purple head band is the test player skin; the equipped crown has no player renderer. Third-person healing and blessing frames show actual particles. Static PNGs do not establish absence of transient flicker on every graphics driver.


> 2026-12-15: original captured frames are archived at the immutable source snapshot [4ab60e5](https://github.com/Deserag/slavic-myths/tree/4ab60e53cb48388347aa67f8bd339b323f3d0ca9/docs/media/buyan-final-audit). Result JSON/text and scope limitations remain in main; this historical capture is not new QA.
