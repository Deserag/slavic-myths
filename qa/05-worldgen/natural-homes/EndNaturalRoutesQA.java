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
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.slavicmyths.world.dimensions.end.EndNaturalHomesLayout;
import org.slavicmyths.world.dimensions.end.EndRegionLayout;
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
    // Standing survival player (0.6 x 1.8 blocks), excluding dynamic mobs.
    private static boolean clearBody(ServerLevel w,double x,double feetY,double z){
        var body=new AABB(x-.3,feetY+.0001,z-.3,x+.3,feetY+1.8,z+.3);
        return !w.getBlockCollisions(null,body).iterator().hasNext();
    }
    private static void route(ServerLevel w,Site site,String id,int first,int last,IntFunction<BlockPos> point,Floor expected,List<String> failures){
        int tested=0,bad=0,bodySamples=0;var chunks=new HashSet<Long>();var examples=new ArrayList<String>();BlockPos previous=null;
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
            bodySamples++;
            if(!clearBody(w,pos.getX()+.5,pos.getY()+1D,pos.getZ()+.5)){
                ok=false;if(examples.size()<8)examples.add("standing body collision "+pos.toShortString());
            }
            if(previous!=null){
                int dx=local.getX()-previous.getX(),dz=local.getZ()-previous.getZ();
                if(Math.abs(dx)+Math.abs(dz)!=1||Math.abs(local.getY()-previous.getY())>1){
                    ok=false;if(examples.size()<8)examples.add("non-walkable step "+previous+" -> "+local);
                }
                // Independent collision shape sweep at quarter-block intervals.
                // At a one-block change, use the upper standing height to test
                // the horizontal part of a step/jump; not a claim of input physics.
                var from=site.origin().offset(previous);
                double feet=Math.max(from.getY(),pos.getY())+1D;
                for(int sample=1;sample<4;sample++){
                    double progress=sample/4D;
                    bodySamples++;
                    if(!clearBody(w,from.getX()+.5+dx*progress,feet,from.getZ()+.5+dz*progress)){
                        ok=false;if(examples.size()<8)examples.add("swept body collision "+from+" -> "+pos+" @ "+progress);
                    }
                }
            }
            previous=local;tested++;if(!ok)bad++;
        }
        System.out.println("END_ROUTE_RESULT seed="+w.getSeed()+" kind="+site.kind()+" id="+id+" checked="+tested+" chunks="+chunks.size()+" body_samples="+bodySamples+" failures="+bad+" origin="+site.origin()+" examples="+examples);
        if(bad>0||tested==0||chunks.isEmpty())failures.add(id+" "+bad+"/"+tested+" "+examples);
    }
    @GameTest(template="empty",timeoutTicks=300)
    public static void naturalHomeGridSpacing(GameTestHelper t){
        var w=end(t); long seed=w.getSeed();
        // Documented layout contract: 3 x 3 regions of 1024 blocks per grid,
        // centers at +512; exclude the inner 2550 radius and reserved biomes.
        var sites=new ArrayList<Site>();int empty=0,academy=0,koschei=0;
        for(int gz=-8;gz<=8;gz++)for(int gx=-8;gx<=8;gx++){
            int x=gx*3072,z=gz*3072;
            var site=EndNaturalHomesLayout.at(seed,x,z);
            for(int dx:new int[]{0,1536,3071})for(int dz:new int[]{0,1536,3071})
                t.assertTrue(site.equals(EndNaturalHomesLayout.at(seed,x+dx,z+dz)),
                        "inconsistent site within grid "+gx+","+gz);
            if(site.isEmpty()){empty++;continue;}
            var v=site.get();var p=v.origin();var bounds=v.bounds();
            t.assertTrue(Math.floorDiv(p.getX(),3072)==gx&&Math.floorDiv(p.getZ(),3072)==gz,
                    "site outside owning cell "+v);
            t.assertTrue(Math.floorMod(p.getX(),1024)==512&&Math.floorMod(p.getZ(),1024)==512,
                    "site not at region center "+v);
            t.assertTrue(radial(p)>=2550,"site inside excluded central radius "+v);
            t.assertTrue(EndRegionLayout.reservedKind(seed,Math.floorDiv(p.getX(),1024),
                    Math.floorDiv(p.getZ(),1024))==EndRegionLayout.Kind.VANILLA,
                    "natural site overlaps reserved custom biome "+v);
            t.assertTrue(bounds.minY()>=0&&bounds.maxY()<256,"site outside End build height "+v);
            t.assertTrue(EndNaturalHomesLayout.overlaps(seed,bounds),"site not recognized by overlap guard "+v);
            if(v.kind()==Kind.ACADEMY)academy++;else koschei++;
            sites.add(v);
        }
        double nearest=Double.POSITIVE_INFINITY,cross=Double.POSITIVE_INFINITY;
        for(int i=0;i<sites.size();i++)for(int j=i+1;j<sites.size();j++){
            var a=sites.get(i);var b=sites.get(j);
            double separation=Math.hypot((double)a.origin().getX()-b.origin().getX(),
                    (double)a.origin().getZ()-b.origin().getZ());
            t.assertTrue(separation>=1024&&!a.bounds().intersects(b.bounds()),
                    "natural home spacing/overlap violation "+a+" vs "+b);
            nearest=Math.min(nearest,separation);
            if(a.kind()!=b.kind())cross=Math.min(cross,separation);
        }
        t.assertTrue(academy>0&&koschei>0,"bounded seed missed one home kind");
        System.out.println("END_HOME_SPACING_PASS seed="+seed+" cells=289 academy="+academy
                +" koschei="+koschei+" empty="+empty+" nearest="+nearest+" cross_kind_nearest="+cross);
        t.succeed();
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
