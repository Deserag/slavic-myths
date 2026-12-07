package org.slavicmyths.verify;

import java.nio.file.*;
import java.net.InetAddress;
import net.minecraft.client.*;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.multiplayer.*;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.phys.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.slavicmyths.ships.*;

/** Actual independent clients, native menu clicks and loopback TCP; test source only. */
@EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT)
public final class ShipTwoClientProbe {
    private static final String ROLE=System.getProperty("shipqa.role","");
    private static final Path OUT=Path.of(System.getProperty("shipqa.output","work/two-client-results"));
    private static final int PORT=25773;
    private static final boolean VOYAGE=Boolean.getBoolean("shipqa.voyage");
    private static int caseIndex=Integer.getInteger("shipqa.startClass",0),flightTicks;
    private static volatile int flightStage;
    private static volatile boolean voyageTask, boardingTask;
    private static double maximumCrewHeightError;
    private static int crewSamples,exitTicks;
    private static String fileName(String name){return VOYAGE&&!name.equals("listening")&&!name.equals("host-result")&&!name.equals("guest-result")?caseIndex+"-"+name:name;}
    private static boolean setup,ready,done,clicked;
    private static int ticks,age,movingMenuFrames;
    private static long start;
    private static volatile FirstShipEntity vessel;
    private static BlockPos chest,barrel;
    private static BlockPos bed;
    private static boolean marker(String name){return Files.exists(OUT.resolve(fileName(name)+".txt"));}
    private static void mark(String name,String value){try{Files.createDirectories(OUT);var target=OUT.resolve(fileName(name)+".txt");var pending=OUT.resolve(fileName(name)+".tmp");Files.writeString(pending,value);Files.move(pending,target,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}catch(Exception e){throw new IllegalStateException(e);}}
    private static void settle(Minecraft mc){mc.options.keyUp.setDown(false);mc.options.keyJump.setDown(false);mc.options.keySprint.setDown(false);done=true;exitTicks=200;}
    private static void fail(Minecraft mc,Throwable e){if(done)return;e.printStackTrace();mark(ROLE+"-result","FAIL "+e);settle(mc);}
    private static void finish(Minecraft mc){mark(ROLE+"-result",(VOYAGE?(Integer.getInteger("shipqa.startClass",0)==3?"PASS voyage IV; ":"PASS four-class voyage I-IV; "):"PASS ")+"two real clients; shared 54-slot chest synchronized 15-to-0; guest inventory 15 diamonds; moving chest and distinct barrel GUI with 7 emeralds");settle(mc);}
    private static int diamonds(ChestMenu menu){int count=0;for(int i=0;i<menu.getContainer().getContainerSize();i++)if(menu.getContainer().getItem(i).is(Items.DIAMOND))count+=menu.getContainer().getItem(i).getCount();return count;}
    private static void aim(Minecraft mc,FirstShipEntity ship,BlockPos local){
        var point=FirstShipHull.toWorld(local.getX()+.5D,local.getZ()+.5D,ship.getX()-.5D,ship.getZ()-.5D,ship.shipYaw());
        var delta=new Vec3(point.x(),ship.getY()+local.getY()+.5D,point.z()).subtract(mc.player.getEyePosition());
        mc.player.setYRot((float)Math.toDegrees(Math.atan2(-delta.x,delta.z)));mc.player.setXRot((float)-Math.toDegrees(Math.atan2(delta.y,Math.hypot(delta.x,delta.z))));
    }
    private static FirstShipEntity visible(Minecraft mc){
        try{var id=java.util.UUID.fromString(Files.readString(OUT.resolve(fileName("vessel-uuid")+".txt")));return mc.level.getEntitiesOfClass(FirstShipEntity.class,mc.player.getBoundingBox().inflate(100)).stream().filter(s->s.getUUID().equals(id)&&s.modularConfiguration()!=null).findFirst().orElse(null);}catch(java.io.IOException e){return null;}
    }
    private static void makeWorld(Minecraft mc){
        var server=mc.getSingleplayerServer();var uuid=mc.player.getUUID();
        server.execute(()->{try{
            var p=server.getPlayerList().getPlayer(uuid);var level=p.serverLevel();p.stopRiding();p.setGameMode(GameType.CREATIVE);p.getInventory().clearContent();p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NIGHT_VISION,12000,0,false,false));level.setDayTime(6000);
            var config=ShipBuildConfiguration.initial(VOYAGE?ShipSectionPlan.ShipClass.values()[caseIndex]:ShipSectionPlan.ShipClass.valueOf(System.getProperty("shipqa.class","MEDIUM")));var anchor=new BlockPos(2048+caseIndex*420,100,2048);
            if(VOYAGE){var marks=new java.util.ArrayList<ShipSailAppearance.Mark>();for(int i=0;i<16;i++)marks.add(new ShipSailAppearance.Mark(i%2==0?"slavicmyths:sail_sun":"slavicmyths:sail_moon",i));config=config.withSails(new ShipSailAppearance(11,0,marks));}
            ListTag cargo=null;int floor=(int)ShipDeckContact.height(config,0);
            for(int x=-4;x<=4&&cargo==null;x++)for(int z=-7;z<=7&&cargo==null;z++){
                var cell=new BlockPos(x,floor,z);var one=ShipModularBlockHull.withAddedMovingCargo(level,config,new ListTag(),cell,Blocks.CHEST.defaultBlockState());if(one==null)continue;
                var two=ShipModularBlockHull.withAddedMovingCargo(level,config,one,cell.east(),Blocks.CHEST.defaultBlockState());
                if(two!=null&&ShipModularBlockHull.movingCargoCell(config,cell.north(2))&&ShipModularBlockHull.movingCargoCell(config,cell.north(2).east())
                    &&!ShipModularBlockHull.localPalette(config).containsKey(cell.north(2).above())&&!ShipModularBlockHull.localPalette(config).containsKey(cell.north(2).east().above())){cargo=two;chest=cell;}
            }
            if(cargo==null)throw new AssertionError("No chest and standing cells");
            ListTag withBarrel=null;
            for(var cell:new BlockPos[]{chest.south(2),chest.west(2),chest.east(3),chest.south()}){
                withBarrel=ShipModularBlockHull.withAddedMovingCargo(level,config,cargo,cell,Blocks.BARREL.defaultBlockState());if(withBarrel!=null){barrel=cell;break;}
            }
            if(withBarrel==null)throw new AssertionError("No nearby second container");cargo=withBarrel;
            var emeralds=NonNullList.withSize(27,ItemStack.EMPTY);emeralds.set(0,new ItemStack(Items.EMERALD,7));ContainerHelper.saveAllItems(cargo.getCompound(2).getCompound("BlockEntity"),emeralds,level.registryAccess());
            var contents=NonNullList.withSize(27,ItemStack.EMPTY);contents.set(0,new ItemStack(Items.DIAMOND,15));ContainerHelper.saveAllItems(cargo.getCompound(0).getCompound("BlockEntity"),contents,level.registryAccess());
            if(Boolean.getBoolean("shipqa.voyage")){
                for(var state:new net.minecraft.world.level.block.state.BlockState[]{Blocks.RED_BED.defaultBlockState(),org.slavicmyths.infernalfurnace.InfernalFurnace.BLOCK.get().defaultBlockState()}){
                    ListTag added=null;
                    for(int y=1;y<24&&added==null;y++)for(int x=-config.width()/2;x<=config.width()/2&&added==null;x++)for(int z=-config.length()/2;z<=config.length()/2&&added==null;z++){
                        if(y<=floor+1&&x>=chest.getX()&&x<=chest.getX()+1&&(z==chest.getZ()-2||state.is(Blocks.RED_BED)&&z-1==chest.getZ()-2))continue;
                        added=ShipModularBlockHull.withAddedMovingCargo(level,config,cargo,new BlockPos(x,y,z),state);if(added!=null&&state.is(Blocks.RED_BED))bed=new BlockPos(x,y,z);
                    }
                    if(added==null)throw new AssertionError("Cannot install voyage fixture "+state);cargo=added;
                }
                var fuel=NonNullList.withSize(3,ItemStack.EMPTY);fuel.set(1,new ItemStack(org.slavicmyths.infernalfurnace.InfernalFurnace.COAL.get(),8));ContainerHelper.saveAllItems(cargo.getCompound(cargo.size()-1).getCompound("BlockEntity"),fuel,level.registryAccess());
            }
            int reach=Boolean.getBoolean("shipqa.voyage")?160:28;
            for(int x=-config.width()/2-24;x<=config.width()/2+24;x++)for(int z=-reach;z<=reach;z++){level.setBlock(anchor.offset(x,-1,z),Blocks.WATER.defaultBlockState(),2);level.setBlock(anchor.offset(x,0,z),Blocks.WATER.defaultBlockState(),2);}
            if(!ShipModularBlockHull.place(level,anchor,0,config,cargo))throw new AssertionError("Hull placement failed");
            var kit=ShipyardModular.build(p,config);vessel=RaftContent.FIRST_SHIP.get().create(level);vessel.initializeNativeHull(anchor,0);vessel.enableSmoothMotion();if(!vessel.loadPacked(kit)||!level.addFreshEntity(vessel))throw new AssertionError("Vessel init failed");
            mark("vessel-uuid",vessel.getUUID().toString());
            p.teleportTo(anchor.getX()+chest.getX()+.5D,anchor.getY()+floor,anchor.getZ()+chest.getZ()-1.5D);p.connection.teleport(p.getX(),p.getY(),p.getZ(),0,30);
            mark("chest",chest.getX()+","+chest.getY()+","+chest.getZ());
            mark("barrel",barrel.getX()+","+barrel.getY()+","+barrel.getZ());
            server.setUsesAuthentication(false);if(caseIndex==Integer.getInteger("shipqa.startClass",0))server.getConnection().startTcpServerListener(InetAddress.getByName("127.0.0.1"),PORT);mark("listening","true");ready=true;
        }catch(Throwable e){mc.execute(()->fail(mc,e));}});
    }
    private static void host(Minecraft mc){
        var server=mc.getSingleplayerServer();if(server==null||mc.player==null)return;
        if(!setup){setup=true;makeWorld(mc);return;}if(!ready)return;
        // Teleporting into a fresh chunk can unload/reload the original object.
        // Operate on the registered entity, never its detached Java reference.
        server.execute(()->{var current=server.overworld().getEntity(vessel.getUUID());if(current instanceof FirstShipEntity live)vessel=live;});
        if(marker("host-verified")){
            if(VOYAGE){
                if(!marker("guest-case-ack"))return;
                if(++ticks<(caseIndex==3?240:60))return;
                if(caseIndex==3){ready=false;server.execute(()->{server.saveEverything(true,false,true);mc.execute(()->finish(mc));});return;}
                caseIndex++;try{var pending=OUT.resolve("active-case.tmp");Files.writeString(pending,Integer.toString(caseIndex));Files.move(pending,OUT.resolve("active-case.txt"),StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}catch(Exception e){throw new IllegalStateException(e);}
                setup=false;ready=false;clicked=false;ticks=age=movingMenuFrames=flightStage=flightTicks=crewSamples=0;maximumCrewHeightError=0;chest=barrel=bed=null;return;
            }
            if(++ticks>40)finish(mc);return;
        }
        if(server.getPlayerList().getPlayerCount()<2)return;
        if(!marker("positioned")){
            server.execute(()->{try{var guest=server.getPlayerList().getPlayers().stream().filter(p->p.getGameProfile().getName().equals("ShipQASecond")).findFirst().orElseThrow();guest.setGameMode(GameType.CREATIVE);guest.getAbilities().flying=false;guest.onUpdateAbilities();guest.getInventory().clearContent();guest.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NIGHT_VISION,12000,0,false,false));guest.teleportTo(vessel.getX()+chest.getX()+1D,vessel.getY()+chest.getY(),vessel.getZ()+chest.getZ()-2D);guest.connection.teleport(guest.getX(),guest.getY(),guest.getZ(),0,30);mark("positioned","true");}catch(Throwable e){mc.execute(()->fail(mc,e));}});return;
        }
        if(!marker("shared-open")){
            if(!clicked){var rendered=visible(mc);if(rendered==null)return;aim(mc,rendered,chest);if(++age>20){KeyMapping.click(mc.options.keyUse.getKey());clicked=true;}return;}
            if(mc.player.containerMenu instanceof ChestMenu menu&&menu.getContainer().getContainerSize()==54&&marker("guest-open")){if(diamonds(menu)!=15)throw new AssertionError("Host sees wrong initial chest contents");mark("shared-open","true");}return;
        }
        if(!marker("transfer-checked")){
            if(!(mc.player.containerMenu instanceof ChestMenu menu))throw new AssertionError("Host lost chest menu");
            if(marker("guest-transferred")&&diamonds(menu)==0){
                server.execute(()->{var guest=server.getPlayerList().getPlayers().stream().filter(p->p.getGameProfile().getName().equals("ShipQASecond")).findFirst().orElseThrow();if(guest.getInventory().countItem(Items.DIAMOND)!=15)throw new AssertionError("Transfer duplicated/lost diamonds");mark("transfer-checked","true");});
            }return;
        }
        if(marker("boarded")&&!marker("sailing")){
            if(mc.player.getVehicle() instanceof FirstShipEntity&&++ticks>40){mark("sailing","true");ticks=0;}return;
        }
        if(!marker("sailing")){
            if(!marker("guest-closed"))return;
            if(boardingTask)return;
            boardingTask=true;
            mc.setScreen(null);server.execute(()->{try{
                if(marker("boarded"))return;
                var guest=server.getPlayerList().getPlayers().stream().filter(q->q.getGameProfile().getName().equals("ShipQASecond")).findFirst().orElseThrow();
                if(guest.containerMenu!=guest.inventoryMenu)return;
                var p=server.getPlayerList().getPlayer(mc.player.getUUID());p.closeContainer();
                var seat=FirstShipHull.toWorld(0D,vessel.helmSeatZ(),vessel.getX(),vessel.getZ(),vessel.shipYaw());
                p.connection.teleport(seat.x(),vessel.getY()+vessel.helmSeatHeight(),seat.z(),0,0);
                var helm=vessel.physicalHelmBlock();
                if(!vessel.tryHelmFromBlock(p,helm))throw new AssertionError("Captain cannot mount normal helm: class="+vessel.modularConfiguration().shipClass()+" moving="+vessel.isMoving()+" removed="+vessel.isRemoved()+" vehicle="+p.getVehicle()+" secondary="+p.isSecondaryUseActive()+" helm="+levelState(vessel,helm));
                mark("boarded","true");}catch(Throwable e){mc.execute(()->fail(mc,e));}finally{boardingTask=false;}});return;
        }
        if(VOYAGE&&marker("guest-barrel-menu")){voyage(mc);return;}
        mc.options.keyUp.setDown(true);
        server.execute(()->{var p=server.getPlayerList().getPlayer(mc.player.getUUID());if(p!=null)vessel.helmStep(p,FirstShipNetwork.FORWARD);});
        if(marker("guest-moving-menu")&&!marker("barrel-positioned"))server.execute(()->{
            var guest=server.getPlayerList().getPlayers().stream().filter(q->q.getGameProfile().getName().equals("ShipQASecond")).findFirst().orElseThrow();
            var palette=ShipModularBlockHull.localVisualPalette(vessel.modularConfiguration(),ShipModularBlockHull.decodeVisibleCargo(vessel.movingCargoView()));BlockPos stand=null;
            for(var candidate:new BlockPos[]{barrel.east(2),barrel.west(2),barrel.north(2),barrel.south(2)})if(ShipDeckContact.supports(vessel,candidate.getX(),candidate.getZ(),0)&&!palette.containsKey(candidate)&&!palette.containsKey(candidate.above())){stand=candidate;break;}
            if(stand==null)throw new AssertionError("No clear barrel approach");
            var point=FirstShipHull.toWorld(stand.getX(),stand.getZ(),vessel.getX(),vessel.getZ(),vessel.shipYaw());
            guest.connection.teleport(point.x(),vessel.getY()+barrel.getY()+.02D,point.z(),90,25);mark("barrel-positioned","true");
        });
        if(marker("guest-moving-menu")&&marker("guest-barrel-menu"))mark("host-verified","true");
    }
    private static String levelState(FirstShipEntity ship,BlockPos pos){return ship.level().getBlockState(pos).toString();}
    private static void voyage(Minecraft mc){
        mc.options.keyUp.setDown(false);mc.options.keyJump.setDown(flightStage==1);mc.options.keySprint.setDown(flightStage==2);
        if(voyageTask)return;voyageTask=true;
        mc.getSingleplayerServer().execute(()->{try{
            var server=mc.getSingleplayerServer();var p=server.getPlayerList().getPlayer(mc.player.getUUID());var level=p.serverLevel();
            var guest=server.getPlayerList().getPlayers().stream().filter(q->q.getGameProfile().getName().equals("ShipQASecond")).findFirst().orElseThrow();
            if(flightStage==1||flightStage==2){
                crewSamples++;double error=Math.abs(guest.getY()-vessel.getY()-ShipDeckContact.height(vessel.modularConfiguration(),0));maximumCrewHeightError=Math.max(maximumCrewHeightError,error);
                if(!guest.isAlive()||guest.getAbilities().flying||error>.8D)throw new AssertionError("Crew lost moving hold support: class="+vessel.modularConfiguration().shipClass()+" error="+error+" guest="+guest.position()+" ship="+vessel.position());
            }
            if(++flightTicks>1000)throw new AssertionError("Voyage stage timeout "+flightStage);
            if(flightStage==0){p.closeContainer();guest.closeContainer();vessel.helmStep(p,FirstShipNetwork.HELM_IDLE);flightStage=1;flightTicks=0;mark("flight-start","true");return;}
            if(flightStage==1){vessel.helmStep(p,FirstShipNetwork.HELM_IDLE);vessel.flightHelm(p,FirstShipNetwork.LIFT_UP);if(vessel.getY()>108D){mark("airborne","height="+vessel.getY());flightStage=2;flightTicks=0;}return;}
            if(flightStage==2){vessel.helmStep(p,FirstShipNetwork.HELM_IDLE);vessel.flightHelm(p,FirstShipNetwork.LIFT_DOWN);var tag=new CompoundTag();vessel.saveWithoutId(tag);if(tag.getCompound("FirstShipMovingBody").getString("TravelMode").equals("WATER")){flightStage=3;flightTicks=0;mark("landed","height="+vessel.getY());}return;}
            if(flightStage==3){
                if(crewSamples<10)throw new AssertionError("Insufficient actual flight crew samples: "+crewSamples);
                vessel.helmStep(p,FirstShipNetwork.HELM_IDLE);if(Math.abs(vessel.serverMovingSpeed())>.008D)return;
                if(!marker("postflight-ready")){var point=FirstShipHull.toWorld(chest.getX()+1D,chest.getZ()-2D,vessel.getX(),vessel.getZ(),vessel.shipYaw());guest.closeContainer();guest.connection.teleport(point.x(),vessel.getY()+chest.getY()+.02D,point.z(),0,30);mark("postflight-ready","true");return;}
                if(!marker("postflight-cargo"))return;
                if(guest.getInventory().countItem(Items.DIAMOND)!=15)throw new AssertionError("Diamonds lost after flight");
                p.closeContainer();guest.closeContainer();p.stopRiding();var config=vessel.modularConfiguration();double x=vessel.getX()+config.width()+24,z=vessel.getZ();
                for(int dx=-2;dx<=4;dx++)for(int dz=-2;dz<=2;dz++)level.setBlock(BlockPos.containing(x+dx,100,z+dz),Blocks.STONE.defaultBlockState(),2);
                p.connection.teleport(x,101,z,0,0);guest.connection.teleport(x+3,101,z,0,0);
                p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,new ItemStack(RaftContent.SHIPYARD_KEY.get()));
                if(vessel.packWithKey(p)!=net.minecraft.world.InteractionResult.CONSUME)throw new AssertionError("Cannot pack landed vessel");
                int slot=-1,count=0;for(int i=0;i<p.getInventory().getContainerSize();i++)if(p.getInventory().getItem(i).is(RaftContent.FIRST_SHIP_ITEM.get())){slot=i;count+=p.getInventory().getItem(i).getCount();}
                if(count!=1)throw new AssertionError("Packed vessel count="+count);
                var packed=p.getInventory().removeItemNoUpdate(slot);var checker=RaftContent.FIRST_SHIP.get().create(level);if(!checker.loadPacked(packed)||!checker.modularConfiguration().equals(config))throw new AssertionError("Packed configuration lost");
                var cargo=checker.pendingBlockCargo();int expectedCoal=0;
                for(int i=0;i<cargo.size();i++){var slots=NonNullList.withSize(27,ItemStack.EMPTY);ContainerHelper.loadAllItems(cargo.getCompound(i).getCompound("BlockEntity"),slots,level.registryAccess());for(var stack:slots)if(stack.is(org.slavicmyths.infernalfurnace.InfernalFurnace.COAL.get()))expectedCoal+=stack.getCount();}
                if(expectedCoal>=8)throw new AssertionError("Flight did not consume physical furnace fuel");
                p.setGameMode(GameType.SURVIVAL);p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,packed);var anchor=new BlockPos(2048+caseIndex*420,100,2048);
                p.connection.teleport(anchor.getX()+.5D,102,anchor.getZ()-2.5D,0,55);
                ((FirstShipItem)packed.getItem()).use(level,p,net.minecraft.world.InteractionHand.MAIN_HAND);
                var restored=level.getEntitiesOfClass(FirstShipEntity.class,new net.minecraft.world.phys.AABB(anchor).inflate(20,40,20)).stream().filter(s->!s.isRemoved()&&s.modularConfiguration()!=null).findFirst().orElseThrow(()->new AssertionError("No re-placed vessel"));
                mark("vessel-uuid",restored.getUUID().toString());
                int emeralds=0,beds=0,actualCoal=0;
                for(int i=0;i<cargo.size();i++){var row=cargo.getCompound(i);var pos=FirstShipBlockHull.world(restored.blockAnchor(),restored.quarterTurns(),row.getInt("X"),row.getInt("Y"),row.getInt("Z"));if(level.getBlockState(pos).getBlock() instanceof net.minecraft.world.level.block.BedBlock)beds++;if(level.getBlockEntity(pos) instanceof net.minecraft.world.Container storage)for(int j=0;j<storage.getContainerSize();j++){if(storage.getItem(j).is(Items.EMERALD))emeralds+=storage.getItem(j).getCount();if(storage.getItem(j).is(org.slavicmyths.infernalfurnace.InfernalFurnace.COAL.get()))actualCoal+=storage.getItem(j).getCount();}}
                if(emeralds!=7||beds!=2||actualCoal!=expectedCoal||!restored.modularConfiguration().equals(config)||guest.getInventory().countItem(Items.DIAMOND)!=15)throw new AssertionError("Cargo/fuel/bed/appearance did not survive re-placement");
                mark("voyage-result","PASS class="+config.shipClass()+" actualClients=2 lift=true landing=true nativePostflightChest=true packing=true replacement=true emeralds=7 guestDiamonds=15 beds=2 layers=16 furnaceCoal="+actualCoal+" crewSamples="+crewSamples+" maximumCrewHeightError="+maximumCrewHeightError);mark("host-verified","true");flightStage=4;
            }
        }catch(Throwable e){mc.execute(()->fail(mc,e));}finally{voyageTask=false;}});
    }
    private static void guest(Minecraft mc){
        if(mc.player==null||mc.level==null)return;if(mc.getSingleplayerServer()!=null)throw new AssertionError("Guest is not a separate network client");
        if(!marker("positioned"))return;
        if(chest==null){try{var values=Files.readString(OUT.resolve(fileName("chest")+".txt")).split(",");chest=new BlockPos(Integer.parseInt(values[0]),Integer.parseInt(values[1]),Integer.parseInt(values[2]));}catch(Exception e){throw new IllegalStateException(e);}}
        var ship=visible(mc);if(ship==null)return;
        if(VOYAGE&&marker("postflight-ready")&&!marker("postflight-cargo")){
            if(mc.player.containerMenu instanceof ChestMenu menu&&menu.getContainer().getContainerSize()==54){if(diamonds(menu)!=0)throw new AssertionError("Postflight chest restored removed cargo");mark("postflight-cargo","true");mc.player.closeContainer();return;}
            if(mc.player.containerMenu instanceof ChestMenu)mc.player.closeContainer();aim(mc,ship,chest);if(++age%20==0&&mc.screen==null)KeyMapping.click(mc.options.keyUse.getKey());return;
        }
        if(!marker("guest-open")){
            aim(mc,ship,chest);if(++age%20==0&&mc.screen==null)KeyMapping.click(mc.options.keyUse.getKey());
            if(mc.player.containerMenu instanceof ChestMenu menu&&menu.getContainer().getContainerSize()==54)mark("guest-open","true");return;
        }
        if(marker("shared-open")&&!marker("guest-transferred")){
            var menu=(ChestMenu)mc.player.containerMenu;int slot=-1;for(int i=0;i<54;i++)if(menu.getContainer().getItem(i).is(Items.DIAMOND)){slot=i;break;}if(slot<0)throw new AssertionError("Guest cannot find seeded diamonds");mc.gameMode.handleInventoryMouseClick(menu.containerId,slot,0,ClickType.QUICK_MOVE,mc.player);mark("guest-transferred","true");return;
        }
        if(marker("transfer-checked")&&!marker("sailing")){
            if(mc.screen!=null)mc.player.closeContainer();mark("guest-closed","true");return;
        }
        if(marker("sailing")&&!marker("guest-moving-menu")&&!(mc.player.containerMenu instanceof ChestMenu)){
            aim(mc,ship,chest);if(++age%20==0&&mc.screen==null)KeyMapping.click(mc.options.keyUse.getKey());return;
        }
        if(!marker("guest-moving-menu")&&marker("sailing")&&ship.isMoving()&&Math.abs(ship.visualMotionSpeed())>.03D&&mc.player.containerMenu instanceof ChestMenu){
            if(++movingMenuFrames<5)return;
            Screenshot.grab(mc.gameDirectory,"two-client-moving-chest.png",mc.getMainRenderTarget(),c->{});mark("guest-moving-menu","true");
        }
        if(marker("guest-moving-menu")&&!marker("guest-barrel-menu")){
            if(barrel==null){try{var v=Files.readString(OUT.resolve(fileName("barrel")+".txt")).split(",");barrel=new BlockPos(Integer.parseInt(v[0]),Integer.parseInt(v[1]),Integer.parseInt(v[2]));}catch(Exception e){throw new IllegalStateException(e);}}
            if(mc.player.containerMenu instanceof ChestMenu menu&&menu.getContainer().getContainerSize()==54)mc.player.closeContainer();
            aim(mc,ship,barrel);if(++age%20==0&&mc.screen==null)KeyMapping.click(mc.options.keyUse.getKey());
            if(mc.player.containerMenu instanceof ChestMenu menu&&menu.getContainer().getContainerSize()==27&&menu.getContainer().getItem(0).is(Items.EMERALD)&&menu.getContainer().getItem(0).getCount()==7)mark("guest-barrel-menu","true");
        }
        if(marker("host-verified")){if(VOYAGE){mark("guest-case-ack","true");if(caseIndex==3&&++ticks>30)finish(mc);}else finish(mc);}
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post ignored){
        if(ROLE.isEmpty())return;var mc=Minecraft.getInstance();
        if(done){if(exitTicks>1){exitTicks--;return;}if(exitTicks==1){exitTicks=0;var server=mc.getSingleplayerServer();if(server==null)mc.stop();else server.execute(()->{server.saveEverything(true,false,true);mc.execute(mc::stop);});}return;}
        try{
            if(ROLE.equals("guest")&&Files.exists(OUT.resolve("host-result.txt"))&&Files.readString(OUT.resolve("host-result.txt")).startsWith("FAIL"))throw new AssertionError("Host probe failed; inspect host receipt");
            if(!Boolean.getBoolean("shipqa.isolated"))throw new AssertionError("Private test environment required");
            if(mc.screen!=null&&mc.screen.getClass().getSimpleName().equals("AccessibilityOnboardingScreen")){mc.setScreen(new TitleScreen());return;}
            if(start==0)start=System.nanoTime();if(System.nanoTime()-start>(VOYAGE?1500_000_000_000L:ROLE.equals("host")?600_000_000_000L:300_000_000_000L))throw new AssertionError("Two-client timeout");
            if(ROLE.equals("guest")&&mc.player==null&&mc.screen instanceof TitleScreen&&marker("listening")){
                ConnectScreen.startConnecting(new TitleScreen(),mc,ServerAddress.parseString("127.0.0.1:"+PORT),new ServerData("Ship QA","127.0.0.1:"+PORT,ServerData.Type.OTHER),false,null);return;
            }
            if(VOYAGE&&ROLE.equals("guest")&&Files.exists(OUT.resolve("active-case.txt"))){int next=Integer.parseInt(Files.readString(OUT.resolve("active-case.txt")));if(next!=caseIndex){caseIndex=next;chest=barrel=null;ticks=age=movingMenuFrames=0;}}
            if(ROLE.equals("host"))host(mc);else guest(mc);
        }catch(Throwable e){fail(mc,e);}
    }
}
