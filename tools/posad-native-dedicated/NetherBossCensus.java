package org.slavicmyths.verify_native;
import java.util.*;
import java.nio.file.*;
import net.minecraft.server.level.*;
import net.minecraft.world.level.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
@EventBusSubscriber(modid="slavicmyths_posadnative")
public final class NetherBossCensus {
 static final Set<String> BOSSES=Set.of("bauk","cursed_mytar","viy","gneteya","tryaseya","agneya","ledeya","neveya","lomeya","morovoy_raven","morovoy_fire_zmey","morova_deva","trizna_prince","zharenitsa","magma_lord","posten");
 static final Map<UUID,Map<String,Object>> seen=new LinkedHashMap<>();
 static int cursor,ticks;static boolean done;static ServerPlayer player;static long began;
 static final int SIZE=Integer.getInteger("netherboss.censusSize",1000);
 static final int MIN_CHUNK=Math.floorDiv(-SIZE/2,16),MAX_CHUNK=Math.floorDiv(SIZE/2-1,16);
 static final int WIDTH=MAX_CHUNK-MIN_CHUNK+1,TOTAL=WIDTH*WIDTH;
 static void capture(ServerLevel world){for(var e:world.getAllEntities()){
  var id=BuiltInRegistries.ENTITY_TYPE.getKey(e.getType());
  if(!id.getNamespace().equals("slavicmyths")||!BOSSES.contains(id.getPath()))continue;
  seen.putIfAbsent(e.getUUID(),Map.of("boss",id.toString(),"x",e.getX(),"y",e.getY(),"z",e.getZ(),"distance",Math.hypot(e.getX(),e.getZ())));
 }}
 @SubscribeEvent public static void tick(ServerTickEvent.Post event){
  if(done||!Boolean.getBoolean("netherboss.census"))return;
  var server=event.getServer();var w=server.getLevel(Level.NETHER);
  try{
   if(player==null){began=System.nanoTime();server.setDifficulty(net.minecraft.world.Difficulty.NORMAL,true);player=NativePlayers.create(w,"BossCensus");}
   capture(w);ticks++;
   for(int batch=0;batch<4&&cursor<TOTAL;batch++){
    int x=cursor/WIDTH+MIN_CHUNK,z=cursor%WIDTH+MIN_CHUNK;cursor++;
    w.getChunk(x,z);
    player.setPos(x*16+8,64,z*16+8);player.tickCount=80;
    org.slavicmyths.netherboss.NetherEncounterSpawns.player(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(player));
    capture(w);
   }
   if(cursor%1024==0){
    System.out.println("BOSS_CENSUS_PROGRESS seed="+w.getSeed()+" chunks="+cursor+"/"+TOTAL+" bosses="+seen.size());
    Files.writeString(server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("boss-census-progress.json"),
     new com.google.gson.Gson().toJson(Map.of("seed",w.getSeed(),"chunks",cursor,"total",TOTAL,"entities",seen.values())));
   }
   if(cursor<TOTAL||ticks<TOTAL/4+6)return;
   var rows=new ArrayList<Map<String,Object>>();
   for(int size:SIZE>1000?new int[]{100,500,1000,SIZE}:new int[]{100,500,1000}){
    var counts=new TreeMap<String,Integer>();
    for(var row:seen.values())if(Math.abs(((Number)row.get("x")).doubleValue())<size/2D&&Math.abs(((Number)row.get("z")).doubleValue())<size/2D)counts.merge((String)row.get("boss"),1,Integer::sum);
    rows.add(Map.of("square_side_blocks",size,"counts",counts,"total",counts.values().stream().mapToInt(Integer::intValue).sum()));
   }
   var report=Map.of("seed",w.getSeed(),"generated_chunks",cursor,"elapsed_seconds",(System.nanoTime()-began)/1e9,"squares",rows,"entities",seen.values(),"method","Native FULL chunks; simulated player proximity; no summon, eggs or rituals; distances horizontal from 0,0");
   var root=server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT);
   Files.writeString(root.resolve("boss-census.json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(report));
   Files.writeString(root.resolve("posad-native.result"),"PASS");
   System.out.println("BOSS_CENSUS_COMPLETE seed="+w.getSeed()+" squares="+rows+" entities="+seen.size());done=true;server.halt(false);
  }catch(Throwable ex){done=true;ex.printStackTrace();server.halt(false);}
 }
}
