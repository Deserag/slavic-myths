package org.slavicmyths.desert;
import org.slavicmyths.content.accessories.desert.RegionalDesertAccessories;

import java.util.*;
import net.minecraft.core.particles.*;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.*;
import net.minecraft.world.level.ClipContext;
import org.slavicmyths.combat.*;
import org.slavicmyths.rpg.PathData;

/** Server execution; item adapters validate held identity and route input slots. */
final class DesertWeaponSkills {
    private DesertWeaponSkills() {}
    private record Pulse(ServerLevel world,UUID target,long due,float damage,ParticleOptions particle,Vec3 origin){}
    private static final Map<UUID,List<Pulse>> PULSES=new HashMap<>();
    private static long now(ServerPlayer p){return p.server.overworld().getGameTime();}
    private static boolean legal(ServerPlayer p,LivingEntity t){return DesertWeaponTargeting.legal(p,t);}
    private static boolean control(ServerPlayer p,LivingEntity t){return CombatTargeting.canControl(p,t)&&!CombatTargeting.controlResistant(t);}
    private static boolean hit(ServerPlayer p,LivingEntity t,float damage){return legal(p,t)&&t.hurt(MythDamageSources.caused("desert_weapon_skill",p),damage);}
    private static void effect(ServerPlayer p,LivingEntity t,net.minecraft.core.Holder<MobEffect> e,int ticks,int amp){if(control(p,t))t.addEffect(new MobEffectInstance(e,ticks,amp),p);}
    private static void particles(ServerPlayer p,Vec3 v,ParticleOptions type,int count,double spread){p.serverLevel().sendParticles(type,v.x,v.y,v.z,count,spread,spread,spread,.03);}
    private static void line(ServerPlayer p,Vec3 a,Vec3 b,ParticleOptions type){int steps=Math.max(1,Math.min(64,(int)(a.distanceTo(b)*4)));for(int i=0;i<=steps;i++){Vec3 v=a.lerp(b,(double)i/steps);p.serverLevel().sendParticles(type,v.x,v.y,v.z,1,0,0,0,0);}}
    private static void ring(ServerPlayer p,Vec3 c,double r,ParticleOptions type){for(int i=0;i<32;i++){double a=i*Math.PI/16;particles(p,c.add(Math.cos(a)*r,.12,Math.sin(a)*r),type,1,0);}}
    private static void pull(ServerPlayer p,LivingEntity t,Vec3 point){if(control(p,t)){Vec3 v=point.subtract(t.position()).multiply(1,0,1);if(v.lengthSqr()>.25){v=v.normalize();t.push(v.x*.85,.12,v.z*.85);}}}
    private static List<LivingEntity> area(ServerPlayer p,Vec3 c,double r){return DesertWeaponTargeting.area(p,c,r);}
    private static Vec3 center(DesertWeaponTargeting.Ray r){return r.target()==null?r.end().subtract(r.end().subtract(r.start()).normalize().scale(.25)):r.target().getBoundingBox().getCenter();}
    private static void pulse(ServerPlayer p,LivingEntity t,int delay,float damage,ParticleOptions particle,Vec3 origin){if(t!=null)PULSES.computeIfAbsent(p.getUUID(),k->new ArrayList<>()).add(new Pulse(p.serverLevel(),t.getUUID(),now(p)+delay,damage,particle,origin));}
    private static List<AntMinionEntity> ants(ServerPlayer p){return p.serverLevel().getEntitiesOfClass(AntMinionEntity.class,p.getBoundingBox().inflate(DesertAbilityTuning.ANT_COMMAND_RANGE),a->a.playerBound()&&!a.accessoryBound()&&p.getUUID().equals(a.ownerId())&&a.isAlive());}
    private static boolean summon(ServerPlayer p,LivingEntity t){for(var a:ants(p))a.discard();int spawned=0;for(int i=0;i<DesertWeaponSpec.COLONY_WARRIORS;i++){double a=i*Math.PI/2;var v=p.position().add(Math.cos(a)*1.6,0,Math.sin(a)*1.6);var ant=AntContent.WORKER.get().create(p.serverLevel());if(ant==null)continue;ant.setPos(v.x,v.y,v.z);if(!p.serverLevel().noCollision(ant))continue;ant.bindPlayer(p,i);if(t!=null)ant.command(t);if(p.serverLevel().addFreshEntity(ant))spawned++;}return spawned>0;}
    private static boolean dash(ServerPlayer p,LivingEntity t){if(!legal(p,t))return false;Vec3 d=t.position().subtract(p.position()).multiply(1,0,1);double len=d.length();if(len<1.6)return true;Vec3 dest=p.position().add(d.normalize().scale(Math.min(DesertAbilityTuning.DASH_RANGE,len-1.4)));var shift=dest.subtract(p.position());if(p.serverLevel().noCollision(p,p.getBoundingBox().move(shift))&&p.serverLevel().clip(new ClipContext(p.getEyePosition(),p.getEyePosition().add(shift),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p)).getType()==HitResult.Type.MISS)p.teleportTo(dest.x,dest.y,dest.z);return legal(p,t)&&t.distanceToSqr(p)<DesertAbilityTuning.DASH_TARGET_RANGE_SQUARED;}
    private static boolean shot(ServerPlayer p,ItemStack model,float damage,int poison,boolean push,float offset,int pierce){
        var a=new WeaponProjectile(p.serverLevel(),p,model.copyWithCount(1),true,true);
        a.configureDesert(damage,poison,push,pierce);
        a.shootFromRotation(p,p.getXRot(),p.getYRot()+offset,0,DesertAbilityTuning.PROJECTILE_SPEED,0);
        return p.serverLevel().addFreshEntity(a);
    }
    private static void ranged(ServerPlayer p,DesertWeaponTargeting.Ray ray,float damage,ParticleOptions type){if(ray.target()!=null)hit(p,ray.target(),damage);line(p,ray.start(),ray.end(),type);}
    static void tick(ServerPlayer p) {
        var pending=PULSES.get(p.getUUID());
        if(pending!=null){var it=pending.iterator();while(it.hasNext()){var a=it.next();if(a.due>now(p))continue;it.remove();if(a.world!=p.serverLevel()||!p.isAlive()||p.isSpectator())continue;if(a.world.getEntity(a.target) instanceof LivingEntity t&&legal(p,t)&&t.distanceToSqr(p)<DesertAbilityTuning.PENDING_RANGE_SQUARED){hit(p,t,a.damage);if(a.origin!=null)line(p,a.origin,t.getBoundingBox().getCenter(),a.particle);particles(p,t.getBoundingBox().getCenter(),a.particle,12,.3);}}if(pending.isEmpty())PULSES.remove(p.getUUID());}
    }
    static void logout(UUID owner) { PULSES.remove(owner); }
    static void execute(ServerPlayer p,ItemStack held,DesertWeaponSpec spec,int s) {
        if(p.isShiftKeyDown()!=(s>=2))return;String key=DesertWeaponSpec.cooldownKey(spec.id,s);var state=PathData.data(p);if(state.getLong(key)>now(p))return;
        var ray=DesertWeaponTargeting.trace(p,spec.traceRange());var t=ray.target();Vec3 c=center(ray);boolean ok=true;
        switch(spec){
            case SCORPION_DOUBLE->{if(t==null)return;if(hit(p,t,DesertWeaponSpec.SCORPION_HIT)){effect(p,t,MobEffects.POISON,DesertAbilityTuning.SCORPION_POISON_TICKS,0);pulse(p,t,DesertAbilityTuning.SCORPION_DELAY,DesertWeaponSpec.SCORPION_HIT,ParticleTypes.CRIT,null);}particles(p,c,ParticleTypes.CRIT,16,.25);}
            case STINGER_DAGGER->ok=shot(p,held,spec.rightDamage,DesertAbilityTuning.STINGER_POISON_TICKS,false,0,0);
            case SAND_SLING->ok=shot(p,new ItemStack(Items.COBBLESTONE),s==0?spec.baseDamage:spec.rightDamage,0,s!=0,0,0);
            case GLASS_BLADE->{if(t==null||!dash(p,t))return;if(hit(p,t,DesertWeaponSpec.GLASS_DIRECT))for(int i=1;i<=DesertAbilityTuning.DAMAGE_PULSE_COUNT;i++)pulse(p,t,i*DesertAbilityTuning.DAMAGE_PULSE_INTERVAL,DesertAbilityTuning.GLASS_PULSE_DAMAGE,ParticleTypes.CRIT,null);particles(p,c,ParticleTypes.CRIT,24,.35);}
            case DUNE_MACE->{if(!p.onGround())return;double r=DesertAbilityTuning.duneRadius(s);for(var e:area(p,p.position(),r))if(hit(p,e,s==1?spec.rightDamage:spec.shiftRightDamage)&&control(p,e)){if(s==2)e.push(0,.85,0);else{Vec3 v=e.position().subtract(p.position());e.knockback(.65,-v.x,-v.z);}}ring(p,p.position(),r,ParticleTypes.POOF);}
            case MIRAGE_BOW->{if(s==2)ok=shot(p,new ItemStack(Items.ARROW),spec.shiftRightDamage,0,false,0,DesertAbilityTuning.MIRAGE_PIERCE);else if(s==0)ok=shot(p,new ItemStack(Items.ARROW),spec.baseDamage,0,false,0,0);else{ok=false;for(int i=-1;i<=1;i++)ok|=shot(p,new ItemStack(Items.ARROW),DesertWeaponSpec.MIRAGE_ARROW,0,false,i*4,0);}}
            case QUICKSAND_WHIP->{if(s==1){if(t==null)return;if(hit(p,t,spec.rightDamage))pull(p,t,p.position());line(p,ray.start(),ray.end(),ParticleTypes.CRIT);}else{for(var e:area(p,p.position(),DesertAbilityTuning.WHIP_RADIUS))if(hit(p,e,spec.shiftRightDamage))effect(p,e,MobEffects.MOVEMENT_SLOWDOWN,DesertAbilityTuning.WHIP_SLOW_TICKS,1);ring(p,p.position(),6,ParticleTypes.POOF);}}
            case COLONY_SCEPTER->{if(s==1)ok=summon(p,t);else if(s==2){for(var e:area(p,c,DesertAbilityTuning.IMPACT_RADIUS))hit(p,e,spec.shiftRightDamage);particles(p,c,ParticleTypes.POOF,60,2);}else{if(t==null)return;var own=ants(p);if(own.isEmpty())return;for(var a:own){a.command(t);a.enrage();}hit(p,t,spec.shiftLeftDamage);particles(p,c,ParticleTypes.CRIT,40,.8);}}
            case FOUR_WINDS->{if(s==1){ranged(p,ray,spec.rightDamage,ParticleTypes.CLOUD);}else if(s==2){if(t==null)return;for(int i=0;i<4;i++){double a=i*Math.PI/2;pulse(p,t,i*DesertAbilityTuning.WIND_PULSE_INTERVAL+1,DesertWeaponSpec.WIND_HIT,ParticleTypes.CLOUD,c.add(Math.cos(a)*4,1,Math.sin(a)*4));}}else{var targets=new LinkedHashSet<>(area(p,c,DesertAbilityTuning.WIND_IMPACT_RADIUS));if(t!=null)targets.add(t);for(var e:targets)hit(p,e,spec.shiftLeftDamage);line(p,c.add(0,7,0),c,ParticleTypes.CLOUD);particles(p,c,ParticleTypes.EXPLOSION,4,1);}}
            case LAMYA_WEAPON->{if(s==1){double radius=RegionalDesertAccessories.solarRadius(p,DesertAbilityTuning.IMPACT_RADIUS);var targets=new LinkedHashSet<>(area(p,c,radius));if(t!=null)targets.add(t);for(var e:targets)if(hit(p,e,RegionalDesertAccessories.solarSkill(p,spec.rightDamage)))RegionalDesertAccessories.ignite(p,e,DesertAbilityTuning.LAMYA_BURN_TICKS);ring(p,c,radius,ParticleTypes.FLAME);}else if(s==2){if(t!=null)hit(p,t,RegionalDesertAccessories.solarSkill(p,spec.shiftRightDamage));particles(p,c,ParticleTypes.FLAME,30,.3);}else{for(var e:area(p,c,DesertAbilityTuning.LAMYA_VORTEX_RADIUS))if(hit(p,e,spec.shiftLeftDamage))pull(p,e,c);for(int i=1;i<=4;i++)ring(p,c.add(0,i*.4,0),6-i*.8,ParticleTypes.CLOUD);}}
            case BURIED_HAMMER->{if(s==1){if(!p.onGround())return;for(var e:area(p,p.position(),DesertAbilityTuning.IMPACT_RADIUS))hit(p,e,spec.rightDamage);ring(p,p.position(),5,ParticleTypes.EXPLOSION);}else if(s==2){for(var e:area(p,c,DesertAbilityTuning.IMPACT_RADIUS)){if(hit(p,e,DesertWeaponSpec.WIND_HIT)){effect(p,e,MobEffects.MOVEMENT_SLOWDOWN,DesertAbilityTuning.HAMMER_SLOW_TICKS,DesertAbilityTuning.HAMMER_SLOW_AMPLIFIER);for(int i=1;i<=DesertAbilityTuning.DAMAGE_PULSE_COUNT;i++)pulse(p,e,i*DesertAbilityTuning.DAMAGE_PULSE_INTERVAL,DesertWeaponSpec.WIND_HIT,ParticleTypes.POOF,null);}}ring(p,c,5,ParticleTypes.POOF);}else{for(var e:area(p,c,DesertAbilityTuning.IMPACT_RADIUS))hit(p,e,spec.shiftLeftDamage);for(int i=0;i<8;i++){double a=i*Math.PI/4;Vec3 v=c.add(Math.cos(a)*3,0,Math.sin(a)*3);line(p,v,v.add(0,4,0),ParticleTypes.POOF);}}}
            case HALA_STAFF->{return;}
        }
        if(ok){state.putLong(key,now(p)+(s==0?DesertAbilityTuning.BASIC_SHOT_COOLDOWN:spec.cooldownTicks(s==2,s==3)));p.swing(InteractionHand.MAIN_HAND,true);if(!p.hasInfiniteMaterials())held.hurtAndBreak(1,p,EquipmentSlot.MAINHAND);}
    }
    static void mirageVolley(ServerPlayer p,ItemStack held,int slot) {
  String key=DesertWeaponSpec.cooldownKey(DesertWeaponSpec.MIRAGE_BOW.id,slot);long now=p.server.overworld().getGameTime();var state=PathData.data(p);
  if(state.getLong(key)>now)return;
  if(p.isUsingItem())p.stopUsingItem();
  boolean fired=false;
  for(int i=slot==1?-1:0;i<=(slot==1?1:0);i++){
   var shot=new WeaponProjectile(p.serverLevel(),p,new ItemStack(Items.ARROW),true,true);
   shot.configureDesert(slot==1?DesertWeaponSpec.MIRAGE_ARROW:DesertWeaponSpec.MIRAGE_BOW.shiftRightDamage,0,false,slot==2?DesertAbilityTuning.MIRAGE_PIERCE:0);
   shot.shootFromRotation(p,p.getXRot(),p.getYRot()+i*4,0,DesertAbilityTuning.PROJECTILE_SPEED,0);
   fired|=p.serverLevel().addFreshEntity(shot);
  }
  if(fired){p.serverLevel().playSound(null,p.blockPosition(),net.minecraft.sounds.SoundEvents.ARROW_SHOOT,net.minecraft.sounds.SoundSource.PLAYERS,.8F,slot==1?1.1F:.8F);state.putLong(key,now+(slot==1?DesertWeaponSpec.MIRAGE_VOLLEY_COOLDOWN_TICKS:DesertWeaponSpec.MIRAGE_PIERCE_COOLDOWN_TICKS));p.swing(InteractionHand.MAIN_HAND,true);if(!p.hasInfiniteMaterials())held.hurtAndBreak(1,p,EquipmentSlot.MAINHAND);}
    }
}
