package org.slavicmyths.world.dimensions.end.academy;
import java.util.*;
import static org.slavicmyths.world.dimensions.end.academy.AcademyMainPlan.Material.*;
public final class AcademyCampusCheck {
    private static final int X0=-278,X1=-70,Z0=-58,Z1=58,Y0=-54,Y1=70,X=X1-X0+1,Z=Z1-Z0+1,Y=Y1-Y0+1;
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
        require(stand(v,-70,1,0),"main side entrance");int start=id(-70,1,0);queue[tail++]=start;seen.set(start);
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
        boolean up=false,down=false,level=false;
        long[] seeds=new long[3];boolean u=false,d=false,l=false;
        for(long seed=0;seed<1000&&!(u&&d&&l);seed++){int h=new AcademyCampusPlan(seed).trainingHeight();if(h>0&&!u){seeds[0]=seed;u=true;}if(h<0&&!d){seeds[1]=seed;d=true;}if(h==0&&!l){seeds[2]=seed;l=true;}}
        require(u&&d&&l,"missing height cases");
        for(long seed:new long[]{seeds[0],seeds[1],seeds[2],581,98274121}){
            var p=new AcademyCampusPlan(seed);var q=new AcademyCampusPlan(seed);
            int h=p.trainingHeight(),c=AcademyCampusPlan.TRAINING_X;
            require(h>=-12&&h<=12&&h==q.trainingHeight(),"height range/determinism");
            up|=h>0;down|=h<0;level|=h==0;
            byte[] vox=new byte[X*Z*Y];
            for(int y=Y0;y<=Y1;y++)for(int z=Z0;z<=Z1;z++)for(int x=X0;x<=X1;x++){
                var m=p.material(x,y,z);vox[id(x,y,z)]=(byte)(m==null?0:m.ordinal()+1);
            }
            BitSet seen=reach(vox);
            for(int x=-150;x<=-90;x++){
                int f=p.bridgeFloor(x);
                require(Math.abs(f-p.bridgeFloor(x+1))<=1,"steep bridge");
                reached(seen,x,f+1,0,"bridge");
                require(p.material(x,f+6,0)!=null,"bridge roof");
                require(p.material(x,f+1,4)==FENCE,"bridge railing");
                if(p.bridgeFloor(x-1)<f)require(p.material(x,f,0)==STAIR_EAST,"wrong east stair");
                if(p.bridgeFloor(x+1)<f)require(p.material(x,f,0)==STAIR_WEST,"wrong west stair");
            }
            reached(seen,c,h+1,0,"duel arena");
            for(int x=c-1;x<=c+1;x++)for(int z=-1;z<=1;z++){require(ground(p.material(x,h,z)),"mentor arena floor");for(int y=h+1;y<=h+6;y++)require(p.material(x,y,z)==null,"mentor native spawn obstructed");}
            reached(seen,c,h-9,0,"basement arena");
            for(int f=-1;f<=2;f++)for(int s:new int[]{-1,1})for(int z:new int[]{-1,1}){
                int y=h+f*10+1,x=c+s*43;
                reached(seen,x,y,z*6,"training room");
                require(p.material(x,y,z*4)==(z>0?DOOR_SOUTH_LOWER:DOOR_NORTH_LOWER),"missing door");
                require(p.material(c+s*48,y+2,z*3)==(z>0?ROOM_SIGN_N:ROOM_SIGN_S),"missing room label");
                int furniture=0;
                for(int a=36;a<=52;a++)for(int qz=5;qz<=36;qz++){
                    var m=p.material(c+s*a,y,z*qz);
                    if(m==TABLE||m==TARGET||m==DUMMY_N_LOWER||m==DUMMY_S_LOWER||m==WEAPON_RACK_N||m==WEAPON_RACK_S||m==CRATE||m==WARDROBE_N_LOWER||m==ANVIL||m==CHISELED||m==BOOK_CASE||m==BENCH_N)furniture++;
                }
                require(furniture>=4,"empty training room "+f+" "+s+" "+z+" "+furniture);
            }
            for(int f=1;f<=2;f++)for(int s:new int[]{-1,1})reached(seen,c+s*30,h+f*10+1,0,"spectator gallery");
            int dummies=0,racks=0;
            for(int y=h-9;y<=h+25;y++)for(int x=c-54;x<=c+54;x++)for(int z=-39;z<=39;z++){
                var m=p.material(x,y,z);
                if(m==DUMMY_N_LOWER||m==DUMMY_S_LOWER){dummies++;require(p.material(x,y+1,z)==(m==DUMMY_N_LOWER?DUMMY_N_UPPER:DUMMY_S_UPPER),"dummy half");}
                if(m==WEAPON_RACK_N||m==WEAPON_RACK_S)racks++;
            }
            require(dummies>=12&&racks>=12,"training equipment");
            System.out.println("Academy campus seed "+seed+" height "+h+" reachable "+seen.cardinality()+" dummies "+dummies+" racks "+racks);
        }
        require(up&&down&&level,"bridge direction coverage");
    }
}
