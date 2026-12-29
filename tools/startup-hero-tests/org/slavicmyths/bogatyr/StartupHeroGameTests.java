package org.slavicmyths.bogatyr;

import com.mojang.authlib.GameProfile;
import com.google.gson.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.*;
import net.minecraft.server.level.*;
import net.minecraft.server.network.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.biome.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.neoforged.neoforge.gametest.*;
import org.slavicmyths.worldgen.StructureCoverageService;

@GameTestHolder("slavicmyths_accessories278") @PrefixGameTestTemplate(false)
public final class StartupHeroGameTests {
    @GameTest(batch="winter-ship", template="empty", timeoutTicks=300)
    public static void frozenShipFitsNormalTrackingDistance(GameTestHelper h) throws ReflectiveOperationException {
        var w=h.getLevel();var at=new BlockPos(32000,62,32000);
        for(int x=(at.getX()-44)>>4;x<=(at.getX()+38)>>4;x++)for(int z=(at.getZ()-23)>>4;z<=(at.getZ()+22)>>4;z++)w.getChunk(x,z);
        var p=new ServerPlayer(w.getServer(),w,new GameProfile(UUID.randomUUID(),"FrozenShipView"),ClientInformation.createDefault());
        p.connection=new ProbeListener(p);p.setGameMode(GameType.SURVIVAL);w.addNewPlayer(p);
        var gate=org.slavicmyths.winter.FrozenShip.class.getDeclaredMethod("insidePreparationWindow",ServerLevel.class,BlockPos.class);gate.setAccessible(true);
        try{
            for(int distance:new int[]{32,96,512}){
                var viewer=at.east(distance);p.moveTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(viewer));
                p.setChunkTrackingView(net.minecraft.server.level.ChunkTrackingView.of(new ChunkPos(viewer),10));
                h.assertTrue((boolean)gate.invoke(null,w,at)==(distance==96),"Wrong frozen ship activation at distance "+distance+" and view distance 10");
            }
        }finally{p.discard();}
        System.out.println("FROZEN_SHIP_VIEW_PASS view=10 tooClose=32 preparesAt=96 tooFar=512");h.succeed();
    }
    @GameTest(batch="hero", template="empty", timeoutTicks=5000)
    public static void finistGuideLeadsToNativeBossWithoutOperator(GameTestHelper h) throws ReflectiveOperationException {
        var w=h.getLevel();var origin=new BlockPos(31000,24,31000);
        var chunks=new ArrayList<ChunkPos>();
        for(int x=(origin.getX()-8)>>4;x<=(origin.getX()+88)>>4;x++)for(int z=(origin.getZ()-26)>>4;z<=(origin.getZ()+26)>>4;z++){
            w.setChunkForced(x,z,true);w.getChunk(x,z);chunks.add(new ChunkPos(x,z));
        }
        for(int x=-5;x<=86;x++)for(int z=-23;z<=23;z++){
            w.setBlock(origin.offset(x,-1,z),Blocks.GRASS_BLOCK.defaultBlockState(),2);
        }
        var p=new ServerPlayer(w.getServer(),w,new GameProfile(UUID.randomUUID(),"FinistRouteProbe"),ClientInformation.createDefault());
        p.connection=new ProbeListener(p);p.setGameMode(GameType.SURVIVAL);p.setNoGravity(true);p.moveTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(origin));
        var playerList=w.getServer().getPlayerList();
        var field=net.minecraft.server.players.PlayerList.class.getDeclaredField("playersByUUID");field.setAccessible(true);
        @SuppressWarnings("unchecked") var index=(Map<UUID,ServerPlayer>)field.get(playerList);
        index.put(p.getUUID(),p);w.addNewPlayer(p);
        String hero="finist",entry=HeroIntroductions.entry(hero);
        var at=new BlockPos[1];
        h.startSequence().thenWaitUntil(()->{
            h.assertTrue(w.areEntitiesLoaded(new ChunkPos(origin.east(24)).toLong())&&w.areEntitiesLoaded(new ChunkPos(origin.east(64)).toLong()),"Actor chunks still loading");
        }).thenExecute(()->{
            h.assertTrue(!p.hasPermissions(2)&&HeroIntroductions.offer(p,"bayun",hero),"Could not offer Finist without OP");
            var state=HeroIntroductions.state(p,hero);var npc=(Mob)w.getEntity(state.getUUID("Npc"));
            h.assertTrue(npc!=null,"Finist meeting NPC missing");p.moveTo(npc.position());HeroIntroductions.interact(npc,p,InteractionHand.MAIN_HAND);
            p.getInventory().selected=8;
            p.getInventory().setItem(0,new ItemStack(Items.BREAD,6));p.getInventory().setItem(1,new ItemStack(Items.HONEY_BOTTLE));p.getInventory().setItem(2,new ItemStack(Items.IRON_INGOT,4));
            HeroIntroductions.interact(npc,p,InteractionHand.MAIN_HAND);
            h.assertTrue(HeroIntroductions.unlocked(p,hero),"Supplies did not grant blessing");
            p.moveTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(origin));
            h.assertTrue(HeroIntroductions.offer(p,"bayun",hero),"Guide rejected a previously completed blessing");
        }).thenWaitUntil(()->{
            var route=HeroGuides.snapshot(p).getCompound(entry);
            h.assertTrue(route.getBoolean("Ready"),"Ready Finist site missing from the Book of Tales");
            at[0]=new BlockPos(route.getInt("X"),route.getInt("Y"),route.getInt("Z"));
        }).thenExecute(()->{
            var seal=BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths","kartaus_black_seal"));
            h.assertTrue(org.slavicmyths.content.runes.Runes.inventoryCount(p,seal)==1,"Guide did not issue exactly one seal");
            p.moveTo(at[0].getX()+.5,at[0].getY(),at[0].getZ()+.5,0,0);
            h.assertTrue(org.slavicmyths.skim.HeroCalls.toggle(p,hero),"Blessed Finist could not be summoned");
            h.assertTrue(org.slavicmyths.finist.KartausEncounter.start(p),"The marked site does not support a normal battle");
            h.assertTrue(!org.slavicmyths.finist.KartausEncounter.start(p),"Duplicate battle started");
        }).thenWaitUntil(()->{
            var encounter=org.slavicmyths.finist.KartausEncounter.get(w).owner(p.getUUID());
            h.assertTrue(encounter!=null&&encounter.boss!=null&&w.getEntity(encounter.boss) instanceof org.slavicmyths.entity.boss.bogatyr.finist.KartausEntity,"Native Kartaus not present");
        }).thenExecute(()->{
            var encounters=org.slavicmyths.finist.KartausEncounter.get(w);encounters.finish(w,encounters.owner(p.getUUID()),false);
            var finist=org.slavicmyths.skim.HeroCalls.loaded(p,hero);if(finist instanceof LivingEntity living){org.slavicmyths.skim.HeroCalls.defeated(living);living.discard();}
            index.remove(p.getUUID());p.discard();for(var c:chunks)w.setChunkForced(c.x,c.z,false);
            System.out.println("FINIST_NATIVE_ROUTE_PASS supplies, saved blessing, guide marker, seal and Kartaus");
        }).thenSucceed();
    }
    @GameTest(batch="startup01",template="empty",timeoutTicks=1200)
    public static void rawHeightSingleScanMatchesVanilla(GameTestHelper h){
        var w=h.getLevel();var noise=w.registryAccess().registryOrThrow(Registries.NOISE_SETTINGS).getHolderOrThrow(NoiseGeneratorSettings.OVERWORLD);
        var preset=w.registryAccess().registryOrThrow(Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST).getHolderOrThrow(MultiNoiseBiomeSourceParameterLists.OVERWORLD);
        var gen=new NoiseBasedChunkGenerator(MultiNoiseBiomeSource.createFromPreset(preset),noise);int count=0;long single=0,full=0;StructureCoverageService.clearFootprints();
        for(long seed:new long[]{0,17,731269}){
            var random=RandomState.create(noise.value(),w.registryAccess().lookupOrThrow(Registries.NOISE),seed);
            var ctx=new Structure.GenerationContext(w.registryAccess(),gen,gen.getBiomeSource(),random,w.getStructureManager(),seed,new ChunkPos(0,0),w,b->true);
            for(int[] at:new int[][]{{0,0},{-127,64},{511,-255},{2048,2048},{-3072,-2048},{4096,-4096}}){
                for(var type:new Heightmap.Types[]{Heightmap.Types.OCEAN_FLOOR_WG,Heightmap.Types.WORLD_SURFACE_WG}){
                    int expected=gen.getBaseHeight(at[0],at[1],type,w,random);
                    try(var scope=StructureCoverageService.sampleTerrain(ctx)){
                        long begin=System.nanoTime();int actual=StructureCoverageService.singleBaseHeight(gen,at[0],at[1],type,w,random);single+=System.nanoTime()-begin;
                        h.assertTrue(actual==expected,"Single scan changed vanilla height seed="+seed+" type="+type);count++;
                    }
                    try(var scope=StructureCoverageService.sampleTerrain(ctx)){
                        long begin=System.nanoTime();int old=StructureCoverageService.baseHeight(gen,at[0],at[1],type,w,random);full+=System.nanoTime()-begin;
                        h.assertTrue(old==expected,"Reference full column differs");
                    }
                }
            }
        }
        var stats=StructureCoverageService.rawHeightStats();h.assertTrue(stats.hits()>=36,"Repeated contexts did not reuse raw heights");h.assertTrue(stats.columns()<=32768,"Raw height cache exceeded its bound");
        StructureCoverageService.clearFootprints();h.assertTrue(StructureCoverageService.rawHeightStats().columns()==0,"Unload/reload cache cleanup failed");
        System.out.println("STARTUP_HEIGHT_PASS comparisons="+count+" seeds=3 crossInvocationHits="+stats.hits()+" bounded=true cleanup=true");h.succeed();
    }
    @GameTest(batch="startup05",template="empty",timeoutTicks=300)
    public static void buyanPreflightPlanningDoesNotLoadChunksAndSelectionPersists(GameTestHelper h){
        try{
            var w=h.getLevel();var at=new BlockPos(30000,63,30000);int loaded=w.getChunkSource().getLoadedChunksCount();
            var method=org.slavicmyths.buyan.BuyanCityPlan.class.getDeclaredMethod("preflightChunks",ServerLevel.class,org.slavicmyths.buyan.BuyanState.Site.class);method.setAccessible(true);
            var footprint=(List<?>)method.invoke(null,w,new org.slavicmyths.buyan.BuyanState.Site(at.getX(),at.getZ(),org.slavicmyths.buyan.BuyanTerrain.MAX_RADIUS,63));
            h.assertTrue(!footprint.isEmpty()&&footprint.size()<1024,"Invalid Buyan native preflight footprint");
            h.assertTrue(loaded==w.getChunkSource().getLoadedChunksCount(),"Buyan planning synchronously loaded chunks");
            var clazz=Class.forName("org.slavicmyths.buyan.BuyanNaturalSpawn$SearchRecord");var ctor=clazz.getDeclaredConstructor();ctor.setAccessible(true);var record=ctor.newInstance();
            var attempted=clazz.getDeclaredField("attempted");attempted.setAccessible(true);attempted.setBoolean(record,true);
            var pending=clazz.getDeclaredField("pending");pending.setAccessible(true);@SuppressWarnings("unchecked")var selected=(List<Long>)pending.get(record);selected.add(at.asLong());selected.add(at.east(1024).asLong());
            var saved=((net.minecraft.world.level.saveddata.SavedData)record).save(new net.minecraft.nbt.CompoundTag(),w.registryAccess());
            var load=clazz.getDeclaredMethod("load",net.minecraft.nbt.CompoundTag.class,net.minecraft.core.HolderLookup.Provider.class);load.setAccessible(true);var restored=load.invoke(null,saved,w.registryAccess());
            h.assertTrue(attempted.getBoolean(restored)&&pending.get(restored).equals(selected),"Pending ocean selection lost on restart");
            System.out.println("STARTUP_BUYAN_PLAN_PASS chunks="+footprint.size()+" synchronousChunkLoads=0 savedSelectionRoundTrip=true");h.succeed();
        }catch(ReflectiveOperationException e){throw new AssertionError(e);}
    }
    @GameTest(batch="startup02",template="empty",timeoutTicks=200)
    public static void allEntityNamesHaveCanonicalRussianAndEnglish(GameTestHelper h){
        try{
            var ru=JsonParser.parseReader(new java.io.InputStreamReader(Objects.requireNonNull(StartupHeroGameTests.class.getResourceAsStream("/assets/slavicmyths/lang/ru_ru.json")),java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
            var en=JsonParser.parseReader(new java.io.InputStreamReader(Objects.requireNonNull(StartupHeroGameTests.class.getResourceAsStream("/assets/slavicmyths/lang/en_us.json")),java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
            int count=0;var missing=new ArrayList<String>();
            for(var type:BuiltInRegistries.ENTITY_TYPE){
                var id=BuiltInRegistries.ENTITY_TYPE.getKey(type);if(!id.getNamespace().equals("slavicmyths"))continue;
                String key=type.getDescriptionId();if(!ru.has(key)||!en.has(key))missing.add(key);count++;
            }
            h.assertTrue(missing.isEmpty(),"Untranslated actual registry entity names: "+missing);
            for(String id:List.of("ship_captain","polkan")){
                var type=BuiltInRegistries.ENTITY_TYPE.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths",id));
                var boss=type.create(h.getLevel());h.assertTrue(boss instanceof LivingEntity,"Missing boss "+id);
                var p=new ServerPlayer(h.getLevel().getServer(),h.getLevel(),new GameProfile(UUID.randomUUID(),"DeathProbe"),ClientInformation.createDefault());
                p.connection=new ProbeListener(p);var msg=p.damageSources().mobAttack((LivingEntity)boss).getLocalizedDeathMessage(p);
                String serialized=net.minecraft.network.chat.Component.Serializer.toJson(msg,h.getLevel().registryAccess());
                h.assertTrue(serialized.contains("entity.slavicmyths."+id),"Death message lost translatable boss name: "+serialized);
                p.discard();
            }
            System.out.println("STARTUP_LOCALIZATION_PASS registeredEntities="+count+" captainPolkanDeathComponents=true");h.succeed();
        }catch(RuntimeException e){throw new AssertionError(e);}
    }
    @GameTest(batch="startup03",template="empty",timeoutTicks=200)
    public static void preparedShipPalettePreservesEveryBlock(GameTestHelper h){
        var cached=org.slavicmyths.marine.cursedship.CursedShipHull.preparedPalette();var config=org.slavicmyths.marine.cursedship.CursedShipHull.configuration();
        var previous=org.slavicmyths.marine.cursedship.CursedShipHull.decorate(config,org.slavicmyths.ships.ShipModularBlockHull.localMotionPalette(config,new net.minecraft.nbt.ListTag()));
        h.assertTrue(cached.equals(previous),"Cached ship geometry differs from previous generation");
        boolean immutable=false;try{cached.clear();}catch(UnsupportedOperationException expected){immutable=true;}
        h.assertTrue(immutable,"Shared ship blueprint is mutable");
        System.out.println("STARTUP_SHIP_PALETTE_PASS blocks="+cached.size()+" exactGeometryParity=true immutable=true");h.succeed();
    }
    private static final class ProbeConnection extends Connection {
        private final io.netty.channel.embedded.EmbeddedChannel channel=new io.netty.channel.embedded.EmbeddedChannel();
        ProbeConnection(){super(PacketFlow.SERVERBOUND);}
        @Override public io.netty.channel.Channel channel(){return channel;}
    }
    private static final class ProbeListener extends ServerGamePacketListenerImpl {
        ProbeListener(ServerPlayer p){super(p.getServer(),new ProbeConnection(),p,CommonListenerCookie.createInitial(p.getGameProfile(),false));}
        @Override public void send(Packet<?> p){}
        @Override public void send(Packet<?> p,PacketSendListener listener){}
    }
    @GameTest(batch="startup04",template="empty",timeoutTicks=1200)
    public static void shipPreparesAtDistanceAndReleasesTickets(GameTestHelper h){
        var w=h.getLevel();var at=new BlockPos(20000,62,20000);var forced=new ArrayList<ChunkPos>();
        for(int x=(at.getX()-64)>>4;x<=(at.getX()+336)>>4;x++)for(int z=(at.getZ()-96)>>4;z<=(at.getZ()+96)>>4;z++){
            var c=new ChunkPos(x,z);w.setChunkForced(x,z,true);w.getChunk(x,z);forced.add(c);
        }
        for(int x=-60;x<=60;x++)for(int z=-90;z<=90;z++)for(int y=-8;y<=0;y++)w.setBlock(at.offset(x,y,z),Blocks.WATER.defaultBlockState(),2);
        var p=new ServerPlayer(w.getServer(),w,new GameProfile(UUID.randomUUID(),"ShipAhead"),ClientInformation.createDefault());
        p.connection=new ProbeListener(p);p.setGameMode(GameType.CREATIVE);p.setNoGravity(true);p.moveTo(at.getX()+320.5,65,at.getZ()+.5);w.addNewPlayer(p);
        final Object[] job={null};final org.slavicmyths.ships.FirstShipEntity[] result={null};
        h.startSequence().thenWaitUntil(()->{for(var c:forced)h.assertTrue(w.areEntitiesLoaded(c.toLong()),"Ship fixture storage not ready");})
        .thenExecute(()->{
            try{
                var clazz=Class.forName("org.slavicmyths.marine.cursedship.CursedShipEncounter$Preparation");var ctor=clazz.getDeclaredConstructor(ServerLevel.class,BlockPos.class,int.class);ctor.setAccessible(true);job[0]=ctor.newInstance(w,at,0);
            }catch(ReflectiveOperationException e){throw new AssertionError(e);}
        }).thenWaitUntil(()->{
            try{
                var clazz=job[0].getClass();var step=clazz.getDeclaredMethod("step");step.setAccessible(true);step.invoke(job[0]);
                var field=clazz.getDeclaredField("ship");field.setAccessible(true);result[0]=(org.slavicmyths.ships.FirstShipEntity)field.get(job[0]);
                h.assertTrue(result[0]!=null,"Advance ship has not been created");
            }catch(ReflectiveOperationException e){throw new AssertionError(e);}
        }).thenExecute(()->{
            var ship=result[0];h.assertTrue(p.distanceTo(ship)>256,"Ship prepared too close");
            h.assertTrue(org.slavicmyths.marine.cursedship.crew.CursedCrewSpawner.count(w,ship)==12,"Full crew missing");
            var pilot=new org.slavicmyths.marine.cursedship.CursedShipPilot();
            for(int age:new int[]{0,20,100,200}){ship.tickCount=age;h.assertTrue(pilot.keepAlive(w,ship),"Distant prepared ship vanished before approach");}
            p.moveTo(ship.getX()+90,ship.getY(),ship.getZ());ship.tickCount=220;h.assertTrue(pilot.keepAlive(w,ship),"Approach lost ship");
            try{
                var close=job[0].getClass().getDeclaredMethod("step");close.setAccessible(true);close.invoke(job[0]);
                var chunks=job[0].getClass().getDeclaredField("chunks");chunks.setAccessible(true);var held=org.slavicmyths.worldgen.SiteChunks.class.getDeclaredField("held");held.setAccessible(true);
                h.assertTrue(((Set<?>)held.get(chunks.get(job[0]))).isEmpty(),"Preparation tickets not released after approach");
            }catch(ReflectiveOperationException e){throw new AssertionError(e);}
            p.moveTo(at.getX()+320.5,65,at.getZ()+.5);for(int age:new int[]{240,260,280,300}){ship.tickCount=age;h.assertTrue(pilot.keepAlive(w,ship),"Departure grace cut short");}
            ship.tickCount=320;h.assertTrue(!pilot.keepAlive(w,ship),"Departure grace no longer expires");
            org.slavicmyths.marine.cursedship.boss.HelmsmenEncounter.abort(w,ship);ship.discard();p.discard();for(var c:forced)w.setChunkForced(c.x,c.z,false);
            System.out.println("STARTUP_SHIP_PREPARATION_PASS distance=320 fullCrew=12 earlyGrace=true departureGrace=true ticketsReleased=true");
        }).thenSucceed();
    }
}
