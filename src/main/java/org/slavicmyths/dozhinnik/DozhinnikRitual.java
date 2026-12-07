package org.slavicmyths.dozhinnik;

import org.slavicmyths.entity.boss.seasonal.dozhinnik.DozhinnikBoss;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.slavicmyths.registry.ModBlocks;
import org.slavicmyths.registry.ModItems;
/** Harvest rite, bounded local recognition. No calendar or summon item. */
@EventBusSubscriber(modid="slavicmyths")
public final class DozhinnikRitual {
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void invoke(PlayerInteractEvent.RightClickBlock e){
  if(e.isCanceled()||!(e.getLevel() instanceof ServerLevel w)||!e.getItemStack().is(ModItems.SICKLE.get())||!e.getEntity().mayBuild()||!w.getBlockState(e.getPos()).is(Blocks.HAY_BLOCK))return;
  BlockPos center=e.getPos();var crops=new LinkedHashMap<BlockPos,BlockState>();
  if(!w.dimension().equals(Level.OVERWORLD))return;
  for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++){BlockPos p=center.offset(x,0,z);if(!w.hasChunkAt(p)||!w.canSeeSky(p.above())||!e.getEntity().mayInteract(w,p))return;if(x==0&&z==0)continue;
   BlockState s=w.getBlockState(p);if(!(s.getBlock() instanceof CropBlock c)||!c.isMaxAge(s)||!w.getBlockState(p.below()).is(Blocks.FARMLAND)||!(s.is(Blocks.WHEAT)||s.is(ModBlocks.RYE_CROP.get())||s.is(ModBlocks.OAT_CROP.get())||s.is(ModBlocks.BARLEY_CROP.get())))return;crops.put(p,s);
  }
  e.setCanceled(true);e.setCancellationResult(InteractionResult.SUCCESS);
  long time=Math.floorMod(w.getDayTime(),24000L);if(time<12000||time>=13500){e.getEntity().displayClientMessage(Component.translatableWithFallback("dozhinnik.ritual.sunset","Обряд Дожинника доступен на закате."),true);return;}
  if(!w.getEntitiesOfClass(DozhinnikBoss.class,new AABB(center).inflate(54),DozhinnikBoss::isAlive).isEmpty())return;
  var boss=DozhinnikContent.BOSS.get().create(w);if(boss==null)return;Vec3 p=Vec3.atBottomCenterOf(center.above());boss.moveTo(p.x,p.y,p.z,0,0);
  if(!w.noCollision(boss)||!w.addFreshEntity(boss))return;
  // Only successful rites consume the final sheaf and harvest the mature field to growth stage one.
  w.setBlock(center,Blocks.AIR.defaultBlockState(),3);
  for(var entry:crops.entrySet())if(w.getBlockState(entry.getKey()).equals(entry.getValue()))w.setBlock(entry.getKey(),((CropBlock)entry.getValue().getBlock()).getStateForAge(1),3);
  if(!e.getEntity().isCreative())e.getItemStack().hurtAndBreak(1,e.getEntity(),LivingEntity.getSlotForHand(e.getHand()));
  w.sendParticles(ParticleTypes.HAPPY_VILLAGER,p.x,p.y+.5,p.z,80,3,.5,3,.02);w.playSound(null,center,SoundEvents.WOOD_BREAK,SoundSource.HOSTILE,1.8F,.65F);
 }
 private DozhinnikRitual(){}
}
