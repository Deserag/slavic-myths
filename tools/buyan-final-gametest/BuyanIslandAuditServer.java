package org.slavicmyths.buyan;

import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.content.accessories.marine.MarineAccessories;
import org.slavicmyths.village.VillageRoles;

/** Opt-in normal-world integration run, using the unmodified island construction pipeline. */
@EventBusSubscriber(modid="slavicmyths")
public final class BuyanIslandAuditServer {
    private static final List<String> passed=new ArrayList<>();
    private static int candidate, stage, wait;
    private static long started=System.nanoTime(), tickStart, samples, nanos, maximum;
    private static int cx,cz;
    private static BlockPos bedReturn,anchorReturn;
    private static ServerPlayer player;
    private static final List<ServerPlayer> clients=new ArrayList<>(),travelers=new ArrayList<>();
    private static boolean done;
    private static volatile String checkpoint="startup";
    private static boolean enabled(){return Boolean.getBoolean("buyan.islandAudit")||Boolean.getBoolean("buyan.islandReload");}
    @SubscribeEvent public static void pre(ServerTickEvent.Pre e){if(enabled())tickStart=System.nanoTime();}
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        if(!enabled()||done)return;
        var server=e.getServer();var world=server.overworld();
        long elapsed=System.nanoTime()-tickStart;samples++;nanos+=elapsed;maximum=Math.max(maximum,elapsed);
        try {
            if(Boolean.getBoolean("buyan.islandReload")){reload(server);return;}
            if(System.nanoTime()-started>35L*60*1_000_000_000L)throw new AssertionError("Normal-world audit exceeded 35 minutes");
            for(var client:clients)if(!client.isRemoved())client.doTick();
            if(stage==0){
                server.tickRateManager().setTickRate(200F);
                var automatic=BuyanState.get(world);
                if(!automatic.active&&!automatic.completedSites().isEmpty()){
                    var existing=automatic.completedSites().getFirst();cx=existing.x();cz=existing.z();need(true,"native approved ocean preset completed island before player login");stage=1;return;
                }
                if(automatic.active){cx=automatic.centerX;cz=automatic.centerZ;need(true,"native natural Buyan generation reserved");stage=1;return;}
                for(int trial=0;trial<8;trial++){
                    int i=candidate++;int x=(i%64-32)*512,z=(i/64-32)*512;
                    if(i>=4096)throw new AssertionError("No valid full ocean footprint found among 4096 deterministic candidates");
                    if(!BuyanOceanSite.suitable(world,x,z))continue;
                    cx=x;cz=z;
                    need(BuyanGenerator.generate(server.createCommandSourceStack().withPosition(new Vec3(cx,100,cz)))==1,"native full-island generation accepted");
                    stage=1;break;
                }
            }else if(stage==1){
                var terrain=BuyanState.get(world);var nature=BuyanNatureState.get(world);
                if(terrain.paused||nature.paused)throw new AssertionError("Island generator paused: "+terrain.lastError+" / "+nature.lastError);
                if(server.getTickCount()%1200==0)LogUtils.getLogger().info("BUYAN_ISLAND_AUDIT progress terrain={}:{} nature={}:{} averageMs={}",terrain.chunkIndex,terrain.columnIndex,nature.chunkIndex,nature.columnIndex,nanos/(double)samples/1e6);
                if(terrain.active||nature.active||terrain.completedSites().isEmpty())return;
                var site=terrain.completedSites().getFirst();
                if(!nature.finishedAt(site))return;
                need(BuyanCityPlan.savedLayout(world,site)!=null,"native generation includes city masterplan");
                need(BuyanCityHousing.hasBuilt(world,site)&&BuyanTerem.hasBuilt(world,site),"native city, housing and prince palace built");
                player=player(world,Vec3.atBottomCenterOf(BuyanTerem.princeHome(world,site)).add(3,0,0),"BuyanIslandQA");stage=2;
            }else if(stage==2){
                var princes=world.getEntitiesOfClass(Villager.class,new AABB(cx-400,-64,cz-400,cx+400,320,cz+400),v->"knyaz".equals(v.getData(VillageRoles.BUYAN_ROLE)));
                if(princes.isEmpty()){if(++wait>2000)throw new AssertionError("Generated city did not produce its real prince");return;}
                need(princes.size()==1,"exactly one genuine generated prince");
                Thread watchdog=new Thread(()->{
                    try{Thread.sleep(180_000);}catch(InterruptedException ignored){return;}
                    if(done||stage!=2)return;
                    StringBuilder dump=new StringBuilder("Isolated Buyan audit stalled at "+checkpoint+"\n");
                    Thread.getAllStackTraces().forEach((thread,stack)->{dump.append("\n").append(thread.getName()).append(" ").append(thread.getState()).append("\n");for(var frame:stack)dump.append("  ").append(frame).append("\n");});
                    try{Files.writeString(Path.of("island-thread-dump.txt"),dump);}catch(Exception ignored){}
                    System.err.println(dump);System.exit(2);
                },"Buyan isolated scenario watchdog");watchdog.setDaemon(true);watchdog.start();
                audit(world,princes.getFirst(),BuyanState.get(world).completedSites().getFirst());
                stage=3;wait=0;
            }else if(stage==3){
                wait++;
                var site=BuyanState.get(world).completedSites().getFirst();var layout=BuyanCityPlan.savedLayout(world,site);
                if(wait==30)for(var traveler:travelers)traveler.teleportTo(world,layout.centerX()+.5,layout.centerY()+2,layout.centerZ()+.5,java.util.Set.of(),0,0);
                if(wait==33){
                    for(int i=0;i<travelers.size();i++){
                        var traveler=travelers.get(i);var target=i==2?server.getLevel(net.minecraft.world.level.Level.NETHER):world;
                        var spawn=i==0?world.getSharedSpawnPos():i==1?bedReturn:anchorReturn;
                        need(traveler.serverLevel()==target&&Math.hypot(traveler.getX()-spawn.getX(),traveler.getZ()-spawn.getZ())<(i==0?32:5),"physical gate returns traveler to "+(i==0?"world spawn":i==1?"bed":"charged anchor"));
                        need(target.noCollision(traveler)&&!target.containsAnyLiquid(traveler.getBoundingBox())&&traveler.fallDistance==0,"physical gate return safe "+traveler.getScoreboardName());
                    }
                    need(server.getLevel(net.minecraft.world.level.Level.NETHER).getBlockState(anchorReturn).getValue(net.minecraft.world.level.block.RespawnAnchorBlock.CHARGE)==4,"physical gate preserves all anchor charges");
                    player.getAdvancements().save();
                    net.minecraft.nbt.NbtIo.writeCompressed(player.saveWithoutId(new net.minecraft.nbt.CompoundTag()),Path.of("claimant-player.nbt"));
                    Files.writeString(Path.of("claimant-stone-ready.txt"),Long.toString(org.slavicmyths.rpg.PathData.data(player).getLong("BuyanReturnStoneReady")));
                    finish(server,null);
                }
            }
        }catch(Throwable failure){LogUtils.getLogger().error("BUYAN_ISLAND_AUDIT failed",failure);finish(server,failure.toString());}
    }
    private static void need(boolean value,String name){if(!value)throw new AssertionError(name);passed.add(name);LogUtils.getLogger().info("BUYAN_ISLAND_AUDIT PASS {}",name);}
    private static ServerPlayer player(ServerLevel world,Vec3 position,String name){
        var p=new ServerPlayer(world.getServer(),world,new GameProfile(UUID.randomUUID(),name),ClientInformation.createDefault());
        p.connection=new BuyanSupportGameTests.Listener(p);p.setGameMode(GameType.SURVIVAL);p.setNoGravity(true);p.moveTo(position);world.addNewPlayer(p);clients.add(p);return p;
    }
    @SuppressWarnings("unchecked") private static List<Item> tokens()throws Exception{
        var m=BuyanGateTravel.class.getDeclaredMethod("trophies");m.setAccessible(true);return (List<Item>)m.invoke(null);
    }
    private static void inventory(ServerPlayer p,List<Item> tokens,int missing,int count){p.getInventory().clearContent();for(int i=0;i<tokens.size();i++)if(i!=missing)p.getInventory().setItem(i,new ItemStack(tokens.get(i),count));}
    private static int count(ServerPlayer p,Item item){int n=0;for(int i=0;i<p.getInventory().getContainerSize();i++)if(p.getInventory().getItem(i).is(item))n+=p.getInventory().getItem(i).getCount();return n;}
    private static void audit(ServerLevel world,Villager prince,BuyanState.Site site)throws Exception{
        var p=player;var all=tokens();p.teleportTo(prince.getX()+2,prince.getY(),prince.getZ());
        var interact=new PlayerInteractEvent.EntityInteract(p,InteractionHand.MAIN_HAND,prince);NeoForge.EVENT_BUS.post(interact);
        need(interact.isCanceled(),"survival prince interaction routes to quest");
        p.setShiftKeyDown(true);p.interactOn(prince,InteractionHand.MAIN_HAND);
        need(!prince.getOffers().isEmpty(),"Shift interaction preserves native trading offers");
        need(p.containerMenu instanceof net.minecraft.world.inventory.MerchantMenu&&p.isShiftKeyDown(),"Shift interaction opens actual native merchant menu and preserves sneak");p.closeContainer();p.setShiftKeyDown(false);
        inventory(p,all,-1,2);p.teleportTo(prince.getX()+20,prince.getY(),prince.getZ());
        need(BuyanGateTemple.submitOrders(p.createCommandSourceStack())==0,"hand-in far from genuine prince refused");
        var nether=p.server.getLevel(net.minecraft.world.level.Level.NETHER);p.teleportTo(nether,prince.getX(),80,prince.getZ(),java.util.Set.of(),0,0);
        need(BuyanGateTemple.submitOrders(p.createCommandSourceStack())==0,"hand-in from actual Nether refused");
        for(Item item:all)need(count(p,item)==2,"remote refusal preserves "+item);
        p.teleportTo(world,prince.getX()+2,prince.getY(),prince.getZ(),java.util.Set.of(),0,0);
        for(int absent=0;absent<9;absent++){
            inventory(p,all,absent,2);need(BuyanGateTemple.submitOrders(p.createCommandSourceStack())==0&&!BuyanGateTemple.isBuilt(world,site),"missing trophy "+absent+" refuses before construction");
            for(int i=0;i<9;i++)if(i!=absent)need(count(p,all.get(i))==2,"missing "+absent+" preserves token "+i);
        }
        p.getInventory().clearContent();p.getInventory().setItem(0,new ItemStack(all.getFirst(),9));need(BuyanGateTemple.submitOrders(p.createCommandSourceStack())==0&&count(p,all.getFirst())==9,"nine identical trophies refuse unchanged");
        inventory(p,all,-1,2);for(int i=9;i<36;i++)p.getInventory().setItem(i,new ItemStack(Items.COBBLESTONE,64));
        need(BuyanGateTemple.submitOrders(p.createCommandSourceStack())==0&&!BuyanGateTemple.isBuilt(world,site),"full inventory refuses before construction");
        var layout=BuyanCityPlan.savedLayout(world,site);var origin=new BlockPos(layout.centerX(),layout.centerY(),layout.centerZ());var obstacle=origin.above(12);
        need(world.getBlockState(obstacle).isAir(),"genuine construction interior initially empty");world.setBlock(obstacle,Blocks.CHEST.defaultBlockState(),2);inventory(p,all,-1,2);
        need(BuyanGateTemple.submitOrders(p.createCommandSourceStack())==0&&!BuyanGateTemple.isBuilt(world,site)&&world.getBlockState(obstacle).is(Blocks.CHEST),"occupied genuine site refuses without temple");
        for(Item item:all)need(count(p,item)==2,"occupied site preserves "+item);world.setBlock(obstacle,Blocks.AIR.defaultBlockState(),2);
        for(var entity:world.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,new AABB(origin).inflate(18)))if(entity!=prince&&entity!=p)entity.teleportTo(origin.getX()+22,origin.getY()+2,origin.getZ()+22);
        inventory(p,all,-1,2);for(int i=9;i<36;i++)p.getInventory().setItem(i,new ItemStack(Items.COBBLESTONE,64));for(int i=0;i<3;i++)p.getInventory().setItem(i,new ItemStack(all.get(i)));
        need(BuyanGateTemple.submitOrders(p.createCommandSourceStack())==1&&BuyanGateTemple.isBuilt(world,site),"genuine prince hand-in builds temple using three freed token slots");
        for(int i=0;i<9;i++)need(count(p,all.get(i))==(i<3?0:1),"successful hand-in consumes exactly one "+all.get(i));
        var achievement=p.server.getAdvancements().get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths","buyan_marine_master"));
        need(achievement!=null&&p.getAdvancements().getOrStartProgress(achievement).isDone(),"marine master achievement awarded by actual hand-in");
        for(Item item:List.of(ModItems.BUYAN_RETURN_STONE.get(),MarineAccessories.SEA_LORD_CROWN.get(),ModItems.SEVEN_SEAS_STAFF.get()))need(count(p,item)==1,"personal reward exactly once "+item);
        need(BuyanGateTemple.submitOrders(p.createCommandSourceStack())==0,"repeat personal claim refused");
        var second=player(world,prince.position().add(2,0,1),"BuyanSecondQA");inventory(second,all,-1,2);
        need(BuyanGateTemple.submitOrders(second.createCommandSourceStack())==1,"second player claims existing shared temple");
        for(var entry:BuyanGateTemple.blueprint().entrySet())if(!world.getBlockState(origin.offset(entry.getKey())).equals(entry.getValue()))throw new AssertionError("Second claim modified temple "+entry.getKey());
        need(BuyanGateTravel.claimed(p)&&BuyanGateTravel.claimed(second),"claims recorded independently by UUID");second.discard();
        var legacy=player(world,prince.position().add(2,0,2),"BuyanLegacyQA");inventory(legacy,all,-1,2);legacy.getInventory().setItem(10,new ItemStack(ModItems.BUYAN_RETURN_STONE.get()));
        var stateClass=java.util.Arrays.stream(BuyanGateTravel.class.getDeclaredClasses()).filter(c->c.getSimpleName().equals("State")).findFirst().orElseThrow();
        var get=stateClass.getDeclaredMethod("get",ServerLevel.class);get.setAccessible(true);var state=get.invoke(null,world);var claims=stateClass.getDeclaredField("claims");claims.setAccessible(true);
        ((net.minecraft.nbt.CompoundTag)claims.get(state)).putBoolean(legacy.getUUID()+":0",true);
        need(BuyanGateTemple.submitOrders(legacy.createCommandSourceStack())==1,"legacy placeholder claim format accepts final quest");
        need(count(legacy,ModItems.BUYAN_RETURN_STONE.get())==1&&count(legacy,MarineAccessories.SEA_LORD_CROWN.get())==1&&count(legacy,ModItems.SEVEN_SEAS_STAFF.get())==1,"legacy player gains only missing new rewards");legacy.discard();
        var keep=world.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_KEEPINVENTORY);boolean previous=keep.get();keep.set(true,p.server);
        // The embedded connection must acknowledge completed dimension changes,
        // just as handleAcceptTeleportPacket does for a live client.
        p.hasChangedDimension();
        for(int i=0;i<p.getInventory().getContainerSize();i++)if(p.getInventory().getItem(i).is(ModItems.BUYAN_RETURN_STONE.get())){
            var held=p.getMainHandItem();p.setItemInHand(InteractionHand.MAIN_HAND,p.getInventory().getItem(i));p.getInventory().setItem(i,held);break;
        }
        p.teleportTo(site.x()+1000,100,site.z()+1000);
        long stoneReady=world.getGameTime()+600;
        need(p.getMainHandItem().getItem().use(world,p,InteractionHand.MAIN_HAND).getResult().consumesAction(),"claimant uses actual earned return stone before death");
        need(org.slavicmyths.rpg.PathData.data(p).getLong("BuyanReturnStoneReady")==stoneReady,"actual stone starts exactly 600 ticks cooldown");
        checkpoint="native claimant death";p.hasChangedDimension();p.hurt(p.damageSources().genericKill(),Float.MAX_VALUE);need(!p.isAlive(),"quest claimant dies through native damage");
        checkpoint="PlayerList.respawn";
        var respawned=p.server.getPlayerList().respawn(p,false,net.minecraft.world.entity.Entity.RemovalReason.KILLED);keep.set(previous,p.server);player=respawned;clients.add(respawned);
        need(respawned.getUUID().equals(p.getUUID())&&BuyanGateTravel.claimed(respawned),"actual PlayerList respawn preserves personal quest completion");
        need(org.slavicmyths.rpg.PathData.data(respawned).getLong("BuyanReturnStoneReady")==stoneReady,"actual earned stone deadline survives PlayerList respawn");
        need(respawned.getMainHandItem().getItem().use(respawned.serverLevel(),respawned,InteractionHand.MAIN_HAND).getResult()==net.minecraft.world.InteractionResult.FAIL,"actual death and respawn cannot bypass earned stone cooldown");
        for(int i=0;i<3;i++)respawned.getInventory().setItem(33+i,new ItemStack(all.get(i),2));respawned.teleportTo(world,prince.getX()+2,prince.getY(),prince.getZ(),java.util.Set.of(),0,0);
        need(BuyanGateTemple.submitOrders(respawned.createCommandSourceStack())==0,"actual respawn cannot claim rewards again with nine trophies");
        for(Item item:List.of(ModItems.BUYAN_RETURN_STONE.get(),MarineAccessories.SEA_LORD_CROWN.get(),ModItems.SEVEN_SEAS_STAFF.get()))need(count(respawned,item)==1,"actual respawn does not duplicate reward "+item);
        var dimensions=java.util.List.of(net.minecraft.world.level.Level.OVERWORLD,net.minecraft.world.level.Level.NETHER,net.minecraft.world.level.Level.END);
        for(int i=0;i<dimensions.size();i++){
            checkpoint="traveler "+i+" dimension "+dimensions.get(i).location();
            var traveler=player(world,new Vec3(site.x()+1000,100,site.z()+1000),"BuyanTripQA"+i);var source=p.server.getLevel(dimensions.get(i));
            need(source!=null,"native travel source dimension exists "+dimensions.get(i).location());traveler.teleportTo(source,site.x()+1000,100,site.z()+1000,java.util.Set.of(),0,0);
            traveler.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(ModItems.BUYAN_RETURN_STONE.get()));
            var result=traveler.getMainHandItem().getItem().use(source,traveler,InteractionHand.MAIN_HAND);
            need(result.getResult().consumesAction()&&traveler.serverLevel()==world&&traveler.blockPosition().distSqr(origin.offset(0,1,10))<4,"stone reaches built Buyan from "+dimensions.get(i).location());
            need(world.noCollision(traveler)&&!world.containsAnyLiquid(traveler.getBoundingBox())&&traveler.fallDistance==0,"stone arrival safe from "+dimensions.get(i).location());
            if(i==1){
                bedReturn=new BlockPos(site.x()+1000,101,site.z()+1000);
                for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++)world.setBlock(bedReturn.offset(x,-1,z),Blocks.STONE.defaultBlockState(),2);
                var foot=Blocks.RED_BED.defaultBlockState().setValue(net.minecraft.world.level.block.BedBlock.FACING,net.minecraft.core.Direction.SOUTH);
                world.setBlock(bedReturn,foot,2);world.setBlock(bedReturn.south(),foot.setValue(net.minecraft.world.level.block.BedBlock.PART,net.minecraft.world.level.block.state.properties.BedPart.HEAD),2);
                traveler.setRespawnPosition(net.minecraft.world.level.Level.OVERWORLD,bedReturn.south(),0,false,false);
            }else if(i==2){
                anchorReturn=new BlockPos(site.x()+1100,80,site.z()+1100);var target=p.server.getLevel(net.minecraft.world.level.Level.NETHER);
                for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++)for(int y=-1;y<5;y++)target.setBlock(anchorReturn.offset(x,y,z),(y==-1?Blocks.STONE:Blocks.AIR).defaultBlockState(),2);
                target.setBlock(anchorReturn,Blocks.RESPAWN_ANCHOR.defaultBlockState().setValue(net.minecraft.world.level.block.RespawnAnchorBlock.CHARGE,4),2);traveler.setRespawnPosition(net.minecraft.world.level.Level.NETHER,anchorReturn,0,false,false);
            }
            travelers.add(traveler);
        }
    }
    private static void reload(MinecraftServer server)throws Exception{
        var world=server.overworld();var sites=BuyanState.get(world).completedSites();need(sites.size()==1,"restart retains single completed island");var site=sites.getFirst();
        need(BuyanGateTemple.isBuilt(world,site),"restart retains shared temple completion");var layout=BuyanCityPlan.savedLayout(world,site);var origin=new BlockPos(layout.centerX(),layout.centerY(),layout.centerZ());
        for(var e:BuyanGateTemple.blueprint().entrySet())if(!world.getBlockState(origin.offset(e.getKey())).equals(e.getValue()))throw new AssertionError("Restart changed temple "+e.getKey());
        need(true,"restart retains every native temple block");var tag=net.minecraft.nbt.NbtIo.readCompressed(Path.of("claimant-player.nbt"),net.minecraft.nbt.NbtAccounter.unlimitedHeap());
        var p=new ServerPlayer(server,world,new GameProfile(tag.getUUID("UUID"),"BuyanIslandQA"),ClientInformation.createDefault());p.connection=new BuyanSupportGameTests.Listener(p);p.load(tag);p.setGameMode(GameType.SURVIVAL);world.addNewPlayer(p);
        need(BuyanGateTravel.claimed(p)&&!BuyanGateTravel.canClaim(p),"native player reload after real restart retains personal claim");
        long stoneReady=Long.parseLong(Files.readString(Path.of("claimant-stone-ready.txt")));
        need(org.slavicmyths.rpg.PathData.data(p).getLong("BuyanReturnStoneReady")==stoneReady&&stoneReady>world.getGameTime(),"restart retains unexpired actual earned stone deadline");
        need(p.getMainHandItem().getItem().use(world,p,InteractionHand.MAIN_HAND).getResult()==net.minecraft.world.InteractionResult.FAIL,"actual restart cannot bypass earned stone cooldown");
        for(Item item:List.of(ModItems.BUYAN_RETURN_STONE.get(),MarineAccessories.SEA_LORD_CROWN.get(),ModItems.SEVEN_SEAS_STAFF.get()))need(count(p,item)==1,"restart retains one personal reward "+item);
        var achievement=server.getAdvancements().get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths","buyan_marine_master"));need(achievement!=null&&p.getAdvancements().getOrStartProgress(achievement).isDone(),"restart retains marine master advancement");p.discard();finish(server,null);
    }
    private static void finish(MinecraftServer server,String error){
        done=true;
        try{
            var json=new com.google.gson.JsonObject();json.addProperty("passed",error==null);json.addProperty("checks",passed.size());json.addProperty("failure",error);json.addProperty("x",cx);json.addProperty("z",cz);json.addProperty("tickSamples",samples);json.addProperty("meanTickMs",nanos/(double)Math.max(1,samples)/1e6);json.addProperty("maxTickMs",maximum/1e6);var a=new com.google.gson.JsonArray();passed.forEach(a::add);json.add("passedChecks",a);
            Path out=Path.of(Boolean.getBoolean("buyan.islandReload")?"island-reload-result.json":"island-audit-result.json");Files.writeString(out,new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(json));
        }catch(Exception failure){LogUtils.getLogger().error("Cannot save island audit result",failure);}
        server.halt(false);
    }
}
