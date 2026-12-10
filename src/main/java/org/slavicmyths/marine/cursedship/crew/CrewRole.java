package org.slavicmyths.marine.cursedship.crew;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.slavicmyths.registry.ModItems;

public enum CrewRole {
    SWORDSMAN(false,24,2.4), SPEARMAN(false,32,3.2), ARCHER(true,35,18),
    CROSSBOWMAN(true,52,22), GUARD(false,30,2.4), BOATSWAIN(false,42,2.8);
    final boolean ranged;
    final int cooldown;
    final double reach;
    CrewRole(boolean ranged,int cooldown,double reach){this.ranged=ranged;this.cooldown=cooldown;this.reach=reach;}
    private static Item item(String id,Item fallback){
        var key=ResourceLocation.fromNamespaceAndPath("slavicmyths",id);
        return BuiltInRegistries.ITEM.containsKey(key)?BuiltInRegistries.ITEM.get(key):fallback;
    }
    public void equip(Mob mob,boolean perunite) {
        mob.setItemSlot(EquipmentSlot.HEAD,new ItemStack(perunite?ModItems.PERUNITE_HELMET.get():Items.IRON_HELMET));
        mob.setItemSlot(EquipmentSlot.CHEST,new ItemStack(perunite?ModItems.PERUNITE_CHESTPLATE.get():Items.IRON_CHESTPLATE));
        mob.setItemSlot(EquipmentSlot.LEGS,new ItemStack(perunite?ModItems.PERUNITE_LEGGINGS.get():Items.IRON_LEGGINGS));
        mob.setItemSlot(EquipmentSlot.FEET,new ItemStack(perunite?ModItems.PERUNITE_BOOTS.get():Items.IRON_BOOTS));
        Item weapon=switch(this){
            case SWORDSMAN,GUARD -> perunite?ModItems.PERUNITE_SWORD.get():Items.IRON_SWORD;
            case SPEARMAN -> item(perunite?"perunite_spear":"iron_spear",Items.TRIDENT);
            case ARCHER -> Items.BOW;
            case CROSSBOWMAN -> Items.CROSSBOW;
            case BOATSWAIN -> perunite?ModItems.PERUNITE_AXE.get():Items.IRON_AXE;
        };
        mob.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(weapon));
        if(this==GUARD)mob.setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(perunite?ModItems.PERUNITE_SHIELD.get():Items.SHIELD));
        // Encounter-only gear cannot become an unlimited perunite farm.
        for(var slot:EquipmentSlot.values())mob.setDropChance(slot,0F);
    }
}
