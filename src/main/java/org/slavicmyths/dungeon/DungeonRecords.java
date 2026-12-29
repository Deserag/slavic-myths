package org.slavicmyths.dungeon;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Persistent geometry and encounter state. Unloaded entities are never counted as kills. */
@EventBusSubscriber(modid="slavicmyths")
public final class DungeonRecords extends SavedData {
    private static final class Fight {
        final List<UUID> spawned=new ArrayList<>();
        final Set<UUID> dead=new HashSet<>();
        boolean cleared(){return !spawned.isEmpty()&&dead.containsAll(spawned);}
    }
    private record Site(BlockPos origin,long seed,int floors,DungeonPlan plan,boolean complete,Map<Integer,Fight> fights){}
    private final List<Site> sites=new ArrayList<>();
    private final Map<Long,Integer> caskets=new HashMap<>();
    private final Set<Long> claimedCaskets=new HashSet<>();
    private final Map<Long,int[]> awardedKeys=new HashMap<>();
    private final Set<Long> settledKeyBudgets=new HashSet<>();
    public static DungeonRecords get(ServerLevel w){
        return w.getDataStorage().computeIfAbsent(new SavedData.Factory<>(DungeonRecords::new,(n,r)->load(n)),"slavicmyths_trial_dungeons");
    }
    private static DungeonPlan.Box absolute(BlockPos p,DungeonPlan.Box b){
        return new DungeonPlan.Box(b.x0()+p.getX(),b.y0()+p.getY(),b.z0()+p.getZ(),b.x1()+p.getX(),b.y1()+p.getY(),b.z1()+p.getZ(),b.kind(),b.floor());
    }
    boolean reserve(BlockPos origin,DungeonPlan plan){
        for(Site site:sites)for(var a:plan.boxes)for(var b:site.plan.boxes)
            if(absolute(origin,a).overlaps(absolute(site.origin,b)))return false;
        sites.add(new Site(origin.immutable(),plan.seed,plan.floors.size(),plan,false,new HashMap<>()));setDirty();return true;
    }
    void registerNatural(BlockPos origin,DungeonPlan plan){
        if(sites.stream().anyMatch(s->s.origin.equals(origin)))return;
        if(reserve(origin,plan))complete(origin);
    }
    void complete(BlockPos origin){
        for(int i=0;i<sites.size();i++){Site s=sites.get(i);if(s.origin.equals(origin)){sites.set(i,new Site(s.origin,s.seed,s.floors,s.plan,true,s.fights));setDirty();return;}}
    }
    // Read-only diagnosis of the actual saved roster, not the current generator defaults.
    public List<String> describe(BlockPos p){
        for(Site s:sites){
            int x=p.getX()-s.origin.getX(),y=p.getY()-s.origin.getY(),z=p.getZ()-s.origin.getZ();
            if(s.plan.boxes.stream().noneMatch(b->b.contains(x,y,z)))continue;
            List<String> lines=new ArrayList<>();
            lines.add("Trial site: "+s.origin.toShortString()+"; seed "+s.seed+"; plan v"+s.plan.version+"; roster "+s.plan.region);
            for(var floor:s.plan.floors){
                Fight fight=s.fights.get(floor.index());
                lines.add("Floor "+(floor.index()+1)+": "+String.join(", ",floor.bosses())+"; "+(fight==null?"not spawned":fight.dead.size()+"/"+fight.spawned.size()+" defeated"));
            }
            return List.copyOf(lines);
        }
        return List.of();
    }
    public boolean contains(BlockPos p){
        for(Site s:sites){int x=p.getX()-s.origin.getX(),y=p.getY()-s.origin.getY(),z=p.getZ()-s.origin.getZ();
            for(var b:s.plan.boxes)if(b.contains(x,y,z))return true;
        }return false;
    }
    public TrialRewardRules.Enemy keyEnemy(net.minecraft.world.entity.LivingEntity mob){
        var tag=mob.getPersistentData();
        if(DungeonGuardians.guardian(mob)){
            for(Site s:sites)if(s.complete&&TrialRegionalLoot.ready(s.plan.region)&&s.origin.equals(BlockPos.of(tag.getLong(DungeonGuardians.ORIGIN)))){
                int floor=tag.getInt(DungeonGuardians.FLOOR),encounter=tag.getInt("SlavicDungeonEncounter");
                Fight fight=s.fights.get(encounter);
                if(fight==null||!fight.spawned.contains(mob.getUUID())||floor<0||floor>=s.floors)return null;
                if(encounter>=100)return tag.getBoolean("SlavicDungeonRoaming")?TrialRewardRules.Enemy.ROAMING:TrialRewardRules.Enemy.ROOM;
                return floor==s.floors-1?TrialRewardRules.Enemy.FINAL:TrialRewardRules.Enemy.FLOOR;
            }
            return null;
        }
        if(!(mob instanceof net.minecraft.world.entity.monster.Enemy)||org.slavicmyths.combat.CombatTargeting.affiliation(mob)!=null)return null;
        BlockPos at=mob.blockPosition();
        for(Site s:sites)if(s.complete&&TrialRegionalLoot.ready(s.plan.region)){
            int x=at.getX()-s.origin.getX(),y=at.getY()-s.origin.getY(),z=at.getZ()-s.origin.getZ();
            if(s.plan.boxes.stream().anyMatch(b->b.contains(x,y,z)))return TrialRewardRules.Enemy.NORMAL;
        }
        return null;
    }
    private void openGate(ServerLevel w,Site s,int floor){
        if(floor+1>=s.floors)return;
        for(var b:s.plan.boxes)if(b.kind()==DungeonPlan.Kind.STAIR_DESCENT&&b.floor()==floor+1){
            int upper=b.y0()+DungeonPlan.PITCH;
            for(int x=b.x0();x<=b.x1();x++)for(int z=b.z0();z<=b.z1();z++)for(int y=upper+1;y<=upper+3;y++)
                if(DungeonPlan.stairGate(b,x,y,z)){
                    BlockPos p=s.origin.offset(x,y,z);
                    if(w.hasChunkAt(p)&&!w.isEmptyBlock(p))w.setBlock(p,Blocks.AIR.defaultBlockState(),Block.UPDATE_CLIENTS);
                }
        }
        for(var b:s.plan.boxes)if(b.kind()==DungeonPlan.Kind.SHAFT&&b.floor()==floor+1){
            for(int x=b.x0()+1;x<b.x1();x++)for(int z=b.z0()+1;z<b.z1();z++){
                BlockPos p=s.origin.offset(x,b.y1(),z);if(!w.hasChunkAt(p))continue;
                var state=x==b.x0()+2&&z==b.z0()+1?DungeonBuild.ladder():Blocks.AIR.defaultBlockState();
                if(!w.getBlockState(p).equals(state))w.setBlock(p,state,Block.UPDATE_CLIENTS);
            }
        }
    }
    void defeated(ServerLevel w,BlockPos origin,int floor,UUID entity){
        for(Site s:sites)if(s.origin.equals(origin)){
            Fight fight=s.fights.get(floor);
            if(fight==null||!fight.spawned.contains(entity)||!fight.dead.add(entity))return;
            setDirty();if(floor>=0&&floor<s.floors&&fight.cleared())openGate(w,s,floor);return;
        }
    }
    private int activate(ServerLevel w,ServerPlayer player,Site s,DungeonPlan.Floor f,boolean manual){
        Fight existing=s.fights.get(f.index());
        if(existing!=null){if(existing.cleared())openGate(w,s,f.index());return 0;}
        if(w.getDifficulty()==Difficulty.PEACEFUL)return 0;
        if(!manual&&!(player!=null&&player.isCreative())&&f.index()>0){
            Fight previous=s.fights.get(f.index()-1);
            if(previous==null||!previous.cleared())return 0;
        }
        return spawn(w,player,s,f,f.boss(),f.index(),f.bosses(),manual,false);
    }
    private static boolean spawnAir(ServerLevel w,BlockPos p){
        var state=w.getBlockState(p);
        return (state.isAir()||state.is(org.slavicmyths.badlands.light.BadlandsLights.NODE.get()))&&w.getFluidState(p).isEmpty();
    }
    private int spawn(ServerLevel w,ServerPlayer player,Site s,DungeonPlan.Floor f,int room,int key,List<String> roster,boolean manual,boolean roaming){
        if(s.fights.containsKey(key)||w.getDifficulty()==Difficulty.PEACEFUL)return 0;
        var arena=f.rooms().get(room);
        int x=(arena.x0()+arena.x1())/2,z=(arena.z0()+arena.z1())/2,y=arena.y0()+1;
        List<Mob> prepared=new ArrayList<>();UUID group=UUID.randomUUID();
        int count=roster.size();
        for(int i=0;i<count;i++){
            boolean main=key<100;
            int dx=count==1?0:i==0?(main?-13:-3):(main?13:3);
            BlockPos at=s.origin.offset(x+dx,y,z+(main?9:0));
            Mob boss=null;
            // Keep the original position first. Badlands large bosses may need a nearby
            // clear location if a pillar, a fixture or the player occupies the preferred cell.
            int[][] offsets=!s.plan.region.equals("desert")?new int[][]{{0,0},{0,-4},{0,4},{-4,0},{4,0},{-4,-4},{4,-4},{-4,4},{4,4},{0,-8},{0,8},{-8,0},{8,0},{-8,-8},{8,-8},{-8,8},{8,8},{0,-12},{0,12},{-12,0},{12,0}}:new int[][]{{0,0}};
            for(int[] offset:offsets){
                BlockPos candidate=at.offset(offset[0],0,offset[1]);
                int cx=candidate.getX()-s.origin.getX(),cz=candidate.getZ()-s.origin.getZ();
                if(!s.plan.region.equals("desert")&&(cx<=arena.x0()+2||cx>=arena.x1()-2||cz<=arena.z0()+2||cz>=arena.z1()-2))continue;
                if(manual)w.getChunk(candidate.getX()>>4,candidate.getZ()>>4);
                if(!w.hasChunkAt(candidate)||!spawnAir(w,candidate)||!spawnAir(w,candidate.above()))continue;
                if(!s.plan.region.equals("desert")&&!w.getBlockState(candidate.below()).isSolidRender(w,candidate.below()))continue;
                Mob trial=DungeonGuardians.create(w,roster.get(i),candidate,s.origin,f.index(),group,key,room,roaming);
                if(trial==null)continue;
                if(prepared.stream().anyMatch(other->other.getBoundingBox().intersects(trial.getBoundingBox())))continue;
                boss=trial;break;
            }
            if(boss==null)return 0;
            prepared.add(boss);
        }
        Fight fight=new Fight();
        for(Mob boss:prepared){
            if(!w.addFreshEntity(boss)){
                for(Mob other:prepared)if(fight.spawned.contains(other.getUUID()))other.discard();
                return 0;
            }
            fight.spawned.add(boss.getUUID());if(player!=null&&!player.isCreative())boss.setTarget(player);
        }
        s.fights.put(key,fight);setDirty();
        if(player!=null&&key<100)player.displayClientMessage(Component.literal("Хранитель подземелий: победите всех боссов этажа"),true);
        return fight.spawned.size();
    }
    int spawnManualGuardians(ServerLevel world,BlockPos origin){
        for(Site s:sites)if(s.origin.equals(origin)&&s.complete){
            int count=0;
            if(s.plan.badlandsRoster){
                for(var f:s.plan.floors)count+=activate(world,null,s,f,true);
                for(var f:s.plan.floors)for(var encounter:s.plan.encounters(f))
                    count+=spawn(world,null,s,f,encounter.room(),encounter.key(),encounter.bosses(),true,encounter.roaming());
            }else for(var f:s.plan.floors){
                count+=activate(world,null,s,f,true);
                for(var encounter:s.plan.encounters(f))count+=spawn(world,null,s,f,encounter.room(),encounter.key(),encounter.bosses(),true,encounter.roaming());
            }
            return count;
        }
        return 0;
    }
    public boolean canSeeBoss(BlockPos origin,int floor,int room,boolean roaming,BlockPos player){
        for(Site s:sites)if(s.origin.equals(origin)&&floor>=0&&floor<s.floors){
            int x=player.getX()-origin.getX(),y=player.getY()-origin.getY(),z=player.getZ()-origin.getZ();
            if(roaming){
                for(var b:s.plan.boxes)if(b.floor()==floor&&b.kind()!=DungeonPlan.Kind.STAIR_DESCENT&&b.kind()!=DungeonPlan.Kind.SHAFT&&b.kind()!=DungeonPlan.Kind.POOL&&b.contains(x,y,z))return true;
                return false;
            }
            var f=s.plan.floors.get(floor);
            return f.rooms().get(room>=0&&room<f.rooms().size()?room:f.boss()).contains(x,y,z);
        }
        return false;
    }
    record CasketRoom(DungeonPlan.Box room,int tier){}
    static List<CasketRoom> plannedCaskets(DungeonPlan plan){
        var result=new ArrayList<CasketRoom>();
        for(var f:plan.floors){
            Random rng=new Random(plan.seed^0x4341534B4554L^f.index());
            List<DungeonPlan.Box> rooms=new ArrayList<>(f.rooms().stream().filter(b->b.kind()==DungeonPlan.Kind.SECRET||b.kind()==DungeonPlan.Kind.SHRINE||b.kind()==DungeonPlan.Kind.HALL).toList());
            Collections.shuffle(rooms,rng);int target=2+rng.nextInt(2);
            if(rooms.size()<target){List<DungeonPlan.Box> backup=new ArrayList<>(f.rooms().stream().filter(b->b.kind()==DungeonPlan.Kind.PILLARS).toList());Collections.shuffle(backup,rng);rooms.addAll(backup);}
            // Preserve the original room order and tier rolls for existing worlds.
            int original=Math.min(rooms.size(),target);
            for(int i=0;i<original;i++){int tier=i==0&&f.index()==plan.floors.size()-1?2:rng.nextInt(100)<(f.index()==0?80:50)?0:1;result.add(new CasketRoom(rooms.get(i),tier));}
            var extra=new ArrayList<>(f.rooms().stream().filter(b->b.kind()==DungeonPlan.Kind.SECRET
                ||b.kind()==DungeonPlan.Kind.SHRINE||b.kind()==DungeonPlan.Kind.HALL||b.kind()==DungeonPlan.Kind.PILLARS).toList());
            extra.removeAll(rooms.subList(0,original));
            Collections.shuffle(extra,rng);
            for(int i=0;i<Math.min(extra.size(),5-original);i++)
                result.add(new CasketRoom(extra.get(i),i==1?1:0));
        }return List.copyOf(result);
    }
    private void placeCaskets(ServerLevel w,Site s){
        if(!TrialRegionalLoot.ready(s.plan.region))return;
        for(var room:plannedCaskets(s.plan))placeRoomCasket(w,s,room.room(),room.tier());
    }
    /** Keep the agreed random rolls, cap drops at the planned number per type, and top up deficits once on gate completion. */
    public List<TrialRewardRules.Key> keyRewards(net.minecraft.world.entity.LivingEntity mob,List<TrialRewardRules.Key> rolled){
        for(Site site:sites){
            boolean guardian=DungeonGuardians.guardian(mob);
            if(guardian?!site.origin.equals(BlockPos.of(mob.getPersistentData().getLong(DungeonGuardians.ORIGIN))):!site.plan.boxes.stream().anyMatch(b->b.contains(mob.blockPosition().getX()-site.origin.getX(),mob.blockPosition().getY()-site.origin.getY(),mob.blockPosition().getZ()-site.origin.getZ())))continue;
            if(!site.complete||!TrialRegionalLoot.ready(site.plan.region))continue;
            int[] need=new int[3];for(var room:plannedCaskets(site.plan))need[room.tier()]++;
            int[] paid=awardedKeys.computeIfAbsent(site.origin.asLong(),key->new int[3]);var result=new ArrayList<TrialRewardRules.Key>();for(var key:rolled)if(paid[key.ordinal()]<need[key.ordinal()]){result.add(key);paid[key.ordinal()]++;}
            boolean complete=guardian&&site.plan.floors.stream().allMatch(f->{var fight=site.fights.get(f.index());return fight!=null&&fight.cleared();});
            if(complete&&settledKeyBudgets.add(site.origin.asLong())){
                for(var key:TrialRewardRules.Key.values())while(paid[key.ordinal()]<need[key.ordinal()]){result.add(key);paid[key.ordinal()]++;}
            }
            setDirty();return List.copyOf(result);
        }return List.of();
    }
    // Keep the legacy first anchor. Alternatives are fixed, not a new random roll.
    // Scan persisted positions before testing loaded blocks so a claimed fallback cannot respawn.
    private void placeRoomCasket(ServerLevel w,Site s,DungeonPlan.Box b,int tier){
        List<BlockPos> anchors=List.of(
            s.origin.offset(b.x0()+2,b.y0()+1,b.z0()+2),
            s.origin.offset(b.x1()-2,b.y0()+1,b.z1()-2),
            s.origin.offset(b.x0()+2,b.y0()+1,b.z1()-2),
            s.origin.offset(b.x1()-2,b.y0()+1,b.z0()+2));
        if(anchors.stream().anyMatch(at->caskets.containsKey(at.asLong())||claimedCaskets.contains(at.asLong())))return;
        for(BlockPos at:anchors){
            if(!w.hasChunkAt(at))return; // do not choose a different position merely because a chunk is unloaded
            if(!w.isEmptyBlock(at)||!w.isEmptyBlock(at.above())||!w.getBlockState(at.below()).isSolidRender(w,at.below()))continue;
            if(w.setBlock(at,TrialCaskets.block(TrialRewardRules.Key.values()[tier]).defaultBlockState(),Block.UPDATE_CLIENTS)){
                caskets.put(at.asLong(),tier);setDirty();return;
            }
        }
    }
    public String casketRegion(BlockPos pos,TrialRewardRules.Key tier){
        if(claimedCaskets.contains(pos.asLong())||!Objects.equals(caskets.get(pos.asLong()),tier.ordinal()))return null;
        for(Site s:sites)if(s.complete){
            int x=pos.getX()-s.origin.getX(),y=pos.getY()-s.origin.getY(),z=pos.getZ()-s.origin.getZ();
            if(s.plan.boxes.stream().anyMatch(b->b.contains(x,y,z)))return s.plan.region;
        }
        return null;
    }
    public boolean consumeCasket(ServerLevel w,BlockPos pos,TrialRewardRules.Key tier){
        if(casketRegion(pos,tier)==null||w.getBlockState(pos).getBlock()!=TrialCaskets.block(tier))return false;
        if(!w.removeBlock(pos,false))return false;
        claimedCaskets.add(pos.asLong());setDirty();return true;
    }
    private void visit(ServerPlayer player){
        BlockPos p=player.blockPosition();
        for(Site s:sites){
            if(!s.complete)continue;
            if(Math.abs(p.getX()-s.origin.getX())<=128&&Math.abs(p.getZ()-s.origin.getZ())<=128)placeCaskets(player.serverLevel(),s);
            int x=p.getX()-s.origin.getX(),y=p.getY()-s.origin.getY(),z=p.getZ()-s.origin.getZ();
            // A gate may have been outside the loaded chunks when its boss died.
            // Reapply a cleared gate when a player approaches the descent, including after reload.
            for(var b:s.plan.boxes)if((b.kind()==DungeonPlan.Kind.STAIR_DESCENT||b.kind()==DungeonPlan.Kind.SHAFT)&&b.floor()>0
                &&x>=b.x0()-4&&x<=b.x1()+4&&y>=b.y0()-4&&y<=b.y1()+4&&z>=b.z0()-4&&z<=b.z1()+4){
                Fight previous=s.fights.get(b.floor()-1);
                if(previous!=null&&previous.cleared())openGate(player.serverLevel(),s,b.floor()-1);
            }
            for(var f:s.plan.floors){
                var arena=f.rooms().get(f.boss());
                if(arena.contains(x,y,z)&&x>arena.x0()+2&&x<arena.x1()-2&&z>arena.z0()+2&&z<arena.z1()-2)activate(player.serverLevel(),player,s,f,false);
                for(var encounter:s.plan.encounters(f)){
                    var room=f.rooms().get(encounter.room());
                    if(room.contains(x,y,z))spawn(player.serverLevel(),player,s,f,encounter.room(),encounter.key(),encounter.bosses(),false,encounter.roaming());
                }
            }
        }
    }
    @SubscribeEvent public static void playerTick(PlayerTickEvent.Post e){
        if(e.getEntity() instanceof ServerPlayer p&&!p.isSpectator()&&p.tickCount%20==0)get(p.serverLevel()).visit(p);
    }
    @SubscribeEvent public static void breakBlock(BlockEvent.BreakEvent e){
        if(e.getLevel() instanceof ServerLevel w&&!e.getPlayer().isCreative()&&get(w).contains(e.getPos()))e.setCanceled(true);
    }
    @SubscribeEvent public static void explosion(ExplosionEvent.Detonate e){
        if(e.getLevel() instanceof ServerLevel w)e.getAffectedBlocks().removeIf(get(w)::contains);
    }
    private static DungeonRecords load(CompoundTag n){
        DungeonRecords d=new DungeonRecords();
        for(Tag t:n.getList("Sites",10)){
            CompoundTag s=(CompoundTag)t;long seed=s.getLong("Seed");int floors=s.getInt("Floors");
            Map<Integer,Fight> fights=new HashMap<>();
            for(Tag value:s.getList("Fights",10)){
                CompoundTag f=(CompoundTag)value;Fight fight=new Fight();
                for(Tag id:f.getList("Spawned",8))fight.spawned.add(UUID.fromString(id.getAsString()));
                for(Tag id:f.getList("Dead",8))fight.dead.add(UUID.fromString(id.getAsString()));
                fights.put(f.getInt("Floor"),fight);
            }
            d.sites.add(new Site(BlockPos.of(s.getLong("Origin")),seed,floors,DungeonPlanPersistence.read(s),s.getBoolean("Complete"),fights));
        }
        var budgets=n.getCompound("TrialKeyBudgets");for(String key:budgets.getAllKeys()){var row=budgets.getCompound(key);int[] paid=row.getIntArray("Awarded");if(paid.length==3)d.awardedKeys.put(Long.parseLong(key),paid);if(row.getBoolean("Settled"))d.settledKeyBudgets.add(Long.parseLong(key));}
        var c=n.getCompound("TrialCaskets");for(String key:c.getAllKeys())d.caskets.put(Long.parseLong(key),c.getInt(key));for(long pos:n.getLongArray("ClaimedTrialCaskets"))d.claimedCaskets.add(pos);return d;
    }
    @Override public CompoundTag save(CompoundTag n,HolderLookup.Provider r){
        ListTag list=new ListTag();
        for(Site s:sites){
            CompoundTag t=new CompoundTag();DungeonPlanPersistence.write(t,s.plan,s.seed,s.floors);t.putLong("Origin",s.origin.asLong());t.putBoolean("Complete",s.complete);
            ListTag fights=new ListTag();
            for(var entry:s.fights.entrySet()){
                CompoundTag f=new CompoundTag();f.putInt("Floor",entry.getKey());ListTag spawned=new ListTag(),dead=new ListTag();
                for(UUID id:entry.getValue().spawned)spawned.add(StringTag.valueOf(id.toString()));
                for(UUID id:entry.getValue().dead)dead.add(StringTag.valueOf(id.toString()));
                f.put("Spawned",spawned);f.put("Dead",dead);fights.add(f);
            }
            t.put("Fights",fights);list.add(t);
        }
        var budgets=new CompoundTag();awardedKeys.forEach((origin,paid)->{var row=new CompoundTag();row.putIntArray("Awarded",paid);row.putBoolean("Settled",settledKeyBudgets.contains(origin));budgets.put(Long.toString(origin),row);});n.put("TrialKeyBudgets",budgets);
        n.put("Sites",list);var c=new CompoundTag();caskets.forEach((pos,tier)->c.putInt(Long.toString(pos),tier));n.put("TrialCaskets",c);n.putLongArray("ClaimedTrialCaskets",claimedCaskets.stream().mapToLong(Long::longValue).toArray());return n;
    }
}
