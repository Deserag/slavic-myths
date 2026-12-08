package org.slavicmyths.entity.registry;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/** Native projectile factories; holders remain at the original registration site. */
public final class ProjectileEntityRegistry {
    private ProjectileEntityRegistry() {}

    public static EntityType<org.slavicmyths.entity.projectile.HotStoneEntity> hotStone() {
        return EntityType.Builder.<org.slavicmyths.entity.projectile.HotStoneEntity>of(org.slavicmyths.entity.projectile.HotStoneEntity::new, MobCategory.MISC).sized(.25F,.25F).clientTrackingRange(4).updateInterval(10).build("slavicmyths:hot_stone");
    }

    public static EntityType<org.slavicmyths.depth.ThrownNet> thrownNet() {
        return EntityType.Builder.<org.slavicmyths.depth.ThrownNet>of(org.slavicmyths.depth.ThrownNet::new,MobCategory.MISC).sized(.3F,.3F).clientTrackingRange(4).updateInterval(5).build("slavicmyths:thrown_net");
    }

    public static EntityType<org.slavicmyths.combat.WeaponProjectile> weaponProjectile() {
        return EntityType.Builder.<org.slavicmyths.combat.WeaponProjectile>of(org.slavicmyths.combat.WeaponProjectile::new,MobCategory.MISC).sized(.25F,.25F).clientTrackingRange(8).updateInterval(1).build("slavicmyths:weapon_projectile");
    }
}
