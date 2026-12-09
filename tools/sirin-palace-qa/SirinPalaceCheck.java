package org.slavicmyths.world.dimensions.end;

public final class SirinPalaceCheck {
    private static void require(boolean value,String what){if(!value)throw new AssertionError(what);}
    private static SirinPalacePlan.Material m(SirinPalacePlan p,int x,int y,int z){return p.material(p.column(x,z),y);}
    public static void main(String[] args){
        int[][] towers={{103,0},{73,73},{0,103},{-73,73},{-103,0},{-73,-73},{0,-103},{73,-73}};
        for(long seed:new long[]{0,1,-1,572202612L}){
            var p=new SirinPalacePlan(seed);
            for(int[] t:towers){
                for(int y=0;y<=30;y+=10){
                    require(m(p,t[0],y,t[1])!=null,"tower floor "+t[0]+","+t[1]+" "+y);
                    require(m(p,t[0],y+3,t[1])==null,"hollow tower");
                }
            }
            for(int k=0;k<4;k++){
                for(int u=96;u>=34;u--){
                    int x=k==0?u:k==2?-u:0,z=k==1?u:k==3?-u:0;
                    int y=SirinPalacePlan.bridgeY(u);
                    require(m(p,x,y,z)!=null,"bridge continuity "+k+"/"+u);
                    require(m(p,x,y+1,z)==null&&m(p,x,y+2,z)==null,"bridge clearance "+k+"/"+u);
                    if(u<96)require(y-SirinPalacePlan.bridgeY(u+1)<=1,"bridge slope");
                }
                for(int u=86;u>=12;u--){
                    int x=k==0?u:k==2?-u:0,z=k==1?u:k==3?-u:0;
                    int y=u<=12?8:SirinPalacePlan.roadY(u);
                    require(m(p,x,y,z)!=null,"garden path continuity "+k+"/"+u);
                    require(m(p,x,y+1,z)==null&&m(p,x,y+2,z)==null,"garden path clearance "+k+"/"+u);
                }
            }
            for(int floor=0;floor<3;floor++)for(int u=91;u<=101;u++){
                int z=floor%2==0?26:33,y=floor*10+(floor%2==0?u-91:101-u);
                require(m(p,u,y,z)!=null,"interior stair floor "+floor+"/"+u);
                require(m(p,u,y+1,z)==null&&m(p,u,y+2,z)==null,"interior stair headroom "+floor+"/"+u);
            }
            for(int y=10;y<55;y++)require(m(p,0,y,0)==null,"royal chamber must float");
            require(m(p,0,76,0)!=null&&m(p,0,79,0)==null,"arena floor and open interior");
            require(m(p,33,90,0)!=null,"arena exterior wall");
            for(int y=0;y<=30;y+=10)require(m(p,94,y,38)!=null,"ring floor");
            require(m(p,111,5,0)==null,"ground cardinal doorway");
            var repeat=new SirinPalacePlan(seed,p.version());
            var rng=new java.util.Random(seed);
            for(int i=0;i<10000;i++){int x=rng.nextInt(271)-135,z=rng.nextInt(271)-135,y=rng.nextInt(160)-32;
                require(m(p,x,y,z)==m(repeat,x,y,z),"determinism");
                if(Math.hypot(x,z)>125)require(m(p,x,y,z)==null,"outside radius");
            }
            var kinds=new java.util.HashSet<SirinPalacePlan.Material>();
            for(int x=-80;x<=80;x++)for(int z=-80;z<=80;z++)for(int y=1;y<=16;y++){var v=m(p,x,y,z);if(v!=null)kinds.add(v);}
            require(kinds.contains(SirinPalacePlan.Material.CRIMSON_STEM)&&kinds.contains(SirinPalacePlan.Material.WARPED_STEM),"Nether garden");
            require(kinds.contains(SirinPalacePlan.Material.CHERRY_LOG)&&kinds.contains(SirinPalacePlan.Material.OAK_LOG),"Overworld gardens");
            require(kinds.contains(SirinPalacePlan.Material.FROST_LOG)||kinds.contains(SirinPalacePlan.Material.GROVE_LOG),"cold garden");
        }
        System.out.println("SIRIN_PALACE_PLAN_PASS: eight hollow towers, four routes, floating chamber, gardens, 40000 deterministic samples");
    }
}
