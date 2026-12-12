package org.slavicmyths.world.dimensions.end.academy;
import java.util.*;
import static org.slavicmyths.world.dimensions.end.academy.AcademyMainPlan.Material.*;
/** Checks real routes from each parent island, all research floors and the discipline-specific fixtures. */
public final class AcademyResearchCheck {
    static final int R=45,Z=180,B=-54,T=104,X=2*R+1,D=2*Z+1,Y=T-B+1;
    static final AcademyMainPlan.Material[] M=AcademyMainPlan.Material.values();
    static void require(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
    static boolean inside(int x,int y,int z){return Math.abs(x)<=R&&Math.abs(z)<=Z&&y>=B&&y<=T;}
    static int id(int x,int y,int z){return ((y-B)*D+z+Z)*X+x+R;}
    static AcademyMainPlan.Material at(byte[] v,int x,int y,int z){if(!inside(x,y,z))return null;int n=v[id(x,y,z)]&255;return n==0?null:M[n-1];}
    static boolean stand(byte[] v,int x,int y,int z){return inside(x,y,z)&&AcademyLibraryCheck.free(at(v,x,y,z))&&AcademyLibraryCheck.free(at(v,x,y+1,z))&&AcademyLibraryCheck.ground(at(v,x,y-1,z));}
    static BitSet reach(byte[] v,int x0,int y0,int z0){
        require(stand(v,x0,y0,z0),"parent entrance");
        int[] queue=new int[v.length];int head=0,tail=0;BitSet seen=new BitSet(v.length);
        int start=id(x0,y0,z0);queue[tail++]=start;seen.set(start);
        int[] dx={1,-1,0,0},dz={0,0,1,-1};
        while(head<tail){
            int n=queue[head++],x=n%X-R,z=n/X%D-Z,y=n/X/D+B;
            for(int d=0;d<4;d++)for(int dy=-1;dy<=1;dy++){
                int a=x+dx[d],b=y+dy,c=z+dz[d];
                if(!stand(v,a,b,c))continue;
                if(dy!=0&&!AcademyLibraryCheck.stair(at(v,x,y-1,z))&&!AcademyLibraryCheck.stair(at(v,a,b-1,c)))continue;
                if(dy>0&&!AcademyLibraryCheck.free(at(v,x,y+2,z)))continue;
                if(dy<0&&!AcademyLibraryCheck.free(at(v,a,b+2,c)))continue;
                int next=id(a,b,c);if(!seen.get(next)){seen.set(next);queue[tail++]=next;}
            }
        }
        return seen;
    }
    static void reached(BitSet seen,int x,int y,int z,String label){require(inside(x,y,z)&&seen.get(id(x,y,z)),"unreachable "+label+" "+x+" "+y+" "+z);}
    static boolean pot(AcademyMainPlan.Material m){return m==POTTED_FERN||m==POTTED_WARPED_ROOTS||m==POTTED_CRIMSON_ROOTS||m==POTTED_ALLIUM||m==POTTED_AZURE_BLUET;}
    public static void main(String[] args){
        for(long seed:new long[]{0,7,581}){
            var campus=new AcademyCampusPlan(seed);var sites=campus.researchSites();int floors=0;
            require(sites.length==4,"research site count");
            for(var site:sites){
                var p=site.plan();int h=site.height(),parent=site.parentHeight(),z0=site.z(),dir=Integer.signum(z0),start=site.x()<0?17:18;
                byte[] v=new byte[X*D*Y];
                for(int y=B;y<=T;y++)for(int z=-Z;z<=Z;z++)for(int x=-R;x<=R;x++){
                    var m=campus.material(site.x()+x,y,z);v[id(x,y,z)]=(byte)(m==null?0:m.ordinal()+1);
                }
                var seen=reach(v,site.x()<0?-28:-10,parent+1,0);
                for(int q=start;q<=120;q++){
                    int z=dir*q,f=campus.researchBridgeFloor(site,z);
                    require(Math.abs(f-campus.researchBridgeFloor(site,z+dir))<=1,"steep research bridge");
                    reached(seen,0,f+1,z,"research bridge");
                    require(at(v,4,f+1,z)==FENCE&&at(v,0,f+6,z)!=null,"bridge railing or roof");
                }
                int fixtures=0,plants=0;
                for(int f=0;f<p.kind().floors;f++){
                    int y=h+f*10+1;floors++;
                    reached(seen,0,y,z0,"research floor "+p.roomName(0,f*10+1,0));
                    int furniture=0,theme=0;
                    for(int x=-18;x<=18;x++)for(int z=-18;z<=18;z++)for(int l=0;l<=7;l++){
                        var m=at(v,x,y+l,z0+z);
                        if(m==TABLE||m==CABINET||m==BOOK_CASE||m==LIBRARY_SHELF_Z||m==LECTERN||m==CHAIR_E||m==CHAIR_W)furniture++;
                        if(pot(m)){plants++;require(at(v,x,y+l-1,z0+z)==MOSS_PLANTER,"unsupported research pot");}
                        if(m==ARCANE_CORE||m==ARCANE_ORRERY||m==MAGMA||m==BLUE_ICE||m==SMITHING||m==ANVIL||m==MOSS_PLANTER||m==BREWING||m==FURNACE||m==CAULDRON)theme++;
                    }
                    require(furniture>=12&&theme>=4,"empty research floor "+p.kind()+" "+f);fixtures+=theme;
                }
                require(fixtures>0,"missing thematic fixtures");
                if(p.kind()==AcademyResearchPlan.Kind.LIFE)require(plants>=40,"empty living tower");
                System.out.println("Research "+p.kind()+" seed "+seed+" | floors "+p.kind().floors+" | fixtures "+fixtures+" | plants "+plants+" | reachable "+seen.cardinality());
            }
            require(floors==24,"wrong total research floors "+floors);
        }
    }
}
