package org.slavicmyths.content.accessories.savanna;
import org.slavicmyths.savanna.*;
import java.util.*;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.content.accessories.FolkAccessoryItem;
import org.slavicmyths.registry.*;
import org.slavicmyths.rpg.PathData;
import org.slavicmyths.rpg.classes.ClassControl;

@EventBusSubscriber(modid="slavicmyths")
public final class RegionalSavannaAccessories {
    public record Spec(String id,String slot,Rarity rarity){}
    public static final List<Spec> SPECS=List.of(
        new Spec("steppe_wind_headband","head",Rarity.UNCOMMON),
        new Spec("saiga_belt","belt",Rarity.UNCOMMON),
        new Spec("swift_strike_ring","ring",Rarity.UNCOMMON),
        new Spec("steppe_eagle_feather","charm",Rarity.UNCOMMON),
        new Spec("predator_necklace","necklace",Rarity.UNCOMMON),
        new Spec("persian_leopard_ring","ring",Rarity.RARE),
        new Spec("polkan_belt","belt",Rarity.RARE),
        new Spec("black_hyena_necklace","necklace",Rarity.RARE),
        new Spec("recklessness_headband","head",Rarity.RARE),
        new Spec("broken_chains_charm","charm",Rarity.RARE),
        new Spec("reckless_warrior_crown","head",Rarity.EPIC),
        new Spec("thousand_strikes_ring","ring",Rarity.EPIC),
        new Spec("fragile_might_necklace","necklace",Rarity.EPIC),
        new Spec("elusive_shadow_charm","charm",Rarity.EPIC));
    private static final Map<String,DeferredHolder<Item,Item>> ITEMS=new LinkedHashMap<>();
    private static final Map<String,String> TROPHIES=Map.of("polkan","polkan_belt","black_hyena","black_hyena_necklace","skarapeya","broken_chains_charm","tugarin_zmey","reckless_warrior_crown","div","elusive_shadow_charm");
    private static final String P="RegionalSavanna";
    // Technical tuning where the original design provided no numeric value.
    public static final int POLKAN_RAMP=60;
    public static final double POLKAN_MAX_SPEED=.30,CROWN_MAX_DAMAGE=.60,CROWN_MAX_ATTACK=.40,CROWN_MAX_SPEED=.30,SHADOW_SLOW=.20;
    private static final Set<String> SECONDARY=Set.of("rune_echo","rune_execute","reward_reflection","thorns","on_fire","cut","rare_bleeding","wolf_cut","poison","indrik_poison","skarapeya_poison","skarapeya_black_blood","desert_poison","winter_frostbite","desert_infected_wound","desert_sun_burn","desert_sand_vortex","solar_burn");
    public static void init(){for(var spec:SPECS)ITEMS.put(spec.id(),ModItems.ITEMS.register(spec.id(),()->new FolkAccessoryItem(new Item.Properties().rarity(spec.rarity()),spec.slot())));}
    public static Item item(String id){return ITEMS.get(id).get();}
    public static boolean wears(LivingEntity e,String id){return e!=null&&e.isAlive()&&!e.isSpectator()&&!FolkAccessoryItem.equipped(e,item(id)).isEmpty();}
    private static boolean eligible(ServerPlayer p){return p.isAlive()&&!p.isSpectator()&&!p.isCreative()&&!(p instanceof net.neoforged.neoforge.common.util.FakePlayer);}
    private static long now(ServerPlayer p){return p.serverLevel().getServer().overworld().getGameTime();}
    private static CompoundTag state(ServerPlayer p){var root=PathData.data(p);if(!root.contains(P,10))root.put(P,new CompoundTag());return root.getCompound(P);}
    private static CompoundTag temp(ServerPlayer p){return p.getPersistentData();}
    private static boolean active(ServerPlayer p,String id){return state(p).getLong(id)>now(p);}
    private static boolean shadow(ServerPlayer p){return wears(p,"elusive_shadow_charm")&&active(p,"ShadowUntil");}
    private static boolean chains(ServerPlayer p){return wears(p,"broken_chains_charm")&&active(p,"ChainsUntil");}
    private static int flag(ServerPlayer p,String id){return wears(p,id)?1:0;}
    private static boolean valid(ServerPlayer p,LivingEntity t){return eligible(p)&&p!=t&&t.isAlive()&&p.level()==t.level()&&CombatTargeting.canAttack(p,t)&&!CombatTargeting.sceneProtected(t);}
    private static boolean hostile(ServerPlayer p,LivingEntity t){return eligible(p)&&p!=t&&p.level()==t.level()&&!CombatTargeting.sceneProtected(t)&&CombatTargeting.affiliation(t)==null&&(t instanceof Enemy||CombatTargeting.isHostileTo(p,t));}
    private static String type(DamageSource s){return s.typeHolder().unwrapKey().map(k->k.location().getPath()).orElse(s.getMsgId());}
    public static boolean direct(DamageSource s){return s.getEntity() instanceof LivingEntity&&s.getDirectEntity()!=null&&!SECONDARY.contains(type(s))&&!s.is(DamageTypeTags.BYPASSES_INVULNERABILITY)&&(s.getDirectEntity()==s.getEntity()||s.getDirectEntity() instanceof Projectile);}
    private static boolean combat(DamageSource s,LivingEntity target){return s.getEntity() instanceof LivingEntity attacker&&attacker!=target&&!s.is(DamageTypeTags.BYPASSES_INVULNERABILITY);}
    private static int stacks(ServerPlayer p,String item,String key,String until,int max){var n=temp(p);return wears(p,item)&&n.getLong(until)>now(p)?Math.clamp(n.getInt(key),0,max):0;}
    public static int hyena(ServerPlayer p){return stacks(p,"black_hyena_necklace",P+"Hyena",P+"HyenaUntil",4);}
    public static int strikes(ServerPlayer p){return stacks(p,"thousand_strikes_ring",P+"Strikes",P+"StrikesUntil",10);}
    public static double polkan(ServerPlayer p){return wears(p,"polkan_belt")&&p.isSprinting()?Math.clamp(temp(p).getInt(P+"Polkan")/(double)POLKAN_RAMP,0,1):0;}
    private static double missing(ServerPlayer p){return wears(p,"reckless_warrior_crown")?Math.clamp(1-p.getHealth()/Math.max(1,p.getMaxHealth()),0,1):0;}
    public static double damageBonus(ServerPlayer p){return .20*flag(p,"predator_necklace")+.40*flag(p,"recklessness_headband")+flag(p,"fragile_might_necklace")+.10*hyena(p)+CROWN_MAX_DAMAGE*missing(p)+(shadow(p)?.40:0);}
    public static double vulnerability(ServerPlayer p){return .10*flag(p,"predator_necklace")+.15*flag(p,"recklessness_headband")+.30*flag(p,"reckless_warrior_crown")+(active(p,"ShadowPenalty")?.25:0);}
    private static void mod(LivingEntity p,Holder<Attribute> attr,String name,double amount){
        var a=p.getAttribute(attr);if(a==null)return;var id=ResourceLocation.fromNamespaceAndPath("slavicmyths","savanna_"+name);var old=a.getModifier(id);
        if(old!=null&&Double.compare(old.amount(),amount)==0&&amount!=0)return;
        if(old!=null)a.removeModifier(id);if(amount!=0)a.addTransientModifier(new AttributeModifier(id,amount,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }
    public static void refresh(ServerPlayer p){
        double speed=.15*flag(p,"steppe_wind_headband")+(p.isSprinting()?.25*flag(p,"saiga_belt"):0)+POLKAN_MAX_SPEED*polkan(p)+.10*hyena(p)+CROWN_MAX_SPEED*missing(p)+.20*flag(p,"fragile_might_necklace")+(chains(p)?.50:0)+(shadow(p)?.80:0)-(active(p,"ShadowPenalty")?SHADOW_SLOW:0);
        double attack=.20*flag(p,"swift_strike_ring")+.25*flag(p,"persian_leopard_ring")+.05*strikes(p)+CROWN_MAX_ATTACK*missing(p)+(shadow(p)?.60:0);
        double armor=-.30*flag(p,"recklessness_headband")-.50*flag(p,"fragile_might_necklace");
        mod(p,Attributes.MOVEMENT_SPEED,"movement",speed);mod(p,Attributes.ATTACK_SPEED,"attack",attack);
        mod(p,Attributes.ARMOR,"armor",armor);mod(p,Attributes.ARMOR_TOUGHNESS,"toughness",armor);
        mod(p,Attributes.MAX_HEALTH,"health",-.40*flag(p,"fragile_might_necklace"));
        mod(p,Attributes.JUMP_STRENGTH,"jump",(Math.sqrt(1.25)-1)*flag(p,"steppe_eagle_feather"));
        if(p.getHealth()>p.getMaxHealth())p.setHealth(p.getMaxHealth());
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p))return;
        var n=temp(p);var st=state(p);long t=now(p);
        if(!wears(p,"persian_leopard_ring")){n.remove(P+"LeopardSprint");n.remove(P+"LeopardCharged");}
        else if(p.isSprinting()&&eligible(p)&&!active(p,"LeopardReady")){int count=Math.min(60,n.getInt(P+"LeopardSprint")+1);n.putInt(P+"LeopardSprint",count);if(count>=60)n.putBoolean(P+"LeopardCharged",true);}
        else n.remove(P+"LeopardSprint");
        if(wears(p,"polkan_belt")&&p.isSprinting()&&eligible(p))n.putInt(P+"Polkan",Math.min(POLKAN_RAMP,n.getInt(P+"Polkan")+1));else n.remove(P+"Polkan");
        if(!wears(p,"black_hyena_necklace")||n.getLong(P+"HyenaUntil")<=t){n.remove(P+"Hyena");n.remove(P+"HyenaUntil");}
        if(!wears(p,"thousand_strikes_ring")||n.getLong(P+"StrikesUntil")<=t){n.remove(P+"Strikes");n.remove(P+"StrikesUntil");}
        if(!wears(p,"broken_chains_charm"))st.remove("ChainsUntil");
        if(st.getLong("ShadowUntil")>0&&(t>=st.getLong("ShadowUntil")||!wears(p,"elusive_shadow_charm")||!p.isAlive())){
            long end=Math.min(t,st.getLong("ShadowUntil"));st.remove("ShadowUntil");st.putLong("ShadowPenalty",Math.max(st.getLong("ShadowPenalty"),end+100));
        }
        refresh(p);
    }
    public static float exhaustion(ServerPlayer p,float amount){return wears(p,"saiga_belt")?amount*.75F:amount;}
    public static void activateShadow(ServerPlayer p){
        if(!eligible(p)||!wears(p,"elusive_shadow_charm")||active(p,"ShadowReady"))return;
        long t=now(p);var n=state(p);n.putLong("ShadowReady",t+1800);n.putLong("ShadowUntil",t+160);n.remove("ShadowPenalty");refresh(p);
    }
    public static boolean blockOrdinaryControl(LivingEntity target,MobEffectInstance effect,Entity source){
        if(!(target instanceof ServerPlayer p)||!eligible(p)||!wears(p,"broken_chains_charm")||effect==null)return false;
        var type=effect.getEffect();if(type.is(ClassControl.PROTECTED)||!(type.equals(MobEffects.MOVEMENT_SLOWDOWN)||type.is(ModEffects.CLASS_ROOT.getKey())))return false;
        if(source instanceof Projectile projectile)source=projectile.getOwner();
        if(source instanceof LivingEntity actor&&(actor.getType().is(CombatTargeting.BOSS)||CombatTargeting.sceneProtected(actor)))return false;
        var n=p.getPersistentData();if(org.slavicmyths.mor.MorBlockExposure.applying(p)||n.contains(org.slavicmyths.morozko.FrostCold.KEY)||n.getBoolean("Quest185Ground."+type.value().getDescriptionId()))return false;
        if(p.getLastHurtByMob()!=null&&p.tickCount-p.getLastHurtByMobTimestamp()<=1&&(p.getLastHurtByMob().getType().is(CombatTargeting.BOSS)||CombatTargeting.sceneProtected(p.getLastHurtByMob())))return false;
        if(chains(p))return true;if(active(p,"ChainsReady"))return false;
        var st=state(p);long t=now(p);st.putLong("ChainsReady",t+500);st.putLong("ChainsUntil",t+80);refresh(p);return true;
    }
    @SubscribeEvent(priority=EventPriority.HIGH) public static void damage(LivingIncomingDamageEvent e){
        var t=e.getEntity();var s=e.getSource();if(t.level().isClientSide||e.getAmount()<=0||s.is(DamageTypeTags.BYPASSES_INVULNERABILITY))return;
        if(t instanceof ServerPlayer p&&eligible(p)&&shadow(p)&&direct(s)&&s.getEntity() instanceof LivingEntity a&&CombatTargeting.canAttack(a,p)&&p.getRandom().nextFloat()<.30F){e.setCanceled(true);return;}
        double amount=e.getAmount();
        if(t instanceof ServerPlayer p&&eligible(p)){if(s.is(DamageTypes.FALL)&&wears(p,"steppe_eagle_feather"))amount*=.60;else if(combat(s,t))amount*=1+vulnerability(p);}
        if(s.getEntity() instanceof ServerPlayer p&&valid(p,t)&&direct(s)){double bonus=damageBonus(p)+.60*polkan(p);if(wears(p,"persian_leopard_ring")&&!active(p,"LeopardReady")&&temp(p).getBoolean(P+"LeopardCharged"))bonus+=.50;amount*=1+bonus;}
        e.setAmount((float)amount);
    }
    @SubscribeEvent public static void hit(LivingDamageEvent.Post e){
        if(e.getNewDamage()<=0||e.getEntity().level().isClientSide)return;
        var t=e.getEntity();var s=e.getSource();
        if(s.getEntity() instanceof ServerPlayer p&&eligible(p)&&p!=t&&direct(s)){
            var n=temp(p);long time=now(p);
            if(wears(p,"polkan_belt"))n.remove(P+"Polkan");
            if(wears(p,"persian_leopard_ring")&&n.getBoolean(P+"LeopardCharged")&&!active(p,"LeopardReady")){n.remove(P+"LeopardCharged");n.remove(P+"LeopardSprint");state(p).putLong("LeopardReady",time+160);}
            if(wears(p,"thousand_strikes_ring")){n.putInt(P+"Strikes",Math.min(10,strikes(p)+1));n.putLong(P+"StrikesUntil",time+80);}
        }
        if(t instanceof ServerPlayer p&&s.getEntity() instanceof LivingEntity a&&combat(s,p)&&CombatTargeting.canAttack(a,p)&&wears(p,"thousand_strikes_ring"))temp(p).putInt(P+"Strikes",strikes(p)/2);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void kill(LivingDeathEvent e){
        if(e.isCanceled()||!(e.getSource().getEntity() instanceof ServerPlayer p)||!hostile(p,e.getEntity())||!wears(p,"black_hyena_necklace"))return;
        var n=temp(p);n.putInt(P+"Hyena",Math.min(4,hyena(p)+1));n.putLong(P+"HyenaUntil",now(p)+300);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void drops(LivingDropsEvent e){
        if(e.isCanceled()||!(e.getSource().getEntity() instanceof ServerPlayer p)||!eligible(p)||!p.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT))return;
        var t=e.getEntity();var id=BuiltInRegistries.ENTITY_TYPE.getKey(t.getType());if(!id.getNamespace().equals("slavicmyths")||CombatTargeting.affiliation(t)!=null)return;
        String reward=TROPHIES.get(id.getPath());if(reward!=null)e.getDrops().add(new ItemEntity(t.level(),t.getX(),t.getY(),t.getZ(),new ItemStack(item(reward))));
    }
    private RegionalSavannaAccessories(){}
}
