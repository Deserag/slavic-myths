package org.slavicmyths.hellqa;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.slavicmyths.world.dimensions.end.*;
import org.slavicmyths.worldgen.StructureCandidates;

@GameTestHolder("slavicmyths_hellqa")
@PrefixGameTestTemplate(false)
public final class StargazerQaTests {
    private static void check(boolean yes,String message){if(!yes)throw new GameTestAssertException(message);}
    @GameTest(template="empty",timeoutTicks=3000)
    public static void nativeObservatoryAndStargazer(GameTestHelper t){
        var world=t.getLevel().getServer().getLevel(Level.END);
        check(world!=null,"missing End dimension");
        var registered=world.registryAccess().registryOrThrow(Registries.STRUCTURE)
            .get(ResourceLocation.fromNamespaceAndPath("slavicmyths","star_observatory"));
        check(registered instanceof StarObservatoryStructure,"native observatory structure registry");
        var structure=(StarObservatoryStructure)registered;var placement=StructureCandidates.placement(world,structure);
        check(placement!=null,"native observatory random-spread set");
        var generator=world.getChunkSource().getGenerator();int sampled=0;
        for(int ring=0;ring<=10;ring++)for(int gx=-ring;gx<=ring;gx++)for(int gz=-ring;gz<=ring;gz++){
            if(Math.max(Math.abs(gx),Math.abs(gz))!=ring)continue;
            ChunkPos cp=placement.getPotentialStructureChunk(world.getSeed(),gx*placement.spacing(),gz*placement.spacing());
            if(!placement.applyAdditionalChunkRestrictions(cp.x,cp.z,world.getSeed()))continue;
            sampled++;var c=new Structure.GenerationContext(world.registryAccess(),generator,generator.getBiomeSource(),
                world.getChunkSource().randomState(),world.getStructureManager(),world.getSeed(),cp,world,structure.biomes()::contains);
            if(structure.findGenerationPoint(c).isEmpty())continue;
            var chunk=world.getChunk(cp.x,cp.z);var start=chunk.getAllStarts().get(structure);
            check(start!=null&&start.isValid(),"accepted candidate missing actual native start "+cp);
            var piece=start.getPieces().stream().filter(StarObservatoryPiece.class::isInstance).findFirst().orElseThrow();
            var origin=new BlockPos(cp.getMiddleBlockX(),StarObservatoryPlan.FLOOR_Y,cp.getMiddleBlockZ());
            var center=origin.offset(63,25,0);
            for(int x=(center.getX()-24)>>4;x<=(center.getX()+24)>>4;x++)
                for(int z=(center.getZ()-24)>>4;z<=(center.getZ()+24)>>4;z++)world.getChunk(x,z);
            check(world.getBlockState(center).is(StarObservatoryBlocks.PROJECTOR.get()),"generated projector absent");
            check(world.getBlockEntity(center) instanceof ObservatoryProjectorBlock.Tile,"projector tile absent");
            check(piece.getBoundingBox().maxY()<world.getMaxBuildHeight(),"observatory exceeds build height");
            check(!world.isEmptyBlock(center.offset(-7,-1,0))&&world.isEmptyBlock(center.offset(-7,1,0)),"boss arena obstructed");
            System.out.println("OBSERVATORY_QA_PASS physical native structure seed="+world.getSeed()+" chunk="+cp+" sampled="+sampled+" bbox="+piece.getBoundingBox());
            org.slavicmyths.entity.boss.end.stargazer.StarNativeQA.run(world,origin,(ObservatoryProjectorBlock.Tile)world.getBlockEntity(center));
            t.succeed();return;
        }
        throw new GameTestAssertException("No accepted observatory in bounded 21x21 placement grid seed="+world.getSeed()+" sampled="+sampled);
    }
}
