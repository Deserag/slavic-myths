package org.slavicmyths.world.regions.deadbog;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModSounds;

/** Stable regional event IDs; audio sources and pitch are resource-pack replaceable. */
public final class DeadBogSounds {
    public enum Voice { CURSED_TREE, AWAKENED_WILLOW, WISP, MASTER }
    public enum Cue { AWAKEN, AMBIENT, STEP, WINDUP, ATTACK, HURT, DEATH }
    private static final Map<Voice, Map<Cue, DeferredHolder<SoundEvent, SoundEvent>>> EVENTS = new EnumMap<>(Voice.class);
    static {
        for (Voice voice : Voice.values()) {
            var cues = new EnumMap<Cue, DeferredHolder<SoundEvent, SoundEvent>>(Cue.class);
            EVENTS.put(voice, cues);
            for (Cue cue : Cue.values()) {
                if (voice == Voice.WISP && cue != Cue.AMBIENT && cue != Cue.HURT && cue != Cue.DEATH) continue;
                String name = "deadbog." + switch (voice) {
                    case CURSED_TREE -> "cursed_tree";
                    case AWAKENED_WILLOW -> "awakened_willow";
                    case WISP -> "deadbog_wisp";
                    case MASTER -> "master";
                } + "." + cue.name().toLowerCase(java.util.Locale.ROOT);
                cues.put(cue, ModSounds.SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath("slavicmyths", name))));
            }
        }
    }
    public static SoundEvent sound(Voice voice, Cue cue) {
        return java.util.Objects.requireNonNull(EVENTS.get(voice).get(cue)).get();
    }
    public static void init() {}
    private DeadBogSounds() {}
}
