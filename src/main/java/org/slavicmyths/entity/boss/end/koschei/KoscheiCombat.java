package org.slavicmyths.entity.boss.end.koschei;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import org.joml.Vector3f;
import org.slavicmyths.registry.ModEffects;
import org.slavicmyths.wolf.WolfBleeding;

/** Single server cast clock, bounded projectiles and summons. Never writes arena blocks. */
final class KoscheiCombat {
    private static final DustParticleOptions RED=new DustParticleOptions(new Vector3f(.9F,.06F,.13F),1.2F);
    private static final DustParticleOptions DARK=new DustParticleOptions(new Vector3f(.38F,.12F,.55F),1.4F);
    private static final DustParticleOptions BONE=new DustParticleOptions(new Vector3f(.86F,.72F,.53F),1.25F);
    private static final DustParticleOptions WARN=new DustParticleOptions(new Vector3f(1,.54F,.16F),.9F);
    private final Koschei boss;
    private final EnumMap<KoscheiSkill,Long> cooldown=new EnumMap<>(KoscheiSkill.class);
    private final Map<UUID,Integer> summons=new LinkedHashMap<>();
    private final Map<UUID,Long> pullImmunity=new HashMap<>();
    private final List<Shot> shots=new ArrayList<>();
    private Cast cast;
    private AxeFlight axe;
    private final Map<UUID,Integer> pulling=new HashMap<>();
    private static final class AxeFlight {Vec3 pos,dir;double distance;boolean returning;final Cast cast;AxeFlight(Vec3 p,Vec3 d,Cast c){pos=p;dir=d;cast=c;}}
    private int rest=12,mode;
    private boolean counter;
    private static final class Cast {
        final KoscheiSkill s;final Vec3 aim,origin;final UUID target;final int mode;
        final Map<UUID,Integer> hits=new HashMap<>();int age;float healed;
        Cast(KoscheiSkill s,Vec3 aim,Vec3 origin,UUID target,int mode){this.s=s;this.aim=aim;this.origin=origin;this.target=target;this.mode=mode;}
    }
    private static final class Shot {
        Vec3 pos,velocity;int life;final Cast owner;final boolean magic;final float damage;final int effect;
        Shot(Vec3 p,Vec3 v,Cast c,boolean magic,float damage,int effect){pos=p;velocity=v;owner=c;this.magic=magic;this.damage=damage;this.effect=effect;}
    }
    KoscheiCombat(Koschei boss){this.boss=boss;}
    boolean casting(){return cast!=null;}
    boolean guarding(){return cast!=null&&cast.s==KoscheiSkill.ROYAL_GUARD&&cast.age>=10&&cast.age<50;}
    void blocked(){counter=true;}
    boolean ownsSummon(UUID id,int kind){return Objects.equals(summons.get(id),kind);}
    boolean owned(Entity e){return e!=null&&summons.containsKey(e.getUUID());}
    void cancel(){cast=null;shots.clear();axe=null;pulling.clear();boss.axePosition(null);counter=false;rest=12;boss.publish(KoscheiSkill.NONE,0);}
    void clearSummons(){
        if(boss.level() instanceof ServerLevel w)for(UUID id:summons.keySet()){var e=w.getEntity(id);if(e!=null)e.discard();}
        summons.clear();
    }
    void maintain(ServerLevel w){
        summons.entrySet().removeIf(row->{var e=w.getEntity(row.getKey());return e==null||!e.isAlive();});
        if(boss.tickCount%20==0)pullImmunity.entrySet().removeIf(e->e.getValue()<=w.getGameTime());
    }
    private KoscheiSkill choose(ServerLevel w,ServerPlayer target){
        double dist=Math.sqrt(boss.distanceToSqr(target));List<KoscheiSkill> pool=new ArrayList<>();
        if(counter&&dist<=6&&w.getGameTime()>=cooldown.getOrDefault(KoscheiSkill.COUNTER,0L)){counter=false;return KoscheiSkill.COUNTER;}
        for(var s:KoscheiSkill.values()){
            if(s==KoscheiSkill.NONE||s==KoscheiSkill.COUNTER||!s.allowed(boss.phase(),dist,boss.blood())||w.getGameTime()<cooldown.getOrDefault(s,0L))continue;
            if(s.summon()&&summons.size()>=cap())continue;
            if(s==KoscheiSkill.COMMAND_GIANTS&&summons.isEmpty())continue;
            int n=s.summon()?3:s.close()&&dist<4?5:2;
            if(s==KoscheiSkill.CHAIN_AXE&&dist>5)n=6;
            for(int i=0;i<n;i++)pool.add(s);
        }
        return pool.isEmpty()?KoscheiSkill.NONE:pool.get(boss.getRandom().nextInt(pool.size()));
    }
    void tick(ServerLevel w,ServerPlayer target){
        updateShots(w);
        updateAxe(w);updatePulls(w);
        if(cast==null){
            if(--rest>0)return;
            var s=choose(w,target);if(s==KoscheiSkill.NONE){rest=5;return;}
            if(s.cost>0)boss.spend(s.cost);
            cast=new Cast(s,center(target),source(),target.getUUID(),mode++%3);
            cooldown.put(s,w.getGameTime()+s.cooldown);
            boss.playSound(SoundEvents.BEACON_AMBIENT,1F,.75F+boss.phase()*.08F);
        }
        Cast c=cast;
        boss.publish(c.s,++c.age);
        if(c.age<c.s.impact&&c.age%5==0)warn(w,c);
        advance(w,c);
        if(c.age>=c.s.duration&&axe==null){cast=null;boss.publish(KoscheiSkill.NONE,0);rest=boss.phase()==3?5:8;}
    }
    private Vec3 center(Entity p){return p.position().add(0,p.getBbHeight()*.5,0);}
    private Vec3 source(){return boss.position().add(0,1.35,0);}
    private Vec3 ground(Vec3 p){Vec3 h=Vec3.atBottomCenterOf(boss.arena());Vec3 d=new Vec3(p.x-h.x,0,p.z-h.z);if(d.length()>24)d=d.normalize().scale(24);return h.add(d.x,.12,d.z);}
    private Vec3 direction(Cast c){Vec3 d=c.aim.subtract(source());return d.lengthSqr()<.001?boss.getLookAngle():d.normalize();}
    private List<ServerPlayer> players(ServerLevel w){return w.players().stream().filter(boss::eligible).toList();}
    private Vec3 clip(ServerLevel w,Vec3 a,Vec3 b){
        Vec3 d=b.subtract(a);int n=Math.max(1,(int)Math.ceil(d.length()/2));
        for(int i=0;i<=n;i++)if(!w.hasChunkAt(BlockPos.containing(a.add(d.scale(i/(double)n)))))return a.add(d.scale(Math.max(0,i-1)/(double)n));
        return w.clip(new ClipContext(a,b,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,boss)).getLocation();
    }
    private boolean visible(ServerLevel w,Vec3 a,Vec3 b){return clip(w,a,b).distanceToSqr(b)<.04;}
    private DustParticleOptions color(){return boss.phase()==1?RED:boss.phase()==2?DARK:BONE;}
    private void point(ServerLevel w,Vec3 p,DustParticleOptions color){w.sendParticles(color,p.x,p.y,p.z,1,0,0,0,0);}
    private void line(ServerLevel w,Vec3 a,Vec3 b,DustParticleOptions color){int n=Math.min(48,Math.max(1,(int)Math.ceil(a.distanceTo(b)*3)));for(int i=0;i<=n;i++)point(w,a.lerp(b,i/(double)n),color);}
    private void ring(ServerLevel w,Vec3 a,double radius,DustParticleOptions color){for(int i=0;i<32;i++){double t=i*Math.PI/16;point(w,a.add(Math.cos(t)*radius,0,Math.sin(t)*radius),color);}}
    private void warn(ServerLevel w,Cast c){
        switch(c.s){
            case BLOOD_SPIKES,BLOOD_CIRCLE,POISON_BLIGHT,EARTH_RIFT,REALITY_RUPTURE -> ring(w,ground(c.aim),c.s==KoscheiSkill.REALITY_RUPTURE?5:3,WARN);
            case CHAIN_AXE,NECROMANCER_BEAM,SPACE_CUT,SPACE_SPLIT,CRIMSON_CUT,DARK_CUT,SPACE_DASH,BLOOD_CRESCENT -> line(w,source(),clip(w,source(),source().add(direction(c).scale(c.s==KoscheiSkill.CHAIN_AXE?16:24))),WARN);
            default -> ring(w,ground(boss.position()),c.s.close()?4:2,WARN);
        }
    }
    // Effect mask 1 bleed, 2 darkness, 4 poison, 8 fracture I, 16 fracture II.
    private float damage(Cast c,ServerPlayer p,float raw,boolean magic,int effect,int cap){
        if(!boss.eligible(p)||c.hits.getOrDefault(p.getUUID(),0)>=cap)return 0;
        float before=p.getHealth()+p.getAbsorptionAmount();
        boolean accepted=p.hurt(magic?boss.damageSources().indirectMagic(boss,boss):boss.damageSources().mobAttack(boss),raw);
        float actual=Math.max(0,before-p.getHealth()-p.getAbsorptionAmount());
        if(!accepted||actual<=0)return 0;
        c.hits.merge(p.getUUID(),1,Integer::sum);
        boss.creditBlood(actual);
        if((effect&1)!=0)WolfBleeding.apply(boss,p);
        if((effect&2)!=0)p.addEffect(new MobEffectInstance(MobEffects.DARKNESS,60,0),boss);
        if((effect&4)!=0)p.addEffect(new MobEffectInstance(MobEffects.POISON,100,0),boss);
        if((effect&24)!=0)p.addEffect(new MobEffectInstance(ModEffects.FRACTURE,160,(effect&16)!=0?1:0),boss);
        if(c.s==KoscheiSkill.HARVEST||c.s==KoscheiSkill.REAPER_SWEEP||c.s==KoscheiSkill.GREAT_HARVEST)c.healed+=boss.harvest(actual,24-c.healed);
        return actual;
    }
    private void strike(ServerLevel w,Cast c,float raw,double reach,double angle,int effect,int cap){
        Vec3 a=source(),dir=direction(c);Vec3 h=new Vec3(dir.x,0,dir.z).normalize();
        for(ServerPlayer p:players(w)){
            Vec3 d=center(p).subtract(a),flat=new Vec3(d.x,0,d.z);
            if(d.length()<=reach&&(angle>=180||flat.normalize().dot(h)>=Math.cos(Math.toRadians(angle)))&&visible(w,a,center(p)))damage(c,p,raw,false,effect,cap);
        }
        for(int i=0;i<=20;i++){double t=Math.atan2(h.z,h.x)+Math.toRadians(-angle+2*angle*i/20);point(w,a.add(Math.cos(t)*reach*.8,-.25,Math.sin(t)*reach*.8),color());}
    }
    private void area(ServerLevel w,Cast c,Vec3 a,double radius,float raw,boolean magic,int effect,int cap){
        ring(w,a,radius,color());
        for(var p:players(w))if(center(p).distanceToSqr(a.add(0,.8,0))<=radius*radius&&visible(w,a.add(0,.6,0),center(p)))damage(c,p,raw,magic,effect,cap);
    }
    private void ray(ServerLevel w,Cast c,Vec3 a,Vec3 b,float raw,boolean magic,int effect,double width,int cap,boolean pull){
        b=clip(w,a,b);line(w,a,b,color());Vec3 d=b.subtract(a);double l=d.lengthSqr();if(l<.001)return;
        List<ServerPlayer> hit=new ArrayList<>();
        for(var p:players(w)){Vec3 pc=center(p);double t=Math.clamp(pc.subtract(a).dot(d)/l,0,1);if(pc.distanceToSqr(a.add(d.scale(t)))<=width*width&&visible(w,a,pc))hit.add(p);}
        hit.sort(Comparator.comparingDouble(p->center(p).distanceToSqr(a)));
        for(var p:hit){float actual=damage(c,p,raw,magic,effect,cap);if(pull&&actual>0){pull(w,p);break;}}
    }
    private void launch(Cast c,Vec3 from,Vec3 dir,float raw,boolean magic,int effect){
        if(shots.size()<12)shots.add(new Shot(from,dir.normalize().scale(.8),c,magic,raw,effect));
    }
    private void updateShots(ServerLevel w){
        for(var iterator=shots.iterator();iterator.hasNext();){var s=iterator.next();
            if(++s.life>42||s.owner.s.phase!=boss.phase()){iterator.remove();continue;}
            Vec3 next=s.pos.add(s.velocity),end=clip(w,s.pos,next);line(w,s.pos,end,s.magic?DARK:RED);
            Vec3 a=s.pos,d=end.subtract(a);double length=d.lengthSqr();ServerPlayer nearest=null;double best=2;
            for(var p:players(w)){Vec3 pc=center(p);double f=length<.001?0:Math.clamp(pc.subtract(a).dot(d)/length,0,1);if(pc.distanceToSqr(a.add(d.scale(f)))<.9*.9&&f<best&&visible(w,a,pc)){nearest=p;best=f;}}
            if(nearest!=null){damage(s.owner,nearest,s.damage,s.magic,s.effect,2);iterator.remove();}
            else if(end.distanceToSqr(next)>.02)iterator.remove();
            else s.pos=next;
        }
    }
    private Vec3 axeHand(){Vec3 look=boss.getLookAngle();Vec3 flat=new Vec3(look.x,0,look.z).normalize();return boss.position().add(0,1.08,0).add(flat.scale(.30)).add(new Vec3(flat.z,0,-flat.x).scale(.48));}
    private void launchAxe(Cast c){Vec3 start=axeHand();Vec3 dir=c.aim.subtract(start).normalize();if(dir.lengthSqr()<.01)return;axe=new AxeFlight(start,dir,c);boss.axePosition(start);}
    private void updateAxe(ServerLevel w){
        if(axe==null)return;var f=axe;
        if(!f.returning){
            Vec3 from=f.pos,next=from.add(f.dir.scale(Math.min(1.35,16-f.distance))),end=clip(w,from,next);
            ServerPlayer nearest=null;double best=Double.MAX_VALUE;
            for(var p:players(w)){
                var intersection=p.getBoundingBox().inflate(.42).clip(from,end);
                if(intersection.isPresent()){double ds=from.distanceToSqr(intersection.get());if(ds<best){best=ds;nearest=p;}}
            }
            if(nearest!=null){f.pos=from.add(f.dir.scale(Math.sqrt(best)));if(damage(f.cast,nearest,f.cast.s.damage,false,0,1)>0)pull(w,nearest);f.returning=true;}
            else{f.distance+=from.distanceTo(end);f.pos=end;if(end.distanceToSqr(next)>.02||f.distance>=15.99)f.returning=true;}
        }else{
            Vec3 hand=axeHand(),delta=hand.subtract(f.pos);
            if(delta.length()<1.5){axe=null;boss.axePosition(null);return;}
            f.pos=f.pos.add(delta.normalize().scale(1.5));
        }
        boss.axePosition(f.pos);
    }
    private void updatePulls(ServerLevel w){
        for(var it=pulling.entrySet().iterator();it.hasNext();){var row=it.next();var p=w.getServer().getPlayerList().getPlayer(row.getKey());
            if(p==null||!boss.eligible(p)||row.getValue()<=0||boss.distanceToSqr(p)<=2.5*2.5){it.remove();continue;}
            if(!pullStep(w,p)){it.remove();continue;}row.setValue(row.getValue()-1);
        }
    }
    private boolean pullStep(ServerLevel w,ServerPlayer p){
        Vec3 d=boss.position().subtract(p.position());if(d.length()<=2.5)return false;
        Vec3 v=d.normalize().scale(Math.min(1.05,(d.length()-2.5)*.24));v=new Vec3(v.x,Math.clamp(v.y,-.35,.35),v.z);
        Vec3 next=p.position().add(v);
        if(!w.hasChunkAt(BlockPos.containing(next)))return false;
        boolean support=false;
        for(int i=1;i<=3;i++)if(w.getBlockState(BlockPos.containing(next).below(i)).isFaceSturdy(w,BlockPos.containing(next).below(i),net.minecraft.core.Direction.UP)){support=true;break;}
        if(!boss.eligible(p)||!w.hasChunkAt(BlockPos.containing(next))||!w.noCollision(p,p.getBoundingBox().move(v))||!support)return false;
        p.setDeltaMovement(v);p.hurtMarked=true;return true;
    }
    private void pull(ServerLevel w,ServerPlayer p){
        if(w.getGameTime()<pullImmunity.getOrDefault(p.getUUID(),0L))return;
        if(pullStep(w,p)){pulling.put(p.getUUID(),15);pullImmunity.put(p.getUUID(),w.getGameTime()+60);}
    }
    private int cap(){return switch(boss.phase()){case 1->6;case 2->2;case 3->4;case 4->8;default->0;};}
    private long kindCount(int kind){return summons.values().stream().filter(x->x==kind).count();}
    // Temporary vanilla-derived skeletons; custom giant/warrior/mage geometry is a separate visual pass.
    private void summon(ServerLevel w,int kind){
        if(summons.size()>=cap())return;
        if(boss.phase()==4&&kindCount(kind)>=(kind==1?1:kind==4?2:kind==0?3:2))return;
        var mob=KoscheiContent.MINION.get().create(w);if(mob==null)return;
        Vec3 home=Vec3.atBottomCenterOf(boss.arena());
        for(int i=0;i<16;i++){
            double t=boss.getRandom().nextDouble()*Math.PI*2,r=4+boss.getRandom().nextDouble()*8;
            Vec3 p=ground(boss.position()).add(Math.cos(t)*r,0,Math.sin(t)*r);
            if(p.subtract(home).horizontalDistanceSqr()>23*23||!w.hasChunkAt(BlockPos.containing(p)))continue;
            mob.configure(boss.getUUID(),kind);mob.moveTo(p.x,home.y,p.z,0,0);
            if(w.getBlockState(BlockPos.containing(mob.position()).below()).isAir()||!w.noCollision(mob,mob.getBoundingBox()))continue;
            if(w.addFreshEntity(mob)){summons.put(mob.getUUID(),kind);ring(w,mob.position(),1.5,BONE);return;}
        }
        mob.discard();
    }
    private void raise(ServerLevel w,KoscheiSkill s){
        switch(s){
            case RAISE_SKELETONS -> {for(int i=0;i<4;i++)summon(w,0);}
            case RAISE_GIANTS -> {for(int i=0;i<2;i++)summon(w,1);}
            case RAISE_WARRIORS -> {for(int i=0;i<3;i++)summon(w,2+i%2);}
            case RAISE_HOST -> {for(int kind:new int[]{0,0,1,2,3,4,4})summon(w,kind);}
            default -> {}
        }
    }
    private void advance(ServerLevel w,Cast c){
        KoscheiSkill s=c.s;int t=c.age,i=s.impact;float raw=s.damage;Vec3 a=source(),d=direction(c);
        if(s==KoscheiSkill.ROYAL_GUARD)return;
        if(s.summon()){if(t==i)raise(w,s);return;}
        switch(s){
            case HARVEST -> {if(t==i)strike(w,c,raw,4.5,65,0,1);}
            case REAPER_SWEEP -> {if(t==i)strike(w,c,raw,5.5,115,1,1);}
            case BLOOD_CRESCENT -> {if(t==i)launch(c,a,d,raw,false,1);}
            case BLOOD_VOLLEY -> {if(t==i||t==i+12||t==i+24)launch(c,a,d,raw,true,1);}
            case BLOOD_SPIKES -> {if(t==i)area(w,c,ground(c.aim),3,raw,false,1,1);}
            case BLOOD_CIRCLE -> {if(t==i||t==i+15)area(w,c,ground(c.aim),4,raw,true,1,2);}
            case GREAT_HARVEST -> {if(t==i)strike(w,c,raw,6,180,1,1);}
            case DARK_ORB -> {if(t==i)launch(c,a,d,raw,true,2);}
            case DARK_BARRAGE -> {if(t==i||t==i+12||t==i+24)launch(c,a,d,raw,true,2);}
            case POISON_BLIGHT -> {if(t==i)area(w,c,ground(c.aim),4,raw,true,4,1);}
            case DARK_VEIL -> {if(t==i)for(var p:players(w))if(boss.distanceToSqr(p)<22*22&&visible(w,a,center(p)))p.addEffect(new MobEffectInstance(MobEffects.DARKNESS,80,0),boss);}
            case NECROMANCER_BEAM -> {if(t==i)ray(w,c,a,a.add(d.scale(30)),raw,true,2,1.1,1,false);}
            case DARK_GATES -> {if(t==i||t==i+14){Vec3 from=ground(c.aim).add(t==i?5:-5,3,0);launch(c,from,c.aim.subtract(from),raw,true,2);}}
            case COMMAND_GIANTS -> {if(t==i)for(var row:summons.entrySet())if(row.getValue()==1&&w.getEntity(row.getKey()) instanceof LivingEntity mob)mob.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST,120,0),boss);}
            case CHAIN_AXE -> {if(t==i)launchAxe(c);}
            case AXE_COMBO -> {if(t==i||t==i+12||t==i+24)strike(w,c,raw,4.5,75,0,3);}
            case BONE_CRUSH -> {if(t==i)strike(w,c,raw,5,75,16,1);}
            case AXE_WHIRL -> {if(t==i||t==i+15)strike(w,c,raw,5,180,0,2);}
            case SPACE_CUT -> {if(t==i)ray(w,c,a,a.add(d.scale(24)),raw,false,8,1,1,false);}
            case EARTH_RIFT -> {if(t==i)area(w,c,ground(c.aim),4,raw,false,8,1);}
            case SPACE_DASH -> {if(t==i){Vec3 end=clip(w,boss.position().add(0,1,0),boss.position().add(0,1,0).add(d.scale(6))).add(0,-1,0);Vec3 shift=end.subtract(boss.position());
                if(end.subtract(Vec3.atBottomCenterOf(boss.arena())).horizontalDistanceSqr()<24*24&&w.noCollision(boss,boss.getBoundingBox().move(shift))&&!w.getBlockState(BlockPos.containing(end).below()).isAir())boss.teleportTo(end.x,end.y,end.z);
                strike(w,c,raw,4.5,100,0,1);}}
            case REALITY_RUPTURE -> {if(t==i||t==i+15)area(w,c,ground(c.aim),5,raw,true,8,2);}
            case DEFILED_STRIKE -> {if(t==i)strike(w,c,raw,4.5,70,c.mode==0?1:c.mode==1?2|4:8,1);}
            case COUNTER -> {if(t==i)strike(w,c,raw,5,90,8,1);}
            case SHIELD_BASH -> {if(t==i){strike(w,c,raw,4,80,0,1);for(var p:players(w))if(c.hits.containsKey(p.getUUID()))p.knockback(1,boss.getX()-p.getX(),boss.getZ()-p.getZ());}}
            case CRIMSON_CUT -> {if(t==i)launch(c,a,d,raw,false,1);}
            case DARK_CUT -> {if(t==i)ray(w,c,a,a.add(d.scale(24)),raw,true,2,1.2,1,false);}
            case SPACE_SPLIT -> {if(t==i)ray(w,c,a,a.add(d.scale(22)),raw,false,8,1.4,1,false);}
            case VERDICT -> {if(t==i)strike(w,c,raw,6,140,1|2|4|8,1);}
            default -> {}
        }
    }
    void save(CompoundTag n){ListTag list=new ListTag();for(var e:summons.entrySet()){CompoundTag row=new CompoundTag();row.putUUID("Id",e.getKey());row.putInt("Kind",e.getValue());list.add(row);}n.put("Summons",list);
        CompoundTag cds=new CompoundTag();for(var e:cooldown.entrySet())cds.putLong(e.getKey().name(),e.getValue());n.put("Cooldowns",cds);}
    void load(CompoundTag n){summons.clear();for(var item:n.getList("Summons",Tag.TAG_COMPOUND)){var row=(CompoundTag)item;if(row.hasUUID("Id")&&summons.size()<8)summons.put(row.getUUID("Id"),Math.clamp(row.getInt("Kind"),0,4));}
        cooldown.clear();var cds=n.getCompound("Cooldowns");for(var s:KoscheiSkill.values())if(cds.contains(s.name()))cooldown.put(s,cds.getLong(s.name()));}
}
