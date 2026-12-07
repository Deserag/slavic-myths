package org.slavicmyths.content.weapons.desert;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.slavicmyths.rpg.PathData;

/** Existing player-ledger to held-stack cooldown protocol, with no writes when unchanged. */
public final class DesertWeaponState {
    private DesertWeaponState() {}
    public static void mirror(ServerPlayer p, ItemStack stack, DesertWeaponSpec spec) {
        var n=stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();var saved=PathData.data(p);boolean changed=false;
        for(int i=spec==DesertWeaponSpec.SAND_SLING?0:1;i<=3;i++){String k=DesertWeaponSpec.cooldownKey(spec.id,i);long d=saved.getLong(k);if(n.getLong(k)!=d){n.putLong(k,d);changed=true;}}
        if(changed)stack.set(DataComponents.CUSTOM_DATA,CustomData.of(n));
    }
}
