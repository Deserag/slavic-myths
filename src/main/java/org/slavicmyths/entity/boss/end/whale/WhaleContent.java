package org.slavicmyths.entity.boss.end.whale;

import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import org.slavicmyths.registry.*;

public final class WhaleContent {
    public static final String ID="great_sky_whale";
    public static final net.neoforged.neoforge.registries.DeferredHolder<EntityType<?>,EntityType<GreatSkyWhale>> TYPE=ModEntities.ENTITIES.register(ID,
        ()->EntityType.Builder.of(GreatSkyWhale::new,MobCategory.CREATURE).sized(40F,38F).clientTrackingRange(32).updateInterval(2).build("slavicmyths:"+ID));
    public static final net.neoforged.neoforge.registries.DeferredHolder<Item,Item> EGG=ModItems.ITEMS.register(ID+"_spawn_egg",
        ()->new DeferredSpawnEggItem(TYPE,0x344767,0xb87af1,new Item.Properties()));
    public static final net.neoforged.neoforge.registries.DeferredHolder<MobEffect,MobEffect> STUN=ModEffects.EFFECTS.register("whale_stun",()->new MobEffect(MobEffectCategory.HARMFUL,0x9b83df){});
    public enum Voice { AMBIENT,WARNING,SONG,RESONANCE,FIN,TAIL,BREATH,NET,ROLL,BREACH,TELEPORT,HURT,DEATH }
    private static final java.util.EnumMap<Voice,net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.sounds.SoundEvent,net.minecraft.sounds.SoundEvent>> VOICES=new java.util.EnumMap<>(Voice.class);
    static {
        for(Voice voice:Voice.values()){
            String key="great_sky_whale."+voice.name().toLowerCase(java.util.Locale.ROOT);
            VOICES.put(voice,ModSounds.SOUNDS.register(key,()->net.minecraft.sounds.SoundEvent.createVariableRangeEvent(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths",key))));
        }
    }
    public static net.minecraft.sounds.SoundEvent voice(Voice v){return VOICES.get(v).get();}
    public static void init(){}
    public static void attributes(EntityAttributeCreationEvent e){e.put(TYPE.get(),GreatSkyWhale.attributes().build());}
    private WhaleContent(){}
}
