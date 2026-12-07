package org.slavicmyths.verify_native;
import java.util.*;
import java.nio.file.Files;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.*;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
@EventBusSubscriber(modid="slavicmyths_posadnative")
public final class NetherBossSurvey {
 static final String[] IDS={"morovoy_raven_arena","morovoy_fire_zmey_arena"};
 static int target,index,loaded,failures;static StructureStart found;static long began;
 static final List<ChunkPos> cells=new ArrayList<>(),footprint=new ArrayList<>();static boolean done;
 @SubscribeEvent public static void tick(ServerTickEvent.Post event){
  if(done||!Boolean.getBoolean("netherboss.survey"))return;
  var server=event.getServer();var world=server.getLevel(Level.NETHER);
  try{
   if(target==IDS.length){Files.writeString(server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("posad-native.result"),failures==0?"PASS":"FAIL: missing arenas="+failures);done=true;server.halt(false);return;}
   var structure=world.registryAccess().registryOrThrow(Registries.STRUCTURE).get(ResourceLocation.fromNamespaceAndPath("slavicmyths",IDS[target]));
   if(cells.isEmpty()){
    began=System.nanoTime();var placement=org.slavicmyths.worldgen.StructureCandidates.placement(world,structure);
    for(int x=-12;x<=12;x++)for(int z=-12;z<=12;z++){
     var cp=placement.getPotentialStructureChunk(world.getSeed(),x*placement.spacing(),z*placement.spacing());
     if(Math.hypot(cp.getMiddleBlockX(),cp.getMiddleBlockZ())<=10000)cells.add(cp);
    }
    cells.sort(Comparator.comparingDouble(cp->Math.hypot(cp.getMiddleBlockX(),cp.getMiddleBlockZ())));
   }
   if(found==null){
    if(index>=cells.size()){
     System.out.println("NETHER_BOSS_NATIVE_NOT_FOUND seed="+world.getSeed()+" arena="+IDS[target]+" radius=10000 candidates="+index);
     failures++;
     target++;index=loaded=0;found=null;cells.clear();footprint.clear();return;
    }
    var cp=cells.get(index++);var chunk=world.getChunkSource().getChunk(cp.x,cp.z,ChunkStatus.STRUCTURE_STARTS,true);
    var start=chunk.getStartForStructure(structure);if(start==null||!start.isValid())return;found=start;
    var box=start.getBoundingBox();for(int x=box.minX()>>4;x<=box.maxX()>>4;x++)for(int z=box.minZ()>>4;z<=box.maxZ()>>4;z++)footprint.add(new ChunkPos(x,z));return;
   }
   if(loaded<footprint.size()){var cp=footprint.get(loaded++);world.getChunk(cp.x,cp.z);return;}
   String entity=target==0?"morovoy_raven":"morovoy_fire_zmey";
   var bosses=world.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,AABB.of(found.getBoundingBox()).inflate(32),e->net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).equals(ResourceLocation.fromNamespaceAndPath("slavicmyths",entity)));
   if(bosses.isEmpty())throw new IllegalStateException("Native arena has no living boss: "+entity);
   var at=bosses.getFirst().blockPosition();System.out.println("NETHER_BOSS_NATIVE_PASS seed="+world.getSeed()+" boss="+entity+" position="+at+" distance="+Math.hypot(at.getX(),at.getZ())+" candidates="+index+" searchSeconds="+(System.nanoTime()-began)/1e9);
   target++;index=loaded=0;found=null;cells.clear();footprint.clear();
  }catch(Throwable failure){done=true;System.out.println("NETHER_BOSS_NATIVE_FAIL seed="+world.getSeed()+" "+failure);try{Files.writeString(server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("posad-native.result"),"FAIL: "+failure);}catch(Exception ignored){}server.halt(false);}
 }
}
