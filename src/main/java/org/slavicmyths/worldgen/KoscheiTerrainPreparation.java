package org.slavicmyths.worldgen;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import org.slavicmyths.content.runes.tools.ToolLogOrigins;
import org.slavicmyths.world.structures.koschei.KoscheiFoundationPlan;

/** Survey only. The caller preflights and reserves the entire site before any write.
 * Never used automatically in existing chunks. Only the explicit dev prepare command calls this class.
 */
final class KoscheiTerrainPreparation {
    record Change(BlockPos pos,BlockState before,BlockState after){}
    private static IllegalStateException fail(String reason,BlockPos p){
        return new IllegalStateException(reason+": "+p.toShortString());
    }
    private static boolean sturdy(ServerLevel w,BlockPos p,BlockState s){
        return s.getFluidState().isEmpty()&&s.isFaceSturdy(w,p,Direction.UP);
    }
    private static boolean safe(ServerLevel w,BlockPos p,BlockState s){
        return !s.hasBlockEntity()&&!s.is(Blocks.BEDROCK)&&
            !ToolLogOrigins.get(w).blocked(p)&&LighthouseGenerationJobs.replaceable(s,false)&&
            (s.getFluidState().isEmpty()||s.getFluidState().is(FluidTags.WATER));
    }
    private static boolean reusable(ServerLevel w,BlockPos p,BlockState s){
        return sturdy(w,p,s)&&safe(w,p,s)&&!s.is(net.neoforged.neoforge.common.Tags.Blocks.ORES)&&
            !LandTerrain.vegetation(s);
    }
    private static BlockState filler(ServerLevel w,BlockPos ground,BlockState top){
        if(top.is(Blocks.SAND))return Blocks.SANDSTONE.defaultBlockState();
        if(top.is(Blocks.RED_SAND))return Blocks.RED_SANDSTONE.defaultBlockState();
        if(top.is(Blocks.GRASS_BLOCK))return Blocks.DIRT.defaultBlockState();
        for(int dy=0;dy<=5&&ground.getY()-dy>=w.getMinBuildHeight();dy++){
            BlockPos p=ground.below(dy);
            BlockState s=w.getBlockState(p);
            if(reusable(w,p,s)&&!(s.getBlock() instanceof FallingBlock)&&
                !s.is(Blocks.ICE)&&!s.is(Blocks.PACKED_ICE)&&!s.is(Blocks.BLUE_ICE))
                return s.getBlock().defaultBlockState();
        }
        throw fail("Не найдена устойчивая местная порода",ground);
    }
    private static void add(ServerLevel w,List<Change> changes,BlockPos p,BlockState after){
        BlockState before=w.getBlockState(p);
        if(before.equals(after))return;
        if(!safe(w,p,before))throw fail("Защищённый или неприродный блок",p);
        changes.add(new Change(p.immutable(),before,after));
    }
    static List<Change> survey(ServerLevel w,BlockPos origin,int x,int z){
        int d=KoscheiFoundationPlan.distance(x-origin.getX(),z-origin.getZ());
        if(d>=KoscheiFoundationPlan.MARGIN)return List.of();
        int base=origin.getY()-1;
        int g=LandTerrain.ground(w,x,z);
        BlockPos ground=new BlockPos(x,g,z);
        if(g<=w.getMinBuildHeight()||Math.abs(base-g)>KoscheiFoundationPlan.MAX_DELTA)
            throw fail("Слишком большой перепад или пустота под башней",ground);
        BlockState top=w.getBlockState(ground);
        if(!reusable(w,ground,top))throw fail("Неустойчивый или защищённый грунт",ground);
        int target=KoscheiFoundationPlan.target(g,base,d);
        int surface=w.getHeight(Heightmap.Types.WORLD_SURFACE,x,z)-1;
        if(d>0&&target==g)return List.of(); // outer columns unchanged
        if(surface-g>KoscheiFoundationPlan.MAX_COVER)
            throw fail("Слишком высокий выступ/растительность",ground);
        int water=0;
        for(int yy=g+1;yy<=surface;yy++){
            BlockPos p=new BlockPos(x,yy,z);
            var f=w.getFluidState(p);
            if(!f.isEmpty()){
                if(!f.is(FluidTags.WATER)||++water>KoscheiFoundationPlan.MAX_WATER||target<yy)
                    throw fail("Глубокая вода, лава или затапливаемое основание",p);
            }
        }
        if(target<g){
            BlockPos support=new BlockPos(x,target-1,z);
            if(!sturdy(w,support,w.getBlockState(support)))throw fail("Полость под срезом",support);
        }
        BlockState fill=filler(w,ground,top);
        BlockState cap=top.is(net.neoforged.neoforge.common.Tags.Blocks.ORES)?fill:top.getBlock().defaultBlockState();
        if(d==0||cap.getBlock() instanceof FallingBlock)cap=d==0?fill:cap;
        List<Change> result=new ArrayList<>();
        // Cut from top down; fill from stable ground upwards. Only the tower bases and transition strips are modified.
        for(int yy=surface;yy>target;yy--)
            add(w,result,new BlockPos(x,yy,z),Blocks.AIR.defaultBlockState());
        for(int yy=g+1;yy<target;yy++)
            add(w,result,new BlockPos(x,yy,z),fill);
        if(target!=g||d==0)
            add(w,result,new BlockPos(x,target,z),cap);
        return result;
    }
    static boolean unchanged(ServerLevel w,Change c){
        return w.getBlockState(c.pos()).equals(c.before())&&safe(w,c.pos(),c.before());
    }
    private KoscheiTerrainPreparation(){}
}
