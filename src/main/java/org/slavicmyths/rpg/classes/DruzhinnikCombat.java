package org.slavicmyths.rpg.classes;

import java.util.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.*;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.combat.MythDamageSources;
import org.slavicmyths.content.runes.Runes;
import org.slavicmyths.morozko.FrostWorld;
import org.slavicmyths.registry.ModEffects;
import org.slavicmyths.rpg.Abilities;

/** Skill execution and class properties. ClassRuntime owns intent validation, cooldown and sync. */
@EventBusSubscriber(modid="slavicmyths")
public final class DruzhinnikCombat {
    private static final String COMBAT="WarriorCombat";
    private static final AttributeModifier.Operation ADD=AttributeModifier.Operation.ADD_VALUE,MUL=AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
    private static final Map<ServerPlayer,Map<Holder<MobEffect>,MobEffectInstance>> OWNED=new WeakHashMap<>();
    private static final ThreadLocal<Boolean> SHARING=ThreadLocal.withInitial(()->false);
    private static final Set<UUID> SECONDARY=new HashSet<>(),CLASS_HEAL=new HashSet<>(),NATURAL_HEAL=new HashSet<>();
    private static final String[] ATTR={"health","damage","armor","toughness","attack_speed","movement","knockback"};
    private static final List<Holder<Attribute>> ATTRIBUTES=List.of(Attributes.MAX_HEALTH,Attributes.ATTACK_DAMAGE,Attributes.ARMOR,Attributes.ARMOR_TOUGHNESS,Attributes.ATTACK_SPEED,Attributes.MOVEMENT_SPEED,Attributes.KNOCKBACK_RESISTANCE);
    static DruzhinnikClasses.Node node(ServerPlayer p){return DruzhinnikClasses.current(ClassState.data(p));}
    public static String id(ServerPlayer p){var n=node(p);return n==null?"":n.id();}
    static CompoundTag state(ServerPlayer p){var d=ClassState.data(p);if(!d.contains(COMBAT,10))d.put(COMBAT,new CompoundTag());return d.getCompound(COMBAT);}
    static long now(ServerPlayer p){return ClassState.now(p);}
    private static final ThreadLocal<String> CAST_ORIGIN=new ThreadLocal<>();
    private static String origin(ServerPlayer p){String v=CAST_ORIGIN.get();return v==null?id(p):v;}
    static boolean buff(ServerPlayer p,String slot){return buff(p,slot,id(p));}
    static boolean buff(ServerPlayer p,String slot,String owner){return !id(p).isEmpty()&&state(p).getLong("Buff"+slot+"_"+owner)>now(p); }
    static void buff(ServerPlayer p,String slot,int duration){state(p).putLong("Buff"+slot+"_"+origin(p),now(p)+duration);}
    private static void extendBuff(ServerPlayer p,String slot,String owner,int ticks){var s=state(p);String key="Buff"+slot+"_"+owner;s.putLong(key,Math.min(now(p)+240,s.getLong(key)+ticks));}
    private static boolean learnedFrom(ServerPlayer p,String owner,int slot){var n=DruzhinnikClasses.ALL.get(owner);return n!=null&&ClassState.rank(p,n.skills().get(slot))>0;}
    static boolean passive(ServerPlayer p,int slot){return passive(p,id(p),slot);}
    static boolean passive(ServerPlayer p,String owner,int slot){var n=DruzhinnikClasses.ALL.get(owner);return n!=null&&ClassState.passive(p,n.skills().get(slot))>0;}
    static boolean secondary(ServerPlayer p){return SECONDARY.contains(p.getUUID());}
    static boolean legal(ServerPlayer p,LivingEntity t){return t!=null&&Abilities.canHit(p,t)&&CombatTargeting.canAttack(p,t)&&!CombatTargeting.sceneProtected(t);}
    static boolean hostile(ServerPlayer p,LivingEntity t){return legal(p,t)&&CombatTargeting.isHostileTo(p,t); }
    static boolean friendly(ServerPlayer p,LivingEntity t){return t==p||p.isAlliedTo(t)||t.isAlliedTo(p)||p.getUUID().equals(CombatTargeting.affiliation(t));}
    static boolean mor(LivingEntity t){return t.hasEffect(ModEffects.MOROVA_PLAGUE);}
    public static boolean infect(ServerPlayer p,LivingEntity t,int ticks){
        if(!legal(p,t))return false;
        var old=t.getEffect(ModEffects.MOROVA_PLAGUE);
        int duration=old==null?ticks:Math.max(old.getDuration(),ticks),amplifier=old==null?0:old.getAmplifier();
        if(old!=null&&old.isInfiniteDuration())return true;
        boolean applied=t.addEffect(new MobEffectInstance(ModEffects.MOROVA_PLAGUE,duration,amplifier),p);
        if(mor(t)&&passive(p,"chernyi_vityaz",3))t.getPersistentData().putLong("WarriorIncurableUntil",t.level().getGameTime()+duration);
        if(applied&&passive(p,"voploshchenie_mora",2))shorten(p,"voploshchenie_mora",0,10);
        return applied||mor(t);
    }
    static void extendMor(ServerPlayer p,LivingEntity t,int extra){var effect=t.getEffect(ModEffects.MOROVA_PLAGUE);if(effect!=null&&!effect.isInfiniteDuration())infect(p,t,Math.min(600,effect.getDuration()+extra));}
    static void fire(LivingEntity t){if(t.fireImmune())return;int current=t.getRemainingFireTicks();t.setRemainingFireTicks(current<=0?60:Math.max(current,Math.min(240,current+40)));}
    static float base(ServerPlayer p){return (float)Math.max(1,p.getAttributeValue(Attributes.ATTACK_DAMAGE));}
    static boolean armed(ServerPlayer p){return Set.of("sword","dagger","spear","heavy").contains(Runes.category(p.getMainHandItem()));}
    static boolean shield(ServerPlayer p){return p.getMainHandItem().getItem() instanceof ShieldItem||p.getOffhandItem().getItem() instanceof ShieldItem;}
    static LivingEntity target(ServerPlayer p,double range){var t=ClassRuntime.target(p,range);return legal(p,t)?t:null;}
    static List<LivingEntity> enemies(ServerPlayer p,double range,boolean cone,boolean infected){
        var direction=p.getLookAngle().multiply(1,0,1).normalize();
        var list=p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(range),t->hostile(p,t)&&p.distanceToSqr(t)<=range*range&&(!infected||mor(t))&&(!cone||t.position().subtract(p.position()).multiply(1,0,1).normalize().dot(direction)>=.25));
        list.sort(Comparator.comparingDouble(p::distanceToSqr));
        return list.stream().limit(12).toList();
    }
    static float hit(ServerPlayer p,LivingEntity t,float damage,boolean plague,boolean burning){
        if(!legal(p,t)||damage<=0||secondary(p))return 0;
        float old=t.getHealth();SECONDARY.add(p.getUUID());
        boolean landed;
        try{landed=t.hurt(MythDamageSources.periodic("reward_sweep",p),damage*(float)outgoingMultiplier(p,t));}finally{SECONDARY.remove(p.getUUID());}
        if(!landed)return 0;
        if(plague)infect(p,t,160);
        if(burning)fire(t);
        p.serverLevel().sendParticles(plague?ParticleTypes.WITCH:burning?ParticleTypes.FLAME:ParticleTypes.SWEEP_ATTACK,t.getX(),t.getY()+.8,t.getZ(),plague||burning?6:1,.2,.3,.2,.02);
        return Math.max(0,old-t.getHealth());
    }
    static boolean sweep(ServerPlayer p,double range,double factor,boolean cone,boolean plague,boolean fire,boolean knock){
        var list=enemies(p,range,cone,false);
        if(list.isEmpty())return false;
        for(var t:list){hit(p,t,base(p)*(float)factor,plague,fire);if(knock&&CombatTargeting.canControl(p,t)&&!ClassControl.resistant(t))t.knockback(.8,p.getX()-t.getX(),p.getZ()-t.getZ());}
        return true;
    }
    static void particles(ServerPlayer p,boolean plague){p.serverLevel().sendParticles(plague?ParticleTypes.WITCH:ParticleTypes.CRIT,p.getX(),p.getY()+.9,p.getZ(),12,.6,.5,.6,.06);}
    static void ring(ServerPlayer p,Vec3 at,double radius,boolean plague){
        for(int i=0;i<20;i++){double a=i*Math.PI/10;p.serverLevel().sendParticles(plague?ParticleTypes.WITCH:ParticleTypes.ENCHANT,at.x+radius*Math.cos(a),at.y+.12,at.z+radius*Math.sin(a),1,.03,.08,.03,.01);}
    }
    static void zone(ServerPlayer p,int duration,double radius){
        var s=state(p);s.putString("ZoneOwner",origin(p));s.putLong("ZoneUntil",now(p)+duration);s.putDouble("ZoneX",p.getX());s.putDouble("ZoneY",p.getY());s.putDouble("ZoneZ",p.getZ());s.putDouble("ZoneRadius",radius);s.putString("ZoneDimension",p.level().dimension().location().toString());ring(p,p.position(),radius,false);
    }
    static Vec3 zoneCenter(CompoundTag s){return new Vec3(s.getDouble("ZoneX"),s.getDouble("ZoneY"),s.getDouble("ZoneZ"));}
    static boolean insideZone(ServerPlayer owner,LivingEntity t){var s=state(owner);return s.getLong("ZoneUntil")>now(owner)&&s.getString("ZoneDimension").equals(t.level().dimension().location().toString())&&t.position().distanceToSqr(zoneCenter(s))<=s.getDouble("ZoneRadius")*s.getDouble("ZoneRadius");}
    static boolean safeBehind(ServerPlayer p,LivingEntity t){
        if(!legal(p,t)||p.distanceToSqr(t)>100||p.isPassenger()||p.isSleeping())return false;
        var back=t.getLookAngle().multiply(1,0,1).normalize().scale(-Math.max(1.2,t.getBbWidth()*.5+1));
        var at=FrostWorld.safe(p.serverLevel(),t.position().add(back),p.getBbWidth(),p.getBbHeight(),1);
        if(at==null||at.distanceToSqr(p.position())>100||at.subtract(t.position()).dot(back)<=0)return false;
        var trace=p.level().clip(new net.minecraft.world.level.ClipContext(p.getEyePosition(),at.add(0,p.getEyeHeight(),0),net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,p));
        if(trace.getType()!=net.minecraft.world.phys.HitResult.Type.MISS)return false;
        p.connection.teleport(at.x,at.y,at.z,p.getYRot(),p.getXRot());return true;
    }
    static boolean lunge(ServerPlayer p,double distance,float factor){
        if(!p.onGround()||p.isPassenger()||p.isSleeping())return false;
        var t=target(p,distance+2);
        if(t==null)return false;
        Vec3 dir=p.getLookAngle().multiply(1,0,1).normalize();Vec3 before=p.position();
        double step=Math.min(distance,Math.max(0,p.distanceTo(t)-1.5));
        if(step>0)p.move(MoverType.SELF,dir.scale(step));
        boolean moved=before.distanceToSqr(p.position())>.001;
        if(moved)p.connection.teleport(p.getX(),p.getY(),p.getZ(),p.getYRot(),p.getXRot());
        if(p.distanceToSqr(t)>16||!legal(p,t))return moved;
        return hit(p,t,base(p)*factor,false,false)>0||moved;
    }
    static void queue(ServerPlayer p,LivingEntity t,int count,int spacing,double factor,String type){
        var s=state(p);s.putUUID("SequenceTarget",t.getUUID());s.putString("SequenceType",type);s.putString("SequenceDimension",p.level().dimension().location().toString());s.putInt("SequenceLeft",count);s.putInt("SequenceCount",count);s.putInt("SequenceSpacing",spacing);s.putDouble("SequencePower",factor);s.putFloat("SequenceDamage",base(p));s.put("SequenceItem",p.getMainHandItem().copyWithCount(1).saveOptional(p.registryAccess()));s.putLong("SequenceNext",now(p));
    }
    static void waveQueue(ServerPlayer p,int count,double factor){var s=state(p);s.putString("SequenceType","wave");s.putString("SequenceDimension",p.level().dimension().location().toString());s.putInt("SequenceLeft",count);s.putInt("SequenceSpacing",12);s.putDouble("SequencePower",factor);s.putLong("SequenceNext",now(p));}
    static void clearSequence(CompoundTag s){for(String key:List.of("SequenceTarget","SequenceType","SequenceDimension","SequenceLeft","SequenceNext","SequenceSpacing","SequenceCount","SequencePower","SequenceDamage","SequenceItem"))s.remove(key);}
    static void tickSequence(ServerPlayer p){
        var s=state(p);int left=s.getInt("SequenceLeft");if(left<=0||s.getLong("SequenceNext")>now(p))return;
        if(!s.getString("SequenceDimension").equals(p.level().dimension().location().toString())||!armed(p)){clearSequence(s);return;}
        String type=s.getString("SequenceType");double power=s.getDouble("SequencePower");
        if(type.equals("wave")){earthWave(p,5+(s.getInt("SequenceLeft")%3),power,false);}
        else {
            var ent=s.hasUUID("SequenceTarget")?p.serverLevel().getEntity(s.getUUID("SequenceTarget")):null;
            if(!(ent instanceof LivingEntity t)||!legal(p,t)||p.distanceToSqr(t)>196){clearSequence(s);return;}
            if(type.equals("blade")||type.equals("morblade"))DruzhinnikSummons.blade(p,t,net.minecraft.world.item.ItemStack.parseOptional(p.registryAccess(),s.getCompound("SequenceItem")),s.getFloat("SequenceDamage")*(float)power,left,type.equals("morblade"));
            else if(p.distanceToSqr(t)<=16)hit(p,t,s.getFloat("SequenceDamage")*(float)(type.equals("triple")?(left==1?1:.5):power),type.equals("morcombo"),false);
            else {clearSequence(s);return;}
        }
        if(--left<=0)clearSequence(s);else{s.putInt("SequenceLeft",left);s.putLong("SequenceNext",now(p)+s.getInt("SequenceSpacing"));}
    }
    static boolean retaliation(ServerPlayer p,double range,float factor,boolean area){
        var t=target(p,range);if(t==null)return false;var s=state(p);float stored=retaliationValue(p);
        if(hit(p,t,base(p)*factor+stored,false,false)<=0)return false;
        if(area)for(var other:enemies(p,range,false,false))if(other!=t)hit(p,other,base(p)*.5F+stored*.35F,false,false);
        consumeRetaliation(p);return true;
    }
    static float retaliationValue(ServerPlayer p){var s=state(p);if(s.getInt("Blocks")<5)return 0;double factor=switch(origin(p)){case "khranitel"->.50;case "zastupnik"->.65;case "nesokrushimyi"->.80;default->0;};return (float)(s.getDouble("Blocked")*factor);}
    static void consumeRetaliation(ServerPlayer p){var s=state(p);s.remove("Blocks");s.remove("Blocked");}
    static boolean harvest(ServerPlayer p,double radius,double factor,double heal){
        var targets=enemies(p,radius,false,true);if(targets.isEmpty())return false;
        float actual=0;for(var t:targets)actual+=hit(p,t,base(p)*(float)factor,false,false);
        heal(p,Math.min(8,actual*(float)heal));return actual>0;
    }
    static boolean earthWave(ServerPlayer p,double range,double factor,boolean spikes){
        boolean has=!enemies(p,range,false,false).isEmpty();
        if(spikes){
            var dir=p.getLookAngle().multiply(1,0,1).normalize();
            for(int i=1;i<=5;i++){Vec3 at=p.position().add(dir.scale(i*1.3));for(int y=0;y<3;y++)p.serverLevel().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,Blocks.STONE.defaultBlockState()),at.x,at.y+y*.55,at.z,10,.23,.22,.23,.04);}
        }else for(int i=0;i<20;i++){double a=i*Math.PI/10;p.serverLevel().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,Blocks.STONE.defaultBlockState()),p.getX()+range*Math.cos(a),p.getY()+.15,p.getZ()+range*Math.sin(a),5,.25,.2,.25,.03);}
        double f=factor*(passive(p,"titan_zemli",2)?1.2:1);
        sweep(p,range,f,spikes,false,false,true);return has;
    }
    static boolean leapChain(ServerPlayer p,double range,boolean infected){
        var list=enemies(p,range,false,infected);if(list.isEmpty())return false;
        boolean hit=false;for(var t:list.stream().limit(3).toList())if(safeBehind(p,t)){hit(p,t,base(p)*1.2F,infected,false);hit=true;}
        return hit;
    }
    static boolean transform(ServerPlayer p,int duration){buff(p,"A",duration);particles(p,true);return true;}
    static boolean rage(ServerPlayer p,int duration,boolean cost){if(cost){if(p.getHealth()<=5)return false;p.setHealth(p.getHealth()-4);}buff(p,"B",duration);particles(p,false);tickModifiers(p);return true;}
    static boolean mark(ServerPlayer p,double range,int duration){var t=target(p,range);if(t==null||!mor(t))return false;var s=state(p);s.putUUID("Mark",t.getUUID());s.putLong("MarkUntil",now(p)+duration);return true;}
    public static boolean activate(ServerPlayer p,ClassDefinitions.Skill skill){
        if(node(p)==null||ClassState.rank(p,skill.id())<=0)return false;var n=DruzhinnikClasses.ALL.get(skill.branch());if(n==null)return false;int slot=n.skills().indexOf(skill.id());if(slot<0||slot>1)return false;
        boolean a=slot==0;int duration=skill.duration(1);double range=skill.range(1),power=skill.power(1);
        String id=n.id();
        boolean needsWeapon=a&&!Set.of("velikii_voevoda","vladyka_rati","strazh_mora","voploshchenie_mora","predvestnik_pogibeli","nesokrushimyi","khranitel_rubezhei","pozhiratel_zhizni","dushegub","zhnec_dush").contains(id)
            ||!a&&Set.of("tenevoi_voin","bogatyr","titan_zemli","nesokrushimyi","zastupnik","klinok_navi","vestnik_smerti","zhnec_dush","voploshchenie_mora","predvestnik_pogibeli").contains(id);
        if(needsWeapon&&!armed(p)&&!(id.equals("strazh")&&shield(p)))return false;
        LivingEntity t;
        CAST_ORIGIN.set(id);
        try{boolean ok=switch(id){
            case "druzhinnik" -> a?sweep(p,3,1.25,true,false,false,false):startBuff(p,"B",duration);
            case "vityaz" -> a?lunge(p,4,1.5F):rage(p,duration,false);
            case "strazh" -> a?sweep(p,3,shield(p)?1.3:1,true,false,false,true):startBuff(p,"B",duration);
            case "ratoborets" -> {if(a){t=target(p,3.5);if(t==null)yield false;queue(p,t,3,12,1,"triple");yield true;}yield startBuff(p,"B",duration);}
            case "khranitel" -> a?retaliation(p,3.5,1.4F,false):startZone(p,duration,4);
            case "chernyi_vityaz" -> a?sweep(p,3.5,1.4,true,true,false,false):harvest(p,4,.8,.10);
            case "oskvernennyi_strazh" -> {if(!a)yield startBuff(p,"B",duration);var list=enemies(p,5,false,false);if(list.isEmpty())yield false;float extra=recentDamage(p)*.30F;for(var v:list)hit(p,v,base(p)*1.2F+extra,true,false);yield true;}
            case "voevoda" -> a?DruzhinnikSummons.spirit(p,duration,.30F):startBuff(p,"B",duration);
            case "ratnyi_master","groza_rati" -> {if(!a)yield rage(p,duration,false);t=target(p,range);if(t==null)yield false;queue(p,t,id.equals("groza_rati")?6:4,14,power,"blade");yield true;}
            case "ispolin" -> a?earthWave(p,5,1.4,false):startBuff(p,"B",duration);
            case "zastupnik" -> a?startZone(p,duration,5):retaliation(p,4,1.3F,true);
            case "dushegub" -> a?harvest(p,5,1,.20):startBuff(p,"B",duration);
            case "tenevoi_voin" -> {t=target(p,range);if(t==null)yield false;if(a)yield safeBehind(p,t)&&hit(p,t,base(p)*1.5F,true,false)>0;queue(p,t,3,14,.5,"morblade");yield true;}
            case "kostolom" -> {if(!a)yield rage(p,duration,true);t=target(p,4);if(t==null)yield false;boolean success=hit(p,t,base(p)*1.5F,true,false)>0;if(success)t.getPersistentData().putLong("WarriorCrushedUntil",t.level().getGameTime()+120);yield success;}
            case "strazh_mora" -> a?startZone(p,duration,5):startBuff(p,"B",duration);
            case "velikii_voevoda" -> a?DruzhinnikSummons.doubles(p,1,duration,.45F,false):startBuff(p,"B",duration);
            case "vladyka_rati" -> a?org.slavicmyths.content.accessories.MilitiaAccessories.spawnClass(p,2,duration):startBuff(p,"B",duration);
            case "nebesnyi_vityaz" -> a?leapChain(p,8,false):DruzhinnikSummons.doubles(p,1,duration,.4F,false);
            case "bogatyr" -> {if(a)yield earthWave(p,6,1.8,false);if(!DruzhinnikSummons.spirit(p,duration,.4F))yield false;yield startBuff(p,"B",duration);}
            case "titan_zemli" -> {if(a){if(enemies(p,6,false,false).isEmpty())yield false;waveQueue(p,3,1.3);yield true;}yield earthWave(p,7,1.6,true);}
            case "nesokrushimyi" -> a?startBuff(p,"A",duration):retaliation(p,4,1.5F,true);
            case "khranitel_rubezhei" -> a?startZone(p,duration,7):DruzhinnikSummons.doubles(p,1,duration,.3F,true);
            case "zhnec_dush" -> {var s=state(p);if(a){var list=enemies(p,6,false,true);if(list.isEmpty())yield false;for(var v:list){if(hit(p,v,base(p),false,false)>0)s.putInt("Souls",Math.min(10,s.getInt("Souls")+1));}yield true;}int souls=s.getInt("Souls");if(souls<=0)yield false;t=target(p,10);if(t==null)yield false;boolean success=hit(p,t,base(p)*(1+souls*.20F),true,false)>0;if(success){s.remove("Souls");particles(p,true);}yield success;}
            case "vestnik_smerti" -> {if(!a)yield mark(p,10,duration);t=target(p,5);yield t!=null&&hit(p,t,base(p)*(t.getHealth()<t.getMaxHealth()*.35?2.3F:1.8F),true,false)>0;}
            case "klinok_navi" -> {if(!a)yield leapChain(p,10,true);t=target(p,5);if(t==null)yield false;queue(p,t,3,12,.55,"morcombo");yield true;}
            case "vladyka_tenei" -> a?DruzhinnikSummons.doubles(p,2,duration,.4F,false):startBuff(p,"B",duration);
            case "pozhiratel_zhizni" -> a?harvest(p,6,1.2,.30):startBuff(p,"B",duration);
            case "proklyatyi_ispolin" -> {if(!a)yield rage(p,duration,true);t=target(p,5);yield t!=null&&hit(p,t,base(p)*(1.6F+(1-p.getHealth()/p.getMaxHealth())),true,false)>0;}
            case "voploshchenie_mora" -> a?transform(p,duration):infectedSweep(p,6,1.5);
            case "predvestnik_pogibeli" -> a?startZone(p,duration,8):infectedSweep(p,8,1.5);
            default -> false;
        };
        if(ok)particles(p,n.properties().contains("Мор")&&Set.of("chernyi_vityaz","oskvernennyi_strazh","dushegub","tenevoi_voin","kostolom","strazh_mora","zhnec_dush","vestnik_smerti","klinok_navi","vladyka_tenei","pozhiratel_zhizni","proklyatyi_ispolin","voploshchenie_mora","predvestnik_pogibeli").contains(id));
        return ok;}finally{CAST_ORIGIN.remove();}
    }
    static boolean startBuff(ServerPlayer p,String slot,int duration){buff(p,slot,duration);tickModifiers(p);return true;}
    static boolean startZone(ServerPlayer p,int duration,double radius){zone(p,duration,radius);return true;}
    static boolean infectedSweep(ServerPlayer p,double radius,double factor){var list=enemies(p,radius,false,true);if(list.isEmpty())return false;for(var t:list){hit(p,t,base(p)*(float)factor,true,false);if(origin(p).equals("predvestnik_pogibeli"))spread(p,t,4,2);}return true;}
    static void modifier(ServerPlayer p,Holder<Attribute> attr,String name,double amount,AttributeModifier.Operation op,boolean permanent){
        var a=p.getAttribute(attr);if(a==null)return;var key=ClassState.id("druzhinnik_"+name);var old=a.getModifier(key);if(old!=null&&Double.compare(old.amount(),amount)==0&&old.operation()==op)return;
        a.removeModifier(key);if(amount==0)return;var value=new AttributeModifier(key,amount,op);if(permanent)a.addPermanentModifier(value);else a.addTransientModifier(value);
    }
    public static void restore(ServerPlayer p){
        var n=node(p);double[] values=n==null?new double[7]:new double[]{n.hp(),n.damage(),n.armor(),n.toughness(),n.attackSpeed()/100.0,n.movement()/100.0,n.knockback()/100.0};
        for(int i=0;i<7;i++)modifier(p,ATTRIBUTES.get(i),"stage_"+ATTR[i],values[i],i==4||i==5?MUL:ADD,true);
        refreshEffects(p);tickModifiers(p);
    }
    static void tickModifiers(ServerPlayer p){
        String id=id(p);
        double armor=0,speed=0,kb=0,tough=0;
        for(var owner:DruzhinnikClasses.ALL.keySet())if(buff(p,"B",owner))switch(owner){case "druzhinnik"->kb=.30;case "vityaz"->{speed=.15;armor=-.25;}case "strazh"->kb=.50;case "ratnyi_master"->{speed=.25;armor=-.40;}case "groza_rati"->{speed=.30;armor=-.50;}case "ispolin"->{kb=.35;tough=3;}case "proklyatyi_ispolin"->{speed=.25;armor=-.45;}default->{}}
        if(buff(p,"A","nesokrushimyi")){kb=.30;tough=4;}
        double armorFlat=passive(p,"khranitel",2)&&state(p).getLong("StoneArmorUntil")>now(p)?state(p).getInt("StoneArmor"):0;
        if(buff(p,"B","ispolin"))armorFlat+=4;
        modifier(p,Attributes.ARMOR,"active_armor",armor,MUL,false);modifier(p,Attributes.ARMOR,"active_flat_armor",armorFlat,ADD,false);
        modifier(p,Attributes.ARMOR_TOUGHNESS,"active_toughness",tough,ADD,false);
        modifier(p,Attributes.ATTACK_SPEED,"active_attack_speed",speed,MUL,false);modifier(p,Attributes.KNOCKBACK_RESISTANCE,"active_knockback",kb,ADD,false);
    }
    static Holder<MobEffect> effect(String id){return switch(id){case "speed1","speed2"->MobEffects.MOVEMENT_SPEED;case "strength1","strength2"->MobEffects.DAMAGE_BOOST;case "regen1"->MobEffects.REGENERATION;case "resist1","resist2"->MobEffects.DAMAGE_RESISTANCE;case "night1"->MobEffects.NIGHT_VISION;default->null;};}
    static void refreshEffects(ServerPlayer p){
        var n=node(p);var desired=new HashMap<Holder<MobEffect>,Integer>();
        if(n!=null){for(String e:n.effects()){var type=effect(e);if(type!=null)desired.put(type,e.endsWith("2")?1:0);}
            if(n.id().equals("khranitel")&&state(p).getInt("Standing")>=60)desired.put(MobEffects.DAMAGE_RESISTANCE,0);
            if(n.id().equals("proklyatyi_ispolin")&&p.getHealth()<p.getMaxHealth()*.25)desired.put(MobEffects.DAMAGE_BOOST,1);
        }
        var owned=OWNED.computeIfAbsent(p,k->new HashMap<>());
        for(var key:List.copyOf(owned.keySet())){
            var applied=owned.get(key);var live=p.getEffect(key);
            if(live!=applied||live.getDuration()>(key.equals(MobEffects.NIGHT_VISION)?300:60)||live.isInfiniteDuration()){owned.remove(key);continue;}
            if(!desired.containsKey(key)||desired.get(key)!=live.getAmplifier()){p.removeEffect(key);owned.remove(key);}
        }
        for(var e:desired.entrySet()){
            var old=p.getEffect(e.getKey());int amp=e.getValue();int ttl=e.getKey().equals(MobEffects.NIGHT_VISION)?300:60;
            if(old==null){p.addEffect(new MobEffectInstance(e.getKey(),ttl,amp,false,false,true));var live=p.getEffect(e.getKey());if(live!=null)owned.put(e.getKey(),live);}
            else if(old.getAmplifier()<amp||old.getAmplifier()==amp&&!old.isInfiniteDuration()&&old.getDuration()<(ttl==300?220:30)){
                p.addEffect(new MobEffectInstance(e.getKey(),ttl,amp,false,false,true));
                if(owned.containsKey(e.getKey()))owned.put(e.getKey(),p.getEffect(e.getKey()));
            }
        }
        if(owned.isEmpty())OWNED.remove(p);
    }
    public static void tick(ServerPlayer p){
        var n=node(p);if(n==null)return;
        var s=state(p);String id=n.id();
        if(!p.isAlive()||p.isSpectator()){clearSequence(s);return;}
        if(p.onGround()&&p.getDeltaMovement().horizontalDistanceSqr()<.0025&&!p.isSprinting())s.putInt("Standing",Math.min(60,s.getInt("Standing")+1));else s.putInt("Standing",0);
        if(now(p)-s.getLong("ChainAt")>100)s.remove("Chain");
        if(p.getHealth()>=p.getMaxHealth()*.4)s.remove("LowLatched");
        if(p.tickCount%10==0)refreshEffects(p);
        tickModifiers(p);tickSequence(p);DruzhinnikSummons.tick(p);
        if(s.hasUUID("CounterTarget")){
            var target=p.serverLevel().getEntity(s.getUUID("CounterTarget"));s.remove("CounterTarget");
            if(target instanceof LivingEntity t&&legal(p,t)&&safeBehind(p,t)){hit(p,t,base(p)*1.35F,id.equals("klinok_navi"),false);s.remove("DodgeReady");}
        }
        if(p.tickCount%20==0){
            if(id.equals("khranitel_rubezhei")&&s.getInt("Standing")>=60&&s.getLong("ZoneUntil")<=now(p))zone(p,25,6);
            if(s.getLong("ZoneUntil")>now(p)&&s.getString("ZoneDimension").equals(p.level().dimension().location().toString())){
                var center=zoneCenter(s);double radius=s.getDouble("ZoneRadius");String zoneOwner=s.getString("ZoneOwner");boolean plague=zoneOwner.equals("strazh_mora")||zoneOwner.equals("predvestnik_pogibeli");
                ring(p,center,radius,plague);
                for(var t:p.level().getEntitiesOfClass(LivingEntity.class,new net.minecraft.world.phys.AABB(center,center).inflate(radius),v->hostile(p,v)&&v.position().distanceToSqr(center)<=radius*radius).stream().limit(12).toList()){
                    if(plague){infect(p,t,160);if(passive(p,"predvestnik_pogibeli",3)&&CombatTargeting.canControl(p,t))t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,60,0),p);}
                    else if(CombatTargeting.canControl(p,t)&&!ClassControl.resistant(t))t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,30,0),p);
                }
            }
            if(buff(p,"A","voploshchenie_mora"))particles(p,true);
        }
    }
    static double infectionChance(String id){return switch(id){case "chernyi_vityaz"->.25;case "dushegub"->.40;case "tenevoi_voin","kostolom"->.35;case "zhnec_dush","klinok_navi","vladyka_tenei","proklyatyi_ispolin"->.50;case "vestnik_smerti","pozhiratel_zhizni","predvestnik_pogibeli"->.60;case "voploshchenie_mora"->.70;default->0;};}
    static int infectedCount(ServerPlayer p){return Math.min(5,enemies(p,10,false,true).size());}
    static boolean large(LivingEntity t){return t.getType().is(CombatTargeting.BOSS)||t.getMaxHealth()>=100||t.getBbHeight()>=3;}
    static double outgoingMultiplier(ServerPlayer p,LivingEntity target){
        String id=id(p);if(id.isEmpty())return 1;var s=state(p);boolean infected=mor(target);
        double bonus=0;
        switch(id){
            case "ratoborets" -> bonus+=Math.min(.15,s.getInt("Chain")*.03);
            case "chernyi_vityaz" -> {if(infected)bonus+=.15;}
            case "ispolin" -> {if(large(target))bonus+=.15;}
            case "bogatyr" -> {if(large(target))bonus+=.20;}
            case "vestnik_smerti" -> {if(infected){bonus+=.25;if(target.getHealth()<target.getMaxHealth()*.25)bonus+=.20;}if(s.hasUUID("Mark")&&s.getUUID("Mark").equals(target.getUUID())&&s.getLong("MarkUntil")>now(p))bonus+=.25;}
            case "proklyatyi_ispolin" -> {if(infected)bonus+=.50*(1-p.getHealth()/p.getMaxHealth());}
            case "voploshchenie_mora" -> bonus+=infectedCount(p)*.05;
            
            
            
            
            default -> {}
        }
        if(passive(p,"bogatyr",2)&&large(target)&&s.getLong("HeavyUntil")>now(p))bonus+=.15;
        if(passive(p,"proklyatyi_ispolin",3))bonus+=Math.min(.25,s.getDouble("Pain")/100);
        if(passive(p,"zhnec_dush",2))bonus+=Math.min(.20,s.getInt("Souls")*.02);
        if(passive(p,"voevoda",2)&&!p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(6),t->t!=p&&friendly(p,t)).isEmpty())bonus+=.10;
        if(passive(p,"titan_zemli",3))bonus+=s.getInt("Standing")/60.0*.15;
        if(passive(p,"khranitel_rubezhei",2)&&target instanceof Mob mob&&mob.getTarget()==p&&target.getDeltaMovement().dot(p.position().subtract(target.position()))>0)bonus+=.15;
        for(var owner:DruzhinnikClasses.ALL.keySet())if(buff(p,"B",owner))bonus+=switch(owner){case "vityaz"->.25;case "ratnyi_master"->.40;case "groza_rati"->.50;case "kostolom"->.35;case "proklyatyi_ispolin"->.55;case "velikii_voevoda"->.25;case "bogatyr"->.20;default->0;};
        if(buff(p,"A","voploshchenie_mora"))bonus+=.35;
        return 1+bonus;
    }
    static boolean direct(ServerPlayer p,DamageSource source){return source.getEntity() instanceof LivingEntity enemy&&enemy!=p&&source.getDirectEntity()==enemy&&CombatTargeting.canAttack(enemy,p)&&!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)&&!source.is(DamageTypeTags.BYPASSES_EFFECTS);}
    public static double dodgeChance(ServerPlayer p,DamageSource source){
        if(!direct(p,source))return 0;if(HunterClasses.owns(ClassState.data(p)))return HunterCombat.dodgeChance(p,source);double chance=id(p).equals("nebesnyi_vityaz")?.10:0;
        if(passive(p,"druzhinnik",3))chance+=.03;
        if(passive(p,"vityaz",2))chance+=.05;
        if(passive(p,"ratnyi_master",2))chance+=.05;
        if(passive(p,"tenevoi_voin",2))chance+=.10;
        if(passive(p,"nebesnyi_vityaz",2))chance+=.10;
        if(passive(p,"klinok_navi",2))chance+=.12;
        return Math.min(.50,chance);
    }
    public static void dodged(ServerPlayer p,DamageSource source){
        if(HunterClasses.owns(ClassState.data(p))){HunterCombat.dodged(p,source);return;}String id=id(p);if(id.isEmpty()||!direct(p,source))return;var s=state(p);s.putLong("DodgeReady",now(p)+100);
        boolean counter=passive(p,"ratnyi_master",2)||passive(p,"nebesnyi_vityaz",3);
        if(counter&&s.getLong("CounterReady")<=now(p)&&source.getEntity() instanceof LivingEntity enemy&&legal(p,enemy)){s.putUUID("CounterTarget",enemy.getUUID());s.putLong("CounterReady",now(p)+240);}
    }
    public static double criticalChance(ServerPlayer p,LivingEntity target){
        if(id(p).isEmpty())return 0;var s=state(p);boolean infected=mor(target);double chance=switch(id(p)){
            case "vityaz"->.05;
            case "ratnyi_master"->Math.min(.15,s.getInt("Chain")*.03);
            case "tenevoi_voin"->infected?.20:0;
            case "klinok_navi"->infected?.30:0;
            case "groza_rati"->s.getInt("ChargedHits")%5==4?1:0;
            default->0;
        };
        if(passive(p,"ratoborets",3)&&s.getInt("Chain")>=5)chance+=.10;if(infected&&passive(p,"chernyi_vityaz",2))chance+=.10;if(passive(p,"proklyatyi_ispolin",2)&&p.getHealth()<p.getMaxHealth()*.30)chance+=.20;return Math.min(1,chance);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void critical(CriticalHitEvent e){
        if(!(e.getEntity() instanceof ServerPlayer p)||!(e.getTarget() instanceof LivingEntity t)||id(p).isEmpty()||!legal(p,t))return;
        var s=state(p);boolean crit=e.isCriticalHit();s.putBoolean("Critical",crit);s.putUUID("CriticalTarget",t.getUUID());s.putLong("CriticalAt",now(p));
        if(!crit)return;
        double bonus=id(p).equals("groza_rati")?.25:0;if(passive(p,"tenevoi_voin",3)&&s.getLong("DodgeReady")>now(p))bonus+=.25;if(passive(p,"vestnik_smerti",2)&&t.getHealth()<t.getMaxHealth()*.35)bonus+=.25;
        if(bonus>0)e.setDamageMultiplier((float)(e.getDamageMultiplier()*(1+bonus)));
    }
    @SubscribeEvent public static void attack(AttackEntityEvent e){
        if(e.getEntity() instanceof ServerPlayer p&&!id(p).isEmpty()){var s=state(p);s.putBoolean("Charged",p.getAttackStrengthScale(.5F)>=.9F);s.putLong("AttackAt",now(p));}
    }
    static boolean ordinary(ServerPlayer p,DamageSource source){return source.getDirectEntity()==p&&source.is(DamageTypes.PLAYER_ATTACK)&&!secondary(p)&&!ClassUltimateRuntime.secondary(p);}
    static boolean criticalHit(ServerPlayer p,LivingEntity target){var s=state(p);return s.getBoolean("Critical")&&s.hasUUID("CriticalTarget")&&s.getUUID("CriticalTarget").equals(target.getUUID())&&now(p)-s.getLong("CriticalAt")<=1;}
    public static float penetration(DamageSource source,LivingEntity t){
        float add=HunterCombat.penetration(source,t)+(t.getPersistentData().getLong("WarriorCrushedUntil")>t.level().getGameTime()?.15F:0);
        if(source.getEntity() instanceof ServerPlayer p&&!id(p).isEmpty()&&mor(t)){
            if(id(p).equals("kostolom"))add+=.15F;if(passive(p,"kostolom",2))add+=.10F;
            if(id(p).equals("klinok_navi")&&criticalHit(p,t))add+=.20F;
        }
        if(source.getEntity() instanceof ServerPlayer p&&passive(p,"ispolin",3)&&Runes.heavy(p.getMainHandItem()))add+=.10F;
        return add;
    }
    @SubscribeEvent public static void outgoing(LivingIncomingDamageEvent e){
        if(e.getEntity().level().isClientSide||e.getAmount()<=0)return;
        if(e.getSource().getEntity() instanceof ServerPlayer p&&ordinary(p,e.getSource())&&!id(p).isEmpty()&&legal(p,e.getEntity())){
            var s=state(p);String id=id(p);double mult=outgoingMultiplier(p,e.getEntity());
            if(s.getLong("DodgeReady")>now(p)){if(passive(p,"vityaz",3))mult+=.20;if(id.equals("nebesnyi_vityaz"))mult+=.30;}
            if(passive(p,"strazh",2)&&s.getLong("BlockReady")>now(p))mult+=.15;
            if(id.equals("velikii_voevoda")&&s.getInt("Blocks")>=3)mult+=.40;
            if(passive(p,"velikii_voevoda",3)&&s.getLong("BlockReady")>now(p))mult+=.15;
            if(passive(p,"kostolom",3))mult+=Math.min(.30,s.getDouble("Pain")/100);
            if(passive(p,"velikii_voevoda",2)&&s.getLong("CloneHitUntil")>now(p))mult+=.15;
            e.setAmount((float)(e.getAmount()*mult+retaliationValue(p)));
        }
        if(e.getSource().getEntity() instanceof LivingEntity attacker){
            double boost=0;
            for(var owner:attacker.level().getEntitiesOfClass(ServerPlayer.class,attacker.getBoundingBox().inflate(12))){
                if(!friendly(owner,attacker)||!hostile(owner,e.getEntity()))continue;String id=id(owner);
                if(id.equals("voevoda")&&attacker!=owner&&owner.distanceToSqr(attacker)<=64)boost+=.10;
                if(owner.distanceToSqr(attacker)<=144){if(id.equals("vladyka_rati"))boost+=.15;if(passive(owner,"vladyka_rati",2)&&attacker!=owner)boost+=.05;}
                if(owner.distanceToSqr(attacker)<=144){if(buff(owner,"B","voevoda"))boost+=.15;if(buff(owner,"B","vladyka_rati"))boost+=.20;}
            }
            if(boost>0)e.setAmount((float)(e.getAmount()*(1+Math.min(.50,boost))));
        }
    }
    @SubscribeEvent public static void shieldWear(LivingShieldBlockEvent e){
        if(!(e.getEntity() instanceof ServerPlayer p)||!e.getBlocked()||e.getBlockedDamage()<=0)return;
        float factor=switch(id(p)){case "strazh"->.85F;case "zastupnik"->.75F;default->1;};if(factor<1)e.setShieldDamage(e.shieldDamage()*factor);
    }
    public static void block(ServerPlayer p,LivingEntity enemy,float prevented){
        String id=id(p);if(id.isEmpty()||!hostile(p,enemy)||prevented<=0)return;var s=state(p);
        s.putLong("BlockReady",now(p)+100);if(id.equals("voevoda")||passive(p,"voevoda",3))s.putLong("SpiritBlock",now(p)+100);
        if((Set.of("khranitel","zastupnik","nesokrushimyi").contains(id)||learnedFrom(p,"khranitel",0)||learnedFrom(p,"zastupnik",1)||learnedFrom(p,"nesokrushimyi",1))&&s.getInt("Blocks")<5){s.putInt("Blocks",s.getInt("Blocks")+1);s.putDouble("Blocked",Math.min(120,s.getDouble("Blocked")+prevented));}
        if(id.equals("velikii_voevoda"))s.putInt("Blocks",Math.min(3,s.getInt("Blocks")+1));
        if(passive(p,"khranitel",2)){s.putInt("StoneArmor",Math.min(3,s.getLong("StoneArmorUntil")>now(p)?s.getInt("StoneArmor")+1:1));s.putLong("StoneArmorUntil",now(p)+120);}
        double chance=switch(id){case "oskvernennyi_strazh"->.30;case "strazh_mora"->.50;case "predvestnik_pogibeli"->1;default->0;};
        if(chance>0&&p.getRandom().nextDouble()<chance)infect(p,enemy,160);
        if(passive(p,"oskvernennyi_strazh",2)&&mor(enemy)&&s.getLong("AbsorbReady")<=now(p)){
            int count=(s.getInt("InfectedBlocks")+1)%3;s.putInt("InfectedBlocks",count);
            if(count==0){p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,160,0));s.putLong("AbsorbReady",now(p)+400);}
        }
        if(passive(p,"strazh_mora",3)&&mor(enemy)){s.putInt("DarkBlocks",Math.min(3,s.getLong("DarkUntil")>now(p)?s.getInt("DarkBlocks")+1:1));s.putLong("DarkUntil",now(p)+120);}
        if(passive(p,"zastupnik",3))shorten(p,"zastupnik",0,20);if(passive(p,"nesokrushimyi",3))shorten(p,"nesokrushimyi",0,20);
    }
    static void shorten(ServerPlayer p,int slot,int ticks){shorten(p,id(p),slot,ticks);}
    static void shorten(ServerPlayer p,String owner,int slot,int ticks){
        var n=DruzhinnikClasses.ALL.get(owner);if(n==null)return;var cd=ClassState.data(p).getCompound("Cooldowns");String key=n.skills().get(slot);long before=cd.getLong(key);
        if(before>now(p)){cd.putLong(key,Math.max(now(p),before-ticks));ClassState.sync(p);}
    }
    static void recordDamage(ServerPlayer p,float amount){
        var s=state(p);var old=s.getList("RecentDamage",10);var next=new ListTag();
        for(int i=0;i<old.size();i++){var row=old.getCompound(i);if(now(p)-row.getLong("Tick")<=160&&next.size()<24)next.add(row.copy());}
        var row=new CompoundTag();row.putLong("Tick",now(p));row.putFloat("Amount",amount);next.add(row);s.put("RecentDamage",next);
    }
    static float recentDamage(ServerPlayer p){var list=state(p).getList("RecentDamage",10);float damage=0;for(int i=0;i<list.size();i++){var row=list.getCompound(i);if(now(p)-row.getLong("Tick")<=160)damage+=row.getFloat("Amount");}return Math.min(120,damage);}
    static boolean elemental(DamageSource source){return source.is(DamageTypeTags.IS_FIRE)||source.is(DamageTypes.FREEZE)||source.is(DamageTypes.LIGHTNING_BOLT)||source.is(DamageTypes.MAGIC);}
    static String element(DamageSource source){return source.is(DamageTypeTags.IS_FIRE)?"fire":source.is(DamageTypes.FREEZE)?"ice":source.is(DamageTypes.LIGHTNING_BOLT)?"lightning":"magic";}
    @SubscribeEvent public static void defense(LivingDamageEvent.Pre e){
        if(e.getNewDamage()<=0||e.getEntity().level().isClientSide||e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)||e.getSource().is(DamageTypeTags.BYPASSES_EFFECTS))return;
        float amount=e.getNewDamage();
        if(e.getEntity() instanceof ServerPlayer p&&!id(p).isEmpty()){
            String id=id(p);var s=state(p);boolean direct=direct(p,e.getSource());boolean infected=e.getSource().getEntity() instanceof LivingEntity t&&mor(t);
            if(direct&&(passive(p,"druzhinnik",2)||passive(p,"strazh",3))){int hits=(s.getInt("TakenHits")+1)%4;s.putInt("TakenHits",hits);if(hits==0)amount*=passive(p,"strazh",3)?.80F:.85F;}
            if(infected)amount*=switch(id){case "oskvernennyi_strazh"->.85F;case "strazh_mora"->.80F;case "predvestnik_pogibeli"->.70F;default->1;};
            if(direct)amount*=switch(id){case "tenevoi_voin"->1.10F;case "klinok_navi"->1.20F;case "vladyka_tenei"->1.15F;default->1;};
            if(id.equals("voploshchenie_mora"))amount*=1-infectedCount(p)*.03F;
            for(var owner:DruzhinnikClasses.ALL.keySet())if(buff(p,"B",owner))amount*=switch(owner){case "druzhinnik"->.85F;case "strazh"->.75F;case "oskvernennyi_strazh"->.80F;case "strazh_mora"->.80F;case "velikii_voevoda"->.90F;default->1;};
            if(buff(p,"A","nesokrushimyi"))amount*=.55F;
            if(buff(p,"A","voploshchenie_mora"))amount*=.80F;
            if(passive(p,"strazh_mora",3)&&s.getLong("DarkUntil")>now(p))amount*=1-.05F*s.getInt("DarkBlocks");
            if(passive(p,"khranitel",3)&&elemental(e.getSource())&&s.getLong("ElementUntil")>now(p)&&s.getString("Element").equals(element(e.getSource())))amount*=.85F;
            if(id.equals("khranitel_rubezhei"))amount=DruzhinnikSummons.guard(p,e.getSource(),amount);
        }
        for(var owner:e.getEntity().level().getEntitiesOfClass(ServerPlayer.class,e.getEntity().getBoundingBox().inflate(12))){
            if(!friendly(owner,e.getEntity())||id(owner).isEmpty())continue;String id=id(owner);
            if(id.equals("vladyka_rati")&&owner!=e.getEntity()&&owner.distanceToSqr(e.getEntity())<=144)amount*=.90F;
            if(insideZone(owner,e.getEntity()))amount*=switch(state(owner).getString("ZoneOwner")){case "khranitel"->.80F;case "zastupnik"->.75F;case "khranitel_rubezhei"->passive(owner,"khranitel_rubezhei",3)?.70F:.80F;default->1;};
        }
        if(!SHARING.get()&&amount>0&&e.getSource().getEntity() instanceof LivingEntity enemy){
            for(var owner:e.getEntity().level().getEntitiesOfClass(ServerPlayer.class,e.getEntity().getBoundingBox().inflate(6))){
                if(owner==e.getEntity()||!passive(owner,"zastupnik",2)||!friendly(owner,e.getEntity())||!hostile(owner,enemy))continue;
                float portion=Math.min(amount*.15F,Math.max(0,owner.getHealth()-1));if(portion<=0)continue;SHARING.set(true);try{if(owner.hurt(e.getSource(),portion))amount-=portion;}finally{SHARING.remove();}break;
            }
        }
        e.setNewDamage(Math.max(0,amount));
    }
    @SubscribeEvent public static void afterDamage(LivingDamageEvent.Post e){
        if(e.getNewDamage()<=0||e.getEntity().level().isClientSide)return;
        if(e.getEntity() instanceof ServerPlayer p&&!id(p).isEmpty()){
            String id=id(p);var s=state(p);float amount=e.getNewDamage();recordDamage(p,amount);
            if(passive(p,"khranitel",3)&&elemental(e.getSource())){s.putString("Element",element(e.getSource()));s.putLong("ElementUntil",now(p)+160);}
            if(passive(p,"bogatyr",2)&&amount>=6)s.putLong("HeavyUntil",now(p)+100);
            if(passive(p,"kostolom",3)||passive(p,"proklyatyi_ispolin",3))s.putDouble("Pain",Math.min(30,s.getDouble("Pain")+amount));
            if(passive(p,"nesokrushimyi",2)&&amount>=8&&s.getLong("AbsorbReady")<=now(p)){p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,120,0));s.putLong("AbsorbReady",now(p)+400);}
            double threshold=id.equals("nesokrushimyi")?.25:.30;int cd=id.equals("strazh")?1200:1800;
            if(Set.of("strazh","bogatyr","nesokrushimyi").contains(id)&&p.isAlive()&&!s.getBoolean("LowLatched")&&p.getHealth()<p.getMaxHealth()*threshold&&p.getHealth()+amount>=p.getMaxHealth()*threshold&&s.getLong("LowReady")<=now(p)){
                p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,id.equals("nesokrushimyi")?160:200,id.equals("strazh")?0:1));s.putBoolean("LowLatched",true);s.putLong("LowReady",now(p)+cd);
            }
            if(direct(p,e.getSource())&&e.getSource().getEntity() instanceof LivingEntity enemy&&legal(p,enemy)){
                if(buff(p,"B","oskvernennyi_strazh"))infect(p,enemy,160);
                if(buff(p,"B","strazh_mora")&&s.getLong("ReflectReady")<=now(p)){s.putLong("ReflectReady",now(p)+10);hit(p,enemy,amount*.20F,passive(p,"strazh_mora",2),false);}
            }
        }
        if(e.getSource().getEntity() instanceof ServerPlayer p&&!id(p).isEmpty()&&ordinary(p,e.getSource())&&legal(p,e.getEntity())){
            String id=id(p);var s=state(p);var target=e.getEntity();boolean infected=mor(target),crit=criticalHit(p,target),dodged=s.getLong("DodgeReady")>now(p);
            boolean charged=s.getBoolean("Charged")&&now(p)-s.getLong("AttackAt")<=1;
            if(charged&&(!s.contains("ChargedCountAt")||s.getLong("ChargedCountAt")!=now(p))){s.putLong("ChargedCountAt",now(p));s.putInt("ChargedHits",(s.getInt("ChargedHits")+1)%20);if(id.equals("ratoborets")||passive(p,"ratoborets",3)){s.putInt("Chain",Math.min(5,s.getInt("Chain")+1));s.putLong("ChainAt",now(p));}}
            if(id.equals("ratnyi_master")){s.putInt("Chain",Math.min(5,s.getInt("Chain")+1));s.putLong("ChainAt",now(p));}
            if(retaliationValue(p)>0)consumeRetaliation(p);
            if(id.equals("velikii_voevoda")&&s.getInt("Blocks")>=3)s.remove("Blocks");
            if(id.equals("velikii_voevoda")&&crit)heal(p,1);
            s.remove("BlockReady");s.remove("DodgeReady");s.remove("Pain");
            if(p.getRandom().nextDouble()<infectionChance(id))infect(p,target,160);
            if(buff(p,"B","ratoborets")||passive(p,"ratoborets",2)&&p.getRandom().nextDouble()<.15)fire(target);
            if(buff(p,"B","ratnyi_master"))fire(target);
            if(infected&&passive(p,"oskvernennyi_strazh",3)&&p.getRandom().nextDouble()<.20)target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,100,0),p);
            if(id.equals("titan_zemli")&&charged&&s.getInt("ChargedHits")%4==0&&(!s.contains("WaveAt")||s.getLong("WaveAt")!=now(p))){s.putLong("WaveAt",now(p));for(var t:enemies(p,4,false,false))if(t!=target)hit(p,t,e.getNewDamage()*.30F*(passive(p,2)?1.2F:1),false,false);}
            if(id.equals("vladyka_tenei")&&infected){s.putInt("ShadowHits",(s.getInt("ShadowHits")+1)%4);if(s.getInt("ShadowHits")==0){DruzhinnikSummons.blade(p,target,e.getNewDamage()*.40F,1,true);spread(p,target,3,1);}}
            if(crit&&passive(p,"groza_rati",2)&&p.getRandom().nextDouble()<.20){
                p.serverLevel().sendParticles(ParticleTypes.ELECTRIC_SPARK,target.getX(),target.getY()+1,target.getZ(),24,.2,.8,.2,.12);hit(p,target,base(p)*.35F,false,false);
            }
            if(crit&&infected&&passive(p,"vestnik_smerti",3))extendMor(p,target,40);
            if(passive(p,"klinok_navi",3)&&infected&&dodged)hit(p,target,base(p)*.30F,true,false);
            double life=switch(id){case "dushegub"->.08;case "zhnec_dush"->.12;case "pozhiratel_zhizni"->.15;default->0;};
            if(infected&&(life>0||buff(p,"B","dushegub")||buff(p,"B","pozhiratel_zhizni"))){if(buff(p,"B","dushegub")||buff(p,"B","pozhiratel_zhizni"))life+=.15;float healing=(float)Math.min(8,e.getNewDamage()*life);if(passive(p,"pozhiratel_zhizni",2))p.setAbsorptionAmount(Math.min(8,p.getAbsorptionAmount()+Math.max(0,p.getHealth()+healing-p.getMaxHealth())));heal(p,healing);if(passive(p,"dushegub",3)||passive(p,"pozhiratel_zhizni",3))extendMor(p,target,40);}
            DruzhinnikSummons.repeat(p,target,e.getNewDamage());
        }
    }
    static void spread(ServerPlayer p,LivingEntity victim,double radius,int limit){
        int count=0;for(var t:p.level().getEntitiesOfClass(LivingEntity.class,victim.getBoundingBox().inflate(radius),v->v!=victim&&hostile(p,v)&&v.distanceToSqr(victim)<=radius*radius)){if(count++>=limit)break;infect(p,t,160);}
    }
    @SubscribeEvent public static void death(LivingDeathEvent e){
        if(!(e.getSource().getEntity() instanceof ServerPlayer p)||id(p).isEmpty()||!ClassXpService.hostile(p,e.getEntity()))return;
        String id=id(p);boolean infected=mor(e.getEntity());var s=state(p);
        if(id.equals("vityaz"))p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,160,0));
        if(id.equals("voevoda"))p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST,200,0));
        if(passive(p,"groza_rati",3)&&buff(p,"B","groza_rati"))extendBuff(p,"B","groza_rati",40);
        if(passive(p,"vladyka_rati",3))shorten(p,"vladyka_rati",0,40);
        if(!infected)return;
        if(passive(p,"dushegub",2)){shorten(p,"dushegub",0,40);shorten(p,"dushegub",1,40);}
        if(passive(p,"zhnec_dush",3))heal(p,2);
        if(passive(p,"vladyka_tenei",3))DruzhinnikSummons.extendDoubles(p,40);
        if(passive(p,"voploshchenie_mora",3)&&buff(p,"A","voploshchenie_mora"))extendBuff(p,"A","voploshchenie_mora",40);
        switch(id){

            case "zhnec_dush" -> {s.putInt("Souls",Math.min(10,s.getInt("Souls")+1));p.addEffect(new MobEffectInstance(MobEffects.REGENERATION,120,1));}
            case "pozhiratel_zhizni" -> heal(p,3);


            case "predvestnik_pogibeli" -> spread(p,e.getEntity(),passive(p,2)?5:3,passive(p,2)?4:2);
            default -> {}
        }
    }
    static void heal(ServerPlayer p,float amount){if(amount<=0||!p.isAlive())return;CLASS_HEAL.add(p.getUUID());try{p.heal(amount);}finally{CLASS_HEAL.remove(p.getUUID());}}
    public static void naturalHeal(net.minecraft.world.entity.player.Player player,float amount){
        if(!(player instanceof ServerPlayer p)){player.heal(amount);return;}
        NATURAL_HEAL.add(p.getUUID());try{p.heal(amount);}finally{NATURAL_HEAL.remove(p.getUUID());}
    }
    @SubscribeEvent public static void healing(LivingHealEvent e){
        if(e.getAmount()<=0||e.getEntity().level().isClientSide)return;
        if(mor(e.getEntity())&&e.getEntity().getPersistentData().getLong("WarriorIncurableUntil")>e.getEntity().level().getGameTime())e.setAmount(e.getAmount()*.85F);
        if(!(e.getEntity() instanceof ServerPlayer p)||CLASS_HEAL.contains(p.getUUID())||id(p).isEmpty())return;
        String id=id(p);boolean natural=NATURAL_HEAL.contains(p.getUUID());
        float factor=switch(id){
            case "chernyi_vityaz"->.85F;case "oskvernennyi_strazh"->natural?.75F:1;
            case "dushegub"->.70F;case "kostolom"->natural?.65F:1;case "strazh_mora"->natural?.60F:1;
            case "zhnec_dush"->.50F;case "vestnik_smerti"->.60F;
            case "pozhiratel_zhizni"->natural?0:.50F;case "proklyatyi_ispolin"->natural?0:.65F;
            case "voploshchenie_mora"->infectedCount(p)==0?.40F:1;case "predvestnik_pogibeli"->natural?0:.70F;default->1;
        };
        e.setAmount(e.getAmount()*factor);
    }
    @SubscribeEvent public static void effectAdded(MobEffectEvent.Added e){
        if(!(e.getEntity() instanceof ServerPlayer p)||!passive(p,"ispolin",2))return;
        var effect=e.getEffectInstance();if(effect!=null&&effect.getEffect().equals(MobEffects.MOVEMENT_SLOWDOWN)&&!effect.isInfiniteDuration())effect.duration=Math.max(1,effect.getDuration()/2);
    }
    private DruzhinnikCombat(){}
}
