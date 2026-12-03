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
    private static boolean setup,ready,done,clicked;
    private static int ticks,age,movingMenuFrames;
    private static long start;
    private static volatile FirstShipEntity vessel;
    private static BlockPos chest,barrel;
    private static boolean marker(String name){return Files.exists(OUT.resolve(name+".txt"));}
    private static void mark(String name,String value){try{Files.createDirectories(OUT);Files.writeString(OUT.resolve(name+".txt"),value);}catch(Exception e){throw new IllegalStateException(e);}}
    private static void fail(Minecraft mc,Throwable e){if(done)return;done=true;e.printStackTrace();mark(ROLE+"-result","FAIL "+e);mc.stop();}
    private static void finish(Minecraft mc){mc.options.keyUp.setDown(false);done=true;mark(ROLE+"-result","PASS two real clients; shared 54-slot chest synchronized 15-to-0; guest inventory 15 diamonds; moving chest and distinct barrel GUI with 7 emeralds");mc.stop();}
    private static int diamonds(ChestMenu menu){int count=0;for(int i=0;i<menu.getContainer().getContainerSize();i++)if(menu.getContainer().getItem(i).is(Items.DIAMOND))count+=menu.getContainer().getItem(i).getCount();return count;}
    private static void aim(Minecraft mc,FirstShipEntity ship,BlockPos local){
        var point=FirstShipHull.toWorld(local.getX()+.5D,local.getZ()+.5D,ship.getX()-.5D,ship.getZ()-.5D,ship.shipYaw());
        var delta=new Vec3(point.x(),ship.getY()+local.getY()+.5D,point.z()).subtract(mc.player.getEyePosition());
        mc.player.setYRot((float)Math.toDegrees(Math.atan2(-delta.x,delta.z)));mc.player.setXRot((float)-Math.toDegrees(Math.atan2(delta.y,Math.hypot(delta.x,delta.z))));
    }
    private static FirstShipEntity visible(Minecraft mc){return mc.level.getEntitiesOfClass(FirstShipEntity.class,mc.player.getBoundingBox().inflate(100)).stream().filter(s->s.modularConfiguration()!=null).findFirst().orElse(null);}
    private static void makeWorld(Minecraft mc){
        var server=mc.getSingleplayerServer();var uuid=mc.player.getUUID();
        server.execute(()->{try{
            var p=server.getPlayerList().getPlayer(uuid);var level=p.serverLevel();p.stopRiding();p.setGameMode(GameType.CREATIVE);p.getInventory().clearContent();p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NIGHT_VISION,12000,0,false,false));level.setDayTime(6000);
            var config=ShipBuildConfiguration.initial(ShipSectionPlan.ShipClass.MEDIUM);var anchor=new BlockPos(2048,100,2048);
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
            for(int x=-24;x<=24;x++)for(int z=-28;z<=28;z++){level.setBlock(anchor.offset(x,-1,z),Blocks.WATER.defaultBlockState(),2);level.setBlock(anchor.offset(x,0,z),Blocks.WATER.defaultBlockState(),2);}
            if(!ShipModularBlockHull.place(level,anchor,0,config,cargo))throw new AssertionError("Hull placement failed");
            var kit=ShipyardModular.build(p,config);vessel=RaftContent.FIRST_SHIP.get().create(level);vessel.initializeNativeHull(anchor,0);vessel.enableSmoothMotion();if(!vessel.loadPacked(kit)||!level.addFreshEntity(vessel))throw new AssertionError("Vessel init failed");
            p.teleportTo(anchor.getX()+chest.getX()+.5D,anchor.getY()+floor,anchor.getZ()+chest.getZ()-1.5D);p.connection.teleport(p.getX(),p.getY(),p.getZ(),0,30);
            mark("chest",chest.getX()+","+chest.getY()+","+chest.getZ());
            mark("barrel",barrel.getX()+","+barrel.getY()+","+barrel.getZ());
            server.setUsesAuthentication(false);server.getConnection().startTcpServerListener(InetAddress.getByName("127.0.0.1"),PORT);mark("listening","true");ready=true;
        }catch(Throwable e){mc.execute(()->fail(mc,e));}});
    }
    private static void host(Minecraft mc){
        var server=mc.getSingleplayerServer();if(server==null||mc.player==null)return;
        if(!setup){setup=true;makeWorld(mc);return;}if(!ready)return;
        // Teleporting into a fresh chunk can unload/reload the original object.
        // Operate on the registered entity, never its detached Java reference.
        server.execute(()->{var current=server.overworld().getEntity(vessel.getUUID());if(current instanceof FirstShipEntity live)vessel=live;});
        if(marker("host-verified")){if(++ticks>40)finish(mc);return;}
        if(server.getPlayerList().getPlayerCount()<2)return;
        if(!marker("positioned")){
            server.execute(()->{try{var guest=server.getPlayerList().getPlayers().stream().filter(p->p.getGameProfile().getName().equals("ShipQASecond")).findFirst().orElseThrow();guest.setGameMode(GameType.CREATIVE);guest.getInventory().clearContent();guest.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NIGHT_VISION,12000,0,false,false));guest.teleportTo(vessel.getX()+chest.getX()+1D,vessel.getY()+chest.getY(),vessel.getZ()+chest.getZ()-2D);guest.connection.teleport(guest.getX(),guest.getY(),guest.getZ(),0,30);mark("positioned","true");}catch(Throwable e){mc.execute(()->fail(mc,e));}});return;
        }
        if(!marker("shared-open")){
            if(!clicked){aim(mc,visible(mc),chest);if(++age>20){KeyMapping.click(mc.options.keyUse.getKey());clicked=true;}return;}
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
            mc.setScreen(null);server.execute(()->{try{
                var guest=server.getPlayerList().getPlayers().stream().filter(q->q.getGameProfile().getName().equals("ShipQASecond")).findFirst().orElseThrow();
                if(guest.containerMenu!=guest.inventoryMenu)return;
                var p=server.getPlayerList().getPlayer(mc.player.getUUID());p.closeContainer();
                var seat=FirstShipHull.toWorld(0D,vessel.helmSeatZ(),vessel.getX(),vessel.getZ(),vessel.shipYaw());
                p.connection.teleport(seat.x(),vessel.getY()+vessel.helmSeatHeight(),seat.z(),0,0);
                var helm=FirstShipBlockHull.world(vessel.blockAnchor(),vessel.quarterTurns(),0,(int)vessel.helmSeatHeight(),(int)vessel.helmWheelZ());
                if(!vessel.tryHelmFromBlock(p,helm))throw new AssertionError("Captain cannot mount normal helm");
                mark("boarded","true");}catch(Throwable e){mc.execute(()->fail(mc,e));}});return;
        }
        mc.options.keyUp.setDown(true);
        server.execute(()->{var p=server.getPlayerList().getPlayer(mc.player.getUUID());if(p!=null)vessel.helmStep(p,FirstShipNetwork.FORWARD);});
        if(marker("guest-moving-menu")&&!marker("barrel-positioned"))server.execute(()->{
            var guest=server.getPlayerList().getPlayers().stream().filter(q->q.getGameProfile().getName().equals("ShipQASecond")).findFirst().orElseThrow();
            var point=FirstShipHull.toWorld(barrel.getX()+2D,barrel.getZ(),vessel.getX(),vessel.getZ(),vessel.shipYaw());
            guest.connection.teleport(point.x(),vessel.getY()+barrel.getY()+.02D,point.z(),90,25);mark("barrel-positioned","true");
        });
        if(marker("guest-moving-menu")&&marker("guest-barrel-menu"))mark("host-verified","true");
    }
    private static void guest(Minecraft mc){
        if(mc.player==null||mc.level==null)return;if(mc.getSingleplayerServer()!=null)throw new AssertionError("Guest is not a separate network client");
        if(!marker("positioned"))return;
        if(chest==null){try{var values=Files.readString(OUT.resolve("chest.txt")).split(",");chest=new BlockPos(Integer.parseInt(values[0]),Integer.parseInt(values[1]),Integer.parseInt(values[2]));}catch(Exception e){throw new IllegalStateException(e);}}
        var ship=visible(mc);if(ship==null)return;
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
            if(barrel==null){try{var v=Files.readString(OUT.resolve("barrel.txt")).split(",");barrel=new BlockPos(Integer.parseInt(v[0]),Integer.parseInt(v[1]),Integer.parseInt(v[2]));}catch(Exception e){throw new IllegalStateException(e);}}
            if(mc.player.containerMenu instanceof ChestMenu menu&&menu.getContainer().getContainerSize()==54)mc.player.closeContainer();
            aim(mc,ship,barrel);if(++age%20==0&&mc.screen==null)KeyMapping.click(mc.options.keyUse.getKey());
            if(mc.player.containerMenu instanceof ChestMenu menu&&menu.getContainer().getContainerSize()==27&&menu.getContainer().getItem(0).is(Items.EMERALD)&&menu.getContainer().getItem(0).getCount()==7)mark("guest-barrel-menu","true");
        }
        if(marker("host-verified"))finish(mc);
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post ignored){
        if(ROLE.isEmpty()||done)return;var mc=Minecraft.getInstance();try{
            if(!Boolean.getBoolean("shipqa.isolated"))throw new AssertionError("Private test environment required");
            if(mc.screen!=null&&mc.screen.getClass().getSimpleName().equals("AccessibilityOnboardingScreen")){mc.setScreen(new TitleScreen());return;}
            if(start==0)start=System.nanoTime();if(System.nanoTime()-start>(ROLE.equals("host")?600_000_000_000L:300_000_000_000L))throw new AssertionError("Two-client timeout");
            if(ROLE.equals("guest")&&mc.player==null&&mc.screen instanceof TitleScreen&&marker("listening")){
                ConnectScreen.startConnecting(new TitleScreen(),mc,ServerAddress.parseString("127.0.0.1:"+PORT),new ServerData("Ship QA","127.0.0.1:"+PORT,ServerData.Type.OTHER),false,null);return;
            }
            if(ROLE.equals("host"))host(mc);else guest(mc);
        }catch(Throwable e){fail(mc,e);}
    }
}
