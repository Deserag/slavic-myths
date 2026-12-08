package org.slavicmyths.rpg.classes;

import java.util.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.combat.WeaponProjectile;
import org.slavicmyths.entity.boss.winter.morozko.PlayerDouble;
import org.slavicmyths.morozko.FrostContent;
import org.slavicmyths.morozko.FrostWorld;

/** Existing weapon projectile and mirror-player renderers; independent class and accessory sources. */
public final class DruzhinnikSummons {
    static boolean blade(ServerPlayer p,LivingEntity t,float damage,int index,boolean mor){return blade(p,t,p.getMainHandItem(),damage,index,mor);}
    static boolean blade(ServerPlayer p,LivingEntity t,ItemStack item,float damage,int index,boolean mor){
        if(item.isEmpty()||!DruzhinnikCombat.legal(p,t)||p.distanceToSqr(t)>196||damage<=0)return false;
        Vec3 forward=p.getLookAngle().multiply(1,0,1).normalize();
        Vec3 side=new Vec3(-forward.z,0,forward.x).scale(index%2==0?1.35:-1.35);
        Vec3 start=p.position().add(0,1.35+(index%3)*.25,0).subtract(forward.scale(.65)).add(side);
        var projectile=new WeaponProjectile(p.serverLevel(),p,item.copyWithCount(1),false,true);
        projectile.configureClassBlade(t.getUUID(),damage,ClassState.currentCombatClass(p),mor);
        projectile.setPos(start.x,start.y,start.z);
        if(!p.serverLevel().noCollision(projectile)){start=p.getEyePosition();projectile.setPos(start.x,start.y,start.z);if(!p.serverLevel().noCollision(projectile))return false;}
        Vec3 velocity=t.getBoundingBox().getCenter().subtract(start).normalize();
        projectile.shoot(velocity.x,velocity.y,velocity.z,.85F,0);
        if(!p.serverLevel().addFreshEntity(projectile))return false;
        p.serverLevel().sendParticles(mor?ParticleTypes.WITCH:ParticleTypes.ENCHANT,start.x,start.y,start.z,8,.15,.25,.15,.04);
        return true;
    }
    static boolean spirit(ServerPlayer p,int duration,float scale){
        if(p.getMainHandItem().isEmpty()||!DruzhinnikCombat.armed(p))return false;
        var s=DruzhinnikCombat.state(p);
        s.putLong("SpiritUntil",ClassState.now(p)+duration);s.putFloat("SpiritScale",scale);
        s.put("SpiritItem",p.getMainHandItem().copyWithCount(1).saveOptional(p.registryAccess()));
        s.remove("SpiritOrbit");s.remove("SpiritNext");
        if(spawnOrbit(p))return true;
        s.remove("SpiritUntil");s.remove("SpiritItem");return false;
    }
    static boolean spawnOrbit(ServerPlayer p){
        var s=DruzhinnikCombat.state(p);var item=ItemStack.parseOptional(p.registryAccess(),s.getCompound("SpiritItem"));
        if(item.isEmpty()||s.getLong("SpiritUntil")<=ClassState.now(p))return false;
        var orbit=new WeaponProjectile(p.serverLevel(),p,item,false,true);
        orbit.configureClassOrbit(DruzhinnikCombat.id(p),s.getLong("SpiritUntil"));
        orbit.setPos(p.getX()+1.3,p.getY()+1.4,p.getZ());s.putUUID("SpiritOrbit",orbit.getUUID());
        if(p.serverLevel().addFreshEntity(orbit))return true;s.remove("SpiritOrbit");return false;
    }
    public static boolean orbitValid(ServerPlayer p,UUID orbit,String classId,long until){
        if(!p.isAlive()||p.isSpectator()||!DruzhinnikCombat.id(p).equals(classId)||until<=ClassState.now(p))return false;
        var s=DruzhinnikCombat.state(p);
        return s.getLong("SpiritUntil")>ClassState.now(p)&&s.hasUUID("SpiritOrbit")&&s.getUUID("SpiritOrbit").equals(orbit);
    }
    static void tick(ServerPlayer p){
        var s=DruzhinnikCombat.state(p);
        if(s.getLong("SpiritUntil")>ClassState.now(p)){
            if(p.tickCount%20==0&&(!s.hasUUID("SpiritOrbit")||!(p.serverLevel().getEntity(s.getUUID("SpiritOrbit")) instanceof WeaponProjectile)))spawnOrbit(p);
        }else if(s.contains("SpiritUntil")){
            if(s.hasUUID("SpiritOrbit")&&p.serverLevel().getEntity(s.getUUID("SpiritOrbit")) instanceof WeaponProjectile orbit)orbit.discard();
            for(String key:List.of("SpiritUntil","SpiritItem","SpiritScale","SpiritOrbit","SpiritNext"))s.remove(key);
        }
    }
    static List<PlayerDouble> copies(ServerPlayer p){
        return p.serverLevel().getEntitiesOfClass(PlayerDouble.class,p.getBoundingBox().inflate(40),c->c.classOwned()&&p.getUUID().equals(c.owner())&&c.isAlive());
    }
    static boolean doubles(ServerPlayer p,int count,int duration,float scale,boolean guard){
        List<PlayerDouble> prepared=new ArrayList<>();String id=ClassState.currentCombatClass(p);
        int style=guard?3:(id.equals("vladyka_tenei")||id.equals("vladyka_mgly"))?2:1;
        Vec3 forward=p.getLookAngle().multiply(1,0,1).normalize(),side=new Vec3(-forward.z,0,forward.x);
        for(int i=0;i<count;i++){
            int sign=i%2==0?1:-1;Vec3 at=FrostWorld.safe(p.serverLevel(),p.position().add(side.scale(sign*2)),.6F,1.8F,2);
            if(at==null||at.distanceToSqr(p.position())>36||prepared.stream().anyMatch(x->x.position().distanceToSqr(at)<1))return false;
            var c=FrostContent.MIRROR_ENTITY.get().create(p.serverLevel());if(c==null)return false;
            c.configureClass(p,id,duration,scale,sign,style);c.setPos(at);prepared.add(c);
        }
        List<PlayerDouble> added=new ArrayList<>();
        for(var c:prepared){if(!p.serverLevel().addFreshEntity(c)){added.forEach(Entity::discard);return false;}added.add(c);}
        return true;
    }
    static void repeat(ServerPlayer p,LivingEntity t,float damage){
        if(!DruzhinnikCombat.legal(p,t))return;
        var s=DruzhinnikCombat.state(p);long now=ClassState.now(p);
        if(s.getLong("SpiritUntil")>now&&s.getLong("SpiritNext")<=now){
            var stack=ItemStack.parseOptional(p.registryAccess(),s.getCompound("SpiritItem"));
            float scale=s.getFloat("SpiritScale");
            if(DruzhinnikCombat.id(p).equals("voevoda")&&DruzhinnikCombat.passive(p,3)&&s.getLong("SpiritBlock")>now){scale=Math.max(.60F,scale);s.remove("SpiritBlock");}
            if(blade(p,t,stack,damage*scale,1,false))s.putLong("SpiritNext",now+20);
        }
        var clones=copies(p);if(clones.isEmpty())return;
        int seq=s.getInt("CloneSequence")+1;s.putInt("CloneSequence",seq);
        for(var c:clones)if(!c.classGuard())c.mirrorHit(t,seq,false);
    }
    static void extendDoubles(ServerPlayer p,int ticks){for(var c:copies(p))c.extendClassLife(ticks);}
    static float guard(ServerPlayer p,DamageSource source,float damage){
        if(damage<=0||source.getEntity()==null)return damage;
        var guard=copies(p).stream().filter(c->c.classGuard()&&c.distanceToSqr(p)<=16&&c.hasLineOfSight(p)).findFirst().orElse(null);
        if(guard==null)return damage;
        float portion=Math.min(damage*.30F,guard.getHealth());
        return portion>0&&guard.hurt(source,portion)?damage-portion:damage;
    }
    public static float cloneMultiplier(ServerPlayer p){return DruzhinnikCombat.id(p).equals("vladyka_tenei")&&DruzhinnikCombat.buff(p,"B")?1.30F:1;}
    public static void cloneHit(ServerPlayer p,LivingEntity t){
        HunterCombat.cloneHit(p,t);
        if(DruzhinnikCombat.id(p).equals("velikii_voevoda")&&DruzhinnikCombat.passive(p,2))DruzhinnikCombat.state(p).putLong("CloneHitUntil",ClassState.now(p)+60);
        if(DruzhinnikCombat.id(p).equals("vladyka_tenei")&&DruzhinnikCombat.passive(p,2))DruzhinnikCombat.infect(p,t,160);
    }
    private DruzhinnikSummons(){}
}
