package org.slavicmyths.ships;

import java.util.*;

/** Bounded cloth presentations inside the existing rig's sail envelope. */
public final class ShipSailPresentationGeometry {
    private static final Map<ShipSuperstructurePlan,List<ShipSailRigGeometry.Panel>> CACHE=Collections.synchronizedMap(new LinkedHashMap<ShipSuperstructurePlan,List<ShipSailRigGeometry.Panel>>(32,.75F,true){
        @Override protected boolean removeEldestEntry(Map.Entry<ShipSuperstructurePlan,List<ShipSailRigGeometry.Panel>> e){return size()>32;}
    });
    public static List<ShipSailRigGeometry.Panel> panels(ShipBuildConfiguration config){
        if(config==null||config.withdrawn())return List.of();
        var plan=config.structure();var cached=CACHE.get(plan);if(cached!=null)return cached;
        var rig=ShipSailRigGeometry.forPlan(plan);if(!rig.panels().isEmpty()){CACHE.put(plan,rig.panels());return rig.panels();}
        var result=new ArrayList<ShipSailRigGeometry.Panel>();var layout=ShipHullVoxelLayout.generate(plan);
        for(int mast=0;mast<plan.mastPositions().size();mast++){
            int z=plan.mastPositions().get(mast),bottom=Integer.MAX_VALUE,top=Integer.MIN_VALUE,width=0;
            for(var e:layout.entrySet())if(e.getValue()==ShipHullVoxelLayout.Part.SAIL&&e.getKey().z()==z+1){
                bottom=Math.min(bottom,e.getKey().y());top=Math.max(top,e.getKey().y()+1);width=Math.max(width,Math.abs(e.getKey().x()));
            }
            if(top>bottom)result.add(new ShipSailRigGeometry.Panel(mast,plan.sailTiers().get(mast),z+1,bottom,top,width+.5D));
        }
        var immutable=List.copyOf(result);CACHE.put(plan,immutable);return immutable;
    }
    public static ShipSailRigGeometry.Point point(ShipSailRigGeometry.Panel panel,int type,double u,double v,double phase,double pressure,boolean right){
        var p=ShipSailRigGeometry.clothSurface(panel,pressure,u,v,phase);double x=p.x();
        if(type==1)x=-panel.halfWidth()+(p.x()+panel.halfWidth())*v;
        if(type==2){double gap=panel.halfWidth()*.04D;x=right?gap+(u-.5D)*2D*(panel.halfWidth()-gap):-panel.halfWidth()+u*2D*(panel.halfWidth()-gap);}
        return new ShipSailRigGeometry.Point(x,p.y(),p.z());
    }
    private ShipSailPresentationGeometry(){}
}
