package org.slavicmyths.content.accessories;
import org.slavicmyths.content.accessories.*;

import java.util.*;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.content.accessories.FolkAccessoryItem;
import org.slavicmyths.registry.ModItems;

/** Early structure jewelry. One effect per distinct equipped item, never from inventory. */
@EventBusSubscriber(modid="slavicmyths")
public final class EarlyAccessories {
    public record Spec(String id,String slot,boolean uncommon) {}
    public static final List<Spec> SPECS=List.of(
        new Spec("copper_ring","ring",false),
        new Spec("iron_ring","ring",false),
        new Spec("silver_ring","ring",false),
        new Spec("archer_ring","ring",false),
        new Spec("bronze_torc","necklace",false),
        new Spec("amber_beads","necklace",false),
        new Spec("druzhinnik_belt","belt",false),
        new Spec("bandit_belt","belt",false),
        new Spec("fortitude_charm","charm",false),
        new Spec("copper_headband","head",false),
        new Spec("leather_headband","head",false),
        new Spec("blood_sacrifice_ring","ring",true),
        new Spec("seer_headband","head",true),
        new Spec("ratnik_belt","belt",true));
    public static final Map<String,DeferredHolder<Item,Item>> ITEMS=new LinkedHashMap<>();
    private static ResourceLocation key(String id){return ResourceLocation.fromNamespaceAndPath("slavicmyths",id);}
    private static final TagKey<DamageType> MAGIC=TagKey.create(Registries.DAMAGE_TYPE,key("accessory_magic"));
    private static final TagKey<Item> STAFF=TagKey.create(Registries.ITEM,key("rune_staff"));
    private static final TagKey<Item> MELEE=TagKey.create(Registries.ITEM,key("rune_melee_weapons"));
    public static void init(){for(var spec:SPECS)ITEMS.put(spec.id(),ModItems.ITEMS.register(spec.id(),()->new FolkAccessoryItem(new Item.Properties().rarity(spec.uncommon()?Rarity.UNCOMMON:Rarity.COMMON),spec.slot())));}
    public static Item item(String id){return ITEMS.get(id).get();}
    public static boolean wears(LivingEntity p,String id){return !p.isSpectator()&&p.isAlive()&&!FolkAccessoryItem.equipped(p,item(id)).isEmpty();}
    private static int flag(LivingEntity p,String id){return wears(p,id)?1:0;}
    private static void mod(LivingEntity p,Holder<Attribute> attr,String name,double amount,AttributeModifier.Operation op){
        var a=p.getAttribute(attr);if(a==null)return;var id=key("early_"+name);var old=a.getModifier(id);
        if(old!=null&&Double.compare(old.amount(),amount)==0&&amount!=0)return;
        if(old!=null)a.removeModifier(id);
        if(amount!=0)a.addTransientModifier(new AttributeModifier(id,amount,op));
    }
    public static void refresh(ServerPlayer p){
        var add=AttributeModifier.Operation.ADD_VALUE;var mul=AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
        mod(p,Attributes.MAX_HEALTH,"health",2*flag(p,"copper_ring")+2*flag(p,"copper_headband")-4*flag(p,"blood_sacrifice_ring"),add);
        mod(p,Attributes.ARMOR,"armor",2*flag(p,"bronze_torc")+flag(p,"copper_headband"),add);
        mod(p,Attributes.KNOCKBACK_RESISTANCE,"knockback",.2*flag(p,"druzhinnik_belt"),add);
        mod(p,Attributes.MOVEMENT_SPEED,"movement",.1*flag(p,"bandit_belt"),mul);
        mod(p,Attributes.ATTACK_SPEED,"attack_speed",.1*flag(p,"leather_headband"),mul);
        if(p.getHealth()>p.getMaxHealth())p.setHealth(p.getMaxHealth());
        if(!wears(p,"ratnik_belt"))p.getPersistentData().remove("EarlyRatnikUntil");
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event){if(event.getEntity() instanceof ServerPlayer p)refresh(p);}
    public static boolean melee(DamageSource s,ServerPlayer p){
        if(s.getEntity()!=p||s.getDirectEntity()!=p||!s.is(DamageTypes.PLAYER_ATTACK))return false;
        var held=p.getMainHandItem();if(held.isEmpty()||staff(held)||held.getItem() instanceof ProjectileWeaponItem)return false;
        var id=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(held.getItem()).getPath();
        if(id.contains("bow"))return false;
        return held.is(MELEE)||held.getItem() instanceof SwordItem||held.getItem() instanceof AxeItem||held.is(Items.MACE)||org.slavicmyths.registry.ModItemGroup.category(held.getItem())==9;
    }
    private static boolean staff(ItemStack held){
        if(held.isEmpty())return false;
        if(held.is(STAFF)||held.getItem() instanceof org.slavicmyths.combat.CombatStaffItem)return true;
        var id=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(held.getItem()).getPath();
        return id.contains("staff")||id.contains("scepter")||id.contains("sceptre")||id.contains("wand");
    }
    private static boolean arrow(DamageSource s){return s.is(DamageTypeTags.IS_PROJECTILE)&&s.getDirectEntity() instanceof AbstractArrow&&!(s.getDirectEntity() instanceof ThrownTrident)&&!(s.getDirectEntity() instanceof org.slavicmyths.combat.WeaponProjectile);}
    public static boolean magic(DamageSource s){return s.is(MAGIC)||s.getEntity() instanceof ServerPlayer p&&s.getDirectEntity()==p&&s.is(DamageTypes.PLAYER_ATTACK)&&staff(p.getMainHandItem());}
    @SubscribeEvent(priority=EventPriority.NORMAL) public static void damage(LivingIncomingDamageEvent e){
        if(e.getEntity().level().isClientSide||e.getAmount()<=0||e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY))return;
        var s=e.getSource();float n=e.getAmount();
        if(s.getEntity() instanceof ServerPlayer p&&p!=e.getEntity()&&p.isAlive()&&!p.isSpectator()){
            if(melee(s,p)&&wears(p,"iron_ring"))n+=1;
            if(arrow(s)&&wears(p,"archer_ring"))n+=2;
            if(magic(s))n*=1F+.10F*flag(p,"silver_ring")+.15F*flag(p,"seer_headband");
            if(wears(p,"blood_sacrifice_ring"))n*=1.2F;
        }
        if(e.getEntity() instanceof ServerPlayer p){
            if(wears(p,"fortitude_charm"))n*=.95F;
            if(magic(s)&&wears(p,"seer_headband"))n*=.9F;
        }
        e.setAmount(n);
    }
    @SubscribeEvent public static void heal(LivingHealEvent e){if(e.getEntity() instanceof ServerPlayer p&&wears(p,"amber_beads"))e.setAmount(e.getAmount()*1.2F);}
    private static long now(ServerPlayer p){return p.serverLevel().getServer().overworld().getGameTime();}
    public static void blocked(ServerPlayer p){
        if(!wears(p,"ratnik_belt"))return;
        if(now(p)>=org.slavicmyths.rpg.PathData.data(p).getLong("EarlyRatnikReady"))p.getPersistentData().putLong("EarlyRatnikUntil",now(p)+80);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void counter(LivingDamageEvent.Pre e){
        if(e.getNewDamage()<=0||!(e.getSource().getEntity() instanceof ServerPlayer p)||!melee(e.getSource(),p)||!wears(p,"ratnik_belt")||!org.slavicmyths.combat.CombatTargeting.canAttack(p,e.getEntity()))return;
        var n=p.getPersistentData();var data=org.slavicmyths.rpg.PathData.data(p);long t=now(p);
        if(t>=n.getLong("EarlyRatnikUntil")||t<data.getLong("EarlyRatnikReady"))return;
        n.remove("EarlyRatnikUntil");data.putLong("EarlyRatnikReady",t+160);e.setNewDamage(e.getNewDamage()*1.3F);
    }
    private EarlyAccessories(){}
}
