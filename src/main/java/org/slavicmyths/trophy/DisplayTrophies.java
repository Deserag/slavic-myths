package org.slavicmyths.trophy;

import java.util.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.*;

@EventBusSubscriber(modid="slavicmyths")
public final class DisplayTrophies {
 public enum Kind {
  ANT_QUEEN("ant_queen_head","ant_queen",2,2,2,new int[][]{{7,0,11,25,20,30},{4,3,13,28,17,28},{9,5,3,23,16,15},{4,1,8,9,12,15},{23,1,8,28,12,15},{7,0,1,12,6,10},{20,0,1,25,6,10},{6,18,10,10,25,14},{22,18,10,26,25,14},{6,23,5,10,27,11},{22,23,5,26,27,11},{6,20,2,10,25,6},{22,20,2,26,25,6},{5,10,9,9,15,12},{23,10,9,27,15,12}}),
  BLACK_HYENA("black_hyena_head","black_hyena",2,2,2,new int[][]{{5,3,10,27,23,30},{3,6,14,29,21,29},{7,3,1,25,12,15},{9,5,0,23,11,5},{7,0,4,25,4,17},{5,21,15,12,30,23},{20,21,15,27,30,23},{7,23,15,10,28,16},{22,23,15,25,28,16},{6,14,9,12,18,12},{20,14,9,26,18,12},{7,14,8,11,16,9},{21,14,8,25,16,9},{8,4,2,11,7,4},{21,4,2,24,7,4},{13,21,23,19,25,29},{11,21,26,21,23,31}}),
  JACKAL("steppe_jackal_head","steppe_pack_jackal",1,1,1,new int[][]{{3,1,6,13,9,15},{4,3,1,12,6,8},{5,3,0,11,6,2},{4,0,3,12,3,10},{3,8,8,6,13,12},{10,8,8,13,13,12},{4,9,8,5,12,9},{11,9,8,12,12,9},{3,6,5,6,8,7},{10,6,5,13,8,7},{4,6,4,6,7,5},{10,6,4,12,7,5}}),
  SKARAPEYA("skarapeya_head","skarapeya",2,1,2,new int[][]{{7,0,11,25,13,29},{4,1,12,28,12,24},{1,1,15,5,12,27},{27,1,15,31,12,27},{0,9,16,4,13,25},{28,9,16,32,13,25},{5,11,15,27,15,25},{8,5,4,24,11,16},{8,0,6,24,3,17},{8,3,6,11,7,9},{21,3,6,24,7,9},{8,9,5,13,12,8},{19,9,5,24,12,8},{10,9,4,11,12,5},{21,9,4,22,12,5},{11,12,10,21,14,15}}),
  INDRIK("indrik_zmey_head","indrik_zmey",2,2,2,new int[][]{{6,1,12,26,21,30},{4,4,13,28,18,28},{6,5,2,26,15,16},{8,0,3,24,5,16},{8,6,1,24,11,5},{6,15,8,12,19,12},{20,15,8,26,19,12},{7,15,7,11,17,8},{21,15,7,25,17,8},{7,19,15,13,25,22},{19,19,15,25,25,22},{6,23,10,11,29,18},{21,23,10,26,29,18},{13,21,22,19,25,29},{8,2,2,12,8,5},{20,2,2,24,8,5}}),
  BASILISK("basilisk_head","basilisk",2,1,2,new int[][]{{5,1,12,27,12,29},{3,3,15,29,11,27},{5,3,3,27,9,16},{7,0,2,25,3,15},{7,5,1,25,8,5},{6,9,8,13,12,13},{19,9,8,26,12,13},{8,8,7,12,11,8},{20,8,7,24,11,8},{9,8,6,10,11,7},{22,8,6,23,11,7},{7,12,17,12,15,24},{14,12,19,18,15,28},{20,12,17,25,15,24},{9,1,2,12,4,5},{20,1,2,23,4,5}}),
  ASPID("aspid_head","aspid",2,2,2,new int[][]{{6,2,12,26,21,30},{4,6,15,28,19,29},{6,6,3,26,15,16},{8,0,3,24,5,17},{8,8,1,24,13,6},{6,15,9,12,19,13},{20,15,9,26,19,13},{8,15,8,12,18,9},{20,15,8,24,18,9},{6,19,16,12,25,24},{20,19,16,26,25,24},{5,24,12,10,29,19},{22,24,12,27,29,19},{8,1,3,12,8,7},{20,1,3,24,8,7},{12,21,23,20,24,29}}),
  SKY_WHALE("great_sky_whale_head","great_sky_whale",3,2,2,new int[][]{{3,2,6,45,22,31},{0,6,10,48,19,28},{3,4,1,45,18,12},{4,1,2,44,6,25},{6,0,5,42,3,22},{3,6,0,45,8,4},{6,10,5,12,14,7},{36,10,5,42,14,7},{1,10,11,4,14,16},{44,10,11,47,14,16},{5,16,11,43,21,24},{14,21,18,19,26,23},{22,21,20,27,30,25},{29,21,17,34,26,22},{1,13,19,4,16,24},{44,13,19,47,16,24}});
  public final String id,entity;public final int width,height,depth;final int[][] boxes;
  Kind(String id,String entity,int width,int height,int depth,int[][] boxes){this.id=id;this.entity=entity;this.width=width;this.height=height;this.depth=depth;this.boxes=boxes;}
 }
 public static final Map<Kind,DeferredHolder<Block,Block>> BLOCKS=new EnumMap<>(Kind.class);
 public static final Map<Kind,DeferredHolder<Item,Item>> ITEMS=new EnumMap<>(Kind.class);
 static {for(Kind k:Kind.values()){DeferredHolder<Block,Block> b=ModBlocks.BLOCKS.register(k.id,()->new DisplayTrophyBlock(k));BLOCKS.put(k,b);ITEMS.put(k,ModItems.ITEMS.register(k.id,()->new BlockItem(b.get(),new Item.Properties().rarity(Rarity.EPIC))));}}
 public static void init(){}
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void drops(LivingDropsEvent e){
  var mob=e.getEntity();if(mob.level().isClientSide||mob.isAlive()||!mob.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT))return;
  var id=net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());if(!id.getNamespace().equals("slavicmyths"))return;
  for(Kind k:Kind.values())if(k.entity.equals(id.getPath())){
   if(k==Kind.JACKAL)return;
   var item=ITEMS.get(k).get();e.getDrops().removeIf(drop->drop.getItem().is(item));e.getDrops().add(new ItemEntity(mob.level(),mob.getX(),mob.getY()+.5,mob.getZ(),new ItemStack(item)));return;
  }
 }
 private DisplayTrophies(){}
}
