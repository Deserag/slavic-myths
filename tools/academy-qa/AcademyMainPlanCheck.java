package org.slavicmyths.world.dimensions.end.academy;
import java.util.*;
import static org.slavicmyths.world.dimensions.end.academy.AcademyMainPlan.Material.*;
public final class AcademyMainPlanCheck {
    private static void require(boolean pass,String message){if(!pass)throw new AssertionError(message);}
    private static boolean stair(AcademyMainPlan.Material m){return m==STAIR_NORTH||m==STAIR_SOUTH||m==STAIR_EAST||m==STAIR_WEST;}
    private static boolean door(AcademyMainPlan.Material m){return m==DOOR_NORTH_LOWER||m==DOOR_NORTH_UPPER||m==DOOR_SOUTH_LOWER||m==DOOR_SOUTH_UPPER;}
    private static boolean free(AcademyMainPlan.Material m){return m==null||door(m);}
    private static boolean ground(AcademyMainPlan.Material m){return m==FLOOR||m==DARK_TILE||m==TILE||m==TRIM||m==TUFF||m==CHISELED||m==LAND||m==BRICK||m==WOOD||m==PURPLE_RUNE||m==STONE_RIB||stair(m);}
    private static final int X=201,Z=151,Y=105,XS=100,ZS=75;
    private static int id(int x,int y,int z){return ((y*Z+z+ZS)*X+x+XS);}
    private static boolean inside(int x,int y,int z){return x>=-XS&&x<=XS&&z>=-ZS&&z<=ZS&&y>=0&&y<Y;}
    private static final AcademyMainPlan.Material[] M=AcademyMainPlan.Material.values();
    private static AcademyMainPlan.Material at(byte[] v,int x,int y,int z){if(!inside(x,y,z))return null;int n=v[id(x,y,z)]&255;return n==0?null:M[n-1];}
    private static boolean stand(byte[] v,int x,int y,int z){return y>0&&y<Y-1&&inside(x,y,z)&&free(at(v,x,y,z))&&free(at(v,x,y+1,z))&&ground(at(v,x,y-1,z));}
    private static BitSet reach(byte[] v){
        int[] queue=new int[v.length];int head=0,tail=0;BitSet seen=new BitSet(v.length);
        require(stand(v,0,1,55),"entrance floor");int start=id(0,1,55);queue[tail++]=start;seen.set(start);
        int[] dx={1,-1,0,0},dz={0,0,1,-1};
        while(head<tail){
            int n=queue[head++],x=n%X-XS,z=n/X%Z-ZS,y=n/X/Z;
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
    private static boolean reachable(BitSet s,int x,int y,int z){return inside(x,y,z)&&s.get(id(x,y,z));}
    public static void main(String[] args){
        for(long seed:new long[]{0,1,-1,581,98274121}){
            var p=new AcademyMainPlan(seed);
            require(p.rooms().size()==40,"room count");
            byte[] vox=new byte[X*Z*Y];
            for(int y=0;y<Y;y++)for(int z=-ZS;z<=ZS;z++)for(int x=-XS;x<=XS;x++){
                var m=p.material(x,y,z);vox[id(x,y,z)]=(byte)(m==null?0:m.ordinal()+1);
            }
            BitSet reached=reach(vox);
            for(int z=44;z>=16;z--)require(reachable(reached,0,1,z),"blocked entrance nave "+z);
            require(p.material(0,10,30)==null&&p.material(0,20,30)==null,"low entrance ceiling");
            for(var room:p.rooms()){
                int f=room.floor()*10,doorX=room.side()*(24+room.bay()*15+7),doorZ=room.half()*4;
                require(door(p.material(doorX,f+1,doorZ))&&door(p.material(doorX,f+2,doorZ)),"door "+room);
                require(reachable(reached,doorX,f+1,doorZ+room.half()*2),"unreachable room "+room);
                int furniture=0,tables=0,chairs=0,lights=0;
                for(int u=1;u<15;u++)for(int v=1;v<23;v++)for(int l=1;l<9;l++){
                    var m=p.material(room.side()*(24+room.bay()*15+u),f+l,room.half()*(4+v));
                    if(m==TABLE||m==CHAIR_N||m==CHAIR_S||m==CHAIR_E||m==CHAIR_W||m==BOOK_CASE||m==CABINET||m==LECTERN||m==WARDROBE_N_LOWER||m==WARDROBE_S_LOWER||m==CRATE)furniture++;
                    if(m==TABLE)tables++;
                    if(m==CHAIR_N||m==CHAIR_S||m==CHAIR_E||m==CHAIR_W)chairs++;
                    if(m==CANDLE_LIGHT||m==SOUL_LIGHT)lights++;
                }
                require(furniture>=8,"empty room "+room);require(tables>=4,"no tables "+room);require(lights<=2,"too many lamps "+room);
                if(Set.of("lecture","history","seminar","consultation").contains(room.use()))require(chairs>=6,"no chairs "+room);
            }
            for(var tower:AcademyMainPlan.TOWERS){
                require(p.islandBottom(tower.x(),tower.z())<0,"floating tower");
                require(p.material(tower.x(),0,tower.z())!=null,"missing foundation");
                for(int level=0;level<tower.levels();level++){
                    require(reachable(reached,tower.x(),level*10+1,tower.z()),"unreachable tower level "+tower+" "+level);
                    for(int step=1;step<=10;step++){
                        int x=tower.x()+(level%2==0?-4:3),z=tower.z()+(level%2==0?-6+step:5-step),y=level*10+step;
                        require(stair(p.material(x,y,z))&&free(p.material(x,y+1,z))&&free(p.material(x,y+2,z)),"stair clearance "+tower+" "+level+"/"+step);
                    }
                }
            }
            require(reachable(reached,0,51,8),"upper hall inaccessible");
            require(reachable(reached,0,51,16),"magister arena arrival inaccessible");
            for(int y=51;y<=54;y++)require(p.material(0,y,16)==null,"magister spawn obstructed");
            for(int z:new int[]{-4,28})for(int side:new int[]{-1,1}){
                require(p.material(side*10,51,z)==MECH_ACTIVATOR&&p.material(side*11,51,z)==MECH_CONDUIT&&p.material(side*12,51,z)==MECH_ENERGY_CORE,"magister school circuit");
                require(reachable(reached,side*9,51,z),"magister ward inaccessible");
            }
            for(int s:new int[]{-1,1})for(int h:new int[]{-1,1})for(int bay=0;bay<2;bay++){
                int x=s*(31+15*bay),z=h*8;
                require(reachable(reached,x,51,z),"inaccessible attic "+x+" "+z);
                require(door(p.material(x,51,h*4)),"attic door");
                require(p.material(s*(34+15*bay),53,h*3)==(h>0?ROOM_SIGN_N:ROOM_SIGN_S),"attic sign");
            }
            require(p.rooms().stream().anyMatch(room->room.use().equals("research")),"missing research room");
            for(var room:p.rooms()){
                int sx=room.side()*(34+15*room.bay()),sz=room.half()*3,sy=room.floor()*10+3;
                require(p.material(sx,sy,sz)==(sz>0?ROOM_SIGN_N:ROOM_SIGN_S),"unmarked room "+room);
                if(room.use().equals("research")){
                    int x=room.side()*(24+15*room.bay()+3),z=room.half()*12;
                    require(p.material(x,22,z)==ARCANE_ORRERY,"research instrument missing");
                }
            }
            require(p.material(0,59,0)==ARCANE_CORE&&p.material(0,63,0)==ARCANE_TIP_UP,"missing suspended core");
            for(int y=1;y<30;y++)require(p.material(14,y,20)!=null,"truncated nave pier "+y);
            require(p.rooms().stream().anyMatch(room->room.use().equals("library")),"missing teaching library");
            for(int s:new int[]{-1,1})for(int h:new int[]{-1,1}){
                require(p.material(s*37,59,h*20)!=null,"open raised gable cheek");
                require(p.material(s*46,64,h*17)!=null,"open raised gable rear");
            }
            int rails=0;
            for(int y=1;y<Y;y++)for(int z=-ZS;z<=ZS;z++)for(int x=-XS;x<=XS;x++){
                var m=at(vox,x,y,z);
                if(m==FENCE){rails++;require(ground(at(vox,x,y-1,z)),"unsupported rail "+x+" "+y+" "+z);}
                if(m==CANDLE_LIGHT||m==SOUL_LIGHT||m==UNLIT_CANDLE||m==BREWING||m==LECTERN){
                    var below=at(vox,x,y-1,z);
                    require(ground(below)||below==TABLE||below==AMETHYST,"unsupported decor "+m+" "+x+" "+y+" "+z);
                }
            }
            require(rails>=30,"no gallery guardrails");
            require(p.material(64,100,34)!=null&&p.material(64,1,44)!=null,"tower profile");
            System.out.println("Academy V4 seed "+seed+": reachable rooms, towers and upper hall; "+reached.cardinality()+" walkable positions.");
        }
    }
}
