package org.slavicmyths.combat;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slavicmyths.rpg.PathData;
import org.slavicmyths.combat.cooldowns.IndependentCooldownState;

/** Server-owned, per-player and per-action deadlines; the item tag is a HUD mirror only. */
@EventBusSubscriber(modid="slavicmyths")
public final class IndependentWeaponCooldowns {
    // Compatibility aliases: existing weapon code retains the same public API.
    public static final String NEVEYA = IndependentCooldownState.NEVEYA;
    public static final String LOMEYA = IndependentCooldownState.LOMEYA;
    public static final String SPEAR = IndependentCooldownState.SPEAR;
    public static final String AXE = IndependentCooldownState.AXE;
    public static final String MYTAR = IndependentCooldownState.MYTAR;
    public static final String POLOZ = IndependentCooldownState.POLOZ;
    public static final String HARPOON = IndependentCooldownState.HARPOON;
    public static final String SHADOW_KNIFE = IndependentCooldownState.SHADOW_KNIFE;
    public static final String HEALING_STAFF = IndependentCooldownState.HEALING_STAFF;

    public static String key(String weapon, boolean alternate) {
        return IndependentCooldownState.key(weapon, alternate);
    }
    public static boolean ready(ServerPlayer player,String weapon,boolean alternate){
        return PathData.data(player).getLong(key(weapon,alternate))<=player.level().getGameTime();
    }
    public static void start(ServerPlayer player,ItemStack stack,String weapon,boolean alternate,int ticks){
        int duration=org.slavicmyths.content.accessories.ExchangeAccessories.skillCooldown(player,stack,key(weapon,alternate),weapon.equals(HEALING_STAFF)||weapon.equals(IndependentCooldownState.SEVEN_SEAS_CONTROL)||weapon.equals(IndependentCooldownState.HALA_STAFF)||org.slavicmyths.content.runes.Runes.category(stack).equals("staff"),ticks);
        PathData.data(player).putLong(key(weapon,alternate),player.level().getGameTime()+org.slavicmyths.content.armor.end.EndArmorEffects.weaponCooldown(player,duration));
        sync(player,stack,weapon);
    }
    public static long remaining(CompoundTag tag,String weapon,boolean alternate,long now){
        return IndependentCooldownState.remaining(tag, weapon, alternate, now);
    }
    private static void sync(ServerPlayer player,ItemStack stack,String weapon){
        CompoundTag data=stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();
        CompoundTag saved=PathData.data(player);
        boolean changed = mirrorDeadline(saved, data, key(weapon, false));
        // Both keys must be copied even when the first one changed.
        changed |= mirrorDeadline(saved, data, key(weapon, true));
        // Tether cooldown starts on successful impact, not on the throw.
        if(HARPOON.equals(weapon)){
            String key="MarineHarpoonReady";
            long deadline=player.getPersistentData().getLong(key);
            if(data.getLong(key)!=deadline){data.putLong(key,deadline);changed=true;}
            String hitsKey="MarineHarpoonHits";
            int hits=player.getPersistentData().getInt(hitsKey);
            if(data.getInt(hitsKey)!=hits){data.putInt(hitsKey,hits);changed=true;}
        }
        if(changed)stack.set(DataComponents.CUSTOM_DATA,CustomData.of(data));
    }
    private static boolean mirrorDeadline(CompoundTag saved, CompoundTag data, String key) {
        long deadline = saved.getLong(key);
        if (data.getLong(key) == deadline) {
            return false;
        }
        data.putLong(key, deadline);
        return true;
    }

    @SubscribeEvent public static void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer player))return;
        syncHeld(player);
    }
    public static void syncHeld(ServerPlayer player){
        ItemStack stack=player.getMainHandItem();
        var id=BuiltInRegistries.ITEM.getKey(stack.getItem());
        if(!id.getNamespace().equals("slavicmyths"))return;
        if(id.getPath().equals("seven_seas_staff")){
            sync(player,stack,HEALING_STAFF);
            sync(player,stack,IndependentCooldownState.SEVEN_SEAS_CONTROL);
            return;
        }
        String weapon = IndependentCooldownState.heldWeapon(id.getPath());
        if(weapon!=null)sync(player,stack,weapon);
    }
    private IndependentWeaponCooldowns(){}
}
