package org.slavicmyths.entity.boss.nether.posad;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.slavicmyths.posad.boss.PosadBossLedger;
import org.slavicmyths.entity.boss.nether.posad.PosadBoss.Kind;
import org.slavicmyths.entity.boss.nether.posad.PosadBoss.Move;

/** Native action timeline, cooldowns, capture state and coin-heal budget. */
final class PosadAttackExecution {
    private final PosadBoss owner;
    private int actionTicks;
    private int cooldown;
    private int nextPathTick;
    private boolean connected;
    private ServerPlayer chainedPlayer;
    private PosadBoss chainDestination;
    private int specialCooldown;
    private int chainCooldown;
    private int coinsCooldown;
    private int grabCooldown;
    private long bellImmuneUntil;
    private net.minecraft.world.phys.Vec3 chargeDirection = net.minecraft.world.phys.Vec3.ZERO;
    private int healedFromCoins;
    private final java.util.Map<java.util.UUID, Long> stealReady = new java.util.HashMap<>();
    PosadAttackExecution(PosadBoss owner){this.owner=owner;}
    void interruptByBell() {
        if (owner.kind() != Kind.BAUK || owner.level().isClientSide || owner.level().getGameTime() < bellImmuneUntil) return;
        if (owner.move() != Move.WINDUP_CHARGE && owner.move() != Move.WINDUP_GRAB) return;
        if (owner.level().getMaxLocalRawBrightness(owner.blockPosition()) < 11) return;
        bellImmuneUntil = owner.level().getGameTime() + 800L;
        begin(Move.RECOVERY, 30, 30);
    }

    void tick(){
        if (cooldown > 0) cooldown--;
        if (specialCooldown > 0) specialCooldown--;
        if (chainCooldown > 0) chainCooldown--;
        if (coinsCooldown > 0) coinsCooldown--;
        if (grabCooldown > 0) grabCooldown--;
        if (actionTicks > 0) {
            actionTicks--;
            owner.remaining(actionTicks);
            LivingEntity windupTarget=owner.getTarget();
            if(validTarget(windupTarget) && owner.move()!=Move.WINDUP_CHARGE){
                owner.getLookControl().setLookAt(windupTarget,75F,60F);
                double dx=windupTarget.getX()-owner.getX(),dz=windupTarget.getZ()-owner.getZ();
                float targetYaw=(float)(Math.atan2(dz,dx)*180D/Math.PI)-90F;
                owner.setYRot(net.minecraft.util.Mth.rotLerp(.32F,owner.getYRot(),targetYaw));
                owner.yBodyRot=net.minecraft.util.Mth.rotLerp(.36F,owner.yBodyRot,owner.getYRot());
                owner.yHeadRot=net.minecraft.util.Mth.rotLerp(.45F,owner.yHeadRot,owner.getYRot());
                boolean closeIn=(owner.move()==Move.WINDUP_PAW||owner.move()==Move.WINDUP_BITE||owner.move()==Move.WINDUP_SICKLE||owner.move()==Move.WINDUP_GRAB)
                    && owner.distanceToSqr(windupTarget)>8D && owner.distanceToSqr(windupTarget)<49D && actionTicks>impactTick(owner.move())+4;
                if(closeIn){if(owner.tickCount%5==0||owner.getNavigation().isDone())owner.getNavigation().moveTo(windupTarget,owner.kind()==Kind.BAUK?1.12D:1.04D);}
                else owner.getNavigation().stop();
            }else owner.getNavigation().stop();
            if (owner.move() == Move.WINDUP_CHARGE && actionTicks <= 14) chargeStep();
            if (owner.move() == Move.WINDUP_COINS && (actionTicks == 16 || actionTicks == 8 || actionTicks == 1)) applyHit();
            if (!connected && actionTicks == impactTick(owner.move())) {
                connected = true;
                applyHit();
            }
            if (owner.move() == Move.WINDUP_CHAIN && chainedPlayer != null) pullChainedPlayer();
            if (owner.move() == Move.WINDUP_GRAB && chainedPlayer != null) pullGrabbedPlayer();
            if (owner.move() == Move.WINDUP_CHAIN && actionTicks <= 24 && actionTicks >= 2 && owner.tickCount%3==0 && owner.getTarget() instanceof Player victim && owner.level() instanceof net.minecraft.server.level.ServerLevel server && owner.distanceToSqr(victim)<=196D){
                net.minecraft.world.phys.Vec3 start=owner.getEyePosition().add(owner.getLookAngle().scale(.3D)),end=victim.getEyePosition();
                for(int i=1;i<=7;i++){
                    net.minecraft.world.phys.Vec3 at=start.lerp(end,i/8D);
                    server.sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME,at.x,at.y,at.z,1,0,0,0,0);
                }
            }
            if (actionTicks == 0) {
                chainedPlayer = null;
                chainDestination = null;
                owner.setMove(Move.IDLE);
            }
            return;
        }
        LivingEntity target = owner.getTarget();
        if (!validTarget(target)) { owner.getNavigation().stop(); return; }
        owner.getLookControl().setLookAt(target, 30F, 30F);
        double distance = owner.distanceToSqr(target);
        if (cooldown == 0 && owner.getSensing().hasLineOfSight(target)) {
            if (owner.kind() == Kind.MYTAR && distance >= 25D && distance <= 196D && chainCooldown == 0) { chainCooldown = owner.phase() == 2 ? 100 : 130; begin(Move.WINDUP_CHAIN, 40, 25); return; }
            if (owner.kind() == Kind.MYTAR && distance >= 16D && distance <= 144D && coinsCooldown == 0) { coinsCooldown = 170; begin(Move.WINDUP_COINS, 40, 25); return; }
            if (owner.kind() == Kind.BAUK && distance >= 25D && distance <= 169D && specialCooldown == 0 && canCharge(target)) { specialCooldown = owner.enraged() ? 100 : 135; begin(Move.WINDUP_CHARGE, 44, 30); return; }
        }
        if (distance > 12.25D) { if (owner.tickCount >= nextPathTick || owner.getNavigation().isDone()) { nextPathTick = owner.tickCount + 10; owner.getNavigation().moveTo(target, owner.kind() == Kind.BAUK && owner.enraged() ? 1.2D : 1D); } return; }
        owner.getNavigation().stop();
        if (cooldown > 0) return;
        if (owner.kind() == Kind.BAUK && grabCooldown == 0 && distance <= 7.84D && owner.getRandom().nextInt(4) == 0) { grabCooldown = 115; begin(Move.WINDUP_GRAB, 38, 28); }
        else if (owner.kind() == Kind.BAUK && specialCooldown == 0 && owner.getRandom().nextInt(5) == 0) { specialCooldown = 165; begin(Move.WINDUP_SLAM, 55, 30); }
        else if (owner.kind() == Kind.BAUK && specialCooldown == 0 && owner.getRandom().nextInt(4) == 0) { specialCooldown = 180; begin(Move.WINDUP_ROAR, 48, 34); }
        else if (owner.kind() == Kind.BAUK && owner.getRandom().nextBoolean()) begin(Move.WINDUP_PAW, 38, 22);
        else if (owner.kind() == Kind.BAUK) begin(Move.WINDUP_BITE, 32, 18);
        else begin(Move.WINDUP_SICKLE, 38, 20);
    }
    void begin(Move next, int ticks, int after) {
        owner.setMove(next);
        actionTicks = ticks;
        owner.remaining(ticks);
        cooldown = after;
        connected = false;
        chainedPlayer = null;
        chainDestination = null;
        if (next == Move.WINDUP_CHARGE && owner.getTarget() != null) chargeDirection = owner.getTarget().position().subtract(owner.position()).multiply(1D, 0D, 1D).normalize();
        switch (next) {
            case WINDUP_CHAIN -> owner.playSound(net.minecraft.sounds.SoundEvents.CHAIN_PLACE, 1.1F, .7F);
            case WINDUP_COINS -> owner.playSound(net.minecraft.sounds.SoundEvents.EXPERIENCE_ORB_PICKUP, 1F, .55F);
            case WINDUP_CHARGE, WINDUP_ROAR, RAGE_TRANSITION -> owner.playSound(net.minecraft.sounds.SoundEvents.RAVAGER_ROAR, 1.5F, .7F);
            case WINDUP_SICKLE, WINDUP_PAW, WINDUP_SLAM -> owner.playSound(net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_SWEEP, 1F, .65F);
            default -> {}
        }
        if (owner.level() instanceof net.minecraft.server.level.ServerLevel server && next != Move.IDLE) {
            server.sendParticles(owner.kind() == Kind.MYTAR ? net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME : net.minecraft.core.particles.ParticleTypes.CRIT, owner.getX(), owner.getY() + 1.5D, owner.getZ(), 12, .7D, .8D, .7D, .02D);
        }
    }
    private int impactTick(Move move) { return switch (move) { case WINDUP_BITE -> 18; case WINDUP_PAW -> 20; case WINDUP_SLAM -> 25; case WINDUP_ROAR -> 20; case WINDUP_SICKLE -> 14; case WINDUP_CHAIN -> 14; case WINDUP_GRAB -> 16; default -> -1; }; }
    private boolean canCharge(LivingEntity target) {
        net.minecraft.world.phys.Vec3 direction = target.position().subtract(owner.position()).multiply(1D, 0D, 1D).normalize();
        if (direction.lengthSqr() < .1D) return false;
        for (int distance = 2; distance <= 13; distance += 2) {
            net.minecraft.core.BlockPos pos = net.minecraft.core.BlockPos.containing(owner.position().add(direction.scale(distance)));
            if (!owner.level().hasChunkAt(pos) || !owner.level().getBlockState(pos).isAir() || !owner.level().getBlockState(pos.above()).isAir() || !owner.level().getBlockState(pos.below()).isSolid()) return false;
        }
        return true;
    }
    private void chargeStep() {
        if (chargeDirection.lengthSqr() < .1D || !(owner.level() instanceof net.minecraft.server.level.ServerLevel server)) return;
        net.minecraft.world.phys.Vec3 step = chargeDirection.scale(1.15D);
        net.minecraft.core.BlockPos next = net.minecraft.core.BlockPos.containing(owner.position().add(step));
        if (!server.hasChunkAt(next) || !server.getBlockState(next.below()).isSolid() || !server.noCollision(owner, owner.getBoundingBox().move(step))) { begin(Move.RECOVERY, 30, 30); return; }
        owner.move(net.minecraft.world.entity.MoverType.SELF, step);
        for (LivingEntity victim : server.getEntitiesOfClass(LivingEntity.class, owner.getBoundingBox().inflate(.5D), this::validTarget)) {
            if (victim.hurt(owner.damageSources().mobAttack(owner), 18F)) victim.knockback(1.2D, -step.x, -step.z);
            begin(Move.RECOVERY, 25, 45);
            break;
        }
    }
    private void pullChainedPlayer() {
        ServerPlayer player = chainedPlayer;
        if (!player.isAlive() || player.isRemoved() || player.level() != owner.level() || player.isCreative()
                || player.isSpectator() || owner.distanceToSqr(player) > 196D || !owner.getSensing().hasLineOfSight(player)
                || chainDestination.isRemoved() || !chainDestination.isAlive()) {
            chainedPlayer = null;
            chainDestination = null;
            return;
        }
        var offset = chainDestination.position().subtract(player.position()).multiply(1D, 0D, 1D);
        double stopDistance = (chainDestination.getBbWidth() + player.getBbWidth()) / 2D + .5D;
        double distance = offset.length();
        if (distance <= stopDistance) return;
        var pull = offset.scale(Math.min(.48D, distance - stopDistance) / distance);
        if (owner.level().noCollision(player, player.getBoundingBox().move(pull))) {
            player.setDeltaMovement(pull.x, player.getDeltaMovement().y, pull.z);
            player.hurtMarked = true;
        }
    }

    private boolean facingTarget(LivingEntity target) {
        net.minecraft.world.phys.Vec3 to=target.position().subtract(owner.position()).multiply(1D,0D,1D);
        return to.lengthSqr()<.01D||net.minecraft.world.phys.Vec3.directionFromRotation(0F,owner.getYRot()).dot(to.normalize())>0D;
    }

    private void pullGrabbedPlayer() {
        ServerPlayer player=chainedPlayer;
        if(player==null)return;
        if(!player.isAlive()||player.isRemoved()||player.level()!=owner.level()||player.isCreative()||player.isSpectator()
                ||player.isBlocking()||owner.distanceToSqr(player)>16D||owner.getTarget()!=player||!owner.getSensing().hasLineOfSight(player)){
            chainedPlayer=null;
            return;
        }
        net.minecraft.world.phys.Vec3 offset=owner.position().subtract(player.position()).multiply(1D,0D,1D);
        double distance=offset.length(),stopDistance=(owner.getBbWidth()+player.getBbWidth())/2D+.35D;
        if(distance<=stopDistance)return;
        net.minecraft.world.phys.Vec3 pull=offset.scale(Math.min(.38D,distance-stopDistance)/distance);
        if(owner.level().noCollision(player,player.getBoundingBox().move(pull))){
            player.setDeltaMovement(pull.x,player.getDeltaMovement().y,pull.z);
            player.hurtMarked=true;
        }
    }

    private void applyHit() {
        if (owner.move() == Move.WINDUP_CHAIN || owner.move() == Move.WINDUP_COINS) {
            LivingEntity distant = owner.getTarget();
            if (!validTarget(distant) || !owner.getSensing().hasLineOfSight(distant) || owner.distanceToSqr(distant) > (owner.move() == Move.WINDUP_CHAIN ? 196D : 144D)) return;
            if (owner.move() == Move.WINDUP_COINS) { distant.hurt(owner.damageSources().mobAttack(owner), 5F); return; }
            boolean chainHit = distant.hurt(owner.damageSources().mobAttack(owner), 6F);
            if (chainHit && distant instanceof ServerPlayer player) {
                chainedPlayer = player;
                chainDestination = owner;
                for (PosadBoss candidate : owner.level().getEntitiesOfClass(PosadBoss.class, owner.getBoundingBox().inflate(16D),
                        boss -> boss.kind() == Kind.BAUK && boss.isAlive() && boss.getTarget() == player)) {
                    if (chainDestination == owner || candidate.distanceToSqr(player) < chainDestination.distanceToSqr(player)) {
                        chainDestination = candidate;
                    }
                }
            }
            return;
        }
        if (owner.kind()==Kind.BAUK && owner.move()==Move.WINDUP_PAW) {
            net.minecraft.world.phys.Vec3 forward=net.minecraft.world.phys.Vec3.directionFromRotation(0F,owner.getYRot()).multiply(1D,0D,1D);
            double minDot=Math.cos(Math.toRadians(55D));
            for(LivingEntity victim:owner.level().getEntitiesOfClass(LivingEntity.class,owner.getBoundingBox().inflate(3.5D),
                    this::validTarget)){
                net.minecraft.world.phys.Vec3 offset=victim.position().subtract(owner.position()).multiply(1D,0D,1D);
                double squared=offset.lengthSqr();
                if(squared>12.25D||Math.abs(victim.getY()-owner.getY())>owner.getBbHeight()||!owner.getSensing().hasLineOfSight(victim)
                        ||squared>.01D&&forward.dot(offset.normalize())<minDot)continue;
                if(victim.hurt(owner.damageSources().mobAttack(owner),12F))victim.knockback(.8D,owner.getX()-victim.getX(),owner.getZ()-victim.getZ());
            }
            return;
        }
        if (owner.move() == Move.WINDUP_GRAB) {
            LivingEntity victim = owner.getTarget();
            if (!validTarget(victim) || owner.distanceToSqr(victim) > 7.84D || !owner.getSensing().hasLineOfSight(victim) || !facingTarget(victim)) return;
            if (victim.hurt(owner.damageSources().mobAttack(owner), 14F)) {
                victim.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 16, 1));
                if(victim instanceof ServerPlayer grabbed)chainedPlayer=grabbed;
            }
            return;
        }
        if (owner.move() == Move.WINDUP_SLAM || owner.move() == Move.WINDUP_ROAR) {
            for (LivingEntity victim : owner.level().getEntitiesOfClass(LivingEntity.class, owner.getBoundingBox().inflate(owner.move() == Move.WINDUP_ROAR ? 6 : 4), this::validTarget)) {
                if (!owner.getSensing().hasLineOfSight(victim)) continue;
                if (owner.move() == Move.WINDUP_SLAM) victim.hurt(owner.damageSources().mobAttack(owner), 10F);
                else victim.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 40, 0));
                victim.knockback(owner.move() == Move.WINDUP_SLAM ? .6D : .5D, owner.getX() - victim.getX(), owner.getZ() - victim.getZ());
            }
            return;
        }
        LivingEntity target = owner.getTarget();
        if (!validTarget(target)) return;
        if (!owner.getSensing().hasLineOfSight(target) || owner.distanceToSqr(target) > 12.25D || !facingTarget(target)) return;
        float damage = owner.kind() == Kind.MYTAR ? 10F : owner.move() == Move.WINDUP_PAW ? 12F : 15F;
        float before = target.getHealth();
        boolean hit = target.hurt(owner.damageSources().mobAttack(owner), damage);
        if (hit && target.getHealth() < before && owner.kind() == Kind.MYTAR && target instanceof ServerPlayer playerTarget && owner.level() instanceof net.minecraft.server.level.ServerLevel server) {
            long now = server.getGameTime();
            if (now >= stealReady.getOrDefault(playerTarget.getUUID(), 0L)) {
                stealReady.put(playerTarget.getUUID(), now + 100);
                int amount = PosadBossLedger.get(server).steal(owner, playerTarget, 1 + owner.getRandom().nextInt(2));
                if (amount > 0) { int restored = Math.min(240 - healedFromCoins, 8 * amount); healedFromCoins += restored; owner.heal(restored); }
            }
        }
    }

    private boolean validTarget(LivingEntity target) {
        return target != null && target.isAlive() && org.slavicmyths.combat.CombatTargeting.canAttack(owner,target,org.slavicmyths.combat.CombatTargeting.Context.ACQUIRE);
    }
    void write(CompoundTag tag){
        tag.putInt("PosadActionTicks", actionTicks);
        tag.putInt("PosadCooldown", cooldown);
        tag.putBoolean("PosadHitDone", connected);
        tag.putInt("PosadSpecialCooldown", specialCooldown);
        tag.putInt("PosadChainCooldown", chainCooldown);
        tag.putInt("PosadCoinsCooldown", coinsCooldown);
        tag.putInt("PosadGrabCooldown", grabCooldown);
        tag.putLong("PosadBellImmunity", bellImmuneUntil);
        tag.putDouble("PosadChargeX", chargeDirection.x);
        tag.putDouble("PosadChargeZ", chargeDirection.z);
        tag.putInt("PosadCoinHeal", healedFromCoins);
    }
    void read(CompoundTag tag){
        actionTicks = Math.max(0, Math.min(80, tag.getInt("PosadActionTicks")));
        cooldown = Math.max(0, Math.min(600, tag.getInt("PosadCooldown")));
        connected = tag.getBoolean("PosadHitDone");
        specialCooldown = Math.max(0, Math.min(600, tag.getInt("PosadSpecialCooldown")));
        chainCooldown = Math.max(0, Math.min(600, tag.getInt("PosadChainCooldown")));
        coinsCooldown = Math.max(0, Math.min(600, tag.getInt("PosadCoinsCooldown")));
        grabCooldown = Math.max(0, Math.min(600, tag.getInt("PosadGrabCooldown")));
        bellImmuneUntil = tag.getLong("PosadBellImmunity");
        chargeDirection = new net.minecraft.world.phys.Vec3(tag.getDouble("PosadChargeX"), 0D, tag.getDouble("PosadChargeZ"));
        healedFromCoins = Math.max(0, Math.min(240, tag.getInt("PosadCoinHeal")));
    }
}
