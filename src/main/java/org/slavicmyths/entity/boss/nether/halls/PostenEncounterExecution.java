package org.slavicmyths.entity.boss.nether.halls;

import java.util.UUID;
import java.nio.charset.StandardCharsets;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.losthalls.HallsWorldgen;
import org.slavicmyths.losthalls.PostenEncounters;

/** Stable arena identity and loaded-only clone reconciliation. Shared health stays in PostenEncounters. */
final class PostenEncounterExecution {
 private PostenEncounterExecution(){}
 static UUID manualArena(ServerLevel world,UUID entity){return UUID.nameUUIDFromBytes(("posten:manual:"+world.dimension().location()+":"+entity).getBytes(StandardCharsets.UTF_8));}
 static boolean canonicalNatural(ServerLevel world,UUID arena,BlockPos home,UUID body){if(!world.dimension().equals(Level.NETHER)||arena==null||home==null||body==null)return false;var plan=HallsWorldgen.plan(world.getSeed(),home.getX(),home.getZ());return arena.equals(plan.arenaId())&&home.equals(plan.arena())&&body.equals(UUID.nameUUIDFromBytes(("posten-body:"+arena).getBytes(StandardCharsets.UTF_8)));}
 static void reconcile(PostenMob owner,ServerLevel s,PostenEncounters.Snapshot state,BlockPos home,UUID arena,boolean manual){
  int cx=home.getX()>>4,cz=home.getZ()>>4;for(int x=cx-2;x<=cx+2;x++)for(int z=cz-2;z<=cz+2;z++)if(!s.hasChunk(x,z)||!s.areEntitiesLoaded(ChunkPos.asLong(x,z)))return;
  int i=0;for(var c:state.copies()){if(c.health()<=0||s.getEntity(c.entity())!=null){i++;continue;}BlockPos feet=home.offset(i%2==0?-4:4,0,i<2?-4:4);i++;Vec3 at=null;for(int dy:new int[]{0,1,-1,2,-2,3,-3}){Vec3 candidate=Vec3.atBottomCenterOf(feet.above(dy));if(owner.safe(s,candidate)){at=candidate;break;}}if(at==null)continue;var copy=PostenMob.TYPE.get().create(s);if(copy==null)continue;copy.setUUID(c.entity());copy.configureCopy(manual,arena,owner.getUUID(),home,c.mask().ordinal());copy.setHealth(c.health());copy.setPersistenceRequired();copy.moveTo(at.x,at.y,at.z,0,0);s.addFreshEntity(copy);}
 }
}
