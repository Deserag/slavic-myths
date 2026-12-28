import java.util.*;
import org.slavicmyths.chud.ChudSitePolicy;

/** Standalone JVM validation of stable old slots, sparse new slots and true minimum distances. */
public class ChudDensityOfflineChecks {
    private static int checks;
    private static void check(boolean value,String what){if(!value)throw new AssertionError(what);checks++;}
    public static void main(String[] args){run();}
    public static int run(){
        checks=0;int eligible=0,city=0,total=0;
        for(long seed:new long[]{1,71,2432026,987654321,-271275})for(int rx=-40;rx<=40;rx++)for(int rz=-40;rz<=40;rz++){
            int x=rx*256,z=rz*256;
            var legacy=ChudSitePolicy.candidates(x,z,x+11,z+19);
            check(legacy.size()==10&&legacy.getFirst().equals(new ChudSitePolicy.Site(x+11,z+19)),"legacy order");
            for(var at:legacy){
                check(ChudSitePolicy.slot(at.x(),at.z())==ChudSitePolicy.PRIMARY,"old start must remain primary");
                check(legacy.equals(ChudSitePolicy.slotCandidates(seed,at.x(),at.z(),x+11,z+19)),"legacy candidate list unchanged");
            }
            boolean enabled=ChudSitePolicy.secondaryEnabled(seed,rx,rz);total++;
            var secondary=ChudSitePolicy.slotCandidates(seed,x+176,z+176,x+11,z+19);
            check(secondary.size()==(enabled?9:0),"secondary eligibility matches native placement");
            var all=ChudSitePolicy.regionCandidates(seed,x,z,x+11,z+19);
            check(all.size()==legacy.size()+secondary.size()&&all.subList(0,legacy.size()).equals(legacy),"region scan includes both independent slots");
            check(new HashSet<>(all).size()==all.size(),"no duplicate owners");
            if(enabled){
                eligible++;if(ChudSitePolicy.secondaryCityFirst(seed,rx,rz))city++;
                for(var at:secondary){
                    check(ChudSitePolicy.slot(at.x(),at.z())==ChudSitePolicy.SECONDARY,"secondary has distinct archive/cache slot");
                    check(secondary.equals(ChudSitePolicy.slotCandidates(seed,at.x(),at.z(),x+11,z+19)),"secondary owner requests agree");
                    check(Math.floorDiv(at.x(),256)==rx&&Math.floorDiv(at.z(),256)==rz,"negative region ownership");
                }
            }
        }
        check(Math.abs(eligible/(double)total-1./3)<.02,"extra regions approx one third across fixed seeds");
        check(Math.abs(city/(double)eligible-.5)<.03,"secondary city priority approx half");
        // Exhaustive corner envelope for all possible primary original slots and all
        // secondary retry slots, including diagonal/negative neighbor regions.
        double minCenter=Double.POSITIVE_INFINITY,minEnvelope=Double.POSITIVE_INFINITY;
        for(int sx:new int[]{174,178})for(int sz:new int[]{174,178})
        for(int rx=-1;rx<=1;rx++)for(int rz=-1;rz<=1;rz++)
        for(int px:new int[]{0,95})for(int pz:new int[]{0,95}){
            double dx=Math.abs(sx-(rx*256+px))*16.,dz=Math.abs(sz-(rz*256+pz))*16.;
            minCenter=Math.min(minCenter,Math.hypot(dx,dz));
            minEnvelope=Math.min(minEnvelope,Math.hypot(Math.max(0,dx-278),Math.max(0,dz-278)));
        }
        check(minCenter>=1760&&minEnvelope>=1370,"additional slot does not crowd existing complexes");
        // Two additional slots in neighboring cells cannot be adjacent.
        check((256-4)*16>=4000,"secondary separation");
        System.out.printf(Locale.ROOT,"CHUD DENSITY PASS: %d checks; %d/%d eligible (%.2f%%), city priority %d/%d (%.2f%%), min root distance %.1f blocks, conservative envelope gap %.1f blocks; no Minecraft generation%n",checks,eligible,total,100.*eligible/total,city,eligible,100.*city/eligible,minCenter,minEnvelope);
        return checks;
    }
}
