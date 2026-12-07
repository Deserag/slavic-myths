package org.slavicmyths.content.accessories.desert;
import org.slavicmyths.content.accessories.AccessoryDefinitions;
import org.slavicmyths.desert.*;
import java.util.*;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.combat.*;
import org.slavicmyths.content.accessories.FolkAccessoryItem;
import org.slavicmyths.registry.*;
import org.slavicmyths.rpg.PathData;
import org.slavicmyths.rpg.classes.ClassControl;

@EventBusSubscriber(modid="slavicmyths")
public final class RegionalDesertAccessories {
 public record Spec(String id,String slot,Rarity rarity){}
 public static final List<Spec> SPECS=AccessoryDefinitions.REGIONALDESERTACCESSORIES.stream()
        .map(d -> new Spec(d.id(),d.slot(),Rarity.valueOf(d.rarity().name()))).toList();
 private static final Map<String,DeferredHolder<Item,Item>> ITEMS=new LinkedHashMap<>();






 public static void init(){for(var spec:SPECS)ITEMS.put(spec.id(),ModItems.ITEMS.register(spec.id(),()->new FolkAccessoryItem(new Item.Properties().rarity(spec.rarity()),spec.slot())));}
 public static Item item(String id){return ITEMS.get(id).get();}
 public static boolean wears(LivingEntity e,String id){return e!=null&&e.isAlive()&&!e.isSpectator()&&!FolkAccessoryItem.equipped(e,item(id)).isEmpty();}
 static boolean eligible(ServerPlayer p){return p!=null&&p.isAlive()&&!p.isSpectator()&&!p.isCreative()&&!(p instanceof net.neoforged.neoforge.common.util.FakePlayer);}
 static boolean valid(ServerPlayer p,LivingEntity t){return eligible(p)&&p!=t&&t.isAlive()&&p.level()==t.level()&&CombatTargeting.canAttack(p,t)&&!CombatTargeting.sceneProtected(t);}

 static long now(LivingEntity e){return e.level().getGameTime();}










 static ServerPlayer owner(LivingEntity t,String key){
  var n=t.getPersistentData();if(!(t.level() instanceof ServerLevel w)||!n.hasUUID(key)||now(t)>=n.getLong(key+"Until"))return null;
  var p=w.getServer().getPlayerList().getPlayer(n.getUUID(key));if(p==null&&w.getEntity(n.getUUID(key)) instanceof ServerPlayer local)p=local;return valid(p,t)?p:null;
 }
 public static float poisonMultiplier(ServerPlayer p,LivingEntity t){return RegionalDesertAccessoryEffects.poisonMultiplier(p,t);}

 public static boolean slowImmune(LivingEntity t,Holder<MobEffect> effect){return RegionalDesertAccessoryEffects.slowImmune(t,effect);}
 @SubscribeEvent(priority=EventPriority.HIGH) public static void effect(MobEffectEvent.Added e){RegionalDesertAccessoryEffects.effect(e);}
 public static double solarRadius(ServerPlayer p,double radius){return RegionalDesertAccessoryEffects.solarRadius(p,radius);}
 public static float solarSkill(ServerPlayer p,float damage){return RegionalDesertAccessoryEffects.solarSkill(p,damage);}
 public static boolean sandSurface(LivingEntity p){return RegionalDesertAccessoryEffects.sandSurface(p);}


 public static void ignite(ServerPlayer p,LivingEntity t,int ticks){RegionalDesertAccessoryEffects.ignite(p,t,ticks);}
 @SubscribeEvent public static void incoming(LivingIncomingDamageEvent e){RegionalDesertAccessoryEffects.incoming(e);}
 record Vortex(ServerLevel world,UUID owner,Vec3 center,long until,long next){}

 @SubscribeEvent public static void hit(LivingDamageEvent.Post e){RegionalDesertAccessoryEffects.hit(e);}
 @SubscribeEvent public static void heal(LivingHealEvent e){RegionalDesertAccessoryEffects.heal(e);}
 @SubscribeEvent public static void dots(EntityTickEvent.Post e){RegionalDesertAccessoryEffects.dots(e);}
 @SubscribeEvent public static void tick(PlayerTickEvent.Post e){RegionalDesertAccessoryEffects.tick(e);}

 public static void royalSwarm(ServerPlayer p){RegionalDesertAccessoryEffects.royalSwarm(p);}
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void kill(LivingDeathEvent e){RegionalDesertAccessoryEffects.kill(e);}
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void drops(LivingDropsEvent e){RegionalDesertAccessoryEffects.drops(e);}
 private RegionalDesertAccessories(){}
}
