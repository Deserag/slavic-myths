package org.slavicmyths.refactoring;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.mor.morovoy.persistence.ZmeySaveData;
import org.slavicmyths.entity.boss.mor.morovoy.persistence.RavenSaveData;
import org.slavicmyths.entity.boss.mor.morovoy.persistence.MorovoyHazardSaveData;

public final class MorovoyPersistenceOffline {
 private static int checks;
 private static void check(boolean ok){checks++;if(!ok)throw new AssertionError("Morovoy NBT check "+checks);}
 public static void main(String[] args){
  UUID owner=new UUID(5,6),parent=new UUID(7,8),target=new UUID(9,10);
  Vec3 anchor=new Vec3(1,2,3);
  check(ZmeySaveData.read(new CompoundTag(),anchor).anchor().equals(anchor));
  check(ZmeySaveData.read(new CompoundTag(),null).anchor()==null);
  check(RavenSaveData.read(new CompoundTag()).home()==null);
  for(int n:new int[]{Integer.MIN_VALUE,-1,0,1,4,5,11,12,13,19,20,119,120,121,199,200,201,299,300,301,799,800,801,Integer.MAX_VALUE}){
   var z=new ZmeySaveData(n,n,n,n,n,n,n,anchor);
   var tag=new CompoundTag();tag.putString("ExternalData","keep");z.write(tag);
   var back=ZmeySaveData.read(tag,null);
   check(back.state()==Math.clamp(n,0,4));check(back.action()==Math.clamp(n,0,12));
   check(back.stateAge()==Math.max(0,n)&&back.actionAge()==Math.max(0,n));check(back.turn()==Math.max(0,n)&&back.orbit()==Math.max(0,n));check(back.rest()==Math.max(10,n));
   check(back.anchor().equals(anchor)&&tag.contains("AnchorX",6)&&tag.contains("BossState",3));check(tag.getString("ExternalData").equals("keep"));
   var r=new RavenSaveData(new BlockPos(2,70,-3),parent,owner,target,n,n,n,n,n,n);
   tag=new CompoundTag();r.write(tag);var rb=RavenSaveData.read(tag);
   check(rb.home().equals(r.home())&&rb.parent().equals(parent)&&rb.staffOwner().equals(owner)&&rb.staffTarget().equals(target));
   check(rb.pose()==Math.clamp(n,0,12)&&rb.phaseTicks()==Math.clamp(n,0,800));
   check(rb.attackIndex()==n&&rb.minionLife()==n&&rb.nextAttack()==n);
   check(rb.orbitAngle()==n%(Math.PI*2));check(tag.contains("NextAttack",4)&&tag.contains("OrbitAngle",6));
   var field=new CompoundTag();MorovoyHazardSaveData.writeField(field,n,n,owner);
   check(MorovoyHazardSaveData.element(field)==(n==0?0:1));check(MorovoyHazardSaveData.fieldRemaining(field)==Math.clamp(n,0,120));
   check(MorovoyHazardSaveData.owner(field).equals(owner));
   var mist=new CompoundTag();MorovoyHazardSaveData.writeMiasma(mist,n,n,n,owner);
   check(MorovoyHazardSaveData.miasmaAge(mist)==Math.clamp(n,0,200));
   check(MorovoyHazardSaveData.miasmaLife(mist)==Math.clamp(n,1,300));
   check(MorovoyHazardSaveData.miasmaRadius(mist)==Math.clamp((float)n,1F,6F));
   check(MorovoyHazardSaveData.owner(mist).equals(owner));
  }
  var empty=new CompoundTag();check(MorovoyHazardSaveData.owner(empty)==null);check(MorovoyHazardSaveData.fieldRemaining(empty)==0);
  check(MorovoyHazardSaveData.miasmaLife(empty)==1);check(MorovoyHazardSaveData.miasmaRadius(empty)==1F);
  var stale=new CompoundTag();stale.putUUID("Owner",owner);MorovoyHazardSaveData.writeField(stale,0,1,null);check(MorovoyHazardSaveData.owner(stale).equals(owner));
  stale=new CompoundTag();stale.putDouble("OrbitAngle",Double.NaN);check(Double.isNaN(RavenSaveData.read(stale).orbitAngle()));
  System.out.println("PASS "+checks+" Morovoy native NBT and hazard owner/legacy assertions");
 }
}
