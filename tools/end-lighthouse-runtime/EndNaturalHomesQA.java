package org.slavicmyths.hellqa;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.slavicmyths.world.dimensions.end.EndNaturalHomesLayout;
import org.slavicmyths.world.dimensions.end.EndNaturalHomesLayout.Kind;
import org.slavicmyths.world.dimensions.end.EndNaturalHomesLayout.Site;
import org.slavicmyths.world.dimensions.end.EndRegionLayout;
import org.slavicmyths.world.dimensions.end.academy.AcademyCampusPlan;
import org.slavicmyths.world.structures.koschei.KoscheiCastlePalette;
import org.slavicmyths.world.structures.koschei.KoscheiCastlePlan;
import org.slavicmyths.worldgen.AcademyGenerationJobs;

@GameTestHolder("slavicmyths_hellqa")
@PrefixGameTestTemplate(false)
public final class EndNaturalHomesQA {
    private static void check(boolean yes,String message){if(!yes)throw new GameTestAssertException(message);}
    private static long key(int x,int z){return ((long)x<<32)|(z&0xffffffffL);}
    private static double distance(BlockPos a,BlockPos b){return Math.hypot((double)a.getX()-b.getX(),(double)a.getZ()-b.getZ());}
    private static double radial(BlockPos a){return Math.hypot(a.getX(),a.getZ());}

    @GameTest(template="empty",timeoutTicks=200)
    public static void layoutCensus(GameTestHelper t){
        int grid=EndNaturalHomesLayout.GRID,empty=0;
        var counts=new EnumMap<Kind,Integer>(Kind.class);
        var nearest=new EnumMap<Kind,List<Double>>(Kind.class);
        for(var kind:Kind.values())nearest.put(kind,new ArrayList<>());
        double sameMin=Double.POSITIVE_INFINITY,mixedMin=Double.POSITIVE_INFINITY;
        for(long seed=0;seed<100;seed++){
            var sites=new HashMap<Long,Site>();
            var first=new EnumMap<Kind,Double>(Kind.class);
            for(int gz=-10;gz<=10;gz++)for(int gx=-10;gx<=10;gx++){
                var site=EndNaturalHomesLayout.at(seed,gx*grid,gz*grid).orElse(null);
                if(site==null){empty++;continue;}
                var at=site.origin();var box=site.bounds();
                check(radial(at)>=2550,"candidate inside protected radius "+at);
                check(Math.floorDiv(at.getX(),grid)==gx&&Math.floorDiv(at.getZ(),grid)==gz,"candidate outside its grid");
                check(EndRegionLayout.reservedKind(seed,Math.floorDiv(at.getX(),1024),Math.floorDiv(at.getZ(),1024))==EndRegionLayout.Kind.VANILLA,"candidate in custom biome cell");
                check(box.minY()-1>=0&&box.maxY()<256,"candidate outside End build height "+box);
                check(EndNaturalHomesLayout.at(seed,at.getX(),at.getZ()).orElseThrow().equals(site),"unstable candidate");
                check(EndNaturalHomesLayout.overlaps(seed,box),"reservation missing");
                sites.put(key(gx,gz),site);counts.merge(site.kind(),1,Integer::sum);
                first.merge(site.kind(),radial(at),Math::min);
            }
            for(var kind:Kind.values()){
                check(first.containsKey(kind),"missing "+kind+" in sampled grid seed="+seed);
                nearest.get(kind).add(first.get(kind));
            }
            for(int gz=-10;gz<=10;gz++)for(int gx=-10;gx<=10;gx++){
                var a=sites.get(key(gx,gz));if(a==null)continue;
                for(int dz=-1;dz<=1;dz++)for(int dx=-1;dx<=1;dx++){
                    if(dx==0&&dz==0)continue;
                    var b=sites.get(key(gx+dx,gz+dz));if(b==null)continue;
                    check(!a.bounds().intersects(b.bounds()),"neighboring complexes overlap");
                    double d=distance(a.origin(),b.origin());
                    if(a.kind()==b.kind())sameMin=Math.min(sameMin,d);else mixedMin=Math.min(mixedMin,d);
                }
            }
        }
        System.out.println("END_HOMES_CENSUS seeds=100 regions=44100 counts="+counts+" empty="+empty+" sameMin="+sameMin+" mixedMin="+mixedMin);
        for(var entry:nearest.entrySet()){
            var values=entry.getValue();values.sort(Double::compare);
            System.out.println("END_HOMES_NEAREST kind="+entry.getKey()+" min="+values.get(0)+" p50="+values.get(49)+" p90="+values.get(89)+" max="+values.get(99));
        }
        t.succeed();
    }

    private static ServerLevel end(GameTestHelper t){
        var world=t.getLevel().getServer().getLevel(Level.END);
        check(world!=null,"missing End dimension");
        check(world.getServer().getWorldData().worldGenOptions().generateStructures(),"structures disabled in test world");
        return world;
    }
    private static Site nearest(ServerLevel world,Kind kind){
        Site best=null;int grid=EndNaturalHomesLayout.GRID;
        for(int gz=-4;gz<=4;gz++)for(int gx=-4;gx<=4;gx++){
            var site=EndNaturalHomesLayout.at(world.getSeed(),gx*grid,gz*grid).orElse(null);
            if(site!=null&&site.kind()==kind&&(best==null||radial(site.origin())<radial(best.origin())))best=site;
        }
        check(best!=null,"no "+kind+" candidate near origin");return best;
    }
    private static void sample(ServerLevel world,Site site,int dx,int dz,AcademyCampusPlan campus,List<String> failures){
        var origin=site.origin();int cx=(origin.getX()+dx)>>4,cz=(origin.getZ()+dz)>>4;
        System.setProperty("slavicmyths.qa.endHomes","true");
        net.minecraft.world.level.chunk.LevelChunk chunk;
        try{chunk=world.getChunk(cx,cz);}finally{System.clearProperty("slavicmyths.qa.endHomes");}
        int planned=0,matched=0;
        for(int x=cx*16;x<cx*16+16;x+=4)for(int z=cz*16;z<cz*16+16;z+=4){
            int lx=x-origin.getX(),lz=z-origin.getZ();
            for(int y=Math.max(origin.getY(),site.bounds().minY());y<=site.bounds().maxY();y+=3){
                int ly=y-origin.getY();BlockState expected;
                if(campus!=null)expected=AcademyGenerationJobs.plannedState(campus,lx,ly,lz);
                else{
                    var material=KoscheiCastlePlan.material(KoscheiCastlePlan.column(lx,lz),ly);
                    if(material==null)continue;
                    expected=KoscheiCastlePalette.state(material);
                }
                if(expected.isAir())continue;
                planned++;if(chunk.getBlockState(new BlockPos(x,y,z)).is(expected.getBlock()))matched++;
            }
        }
        boolean marker=chunk.getBlockState(site.marker(cx,cz)).is(Blocks.STRUCTURE_VOID);
        System.out.println("END_HOMES_PHYSICAL seed="+world.getSeed()+" kind="+site.kind()+" origin="+origin+" chunk="+cx+","+cz+" planned="+planned+" matched="+matched+" marker="+marker);
        if(campus==null){
            int full=0,correct=0,foundation=0,foundationCorrect=0;var examples=new ArrayList<String>();
            for(int x=cx*16;x<cx*16+16;x++)for(int z=cz*16;z<cz*16+16;z++){
                int lx=x-origin.getX(),lz=z-origin.getZ();var column=KoscheiCastlePlan.column(lx,lz);
                double edge=Math.min(Math.hypot(lx,lz)/65,Math.hypot(Math.abs(lx)-KoscheiCastlePlan.TOWER_CENTER,Math.abs(lz)-KoscheiCastlePlan.TOWER_CENTER)/19);
                int bottom=origin.getY()-Math.max(1,(int)(20*(1-edge)));
                if(edge<=1)for(int y=bottom;y<origin.getY();y++){
                    var pos=new BlockPos(x,y,z);var actual=chunk.getBlockState(pos);foundation++;
                    if(actual.is(Blocks.END_STONE))foundationCorrect++;
                    else if(examples.size()<8)examples.add("foundation "+pos.toShortString()+":"+actual);
                }
                for(int y=origin.getY();y<=site.bounds().maxY();y++){
                    var material=KoscheiCastlePlan.material(column,y-origin.getY());
                    if(material==null)continue;var expected=KoscheiCastlePalette.state(material);if(expected.isAir())continue;
                    var pos=new BlockPos(x,y,z);var actual=chunk.getBlockState(pos);full++;
                    if(actual.is(expected.getBlock()))correct++;
                    else if(examples.size()<8)examples.add(pos.toShortString()+":"+expected+" -> "+actual);
                }
            }
            System.out.println("END_HOMES_CASTLE_FULL chunk="+cx+","+cz+" matched="+correct+"/"+full+" foundation="+foundationCorrect+"/"+foundation+" markerState="+chunk.getBlockState(site.marker(cx,cz))+" mismatches="+examples);
            if(full==0||correct!=full||foundationCorrect!=foundation)failures.add("full castle chunk="+cx+","+cz+" matched="+correct+"/"+full+" examples="+examples);
        }
        if(planned==0||matched!=planned||!marker)failures.add("chunk="+cx+","+cz+" matched="+matched+"/"+planned+" marker="+marker+" markerState="+chunk.getBlockState(site.marker(cx,cz)));
    }
    @GameTest(template="empty",timeoutTicks=2400)
    public static void naturalAcademySample(GameTestHelper t){
        var world=end(t);var site=nearest(world,Kind.ACADEMY);
        var campus=new AcademyCampusPlan(world.getSeed()^site.origin().asLong());
        var failures=new ArrayList<String>();
        sample(world,site,0,0,campus,failures);
        sample(world,site,-120,0,campus,failures);
        sample(world,site,AcademyCampusPlan.LIBRARY_X,0,campus,failures);
        check(failures.isEmpty(),"natural Academy sample failed "+failures);t.succeed();
    }
    @GameTest(template="empty",timeoutTicks=2400)
    public static void naturalKoscheiSample(GameTestHelper t){
        var world=end(t);var site=nearest(world,Kind.KOSCHEI);
        var failures=new ArrayList<String>();
        sample(world,site,0,0,null,failures);
        sample(world,site,KoscheiCastlePlan.TOWER_CENTER,KoscheiCastlePlan.TOWER_CENTER,null,failures);
        check(failures.isEmpty(),"natural Koschei sample failed "+failures);t.succeed();
    }
}
