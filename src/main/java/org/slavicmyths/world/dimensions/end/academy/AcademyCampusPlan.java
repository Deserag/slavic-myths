package org.slavicmyths.world.dimensions.end.academy;

import static org.slavicmyths.world.dimensions.end.academy.AcademyMainPlan.Material.*;

/** Single deterministic plan for both operator and pre-login generation. */
public final class AcademyCampusPlan implements AcademyVoxelPlan {
    public static final int TRAINING_X=-204,MIN_X=TRAINING_X-AcademyTrainingPlan.RX,MAX_X=AcademyMainPlan.RX,
        RZ=AcademyMainPlan.RZ,BOTTOM=-54,TOP=AcademyMainPlan.TOP;
    private final AcademyMainPlan main;
    private final AcademyTrainingPlan training;
    private final int height;
    public AcademyCampusPlan(long seed){
        main=new AcademyMainPlan(seed);
        training=new AcademyTrainingPlan(seed^0x581A9E3L);
        long mix=seed^(seed>>>33);mix*=0xff51afd7ed558ccdL;mix^=mix>>>33;
        height=(int)Math.floorMod(mix,25L)-12;
    }
    public int trainingHeight(){return height;}
    public int bridgeFloor(int x){
        if(x>=-100)return 0;
        if(x<=-129)return height;
        return (int)Math.round(height*((-100-x)/29.0));
    }
    public String roomName(int x,int y,int z){return x<-130?training.roomName(x-TRAINING_X,y-height,z):main.roomName(x,y,z);}
    public AcademyMainPlan.Material material(int x,int y,int z){
        int q=Math.abs(z);
        // Covered connector: 7-block clear walking width, railings, structural arches and roof.
        if(x>=-150&&x<=-90&&q<=5){
            int floor=bridgeFloor(x),h=y-floor;
            if(h==0){
                int east=bridgeFloor(x+1),west=bridgeFloor(x-1);
                if(q<=3){if(west<floor)return STAIR_EAST;if(east<floor)return STAIR_WEST;}
                return TRIM;
            }
            if(h==-1&&q<=5)return BRICK;
            if(h>=1&&h<=5&&q<=3)return null;
            if(q==4&&h==1)return FENCE;
            if(q==5&&h>=1&&h<=6&&Math.floorMod(x+150,10)<=1)return h==1||h==6?TRIM:TUFF;
            if(h==6||h==7&&q<=2)return q==5?TRIM:ROOF_TEAL;
            if(h==-2&&q>=3)return TRIM;
            if(h<-2&&h>=-9&&q>=3){
                int u=Math.floorMod(x+150,10),depth=Math.min(u,10-u);
                if(h>=-9+depth&&u<=1||h==-8+depth||h==-7+depth)return BRICK;
            }
        }
        // Continuous plaza routes; cut a real passage in the central building's west wall.
        if(x>=-100&&x<=-70&&q<=3){
            if(y==0)return TILE;
            if(y>=1&&y<=4)return null;
        }
        if(x<-125)return training.material(x-TRAINING_X,y-height,z);
        return main.material(x,y,z);
    }
}
