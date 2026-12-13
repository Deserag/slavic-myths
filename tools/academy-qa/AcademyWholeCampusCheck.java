package org.slavicmyths.world.dimensions.end.academy;
import java.util.*;
import static org.slavicmyths.world.dimensions.end.academy.AcademyMainPlan.Material.*;
public final class AcademyWholeCampusCheck {
    static final int X0=AcademyCampusPlan.MIN_X,X1=AcademyCampusPlan.MAX_X,Z0=AcademyCampusPlan.MIN_Z,Z1=AcademyCampusPlan.MAX_Z,Y0=AcademyCampusPlan.BOTTOM,Y1=AcademyCampusPlan.TOP,X=X1-X0+1,Z=Z1-Z0+1,Y=Y1-Y0+1;
    static final AcademyMainPlan.Material[] M=AcademyMainPlan.Material.values();
    static void require(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    static boolean inside(int x,int y,int z){return x>=X0&&x<=X1&&z>=Z0&&z<=Z1&&y>=Y0&&y<=Y1;}
    static int id(int x,int y,int z){return ((y-Y0)*Z+z-Z0)*X+x-X0;}
    static AcademyMainPlan.Material at(byte[] v,int x,int y,int z){if(!inside(x,y,z))return null;int n=v[id(x,y,z)]&255;return n==0?null:M[n-1];}
    static boolean stand(byte[] v,int x,int y,int z){return inside(x,y,z)&&AcademyLibraryCheck.free(at(v,x,y,z))&&AcademyLibraryCheck.free(at(v,x,y+1,z))&&AcademyLibraryCheck.ground(at(v,x,y-1,z));}
    static BitSet reach(byte[] v){
        int[] queue=new int[v.length];int head=0,tail=0;BitSet seen=new BitSet(v.length);
        require(stand(v,0,1,55),"arrival point");int start=id(0,1,55);queue[tail++]=start;seen.set(start);
        int[] dx={1,-1,0,0},dz={0,0,1,-1};
        while(head<tail){
            int n=queue[head++],x=n%X+X0,z=n/X%Z+Z0,y=n/X/Z+Y0;
            for(int d=0;d<4;d++)for(int dy=-1;dy<=1;dy++){
                int a=x+dx[d],b=y+dy,c=z+dz[d];
                if(!stand(v,a,b,c))continue;
                if(dy!=0){
                    int uphillX=dy*dx[d],uphillZ=dy*dz[d];
                    var uphill=uphillX>0?STAIR_EAST:uphillX<0?STAIR_WEST:uphillZ>0?STAIR_SOUTH:STAIR_NORTH;
                    if((dy>0?at(v,a,b-1,c):at(v,x,y-1,z))!=uphill)continue;
                }
                if(dy>0&&!AcademyLibraryCheck.free(at(v,x,y+2,z)))continue;
                if(dy<0&&!AcademyLibraryCheck.free(at(v,a,b+2,c)))continue;
                int next=id(a,b,c);if(!seen.get(next)){seen.set(next);queue[tail++]=next;}
            }
        }
        return seen;
    }
    static void reached(BitSet seen,int x,int y,int z,String label){require(inside(x,y,z)&&seen.get(id(x,y,z)),"unreachable "+label+" "+x+" "+y+" "+z);}
    public static void main(String[] args){
        for(long seed:new long[]{0,7,581}){
            var p=new AcademyCampusPlan(seed);
            byte[] vox=new byte[X*Z*Y];long blocks=0;
            for(int y=Y0;y<=Y1;y++)for(int z=Z0;z<=Z1;z++)for(int x=X0;x<=X1;x++){
                var m=p.material(x,y,z);
                if(m!=null){vox[id(x,y,z)]=(byte)(m.ordinal()+1);blocks++;}
            }
            BitSet seen=reach(vox);
            var main=new AcademyMainPlan(seed);
            int rooms=0,levels=0;
            for(var room:main.rooms()){
                reached(seen,room.side()*(31+15*room.bay()),room.floor()*10+1,room.half()*6,"main "+room.use());rooms++;
            }
            for(var tower:AcademyMainPlan.TOWERS)for(int f=0;f<tower.levels();f++){
                reached(seen,tower.x(),f*10+1,tower.z(),"main tower");levels++;
            }
            reached(seen,0,51,8,"upper hall");
            int t=AcademyCampusPlan.TRAINING_X,th=p.trainingHeight();
            reached(seen,t,th+1,0,"duel arena");
            reached(seen,t,th-9,0,"training basement arena");
            for(int f=-1;f<=2;f++)for(int side:new int[]{-1,1})for(int sign:new int[]{-1,1}){
                reached(seen,t+side*43,th+f*10+1,sign*6,"training room");rooms++;
            }
            int c=AcademyCampusPlan.LIBRARY_X,h=p.libraryHeight();
            reached(seen,c-10,h+1,0,"library rotunda");
            reached(seen,c,h-9,0,"library archive");
            for(int f=-1;f<=4;f++)for(int side:new int[]{-1,1})for(int sign:new int[]{-1,1}){
                reached(seen,c+side*31,h+f*10+1,sign*8,"library room");rooms++;
                for(int aisle:new int[]{12,20,28})
                    reached(seen,c+side*26,h+f*10+1,sign*aisle,"library shelf aisle");
            }
            c=AcademyCampusPlan.DORM_Z;h=p.dormHeight();
            reached(seen,0,h+1,c,"refectory");
            reached(seen,0,h-9,c,"dormitory basement");
            for(int f=-1;f<=3;f++)for(int side:new int[]{-1,1})for(int sign:new int[]{-1,1})for(int a:new int[]{30,47}){
                reached(seen,side*a,h+f*10+1,c+sign*8,"dormitory room");rooms++;
            }
            c=AcademyCampusPlan.ALCHEMY_Z;h=p.alchemyHeight();
            for(int f=-1;f<=2;f++)for(int side:new int[]{-1,1})for(int sign:new int[]{-1,1}){
                reached(seen,side*18,h+f*10+1,c+sign*8,"alchemy room");rooms++;
            }
            for(int side:new int[]{-1,1})for(int f=0;f<=1;f++)reached(seen,side*66,h+f*10+1,c,"greenhouse");
            for(var site:p.researchSites())for(int f=0;f<site.plan().kind().floors;f++){
                reached(seen,site.x(),site.height()+f*10+1,site.z(),"research "+site.plan().kind());levels++;
            }
            for(int n=1;n<=3;n++)for(int side:new int[]{-1,1})for(int sign:new int[]{-1,1}){
                reached(seen,side*17,-12*n+1,sign*8,"underground room");rooms++;
            }
            reached(seen,0,-47,0,"ancient core arena");
            require(rooms==148&&levels==54,"unexpected campus totals "+rooms+" "+levels);
            int beds=0;
            for(int y=Y0;y<=Y1;y++)for(int z=Z0;z<=Z1;z++)for(int x=X0;x<=X1;x++){
                var m=at(vox,x,y,z);
                if(m==BED_N_FOOT||m==BED_S_FOOT){
                    int d=m==BED_N_FOOT?-1:1;
                    require(at(vox,x,y,z+d)==(d<0?BED_N_HEAD:BED_S_HEAD),"unpaired bed foot "+x+" "+y+" "+z);
                    require(AcademyLibraryCheck.ground(at(vox,x,y-1,z))&&AcademyLibraryCheck.ground(at(vox,x,y-1,z+d)),"unsupported bed");
                    beds++;
                }
                if(m==BED_N_HEAD||m==BED_S_HEAD){
                    int d=m==BED_N_HEAD?1:-1;
                    require(at(vox,x,y,z+d)==(d>0?BED_N_FOOT:BED_S_FOOT),"unpaired bed head");
                }
            }
            require(beds==80,"bed count "+beds);
            System.out.println("Whole campus seed "+seed+" | 9 islands | "+rooms+" rooms | "+levels+" tower levels | "+beds+" beds | "+blocks+" planned blocks | "+seen.cardinality()+" reachable cells from arrival");
        }
    }
}
