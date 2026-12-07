package org.slavicmyths.gorynych;

import org.slavicmyths.entity.boss.serpent.gorynych.BreathCloud;
import org.slavicmyths.entity.boss.serpent.gorynych.Gorynych;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.*;
import net.minecraft.world.effect.*;
import net.minecraft.tags.DamageTypeTags;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
@EventBusSubscriber(modid="slavicmyths")
public final class GorynychEquipment {

 public static boolean worn(LivingEntity e,EquipmentSlot slot){return org.slavicmyths.content.armor.rewards.DragonArmorEffects.worn(e,slot);}
 public static boolean supports(ItemStack s,String id){return org.slavicmyths.content.runes.gorynych.GorynychRuneEffects.supports(s, id);}
 @SubscribeEvent public static void damage(LivingDamageEvent.Pre e){org.slavicmyths.content.armor.rewards.DragonArmorEffects.damage(e);}
 @SubscribeEvent public static void knock(LivingKnockBackEvent e){org.slavicmyths.content.armor.rewards.DragonArmorEffects.knock(e);}
 @SubscribeEvent public static void effect(MobEffectEvent.Added e){org.slavicmyths.content.armor.rewards.DragonArmorEffects.effect(e);}
 @SubscribeEvent public static void player(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post e){org.slavicmyths.content.armor.rewards.DragonArmorEffects.player(e);}
 @SubscribeEvent public static void hit(LivingDamageEvent.Post e){org.slavicmyths.content.runes.gorynych.GorynychRuneEffects.hit(e);}
 @SubscribeEvent public static void impact(net.neoforged.neoforge.event.entity.ProjectileImpactEvent e){org.slavicmyths.content.runes.gorynych.GorynychRuneEffects.impact(e);}
 public static void burst(LivingEntity owner,Vec3 at,int type,double radius){org.slavicmyths.content.runes.gorynych.GorynychRuneEffects.burst(owner, at, type, radius);}

 @SubscribeEvent public static void struggle(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem e){if(e.getEntity() instanceof ServerPlayer p)escape(p);}
 @SubscribeEvent public static void block(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock e){if(e.getEntity() instanceof ServerPlayer p)escape(p);}
 @SubscribeEvent public static void left(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock e){if(e.getEntity() instanceof ServerPlayer p)escape(p);}
 @SubscribeEvent public static void attack(net.neoforged.neoforge.event.entity.player.AttackEntityEvent e){if(e.getEntity() instanceof ServerPlayer p)escape(p);}
 private static void escape(ServerPlayer p){for(var boss:p.serverLevel().getEntitiesOfClass(Gorynych.class,p.getBoundingBox().inflate(16),b->b.grabbed(p)))boss.resistGrab();}
 private GorynychEquipment(){}
}
