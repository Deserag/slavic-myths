package org.slavicmyths.entity.creatures.water;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.world.biomes.OverworldBiomeCatalog;
import org.slavicmyths.world.regions.deadbog.DeadBogContent;

/** A visible lure, never forcibly controls the player or spawns additional mobs. */
public final class DeadBogWispEntity extends PathfinderMob {
    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(DeadBogWispEntity.class,EntityDataSerializers.INT);
    private BlockPos destination;
    public DeadBogWispEntity(EntityType<? extends DeadBogWispEntity> type, Level level) {
        super(type,level);setNoGravity(true);
    }
    public static AttributeSupplier.Builder attributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH,8).add(Attributes.MOVEMENT_SPEED,.24)
            .add(Attributes.FOLLOW_RANGE,20);
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);builder.define(COLOR,0);
    }
    public int color(){return entityData.get(COLOR);}
    @Override public SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor level,
            net.minecraft.world.DifficultyInstance difficulty,MobSpawnType reason,SpawnGroupData data){
        entityData.set(COLOR,random.nextInt(3));return super.finalizeSpawn(level,difficulty,reason,data);
    }
    @Override public void addAdditionalSaveData(CompoundTag tag){super.addAdditionalSaveData(tag);tag.putInt("WispColor",color());}
    @Override public void readAdditionalSaveData(CompoundTag tag){super.readAdditionalSaveData(tag);entityData.set(COLOR,Math.clamp(tag.getInt("WispColor"),0,2));setNoGravity(true);}
    @Override protected net.minecraft.sounds.SoundEvent getAmbientSound(){return org.slavicmyths.world.regions.deadbog.DeadBogSounds.sound(org.slavicmyths.world.regions.deadbog.DeadBogSounds.Voice.WISP,org.slavicmyths.world.regions.deadbog.DeadBogSounds.Cue.AMBIENT);}
    @Override protected net.minecraft.sounds.SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source){return org.slavicmyths.world.regions.deadbog.DeadBogSounds.sound(org.slavicmyths.world.regions.deadbog.DeadBogSounds.Voice.WISP,org.slavicmyths.world.regions.deadbog.DeadBogSounds.Cue.HURT);}
    @Override protected net.minecraft.sounds.SoundEvent getDeathSound(){return org.slavicmyths.world.regions.deadbog.DeadBogSounds.sound(org.slavicmyths.world.regions.deadbog.DeadBogSounds.Voice.WISP,org.slavicmyths.world.regions.deadbog.DeadBogSounds.Cue.DEATH);}
    @Override public int getAmbientSoundInterval(){return 200;}
    @Override protected boolean shouldDespawnInPeaceful(){return true;}
    @Override public int getMaxSpawnClusterSize(){return 2;}
    @Override public boolean isPushable(){return false;}
    @Override protected net.minecraft.world.InteractionResult mobInteract(Player player,net.minecraft.world.InteractionHand hand){
        var held=player.getItemInHand(hand);
        if(!isAlive()||player.isSpectator()||!held.is(net.minecraft.world.item.Items.GLASS_BOTTLE))
            return super.mobInteract(player,hand);
        if(level().isClientSide)return net.minecraft.world.InteractionResult.SUCCESS;
        var captured=new net.minecraft.world.item.ItemStack(org.slavicmyths.registry.ModItems.DEADBOG_CAPTURED_WISP.get());
        player.setItemInHand(hand,net.minecraft.world.item.ItemUtils.createFilledResult(held,player,captured));
        playSound(net.minecraft.sounds.SoundEvents.BOTTLE_FILL,0.8F,1.1F);
        discard(); // capture is not death; no death loot or duplicate reward
        return net.minecraft.world.InteractionResult.CONSUME;
    }
    @Override public void aiStep(){
        super.aiStep();
        if(level().isClientSide){
            if(tickCount%5==0&&!isInvisible()) {
                int rgb=switch(color()){case 1->0xffe69b;case 2->0x85c9ff;default->0x77efbf;};
                var tint=new org.joml.Vector3f(((rgb>>16)&255)/255F,((rgb>>8)&255)/255F,(rgb&255)/255F);
                level().addParticle(new net.minecraft.core.particles.DustParticleOptions(tint,.55F),
                    getX()-getDeltaMovement().x*1.5,getY()+.25,getZ()-getDeltaMovement().z*1.5,0,0,0);
            }
            return;
        }
        if(!(level() instanceof ServerLevel world))return;
        if(world.getDifficulty()==Difficulty.PEACEFUL){discard();return;}
        if(tickCount%20==0){
            if(!world.getBiome(blockPosition()).is(OverworldBiomeCatalog.DEAD_BOG)){discard();return;}
            if(world.isDay()&&world.canSeeSky(blockPosition())&&tickCount%100==0){discard();return;}
            chooseDestination(world);
        }
        if(destination==null){setDeltaMovement(getDeltaMovement().scale(.8));return;}
        Vec3 aim=Vec3.atBottomCenterOf(destination).add(0,.35+Math.sin(tickCount*.10)*.17,0);
        Vec3 delta=aim.subtract(position());
        if(delta.lengthSqr()<.35){destination=null;setDeltaMovement(getDeltaMovement().scale(.65));return;}
        Vec3 step=delta.normalize().scale(.13);
        Vec3 next=getDeltaMovement().scale(.7).add(step.scale(.3));
        if(world.noCollision(this,getBoundingBox().move(next)))setDeltaMovement(next);
        else{destination=null;setDeltaMovement(Vec3.ZERO);}
    }
    private void chooseDestination(ServerLevel world){
        Player player=world.getNearestPlayer(this,18);
        if(player!=null&&(player.isCreative()||player.isSpectator()||!player.isAlive()))player=null;
        if(player!=null&&distanceToSqr(player)>100&&destination!=null)return;
        BlockPos best=null;double score=-Double.MAX_VALUE;
        for(int i=0;i<12;i++){
            int x=blockPosition().getX()+random.nextInt(17)-8,z=blockPosition().getZ()+random.nextInt(17)-8;
            BlockPos column=new BlockPos(x,blockPosition().getY(),z);
            if(!world.hasChunkAt(column))continue;
            int y=world.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x,z);
            BlockPos p=new BlockPos(x,y,z);
            var mire=DeadBogContent.get("deadbog_mire");
            // MOTION_BLOCKING_NO_LEAVES can stop below non-colliding mire.
            // Move the flight target above up to two natural mire layers.
            for(int layer=0;layer<2&&world.getBlockState(p).is(mire);layer++)p=p.above();
            if(Math.abs(p.getY()-getY())>4||!world.getBiome(p).is(OverworldBiomeCatalog.DEAD_BOG)
                    ||!world.getBlockState(p).isAir()||!world.getBlockState(p.above()).isAir())continue;
            boolean hazard=world.getBlockState(p.below()).is(mire)
                    ||world.getFluidState(p.below()).is(FluidTags.WATER);
            double value=(hazard?8:0)+random.nextDouble()*2;
            if(player!=null)value+=Math.min(14,Math.sqrt(player.distanceToSqr(Vec3.atCenterOf(p))))*.35;
            if(value>score){score=value;best=p;}
        }
        destination=best;
    }
}
