package org.slavicmyths.content.weapons.nether;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.slavicmyths.rpg.PathData;

/** Stable saved keys and the server-owned player/stack deadline mirror. */
public final class NetherWeaponState {
    public static final String HUD_READY = NetherWeaponSpec.HUD_READY;
    public static final String KNIFE_SKILL = "NetherKnifeSkill";
    public static final String FLAIL_SKILL = "NetherFlailSkill";
    public static final String KNIFE_PROC = "NetherKnifeProc";
    public static final String KNIFE_ARMOR_UNTIL = "NetherKnifeArmorUntil";
    public static final String OSTROGA_PROC = "OstrogaProc";
    public static final String INFERNAL_RAW = "InfernalRaw";
    public static final String INFERNAL_SKILL = "InfernalSkill";
    public static final String INFERNAL_EMPOWERED = "InfernalEmpowered";
    public static final String INFERNAL_HIT_COUNT = "InfernalHitCount";
    private NetherWeaponState() {}
    public static CompoundTag ledger(ServerPlayer player) {
        var root = PathData.data(player);
        if (!root.contains("NetherSkills", 10)) root.put("NetherSkills", new CompoundTag());
        return root.getCompound("NetherSkills");
    }
    public static long readyAt(ServerPlayer player, CompoundTag snapshot, String id) {
        return Math.max(ledger(player).getLong(id), snapshot.getLong(NetherWeaponSpec.stackDeadlineKey(id)));
    }
    public static void mirror(ServerPlayer player, ItemStack stack, String id) {
        var snapshot = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        long deadline = readyAt(player, snapshot, id);
        if (snapshot.getLong(HUD_READY) != deadline) {
            snapshot.putLong(HUD_READY, deadline);
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(snapshot));
        }
    }
}
