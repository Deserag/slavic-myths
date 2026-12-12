package org.slavicmyths.world.dimensions.end.academy;
import java.util.*;
import static org.slavicmyths.world.dimensions.end.academy.AcademyMainPlan.Material.*;
/** Whole campus reachability from the real arrival point, including library basement and each room. */
public final class AcademyLibraryCheck {
    private static final int X0=AcademyCampusPlan.MIN_X,X1=AcademyCampusPlan.MAX_X,Z0=-75,Z1=75,Y0=-54,Y1=104,X=X1-X0+1,Z=Z1-Z0+1,Y=Y1-Y0+1;
    private static final AcademyMainPlan.Material[] M=AcademyMainPlan.Material.values();
    static void require(boolean yes,String message){if(!yes)throw new AssertionError(message);}
    static boolean inside(int x,int y,int z){return x>=X0&&x<=X1&&z>=Z0&&z<=Z1&&y>=Y0&&y<=Y1;}
    static int id(int x,int y,int z){return ((y-Y0)*Z+z-Z0)*X+x-X0;}
    static AcademyMainPlan.Material at(byte[] v,int x,int y,int z){if(!inside(x,y,z))return null;int n=v[id(x,y,z)]&255;return n==0?null:M[n-1];}
    static boolean stair(AcademyMainPlan.Material m){return m==STAIR_NORTH||m==STAIR_SOUTH||m==STAIR_EAST||m==STAIR_WEST;}
    static boolean free(AcademyMainPlan.Material m){return m==null||m==DOOR_NORTH_LOWER||m==DOOR_NORTH_UPPER||m==DOOR_SOUTH_LOWER||m==DOOR_SOUTH_UPPER;}
    static boolean ground(AcademyMainPlan.Material m){return m==TRIM||m==BRICK||m==TILE||m==FLOOR||m==LAND||m==DARK_TILE||m==PURPLE_RUNE||m==TUFF||m==CHISELED||m==STONE_RIB||m==WOOD||m==ROCK||stair(m);}
    static boolean stand(byte[] v,int x,int y,int z){return inside(x,y,z)&&free(at(v,x,y,z))&&free(at(v,x,y+1,z))&&ground(at(v,x,y-1,z));}
    static BitSet reach(byte[] v){
        int[] queue=new int[v.length];int head=0,tail=0;BitSet seen=new BitSet(v.length);
        require(stand(v,0,1,55),"arrival point");int start=id(0,1,55);queue[tail++]=start;seen.set(start);
        int[] dx={1,-1,0,0},dz={0,0,1,-1};
        while(head<tail){
            int n=queue[head++],x=n%X+X0,z=n/X%Z+Z0,y=n/X/Z+Y0;
            for(int d=0;d<4;d++)for(int dy=-1;dy<=1;dy++){
                int a=x+dx[d],b=y+dy,c=z+dz[d];
                if(!stand(v,a,b,c))continue;
                if(dy!=0&&!stair(at(v,x,y-1,z))&&!stair(at(v,a,b-1,c)))continue;
                if(dy>0&&!free(at(v,x,y+2,z)))continue;
                if(dy<0&&!free(at(v,a,b+2,c)))continue;
                int next=id(a,b,c);if(!seen.get(next)){seen.set(next);queue[tail++]=next;}
            }
        }
        return seen;
    }
    static void reached(BitSet seen,int x,int y,int z,String name){require(inside(x,y,z)&&seen.get(id(x,y,z)),"unreachable "+name+" "+x+" "+y+" "+z);}
    public static void main(String[] args){
        long[] seeds=new long[3];boolean u=false,d=false,l=false;
        for(long seed=0;seed<1000&&!(u&&d&&l);seed++){int h=new AcademyCampusPlan(seed).libraryHeight();if(h>0&&!u){seeds[0]=seed;u=true;}if(h<0&&!d){seeds[1]=seed;d=true;}if(h==0&&!l){seeds[2]=seed;l=true;}}
        require(u&&d&&l,"missing library bridge height cases");
        for(long seed:new long[]{seeds[0],seeds[1],seeds[2],581,98274121}){
            var p=new AcademyCampusPlan(seed);var q=new AcademyCampusPlan(seed);
            int h=p.libraryHeight(),c=AcademyCampusPlan.LIBRARY_X;
            require(h>=-12&&h<=12&&h==q.libraryHeight(),"library height range/determinism");
            byte[] vox=new byte[X*Z*Y];
            for(int y=Y0;y<=Y1;y++)for(int z=Z0;z<=Z1;z++)for(int x=X0;x<=X1;x++){
                var m=p.material(x,y,z);vox[id(x,y,z)]=(byte)(m==null?0:m.ordinal()+1);
            }
            BitSet seen=reach(vox);
            reached(seen,AcademyCampusPlan.TRAINING_X,p.trainingHeight()+1,0,"training arena from spawn");
            for(int x=90;x<=156;x++){
                int f=p.libraryBridgeFloor(x);
                require(Math.abs(f-p.libraryBridgeFloor(x+1))<=1,"steep eastern bridge");
                reached(seen,x,f+1,0,"library bridge");
                require(p.material(x,f+6,0)!=null,"bridge roof");
                require(p.material(x,f+1,4)==FENCE,"bridge railing");
                if(p.libraryBridgeFloor(x-1)<f)require(p.material(x,f,0)==STAIR_EAST,"wrong east stair");
                if(p.libraryBridgeFloor(x+1)<f)require(p.material(x,f,0)==STAIR_WEST,"wrong west stair");
            }
            reached(seen,c-10,h+1,0,"rotunda ground");
            reached(seen,c+8,h+1,0,"bookworm native spawn");
            require(ground(p.material(c+8,h,0))&&p.material(c+8,h+1,0)==null&&p.material(c+8,h+2,0)==null,"bookworm native spawn obstructed");
            reached(seen,c,h-9,0,"basement archive");
            for(int f=-1;f<=4;f++)for(int s:new int[]{-1,1})for(int z:new int[]{-1,1}){
                int y=h+f*10+1,x=c+s*31;
                reached(seen,x,y,z*8,"library room "+p.roomName(x,y,z*8));
                require(p.material(x,y,z*6)==(z>0?DOOR_SOUTH_LOWER:DOOR_NORTH_LOWER),"missing library door");
                require(p.material(c+s*34,y+2,z*5)==(z>0?ROOM_SIGN_N:ROOM_SIGN_S),"missing room label");
                int furniture=0,shelves=0,lamps=0;
                for(int aa=26;aa<=46;aa++)for(int zz=7;zz<=32;zz++)for(int ll=0;ll<8;ll++){
                    var m=p.material(c+s*aa,y+ll,z*zz);
                    if(m==TABLE||m==LIBRARY_ATLAS||m==LIBRARY_CASE||m==CABINET||m==LECTERN||m==ARCANE_ORRERY||m==ARCANE_BOOKS||m==CHAIR_N||m==CHAIR_S||m==CHAIR_W||m==CHAIR_E)furniture++;
                    if(m==LIBRARY_SHELF_X||m==LIBRARY_SHELF_Z)shelves++;
                    if(m==ARCANE_LAMP||m==CANDLE_LIGHT||m==SOUL_LIGHT)lamps++;
                }
                require(furniture>=8&&shelves>=30,"empty library room "+f+" "+s+" "+z);
                require(lamps<=3,"too many library lights");
            }
            for(int f=1;f<=4;f++)for(int s:new int[]{-1,1}){
                reached(seen,c+s*16,h+f*10+1,0,"rotunda gallery "+f);
                require(p.material(c+s*15,h+f*10+1,0)==FENCE,"gallery guard");
                require(p.material(c,h+f*10,8)==null,"rotunda closed by floor");
            }
            for(int flight=0;flight<5;flight++)for(int s:new int[]{-1,1}){
                int floor=h+flight*10,lo=flight%2==0?37:43,hi=lo+2;
                int landing=flight%2==0?4:-5;
                reached(seen,c+s*(lo+1),floor+1,landing,"library stair landing "+flight+" "+s);
                for(int offset=1;offset<=3;offset++){
                    int z=landing+(flight%2==0?-offset:offset);
                    for(int side:new int[]{lo-1,hi+1}){
                        int x=c+s*side;
                        require(ground(at(vox,x,floor,z)),"unsupported stairwell guard");
                        require(at(vox,x,floor+1,z)==FENCE,"unguarded side of library stairwell");
                    }
                }
                int end=landing+(flight%2==0?-4:4);
                for(int a=lo;a<=hi;a++)require(at(vox,c+s*a,floor+1,end)==FENCE,"unguarded end of library stairwell");
            }
            require(p.material(c+36,h+21,-16)==LIBRARY_ATLAS,"missing cartography table");
            require(p.material(c-33,h-9,-30)==LIBRARY_CASE,"missing manuscript display");
            require(p.material(c,h+10,0)==ARCANE_CORE,"broken suspended core");
            require(p.material(c,h+37,0)==ARCANE_CORE&&p.material(c,h+60,0)==CHAIN,"missing upper armillary");
            require(p.material(c,h+82,0)==BRASS,"dome crown");
            int rails=0;
            for(int y=h+1;y<=h+45;y++)for(int x=c-24;x<=c+24;x++)for(int z=-30;z<=30;z++){
                if(at(vox,x,y,z)!=FENCE)continue;rails++;
                require(ground(at(vox,x,y-1,z)),"unsupported library rail");
                require(at(vox,x-1,y,z)==FENCE||at(vox,x+1,y,z)==FENCE||at(vox,x,y,z-1)==FENCE||at(vox,x,y,z+1)==FENCE,"isolated gallery rail");
            }
            require(rails>=250,"rotunda guardrails missing");
            System.out.println("Library seed "+seed+" height "+h+" | all three islands connected | 24 rooms | "+rails+" gallery rail blocks | reachable "+seen.cardinality());
        }
    }
}
