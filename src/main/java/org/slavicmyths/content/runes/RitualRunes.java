package org.slavicmyths.content.runes;
import org.slavicmyths.content.runes.Runes;
import org.slavicmyths.rpg.*;

import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.core.particles.ParticleTypes;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.combat.CombatTargeting;

@EventBusSubscriber(modid="slavicmyths")
public final class RitualRunes {
    public static final List<String> IDS=List.of("eternal_flame","elemental_union","unyielding");
    private static final Map<String,DeferredHolder<Item,Item>> ITEMS=new LinkedHashMap<>();
    private static final Set<String> MELEE=Set.of("sword","dagger","spear","heavy","whip");
    private static final ResourceLocation MOD=ResourceLocation.fromNamespaceAndPath("slavicmyths","rune_unyielding");
    private record Pending(UUID target,ItemStack weapon,long until){}
    private static final Map<ServerPlayer,Pending> PENDING=new WeakHashMap<>();
    public static void init(){for(String id:IDS)ITEMS.put(id,ModItems.ITEMS.register("rune_"+id,()->new Item(new Item.Properties().rarity(Rarity.EPIC))));}
    public static Item item(String id){return ITEMS.get(id).get();}
    public static boolean rune(String id){return IDS.contains(id);}
    public static boolean supports(ItemStack s,String id){return id.equals("unyielding")?s.getItem() instanceof ArmorItem a&&a.getType()==ArmorItem.Type.CHESTPLATE:rune(id)&&MELEE.contains(Runes.category(s));}
    private static boolean equipped(ItemStack s,String id){return supports(s,id)&&Runes.has(s,id);}
    private static boolean eligible(ServerPlayer p){return p.isAlive()&&!p.isSpectator()&&!p.isCreative()&&!(p instanceof net.neoforged.neoforge.common.util.FakePlayer);}
    private static boolean hostile(ServerPlayer p,LivingEntity t){return t!=p&&t.isAlive()&&!(t instanceof Player)&&p.level()==t.level()&&CombatTargeting.canAttack(p,t)&&CombatTargeting.isHostileTo(p,t)&&!CombatTargeting.sceneProtected(t)&&CombatTargeting.affiliation(t)==null;}
    private static boolean direct(net.minecraft.world.damagesource.DamageSource s,ServerPlayer p){return s.is(DamageTypes.PLAYER_ATTACK)&&s.getEntity()==p&&s.getDirectEntity()==p&&!org.slavicmyths.poloz.PolozRewardEvents.secondary(p);}
    private static long now(ServerPlayer p){return p.serverLevel().getServer().overworld().getGameTime();}
    private static boolean steam(ServerPlayer p,LivingEntity t){var pending=PENDING.get(p);return pending!=null&&pending.weapon()==p.getMainHandItem()&&pending.target().equals(t.getUUID())&&pending.until()>now(p)&&PathData.data(p).getLong("RitualSteamUntil")<=now(p);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void before(LivingDamageEvent.Pre e){
        if(e.getNewDamage()<=0||!(e.getSource().getEntity() instanceof ServerPlayer p)||!eligible(p)||!direct(e.getSource(),p)||!hostile(p,e.getEntity()))return;
        var w=p.getMainHandItem();var t=e.getEntity();
        if(equipped(w,"eternal_flame")&&t.isOnFire())e.setNewDamage(e.getNewDamage()*1.30F);
        if(equipped(w,"elemental_union")&&steam(p,t))e.setNewDamage(e.getNewDamage()+8F);
    }
    @SubscribeEvent public static void after(LivingDamageEvent.Post e){
        if(e.getNewDamage()<=0||!(e.getSource().getEntity() instanceof ServerPlayer p)||!eligible(p)||!direct(e.getSource(),p)||!hostile(p,e.getEntity()))return;
        var w=p.getMainHandItem();var t=e.getEntity();
        if(equipped(w,"eternal_flame"))t.igniteForSeconds(4);
        if(!equipped(w,"elemental_union")||PathData.data(p).getLong("RitualSteamUntil")>now(p))return;
        if(steam(p,t)){
            PENDING.remove(p);PathData.data(p).putLong("RitualSteamUntil",now(p)+160);
            if(!equipped(w,"eternal_flame"))t.clearFire();
            if(CombatTargeting.canControl(p,t)&&!CombatTargeting.controlResistant(t)){t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,60,1),p);t.push(0,.55,0);}
            p.serverLevel().sendParticles(ParticleTypes.CLOUD,t.getX(),t.getY()+.8,t.getZ(),16,.3,.3,.3,.04);
        }else{t.igniteForSeconds(4);PENDING.put(p,new Pending(t.getUUID(),w,now(p)+80));}
    }
    private static void modifier(ServerPlayer p,net.minecraft.core.Holder<Attribute> type,double amount,AttributeModifier.Operation operation,boolean active){
        var a=p.getAttribute(type);if(a==null)return;
        if(active){if(!a.hasModifier(MOD))a.addTransientModifier(new AttributeModifier(MOD,amount,operation));}
        else if(a.hasModifier(MOD))a.removeModifier(MOD);
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p))return;
        boolean active=eligible(p)&&equipped(p.getItemBySlot(EquipmentSlot.CHEST),"unyielding");
        modifier(p,Attributes.MAX_HEALTH,.40,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,active);
        modifier(p,Attributes.ARMOR,8,AttributeModifier.Operation.ADD_VALUE,active);
        modifier(p,Attributes.MOVEMENT_SPEED,-.15,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,active);
        if(p.getHealth()>p.getMaxHealth())p.setHealth(p.getMaxHealth());
        var pending=PENDING.get(p);if(pending!=null&&(!eligible(p)||pending.weapon()!=p.getMainHandItem()||pending.until()<=now(p)||!equipped(p.getMainHandItem(),"elemental_union")))PENDING.remove(p);
    }
    private RitualRunes(){}
}
