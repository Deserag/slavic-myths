package org.slavicmyths.entity.boss.serpent.gorynych.network;

import java.util.List;
import java.util.function.IntSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.serpent.gorynych.Gorynych;
import org.slavicmyths.entity.boss.serpent.gorynych.rules.GorynychRules;
import org.slavicmyths.entity.boss.serpent.gorynych.geometry.GorynychPose;

/** Existing compound tag and multipart head positions. No new sync allocation. */
public final class GorynychHeadTrackCodec {
 private GorynychHeadTrackCodec(){}
 public static CompoundTag encode(Gorynych boss,float[] yaw,float[] pitch,int[] headAction,int[] headAge,IntSupplier bodyAge,List<Vec3> marks){var n=new CompoundTag();for(int h=0;h<3;h++){n.putFloat("Yaw"+h,Mth.wrapDegrees(yaw[h]-boss.getYRot()));n.putFloat("Pitch"+h,pitch[h]);n.putInt("Action"+h,headAction[h]);n.putInt("Age"+h,headAge[h]);}n.putLong("At",boss.level().getGameTime());n.putInt("BodyAge",bodyAge.getAsInt());if(boss.bodyAction()==2)n.putLongArray("Spikes",marks.stream().mapToLong(p->BlockPos.containing(p).asLong()).toArray());return n;}
 public static void positionHeads(Gorynych boss,float[] yaw,float[] pitch,int[] headAction,int[] headAge){if(boss.parts==null)return;boolean folded=boss.state()>=GorynychRules.EXHAUSTED&&boss.state()<GorynychRules.PURIFIED;for(int h=0;h<3;h++){boolean client=boss.level().isClientSide;var n=boss.heads();float ry=client?boss.visualHeadYaw(h,0):Mth.wrapDegrees(yaw[h]-boss.getYRot()),p=client?boss.visualHeadPitch(h,0):pitch[h];int action=client?n.getInt("Action"+h):headAction[h];float age=client?boss.visualHeadAge(h,0):headAge[h];boss.parts[h].setPos(boss.position().add(GorynychPose.offset(h,boss.getYRot(),ry,p,boss.tickCount,folded,boss.ducking(),boss.flying(),action,age)));}}
}
