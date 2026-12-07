package org.slavicmyths.entity.boss.serpent.poloz.network;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.serpent.poloz.PolozPart;

/** Existing synchronized track tag layout and interpolation initialization. */
public final class PolozTrackCodec {
 private PolozTrackCodec(){}
 public static CompoundTag encode(PolozPart[] parts){CompoundTag n=new CompoundTag();for(int i=0;i<parts.length;i++){var p=parts[i];n.putDouble("x"+i,p.getX());n.putDouble("y"+i,p.getY());n.putDouble("z"+i,p.getZ());}return n;}
 public static void apply(PolozPart[] parts, CompoundTag n){for(int i=0;i<parts.length;i++)if(n.contains("x"+i)){var p=parts[i];boolean first=p.position().equals(Vec3.ZERO);p.xo=p.getX();p.yo=p.getY();p.zo=p.getZ();p.setPos(n.getDouble("x"+i),n.getDouble("y"+i),n.getDouble("z"+i));if(first){p.xo=p.getX();p.yo=p.getY();p.zo=p.getZ();}}}
}
