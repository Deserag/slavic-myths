# Special weapon skill visual QA

Isolated actual integrated client and server, not a synthetic renderer. The fixture injects key presses into Minecraft's normal KeyMapping queue (not a physical desktop mouse). It does not call weapon skills or send the custom weapon packet directly. Normal client router and server validation must accept the key combination. The server independently confirms the exact effect and committed cooldown, and actual rendered PNGs are recorded.

Initial six scenes: End sphere choir LMB (Resistance II), RMB (remove preinstalled Weakness), Shift+LMB (Speed II), Shift+RMB (Strength II); living star chalice LMB (8->20 HP); Skarapeya blade Shift+RMB (combined -> split). Per scene two pre-frames, 20 consecutive client-tick frames across first/front third-person, two post-frames, one server receipt. 144 total. Switch cameras during the single cast; this is not two identical casts seen at the same tick. The blade additionally requires split state synchronized to the client. No direct pixel proof of particle or mesh quality; art review required. Other special animations, chain motion, movement and actual multiplayer mouse inputs remain separate work.

CI: .github/workflows/qa-weapon-skill-visual.yml. Evidence in GitHub artifact, no test worlds or images committed. No production changes.
