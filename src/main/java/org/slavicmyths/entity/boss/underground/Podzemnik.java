package org.slavicmyths.entity.boss.underground;

import org.slavicmyths.underground.UndergroundMobs;
import org.slavicmyths.underground.UndergroundSounds;
import org.slavicmyths.entity.boss.underground.combat.PodzemnikCombat;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.effect.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.LootTable;
public final class Podzemnik extends EncounterMob {
 private static final EntityDataAccessor<Integer> VARIANT=SynchedEntityData.defineId(Podzemnik.class,EntityDataSerializers.INT);
 public Podzemnik(EntityType<? extends Monster> t,Level l){super(t,l);}
 protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(VARIANT,0);}
 public int variant(){return entityData.get(VARIANT);}
 public void onSyncedDataUpdated(EntityDataAccessor<?> key){super.onSyncedDataUpdated(key);if(key.equals(VARIANT))refreshDimensions();}
 public void variant(int v){entityData.set(VARIANT,v==1?1:0);getAttribute(Attributes.MAX_HEALTH).setBaseValue(org.slavicmyths.entity.boss.underground.rules.UndergroundAttributes.podzemnikHealth(v));getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(org.slavicmyths.entity.boss.underground.rules.UndergroundAttributes.podzemnikSpeed(v));getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(org.slavicmyths.entity.boss.underground.rules.UndergroundAttributes.podzemnikDamage(v));setHealth(getMaxHealth());setItemSlot(EquipmentSlot.MAINHAND,v==1?new ItemStack(Items.IRON_PICKAXE):ItemStack.EMPTY);setDropChance(EquipmentSlot.MAINHAND,0);refreshDimensions();}
 public EntityDimensions getDefaultDimensions(Pose pose){return variant()==1?EntityDimensions.scalable(.78F,1.82F):super.getDefaultDimensions(pose);}
 public SpawnGroupData finalizeSpawn(ServerLevelAccessor l,DifficultyInstance d,MobSpawnType type,SpawnGroupData group){var result=super.finalizeSpawn(l,d,type,group);variant(random.nextFloat()<.3?1:0);return result;}
 public Component getDisplayName(){return hasCustomName()?super.getDisplayName():Component.translatable(variant()==1?"entity.slavicmyths.podzemnik_miner":"entity.slavicmyths.podzemnik");}
 protected net.minecraft.sounds.SoundEvent getAmbientSound(){return UndergroundSounds.sound("podzemnik","idle");}protected net.minecraft.sounds.SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource d){return UndergroundSounds.sound("podzemnik","hurt");}protected net.minecraft.sounds.SoundEvent getDeathSound(){return UndergroundSounds.sound("podzemnik","death");}
 protected void choose(){double d=distanceTo(getTarget());org.slavicmyths.entity.boss.underground.ai.UndergroundAttackSelection.podzemnik(d,this::variant,this::ready,()->safe(blockPosition().relative(getDirection(),2)),this::begin);}
 protected void step(){PodzemnikCombat.execute(this,action(),()->elapsed,()->duration,this::validTarget,this::safe,this::melee,this::dust,this::finish);}
 public ResourceKey<LootTable> getDefaultLootTable(){return ResourceKey.create(Registries.LOOT_TABLE,UndergroundMobs.id("entities/"+(variant()==1?"podzemnik_miner":"podzemnik")));}
 public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);org.slavicmyths.entity.boss.underground.persistence.UndergroundPersistence.writeVariant(n,variant());}
 public void readAdditionalSaveData(CompoundTag n){float health=org.slavicmyths.entity.boss.underground.persistence.UndergroundPersistence.savedHealth(n);super.readAdditionalSaveData(n);variant(org.slavicmyths.entity.boss.underground.persistence.UndergroundPersistence.readVariant(n));if(!Float.isNaN(health))setHealth(Math.min(health,getMaxHealth()));}
}
