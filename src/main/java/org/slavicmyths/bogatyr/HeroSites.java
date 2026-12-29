package org.slavicmyths.bogatyr;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slavicmyths.entity.boss.bogatyr.core.IdolishcheEntity;
import org.slavicmyths.marinka.WitchYard;
import org.slavicmyths.skim.SkimValley;
import org.slavicmyths.kalin.KalinEncounter;

/** One overworld registry. Native yards and valleys take ownership after grading.
 * Search only loaded columns and share pending work between nearby requests. */
@EventBusSubscriber(modid="slavicmyths")
public final class HeroSites extends SavedData {
    private static final int RANGE=2048;
    private static final int ATTEMPTS=48;
    private static final class Search {
        final BlockPos origin;
        final int kind;
        int attempt;
        Search(ServerPlayer p,int kind){origin=p.blockPosition();this.kind=kind;}
        BlockPos next(){
            int n=attempt++;
            double a=2*Math.PI*(n%16)/16+(n/16)*.16;
            int distance=64+32*(n/16);
            return origin.offset((int)Math.round(Math.cos(a)*distance),0,(int)Math.round(Math.sin(a)*distance));
        }
    }
    static final class Site {
        final int kind;
        final BlockPos center;
        UUID builder;
        final List<BlockPos> fill=new ArrayList<>(),clear=new ArrayList<>();
        final Map<BlockPos,BlockState> court;
        final List<BlockPos> walls;
        int cursor;
        UUID idol;
        boolean ready;
        Site(int kind,BlockPos center,UUID builder){
            this.kind=kind;this.center=center;this.builder=builder;
            court=kind==0?BogatyrArena.courtyard(center.above()):Map.of();
            walls=List.copyOf(court.keySet());
        }
        BlockPos mark(){
            return switch(kind){
                case 0 -> center.above(2);
                case 2 -> center.offset(0,1,27);
                case 3,4 -> center.offset(0,1,-8);
                default -> center.above();
            };
        }
        CompoundTag save(){
            var n=new CompoundTag();
            n.putInt("Kind",kind);n.putLong("Pos",center.asLong());n.putUUID("Builder",builder);
            n.putInt("Cursor",cursor);n.putBoolean("Ready",ready);
            if(idol!=null)n.putUUID("Idol",idol);
            n.putLongArray("Fill",fill.stream().mapToLong(q->q.asLong()).toArray());
            n.putLongArray("Clear",clear.stream().mapToLong(q->q.asLong()).toArray());
            return n;
        }
    }
    private final List<Site> sites=new ArrayList<>();
    private final Map<UUID,Search> searches=new LinkedHashMap<>();
    private record Wait(UUID player,int kind){}
    private final Set<Wait> waiting=new LinkedHashSet<>();
    static HeroSites get(ServerLevel w){
        return w.getServer().overworld().getDataStorage().computeIfAbsent(
            new SavedData.Factory<>(HeroSites::new,HeroSites::load),"slavicmyths_hero_sites");
    }
    static HeroSites load(CompoundTag root,HolderLookup.Provider lookup){
        var d=new HeroSites();
        for(Tag raw:root.getList("Sites",Tag.TAG_COMPOUND)){
            var n=(CompoundTag)raw;
            var s=new Site(n.getInt("Kind"),BlockPos.of(n.getLong("Pos")),n.getUUID("Builder"));
            s.ready=n.getBoolean("Ready");s.cursor=n.getInt("Cursor");
            if(n.hasUUID("Idol"))s.idol=n.getUUID("Idol");
            for(long q:n.getLongArray("Fill"))s.fill.add(BlockPos.of(q));
            for(long q:n.getLongArray("Clear"))s.clear.add(BlockPos.of(q));
            d.sites.add(s);
        }
        for(Tag raw:root.getList("Waiting",Tag.TAG_COMPOUND)){
            var n=(CompoundTag)raw;
            d.waiting.add(new Wait(n.getUUID("Player"),n.getInt("Kind")));
        }
        return d;
    }
    @Override public CompoundTag save(CompoundTag n,HolderLookup.Provider lookup){
        var list=new ListTag();
        for(var s:sites)list.add(s.save());
        n.put("Sites",list);
        var pending=new ListTag();
        for(var wait:waiting){
            var tag=new CompoundTag();tag.putUUID("Player",wait.player);tag.putInt("Kind",wait.kind);pending.add(tag);
        }
        n.put("Waiting",pending);return n;
    }
    private record Target(BlockPos at,boolean ready){}
    private boolean usable(ServerPlayer p,Site s){
        var w=p.serverLevel();
        if(!s.ready||s.kind<3)return true;
        int r=HeroTerrain.radius(s.kind);
        for(int x=-r;x<=r;x+=16)for(int z=-r;z<=r;z+=16)
            if(!w.hasChunkAt(s.center.offset(x,0,z)))return true;
        if(s.kind==4){
            var center=s.center.above();
            return !KalinEncounter.get(w).nearBattle(w,center.getCenter())
                &&KalinEncounter.suitable(p,center,org.slavicmyths.kalin.KalinCamp.blueprint(center));
        }
        for(int x=-r;x<=r;x++)for(int z=-r;z<=r;z++){
            var q=s.center.offset(x,0,z);
            if(!org.slavicmyths.sivka.SivkaWhistle.safeFloor(w,q)||!w.mayInteract(p,q))return false;
            for(int y=1;y<=5;y++)if(!HeroTerrain.clear(w,q.above(y)))return false;
        }
        return true;
    }
    private Target nearest(ServerPlayer p,BlockPos pos,int i){
        var w=p.serverLevel();
        var candidates=new ArrayList<Target>();
        if(i==1)for(var e:WitchYard.get(w).yards.values()){
            if(e.status==WitchYard.Status.READY&&w.hasChunkAt(e.center)
                &&!w.getBlockState(e.at(0,1,0)).is(org.slavicmyths.marinka.MarinkaContent.SEAL.get()))continue;
            if(e.status==WitchYard.Status.READY||e.status==WitchYard.Status.BUILDING)
                candidates.add(new Target(e.at(0,1,0),e.status==WitchYard.Status.READY));
        }
        if(i==2)for(var e:SkimValley.get(w).valleys.values()){
            if(e.status==SkimValley.Status.READY&&w.hasChunkAt(e.at(0,0,27))
                &&!w.getBlockState(e.at(0,0,27)).is(Blocks.CHISELED_STONE_BRICKS))continue;
            if(e.status==SkimValley.Status.READY||e.status==SkimValley.Status.BUILDING)
                candidates.add(new Target(e.at(0,1,27),e.status==SkimValley.Status.READY));
        }
        if(i==0)for(var b:w.getEntitiesOfClass(IdolishcheEntity.class,new AABB(pos).inflate(192),
                b->b.isAlive()&&!b.debug&&!b.active))candidates.add(new Target(b.blockPosition(),true));
        for(var s:sites)if(s.kind==i&&s.mark().distSqr(pos)<=RANGE*RANGE&&usable(p,s)){
            if(i==0&&s.ready&&w.getChunkSource().getChunkNow(s.center.getX()>>4,s.center.getZ()>>4)!=null){
                if(!(w.getEntity(s.idol) instanceof IdolishcheEntity b)||!b.isAlive()||b.active)continue;
            }
            candidates.add(new Target(s.mark(),s.ready));
        }
        return candidates.stream().filter(t->t.at.distSqr(pos)<=RANGE*RANGE)
            .min(Comparator.comparingDouble(t->t.at.distSqr(pos))).orElse(null);
    }
    private boolean reserved(ServerLevel w,BlockPos at){
        for(var s:sites)if(close(at,s.center))return true;
        for(var e:WitchYard.get(w).yards.values())if(close(at,e.center))return true;
        for(var e:SkimValley.get(w).valleys.values())if(close(at,e.center))return true;
        return KalinEncounter.get(w).near(w,at.getCenter());
    }
    private static boolean close(BlockPos a,BlockPos b){
        return Math.abs(a.getX()-b.getX())<112&&Math.abs(a.getZ()-b.getZ())<112;
    }
    void request(ServerPlayer p,int i){
        var w=p.serverLevel();
        if(org.slavicmyths.skim.HeroCalls.battleLocked(p)){HeroGuides.message(p,"busy");return;}
        var current=nearest(p,p.blockPosition(),i);
        if(current!=null){
            for(var site:sites)if(!site.ready&&site.kind==i&&site.mark().equals(current.at)
                &&w.getServer().getPlayerList().getPlayer(site.builder)==null){
                site.builder=p.getUUID();setDirty();
            }
            HeroGuides.point(p,i,current.at,current.ready);
            if(!current.ready)waiting.add(new Wait(p.getUUID(),i));else waiting.remove(new Wait(p.getUUID(),i));
            setDirty();
            return;
        }
        HeroGuides.clear(p,i,false);
        if(searches.containsKey(p.getUUID())){HeroGuides.message(p,"search");return;}
        searches.put(p.getUUID(),new Search(p,i));
        HeroGuides.message(p,"search");
    }
    private void scan(ServerLevel w){
        if(searches.isEmpty())return;
        var it=searches.entrySet().iterator();
        var entry=it.next();var job=entry.getValue();var id=entry.getKey();it.remove();
        var p=w.getServer().getPlayerList().getPlayer(id);
        if(p==null||p.level()!=w||!p.isAlive()||p.isSpectator())return;
        if(p.blockPosition().distSqr(job.origin)>64*64){HeroGuides.message(p,"space");return;}
        var other=nearest(p,job.origin,job.kind);
        if(other!=null){
            HeroGuides.point(p,job.kind,other.at,other.ready);
            if(!other.ready){waiting.add(new Wait(id,job.kind));setDirty();}
            return;
        }
        var at=job.next();
        var s=reserved(w,at)?null:HeroTerrain.survey(p,job.kind,at);
        if(s!=null){
            sites.add(s);setDirty();
            waiting.add(new Wait(id,job.kind));
            HeroGuides.point(p,job.kind,s.mark(),false);
        }else if(job.attempt<ATTEMPTS)searches.put(id,job);
        else HeroGuides.message(p,"space");
    }
    private enum Result { CONTINUE, TRANSFER, BLOCKED, READY }
    private Result build(ServerPlayer p,Site s){
        var w=p.serverLevel();
        int a=s.clear.size(),b=a+s.fill.size(),end=b+s.walls.size();
        for(int budget=256;budget>0&&s.cursor<end;budget--){
            int j=s.cursor;
            BlockPos q=j<a?s.clear.get(j):j<b?s.fill.get(j-a):s.walls.get(j-b);
            if(!w.hasChunkAt(q))return Result.CONTINUE;
            BlockState target=j<a?Blocks.AIR.defaultBlockState():j<b?Blocks.DIRT.defaultBlockState():s.court.get(q);
            if(!w.getBlockState(q).equals(target)){
                if(!HeroTerrain.clear(w,q)||!HeroTerrain.allowed(p,q))return Result.BLOCKED;
                if(!target.isAir()){
                    var box=new AABB(q);
                    for(var mob:w.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,box)){
                        if(mob instanceof net.minecraft.world.entity.player.Player||mob.hasCustomName()
                            ||mob instanceof net.minecraft.world.entity.TamableAnimal aMob&&aMob.isTame())return Result.CONTINUE;
                        var top=s.center.getY()+1;
                        if(q.getY()>s.center.getY())top=q.getY()+1;
                        if(!w.noCollision(mob,mob.getBoundingBox().move(0,top-mob.getY(),0)))return Result.CONTINUE;
                        mob.moveTo(mob.getX(),top,mob.getZ(),mob.getYRot(),mob.getXRot());
                    }
                }
                if(!w.setBlock(q,target,2))return Result.BLOCKED;
            }
            s.cursor++;setDirty();
        }
        if(s.cursor<end)return Result.CONTINUE;
        var c=s.center;
        if(s.kind==1||s.kind==2){
            for(int x=-32;x<=32;x++)for(int z=s.kind==2?-50:-32;z<=32;z++)
                if(HeroTerrain.inside(s.kind,x,z)&&!w.hasChunkAt(c.offset(x,0,z)))return Result.CONTINUE;
        }
        if(s.kind==1)return WitchYard.place(p,c,0)?Result.TRANSFER:Result.BLOCKED;
        if(s.kind==2)return SkimValley.place(p,c,0)?Result.TRANSFER:Result.BLOCKED;
        if(s.kind==0){
            if(!w.hasChunkAt(c))return Result.CONTINUE;
            var boss=BogatyrContent.IDOL.get().create(w);
            if(boss==null)return Result.BLOCKED;
            boss.moveTo(c.getX()+.5,c.getY()+2,c.getZ()+.5,0,0);
            boss.setPersistenceRequired();
            if(!w.noCollision(boss)||!w.addFreshEntity(boss))return Result.BLOCKED;
            s.idol=boss.getUUID();
        }
        return Result.READY;
    }
    private void tick(ServerLevel w){
        scan(w);
        for(var it=sites.iterator();it.hasNext();){
            var s=it.next();
            if(s.ready)continue;
            var p=w.getServer().getPlayerList().getPlayer(s.builder);
            if(p==null||p.level()!=w||!p.isAlive()||p.isSpectator()||!w.hasChunkAt(s.center))continue;
            int before=s.cursor;
            var result=build(p,s);
            if(result==Result.CONTINUE){if(before!=s.cursor)break;continue;}
            if(result==Result.READY){
                s.ready=true;s.fill.clear();s.clear.clear();s.cursor=0;
            }else it.remove();
            setDirty();break;
        }
        if(w.getGameTime()%20!=0)return;
        if(waiting.removeIf(entry->{
            var p=w.getServer().getPlayerList().getPlayer(entry.player);
            if(p==null||p.level()!=w||!p.isAlive()||p.isSpectator())return false;
            int i=entry.kind;
            var t=nearest(p,p.blockPosition(),i);
            if(t==null){HeroGuides.clear(p,i,false);HeroGuides.message(p,"space");return true;}
            if(t.ready)HeroGuides.point(p,i,t.at,true);
            return t.ready;
        }))setDirty();
    }
    @SubscribeEvent public static void onDeath(net.neoforged.neoforge.event.entity.living.LivingDeathEvent event){
        if(event.getEntity() instanceof IdolishcheEntity boss&&boss.level() instanceof ServerLevel w){
            var data=get(w);
            if(data.sites.removeIf(s->boss.getUUID().equals(s.idol)))data.setDirty();
        }
    }
    @SubscribeEvent public static void onTick(ServerTickEvent.Post event){
        var w=event.getServer().overworld();
        get(w).tick(w);
    }
}
