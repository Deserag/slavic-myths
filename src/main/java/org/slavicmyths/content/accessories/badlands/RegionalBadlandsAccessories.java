package org.slavicmyths.content.accessories.badlands;
import org.slavicmyths.badlands.*;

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
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.content.accessories.FolkAccessoryItem;
import org.slavicmyths.registry.*;
import org.slavicmyths.rpg.PathData;
import org.slavicmyths.rpg.classes.ClassControl;
import org.slavicmyths.content.accessories.savanna.RegionalSavannaAccessories;

/** Regional accessories; existing Copper Crown and weapon abilities are independent. */
@EventBusSubscriber(modid="slavicmyths")
public final class RegionalBadlandsAccessories {
    public record Spec(String id,String slot,Rarity rarity){}
    public static final List<Spec> SPECS=List.of(
        new Spec("malachite_signet","ring",Rarity.UNCOMMON),
        new Spec("jasper_necklace","necklace",Rarity.UNCOMMON),
        new Spec("stone_step_belt","belt",Rarity.UNCOMMON),
        new Spec("agate_headband","head",Rarity.UNCOMMON),
        new Spec("mountain_wanderer_charm","charm",Rarity.UNCOMMON),
        new Spec("great_griffon_feather","charm",Rarity.RARE),
        new Spec("golden_scale_necklace","necklace",Rarity.RARE),
        new Spec("living_clay_charm","charm",Rarity.RARE),
        new Spec("basilisk_signet","ring",Rarity.RARE),
        new Spec("mountain_giant_belt","belt",Rarity.RARE),
        new Spec("jasper_crusher_headband","head",Rarity.RARE),
        new Spec("aspid_heart_signet","ring",Rarity.EPIC),
        new Spec("malachite_mistress_necklace","necklace",Rarity.EPIC),
        new Spec("unbreakable_titan_belt","belt",Rarity.EPIC),
        new Spec("petrification_crown","head",Rarity.EPIC),
        new Spec("unbreakable_mountain_heart","charm",Rarity.EPIC));
    private static final Map<String,DeferredHolder<Item,Item>> ITEMS=new LinkedHashMap<>();
    private static final Map<String,List<String>> TROPHIES=Map.of(
        "great_griffon_vulture",List.of("great_griffon_feather"),
        "gold_lizard",List.of("golden_scale_necklace"),
        "clay_ivanushka",List.of("living_clay_charm"),
        "basilisk",List.of("basilisk_signet","petrification_crown"),
        "aspid",List.of("aspid_heart_signet"),
        "copper_mistress",List.of("malachite_mistress_necklace"));
    private static final String P="RegionalBadlands";
    public static void init(){for(var spec:SPECS)ITEMS.put(spec.id(),ModItems.ITEMS.register(spec.id(),()->new FolkAccessoryItem(new Item.Properties().rarity(spec.rarity()),spec.slot())));}
    public static Item item(String id){return ITEMS.get(id).get();}
    public static boolean wears(LivingEntity e,String id){return e!=null&&e.isAlive()&&!e.isSpectator()&&!FolkAccessoryItem.equipped(e,item(id)).isEmpty();}
    private static boolean eligible(ServerPlayer p){return p.isAlive()&&!p.isSpectator()&&!p.isCreative()&&!(p instanceof net.neoforged.neoforge.common.util.FakePlayer);}
    private static boolean valid(ServerPlayer p,LivingEntity t){return eligible(p)&&p!=t&&p.level()==t.level()&&CombatTargeting.canAttack(p,t)&&!CombatTargeting.sceneProtected(t);}
    private static long now(ServerPlayer p){return p.serverLevel().getServer().overworld().getGameTime();}
    private static CompoundTag state(ServerPlayer p){var n=PathData.data(p);if(!n.contains(P,10))n.put(P,new CompoundTag());return n.getCompound(P);}
    private static boolean active(ServerPlayer p,String key){return state(p).getLong(key)>now(p);}
    private static int flag(ServerPlayer p,String id){return wears(p,id)?1:0;}
    private static boolean heart(ServerPlayer p){return wears(p,"unbreakable_mountain_heart")&&active(p,"HeartUntil");}
    private static boolean fire(DamageSource s){return s.is(DamageTypeTags.IS_FIRE);}
    private static boolean melee(DamageSource s){return RegionalSavannaAccessories.direct(s)&&s.getEntity()==s.getDirectEntity();}
    private static boolean physical(DamageSource s){return !s.is(DamageTypeTags.BYPASSES_ARMOR)&&!fire(s)&&(RegionalSavannaAccessories.direct(s)||s.is(DamageTypes.FALLING_BLOCK)||s.is(DamageTypes.FALLING_ANVIL)||s.is(DamageTypes.FALLING_STALACTITE)||s.is(DamageTypes.STALAGMITE)||s.is(DamageTypeTags.IS_EXPLOSION));}
    public static float penetration(DamageSource s,LivingEntity t){
        if(!(s.getEntity() instanceof ServerPlayer p)||!valid(p,t)||!RegionalSavannaAccessories.direct(s))return 0;
        return (float)Math.min(1,.20*flag(p,"agate_headband")+.25*flag(p,"basilisk_signet")+.25*flag(p,"jasper_crusher_headband")+.30*flag(p,"petrification_crown"));
    }
    public static double physicalReduction(ServerPlayer p){double r=.15*flag(p,"stone_step_belt")+.30*flag(p,"malachite_mistress_necklace")+.25*flag(p,"unbreakable_titan_belt");if(p.getHealth()>.75*p.getMaxHealth())r+=.20*flag(p,"golden_scale_necklace");return Math.min(.95,r);}
    private static void mod(LivingEntity p,Holder<Attribute> attr,String name,double amount,AttributeModifier.Operation op){
        var a=p.getAttribute(attr);if(a==null)return;var id=ResourceLocation.fromNamespaceAndPath("slavicmyths","badlands_accessory_"+name);var old=a.getModifier(id);
        if(old!=null&&Double.compare(old.amount(),amount)==0&&amount!=0)return;
        if(old!=null)a.removeModifier(id);if(amount!=0)a.addTransientModifier(new AttributeModifier(id,amount,op));
    }
    public static void refresh(ServerPlayer p){
        var add=AttributeModifier.Operation.ADD_VALUE;var mult=AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
        mod(p,Attributes.ARMOR,"armor",4*flag(p,"malachite_signet")+6*flag(p,"golden_scale_necklace")+8*flag(p,"malachite_mistress_necklace"),add);
        mod(p,Attributes.ARMOR_TOUGHNESS,"toughness",2*flag(p,"jasper_necklace")+3*flag(p,"golden_scale_necklace")+4*flag(p,"malachite_mistress_necklace"),add);
        mod(p,Attributes.MAX_HEALTH,"health",4*flag(p,"jasper_necklace")+6*flag(p,"living_clay_charm"),add);
        mod(p,Attributes.KNOCKBACK_RESISTANCE,"knockback",Math.min(1,.10*flag(p,"malachite_signet")+.50*flag(p,"mountain_giant_belt")+flag(p,"unbreakable_titan_belt")),add);
        mod(p,Attributes.MOVEMENT_SPEED,"movement",-.05*flag(p,"stone_step_belt")-.10*flag(p,"jasper_crusher_headband")-(heart(p)?.40:0),mult);
        mod(p,Attributes.ATTACK_SPEED,"attack",-.15*flag(p,"mountain_giant_belt"),mult);
        mod(p,Attributes.JUMP_STRENGTH,"jump",(Math.sqrt(1.20)-1)*flag(p,"great_griffon_feather"),mult);
        if(p.getHealth()>p.getMaxHealth())p.setHealth(p.getMaxHealth());
    }
    public static int titanStacks(ServerPlayer p){return wears(p,"unbreakable_titan_belt")&&active(p,"TitanUntil")?Math.clamp(state(p).getInt("TitanStacks"),0,5):0;}
    public static void activateHeart(ServerPlayer p){
        if(!eligible(p)||!wears(p,"unbreakable_mountain_heart")||active(p,"HeartReady")||BasiliskStone.frozen(p))return;
        var n=state(p);long t=now(p);n.putLong("HeartReady",t+1800);n.putLong("HeartUntil",t+200);n.remove("HeartPenalty");refresh(p);
    }
    public static boolean ordinaryControl(LivingEntity t,MobEffectInstance effect,Entity source){
        if(!(t instanceof ServerPlayer p)||!eligible(p)||effect==null)return false;
        var type=effect.getEffect();boolean root=type.is(ModEffects.CLASS_ROOT.getKey());
        if(type.is(ClassControl.PROTECTED)||!(root||type.equals(MobEffects.MOVEMENT_SLOWDOWN)))return false;
        if(!heart(p)&&!(root&&wears(p,"petrification_crown")))return false;
        if(source instanceof Projectile projectile)source=projectile.getOwner();
        if(source instanceof LivingEntity a&&(a.getType().is(CombatTargeting.BOSS)||CombatTargeting.sceneProtected(a)))return false;
        var n=p.getPersistentData();if(BasiliskStone.frozen(p)||org.slavicmyths.mor.MorBlockExposure.applying(p)||n.contains(org.slavicmyths.morozko.FrostCold.KEY)||n.getBoolean("Quest185Ground."+type.value().getDescriptionId()))return false;
        if(p.getLastHurtByMob()!=null&&p.tickCount-p.getLastHurtByMobTimestamp()<=1&&(p.getLastHurtByMob().getType().is(CombatTargeting.BOSS)||CombatTargeting.sceneProtected(p.getLastHurtByMob())))return false;
        return true;
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p))return;var n=state(p);long t=now(p);
        if(n.getLong("HeartUntil")>0&&(t>=n.getLong("HeartUntil")||!wears(p,"unbreakable_mountain_heart")||!p.isAlive())){long end=Math.min(t,n.getLong("HeartUntil"));n.remove("HeartUntil");n.putLong("HeartPenalty",end+100);}
        if(!wears(p,"unbreakable_titan_belt")||!active(p,"TitanUntil")){n.remove("TitanStacks");n.remove("TitanUntil");}
        if(!wears(p,"basilisk_signet"))n.remove("BasiliskHits");
        if(!wears(p,"petrification_crown"))n.remove("CrownHits");
        if(!wears(p,"aspid_heart_signet"))n.remove("AspidCharged");
        if(!wears(p,"malachite_mistress_necklace"))n.remove("Barrier");
        if(!wears(p,"living_clay_charm")||!p.isAlive()||n.getLong("ClayUntil")<=t){n.remove("ClayHeal");n.remove("ClayUntil");}
        else if(n.getFloat("ClayHeal")>0){float remaining=n.getFloat("ClayHeal"),part=remaining/Math.max(1,n.getLong("ClayUntil")-t);p.heal(part);n.putFloat("ClayHeal",Math.max(0,remaining-part));}
        refresh(p);
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void attack(AttackEntityEvent e){
        if(e.getEntity() instanceof ServerPlayer p&&e.getTarget() instanceof LivingEntity t&&wears(p,"mountain_giant_belt")){
            var n=p.getPersistentData();n.putInt(P+"AttackTarget",t.getId());n.putLong(P+"AttackTime",now(p));n.putBoolean(P+"Charged",p.getAttackStrengthScale(.5F)>=.99F);
        }
    }
    private static boolean charged(ServerPlayer p,LivingEntity t){var n=p.getPersistentData();return n.getInt(P+"AttackTarget")==t.getId()&&n.getLong(P+"AttackTime")==now(p)&&n.getBoolean(P+"Charged");}
    @SubscribeEvent(priority=EventPriority.HIGH) public static void incoming(LivingIncomingDamageEvent e){
        var t=e.getEntity();var s=e.getSource();if(t.level().isClientSide||e.getAmount()<=0||s.is(DamageTypeTags.BYPASSES_INVULNERABILITY))return;
        double amount=e.getAmount();
        if(t instanceof ServerPlayer p&&eligible(p)){
            if(s.is(DamageTypes.FALLING_STALACTITE)&&wears(p,"mountain_wanderer_charm")){e.setCanceled(true);return;}
            if(s.is(DamageTypes.FALL))amount*=1-Math.max(.70*flag(p,"mountain_wanderer_charm"),.80*flag(p,"great_griffon_feather"));
            else if(physical(s))amount*=1-physicalReduction(p);
            if(fire(s))amount*=1-.50*flag(p,"aspid_heart_signet");
            if(heart(p))amount*=.40;
            if(active(p,"HeartPenalty"))amount*=1.25;
        }
        if(s.getEntity() instanceof ServerPlayer p&&valid(p,t)){
            double bonus=fire(s)?.50*flag(p,"aspid_heart_signet"):0;
            if(RegionalSavannaAccessories.direct(s)){
                if(melee(s)){
                    if(p.fallDistance>0&&!p.onGround()&&!p.isInWater())bonus+=.35*flag(p,"great_griffon_feather");
                    if(charged(p,t))bonus+=.40*flag(p,"mountain_giant_belt");
                    bonus+=.30*flag(p,"jasper_crusher_headband")+(heart(p)?.50:0);
                }
                bonus+=.20*titanStacks(p);
                if(wears(p,"aspid_heart_signet")&&state(p).getBoolean("AspidCharged"))bonus+=.60;
                if(wears(p,"petrification_crown")&&!active(p,"CrownReady")&&state(p).getInt("CrownHits")>=5&&t.getType().is(CombatTargeting.BOSS))bonus+=.50;
            }
            amount*=1+bonus;
        }
        e.setAmount((float)amount);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void barrier(LivingDamageEvent.Pre e){
        if(!(e.getEntity() instanceof ServerPlayer p)||!eligible(p)||!wears(p,"malachite_mistress_necklace")||e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY))return;
        var n=state(p);float amount=e.getNewDamage(),shield=n.getFloat("Barrier");
        if(amount<=0)return;if(shield>0){float used=Math.min(shield,amount);e.setNewDamage(amount-used);n.putFloat("Barrier",shield-used);amount-=used;}
        if(amount>0&&p.getHealth()>=p.getMaxHealth()*.25F&&p.getHealth()-amount<p.getMaxHealth()*.25F&&!active(p,"BarrierReady")){
            n.putFloat("Barrier",12);n.putLong("BarrierReady",now(p)+1800);
        }
    }
    @SubscribeEvent public static void hit(LivingDamageEvent.Post e){
        if(e.getNewDamage()<=0||e.getEntity().level().isClientSide)return;var t=e.getEntity();var s=e.getSource();
        if(t instanceof ServerPlayer p&&eligible(p)){
            var n=state(p);long time=now(p);
            if(wears(p,"living_clay_charm")&&!active(p,"ClayReady")){n.putFloat("ClayHeal",.20F*e.getNewDamage());n.putLong("ClayUntil",time+100);n.putLong("ClayReady",time+300);}
            if(wears(p,"aspid_heart_signet")&&fire(s)&&!active(p,"AspidReady")){n.putBoolean("AspidCharged",true);n.putLong("AspidReady",time+200);}
            if(wears(p,"unbreakable_titan_belt")&&RegionalSavannaAccessories.direct(s)&&s.getEntity() instanceof LivingEntity a&&CombatTargeting.isHostileTo(p,a)){n.putInt("TitanStacks",Math.min(5,titanStacks(p)+1));n.putLong("TitanUntil",time+200);}
        }
        if(!(s.getEntity() instanceof ServerPlayer p)||!eligible(p)||p==t||p.level()!=t.level()||CombatTargeting.sceneProtected(t)||!RegionalSavannaAccessories.direct(s))return;
        var n=state(p);long time=now(p);
        if(wears(p,"unbreakable_titan_belt")){n.remove("TitanStacks");n.remove("TitanUntil");}
        if(wears(p,"aspid_heart_signet"))n.remove("AspidCharged");
        if(wears(p,"basilisk_signet")&&!active(p,"BasiliskReady")){
            int count=n.getInt("BasiliskHits")+1;n.putInt("BasiliskHits",count%5);
            if(count>=5){n.putLong("BasiliskReady",time+200);if(CombatTargeting.canControl(p,t)&&!CombatTargeting.controlResistant(t))t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,60,1),p);}
        }
        if(wears(p,"petrification_crown")&&!active(p,"CrownReady")){
            int count=n.getInt("CrownHits")+1;n.putInt("CrownHits",count%6);
            if(count>=6){n.putLong("CrownReady",time+400);
                if(!t.getType().is(CombatTargeting.BOSS)&&CombatTargeting.canControl(p,t)&&!CombatTargeting.controlResistant(t)&&t.addEffect(new MobEffectInstance(ModEffects.CLASS_ROOT,60,1),p)){
                    t.getPersistentData().putLong("BadlandsStoneFrozenUntil",t.level().getGameTime()+60);if(t instanceof Mob m)m.getNavigation().stop();
                }
            }
        }
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void drops(LivingDropsEvent e){
        if(e.isCanceled()||!(e.getSource().getEntity() instanceof ServerPlayer p)||!eligible(p)||!p.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT))return;
        var t=e.getEntity();var id=BuiltInRegistries.ENTITY_TYPE.getKey(t.getType());if(!id.getNamespace().equals("slavicmyths")||CombatTargeting.affiliation(t)!=null)return;
        for(String reward:TROPHIES.getOrDefault(id.getPath(),List.of()))e.getDrops().add(new ItemEntity(t.level(),t.getX(),t.getY(),t.getZ(),new ItemStack(item(reward))));
    }
    private RegionalBadlandsAccessories(){}
}
