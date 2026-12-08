package org.slavicmyths.client;

import net.minecraft.client.Minecraft;

/** Bayun's loaded-cat song ownership; the dialogue/charm subscriber retains event order. */
final class BayunAudioController {
    private static final java.util.Map<java.util.UUID,BayunSong> songs=new java.util.HashMap<>();

    private BayunAudioController() {}

    static void clear() { songs.clear(); }

    static void tick(Minecraft mc) {
        songs.values().removeIf(BayunSong::isStopped);
        if (mc.level != null && mc.player != null && mc.player.tickCount % 10 == 0) {
            for (var cat : mc.level.getEntitiesOfClass(org.slavicmyths.entity.boss.story.bayun.BayunEntity.class,
                    mc.player.getBoundingBox().inflate(15),
                    c -> c.clip().equals("hypnosis_song") && mc.player.distanceToSqr(c) <= 225
                            && mc.player.hasLineOfSight(c))) {
                if (songs.size() >= 32) break;
                if (!songs.containsKey(cat.getUUID())) {
                    var sound = new BayunSong(cat);
                    songs.put(cat.getUUID(), sound);
                    mc.getSoundManager().play(sound);
                }
            }
        }
    }
}
