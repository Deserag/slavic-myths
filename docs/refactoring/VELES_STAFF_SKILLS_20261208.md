# Veles staff follow-up, 2026-12-08

The steppe staff has two implemented summon actions: forest on right click and jackal/hyena on Shift+left click. Shift+right click is explicitly reserved; no flying summon exists. The older document's three slots describe weapon slots, not three implemented actions.

Previously both actions read and wrote the same player-persisted `SlavicGuardianReady` deadline and the steppe item cooldown blocked both. The new server path retains `SlavicGuardianReady` for forest, introduces `SlavicSteppeGuardianReady` for steppe, and honors an unexpired legacy shared deadline before the first post-migration success. The split marker is stored in the same persisted player compound. The steppe item's vanilla cooldown is no longer applied; the ordinary staff retains it. Damage, summon choices/counts, lifetime, enhancement chance and cooldown duration remain unchanged.

The HUD catalog now lists both implemented actions. It uses the approved forest-guardian icon for both until separate steppe art is approved; the client HUD has no synchronized player deadline for these actions, so these slots show native availability rather than numeric independent timers. Do not infer a third active summon from the reserved tooltip. Manual build, tests and Minecraft were not run by this work; automatic CI and in-game acceptance remain pending.
