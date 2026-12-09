package org.slavicmyths.entity.creatures.end;

import java.util.EnumMap;
import java.util.Locale;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModEntities;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.registry.ModSounds;

/** Register through the existing deferred registers; no independent event bus or duplicate IDs. */
public final class EndFaunaContent {
    public enum Cue { AMBIENT,HURT,DEATH,ATTACK }
    private static final EnumMap<EndFaunaSpecies,DeferredHolder<EntityType<?>,EntityType<EndFlyingCreature>>> TYPES=new EnumMap<>(EndFaunaSpecies.class);
    private static final EnumMap<EndFaunaSpecies,DeferredHolder<Item,Item>> EGGS=new EnumMap<>(EndFaunaSpecies.class);
    private static final EnumMap<EndFaunaSpecies,EnumMap<Cue,DeferredHolder<SoundEvent,SoundEvent>>> SOUNDS=new EnumMap<>(EndFaunaSpecies.class);
    static {
        for(var kind:EndFaunaSpecies.values()) {
            var type=ModEntities.ENTITIES.register(kind.id,()->EntityType.Builder.<EndFlyingCreature>of((t,w)->new EndFlyingCreature(t,w,kind),
                kind.predator()?MobCategory.MONSTER:MobCategory.CREATURE)
                .sized(kind.width,kind.height).clientTrackingRange(kind==EndFaunaSpecies.SKY_WHALE?24:kind==EndFaunaSpecies.VOID_TURTLE?16:10)
                .updateInterval(3).build("slavicmyths:"+kind.id));
            TYPES.put(kind,type);
            EGGS.put(kind,ModItems.ITEMS.register(kind.id+"_spawn_egg",()->new DeferredSpawnEggItem(type,kind.eggBase,kind.eggSpots,new Item.Properties())));
            var cues=new EnumMap<Cue,DeferredHolder<SoundEvent,SoundEvent>>(Cue.class);
            for(var cue:Cue.values()) {
                if(cue==Cue.ATTACK&&kind.damage==0) continue;
                String id="end_fauna."+kind.id+"."+cue.name().toLowerCase(Locale.ROOT);
                cues.put(cue,ModSounds.SOUNDS.register(id,()->SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("slavicmyths",id))));
            }
            SOUNDS.put(kind,cues);
        }
    }
    public static EntityType<EndFlyingCreature> type(EndFaunaSpecies kind){return TYPES.get(kind).get();}
    public static SoundEvent sound(EndFaunaSpecies kind,Cue cue){return SOUNDS.get(kind).get(cue).get();}
    public static void attributes(EntityAttributeCreationEvent event) {
        for(var kind:EndFaunaSpecies.values()) event.put(type(kind),EndFlyingCreature.attributes(kind).build());
    }
    public static void init(){}
    private EndFaunaContent(){}
}
