package org.slavicmyths.entity.boss.end.whale;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class WhaleCollision {
    private record Carry(Entity player,GreatSkyWhale whale){}
    private static final ThreadLocal<Carry> CARRY=new ThreadLocal<>();
    public static boolean eligible(Player p){return p.isAlive()&&!p.isSpectator()&&!p.isPassenger()&&!p.getAbilities().flying&&!p.noPhysics;}
    public static void carry(Player p,GreatSkyWhale whale,Vec3 delta){
        CARRY.set(new Carry(p,whale));
        try{p.move(MoverType.SHULKER,delta);}finally{CARRY.remove();}
    }
    public static void collect(Entity e,Level level,AABB query,List<VoxelShape> output){
        if(!(e instanceof Player p)||!eligible(p))return;
        Carry carry=CARRY.get();
        for(var whale:level.getEntitiesOfClass(GreatSkyWhale.class,query.inflate(90,65,90),GreatSkyWhale::isAlive)){
            if(carry!=null&&carry.player==e&&carry.whale==whale)continue;
            var boxes=new ArrayList<AABB>();
            WhaleGeometry.collect(query,whale.bodyPose(),boxes);
            for(AABB box:boxes)output.add(Shapes.create(box));
        }
    }
    public static boolean supported(Entity e){
        if(!(e instanceof Player p)||!eligible(p))return false;
        for(var whale:p.level().getEntitiesOfClass(GreatSkyWhale.class,p.getBoundingBox().inflate(90,65,90),GreatSkyWhale::isAlive))
            if(WhaleGeometry.contact(p.position(),whale.bodyPose())!=null)return true;
        return false;
    }
    private WhaleCollision(){}
}
