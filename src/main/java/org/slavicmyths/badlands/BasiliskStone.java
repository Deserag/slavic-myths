package org.slavicmyths.badlands;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.player.*;

/** Compatibility facade for existing item and bootstrap consumers. */
public final class BasiliskStone {
    private BasiliskStone() {}

    public static double amount(ServerPlayer p) { return org.slavicmyths.entity.boss.badlands.effect.BasiliskStone.amount(p); }
    public static boolean canReceiveGaze(ServerPlayer p, Vec3 o, boolean ultimate) { return org.slavicmyths.entity.boss.badlands.effect.BasiliskStone.canReceiveGaze(p, o, ultimate); }
    public static void expose(ServerPlayer p, double gain) { org.slavicmyths.entity.boss.badlands.effect.BasiliskStone.expose(p, gain); }
    public static void antidote(ServerPlayer p) { org.slavicmyths.entity.boss.badlands.effect.BasiliskStone.antidote(p); }
    public static boolean frozen(ServerPlayer p) { return org.slavicmyths.entity.boss.badlands.effect.BasiliskStone.frozen(p); }
    public static void tick(PlayerTickEvent.Post e) { org.slavicmyths.entity.boss.badlands.effect.BasiliskStone.tick(e); }
    public static void jump(LivingEvent.LivingJumpEvent e) { org.slavicmyths.entity.boss.badlands.effect.BasiliskStone.jump(e); }
    public static void attack(AttackEntityEvent e) { org.slavicmyths.entity.boss.badlands.effect.BasiliskStone.attack(e); }
    public static void item(PlayerInteractEvent.RightClickItem e) { org.slavicmyths.entity.boss.badlands.effect.BasiliskStone.item(e); }
    public static void block(PlayerInteractEvent.RightClickBlock e) { org.slavicmyths.entity.boss.badlands.effect.BasiliskStone.block(e); }
    public static void leftBlock(PlayerInteractEvent.LeftClickBlock e) { org.slavicmyths.entity.boss.badlands.effect.BasiliskStone.leftBlock(e); }
    public static void rescue(PlayerInteractEvent.EntityInteract e) { org.slavicmyths.entity.boss.badlands.effect.BasiliskStone.rescue(e); }
    public static void requestRescue(ServerPlayer r, ServerPlayer p) { org.slavicmyths.entity.boss.badlands.effect.BasiliskStone.requestRescue(r, p); }
}
