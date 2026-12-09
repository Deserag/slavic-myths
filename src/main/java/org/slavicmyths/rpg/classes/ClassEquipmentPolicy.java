package org.slavicmyths.rpg.classes;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Boundary for class effects supplied by equipment; class state and execution own no item rules. */
public final class ClassEquipmentPolicy {
    public static int cooldownDuration(Player player, String id, int ticks) {
        int duration = Math.max(0, org.slavicmyths.content.armor.regional.ClassArmorEvents.cooldown(player, ticks));
        var skill = ClassDefinitions.SKILLS.get(id);
        if (player instanceof ServerPlayer server) {
            var ultimate = ClassUltimates.selected(ClassState.data(player));
            if (skill != null && skill.kind() == ClassDefinitions.Kind.ACTIVE)
                duration = org.slavicmyths.content.accessories.ExchangeAccessories.skillCooldown(
                        server, "class_" + id, (skill.base().equals("vedun")||skill.base().equals(MageClasses.BASE)), duration);
            else if (ultimate != null && ultimate.skill().equals(id))
                duration = org.slavicmyths.content.accessories.ExchangeAccessories.skillCooldown(
                        server, "class_" + id, ultimate.base().equals("vedun"), duration);
        }
        return duration;
    }

    public static int controlDuration(Player player, String id, int ticks) {
        return org.slavicmyths.content.armor.regional.ClassArmorEvents.controlDuration(player, id, ticks);
    }

    public static double wardPower(Player player, String id, double power) {
        return org.slavicmyths.content.armor.regional.ClassArmorEvents.wardPower(player, id, power);
    }

    public static double ambush(ServerPlayer player, net.minecraft.world.entity.LivingEntity target) {
        return org.slavicmyths.content.armor.regional.ClassArmorEvents.ambush(player, target);
    }

    private ClassEquipmentPolicy() {}
}
