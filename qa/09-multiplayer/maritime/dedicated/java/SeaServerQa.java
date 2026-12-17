package org.slavicmyths.verify;
import java.nio.file.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slavicmyths.ships.*;

@EventBusSubscriber(modid="slavicmyths")
public final class SeaServerQa {
    private static final String A="QaPlayerA",B="QaPlayerB";
    private static int ticks,stage,requestedAt,ackedAt,passed,failed;
    private static boolean initialized,done;
    private static UUID ua,ub,shipId;
    private static FirstShipEntity ship;
    private static BlockPos anchor,cargoCell;
    private static ShipBuildConfiguration config;
    private static double startX,startZ,crewX,crewZ,crewY;
    private static final List<String> rows=new ArrayList<>();
    private static void require(boolean valid,String message){if(!valid)throw new IllegalStateException(message);}
    private static void check(String id,boolean ok,String detail){rows.add((ok?"PASS ":"FAIL ")+id+" "+detail);if(ok)passed++;else failed++;System.out.println("SEA_QA_RESULT "+rows.getLast());}
    private static void write(Path file,String text)throws Exception{var tmp=file.resolveSibling(file.getFileName()+".tmp");Files.writeString(tmp,text);Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);}
    private static void ask(Path dir,int next,String action)throws Exception{stage=next;requestedAt=ticks;ackedAt=0;write(dir.resolve("request.txt"),stage+"|"+ship.getId()+"|"+ship.getUUID()+"|"+action);}
    private static boolean ackOne(Path dir,ServerPlayer p,UUID id,String action)throws Exception{
        var path=dir.resolve("ack-"+stage+"-"+p.getScoreboardName()+".txt");if(!Files.isRegularFile(path))return false;
        String row=Files.readString(path),prefix=stage+"|"+id+"|"+shipId+"|"+action+"|";
        require(row.equals(prefix+"true")||row.equals(prefix+"false"),"bad ship client receipt "+row);return true;
    }
    private static boolean ack(Path dir,ServerPlayer a,ServerPlayer b,String action)throws Exception{
        if(!ackOne(dir,a,ua,action)||!ackOne(dir,b,ub,action)){require(ticks-requestedAt<1600,"no client receipt stage="+stage);return false;}
        if(ackedAt==0){ackedAt=ticks;return false;}return ticks-ackedAt>=30;
    }
    private static int cargo(ServerLevel w,Item item){
        ListTag cargo;
        if(ship.isMoving()){
            var tag=new CompoundTag();ship.saveWithoutId(tag);var body=ShipMovingContraption.load(tag.getCompound("FirstShipMovingBody"));require(body!=null,"missing saved moving body");cargo=body.cargo();
        }else cargo=ShipModularBlockHull.packForKey(w,ship.blockAnchor(),ship.quarterTurns(),ship.modularConfiguration());
        if(cargo==null)return -1;
        int n=0,matching=0;
        for(var raw:cargo){var row=(CompoundTag)raw;if(row.getInt("X")!=cargoCell.getX()||row.getInt("Y")!=cargoCell.getY()||row.getInt("Z")!=cargoCell.getZ())continue;
            matching++;var stacks=NonNullList.withSize(27,ItemStack.EMPTY);ContainerHelper.loadAllItems(row.getCompound("BlockEntity"),stacks,w.registryAccess());n+=stacks.stream().filter(s->s.is(item)).mapToInt(ItemStack::getCount).sum();}
        return matching==1?n:-1;
    }
    private static String xyz(BlockPos p){return p.getX()+","+p.getY()+","+p.getZ();}
    private static BlockPos parse(String s){var v=s.split(",");return new BlockPos(Integer.parseInt(v[0]),Integer.parseInt(v[1]),Integer.parseInt(v[2]));}
    private static FirstShipHull.Point local(ServerPlayer p){return FirstShipHull.toLocal(p.getX(),p.getZ(),ship.getX(),ship.getZ(),ship.shipYaw());}
    private static boolean supportProbe(ServerLevel w){
        var probe=net.neoforged.neoforge.common.util.FakePlayerFactory.get(w,
            new com.mojang.authlib.GameProfile(UUID.randomUUID(),"SeaSupportQA"));
        probe.getAbilities().flying=false;
        var point=FirstShipHull.toWorld(crewX,crewZ,ship.getX(),ship.getZ(),ship.getYRot());
        probe.setPos(point.x(),ship.getY()+crewY,point.z());
        boolean onDeck=ShipDynamicCollision.supportedWalker(probe);
        probe.setPos(point.x(),ship.getY()+crewY+30,point.z());
        boolean inAir=ShipDynamicCollision.supportedWalker(probe);
        probe.setPos(ship.getX()+100,ship.getY()+crewY,ship.getZ()+100);
        boolean outside=ShipDynamicCollision.supportedWalker(probe);
        System.out.println("SEA_SUPPORT_PROBE deck="+onDeck+" air="+inAir+" outside="+outside);
        return onDeck&&!inAir&&!outside;
    }
    private static String pose(ServerPlayer p){return "world="+p.position()+" local="+local(p)+" relativeY="+(p.getY()-ship.getY())+" grounded="+p.onGround()+" velocity="+p.getDeltaMovement()+" floor="+ShipDeckContact.contactFloor(ship,local(p).x(),local(p).z(),p.getY())+" support="+ShipDynamicCollision.supportedWalker(p)+" ship="+ship.position()+" yaw="+ship.shipYaw()+" moving="+ship.isMoving()+" speed="+ship.serverMovingSpeed();}
    private static boolean crew(ServerPlayer p){var l=local(p);return Math.abs(l.x()-crewX)<1.25&&Math.abs(l.z()-crewZ)<1.25&&Math.abs(p.getY()-ship.getY()-crewY)<1.0&&p.getVehicle()!=ship;}
    private static void finish(net.minecraft.server.MinecraftServer server,Path dir,String phase)throws Exception{done=true;write(dir.resolve(phase+"-result.txt"),String.join("\n",rows)+"\nSEA_QA_COMPLETE "+phase+"\n");server.halt(false);}
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        String root=System.getProperty("slavicmyths.seaqa");if(root==null||done)return;
        ticks++;var server=e.getServer();var dir=Path.of(root);
        try{
            require(server.isDedicatedServer()&&ticks<24000,"suite deadline");
            var a=server.getPlayerList().getPlayerByName(A);var b=server.getPlayerList().getPlayerByName(B);
            if(a==null||b==null){require(!initialized,"unexpected disconnect");return;}
            var w=server.overworld();boolean restart=Files.exists(dir.resolve("restart-mode"));
            if(!initialized){
                require(!a.getUUID().equals(b.getUUID())&&!a.connection.getConnection().isMemoryConnection()&&!b.connection.getConnection().isMemoryConnection(),"two TCP clients required");
                if(restart){
                    var data=Files.readAllLines(dir.resolve("checkpoint.txt"));ua=UUID.fromString(data.get(0));ub=UUID.fromString(data.get(1));shipId=UUID.fromString(data.get(2));anchor=parse(data.get(3));cargoCell=parse(data.get(4));var vals=data.get(5).split(",");crewX=Double.parseDouble(vals[0]);crewZ=Double.parseDouble(vals[1]);crewY=Double.parseDouble(vals[2]);
                    require(a.getUUID().equals(ua)&&b.getUUID().equals(ub),"player identity changed");
                    var entity=w.getEntity(shipId);
                    if(!(entity instanceof FirstShipEntity found)){require(ticks<5000,"saved ship not loaded");return;}
                    ship=found;config=ship.modularConfiguration();initialized=true;
                    check("SEA-06",config!=null&&config.shipClass()==ShipSectionPlan.ShipClass.MEDIUM&&ship.isNativeHull(),"same ship UUID and modular configuration restored");
                    check("SEA-07",cargo(w,Items.DIAMOND)==7&&cargo(w,Items.GOLD_INGOT)==13,"physical ship cargo restored exactly");
                    System.out.println("SEA_RESTART_INITIAL captain="+(a.getVehicle()==ship)+" B "+pose(b));
                    ask(dir,20,"observe");return;
                }
                ua=a.getUUID();ub=b.getUUID();w.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,server);
                var spawn=w.getSharedSpawnPos();anchor=new BlockPos(spawn.getX(),64,spawn.getZ());
                for(int x=-26;x<=26;x++)for(int z=-38;z<=38;z++){var p=anchor.offset(x,0,z);w.setBlock(p.below(),Blocks.WATER.defaultBlockState(),2);w.setBlock(p,Blocks.WATER.defaultBlockState(),2);}
                config=ShipBuildConfiguration.initial(ShipSectionPlan.ShipClass.MEDIUM).resize(1,1).withDecks(2).withBridge(true);
                a.setGameMode(GameType.CREATIVE);var item=ShipyardModular.build(a,config);require(!item.isEmpty(),"ship fixture build");a.setGameMode(GameType.SURVIVAL);b.setGameMode(GameType.SURVIVAL);
                ship=RaftContent.FIRST_SHIP.get().create(w);require(ship!=null,"ship factory");ship.initializeNativeHull(anchor,0);ship.enableSmoothMotion();
                require(ship.loadPacked(item)&&ShipModularBlockHull.place(w,anchor,0,config,ship.pendingBlockCargo())&&w.addFreshEntity(ship),"native hull placement");shipId=ship.getUUID();
                cargoCell=null;
                for(int z=-4;z<=4&&cargoCell==null;z++)for(int x=2;x<=4&&cargoCell==null;x++){var c=new BlockPos(x,5,z);var at=FirstShipBlockHull.world(anchor,0,x,5,z);if(ShipModularBlockHull.movingCargoCell(config,c)&&w.getBlockState(at).isAir()&&w.getBlockState(at.below()).isSolid())cargoCell=c;}
                require(cargoCell!=null,"no valid chest fixture cell");
                var pos=FirstShipBlockHull.world(anchor,0,cargoCell.getX(),cargoCell.getY(),cargoCell.getZ());require(w.setBlockAndUpdate(pos,Blocks.CHEST.defaultBlockState()),"chest placement");var chest=(ChestBlockEntity)w.getBlockEntity(pos);require(chest!=null,"chest fixture");chest.setItem(0,new ItemStack(Items.DIAMOND,7));chest.setItem(1,new ItemStack(Items.GOLD_INGOT,13));chest.setChanged();
                crewX=2;crewZ=-config.length()/2+5;crewY=9.02;require(ShipDeckContact.supports(ship,crewX,crewZ,2),"crew deck fixture");
                a.teleportTo(w,ship.getX(),ship.getY()+ship.helmSeatHeight(),ship.getZ()+ship.helmSeatZ()+1.25,0,0);
                b.teleportTo(w,ship.getX()+crewX,ship.getY()+crewY,ship.getZ()+crewZ,0,0);
                startX=ship.getX();startZ=ship.getZ();initialized=true;ask(dir,1,"deny");return;
            }
            if(initialized&&ship!=null&&(stage==1||stage==2||stage==3||stage==20)&&(ticks-requestedAt)%10==0)System.out.println("SEA_POSE stage="+stage+" tick="+ticks+" B "+pose(b));
            if(stage==1&&ack(dir,a,b,"deny")){
                check("SEA-01",!ship.isMoving()&&Math.hypot(ship.getX()-startX,ship.getZ()-startZ)<.01,"non-captain network command rejected");
                require(crew(b),"Guest already outside intended deck fixture before motion: "+pose(b));
                require(a.startRiding(ship),"captain could not mount native hull");ask(dir,2,"forward");return;
            }
            if(stage==2&&ack(dir,a,b,"forward")){
                check("SEA-02",ship.isMoving()&&Math.hypot(ship.getX()-startX,ship.getZ()-startZ)>.1,"client forward input detaches and moves native ship");
                boolean physicalProbe=supportProbe(w);
                check("SEA-03",a.getVehicle()==ship&&ship.getFirstPassenger()==a&&crew(b)&&physicalProbe,"captain mounted, second client carried, actual moving support accepts deck and rejects air; B local="+local(b)+" y="+(b.getY()-ship.getY()));
                check("SEA-04",cargo(w,Items.DIAMOND)==7&&cargo(w,Items.GOLD_INGOT)==13,"moving palette preserves chest inventory");ask(dir,3,"observe");return;
            }
            if(stage==3&&ack(dir,a,b,"observe")){
                check("SEA-05",ship.isAlive()&&a.getVehicle()==ship&&crew(b)&&ShipDynamicCollision.supportedWalker(b),"both clients observe same hull and crew physically supported before shutdown");
                write(dir.resolve("checkpoint.txt"),String.join("\n",ua.toString(),ub.toString(),shipId.toString(),xyz(anchor),xyz(cargoCell),crewX+","+crewZ+","+crewY)+"\n");finish(server,dir,"initial");return;
            }
            if(stage==20&&ack(dir,a,b,"observe")){
                check("SEA-08",a.getVehicle()==ship&&ship.getFirstPassenger()==a&&crew(b),"captain seat and crew deck position restored without fixture teleport; B "+pose(b));
                check("SEA-09",ship.isAlive()&&w.getEntitiesOfClass(FirstShipEntity.class,ship.getBoundingBox().inflate(40),v->v.getUUID().equals(shipId)).size()==1,"both clients see one persisted ship");finish(server,dir,"restart");
            }
        }catch(Throwable failure){failure.printStackTrace();done=true;try{write(dir.resolve("failure.txt"),"stage="+stage+" "+failure);}catch(Exception ignored){}server.halt(false);}
    }
}
