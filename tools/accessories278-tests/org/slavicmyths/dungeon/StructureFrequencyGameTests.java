package org.slavicmyths.dungeon;

import java.util.List;
import net.minecraft.gametest.framework.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("slavicmyths_accessories278") @PrefixGameTestTemplate(false)
public final class StructureFrequencyGameTests {
 private static final List<String> IDS=List.of("slavicmyths:desert_trial_dungeon","slavicmyths:badlands_trial_dungeon","slavicmyths:winter_trial_dungeon","slavicmyths:savanna_trial_dungeon","slavicmyths:sun_temple","slavicmyths:basilisk_temple","minecraft:igloo","minecraft:desert_pyramid");
 private static final long[] SEEDS={5821555,20261205};
 // Valid higher-priority neighbors only. Desert 1 -> 4 on 8138d116, run 52497743683.
 // The independent four-region availability test still requires a valid start in every region.
 private static final int[] BASELINE_ACCEPTED={4,1,1,0,0,1,0,1};
 @GameTest(template="empty",timeoutTicks=2400) public static void normalWorldFrequencySurvey(GameTestHelper h){
  var w=h.getLevel();
  var generator=w.registryAccess().registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(net.minecraft.world.level.levelgen.presets.WorldPresets.NORMAL).value().createWorldDimensions().overworld();
  // Preserve all 1024 placement samples and two natural-availability witnesses.
  // Never run the entire survey inside one server tick or off-thread against a live world.
  var survey=new Survey(h,w,generator);
  h.onEachTick(survey::step);
 }
 // Independent of the exact 8x8 snapshot. This estimates valid starts among placement
 // candidates, not final generated chunks or encounters per hour of travel.
 @GameTest(template="empty",timeoutTicks=3000)
 public static void regionalPlacementSurvey(GameTestHelper h){
  var w=h.getLevel();
  var generator=w.registryAccess().registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(net.minecraft.world.level.levelgen.presets.WorldPresets.NORMAL).value().createWorldDimensions().overworld();
  var probe=new Survey(h,w,generator);
  h.onEachTick(new Runnable(){
   final long[] seeds={5821555L,20261205L,73419037L,-3891245L};
   int type,world,cell,biomes,valid,total,nearRejected;
   final java.util.List<String> missing=new java.util.ArrayList<>();
   public void run(){
    if(type>=6)return;
    long begin=System.nanoTime();
    for(int i=0;i<6;i++){
     String name=IDS.get(type);
     long seed=seeds[world];
     if(cell==0)probe.select(name,seed);
     int spacing=probe.placement.spacing();
     var c=probe.placement.getPotentialStructureChunk(seed,(cell/16-8)*spacing,(cell%16-8)*spacing);
     var center=generator.getBiomeSource().getNoiseBiome((c.x<<2)+2,16,(c.z<<2)+2,probe.state.sampler());
     if(probe.structure.biomes().contains(center))biomes++;
     if(probe.generate(seed,c).isValid()){valid++;if(verifyNeighbors(probe,seed,c,name))nearRejected++;}
     total++;
     if(++cell==256){
      cell=0;
      if(++world==seeds.length){
       System.out.println("WIDE_SURVEY "+name+" candidates=1024 biome="+biomes+" starts="+valid+" nearRejected="+nearRejected+" spacing="+spacing+" areaKm2="+(1024*Math.pow(16*spacing/1000.0,2)));
       if(type<4&&valid==0)missing.add(name);
       world=0;biomes=0;valid=0;nearRejected=0;
       if(++type==6){
        h.assertTrue(total==6144&&missing.isEmpty(),"survey candidates="+total+" missing trial regions="+missing);
        h.succeed();
       }
      }
      return;
     }
     if(System.nanoTime()-begin>25_000_000L)return;
    }
   }
  });
 }
 private static final List<String> MESA=List.of("malachite_kingdom","badlands_mountain_mine","basilisk_temple","badlands_trial_dungeon");
 private static final List<String> SAND=List.of("four_winds_palace","sun_temple","lost_oasis","indrik_lair","desert_trial_dungeon");

 // Independently enumerate higher-priority starts around each accepted origin. No
 // production candidate filter: a skipped real neighbor must fail this test.
 private static boolean verifyNeighbors(Survey probe,long seed,ChunkPos at,String name){
  String key=ResourceLocation.parse(name).getPath();
  var order=MESA.contains(key)?MESA:SAND;
  int radius=order==MESA?14:10;
  boolean rejected=false;
  for(int rank=0;rank<order.indexOf(key);rank++){
   var other=new Survey(probe.h,probe.w,probe.generator);
   other.select("slavicmyths:"+order.get(rank),seed);
   int step=other.placement.spacing();
   int x=Math.floorDiv(at.x,step),z=Math.floorDiv(at.z,step);
   for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++){
    var pos=other.placement.getPotentialStructureChunk(seed,(x+dx)*step,(z+dz)*step);
    if(Math.max(Math.abs(at.x-pos.x),Math.abs(at.z-pos.z))>radius||!other.placement.applyAdditionalChunkRestrictions(pos.x,pos.z,seed))continue;
    probe.h.assertTrue(!other.generate(seed,pos).isValid(),"regional overlap "+seed+" "+name+" "+at+" "+order.get(rank)+" "+pos);
    rejected=true;
   }
  }
  return rejected;
 }

 @GameTest(template="empty",timeoutTicks=5000)
 public static void regionalBossTerrainSurvey(GameTestHelper h){
  var w=h.getLevel();
  var generator=w.registryAccess().registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(net.minecraft.world.level.levelgen.presets.WorldPresets.NORMAL).value().createWorldDimensions().overworld();
  var probe=new Survey(h,w,generator);
  var ids=List.of("malachite_kingdom","badlands_mountain_mine","four_winds_palace","lost_oasis","indrik_lair");
  h.onEachTick(new Runnable(){
   int type,cell,eligible,valid;
   final java.util.Map<String,Integer> rejected=new java.util.TreeMap<>();
   public void run(){
    if(type==ids.size())return;
    long seed=SEEDS[(cell/1024)%SEEDS.length]+(cell/2048)*73419037L;
    String id="slavicmyths:"+ids.get(type);
    if(cell%1024==0)probe.select(id,seed);
    int spacing=probe.placement.spacing();
    // Targeted habitat checks, not a population density estimate.
    for(int i=0;i<32;i++){
     var c=probe.placement.getPotentialStructureChunk(seed,(cell%1024/32-16)*spacing,(cell%32-16)*spacing);
     var b=generator.getBiomeSource().getNoiseBiome((c.x<<2)+2,16,(c.z<<2)+2,probe.state.sampler());
     boolean match=probe.structure.biomes().contains(b);
     if(match){
      eligible++;
      var generated=probe.generate(seed,c);
      if(generated.isValid()){
       h.assertTrue(org.slavicmyths.worldgen.StructureCoverageService.referencesFit(c,generated.getPieces()),"native reference range "+id+" "+c);
       if(type==0)System.out.println("KINGDOM_SITE seed="+seed+" owner="+c+" bounds="+generated.getBoundingBox());
       if(valid++==0)System.out.println("BOSS_WITNESS "+id+" seed="+seed+" chunk="+c+" block="+c.getMiddleBlockX()+","+c.getMiddleBlockZ());
       verifyNeighbors(probe,seed,c,id);
      }else if(type<2){
       var diag=org.slavicmyths.worldgen.StructureCoverageService.lastPlacement();
       if(diag!=null)for(String stage:diag.lastMeasurements().keySet())rejected.merge(stage,1,Integer::sum);
      }
     }
     if(++cell==(type==0?16384:type==1?8192:2048)){
      System.out.println("BOSS_SURVEY "+id+" centerMatches="+eligible+" starts="+valid+" lastAttempt="+rejected);
      rejected.clear();
      h.assertTrue(eligible>0&&valid>0,"no natural placement for "+id+" in "+eligible+" eligible centers");
      cell=eligible=valid=0;
      if(++type==ids.size())h.succeed();
      return;
     }
     if(match||cell%1024==0)return;
    }
   }
  });
 }
 private static final class Survey{
  final GameTestHelper h;
  final net.minecraft.server.level.ServerLevel w;
  final ChunkGenerator generator;
  int typeIndex,seedIndex,cell,biomes,accepted,witness,examined;
  final java.util.List<String> mismatches=new java.util.ArrayList<>();
  boolean done;
  long totalNanos,maxNanos;
  int slowSamples;
  int heightChecks;
  Structure structure;
  RandomSpreadStructurePlacement placement;
  RandomState state;
  Survey(GameTestHelper h,net.minecraft.server.level.ServerLevel w,ChunkGenerator generator){this.h=h;this.w=w;this.generator=generator;}
  void select(String name,long seed){
   structure=w.registryAccess().registryOrThrow(Registries.STRUCTURE).get(ResourceLocation.parse(name));
   h.assertTrue(structure!=null,"registered structure "+name);
   var set=w.registryAccess().registryOrThrow(Registries.STRUCTURE_SET).stream().filter(s->s.structures().stream().anyMatch(e->e.structure().value()==structure)).findFirst().orElseThrow();
   placement=(RandomSpreadStructurePlacement)set.placement();
   state=RandomState.create(w.registryAccess().lookupOrThrow(Registries.NOISE_SETTINGS).getOrThrow(NoiseGeneratorSettings.OVERWORLD).value(),w.registryAccess().lookupOrThrow(Registries.NOISE),seed);
  }
  net.minecraft.world.level.levelgen.structure.StructureStart generate(long seed,ChunkPos c){
   return structure.generate(w.registryAccess(),generator,generator.getBiomeSource(),state,w.getStructureManager(),seed,c,0,w,structure.biomes()::contains);
  }
  void step(){
   if(done)return;
   if(typeIndex<IDS.size()){
    String name=IDS.get(typeIndex);long seed=SEEDS[seedIndex];
    if(cell==0)select(name,seed);
    int x=-4+cell/8,z=-4+cell%8;
    var c=placement.getPotentialStructureChunk(seed,x*placement.spacing(),z*placement.spacing());
    var b=generator.getBiomeSource().getNoiseBiome((c.x<<2)+2,16,(c.z<<2)+2,state.sampler());
    if(structure.biomes().contains(b))biomes++;
    // Check native height semantics independently, outside the per-candidate timing.
    if(cell==0||cell==32){
     var context=new Structure.GenerationContext(w.registryAccess(),generator,generator.getBiomeSource(),state,w.getStructureManager(),seed,c,w,structure.biomes()::contains);
     try(var samples=org.slavicmyths.worldgen.StructureCoverageService.sampleTerrain(context)){
      for(var map:List.of(Heightmap.Types.OCEAN_FLOOR_WG,Heightmap.Types.WORLD_SURFACE_WG)){
       int px=c.getMiddleBlockX(),pz=c.getMiddleBlockZ();
       int nativeHeight=generator.getBaseHeight(px,pz,map,w,state);
       int cached=org.slavicmyths.worldgen.StructureCoverageService.singleBaseHeight(generator,px,pz,map,w,state);
       h.assertTrue(nativeHeight==cached,"exact vanilla terrain height "+name+" "+c+" "+map);
       h.assertTrue(cached==org.slavicmyths.worldgen.StructureCoverageService.singleBaseHeight(generator,px,pz,map,w,state),"cached height changed");
       heightChecks++;
      }
     }
    }
    long before=System.nanoTime();
    var start=generate(seed,c);long duration=System.nanoTime()-before;
    totalNanos+=duration;maxNanos=Math.max(maxNanos,duration);
    if(duration>50_000_000L)slowSamples++;
    if(start.isValid()){accepted++;if(name.endsWith("basilisk_temple"))System.out.println("BASILISK_WITNESS seed="+seed+" cell="+x+","+z);}
    if(duration>500_000_000L)System.out.println("STRUCTURE_FREQUENCY_SLOW id="+name+" seed="+seed+" chunk="+c+" ms="+duration/1e6);
    examined++;
    if(++cell==64){
     cell=0;
     if(++seedIndex==SEEDS.length){
      System.out.println("STRUCTURE_FREQUENCY id="+name+" cells="+(64*SEEDS.length)+" centerBiomeSamples="+biomes+" accepted="+accepted+" spacingChunks="+placement.spacing()+" sampledKm2="+(2*Math.pow(8*16*placement.spacing()/1000.0,2)));
      System.out.println("STRUCTURE_FREQUENCY_TIMING id="+name+" mean_ms="+totalNanos/1e6/(64*SEEDS.length)+" max_ms="+maxNanos/1e6+" over50="+slowSamples);
      if(accepted!=BASELINE_ACCEPTED[typeIndex])mismatches.add(name+" expected="+BASELINE_ACCEPTED[typeIndex]+" actual="+accepted);
      seedIndex=0;biomes=0;accepted=0;totalNanos=0;maxNanos=0;slowSamples=0;typeIndex++;
     }
    }
    return;
   }
   String name=List.of("slavicmyths:basilisk_temple","minecraft:igloo").get(witness);
   long seed=witness==0?20261205:5821555;select(name,seed);
   var c=placement.getPotentialStructureChunk(seed,(name.endsWith("igloo")?10:3)*placement.spacing(),(name.endsWith("igloo")?3:-4)*placement.spacing());
   var start=generate(seed,c);boolean found=start.isValid();
   if(found)System.out.println("RELATED_STRUCTURE_NOISE id="+name+" seed="+seed+" bounds="+start.getBoundingBox());
   if(!found)mismatches.add("missing witness "+name);
   if(++witness==2){
    h.assertTrue(examined==IDS.size()*SEEDS.length*64,"complete frequency survey");
    h.assertTrue(heightChecks==64,"complete exact height checks");
    done=true;System.out.println("STRUCTURE_FREQUENCY_COMPLETE cells="+examined+" witnesses="+witness+" height_checks="+heightChecks);
    h.assertTrue(mismatches.isEmpty(),"fixed-seed placement regressions "+mismatches);
    h.succeed();
   }
  }
 }
}
