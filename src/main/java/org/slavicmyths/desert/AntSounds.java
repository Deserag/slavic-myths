package org.slavicmyths.desert;

import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Compatibility facade; sound registrations are owned by the desert entity family. */
public final class AntSounds {
    private AntSounds() {}
    public static final DeferredHolder<SoundEvent,SoundEvent> AMBIENT = org.slavicmyths.entity.boss.desert.sound.AntSounds.AMBIENT;
    public static final DeferredHolder<SoundEvent,SoundEvent> ALERT = org.slavicmyths.entity.boss.desert.sound.AntSounds.ALERT;
    public static final DeferredHolder<SoundEvent,SoundEvent> HURT = org.slavicmyths.entity.boss.desert.sound.AntSounds.HURT;
    public static final DeferredHolder<SoundEvent,SoundEvent> DEATH = org.slavicmyths.entity.boss.desert.sound.AntSounds.DEATH;
    public static final DeferredHolder<SoundEvent,SoundEvent> STEP = org.slavicmyths.entity.boss.desert.sound.AntSounds.STEP;
    public static final DeferredHolder<SoundEvent,SoundEvent> BITE = org.slavicmyths.entity.boss.desert.sound.AntSounds.BITE;
    public static final DeferredHolder<SoundEvent,SoundEvent> CALL = org.slavicmyths.entity.boss.desert.sound.AntSounds.CALL;
    public static void init() { org.slavicmyths.entity.boss.desert.sound.AntSounds.init(); }
}
