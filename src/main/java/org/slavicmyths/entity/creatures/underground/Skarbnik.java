package org.slavicmyths.entity.creatures.underground;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import org.slavicmyths.entity.boss.underground.rules.UndergroundAttributes;
import org.slavicmyths.underground.CaveFolkloreHabitat;

/** An ore-vein guardian. Warns before mining provokes it; a heavy strike opens its stone shell. */
public final class Skarbnik extends CaveFolkloreMob {
    private static final EntityDataAccessor<Boolean> EXPOSED=SynchedEntityData.defineId(Skarbnik.class,EntityDataSerializers.BOOLEAN);
    private final Map<UUID,Long> warnings=new LinkedHashMap<>();
    private BlockPos vein;
    private int exposedTicks;
    public Skarbnik(EntityType<? extends Monster> type,Level level){super(type,level);xpReward=10;}
    public static AttributeSupplier.Builder attributes(){return UndergroundAttributes.create(48,.20,5,20,.5).add(Attributes.ARMOR,4);}
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder){super.defineSynchedData(builder);builder.define(EXPOSED,false);}
    @Override protected boolean neutral(){return true;}
    public boolean exposed(){return entityData.get(EXPOSED);}
    @Override public void bind(BlockPos at,String key){super.bind(at,key);if(vein==null&&level() instanceof ServerLevel world)vein=CaveFolkloreHabitat.ore(world,at).orElse(at).immutable();}
    public void mined(ServerPlayer player,BlockPos block){
        if(vein==null||block.distSqr(vein)>36||distanceToSqr(player)>16*16||player.isCreative()||player.isSpectator()||!player.isAlive())return;
        Long ready=warnings.get(player.getUUID());long now=level().getGameTime();
        if(ready!=null&&now>=ready&&now-ready<6000){if(getTarget()==null||!getTarget().isAlive())setTarget(player);playSound(SoundEvents.IRON_GOLEM_HURT,1,.6F);}
        else warn(player);
    }
    private void warn(ServerPlayer player){
        Long ready=warnings.get(player.getUUID());long now=level().getGameTime();
        if(ready!=null&&now-ready<6000&&ready-now<=6000)return;
        warnings.remove(player.getUUID());
        if(warnings.size()>=16)warnings.remove(warnings.keySet().iterator().next());
        warnings.put(player.getUUID(),level().getGameTime()+60);
        player.sendSystemMessage(Component.translatable("message.slavicmyths.skarbnik.warning"));
        playSound(SoundEvents.AMETHYST_BLOCK_CHIME,1,.65F);
    }
    @Override public void aiStep(){
        if(!level().isClientSide){
            if(exposedTicks>0)exposedTicks--;entityData.set(EXPOSED,exposedTicks>0);
            if(tickCount%20==0&&getTarget()==null&&level() instanceof ServerLevel world){
                long now=world.getGameTime();warnings.entrySet().removeIf(e->now-e.getValue()>6000||e.getValue()-now>6000);
                for(var player:world.getEntitiesOfClass(ServerPlayer.class,getBoundingBox().inflate(7),p->p.isAlive()&&!p.isCreative()&&!p.isSpectator()))if(hasLineOfSight(player))warn(player);
            }
        }
        super.aiStep();
    }
    @Override public boolean hurt(DamageSource source,float damage){
        if(!exposed()&&!source.is(DamageTypeTags.BYPASSES_ARMOR)&&!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY))damage*=.6F;
        return super.hurt(source,damage);
    }
    @Override protected void choose(){
        if(distanceToSqr(getTarget())<=3.2*3.2&&ready(Action.HEAVY)){begin(Action.HEAVY,38);playSound(SoundEvents.ANVIL_HIT,.65F,.65F);}
        else if(distanceToSqr(getTarget())<=2.6*2.6&&ready(Action.MELEE))begin(Action.MELEE,28);
    }
    @Override protected void step(){
        if(action()==Action.HEAVY){
            if(elapsed<18&&elapsed%5==0)stoneDust(aim.x,aim.y+.1,aim.z,4);
            if(elapsed==18){strike(getTarget(),7,3.2);exposedTicks=80;entityData.set(EXPOSED,true);playSound(SoundEvents.STONE_BREAK,1,.6F);}
            if(elapsed>=38)finish(Action.HEAVY,160,20);
        }else if(action()==Action.MELEE){if(elapsed==13)strike(getTarget(),5,2.6);if(elapsed>=28)finish(Action.MELEE,50,16);}
    }
    @Override public void addAdditionalSaveData(CompoundTag tag){
        super.addAdditionalSaveData(tag);if(vein!=null)tag.putLong("SkarbnikVein",vein.asLong());tag.putInt("SkarbnikExposed",exposedTicks);
        var rows=new ListTag();warnings.forEach((id,at)->{var row=new CompoundTag();row.putUUID("Player",id);row.putLong("Ready",at);rows.add(row);});tag.put("SkarbnikWarnings",rows);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag){
        super.readAdditionalSaveData(tag);if(tag.contains("SkarbnikVein"))vein=BlockPos.of(tag.getLong("SkarbnikVein"));exposedTicks=Math.clamp(tag.getInt("SkarbnikExposed"),0,80);entityData.set(EXPOSED,exposedTicks>0);
        warnings.clear();for(var item:tag.getList("SkarbnikWarnings",10)){var row=(CompoundTag)item;if(row.hasUUID("Player")&&warnings.size()<16)warnings.put(row.getUUID("Player"),row.getLong("Ready"));}
    }
    @Override protected net.minecraft.sounds.SoundEvent getAmbientSound(){return SoundEvents.AMETHYST_BLOCK_CHIME;}
    @Override protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source){return SoundEvents.STONE_HIT;}
    @Override protected net.minecraft.sounds.SoundEvent getDeathSound(){return SoundEvents.STONE_BREAK;}
    @Override public int getAmbientSoundInterval(){return 180;}
}
