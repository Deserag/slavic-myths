package org.slavicmyths.entity.creatures.spirits;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.network.chat.Component;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.Level;
import org.slavicmyths.registry.ModSounds;

public final class DomovoyEntity extends PathfinderMob {
    private final DomovoyRelations relations=new DomovoyRelations(this);
    public int reputation(Player player){return relations.reputation(player);}
    public boolean canBind(Player player){return relations.canBind(player);}
    public void bind(Player player,net.minecraft.core.BlockPos pos){relations.bind(player,pos);}
    public DomovoyEntity(EntityType<? extends DomovoyEntity> type, Level world) { super(type, world); }
    public static AttributeSupplier.Builder attributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 12).add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.FOLLOW_RANGE, 12).add(Attributes.ATTACK_DAMAGE, 2);
    }
    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new PanicGoal(this, 1.4));
        goalSelector.addGoal(2, new AvoidEntityGoal<Player>(this, Player.class, 6, 1.0, 1.3,
                candidate -> candidate instanceof Player && reputation((Player) candidate) < 0));
        goalSelector.addGoal(3, new MoveTowardsRestrictionGoal(this, 1.0));
        goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.7));
        goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(5, new RandomLookAroundGoal(this));
    }
    @Override protected InteractionResult mobInteract(Player player, InteractionHand hand){return relations.interact(player,hand);}
    @Override public boolean hurt(DamageSource damage, float amount) {
        boolean hit = super.hurt(damage, amount);
        if(hit)relations.onHurt(damage);
        return hit;
    }
    @Override public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag){super.addAdditionalSaveData(tag);relations.write(tag);}
    @Override public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag){super.readAdditionalSaveData(tag);relations.read(tag);}
    @Override public boolean removeWhenFarAway(double distance) { return !relations.hasHome(); }
    @Override public int getMaxSpawnClusterSize() { return 1; }
    @Override public int getAmbientSoundInterval() { return 240; }
    @Override protected float getSoundVolume() { return 0.35F; }
    @Override protected SoundEvent getAmbientSound() { return ModSounds.DOMOVOY_AMBIENT.get(); }
    @Override protected SoundEvent getHurtSound(DamageSource damage) { return ModSounds.DOMOVOY_HURT.get(); }
    @Override protected SoundEvent getDeathSound() { return ModSounds.DOMOVOY_DEATH.get(); }
}
