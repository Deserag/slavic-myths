package org.slavicmyths.rpg.classes;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.slavicmyths.registry.ModEntities;
import org.slavicmyths.registry.ModEffects;
import org.slavicmyths.morozko.FrostWorld;
import org.slavicmyths.entity.boss.winter.morozko.PlayerDouble;
import java.util.UUID;

@EventBusSubscriber(modid="slavicmyths")
public final class MageSummons {
    private static final String OWNER="MageSummonOwner", CLASS="MageSummonClass", UNTIL="MageSummonUntil", TARGET="MageSummonTarget", DAMAGE="MageSummonDamage", MOR="MageSummonMor";
    private MageSummons(){}
    public static boolean owned(Entity e){return e!=null&&e.getPersistentData().hasUUID(OWNER);}
    static boolean belongs(Entity e,ServerPlayer p){return owned(e)&&e.getPersistentData().getUUID(OWNER).equals(p.getUUID());}
    private static java.util.List<Mob> nearby(ServerPlayer p){return p.serverLevel().getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(96),e->belongs(e,p));}
    public static void clear(ServerPlayer p){for(Mob e:nearby(p))e.discard();}
    public static void focus(ServerPlayer p,LivingEntity t){for(Mob e:nearby(p))e.getPersistentData().putUUID(TARGET,t.getUUID());}
    public static boolean spawn(ServerPlayer p,MageClasses.Skill s){
        ServerLevel level=p.serverLevel();
        var cls=MageClasses.current(ClassState.data(p));if(cls==null)return false;
        int available=Math.max(0,8-nearby(p).size()),count=Math.min(available,Math.max(1,s.count()));
        boolean mor=s.mechanic().equals("mor_summon");int made=0;
        for(int i=0;i<count;i++){
            EntityType<?> type=switch(s.mechanic()){
                case "animal"->switch(i%3){case 0->ModEntities.FOREST_WOLF.get();case 1->ModEntities.BOAR.get();default->ModEntities.BROWN_BEAR.get();};
                case "monster"->switch(i%3){case 0->EntityType.SPIDER;case 1->ModEntities.UPYR.get();default->ModEntities.NAV.get();};
                case "dead"->i%2==0?EntityType.ZOMBIE:EntityType.SKELETON;
                case "spirit"->EntityType.VEX;
                case "nav"->ModEntities.NAV.get();
                case "mor_summon"->switch(i%3){case 0->ModEntities.LESHY.get();case 1->ModEntities.POLUDNITSA.get();default->ModEntities.KIKIMORA.get();};
                case "clone"->org.slavicmyths.morozko.FrostContent.MIRROR_ENTITY.get();
                default->EntityType.WOLF;
            };
            // All summoned creatures have a separate, bounded class-owned lifetime.
            if(!(type.create(level) instanceof Mob mob))continue;
            double angle=2*Math.PI*i/Math.max(1,count);
            Vec3 wanted=p.position().add(Math.cos(angle)*2.5,0,Math.sin(angle)*2.5);
            Vec3 pos=FrostWorld.safe(level,wanted,mob.getBbWidth(),mob.getBbHeight(),4);
            if(pos==null){mob.discard();continue;}
            if(mob instanceof PlayerDouble clone)clone.configure(p);
            mob.setPos(pos);mob.setNoAi(true);mob.setPersistenceRequired();
            double health=MageClasses.summonHealth(cls.stage(),mor,MageCombat.passive(p,"summon_health"));
            if(mor&&mob instanceof org.slavicmyths.entity.creatures.spirits.LandSpiritEntity spirit)spirit.morSync(2,0,0);
            var attr=mob.getAttribute(Attributes.MAX_HEALTH);if(attr!=null)attr.setBaseValue(health);
            mob.setHealth((float)health);
            var d=mob.getPersistentData();d.putUUID(OWNER,p.getUUID());d.putString(CLASS,cls.id());
            d.putLong(UNTIL,level.getGameTime()+Math.max(40,(long)(s.duration()*(1+MageCombat.passive(p,"summon_duration")))));d.putDouble(DAMAGE,Math.max(2,s.power()*(1+MageCombat.passive(p,"summon_power"))));d.putBoolean(MOR,mor);
            d.putBoolean("ClassXpArtificial",true);d.putDouble("MageSummonMaxHealth",health);
            LivingEntity target=MageCombat.focused(p);if(target!=null)d.putUUID(TARGET,target.getUUID());
            if(level.addFreshEntity(mob))made++;else mob.discard();
        }
        return made>0;
    }
    @SubscribeEvent public static void tick(EntityTickEvent.Post event){
        if(!(event.getEntity() instanceof Mob mob)||!owned(mob)||!(mob.level() instanceof ServerLevel level))return;
        var d=mob.getPersistentData();ServerPlayer p=level.getServer().getPlayerList().getPlayer(d.getUUID(OWNER));
        if(p==null||p.level()!=level||!MageCombat.valid(p,d.getString(CLASS))||level.getGameTime()>=d.getLong(UNTIL)||mob.distanceToSqr(p)>96*96){mob.discard();return;}
        double max=d.getDouble("MageSummonMaxHealth");var hp=mob.getAttribute(Attributes.MAX_HEALTH);if(max>0&&hp!=null&&Math.abs(hp.getValue()-max)>.001){hp.setBaseValue(max);mob.setHealth(Math.min(mob.getHealth(),(float)max));}
        LivingEntity t=MageCombat.focused(p);
        if(t!=null&&!MageCombat.targetLegal(p,t))t=null;
        if(t!=null&&t.distanceToSqr(p)>48*48)t=null;
        Vec3 dest=t==null?p.position():t.position();
        double distance=mob.position().distanceTo(dest);
        if(mob.distanceToSqr(p)>24*24&&mob.tickCount%20==0){Vec3 safe=FrostWorld.safe(level,p.position().add(2,0,2),mob.getBbWidth(),mob.getBbHeight(),4);if(safe!=null)mob.setPos(safe);}
        if(distance>(t==null?3:2)){
            Vec3 delta=dest.subtract(mob.position());Vec3 step=new Vec3(delta.x,0,delta.z).normalize().scale(.24);
            mob.move(MoverType.SELF,step);
            mob.setYRot((float)(Math.atan2(-step.x,step.z)*180/Math.PI));
        }
        if(t!=null&&distance<3&&mob.hasLineOfSight(t)&&level.getGameTime()>=d.getLong("MageSummonAttack")){
            d.putLong("MageSummonAttack",level.getGameTime()+22);mob.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            MageCombat.summonHit(p,mob,t,d.getDouble(DAMAGE));
            if(d.getBoolean(MOR)&&t.isAlive())t.addEffect(new MobEffectInstance(ModEffects.MOROVA_PLAGUE,100,0),p);
        }
    }
    @SubscribeEvent public static void incoming(LivingIncomingDamageEvent event){
        if(owned(event.getSource().getEntity())||owned(event.getSource().getDirectEntity()))event.setCanceled(true);
    }
    @SubscribeEvent public static void drops(LivingDropsEvent event){if(owned(event.getEntity()))event.getDrops().clear();}
    @SubscribeEvent public static void xp(LivingExperienceDropEvent event){if(owned(event.getEntity()))event.setDroppedExperience(0);}
    @SubscribeEvent public static void interact(PlayerInteractEvent.EntityInteract event){if(owned(event.getTarget())){event.setCancellationResult(net.minecraft.world.InteractionResult.FAIL);event.setCanceled(true);}}
    @SubscribeEvent public static void interactSpecific(PlayerInteractEvent.EntityInteractSpecific event){if(owned(event.getTarget())){event.setCancellationResult(net.minecraft.world.InteractionResult.FAIL);event.setCanceled(true);}}
}
