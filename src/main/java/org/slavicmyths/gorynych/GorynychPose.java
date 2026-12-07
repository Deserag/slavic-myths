package org.slavicmyths.gorynych;
import net.minecraft.world.phys.Vec3;
/** Compatibility entry point; all production formulas live in org.slavicmyths.entity.boss.serpent.gorynych.geometry.GorynychPose. */
public final class GorynychPose {
 public static float lane(int head,float yaw){return org.slavicmyths.entity.boss.serpent.gorynych.geometry.GorynychPose.lane(head,yaw);}
 public static float bend(int head,float time,boolean folded,boolean duck){return org.slavicmyths.entity.boss.serpent.gorynych.geometry.GorynychPose.bend(head,time,folded,duck);}
 public static float rootPitch(int head,float pitch,float time,boolean folded,boolean duck){return org.slavicmyths.entity.boss.serpent.gorynych.geometry.GorynychPose.rootPitch(head,pitch,time,folded,duck);}
 public static float extension(int action,float age){return org.slavicmyths.entity.boss.serpent.gorynych.geometry.GorynychPose.extension(action,age);}
 public static boolean contact(int action,int age){return org.slavicmyths.entity.boss.serpent.gorynych.geometry.GorynychPose.contact(action,age);}
 public static Vec3 offset(int head,float bodyYaw,float relativeYaw,float pitch,float time,boolean folded,boolean duck,boolean flying,int action,float age){return org.slavicmyths.entity.boss.serpent.gorynych.geometry.GorynychPose.offset(head,bodyYaw,relativeYaw,pitch,time,folded,duck,flying,action,age);}
 private GorynychPose(){}
}
