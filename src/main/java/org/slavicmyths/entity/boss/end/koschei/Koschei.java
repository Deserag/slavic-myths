package org.slavicmyths.entity.boss.end.koschei;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.combat.CreatureHealthBalance;
import org.slavicmyths.entity.boss.shared.CreatureBossBar;
import org.slavicmyths.progression.AdvancementMilestones;

public final class Koschei extends PathfinderMob {
    private static final EntityDataAccessor<Integer> PHASE=SynchedEntityData.defineId(Koschei.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SKILL=SynchedEntityData.defineId(Koschei.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> AGE=SynchedEntityData.defineId(Koschei.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BLOOD=SynchedEntityData.defineId(Koschei.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<CompoundTag> AXE=SynchedEntityData.defineId(Koschei.class,EntityDataSerializers.COMPOUND_TAG);
    private final CreatureBossBar bar=new CreatureBossBar(this,getDisplayName(),BossEvent.BossBarColor.RED,BossEvent.BossBarOverlay.PROGRESS);
    private final KoscheiCombat combat=new KoscheiCombat(this);
    private final Set<UUID> contributors=new LinkedHashSet<>();
    private BlockPos arena;
    private int rest=30;
    private float blood,healed;
    private boolean awakened,finalizing,preview;
    public Koschei(EntityType<? extends Koschei> type,Level world){super(type,world);setPersistenceRequired();xpReward=0;setHealth(getMaxHealth());}
    public static AttributeSupplier.Builder attributes(){return createMobAttributes().add(Attributes.MAX_HEALTH,KoscheiRules.HP)
        .add(Attributes.MOVEMENT_SPEED,.32).add(Attributes.ATTACK_DAMAGE,26).add(Attributes.FOLLOW_RANGE,64)
        .add(Attributes.ARMOR,14).add(Attributes.ARMOR_TOUGHNESS,4).add(Attributes.KNOCKBACK_RESISTANCE,.9);}
    @Override public float getMaxHealth(){var a=getAttribute(Attributes.MAX_HEALTH);return a==null?KoscheiRules.HP:(float)CreatureHealthBalance.uncappedMaximum(a);}
    @Override public double getAttributeValue(Holder<Attribute> a){return a.equals(Attributes.MAX_HEALTH)&&getAttribute(a)!=null?CreatureHealthBalance.uncappedMaximum(getAttribute(a)):super.getAttributeValue(a);}
    @Override protected void registerGoals(){}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(PHASE,1);b.define(SKILL,0);b.define(AGE,0);b.define(BLOOD,0);b.define(AXE,new CompoundTag());}
    boolean ownsSummon(UUID id,int kind){return combat.ownsSummon(id,kind);}
    public boolean rewardEligible(){return finalizing&&!preview;}
    public int phase(){return entityData.get(PHASE);}
    public KoscheiSkill skill(){return KoscheiSkill.byId(entityData.get(SKILL));}
    public int skillTick(){return entityData.get(AGE);}
    public int bloodDisplay(){return entityData.get(BLOOD);}
    public int[] axePosition(){return entityData.get(AXE).getIntArray("Offset");}
    void axePosition(Vec3 p){var tag=new CompoundTag();if(p!=null){Vec3 d=p.subtract(position());tag.putIntArray("Offset",new int[]{(int)Math.round(d.x*256),(int)Math.round(d.y*256),(int)Math.round(d.z*256)});}if(!java.util.Arrays.equals(axePosition(),tag.getIntArray("Offset")))entityData.set(AXE,tag);}
    void publish(KoscheiSkill s,int t){entityData.set(SKILL,s.ordinal());entityData.set(AGE,t);}
    public BlockPos arena(){return arena==null?blockPosition():arena;}
    public void bind(BlockPos pos){arena=pos.immutable();}
    void previewPhase(int p){preview=p>1;if(p<1||p>4)throw new IllegalArgumentException("phase");entityData.set(PHASE,p);profile();setHealth(KoscheiRules.ceiling(p,getMaxHealth()));rest=30;refreshBar();}
    float blood(){return blood;}
    void spend(int amount){blood=Math.max(0,blood-amount);entityData.set(BLOOD,(int)blood);}
    void creditBlood(float actual){if(phase()==1){blood=KoscheiRules.blood(blood,actual);entityData.set(BLOOD,(int)blood);}}
    float harvest(float actual,float remaining){if(phase()!=1)return 0;float n=KoscheiRules.healing(actual,KoscheiRules.HEAL_BUDGET-healed,remaining);
        float before=getHealth();heal(n);float accepted=Math.max(0,getHealth()-before);healed+=accepted;return accepted;}
    public boolean eligible(Player p){if(p==null||!p.isAlive()||p.isCreative()||p.isSpectator()||p.level()!=level())return false;
        Vec3 d=p.position().subtract(Vec3.atBottomCenterOf(arena()));return d.horizontalDistanceSqr()<=29*29&&d.y>=-2&&d.y<=12;}
    private void profile(){int p=phase();getAttribute(Attributes.ARMOR).setBaseValue(KoscheiRules.armor(p));getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(KoscheiRules.toughness(p));
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(KoscheiRules.speed(p));getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(KoscheiRules.damage(p));getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(KoscheiRules.knockback(p));}
    private void transition(int p){
        if(p<=phase()||p>5)return;entityData.set(PHASE,p);profile();combat.cancel();combat.clearSummons();getNavigation().stop();setNoGravity(false);setDeltaMovement(Vec3.ZERO);rest=KoscheiRules.PHASE_CHANGE;
        if(p==5){setHealth(1);setTarget(null);playSound(SoundEvents.BEACON_DEACTIVATE,1.3F,.7F);}
        else playSound(SoundEvents.BEACON_ACTIVATE,1.3F,.8F);
        refreshBar();
    }
    @Override public boolean hurt(DamageSource source,float amount){
        if(!(level() instanceof ServerLevel w))return false;
        if(source.getEntity()==this||combat.owned(source.getEntity()))return false;
        if(phase()==5){
            if(amount>0&&source.is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)&&source.getEntity() instanceof ServerPlayer p&&source.getDirectEntity()==p&&p.getMainHandItem().is(KoscheiContent.NEEDLE.get())&&p.isAlive()&&p.level()==level()&&(eligible(p)||p.isCreative())&&!finalizing){
                finalizing=true;if(!p.isCreative())contributors.add(p.getUUID());setHealth(0);die(source);
                if(dead){if(!p.isCreative())p.getMainHandItem().shrink(1);return true;}
                finalizing=false;setHealth(1);
            }
            return false;
        }
        if(w.getDifficulty()==Difficulty.PEACEFUL||source.getEntity() instanceof Player p&&!p.isCreative()&&!eligible(p))return false;
        if(combat.guarding()&&source.getSourcePosition()!=null){
            Vec3 from=source.getSourcePosition().subtract(position());Vec3 look=getLookAngle();
            if(new Vec3(from.x,0,from.z).normalize().dot(new Vec3(look.x,0,look.z).normalize())>.25){combat.blocked();playSound(SoundEvents.SHIELD_BLOCK,1,1);return false;}
        }
        float before=getHealth();
        int old=phase();boolean accepted=super.hurt(source,amount);
        if(accepted&&source.getEntity() instanceof ServerPlayer p&&eligible(p)&&before>getHealth()){awakened=true;if(contributors.size()<64)contributors.add(p.getUUID());setTarget(p);}
        if(old==phase()&&getHealth()<=KoscheiRules.floor(old,getMaxHealth())){setHealth(KoscheiRules.floor(old,getMaxHealth()));transition(old+1);}
        return accepted;
    }
    @Override public void die(DamageSource s){
        if(!finalizing){
            if(phase()<5){int old=phase();setHealth(KoscheiRules.floor(old,getMaxHealth()));transition(old+1);}
            else setHealth(1);
            return;
        }
        if(!preview&&s.getEntity() instanceof ServerPlayer killer&&AdvancementMilestones.eligible(killer)){
            AdvancementMilestones.beginDeath(this);AdvancementMilestones.nativeVictory(killer,this,"defeat_koschei");
            if(level() instanceof ServerLevel w)for(UUID id:contributors){var p=w.getServer().getPlayerList().getPlayer(id);if(p!=null&&eligible(p))AdvancementMilestones.nativeVictory(p,this,"defeat_koschei");}
        }
        combat.cancel();combat.clearSummons();bar.setVisible(false);bar.removeAllPlayers();super.die(s);
        AdvancementMilestones.endDeath(this,dead,s);

    }
    @Override protected boolean shouldDespawnInPeaceful(){return false;}
    @Override public boolean removeWhenFarAway(double d){return false;}
    @Override public boolean causeFallDamage(float d,float m,DamageSource s){return false;}
    private void refreshBar(){
        bar.setName(getDisplayName().copy().append(" • ").append(Component.translatable("entity.slavicmyths.koschei.phase."+phase()))
            .append(phase()==1?Component.literal(" • Кровь: "+bloodDisplay()+" из 100"):phase()==5?Component.literal(" • 1 / "+(int)getMaxHealth()):Component.empty()));
        bar.setProgress(phase()==5?1:Mth.clamp(getHealth()/getMaxHealth(),0,1));bar.setVisible(isAlive());}
    @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);refreshBar();bar.addPlayer(p);}
    @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);}
    @Override public void aiStep(){
        super.aiStep();if(!(level() instanceof ServerLevel w)||!isAlive())return;
        if(arena==null)arena=blockPosition();
        refreshBar();if(phase()==5){getNavigation().stop();setTarget(null);setNoGravity(false);return;}
        if(isNoAi())return;
        if(KoscheiRules.next(phase(),getHealth(),getMaxHealth())>phase()){int old=phase();setHealth(KoscheiRules.floor(old,getMaxHealth()));transition(old+1);}
        ServerPlayer target=null;double best=Double.MAX_VALUE;
        if(w.getDifficulty()!=Difficulty.PEACEFUL)for(var p:w.players())if(eligible(p)&&distanceToSqr(p)<best){best=distanceToSqr(p);target=p;}
        setTarget(target);combat.maintain(w);Vec3 home=Vec3.atBottomCenterOf(arena());
        if(target==null){combat.cancel();combat.clearSummons();setNoGravity(false);getNavigation().stop();return;}
        awakened=true;
        Vec3 delta=target.position().subtract(position());
        if(delta.horizontalDistanceSqr()>.01){float wanted=(float)Math.toDegrees(Math.atan2(-delta.x,delta.z));float yaw=Mth.approachDegrees(yBodyRot,wanted,12);setYRot(yaw);yBodyRot=yaw;yHeadRot=yaw;}
        if(position().subtract(home).horizontalDistanceSqr()>27*27||getY()<home.y-2||getY()>home.y+12){
            if(w.hasChunkAt(arena())&&w.noCollision(this,getBoundingBox().move(home.subtract(position())))){teleportTo(home.x,home.y,home.z);setDeltaMovement(Vec3.ZERO);combat.cancel();}
            return;
        }
        if(rest>0){rest--;getNavigation().stop();return;}
        combat.tick(w,target);
        if(phase()==2){
            getNavigation().stop();boolean air=(tickCount%260)<160;setNoGravity(air);
            if(air){Vec3 d=new Vec3(delta.x,0,delta.z);double len=d.length();Vec3 step=d.normalize().scale(Math.clamp((len-8)*.04,-.14,.20)).add(0,Math.clamp((home.y+4-getY())*.12,-.20,.20),0);
                if(combat.casting())step=step.scale(.4);
                if(w.hasChunkAt(BlockPos.containing(position().add(step)))&&w.noCollision(this,getBoundingBox().move(step))&&position().add(step).subtract(home).horizontalDistanceSqr()<25*25)setDeltaMovement(step);else setDeltaMovement(Vec3.ZERO);
            }else if(!combat.casting())getNavigation().moveTo(target,1);
        }else{
            setNoGravity(false);
            if(combat.casting())getNavigation().stop();else if(best>9)getNavigation().moveTo(target,1.15);else getNavigation().stop();
        }
    }
    @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);if(arena!=null)n.putLong("Arena",arena.asLong());n.putInt("KoscheiPhase",phase());n.putFloat("Blood",blood);n.putFloat("Healed",healed);n.putBoolean("Awakened",awakened);n.putBoolean("Preview",preview);
        ListTag list=new ListTag();for(UUID id:contributors)list.add(StringTag.valueOf(id.toString()));n.put("Contributors",list);combat.save(n);}
    @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);arena=n.contains("Arena")?BlockPos.of(n.getLong("Arena")):null;int p=Math.clamp(n.getInt("KoscheiPhase"),1,5);entityData.set(PHASE,p);
        blood=Math.clamp(n.getFloat("Blood"),0,100);healed=Math.clamp(n.getFloat("Healed"),0,KoscheiRules.HEAL_BUDGET);entityData.set(BLOOD,(int)blood);awakened=n.getBoolean("Awakened");preview=n.getBoolean("Preview");contributors.clear();
        for(var row:n.getList("Contributors",Tag.TAG_STRING)){try{if(contributors.size()<64)contributors.add(UUID.fromString(row.getAsString()));}catch(IllegalArgumentException ignored){}}
        combat.load(n);profile();if(p==5)setHealth(1);rest=30;setNoGravity(false);}
}
