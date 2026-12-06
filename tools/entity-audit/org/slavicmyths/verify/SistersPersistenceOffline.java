package org.slavicmyths.verify;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.sisters.persistence.SistersPersistence;

public final class SistersPersistenceOffline {
 private static int checks;
 private static void need(boolean ok,String label){checks++;if(!ok)throw new AssertionError(label);}
 public static void main(String[] args){
  UUID id=new UUID(1,2),partner=new UUID(3,4);CompoundTag n=new CompoundTag();
  SistersPersistence.writePair(n,id,partner,true,7,23,42,18,9,true,false,new Vec3(1,2,3));var p=new SistersPersistence.PairTag(n);
  need(id.equals(p.encounter())&&partner.equals(p.partner())&&p.rage()&&p.action()==7&&p.frame()==23&&p.length()==42&&p.cooldown()==18&&p.counter()==9&&p.hit()&&!p.death()&&p.target().equals(new Vec3(1,2,3)),"pair roundtrip");
  n.putInt("SistersAction",99);n.putInt("SistersFrame",-4);n.putInt("SistersLength",99);n.putInt("SistersCooldown",999);n.putInt("SistersCounter",-2);need(p.action()==10&&p.frame()==0&&p.length()==54&&p.cooldown()==200&&p.counter()==0,"pair bounds");var empty=new SistersPersistence.PairTag(new CompoundTag());need(empty.encounter()==null&&empty.partner()==null&&!empty.rage()&&empty.target().equals(Vec3.ZERO),"missing pair");
  n=new CompoundTag();SistersPersistence.writeSpirit(n,800,id);need(SistersPersistence.spiritLife(n)==600&&id.equals(SistersPersistence.owner(n)),"spirit");
  n=new CompoundTag();SistersPersistence.writeBarrier(n,999,90,true,id);need(SistersPersistence.barrierLife(n)==200&&SistersPersistence.barrierWarning(n)==40&&SistersPersistence.barrierPlaced(n)&&id.equals(SistersPersistence.owner(n)),"barrier");
  n=new CompoundTag();SistersPersistence.writeZone(n,-10,0,id);need(SistersPersistence.zoneAge(n)==0&&SistersPersistence.zoneLife(n)==1&&id.equals(SistersPersistence.owner(n)),"zone");
  n=new CompoundTag();need(id.equals(SistersPersistence.servantOwner(n,id))&&SistersPersistence.servantLife(n,2400)==2400,"servant missing fields retain state");SistersPersistence.writeServant(n,partner,-4);need(partner.equals(SistersPersistence.servantOwner(n,id))&&SistersPersistence.servantLife(n,2400)==-4,"servant unbounded legacy lifetime");
  n=new CompoundTag();SistersPersistence.writeGluheya(n,true,-1);need(SistersPersistence.gluheyaSecond(n)&&SistersPersistence.gluheyaHuntCooldown(n)==0,"gluheya");SistersPersistence.writeNeveyaBolt(n,20.8f);SistersPersistence.writeSisterBolt(n,7.5f);need(SistersPersistence.neveyaBoltDamage(n)==20.8f&&SistersPersistence.sisterBoltDamage(n)==7.5f,"distinct projectile keys");
  System.out.println("PASS sisters and Viy native NBT schemas "+checks+" assertions");
 }
}
