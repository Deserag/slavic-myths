package org.slavicmyths.entity.boss.end.chernorizets;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import org.slavicmyths.combat.*;
import org.slavicmyths.entity.boss.shared.CreatureBossBar;
import static org.slavicmyths.entity.boss.end.chernorizets.ChernorizetsRules.Skill;

public final class Chernorizets extends Monster implements NativeEncounterCombatIntent {
    private static final EntityDataAccessor<Integer> PHASE=SynchedEntityData.defineId(Chernorizets.class,EntityDataSerializers.INT),
        ACTION=SynchedEntityData.defineId(Chernorizets.class,EntityDataSerializers.INT),AGE=SynchedEntityData.defineId(Chernorizets.class,EntityDataSerializers.INT),
        RITUAL=SynchedEntityData.defineId(Chernorizets.class,EntityDataSerializers.INT);
    private final ServerBossEvent hpBar=new CreatureBossBar(this,Component.translatable("entity.slavicmyths.chernorizets"),BossEvent.BossBarColor.PURPLE,BossEvent.BossBarOverlay.PROGRESS);
    private final ServerBossEvent ritualBar=new ServerBossEvent(Component.translatable("boss.slavicmyths.chernorizets.ritual"),BossEvent.BossBarColor.YELLOW,BossEvent.BossBarOverlay.PROGRESS);
    private final long[] ready=new long[Skill.values().length],suppression=new long[8];
    private final UUID[] idols=new UUID[8];private final Set<UUID> spirits=new HashSet<>();
    private BlockPos home;private boolean bound,active;
    private int rest=20;private Skill previous=Skill.IDLE;private float channelDamage;private Vec3 aim=Vec3.ZERO;
    private UUID castTarget;
    public Chernorizets(EntityType<? extends Chernorizets> t,Level w){super(t,w);setPersistenceRequired();xpReward=0;setHealth(getMaxHealth());}
    public static AttributeSupplier.Builder attributes(){return createMonsterAttributes().add(Attributes.MAX_HEALTH,ChernorizetsRules.HP)
        .add(Attributes.ARMOR,9).add(Attributes.ARMOR_TOUGHNESS,4).add(Attributes.ATTACK_DAMAGE,28).add(Attributes.MOVEMENT_SPEED,.30)
        .add(Attributes.FOLLOW_RANGE,48).add(Attributes.KNOCKBACK_RESISTANCE,.95);}
    @Override public float getMaxHealth(){var a=getAttribute(Attributes.MAX_HEALTH);return a==null?ChernorizetsRules.HP:(float)CreatureHealthBalance.uncappedMaximum(a);}
    @Override public double getAttributeValue(Holder<Attribute> a){return a.equals(Attributes.MAX_HEALTH)&&getAttribute(a)!=null?CreatureHealthBalance.uncappedMaximum(getAttribute(a)):super.getAttributeValue(a);}
    @Override protected void registerGoals(){}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(PHASE,1);b.define(ACTION,0);b.define(AGE,0);b.define(RITUAL,0);}
    public int phase(){return entityData.get(PHASE);}public Skill skill(){return Skill.byId(entityData.get(ACTION));}public int age(){return entityData.get(AGE);}
    public int ritual(){return entityData.get(RITUAL);}public boolean fighting(){return active&&isAlive();}
    public BlockPos home(){return home==null?blockPosition():home;}
    public void bind(BlockPos floor){home=floor.immutable();bound=true;}
    public boolean bound(){return bound;}
    @Override public CombatTargeting.Intent encounterCombatIntent(){return fighting()?CombatTargeting.Intent.HOSTILE:CombatTargeting.Intent.NEUTRAL;}
    @Override public boolean removeWhenFarAway(double d){return false;}
    @Override protected boolean shouldDespawnInPeaceful(){return false;}
    @Override public boolean causeFallDamage(float d,float m,DamageSource s){return false;}
    public boolean eligible(ServerPlayer p){if(p==null||!p.isAlive()||p.isCreative()||p.isSpectator()||p.level()!=level())return false;
        Vec3 d=p.position().subtract(Vec3.atBottomCenterOf(home()));return d.horizontalDistanceSqr()<=(bound?24*24:40*40)&&d.y>=-4&&d.y<=24;}
    public boolean canBeHitBy(ServerPlayer p){return p!=null&&p.isAlive()&&!p.isSpectator()&&p.level()==level()&&(p.isCreative()||eligible(p));}
    public ServerPlayer targetPlayer(ServerLevel w){if(getTarget() instanceof ServerPlayer p&&eligible(p))return p;return w.players().stream().filter(this::eligible).min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);}
    @Override public boolean hurt(DamageSource s,float amount){
        if(!(level() instanceof ServerLevel w)||!(s.getEntity() instanceof ServerPlayer p)||!canBeHitBy(p)||!Float.isFinite(amount)||amount<=0)return false;
        if(home==null)home=blockPosition();
        float before=getHealth();boolean hit=super.hurt(s,amount*(skill()==Skill.EXHAUSTED?1.18F:1));
        if(hit&&isAlive()){if(!p.isCreative()){active=true;setTarget(p);}if(skill().channel()){channelDamage+=Math.max(0,before-getHealth());if(channelDamage>=90)interrupt(w);}updatePhase(w);}
        return hit;
    }
    private void gain(int n){entityData.set(RITUAL,ChernorizetsRules.ritual(ritual(),n));}
    private void action(Skill s){entityData.set(ACTION,s.ordinal());entityData.set(AGE,0);}
    private void updatePhase(ServerLevel w){int next=ChernorizetsRules.phase(getHealth());if(next==phase())return;entityData.set(PHASE,next);action(Skill.IDLE);rest=28;playSound(SoundEvents.BEACON_ACTIVATE,1.4F,.7F);}
    public boolean suppressed(int slot){return suppression[slot]>level().getGameTime();}
    public void suppress(int slot,int ticks){suppression[slot]=level().getGameTime()+ticks;gain(-8);if(skill().channel()&&level() instanceof ServerLevel w)interrupt(w);}
    private void interrupt(ServerLevel w){gain(-25);action(Skill.EXHAUSTED);getNavigation().stop();playSound(SoundEvents.AMETHYST_BLOCK_BREAK,1.5F,.65F);}
    private RitualIdol idol(ServerLevel w,int i){return idols[i]!=null&&w.getEntity(idols[i]) instanceof RitualIdol e&&e.ownedBy(this)?e:null;}
    public boolean canIdolAttack(int slot){
        if(!fighting()||skill().channel()||suppressed(slot)||slot>=ChernorizetsRules.awakened(phase())||!(level() instanceof ServerLevel w))return false;
        int n=0;for(int i=0;i<8;i++){var e=idol(w,i);if(e!=null&&(e.state()==RitualIdol.WARN||e.state()==RitualIdol.STRIKE))n++;}
        return n<ChernorizetsRules.simultaneous(phase());
    }
    private void ensureIdols(ServerLevel w){
        for(int i=0;i<8;i++){if(idol(w,i)!=null)continue;
            BlockPos center;
            if(bound)center=home().offset(ChernorizetsRules.postX(i),1,ChernorizetsRules.postZ(i));
            else{double a=(i+.5)*Math.PI/4;center=home().offset((int)Math.round(9*Math.cos(a)),0,(int)Math.round(9*Math.sin(a)));}
            if(!w.hasChunkAt(center))continue;
            if(!bound){int y=w.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,center.getX(),center.getZ());if(Math.abs(y-home().getY())>6)continue;center=center.atY(y);}
            var e=ChernorizetsContent.IDOL.get().create(w);if(e==null)continue;e.bind(this,i);
            boolean placed=false;
            // Exact reserved v3 pedestal first. For older temples, find a nearby clear supported cell
            // without replacing furnishings or other blocks.
            for(int offset=0;offset<=9&&!placed;offset++){
                int dx=offset==0?0:(offset-1)%3-1,dz=offset==0?0:(offset-1)/3-1;
                for(int dy:new int[]{0,-1,1}){
                    var at=center.offset(dx,dy,dz);
                    if(!w.hasChunkAt(at)||!w.getBlockState(at.below()).isFaceSturdy(w,at.below(),Direction.UP))continue;
                    e.moveTo(at.getX()+.5,at.getY(),at.getZ()+.5,(float)Math.toDegrees(Math.atan2(-(home().getX()-at.getX()),home().getZ()-at.getZ())),0);
                    if(!w.noCollision(e,e.getBoundingBox())||!w.getEntitiesOfClass(RitualIdol.class,e.getBoundingBox().inflate(.2),other->other!=e).isEmpty())continue;
                    if(w.addFreshEntity(e)){idols[i]=e.getUUID();placed=true;break;}
                }
            }
            if(!placed)e.discard();
        }
    }
    private void clearOwned(ServerLevel w){for(int i=0;i<8;i++){var e=idol(w,i);if(e!=null)e.discard();idols[i]=null;}clearSpirits(w);}
    private void clearSpirits(ServerLevel w){for(UUID id:spirits)if(w.getEntity(id) instanceof RitualSpirit s&&s.ownedBy(this))s.discard();spirits.clear();}
    private void face(Vec3 at){Vec3 d=at.subtract(position());if(d.horizontalDistanceSqr()>.01){setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));yBodyRot=yHeadRot=getYRot();}}
    private boolean sight(ServerLevel w,Vec3 from,Vec3 to){return w.clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,this)).getType()==HitResult.Type.MISS;}
    public void ring(ServerLevel w,Vec3 at,double r){for(int i=0;i<24;i++){double a=i*Math.PI/12;w.sendParticles(ParticleTypes.WITCH,at.x+r*Math.cos(a),at.y+.18,at.z+r*Math.sin(a),1,0,0,0,0);}}
    public void beam(ServerLevel w,Vec3 from,Vec3 to){Vec3 d=to.subtract(from);int n=Math.clamp((int)(d.length()*2),1,72);for(int i=0;i<=n;i++){Vec3 v=from.add(d.scale(i/(double)n));w.sendParticles(ParticleTypes.END_ROD,v.x,v.y,v.z,1,0,0,0,0);}}
    private void hit(ServerPlayer p,float raw,boolean magic){
        if(!eligible(p))return;
        float amount=magic?ChernorizetsRules.magic(raw,phase()):raw;
        if(p.hurt(magic?damageSources().indirectMagic(this,this):damageSources().mobAttack(this),amount)){
            int extra=p.hasEffect(ChernorizetsContent.MARK)?p.getEffect(ChernorizetsContent.MARK).getAmplifier()+1:0;gain(1+extra);
            if(!p.isAlive())com.mojang.logging.LogUtils.getLogger().info("Chernorizets fatal hit phase={} skill={} magic={} raw={}",phase(),skill(),magic,amount);
        }
    }
    public void spiritHit(ServerPlayer p,boolean mirror){hit(p,mirror?11:7,mirror);}
    private void area(ServerLevel w,Vec3 at,double radius,float damage,boolean magic){
        for(var p:w.players())if(eligible(p)&&p.position().distanceToSqr(at)<=radius*radius&&sight(w,at.add(0,1,0),p.getEyePosition()))hit(p,damage,magic);}
    private void melee(ServerLevel w,double radius,float damage,boolean all){
        Vec3 f=Vec3.directionFromRotation(0,getYRot());
        for(var p:w.players())if(eligible(p)&&distanceToSqr(p)<=radius*radius&&hasLineOfSight(p)){
            Vec3 d=p.position().subtract(position());if(all||f.dot(d.normalize())>.05)hit(p,damage,false);}
    }
    private void line(ServerLevel w,Vec3 from,Vec3 to,float damage,double width){
        beam(w,from,to);Vec3 d=to.subtract(from);double len=Math.max(.001,d.lengthSqr());
        for(var p:w.players())if(eligible(p)){
            Vec3 v=p.getEyePosition();double t=Math.clamp(v.subtract(from).dot(d)/len,0,1);
            if(v.distanceToSqr(from.add(d.scale(t)))<=width*width&&sight(w,from,v))hit(p,damage,true);}
    }
    private void silence(ServerLevel w,Vec3 at,double radius,int ticks){
        for(var p:w.players())if(eligible(p)&&p.position().distanceToSqr(at)<=radius*radius&&sight(w,at.add(0,1,0),p.getEyePosition())){
            long now=w.getGameTime();if(p.getPersistentData().getLong("ChernorizetsSilenceUntil")>now)continue;
            p.addEffect(new MobEffectInstance(ChernorizetsContent.SILENCE,ticks));p.getPersistentData().putLong("ChernorizetsSilenceUntil",now+ticks+120);
        }
    }
    private void mark(ServerLevel w,Vec3 at,double radius){for(var p:w.players())if(eligible(p)&&p.position().distanceToSqr(at)<radius*radius){
        var old=p.getEffect(ChernorizetsContent.MARK);p.addEffect(new MobEffectInstance(ChernorizetsContent.MARK,240,old==null?0:Math.min(2,old.getAmplifier()+1)));}}
    private void summon(ServerLevel w,Vec3 center,int count,boolean mirror){
        spirits.removeIf(id->!(w.getEntity(id) instanceof RitualSpirit s)||!s.isAlive());
        for(int i=0;i<count&&spirits.size()<6;i++){double a=random.nextDouble()*Math.PI*2;Vec3 at=center.add(3*Math.cos(a),.8,3*Math.sin(a));
            if(!w.hasChunkAt(BlockPos.containing(at)))continue;var s=ChernorizetsContent.SPIRIT.get().create(w);if(s==null)continue;s.bind(this,mirror);s.moveTo(at.x,at.y,at.z,0,0);
            if(w.noCollision(s,s.getBoundingBox())&&w.addFreshEntity(s))spirits.add(s.getUUID());else s.discard();}
    }
    public void idolStrike(ServerLevel w,RitualIdol e,Vec3 at){
        e.afterStrike();if(!fighting())return;switch(e.slot()){
            case 0->summon(w,at,1,false);
            case 1->{area(w,at,3.3,17,true);for(var p:w.players())if(eligible(p)&&p.position().distanceToSqr(at)<9)p.addEffect(new MobEffectInstance(ChernorizetsContent.NAV,100));}
            case 2->{area(w,at,3,12,true);for(var p:w.players())if(eligible(p)&&p.position().distanceToSqr(at)<9)p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,45,2));}
            case 3->silence(w,at,4,70);
            case 4->area(w,at,3.5,23,false);
            case 5->line(w,e.position().add(0,2.2,0),at.add(0,1,0),20,1.2);
            case 6->line(w,e.position().add(0,2.6,0),at.add(0,1,0),18,1);
            case 7->{mark(w,at,4);area(w,at,4,16,true);}
        }gain(3);ring(w,at,3);}
    private void commandIdols(ServerLevel w,ServerPlayer p,int n){for(int i=0;i<8&&n>0;i++){var e=idol(w,i);if(e!=null&&e.request(this,p,true))n--;}}
    private void begin(ServerLevel w,Skill s,ServerPlayer p){
        action(s);previous=s;channelDamage=0;castTarget=p.getUUID();aim=p.position().add(p.getDeltaMovement().scale(3));
        ready[s.ordinal()]=w.getGameTime()+s.cooldown;face(aim);playSound(SoundEvents.EVOKER_PREPARE_ATTACK,1.1F,.75F);
        if(s.channel()){
            Vec3 altar=Vec3.atBottomCenterOf(home().offset(0,0,bound?-10:0));
            if(w.hasChunkAt(BlockPos.containing(altar))&&w.noCollision(this,getBoundingBox().move(altar.subtract(position())))){teleportTo(altar.x,altar.y,altar.z);face(Vec3.atBottomCenterOf(home().offset(0,0,-18)));}
        }
    }
    private void choose(ServerLevel w,ServerPlayer p){
        if(ritual()>=100){begin(w,Skill.MANIFEST,p);return;}
        int total=0;int[] weights=new int[Skill.values().length];for(var s:Skill.values()){
            if(s==previous||w.getGameTime()<ready[s.ordinal()])continue;
            int k=ChernorizetsRules.weight(s,phase(),position().subtract(p.position()).horizontalDistance(),p.getY()-getY(),ritual(),spirits.size(),hasLineOfSight(p));
            weights[s.ordinal()]=k;total+=k;}
        if(total==0)return;int n=random.nextInt(total);for(var s:Skill.values()){n-=weights[s.ordinal()];if(n<0){begin(w,s,p);return;}}
    }
    private void execute(ServerLevel w,ServerPlayer p){
        Skill s=skill();int t=age();if(s==Skill.EXHAUSTED){if(t>=s.duration){action(Skill.IDLE);rest=12;}return;}
        if(!s.channel()&&t<=12){aim=p.position().add(p.getDeltaMovement().scale(2));face(aim);}
        if(t==28&&s==Skill.DOUBLE)face(p.position());
        if(s.melee()&&t<15&&distanceToSqr(p)>9)getNavigation().moveTo(p,1.2);else getNavigation().stop();
        if(t%6==0&&t<24)ring(w,s.melee()?position():aim,s.melee()?4:3);
        switch(s){
            case AXE->{if(t==18)melee(w,5,28,false);}
            case DOUBLE->{if(t==18||t==36)melee(w,5,t==18?20:24,false);}
            case SHAFT->{if(t==16){melee(w,4,18,false);if(distanceToSqr(p)<16)p.knockback(1.1,getX()-p.getX(),getZ()-p.getZ());}}
            case CRUSH->{if(t==24){area(w,position(),5.5,36,false);ring(w,position(),6);}}
            case ORB->{if(t==18)beam(w,getEyePosition(),aim.add(0,1,0));if(t==26){area(w,aim,3,16,true);mark(w,aim,3);}}
            case SEAL->{if(t==28){area(w,aim,3.5,18,true);mark(w,aim,4);}}
            case ANCESTORS->{if(t==30)summon(w,position(),2,false);}
            case SILENCE->{if(t==28)silence(w,aim,5,70);}
            case PRAYER,OFFERING->{if(t%10==0)ring(w,position(),5);if(t==55)gain(s==Skill.PRAYER?24:36);}
            case SPIN->{if(t==20||t==40)melee(w,6,24,true);}
            case BLADE->{if(t==24)line(w,getEyePosition(),aim.add(0,1,0),22,1.6);}
            case STEP->{if(t==15){Vec3 at=p.position().subtract(Vec3.directionFromRotation(0,p.getYRot()).scale(3));if(w.hasChunkAt(BlockPos.containing(at))&&w.noCollision(this,getBoundingBox().move(at.subtract(position()))))teleportTo(at.x,at.y,at.z);face(p.position());}if(t==28)melee(w,5,32,false);}
            case IDOL_WRATH->{if(t==22)commandIdols(w,p,2);}
            case DANCE->{if(t%10==0)ring(w,position(),8-t*.045);if(t==30||t==54)area(w,position(),7,16,true);}
            case CHAINS->{if(t==24){area(w,aim,3,12,true);if(p.position().distanceToSqr(aim)<9)p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,55,2));}}
            case MIRROR->{if(t==30)summon(w,position(),2,true);}
            case RUPTURE->{if(t==24||t==46){area(w,aim,t==24?3:5,24,true);ring(w,aim,5);}}
            case GREAT_SILENCE->{if(t==32)silence(w,aim,8,100);}
            case DIVINE_AXE->{if(t==20)melee(w,6,28,false);if(t==42)area(w,aim,5,20,true);}
            case EIGHT->{if(t==20||t==45||t==65)commandIdols(w,p,4);}
            case GATES->{if(t==24||t==48){summon(w,aim,2,false);ring(w,aim,4);}}
            case JUDGMENT->{if(t==22||t==44||t==62){area(w,aim,3.5,26,true);}if(t==26||t==46){aim=p.position();ring(w,aim,3.5);}}
            case RIFT->{if(t==20||t==26)beam(w,getEyePosition(),aim.add(0,1,0));if(t==34)line(w,getEyePosition(),aim.add(0,1,0),24,1.8);}
            case STORM->{if(t==24||t==46||t==64){ring(w,position(),6);area(w,position(),6,18,true);}}
            case PRISON->{if(t==28){mark(w,aim,4);if(p.position().distanceToSqr(aim)<16)p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,60,2));}}
            case LAST->{if(t==34)melee(w,7,40,true);}
            case MANIFEST->{if(t%8==0){ring(w,position(),6+t*.07);w.sendParticles(ParticleTypes.REVERSE_PORTAL,getX(),getY()+5,getZ(),24,2.3,2,2.3,.03);}
                if(t==55||t==79||t==103){double radius=t==55?5:t==79?9:13;for(var q:w.players())if(eligible(q)){double d=q.position().subtract(position()).horizontalDistance();if(Math.abs(d-radius)<2.2&&sight(w,position().add(0,2,0),q.getEyePosition()))hit(q,30,true);}}}
            default->{}
        }
        if(t>=s.duration){if(s==Skill.MANIFEST){entityData.set(RITUAL,0);for(int i=0;i<8;i++)suppression[i]=Math.max(suppression[i],w.getGameTime()+65);action(Skill.EXHAUSTED);}else{if(!s.channel())gain(4);action(Skill.IDLE);rest=ChernorizetsRules.recovery(phase());}}
    }
    @Override public void aiStep(){super.aiStep();if(!(level() instanceof ServerLevel w)||!isAlive()||isNoAi())return;
        if(home==null)home=blockPosition();updatePhase(w);
        hpBar.setProgress(Math.clamp(getHealth()/getMaxHealth(),0,1));ritualBar.setProgress(ritual()/100F);
        ritualBar.setName(Component.translatable("boss.slavicmyths.chernorizets.ritual").append(" — "+ritual()+"%"));
        var p=w.getDifficulty()==Difficulty.PEACEFUL?null:targetPlayer(w);
        if(p==null){active=false;setTarget(null);getNavigation().stop();if(skill()!=Skill.IDLE)action(Skill.IDLE);ritualBar.setVisible(false);if(tickCount%20==0){clearSpirits(w);if(bound)ensureIdols(w);else clearOwned(w);}return;}
        active=true;setTarget(p);ritualBar.setVisible(true);if(tickCount%20==0){ensureIdols(w);if(p.hasEffect(ChernorizetsContent.NAV)&&tickCount%60==0)summon(w,p.position(),1,false);}
        if(skill()!=Skill.IDLE){entityData.set(AGE,age()+1);execute(w,p);return;}
        face(p.position());if(distanceToSqr(p)>25)getNavigation().moveTo(p,1.05);else getNavigation().stop();
        if(rest>0)rest--;else choose(w,p);
    }
    @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);hpBar.addPlayer(p);ritualBar.addPlayer(p);}
    @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);hpBar.removePlayer(p);ritualBar.removePlayer(p);}
    @Override public void onRemovedFromLevel(){hpBar.removeAllPlayers();ritualBar.removeAllPlayers();super.onRemovedFromLevel();}
    @Override public void die(DamageSource s){if(level() instanceof ServerLevel w)clearOwned(w);hpBar.removeAllPlayers();ritualBar.removeAllPlayers();boolean wasDead=dead;super.die(s);if(!wasDead&&dead)org.slavicmyths.content.runes.SoulRewards.nativeDeath(this,s,5,false);}
    @Override protected void dropAllDeathLoot(ServerLevel w,DamageSource s){}
    @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);CreatureHealthBalance.mark(n);if(home!=null)n.putLong("TempleHome",home.asLong());n.putBoolean("TempleBound",bound);n.putInt("Ritual",ritual());n.putLongArray("IdolSuppression",suppression);}
    @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);home=n.contains("TempleHome")?BlockPos.of(n.getLong("TempleHome")):null;bound=n.getBoolean("TempleBound");
        entityData.set(PHASE,ChernorizetsRules.phase(getHealth()));entityData.set(RITUAL,Math.clamp(n.getInt("Ritual"),0,100));long[] a=n.getLongArray("IdolSuppression");System.arraycopy(a,0,suppression,0,Math.min(a.length,8));}
}
