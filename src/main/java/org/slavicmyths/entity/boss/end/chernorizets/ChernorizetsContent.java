package org.slavicmyths.entity.boss.end.chernorizets;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.effect.*;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.*;
public final class ChernorizetsContent {
    public static final String ID="chernorizets";
    public static final DeferredHolder<EntityType<?>,EntityType<Chernorizets>> TYPE=ModEntities.ENTITIES.register(ID,
        ()->EntityType.Builder.of(Chernorizets::new,MobCategory.MONSTER).sized(1.35F,4.1F).clientTrackingRange(12).updateInterval(2).build("slavicmyths:"+ID));
    public static final DeferredHolder<EntityType<?>,EntityType<RitualIdol>> IDOL=ModEntities.ENTITIES.register("ritual_idol",
        ()->EntityType.Builder.<RitualIdol>of(RitualIdol::new,MobCategory.MISC).sized(1.25F,3.8F).clientTrackingRange(10).updateInterval(2).build("slavicmyths:ritual_idol"));
    public static final DeferredHolder<EntityType<?>,EntityType<RitualSpirit>> SPIRIT=ModEntities.ENTITIES.register("ritual_spirit",
        ()->EntityType.Builder.of(RitualSpirit::new,MobCategory.MONSTER).sized(.65F,1.9F).clientTrackingRange(10).updateInterval(2).build("slavicmyths:ritual_spirit"));
    public static final DeferredHolder<Item,Item> EGG=ModItems.ITEMS.register(ID+"_spawn_egg",
        ()->new DeferredSpawnEggItem(TYPE,0x30243e,0xc69b60,new Item.Properties()));
    public static final DeferredHolder<MobEffect,MobEffect> SILENCE=ModEffects.EFFECTS.register("ritual_silence",()->new MobEffect(MobEffectCategory.HARMFUL,0x9676c5){});
    public static final DeferredHolder<MobEffect,MobEffect> MARK=ModEffects.EFFECTS.register("ritual_mark",()->new MobEffect(MobEffectCategory.HARMFUL,0xc7a260){});
    public static final DeferredHolder<MobEffect,MobEffect> NAV=ModEffects.EFFECTS.register("nav_call",()->new MobEffect(MobEffectCategory.HARMFUL,0x8e59b3){});
    public static void attributes(EntityAttributeCreationEvent e){e.put(TYPE.get(),Chernorizets.attributes().build());e.put(SPIRIT.get(),RitualSpirit.attributes().build());}
    public static void init(){}
    private ChernorizetsContent(){}
}
