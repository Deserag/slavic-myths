package org.slavicmyths.entity.creatures.end.sirin;

import java.util.ArrayList;
import java.util.List;
import org.slavicmyths.world.dimensions.end.SirinPalacePlan;

/** Deterministic resident roster. Each ID is stable across saves. */
public final class SirinGuardPosts {
    public record Post(int id,int x,int y,int z,SirinGuardProfile profile){}
    public static final List<Post> POSTS=create();
    private static void add(List<Post> out,int x,int y,int z,SirinGuardProfile p){out.add(new Post(out.size(),x,y,z,p));}
    private static List<Post> create(){
        var out=new ArrayList<Post>();
        int[][] towers={{103,0},{73,73},{0,103},{-73,73},{-103,0},{-73,-73},{0,-103},{73,-73}};
        for(var t:towers){add(out,t[0],1,t[1],SirinGuardProfile.SPEAR);add(out,t[0],11,t[1],SirinGuardProfile.SWORDS);}
        for(int i=0;i<8;i++){
            double a=(i+.5)*Math.PI/4;
            int x=(int)Math.round(Math.cos(a)*98),z=(int)Math.round(Math.sin(a)*98);
            add(out,x,2,z,SirinGuardProfile.SPEAR);add(out,x,12,z,SirinGuardProfile.SWORDS);
        }
        for(int sx:new int[]{-1,1})for(int sz:new int[]{-1,1}){
            add(out,sx*32,19,sz*46,SirinGuardProfile.SWORDS);add(out,sx*58,19,sz*31,SirinGuardProfile.SWORDS);
        }
        for(int i=0;i<4;i++){
            int x=i==0?1:i==2?-1:0,z=i==1?1:i==3?-1:0;
            add(out,x*80,SirinPalacePlan.bridgeY(80)+2,z*80,SirinGuardProfile.SPEAR);
            add(out,x*51,SirinPalacePlan.bridgeY(51)+2,z*51,SirinGuardProfile.TRIDENT);
            add(out,x*18,SirinPalacePlan.ARENA_Y+1,z*18,SirinGuardProfile.SWORDS);
            add(out,(x-z)*13,SirinPalacePlan.ARENA_Y+1,(x+z)*13,SirinGuardProfile.TRIDENT);
        }
        return List.copyOf(out);
    }
    private SirinGuardPosts(){}
}
