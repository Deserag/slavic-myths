package org.slavicmyths.entity.boss.badlands.effect;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.badlands.ClayGolemBurialPlan;
import org.slavicmyths.badlands.ClayTemporaryTile;
import org.slavicmyths.entity.boss.badlands.ClayGolem;
import org.slavicmyths.registry.ModBlocks;
import static org.slavicmyths.entity.boss.badlands.rules.ClayGolemRules.*;

/** Temporary terrain ownership, transactional burial and trap lifetime. */
public final class ClayGolemTerrainHazards {
 private final List<Temporary> placed=new ArrayList<>();
 private final List<Trap> traps=new ArrayList<>();
 public record Temporary(BlockPos pos,long expires){}
 public record Trap(ClayGolemBurialPlan plan,long expires,int phase){}
 public List<Temporary> persistenceBlocks(){return placed;}
 public List<Trap> persistenceTraps(){return traps;}
 public void removeNear(ServerLevel w,ClayGolem boss,Vec3 at){for(Temporary t:List.copyOf(placed))if(Vec3.atCenterOf(t.pos()).distanceToSqr(at)<16)removeBlock(w,boss,t.pos());}
 private boolean free(ServerLevel w,ClayGolem boss,BlockPos p){return w.hasChunkAt(p)&&p.getY()>w.getMinBuildHeight()&&p.getY()<w.getMaxBuildHeight()&&w.getBlockState(p).isAir()&&w.getFluidState(p).isEmpty()&&w.getEntities(boss,new AABB(p),e->e instanceof LivingEntity&&e.isAlive()).isEmpty();}
 public boolean place(ServerLevel w,ClayGolem boss,BlockPos p,int ticks){
  if(!free(w,boss,p))return false;var b=ModBlocks.CLAY_GOLEM_TEMP.get();if(!w.setBlock(p,b.defaultBlockState(),3))return false;
  if(!(w.getBlockEntity(p) instanceof ClayTemporaryTile tile)){w.removeBlock(p,false);return false;}long expires=w.getGameTime()+ticks;tile.bind(boss.getUUID(),expires);w.scheduleTick(p,b,ticks);placed.add(new Temporary(p.immutable(),expires));return true;
 }
 public void burial(ServerLevel w,ClayGolem boss,Vec3 v,Predicate<ServerPlayer> valid,BiConsumer<ServerLevel,Vec3> dust){
  ClayGolemBurialPlan plan=ClayGolemBurialPlan.at(v.x,v.y,v.z);if(!plan.valid())return;
  List<BlockPos> shell=plan.shell().stream().map(c->new BlockPos(c.x(),c.y(),c.z())).toList();
  for(BlockPos b:shell)if(!free(w,boss,b))return;
  int duration=trapTicks(boss.phase());List<BlockPos> made=new ArrayList<>();
  for(BlockPos b:shell){if(!place(w,boss,b,duration)){for(BlockPos q:made)removeBlock(w,boss,q);return;}made.add(b);}
  traps.add(new Trap(plan,w.getGameTime()+duration,boss.phase()));
  for(ServerPlayer p:w.players())if(valid.test(p)&&inside(p,plan))p.hurt(boss.damageSources().mobAttack(boss),damage(BURIAL,boss.phase()));
  dust.accept(w,v);boss.playSound(SoundEvents.STONE_PLACE,1.7F,.6F);
 }
 private static boolean inside(ServerPlayer p,ClayGolemBurialPlan c){return new AABB(c.minX(),c.y(),c.minZ(),c.maxX()+1,c.y()+3,c.maxZ()+1).intersects(p.getBoundingBox());}
 private boolean ownsBlock(ServerLevel w,ClayGolem boss,BlockPos p){return w.hasChunkAt(p)&&w.getBlockEntity(p) instanceof ClayTemporaryTile tile&&tile.belongsTo(boss.getUUID());}
 private void removeBlock(ServerLevel w,ClayGolem boss,BlockPos p){if(ownsBlock(w,boss,p))w.removeBlock(p,false);}
 public void clear(ServerLevel w,ClayGolem boss){for(Temporary t:placed)removeBlock(w,boss,t.pos());placed.clear();traps.clear();}
 public void tick(ServerLevel w,ClayGolem boss,Predicate<ServerPlayer> valid){
  long now=w.getGameTime();placed.removeIf(t->t.expires()<=now||w.hasChunkAt(t.pos())&&!ownsBlock(w,boss,t.pos()));traps.removeIf(t->t.expires()<=now);
  if(now%20==0)for(Trap t:traps){
   boolean closed=t.plan().shell().stream().allMatch(c->ownsBlock(w,boss,new BlockPos(c.x(),c.y(),c.z())));
   if(closed)for(ServerPlayer p:w.players())if(valid.test(p)&&inside(p,t.plan()))p.hurt(boss.damageSources().mobAttack(boss),trapDot(t.phase()));
  }
 }
}
