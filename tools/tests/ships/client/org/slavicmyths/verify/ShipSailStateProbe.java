package org.slavicmyths.verify;

import java.nio.file.*;
import java.util.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slavicmyths.ships.*;

/** Real framebuffer matrix: four classes, three cloth shapes, both sides, actual sailing/flight. */
@EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT)
public final class ShipSailStateProbe {
    private static final class ProbeConnection extends net.minecraft.network.Connection {
        private final io.netty.channel.embedded.EmbeddedChannel channel=new io.netty.channel.embedded.EmbeddedChannel();
        ProbeConnection(){super(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);}
        @Override public io.netty.channel.Channel channel(){return channel;}
    }
    private static final class ProbeListener extends net.minecraft.server.network.ServerGamePacketListenerImpl {
        ProbeListener(ServerPlayer player){super(player.getServer(),new ProbeConnection(),player,net.minecraft.server.network.CommonListenerCookie.createInitial(player.getGameProfile(),false));}
        @Override public void send(net.minecraft.network.protocol.Packet<?> packet){}
        @Override public void send(net.minecraft.network.protocol.Packet<?> packet,net.minecraft.network.PacketSendListener listener){}
    }
    private static final Path OUT=Path.of(System.getProperty("shipqa.output","work/sail-state-results"));
    private static volatile FirstShipEntity ship;
    private static ServerPlayer captain;
    private static ShipBuildConfiguration config;
    private static volatile boolean ready,airActual;
    private static int scene,frames,shutdown,warmup,driveTicks;
    private static volatile int activeView=-1;
    private static UUID observer;
    private static volatile int age;
    private static volatile double measuredSpeed;
    private static boolean setup,done;
    private static long start;
    private static String pendingFrame,pendingMetadata;
    private static void result(String text){try{Files.createDirectories(OUT);Files.writeString(OUT.resolve("visual-result.txt"),text);}catch(Exception e){throw new IllegalStateException(e);}}
    private static void prepare(Minecraft mc){
        ready=false;airActual=false;activeView=-1;age=0;warmup=0;driveTicks=0;var server=mc.getSingleplayerServer();var uuid=mc.player.getUUID();observer=uuid;final int index=scene;
        server.execute(()->{try{
            var player=server.getPlayerList().getPlayer(uuid);var level=player.serverLevel();
            if(captain!=null){captain.stopRiding();captain.discard();}if(ship!=null)ship.discard();
            var kind=ShipSectionPlan.ShipClass.values()[index/3];int type=index%3;
            config=ShipBuildConfiguration.initial(kind);
            for(int i=0;i<config.sailTiers().size();i++)config=config.withSail(i,Math.min(config.shipClass().maxSailTier,i%3+1));
            config=config.withSail(config.sailTiers().size()-1,config.shipClass().maxSailTier);
            var marks=new ArrayList<ShipSailAppearance.Mark>();for(int i=0;i<16;i++)marks.add(new ShipSailAppearance.Mark(i%2==0?"slavicmyths:sail_sun":"slavicmyths:sail_moon",i));
            var look=new ShipSailAppearance(11,type,marks);
            for(int i=1;i<config.sailTiers().size();i++)look=look.withMast(i,new ShipSailAppearance(i,type,marks));config=config.withSails(look);
            Files.writeString(OUT.resolve("matrix-configs.txt"),kind+" shape="+type+" tiers="+config.sailTiers()+" panels="+ShipSailPresentationGeometry.panels(config).size()+" layersPerMast=16\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);
            var anchor=new BlockPos(4096+index*180,120,4096);ListTag cargo=null;
            for(int y=1;y<12&&cargo==null;y++)for(int x=-config.width()/2;x<=config.width()/2&&cargo==null;x++)for(int z=-config.length()/2;z<=config.length()/2&&cargo==null;z++)cargo=ShipModularBlockHull.withAddedMovingCargo(level,config,new ListTag(),new BlockPos(x,y,z),org.slavicmyths.infernalfurnace.InfernalFurnace.BLOCK.get().defaultBlockState());
            if(cargo==null)throw new AssertionError("No engine cell");
            var fuel=NonNullList.withSize(3,ItemStack.EMPTY);fuel.set(1,new ItemStack(org.slavicmyths.infernalfurnace.InfernalFurnace.COAL.get(),8));net.minecraft.world.ContainerHelper.saveAllItems(cargo.getCompound(0).getCompound("BlockEntity"),fuel,level.registryAccess());
            int radius=(int)Math.ceil(config.physicalRadius())+80;
            for(int x=-config.width()/2-12;x<=config.width()/2+12;x++)for(int z=-radius;z<=radius;z++){level.setBlock(anchor.offset(x,0,z),Blocks.WATER.defaultBlockState(),2);level.setBlock(anchor.offset(x,-1,z),Blocks.WATER.defaultBlockState(),2);}
            if(!ShipModularBlockHull.place(level,anchor,0,config,cargo))throw new AssertionError("Sail fixture placement "+kind);
            player.setGameMode(GameType.CREATIVE);var kit=ShipyardModular.build(player,config);ship=RaftContent.FIRST_SHIP.get().create(level);ship.initializeNativeHull(anchor,0);ship.enableSmoothMotion();if(!ship.loadPacked(kit)||!level.addFreshEntity(ship))throw new AssertionError("Sail actor initialization");
            captain=new ServerPlayer(server,level,new GameProfile(UUID.nameUUIDFromBytes(("SailVisual"+index).getBytes(java.nio.charset.StandardCharsets.UTF_8)),"SailRenderQA"),ClientInformation.createDefault());captain.connection=new ProbeListener(captain);captain.setPos(ship.getX(),ship.getY()+ship.helmSeatHeight(),ship.getZ()+ship.helmSeatZ());level.addNewPlayer(captain);if(!captain.startRiding(ship,true))throw new AssertionError("Test captain cannot mount");
            ship.helmStep(captain,FirstShipNetwork.FORWARD);player.setGameMode(GameType.SPECTATOR);player.connection.teleport(anchor.getX()+20,anchor.getY()+30,anchor.getZ()+30,145,10);
            level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);ready=true;
        }catch(Throwable e){e.printStackTrace();result("FAIL "+e);mc.execute(mc::stop);done=true;}});
    }
    @SubscribeEvent public static void drive(ServerTickEvent.Post ignored){
        if(!Boolean.getBoolean("shipqa.visual")||!ready||ship==null||captain==null||done)return;
        var current=captain.serverLevel().getEntity(ship.getUUID());
        if(current instanceof FirstShipEntity live&&live!=ship){ship=live;if(!captain.startRiding(ship,true)){result("FAIL captain could not follow fixture chunk reload");done=true;Minecraft.getInstance().execute(Minecraft.getInstance()::stop);return;}}
        boolean accepted=ship.helmStep(captain,FirstShipNetwork.FORWARD);
        measuredSpeed=ship.serverMovingSpeed();
        if(++driveTicks%40==0)try{Files.writeString(OUT.resolve("server-motion.txt"),"scene="+scene+" age="+age+" registered="+(current==ship)+" ship="+ship+" helm="+accepted+" moving="+ship.isMoving()+" speed="+measuredSpeed+" captain="+captain.getVehicle()+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);}catch(Exception e){throw new IllegalStateException(e);}
        if(age>=70)airActual=ship.flightHelm(captain,FirstShipNetwork.LIFT_UP);
    }
    private static boolean moveCamera(Minecraft mc,int view){
        if(ship==null||mc.level==null||mc.player==null)return false;
        FirstShipEntity rendered=null;
        for(var entity:mc.level.entitiesForRendering())if(entity instanceof FirstShipEntity candidate&&candidate.getUUID().equals(ship.getUUID())){rendered=candidate;break;}
        if(rendered==null)return false;var panels=ShipSailPresentationGeometry.panels(config);
        var panel=panels.getLast();double bottom=panel.bottom(),top=panel.top(),width=panel.halfWidth();
        for(var part:panels)if(Math.abs(part.mastZ()-panel.mastZ())<.01D){bottom=Math.min(bottom,part.bottom());top=Math.max(top,part.top());width=Math.max(width,part.halfWidth());}
        double tx=rendered.getX(),ty=rendered.getY()+(bottom+top)*.5D,tz=rendered.getZ()+panel.mastZ();
        double distance=Math.max(12,Math.max(width*2.8D,(top-bottom)*1.5D)),angle=Math.toRadians(new double[]{15,165,195,345}[view]);double px=tx+distance*Math.sin(angle),pz=tz+distance*Math.cos(angle),py=ty-1.6D;
        float yaw=(float)Math.toDegrees(Math.atan2(px-tx,tz-pz));var player=mc.player;player.setPos(px,py,pz);player.xo=px;player.yo=py;player.zo=pz;player.setYRot(yaw);player.yRotO=yaw;player.setXRot(0);player.xRotO=0;return true;
    }
    private static void camera(Minecraft mc,int view){activeView=view;moveCamera(mc,view);}
    @SubscribeEvent public static void capture(RenderLevelStageEvent event){
        if(!Boolean.getBoolean("shipqa.visual")||pendingFrame==null||event.getStage()!=RenderLevelStageEvent.Stage.AFTER_LEVEL)return;
        var mc=Minecraft.getInstance();var camera=event.getCamera().getPosition();String visibility="clientShip=missing";
        for(var entity:mc.level.entitiesForRendering())if(entity instanceof FirstShipEntity rendered&&rendered.getUUID().equals(ship.getUUID())){
            visibility="clientShip="+rendered.position()+" camera="+camera+" frustum="+mc.getEntityRenderDispatcher().getRenderer(rendered).shouldRender(rendered,event.getFrustum(),camera.x,camera.y,camera.z);break;
        }
        Screenshot.grab(mc.gameDirectory,pendingFrame,mc.getMainRenderTarget(),c->{});frames++;
        try{Files.writeString(OUT.resolve("frames.txt"),pendingFrame+pendingMetadata+" "+visibility+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);}catch(Exception e){throw new IllegalStateException(e);}
        pendingFrame=null;
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post ignored){
        if(!Boolean.getBoolean("shipqa.visual")||done)return;var mc=Minecraft.getInstance();if(mc.player==null||mc.getSingleplayerServer()==null)return;
        if(!Boolean.getBoolean("shipqa.isolated")){result("FAIL private test environment required");done=true;mc.stop();return;}
        if(start==0)start=System.nanoTime();if(System.nanoTime()-start>540_000_000_000L){result("FAIL visual matrix timeout");done=true;mc.stop();return;}
        mc.options.hideGui=true;
        if(shutdown>0){if(--shutdown==1){mc.getSingleplayerServer().execute(()->{mc.getSingleplayerServer().saveEverything(true,false,true);mc.execute(mc::stop);});done=true;}return;}
        if(!setup){setup=true;prepare(mc);return;}if(!ready)return;
        if(pendingFrame!=null)return;
        if(warmup<100||age==0&&(!ship.isMoving()||Math.abs(measuredSpeed)<.01D)){
            if(++warmup==400){result("FAIL motion warmup: "+ship+" moving="+ship.isMoving()+" speed="+measuredSpeed+" captain="+captain.getVehicle());done=true;mc.stop();}return;
        }
        age++;
        if(activeView>=0)moveCamera(mc,activeView);
        for(int phase=0;phase<2;phase++)for(int view=0;view<4;view++){
            int tick=20+view*12+phase*80;
            if(age==tick)camera(mc,view);
            if(age==tick+8){
                if(!moveCamera(mc,view)){result("FAIL no tracked client ship for capture in scene "+scene);done=true;mc.stop();return;}
                if(phase==0&&(!ship.isMoving()||Math.abs(measuredSpeed)<.01D)){result("FAIL no actual sailing in scene "+scene);done=true;mc.stop();return;}
                if(phase==1&&(!airActual||ship.getY()<120.5D)){result("FAIL no actual airborne climb in scene "+scene);done=true;mc.stop();return;}
                String mode=phase==0?"water":"air";String file=config.shipClass()+"-shape"+config.sails().type()+"-"+mode+"-view"+view+".png";
                pendingFrame=file;pendingMetadata=" layers=16 actualState="+mode+" speed="+measuredSpeed+" y="+ship.getY();
            }
        }
        if(age==160){if(++scene<12)prepare(mc);else{result(frames==96?"PASS 96 actual framebuffer captures: four classes, three shapes, sixteen layers, four views, sailing and flight":"FAIL missing frames "+frames);ready=false;mc.getSingleplayerServer().execute(()->{captain.stopRiding();captain.discard();});shutdown=200;}}
    }
}
