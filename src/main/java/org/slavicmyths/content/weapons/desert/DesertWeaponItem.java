package org.slavicmyths.content.weapons.desert;

import org.slavicmyths.content.weapons.MeleeEnchantments;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.core.Holder;
import org.slavicmyths.content.weapons.desert.DesertWeaponSkills;

import java.util.*;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slavicmyths.combat.*;

@EventBusSubscriber(modid="slavicmyths")
public final class DesertWeaponItem extends TieredItem implements WeaponInputHandler {
    public final DesertWeaponSpec spec;
    public DesertWeaponItem(DesertWeaponSpec spec){
        super(Tiers.DIAMOND,new Item.Properties().rarity(Rarity.valueOf(spec.rarity().name()))
                .attributes(org.slavicmyths.combat.MaceItem.attributes(spec.baseDamage,spec.attackSpeed())));this.spec=spec;
    }
    public static boolean isDesertWeapon(String id){return DesertWeaponSpec.byId(id)!=null;}
    public static String cooldownKey(String id,int slot){return DesertWeaponSpec.cooldownKey(id,slot);}
    private static int slot(Action a){return switch(a){case RIGHT_CLICK->1;case SHIFT_RIGHT_CLICK->2;case SHIFT_LEFT_CLICK->3;default->0;};}
    private boolean usesMeleeEnchantments() {
        return switch (spec) {
            case SCORPION_DOUBLE, STINGER_DAGGER, GLASS_BLADE, DUNE_MACE, QUICKSAND_WHIP, FOUR_WINDS, LAMYA_WEAPON, BURIED_HAMMER -> true;
            default -> false;
        };
    }

    @Override public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return (usesMeleeEnchantments() && MeleeEnchantments.supported(enchantment)) || super.supportsEnchantment(stack, enchantment);
    }

    @Override public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
        return (usesMeleeEnchantments() && MeleeEnchantments.primary(enchantment)) || super.isPrimaryItemFor(stack, enchantment);
    }

    @Override public boolean intercepts(Action a){int s=slot(a);return s==1||s==2&&spec.rank!=DesertWeaponSpec.Rank.COMMON||s==3&&spec.rank==DesertWeaponSpec.Rank.LEGENDARY||s==0&&(spec==DesertWeaponSpec.SAND_SLING||spec==DesertWeaponSpec.MIRAGE_BOW);}
    @Override public Component getName(ItemStack s){return Component.translatableWithFallback(getDescriptionId(),switch(spec){
        case SCORPION_DOUBLE->"Двужало скорпиона";
        case STINGER_DAGGER->"Кинжал-жало";
        case SAND_SLING->"Песчаная праща";
        case GLASS_BLADE->"Стеклянный клинок";
        case HALA_STAFF->"Солнечный посох Халы";
        case DUNE_MACE->"Булава барханов";
        case MIRAGE_BOW->"Лук миражей";
        case QUICKSAND_WHIP->"Плеть зыбучих песков";
        case COLONY_SCEPTER->"Скипетр колонии";
        case FOUR_WINDS->"Кулаки четырёх ветров";
        case LAMYA_WEAPON->"Оружие Лами";
        case BURIED_HAMMER->"Молот погребённых";
    });}
    @Override public boolean hurtEnemy(ItemStack stack,LivingEntity target,LivingEntity attacker){if(!attacker.level().isClientSide)stack.hurtAndBreak(1,attacker,EquipmentSlot.MAINHAND);return true;}
    @Override public void appendHoverText(ItemStack stack,TooltipContext c,List<Component> lines,TooltipFlag f){
        String[] labels=switch(spec){
            case SCORPION_DOUBLE->new String[]{"Двойной удар"};
            case STINGER_DAGGER->new String[]{"Метание кинжала"};
            case SAND_SLING->new String[]{"Усиленный камень"};
            case GLASS_BLADE->new String[]{"Режущий выпад"};
            case HALA_STAFF->new String[]{"Солнечный луч","Солнечный взрыв"};
            case DUNE_MACE->new String[]{"Ударная волна","Сокрушительный удар"};
            case MIRAGE_BOW->new String[]{"Три призрачные стрелы","Пробивающая стрела"};
            case QUICKSAND_WHIP->new String[]{"Захват","Круговой удар"};
            case COLONY_SCEPTER->new String[]{"Призыв муравьёв","Нашествие роя","Массовая атака"};
            case FOUR_WINDS->new String[]{"Каменный кулак","Четыре удара","Гигантский кулак"};
            case LAMYA_WEAPON->new String[]{"Огненная волна","Солнечный луч","Песчаный вихрь"};
            case BURIED_HAMMER->new String[]{"Удар по земле","Зыбучие пески","Песчаные столбы"};
        };
        for(int i=0;i<labels.length;i++){if(spec==DesertWeaponSpec.COLONY_SCEPTER&&i==0){lines.add(Component.literal("ПКМ — Призыв 4 муравьёв на 30 сек.; урон каждого: 12 HP, откат 10 сек.").withStyle(ChatFormatting.GOLD));continue;}int hp=i==0?spec.rightDamage:i==1?spec.shiftRightDamage:spec.shiftLeftDamage;String damage=spec==DesertWeaponSpec.SCORPION_DOUBLE?"2 × 13":spec==DesertWeaponSpec.GLASS_BLADE?"22 + 3 × 2":i==1&&(spec==DesertWeaponSpec.FOUR_WINDS||spec==DesertWeaponSpec.BURIED_HAMMER)?"4 × 15":Integer.toString(hp);lines.add(Component.literal(new String[]{"ПКМ","Shift + ПКМ","Shift + ЛКМ"}[i]+" — "+labels[i]+": "+damage+" HP, "+spec.cooldownTicks(i==1,i==2)/20+" сек.").withStyle(ChatFormatting.GOLD));}
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer p))return;
        DesertWeaponSkills.tick(p);
        ItemStack stack=p.getMainHandItem();
        if(stack.getItem() instanceof DesertWeaponItem item)DesertWeaponState.mirror(p,stack,item.spec);
        else if(stack.getItem() instanceof MirageBowItem)DesertWeaponState.mirror(p,stack,DesertWeaponSpec.MIRAGE_BOW);
    }
    @SubscribeEvent public static void logout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent e){DesertWeaponSkills.logout(e.getEntity().getUUID());}
    @Override public void onWeaponAction(ServerPlayer p,ItemStack held,Action action){
        if(!intercepts(action)||!p.isAlive()||p.isSpectator()||p.getMainHandItem()!=held||held.getItem()!=this)return;
        DesertWeaponSkills.execute(p,held,spec,slot(action));
    }
}
