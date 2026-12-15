package org.slavicmyths.entity.boss.nether.posad;

import org.slavicmyths.posad.boss.PosadBossLedger;


import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Initial server-side combat foundation for the two distinct 2.2 roaming bosses.
 * No coin theft, loot or teleports are performed until persistent reward ledgers exist.
 */
public final class PosadBoss extends Monster {
    public enum Kind { MYTAR, BAUK }
    public enum Move { IDLE, WINDUP_BITE, WINDUP_PAW, RECOVERY, RAGE_TRANSITION, WINDUP_SICKLE, WINDUP_SLAM, WINDUP_ROAR, WINDUP_CHARGE, WINDUP_CHAIN, WINDUP_COINS, WINDUP_GRAB }
    private static final EntityDataAccessor<Integer> ACTION = SynchedEntityData.defineId(PosadBoss.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(PosadBoss.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> ENRAGED = SynchedEntityData.defineId(PosadBoss.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> ACTION_REMAINING = SynchedEntityData.defineId(PosadBoss.class, EntityDataSerializers.INT);
    private final Kind kind;
    private final PosadAttackExecution combat=new PosadAttackExecution(this);
    private final ServerBossEvent bar;
    private boolean rewardDropped;
    private boolean naturalEncounter;
    private final java.util.Set<java.util.UUID> participants = new java.util.HashSet<>();
    public PosadBoss(EntityType<? extends PosadBoss> type, Level level, Kind kind) {
        super(type, level);
        this.kind = kind;
        this.bar = new org.slavicmyths.entity.boss.shared.CreatureBossBar(this,Component.translatable(kind == Kind.MYTAR ? "entity.slavicmyths.cursed_mytar" : "entity.slavicmyths.bauk"),org.slavicmyths.entity.boss.shared.BossBarPalette.colorFor(getType(),kind == Kind.MYTAR ? BossEvent.BossBarColor.PURPLE : BossEvent.BossBarColor.RED), BossEvent.BossBarOverlay.PROGRESS);
        this.xpReward = 250;
        setPersistenceRequired();
        setHealth(getMaxHealth());
    }
    public static AttributeSupplier.Builder attributes(Kind kind) {return org.slavicmyths.entity.boss.nether.rules.NetherEntityAttributes.posad(kind);}
    @Override public float getMaxHealth() { return (float) org.slavicmyths.combat.CreatureHealthBalance.uncappedMaximum(getAttribute(Attributes.MAX_HEALTH)); }
    @Override public void onRemovedFromLevel() { bar.removeAllPlayers(); super.onRemovedFromLevel(); }
    public void markNaturalEncounter() { naturalEncounter = true; }
    public void interruptByBell(){combat.interruptByBell();}
    public Kind kind() { return kind; }
    public Move move() { Move[] moves = Move.values(); int index = entityData.get(ACTION); return moves[index >= 0 && index < moves.length ? index : Move.IDLE.ordinal()]; }
    public boolean enraged() { return entityData.get(ENRAGED); }
    public int phase() { return entityData.get(PHASE); }
    public int actionRemaining() { return entityData.get(ACTION_REMAINING); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ACTION, Move.IDLE.ordinal());
        builder.define(PHASE, 1);
        builder.define(ENRAGED, false);
        builder.define(ACTION_REMAINING, 0);
    }
    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 20F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, entity -> entity instanceof Player player && !player.isCreative() && !player.isSpectator()));
    }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public void checkDespawn() {
        if (!level().isClientSide && level().getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL && level() instanceof net.minecraft.server.level.ServerLevel server) {
            PosadBossLedger.get(server).settle(server, getUUID(), false);
            discard();
            return;
        }
        super.checkDespawn();
    }
    @Override public void startSeenByPlayer(ServerPlayer player) { super.startSeenByPlayer(player); bar.addPlayer(player); }
    @Override public void stopSeenByPlayer(ServerPlayer player) { super.stopSeenByPlayer(player); bar.removePlayer(player); }
    @Override protected void customServerAiStep() {
        if (!(level() instanceof net.minecraft.server.level.ServerLevel)) return;
        super.customServerAiStep();
        bar.setProgress(Math.max(0F, Math.min(1F, getHealth() / getMaxHealth())));
        if (kind == Kind.MYTAR && phase() == 1 && getHealth() <= 607.5F) { entityData.set(PHASE, 2); begin(Move.RECOVERY, 35, 35); return; }
        if (kind == Kind.BAUK && !enraged() && getHealth() <= 630F) {
            entityData.set(ENRAGED, true);
            getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(.27D);
            begin(Move.RAGE_TRANSITION, 40, 40);
            return;
        }
        combat.tick();
    }
    private void begin(Move next,int ticks,int after){combat.begin(next,ticks,after);}
    void setMove(Move move){entityData.set(ACTION,move.ordinal());}
    void remaining(int ticks){entityData.set(ACTION_REMAINING,ticks);}
    @Override public void die(DamageSource source) {
        boolean advancementAccepted=!dead&&!rewardDropped&&naturalEncounter;
        if (!level().isClientSide && !rewardDropped && level() instanceof net.minecraft.server.level.ServerLevel server) {
            rewardDropped = true;
            PosadBossLedger ledger = PosadBossLedger.get(server);
            ledger.settle(server, getUUID(), true);
            if (naturalEncounter && source.getEntity() instanceof ServerPlayer killer && !killer.isCreative() && !killer.isSpectator()) participants.add(killer.getUUID());
            if (naturalEncounter) for (java.util.UUID playerId : participants) {
                ServerPlayer winner = server.getServer().getPlayerList().getPlayer(playerId);
                if (winner == null || winner.distanceToSqr(this) > 128D * 128D) continue;
                if (kind == Kind.MYTAR) {
                    spawnAtLocation(new net.minecraft.world.item.ItemStack(org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.item("unpaid_debt")));
                    spawnAtLocation(ledger.mint(org.slavicmyths.registry.ModItems.MYTAR_SEAL.get(), getUUID(), playerId));
                    spawnAtLocation(new net.minecraft.world.item.ItemStack(org.slavicmyths.registry.ModItems.MYTAR_CHAIN.get()));
                    if (ledger.sickle(winner, random)) spawnAtLocation(new net.minecraft.world.item.ItemStack(org.slavicmyths.registry.ModItems.MYTAR_SICKLE.get()));
                    if (random.nextFloat() < .15F) spawnAtLocation(new net.minecraft.world.item.ItemStack(org.slavicmyths.registry.ModItems.MYTAR_PURSE.get()));
                } else {
                    spawnAtLocation(new net.minecraft.world.item.ItemStack(org.slavicmyths.content.runes.netherboss.NetherProgressionRunes.item("beast_hunger")));
                    spawnAtLocation(ledger.mint(org.slavicmyths.registry.ModItems.BAUK_FANG.get(), getUUID(), playerId));
                    spawnAtLocation(new net.minecraft.world.item.ItemStack(org.slavicmyths.registry.ModItems.BAUK_HIDE.get()));
                    spawnAtLocation(new net.minecraft.world.item.ItemStack(org.slavicmyths.registry.ModItems.BAUK_WOOL.get()));
                    spawnAtLocation(new net.minecraft.world.item.ItemStack(org.slavicmyths.registry.ModItems.BAUK_CLAW.get(), 2));
                    spawnAtLocation(new net.minecraft.world.item.ItemStack(org.slavicmyths.registry.ModItems.BAUK_HEAD_ITEM.get()));
                }
            }
        }
        super.die(source);
        if(advancementAccepted&&dead)org.slavicmyths.content.runes.SoulRewards.nativeDeath(this,source,4,false);
        if(advancementAccepted&&dead&&level() instanceof net.minecraft.server.level.ServerLevel world&&org.slavicmyths.progression.AdvancementMilestones.combatDeath(source)&&source.getEntity() instanceof ServerPlayer killer&&org.slavicmyths.progression.AdvancementMilestones.eligible(killer))for(var id:participants){var winner=world.getServer().getPlayerList().getPlayer(id);if(winner!=null&&winner.serverLevel()==world&&winner.distanceToSqr(this)<=128D*128D)org.slavicmyths.progression.RegionalAdvancements.complete(winner,kind==Kind.MYTAR?"cursed_mytar":"bauk");}
    }
    @Override public boolean hurt(DamageSource source, float damage) { boolean accepted = super.hurt(source, damage); if (accepted && naturalEncounter && source.getEntity() instanceof ServerPlayer player && !player.isCreative() && !player.isSpectator()) participants.add(player.getUUID()); return accepted; }
    @Override public boolean fireImmune() { return true; }
    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("PosadAction", entityData.get(ACTION));
        tag.putInt("PosadPhase", phase());
        tag.putBoolean("PosadEnraged", enraged());
        combat.write(tag);
        tag.putBoolean("PosadRewardDropped", rewardDropped);
        tag.putBoolean("PosadNatural", naturalEncounter);
        net.minecraft.nbt.ListTag players = new net.minecraft.nbt.ListTag();
        for (java.util.UUID id : participants) { CompoundTag row = new CompoundTag(); row.putUUID("Player", id); players.add(row); }
        tag.put("PosadParticipants", players);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(ACTION, Math.max(0, Math.min(Move.values().length - 1, tag.getInt("PosadAction"))));
        entityData.set(PHASE, kind == Kind.MYTAR && tag.getInt("PosadPhase") >= 2 ? 2 : 1);
        combat.read(tag);
        rewardDropped = tag.getBoolean("PosadRewardDropped");
        naturalEncounter = tag.getBoolean("PosadNatural");
        participants.clear();
        for (net.minecraft.nbt.Tag raw : tag.getList("PosadParticipants", 10)) { CompoundTag row = (CompoundTag) raw; if (row.hasUUID("Player")) participants.add(row.getUUID("Player")); }
        entityData.set(ENRAGED, kind == Kind.BAUK && tag.getBoolean("PosadEnraged"));
        if (enraged()) getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(.27D);
    }
}
