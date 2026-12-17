package org.slavicmyths.world.dimensions.end;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.slavicmyths.world.dimensions.end.academy.AcademyCampusPlan;
import org.slavicmyths.world.structures.koschei.KoscheiCastleLoot;
import org.slavicmyths.world.structures.koschei.KoscheiCastlePalette;
import org.slavicmyths.world.structures.koschei.KoscheiCastlePlan;
import org.slavicmyths.worldgen.AcademyGenerationJobs;

public final class EndNaturalHomesFeature extends Feature<NoneFeatureConfiguration> {
    public EndNaturalHomesFeature(){super(NoneFeatureConfiguration.CODEC);}

    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var world=context.level();
        if(!world.getLevel().dimension().equals(Level.END)
                ||!(context.chunkGenerator().getBiomeSource() instanceof EndGenerationContext.Access access)
                ||access.slavicmyths$endContext()==null
                ||!world.getLevel().getServer().getWorldData().worldGenOptions().generateStructures())return false;
        int x0=context.origin().getX()&~15,z0=context.origin().getZ()&~15;
        var site=EndNaturalHomesLayout.at(world.getSeed(),x0,z0).orElse(null);
        if(site==null)return false;
        var b=site.bounds();
        if(b.maxY()>=world.getMaxBuildHeight()||b.minY()-1<world.getMinBuildHeight()
                ||!b.intersects(x0,z0,x0+15,z0+15))return false;
        var origin=site.origin();
        var campus=site.kind()==EndNaturalHomesLayout.Kind.ACADEMY?new AcademyCampusPlan(world.getSeed()^origin.asLong()):null;
        var pos=new BlockPos.MutableBlockPos();
        boolean placed=false,obstructed=false;
        for(int z=Math.max(z0,b.minZ());z<=Math.min(z0+15,b.maxZ());z++)
            for(int x=Math.max(x0,b.minX());x<=Math.min(x0+15,b.maxX());x++){
                int dx=x-origin.getX(),dz=z-origin.getZ();
                var castle=campus==null?KoscheiCastlePlan.column(dx,dz):null;
                double islandEdge=castle==null?2:castleIslandEdge(dx,dz);
                int islandBottom=origin.getY()-Math.max(1,(int)(20*(1-islandEdge)));
                for(int y=b.minY();y<=b.maxY();y++){
                    int dy=y-origin.getY();
                    pos.set(x,y,z);
                    BlockState state;
                    KoscheiCastlePlan.Material material=null;
                    if(campus!=null)state=AcademyGenerationJobs.plannedState(campus,dx,dy,dz);
                    else if(dy<0){
                        if(y<islandBottom||islandEdge>1)continue;
                        state=Blocks.END_STONE.defaultBlockState();
                    }else{
                        material=KoscheiCastlePlan.material(castle,dy);
                        if(material==null)continue;
                        state=KoscheiCastlePalette.state(material);
                    }
                    if(state.isAir())continue;
                    var previous=world.getBlockState(pos);
                    if(!previous.isAir()){
                        if(!previous.equals(state)&&!(campus==null&&dy<0&&previous.is(Blocks.END_STONE)))obstructed=true;
                        continue;
                    }
                    if(!put(world,pos,state)){obstructed=true;continue;}
                    placed=true;
                    if(campus!=null&&state.getBlock() instanceof net.minecraft.world.level.block.WallSignBlock)AcademyGenerationJobs.writePlannedSign(world,pos,campus,dx,dy,dz);
                    if(material!=null)KoscheiCastleLoot.initialize(world,pos,material);
                    if(!state.getFluidState().isEmpty())world.getChunk(pos).markPosForPostprocessing(pos.immutable());
                }
            }
        if(placed&&!obstructed){
            var marker=site.marker(x0>>4,z0>>4);
            var prior=world.getBlockState(marker);
            // The marker is below the planned footprint; native End stone may occupy that position.
            if(world.ensureCanWrite(marker)&&(prior.isAir()||prior.is(Blocks.END_STONE)))
                world.setBlock(marker,Blocks.STRUCTURE_VOID.defaultBlockState(),Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
        }
        return placed;
    }

    private static double castleIslandEdge(int x,int z){
        int tower=KoscheiCastlePlan.TOWER_CENTER;
        double centerIsland=Math.hypot(x,z)/65;
        double towerIsland=Math.hypot(Math.abs(x)-tower,Math.abs(z)-tower)/19;
        return Math.min(centerIsland,towerIsland);
    }

    private static boolean put(WorldGenLevel world,BlockPos pos,BlockState state){
        return world.ensureCanWrite(pos)&&world.getBlockState(pos).isAir()
            &&world.setBlock(pos,state,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
    }
}
