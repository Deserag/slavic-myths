package org.slavicmyths.content.runes;
import org.slavicmyths.content.runes.Runes;
import org.slavicmyths.rpg.*;

import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.core.particles.ParticleTypes;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.*;
import org.slavicmyths.combat.*;
import org.slavicmyths.dungeon.TrialRewardRules;

@EventBusSubscriber(modid="slavicmyths")
public final class TrialRunes {
 public static final List<String> IDS=org.slavicmyths.content.runes.RuneFamilyDefinitions.TRIALRUNES_IDS;
 static final Set<String> ARMOR=org.slavicmyths.content.runes.RuneFamilyDefinitions.TRIALRUNES_ARMOR;
 private static final Set<String> WEAPON=org.slavicmyths.content.runes.RuneFamilyDefinitions.TRIALRUNES_WEAPON;
 private static final Map<String,DeferredHolder<Item,Item>> ITEMS=new LinkedHashMap<>();
 private static final Rarity[] RARITIES={Rarity.COMMON,Rarity.UNCOMMON,Rarity.RARE,Rarity.EPIC};
 static int rank(String id){return TrialRuneDefinitions.rank(id);}
 public static void init(){for(String id:IDS)ITEMS.put(id,ModItems.ITEMS.register("rune_"+id,()->new Item(new Item.Properties().rarity(RARITIES[rank(id)]))));}
 public static boolean rune(String id){return IDS.contains(id);}
 public static boolean supports(ItemStack s,String id){return rune(id)&&(ARMOR.contains(id)?Runes.armor(s):WEAPON.contains(Runes.category(s)));}

 // Deterministic single legendary selection: armor slots, then held weapon, in stable ID order.

 public static int cooldown(ServerPlayer p,ItemStack s,int ticks){return TrialRuneEffects.cooldown(p, s, ticks);}
 public static List<ItemStack> rewards(TrialRewardRules.Key key,double luck,Random random){
  int[][] weights=TrialRuneDefinitions.rewardWeights();
  int[] w=weights[key.ordinal()].clone();int shift=(int)Math.min(10,Math.max(0,luck)*2);w[0]-=shift;w[3]+=shift;
  if(random.nextDouble()>=TrialRuneDefinitions.rewardChances()[key.ordinal()])return List.of();
  int roll=random.nextInt(100),tier=0;while(tier<3&&roll>=w[tier])roll-=w[tier++];
  int selected=tier;var pool=IDS.stream().filter(id->rank(id)==selected).toList();
  return List.of(new ItemStack(ITEMS.get(pool.get(random.nextInt(pool.size()))).get()));
 }
 /** Socket loot uses the same conditional rarity weights, reweighted over compatible trial runes. */
 public static String compatibleReward(ItemStack stack,TrialRewardRules.Key key,int slots,Random random){
  int[][] weights=TrialRuneDefinitions.rewardWeights();
  List<String> candidates=IDS.stream().filter(id->Runes.installationReason(1,Runes.capacity(stack),slots,List.of(),id,Runes.compatible(stack,id)).isEmpty()).toList();
  int[] w=weights[key.ordinal()].clone();
  for(int i=0;i<w.length;i++){int tier=i;if(candidates.stream().noneMatch(id->rank(id)==tier))w[i]=0;}
  int total=Arrays.stream(w).sum();if(total==0)return null;
  int draw=random.nextInt(total),tier=0;while(tier<3&&draw>=w[tier])draw-=w[tier++];
  int selected=tier;var pool=candidates.stream().filter(id->rank(id)==selected).toList();
  return pool.get(random.nextInt(pool.size()));
 }

 // Delayed arrows use the weapon captured at launch, never the current hand.

 @SubscribeEvent public static void effect(MobEffectEvent.Added e){TrialRuneEffects.effect(e);}

 @SubscribeEvent(priority=EventPriority.LOWEST) public static void damage(LivingDamageEvent.Pre e){TrialRuneEffects.damage(e);}
 @SubscribeEvent public static void hit(LivingDamageEvent.Post e){TrialRuneEffects.hit(e);}

 @SubscribeEvent public static void tick(PlayerTickEvent.Post e){TrialRuneEffects.tick(e);}
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void rescue(LivingDeathEvent e){TrialRuneEffects.rescue(e);}
 private TrialRunes(){}
}
