package org.slavicmyths.verify;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.slavicmyths.ships.*;

@GameTestHolder("slavicmyths_ship_flight")
@PrefixGameTestTemplate(false)
public final class ShipFlightGameTest {
    @GameTest(template="empty", timeoutTicks=60, batch="flight_body")
    public static void flyingBodyReloadAndStop(GameTestHelper t) {
        var level=t.getLevel(); var origin=t.absolutePos(new BlockPos(10,100,10));
        var config=ShipBuildConfiguration.initial(ShipSectionPlan.ShipClass.SMALL);
        net.minecraft.nbt.ListTag cargo=null;
        for(int y=1;y<20 && cargo==null;y++) for(int x=-2;x<=2 && cargo==null;x++) for(int z=-3;z<=3 && cargo==null;z++)
            cargo=ShipModularBlockHull.withAddedMovingCargo(level, config, new net.minecraft.nbt.ListTag(),
                new BlockPos(x,y,z),org.slavicmyths.infernalfurnace.InfernalFurnace.BLOCK.get().defaultBlockState());
        t.assertTrue(cargo!=null,"Cannot attach existing infernal furnace");
        var tag=new net.minecraft.nbt.CompoundTag();
        tag.putInt("Version",1);tag.putString("TravelMode","WATER");tag.putInt("Waterline",origin.getY());
        tag.putInt("OriginalTurn",0);tag.putBoolean("Detached",true);tag.put("Cargo",cargo);
        tag.put(ShipBuildConfiguration.NBT_KEY,config.save());
        tag.putDouble("X",origin.getX()+.5D);tag.putDouble("Z",origin.getZ()+.5D);tag.putDouble("Yaw",0D);
        var body=ShipMovingContraption.load(tag);
        t.assertTrue(body!=null && body.startFlight(),"Flight start rejected");
        body.addFlightCoal();
        double start=body.height();
        for(int n=0;n<40;n++) body.advanceFlight(level,1,false);
        t.assertTrue(body.height()>start+2D,"Powered ship failed to climb");
        var saved=body.save();var restored=ShipMovingContraption.load(saved);
        t.assertTrue(restored!=null && restored.height()==body.height()
            && restored.cargo().equals(body.cargo()) && restored.save().getDouble("FlightFuel")==saved.getDouble("FlightFuel"),"Flight reload lost state");
        t.assertTrue(!restored.park(level),"Air ship materialized world blocks");
        var entity=RaftContent.FIRST_SHIP.get().create(level);
        entity.initializeNativeHull(origin,0);
        var entityTag=new net.minecraft.nbt.CompoundTag();entity.saveWithoutId(entityTag);
        var fueled=saved.copy();fueled.putDouble("FlightFuel",0D);
        var stores=fueled.getList("Cargo",10);
        var items=net.minecraft.core.NonNullList.withSize(3,net.minecraft.world.item.ItemStack.EMPTY);
        items.set(1,new net.minecraft.world.item.ItemStack(org.slavicmyths.infernalfurnace.InfernalFurnace.COAL.get(),2));
        net.minecraft.world.ContainerHelper.saveAllItems(stores.getCompound(0).getCompound("BlockEntity"),items,level.registryAccess());
        entityTag.put("FirstShipMovingBody",fueled);entityTag.put(ShipBuildConfiguration.NBT_KEY,config.save());
        entityTag.putInt("FirstShipGeometryVersion",9);entity.load(entityTag);level.addFreshEntity(entity);
        var captain=Ocean26GameTests.player(level,"FlightCaptain",entity.position());
        var crew=Ocean26GameTests.player(level,"FlightCrew",entity.position());
        boolean supported=false;
        for(int x=-2;x<=2 && !supported;x++) for(int z=-3;z<=3 && !supported;z++) {
            if(!ShipDeckContact.supports(entity,x,z,0)) continue;
            crew.setPos(entity.getX()+x,entity.getY()+ShipDeckContact.height(config,0)+.02D,entity.getZ()+z);
            supported=true;
        }
        t.assertTrue(supported && captain.startRiding(entity,true),"Cannot establish flight crew");
        double crewOffset=crew.getY()-entity.getY();
        for(int n=0;n<30;n++) {
            t.assertTrue(entity.flightHelm(captain,FirstShipNetwork.LIFT_UP),"Mounted flight input rejected");
            entity.tick();
            t.assertTrue(Math.abs(crew.getY()-entity.getY()-crewOffset)<.03D,"Crew detached vertically");
        }
        var after=new net.minecraft.nbt.CompoundTag();entity.saveWithoutId(after);
        var savedBody=after.getCompound("FirstShipMovingBody");
        t.assertTrue(savedBody.getDouble("FlightFuel")>0D,"Furnace coal did not power entity");
        var remaining=net.minecraft.core.NonNullList.withSize(3,net.minecraft.world.item.ItemStack.EMPTY);
        net.minecraft.world.ContainerHelper.loadAllItems(savedBody.getList("Cargo",10).getCompound(0).getCompound("BlockEntity"),remaining,level.registryAccess());
        t.assertTrue(remaining.get(1).getCount()==1,"Flight coal duplicated or consumed twice");
        captain.discard();crew.discard();entity.discard();

        saved.putDouble("FlightFuel",0D);restored=ShipMovingContraption.load(saved);
        var before=restored.pose();
        restored.tick(level,new ShipRigidMotion.Control(1,1));
        t.assertTrue(restored.pose().equals(before),"Fuel-free horizontal movement");
        for(int x=-10;x<=10;x++) for(int z=-10;z<=10;z++) {
            level.setBlock(origin.offset(x,0,z),Blocks.WATER.defaultBlockState(),2);
            level.setBlock(origin.offset(x,-1,z),Blocks.WATER.defaultBlockState(),2);
        }
        var landing=saved.copy();landing.putDouble("AirY",origin.getY()+.01D);
        landing.putDouble("VerticalSpeed",-.08D);landing.putDouble("FlightFuel",.5D);
        var landingBody=ShipMovingContraption.load(landing);
        landingBody.advanceFlight(level,-1,false);
        t.assertTrue(landingBody.mode()==ShipMovingContraption.TravelMode.WATER
            && landingBody.height()==origin.getY(),"Fractional descent skipped safe water landing");
        var malformed=saved.copy();malformed.remove("AirY");
        t.assertTrue(ShipMovingContraption.load(malformed)==null,"Malformed air height accepted");

        t.succeed();
    }

    @GameTest(template="empty", timeoutTicks=40, batch="flight_kernel")
    public static void emergencyGaps(GameTestHelper t) {
        for (int gap : new int[]{10,5,3,1}) {
            double y = 100D + gap, velocity = 0D;
            for (int tick=0; tick<300; tick++) {
                var step = ShipAirMotion.advance(y, velocity, 0, false, 100D,
                    (from,to) -> to >= 100D);
                t.assertTrue(step.y() <= y && step.y() >= Math.min(102D,100D+gap), "Unsafe emergency descent gap="+gap);
                y=step.y(); velocity=step.velocity();
            }
            t.assertTrue(Math.abs(y-(100D+Math.min(gap,2)))<1E-7, "Wrong stopping height gap="+gap);
        }
        t.succeed();
    }
    @GameTest(template="empty", timeoutTicks=40, batch="flight_kernel")
    public static void blockedRiseAndFuel(GameTestHelper t) {
        var step=ShipAirMotion.advance(100D,.12D,1,true,90D,(from,to)->false);
        t.assertTrue(step.y()==100D && step.velocity()==0D && step.blocked(), "Ceiling penetration");
        double base=ShipAirMotion.fuelPerTick(1D,0D,true,false);
        t.assertTrue(ShipAirMotion.fuelPerTick(2D,0D,true,false)==2D*base,"Size ignored");
        t.assertTrue(ShipAirMotion.fuelPerTick(1D,.35D,true,false)<base,"Sails ignored");
        t.assertTrue(ShipAirMotion.fuelPerTick(1D,.35D,false,false)==base,"Sails lift for free");
        t.succeed();
    }
    @GameTest(template="empty", timeoutTicks=40, batch="flight_collision")
    public static void edgeAndFractionalCollision(GameTestHelper t) {
        var level=t.getLevel(); var origin=t.absolutePos(new BlockPos(4,8,4));
        for(int x=-4;x<=4;x++) for(int z=-4;z<=4;z++) for(int y=-2;y<=7;y++)
            level.setBlock(origin.offset(x,y,z),Blocks.AIR.defaultBlockState(),2);
        var palette=Map.of(new BlockPos(-2,0,0),Blocks.OAK_PLANKS.defaultBlockState(),
            new BlockPos(2,0,0),Blocks.OAK_PLANKS.defaultBlockState());
        var from=new ShipRigidMotion.SpatialPose(origin.getX()+.5D,origin.getY()+.5D,origin.getZ()+.5D,0,0,0);
        var to=new ShipRigidMotion.SpatialPose(from.x(),from.y()-.08D,from.z(),0,0,0);
        t.assertTrue(ShipMovingClearance.clearAirSweep(level,from,to,palette),"Empty air blocked");
        for (int gap : new int[]{10,5,3,1}) {
            BlockPos ground = origin.offset(2,-gap,0);
            level.setBlock(ground,Blocks.STONE.defaultBlockState(),2);
            // Top of the obstacle is ground.y+1; the hull lower face is fractional.
            double contact=ShipMovingClearance.airContactHeight(level,from,palette);
            t.assertTrue(contact >= ground.getY()+1D,"Corner obstacle absent from contact floor");
            double y=from.y(),velocity=0D;
            for(int n=0;n<300;n++) {
                final double horizontalX=from.x(),horizontalZ=from.z();
                var step=ShipAirMotion.advance(y,velocity,0,false,contact,
                    (a,b)->ShipMovingClearance.clearAirSweep(level,
                        new ShipRigidMotion.SpatialPose(horizontalX,a,horizontalZ,0,0,0),
                        new ShipRigidMotion.SpatialPose(horizontalX,b,horizontalZ,0,0,0),palette));
                t.assertTrue(step.y()<=y,"Emergency descent rose gap="+gap);
                y=step.y();velocity=step.velocity();
            }
            t.assertTrue(Math.abs(y-Math.min(from.y(),contact+2D))<1E-7,"World obstacle stopping gap="+gap);
            level.setBlock(ground,Blocks.AIR.defaultBlockState(),2);
        }
        level.setBlock(origin.offset(2,0,0),Blocks.STONE.defaultBlockState(),2);
        t.assertTrue(!ShipMovingClearance.clearAirSweep(level,from,to,palette),"Hull edge passed through stone");
        level.setBlock(origin.offset(2,0,0),Blocks.AIR.defaultBlockState(),2);
        level.setBlock(origin.above(3),Blocks.STONE.defaultBlockState(),2);
        t.assertTrue(!ShipMovingClearance.clearAirSweep(level,from,to,palette),"Crew headroom ignored");
        t.succeed();
    }
}
