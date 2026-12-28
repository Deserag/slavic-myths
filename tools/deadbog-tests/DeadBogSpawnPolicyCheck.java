import org.slavicmyths.entity.boss.deadbog.DeadBogSpawnPolicy;

public final class DeadBogSpawnPolicyCheck {
    private static final class Site implements DeadBogSpawnPolicy.Columns {
        final boolean[][] eligible = new boolean[9][9];
        final int[][] ground = new int[9][9];
        final boolean[][][] clear = new boolean[9][9][21];
        int terrainReads;
        Site() {
            for (int x=0;x<9;x++) for (int z=0;z<9;z++) {
                eligible[x][z]=true;
                ground[x][z]=1;
                java.util.Arrays.fill(clear[x][z],true);
            }
        }
        public boolean eligible(int x,int z){return eligible[x+4][z+4];}
        public int supportDepth(int x,int z){terrainReads++;return ground[x+4][z+4];}
        public boolean clear(int x,int z,int y){terrainReads++;return clear[x+4][z+4][y];}
    }
    private static void require(boolean value,String name){if(!value)throw new AssertionError(name);}
    public static void main(String[] args) {
        Site flat=new Site();
        require(DeadBogSpawnPolicy.validFootprint(flat),"flat clear site");
        Site edged=new Site();
        for(int x=0;x<9;x++)for(int z=0;z<9;z++)
            if(Math.abs(x-4)>2||Math.abs(z-4)>2)edged.ground[x][z]=2;
        require(DeadBogSpawnPolicy.validFootprint(edged),"dry one-block perimeter depressions");
        edged.ground[4][4]=2;
        require(!DeadBogSpawnPolicy.validFootprint(edged),"central depression");
        Site hole=new Site();hole.ground[0][0]=0;
        require(!DeadBogSpawnPolicy.validFootprint(hole),"dry unsupported edge or liquid");
        Site obstacle=new Site();obstacle.clear[0][8][19]=false;
        require(!DeadBogSpawnPolicy.validFootprint(obstacle),"collision at body edge");
        Site canopy=new Site();canopy.clear[4][4][20]=false;
        require(!DeadBogSpawnPolicy.validFootprint(canopy),"collision overhead");
        Site unloaded=new Site();unloaded.eligible[8][8]=false;
        require(!DeadBogSpawnPolicy.validFootprint(unloaded)&&unloaded.terrainReads==0,"unloaded / outside biome rejected before read");
        require(DeadBogSpawnPolicy.validHeight(54,320)&&DeadBogSpawnPolicy.validHeight(76,320),"height boundaries");
        require(!DeadBogSpawnPolicy.validHeight(53,320)&&!DeadBogSpawnPolicy.validHeight(77,320),"outside original height range");
        require(DeadBogSpawnPolicy.validHeight(76,97)&&!DeadBogSpawnPolicy.validHeight(76,96),"top-world clearance");
        System.out.println("PASS: 10 Dead Bog spawn footprint / height checks");
    }
}
