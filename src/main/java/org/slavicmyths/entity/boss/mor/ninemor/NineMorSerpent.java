package org.slavicmyths.entity.boss.mor.ninemor;

import org.slavicmyths.ninemor.NineMorRig;


import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.slavicmyths.gorynych.GorynychContent;

/**
 * Summoned nine-headed plague serpent.
 * Raw damage is scaled against vanilla's 1024 max-health attribute ceiling:
 * the effective unarmored boss health is 3500, shown by the boss bar.
 * Independently scheduled heads never exceed three simultaneous attacks.
 */
public final class NineMorSerpent extends Monster {
    public static final float EFFECTIVE_MAX_HEALTH = org.slavicmyths.entity.boss.mor.ninemor.rules.NineMorCombatRules.EFFECTIVE_MAX_HEALTH;
    private static final float INTERNAL_MAX_HEALTH = org.slavicmyths.entity.boss.mor.ninemor.rules.NineMorCombatRules.INTERNAL_MAX_HEALTH;
    public static final int GRAB=org.slavicmyths.entity.boss.mor.ninemor.rules.NineMorCombatRules.GRAB,PROJECTILE=org.slavicmyths.entity.boss.mor.ninemor.rules.NineMorCombatRules.PROJECTILE,BEAM=org.slavicmyths.entity.boss.mor.ninemor.rules.NineMorCombatRules.BEAM,AREA=org.slavicmyths.entity.boss.mor.ninemor.rules.NineMorCombatRules.AREA;
    public static final int[] COLORS = {
        0xD95B62, 0x9DD45D, 0xAC7AD2, 0x6DC7E6, 0xE8974A,
        0xE2D16B, 0x62B79C, 0xC39761, 0x7B91DB
    };

    @SuppressWarnings("unchecked")
    private static final EntityDataAccessor<Integer>[] HEADS = new EntityDataAccessor[9];
    static {
        for (int i = 0; i < HEADS.length; i++) HEADS[i] =
            SynchedEntityData.defineId(NineMorSerpent.class, EntityDataSerializers.INT);
    }
    @SuppressWarnings("unchecked") private static final EntityDataAccessor<Integer>[] HEAD_TARGETS=new EntityDataAccessor[9];
    @SuppressWarnings("unchecked") private static final EntityDataAccessor<Float>[] HEAD_YAWS=new EntityDataAccessor[9],HEAD_PITCHES=new EntityDataAccessor[9];
    static {for(int i=0;i<9;i++){HEAD_TARGETS[i]=SynchedEntityData.defineId(NineMorSerpent.class,EntityDataSerializers.INT);HEAD_YAWS[i]=SynchedEntityData.defineId(NineMorSerpent.class,EntityDataSerializers.FLOAT);HEAD_PITCHES[i]=SynchedEntityData.defineId(NineMorSerpent.class,EntityDataSerializers.FLOAT);}}
    private static final EntityDataAccessor<Integer> FLIGHT =
        SynchedEntityData.defineId(NineMorSerpent.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FLIGHT_AGE =
        SynchedEntityData.defineId(NineMorSerpent.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> RITUAL_AGE =
        SynchedEntityData.defineId(NineMorSerpent.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TAIL_MASK =
        SynchedEntityData.defineId(NineMorSerpent.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> AIM_YAW =
        SynchedEntityData.defineId(NineMorSerpent.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> AIM_PITCH =
        SynchedEntityData.defineId(NineMorSerpent.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> HAS_GAZE =
        SynchedEntityData.defineId(NineMorSerpent.class, EntityDataSerializers.BOOLEAN);

    private final ServerBossEvent bar = new org.slavicmyths.entity.boss.shared.CreatureBossBar(this,
        Component.literal("Моровой Змей — Насылатель Мора"),
        BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_20);
    private final NineMorHeads heads=new NineMorHeads(this);
    private final NineMorTails tails=new NineMorTails(this);
    private final NineMorFlight flightController = new NineMorFlight(this);
    private final NineMorCombat combat = new NineMorCombat(this);
    private boolean ritual = true;

    public NineMorSerpent(EntityType<? extends NineMorSerpent> type, Level level) {
        super(type, level);
        xpReward = 150;
        setPersistenceRequired();
        heads.initialize();
    }

    public static AttributeSupplier.Builder attributes() { return org.slavicmyths.entity.boss.mor.ninemor.rules.NineMorAttributes.create(); }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        for (EntityDataAccessor<Integer> head : HEADS) builder.define(head, 0);
        for(int i=0;i<9;i++){builder.define(HEAD_TARGETS[i],-1);builder.define(HEAD_YAWS[i],0F);builder.define(HEAD_PITCHES[i],0F);}
        builder.define(FLIGHT, 0);
        builder.define(FLIGHT_AGE, 0);
        builder.define(RITUAL_AGE, 0);
        builder.define(TAIL_MASK, 0);
        builder.define(AIM_YAW, 0F);
        builder.define(AIM_PITCH, 0F);
        builder.define(HAS_GAZE, false);
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 40F));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true,
            candidate -> candidate instanceof Player player && !player.isCreative() && !player.isSpectator()));
    }

    public int headMode(int head) { return org.slavicmyths.entity.boss.mor.ninemor.rules.NineMorCombatRules.mode(entityData.get(HEADS[head])); }
    public int headAge(int head) { return org.slavicmyths.entity.boss.mor.ninemor.rules.NineMorCombatRules.age(entityData.get(HEADS[head])); }
    public int headTargetId(int head){return entityData.get(HEAD_TARGETS[head]);}
    public LivingEntity headTarget(int head){
        var entity=level() instanceof ServerLevel w&&heads.victim(head)!=null?w.getEntity(heads.victim(head)):level().getEntity(headTargetId(head));
        return entity instanceof LivingEntity living?living:null;
    }
    public float headYaw(int head){return headMode(head)==0?aimYaw()*.45F:entityData.get(HEAD_YAWS[head]);}
    public float headPitch(int head){return headMode(head)==0?aimPitch()*.45F:entityData.get(HEAD_PITCHES[head]);}
    boolean validVictim(LivingEntity e){return e!=null&&e!=this&&!(e instanceof NineMorSerpent)&&e.isAlive()&&!e.isRemoved()&&e.level()==level()&&e.distanceToSqr(this)<=64*64&&org.slavicmyths.combat.CombatTargeting.canAttack(this,e,org.slavicmyths.combat.CombatTargeting.Context.DIRECT);}    public int flightPhase() { return entityData.get(FLIGHT); }
    public int flightAge() { return entityData.get(FLIGHT_AGE); }
    public int ritualAge() { return entityData.get(RITUAL_AGE); }
    public boolean isRitual() { return ritualAge() < 60; }
    public int tailMask() { return entityData.get(TAIL_MASK); }
    public boolean hasGaze() { return entityData.get(HAS_GAZE); }
    public float aimYaw() { return entityData.get(AIM_YAW); }
    public float aimPitch() { return entityData.get(AIM_PITCH); }
    @Override public Component getName() {
        return Component.literal("Моровой Змей — Насылатель Мора");
    }

    public void beginRitual() {
        entityData.set(RITUAL_AGE, 0);
        ritual = true;
        setHealth(getMaxHealth());
        setDeltaMovement(Vec3.ZERO);
    }

    @Override public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        bar.addPlayer(player);
    }

    @Override public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bar.removePlayer(player);
    }

    @Override public boolean hurt(DamageSource source, float amount) {
        // Independent attacks are not cancelled when the boss takes a hit.
        if (ritual || isDeadOrDying()) return false;
        return super.hurt(source, amount * (INTERNAL_MAX_HEALTH / EFFECTIVE_MAX_HEALTH));
    }

    @Override public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel server)) return;
        bar.setProgress(Mth.clamp(getHealth() / INTERNAL_MAX_HEALTH, 0F, 1F));

        if (isDeadOrDying()) { setNoGravity(false); return; }
        if (ritual) {
            int age = ritualAge() + 1;
            entityData.set(RITUAL_AGE, age);
            getNavigation().stop();
            setDeltaMovement(Vec3.ZERO);
            if ((age & 3) == 0) ritualParticles(server, age);
            if (age == 42) sound("roar_ground", 1.6F);
            if (age >= 60) ritual = false;
            return;
        }

        LivingEntity target = getTarget();
        if (target == null || !target.isAlive()
                || target instanceof Player player && (player.isCreative() || player.isSpectator())
                || target.distanceToSqr(this) > 80 * 80) target = null;
        trackNearbyPlayer(server, target);
        tickFlight(target);
        heads.tick(target);
        tails.tick(target);

        // Move deliberately toward the opponent instead of random strolling,
        // and stop before the oversized body collides with the player.
        if (flightPhase() == 0 && target != null && tickCount % 12 == 0) {
            if (distanceToSqr(target) > 144D) getNavigation().moveTo(target, .87D);
            else getNavigation().stop();
        }
        if (tickCount % 23 == 0 && getDeltaMovement().horizontalDistanceSqr() > .009D
                && onGround()) sound("step_heavy", .7F);
        if (tickCount % 110 == 0 && random.nextFloat() < .7F) sound("ambient_low", .58F);
        if (tickCount % 70 == 0) ambientMor(server);
    }

    private void trackNearbyPlayer(ServerLevel server, LivingEntity enemy) {
        // Creative players can inspect the creature's tracking without being attacked.
        LivingEntity focus = enemy;
        if (focus == null) {
            double nearest = 56D * 56D;
            for (ServerPlayer observer : server.players()) {
                double dist = observer.distanceToSqr(this);
                if (observer.isAlive() && !observer.isSpectator() && dist < nearest) {
                    nearest = dist;
                    focus = observer;
                }
            }
        }
        if (focus == null || focus.distanceToSqr(this) > 56D * 56D) {
            entityData.set(HAS_GAZE, false);
            return;
        }
        getLookControl().setLookAt(focus, 40F, 40F);
        double dx = focus.getX() - getX(), dz = focus.getZ() - getZ();
        float worldYaw = (float)(Math.atan2(dz, dx) * 180D / Math.PI) - 90F;
        float nextYaw = Mth.approachDegrees(getYRot(), worldYaw, 1.8F);
        setYRot(nextYaw);
        setYBodyRot(nextYaw);
        float localYaw = Mth.wrapDegrees(worldYaw - nextYaw);
        double distance = Math.sqrt(dx * dx + dz * dz);
        float pitch = (float)(Math.atan2((getY() + 9.5D) - focus.getEyeY(), Math.max(2D, distance)) * 180D / Math.PI);
        entityData.set(AIM_YAW, Mth.clamp(localYaw, -68F, 68F));
        entityData.set(AIM_PITCH, Mth.clamp(pitch, -32F, 60F));
        entityData.set(HAS_GAZE, true);
    }

    private void tickFlight(LivingEntity target) { flightController.tick(target); }
    void setFlightAge(int age) { entityData.set(FLIGHT_AGE, age); }
    void flight(int phase) {
        entityData.set(FLIGHT, phase);
        entityData.set(FLIGHT_AGE, 0);
    }

    void clearHeadSync(int head){entityData.set(HEADS[head],0);entityData.set(HEAD_TARGETS[head],-1);}
    void setHeadPacked(int head,int packed){entityData.set(HEADS[head],packed);}
    void setHeadTargetId(int head,int id){entityData.set(HEAD_TARGETS[head],id);}
    void setTailMask(int mask){entityData.set(TAIL_MASK,mask);}
    void aimHead(int head,LivingEntity target){
        Vec3 delta=target.getEyePosition().subtract(headMouth(head));
        float yaw=Mth.wrapDegrees((float)Math.toDegrees(Math.atan2(delta.z,delta.x))-90-getYRot());
        float pitch=(float)-Math.toDegrees(Math.atan2(delta.y,delta.horizontalDistance()));
        entityData.set(HEAD_YAWS[head],Mth.approachDegrees(entityData.get(HEAD_YAWS[head]),Mth.clamp(yaw,-120,120),12));
        entityData.set(HEAD_PITCHES[head],Mth.approachDegrees(entityData.get(HEAD_PITCHES[head]),Mth.clamp(pitch,-35,65),8));
    }
    Vec3 headMark(int head) { return heads.mark(head); }
    void executeHead(int head, int mode, LivingEntity target) { combat.executeHead(head, mode, target); }

    public Vec3 headMouth(int head) { return NineMorRig.mouth(this,head); }

    private void ambientMor(ServerLevel server) { combat.ambientMor(server); }

    public static void applyElement(LivingEntity victim, int head) { NineMorCombat.applyElement(victim, head); }

    void circle(ServerLevel server, int head, Vec3 center, double radius, int count) {
        for (int j = 0; j < count; j++) {
            double a = j * 2D * Math.PI / count;
            coloredParticle(server, head, center.add(Math.cos(a) * radius, .15D, Math.sin(a) * radius), 2);
        }
    }

    private void ritualParticles(ServerLevel server, int age) {
        for (int i = 0; i < 9; i++) {
            double theta = (i / 9D) * 2D * Math.PI + age * .026D;
            double radius = 4D * (1D - Math.min(1D, age / 65D) * .42D);
            coloredParticle(server, i, position().add(Math.cos(theta) * radius,
                .22D + age * .036D, Math.sin(theta) * radius), 7);
        }
    }

    void coloredParticle(ServerLevel server, int head, Vec3 at, int count) {
        int color = COLORS[head];
        server.sendParticles(new DustParticleOptions(
            new Vector3f(((color >> 16) & 255) / 255F,
                ((color >> 8) & 255) / 255F, (color & 255) / 255F), 1.2F),
            at.x, at.y, at.z, count, .20, .21, .20, .02);
    }

    void sound(String sound, float volume) {
        var key = GorynychContent.SOUNDS.get(sound);
        if (key != null) level().playSound(null, blockPosition(),
            key.get(), SoundSource.HOSTILE, volume, .8F + random.nextFloat() * .22F);
    }

    @Override protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) {
        return GorynychContent.SOUNDS.get("head_predator_grab").get();
    }

    @Override protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return GorynychContent.SOUNDS.get("purified_roar").get();
    }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("RitualAge", ritualAge());
        tag.putBoolean("Ritual", ritual);
        tag.putInt("NextFlight", flightController.nextFlight());
        tag.putInt("NextHead", heads.nextHead());
        for (int i = 0; i < 9; i++) {
            tag.putInt("Head"+i, entityData.get(HEADS[i]));
            tag.putInt("HeadCooldown"+i, heads.cooldown(i));
        }
        for (int i = 0; i < 3; i++) tag.putInt("TailCooldown"+i, tails.cooldown(i));
    }

    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(RITUAL_AGE, tag.getInt("RitualAge"));
        ritual = tag.getBoolean("Ritual");
        flightController.nextFlight(Math.max(100, tag.getInt("NextFlight")));
        heads.nextHead(Math.floorMod(tag.getInt("NextHead"), 9));
        for (int i = 0; i < 9; i++) {
            heads.clearHead(i,0);
            heads.cooldown(i,Math.max(5, tag.getInt("HeadCooldown"+i)));
        }
        for (int i = 0; i < 3; i++) tails.cooldown(i,Math.max(25, tag.getInt("TailCooldown"+i)));
        flight(0);
        setNoGravity(false);
    }
}
