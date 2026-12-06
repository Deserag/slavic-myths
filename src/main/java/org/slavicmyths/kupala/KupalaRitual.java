package org.slavicmyths.kupala;

import org.slavicmyths.entity.boss.seasonal.kupala.KupalaBoss;


import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** Four source-water cells, twelve unrestricted flower cells. No portal, chunk scan or terrain destruction. */
@EventBusSubscriber(modid="slavicmyths")
public final class KupalaRitual extends SavedData{
 private static final int LIMIT=64,WAIT=200;
 private static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> FLOWER_TAG=net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK,net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths","kupala_flowers"));
 private static final List<BlockPos> RING=ring();
 private static List<BlockPos> ring(){var a=new ArrayList<BlockPos>();for(int x=0;x<4;x++)for(int z=0;z<4;z++)if(x==0||x==3||z==0||z==3)a.add(new BlockPos(x,0,z));return List.copyOf(a);}
 private static final class Job {
  final BlockPos corner;final UUID id;final UUID owner;int ticks;
  Job(BlockPos c,UUID id,UUID owner){corner=c.immutable();this.id=id;this.owner=owner;}
 }
 private final Map<BlockPos,Job> jobs=new LinkedHashMap<>();
 private static KupalaRitual get(ServerLevel w){return w.getDataStorage().computeIfAbsent(new SavedData.Factory<>(KupalaRitual::new,(n,r)->{var d=new KupalaRitual();d.load(n);return d;}),"slavicmyths_kupala_ritual");}
 private static boolean night(ServerLevel w){long day=Math.floorMod(w.getDayTime(),24000L);return w.dimension().equals(Level.OVERWORLD)&&day>=13000&&day<23000;}
 private static boolean loaded(ServerLevel w,BlockPos c){for(int x=0;x<4;x++)for(int z=0;z<4;z++)if(!w.hasChunkAt(c.offset(x,0,z)))return false;return true;}
 private static boolean flower(BlockState s){return (s.is(BlockTags.FLOWERS)||s.is(FLOWER_TAG))&&(!s.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)||s.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF)==DoubleBlockHalf.LOWER);}
 private static BlockPos baseFlower(ServerLevel w,BlockPos p){var s=w.getBlockState(p);return s.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)&&s.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF)==DoubleBlockHalf.UPPER?p.below():p;}
 private static boolean intact(ServerLevel w,BlockPos c){
  if(!loaded(w,c))return false;
  for(BlockPos off:RING)if(!flower(w.getBlockState(c.offset(off))))return false;
  // Flowers stand one block above the water surface blocks, on their soil ring.
  for(int x=1;x<=2;x++)for(int z=1;z<=2;z++){
   BlockPos p=c.offset(x,-1,z);var f=w.getFluidState(p);
   if(!w.getBlockState(p).is(Blocks.WATER)||!f.is(FluidTags.WATER)||!f.isSource())return false;
   if(!w.canSeeSky(c.offset(x,0,z)))return false;
  }
  return true;
 }
 private static Vec3 center(BlockPos c){return new Vec3(c.getX()+2,c.getY(),c.getZ()+2);}
 private static boolean nearBoss(ServerLevel w,BlockPos c){return !w.getEntitiesOfClass(KupalaBoss.class,new AABB(c).inflate(54),KupalaBoss::isAlive).isEmpty();}
 private static boolean clear(ServerLevel w,BlockPos c){
  for(int x=1;x<=2;x++)for(int z=1;z<=2;z++)for(int y=0;y<5;y++){BlockPos p=c.offset(x,y,z);if(!w.getBlockState(p).getCollisionShape(w,p).isEmpty()||!w.getFluidState(p).isEmpty())return false;}
  return true;
 }
 private static boolean overlap(BlockPos a,BlockPos b){return Math.abs(a.getX()-b.getX())<=3&&Math.abs(a.getZ()-b.getZ())<=3&&a.getY()==b.getY();}
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void ignite(PlayerInteractEvent.RightClickBlock e){
  if(e.isCanceled()||!(e.getLevel() instanceof ServerLevel w)||!e.getItemStack().is(Items.FLINT_AND_STEEL)||!e.getEntity().mayBuild())return;
  BlockPos clicked=baseFlower(w,e.getPos());if(!flower(w.getBlockState(clicked)))return;
  BlockPos corner=null;for(BlockPos off:RING){BlockPos c=clicked.subtract(off);if(intact(w,c)){corner=c;break;}}
  if(corner==null)return;
  // Preserve ordinary ignition of non-ritual flowers; a recognized structure gets explicit feedback.
  e.setCanceled(true);e.setCancellationResult(InteractionResult.SUCCESS);
  if(!night(w)){e.getEntity().displayClientMessage(Component.translatableWithFallback("kupala.ritual.night","Купальский обряд доступен только ночью."),true);return;}
  if(nearBoss(w,corner)||!clear(w,corner)){e.getEntity().displayClientMessage(Component.translatableWithFallback("kupala.ritual.blocked","Обряд невозможен: рядом уже есть Купала или над водой недостаточно места."),true);return;}
  for(BlockPos off:RING){BlockPos p=corner.offset(off);if(!e.getEntity().mayInteract(w,p))return;}
  var data=get(w);for(Job j:data.jobs.values())if(overlap(j.corner,corner))return;
  if(data.jobs.size()>=LIMIT)return;
  data.jobs.put(corner,new Job(corner,UUID.randomUUID(),e.getEntity().getUUID()));data.setDirty();
  if(!e.getEntity().isCreative())e.getItemStack().hurtAndBreak(1,e.getEntity(),LivingEntity.getSlotForHand(e.getHand()));
  w.playSound(null,clicked,SoundEvents.FLINTANDSTEEL_USE,SoundSource.BLOCKS,1,.85F);
  w.sendParticles(ParticleTypes.FLAME,clicked.getX()+.5,clicked.getY()+.5,clicked.getZ()+.5,15,.2,.3,.2,.015);
 }
 @SubscribeEvent public static void tick(LevelTickEvent.Post e){if(e.getLevel() instanceof ServerLevel w&&w.getGameTime()%5==0)get(w).process(w);}
 private void process(ServerLevel w){
  for(var it=jobs.values().iterator();it.hasNext();){
   Job j=it.next();if(!loaded(w,j.corner))continue;
   if(!night(w)||!intact(w,j.corner)||nearBoss(w,j.corner)||w.getEntity(j.id)!=null){it.remove();setDirty();continue;}
   if(!clear(w,j.corner)){it.remove();setDirty();continue;}
   j.ticks=Math.min(WAIT,j.ticks+5);setDirty();
   if(j.ticks%10==0){
    int burning=Math.min(12,1+j.ticks*12/WAIT);
    for(int k=0;k<burning;k++){BlockPos p=j.corner.offset(RING.get(k));w.sendParticles(ParticleTypes.FLAME,p.getX()+.5,p.getY()+.45,p.getZ()+.5,4,.28,.35,.28,.02);}
    Vec3 c=center(j.corner);w.sendParticles(ParticleTypes.CLOUD,c.x,c.y+.25,c.z,8,.7,.25,.7,.02);w.sendParticles(ParticleTypes.SPLASH,c.x,c.y+.2,c.z,10,.65,.3,.65,.08);
   }
   if(j.ticks<WAIT)continue;
   var boss=KupalaContent.BOSS.get().create(w);if(boss==null){it.remove();setDirty();continue;}
   Vec3 c=center(j.corner);boss.setUUID(j.id);boss.moveTo(c.x,c.y,c.z,0,0);
   if(!w.noCollision(boss)){it.remove();setDirty();continue;}
   // Insert first; only successful summons consume flowers. Never destroy the water or soil.
   if(w.addFreshEntity(boss)){
    for(BlockPos off:RING){BlockPos p=j.corner.offset(off);BlockState state=w.getBlockState(p);if(!flower(state))continue;
     if(state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)){BlockPos upper=p.above();var above=w.getBlockState(upper);if(above.is(state.getBlock())&&above.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)&&above.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF)==DoubleBlockHalf.UPPER)w.setBlock(upper,Blocks.AIR.defaultBlockState(),3);}
     if(w.getBlockState(p).is(state.getBlock()))w.setBlock(p,Blocks.AIR.defaultBlockState(),3);
    }
    w.sendParticles(ParticleTypes.CLOUD,c.x,c.y+1,c.z,45,.8,1,.8,.06);w.playSound(null,j.corner,SoundEvents.FIRE_EXTINGUISH,SoundSource.HOSTILE,1.8F,.65F);
   }
   it.remove();setDirty();
  }
 }
 private void load(CompoundTag n){for(Tag raw:n.getList("Jobs",10)){if(jobs.size()>=LIMIT)break;CompoundTag t=(CompoundTag)raw;if(!t.hasUUID("Boss")||!t.hasUUID("Owner"))continue;Job j=new Job(BlockPos.of(t.getLong("Corner")),t.getUUID("Boss"),t.getUUID("Owner"));j.ticks=Math.clamp(t.getInt("Ticks"),0,WAIT);jobs.put(j.corner,j);}}
 @Override public CompoundTag save(CompoundTag n,HolderLookup.Provider r){ListTag list=new ListTag();for(Job j:jobs.values()){CompoundTag t=new CompoundTag();t.putLong("Corner",j.corner.asLong());t.putUUID("Boss",j.id);t.putUUID("Owner",j.owner);t.putInt("Ticks",j.ticks);list.add(t);}n.put("Jobs",list);return n;}
}
