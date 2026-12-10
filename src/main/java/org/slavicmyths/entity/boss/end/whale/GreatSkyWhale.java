package org.slavicmyths.entity.boss.end.whale;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.entity.PartEntity;
import org.slavicmyths.combat.CreatureHealthBalance;
import org.slavicmyths.entity.boss.shared.CreatureBossBar;
import net.minecraft.sounds.SoundSource;
import org.slavicmyths.entity.boss.end.whale.WhaleContent.Voice;
import org.slavicmyths.registry.ModEffects;
import org.slavicmyths.entity.boss.end.whale.WhaleRules.Skill;

/** Server-owned neutral roaming encounter. No target-directed attacks or block destruction. */
public final class GreatSkyWhale extends PathfinderMob {
    private static final EntityDataAccessor<Integer> SKILL=SynchedEntityData.defineId(GreatSkyWhale.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> AGE=SynchedEntityData.defineId(GreatSkyWhale.class,EntityDataSerializers.INT);
    private final CreatureBossBar bar=new CreatureBossBar(this,getDisplayName(),BossEvent.BossBarColor.PURPLE,BossEvent.BossBarOverlay.PROGRESS);
    private final Section[] parts=new Section[WhaleGeometry.HIT_SECTIONS.size()];
    private Vec3 destination;
    private int anger,rest=60,sequence,migration=2400;
    private final Set<UUID> riders=new HashSet<>();
    public GreatSkyWhale(EntityType<? extends GreatSkyWhale> type,Level world){
        super(type,world);setPersistenceRequired();setNoGravity(true);xpReward=0;setHealth(getMaxHealth());
        for(int i=0;i<parts.length;i++)parts[i]=new Section(this,i);
        setId(ENTITY_COUNTER.getAndAdd(parts.length+1)+1);
    }
    public static AttributeSupplier.Builder attributes(){return createMobAttributes().add(Attributes.MAX_HEALTH,WhaleRules.HP)
        .add(Attributes.MOVEMENT_SPEED,.18).add(Attributes.FLYING_SPEED,.18).add(Attributes.ATTACK_DAMAGE,24)
        .add(Attributes.FOLLOW_RANGE,128).add(Attributes.KNOCKBACK_RESISTANCE,1).add(Attributes.ARMOR,8);}
    @Override public float getMaxHealth(){var a=getAttribute(Attributes.MAX_HEALTH);return a==null?WhaleRules.HP:(float)CreatureHealthBalance.uncappedMaximum(a);}
    @Override public double getAttributeValue(Holder<Attribute> a){return a.equals(Attributes.MAX_HEALTH)&&getAttribute(a)!=null?CreatureHealthBalance.uncappedMaximum(getAttribute(a)):super.getAttributeValue(a);}
    @Override protected void registerGoals(){}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(SKILL,0);b.define(AGE,0);}
    public Skill skill(){return Skill.byId(entityData.get(SKILL));}
    public int skillAge(){return entityData.get(AGE);}
    public int phase(){return WhaleRules.phase(getHealth(),getMaxHealth());}
    @Override public boolean isMultipartEntity(){return true;}
    @Override public Section[] getParts(){return parts;}
    @Override public void setId(int id){super.setId(id);if(parts!=null)for(int i=0;i<parts.length;i++)if(parts[i]!=null)parts[i].setId(id+i+1);}
    @Override public boolean causeFallDamage(float d,float m,DamageSource s){return false;}
    @Override protected boolean shouldDespawnInPeaceful(){return false;}
    @Override public boolean hurt(DamageSource s,float a){
        boolean hit=super.hurt(s,a);
        if(hit&&!level().isClientSide&&s.getEntity() instanceof LivingEntity&&isAlive()){anger=1200;if(tickCount%4==0)voice(Voice.HURT,75);}
        return hit;
    }
    @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);bar.addPlayer(p);}
    @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);}
    @Override public void die(DamageSource s){voice(Voice.DEATH,150);riders.clear();bar.removeAllPlayers();super.die(s);}
    private static Vec3 forward(float yaw){double a=Math.toRadians(yaw);return new Vec3(-Math.sin(a),0,Math.cos(a));}
    private static Vec3 right(float yaw){double a=Math.toRadians(yaw);return new Vec3(Math.cos(a),0,Math.sin(a));}
    private Vec3 local(Vec3 p,Vec3 origin,float yaw){Vec3 d=p.subtract(origin);return new Vec3(d.dot(right(yaw)),d.y,d.dot(forward(yaw)));}
    private Vec3 at(double x,double y,double z){return position().add(right(getYRot()).scale(x)).add(forward(getYRot()).scale(z)).add(0,y,0);}
    public WhaleGeometry.Pose bodyPose(){return new WhaleGeometry.Pose(position(),yBodyRot,tickCount,skill(),skillAge());}
    @Override public boolean isPickable(){return false;}
    @Override public boolean isPushable(){return false;}
    @Override public boolean canBeCollidedWith(){return false;}
    private double bodyDistance(Vec3 p){
        return WhaleGeometry.distance(p,bodyPose());
    }
    private void updateParts(){
        if(parts==null)return;
        WhaleGeometry.Pose pose=bodyPose();
        for(int i=0;i<parts.length;i++)if(parts[i]!=null){
            AABB box=WhaleGeometry.worldBox(WhaleGeometry.HIT_SECTIONS.get(i),pose);
            parts[i].setPos((box.minX+box.maxX)*.5,box.minY,(box.minZ+box.maxZ)*.5);
            parts[i].setBoundingBox(box);
        }
    }
    private boolean eligible(ServerPlayer p){return p.isAlive()&&!p.isSpectator()&&!p.isCreative();}
    @Override public void tick(){
        WhaleGeometry.Pose before=bodyPose();
        super.tick();updateParts();
        if(!isAlive())return;
        if(level() instanceof ServerLevel w){
            bar.setName(getDisplayName().copy().append(" • "+Math.round(getHealth())+"/"+Math.round(getMaxHealth())));
            bar.setProgress(Mth.clamp(getHealth()/getMaxHealth(),0,1));
            carryWalkers(before);
        }else carryWalkers(before);
    }
    /** Preserve free movement; carry only a player actually in contact with an upward surface. */
    private void carryWalkers(WhaleGeometry.Pose before){
        WhaleGeometry.Pose after=bodyPose();
        boolean teleport=before.origin().distanceToSqr(after.origin())>64;
        Set<UUID> next=new HashSet<>();
        for(Player p:level().players()){
            if(!WhaleCollision.eligible(p)||p.isFallFlying()||p.getDeltaMovement().y>.12)continue;
            if(level().isClientSide&&!p.isLocalPlayer())continue;
            var contact=WhaleGeometry.contact(p.position(),before);
            if(contact==null)continue;
            Vec3 from=WhaleGeometry.world(contact.local(),contact.node(),before);
            Vec3 to=WhaleGeometry.world(contact.local(),contact.node(),after);
            if(!teleport&&WhaleGeometry.contact(to,after)==null)continue;
            Vec3 delta=to.subtract(from);
            if(teleport){
                if(p instanceof ServerPlayer server)server.teleportTo(p.getX()+delta.x,p.getY()+delta.y,p.getZ()+delta.z);
                else continue;
            }else if(delta.lengthSqr()>1E-8)WhaleCollision.carry(p,this,delta);
            if(p.getDeltaMovement().y<0)p.setDeltaMovement(p.getDeltaMovement().x,0,p.getDeltaMovement().z);
            p.setOnGround(true);p.fallDistance=0;
            next.add(p.getUUID());
        }
        riders.clear();riders.addAll(next);
    }
    @Override public void aiStep(){
        super.aiStep();
        if(!(level() instanceof ServerLevel w)||!isAlive()||isNoAi())return;
        setNoGravity(true);
        if(anger>0)anger--;
        if(anger==0&&skill()==Skill.NONE&&tickCount%360==0)voice(Voice.AMBIENT,150);
        boolean active=anger>0&&w.getDifficulty()!=Difficulty.PEACEFUL&&w.players().stream().anyMatch(p->eligible(p)&&bodyDistance(p.position())<110);
        if(active)anger=Math.max(anger,80);
        if(skill()!=Skill.NONE){
            int t=skillAge()+1;entityData.set(AGE,t);
            if(!active&&skill()!=Skill.TELEPORT){finish();return;}
            cast(w,skill(),t);
            if(t>=skill().duration)finish();
        }else if(active&&--rest<=0){
            Skill[] list=phase()==1?new Skill[]{Skill.SONG,Skill.LEFT_FIN,Skill.RIGHT_FIN,Skill.TAIL,Skill.BREATH}:
                phase()==2?new Skill[]{Skill.SONG,Skill.NET,Skill.ROLL,Skill.BREACH,Skill.TELEPORT,Skill.TAIL}:
                new Skill[]{Skill.RESONANCE,Skill.TAIL,Skill.NET,Skill.SONG,Skill.ROLL,Skill.TELEPORT,Skill.BREACH};
            begin(list[Math.floorMod(sequence++,list.length)]);
        }else if(!active&&--migration<=0){migration=2400;begin(Skill.TELEPORT);}
        if(skill()==Skill.TELEPORT||skill()==Skill.ROLL||skill()==Skill.NET){setDeltaMovement(Vec3.ZERO);return;}
        roam(w);
    }
    private void begin(Skill s){entityData.set(SKILL,s.ordinal());entityData.set(AGE,0);
        voice(s==Skill.TELEPORT?Voice.TELEPORT:Voice.WARNING,150);
    }
    /** Each listener hears one event, attenuated from the closest point of this huge animal.
     * A 112-block creature cannot use ordinary point-source sound at its entity origin.
     */
    private void voice(Voice cue,double radius){
        if(!(level() instanceof ServerLevel w))return;
        for(var p:w.players()){
            if(p.isSpectator())continue;
            double d=bodyDistance(p.position());
            if(d>radius)continue;
            float volume=(float)Math.max(.16,1.0-.82*d/radius);
            p.playNotifySound(WhaleContent.voice(cue),SoundSource.HOSTILE,volume,1F);
        }
    }
    private void finish(){entityData.set(SKILL,0);entityData.set(AGE,0);rest=phase()==3?45:75;}
    private AABB envelope(Vec3 offset){return new AABB(getX()-67,getY(),getZ()-67,getX()+67,getY()+43,getZ()+67).move(offset);}
    boolean clear(ServerLevel w,Vec3 offset){
        AABB b=envelope(offset);
        if(b.minY<w.getMinBuildHeight()||b.maxY>=w.getMaxBuildHeight())return false;
        if(w.dimension().equals(Level.END)&&Math.hypot(getX()+offset.x,getZ()+offset.z)<1150)return false;
        for(int x=Mth.floor(b.minX)>>4;x<=Mth.floor(b.maxX)>>4;x++)for(int z=Mth.floor(b.minZ)>>4;z<=Mth.floor(b.maxZ)>>4;z++)
            if(!w.hasChunkAt(new BlockPos(x<<4,Mth.floor(b.minY),z<<4)))return false;
        return w.getWorldBorder().isWithinBounds(b)&&!w.getBlockCollisions(this,b).iterator().hasNext();
    }
    private void roam(ServerLevel w){
        if(destination==null||position().distanceToSqr(destination)<16||tickCount%200==0){
            destination=null;
            for(int i=0;i<8;i++){double a=random.nextDouble()*Math.PI*2;
                Vec3 p=position().add(Math.cos(a)*60,random.nextInt(19)-9,Math.sin(a)*60);
                if(clear(w,p.subtract(position()))){destination=p;break;}
            }
        }
        if(destination==null){setDeltaMovement(Vec3.ZERO);return;}
        Vec3 step=destination.subtract(position()).normalize().scale(skill()==Skill.NONE?.18:.09);
        if(skill()==Skill.BREACH)step=step.add(0,skillAge()<50?-.25:.25,0);
        // Check the swept region ahead periodically, not the entire giant volume every tick.
        if(tickCount%20==0&&!clear(w,step.scale(21))){destination=null;setDeltaMovement(Vec3.ZERO);return;}
        setDeltaMovement(step);
        float wanted=(float)Math.toDegrees(Math.atan2(-step.x,step.z));
        setYRot(Mth.approachDegrees(getYRot(),wanted,.65F));yBodyRot=getYRot();yHeadRot=getYRot();
    }
    private void cast(ServerLevel w,Skill s,int t){
        if(t%8==0)ring(w,Math.min(100,t),s==Skill.TELEPORT?ParticleTypes.PORTAL:ParticleTypes.CLOUD);
        switch(s){
            case SONG,RESONANCE->{int period=s==Skill.SONG?24:16;if(t>=30&&(t-30)%period==0)soundPulse(w,s==Skill.SONG?18:26);}
            case LEFT_FIN,RIGHT_FIN,TAIL,BREATH,ROLL,BREACH->{if(t==35||s==Skill.BREACH&&t==80)physical(w,s);}
            case NET->{if(t>=36&&t<=86&&t%10==0)physical(w,s);}
            case TELEPORT->{if(t==60)jump(w,anger>0);}
            default->{}
        }
    }
    private void ring(ServerLevel w,double r,net.minecraft.core.particles.ParticleOptions type){
        Vec3 c=position().add(0,23,0);
        for(int i=0;i<36;i++){double a=i*Math.PI/18;w.sendParticles(type,c.x+Math.cos(a)*r,c.y,c.z+Math.sin(a)*r,1,0,0,0,.01);}
    }
    private void soundPulse(ServerLevel w,float damage){
        voice(skill()==Skill.RESONANCE?Voice.RESONANCE:Voice.SONG,125);
        for(var p:w.players()){
            if(!eligible(p))continue;double d=bodyDistance(p.position());int level=WhaleRules.stun(d);
            if(level==0)continue;
            p.hurt(damageSources().mobAttack(this),damage*(.45F+.14F*level));
            int amp=level-1;int duration=100+level*20;
            var old=p.getEffect(WhaleContent.STUN);
            if(old==null||old.getAmplifier()<=amp){
                p.addEffect(new MobEffectInstance(WhaleContent.STUN,duration,amp));
                p.addEffect(new MobEffectInstance(MobEffects.CONFUSION,duration,amp));
                p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,duration,amp));
                if(level>=3)p.addEffect(new MobEffectInstance(ModEffects.RARE_BLEED,duration,WhaleRules.bleeding(level)-1));
            }
            Vec3 away=p.position().subtract(position()).normalize();p.push(away.x*.45,away.y*.3,away.z*.45);p.hurtMarked=true;
        }
    }
    private void physical(ServerLevel w,Skill s){
        if(s!=Skill.NET||skillAge()==40)voice(switch(s){case LEFT_FIN,RIGHT_FIN->Voice.FIN;case TAIL->Voice.TAIL;case BREATH->Voice.BREATH;case NET->Voice.NET;case ROLL->Voice.ROLL;case BREACH->Voice.BREACH;default->Voice.WARNING;},100);
        for(var p:w.players()){
            if(!eligible(p)||bodyDistance(p.position())>55)continue;
            Vec3 q=local(p.position(),position(),getYRot());
            boolean hit=switch(s){
                case LEFT_FIN->q.x<-14;case RIGHT_FIN->q.x>14;case TAIL->q.z<-24;
                case BREATH->q.z>15&&Math.abs(q.x)<15&&q.y>30;
                case ROLL->bodyDistance(p.position())<14;case NET->bodyDistance(p.position())<45;
                case BREACH->bodyDistance(p.position())<35;default->false;
            };
            if(!hit)continue;
            Vec3 dir=p.position().subtract(position()).normalize();
            if(s==Skill.NET)dir=dir.scale(-.6);
            p.hurt(damageSources().mobAttack(this),s==Skill.NET?6:20+phase()*4);
            p.push(dir.x*1.6,s==Skill.BREATH?2.1:dir.y*.6+.3,dir.z*1.6);p.hurtMarked=true;
        }
    }
    private void jump(ServerLevel w,boolean fighting){
        for(int i=0;i<16;i++){
            double a=random.nextDouble()*Math.PI*2,r=i<8?(fighting?150+random.nextDouble()*100:1000+random.nextDouble()*2000):65+random.nextDouble()*75;
            Vec3 shift=new Vec3(Math.cos(a)*r,0,Math.sin(a)*r);
            if(!clear(w,shift))continue;
            boolean safe=true;
            for(var p:w.players())if(WhaleCollision.eligible(p)&&WhaleGeometry.contact(p.position(),bodyPose())!=null&&!w.noCollision(p,p.getBoundingBox().move(shift))){safe=false;break;}
            if(!safe)continue;
            voice(Voice.TELEPORT,125);Vec3 dest=position().add(shift);teleportTo(dest.x,dest.y,dest.z);voice(Voice.TELEPORT,125);
            // Deck carry in tick uses the original position and applies the same displacement once.
            destination=null;setDeltaMovement(Vec3.ZERO);return;
        }
    }
    @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);CreatureHealthBalance.mark(n);n.putInt("WhaleAnger",anger);n.putInt("WhaleMigration",migration);n.putInt("WhaleSequence",sequence);}
    @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);anger=Math.clamp(n.getInt("WhaleAnger"),0,1200);migration=n.contains("WhaleMigration")?Math.clamp(n.getInt("WhaleMigration"),0,2400):2400;sequence=Math.max(0,n.getInt("WhaleSequence"));setNoGravity(true);}
    public static final class Section extends PartEntity<GreatSkyWhale>{
        private final int index;
        Section(GreatSkyWhale p,int i){super(p);index=i;noPhysics=true;refreshDimensions();}
        @Override public EntityDimensions getDimensions(Pose p){return EntityDimensions.scalable(1,1);}
        @Override public boolean canBeCollidedWith(){return false;}
        @Override public boolean isPickable(){return getParent().isAlive();}
        @Override public boolean is(Entity other){return other==this||other==getParent();}
        @Override public boolean hurt(DamageSource s,float a){return isPickable()&&getParent().hurt(s,a);}
        @Override protected void defineSynchedData(SynchedEntityData.Builder b){}
        @Override protected void readAdditionalSaveData(CompoundTag n){}
        @Override protected void addAdditionalSaveData(CompoundTag n){}
        @Override public boolean shouldBeSaved(){return false;}
    }
}
