package org.slavicmyths.desert;

import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Compatibility facade; sound registrations are owned by the desert entity family. */
public final class SandKingSounds {
    private SandKingSounds() {}
    public static final DeferredHolder<SoundEvent,SoundEvent> AMBIENT = org.slavicmyths.entity.boss.desert.sound.SandKingSounds.AMBIENT;
    public static final DeferredHolder<SoundEvent,SoundEvent> ALERT = org.slavicmyths.entity.boss.desert.sound.SandKingSounds.ALERT;
    public static final DeferredHolder<SoundEvent,SoundEvent> HURT = org.slavicmyths.entity.boss.desert.sound.SandKingSounds.HURT;
    public static final DeferredHolder<SoundEvent,SoundEvent> DEATH = org.slavicmyths.entity.boss.desert.sound.SandKingSounds.DEATH;
    public static final DeferredHolder<SoundEvent,SoundEvent> STEP = org.slavicmyths.entity.boss.desert.sound.SandKingSounds.STEP;
    public static final DeferredHolder<SoundEvent,SoundEvent> STING = org.slavicmyths.entity.boss.desert.sound.SandKingSounds.STING;
    public static final DeferredHolder<SoundEvent,SoundEvent> POISON = org.slavicmyths.entity.boss.desert.sound.SandKingSounds.POISON;
    public static final DeferredHolder<SoundEvent,SoundEvent> CLAW = org.slavicmyths.entity.boss.desert.sound.SandKingSounds.CLAW;
    public static final DeferredHolder<SoundEvent,SoundEvent> JUMP = org.slavicmyths.entity.boss.desert.sound.SandKingSounds.JUMP;
    public static final DeferredHolder<SoundEvent,SoundEvent> LAND = org.slavicmyths.entity.boss.desert.sound.SandKingSounds.LAND;
    public static final DeferredHolder<SoundEvent,SoundEvent> SLAM_CHARGE = org.slavicmyths.entity.boss.desert.sound.SandKingSounds.SLAM_CHARGE;
    public static final DeferredHolder<SoundEvent,SoundEvent> SLAM = org.slavicmyths.entity.boss.desert.sound.SandKingSounds.SLAM;
    public static final DeferredHolder<SoundEvent,SoundEvent> RAGE = org.slavicmyths.entity.boss.desert.sound.SandKingSounds.RAGE;
    public static void init() { org.slavicmyths.entity.boss.desert.sound.SandKingSounds.init(); }
}
