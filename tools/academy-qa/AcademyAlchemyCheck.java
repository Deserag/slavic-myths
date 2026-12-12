package org.slavicmyths.world.dimensions.end.academy;
import java.util.*;
import static org.slavicmyths.world.dimensions.end.academy.AcademyMainPlan.Material.*;
public final class AcademyAlchemyCheck {
    static final int X0=-100,X1=100,Z0=-264,Z1=55,Y0=-54,Y1=80,X=X1-X0+1,Z=Z1-Z0+1,Y=Y1-Y0+1;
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
    static boolean pot(AcademyMainPlan.Material m){return m==POTTED_FERN||m==POTTED_WARPED_ROOTS||m==POTTED_CRIMSON_ROOTS||m==POTTED_ALLIUM||m==POTTED_AZURE_BLUET;}
    public static void main(String[] args){
        long[] seeds={-1,-1,-1};
        for(long s=0;s<1000;s++){int h=new AcademyCampusPlan(s).alchemyHeight(),i=Integer.signum(h)+1;if(seeds[i]<0)seeds[i]=s;}
        for(long seed:seeds){
            require(seed>=0,"missing elevation case");
            var p=new AcademyCampusPlan(seed);int h=p.alchemyHeight(),c=AcademyCampusPlan.ALCHEMY_Z;
            require(h==new AcademyCampusPlan(seed).alchemyHeight(),"non deterministic alchemy height");
            byte[] vox=new byte[X*Z*Y];
            for(int y=Y0;y<=Y1;y++)for(int z=Z0;z<=Z1;z++)for(int x=X0;x<=X1;x++){
                var m=p.material(x,y,z);vox[id(x,y,z)]=(byte)(m==null?0:m.ordinal()+1);
            }
            BitSet seen=reach(vox);
            for(int z=-168;z<=-44;z++){
                int f=p.alchemyBridgeFloor(z);reached(seen,0,f+1,z,"covered bridge");
                require(Math.abs(f-p.alchemyBridgeFloor(z+1))<=1,"steep bridge");
                require(p.material(4,f+1,z)==FENCE&&p.material(0,f+6,z)!=null,"bridge roof/guard");
            }
            int rooms=0,plants=0,waters=0;
            for(int f=-1;f<=2;f++)for(int side:new int[]{-1,1})for(int sign:new int[]{-1,1}){
                int y=h+f*10+1,x=side*18,z=c+sign*8;
                reached(seen,x,y,z,"room "+p.roomName(x,y,z));rooms++;
                require(p.material(x,y,c+sign*6)==(sign>0?DOOR_SOUTH_LOWER:DOOR_NORTH_LOWER),"missing room door");
                require(p.material(side*19,y+2,c+sign*5)==(sign>0?ROOM_SIGN_N:ROOM_SIGN_S),"missing room sign");
                int furniture=0;
                for(int a=8;a<=29;a++)for(int q=7;q<=30;q++){
                    var m=p.material(side*a,y,c+sign*q);
                    if(m==TABLE||m==CHAIR_N||m==CHAIR_S||m==BARREL||m==LIBRARY_SHELF_Z||m==CAULDRON||m==FURNACE||m==CHISELED||m==ENCHANT||m==LECTERN||m==CRATE)furniture++;
                }
                require(furniture>=12,"empty laboratory "+f+" "+side+" "+sign);
            }
            reached(seen,-19,h-9,c-19,"archalchemist arena");
            for(int x=-26;x<=-12;x++)for(int z=c-27;z<=c-11;z++){
                require(AcademyLibraryCheck.ground(p.material(x,h-10,z)),"archalchemist arena floor");
                for(int y=h-9;y<=h-2;y++)require(p.material(x,y,z)==null,"archalchemist arena headroom");
            }
            reached(seen,0,h-9,c+16,"reactor chamber");
            require(p.material(0,h-5,c+21)==ARCANE_CORE,"missing reactor core");
            for(int side:new int[]{-1,1})for(int f=0;f<=1;f++){
                int y=h+f*10+1;
                reached(seen,side*66,y,c,"greenhouse floor");
                reached(seen,side*84,y,c+18,"greenhouse perimeter");
                int count=0;
                for(int a=49;a<=86;a++)for(int q=-27;q<=27;q++){
                    int x=side*a,z=c+q;
                    var m=p.material(x,y+1,z);
                    if(pot(m)){count++;require(p.material(x,y,z)==MOSS_PLANTER,"unsupported pot");}
                    if(p.material(x,y,z)==WATER){
                        waters++;
                        require(AcademyLibraryCheck.ground(p.material(x,y-1,z)),"unsealed channel bottom");
                        require(p.material(x-1,y,z)==TRIM&&p.material(x+1,y,z)==TRIM,"unsealed channel sides");
                        for(int d:new int[]{-1,1})require(p.material(x,y,z+d)==WATER||p.material(x,y,z+d)==TRIM,"unsealed channel end");
                    }
                }
                require(count>=40,"empty greenhouse level "+f+" "+side+" "+count);plants+=count;
            }
            require(rooms==16&&waters==72,"alchemy totals "+rooms+" "+waters);
            System.out.println("Alchemy seed "+seed+" height "+h+" | "+rooms+" furnished rooms | "+plants+" potted plants | "+waters+" contained water cells | "+seen.cardinality()+" reachable cells");
        }
    }
}
