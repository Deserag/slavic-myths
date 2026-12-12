package org.slavicmyths.entity.boss.end.academy;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

final class BookwormCombat {
    private static final DustParticleOptions WARN=new DustParticleOptions(new Vector3f(1,.65F,.22F),1.2F),MOR=new DustParticleOptions(new Vector3f(.83F,.14F,.93F),1.4F);
    private final Bookworm b;
    private final EnumMap<BookwormSkill,Long> cooldown=new EnumMap<>(BookwormSkill.class);
    private final List<Shot> shots=new ArrayList<>();private final List<Patch> patches=new ArrayList<>();
    private final Map<UUID,Long> contact=new HashMap<>();
    private record Shot(Vec3 pos,Vec3 v,UUID target,int life){}
    private record Patch(Vec3 at,long expires){}
    private int delay=20,age,stage=-1,hiddenTicks;private UUID cageFollowTarget,target,grabbed;private long grabUntil;
    private BookwormSkill current=BookwormSkill.IDLE,last=BookwormSkill.IDLE;
    BookwormCombat(Bookworm b){this.b=b;}
    void cancel(){if(current.attack()||b.skill().attack())b.publish(BookwormSkill.IDLE,0);current=BookwormSkill.IDLE;delay=20;age=0;stage=-1;hiddenTicks=0;cageFollowTarget=null;shots.clear();patches.clear();contact.clear();grabbed=null;grabUntil=0;}
    private List<Player> players(ServerLevel w){return w.players().stream().filter(b::eligible).map(p->(Player)p).toList();}
    static Vec3 center(Player p){return p.position().add(0,p.getBbHeight()*.5,0);}
    private static boolean loaded(ServerLevel w,BlockPos p){return w.hasChunkAt(p)&&!w.isOutsideBuildHeight(p);}
    private static boolean solid(ServerLevel w,BlockPos p){return loaded(w,p)&&w.getBlockState(p).isCollisionShapeFullBlock(w,p);}
    private record Surface(BlockPos entry,Direction normal){}
    private static Surface surface(ServerLevel w,BlockPos mark,Direction d,int distance){
        for(int i=1;i<=distance;i++){BlockPos at=mark.relative(d,i);if(!loaded(w,at))break;
            if(solid(w,at)){BlockPos out=at.relative(d.getOpposite());if(!solid(w,out)&&loaded(w,out))return new Surface(out,d.getOpposite());break;}}
        return null;
    }
    private Surface shelf(ServerLevel w,BlockPos mark){
        Surface best=null;double dist=Double.MAX_VALUE;int floor=Math.clamp(Math.floorDiv(mark.getY()-b.arena().getY(),10),0,4)*10;
        for(int side:new int[]{-1,1})for(int x=-19;x<=19;x++)for(int y=floor;y<=floor+5;y++){
            BlockPos at=b.arena().offset(x,y,side*22);if(!loaded(w,at)||!w.getBlockState(at).is(org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.LIBRARY_SHELF.get()))continue;
            Direction normal=side>0?Direction.NORTH:Direction.SOUTH;BlockPos out=at.relative(normal);
            double d=out.distSqr(mark);if(d<dist&&loaded(w,out)&&!solid(w,out)){dist=d;best=new Surface(out,normal);}
        }return best;
    }
    private void aim(ServerLevel w,Player p,BookwormSkill mode){
        BlockPos at=p.blockPosition();Surface s=null;
        if(mode==BookwormSkill.CEILING)s=surface(w,at.above(2),Direction.UP,74);
        else if(mode==BookwormSkill.WALL||mode==BookwormSkill.SHELVES){
            if(mode==BookwormSkill.SHELVES)s=shelf(w,at);
            // Search actual library masonry/bookshelves, not a fictional wall at a fixed coordinate.
            int start=b.getRandom().nextInt(4);for(int i=0;s==null&&i<4;i++){Direction d=Direction.from2DDataValue((start+i)%4);Surface a=surface(w,at.above(),d,28);if(a!=null&&a.entry.distManhattan(at)>=4){s=a;break;}}
        }
        if(s==null)s=surface(w,at,Direction.DOWN,30);
        if(s==null)s=new Surface(at,Direction.UP);
        b.aim(at,s.entry,s.normal);
    }
    static Vec3 clip(ServerLevel w,Bookworm b,Vec3 a,Vec3 z){
        Vec3 d=z.subtract(a);int n=Math.max(1,(int)Math.ceil(d.length()/2));for(int i=0;i<=n;i++)if(!loaded(w,BlockPos.containing(a.add(d.scale(i/(double)n)))))return a.add(d.scale(Math.max(0,i-1)/(double)n));
        return w.clip(new ClipContext(a,z,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,b)).getLocation();
    }
    static boolean visible(ServerLevel w,Bookworm b,Vec3 at,Player p){Vec3 to=center(p);return clip(w,b,at,to).distanceToSqr(to)<.25;}
    boolean hit(Player p,float damage,int gain,boolean infection,boolean magical){
        if(!b.eligible(p))return false;
        if(!p.hurt(magical?b.damageSources().indirectMagic(b,b):b.damageSources().mobAttack(b),damage*(b.form()==4?1.2F:1F)))return false;
        b.addCharge(gain);if(infection)b.infect(p);return true;
    }
    private void dot(ServerLevel w,Vec3 p,DustParticleOptions c){if(loaded(w,BlockPos.containing(p)))w.sendParticles(c,p.x,p.y,p.z,1,0,0,0,0);}
    private void ring(ServerLevel w,Vec3 p,double r,DustParticleOptions c){for(int i=0;i<28;i++){double a=i*Math.PI/14;dot(w,p.add(Math.cos(a)*r,.12,Math.sin(a)*r),c);}}
    private void line(ServerLevel w,Vec3 a,Vec3 z,DustParticleOptions c){z=clip(w,b,a,z);for(int i=0;i<=12;i++)dot(w,a.lerp(z,i/12D),c);}
    private void area(ServerLevel w,Vec3 p,double r,float damage,int gain,boolean infection){ring(w,p,r,MOR);for(Player t:players(w))if(center(t).distanceToSqr(p.add(0,.5,0))<=r*r&&visible(w,b,p.add(0,.5,0),t))hit(t,damage,gain,infection,true);}
    void fire(Vec3 from,Player p){if(shots.size()<40)shots.add(new Shot(from,center(p).subtract(from).normalize().scale(.65),p.getUUID(),55));}
    private void projectiles(ServerLevel w){
        for(int i=shots.size()-1;i>=0;i--){Shot s=shots.get(i);if(s.life<=0){shots.remove(i);continue;}
            Vec3 v=s.v;if(w.getEntity(s.target) instanceof Player p&&b.eligible(p))v=v.scale(.94).add(center(p).subtract(s.pos).normalize().scale(.039)).normalize().scale(.65);
            Vec3 end=s.pos.add(v),stop=clip(w,b,s.pos,end);Player victim=null;double nearest=Double.POSITIVE_INFINITY;Vec3 impact=stop;
            for(Player p:players(w)){var intersection=p.getBoundingBox().inflate(.25).clip(s.pos,stop);if(intersection.isEmpty())continue;double distance=s.pos.distanceToSqr(intersection.get());if(distance<nearest){nearest=distance;victim=p;impact=intersection.get();}}
            if(victim!=null)hit(victim,b.form()==4?14:10,4,true,true);
            line(w,s.pos,impact,MOR);if(victim!=null||stop.distanceToSqr(end)>.02)shots.remove(i);else shots.set(i,new Shot(end,v,s.target,s.life-1));
        }
    }
    private void begin(ServerLevel w,BookwormSkill s,Player p){
        current=s;last=s;age=0;stage=-1;hiddenTicks=0;contact.clear();grabbed=null;target=p.getUUID();aim(w,p,s==BookwormSkill.FUSION?BookwormSkill.BURROW:s);b.publish(s,0);
        cooldown.put(s,w.getGameTime()+s.cooldown);b.playSound(SoundEvents.AMETHYST_BLOCK_CHIME,1.1F,.65F);
    }
    private void finish(){current=BookwormSkill.IDLE;age=0;delay=35;stage=-1;hiddenTicks=0;b.publish(BookwormSkill.IDLE,0);}
    private void choose(ServerLevel w,Player p){
        if(b.charge()>=100&&b.consumeCharge()){cageFollowTarget=null;begin(w,BookwormSkill.FUSION,p);return;}
        if(cageFollowTarget!=null){UUID follow=cageFollowTarget;cageFollowTarget=null;if(w.getEntity(follow) instanceof Player held&&b.eligible(held)){begin(w,BookwormSkill.GRAB,held);return;}}
        var options=new ArrayList<BookwormSkill>();long now=w.getGameTime();
        for(var s:BookwormSkill.values())if(s.attack()&&s!=BookwormSkill.FUSION&&s.phase<=b.phase()&&now>=cooldown.getOrDefault(s,0L)){
            int weight=s==last?1:s.phase==b.phase()?4:2;
            if(p.getY()>b.origin().y+8||p.isFallFlying())weight+=(s==BookwormSkill.CEILING||s==BookwormSkill.WALL||s==BookwormSkill.TURRETS||s==BookwormSkill.SWARM)?7:0;
            if(s==BookwormSkill.BURROW&&p.getY()>b.origin().y+8)weight=1;
            for(int i=0;i<weight;i++)options.add(s);
        }
        if(!options.isEmpty())begin(w,options.get(b.getRandom().nextInt(options.size())),p);else delay=10;
    }
    private void travel(ServerLevel w,BookwormSkill mode,double u){
        Vec3 mark=b.mark(),entry=b.entry();if(u<.55&&age%5==1){
            ring(w,mark,3,WARN);ring(w,entry,1.7,WARN);
            for(int i=0;i<12;i++){Vec3 at=entry.add((b.getRandom().nextDouble()-.5)*3,b.getRandom().nextDouble()*2,(b.getRandom().nextDouble()-.5)*3);dot(w,at,WARN);}
        }
        if(u<.44||u>.83)return;
        var pose=b.pose(0);long now=w.getGameTime();
        if(mode==BookwormSkill.GRAB&&grabbed!=null&&now<grabUntil&&w.getEntity(grabbed) instanceof Player held&&b.eligible(held)){Vec3 at=b.origin().add(pose.body()[0].o());if(b.exposedAt(at)&&visible(w,b,at,held)&&center(held).distanceToSqr(at)<16){Vec3 d=at.subtract(center(held)).normalize().scale(.35);held.push(d.x,Math.clamp(d.y,-.2,.35),d.z);held.hurtMarked=true;}else grabbed=null;}
        for(Player p:players(w)){
            if(now<contact.getOrDefault(p.getUUID(),0L))continue;
            for(int i=0;i<BookwormPose.PARTS;i++){Vec3 at=b.origin().add(pose.body()[i].o());double r=BookwormPose.radius(i)+(i==0?1.2:.5);
                if(!b.exposedAt(at)||center(p).distanceToSqr(at)>r*r||!visible(w,b,at,p))continue;
                float damage=i==0?mode==BookwormSkill.GRAB?36:mode==BookwormSkill.CEILING?44:38:22;
                if(hit(p,damage,i==0?6:4,true,false)){
                    contact.put(p.getUUID(),now+32);
                    Vec3 d=at.subtract(center(p)).normalize();
                    if(mode==BookwormSkill.GRAB&&i==0){grabbed=p.getUUID();grabUntil=now+15;p.push(d.x*.8,.7,d.z*.8);p.hurtMarked=true;}
                    else{p.push(-d.x*.6,mode==BookwormSkill.CEILING?-.8:.45,-d.z*.6);p.hurtMarked=true;}
                }break;
            }
        }
    }
    void tick(ServerLevel w,Player p){
        projectiles(w);long now=w.getGameTime();
        for(var it=patches.iterator();it.hasNext();){var x=it.next();if(now>=x.expires){it.remove();continue;}if(now%20==0)area(w,x.at,1.7,5,4,true);}
        if(!current.attack()){b.publish(delay>20?BookwormSkill.IDLE:BookwormSkill.MOVE,(b.skillTick()+1)%1000000);if(--delay<=0)choose(w,p);if(!current.attack())return;}
        Player locked=w.getEntity(target) instanceof Player candidate&&b.eligible(candidate)?candidate:null;
        if(locked==null&&(current==BookwormSkill.CAGE||current==BookwormSkill.GRAB)){cageFollowTarget=null;finish();return;}
        Player v=locked!=null?locked:p;
        b.publish(current,++age);double q=age/(double)current.duration;Vec3 mark=b.mark();
        if(current.travel()){
            if(current==BookwormSkill.FUSION){int n=Math.min(2,(int)(q*3));BookwormSkill mode=n==0?BookwormSkill.BURROW:n==1?BookwormSkill.WALL:BookwormSkill.CEILING;
                if(n!=stage){stage=n;contact.clear();aim(w,v,mode);ArchiveBook.summon(w,b,v,n==1?ArchiveBook.SWARM:ArchiveBook.TURRET,4);}
                travel(w,mode,q*3-n);
            }else travel(w,current,q);
            boolean any=false;var pose=b.pose(0);for(var frame:pose.body())if(b.exposedAt(b.origin().add(frame.o()))){any=true;break;}
            hiddenTicks=any?0:hiddenTicks+1;if(hiddenTicks>=95&&current!=BookwormSkill.FUSION){finish();return;}
        }else switch(current){
            case TURRETS->{if(age==24)ArchiveBook.summon(w,b,v,ArchiveBook.TURRET, b.phase()==1?4:8);}
            case SWARM->{if(age==16)ArchiveBook.summon(w,b,v,ArchiveBook.SWARM,8);}
            case SHELVES->{if(age==18)ArchiveBook.summon(w,b,v,ArchiveBook.SHELF,8);}
            case CAGE->{if(age==16){aim(w,v,BookwormSkill.CAGE);ArchiveBook.summon(w,b,v,ArchiveBook.CAGE,8);}if(age>30&&age%10==0)ring(w,mark,Math.max(1.5,5-3*q),WARN);
                if(age==90&&center(v).distanceToSqr(mark.add(0,1,0))<9&&ArchiveBook.cageIntact(w,b)&&hit(v,18,4,true,true))cageFollowTarget=v.getUUID();}
            case PAGES->{if(age<52&&age%5==1)for(int i=0;i<6;i++){double a=i*Math.PI/3;Vec3 page=mark.add(Math.cos(a)*3,0,Math.sin(a)*3);ring(w,page,1.7,WARN);if(loaded(w,BlockPos.containing(page)))w.sendParticles(new ItemParticleOption(ParticleTypes.ITEM,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.PAPER)),page.x,page.y+.2,page.z,3,.6,.05,.6,.01);}
                if(age==52)for(int i=0;i<6;i++){double a=i*Math.PI/3;Vec3 at=mark.add(Math.cos(a)*3,0,Math.sin(a)*3);area(w,at,1.7,22,4,true);if(patches.size()<18)patches.add(new Patch(at,now+80));}}
            case SWEEP->{if(age>18&&age%4==0){var pose=b.pose(0);for(Player player:players(w)){if(now<contact.getOrDefault(player.getUUID(),0L))continue;for(int i=0;i<BookwormPose.PARTS;i++){Vec3 at=b.origin().add(pose.body()[i].o());double r=BookwormPose.radius(i)+.7;if(b.exposedAt(at)&&center(player).distanceToSqr(at)<r*r&&visible(w,b,at,player)){if(hit(player,26,6,true,false))contact.put(player.getUUID(),now+25);break;}}}}}
            case TRAIL->{if(age%15==0){var pose=b.pose(0);for(int i=1;i<BookwormPose.PARTS;i+=3){Vec3 at=b.origin().add(pose.body()[i].o());if(b.exposedAt(at)&&patches.size()<24)patches.add(new Patch(at.add(0,-.7,0),now+100));}}}
            case CORE->{var pose=b.pose(0);if(age<50&&age%5==1)for(int i=1;i<BookwormPose.PARTS;i+=3){Vec3 at=b.origin().add(pose.body()[i].o());if(b.exposedAt(at))ring(w,at,4,WARN);}if(age==50||age==72||age==94){var struck=new HashSet<UUID>();for(int i=1;i<BookwormPose.PARTS;i+=3){Vec3 at=b.origin().add(pose.body()[i].o());if(!b.exposedAt(at))continue;ring(w,at,4,MOR);for(Player player:players(w))if(center(player).distanceToSqr(at)<16&&visible(w,b,at,player)&&struck.add(player.getUUID()))hit(player,24,6,true,true);}}}
            default->{}
        }
        if(age>=current.duration)finish();
    }
}
