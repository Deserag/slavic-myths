package org.slavicmyths.entity.creatures.spirits;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import org.slavicmyths.registry.ModSounds;

/** Authoritative domestic spirit relations, home binding, offerings and blessing persistence. */
final class DomovoyRelations {
    private final DomovoyEntity spirit;
    DomovoyRelations(DomovoyEntity spirit){this.spirit=spirit;}
    boolean hasHome(){return home!=null;}
    void onHurt(DamageSource damage){
        if (!spirit.level().isClientSide && damage.getEntity() instanceof Player) {
            Player player = (Player) damage.getEntity();
            Relation r = relations.computeIfAbsent(player.getUUID(), id -> new Relation());
            r.attacks = Math.min(5, r.attacks + 1);
            r.reputation = Math.max(-100, r.reputation - 10 - r.attacks * 5);
        }
    }
    private final java.util.Map<java.util.UUID, Relation> relations = new java.util.HashMap<>();
    private net.minecraft.core.BlockPos home;
    private java.util.UUID owner;
    private String homeDimension = "";
    private long nextBlessing;
    private static final class Relation {
        int reputation, attacks;
        long nextGift;
    }
    public int reputation(Player player) {
        Relation r = relations.get(player.getUUID());
        return r == null ? 0 : r.reputation;
    }
    public boolean canBind(Player player) {
        return reputation(player) >= 40 && (owner == null || owner.equals(player.getUUID()));
    }
    public void bind(Player player, net.minecraft.core.BlockPos pos) {
        if (spirit.level().isClientSide || !canBind(player)) return;
        owner = player.getUUID(); home = pos.immutable();
        homeDimension = spirit.level().dimension().location().toString();
        spirit.restrictTo(home, 8); spirit.setPersistenceRequired();
        org.slavicmyths.progression.Knowledge.award(player, "bind_hearth");
        player.displayClientMessage(Component.translatable("domovoy.slavicmyths.bound"), true);
    }
    InteractionResult interact(Player player, InteractionHand hand) {
        if (spirit.level().isClientSide) return InteractionResult.SUCCESS;
        org.slavicmyths.progression.Knowledge.award(player, "meet_domovoy");
        net.minecraft.world.item.ItemStack stack = player.getItemInHand(hand);
        net.minecraft.world.item.Item item = stack.getItem();
        boolean food = item == net.minecraft.world.item.Items.BREAD || item == net.minecraft.world.item.Items.MILK_BUCKET
                || item == net.minecraft.world.item.Items.HONEY_BOTTLE || item == net.minecraft.world.item.Items.COOKIE;
        Relation r = relations.computeIfAbsent(player.getUUID(), id -> new Relation());
        String message;
        long now = spirit.level().getGameTime();
        if (food && r.reputation <= -40) {
            message = "refused"; spirit.playSound(ModSounds.DOMOVOY_REFUSE.get(), 0.4F, 1.0F);
        } else if (food && now < r.nextGift) message = "wait";
        else if (food) {
            r.nextGift = now + 1200;
            r.reputation = Math.min(100, r.reputation + (org.slavicmyths.rpg.PathData.has(player,"offering")?12:10));
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
                net.minecraft.world.item.Item container = item == net.minecraft.world.item.Items.MILK_BUCKET ? net.minecraft.world.item.Items.BUCKET
                        : item == net.minecraft.world.item.Items.HONEY_BOTTLE ? net.minecraft.world.item.Items.GLASS_BOTTLE : null;
                if (container != null) {
                    net.minecraft.world.item.ItemStack empty = new net.minecraft.world.item.ItemStack(container);
                    if (!player.getInventory().add(empty)) player.drop(empty, false);
                }
            }
            message = "accepted";
            spirit.playSound(ModSounds.DOMOVOY_THANKS.get(), 0.4F, 1.0F);
            ((net.minecraft.server.level.ServerLevel) spirit.level()).sendParticles(net.minecraft.core.particles.ParticleTypes.HEART,
                    spirit.getX(), spirit.getY() + 1, spirit.getZ(), 3, 0.2, 0.2, 0.2, 0);
            org.slavicmyths.progression.Knowledge.award(player, "offer_domovoy");
            if (r.reputation >= 40) org.slavicmyths.progression.Knowledge.award(player, "friend_domovoy");
        } else {
            message = r.reputation <= -40 ? "hostile" : r.reputation < 0 ? "wary" : r.reputation >= 80 ? "devoted" : r.reputation >= 40 ? "friendly" : "neutral";
            if (stack.isEmpty() && home != null && owner != null && owner.equals(player.getUUID()) && r.reputation >= 80
                    && homeDimension.equals(spirit.level().dimension().location().toString())
                    && now >= nextBlessing && home.distSqr(spirit.blockPosition()) <= 64
                    && spirit.level().hasChunkAt(home) && spirit.level().getBlockState(home).is(org.slavicmyths.registry.ModBlocks.HEARTH.get())) {
                nextBlessing = now + 12000;
                player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.REGENERATION, 100, 0));
                message = "blessing";
            }
        }
        player.displayClientMessage(Component.translatable("domovoy.slavicmyths." + message), true);
        return InteractionResult.sidedSuccess(spirit.level().isClientSide);
    }
    void write(net.minecraft.nbt.CompoundTag tag) {
        net.minecraft.nbt.ListTag entries = new net.minecraft.nbt.ListTag();
        relations.forEach((id, r) -> {
            net.minecraft.nbt.CompoundTag entry = new net.minecraft.nbt.CompoundTag();
            entry.putUUID("Player", id); entry.putInt("Reputation", r.reputation);
            entry.putInt("Attacks", r.attacks); entry.putLong("NextGift", r.nextGift); entries.add(entry);
        });
        tag.put("Relations", entries); tag.putLong("NextBlessing", nextBlessing);
        if (home != null && owner != null) {
            tag.putLong("Home", home.asLong()); tag.putUUID("Owner", owner); tag.putString("HomeDimension", homeDimension);
        }
    }
    void read(net.minecraft.nbt.CompoundTag tag) {
        relations.clear();
        for (net.minecraft.nbt.Tag value : tag.getList("Relations", 10)) {
            net.minecraft.nbt.CompoundTag entry = (net.minecraft.nbt.CompoundTag) value;
            if (!entry.hasUUID("Player")) continue;
            Relation r = new Relation(); r.reputation = Math.max(-100, Math.min(100, entry.getInt("Reputation")));
            r.attacks = Math.max(0, Math.min(5, entry.getInt("Attacks"))); r.nextGift = entry.getLong("NextGift");
            relations.put(entry.getUUID("Player"), r);
        }
        nextBlessing = tag.getLong("NextBlessing"); home = null; owner = null;
        if (tag.contains("Home") && tag.hasUUID("Owner")) {
            home = net.minecraft.core.BlockPos.of(tag.getLong("Home")); owner = tag.getUUID("Owner");
            homeDimension = tag.contains("HomeDimension") ? tag.getString("HomeDimension") : spirit.level().dimension().location().toString();
            if (homeDimension.equals(spirit.level().dimension().location().toString())) spirit.restrictTo(home, 8);
            spirit.setPersistenceRequired();
        }
    }
}
