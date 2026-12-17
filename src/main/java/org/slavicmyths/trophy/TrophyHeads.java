package org.slavicmyths.trophy;

import java.util.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.*;

/** Six new trophies; the existing Poloz trophy remains independent and unchanged. */
public final class TrophyHeads {
 public enum Kind {
  TUGARIN("tugarin_head",1),SKIM("skim_head",1),VOLKOLAK("cursed_volkolak_head",1),
  LIKHO("likho_head",1),MOR_LIKHO("mor_likho_head",1),PODZEMNIK("large_podzemnik_head",1),MAGMA_LORD("magma_lord_head",1),GROVE_GUARDIAN("grove_guardian_head",1),ZHARENITSA("zharenitsa_head",1),POSTEN("posten_head",1),
  MOROVOY_RAVEN("morovoy_raven_head",1),FIRE_SERPENT("fire_serpent_head",1),MOR_SERPENT("mor_serpent_head",1),MOROVOY_FIRE_ZMEY("morovoy_fire_zmey_head",1),NINE_MOR_SERPENT("nine_mor_serpent_head",2),NORTH_WOLVERINE("northern_wolverine_head",1),WINTER_OWL("winter_owl_head",2);
  public final String id;public final int height;Kind(String id,int height){this.id=id;this.height=height;}
  public boolean wide(){return this==MOROVOY_RAVEN||this==MOROVOY_FIRE_ZMEY;}
  /** Native-renderer envelope, verified by Heads140Offline; keeps server collision client-free. */
  public float[] bounds(){return switch(this){
   case WINTER_OWL->new float[]{0F,0F,0F,3F,2F,2F};
   case NORTH_WOLVERINE->new float[]{.08F,.06F,.08F,.92F,.90F,.92F};
   case TUGARIN->new float[]{.225059F,.04F,.03F,.774941F,.447273F,.97F};
   case SKIM->new float[]{.105511F,.04F,.03F,.894489F,.764252F,.97F};
   case VOLKOLAK->new float[]{.174895F,.04F,.196157F,.825105F,.94F,.803843F};
   case LIKHO->new float[]{0.4116806F,0.0400000F,0.4233058F,0.5883194F,0.9400000F,0.5766942F};
   case MOR_LIKHO->new float[]{0.4116806F,0.0400000F,0.4206314F,0.5883194F,0.9400000F,0.5793686F};
   case GROVE_GUARDIAN,ZHARENITSA,POSTEN->new float[]{.01F,.02F,.01F,.99F,.98F,.99F};
   case MAGMA_LORD->new float[]{.03F,.04F,.03F,.97F,.94F,.97F};
   case PODZEMNIK->new float[]{0.1076922F,0.0400000F,0.1273076F,0.8923078F,0.8900000F,0.8726924F};
   case MOROVOY_RAVEN,FIRE_SERPENT->new float[]{0F,.03F,0F,1F,1.56F,1F};
   case MOR_SERPENT->new float[]{.03F,.03F,.03F,.97F,.97F,.97F};
   case MOROVOY_FIRE_ZMEY->new float[]{.125F,0F,.125F,.875F,.75F,.875F};
   case NINE_MOR_SERPENT->new float[]{0F,0F,0F,NINE_WIDTH,NINE_HEIGHT,NINE_DEPTH};
  };}
 }
 public static final int NINE_WIDTH=3,NINE_HEIGHT=2,NINE_DEPTH=2;
 public static final DeferredHolder<Block,Block> NINE_RESERVE=ModBlocks.BLOCKS.register("nine_mor_reserve",()->new TrophyHeadReserveBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().strength(3F).noOcclusion().noLootTable().pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK)));
 public static final Map<Kind,DeferredHolder<Block,Block>> BLOCKS=new EnumMap<>(Kind.class);
 public static final Map<Kind,DeferredHolder<Item,Item>> ITEMS=new EnumMap<>(Kind.class);
 static {for(Kind k:Kind.values()){
  DeferredHolder<Block,Block> b=k==Kind.ZHARENITSA?org.slavicmyths.blackcinder.CinderBlocks.ALL.get(k.id):ModBlocks.BLOCKS.register(k.id,()->new TrophyHeadBlock(k));BLOCKS.put(k,b);
  if(k==Kind.ZHARENITSA){ITEMS.put(k,org.slavicmyths.blackcinder.CinderBlocks.ITEMS.get(k.id));continue;}
  if(k==Kind.MOROVOY_FIRE_ZMEY){ITEMS.put(k,ModItems.MOROVOY_FIRE_ZMEY_HEAD);continue;}
  ITEMS.put(k,ModItems.ITEMS.register(k.id,()->new BlockItem(b.get(),k==Kind.MAGMA_LORD?new Item.Properties().rarity(Rarity.EPIC).fireResistant():new Item.Properties().rarity(Rarity.EPIC)){
   @Override public net.minecraft.network.chat.Component getName(ItemStack stack){return k==Kind.NINE_MOR_SERPENT?net.minecraft.network.chat.Component.translatableWithFallback(getDescriptionId(),"Голова Высшего Морового Змея"):super.getName(stack);}
  }));
 }}
 public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<TrophyHeadBlock.Tile>> TILE=ModTiles.TILES.register("trophy_head",()->BlockEntityType.Builder.of(TrophyHeadBlock.Tile::new,BLOCKS.values().stream().map(DeferredHolder::get).toArray(Block[]::new)).build(null));
 public static void init(){}
 private TrophyHeads(){}
}
