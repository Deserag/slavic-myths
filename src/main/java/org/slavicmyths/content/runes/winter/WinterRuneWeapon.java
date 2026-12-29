package org.slavicmyths.content.runes.winter;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import org.slavicmyths.combat.WeaponProjectile;
import org.slavicmyths.content.accessories.ExchangeAccessories;
import org.slavicmyths.entity.boss.winter.morozko.FrostShard;
import org.slavicmyths.item.ItemState;

/** Projectile hits must never inherit an item equipped during flight. */
final class WinterRuneWeapon {
    static ItemStack resolve(LivingEntity attacker, Entity direct) {
        if (!(direct instanceof Projectile projectile)) return attacker.getMainHandItem();
        if (projectile.getOwner() != attacker || ExchangeAccessories.reflected(projectile)) return ItemStack.EMPTY;
        if (projectile instanceof FrostShard shard && attacker instanceof ServerPlayer player)
            return shard.launchWeapon(player);
        if (projectile instanceof WeaponProjectile thrown) return thrown.getPickupItemStackOrigin();
        if (projectile instanceof AbstractArrow arrow) {
            var data = arrow.getPersistentData();
            if (data.contains("SlavicBow"))
                return ItemState.snapshot(attacker.registryAccess(), data.getCompound("SlavicBow"));
            var weapon = arrow.getWeaponItem();
            if (weapon != null && !weapon.isEmpty()) return weapon;
            if (arrow instanceof ThrownTrident) return arrow.getPickupItemStackOrigin();
        }
        return ItemStack.EMPTY;
    }

    private WinterRuneWeapon() {}
}
