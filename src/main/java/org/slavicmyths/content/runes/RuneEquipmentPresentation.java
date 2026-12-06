package org.slavicmyths.content.runes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import static org.slavicmyths.content.runes.RuneItemQueries.armorCount;
import static org.slavicmyths.content.runes.RuneItemQueries.count;

/** Read-only equipped-rune tooltip calculation; no server effects or mutable runtime context. */
public final class RuneEquipmentPresentation {
public static java.util.List<net.minecraft.network.chat.Component> equippedTooltip(LivingEntity e){var out=new java.util.ArrayList<net.minecraft.network.chat.Component>();int res=armorCount(e,"resilience"),fort=armorCount(e,"fortitude"),fire=armorCount(e,"heat");
        if(res+fort+fire==0)return out;out.add(net.minecraft.network.chat.Component.translatable("rune2.slavicmyths.equipped"));
        if(res+fort>0)out.add(net.minecraft.network.chat.Component.translatable("rune2.slavicmyths.toughness",RuneBalance.format(RuneBalance.toughness(res,fort))));
        if(fort>0)out.add(net.minecraft.network.chat.Component.translatable("rune2.slavicmyths.kb",RuneBalance.format(100*RuneBalance.bonus(RuneBalance.FORT_KB,fort,RuneBalance.KB_CAP))));
        if(fire>0)out.add(net.minecraft.network.chat.Component.translatable("rune2.slavicmyths.fire_defense",RuneBalance.format(100*RuneBalance.bonus(RuneBalance.FIRE_REDUCTION,fire,RuneBalance.FIRE_CAP))));
        ItemStack boots=e.getItemBySlot(EquipmentSlot.FEET);double move=RuneBalance.movement(count(boots,"speed"),count(boots,"wind"),fort);if(move!=0)out.add(net.minecraft.network.chat.Component.translatable("rune2.slavicmyths.equipped_movement",RuneBalance.format(move*100)));return out;
    }
 private RuneEquipmentPresentation() {}
}
