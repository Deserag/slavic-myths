package org.slavicmyths.world.dimensions.end.academy;
import java.util.*;
import static org.slavicmyths.world.dimensions.end.academy.AcademyMainPlan.Material.*;
public final class AcademyDormitoryCheck {
    static final int X0=-82,X1=82,Z0=54,Z1=260,Y0=-54,Y1=80,X=X1-X0+1,Z=Z1-Z0+1,Y=Y1-Y0+1;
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
                if(dy!=0&&!AcademyLibraryCheck.stair(at(v,x,y-1,z))&&!AcademyLibraryCheck.stair(at(v,a,b-1,c)))continue;
                if(dy>0&&!AcademyLibraryCheck.free(at(v,x,y+2,z)))continue;
                if(dy<0&&!AcademyLibraryCheck.free(at(v,a,b+2,c)))continue;
                int next=id(a,b,c);if(!seen.get(next)){seen.set(next);queue[tail++]=next;}
            }
        }
        return seen;
    }
    static void reached(BitSet seen,int x,int y,int z,String label){require(inside(x,y,z)&&seen.get(id(x,y,z)),"unreachable "+label+" "+x+" "+y+" "+z);}
    public static void main(String[] args){
        long[] seeds={-1,-1,-1};
        for(long s=0;s<1000;s++){int h=new AcademyCampusPlan(s).dormHeight(),i=Integer.signum(h)+1;if(seeds[i]<0)seeds[i]=s;}
        for(long seed:seeds){
            require(seed>=0,"missing elevation case");
            var p=new AcademyCampusPlan(seed);int h=p.dormHeight(),c=AcademyCampusPlan.DORM_Z;
            require(h==new AcademyCampusPlan(seed).dormHeight(),"non deterministic dorm height");
            byte[] vox=new byte[X*Z*Y];
            for(int y=Y0;y<=Y1;y++)for(int z=Z0;z<=Z1;z++)for(int x=X0;x<=X1;x++){
                var m=p.material(x,y,z);vox[id(x,y,z)]=(byte)(m==null?0:m.ordinal()+1);
            }
            BitSet seen=reach(vox);
            for(int z=60;z<=170;z++){
                int f=p.dormBridgeFloor(z);reached(seen,0,f+1,z,"covered bridge");
                require(Math.abs(f-p.dormBridgeFloor(z+1))<=1,"steep bridge");
                require(p.material(4,f+1,z)==FENCE&&p.material(0,f+6,z)!=null,"bridge roof/guard");
            }
            reached(seen,0,h+1,c,"refectory");
            reached(seen,0,h-9,c,"basement store");
            for(int x:new int[]{-13,-7,7,13})for(int z=c-24;z<=c+24;z++){
                if(p.material(x,h+2,z)==CANDLE_LIGHT)
                    require(p.material(x,h+1,z)==TABLE,"refectory candle without table "+x+" "+z);
            }
            int beds=0,rooms=0;
            for(int f=-1;f<=3;f++)for(int side:new int[]{-1,1})for(int sign:new int[]{-1,1})for(int a:new int[]{30,47}){
                int y=h+f*10+1,x=side*a,z=c+sign*8;
                reached(seen,x,y,z,"room "+p.roomName(x,y,z));rooms++;
                require(p.material(x,y,c+sign*6)==(sign>0?DOOR_SOUTH_LOWER:DOOR_NORTH_LOWER),"missing room door");
                require(p.material(side*(a+1),y+2,c+sign*5)==(sign>0?ROOM_SIGN_N:ROOM_SIGN_S),"missing room sign");
                int furniture=0,roomBeds=0;
                for(int u=a==30?22:40;u<=(a==30?38:54);u++)for(int q=7;q<=28;q++){
                    var m=p.material(side*u,y,c+sign*q);
                    if(m==TABLE||m==CHAIR_N||m==CHAIR_S||m==CABINET||m==CRATE||m==BARREL||m==BOOK_CASE||m==CAULDRON||m==FURNACE||m==SMITHING||m==WARDROBE_N_LOWER)furniture++;
                    if(m==BED_N_FOOT||m==BED_S_FOOT){
                        roomBeds++;beds++;
                        require(p.material(side*u,y,c+sign*(q+1))==(m==BED_N_FOOT?BED_N_HEAD:BED_S_HEAD),"bed pair");
                        reached(seen,side*u,y,c+sign*(q-1),"bed access");
                    }
                }
                require(furniture>=8,"empty room "+f+" "+side+" "+sign+" "+a);
                if(p.roomName(x,y,z).equals("Жилая комната"))require(roomBeds==4,"missing bedroom beds");
            }
            require(beds==80&&rooms==40,"residential totals "+beds+" "+rooms);
            System.out.println("Dormitory seed "+seed+" height "+h+" | "+rooms+" furnished rooms | "+beds+" beds | "+seen.cardinality()+" reachable cells");
        }
    }
}
