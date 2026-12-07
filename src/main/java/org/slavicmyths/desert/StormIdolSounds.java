package org.slavicmyths.desert;

import net.minecraft.sounds.SoundEvent;

/** Compatibility facade; sound registrations are owned by the desert entity family. */
public final class StormIdolSounds {
    private StormIdolSounds() {}
    public static SoundEvent get(String key) { return org.slavicmyths.entity.boss.desert.sound.StormIdolSounds.get(key); }
    public static void init() { org.slavicmyths.entity.boss.desert.sound.StormIdolSounds.init(); }
}
