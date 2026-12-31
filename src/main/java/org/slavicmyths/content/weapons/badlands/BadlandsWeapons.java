package org.slavicmyths.content.weapons.badlands;


import org.slavicmyths.content.weapons.MeleeEnchantments;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.core.Holder;
import java.util.*;
import net.minecraft.network.chat.Component;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.combat.*;
import org.slavicmyths.registry.ModItems;

public final class BadlandsWeapons {
    public enum Kind {
        SWORD(org.slavicmyths.content.weapons.badlands.BadlandsWeaponSpec.SWORD),
        AXE(org.slavicmyths.content.weapons.badlands.BadlandsWeaponSpec.AXE),
        SPEAR(org.slavicmyths.content.weapons.badlands.BadlandsWeaponSpec.SPEAR),
        BERDYSH(org.slavicmyths.content.weapons.badlands.BadlandsWeaponSpec.BERDYSH),
        MACE(org.slavicmyths.content.weapons.badlands.BadlandsWeaponSpec.MACE),
        SCYTHE(org.slavicmyths.content.weapons.badlands.BadlandsWeaponSpec.SCYTHE),
        BOW(org.slavicmyths.content.weapons.badlands.BadlandsWeaponSpec.BOW),
        CROSSBOW(org.slavicmyths.content.weapons.badlands.BadlandsWeaponSpec.CROSSBOW),
        HORN(org.slavicmyths.content.weapons.badlands.BadlandsWeaponSpec.HORN),
        TONGS(org.slavicmyths.content.weapons.badlands.BadlandsWeaponSpec.TONGS),
        HEART(org.slavicmyths.content.weapons.badlands.BadlandsWeaponSpec.HEART),
        GREAT_BOW(org.slavicmyths.content.weapons.badlands.BadlandsWeaponSpec.GREAT_BOW),
        FURNACE(org.slavicmyths.content.weapons.badlands.BadlandsWeaponSpec.FURNACE),
        GAUNTLETS(org.slavicmyths.content.weapons.badlands.BadlandsWeaponSpec.GAUNTLETS),
        CROWN(org.slavicmyths.content.weapons.badlands.BadlandsWeaponSpec.CROWN);
        public final org.slavicmyths.content.weapons.badlands.BadlandsWeaponSpec spec;
        public final String id,name;
        public final int rank,durability;
        public final float damage,speed;
        public final String[] skills;
        Kind(org.slavicmyths.content.weapons.badlands.BadlandsWeaponSpec spec) {
            this.spec=spec;id=spec.id;name=spec.name;rank=spec.rank;durability=spec.durability;
            damage=spec.damage;speed=spec.speed;skills=spec.skills.toArray(String[]::new);
        }
        public boolean bow(){return spec.bow();}
        public int slot(WeaponInputHandler.Action action){return spec.slot(action.spec());}
        public String key(int slot){return spec.key(slot);}
        public String icon(int slot){return spec.icon(slot);}
        public String keyLabel(int slot){return spec.keyLabel(slot);}
        public Item repair(){return switch(this){case HORN,TONGS->ModItems.AGATE_GOLD_INGOT.get();case HEART,GREAT_BOW,FURNACE->ModItems.JASPER_STEEL_INGOT.get();default->ModItems.MALACHITE_BRONZE_INGOT.get();};}
    }
    private static final EnumMap<Kind,DeferredHolder<Item,Item>> ITEMS=new EnumMap<>(Kind.class);
    public static final DeferredHolder<Item,Item> SPEAR_ARROW=ModItems.ITEMS.register("basilisk_spear_arrow",()->new Item(new Item.Properties().stacksTo(32)));
    static {for(Kind k:Kind.values())ITEMS.put(k,ModItems.ITEMS.register(k.id,()->k.bow()?new Bow(k):k==Kind.CROSSBOW?new Crossbow(k):new Weapon(k)));}
    public static void init(){}
    public static Item item(Kind k){return ITEMS.get(k).get();}
    public static Kind kind(ItemStack s){return s.getItem() instanceof Weapon w?w.kind:s.getItem() instanceof Bow b?b.kind:s.getItem() instanceof Crossbow c?c.kind:null;}
    static Item.Properties props(Kind k){return new Item.Properties().durability(k.durability).rarity(Rarity.valueOf(k.spec.rarity().name()));}
    static void tips(Kind k,ItemStack s,List<Component> lines){
        String prefix="tooltip.slavicmyths.badlands."+k.id;
        for(int i=0;i<k.skills.length;i++){
            int ticks=BadlandsCombat.cooldown(k,i);
            lines.add(Component.translatable(prefix+"."+i,ticks%20==0?Integer.toString(ticks/20):Double.toString(ticks/20.0)));
        }
        switch(k){
            case HORN,TONGS,HEART,GAUNTLETS,CROWN -> lines.add(Component.translatable(prefix+".passive"));
            case GREAT_BOW -> {
                lines.add(Component.translatable(prefix+".passive"));
                lines.add(Component.translatable(prefix+".mode",Component.translatable(prefix+".mode."+mode(s))));
            }
            case FURNACE -> {
                lines.add(Component.translatable(prefix+".passive"));
                lines.add(Component.translatable(prefix+".heat",s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getInt(BadlandsWeaponState.HEAT)));
            }
            default -> {}
        }
    }
    public static int mode(ItemStack s){return Math.clamp(s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getInt(BadlandsWeaponState.BOW_MODE),0,3);}
    static void mode(ItemStack s,int i){var n=s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();n.putInt(BadlandsWeaponState.BOW_MODE,i);s.set(DataComponents.CUSTOM_DATA,CustomData.of(n));}
    public static boolean crownWorn(LivingEntity e){return top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(e).map(i->i.findCurios(s->s.is(item(Kind.CROWN))).stream().anyMatch(x->"charm".equals(x.slotContext().identifier()))).orElse(false);}
    public static final class Weapon extends Item implements WeaponInputHandler, top.theillusivec4.curios.api.type.capability.ICurioItem {
        private boolean usesMeleeEnchantments() {
            return switch (kind) {
                case SWORD, AXE, SPEAR, BERDYSH, MACE, SCYTHE -> true;
                default -> false;
            };
        }

        @Override public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
            return (usesMeleeEnchantments() && MeleeEnchantments.supported(enchantment)) || super.supportsEnchantment(stack, enchantment);
        }

        @Override public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
            return (usesMeleeEnchantments() && MeleeEnchantments.primary(enchantment)) || super.isPrimaryItemFor(stack, enchantment);
        }

        @Override public boolean canEquip(top.theillusivec4.curios.api.SlotContext c,ItemStack s){return kind==Kind.CROWN&&"charm".equals(c.identifier());}
        final Kind kind;
        Weapon(Kind k){super(props(k).attributes(org.slavicmyths.combat.MaceItem.attributes(k.damage,k.speed>0?k.speed:1)));kind=k;}
        @Override public boolean isValidRepairItem(ItemStack s,ItemStack repair){return repair.is(kind.repair());}
        @Override public int getEnchantmentValue(){return 18;}
        @Override public boolean isEnchantable(ItemStack s){return true;}
        @Override public boolean intercepts(Action a){return kind.slot(a)>=0;}
        @Override public void onWeaponAction(ServerPlayer p,ItemStack s,Action a){BadlandsCombat.use(p,s,kind,a);}
        @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> l,TooltipFlag f){tips(kind,s,l);}
        @Override public boolean hurtEnemy(ItemStack s,LivingEntity t,LivingEntity a){if(a instanceof ServerPlayer p){if(kind==Kind.TONGS)BadlandsCombat.armorWear(p,t);s.hurtAndBreak(1,p,EquipmentSlot.MAINHAND);}return true;}
    }
    public static final class Bow extends BowItem implements WeaponInputHandler {
        final Kind kind;
        Bow(Kind k){super(props(k));kind=k;}
        @Override public boolean isValidRepairItem(ItemStack s,ItemStack repair){return repair.is(kind.repair());}
        @Override public boolean intercepts(Action a){return kind==Kind.GREAT_BOW&&a!=Action.RIGHT_CLICK;}
        @Override public void onWeaponAction(ServerPlayer p,ItemStack s,Action a){
            if(kind!=Kind.GREAT_BOW||p.getMainHandItem()!=s||!p.isAlive()||p.isSpectator()||p.isUsingItem()||p.isShiftKeyDown()!=(a.id()>=2))return;
            int slot=kind.slot(a);if(slot<1||!BadlandsCombat.ready(p,kind,slot))return;mode(s,mode(s)==slot?0:slot);p.displayClientMessage(Component.translatable("tooltip.slavicmyths.badlands."+kind.id+".mode."+mode(s)),true);
        }
        @Override public InteractionResultHolder<ItemStack> use(Level w,Player p,InteractionHand h){
            if(kind!=Kind.GREAT_BOW)return super.use(w,p,h);
            var s=p.getItemInHand(h);if(h!=InteractionHand.MAIN_HAND)return InteractionResultHolder.fail(s);if(!p.hasInfiniteMaterials()&&BadlandsCombat.ammo(p,SPEAR_ARROW.get()).isEmpty())return InteractionResultHolder.fail(s);
            p.startUsingItem(h);return InteractionResultHolder.consume(s);
        }
        @Override public void releaseUsing(ItemStack s,Level w,LivingEntity user,int left){
            if(kind!=Kind.GREAT_BOW){super.releaseUsing(s,w,user,left);return;}
            if(user instanceof ServerPlayer p)BadlandsCombat.bowRelease(p,s,getUseDuration(s,user)-left);
        }
        @Override public net.minecraft.world.entity.projectile.AbstractArrow customArrow(net.minecraft.world.entity.projectile.AbstractArrow arrow,ItemStack projectile,ItemStack weapon){
            if(kind==Kind.BOW){arrow.setBaseDamage(arrow.getBaseDamage()+3);arrow.setCritArrow(false);}return arrow;
        }
        @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> l,TooltipFlag f){tips(kind,s,l);}
    }
    public static final class Crossbow extends CrossbowItem {
        final Kind kind;Crossbow(Kind k){super(props(k));kind=k;}
        @Override protected void shootProjectile(LivingEntity owner,net.minecraft.world.entity.projectile.Projectile shot,int index,float velocity,float inaccuracy,float angle,LivingEntity target){
            super.shootProjectile(owner,shot,index,velocity,inaccuracy,angle,target);
            if(!owner.level().isClientSide&&shot instanceof net.minecraft.world.entity.projectile.AbstractArrow arrow)arrow.setBaseDamage(arrow.getBaseDamage()+3);
        }
        @Override public boolean isValidRepairItem(ItemStack s,ItemStack repair){return repair.is(kind.repair());}
        @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> l,TooltipFlag f){tips(kind,s,l);}
    }
    private BadlandsWeapons(){}
}
