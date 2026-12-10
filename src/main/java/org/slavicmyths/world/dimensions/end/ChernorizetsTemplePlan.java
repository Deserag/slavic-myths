package org.slavicmyths.world.dimensions.end;

/** Pure, versioned voxel plan. Y=0 is the finished ceremonial court. No new block IDs. */
public final class ChernorizetsTemplePlan {
    public static final int VERSION=3,RADIUS=50,BOTTOM=-18,TOP=42;
    public enum Material { AIR, RIDGE, OBSIDIAN, STONE, COBBLE, MOSSY_COBBLE, ANDESITE, STONE_BRICK,
        CRACKED_BRICK, MOSSY_BRICK, CHISELED_BRICK, CLAY_BRICK, BLACKSTONE, BLACK_BRICK,
        DARK_LOG, SPRUCE, OAK, STRIPPED_DARK, STRIPPED_OAK, SANDSTONE, AMETHYST, LIGHT, CRYSTAL,
        ROOF_N, ROOF_S, ROOF_E, ROOF_W, STEP_N, BENCH_N, BENCH_S, BENCH_E, BENCH_W, WOOD_SLAB, DARK_SLAB, STONE_SLAB, FENCE, PURPLE_CARPET, RED_CARPET, TABLE, CAULDRON, BOOKS, BARREL, LANTERN, CHAIN, SOUL_LANTERN, PURPLE_GLASS, GOLD_BLOCK, DARK_TRAPDOOR, WALL }
    private final long seed;
    private final int version;
    public int version(){return version;}
    public ChernorizetsTemplePlan(long seed){this(seed,VERSION);}
    public ChernorizetsTemplePlan(long seed,int version){if(version<1||version>VERSION)throw new IllegalArgumentException("Unknown temple plan "+version);this.seed=seed;this.version=version;}
    private int hash(int x,int y,int z){long h=seed^(x*341873128712L)^(z*132897987541L)^(y*42317861L);h=(h^(h>>>30))*0xbf58476d1ce4e5b9L;return (int)Math.floorMod(h^(h>>>27),100);}
    public static double oct(int x,int z){return Math.max(Math.max(Math.abs(x),Math.abs(z)),(Math.abs(x)+Math.abs(z))*.70710678118);}
    public static boolean footprint(int x,int z){return Math.hypot(x,z)<=RADIUS;}
    public record Column(int x,int z,double r,double o,int post,int idolX,int idolZ,boolean entrance,boolean path){}
    private static final int[][] POSTS=positions(40,32), INNER=positions(23,16), IDOLS=positions(31,8);
    private static int[][] positions(int radius,int n){int[][] a=new int[n][2];for(int i=0;i<n;i++){double t=2*Math.PI*(i+.5)/n;a[i][0]=(int)Math.round(radius*Math.cos(t));a[i][1]=(int)Math.round(radius*Math.sin(t));}return a;}
    public Column column(int x,int z){
        int post=0,ix=100,iz=100;
        for(var p:POSTS)if(Math.abs(x-p[0])<=1&&Math.abs(z-p[1])<=1){post=1;break;}
        for(var p:INNER)if(Math.abs(x-p[0])<=1&&Math.abs(z-p[1])<=1){post=2;break;}
        for(var p:IDOLS)if(Math.abs(x-p[0])<=3&&Math.abs(z-p[1])<=3){ix=x-p[0];iz=z-p[1];break;}
        boolean entry=Math.abs(x)<=5&&z>=0;
        boolean path=Math.abs(x)<=3||Math.abs(z)<=3;
        return new Column(x,z,Math.hypot(x,z),oct(x,z),post,ix,iz,entry,path);
    }
    private Material masonry(int x,int y,int z,boolean formal){
        // Mix larger stone patches with occasional individual worn bricks, not a pure checkerboard.
        int patch=hash(Math.floorDiv(x,3),Math.floorDiv(y,2),Math.floorDiv(z,3));
        int h=hash(x,y,z)<22?hash(x,y,z):patch;
        if(formal)return h<52?Material.STONE_BRICK:h<65?Material.CRACKED_BRICK:h<73?Material.MOSSY_BRICK:h<82?Material.ANDESITE:h<89?Material.STONE:h<96?Material.COBBLE:Material.CLAY_BRICK;
        return h<30?Material.COBBLE:h<52?Material.STONE:h<70?Material.ANDESITE:h<80?Material.MOSSY_COBBLE:h<92?Material.RIDGE:Material.OBSIDIAN;
    }
    private static Material inward(int x,int z){return Math.abs(x)>Math.abs(z)?x>0?Material.ROOF_W:Material.ROOF_E:z>0?Material.ROOF_N:Material.ROOF_S;}
    public Material material(Column c,int y){
        Material shell=architecture(c,y);
        if(version==1||shell==null)return shell;
        if(version>=3){
            for(int i=0;i<org.slavicmyths.entity.boss.end.chernorizets.ChernorizetsRules.IDOLS;i++){
                int dx=Math.abs(c.x-org.slavicmyths.entity.boss.end.chernorizets.ChernorizetsRules.postX(i));
                int dz=Math.abs(c.z-org.slavicmyths.entity.boss.end.chernorizets.ChernorizetsRules.postZ(i));
                if(dx<=1&&dz<=1){if(y==0)return Material.CHISELED_BRICK;if(y==1)return Material.BLACK_BRICK;if(y>=2&&y<=6)return Material.AIR;}
            }
        }
        Material detail=interior(c,y,shell);
        return detail==null?shell:detail;
    }
    /** Furniture occupies side bays, not the central fighting floor or entry aisle. */
    private Material interior(Column c,int y,Material shell){
        int x=c.x,z=c.z,a=Math.abs(x);
        if(y<0)return null;
        if(c.o<=20){
            // Four rows per side, oriented toward the northern ritual dais.
            if(a>=13&&a<=18&&z>=-7&&z<=11&&Math.floorMod(z+7,5)==0){
                if(y==1)return Material.BENCH_N;
                if(y==2&&(a==13||a==18))return Material.DARK_SLAB;
            }
            // Separate side aisles and a continuous ceremonial runner.
            if(y==1&&shell==Material.AIR&&((a<=2&&z>=-12&&z<=20)||(a>=11&&a<=12&&z>=-10&&z<=14)))
                return Material.PURPLE_CARPET;
            // Raised sanctuary with a central table, offerings and carved timber screen.
            if(z>=-20&&z<=-14&&a<=9){
                if(y==1)return z==-14?Material.STONE_SLAB:Material.STONE_BRICK;
                if(z>=-19&&z<=-17&&a<=3){
                    if(y==2)return a==3?Material.CHISELED_BRICK:Material.DARK_LOG;
                    if(y==3)return a==0&&z==-18?Material.CHISELED_BRICK:Material.STONE_BRICK;
                    if(y==4&&a==2&&z==-18)return Material.CAULDRON;
                    if(y==4&&x==0&&z==-18)return Material.CRYSTAL;
                }
                if(a>=6&&a<=8&&z==-19){
                    if(y<=7&&y>=2)return y%3==0?Material.STRIPPED_OAK:Material.DARK_LOG;
                    if(y==8)return Material.LANTERN;
                }
            }
            // Front edge of the sanctuary, with a central aisle and two symmetrical officiant seats.
            if(z==-13&&a>=5&&a<=9){
                if(y==1)return Material.DARK_SLAB;
                if(y==2&&(a==5||a==9))return Material.STRIPPED_OAK;
            }
            if(z==-16&&a>=7&&a<=8&&y==2)return Material.BENCH_S;
            if(y==1&&shell==Material.AIR&&a>=3&&a<=9&&z>=-12&&z<=-10&&(a==3||z==-10))return Material.RED_CARPET;
            if(y==0&&c.o>=10&&c.o<=11&&a>3)return Material.CHISELED_BRICK;
            // Small offering stations beside the seating rows.
            if(a==19&&(z==-9||z==6||z==13)){
                if(y==1)return Material.CHISELED_BRICK;
                if(y==2)return Material.TABLE;
                if(y==3)return z==6?Material.CAULDRON:Material.LANTERN;
            }
            // Wall cabinets and low offering benches; keep a gap from main arcade.
            if(a>=18&&a<=20&&z>=-12&&z<=12&&Math.floorMod(z,6)<=2){
                if(y==1)return Material.DARK_LOG;
                if(y==2)return Material.WOOD_SLAB;
                if(y==3&&Math.floorMod(z,6)==1)return Material.LANTERN;
            }
            // Suspended lamps at the side of the arena, safely above combat.
            if((a==8||a==16)&&(z==-9||z==6||z==14)){
                if(y==10)return Material.SOUL_LANTERN;
                if(y>=11&&y<=16)return Material.CHAIN;
                if(y==17)return Material.DARK_LOG;
            }
            // Corner banners rendered as colored glass in timber frames, no block entity.
            if(a>=14&&a<=15&&z<=-13&&z>=-16&&y>=5&&y<=9)
                return y==5||y==9?Material.STRIPPED_OAK:Material.PURPLE_GLASS;
        }
        // Open side pavilions for attendants: two 7x9 rooms in the ritual courtyard.
        if(a>=26&&a<=34&&Math.abs(z)<=4){
            int u=a-30,v=z;
            if(y==0)return Material.STONE_BRICK;
            if(y==6||y==7&&Math.abs(v)<=2)return Material.BLACK_BRICK;
            if(y==1&&Math.abs(u)==4&&Math.abs(v)==4)return Material.STONE_BRICK;
            if(y>=2&&y<=5&&Math.abs(u)==4&&Math.abs(v)==4)return Material.DARK_LOG;
            if(y>=1&&y<=4&&v==-4&&Math.abs(u)<=3)return y==3?Material.PURPLE_GLASS:Material.SPRUCE;
            if(y>=1&&y<=3&&v==4&&Math.abs(u)>=2)return Material.SPRUCE;
            if(v==-2&&Math.abs(u)<=2){
                if(y==1)return Material.DARK_LOG;
                if(y==2)return Material.WOOD_SLAB;
                if(y==3&&u==0)return Material.LANTERN;
            }
            if(v==-3&&u==-3&&y>=1&&y<=3)return Material.BOOKS;
            if(v==-3&&u==3&&y==1)return Material.BARREL;
            if(v==2&&u==0&&y==1)return Material.PURPLE_CARPET;
            if(v==2&&Math.abs(u)==3&&y==1)return x>0?Material.BENCH_W:Material.BENCH_E;
        }
        // Gallery seating against the outer wall, leaving its central lane open.
        if(c.r>=43&&c.r<=44.5&&!c.path&&c.post==0&&hash(Math.floorDiv(x,4),0,Math.floorDiv(z,4))<65){
            if(y==1)return Math.abs(x)>Math.abs(z)?x>0?Material.BENCH_W:Material.BENCH_E:z>0?Material.BENCH_N:Material.BENCH_S;
        }
        if(c.r>=39&&c.r<=42&&c.post==1&&!c.entrance){
            if(y==5&&c.r>40.5)return Material.SOUL_LANTERN;
            if(y==6&&c.r>40.5)return Material.CHAIN;
        }
        return null;
    }
    private Material architecture(Column c,int y){
        int x=c.x,z=c.z;double r=c.r,o=c.o;
        if(r>RADIUS||y<BOTTOM||y>TOP)return null;
        if(c.entrance&&z>=45&&Math.abs(x)<=4){
            int step=-((z-44)/2);
            if(y==step)return Material.STEP_N;
            if(y>step&&y<=0)return Material.AIR;
        }
        // Full court foundation; taper outer edge into the existing ridge terrain.
        if(y<0){
            if(version==1&&r>48&&y<-3)return null;
            if(version==1&&r>46&&y<-8)return null;
            return y<=-4?masonry(x,y,z,false):masonry(x,y,z,true);
        }
        // Broad stair approach on the southern axis, four steps below the court.
        if(c.entrance&&z>=45){
            int level=-(z-44)/2;
            if(y==0&&level==0)return Material.STONE_BRICK;
            if(y>=1&&y<=6&&Math.abs(x)==5&&z<=48)return y==6?Material.LIGHT:Material.CHISELED_BRICK;
            return Material.AIR;
        }
        if(y==0){
            if(o<=24)return (o>=19&&o<=20||Math.abs(x)==Math.abs(z)&&o<17)?Material.CHISELED_BRICK:masonry(x,y,z,true);
            if(c.path||r>=36&&r<=46)return masonry(x,y,z,true);
            return masonry(x,y,z,false);
        }
        // Roof finial: geometric solar sign built from logs and sandstone, not a new block.
        if(y>=33&&o<=4){
            if(y<=36&&Math.abs(x)<=1&&Math.abs(z)<=1)return Material.STRIPPED_OAK;
            if(z==0&&y>=35&&y<=42&&(x==0||y==38&&Math.abs(x)<=4||Math.abs(x)==Math.abs(y-38)&&Math.abs(x)<=3))return Material.SANDSTONE;
        }
        // Main octagonal roof. Each receding course has a two-block overlap.
        if(o<=25&&y>=16&&y<=32){
            int roof=16+(int)Math.floor((25-o)*.64);
            if(y==roof||y==roof-1)return y==roof&&Math.abs(x)!=Math.abs(z)?inward(x,z):Material.BLACK_BRICK;
            if(y==roof-2&&(Math.abs(x)<=1||Math.abs(z)<=1||Math.abs(Math.abs(x)-Math.abs(z))<=1))return Material.DARK_LOG;
        }
        // Open central combat volume, wall shell and entrance facing south.
        if(o<=24&&y<=16){
            boolean door=Math.abs(x)<=4&&z>=0&&y<=10;
            if(o>=21&&o<=23.5&&!door){
                if(c.post==2)return y%5==0?Material.STRIPPED_OAK:Material.DARK_LOG;
                if(y<=2)return masonry(x,y,z,true);
                if(y==12||y==15||y==16)return y==15?Material.STRIPPED_OAK:Material.SPRUCE;
                if(y>=3&&y<=11){
                    int u=Math.abs(x)+Math.abs(z);
                    if(u%7<=1)return Material.STRIPPED_DARK;
                    if(y<=4||y>=10)return Material.SPRUCE;
                    if(u%7==3&&y==7)return Material.LIGHT;
                }
            }
            if(o<=18&&((Math.abs(x)==17&&Math.abs(z)<=1)||(Math.abs(z)==17&&Math.abs(x)<=1))){if(y==1)return Material.LIGHT;if(y==2&&Math.abs(x+z)==17)return Material.CRYSTAL;}
            if(o>=20&&y==13&&hash(x,0,z)<13)return Material.LIGHT;
            if(door&&o>=20&&y==11)return Material.STRIPPED_OAK;
            return Material.AIR;
        }
        // Eight free-standing carved idols, built from ordinary logs and planks.
        if(Math.abs(c.idolX)<=3&&Math.abs(c.idolZ)<=3){
            int a=c.idolX,b=c.idolZ;
            if(y<=2)return y==2?Material.CHISELED_BRICK:masonry(x,y,z,true);
            if(y==3&&Math.abs(a)<=2&&Math.abs(b)<=2)return Material.RIDGE;
            if(y>=4&&y<=16&&Math.abs(a)<=1&&Math.abs(b)<=1)return y%4==0?Material.STRIPPED_OAK:Material.STRIPPED_DARK;
            if(y>=12&&y<=16&&Math.abs(a)<=2&&Math.abs(b)<=1){
                if(y==15&&Math.abs(a)==2)return Material.DARK_LOG;
                if(y==14&&Math.abs(a)==2)return Material.OBSIDIAN;
                return Material.STRIPPED_OAK;
            }
            if(y==17&&Math.abs(a)<=2&&Math.abs(b)<=2)return Material.DARK_LOG;
            if(y==18&&a==0&&b==0)return Material.SANDSTONE;
            if(y==3&&Math.abs(a)==3&&b==0)return Material.LIGHT;
        }
        // Ring gallery: a two-sided pitched roof, open arcade and low masonry railing.
        if(r>=36&&r<=47){
            int roof=12-(int)Math.floor(Math.abs(r-41.5)*.8);
            if(y==roof||y==roof-1)return y==roof?Material.BLACKSTONE:Material.BLACK_BRICK;
            if(c.post==1&&!c.entrance&&y>=2&&y<roof-1)return y==3||y==roof-2?Material.STRIPPED_OAK:Material.DARK_LOG;
            if(!c.entrance&&(r>=45||r<=37)&&y<=2)return masonry(x,y,z,true);
            if(!c.entrance&&(r>=45||r<=37)&&y==3&&((x+z)&3)==0)return Material.STRIPPED_OAK;
            if(y==7&&r>=39&&r<=44&&((Math.abs(x)%6==0)||(Math.abs(z)%6==0)))return Material.SPRUCE;
            if(y==6&&c.post==1&&!c.entrance)return Material.LIGHT;
        }
        // Gate, paired timber posts and stepped lintel.
        if(z>=40&&z<=44&&Math.abs(x)<=7){
            if(Math.abs(x)>=5&&y<=9)return y==1||y==9?Material.CHISELED_BRICK:Material.DARK_LOG;
            if(y==9||y==10&&Math.abs(x)<=5||y==11&&Math.abs(x)<=2)return Material.STRIPPED_OAK;
        }
        // Low crystal plinths in the courtyard and around the exterior wall.
        if(y<=3&&r>=26&&r<=35&&!c.path&&((Math.abs(x)%11==0&&Math.abs(z)%11==0))){
            return y==1?Material.RIDGE:y==2?Material.AMETHYST:Material.CRYSTAL;
        }
        if(r>=47&&r<=49&&hash(x,0,z)<9){if(y==1)return Material.RIDGE;if(y==2)return Material.CRYSTAL;}
        return Material.AIR;
    }
}
