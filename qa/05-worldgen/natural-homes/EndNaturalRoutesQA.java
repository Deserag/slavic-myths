package org.slavicmyths.hellqa;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.function.IntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.slavicmyths.world.dimensions.end.EndNaturalHomesLayout;
import org.slavicmyths.world.dimensions.end.EndNaturalHomesLayout.Kind;
import org.slavicmyths.world.dimensions.end.EndNaturalHomesLayout.Site;
import org.slavicmyths.world.dimensions.end.academy.AcademyCampusPlan;
import org.slavicmyths.world.structures.koschei.KoscheiCastlePlan;
import org.slavicmyths.world.structures.koschei.KoscheiCastlePalette;
import org.slavicmyths.worldgen.AcademyGenerationJobs;

@GameTestHolder("slavicmyths_hellqa")
@PrefixGameTestTemplate(false)
public final class EndNaturalRoutesQA {
    private static ServerLevel end(GameTestHelper t){
        var w=t.getLevel().getServer().getLevel(Level.END);
        t.assertTrue(w!=null,"missing End dimension");
        t.assertTrue(w.getServer().getWorldData().worldGenOptions().generateStructures(),"structures disabled");
        long seed=Long.parseLong(System.getProperty("hellqa.seed"));
        t.assertTrue(w.getSeed()==seed,"seed mismatch "+w.getSeed()+" expected "+seed);
        return w;
    }
    private static Site nearest(ServerLevel w,Kind kind){
        Site best=null;
        for(int gz=-4;gz<=4;gz++)for(int gx=-4;gx<=4;gx++){
            var site=EndNaturalHomesLayout.at(w.getSeed(),gx*EndNaturalHomesLayout.GRID,gz*EndNaturalHomesLayout.GRID).orElse(null);
            if(site!=null&&site.kind()==kind&&(best==null||radial(site.origin())<radial(best.origin())))best=site;
        }
        if(best==null)throw new IllegalStateException("No natural "+kind+" site in bounded search");
        return best;
    }
    private static double radial(BlockPos p){return Math.hypot(p.getX(),p.getZ());}
    private interface Floor {BlockState at(BlockPos local);}
    private static void route(ServerLevel w,Site site,String id,int first,int last,IntFunction<BlockPos> point,Floor expected,List<String> failures){
        int tested=0,bad=0;var chunks=new HashSet<Long>();var examples=new ArrayList<String>();BlockPos previous=null;
        for(int q=first;q<=last;q++){
            var local=point.apply(q);var pos=site.origin().offset(local);
            int cx=pos.getX()>>4,cz=pos.getZ()>>4;long key=((long)cx<<32)|(cz&0xffffffffL);
            var chunk=w.getChunk(cx,cz);boolean ok=true;
            if(chunks.add(key)&&!chunk.getBlockState(site.marker(cx,cz)).is(Blocks.STRUCTURE_VOID)){
                ok=false;if(examples.size()<8)examples.add("missing completion marker "+cx+","+cz);
            }
            var want=expected.at(local);var actual=chunk.getBlockState(pos);
            if(want==null||want.isAir()||!actual.is(want.getBlock())||
                    (want.getBlock() instanceof StairBlock&&actual.getValue(StairBlock.FACING)!=want.getValue(StairBlock.FACING))){
                ok=false;if(examples.size()<8)examples.add("floor "+pos.toShortString()+" expected "+want+" actual "+actual);
            }
            for(int y=1;y<=2;y++)if(!chunk.getBlockState(pos.above(y)).isAir()){
                ok=false;if(examples.size()<8)examples.add("blocked headroom "+pos.above(y).toShortString()+" "+chunk.getBlockState(pos.above(y)));
            }
            if(previous!=null&&Math.abs(local.getY()-previous.getY())>1){ok=false;if(examples.size()<8)examples.add("step too high at "+pos.toShortString());}
            previous=local;tested++;if(!ok)bad++;
        }
        System.out.println("END_ROUTE_RESULT seed="+w.getSeed()+" kind="+site.kind()+" id="+id+" checked="+tested+" chunks="+chunks.size()+" failures="+bad+" origin="+site.origin()+" examples="+examples);
        if(bad>0||tested==0||chunks.isEmpty())failures.add(id+" "+bad+"/"+tested+" "+examples);
    }
    @GameTest(template="empty",timeoutTicks=2400)
    public static void naturalAcademyConnectors(GameTestHelper t){
        var w=end(t);var site=nearest(w,Kind.ACADEMY);var plan=new AcademyCampusPlan(w.getSeed()^site.origin().asLong());
        Floor floor=p->AcademyGenerationJobs.plannedState(plan,p.getX(),p.getY(),p.getZ());
        var failures=new ArrayList<String>();
        route(w,site,"training",-150,-90,x->new BlockPos(x,plan.bridgeFloor(x),0),floor,failures);
        route(w,site,"library",90,156,x->new BlockPos(x,plan.libraryBridgeFloor(x),0),floor,failures);
        route(w,site,"alchemy",-168,-76,z->new BlockPos(0,plan.alchemyBridgeFloor(z),z),floor,failures);
        route(w,site,"dormitory",76,170,z->new BlockPos(0,plan.dormBridgeFloor(z),z),floor,failures);
        t.assertTrue(failures.isEmpty(),"Academy native connector failures "+failures);
        System.out.println("END_ACADEMY_ROUTES_PASS seed="+w.getSeed()+" routes=4");t.succeed();
    }
    @GameTest(template="empty",timeoutTicks=2400)
    public static void naturalKoscheiConnectors(GameTestHelper t){
        var w=end(t);var site=nearest(w,Kind.KOSCHEI);
        Floor floor=p->{var m=KoscheiCastlePlan.material(KoscheiCastlePlan.column(p.getX(),p.getZ()),p.getY());return m==null?null:KoscheiCastlePalette.state(m);};
        var failures=new ArrayList<String>();
        for(int sx:new int[]{-1,1})for(int sz:new int[]{-1,1})for(boolean upper:new boolean[]{false,true}){
            // Alternating orthogonal steps along the diagonal centerline.
            route(w,site,"bridge_"+sx+"_"+sz+"_"+upper,90,166,q->{
                int u=q/2;return new BlockPos(sx*(u+q%2),KoscheiCastlePlan.bridgeY(u,upper),sz*u);
            },floor,failures);
        }
        for(int sign:new int[]{-1,1})route(w,site,"balcony_"+sign,39,48,z->new BlockPos(0,KoscheiCastlePlan.ARENA_Y,sign*z),floor,failures);
        t.assertTrue(failures.isEmpty(),"Koschei native connector failures "+failures);
        System.out.println("END_KOSCHEI_ROUTES_PASS seed="+w.getSeed()+" routes=10");t.succeed();
    }
}
