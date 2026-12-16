package org.slavicmyths.hellqa;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.slavicmyths.world.dimensions.end.EndNaturalHomesLayout;
import org.slavicmyths.world.dimensions.end.EndRegionLayout;
import org.slavicmyths.world.dimensions.end.academy.AcademyCampusPlan;
import org.slavicmyths.world.structures.koschei.KoscheiCastlePlan;
import org.slavicmyths.world.structures.koschei.KoscheiCastlePalette;
import org.slavicmyths.worldgen.AcademyGenerationJobs;

@GameTestHolder("slavicmyths_hellqa")
@PrefixGameTestTemplate(false)
public final class EndNaturalHomesQA {
    private static void check(boolean yes,String message){if(!yes)throw new GameTestAssertException(message);}
    private static long key(int x,int z){return ((long)x<<32)|(z&0xffffffffL);}
    private static double distance(BlockPos a,BlockPos b){return Math.hypot((double)a.getX()-b.getX(),(double)a.getZ()-b.getZ());}
    private static double radial(BlockPos p){return Math.hypot(p.getX(),p.getZ());}

    @GameTest(template="empty",timeoutTicks=2400)
    public static void naturalHomeFrequency(GameTestHelper t){
        int grid=EndNaturalHomesLayout.GRID;
        int[] counts=new int[3];
        double[] min={Double.POSITIVE_INFINITY,Double.POSITIVE_INFINITY,Double.POSITIVE_INFINITY};
        double[][] nearest=new double[2][100];
        for(int seed=0;seed<100;seed++){
            var sites=new HashMap<Long,EndNaturalHomesLayout.Site>();
            nearest[0][seed]=nearest[1][seed]=Double.POSITIVE_INFINITY;
            for(int z=-10;z<=10;z++)for(int x=-10;x<=10;x++){
                var site=EndNaturalHomesLayout.at(seed,x*grid,z*grid).orElse(null);
                if(site==null){counts[2]++;continue;}
                int kind=site.kind().ordinal();
                var p=site.origin();
                counts[kind]++;
                check(radial(p)>=2550,"central exclusion: "+p);
                check(EndRegionLayout.reservedKind(seed,Math.floorDiv(p.getX(),1024),Math.floorDiv(p.getZ(),1024))==EndRegionLayout.Kind.VANILLA,"custom region: "+p);
                check(EndNaturalHomesLayout.at(seed,p.getX(),p.getZ()).orElseThrow().equals(site),"unstable candidate: "+p);
                check(site.bounds().minY()>=0&&site.bounds().maxY()<256,"height: "+site);
                nearest[kind][seed]=Math.min(nearest[kind][seed],radial(p));
                sites.put(key(x,z),site);
            }
            for(int z=-10;z<=10;z++)for(int x=-10;x<=10;x++){
                var a=sites.get(key(x,z));if(a==null)continue;
                for(int dz=-2;dz<=2;dz++)for(int dx=-2;dx<=2;dx++){
                    if(dx==0&&dz==0)continue;
                    var b=sites.get(key(x+dx,z+dz));if(b==null)continue;
                    int type=a.kind()==b.kind()?a.kind().ordinal():2;
                    min[type]=Math.min(min[type],distance(a.origin(),b.origin()));
                    check(!a.bounds().intersects(b.bounds()),"overlapping homes: "+a+" / "+b);
                }
            }
        }
        check(Arrays.stream(counts).sum()==44100,"region count");
        check(counts[0]>0&&counts[1]>0&&counts[2]>0,"missing candidate category");
        for(var values:nearest){Arrays.sort(values);check(Double.isFinite(values[99]),"missing nearest candidate");}
        System.out.println("END_HOME_CENSUS regions=44100 academy="+counts[0]+" koschei="+counts[1]+" empty="+counts[2]+" minCenterDistance="+Arrays.toString(min));
        for(int i=0;i<2;i++)System.out.println("END_HOME_NEAREST kind="+EndNaturalHomesLayout.Kind.values()[i]+" min="+nearest[i][0]+" p50="+nearest[i][49]+" p90="+nearest[i][89]+" max="+nearest[i][99]);
        t.succeed();
    }

    @GameTest(template="empty",timeoutTicks=4800)
    public static void naturalHomePhysicalChunks(GameTestHelper t){
        var world=t.getLevel().getServer().getLevel(Level.END);
        check(world!=null,"missing End dimension");
        check(world.getServer().getWorldData().worldGenOptions().generateStructures(),"structures disabled in QA world");
        int grid=EndNaturalHomesLayout.GRID;
        var candidates=new ArrayList<EndNaturalHomesLayout.Site>();
        for(int z=-3;z<=3;z++)for(int x=-3;x<=3;x++)
            EndNaturalHomesLayout.at(world.getSeed(),x*grid,z*grid).ifPresent(candidates::add);
        for(var kind:EndNaturalHomesLayout.Kind.values()){
            var site=candidates.stream().filter(s->s.kind()==kind).min(java.util.Comparator.comparingDouble(s->radial(s.origin()))).orElseThrow();
            var origin=site.origin();
            var campus=kind==EndNaturalHomesLayout.Kind.ACADEMY?new AcademyCampusPlan(world.getSeed()^origin.asLong()):null;
            int markers=0,expected=0,matched=0;
            for(int dz:new int[]{0,48,-48}){
                int cx=origin.getX()>>4,cz=(origin.getZ()+dz)>>4;
                world.getChunk(cx,cz);
                var marker=site.marker(cx,cz);
                boolean marked=world.getBlockState(marker).is(Blocks.STRUCTURE_VOID);
                if(marked)markers++;
                int chunkExpected=0,chunkMatched=0;
                for(int x=(cx<<4)+1;x<(cx<<4)+16;x+=5)for(int z=(cz<<4)+1;z<(cz<<4)+16;z+=5)
                    for(int y=site.bounds().minY();y<=site.bounds().maxY();y+=3){
                        int rx=x-origin.getX(),ry=y-origin.getY(),rz=z-origin.getZ();
                        var material=campus==null&&ry>=0?KoscheiCastlePlan.material(KoscheiCastlePlan.column(rx,rz),ry):null;
                        var state=campus!=null?AcademyGenerationJobs.plannedState(campus,rx,ry,rz):material==null?Blocks.AIR.defaultBlockState():KoscheiCastlePalette.state(material);
                        if(state.isAir()||state.is(Blocks.END_STONE))continue;
                        chunkExpected++;
                        if(world.getBlockState(new BlockPos(x,y,z)).is(state.getBlock()))chunkMatched++;
                    }
                expected+=chunkExpected;matched+=chunkMatched;
                System.out.println("END_HOME_CHUNK seed="+world.getSeed()+" kind="+kind+" origin="+origin+" chunk="+cx+","+cz+" marker="+marked+" planned="+chunkExpected+" matched="+chunkMatched);
            }
            System.out.println("END_HOME_PHYSICAL seed="+world.getSeed()+" kind="+kind+" origin="+origin+" markers="+markers+"/3 matched="+matched+"/"+expected);
            check(expected>0&&matched>0,"no natural building blocks: "+kind);
            check(markers>0,"no completion marker in sampled chunks: "+kind);
            check(matched*100L>=expected*95L,"less than 95% of sampled authored blocks match: "+kind);
        }
        t.succeed();
    }
}
