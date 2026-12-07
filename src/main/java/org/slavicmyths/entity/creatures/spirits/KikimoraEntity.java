package org.slavicmyths.entity.creatures.spirits;

import org.slavicmyths.entity.ai.AttackTimeline;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.*;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
public final class KikimoraEntity extends LandSpiritEntity {
    private long nextNoticeSound;private int attention;private double fleeX,fleeZ;
    public enum Behavior { IDLE, STALK, HIDE, PEEK, AMBUSH, SCRATCH_COMBO, FLEE_REPOSITION, COOLDOWN }
    private final KikimoraCombat combat=new KikimoraCombat(this);private Behavior behavior=Behavior.IDLE;
    public Behavior behavior(){return behavior;}
    void setBehavior(Behavior value){behavior=value;}
    public KikimoraEntity(EntityType<? extends KikimoraEntity> t,Level w){super(t,w);}
    public static AttributeSupplier.Builder attributes(){return createMobAttributes().add(Attributes.MAX_HEALTH,75).add(Attributes.MOVEMENT_SPEED,.28).add(Attributes.ATTACK_DAMAGE,5).add(Attributes.ARMOR,2).add(Attributes.FOLLOW_RANGE,28);}
    @Override protected boolean meleeReady(){return false;}
    @Override protected AttackTimeline attackTimeline(){return combat.timeline();}
    @Override protected void abilityTick(){combat.tick();}
    @Override protected void think(){
        Player p=nearby(18);
        if(getTarget()!=null){
            return;
        }
        if(state()==4 && level().getGameTime()<angryUntil){getNavigation().moveTo(fleeX,getY(),fleeZ,1.36);return;}
        if(p==null){attention=0;state(0);behavior=Behavior.IDLE;wander();return;}
        double d=distanceToSqr(p);getLookControl().setLookAt(p,30,30);
        if(d<49)attention+=org.slavicmyths.rpg.PathData.has(p,"quiet_step")?15:20;else attention=Math.max(0,attention-20);
        if(d<4 || attention>200 || (!level().isDay() && d<64 && random.nextInt(40)==0)){provoke(p);return;}
        if(hasLineOfSight(p) && (level().isDay() || random.nextInt(3)==0)){if(state()!=1 && level().getGameTime()>nextNoticeSound){voice("notice",.25F);nextNoticeSound=level().getGameTime()+500;}state(1);behavior=Behavior.PEEK;getNavigation().stop();}
        else {state(2);behavior=hasLineOfSight(p)?Behavior.STALK:Behavior.HIDE;Vec3 side=p.getLookAngle();getNavigation().moveTo(p.getX()+side.z*6,p.getY(),p.getZ()-side.x*6,.85);}
    }
    @Override public int getAmbientSoundInterval(){return 650;}
    @Override public void playAmbientSound(){if(morState()!=0)return;if(!level().isClientSide){if(tickCount%3==0)voice("laugh",.22F);else voice("ambient",.25F);}}
    @Override protected void playStepSound(net.minecraft.core.BlockPos pos,net.minecraft.world.level.block.state.BlockState block){if(!level().isClientSide && tickCount%2==0)voice("step",.1F);}
    @Override public boolean doHurtTarget(net.minecraft.world.entity.Entity target){boolean hit=super.doHurtTarget(target);if(hit && !level().isClientSide)voice("attack",.4F);return hit;}
}
