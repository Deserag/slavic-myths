package org.slavicmyths.rpg.classes;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.core.particles.ParticleTypes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.rpg.Abilities;

/** First-step skills use the existing Class2 loadout, cooldowns and server intent. */
@EventBusSubscriber(modid="slavicmyths")
public final class DruzhinnikFirstSkills {
    private static final String PREFIX="druzhinnik_", STANCE="ClassDruzhinnikStanceUntil", HITS="DruzhinnikHardeningHits";
    private static final String[] IDS={"druzhinnik_secha","druzhinnik_stance","druzhinnik_hardening","druzhinnik_awareness"};
    private static final String[] SLOTS={"Active0","Active1","Passive","Passive2"};
    private static final ResourceLocation HP=ClassState.id("druzhinnik_stage_health"), DAMAGE=ClassState.id("druzhinnik_stage_damage"), RESIST=ClassState.id("druzhinnik_stance_resist");
    public static boolean current(CompoundTag d){return d.getString("Base").equals("druzhinnik")&&d.getString("First").isEmpty();}
    public static boolean available(CompoundTag d,String id){return !id.startsWith(PREFIX)||current(d);}
    public static void grant(CompoundTag d){
        for(int i=0;i<IDS.length;i++){d.getCompound("Ranks").putInt(IDS[i],1);d.putString(SLOTS[i],IDS[i]);}
    }
    public static void removeOldSlots(CompoundTag d){
        if(current(d))return;
        for(String key:java.util.List.of("Active0","Active1","Active2","Passive","Passive2"))if(d.getString(key).startsWith(PREFIX))d.remove(key);
        d.remove(HITS);d.remove(STANCE);
    }
    private static void modifier(ServerPlayer p,net.minecraft.core.Holder<Attribute> attribute,ResourceLocation id,double amount,boolean permanent){
        var a=p.getAttribute(attribute);if(a==null)return;
        var old=a.getModifier(id);if(old!=null&&Double.compare(old.amount(),amount)==0)return;
        a.removeModifier(id);if(amount==0)return;
        var m=new AttributeModifier(id,amount,AttributeModifier.Operation.ADD_VALUE);
        if(permanent)a.addPermanentModifier(m);else a.addTransientModifier(m);
    }
    public static void restore(ServerPlayer p){
        boolean root=current(ClassState.data(p));
        modifier(p,Attributes.MAX_HEALTH,HP,root?4:0,true);
        modifier(p,Attributes.ATTACK_DAMAGE,DAMAGE,root?1:0,true);
        tick(p);
    }
    public static boolean sweep(ServerPlayer p,double reach,double multiplier){
        var direction=p.getLookAngle().multiply(1,0,1).normalize();
        var targets=p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(reach),
            t->p.distanceToSqr(t)<=reach*reach&&Abilities.canHit(p,t)&&CombatTargeting.canAttack(p,t,CombatTargeting.Context.AREA)
                &&t.position().subtract(p.position()).multiply(1,0,1).normalize().dot(direction)>=.25);
        targets.sort(java.util.Comparator.comparingDouble(p::distanceToSqr));
        if(targets.isEmpty())return false;
        float damage=(float)(p.getAttributeValue(Attributes.ATTACK_DAMAGE)*multiplier);
        for(var t:targets.stream().limit(8).toList()){
            t.hurt(p.damageSources().playerAttack(p),damage);
            p.serverLevel().sendParticles(ParticleTypes.SWEEP_ATTACK,t.getX(),t.getY()+.8,t.getZ(),1,0,0,0,0);
        }
        return true;
    }
    public static void stance(ServerPlayer p,int duration){
        ClassState.data(p).putLong(STANCE,ClassState.now(p)+duration);tick(p);
    }
    private static boolean stanceActive(ServerPlayer p){return current(ClassState.data(p))&&ClassState.data(p).getLong(STANCE)>ClassState.now(p);}
    public static void tick(ServerPlayer p){
        modifier(p,Attributes.KNOCKBACK_RESISTANCE,RESIST,stanceActive(p)?.30:0,false);
        if(!stanceActive(p))ClassState.data(p).remove(STANCE);
    }
    private static boolean direct(ServerPlayer p,DamageSource source){
        return source.getEntity() instanceof LivingEntity enemy&&enemy!=p&&source.getDirectEntity()==enemy
            &&CombatTargeting.canAttack(enemy,p)&&!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)&&!source.is(DamageTypeTags.BYPASSES_EFFECTS);
    }
    public static double dodgeChance(ServerPlayer p,DamageSource source){
        int rank=ClassState.passive(p,"druzhinnik_awareness");
        return rank>0&&direct(p,source)?ClassDefinitions.SKILLS.get("druzhinnik_awareness").power(rank):0;
    }
    @SubscribeEvent public static void damage(LivingDamageEvent.Pre e){
        if(!(e.getEntity() instanceof ServerPlayer p)||e.getNewDamage()<=0||e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)||e.getSource().is(DamageTypeTags.BYPASSES_EFFECTS))return;
        float amount=e.getNewDamage();
        if(stanceActive(p))amount*=.85F;
        if(ClassState.passive(p,"druzhinnik_hardening")>0&&direct(p,e.getSource())){
            var d=ClassState.data(p);int count=Math.floorMod(d.getInt(HITS)+1,4);d.putInt(HITS,count);
            if(count==0)amount*=.85F;
        }
        e.setNewDamage(amount);
    }
    private DruzhinnikFirstSkills(){}
}
