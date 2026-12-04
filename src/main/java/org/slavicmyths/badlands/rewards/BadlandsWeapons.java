package org.slavicmyths.badlands.rewards;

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
        SWORD("badlands_sword","Малахитовый меч",0,16,1.6F,1400,"Размах"),
        AXE("badlands_axe","Малахитовый топор",0,22,1F,1400,"Тяжёлый удар"),
        SPEAR("badlands_spear","Малахитовое копьё",0,17,1.3F,1400,"Бросок копья"),
        BERDYSH("badlands_berdysh","Малахитовый бердыш",0,20,1.05F,1400,"Широкий размах"),
        MACE("badlands_mace","Малахитовая булава",0,23,.85F,1400,"Удар по земле"),
        SCYTHE("badlands_scythe","Малахитовая коса",0,18,1.25F,1400,"Жатва"),
        BOW("badlands_bow","Малахитовый лук",0,0,0,1400,"Прицельный выстрел"),
        CROSSBOW("badlands_crossbow","Малахитовый самострел",0,0,0,1400,"Тяжёлый болт"),
        HORN("badlands_wind_horn","Рожок буйных ветров",1,22,1.2F,1800,"Глас ветра","Песнь небес"),
        TONGS("badlands_gold_tongs","Златые кузнечные клещи",1,24,1.05F,1900,"Золотой капкан","Золотая жила"),
        HEART("badlands_clay_heart","Сердце живой глины",2,0,0,2400,"Кулак Иванушки","Глиняное погребение","Живая глина","Воплощение Иванушки"),
        GREAT_BOW("badlands_great_bow","Великий лук гиблой земли",2,0,0,2400,"Каменное копьё","Ядовитое жало","Пронзающая смерть","Проклятие Василиска"),
        FURNACE("badlands_aspid_furnace","Горн Аспида",2,0,0,2400,"Раскалённый самородок","Дыхание Аспида","Медная картечь","Пробуждение горнила"),
        GAUNTLETS("badlands_malachite_gauntlets","Малахитовые рукавицы",2,0,0,2400,"Парящие молоты","Магическая кирка","Власть над водой","Власть над огнём"),
        CROWN("badlands_copper_crown","Медный венец",2,0,0,2400,"Рудный залп","Шипы недр","Магнитное притяжение","Призыв малахитовых големов");
        public final String id,name;public final int rank,durability;public final float damage,speed;public final String[] skills;
        Kind(String id,String name,int rank,float damage,float speed,int durability,String... skills){this.id=id;this.name=name;this.rank=rank;this.damage=damage;this.speed=speed;this.durability=durability;this.skills=skills;}
        public boolean bow(){return this==BOW||this==GREAT_BOW;}
        public int slot(WeaponInputHandler.Action action){
            int a=action.id();
            if(this==GREAT_BOW)return switch(a){case 0->1;case 1->0;case 2->2;case 3->3;default->-1;};
            if(rank==2)return a;
            if(this==CROSSBOW||this==BOW)return a==1?0:-1;
            return a==1?0:a==2&&rank==1?1:-1;
        }
        public String key(int slot){return "BadlandsCD_"+id+"_"+slot;}
        public String icon(int slot){return id+"_"+slot;}
        public String keyLabel(int i){if(this==GREAT_BOW)return new String[]{"R","L","S+L","S+R"}[i];return rank==2?new String[]{"L","R","S+L","S+R"}[i]:i==0?"R":"S+L";}
        public Item repair(){return switch(this){case HORN,TONGS->ModItems.AGATE_GOLD_INGOT.get();case HEART,GREAT_BOW,FURNACE->ModItems.JASPER_STEEL_INGOT.get();default->ModItems.MALACHITE_BRONZE_INGOT.get();};}
    }
    private static final EnumMap<Kind,DeferredHolder<Item,Item>> ITEMS=new EnumMap<>(Kind.class);
    public static final DeferredHolder<Item,Item> SPEAR_ARROW=ModItems.ITEMS.register("basilisk_spear_arrow",()->new Item(new Item.Properties().stacksTo(32)));
    static {for(Kind k:Kind.values())ITEMS.put(k,ModItems.ITEMS.register(k.id,()->k.bow()?new Bow(k):k==Kind.CROSSBOW?new Crossbow(k):new Weapon(k)));}
    public static void init(){}
    public static Item item(Kind k){return ITEMS.get(k).get();}
    public static Kind kind(ItemStack s){return s.getItem() instanceof Weapon w?w.kind:s.getItem() instanceof Bow b?b.kind:s.getItem() instanceof Crossbow c?c.kind:null;}
    static Item.Properties props(Kind k){return new Item.Properties().durability(k.durability).rarity(k.rank==2?Rarity.EPIC:k.rank==1?Rarity.RARE:Rarity.UNCOMMON);}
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
                lines.add(Component.translatable(prefix+".heat",s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getInt("BadlandsHeat")));
            }
            default -> {}
        }
    }
    public static int mode(ItemStack s){return Math.clamp(s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getInt("BadlandsBowMode"),0,3);}
    static void mode(ItemStack s,int i){var n=s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();n.putInt("BadlandsBowMode",i);s.set(DataComponents.CUSTOM_DATA,CustomData.of(n));}
    public static boolean crownWorn(LivingEntity e){return top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(e).map(i->i.findCurios(s->s.is(item(Kind.CROWN))).stream().anyMatch(x->"charm".equals(x.slotContext().identifier()))).orElse(false);}
    public static final class Weapon extends Item implements WeaponInputHandler, top.theillusivec4.curios.api.type.capability.ICurioItem {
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
