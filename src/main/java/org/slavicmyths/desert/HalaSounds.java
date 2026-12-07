package org.slavicmyths.desert;

import net.minecraft.sounds.SoundEvent;

/** Compatibility facade; sound registrations are owned by the desert entity family. */
public final class HalaSounds {
    private HalaSounds() {}
    public static SoundEvent get(String key) { return org.slavicmyths.entity.boss.desert.sound.HalaSounds.get(key); }
    public static void init() { org.slavicmyths.entity.boss.desert.sound.HalaSounds.init(); }
}
