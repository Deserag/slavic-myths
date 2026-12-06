package org.slavicmyths.entity.boss.badlands.kingdom;

import org.slavicmyths.entity.boss.shared.CreatureBossBar;


import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import org.slavicmyths.combat.*;

public final class CopperMistress extends Monster {
    public static final float HP=1600, FLOOR=159;
    public enum Skill {
        IDLE(0,0,1), HAMMERS(200,480,1), PICK(48,320,1), WATER(90,400,2),
        FIRE(100,440,2), ORE(100,160,1), RISE(90,240,1), FALL(90,280,2),
        WAVE(72,600,3), GOLEMS(44,700,1), BARRIER(120,600,2),
        PULL(90,360,2), LINK(90,500,2), REPEL(44,360,2), YIELD(0,0,4);
        final int duration,cooldown,phase;
        Skill(int duration,int cooldown,int phase){this.duration=duration;this.cooldown=cooldown;this.phase=phase;}
    }
    private static final EntityDataAccessor<Integer> ACTION=SynchedEntityData.defineId(CopperMistress.class,EntityDataSerializers.INT),
        AGE=SynchedEntityData.defineId(CopperMistress.class,EntityDataSerializers.INT),
        PHASE=SynchedEntityData.defineId(CopperMistress.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<BlockPos> HAMMER_A=SynchedEntityData.defineId(CopperMistress.class,EntityDataSerializers.BLOCK_POS),HAMMER_B=SynchedEntityData.defineId(CopperMistress.class,EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Integer> HAMMER_A_T=SynchedEntityData.defineId(CopperMistress.class,EntityDataSerializers.INT),HAMMER_B_T=SynchedEntityData.defineId(CopperMistress.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> ACTIVE=SynchedEntityData.defineId(CopperMistress.class,EntityDataSerializers.BOOLEAN);
    private final ServerBossEvent bar=new CreatureBossBar(this,Component.translatableWithFallback("entity.slavicmyths.copper_mistress","Хозяйка Медной горы"),BossEvent.BossBarColor.GREEN,BossEvent.BossBarOverlay.PROGRESS);
    private final long[] ready=new long[Skill.values().length];
    private final Set<UUID> participants=new LinkedHashSet<>();
    private final Set<UUID> rewardClaims=new HashSet<>();
    private final List<UUID> summons=new ArrayList<>();
    private final List<Strike> strikes=new ArrayList<>();
    private final List<Shot> shots=new ArrayList<>();
    private final Set<UUID> waveHits=new HashSet<>();
    private Vec3 home,aim=Vec3.ZERO;
    private UUID marked,linked;
    private int rest=30,idleTicks;
    private Skill queuedCombo;
    private boolean comboCast;
    private long targetCacheTick=Long.MIN_VALUE;
    private List<ServerPlayer> targetCache=List.of();
    private record Strike(Vec3 pos,long due,Skill kind,UUID visual){}
    private static final class Shot {
        Vec3 pos; final Vec3 velocity; final UUID visual; final BlockParticleOption ore; int life=35;
        Shot(Vec3 p,Vec3 v,UUID visual,BlockParticleOption ore){pos=p;velocity=v;this.visual=visual;this.ore=ore;}
    }
    public CopperMistress(EntityType<? extends CopperMistress> type,Level world){
        super(type,world);setPersistenceRequired();xpReward=0;setHealth(getMaxHealth());
    }
    public static AttributeSupplier.Builder attributes(){
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,HP).add(Attributes.ARMOR,16)
            .add(Attributes.ATTACK_DAMAGE,10).add(Attributes.MOVEMENT_SPEED,.25)
            .add(Attributes.FOLLOW_RANGE,48).add(Attributes.KNOCKBACK_RESISTANCE,1);
    }
    @Override public float getMaxHealth(){return (float)CreatureHealthBalance.uncappedMaximum(getAttribute(Attributes.MAX_HEALTH));}
    @Override public double getAttributeValue(Holder<Attribute> a){return a.equals(Attributes.MAX_HEALTH)?CreatureHealthBalance.uncappedMaximum(getAttribute(a)):super.getAttributeValue(a);}
    @Override protected void registerGoals(){}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){
        super.defineSynchedData(b);b.define(ACTION,0);b.define(AGE,0);b.define(PHASE,1);b.define(ACTIVE,false);b.define(HAMMER_A,BlockPos.ZERO);b.define(HAMMER_B,BlockPos.ZERO);b.define(HAMMER_A_T,-100);b.define(HAMMER_B_T,-100);
    }
    public Skill skill(){return Skill.values()[Math.clamp(entityData.get(ACTION),0,Skill.values().length-1)];}
    public int age(){return entityData.get(AGE);}
    public BlockPos hammerTarget(int i){return entityData.get(i==0?HAMMER_A:HAMMER_B);}
    public int hammerStart(int i){return entityData.get(i==0?HAMMER_A_T:HAMMER_B_T);}
    public int phase(){return entityData.get(PHASE);}
    public boolean fighting(){return entityData.get(ACTIVE)&&!passed();}
    public boolean passed(){return skill()==Skill.YIELD;}
    @Override public boolean removeWhenFarAway(double d){return false;}
    @Override public boolean isPushable(){return false;}
    @Override public void setHealth(float hp){super.setHealth(Math.max(FLOOR,hp));}
    @Override public boolean hurt(DamageSource s,float amount){
        if(passed()||!Float.isFinite(amount)||amount<=0||!(level() instanceof ServerLevel w))return false;
        if(!(s.getEntity() instanceof ServerPlayer p)||!valid(p))return false;
        boolean hit=super.hurt(s,amount*(skill()==Skill.BARRIER?.50F:1F));
        if(hit){
            participants.add(p.getUUID());entityData.set(ACTIVE,true);setTarget(p);
            if(getHealth()<=FLOOR)finish(w);
        }
        return hit;
    }
    @Override public void die(DamageSource source){if(level() instanceof ServerLevel w)finish(w);}
    @Override protected void dropAllDeathLoot(ServerLevel w,DamageSource s){}
    private boolean valid(ServerPlayer p){
        return p!=null&&p.level()==level()&&p.isAlive()&&!p.isCreative()&&!p.isSpectator()
            &&distanceToSqr(p)<48*48&&(home==null||p.position().distanceToSqr(home)<32*32)
            &&(!getPersistentData().contains("SlavicMalachiteOrigin")||inArena(p.position()))
            &&CombatTargeting.canAttack(this,p,CombatTargeting.Context.AREA);
    }
    private boolean inArena(Vec3 p){
        BlockPos o=BlockPos.of(getPersistentData().getLong("SlavicMalachiteOrigin"));
        return p.x>=o.getX()+66&&p.x<=o.getX()+126&&p.z>=o.getZ()+90&&p.z<=o.getZ()+144
            &&p.y>=o.getY()+4&&p.y<=o.getY()+23;
    }
    public List<ServerPlayer> targets(ServerLevel w){
        if(targetCacheTick!=w.getGameTime()){targetCacheTick=w.getGameTime();targetCache=w.getEntitiesOfClass(ServerPlayer.class,getBoundingBox().inflate(48),this::valid);}
        return targetCache;
    }
    private ServerPlayer player(ServerLevel w,UUID id){
        if(id==null)return null;ServerPlayer p=w.getServer().getPlayerList().getPlayer(id);return valid(p)?p:null;
    }
    private static Vec3 flat(Vec3 v){return v.multiply(1,0,1);}
    private Vec3 forward(){return flat(Vec3.directionFromRotation(0,getYRot())).normalize();}
    private void face(Vec3 p){Vec3 d=flat(p.subtract(position()));if(d.lengthSqr()>.01){setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));yBodyRot=yHeadRot=getYRot();}}
    private void stop(){getNavigation().stop();setDeltaMovement(0,getDeltaMovement().y,0);}
    private boolean clear(ServerLevel w,Vec3 a,Vec3 b){
        return w.clip(new ClipContext(a,b,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,this)).getType()==HitResult.Type.MISS;
    }
    private void hit(ServerPlayer p,float damage){if(valid(p))p.hurt(damageSources().mobAttack(this),damage);}
    private void ring(ServerLevel w,Vec3 pos,double r,ParticleOptions type){
        for(int i=0;i<12;i++){double a=i*Math.PI/6;Vec3 q=pos.add(r*Math.cos(a),.12,r*Math.sin(a));w.sendParticles(type,q.x,q.y,q.z,1,0,0,0,0);}
    }
    private void fx(ServerLevel w,ParticleOptions type,Vec3 p,int n,double spread){
        w.sendParticles(type,p.x,p.y,p.z,n,spread,spread,spread,.025);
    }
    private static BlockParticleOption ore(){return new BlockParticleOption(ParticleTypes.BLOCK,Blocks.COPPER_ORE.defaultBlockState());}
    private void area(ServerLevel w,Vec3 at,double r,float damage,Skill kind){
        for(ServerPlayer p:targets(w)){
            if(flat(p.position().subtract(at)).lengthSqr()>r*r||Math.abs(p.getY()-at.y)>3||!clear(w,at.add(0,.5,0),p.getEyePosition()))continue;
            hit(p,damage);
            if(kind==Skill.FIRE)p.setRemainingFireTicks(Math.max(p.getRemainingFireTicks(),80));
            if(kind==Skill.WATER){p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,80,0));p.knockback(.7,at.x-p.getX(),at.z-p.getZ());}
        }
    }
    private void mark(ServerLevel w,Vec3 pos,Skill kind,int delay){
        if(strikes.size()>=24||!w.hasChunkAt(BlockPos.containing(pos)))return;
        if(getPersistentData().contains("SlavicMalachiteOrigin")&&!inArena(pos))return;
        UUID visual=null;
        if(kind==Skill.RISE||kind==Skill.FALL){
            float height=0;
            if(kind==Skill.FALL){
                for(int i=1;i<=8;i++){
                    BlockPos b=BlockPos.containing(pos.add(0,i,0));
                    if(!w.hasChunkAt(b)||!w.getBlockState(b).getCollisionShape(w,b).isEmpty())break;
                    height=i-.25F;
                }
                if(height<1.6F)return;
            }
            visual=CopperTrialVisual.spawn(this,pos,kind==Skill.RISE?0:1,delay,height,0);
        }
        strikes.add(new Strike(pos,w.getGameTime()+delay,kind,visual));
    }
    private void strikeTick(ServerLevel w){
        for(var it=strikes.iterator();it.hasNext();){
            Strike s=it.next();Vec3 p=s.pos();long left=s.due()-w.getGameTime();
            if(left>0){
                if(left%5==0)ring(w,p,s.kind()==Skill.HAMMERS?1.5:1.9,ParticleTypes.HAPPY_VILLAGER);
                continue;
            }
            switch(s.kind()){
                case HAMMERS -> {for(int i=-2;i<=2;i++)fx(w,ore(),p.add(i*.25,.65,0),4,.12);area(w,p,1.5,14,Skill.HAMMERS);}
                case RISE -> {for(int i=0;i<6;i++)fx(w,ore(),p.add(0,i*.38,0),5,.18);area(w,p,1.9,16,Skill.RISE);}
                case FALL -> {fx(w,ore(),p.add(0,.6,0),24,.55);area(w,p,1.9,20,Skill.FALL);}
                case WATER -> {fx(w,ParticleTypes.SPLASH,p.add(0,.5,0),24,.7);area(w,p,2.4,6,Skill.WATER);}
                case FIRE -> {for(int i=0;i<5;i++)fx(w,ParticleTypes.FLAME,p.add(0,i*.6,0),8,.35);area(w,p,1.9,16,Skill.FIRE);}
                default -> {}
            }
            it.remove();
        }
    }
    private void shotTick(ServerLevel w){
        for(var it=shots.iterator();it.hasNext();){
            Shot s=it.next();Vec3 next=s.pos.add(s.velocity);
            if(--s.life<=0||!w.hasChunkAt(BlockPos.containing(next))||!clear(w,s.pos,next)){removeVisual(w,s.visual);it.remove();continue;}
            boolean impact=false;
            for(ServerPlayer p:targets(w))if(p.getBoundingBox().inflate(.25).clip(s.pos,next).isPresent()){hit(p,8);impact=true;break;}
            if(impact){fx(w,s.ore,next,8,.2);removeVisual(w,s.visual);it.remove();continue;}
            s.pos=next;if(s.visual!=null&&w.getEntity(s.visual) instanceof CopperTrialVisual v)v.setPos(next);if(tickCount%3==0)fx(w,s.ore,next,1,.08);
        }
    }
    private void begin(Skill a,ServerPlayer p,ServerLevel w){
        entityData.set(ACTION,a.ordinal());entityData.set(AGE,0);marked=p.getUUID();linked=null;aim=p.position();waveHits.clear();
        entityData.set(HAMMER_A_T,-100);entityData.set(HAMMER_B_T,-100);
        if(a==Skill.LINK){var others=targets(w).stream().filter(q->q!=p).toList();if(!others.isEmpty())linked=others.get(random.nextInt(others.size())).getUUID();}
        ready[a.ordinal()]=w.getGameTime()+Math.max(a.duration+20,phase()==3?(int)(a.cooldown*.8):a.cooldown);
        face(aim);stop();
    }
    private void choose(ServerLevel w,ServerPlayer p){
        var options=new ArrayList<Skill>();
        int count=targets(w).size();
        for(Skill s:Skill.values()){
            if(s==Skill.IDLE||s==Skill.YIELD||s.phase>phase()||ready[s.ordinal()]>w.getGameTime())continue;
            if(s==Skill.LINK&&count<2||s==Skill.PICK&&distanceToSqr(p)>9*9||s==Skill.REPEL&&distanceToSqr(p)>6*6)continue;
            if(s==Skill.GOLEMS&&summons.size()>=4)continue;
            options.add(s);
        }
        if(!options.isEmpty())begin(options.get(random.nextInt(options.size())),p,w);
    }
    private void pull(ServerLevel w,ServerPlayer p,Vec3 to){
        if(p==null||!CombatTargeting.canControl(this,p)||!clear(w,p.getEyePosition(),to.add(0,1,0)))return;
        Vec3 d=flat(to.subtract(p.position()));if(d.lengthSqr()<1)return;
        double metal=0;
        for(var item:p.getArmorSlots()){
            String id=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item.getItem()).getPath();
            if(id.contains("iron")||id.contains("gold")||id.contains("chainmail")||id.contains("copper"))metal+=1;
            else if(id.contains("netherite"))metal+=.5;
        }
        Vec3 v=d.normalize().scale(Math.min(.30,d.length()*.10)*(.65+.16*metal));
        p.setDeltaMovement(p.getDeltaMovement().add(v).multiply(.83,1,.83));p.hurtMarked=true;
        fx(w,ParticleTypes.HAPPY_VILLAGER,p.position().add(0,1,0),3,.25);
    }
    private void summon(ServerLevel w){
        summons.removeIf(id->!(w.getEntity(id) instanceof CopperTrialGolem g)||!g.isAlive());
        int limit=phase()+1;
        for(int i=0;i<limit&&summons.size()<limit;i++){
            double a=2*Math.PI*i/limit+random.nextDouble()*.4;
            BlockPos pos=BlockPos.containing(position().add(Math.cos(a)*3,0,Math.sin(a)*3));
            if(!w.hasChunkAt(pos)||!w.getBlockState(pos.below()).isSolidRender(w,pos.below()))continue;
            var g=org.slavicmyths.registry.ModEntities.COPPER_TRIAL_GOLEM.get().create(w);if(g==null)continue;
            g.bind(getUUID(),w.getGameTime()+600);g.moveTo(pos.getX()+.5,pos.getY(),pos.getZ()+.5,getYRot(),0);
            if(w.noCollision(g)&&w.addFreshEntity(g)){summons.add(g.getUUID());fx(w,ore(),g.position(),20,.4);}
        }
    }
    private void cast(ServerLevel w,ServerPlayer p){
        int t=age();Skill a=skill();ServerPlayer chosen=player(w,marked),other=player(w,linked);
        if(t<26&&t%5==0)ring(w,position(),a==Skill.WAVE?5:1.7,ParticleTypes.HAPPY_VILLAGER);
        switch(a){
            case HAMMERS -> {
                if(t>=20&&t<=160&&t%20==0){var ps=targets(w);if(!ps.isEmpty()){ServerPlayer q=ps.get((t/20)%ps.size());int i=(t/20)&1;entityData.set(i==0?HAMMER_A:HAMMER_B,BlockPos.containing(q.position()));entityData.set(i==0?HAMMER_A_T:HAMMER_B_T,t);mark(w,q.position(),a,18);}}
            }
            case PICK -> {if(t==30){for(var q:targets(w)){Vec3 d=flat(q.position().subtract(position()));if(d.lengthSqr()<=36&&d.normalize().dot(forward())>=0&&Math.abs(q.getY()-getY())<3&&clear(w,getEyePosition(),q.getEyePosition()))hit(q,22);}for(int i=-8;i<=8;i++){Vec3 f=forward().yRot(i*.18F);fx(w,ore(),position().add(f.scale(4)).add(0,1,0),3,.2);}}}
            case WATER -> {if(t==25){Vec3 dir=flat(aim.subtract(position())).normalize();for(int i=1;i<=5;i++)mark(w,position().add(dir.scale(i*2)),a,i*5);}}
            case FIRE,RISE,FALL -> {if(t==24||t==55&&phase()==3){for(var q:targets(w).stream().limit(4).toList()){mark(w,q.position(),a,22);if(a==Skill.RISE)mark(w,q.position().add(flat(q.getDeltaMovement()).scale(8)),a,30);}}}
            case ORE -> {if(t>=25&&t<=75&&t%8==1&&shots.size()<12){Vec3 from=position().add(0,2.5,0).subtract(forward().scale(.45));Vec3 v=p.getEyePosition().subtract(from).normalize().scale(.65);int material=random.nextInt(3);var state=switch(material){case 1->Blocks.IRON_ORE.defaultBlockState();case 2->Blocks.GOLD_ORE.defaultBlockState();default->Blocks.COPPER_ORE.defaultBlockState();};
                UUID visual=CopperTrialVisual.spawn(this,from,2,35,0,material);
                shots.add(new Shot(from,v,visual,new BlockParticleOption(ParticleTypes.BLOCK,state)));}}
            case WAVE -> {if(t>=30&&t<=60&&t%3==0){double r=(t-27)*.35;ring(w,position(),r,ore());for(var q:targets(w)){double d=flat(q.position().subtract(position())).length();if(Math.abs(d-r)<1.1&&Math.abs(q.getY()-getY())<3&&clear(w,getEyePosition(),q.getEyePosition())&&waveHits.add(q.getUUID()))hit(q,24);}}}
            case GOLEMS -> {if(t==30)summon(w);}
            case BARRIER -> {if(t%8==0)ring(w,position(),1.7,ParticleTypes.END_ROD);}
            case PULL -> {if(chosen!=null){if(t<40&&t%5==0)ring(w,chosen.position(),.8,ParticleTypes.HAPPY_VILLAGER);if(t>=40&&t<=65)pull(w,chosen,position());if(t==70&&distanceToSqr(chosen)<25&&clear(w,getEyePosition(),chosen.getEyePosition()))hit(chosen,12);}}
            case LINK -> {if(chosen!=null&&other!=null){if(t<40&&t%5==0){ring(w,chosen.position(),.8,ParticleTypes.END_ROD);ring(w,other.position(),.8,ParticleTypes.HAPPY_VILLAGER);}if(t>=40&&t<=75){Vec3 aPos=chosen.position(),bPos=other.position();if(aPos.distanceToSqr(bPos)<2.25){hit(chosen,12);hit(other,12);linked=null;}else {pull(w,chosen,bPos);pull(w,other,aPos);}}}}
            case REPEL -> {if(t==28){ring(w,position(),5,ParticleTypes.CLOUD);for(var q:targets(w))if(distanceToSqr(q)<25&&CombatTargeting.canControl(this,q)&&clear(w,getEyePosition(),q.getEyePosition()))q.knockback(1.7,getX()-q.getX(),getZ()-q.getZ());}}
            default -> {}
        }
        if(t>=a.duration){
            queuedCombo=null;
            if(phase()==3&&!comboCast&&random.nextFloat()<.45F){
                queuedCombo=switch(a){case PULL->Skill.PICK;case WATER->Skill.RISE;case FIRE->Skill.HAMMERS;case FALL->Skill.WAVE;case BARRIER->Skill.GOLEMS;case LINK->Skill.ORE;default->null;};
            }
            comboCast=false;entityData.set(ACTION,0);entityData.set(AGE,0);rest=phase()==3?18:28;
        }
    }
    private static void removeVisual(ServerLevel w,UUID id){if(id!=null&&w.getEntity(id) instanceof CopperTrialVisual v)v.discard();}
    private void cleanup(ServerLevel w){
        for(var s:strikes)removeVisual(w,s.visual());for(var s:shots)removeVisual(w,s.visual);
        strikes.clear();shots.clear();queuedCombo=null;comboCast=false;for(UUID id:summons)if(w.getEntity(id) instanceof CopperTrialGolem g)g.discard();
        summons.clear();marked=linked=null;setTarget(null);stop();bar.removeAllPlayers();
    }
    private void finish(ServerLevel w){
        if(passed())return;
        setHealth(FLOOR);entityData.set(ACTIVE,false);entityData.set(PHASE,4);entityData.set(ACTION,Skill.YIELD.ordinal());entityData.set(AGE,0);
        cleanup(w);
        for(UUID id:participants){ServerPlayer p=w.getServer().getPlayerList().getPlayer(id);if(p==null||p.level()!=w)continue;
            p.sendSystemMessage(Component.translatableWithFallback("message.slavicmyths.copper_mistress.passed","Гора признала тебя. Испытание пройдено."));
            var adv=w.getServer().getAdvancements().get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths","copper_mistress_trial"));
            if(adv!=null)p.getAdvancements().award(adv,"passed");
        }
    }
    /** Existing trial-success state, not a kill reward: each participant may claim the two crafting seals once. */
    @Override protected net.minecraft.world.InteractionResult mobInteract(net.minecraft.world.entity.player.Player player,net.minecraft.world.InteractionHand hand){
        if(!passed())return super.mobInteract(player,hand);
        if(player instanceof ServerPlayer p&&hand==net.minecraft.world.InteractionHand.MAIN_HAND&&participants.contains(p.getUUID())&&rewardClaims.add(p.getUUID())){
            var reward=new net.minecraft.world.item.ItemStack(org.slavicmyths.registry.ModItems.MALACHITE_SEAL.get(),2);
            p.getInventory().add(reward);
            if(!reward.isEmpty())p.drop(reward,false);
            p.displayClientMessage(Component.translatableWithFallback("message.slavicmyths.copper_mistress.reward","Хозяйка Медной горы вручила вам две малахитовые печати."),false);
        }
        return net.minecraft.world.InteractionResult.sidedSuccess(level().isClientSide);
    }
    @Override public void aiStep(){
        super.aiStep();if(!(level() instanceof ServerLevel w))return;
        if(home==null)home=position();
        if(passed()){stop();return;}
        if(getHealth()<=FLOOR){finish(w);return;}
        if(!fighting())return;
        var ps=targets(w);
        if(ps.isEmpty()){
            cleanup(w);entityData.set(ACTION,0);entityData.set(AGE,0);
            if(++idleTicks>=200){setHealth(HP);participants.clear();entityData.set(ACTIVE,false);Arrays.fill(ready,0);idleTicks=0;}
            return;
        }
        idleTicks=0;bar.setProgress(getHealth()/getMaxHealth());
        if(tickCount%20==0){for(var old:List.copyOf(bar.getPlayers()))if(!ps.contains(old))bar.removePlayer(old);for(var q:ps)bar.addPlayer(q);}
        int phase=getHealth()>getMaxHealth()*.7F?1:getHealth()>getMaxHealth()*.35F?2:3;entityData.set(PHASE,phase);
        ServerPlayer p=ps.stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElseThrow();setTarget(p);
        if(tickCount%20==0)summons.removeIf(id->!(w.getEntity(id) instanceof CopperTrialGolem g)||!g.isAlive());
        strikeTick(w);shotTick(w);
        if(skill()!=Skill.IDLE){stop();entityData.set(AGE,age()+1);cast(w,p);return;}
        face(p.position());if(rest>0)rest--;
        if(distanceToSqr(p)>49&&p.position().distanceToSqr(home)<22*22){if(tickCount%10==0)getNavigation().moveTo(p,1.0);}
        else stop();
        if(rest==0){
            Skill next=queuedCombo;queuedCombo=null;
            if(next!=null&&ready[next.ordinal()]<=w.getGameTime()&&(next!=Skill.PICK||distanceToSqr(p)<=81)&&(next!=Skill.GOLEMS||summons.size()<4)){
                comboCast=true;begin(next,p,w);
            }else choose(w,p);
        }
    }
    @Override public void remove(RemovalReason r){if(level() instanceof ServerLevel w)cleanup(w);super.remove(r);}
    @Override public void addAdditionalSaveData(CompoundTag n){
        super.addAdditionalSaveData(n);n.putBoolean("CopperPassed",passed());n.putBoolean("CopperActive",fighting());if(home!=null)n.putLong("CopperHome",BlockPos.containing(home).asLong());
        n.putLongArray("CopperReady",ready);
        net.minecraft.nbt.ListTag ids=new net.minecraft.nbt.ListTag();for(UUID id:participants)ids.add(net.minecraft.nbt.StringTag.valueOf(id.toString()));n.put("CopperParticipants",ids);
        net.minecraft.nbt.ListTag claims=new net.minecraft.nbt.ListTag();for(UUID id:rewardClaims)claims.add(net.minecraft.nbt.StringTag.valueOf(id.toString()));n.put("CopperRewardClaims",claims);
    }
    @Override public void readAdditionalSaveData(CompoundTag n){
        super.readAdditionalSaveData(n);var auditHp=getAttribute(Attributes.MAX_HEALTH);if(auditHp!=null&&auditHp.getBaseValue()==1400D){float oldHp=getHealth(),oldMax=getMaxHealth();auditHp.setBaseValue(1600D);setHealth(org.slavicmyths.combat.CreatureHealthBalance.proportional(oldHp,oldMax,getMaxHealth()));}if(n.contains("CopperHome"))home=Vec3.atBottomCenterOf(BlockPos.of(n.getLong("CopperHome")));
        entityData.set(ACTIVE,n.getBoolean("CopperActive"));if(n.getBoolean("CopperPassed")){entityData.set(ACTION,Skill.YIELD.ordinal());entityData.set(PHASE,4);entityData.set(ACTIVE,false);setHealth(FLOOR);}
        long[] old=n.getLongArray("CopperReady");System.arraycopy(old,0,ready,0,Math.min(old.length,ready.length));
        for(var tag:n.getList("CopperParticipants",8))try{participants.add(UUID.fromString(tag.getAsString()));}catch(IllegalArgumentException ignored){}
        rewardClaims.clear();for(var tag:n.getList("CopperRewardClaims",8))try{rewardClaims.add(UUID.fromString(tag.getAsString()));}catch(IllegalArgumentException ignored){}
    }
}
