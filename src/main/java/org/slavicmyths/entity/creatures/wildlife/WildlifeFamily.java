package org.slavicmyths.entity.creatures.wildlife;

import java.util.ArrayList;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.slavicmyths.entity.spawn.WildlifeFamilyPlan;
import org.slavicmyths.entity.creatures.wildlife.WildlifeEntity.Kind;

/** Authoritative family identity, natural group plan and atomic child placement. */
final class WildlifeFamily {
 private final WildlifeEntity animal;
 private static final class HerdGroup implements SpawnGroupData {
  final UUID id;UUID babyParent;int babies;
  HerdGroup(UUID id){this.id=id;}
 }
 private UUID herdId,parentId;
 private boolean familyCreated;
 private int pendingFamily=-1;
 WildlifeFamily(WildlifeEntity animal){this.animal=animal;}
 UUID parentId(){return parentId;}
 UUID herdId(){return herdId;}
 void setParent(UUID parent){parentId=parent;}
 SpawnGroupData finalizeSpawn(MobSpawnType reason,SpawnGroupData data,SpawnGroupData result){
  animal.setTerritory(animal.blockPosition());
  if(animal.kind()==Kind.BEAR&&(reason==MobSpawnType.NATURAL||reason==MobSpawnType.CHUNK_GENERATION)){
   var plan=WildlifeFamilyPlan.bear(animal.getRandom(),true);if(plan.babies()>0)pendingFamily=plan.babies();
  }
  if(animal.kind()==Kind.STAG||animal.kind()==Kind.DOE){
   HerdGroup group=data instanceof HerdGroup existing?existing:new HerdGroup(animal.getUUID());herdId=group.id;
   if(animal.kind()==Kind.DOE&&(reason==MobSpawnType.NATURAL||reason==MobSpawnType.CHUNK_GENERATION)){
    if(data==null&&animal.getRandom().nextInt(10)==0){group.babyParent=animal.getUUID();group.babies=animal.getRandom().nextInt(100)<35?2:1;familyCreated=true;}
    else if(group.babyParent!=null&&group.babies>0){animal.fawn(group.babyParent);group.babies--;}
   }
   return group;
  }
  return result;
 }
 void spawnPending(){if(pendingFamily>0){int count=pendingFamily;pendingFamily=-1;animal.family(count);}}
 void writeIdentity(CompoundTag tag){tag.putBoolean("WildlifeFamilyCreated",familyCreated);if(herdId!=null)tag.putUUID("WildlifeHerd",herdId);}
 void writeParent(CompoundTag tag){if(parentId!=null)tag.putUUID("WildlifeParent",parentId);}
 void writePending(CompoundTag tag){tag.putInt("PendingWildlifeFamily",pendingFamily);}
 void readIdentity(CompoundTag tag){familyCreated=tag.getBoolean("WildlifeFamilyCreated")||tag.getBoolean("MotherBear");herdId=tag.hasUUID("WildlifeHerd")?tag.getUUID("WildlifeHerd"):null;}
 void readParent(CompoundTag tag){parentId=tag.hasUUID("WildlifeParent")?tag.getUUID("WildlifeParent"):null;}
 void readPending(CompoundTag tag){pendingFamily=tag.contains("PendingWildlifeFamily")?tag.getInt("PendingWildlifeFamily"):-1;}
 /** Prepare every child before adding any. Failed insertion rolls back every child. */
 boolean spawnFamily(int count){
  if(familyCreated||animal.isFawn()||!(animal.level() instanceof ServerLevel world)||count<1||count>2||animal.kind()!=Kind.BEAR&&animal.kind()!=Kind.DOE)return false;
  var children=new ArrayList<WildlifeEntity>();
  for(int i=0;i<count;i++){
   var child=(animal.kind()==Kind.BEAR?org.slavicmyths.registry.ModEntities.BEAR_CUB:org.slavicmyths.registry.ModEntities.DOE).get().create(world);if(child==null)return false;
   boolean found=false;
   for(int attempt=0;attempt<16;attempt++){
    double angle=attempt*Math.PI/8;double radius=2.2+i*.8;child.moveTo(animal.getX()+Math.cos(angle)*radius,animal.getY(),animal.getZ()+Math.sin(angle)*radius,animal.getYRot(),0);
    var feet=child.blockPosition();
    if(!world.hasChunkAt(feet)||!world.getBlockState(feet.below()).isSolid()||!world.getFluidState(feet).isEmpty()||!world.noCollision(child)||children.stream().anyMatch(c->c.getBoundingBox().intersects(child.getBoundingBox())))continue;
    found=true;break;
   }
   if(!found)return false;
   child.familyState().parentId=animal.getUUID();child.setTerritory(animal.blockPosition());if(animal.kind()==Kind.DOE){if(herdId==null)herdId=animal.getUUID();child.familyState().herdId=herdId;}if(animal.kind()==Kind.DOE)child.fawn(animal.getUUID());children.add(child);
  }
  for(var child:children)if(!world.addFreshEntity(child)){children.forEach(Entity::discard);return false;}
  familyCreated=true;
  if(animal.kind()==Kind.BEAR){animal.markMother();animal.getAttribute(Attributes.MAX_HEALTH).setBaseValue(120);animal.getAttribute(Attributes.ARMOR).setBaseValue(6);animal.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(8);animal.setHealth(120);}
  return true;
 }
}
