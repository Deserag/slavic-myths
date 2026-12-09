package org.slavicmyths.entity.boss.end.stargazer;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.combat.CreatureHealthBalance;
import org.slavicmyths.entity.boss.shared.CreatureBossBar;

/** One encounter, authoritative casts, no healing or destructive block effects. */
public final class Stargazer extends PathfinderMob {
    public static final float HP=3000;
    private static final EntityDataAccessor<Integer> PHASE=SynchedEntityData.defineId(Stargazer.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SKILL=SynchedEntityData.defineId(Stargazer.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TICK=SynchedEntityData.defineId(Stargazer.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<CompoundTag> SATELLITES=SynchedEntityData.defineId(Stargazer.class,EntityDataSerializers.COMPOUND_TAG);
    private static final EntityDataAccessor<CompoundTag> VISUALS=SynchedEntityData.defineId(Stargazer.class,EntityDataSerializers.COMPOUND_TAG);
    private final CreatureBossBar bar=new CreatureBossBar(this,getDisplayName(),org.slavicmyths.entity.boss.shared.BossBarPalette.colorFor(getType(),BossEvent.BossBarColor.PURPLE),BossEvent.BossBarOverlay.PROGRESS);
    private final StarCombat combat=new StarCombat(this);
    private BlockPos arena;
    private UUID provoker;
    private int rest=30;
    public Stargazer(EntityType<? extends Stargazer> type,Level world){super(type,world);setPersistenceRequired();xpReward=180;setHealth(getMaxHealth());refreshBar();}
    public static AttributeSupplier.Builder attributes(){
        return createMobAttributes().add(Attributes.MAX_HEALTH,HP).add(Attributes.MOVEMENT_SPEED,.32)
            .add(Attributes.ATTACK_DAMAGE,22).add(Attributes.FOLLOW_RANGE,64).add(Attributes.ARMOR,8)
            .add(Attributes.ARMOR_TOUGHNESS,4).add(Attributes.KNOCKBACK_RESISTANCE,.95);
    }
    @Override public float getMaxHealth(){var a=getAttribute(Attributes.MAX_HEALTH);return a==null?HP:(float)CreatureHealthBalance.uncappedMaximum(a);}
    @Override protected void registerGoals(){goalSelector.addGoal(2,new LookAtPlayerGoal(this,Player.class,14));goalSelector.addGoal(3,new RandomLookAroundGoal(this));}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){
        super.defineSynchedData(b);b.define(PHASE,1);b.define(SKILL,0);b.define(TICK,0);b.define(SATELLITES,new CompoundTag());b.define(VISUALS,new CompoundTag());
    }
    public void bind(BlockPos center){arena=center.immutable();}
    public BlockPos arena(){return arena==null?blockPosition():arena;}
    public int phase(){return entityData.get(PHASE);}
    public StarSkill skill(){return StarSkill.byId(entityData.get(SKILL));}
    public int skillTick(){return entityData.get(TICK);}
    public int[] satellites(){return entityData.get(SATELLITES).getIntArray("Positions");}
    void publish(StarSkill s,int tick){entityData.set(SKILL,s.ordinal());entityData.set(TICK,tick);if(s==StarSkill.NONE){publishSatellites(new int[0]);publishVisuals(new int[0],new int[0]);}}
    void publishSatellites(int[] points){
        if(java.util.Arrays.equals(points,satellites()))return;
        var tag=new CompoundTag();tag.putIntArray("Positions",points);entityData.set(SATELLITES,tag);
    }
    public int[] meteors(){return entityData.get(VISUALS).getIntArray("Meteors");}
    public int[] echoes(){return entityData.get(VISUALS).getIntArray("Echoes");}
    void publishVisuals(int[] meteors,int[] echoes){
        if(java.util.Arrays.equals(meteors,meteors())&&java.util.Arrays.equals(echoes,echoes()))return;
        var tag=new CompoundTag();tag.putIntArray("Meteors",meteors);tag.putIntArray("Echoes",echoes);entityData.set(VISUALS,tag);
    }
    boolean eligible(Player p){
        if(!p.isAlive()||p.isCreative()||p.isSpectator()||p.level()!=level())return false;
        Vec3 d=p.position().subtract(Vec3.atBottomCenterOf(arena()));
        return d.horizontalDistanceSqr()<=25*25&&d.y>=-4&&d.y<=30;
    }
    @Override public boolean hurt(DamageSource source,float amount){
        if(source.getEntity() instanceof Stargazer)return false;
        if(level() instanceof ServerLevel w&&source.getEntity() instanceof Player p&&!p.isCreative()){
            if(w.getDifficulty()==Difficulty.PEACEFUL||!eligible(p))return false;
        }
        if(combat.guarding()&&source.is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE))amount*=.55F;
        boolean hit=super.hurt(source,amount);
        if(hit&&level() instanceof ServerLevel&&source.getEntity() instanceof Player p&&eligible(p)&&isAlive()){provoker=p.getUUID();setTarget(p);}
        return hit;
    }
    @Override protected boolean shouldDespawnInPeaceful(){return false;}
    @Override public boolean causeFallDamage(float d,float m,DamageSource source){return false;}
    private void refreshBar(){bar.setName(getDisplayName().copy().append(" • ").append(Component.translatable("entity.slavicmyths.stargazer.phase."+phase())));bar.setProgress(Mth.clamp(getHealth()/getMaxHealth(),0,1));bar.setVisible(isAlive());}
    @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);refreshBar();bar.addPlayer(p);}
    @Override public void tick(){super.tick();if(!level().isClientSide&&isAlive())refreshBar();}
    @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);}
    @Override public void aiStep(){
        super.aiStep();
        if(!(level() instanceof ServerLevel w)||!isAlive()||isNoAi())return;
        if(arena==null)arena=blockPosition();
        int next=StarSkill.phase(getHealth(),getMaxHealth());
        if(next!=phase()){entityData.set(PHASE,next);combat.cancel();rest=30;playSound(net.minecraft.sounds.SoundEvents.BEACON_ACTIVATE,1.3F,.8F);}
        Player target=null;
        if(provoker!=null&&w.getDifficulty()!=Difficulty.PEACEFUL){
            if(w.getEntity(provoker) instanceof Player p&&eligible(p))target=p;
            if(target==null){double best=Double.MAX_VALUE;for(var p:w.players())if(eligible(p)&&distanceToSqr(p)<best){target=p;best=distanceToSqr(p);}}
        }
        setTarget(target);refreshBar();
        Vec3 home=Vec3.atBottomCenterOf(arena());
        if(target==null){combat.cancel();setNoGravity(false);getNavigation().stop();if(tickCount%20==0)recover(w,home);return;}
        getLookControl().setLookAt(target,30,30);
        Vec3 delta=combat.focus(target).subtract(position());
        if(delta.horizontalDistanceSqr()>.01){float wanted=(float)Math.toDegrees(Math.atan2(-delta.x,delta.z));float yaw=Mth.approachDegrees(yBodyRot,wanted,15);setYRot(yaw);yBodyRot=yaw;}
        if(rest>0){rest--;getNavigation().stop();return;}
        combat.tick(w,target);
        if(position().subtract(home).horizontalDistanceSqr()>20*20||getY()<home.y-3||getY()>home.y+12){recover(w,home);return;}
        if(combat.casting()){getNavigation().stop();setDeltaMovement(new Vec3(0,Math.min(0,getDeltaMovement().y),0));setNoGravity(false);return;}
        if(next>=2){
            getNavigation().stop();setNoGravity(true);
            Vec3 horizontal=new Vec3(delta.x,0,delta.z);double distance=horizontal.length();
            Vec3 step=distance>9?horizontal.normalize().scale(.24):distance<4?horizontal.normalize().scale(-.16):Vec3.ZERO;
            step=step.add(0,Math.clamp((home.y+1-getY())*.12,-.12,.12),0);
            if(position().add(step).subtract(home).horizontalDistanceSqr()<17*17&&w.hasChunkAt(BlockPos.containing(position().add(step)))&&w.noCollision(this,getBoundingBox().move(step)))setDeltaMovement(step);
            else setDeltaMovement(Vec3.ZERO);
        }else{
            setNoGravity(false);
            if(distanceToSqr(target)>25&&target.position().subtract(home).horizontalDistanceSqr()<17*17)getNavigation().moveTo(target,1.12);
            else getNavigation().stop();
        }
    }
    private void recover(ServerLevel w,Vec3 home){
        if(position().subtract(home).horizontalDistanceSqr()<15*15&&getY()>=home.y-2&&getY()<=home.y+10)return;
        for(int i=0;i<8;i++){double a=i*Math.PI/4;Vec3 p=home.add(Math.cos(a)*7,0,Math.sin(a)*7);
            if(StarArena.safe(w,this,p,arena())){teleportTo(p.x,p.y,p.z);setDeltaMovement(Vec3.ZERO);combat.cancel();break;}}
    }
    @Override public void die(DamageSource source){combat.cancel();bar.setVisible(false);bar.removeAllPlayers();super.die(source);}
    @Override public void addAdditionalSaveData(CompoundTag tag){super.addAdditionalSaveData(tag);if(arena!=null)tag.putLong("Arena",arena.asLong());if(provoker!=null)tag.putUUID("Provoker",provoker);}
    @Override public void readAdditionalSaveData(CompoundTag tag){super.readAdditionalSaveData(tag);
        // Upgrade only the former default, preserving custom bases, modifiers and the HP fraction.
        var healthAttribute=getAttribute(Attributes.MAX_HEALTH);
        if(healthAttribute!=null&&healthAttribute.getBaseValue()==2200D){
            float oldHealth=getHealth(),oldMaximum=getMaxHealth();
            healthAttribute.setBaseValue(HP);
            setHealth(CreatureHealthBalance.proportional(oldHealth,oldMaximum,getMaxHealth()));
        }
        arena=tag.contains("Arena")?BlockPos.of(tag.getLong("Arena")):null;provoker=tag.hasUUID("Provoker")?tag.getUUID("Provoker"):null;entityData.set(PHASE,StarSkill.phase(getHealth(),getMaxHealth()));rest=30;}
}
