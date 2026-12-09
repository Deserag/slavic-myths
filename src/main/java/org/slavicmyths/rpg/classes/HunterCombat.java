package org.slavicmyths.rpg.classes;

import java.util.*;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slavicmyths.combat.*;
import org.slavicmyths.registry.ModEffects;
import org.slavicmyths.morozko.FrostWorld;

/** Hunter's server-owned combat state; timed preparations use persisted world time. */
@EventBusSubscriber(modid="slavicmyths")
public final class HunterCombat {
    private static final Set<UUID> SECONDARY=new HashSet<>(),LEECH=new HashSet<>();
    private static final Map<ServerPlayer,Map<Holder<MobEffect>,MobEffectInstance>> OWNED=new WeakHashMap<>();
    private static final List<Holder<Attribute>> ATTRS=List.of(Attributes.MAX_HEALTH,Attributes.ATTACK_DAMAGE,Attributes.ARMOR,Attributes.ARMOR_TOUGHNESS,Attributes.ATTACK_SPEED,Attributes.MOVEMENT_SPEED,Attributes.JUMP_STRENGTH);
    private static HunterClasses.Node node(ServerPlayer p){return HunterClasses.current(ClassState.data(p));}
    public static String id(ServerPlayer p){var n=node(p);return n==null?"":n.id();}
    private static CompoundTag state(ServerPlayer p){var d=ClassState.data(p);if(!d.contains("HunterCombat",10))d.put("HunterCombat",new CompoundTag());return d.getCompound("HunterCombat");}
    private static long now(ServerPlayer p){return ClassState.now(p);}
    private static boolean valid(ServerPlayer p,LivingEntity t){return DruzhinnikCombat.legal(p,t);}
    private static boolean marked(ServerPlayer p,LivingEntity t){return HunterEffects.markedBonus(p,t)>0;}
    private static boolean bleeding(LivingEntity t){return t.hasEffect(ModEffects.RARE_BLEED);}
    private static boolean mor(LivingEntity t){return t.hasEffect(ModEffects.MOROVA_PLAGUE);}
    private static boolean root(LivingEntity t){return t.hasEffect(ModEffects.CLASS_ROOT);}
    private static boolean boss(LivingEntity t){return t.getType().is(CombatTargeting.BOSS)||t.getMaxHealth()>=100;}
    private static boolean chance(ServerPlayer p,double v){return p.getRandom().nextDouble()<v;}
    private static List<HunterClasses.Skill> passives(ServerPlayer p){var n=node(p);return n==null?List.of():HunterClasses.ALL.values().stream().flatMap(v->v.skills().stream()).filter(s->!s.active()&&ClassState.passive(p,s.id())>0).toList();}
    private static boolean armed(ServerPlayer p,String key){return state(p).getLong("Until_"+key)>now(p);}
    private static void arm(ServerPlayer p,String key,int ticks,double power){var s=state(p);s.putLong("Until_"+key,now(p)+ticks);s.putDouble("Power_"+key,power);}
    private static double power(ServerPlayer p,String key){return state(p).getDouble("Power_"+key);}
    private static void consume(ServerPlayer p,String key){state(p).remove("Until_"+key);}
    private static boolean trigger(ServerPlayer p,HunterClasses.Skill skill){
        if(ClassState.remaining(p,skill.id())>0||!chance(p,skill.chance()))return false;
        if(skill.cooldown()>0)ClassState.cooldown(p,skill.id(),skill.cooldown());return true;
    }
    private static List<LivingEntity> enemies(ServerPlayer p,double range){
        return p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(range),t->valid(p,t)&&CombatTargeting.isHostileTo(p,t)&&p.hasLineOfSight(t)&&p.distanceToSqr(t)<=range*range).stream().sorted(Comparator.comparingDouble(p::distanceToSqr)).limit(12).toList();
    }
    private static void secondary(ServerPlayer p,LivingEntity t,float amount){
        if(amount<=0||!valid(p,t)||!SECONDARY.add(p.getUUID()))return;
        try{double boost=passives(p).stream().filter(k->k.mechanic().equals("elemental_bonus")).mapToDouble(HunterClasses.Skill::power).sum();t.hurt(MythDamageSources.periodic("reward_sweep",p),amount*(float)(1+boost));}finally{SECONDARY.remove(p.getUUID());}
    }
    private static boolean weaponHit(ServerPlayer p,DamageSource source){
        if(SECONDARY.contains(p.getUUID())||ClassUltimateRuntime.secondary(p)||DruzhinnikCombat.secondary(p))return false;
        var direct=source.getDirectEntity();
        if(direct==p)return "player".equals(source.getMsgId());
        return direct instanceof Projectile projectile&&projectile.getOwner()==p;
    }
    private static void modifier(ServerPlayer p,Holder<Attribute> attribute,String key,double amount,boolean ratio){
        var a=p.getAttribute(attribute);if(a==null)return;var id=ClassState.id("hunter_"+key);a.removeModifier(id);
        if(amount!=0)a.addPermanentModifier(new AttributeModifier(id,amount,ratio?AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL:AttributeModifier.Operation.ADD_VALUE));
    }
    public static void clear(ServerPlayer p){clearStealth(p);modifier(p,Attributes.ATTACK_SPEED,"active_speed",0,true);}
    public static void restore(ServerPlayer p){
        var n=node(p);if(n==null)clear(p);double[] v=n==null?new double[7]:new double[]{n.hp(),n.damage(),n.armor(),n.toughness(),n.attackSpeed()/100.0,n.movement()/100.0,n.jump()/100.0};
        for(int i=0;i<v.length;i++)modifier(p,ATTRS.get(i),"stage_"+i,v[i],i>=4);
        refreshEffects(p);
    }
    private static void refreshEffects(ServerPlayer p){
        var desired=new HashMap<Holder<MobEffect>,Integer>();var n=node(p);
        if(n!=null)for(String effect:n.effects()){
            Holder<MobEffect> type=switch(effect){case "speed1"->MobEffects.MOVEMENT_SPEED;case "regen1"->MobEffects.REGENERATION;case "night1"->MobEffects.NIGHT_VISION;case "jump1"->MobEffects.JUMP;case "strength1"->MobEffects.DAMAGE_BOOST;default->null;};
            if(type!=null)desired.put(type,0);
        }
        var owned=OWNED.computeIfAbsent(p,k->new HashMap<>());
        for(var type:new ArrayList<>(owned.keySet()))if(!desired.containsKey(type)){if(p.getEffect(type)==owned.get(type))p.removeEffect(type);owned.remove(type);}
        for(var entry:desired.entrySet()){var current=p.getEffect(entry.getKey());if(current==null||current.getAmplifier()<=entry.getValue()&&!current.isInfiniteDuration()&&current.getDuration()<=25){var effect=new MobEffectInstance(entry.getKey(),60,entry.getValue(),false,false);p.addEffect(effect);owned.put(entry.getKey(),p.getEffect(entry.getKey()));}}
    }
    private static void stealth(ServerPlayer p,int duration,boolean blink){
        if(blink&&!p.isPassenger()&&!p.isSleeping()){
            Vec3 origin=p.position();
            for(int i=0;i<24;i++){double a=p.getRandom().nextDouble()*Math.PI*2,r=5+p.getRandom().nextDouble()*5;
                Vec3 dest=FrostWorld.safe(p.serverLevel(),origin.add(Math.cos(a)*r,0,Math.sin(a)*r),p.getBbWidth(),p.getBbHeight(),2);
                if(dest==null||dest.distanceToSqr(origin)<25||dest.distanceToSqr(origin)>100)continue;
                p.connection.teleport(dest.x,dest.y,dest.z,p.getYRot(),p.getXRot());break;}
        }
        arm(p,"stealth",duration,1);
        // No invisibility potion: entity flag is synchronized by vanilla.
        p.setInvisible(true);
        for(var mob:p.level().getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(24),m->m.getTarget()==p))mob.setTarget(null);
    }
    private static void clearStealth(ServerPlayer p){
        if(state(p).contains("Until_stealth")){consume(p,"stealth");p.setInvisible(p.hasEffect(MobEffects.INVISIBILITY));}
    }
    public static boolean activate(ServerPlayer p,ClassDefinitions.Skill definition){
        var n=node(p);if(n==null)return false;
        var skill=HunterClasses.ALL.values().stream().flatMap(v->v.skills().stream()).filter(s->s.id().equals(definition.id())&&s.active()&&ClassState.rank(p,s.id())>0).findFirst().orElse(null);if(skill==null)return false;
        String m=skill.mechanic();int d=skill.duration();double v=skill.power();
        switch(m){
            case "stealth","blink_stealth","mor_stealth","mist"->{stealth(p,d,m.equals("blink_stealth"));if(m.equals("mor_stealth"))arm(p,"mor_hit",d,.25);if(m.equals("mist"))for(var t:enemies(p,6))t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,d,0),p);}
            case "area_mark","mor_area_mark"->{var targets=enemies(p,16);if(targets.isEmpty())return false;for(var t:targets){HunterEffects.mark(p,t,d,v);if(m.equals("mor_area_mark"))HunterEffects.mor(p,t,d,40);}}
            case "area_root","mor_area_root","root_zone"->{var targets=enemies(p,8);if(targets.isEmpty())return false;for(var t:targets){HunterEffects.trap(p,t,Math.min(d,100));if(m.equals("mor_area_root"))HunterEffects.mor(p,t,160,40);}if(m.equals("root_zone"))arm(p,"root_zone",d,1);}
            case "mor_burst","bleed_burst","blood_drain","chain_lightning","poison_area"->{var targets=enemies(p,10).stream().filter(t->switch(m){case "mor_burst"->mor(t);case "bleed_burst","blood_drain"->bleeding(t);default->true;}).toList();if(targets.isEmpty())return false;for(var t:targets){if(m.equals("poison_area"))HunterEffects.poison(p,t,d,40);else{secondary(p,t,(float)(p.getAttributeValue(Attributes.ATTACK_DAMAGE)*v));if(m.equals("blood_drain"))heal(p,Math.min(2,(float)(t.getMaxHealth()*v)));}}}
            case "mobility","pursuit"->{arm(p,m,d,v);p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,d,0));p.addEffect(new MobEffectInstance(MobEffects.JUMP,d,0));}
            case "flight"->{if(!p.onGround()||p.isPassenger())return false;p.setDeltaMovement(p.getDeltaMovement().add(0,.8,0));p.hurtMarked=true;p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,d,0));}
            case "ally_regen"->{for(var ally:p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(8),t->DruzhinnikCombat.friendly(p,t)))ally.addEffect(new MobEffectInstance(MobEffects.REGENERATION,d,1));p.addEffect(new MobEffectInstance(MobEffects.REGENERATION,d,1));}
            case "decoy","clones"->{if(!DruzhinnikSummons.doubles(p,m.equals("clones")?2:1,d,m.equals("decoy")?0:(float)v,false))return false;}
            case "copies","mor_copies","thunder_copies","orbit"->{if(p.getMainHandItem().isEmpty())return false;arm(p,m,d,v);state(p).put("CopyItem",p.getMainHandItem().copyWithCount(1).saveOptional(p.registryAccess()));}
            case "soul_collect"->arm(p,m,d,v);
            case "soul_trap"->{int souls=state(p).getInt("Souls");if(souls<1)return false;var targets=enemies(p,8);if(targets.isEmpty())return false;state(p).putInt("Souls",souls-1);for(var t:targets){HunterEffects.trap(p,t,d);HunterEffects.mor(p,t,160,40);}}
            case "wolf","mor_hound","pack","mor_pack"->{if(!HunterPack.spawn(p,m.endsWith("pack")?3:1,d,m.startsWith("mor")))return false;}
            case "pack_buff","pack_focus"->{if(HunterPack.members(p).isEmpty())return false;arm(p,m,d,v);if(m.equals("pack_focus")){var t=ClassRuntime.target(p,24);if(t!=null)HunterPack.focus(p,t);}}
            default -> arm(p,m,Math.max(d,100),v);
        }
        return true;
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p))return;
        if(node(p)==null)return;
        if(!p.isAlive()){clear(p);return;}
        if(p.tickCount%20==0)refreshEffects(p);
        if(armed(p,"stealth")&&p.isAlive()){p.setInvisible(true);if(p.tickCount%5==0)for(var mob:p.level().getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(24),m->m.getTarget()==p))mob.setTarget(null);}
        else clearStealth(p);
        if(armed(p,"orbit")&&p.tickCount%20==0){var targets=enemies(p,12);if(!targets.isEmpty())copies(p,targets.getFirst(),(float)p.getAttributeValue(Attributes.ATTACK_DAMAGE),2,"orbit");}
        if(armed(p,"root_zone")&&p.tickCount%40==0)for(var t:enemies(p,6))HunterEffects.trap(p,t,40);
        for(var skill:passives(p))if(skill.mechanic().equals("out_regen")&&p.tickCount%40==0&&now(p)-state(p).getLong("LastCombat")>200)p.addEffect(new MobEffectInstance(MobEffects.REGENERATION,60,0,false,false));
        if(p.tickCount%5==0)modifier(p,Attributes.ATTACK_SPEED,"active_speed",armed(p,"mobility")?power(p,"mobility"):0,true);
    }
    @SubscribeEvent public static void attack(AttackEntityEvent e){
        if(e.getEntity() instanceof ServerPlayer p&&node(p)!=null&&armed(p,"stealth")){arm(p,"ambush_hit",2,1);clearStealth(p);}
    }
    @SubscribeEvent public static void projectile(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e){
        if(e.getLevel().isClientSide||!(e.getEntity() instanceof Projectile shot)||!(shot.getOwner() instanceof ServerPlayer p)||node(p)==null||shot.getPersistentData().getBoolean("HunterChecked"))return;
        shot.getPersistentData().putBoolean("HunterChecked",true);
        if(armed(p,"stealth")){shot.getPersistentData().putBoolean("HunterAmbush",true);clearStealth(p);}
        for(var skill:passives(p))if(skill.mechanic().equals("projectile_speed"))shot.setDeltaMovement(shot.getDeltaMovement().scale(1+skill.power()));
    }
    private static boolean ambush(ServerPlayer p,DamageSource s){return armed(p,"stealth")||armed(p,"ambush_hit")||s.getDirectEntity() instanceof Projectile projectile&&projectile.getPersistentData().getBoolean("HunterAmbush");}
    @SubscribeEvent public static void incoming(LivingIncomingDamageEvent e){
        if(e.getAmount()<=0||!(e.getSource().getEntity() instanceof ServerPlayer p)||node(p)==null||!weaponHit(p,e.getSource())||!valid(p,e.getEntity()))return;
        var t=e.getEntity();boolean ambush=ambush(p,e.getSource());double bonus=HunterEffects.markedBonus(p,t);
        for(var s:passives(p))bonus+=switch(s.mechanic()){
            case "distance"->Math.min(1,p.distanceTo(t)/20)*s.power();
            case "bleed_bonus"->bleeding(t)?s.power():0;
            case "boss_bonus"->boss(t)?s.power():0;
            case "mark_bonus"->marked(p,t)?s.power():0;
            case "mor_bonus"->mor(t)?s.power():0;
            case "low_hp_bonus"->t.getHealth()<t.getMaxHealth()*.35?s.power():0;
            case "air_bonus"->!p.onGround()?s.power():0;
            case "pack_bonus"->HunterPack.members(p).stream().anyMatch(w->w.getTarget()==t)?s.power():0;
            case "soul_power"->state(p).getInt("Souls")*s.power();
            case "root_bonus"->root(t)&&mor(t)?s.power():0;
            case "ambush"->ambush?s.power():0;
            case "crit"->chance(p,s.chance())?s.power():0;
            case "mark_crit"->marked(p,t)&&chance(p,s.chance())?s.power():0;
            default->0;
        };
        for(String key:List.of("aim","aim_series","guaranteed_crit","mor_hit","execute","marked_buff","mor_buff","pursuit","pack_buff","pack_focus")){
            if(!armed(p,key))continue;
            bonus+=switch(key){case "guaranteed_crit"->.5;case "execute"->t.getHealth()<t.getMaxHealth()*.35?power(p,key):0;case "marked_buff","pursuit","pack_focus"->marked(p,t)?power(p,key):0;case "mor_buff"->mor(t)?power(p,key):0;default->power(p,key);};
        }
        e.setAmount((float)(e.getAmount()*(1+Math.min(1.5,bonus))));
    }
    private static void heal(ServerPlayer p,float amount){if(amount<=0||!LEECH.add(p.getUUID()))return;try{float capped=Math.min(4,amount),excess=Math.max(0,capped-(p.getMaxHealth()-p.getHealth()));p.heal(capped);if(excess>0&&passives(p).stream().anyMatch(s->s.mechanic().equals("overheal")))p.setAbsorptionAmount(Math.max(p.getAbsorptionAmount(),Math.min(4,p.getAbsorptionAmount()+excess*.5F)));}finally{LEECH.remove(p.getUUID());}}
    @SubscribeEvent public static void landed(LivingDamageEvent.Post e){
        if(e.getNewDamage()<=0)return;
        if(e.getEntity() instanceof ServerPlayer victim&&node(victim)!=null)state(victim).putLong("LastCombat",now(victim));
        if(!(e.getSource().getEntity() instanceof ServerPlayer p)||node(p)==null||!weaponHit(p,e.getSource())||!valid(p,e.getEntity()))return;
        var t=e.getEntity();float damage=e.getNewDamage();state(p).putLong("LastCombat",now(p));HunterPack.focus(p,t);clearStealth(p);consume(p,"ambush_hit");
        for(String key:List.of("trap","bleed_trap","mor_trap"))if(armed(p,key)){HunterEffects.trap(p,t,(int)((key.equals("trap")?60:80)*(1+passives(p).stream().filter(s->s.mechanic().equals("control")).mapToDouble(HunterClasses.Skill::power).sum())));if(key.equals("bleed_trap"))HunterEffects.bleed(p,t,100,40);if(key.equals("mor_trap"))HunterEffects.mor(p,t,160,40);consume(p,key);}
        for(String key:List.of("mark","boss_mark","mor_mark"))if(armed(p,key)&&(!key.equals("boss_mark")||boss(t))){HunterEffects.mark(p,t,200,power(p,key));if(key.equals("mor_mark"))HunterEffects.mor(p,t,160,40);consume(p,key);}
        if(armed(p,"poison_buff"))HunterEffects.poison(p,t,100,20);
        if(armed(p,"mor_hit")){HunterEffects.mor(p,t,160,40);consume(p,"mor_hit");}
        if(armed(p,"dot_buff")){HunterEffects.bleed(p,t,100,40);HunterEffects.poison(p,t,100,40);}
        if(armed(p,"blood_buff")&&bleeding(t))heal(p,damage*(float)power(p,"blood_buff"));
        if(armed(p,"lightning_hit")){secondary(p,t,damage*(float)power(p,"lightning_hit"));consume(p,"lightning_hit");}
        for(String key:List.of("copies","mor_copies","thunder_copies"))if(armed(p,key)){copies(p,t,damage,node(p).stage()>=4?4:node(p).stage()==3?2:1,key);consume(p,key);}
        var clones=DruzhinnikSummons.copies(p);if(!clones.isEmpty()){int seq=state(p).getInt("CloneSequence")+1;state(p).putInt("CloneSequence",seq);for(var c:clones)c.mirrorHit(t,seq,false);}
        for(String key:List.of("aim","guaranteed_crit","execute"))consume(p,key);
        for(var skill:passives(p)){
            if(!trigger(p,skill))continue;
            int d=Math.max(20,skill.duration());
            switch(skill.mechanic()){
                case "bleed"->HunterEffects.bleed(p,t,d,40);
                case "mor_dot"->{if(mor(t))HunterEffects.mor(p,t,160,40);}
                case "mor","mor_extend"->HunterEffects.mor(p,t,160,d);
                case "root"->HunterEffects.trap(p,t,d);
                case "crit_mark"->{if(chance(p,.2))HunterEffects.mark(p,t,d,skill.power());}
                case "bleed_strength"->{if(bleeding(t))HunterEffects.bleed(p,t,100,40);}
                case "dot_extend"->{if(bleeding(t))HunterEffects.bleed(p,t,100,d);if(t.hasEffect(MobEffects.POISON))HunterEffects.poison(p,t,100,d);}
                case "bleed_leech"->{if(bleeding(t))heal(p,damage*(float)skill.power());}
                case "bleed_heal_penalty"->{if(bleeding(t)){HunterEffects.bleed(p,t,100,d);penalty(t,skill.power(),100);}}
                case "heal_penalty"->{if(mor(t))penalty(t,skill.power(),d);}
                case "mor_control"->{if(mor(t)&&root(t))t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,60,0),p);}
                case "chain_mor"->{if(mor(t))for(var other:enemies(p,8))if(other!=t&&other.distanceToSqr(t)<=16)HunterEffects.mor(p,other,d,20);}
                case "lightning","crit_lightning"->secondary(p,t,damage*(float)skill.power());
                case "extra_copy"->{if(!p.getMainHandItem().isEmpty())DruzhinnikSummons.blade(p,t,damage*(float)skill.power(),0,false);}
                case "leech_extend"->{if(bleeding(t)&&armed(p,"blood_buff"))HunterEffects.bleed(p,t,100,d);}
                default->{}
            }
        }
    }
    private static void copies(ServerPlayer p,LivingEntity t,float damage,int count,String key){
        ItemStack item=ItemStack.parseOptional(p.registryAccess(),state(p).getCompound("CopyItem"));
        if(item.isEmpty())return;
        for(int i=0;i<count;i++)DruzhinnikSummons.blade(p,t,item,damage*(float)power(p,key),i,key.equals("mor_copies"));
    }
    public static void cloneHit(ServerPlayer p,LivingEntity t){
        if(node(p)!=null&&passives(p).stream().anyMatch(s->s.mechanic().equals("clone_mor")))HunterEffects.mor(p,t,160,40);
    }
    @SubscribeEvent public static void death(LivingDeathEvent e){
        if(!(e.getSource().getEntity() instanceof ServerPlayer p)||node(p)==null||!DruzhinnikCombat.hostile(p,e.getEntity()))return;
        var t=e.getEntity();
        if(armed(p,"soul_collect")&&mor(t))state(p).putInt("Souls",Math.min(5,state(p).getInt("Souls")+1));
        for(var skill:passives(p))switch(skill.mechanic()){
            case "death_mor"->{if(mor(t))for(var other:enemies(p,8))if(other!=t&&other.distanceToSqr(t)<=16)HunterEffects.mor(p,other,160,40);}
            case "kill_cd"->{if(marked(p,t))for(var active:node(p).skills())if(active.active()){var cd=ClassState.data(p).getCompound("Cooldowns");long left=ClassState.remaining(p,active.id());cd.putLong(active.id(),now(p)+Math.max(0,left-(long)(active.cooldown()*skill.power())));}ClassState.sync(p);}
            case "summon_extend"->{if(mor(t)||!node(p).mor()){DruzhinnikSummons.extendDoubles(p,skill.duration());HunterPack.extend(p,skill.duration());}}
            default->{}
        }
    }
    private static void penalty(LivingEntity t,double v,int ticks){var d=t.getPersistentData();d.putLong("HunterHealUntil",t.level().getGameTime()+ticks);d.putDouble("HunterHealPenalty",v);}
    @SubscribeEvent public static void healing(LivingHealEvent e){
        if(e.getEntity().level().isClientSide)return;var d=e.getEntity().getPersistentData();
        if(d.getLong("HunterHealUntil")>e.getEntity().level().getGameTime())e.setAmount(e.getAmount()*(float)(1-Math.clamp(d.getDouble("HunterHealPenalty"),0,.5)));
        if(e.getEntity() instanceof ServerPlayer p&&node(p)!=null&&!LEECH.contains(p.getUUID()))e.setAmount(e.getAmount()*(float)node(p).healingMultiplier());
    }
    public static double dodgeChance(ServerPlayer p,DamageSource source){
        if(!DruzhinnikCombat.direct(p,source))return 0;
        return passives(p).stream().filter(s->s.mechanic().equals("dodge")||s.mechanic().equals("dodge_regen")||s.mechanic().equals("dodge_stealth")||s.mechanic().equals("dodge_copy")).mapToDouble(s->s.mechanic().equals("dodge")?s.chance():.08).sum();
    }
    public static void dodged(ServerPlayer p,DamageSource source){
        for(var s:passives(p))if(s.mechanic().equals("dodge_regen")&&trigger(p,s))p.addEffect(new MobEffectInstance(MobEffects.REGENERATION,s.duration(),0));else if(s.mechanic().equals("dodge_stealth")&&trigger(p,s))stealth(p,s.duration(),false);else if(s.mechanic().equals("dodge_copy")&&source.getEntity() instanceof LivingEntity t&&valid(p,t)&&trigger(p,s)&&!p.getMainHandItem().isEmpty())DruzhinnikSummons.blade(p,t,(float)(p.getAttributeValue(Attributes.ATTACK_DAMAGE)*s.power()),0,false);
    }
    public static float penetration(DamageSource source,LivingEntity t){
        if(!(source.getEntity() instanceof ServerPlayer p)||node(p)==null||!weaponHit(p,source))return 0;
        return (float)passives(p).stream().filter(s->s.mechanic().equals("pierce")||s.mechanic().equals("mark_pierce")&&marked(p,t)||s.mechanic().equals("mor_pierce")&&mor(t)||s.mechanic().equals("ambush_pierce")&&ambush(p,source)).mapToDouble(HunterClasses.Skill::power).sum();
    }
    static double packBoost(ServerPlayer p,LivingEntity target){return (armed(p,"pack_buff")?power(p,"pack_buff"):0)+(armed(p,"pack_focus")&&marked(p,target)?power(p,"pack_focus"):0);}
    static void packHit(ServerPlayer p,LivingEntity wolf,LivingEntity target,float damage){for(var s:passives(p))if(s.mechanic().equals("pack_leech")&&mor(target))wolf.heal(Math.min(2,damage*(float)s.power()));}
    @SubscribeEvent public static void defense(LivingDamageEvent.Pre e){
        if(e.getEntity() instanceof ServerPlayer p&&node(p)!=null&&e.getSource().getEntity() instanceof LivingEntity attacker&&root(attacker)){
            double reduction=passives(p).stream().filter(s->s.mechanic().equals("root_defense")).mapToDouble(HunterClasses.Skill::power).sum();e.setNewDamage(e.getNewDamage()*(float)(1-Math.min(.3,reduction)));
        }
    }
    private HunterCombat(){}
}
