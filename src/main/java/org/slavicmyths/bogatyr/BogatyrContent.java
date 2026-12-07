package org.slavicmyths.bogatyr;

import org.slavicmyths.entity.boss.bogatyr.core.IdolishcheEntity;
import org.slavicmyths.entity.boss.bogatyr.core.IlyaEntity;


import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.*;

public final class BogatyrContent {
    public static final DeferredHolder<EntityType<?>,EntityType<IlyaEntity>> ILYA=ModEntities.ENTITIES.register("ilya_muromets",org.slavicmyths.entity.registry.BogatyrEntityRegistry::ilyaMuromets);
    public static final DeferredHolder<EntityType<?>,EntityType<IdolishcheEntity>> IDOL=ModEntities.ENTITIES.register("idolishche_poganoe",org.slavicmyths.entity.registry.BogatyrEntityRegistry::idolishchePoganoe);
    public static final List<String> HERO_CUES=List.of("ambient_breath_01","herbal_drink_01","mace_impact_01","mace_swing_01","pain_nonverbal_01","pain_nonverbal_02","recover_breath_01","retreat_breath_01","return_nonverbal_01","shield_block_01","shield_block_02","shield_raise_01","step_heavy_01","taunt_nonverbal_01","unyielding_nonverbal_01");
    public static final List<String> BOSS_CUES=List.of("death_01","eat_01","grasp_01","hurt_01","hurt_02","idle_growl_01","idle_growl_02","minions_summon_01","poison_breath_01","punch_impact_01","rage_01","roar_01","rush_charge_01","step_heavy_01","stomp_mid_01","stomp_near_01","stomp_outer_01","throw_01");
    private static final Map<String,DeferredHolder<SoundEvent,SoundEvent>> SOUNDS=new HashMap<>();
    static {for(String who:List.of("ilya_muromets","idolishche_poganoe"))for(String cue:who.equals("ilya_muromets")?HERO_CUES:BOSS_CUES){String key=who+"."+cue;SOUNDS.put(key,ModSounds.SOUNDS.register(key,()->SoundEvent.createVariableRangeEvent(id(key))));}}
    public static ResourceLocation id(String s){return ResourceLocation.fromNamespaceAndPath("slavicmyths",s);}
    public static SoundEvent sound(String who,String cue){return SOUNDS.get(who+"."+cue).get();}
    public static void init(){}
    @SubscribeEvent public static void attributes(EntityAttributeCreationEvent e){
        e.put(ILYA.get(),org.slavicmyths.entity.boss.bogatyr.shared.BogatyrAttributes.bogatyr_ilya().build());
        e.put(IDOL.get(),org.slavicmyths.entity.boss.bogatyr.shared.BogatyrAttributes.bogatyr_idol().build());
    }
    private BogatyrContent(){}
}
