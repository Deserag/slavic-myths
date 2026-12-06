package org.slavicmyths.content.runes.sisters;
import org.slavicmyths.content.runes.Runes;
import org.slavicmyths.sisters.*;

import java.util.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.Vec3;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.registry.*;
import org.slavicmyths.rpg.*;
import org.slavicmyths.content.accessories.savanna.RegionalSavannaAccessories;

/** Passive rune powers from the six remaining sisters and Viy. No boss curse is copied to players. */
@EventBusSubscriber(modid="slavicmyths")
public final class SisterRunes {
    public static final String PRESSURE="crushing_pressure",ICE="icy_fever",FIRE="fiery_retribution",SILENCE="silence",FRACTURE="fracture",HARVEST="deadly_harvest",GAZE="cursed_gaze";
    public static final List<String> IDS=List.of(PRESSURE,ICE,FIRE,SILENCE,FRACTURE,HARVEST,GAZE);
    private static final Set<String> MELEE=Set.of("sword","dagger","spear","heavy","whip");
    private static final Map<String,DeferredHolder<Item,Item>> ITEMS=new LinkedHashMap<>();
    private static final Map<ServerPlayer,State> STATES=new WeakHashMap<>();
    private static final Map<LivingEntity,Strike> STRIKES=new WeakHashMap<>();
    private static final String KEY="SisterRunes";
    private static final class State {
        ItemStack weapon=ItemStack.EMPTY,shield=ItemStack.EMPTY,helmet=ItemStack.EMPTY;
        List<String> installed=List.of();
        int pressure,ice,fire,silence,harvest,gaze;
        UUID attack,gazeTarget,marked;long chargedAt=-1,markUntil;
    }
    private record Strike(ServerPlayer player,DamageSource source,ItemStack weapon,boolean charged,boolean harvestFinish){}
    public static void init(){for(String id:IDS)ITEMS.put(id,ModItems.ITEMS.register("rune_"+id,()->new Item(new Item.Properties().rarity(Set.of(PRESSURE,ICE,FIRE).contains(id)?Rarity.RARE:Rarity.EPIC))));}
    public static Item item(String id){return ITEMS.get(id).get();}
    public static boolean rune(String id){return IDS.contains(id);}
    public static boolean supports(ItemStack stack,String id){
        String c=Runes.category(stack);
        return switch(id){
            case PRESSURE->c.equals("heavy");
            case FRACTURE->c.equals("heavy")&&fractureWeapon(stack);
            case ICE->c.equals("bow");
            case FIRE->c.equals("shield");
            case SILENCE->c.equals("sword")||c.equals("dagger");
            case HARVEST->MELEE.contains(c);
            case GAZE->stack.getItem() instanceof ArmorItem a&&a.getType()==ArmorItem.Type.HELMET;
            default->false;
        };
    }
    private static boolean fractureWeapon(ItemStack stack){
        if(stack.getItem() instanceof AxeItem||stack.getItem() instanceof net.minecraft.world.item.MaceItem)return true;
        String path=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        return path.contains("hammer")||path.contains("mace")||path.contains("axe")||path.equals("club")||path.endsWith("chekan");
    }
    private static boolean equipped(ItemStack stack,String id){return supports(stack,id)&&Runes.has(stack,id);}
    private static boolean eligible(ServerPlayer p){return p.isAlive()&&!p.isSpectator()&&!p.isCreative()&&!(p instanceof net.neoforged.neoforge.common.util.FakePlayer);}
    private static boolean boss(LivingEntity e){return CombatTargeting.bossMode(e)||e.getType().is(CombatTargeting.BOSS);}
    private static boolean hostile(ServerPlayer p,LivingEntity t){return t!=p&&t.isAlive()&&!(t instanceof Player)&&p.level()==t.level()&&CombatTargeting.canAttack(p,t)&&CombatTargeting.isHostileTo(p,t)&&!CombatTargeting.sceneProtected(t)&&CombatTargeting.affiliation(t)==null;}
    private static boolean control(ServerPlayer p,LivingEntity t){return CombatTargeting.canControl(p,t)&&!CombatTargeting.controlResistant(t);}
    private static boolean direct(DamageSource s,ServerPlayer p){return s.is(DamageTypes.PLAYER_ATTACK)&&s.getEntity()==p&&s.getDirectEntity()==p&&!org.slavicmyths.poloz.PolozRewardEvents.secondary(p);}
    private static long now(ServerPlayer p){return p.serverLevel().getServer().overworld().getGameTime();}
    private static CompoundTag data(ServerPlayer p){var n=PathData.data(p);if(!n.contains(KEY,10))n.put(KEY,new CompoundTag());return n.getCompound(KEY);}
    private static boolean ready(ServerPlayer p,String id){return data(p).getLong(id)<=now(p);}
    private static void cooldown(ServerPlayer p,String id,int ticks){data(p).putLong(id,now(p)+ticks);}
    private static State state(ServerPlayer p){
        var s=STATES.computeIfAbsent(p,x->new State());var w=p.getMainHandItem();
        if(s.weapon!=w||!s.installed.equals(Runes.list(w))||!eligible(p)){
            s.weapon=w;s.installed=List.copyOf(Runes.list(w));s.pressure=s.silence=s.harvest=0;s.marked=null;s.markUntil=0;s.attack=null;s.chargedAt=-1;
        }
        var helmet=p.getItemBySlot(EquipmentSlot.HEAD);
        if(s.helmet!=helmet||!equipped(helmet,GAZE)||!eligible(p)){s.helmet=helmet;s.gaze=0;s.gazeTarget=null;}
        if(!eligible(p)){s.ice=s.fire=0;}
        return s;
    }
    private static ResourceLocation id(String key){return ResourceLocation.fromNamespaceAndPath("slavicmyths",key);}
    public static final class PressureEffect extends MobEffect {
        public PressureEffect(){super(MobEffectCategory.HARMFUL,0xC48A54);
            addAttributeModifier(Attributes.ARMOR,id("rune_pressure_armor"),-.30,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
            addAttributeModifier(Attributes.KNOCKBACK_RESISTANCE,id("rune_pressure_knockback"),-.25,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        }
    }
    public static final class FractureRuneEffect extends MobEffect {
        public FractureRuneEffect(){super(MobEffectCategory.HARMFUL,0xB74336);
            addAttributeModifier(Attributes.MOVEMENT_SPEED,id("rune_fracture_movement"),AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,a->-.15);
            addAttributeModifier(Attributes.ATTACK_SPEED,id("rune_fracture_attack"),AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,a->a>=1?-.25:0);
            addAttributeModifier(Attributes.ARMOR,id("rune_fracture_armor"),AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,a->a>=2?-.30:0);
        }
    }
    public static final class SilenceEffect extends MobEffect {public SilenceEffect(){super(MobEffectCategory.HARMFUL,0xC4B8D7);}}
    public static final class HarvestEffect extends MobEffect {public HarvestEffect(){super(MobEffectCategory.HARMFUL,0xA7DA66);}}
    public static boolean silenced(LivingEntity e){return !boss(e)&&e.hasEffect(ModEffects.RUNE_SILENCE);}
    public static int nextFracture(int previous){return Math.clamp(previous+1,0,2);}
    public static boolean belowHarvestThreshold(float health,float max){return health>0&&max>0&&health<.08F*max;}
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void attack(AttackEntityEvent e){
        if(!(e.getEntity() instanceof ServerPlayer p)||!eligible(p)||!(e.getTarget() instanceof LivingEntity t))return;
        var s=state(p);s.attack=t.getUUID();s.chargedAt=p.getAttackStrengthScale(.5F)>=.99F?now(p):-1;
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void before(LivingDamageEvent.Pre e){
        var t=e.getEntity();var src=e.getSource();STRIKES.remove(t);
        if(t.level().isClientSide||e.getNewDamage()<=0||src.is(DamageTypeTags.BYPASSES_INVULNERABILITY))return;
        if(src.getEntity() instanceof LivingEntity a&&boss(a)&&a.hasEffect(ModEffects.RUNE_SILENCE)&&RegionalSavannaAccessories.direct(src))e.setNewDamage(e.getNewDamage()*.85F);
        if(!(src.getEntity() instanceof ServerPlayer p)||!eligible(p)||!direct(src,p)||!hostile(p,t))return;
        var s=state(p);var w=p.getMainHandItem();
        if(!equipped(w,PRESSURE)&&!equipped(w,FRACTURE)&&!equipped(w,SILENCE)&&!equipped(w,HARVEST))return;
        boolean marked=equipped(w,HARVEST)&&t.getUUID().equals(s.marked)&&s.markUntil>now(p)&&t.hasEffect(ModEffects.RUNE_HARVEST);
        boolean finish=false;
        if(marked){
            float damage=e.getNewDamage()*1.20F;
            if(belowHarvestThreshold(t.getHealth(),t.getMaxHealth())){damage=boss(t)?damage+20:Math.max(damage,t.getHealth());finish=true;}
            e.setNewDamage(damage);
        }
        STRIKES.put(t,new Strike(p,src,w,now(p)==s.chargedAt&&t.getUUID().equals(s.attack),finish));
    }
    @SubscribeEvent public static void after(LivingDamageEvent.Post e){
        var t=e.getEntity();var hit=STRIKES.remove(t);
        if(t.level().isClientSide||e.getNewDamage()<=0)return;
        if(hit!=null&&hit.source()==e.getSource()){
            var p=hit.player();var w=hit.weapon();if(!eligible(p)||p.getMainHandItem()!=w)return;var s=state(p);
            if(hit.harvestFinish()){s.marked=null;s.markUntil=0;}
            if(!t.isAlive())return;
            if(equipped(w,PRESSURE)&&ready(p,PRESSURE)&&++s.pressure>=3){s.pressure=0;cooldown(p,PRESSURE,240);t.addEffect(new MobEffectInstance(ModEffects.RUNE_PRESSURE,120,0),p);}
            if(equipped(w,FRACTURE)&&hit.charged()){s.chargedAt=-1;var old=t.getEffect(ModEffects.RUNE_FRACTURE);t.addEffect(new MobEffectInstance(ModEffects.RUNE_FRACTURE,200,nextFracture(old==null?-1:old.getAmplifier())),p);}
            if(equipped(w,SILENCE)&&ready(p,SILENCE)&&++s.silence>=4){
                s.silence=0;cooldown(p,SILENCE,400);t.addEffect(new MobEffectInstance(ModEffects.RUNE_SILENCE,100,0),p);
                if(!boss(t)){t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,100,2),p);if(control(p,t))t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,100,1),p);}
            }
            if(equipped(w,HARVEST)&&ready(p,HARVEST)&&++s.harvest>=5){
                s.harvest=0;cooldown(p,HARVEST,600);s.marked=t.getUUID();s.markUntil=now(p)+200;t.addEffect(new MobEffectInstance(ModEffects.RUNE_HARVEST,200,0),p);
            }
            return;
        }
        if(!(e.getSource().getEntity() instanceof ServerPlayer p)||!eligible(p)||!hostile(p,t)||!(e.getSource().getDirectEntity() instanceof AbstractArrow arrow)||!ready(p,ICE))return;
        var n=arrow.getPersistentData();if(n.getBoolean("SisterIceCounted"))return;
        ItemStack bow=org.slavicmyths.item.ItemState.snapshot(p.registryAccess(),n.getCompound("SlavicBow"));
        if(bow.isEmpty()&&arrow.getWeaponItem()!=null)bow=arrow.getWeaponItem();
        if(!equipped(bow,ICE))return;n.putBoolean("SisterIceCounted",true);
        var s=state(p);if(++s.ice<3)return;s.ice=0;cooldown(p,ICE,160);
        switch(p.getRandom().nextInt(4)){
            case 0->t.addEffect(new MobEffectInstance(MobEffects.POISON,100,1),p);
            case 1->t.addEffect(new MobEffectInstance(MobEffects.WITHER,100,0),p);
            case 2->{if(control(p,t))t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,100,2),p);else t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,100,1),p);}
            default->t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,100,1),p);
        }
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void shield(LivingShieldBlockEvent e){
        if(!(e.getEntity() instanceof ServerPlayer p)||!eligible(p)||!e.getBlocked()||e.getBlockedDamage()<=0||!ready(p,FIRE))return;
        if(!(e.getDamageSource().getEntity() instanceof LivingEntity a)||!hostile(p,a))return;
        var stack=p.getUseItem();var s=state(p);
        if(!equipped(stack,FIRE))return;
        if(s.shield!=stack){s.shield=stack;s.fire=0;}if(++s.fire<4)return;s.fire=0;cooldown(p,FIRE,300);
        var source=new DamageSource(p.damageSources().onFire().typeHolder(),p,p);
        for(var t:p.serverLevel().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(4),x->hostile(p,x)&&p.distanceToSqr(x)<=16&&p.hasLineOfSight(x))){
            if(t.hurt(source,10))t.igniteForSeconds(5);
        }
        p.serverLevel().sendParticles(ParticleTypes.FLAME,p.getX(),p.getY()+.5,p.getZ(),36,1.8,.4,1.8,.04);
    }
    private static LivingEntity lookedAt(ServerPlayer p){
        Vec3 start=p.getEyePosition(),end=start.add(p.getLookAngle().scale(16));LivingEntity closest=null;double distance=256;
        for(var t:p.serverLevel().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().expandTowards(p.getLookAngle().scale(16)).inflate(1),x->x!=p&&x.isAlive())){
            var point=t.getBoundingBox().inflate(.1).clip(start,end);if(point.isEmpty())continue;double d=start.distanceToSqr(point.get());
            if(d<distance){distance=d;closest=t;}
        }
        return closest!=null&&hostile(p,closest)&&p.hasLineOfSight(closest)?closest:null;
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p))return;var s=state(p);
        if(s.shield!=p.getMainHandItem()&&s.shield!=p.getOffhandItem()){s.shield=ItemStack.EMPTY;s.fire=0;}
        if(s.markUntil<=now(p)){s.marked=null;s.markUntil=0;}
        if(!eligible(p)||!equipped(p.getItemBySlot(EquipmentSlot.HEAD),GAZE)||!ready(p,GAZE)){s.gaze=0;s.gazeTarget=null;return;}
        var t=lookedAt(p);if(t==null){s.gaze=0;s.gazeTarget=null;return;}
        if(!t.getUUID().equals(s.gazeTarget)){s.gazeTarget=t.getUUID();s.gaze=0;}
        if(++s.gaze<40)return;s.gaze=0;s.gazeTarget=null;cooldown(p,GAZE,600);
        t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,120,1),p);
        if(control(p,t)){t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,120,2),p);t.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,120,0),p);}
        p.serverLevel().sendParticles(ParticleTypes.ENCHANT,t.getX(),t.getY()+.7,t.getZ(),16,.4,.4,.4,.05);
    }
    private static void clear(ServerPlayer p){STATES.remove(p);STRIKES.values().removeIf(x->x.player()==p);}
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p)clear(p);}
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){if(e.getEntity() instanceof ServerPlayer p)clear(p);}
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e){if(e.getEntity() instanceof ServerPlayer p)clear(p);}
    private SisterRunes(){}
}
