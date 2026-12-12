package org.slavicmyths.world.dimensions.end.academy;

import static org.slavicmyths.world.dimensions.end.academy.AcademyMainPlan.Material.*;

/** Single deterministic plan for both operator and pre-login generation. */
public final class AcademyCampusPlan implements AcademyVoxelPlan {
    public static final int TRAINING_X=-204,MIN_X=TRAINING_X-AcademyTrainingPlan.RX,LIBRARY_X=204,MAX_X=LIBRARY_X+AcademyLibraryPlan.RX,
        RZ=AcademyMainPlan.RZ,DORM_Z=200,MAX_Z=DORM_Z+AcademyDormitoryPlan.RZ,ALCHEMY_Z=-200,MIN_Z=ALCHEMY_Z-AcademyAlchemyPlan.RZ,BOTTOM=-54,TOP=AcademyMainPlan.TOP;
    public record ResearchSite(int x,int z,int height,int parentHeight,AcademyResearchPlan plan){}
    private final ResearchSite[] research;
    private final AcademyMainPlan main;
    private final AcademyTrainingPlan training;
    private final AcademyLibraryPlan library;
    private final AcademyDormitoryPlan dorm;
    private final AcademyAlchemyPlan alchemy;
    private final int height,libraryHeight,dormHeight,alchemyHeight;
    public AcademyCampusPlan(long seed){
        main=new AcademyMainPlan(seed);
        training=new AcademyTrainingPlan(seed^0x581A9E3L);
        long mix=seed^(seed>>>33);mix*=0xff51afd7ed558ccdL;mix^=mix>>>33;
        height=(int)Math.floorMod(mix,25L)-12;
        library=new AcademyLibraryPlan(seed^0x581B1B1L);
        long lm=(seed^0x581B1B1L)*0xc4ceb9fe1a85ec53L;lm^=lm>>>33;
        libraryHeight=(int)Math.floorMod(lm,25L)-12;
        dorm=new AcademyDormitoryPlan(seed^0x581D04L);
        long dm=(seed^0x581D04L)*0xff51afd7ed558ccdL;dm^=dm>>>33;
        dormHeight=(int)Math.floorMod(dm,25L)-12;
        alchemy=new AcademyAlchemyPlan(seed^0x581A1C4L);
        long am=(seed^0x581A1C4L)*0xc4ceb9fe1a85ec53L;am^=am>>>33;
        alchemyHeight=(int)Math.floorMod(am,25L)-12;
        var kinds=AcademyResearchPlan.Kind.values();
        research=new ResearchSite[kinds.length];
        for(int i=0;i<kinds.length;i++){
            int x=i<2?TRAINING_X+28:LIBRARY_X,z=i%2==0?-140:140;
            long ts=(seed^((i+1)*0x581B01L))*0xff51afd7ed558ccdL;ts^=ts>>>33;
            research[i]=new ResearchSite(x,z,(int)Math.floorMod(ts,25L)-12,i<2?height:libraryHeight,new AcademyResearchPlan(kinds[i],ts));
        }
    }
    public ResearchSite[] researchSites(){return research.clone();}
    public int researchBridgeFloor(ResearchSite site,int z){
        int q=Math.abs(z);
        if(q<=58)return site.parentHeight();
        if(q>=105)return site.height();
        return site.parentHeight()+(int)Math.round((site.height()-site.parentHeight())*((q-58)/47.0));
    }
    public int alchemyHeight(){return alchemyHeight;}
    public int alchemyBridgeFloor(int z){if(z>=-75)return 0;if(z<=-136)return alchemyHeight;return (int)Math.round(alchemyHeight*((-75-z)/61.0));}
    public int dormHeight(){return dormHeight;}
    public int dormBridgeFloor(int z){if(z<=75)return 0;if(z>=140)return dormHeight;return (int)Math.round(dormHeight*((z-75)/65.0));}
    public int trainingHeight(){return height;}
    public int libraryHeight(){return libraryHeight;}
    public int libraryBridgeFloor(int x){if(x<=100)return 0;if(x>=130)return libraryHeight;return (int)Math.round(libraryHeight*((x-100)/30.0));}
    public int bridgeFloor(int x){
        if(x>=-100)return 0;
        if(x<=-129)return height;
        return (int)Math.round(height*((-100-x)/29.0));
    }
    public String roomName(int x,int y,int z){for(var t:research)if(Math.abs(x-t.x())<=AcademyResearchPlan.R&&Math.abs(z-t.z())<=AcademyResearchPlan.R)return t.plan().roomName(x-t.x(),y-t.height(),z-t.z());return z<=-136?alchemy.roomName(x,y-alchemyHeight,z-ALCHEMY_Z):z>=140?dorm.roomName(x,y-dormHeight,z-DORM_Z):x<-130?training.roomName(x-TRAINING_X,y-height,z):x>=130?library.roomName(x-LIBRARY_X,y-libraryHeight,z):main.roomName(x,y,z);}
    public AcademyMainPlan.Material material(int x,int y,int z){
        int q=Math.abs(z),a=Math.abs(x);
        for(var t:research){
            int dx=x-t.x(),dz=z-t.z(),side=Math.abs(dx),start=t.x()<0?17:18;
            if(Integer.signum(z)==Integer.signum(t.z())&&q>=start&&q<=120&&side<=5){
                int f=researchBridgeFloor(t,z),h=y-f;
                if(h==0){if(side<=3){if(researchBridgeFloor(t,z-1)<f)return STAIR_SOUTH;if(researchBridgeFloor(t,z+1)<f)return STAIR_NORTH;}return TRIM;}
                if(h==-1)return BRICK;
                if(h>=1&&h<=5&&side<=3)return null;
                if(h==1&&side==4)return FENCE;
                if(side==5&&h>=1&&h<=6&&Math.floorMod(q-start,10)<=1)return h==1||h==6?TRIM:TUFF;
                if(h==6||h==7&&side<=2)return side==5?TRIM:ROOF_TEAL;
                if(h>=-9&&h<=-2&&side>=3&&(h==-2||Math.floorMod(q-start,10)<=1))return BRICK;
            }
            if(side<=AcademyResearchPlan.R&&Math.abs(dz)<=AcademyResearchPlan.R)return t.plan().material(dx,y-t.height(),dz);
        }
        // Northern gallery connects the inhabited main nave to the alchemical college.
        if(z>=-168&&z<=-44&&a<=5){
            int f=alchemyBridgeFloor(z),h=y-f;
            if(h==0){if(a<=3){if(alchemyBridgeFloor(z-1)<f)return STAIR_SOUTH;if(alchemyBridgeFloor(z+1)<f)return STAIR_NORTH;}return TRIM;}
            if(h==-1)return BRICK;
            if(h>=1&&h<=5&&a<=3)return null;
            if(a==4&&h==1)return FENCE;
            if(a==5&&h>=1&&h<=6&&Math.floorMod(z+168,10)<=1)return h==1||h==6?TRIM:TUFF;
            if(h==6||h==7&&a<=2)return a==5?TRIM:ROOF_TEAL;
            if(h>=-9&&h<=-2&&a>=3){int u=Math.floorMod(z+168,10);if(h==-2||u<=1)return BRICK;}
        }
        if(z<=-136)return alchemy.material(x,y-alchemyHeight,z-ALCHEMY_Z);
        if(z>=60&&z<=170&&a<=5){
            int f=dormBridgeFloor(z),h=y-f;
            if(h==0){if(a<=3){if(dormBridgeFloor(z-1)<f)return STAIR_SOUTH;if(dormBridgeFloor(z+1)<f)return STAIR_NORTH;}return TRIM;}
            if(h==-1)return BRICK;
            if(h>=1&&h<=5&&a<=3)return null;
            if(a==4&&h==1)return FENCE;
            if(a==5&&h>=1&&h<=6&&Math.floorMod(z-60,10)<=1)return h==1||h==6?TRIM:TUFF;
            if(h==6||h==7&&a<=2)return a==5?TRIM:ROOF_TEAL;
            if(h>=-9&&h<=-2&&a>=3){int u=Math.floorMod(z-60,10);if(h==-2||u<=1)return BRICK;}
        }
        if(z>=140)return dorm.material(x,y-dormHeight,z-DORM_Z);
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
        // Eastern connector has its own independent elevation and a real doorway into the library.
        if(x>=90&&x<=156&&q<=5){
            int f=libraryBridgeFloor(x),h=y-f;
            if(h==0){
                if(q<=3){if(libraryBridgeFloor(x-1)<f)return STAIR_EAST;if(libraryBridgeFloor(x+1)<f)return STAIR_WEST;}
                return TRIM;
            }
            if(h==-1)return BRICK;
            if(h>=1&&h<=5&&q<=3)return null;
            if(q==4&&h==1)return FENCE;
            if(q==5&&h>=1&&h<=6&&Math.floorMod(x-90,10)<=1)return h==1||h==6?TRIM:TUFF;
            if(h==6||h==7&&q<=2)return q==5?TRIM:ROOF_TEAL;
            if(h==-2&&q>=3)return TRIM;
            if(h<-2&&h>=-9&&q>=3){
                int u=Math.floorMod(x-90,10),d=Math.min(u,10-u);
                if(h>=-9+d&&u<=1||h==-8+d||h==-7+d)return BRICK;
            }
        }
        if(x>=70&&x<=100&&q<=3){if(y==0)return TILE;if(y>=1&&y<=4)return null;}
        if(x>=130)return library.material(x-LIBRARY_X,y-libraryHeight,z);
        if(x<-125)return training.material(x-TRAINING_X,y-height,z);
        return main.material(x,y,z);
    }
}
