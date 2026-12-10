package org.slavicmyths.world.structures.koschei;

import static org.slavicmyths.world.structures.koschei.KoscheiCastlePlan.*;

public final class KoscheiCastleCheck {
    private static Material at(int x,int y,int z){return material(column(x,z),y);}
    private static boolean solid(Material m){return m!=null&&m!=Material.AIR&&m!=Material.CARPET&&m!=Material.LANTERN;}
    private static void require(boolean good,String message){if(!good)throw new AssertionError(message);}
    private static void walk(int x,int y,int z){
        require(solid(at(x,y,z)),"missing floor "+x+","+y+","+z);
        require(!solid(at(x,y+1,z))&&!solid(at(x,y+2,z)),"blocked headroom "+x+","+y+","+z);
    }
    private static void internalFlight(int tx,int tz,int base,int height,int start,int lane,int flights){
        for(int f=0;f<flights;f++){
            int z=tz+lane+f%2*4+1;
            for(int step=1;step<height;step++){
                int x=tx+(f%2==0?start+step:start+height-step);
                int y=base+f*height+step;
                Material expected=f%2==0?Material.STEP_EAST:Material.STEP_WEST;
                require(at(x,y,z)==expected,"missing internal stair "+x+","+y+","+z);
                walk(x,y,z);
            }
            int end=tx+(f%2==0?start+height:start);
            walk(end,base+(f+1)*height,z);
        }
    }
    private static boolean walkable(int x,int y,int z){
        return solid(at(x,y,z))&&!solid(at(x,y+1,z))&&!solid(at(x,y+2,z));
    }
    private static int cell(int x,int z){return (x+RADIUS)*512+z+RADIUS;}
    private static java.util.Set<Integer> reachable(int startX,int floor,int startZ,int minX,int maxX,int minZ,int maxZ){
        var reached=new java.util.HashSet<Integer>();
        var queue=new java.util.ArrayDeque<int[]>();
        require(walkable(startX,floor,startZ),"blocked room navigation start "+startX+","+floor+","+startZ);
        queue.add(new int[]{startX,startZ});reached.add(cell(startX,startZ));
        int[][] directions={{1,0},{-1,0},{0,1},{0,-1}};
        while(!queue.isEmpty()){
            int[] p=queue.remove();
            for(int[] d:directions){
                int x=p[0]+d[0],z=p[1]+d[1];
                if(x<minX||x>maxX||z<minZ||z>maxZ||reached.contains(cell(x,z))||!walkable(x,floor,z))continue;
                reached.add(cell(x,z));queue.add(new int[]{x,z});
            }
        }
        return reached;
    }
    public static void main(String[] args){
        for(int sx:new int[]{-1,1})for(int sz:new int[]{-1,1}){
            int x=sx*TOWER_CENTER,z=sz*TOWER_CENTER;
            for(int f=0;f<TOWER_FLOORS;f++)walk(x+4,f*10,z);
            internalFlight(x,z,0,10,-7,-3,7);
            for(int offset=13;offset<=17;offset++)walk(x,0,z+sz*offset);
            for(boolean upper:new boolean[]{false,true}){
                int previous=bridgeY(95,upper);
                for(int u=95;u>=35;u--){
                    int y=bridgeY(u,upper);
                    require(y>=previous&&y-previous<=1,"bad bridge slope");
                    walk(sx*u,y,sz*u);previous=y;
                }
                require(previous==(upper?UPPER_PALACE:LOWER_PALACE),"wrong arrival");
            }
        }
        for(int level:new int[]{LOWER_PALACE,UPPER_PALACE}){
            for(int z:new int[]{-44,44})for(int x=-35;x<=35;x++){
                if(column(x,z).gallery())walk(x,level,z);
            }
            for(int z:new int[]{-44,-43,-42,-41,-40,40,41,42,43,44})walk(0,level,z);
        }
        for(int x=-30;x<=30;x++)for(int z=-30;z<=30;z++)
            require(at(x,0,z)==null,"central ground support");
        walk(0,ARENA_Y,0);
        require(KoscheiFoundationPlan.distance(0,0)>KoscheiFoundationPlan.MARGIN,"foundation under center");
        for(int sx:new int[]{-1,1})for(int sz:new int[]{-1,1}){
            require(KoscheiFoundationPlan.distance(sx*TOWER_CENTER,sz*TOWER_CENTER)==0,"missing tower foundation");
            require(KoscheiFoundationPlan.distance(sx*TOWER_CENTER,sz*(TOWER_CENTER+17))==0,"missing entrance footing");
            walk(sx*TOWER_CENTER,0,sz*(TOWER_CENTER+17));
        }
        require(KoscheiFoundationPlan.target(60,68,0)==68,"fill target");
        require(KoscheiFoundationPlan.target(76,68,0)==68,"cut target");
        require(KoscheiFoundationPlan.target(60,68,4)==64,"fill transition");
        require(KoscheiFoundationPlan.target(76,68,4)==72,"cut transition");
        require(KoscheiFoundationPlan.target(60,68,8)==60,"outer terrain modified");
        try { KoscheiFoundationPlan.target(30,68,0);throw new AssertionError("excessive terrain accepted"); }
        catch(IllegalArgumentException expected) { }
        internalFlight(0,0,44,15,-11,19,6);
        require(at(116,0,100)!=null&&at(116,0,116)==null,"round tower base");
        require(at(115,15,100)!=null&&at(115,35,100)==null,"tower taper");
        require(at(116,20,100)!=null,"lower balcony");
        require(at(114,50,100)!=null,"upper balcony");
        walk(0,ARENA_Y,46);
        require(at(0,ARENA_Y+8,-26)==Material.RED,"throne back missing");
        require(at(13,60,15)==Material.BLACK,"room partitions missing");
        require(at(12,44,12)==Material.CRIMSON,"floor lighting missing");
        // Every wall at a narrowing/widening joint has a solid cap over it.
        for(int level:new int[]{59,74,89,104,119,134,145}){
            for(int x=-42;x<=42;x++)for(int z=-42;z<=42;z++){
                if(Math.abs(x)>17&&Math.abs(z)>17&&Math.abs(Math.abs(x)-Math.abs(z))<=4)continue; // explicit wing doors
                if(Math.abs(x)<=12&&Math.abs(z)>=37)continue; // royal balcony and portals
                Material below=at(x,level-1,z);
                if(below==Material.DARK||below==Material.BLACK||below==Material.BONE||below==Material.GLOW_GLASS)
                    require(solid(at(x,level,z)),"unsealed ceiling joint "+x+","+level+","+z);
            }
        }
        for(int sx:new int[]{-1,1})for(int sz:new int[]{-1,1}){
            for(int floor:new int[]{44,59,74,89,104,119,134}){
                for(int u=20;u<=32;u++)walk(sx*u,floor,sz*u);
                require(solid(at(sx*32,floor,sz*32)),"wing floor missing");
            }
            require(solid(at(sx*32,43,sz*32)),"wing unsupported at base");
        }
        // The partitions extend all the way to the ceiling, not just 11 of 15 blocks.
        for(int floor:new int[]{44,59,74,89,119,134}){
            int ceiling=floor==134?145:floor+15;
            for(int y=floor+1;y<ceiling;y++)require(solid(at(13,y,-16)),"open partition top "+y);
        }
        require(at(0,58,6)==Material.BONE,"missing hall rib");
        require(at(16,166,16)==Material.CRIMSON,"missing crown finial");
        require(solid(at(16,145,16)),"unsupported crown");
        int caches=0;
        var cacheKinds=java.util.EnumSet.noneOf(Material.class);
        var reachCache=new java.util.HashMap<String,java.util.Set<Integer>>();
        // Full placement plan: every loot chest has a floor, clear lid and accessible neighbor.
        for(int x=-RADIUS;x<=RADIUS;x++)for(int z=-RADIUS;z<=RADIUS;z++){
            Column c=column(x,z);
            if(!active(c))continue;
            for(int y=1;y<=144;y++){
                Material m=material(c,y);
                if(m==null||!m.name().startsWith("CHEST_"))continue;
                caches++;cacheKinds.add(m);
                require(solid(at(x,y-1,z)),"unsupported chest "+x+","+y+","+z);
                require(!solid(at(x,y+1,z)),"blocked chest lid "+x+","+y+","+z);
                boolean access=false,connected=false;
                int floor=y-1;
                int cx=c.tower()?(x<0?-TOWER_CENTER:TOWER_CENTER):0;
                int cz=c.tower()?(z<0?-TOWER_CENTER:TOWER_CENTER):0;
                int extent=c.tower()?18:49;
                String cacheKey=cx+":"+floor+":"+cz;
                var reached=reachCache.computeIfAbsent(cacheKey,k->reachable(cx+(c.tower()?4:0),floor,cz,cx-extent,cx+extent,cz-extent,cz+extent));
                for(int[] d:new int[][]{{1,0},{-1,0},{0,1},{0,-1}}){
                    int nx=x+d[0],nz=z+d[1];
                    if(walkable(nx,floor,nz))access=true;
                    if(reached.contains(cell(nx,nz)))connected=true;
                    Material neighbor=at(nx,y,nz);
                    require(neighbor==null||!neighbor.name().startsWith("CHEST_"),"adjacent chest");
                }
                require(access,"inaccessible chest "+x+","+y+","+z);
                require(connected,"isolated chest "+x+","+y+","+z);
            }
        }
        require(caches>=20&&cacheKinds.size()==4,"too few themed loot caches: "+caches+" "+cacheKinds);
        for(int floor:new int[]{44,59,74,89,119,134}){
            for(int x=-11;x<=11;x++)for(int z=-11;z<=11;z++)walk(x,floor,z);
            for(int sx:new int[]{-1,1})for(int sz:new int[]{-1,1})
                for(int u=20;u<=25;u++)for(int h=1;h<=8;h++)
                    require(!solid(at(sx*u,floor+h,sz*u)),"low tunnel in wing route");
        }
        System.out.println("Accessible loot caches: "+caches+"; types: "+cacheKinds);
        int bones=0,sockets=0;
        for(int x=-18;x<=18;x++)for(int y=90;y<=115;y++)for(int z=-46;z<=-43;z++){
            Material m=at(x,y,z);if(m==Material.BONE||m==Material.IVORY)bones++;if(m==Material.BLACK)sockets++;
        }
        require(bones>200&&sockets>10,"missing multiblock skull");
        for(int y=0;y<=TOP;y++)require(at(RADIUS+1,y,0)==null,"outside footprint");
        System.out.println("Koschei geometry: 4 towers x 8 floors, 8 independent routes, both gallery levels, suspended core and multiblock skull PASS");
    }
}
