package org.slavicmyths.perfqa;
import java.lang.management.ManagementFactory;
import java.nio.file.*;
import java.util.*;
import com.google.gson.Gson;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import org.slavicmyths.combat.*;
import org.slavicmyths.content.runes.Runes;
import top.theillusivec4.curios.api.CuriosApi;

/** Dedicated normal-paced server, real TCP players, no cooldown resets or forced GC. */
@EventBusSubscriber(modid="slavicmyths")
public final class WeaponLoadServerQa {
    static final String PROPERTY="slavicmyths.mpweaponload", A="QaPlayerA", B="QaPlayerB";
    static final String SWORD="minecraft:iron_sword", ORGAN="slavicmyths:end_whale_resonator",
        CHAIN="slavicmyths:end_oblivion_chain", KNIFE="slavicmyths:iron_throwing_knife";
    record Phase(String name,int ticks,String a,String b){}
    static final List<Phase> PHASES=List.of(new Phase("baseline",600,SWORD,SWORD),
        new Phase("complex_idle",600,ORGAN,CHAIN),new Phase("combat",12000,ORGAN,CHAIN),
        new Phase("projectiles",1200,ORGAN,KNIFE),new Phase("drain",200,ORGAN,KNIFE),
        new Phase("recovery",600,SWORD,SWORD),new Phase("recovery_long",3600,SWORD,SWORD));
    static final BlockPos PA=new BlockPos(0,100,0), PB=new BlockPos(24,100,0);
    static final AABB ARENA=new AABB(-12,96,-12,37,110,15);
    static final Gson JSON=new Gson();
    static final List<Pillager> targets=new ArrayList<>();
    static final List<UUID> launched=new ArrayList<>();
    static final List<Map<String,Object>> windows=new ArrayList<>();
    static final List<Double> ms=new ArrayList<>();
    static int index=-1,stage,age,sampled,sequence,castsA,castsB,throwsB,damageA,damageB,peakProjectiles,peakDrops,removedDrops,remainingMobs;
    static long tickStart,windowStart,heapStart,heapPeak,gcStart,windowTick,phaseStart,firstTickA,firstTickB;
    static long lastHeap;
    static boolean done;
    static UUID ua,ub;
    static void require(boolean valid,String message){if(!valid)throw new IllegalStateException(message);}
    static long heap(){return ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed();}
    static long gc(){return ManagementFactory.getGarbageCollectorMXBeans().stream().mapToLong(x->Math.max(0,x.getCollectionTime())).sum();}
    static long gcCount(){return ManagementFactory.getGarbageCollectorMXBeans().stream().mapToLong(x->Math.max(0,x.getCollectionCount())).sum();}
    static long gcCountStart;
    static void write(Path path,String value)throws Exception{var tmp=path.resolveSibling(path.getFileName()+".tmp");Files.writeString(tmp,value);Files.move(tmp,path,StandardCopyOption.REPLACE_EXISTING);}
    static Item item(String id){var key=ResourceLocation.parse(id);require(BuiltInRegistries.ITEM.containsKey(key),"Missing "+id);return BuiltInRegistries.ITEM.get(key);}
    static void equip(ServerPlayer p,String id,String rune){var s=new ItemStack(item(id));if(rune!=null){require(Runes.compatible(s,rune),"Illegal rune "+rune);Runes.write(s,1,List.of(rune));}p.setItemSlot(EquipmentSlot.MAINHAND,s);}
    static void curio(ServerPlayer p,String slot,String id){var inv=CuriosApi.getCuriosInventory(p).orElseThrow();inv.setEquippedCurio(slot,0,id==null?ItemStack.EMPTY:new ItemStack(item(id)));}
    static void at(ServerPlayer p,BlockPos pos){p.teleportTo(p.serverLevel(),pos.getX()+.5,pos.getY(),pos.getZ()+.5,0,0);p.setDeltaMovement(Vec3.ZERO);}
    static void platform(ServerLevel w,BlockPos p){for(int x=-8;x<=8;x++)for(int z=-8;z<=12;z++){w.getChunk(p.offset(x,0,z));w.setBlock(p.offset(x,-1,z),Blocks.STONE.defaultBlockState(),2);for(int y=0;y<4;y++)w.setBlock(p.offset(x,y,z),Blocks.AIR.defaultBlockState(),2);}for(int x=-8;x<=8;x++)for(int y=0;y<5;y++)w.setBlock(p.offset(x,y,11),Blocks.STONE.defaultBlockState(),2);}
    static Pillager mob(ServerLevel w,BlockPos p){var t=EntityType.PILLAGER.create(w);require(t!=null,"Missing target");t.moveTo(p.getX()+.5,p.getY(),p.getZ()+.5,0,0);t.setNoAi(true);t.setNoGravity(true);t.setPersistenceRequired();t.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);t.setHealth(1000);t.getAttribute(Attributes.ARMOR).setBaseValue(0);t.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);require(w.addFreshEntity(t),"Spawn rejected");return t;}
    static List<ItemEntity> drops(ServerLevel w){return w.getEntitiesOfClass(ItemEntity.class,ARENA,x->x.isAlive()&&x.getItem().is(item(KNIFE)));}
    static int projectiles(ServerLevel w){return w.getEntitiesOfClass(WeaponProjectile.class,ARENA,x->x.isAlive()&&x.getOwner() instanceof ServerPlayer p&&p.getUUID().equals(ub)).size();}
    @SubscribeEvent public static void join(EntityJoinLevelEvent e){
        if(System.getProperty(PROPERTY)==null||done||index<0||stage!=2||!PHASES.get(index).name.equals("projectiles")||e.getLevel().isClientSide())return;
        if(e.getEntity() instanceof WeaponProjectile v&&v.getOwner() instanceof ServerPlayer p&&p.getUUID().equals(ub))launched.add(v.getUUID());
    }
    @SubscribeEvent public static void damage(LivingDamageEvent.Post e){
        if(System.getProperty(PROPERTY)==null||done||index<0||stage!=2||!targets.contains(e.getEntity())||e.getNewDamage()<=0)return;
        if(e.getSource().getEntity() instanceof ServerPlayer p){if(p.getUUID().equals(ua))damageA++;if(p.getUUID().equals(ub))damageB++;}
    }
    static boolean cast(ServerPlayer p,WeaponInputHandler.Action action){
        var s=p.getMainHandItem();int before=s.getDamageValue();
        p.setShiftKeyDown(action.shifted());
        ((WeaponInputHandler)s.getItem()).onWeaponAction(p,s,action);
        p.setShiftKeyDown(false);
        require(p.getMainHandItem()==s&&!s.isEmpty(),"Fixture weapon broke or changed");
        return s.getDamageValue()>before;
    }
    static void workload(ServerPlayer a,ServerPlayer b,Phase p){
        if(p.name.equals("combat")&&sampled%10==0){
            for(var t:targets){require(t.isAlive(),"Target died");t.setHealth(1000);t.setDeltaMovement(Vec3.ZERO);}
            var actions=WeaponInputHandler.Action.values();
            if(cast(a,actions[(sampled/10)%4]))castsA++;
            if(cast(b,actions[1+(sampled/10)%3]))castsB++;
        }
        if(p.name.equals("projectiles")&&sampled%40==0){
            for(var t:targets){require(t.isAlive(),"Target died");t.setHealth(1000);}
            equip(b,KNIFE,null);
            var held=b.getMainHandItem();var knife=(ThrowingWeaponItem)held.getItem();
            knife.use(b.serverLevel(),b,InteractionHand.MAIN_HAND);
            require(held.isEmpty(),"Native knife launch did not consume fixture stack");
            throwsB++;
            // One replacement per scheduled launch; do not reset cooldown or remove live projectiles.
            // Keep the held model stable for the frame control while waiting for the next throw.
            equip(b,KNIFE,null);
        }
    }
    static void beginWindow(ServerLevel w){ms.clear();windowStart=System.nanoTime();windowTick=w.getGameTime();heapStart=heap();heapPeak=heapStart;gcStart=gc();gcCountStart=gcCount();}
    static void finishWindow(ServerLevel w,Phase p){
        double[] a=ms.stream().mapToDouble(Double::doubleValue).sorted().toArray();
        var row=new LinkedHashMap<String,Object>();
        row.put("phase",p.name);row.put("end_tick",sampled);row.put("ticks",a.length);
        row.put("wall_seconds",(System.nanoTime()-windowStart)/1e9);row.put("world_tick_delta",w.getGameTime()-windowTick);
        row.put("mean_mspt",Arrays.stream(a).average().orElseThrow());row.put("p95_mspt",a[(int)Math.ceil(a.length*.95)-1]);row.put("p99_mspt",a[(int)Math.ceil(a.length*.99)-1]);row.put("max_mspt",a[a.length-1]);
        row.put("over_50ms",Arrays.stream(a).filter(x->x>50).count());row.put("heap_start_bytes",heapStart);row.put("heap_end_bytes",heap());row.put("heap_peak_bytes",heapPeak);row.put("gc_ms",gc()-gcStart);row.put("gc_count",gcCount()-gcCountStart);
        row.put("casts_a",castsA);row.put("casts_b",castsB);row.put("damage_events_a",damageA);row.put("damage_events_b",damageB);row.put("throws_b",throwsB);row.put("launches",launched.size());row.put("live_projectiles",projectiles(w));row.put("live_drops",drops(w).size());
        windows.add(row);System.out.println("WEAPON_LOAD_WINDOW "+JSON.toJson(row));lastHeap=heap();
    }
    static void next(Path dir,ServerPlayer a,ServerPlayer b)throws Exception{
        index++;age=0;sampled=0;stage=0;
        var p=PHASES.get(index);
        if(p.name.equals("recovery")){var ds=drops(a.serverLevel());removedDrops=ds.size();ds.forEach(Entity::discard);}
        if(p.name.equals("recovery_long")){
            require(projectiles(a.serverLevel())==0&&drops(a.serverLevel()).isEmpty(),"Long recovery must start after drain and expected loot cleanup");
            // No re-equipping, respawn, teleport, relog or forced GC: same actual clients.
            write(dir.resolve("request.txt"),p.name+"|"+p.a+"|"+p.b);write(dir.resolve("measure.txt"),"idle");return;
        }
        equip(a,p.a,p.a.equals(ORGAN)?"sky_resonance_v":null);
        equip(b,p.b,p.b.equals(CHAIN)?"rift_v":null);
        boolean boosted=p.name.equals("complex_idle")||p.name.equals("combat")||p.name.equals("projectiles")||p.name.equals("drain");
        curio(a,"head",boosted?"slavicmyths:spellcaster_headband":null);curio(b,"belt",boosted?"slavicmyths:heavyweight_belt":null);
        write(dir.resolve("request.txt"),p.name+"|"+p.a+"|"+p.b);write(dir.resolve("measure.txt"),"idle");
    }
    static boolean ready(Path dir,Phase p)throws Exception{
        for(var name:List.of(A,B)){var f=dir.resolve("ready-"+p.name+"-"+name+".txt");if(!Files.isRegularFile(f))return false;
            require(Files.readString(f).equals((name.equals(A)?ua:ub).toString()),"Client ready UUID mismatch");}
        return true;
    }
    static boolean clientRows(Path dir,Phase p){return Files.isRegularFile(dir.resolve("frames-"+p.name+"-"+A+".json"))&&Files.isRegularFile(dir.resolve("frames-"+p.name+"-"+B+".json"));}
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void pre(ServerTickEvent.Pre e){if(System.getProperty(PROPERTY)!=null)tickStart=System.nanoTime();}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void post(ServerTickEvent.Post e){
        String property=System.getProperty(PROPERTY);if(property==null||done)return;
        var server=e.getServer();var w=server.overworld();var dir=Path.of(property);
        try{
            require(server.isDedicatedServer(),"Dedicated server required");
            var a=server.getPlayerList().getPlayerByName(A);var b=server.getPlayerList().getPlayerByName(B);
            if(index<0){
                if(a==null||b==null)return;
                require(!a.getUUID().equals(b.getUUID())&&!a.connection.getConnection().isMemoryConnection()&&!b.connection.getConnection().isMemoryConnection(),"Two independent TCP players required");
                ua=a.getUUID();ub=b.getUUID();platform(w,PA);platform(w,PB);
                w.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,server);w.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false,server);w.setDayTime(6000);w.setWeatherParameters(12000,0,false,false);
                for(var p:List.of(a,b)){p.setGameMode(GameType.SURVIVAL);p.getInventory().clearContent();p.getInventory().selected=0;p.setHealth(p.getMaxHealth());}
                at(a,PA);at(b,PB);
                for(var origin:List.of(PA,PB))for(int x:new int[]{0,-3,3,6})for(int z:new int[]{3,5,7,9})targets.add(mob(w,origin.offset(x,0,z)));
                next(dir,a,b);return;
            }
            require(a!=null&&b!=null&&a.isAlive()&&b.isAlive(),"Client disconnected or died");
            require(a.getUUID().equals(ua)&&b.getUUID().equals(ub),"Player identity changed");
            var p=PHASES.get(index);age++;
            if(stage==0){require(age<1800,"Client ready timeout "+p.name);if(!ready(dir,p))return;stage=1;age=0;return;}
            if(stage==1){if(age<200)return;stage=2;age=0;phaseStart=System.nanoTime();firstTickA=a.tickCount;firstTickB=b.tickCount;beginWindow(w);write(dir.resolve("measure.txt"),p.name);return;}
            if(stage==2){
                workload(a,b,p);sampled++;sequence++;
                if(sampled%20==0||sampled==1){peakProjectiles=Math.max(peakProjectiles,projectiles(w));peakDrops=Math.max(peakDrops,drops(w).size());}
                heapPeak=Math.max(heapPeak,heap());ms.add((System.nanoTime()-tickStart)/1e6);
                if(ms.size()==600||sampled==p.ticks){finishWindow(w,p);if(sampled<p.ticks)beginWindow(w);}
                if(sampled==p.ticks){
                    require(a.tickCount-firstTickA>=p.ticks-1&&b.tickCount-firstTickB>=p.ticks-1,"Players did not tick normally");
                    require((System.nanoTime()-phaseStart)/1e9>=p.ticks*.045,"Server advanced faster than normal pacing");
                    if(p.name.equals("drain"))require(projectiles(w)==0&&launched.stream().noneMatch(id->w.getEntity(id)!=null),"Unresolved knife projectile after natural drain");
                    write(dir.resolve("measure.txt"),"idle");stage=3;age=0;
                }return;
            }
            if(stage==3){
                require(age<1200,"Missing client frame reports "+p.name);
                if(!clientRows(dir,p))return;
                if(index+1<PHASES.size()){next(dir,a,b);return;}
                var ids=targets.stream().map(Entity::getUUID).toList();targets.forEach(Entity::discard);remainingMobs=(int)ids.stream().filter(id->w.getEntity(id)!=null).count();
                var result=new LinkedHashMap<String,Object>();result.put("complete",true);result.put("players",List.of(ua.toString(),ub.toString()));result.put("windows",windows);result.put("sampled_ticks",sequence);result.put("casts_a",castsA);result.put("casts_b",castsB);result.put("damage_events_a",damageA);result.put("damage_events_b",damageB);result.put("throws_b",throwsB);result.put("launched",launched.size());result.put("remaining_projectiles",launched.stream().filter(id->w.getEntity(id)!=null).count());result.put("peak_projectiles_sampled",peakProjectiles);result.put("peak_drops_sampled",peakDrops);result.put("removed_expected_loot",removedDrops);result.put("remaining_drops",drops(w).size());result.put("remaining_fixture_mobs",remainingMobs);result.put("heap_final_bytes",lastHeap);
                write(dir.resolve("server-result.json"),JSON.toJson(result));done=true;server.halt(false);
            }
        }catch(Throwable failure){failure.printStackTrace();done=true;try{write(dir.resolve("failure.txt"),"phase="+index+" stage="+stage+" "+failure);}catch(Exception ignored){}server.halt(false);}
    }
}
