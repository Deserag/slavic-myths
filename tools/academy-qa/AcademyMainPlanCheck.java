package org.slavicmyths.world.dimensions.end.academy;
import java.util.*;
import static org.slavicmyths.world.dimensions.end.academy.AcademyMainPlan.Material.*;
public final class AcademyMainPlanCheck {
    private static void require(boolean pass,String message){if(!pass)throw new AssertionError(message);}
    public static void main(String[] args){
        for(long seed:new long[]{0,1,-1,581,98274121}){
            var p=new AcademyMainPlan(seed);
            require(p.rooms().size()==60,"room count");
            Set<String> layouts=new HashSet<>();
            for(var room:p.rooms()){
                int f=room.floor()*10,doorX=room.side()*(23+room.bay()*15+7),doorZ=room.half()*4;
                require(p.material(doorX,f,doorZ)==FLOOR,"door floor "+room);
                require(p.material(doorX,f+1,doorZ)==(doorZ>0?DOOR_SOUTH_LOWER:DOOR_NORTH_LOWER),"door lower "+room);
                require(p.material(doorX,f+2,doorZ)==(doorZ>0?DOOR_SOUTH_UPPER:DOOR_NORTH_UPPER),"door upper "+room);
                require(p.material(doorX,f+1,doorZ+room.half())==null&&p.material(doorX,f+2,doorZ+room.half())==null,"inside door clearance "+room);
                int furniture=0,desks=0,seats=0,lights=0;StringBuilder signature=new StringBuilder();
                for(int u=1;u<15;u++)for(int v=1;v<25;v++)for(int l=1;l<9;l++){
                    var m=p.material(room.side()*(23+room.bay()*15+u),f+l,room.half()*(4+v));
                    if(m==DESK_TOP||m==DESK_LEG||m==SEAT_NORTH||m==SEAT_SOUTH||m==SEAT_EAST||m==SEAT_WEST||m==BOOKS||m==BARREL||m==LECTERN)furniture++;
                    if(m==DESK_TOP)desks++;if(m==SEAT_NORTH||m==SEAT_SOUTH||m==SEAT_EAST||m==SEAT_WEST)seats++;
                    if(m==CANDLE_LIGHT||m==SOUL_LIGHT||m==LIGHT)lights++;
                    signature.append(m==null?'-':(char)('A'+m.ordinal()));
                }
                require(furniture>=12,"unfurnished room "+room);
                require(lights<=2,"too many lamps "+room);
                if(Set.of("lecture","theory","history","seminar","classroom","consultation").contains(room.use()))require(desks>=8&&seats>=8,"missing furniture "+room);
                layouts.add(signature.toString());
            }
            require(layouts.size()>=10,"repetitive interiors "+layouts.size());
            for(int f=0;f<5;f++)for(int s:new int[]{-1,1})for(int step=1;step<=10;step++){
                int x=s*(f%2==0?14:19),z=f%2==0?-6+step:5-step,y=f*10+step;
                require(p.material(x,y,z)==(f%2==0?STAIR_SOUTH:STAIR_NORTH),"missing stair "+f+"/"+step);
                require(p.material(x,y+1,z)==null&&p.material(x,y+2,z)==null,"blocked stair "+f+"/"+step);
            }
            int windows=0;
            for(int f=0;f<5;f++)for(int x=25;x<67;x++)for(int z:new int[]{-30,30})for(int l=2;l<=8;l++){
                int y=f*10+l;if(p.material(x,y,z)!=GLASS)continue;
                require(p.material(x,y,z-Integer.signum(z))==null,"blocked interior window");
                require(p.material(x,y,z+Integer.signum(z))==null,"blocked exterior window");
                windows++;
            }
            for(int f=0;f<5;f++)for(int z=-29;z<=29;z++)for(int x:new int[]{-68,68})for(int l=2;l<=8;l++){
                int y=f*10+l;if(p.material(x,y,z)!=GLASS)continue;
                require(p.material(x-Integer.signum(x),y,z)==null,"blocked side window inside");
                require(p.material(x+Integer.signum(x),y,z)==null,"blocked side window outside");
                windows++;
            }
            require(windows>100,"insufficient glazing");
            require(p.material(16,25,43)==COLUMN,"central buttress");
            require(p.material(16,57,43)==BRASS,"central finial");
            require(p.material(0,5,42)==null,"front entrance");
            require(p.material(0,20,0)==null,"atrium");
            require(p.material(0,92,0)==ROOF||p.material(0,92,0)==TRIM,"upper hall roof");
            require(p.material(30,55,0)==null,"pitched roof interior");
            require(p.material(64,75,29)!=null,"pinnacle silhouette");
            var q=new AcademyMainPlan(seed);
            for(int x=-94;x<=94;x+=7)for(int z=-70;z<=70;z+=7)for(int y=-40;y<=96;y+=3)
                require(p.material(x,y,z)==q.material(x,y,z),"non-deterministic material");
        }
        System.out.println("Academy v2: five seeds, 60 real doors, diverse furnished rooms, stairs, glazing and sparse lights OK");
    }
}
