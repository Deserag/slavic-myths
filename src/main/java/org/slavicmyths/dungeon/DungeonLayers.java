package org.slavicmyths.dungeon;

import java.util.ArrayList;
import java.util.List;

/** Shared deterministic pass order for native pieces and manual build jobs. */
final class DungeonLayers {
    record Layer(DungeonPlan.Box box,int pass,boolean legacy){Layer(DungeonPlan.Box box,int pass){this(box,pass,false);}}
    private static boolean roomShell(DungeonPlan.Box box){return box.kind()!=DungeonPlan.Kind.SHAFT&&box.kind()!=DungeonPlan.Kind.STAIR_DESCENT&&box.kind()!=DungeonPlan.Kind.POOL;}
    static List<Layer> layers(DungeonPlan plan,int wellY){
        List<Layer> layers=new ArrayList<>();
        for(var box:plan.boxes)if(roomShell(box))layers.add(new Layer(box,0));
        for(var box:plan.boxes)if(roomShell(box))layers.add(new Layer(box,1));
        for(var box:plan.boxes)if(roomShell(box)&&box.kind()!=DungeonPlan.Kind.CORRIDOR)layers.add(new Layer(box,2,plan.version==1));
        for(var box:plan.boxes)if(box.kind()==DungeonPlan.Kind.SHAFT)layers.add(new Layer(box,3));
        // Finish every basin liner before placing any water, including in superflat air.
        for(var box:plan.boxes)if(box.kind()==DungeonPlan.Kind.POOL)layers.add(new Layer(box,5));
        for(var box:plan.boxes)if(box.kind()==DungeonPlan.Kind.POOL)layers.add(new Layer(box,7));
        for(var box:plan.boxes)if(box.kind()==DungeonPlan.Kind.STAIR_DESCENT)layers.add(new Layer(box,6));
        var entry=plan.entrance();
        layers.add(new Layer(new DungeonPlan.Box(entry.x()-2,1,entry.z()-2,entry.x()+2,wellY-2,entry.z()+2,DungeonPlan.Kind.SHAFT,0),3));
        layers.add(new Layer(new DungeonPlan.Box(entry.x()-2,wellY-1,entry.z()-2,entry.x()+2,wellY+4,entry.z()+2,DungeonPlan.Kind.WELL,0),4));
        return layers;
    }

    private DungeonLayers() {}
}
