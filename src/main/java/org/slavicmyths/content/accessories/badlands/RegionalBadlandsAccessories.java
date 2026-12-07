package org.slavicmyths.content.accessories.badlands;
import org.slavicmyths.content.accessories.AccessoryDefinitions;
import org.slavicmyths.badlands.*;

import java.util.*;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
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
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.content.accessories.FolkAccessoryItem;
import org.slavicmyths.registry.*;
import org.slavicmyths.rpg.PathData;
import org.slavicmyths.rpg.classes.ClassControl;
import org.slavicmyths.content.accessories.savanna.RegionalSavannaAccessories;

/** Regional accessories; existing Copper Crown and weapon abilities are independent. */
@EventBusSubscriber(modid="slavicmyths")
public final class RegionalBadlandsAccessories {
    public record Spec(String id,String slot,Rarity rarity){}
    public static final List<Spec> SPECS=AccessoryDefinitions.REGIONALBADLANDSACCESSORIES.stream()
        .map(d -> new Spec(d.id(),d.slot(),Rarity.valueOf(d.rarity().name()))).toList();
    private static final Map<String,DeferredHolder<Item,Item>> ITEMS=new LinkedHashMap<>();


    public static void init(){for(var spec:SPECS)ITEMS.put(spec.id(),ModItems.ITEMS.register(spec.id(),()->new FolkAccessoryItem(new Item.Properties().rarity(spec.rarity()),spec.slot())));}
    public static Item item(String id){return ITEMS.get(id).get();}
    public static boolean wears(LivingEntity e,String id){return e!=null&&e.isAlive()&&!e.isSpectator()&&!FolkAccessoryItem.equipped(e,item(id)).isEmpty();}










    public static float penetration(DamageSource s,LivingEntity t){return RegionalBadlandsAccessoryEffects.penetration(s,t);}
    public static double physicalReduction(ServerPlayer p){return RegionalBadlandsAccessoryEffects.physicalReduction(p);}

    public static void refresh(ServerPlayer p){RegionalBadlandsAccessoryEffects.refresh(p);}
    public static int titanStacks(ServerPlayer p){return RegionalBadlandsAccessoryEffects.titanStacks(p);}
    public static void activateHeart(ServerPlayer p){RegionalBadlandsAccessoryEffects.activateHeart(p);}
    public static boolean ordinaryControl(LivingEntity t,MobEffectInstance effect,Entity source){return RegionalBadlandsAccessoryEffects.ordinaryControl(t,effect,source);}
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){RegionalBadlandsAccessoryEffects.tick(e);}
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void attack(AttackEntityEvent e){RegionalBadlandsAccessoryEffects.attack(e);}

    @SubscribeEvent(priority=EventPriority.HIGH) public static void incoming(LivingIncomingDamageEvent e){RegionalBadlandsAccessoryEffects.incoming(e);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void barrier(LivingDamageEvent.Pre e){RegionalBadlandsAccessoryEffects.barrier(e);}
    @SubscribeEvent public static void hit(LivingDamageEvent.Post e){RegionalBadlandsAccessoryEffects.hit(e);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void drops(LivingDropsEvent e){RegionalBadlandsAccessoryEffects.drops(e);}
    private RegionalBadlandsAccessories(){}
}
