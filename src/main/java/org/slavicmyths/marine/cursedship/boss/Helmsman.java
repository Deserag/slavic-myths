package org.slavicmyths.marine.cursedship.boss;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import org.slavicmyths.entity.boss.shared.CreatureBossBar;
import org.slavicmyths.combat.CreatureHealthBalance;
import org.slavicmyths.ships.FirstShipEntity;

public final class Helmsman extends PathfinderMob {
    private static final EntityDataAccessor<Integer> SKILL=SynchedEntityData.defineId(Helmsman.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CLOCK=SynchedEntityData.defineId(Helmsman.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> RAGE=SynchedEntityData.defineId(Helmsman.class,EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<CompoundTag> HARPOON=SynchedEntityData.defineId(Helmsman.class,EntityDataSerializers.COMPOUND_TAG);
    private final boolean navigator;
    private final CreatureBossBar bar=new CreatureBossBar(this,getDisplayName(),BossEvent.BossBarColor.GREEN,BossEvent.BossBarOverlay.PROGRESS);
    final HelmsmanCombat combat=new HelmsmanCombat(this);
    final HelmsmanDeck deck=new HelmsmanDeck(this);
    private UUID shipId,partnerId;
    private boolean partnerDead;
    public Helmsman(EntityType<? extends Helmsman> type,Level world,boolean navigator){
        super(type,world);this.navigator=navigator;setPersistenceRequired();xpReward=150;setHealth(getMaxHealth());
    }
    public static AttributeSupplier.Builder attributes(boolean female){
        return createMobAttributes().add(Attributes.MAX_HEALTH,female?1400:1800).add(Attributes.ARMOR,female?16:22)
            .add(Attributes.ARMOR_TOUGHNESS,4).add(Attributes.MOVEMENT_SPEED,female?.29:.32)
            .add(Attributes.ATTACK_DAMAGE,female?16:12).add(Attributes.FOLLOW_RANGE,64).add(Attributes.KNOCKBACK_RESISTANCE,.9);
    }
    @Override public float getMaxHealth(){var a=getAttribute(Attributes.MAX_HEALTH);return a==null?(navigator?1400:1800):(float)CreatureHealthBalance.uncappedMaximum(a);}
    @Override protected void registerGoals(){goalSelector.addGoal(3,new LookAtPlayerGoal(this,Player.class,16));}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){
        super.defineSynchedData(b);b.define(SKILL,0);b.define(CLOCK,0);b.define(RAGE,false);b.define(HARPOON,new CompoundTag());
    }
    public boolean navigator(){return navigator;}
    public boolean enraged(){return entityData.get(RAGE);}
    public HelmsmanSkill skill(){return HelmsmanSkill.byId(entityData.get(SKILL));}
    public int skillTick(){return entityData.get(CLOCK);}
    public int[] harpoon(){return entityData.get(HARPOON).getIntArray("pose");}
    void publishHarpoon(int[] pose){var t=new CompoundTag();t.putIntArray("pose",pose);entityData.set(HARPOON,t);}
    void publish(HelmsmanSkill skill,int tick){entityData.set(SKILL,skill.ordinal());entityData.set(CLOCK,tick);}
    public void bind(FirstShipEntity ship,Helmsman partner,int floor,int x,int z){
        shipId=ship.getUUID();partnerId=partner.getUUID();setNoGravity(true);deck.bind(ship,floor,x,z);
    }
    public boolean belongs(FirstShipEntity ship){return shipId!=null&&shipId.equals(ship.getUUID());}
    public FirstShipEntity ship(){
        return shipId!=null&&level() instanceof ServerLevel w&&w.getEntity(shipId) instanceof FirstShipEntity ship&&!ship.isRemoved()?ship:null;
    }
    public Helmsman partner(){
        return partnerId!=null&&level() instanceof ServerLevel w&&w.getEntity(partnerId) instanceof Helmsman h&&h.isAlive()?h:null;
    }
    public void carry(FirstShipEntity ship){if(belongs(ship)&&isAlive())deck.sync(ship);}
    @Override public boolean shouldBeSaved(){return shipId==null&&super.shouldBeSaved();}
    @Override protected int decreaseAirSupply(int air){return getMaxAirSupply();}
    @Override public boolean causeFallDamage(float d,float m,DamageSource source){return false;}
    @Override public boolean hurt(DamageSource source,float amount){
        if(source.getEntity() instanceof Helmsman||source.getEntity() instanceof org.slavicmyths.marine.cursedship.crew.CrewMember)return false;
        if(!level().isClientSide&&combat.parry(source))return false;
        if(combat.protectedTicks>0)amount*=.7F;
        boolean hit=super.hurt(source,amount);
        if(hit&&level() instanceof ServerLevel&&source.getEntity() instanceof LivingEntity l&&combat.eligible(l))setTarget(l);
        return hit;
    }
    @Override public void tick(){
        super.tick();
        if(!(level() instanceof ServerLevel w))return;
        if(!isAlive()){bar.setVisible(false);return;}
        FirstShipEntity ship=ship();
        if(shipId!=null&&ship==null){bar.removeAllPlayers();discard();return;}
        if(partnerDead&&!enraged()){entityData.set(RAGE,true);combat.enrage();}
        bar.setName(enraged()?getDisplayName().copy().append(" • ").append(Component.translatable("entity.slavicmyths.helmsmen.rage")):getDisplayName());
        bar.setProgress(Mth.clamp(getHealth()/getMaxHealth(),0,1));bar.setVisible(true);
        combat.tick(w,ship);
    }
    @Override public void die(DamageSource source){
        if(level() instanceof ServerLevel){var partner=partner();if(partner!=null)partner.partnerDead=true;HelmsmenEncounter.defeated(this);combat.clear();}
        bar.setVisible(false);super.die(source);
    }
    @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);bar.addPlayer(p);}
    @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);}
    @Override public void addAdditionalSaveData(CompoundTag t){super.addAdditionalSaveData(t);t.putBoolean("KindredLost",partnerDead);}
    @Override public void readAdditionalSaveData(CompoundTag t){super.readAdditionalSaveData(t);partnerDead=t.getBoolean("KindredLost");}
}
