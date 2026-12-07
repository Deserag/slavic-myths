package org.slavicmyths.dungeon;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.*;
import net.neoforged.neoforge.gametest.*;
@GameTestHolder("slavicmyths_accessories278") @PrefixGameTestTemplate(false)
public final class StructureFrequencyGameTests {
 @GameTest(template="empty",timeoutTicks=2400) public static void normalWorldFrequencySurvey(GameTestHelper h){
  var w=h.getLevel();var generator=w.registryAccess().registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(net.minecraft.world.level.levelgen.presets.WorldPresets.NORMAL).value().createWorldDimensions().overworld();
  for(String name:List.of("slavicmyths:desert_trial_dungeon","slavicmyths:badlands_trial_dungeon","slavicmyths:winter_trial_dungeon","slavicmyths:savanna_trial_dungeon","slavicmyths:sun_temple","slavicmyths:basilisk_temple","minecraft:igloo","minecraft:desert_pyramid")){
   var structure=w.registryAccess().registryOrThrow(Registries.STRUCTURE).get(ResourceLocation.parse(name));h.assertTrue(structure!=null,"registered structure "+name);
   var set=w.registryAccess().registryOrThrow(Registries.STRUCTURE_SET).stream().filter(s->s.structures().stream().anyMatch(e->e.structure().value()==structure)).findFirst().orElseThrow();
   var placement=(net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement)set.placement();int cells=0,biomes=0,accepted=0;
   for(long seed:new long[]{5821555,20261205}){
    var state=RandomState.create(w.registryAccess().lookupOrThrow(Registries.NOISE_SETTINGS).getOrThrow(NoiseGeneratorSettings.OVERWORLD).value(),w.registryAccess().lookupOrThrow(Registries.NOISE),seed);
    for(int x=-4;x<4;x++)for(int z=-4;z<4;z++){
     cells++;var c=placement.getPotentialStructureChunk(seed,x*placement.spacing(),z*placement.spacing());var b=generator.getBiomeSource().getNoiseBiome((c.x<<2)+2,16,(c.z<<2)+2,state.sampler());if(structure.biomes().contains(b))biomes++;
     if(structure.generate(w.registryAccess(),generator,generator.getBiomeSource(),state,w.getStructureManager(),seed,c,0,w,structure.biomes()::contains).isValid())accepted++;
    }
   }
   System.out.println("STRUCTURE_FREQUENCY id="+name+" cells="+cells+" centerBiomeSamples="+biomes+" accepted="+accepted+" spacingChunks="+placement.spacing()+" sampledKm2="+(2*Math.pow(8*16*placement.spacing()/1000.0,2)));
  }
  for(String name:List.of("slavicmyths:basilisk_temple","minecraft:igloo")){
   long seed=5821555;var structure=w.registryAccess().registryOrThrow(Registries.STRUCTURE).get(ResourceLocation.parse(name));var set=w.registryAccess().registryOrThrow(Registries.STRUCTURE_SET).stream().filter(s->s.structures().stream().anyMatch(e->e.structure().value()==structure)).findFirst().orElseThrow();var placement=(net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement)set.placement();var state=RandomState.create(w.registryAccess().lookupOrThrow(Registries.NOISE_SETTINGS).getOrThrow(NoiseGeneratorSettings.OVERWORLD).value(),w.registryAccess().lookupOrThrow(Registries.NOISE),seed);boolean found=false;
   var c=placement.getPotentialStructureChunk(seed,(name.endsWith("igloo")?10:17)*placement.spacing(),(name.endsWith("igloo")?3:11)*placement.spacing());var start=structure.generate(w.registryAccess(),generator,generator.getBiomeSource(),state,w.getStructureManager(),seed,c,0,w,structure.biomes()::contains);if(start.isValid()){found=true;System.out.println("RELATED_STRUCTURE_NOISE id="+name+" seed="+seed+" bounds="+start.getBoundingBox());}
   h.assertTrue(found,"related/vanilla natural structure remains available in matching normal-world biome "+name);
  }h.succeed();
 }
}
