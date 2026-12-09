package org.slavicmyths.rpg.classes;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.combat.WeaponProjectile;
import org.slavicmyths.morozko.FrostWorld;
import org.slavicmyths.registry.ModEffects;

/** Server-owned spells. Fixed skill IDs, persistent cooldowns, bounded transient encounters. */
@EventBusSubscriber(modid="slavicmyths")
public final class MageCombat {
    private static final net.minecraft.resources.ResourceLocation HP=ClassState.id("mage_class_health"),SPEED=ClassState.id("mage_class_attack_speed");
    private static final Map<UUID,State> ACTIVE=new HashMap<>();
    private static final Set<UUID> SECONDARY=new HashSet<>();
    private record Buff(long until,double power,double range) {}
    private record Puppet(UUID mob,UUID target,UUID previous,long until) {}
    private static final class State {
        final String dimension,ownerClass;
        final List<Bolt> bolts=new ArrayList<>();
        final List<Field> fields=new ArrayList<>();
        final List<Puppet> puppets=new ArrayList<>();
        final List<UUID> blades=new ArrayList<>();
        final Map<String,Buff> buffs=new HashMap<>();
        UUID target;long passiveReady;
        State(ServerPlayer p){dimension=p.level().dimension().location().toString();ownerClass=id(p);}
    }
    private static final class Bolt {
        final String type;final Vec3 velocity;final double power;final int duration;Vec3 at;int life;
        Bolt(String type,Vec3 at,Vec3 velocity,double power,int duration,int life){this.type=type;this.at=at;this.velocity=velocity;this.power=power;this.duration=duration;this.life=life;}
    }
    private record Field(String type,Vec3 at,long until,long impact,double radius,double power,int duration) {}
    private static String id(ServerPlayer p){var n=MageClasses.current(ClassState.data(p));return n==null?"":n.id();}
    static boolean owns(ServerPlayer p){return MageClasses.owns(ClassState.data(p));}
    static boolean valid(ServerPlayer p,String ownerClass){return p!=null&&p.isAlive()&&!p.isSpectator()&&id(p).equals(ownerClass);}
    static double passive(ServerPlayer p,String mechanic){return MageClasses.passive(ClassState.data(p),mechanic);}
    private static boolean legal(ServerPlayer p,LivingEntity t){
        return t!=null&&t.isAlive()&&!(t instanceof Player)&&!MageSummons.owned(t)&&!CombatTargeting.sceneProtected(t)
            &&CombatTargeting.canAttack(p,t,CombatTargeting.Context.AREA)
            &&CombatTargeting.isHostileTo(p,t);
    }
    static boolean targetLegal(ServerPlayer p,LivingEntity t){return legal(p,t);}
    private static State state(ServerPlayer p){
        var s=ACTIVE.get(p.getUUID());String dimension=p.level().dimension().location().toString();
        if(s!=null&&(!s.dimension.equals(dimension)||!s.ownerClass.equals(id(p)))){clear(p);s=null;}
        if(s==null){s=new State(p);ACTIVE.put(p.getUUID(),s);}return s;
    }
    public static void clear(ServerPlayer p){
        var s=ACTIVE.remove(p.getUUID());if(s!=null&&s.dimension.equals(p.level().dimension().location().toString())){
            for(var id:s.blades){var e=p.serverLevel().getEntity(id);if(e!=null)e.discard();}
            for(var puppet:s.puppets)release(p,puppet);
        }
        MageSummons.clear(p);SECONDARY.remove(p.getUUID());
    }
    private static void attribute(ServerPlayer p,net.minecraft.core.Holder<Attribute> a,net.minecraft.resources.ResourceLocation key,double value,AttributeModifier.Operation op){
        var attr=p.getAttribute(a);if(attr==null)return;attr.removeModifier(key);if(value!=0)attr.addPermanentModifier(new AttributeModifier(key,value,op));
    }
    public static void restore(ServerPlayer p){
        var n=MageClasses.current(ClassState.data(p));
        attribute(p,Attributes.MAX_HEALTH,HP,n==null?0:n.health(),AttributeModifier.Operation.ADD_VALUE);
        attribute(p,Attributes.ATTACK_SPEED,SPEED,n==null?0:passive(p,"attack_speed"),AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }
    private static SimpleParticleType particles(String type){return switch(type){
        case "fire","meteor"->ParticleTypes.FLAME;case "ice","rune_stone"->ParticleTypes.SNOWFLAKE;
        case "water"->ParticleTypes.SPLASH;case "rune_mor","mor_summon","nav","drain"->ParticleTypes.WITCH;
        case "chain","storm","great_storm"->ParticleTypes.ELECTRIC_SPARK;case "blade","death_wave"->ParticleTypes.CRIT;
        default->ParticleTypes.ENCHANT;
    };}
    private static void burst(ServerPlayer p,String type,Vec3 at,int count){p.serverLevel().sendParticles(particles(type),at.x,at.y,at.z,count,.3,.3,.3,.02);}
    private static void ring(ServerPlayer p,String type,Vec3 at,double r){for(int i=0;i<16;i++){double a=i*Math.PI/8;p.serverLevel().sendParticles(particles(type),at.x+r*Math.cos(a),at.y+.12,at.z+r*Math.sin(a),1,0,0,0,0);}}
    private static boolean loaded(ServerPlayer p,Vec3 at){return p.serverLevel().hasChunkAt(BlockPos.containing(at))&&p.serverLevel().getWorldBorder().isWithinBounds(BlockPos.containing(at));}
    private static List<LivingEntity> enemies(ServerPlayer p,Vec3 at,double range,int limit,boolean sight){
        return p.serverLevel().getEntitiesOfClass(LivingEntity.class,new AABB(at,at).inflate(range),t->legal(p,t)&&t.position().distanceToSqr(at)<=range*range&&(!sight||p.hasLineOfSight(t)))
            .stream().sorted(Comparator.comparingDouble(t->t.position().distanceToSqr(at))).limit(limit).toList();
    }
    private static List<LivingEntity> allies(ServerPlayer p,double range){
        if(range<=0)return List.of(p);
        var list=new ArrayList<LivingEntity>();list.add(p);
        list.addAll(p.serverLevel().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(range),t->t!=p&&t.isAlive()&&p.distanceToSqr(t)<=range*range&&(ClassUltimateRuntime.friendly(p,t)||MageSummons.belongs(t,p))).stream().limit(12).toList());return list;
    }
    private static LivingEntity ray(ServerPlayer p,Vec3 from,Vec3 end){
        var block=p.serverLevel().clip(new ClipContext(from,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
        double distance=from.distanceToSqr(block.getLocation());LivingEntity result=null;
        for(var t:p.serverLevel().getEntitiesOfClass(LivingEntity.class,new AABB(from,end).inflate(.5),v->legal(p,v))){
            var hit=t.getBoundingBox().inflate(.20).clip(from,end);if(hit.isPresent()&&from.distanceToSqr(hit.get())<distance){distance=from.distanceToSqr(hit.get());result=t;}
        }return result;
    }
    private static LivingEntity target(ServerPlayer p,double range){var start=p.getEyePosition();return ray(p,start,start.add(p.getLookAngle().scale(range)));}
    private static Vec3 aim(ServerPlayer p,double range){var start=p.getEyePosition();var end=start.add(p.getLookAngle().scale(range));var t=ray(p,start,end);if(t!=null)return t.position();return p.serverLevel().clip(new ClipContext(start,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p)).getLocation();}
    static void focus(ServerPlayer p,LivingEntity t){if(!legal(p,t))return;var s=state(p);s.target=t.getUUID();MageSummons.focus(p,t);}
    static LivingEntity focused(ServerPlayer p){
        var s=ACTIVE.get(p.getUUID());if(s==null||s.target==null)return null;
        var e=p.serverLevel().getEntity(s.target);return e instanceof LivingEntity t&&legal(p,t)&&p.distanceToSqr(t)<=1024?t:null;
    }
    private static float hit(ServerPlayer p,LivingEntity t,double amount){
        if(!legal(p,t)||amount<=0||!Double.isFinite(amount))return 0;
        float before=t.getHealth()+t.getAbsorptionAmount();boolean nested=!SECONDARY.add(p.getUUID());
        try{
            if(!t.hurt(p.damageSources().indirectMagic(p,p),(float)Math.min(80,amount)))return 0;
            return Math.max(0,before-t.getHealth()-t.getAbsorptionAmount());
        }finally{if(!nested)SECONDARY.remove(p.getUUID());}
    }
    static float summonHit(ServerPlayer p,LivingEntity summon,LivingEntity t,double amount){return hit(p,t,amount*(1+aura(summon,t)));}
    private static void effect(ServerPlayer p,LivingEntity t,net.minecraft.core.Holder<MobEffect> effect,int ticks,int amp){if(legal(p,t)&&ticks>0)t.addEffect(new MobEffectInstance(effect,ticks,amp),p);}
    private static void impact(ServerPlayer p,String type,LivingEntity t,double damage,int duration,Vec3 at){
        if(!legal(p,t))return;float dealt=hit(p,t,damage);focus(p,t);
        if(dealt>0)switch(type){
            case "chain"->lightning(p,t.position());
            case "fire"->{if(!CombatTargeting.controlResistant(t))t.igniteForSeconds(Math.max(1,duration/20));}
            case "ice","rune_slow"->effect(p,t,MobEffects.MOVEMENT_SLOWDOWN,ClassControl.resistant(t)?Math.max(10,duration/2):duration,ClassControl.resistant(t)?0:1);
            case "rune_stone"->{if(CombatTargeting.canControl(p,t))ClassControl.apply(t,duration,false);}
            case "rune_mor"->effect(p,t,ModEffects.MOROVA_PLAGUE,duration,0);
            case "rune_weak"->effect(p,t,MobEffects.WEAKNESS,duration,1);
            case "water"->{if(CombatTargeting.canControl(p,t)&&!ClassControl.resistant(t)){Vec3 dir=t.position().subtract(p.position());t.knockback(.75,-dir.x,-dir.z);}}
            default->{}
        }
        burst(p,type,at,10);
    }
    private static void lightning(ServerPlayer p,Vec3 at){if(!loaded(p,at))return;var bolt=EntityType.LIGHTNING_BOLT.create(p.serverLevel());if(bolt!=null){bolt.setPos(at);bolt.setVisualOnly(true);p.serverLevel().addFreshEntity(bolt);}}
    private static boolean bolt(ServerPlayer p,State s,String type,double range,double power,int duration,int count){
        if(s.bolts.size()+count>12)return false;
        Vec3 forward=p.getLookAngle(),side=new Vec3(-forward.z,0,forward.x).normalize();
        for(int i=0;i<count;i++){
            String element=type.equals("elements")?List.of("fire","ice","chain").get(i%3):type;
            Vec3 from=p.getEyePosition().add(side.scale((i-(count-1)*.5)*.24));
            Vec3 velocity=forward.add(side.scale((i-(count-1)*.5)*.035)).normalize().scale(1.15);
            s.bolts.add(new Bolt(element,from,velocity,power/(count>1?1.5:1),duration,(int)Math.ceil(range/1.15)));
        }return true;
    }
    private static boolean runes(ServerPlayer p,State s,MageClasses.Skill skill,double power,int duration){
        if(s.fields.size()+skill.count()>16)return false;
        Vec3 center=aim(p,skill.range());var placed=new ArrayList<Field>();long now=ClassState.now(p);double spread=skill.count()>5?3.5:2.6;
        for(int i=0;i<skill.count();i++){
            double angle=2*Math.PI*i/skill.count();Vec3 requested=skill.count()==1?center:center.add(spread*Math.cos(angle),0,spread*Math.sin(angle));
            Vec3 at=FrostWorld.safe(p.serverLevel(),requested,.4F,.3F,2);if(at==null||p.distanceToSqr(at.x,at.y,at.z)>(skill.range()+4)*(skill.range()+4)||placed.stream().anyMatch(f->f.at().distanceToSqr(at)<2.25))continue;
            String type=skill.mechanic().equals("rune_field")?List.of("rune_slow","rune_stone","rune_mor","rune_weak").get(i%4):skill.mechanic();
            placed.add(new Field(type,at,now+duration,now+8,1.5,power,Math.max(35,Math.min(120,duration/2))));
        }
        if(placed.isEmpty()||skill.mechanic().equals("rune_field")&&skill.count()>=5&&placed.size()<5)return false;s.fields.addAll(placed);for(var f:placed)ring(p,f.type(),f.at(),f.radius());return true;
    }
    private static boolean chain(ServerPlayer p,LivingEntity first,double power,int count){
        if(first==null)return false;var seen=new HashSet<UUID>();LivingEntity t=first;
        for(int i=0;t!=null&&i<count;i++){seen.add(t.getUUID());impact(p,"chain",t,power*Math.pow(.82,i),0,t.getEyePosition());var from=t;t=enemies(p,t.position(),6,8,false).stream().filter(v->!seen.contains(v.getUUID())&&from.hasLineOfSight(v)).findFirst().orElse(null);}return true;
    }
    private static boolean blades(ServerPlayer p,State s,LivingEntity target,double damage,int count){
        if(target==null||s.blades.size()+count>12)return false;
        ItemStack held=p.getMainHandItem().isEmpty()?new ItemStack(Items.IRON_SWORD):p.getMainHandItem().copyWithCount(1);
        var prepared=new ArrayList<WeaponProjectile>();Vec3 dir=p.getLookAngle(),side=new Vec3(-dir.z,0,dir.x).normalize();
        for(int i=0;i<count;i++){Vec3 at=p.getEyePosition().add(side.scale((i-(count-1)*.5)*.50)).add(0,.15,0);var projectile=new WeaponProjectile(p.serverLevel(),p,held.copy(),false,true);projectile.configureSummonedSabre(target.getUUID(),(float)damage);projectile.setPos(at);if(!p.serverLevel().noCollision(projectile))return false;Vec3 v=target.getEyePosition().subtract(at).normalize();projectile.shoot(v.x,v.y,v.z,.85F,0);prepared.add(projectile);}
        var added=new ArrayList<WeaponProjectile>();for(var b:prepared){if(!p.serverLevel().addFreshEntity(b)){added.forEach(Entity::discard);return false;}added.add(b);}for(var b:added)s.blades.add(b.getUUID());focus(p,target);return true;
    }
    private static boolean puppets(ServerPlayer p,State s,MageClasses.Skill skill,int duration){
        var t=target(p,skill.range());if(t==null)return false;var selected=enemies(p,t.position(),5,skill.count()+2,true);
        int n=0;for(var v:selected){if(n>=skill.count()||s.puppets.size()>=4)break;if(!(v instanceof Mob mob)||CombatTargeting.controlResistant(v)||!CombatTargeting.canControl(p,v)||controlled(v.getUUID())||!legal(p,v))continue;
            var enemy=enemies(p,v.position(),8,10,false).stream().filter(other->other!=v&&!controlled(other.getUUID())&&CombatTargeting.canAttack(v,other)&&v.hasLineOfSight(other)).findFirst().orElse(null);if(enemy==null)continue;
            var previous=mob.getTarget();s.puppets.add(new Puppet(mob.getUUID(),enemy.getUUID(),previous==null?null:previous.getUUID(),ClassState.now(p)+duration));mob.setTarget(enemy);burst(p,"rune_weak",v.getEyePosition(),8);n++;
        }return n>0;
    }
    private static boolean controlled(UUID id){for(var s:ACTIVE.values())for(var c:s.puppets)if(c.mob().equals(id))return true;return false;}
    private static void release(ServerPlayer p,Puppet c){var e=p.serverLevel().getEntity(c.mob());if(e instanceof Mob m&&m.getTarget()!=null&&m.getTarget().getUUID().equals(c.target())){var old=c.previous()==null?null:p.serverLevel().getEntity(c.previous());m.setTarget(old instanceof LivingEntity t&&t.isAlive()?t:null);}}
    public static boolean cast(ServerPlayer p,int slot){
        if(slot<0||slot>=2||!owns(p)||!p.isAlive()||p.isSpectator()||p.isSleeping())return false;
        var d=ClassState.data(p);var skill=MageClasses.SKILLS.get(d.getString("Active"+slot));if(skill==null||!skill.active()||!MageClasses.available(d,skill.id())||ClassState.rank(p,skill.id())!=1||ClassState.remaining(p,skill.id())>0)return false;
        var s=state(p);long now=ClassState.now(p);double power=skill.power()*(1+passive(p,"spell_power"));int duration=skill.duration();boolean success;
        switch(skill.mechanic()){
            case "fire","ice","water","elements"->success=bolt(p,s,skill.mechanic(),skill.range(),power,duration,skill.count());
            case "rune_slow","rune_stone","rune_mor","rune_weak","rune_field"->success=runes(p,s,skill,power,(int)Math.round(duration*(1+passive(p,"rune_duration"))));
            case "chain"->success=chain(p,target(p,skill.range()),power,skill.count());
            case "storm","meteor"->{boolean storm=skill.mechanic().equals("storm"),great=skill.id().equals("mage_skill_thunderer_b");Vec3 at=great?p.position():aim(p,skill.range());if(!loaded(p,at)||s.fields.size()>=16)return false;double radius=great?24:storm?6:4.5;s.fields.add(new Field(great?"great_storm":skill.mechanic(),at,now+duration+(storm?0:1),now+(great?12:storm?20:duration),radius,power,skill.count()));ring(p,""+skill.mechanic(),at,radius);if(storm&&p.serverLevel().dimension().equals(net.minecraft.world.level.Level.OVERWORLD))p.serverLevel().setWeatherParameters(0,duration,true,true);success=true;}
            case "death_wave","drain"->{var t=target(p,skill.range());if(t==null)return false;var targets=enemies(p,t.position(),skill.count()==1?1:5,skill.count(),true);float dealt=0;for(var v:targets){dealt+=hit(p,v,power);burst(p,skill.mechanic(),v.getEyePosition(),12);focus(p,v);}if(skill.mechanic().equals("drain")&&dealt>0)p.heal(Math.min(12,dealt*.30F));success=!targets.isEmpty();}
            case "animal","monster","mor_summon","dead","nav","spirit","clone"->success=MageSummons.spawn(p,skill);
            case "puppet"->success=puppets(p,s,skill,(int)Math.round(duration*(1+passive(p,"rune_duration"))));
            case "blade"->success=blades(p,s,target(p,skill.range()),power,skill.count());
            case "enchant","armor","veil","aura"->{s.buffs.put(skill.mechanic(),new Buff(now+duration,skill.power(),skill.range()));if(skill.mechanic().equals("veil"))p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY,duration,0),p);if(skill.mechanic().equals("aura")){var last=focused(p);if(last!=null&&p.distanceToSqr(last)<=skill.range()*skill.range())effect(p,last,MobEffects.WEAKNESS,duration,0);}success=true;}
            case "ward"->{for(var ally:allies(p,skill.range())){float hp=(float)skill.power(),previous=ally.getAbsorptionAmount();ally.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,duration,Math.max(0,(int)Math.ceil(hp/4)-1)),p);ally.setAbsorptionAmount(Math.max(previous,hp));burst(p,"ward",ally.getEyePosition(),6);}success=true;}
            case "heal","cleanse"->{success=false;for(var ally:allies(p,skill.range())){if(skill.mechanic().equals("cleanse"))for(var e:List.copyOf(ally.getActiveEffects()))if(!e.getEffect().value().isBeneficial()&&!e.getEffect().is(ClassControl.PROTECTED)){ally.removeEffect(e.getEffect());success=true;}if(ally.getHealth()<ally.getMaxHealth()){ally.heal((float)skill.power());success=true;}}}
            default->{return false;}
        }
        if(!success)return false;
        int cooldown=ClassBalance.cooldown(d,skill.id(),1);ClassState.cooldown(p,skill.id(),Math.max(20,cooldown));p.swing(net.minecraft.world.InteractionHand.MAIN_HAND,true);burst(p,skill.mechanic(),p.getEyePosition(),8);p.level().playSound(null,p.blockPosition(),net.minecraft.sounds.SoundEvents.ENCHANTMENT_TABLE_USE,net.minecraft.sounds.SoundSource.PLAYERS,.6F,1F);ClassState.sync(p);return true;
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p))return;
        if(!owns(p)||!p.isAlive()||p.isSpectator()){if(ACTIVE.containsKey(p.getUUID()))clear(p);return;}
        var s=ACTIVE.get(p.getUUID());if(s==null)return;if(!s.dimension.equals(p.level().dimension().location().toString())||!s.ownerClass.equals(id(p))){clear(p);return;}
        long now=ClassState.now(p);s.buffs.values().removeIf(b->b.until()<=now);s.blades.removeIf(b->p.serverLevel().getEntity(b)==null);
        for(var it=s.bolts.iterator();it.hasNext();){var b=it.next();Vec3 end=b.at.add(b.velocity);if(--b.life<0||!loaded(p,end)){it.remove();continue;}var block=p.serverLevel().clip(new ClipContext(b.at,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));var hit=ray(p,b.at,end);
            if(hit!=null){impact(p,b.type,hit,b.power,b.duration,hit.getEyePosition());it.remove();}else if(block.getType()!=HitResult.Type.MISS){burst(p,b.type,block.getLocation(),5);it.remove();}else{b.at=end;p.serverLevel().sendParticles(particles(b.type),end.x,end.y,end.z,4,.09,.09,.09,.02);}}
        for(var it=s.fields.iterator();it.hasNext();){var f=it.next();if(!loaded(p,f.at())||now>f.until()){it.remove();continue;}if(now%10==0)ring(p,f.type(),f.at(),f.radius());if(now<f.impact())continue;
            if(f.type().equals("meteor")){for(var t:enemies(p,f.at(),f.radius(),8,false))impact(p,"fire",t,f.power(),80,t.getEyePosition());burst(p,"meteor",f.at(),40);it.remove();}
            else if(f.type().equals("great_storm")){if((now-f.impact())%12==0){var targets=enemies(p,f.at(),f.radius(),25,false);if(!targets.isEmpty()){var target=targets.get(p.getRandom().nextInt(targets.size()));impact(p,"chain",target,f.power(),0,target.getEyePosition());}else{double angle=p.getRandom().nextDouble()*2*Math.PI,r=Math.sqrt(p.getRandom().nextDouble())*f.radius();Vec3 pos=f.at().add(Math.cos(angle)*r,0,Math.sin(angle)*r);lightning(p,pos);}}}
            else if(f.type().equals("storm")){if((now-f.impact())%20==0){for(var t:enemies(p,f.at(),f.radius(),Math.min(5,f.duration()),false))impact(p,"chain",t,f.power(),0,t.getEyePosition());}}
            else if(now%4==0){var hits=enemies(p,f.at(),f.radius(),1,false);if(!hits.isEmpty()){impact(p,f.type(),hits.getFirst(),f.power(),f.duration(),hits.getFirst().getEyePosition());it.remove();}}
        }
        for(var it=s.puppets.iterator();it.hasNext();){var c=it.next();var a=p.serverLevel().getEntity(c.mob());var t=p.serverLevel().getEntity(c.target());if(now>=c.until()||!(a instanceof Mob m)||!(t instanceof LivingEntity target)||!legal(p,m)||!legal(p,target)||p.distanceToSqr(m)>1024){release(p,c);it.remove();}else if(now%5==0)m.setTarget(target);}
    }
    private static double buff(ServerPlayer p,String type){var s=ACTIVE.get(p.getUUID());var b=s==null?null:s.buffs.get(type);return b!=null&&s.dimension.equals(p.level().dimension().location().toString())&&b.until()>ClassState.now(p)?b.power():0;}
    private static double aura(LivingEntity attacker,LivingEntity target){
        double bonus=0;if(!(attacker.level() instanceof net.minecraft.server.level.ServerLevel level))return 0;
        for(var p:level.getEntitiesOfClass(ServerPlayer.class,attacker.getBoundingBox().inflate(16))){var s=ACTIVE.get(p.getUUID());if(s==null||!owns(p)||!legal(p,target))continue;var b=s.buffs.get("aura");if(b!=null&&b.until()>ClassState.now(p)&&p.distanceToSqr(attacker)<=b.range()*b.range()&&(ClassUltimateRuntime.friendly(p,attacker)||MageSummons.belongs(attacker,p)))bonus=Math.max(bonus,b.power());}return bonus;
    }
    @SubscribeEvent public static void incoming(LivingIncomingDamageEvent e){
        if(e.getEntity().level().isClientSide||e.getAmount()<=0||e.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY))return;
        var source=e.getSource().getEntity();var direct=e.getSource().getDirectEntity();
        if(source instanceof Mob mob&&controlled(mob.getUUID())){for(var entry:ACTIVE.entrySet())for(var c:entry.getValue().puppets)if(c.mob().equals(mob.getUUID())&&!c.target().equals(e.getEntity().getUUID())){e.setCanceled(true);return;}}
        if(e.getEntity() instanceof ServerPlayer p&&owns(p)&&source instanceof LivingEntity&&source!=p){
            var n=MageClasses.current(ClassState.data(p));for(var skill:MageClasses.SKILLS.values())if(!skill.active()&&skill.mechanic().equals("dodge")&&ClassState.passive(p,skill.id())>0&&p.getRandom().nextDouble()<skill.chance()){e.setCanceled(true);burst(p,"veil",p.getEyePosition(),8);return;}
            double reduction=passive(p,"defense")+buff(p,"armor")+buff(p,"veil");e.setAmount((float)(e.getAmount()*(1-Math.clamp(reduction,0,.60))));
        }
        if(source instanceof LivingEntity attacker&&direct!=null&&!(source instanceof ServerPlayer p&&SECONDARY.contains(p.getUUID()))){
            double bonus=aura(attacker,e.getEntity());if(attacker instanceof ServerPlayer p&&owns(p)&&legal(p,e.getEntity())&&!MageSummons.owned(direct)){
                if(direct==p&&"player".equals(e.getSource().getMsgId()))bonus+=passive(p,"melee_power")+buff(p,"enchant");
                if(e.getEntity().hasEffect(MobEffects.WEAKNESS)||e.getEntity().hasEffect(ModEffects.MOROVA_PLAGUE))bonus+=passive(p,"vulnerability");
            }if(bonus>0)e.setAmount((float)(e.getAmount()*(1+Math.min(.8,bonus))));
        }
    }
    @SubscribeEvent public static void after(LivingDamageEvent.Post e){
        if(e.getNewDamage()<=0||!(e.getSource().getEntity() instanceof ServerPlayer p)||!owns(p)||SECONDARY.contains(p.getUUID())||MageSummons.owned(e.getSource().getDirectEntity())||!legal(p,e.getEntity()))return;
        var t=e.getEntity();focus(p,t);var s=state(p);long now=ClassState.now(p);
        var node=MageClasses.current(ClassState.data(p));for(var skill:MageClasses.SKILLS.values()){
            if(skill.active()||ClassState.passive(p,skill.id())==0)continue;
            if(skill.mechanic().equals("leech"))p.heal(Math.min(4,e.getNewDamage()*(float)skill.power()));
            if(s.passiveReady>now||p.getRandom().nextDouble()>=skill.chance())continue;
            switch(skill.mechanic()){
                case "mor_hit"->{effect(p,t,ModEffects.MOROVA_PLAGUE,skill.duration(),0);s.passiveReady=now+20;}
                case "lightning_hit"->{impact(p,"chain",t,skill.power(),0,t.getEyePosition());s.passiveReady=now+60;}
                case "extra_strike"->{double damage=Math.min(12,e.getNewDamage()*skill.power());if(damage>0)hit(p,t,damage);burst(p,"blade",t.getEyePosition(),8);s.passiveReady=now+20;}
                default->{}
            }
        }
    }
    @SubscribeEvent public static void heal(LivingHealEvent e){if(e.getEntity() instanceof ServerPlayer p&&owns(p)&&e.getAmount()>0)e.setAmount((float)(e.getAmount()*(1+passive(p,"healing"))));}
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p)clear(p);}
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e){if(e.getEntity() instanceof ServerPlayer p)clear(p);}
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent e){ACTIVE.clear();SECONDARY.clear();}
    private MageCombat(){}
}
