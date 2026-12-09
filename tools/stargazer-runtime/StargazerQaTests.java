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
import org.slavicmyths.entity.boss.end.stargazer.StarEncounter;
import org.slavicmyths.worldgen.StructureCandidates;
import org.slavicmyths.worldgen.StructureCoverageService;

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
        var rejected=new java.util.EnumMap<StructureCoverageService.Rejection,Integer>(StructureCoverageService.Rejection.class);
        for(int ring=0;ring<=10;ring++)for(int gx=-ring;gx<=ring;gx++)for(int gz=-ring;gz<=ring;gz++){
            if(Math.max(Math.abs(gx),Math.abs(gz))!=ring)continue;
            ChunkPos cp=placement.getPotentialStructureChunk(world.getSeed(),gx*placement.spacing(),gz*placement.spacing());
            if(!placement.applyAdditionalChunkRestrictions(cp.x,cp.z,world.getSeed()))continue;
            sampled++;var c=new Structure.GenerationContext(world.registryAccess(),generator,generator.getBiomeSource(),
                world.getChunkSource().randomState(),world.getStructureManager(),world.getSeed(),cp,world,structure.biomes()::contains);
            if(structure.findGenerationPoint(c).isEmpty()){
                var diag=StructureCoverageService.lastPlacement();
                if(diag!=null&&diag.lastReason()!=null)rejected.merge(diag.lastReason(),1,Integer::sum);
                continue;
            }
            var chunk=world.getChunk(cp.x,cp.z);var start=chunk.getAllStarts().get(structure);
            check(start!=null&&start.isValid(),"accepted candidate missing actual native start "+cp);
            var piece=start.getPieces().stream().filter(StarObservatoryPiece.class::isInstance).findFirst().orElseThrow();
            var origin=new BlockPos(cp.getMiddleBlockX(),StarObservatoryPlan.FLOOR_Y,cp.getMiddleBlockZ());
            var center=StarEncounter.arenaCenter(origin);
            var projector=StarEncounter.residentProjector(origin);
            for(int x=(center.getX()-48)>>4;x<=(center.getX()+48)>>4;x++)
                for(int z=(center.getZ()-48)>>4;z<=(center.getZ()+48)>>4;z++)world.getChunk(x,z);
            check(world.getBlockState(projector).is(StarObservatoryBlocks.PROJECTOR.get()),"generated projector absent");
            check(world.getBlockEntity(projector) instanceof ObservatoryProjectorBlock.Tile,"projector tile absent");
            check(piece.getBoundingBox().maxY()<world.getMaxBuildHeight(),"observatory exceeds build height");
            check(!world.isEmptyBlock(center.offset(7,-1,0))&&world.isEmptyBlock(center.offset(7,1,0)), "boss arena obstructed");
            for(int x=-16;x<=16;x++)for(int z=-16;z<=16;z++)if(x*x+z*z<=16*16){
                check(!world.isEmptyBlock(center.offset(x,-1,z)),"missing arena floor");
                for(int y=0;y<16;y++)check(world.isEmptyBlock(center.offset(x,y,z)),"blocked arena "+x+","+y+","+z);
            }
            for(int z=30;z<=43;z++){
                int y=48-Math.min(38,Math.max(0,z-33));
                for(int x=-5;x<=5;x++)for(int h=1;h<=8;h++)check(world.isEmptyBlock(origin.offset(x,y+h,z)),"blocked entrance");
            }
            System.out.println("OBSERVATORY_QA_PASS physical native structure seed="+world.getSeed()+" chunk="+cp+" sampled="+sampled+" bbox="+piece.getBoundingBox());
            // Exercise the actual indoor arena as well as the independent fixture.
            StarNativeQA.run(world,origin,(ObservatoryProjectorBlock.Tile)world.getBlockEntity(projector));
            t.succeed();return;
        }
        throw new GameTestAssertException("No accepted observatory in bounded 21x21 placement grid seed="+world.getSeed()+" sampled="+sampled+" rejected="+rejected);
    }
    @GameTest(template="empty",timeoutTicks=100)
    public static void manualObservatoryCommands(GameTestHelper t){
        var world=t.getLevel();var source=world.getServer().createCommandSourceStack().withLevel(world).withPermission(4);
        var dispatcher=world.getServer().getCommands().getDispatcher();
        for(String command:java.util.List.of("slavicmyths dev generate star_observatory","slavicmyths dev generate star_observatory 0 160 0","slavicmyths dev generate star_observatory force","slavicmyths dev generate star_observatory force 0 160 0","slavicmyths generation status","slavicmyths generation cancel")){
            var parsed=dispatcher.parse(command,source);
            check(!parsed.getReader().canRead()&&parsed.getContext().getCommand()!=null,"manual command not registered: "+command);
        }
        check(org.slavicmyths.worldgen.ObservatoryGenerationJobs.defaultOrigin(source).getY()==160,"Overworld default height");
        var end=world.getServer().getLevel(Level.END);
        check(end!=null&&org.slavicmyths.worldgen.ObservatoryGenerationJobs.defaultOrigin(source.withLevel(end)).getY()==90,"End default height");
        var origin=new BlockPos(0,160,0);var piece=new StarObservatoryPiece(origin,571L);
        check(piece.getBoundingBox().maxY()==312,"Overworld build height");
        check(piece.manualAffects(piece.manualColumn(70,0),185),"manual arena air clearance");
        t.succeed();
    }
    /** Independent disposable End arena: exercise the native boss even if placement fails. */
    @GameTest(template="empty",timeoutTicks=3000)
    public static void stargazerEncounterOnFixture(GameTestHelper t){
        var world=t.getLevel().getServer().getLevel(Level.END);
        check(world!=null,"missing End dimension");
        var origin=new BlockPos(0,180,0);
        var center=StarEncounter.arenaCenter(origin);
            var projector=StarEncounter.residentProjector(origin);
        for(int x=(center.getX()-48)>>4;x<=(center.getX()+48)>>4;x++)
            for(int z=(center.getZ()-48)>>4;z<=(center.getZ()+48)>>4;z++)world.getChunk(x,z);
        var floor=net.minecraft.world.level.block.Blocks.END_STONE_BRICKS.defaultBlockState();
        for(int x=-23;x<=23;x++)for(int z=-23;z<=23;z++)if(x*x+z*z<=23*23)
            world.setBlock(center.offset(x,-1,z),floor,2);
        world.setBlock(projector,StarObservatoryBlocks.PROJECTOR.get().defaultBlockState(),3);
        check(world.getBlockEntity(projector) instanceof ObservatoryProjectorBlock.Tile,"fixture projector missing");
        var tile=(ObservatoryProjectorBlock.Tile)world.getBlockEntity(projector);tile.bind(origin,StarObservatoryPlan.RESIDENT_DEVICE);
        StarNativeQA.run(world,origin,tile);
        t.succeed();
    }
}
