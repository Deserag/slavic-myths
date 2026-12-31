package org.slavicmyths.content.weapons.end;

import org.slavicmyths.content.weapons.MeleeEnchantments;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.core.Holder;
import java.util.*;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.combat.MaceItem;
import org.slavicmyths.combat.WeaponInputHandler;

public final class EndWeapons {
    private static final Map<EndWeaponSpec,DeferredHolder<Item,Item>> ITEMS=new EnumMap<>(EndWeaponSpec.class);
    private static final Map<String,DeferredHolder<Item,Item>> MATERIALS=new LinkedHashMap<>();
    static {
        for(var spec:EndWeaponSpec.values())ITEMS.put(spec,ModItems.ITEMS.register(spec.id,()->new Relic(spec)));
        for(String id:List.of("end_watcher_prism","end_dream_page","end_dragon_bone","end_whale_resonance","end_star_core","end_oblivion_seal"))MATERIALS.put(id,ModItems.ITEMS.register(id,()->new Item(new Item.Properties().rarity(Rarity.RARE))));
    }
    public static void init(){}
    public static Item item(EndWeaponSpec spec){return ITEMS.get(spec).get();}
    public static Item material(String id){return MATERIALS.get(id).get();}
    public static EndWeaponSpec spec(ItemStack stack){return stack.getItem() instanceof Relic relic?relic.spec:null;}
    private static Item.Properties properties(EndWeaponSpec spec){
        var p=new Item.Properties().rarity(Rarity.EPIC);
        return spec.support()?p.stacksTo(1):p.durability(spec.durability).attributes(MaceItem.attributes(spec.damage,spec.speed));
    }
    public static final class Relic extends Item implements WeaponInputHandler {
        final EndWeaponSpec spec;
        Relic(EndWeaponSpec spec){super(properties(spec));this.spec=spec;}
        private boolean usesMeleeEnchantments() {
            return spec == EndWeaponSpec.KLADENETS;
        }

        @Override public int getEnchantmentValue() {
            return usesMeleeEnchantments()?18:super.getEnchantmentValue();
        }

        @Override public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
            return (usesMeleeEnchantments() && MeleeEnchantments.supported(enchantment)) || super.supportsEnchantment(stack, enchantment);
        }

        @Override public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
            return (usesMeleeEnchantments() && MeleeEnchantments.primary(enchantment)) || super.isPrimaryItemFor(stack, enchantment);
        }

        @Override public Component getName(ItemStack stack){return Component.translatable(getDescriptionId()).withStyle(ChatFormatting.GOLD);}
        @Override public boolean intercepts(Action action){return spec.intercepts(action);}
        @Override public void onWeaponAction(ServerPlayer p,ItemStack held,Action action){EndWeaponSkills.cast(p,held,spec,action);}
        @Override public boolean hurtEnemy(ItemStack stack,LivingEntity target,LivingEntity attacker){
            if(!attacker.level().isClientSide&&stack.isDamageableItem())stack.hurtAndBreak(1,attacker,EquipmentSlot.MAINHAND);
            return true;
        }
        @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag f){
            super.appendHoverText(s,c,lines,f);
            for(var a:Action.values())if(spec.intercepts(a))lines.add(Component.literal(a.spec().tooltipLabel+" — ").append(Component.translatable(spec.translation(a))).withStyle(ChatFormatting.AQUA));
        }
    }
    private EndWeapons(){}
}
