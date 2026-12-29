package org.slavicmyths.losthalls;
import org.slavicmyths.content.runes.RareRuneRuntime;
import org.slavicmyths.content.runes.Runes;

import org.slavicmyths.entity.boss.nether.halls.PostenMob;
import org.slavicmyths.entity.boss.nether.halls.ShadowDecoy;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import org.slavicmyths.rpg.*;
import org.slavicmyths.registry.ModItems;
/** Own hidden lease; never creates/removes vanilla potion effects or copied inventory. */
@EventBusSubscriber(modid="slavicmyths")
public final class ShadowFace {
 public static final net.neoforged.neoforge.registries.DeferredHolder<Item,Item> RUNE=ModItems.ITEMS.register("rune_shadow_face",()->new Item(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
 public static void init(){}
 public static boolean equipped(net.minecraft.world.entity.player.Player p){return Runes.has(p.getItemBySlot(EquipmentSlot.CHEST),"shadow_face");}

 public static void activate(ServerPlayer p){org.slavicmyths.content.runes.losthalls.ShadowFaceEffects.activate(p);}


 @SubscribeEvent public static void hit(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post e){org.slavicmyths.content.runes.losthalls.ShadowFaceEffects.hit(e);}
 @SubscribeEvent public static void tick(PlayerTickEvent.Post e){org.slavicmyths.content.runes.losthalls.ShadowFaceEffects.tick(e);}
 @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){org.slavicmyths.content.runes.losthalls.ShadowFaceEffects.logout(e);}
 @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){org.slavicmyths.content.runes.losthalls.ShadowFaceEffects.login(e);}
 @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){org.slavicmyths.content.runes.losthalls.ShadowFaceEffects.dimension(e);}
 @SubscribeEvent public static void target(LivingChangeTargetEvent e){org.slavicmyths.content.runes.losthalls.ShadowFaceEffects.target(e);}
 @SubscribeEvent public static void death(net.neoforged.neoforge.event.entity.living.LivingDeathEvent e){org.slavicmyths.content.runes.losthalls.ShadowFaceEffects.death(e);}
 private ShadowFace(){}
}
