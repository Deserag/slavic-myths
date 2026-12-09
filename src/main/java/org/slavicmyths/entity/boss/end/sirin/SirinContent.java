package org.slavicmyths.entity.boss.end.sirin;

import java.util.EnumMap;
import java.util.Locale;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.*;

public final class SirinContent {
    public static final String ID="sirin";
    public static final DeferredHolder<EntityType<?>,EntityType<Sirin>> TYPE=ModEntities.ENTITIES.register(ID,
        ()->EntityType.Builder.of(Sirin::new,MobCategory.MONSTER).sized(1.95F,6F).clientTrackingRange(16).updateInterval(2).build("slavicmyths:"+ID));
    public static final DeferredHolder<Item,Item> EGG=ModItems.ITEMS.register(ID+"_spawn_egg",()->new DeferredSpawnEggItem(TYPE,0xe8dfef,0xd1a34b,new Item.Properties()));
    public enum Cue { AMBIENT,HURT,DEATH,PHASE,WIND,VOID,WING,TRIDENT,SPEAR,SONG }
    private static final EnumMap<Cue,DeferredHolder<SoundEvent,SoundEvent>> SOUNDS=new EnumMap<>(Cue.class);
    static{for(var cue:Cue.values()){
        String id="sirin."+cue.name().toLowerCase(Locale.ROOT);
        SOUNDS.put(cue,ModSounds.SOUNDS.register(id,()->SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("slavicmyths",id))));
    }}
    public static SoundEvent sound(Cue c){return SOUNDS.get(c).get();}
    public static void attributes(EntityAttributeCreationEvent e){e.put(TYPE.get(),Sirin.attributes().build());}
    public static void init(){}
    private SirinContent(){}
}
