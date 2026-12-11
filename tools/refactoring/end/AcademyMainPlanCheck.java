package org.slavicmyths.world.dimensions.end.academy;
import java.util.*;
import static org.slavicmyths.world.dimensions.end.academy.AcademyMainPlan.Material.*;
public final class AcademyMainPlanCheck {
    private static void require(boolean pass,String message){if(!pass)throw new AssertionError(message);}
    public static void main(String[] args){
        for(long seed:new long[]{0,1,-1,581,98274121}){
            var p=new AcademyMainPlan(seed);
            require(p.rooms().size()==60,"room count");
            for(var room:p.rooms()){
                int f=room.floor()*10;
                int doorX=room.side()*(24+room.bay()*16+7),doorZ=room.half()*6;
                require(p.material(doorX,f,doorZ)==FLOOR,"door floor "+room);
                require(p.material(doorX,f+1,doorZ)==null&&p.material(doorX,f+2,doorZ)==null,"door clearance "+room);
                int furniture=0;
                for(int x=room.x0()+1;x<room.x1();x++)for(int z=room.z0()+1;z<room.z1();z++)for(int y=f+1;y<f+8;y++){
                    var m=p.material(x,y,z);
                    if(m==DESK||m==SEAT||m==BOOKS||m==BARREL||m==LECTERN)furniture++;
                }
                require(furniture>=12,"unfurnished room "+room);
            }
            for(int f=0;f<5;f++)for(int s:new int[]{-1,1})for(int step=1;step<=10;step++){
                int x=s*21,z=-14+step,y=f*10+step;
                require(p.material(x,y,z)==STAIR_SOUTH,"missing stair "+f+"/"+step);
                require(p.material(x,y+1,z)==null&&p.material(x,y+2,z)==null,"blocked stair "+f+"/"+step);
            }
            for(int h:new int[]{0,9})for(int step=1;step<=9;step++){
                int y=50+h+step,z=-21+step;
                require(p.material(35,y,z)==STAIR_SOUTH,"upper gallery stair");
                require(p.material(35,y+1,z)==null&&p.material(35,y+2,z)==null,"upper gallery clearance");
            }
            require(p.material(5,5,44)==null,"front entrance");
            require(p.material(16,5,44)==GLASS,"facade window");
            require(p.material(0,20,0)==null,"atrium");
            require(p.material(0,88,0)==ROOF,"upper hall roof");
            var q=new AcademyMainPlan(seed);
            for(int x=-90;x<=90;x+=7)for(int z=-66;z<=66;z+=7)for(int y=-34;y<=88;y+=3)
                require(p.material(x,y,z)==q.material(x,y,z),"non-deterministic material");
        }
        System.out.println("Academy main plan: five seeds, 60 rooms, stairs, windows and deterministic geometry OK");
    }
}
