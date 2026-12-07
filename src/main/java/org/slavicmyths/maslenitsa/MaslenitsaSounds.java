package org.slavicmyths.maslenitsa;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModSounds;
import java.util.*;

public final class MaslenitsaSounds {
 private static DeferredHolder<SoundEvent,SoundEvent> register(String path){return ModSounds.SOUNDS.register(path,()->SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("slavicmyths",path)));}
 public static final DeferredHolder<SoundEvent,SoundEvent> PLUCK=register("maslenitsa_pluck"), BASS=register("maslenitsa_bass"), DRUM=register("maslenitsa_drum");
 private static final Map<MaslenitsaRules.Skill,DeferredHolder<SoundEvent,SoundEvent>> CUES=new EnumMap<>(MaslenitsaRules.Skill.class);
 static{for(var s:MaslenitsaRules.Skill.values())if(s.musical())CUES.put(s,register("maslenitsa_cue_"+s.name().toLowerCase(Locale.ROOT)));}
 public static SoundEvent cue(MaslenitsaRules.Skill skill){return CUES.get(skill).get();}
 public static void init(){}
 private MaslenitsaSounds(){}
}
