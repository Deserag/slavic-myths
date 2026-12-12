package org.slavicmyths.world.dimensions.end.academy;
import java.util.*;
import static org.slavicmyths.world.dimensions.end.academy.AcademyMainPlan.Material.*;
public final class AcademyUndergroundCheck {
    static final int X0=-100,X1=100,Z0=-75,Z1=75,Y0=-54,Y1=8,X=X1-X0+1,Z=Z1-Z0+1,Y=Y1-Y0+1;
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
        for(long seed:new long[]{0,1,581}){
            var p=new AcademyCampusPlan(seed);
            byte[] vox=new byte[X*Z*Y];
            for(int y=Y0;y<=Y1;y++)for(int z=Z0;z<=Z1;z++)for(int x=X0;x<=X1;x++){
                var m=p.material(x,y,z);vox[id(x,y,z)]=(byte)(m==null?0:m.ordinal()+1);
            }
            BitSet seen=reach(vox);
            reached(seen,-29,1,55,"courtyard stair entrance");
            reached(seen,-29,-11,42,"service stair landing");
            int rooms=0,rails=0;
            for(int n=1;n<=3;n++)for(int side:new int[]{-1,1})for(int sign:new int[]{-1,1}){
                int y=-12*n+1,x=side*17,z=sign*8;
                reached(seen,x,y,z,"underground room "+p.roomName(x,y,z));rooms++;
                require(p.material(x,y,sign*6)==(sign>0?DOOR_SOUTH_LOWER:DOOR_NORTH_LOWER),"missing dungeon door");
                require(p.material(side*18,y+2,sign*5)==(sign>0?ROOM_SIGN_N:ROOM_SIGN_S),"missing dungeon room sign");
                int furniture=0,theme=0;
                for(int a=8;a<=35;a++)for(int q=8;q<=25;q++)for(int l=0;l<=8;l++){
                    var m=at(vox,side*a,y+l,sign*q);
                    if(m==TABLE||m==BARREL||m==CRATE||m==LIBRARY_SHELF_Z||m==CHAIR_E||m==CHAIR_W)furniture++;
                    if(m==ARCANE_CORE||m==ARCANE_ORRERY||m==ANVIL||m==SMITHING||m==BREWING||m==FURNACE||m==LIBRARY_CASE)theme++;
                }
                require(furniture>=12&&theme>=4,"empty dungeon room "+n+" "+side+" "+sign);
            }
            reached(seen,0,-47,0,"ancient core arena");
            for(int x=-14;x<=14;x++)for(int z=-10;z<=10;z++)
                require(stand(vox,x,-47,z),"blocked boss arena "+x+" "+z);
            require(p.material(0,-40,0)==ARCANE_CORE,"missing ancient core");
            require(p.material(0,-37,0)==CHAIN,"missing suspension");
            for(int y=-48;y<=1;y++)for(int z=-56;z<=56;z++)for(int x=-60;x<=60;x++){
                if(at(vox,x,y,z)==FENCE){rails++;require(AcademyLibraryCheck.ground(at(vox,x,y-1,z)),"unsupported stair guard");}
            }
            var main=new AcademyMainPlan(seed);
            var underground=new AcademyUndergroundPlan(seed);
            for(int n=1;n<=4;n++){
                int y=-12*n;
                for(int z=-56;z<=56;z++)for(int x=-60;x<=60;x++){
                    if(!underground.contains(x,y,z))continue;
                    require(main.islandBottom(x,z)<=y-4,"insufficient foundation "+n+" "+x+" "+z);
                    if(!underground.contains(x+1,y,z)||!underground.contains(x-1,y,z)||!underground.contains(x,y,z+1)||!underground.contains(x,y,z-1)){
                        for(int l=1;l<12;l++)require(main.material(x,y+l,z)!=null,"open underground perimeter "+n+" "+x+" "+z);
                    }
                }
            }
            require(rooms==12&&rails>=12,"dungeon counts "+rooms+" "+rails);
            System.out.println("Underground seed "+seed+" | 12 furnished rooms | arena and four levels | "+rails+" stair guards | "+seen.cardinality()+" reachable cells");
        }
    }
}
