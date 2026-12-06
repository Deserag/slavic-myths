package org.slavicmyths.content.accessories.winter;
import org.slavicmyths.content.accessories.AccessoryDefinitions;
import org.slavicmyths.content.accessories.winter.WinterAccessories;
import org.slavicmyths.winter.*;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.combat.*;
import org.slavicmyths.content.accessories.FolkAccessoryItem;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.rpg.PathData;
import org.slavicmyths.rpg.classes.ClassControl;

@EventBusSubscriber(modid="slavicmyths")
public final class RegionalWinterAccessories {
    public record Spec(String id,String slot,Rarity rarity) {}
    public static final List<Spec> SPECS=AccessoryDefinitions.REGIONALWINTERACCESSORIES.stream()
        .map(d -> new Spec(d.id(),d.slot(),Rarity.valueOf(d.rarity().name()))).toList();
    private static final Map<String,DeferredHolder<Item,Item>> ITEMS=new LinkedHashMap<>();





    public static void init(){for(var spec:SPECS)ITEMS.put(spec.id(),ModItems.ITEMS.register(spec.id(),()->new FolkAccessoryItem(new Item.Properties().rarity(spec.rarity()),spec.slot())));}
    public static Item item(String id){return ITEMS.get(id).get();}
    public static boolean wears(LivingEntity e,String id){return e.isAlive()&&!e.isSpectator()&&!FolkAccessoryItem.equipped(e,item(id)).isEmpty();}










    public static double scaleRadius(LivingEntity p,double base){return RegionalWinterAccessoryEffects.scaleRadius(p,base);}
    public static boolean longShot(LivingEntity p){return RegionalWinterAccessoryEffects.longShot(p);}
    public static int frostDuration(ServerPlayer p,int duration){return RegionalWinterAccessoryEffects.frostDuration(p,duration);}
    public static float frostDamage(ServerPlayer p,float damage){return RegionalWinterAccessoryEffects.frostDamage(p,damage);}

    public static boolean snowSurface(LivingEntity p){return RegionalWinterAccessoryEffects.snowSurface(p);}
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){RegionalWinterAccessoryEffects.tick(e);}
    public static boolean silenced(LivingEntity e){return RegionalWinterAccessoryEffects.silenced(e);}
    @SubscribeEvent public static void spell(EntityJoinLevelEvent e){RegionalWinterAccessoryEffects.spell(e);}
    @SubscribeEvent(priority=EventPriority.HIGH) public static void incoming(LivingIncomingDamageEvent e){RegionalWinterAccessoryEffects.incoming(e);}

    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void after(LivingDamageEvent.Post e){RegionalWinterAccessoryEffects.after(e);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void drops(LivingDropsEvent e){RegionalWinterAccessoryEffects.drops(e);}
    private RegionalWinterAccessories(){}
}
