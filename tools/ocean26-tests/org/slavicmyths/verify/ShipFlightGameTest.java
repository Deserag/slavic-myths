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
    /** Actual physical hull -> detached body -> higher lake -> key -> restored hull. */
    @GameTest(template="empty",timeoutTicks=200,batch="flight_four_class_lifecycle")
    public static void fourClassCargoFlightPackingLifecycle(GameTestHelper t){
        var level=t.getLevel();int number=0;
        for(var kind:ShipSectionPlan.ShipClass.values()){
            var marks=new java.util.ArrayList<ShipSailAppearance.Mark>();
            for(int i=0;i<16;i++)marks.add(new ShipSailAppearance.Mark(i%2==0?"slavicmyths:sail_sun":"slavicmyths:sail_moon",i%16));
            var config=ShipBuildConfiguration.initial(kind).withWood("slavicmyths:linden_planks").withSails(new ShipSailAppearance(11,0,marks));
            var anchor=t.absolutePos(new BlockPos(25+number++*180,100,25));
            net.minecraft.nbt.ListTag cargo=new net.minecraft.nbt.ListTag();boolean chestPair=false;
            for(var state:new net.minecraft.world.level.block.state.BlockState[]{
                    org.slavicmyths.infernalfurnace.InfernalFurnace.BLOCK.get().defaultBlockState(),
                    Blocks.CHEST.defaultBlockState(),Blocks.CHEST.defaultBlockState(),Blocks.BARREL.defaultBlockState(),Blocks.RED_BED.defaultBlockState()}){
                if(state.is(Blocks.CHEST)&&chestPair)continue;
                net.minecraft.nbt.ListTag added=null;
                for(int y=1;y<16&&added==null;y++)for(int x=-config.width()/2;x<=config.width()/2&&added==null;x++)for(int z=-config.length()/2;z<=config.length()/2&&added==null;z++){
                    var cell=new BlockPos(x,y,z);var candidate=ShipModularBlockHull.withAddedMovingCargo(level,config,cargo,cell,state);
                    if(candidate==null)continue;
                    if(state.is(Blocks.CHEST)){
                        candidate=ShipModularBlockHull.withAddedMovingCargo(level,config,candidate,cell.east(),state);
                        if(candidate==null)continue;chestPair=true;
                    }
                    added=candidate;
                }
                t.assertTrue(added!=null,"Cannot furnish "+kind+" with "+state);cargo=added;
            }
            // Every storage has a distinguishable inventory; furnace fuel is preserved too.
            int expectedDiamonds=0;
            for(int i=0;i<cargo.size();i++){
                var row=cargo.getCompound(i);String id=row.getString("BlockId");
                if(row.getInt("Kind")==1||row.getInt("Kind")==2){
                    var contents=net.minecraft.core.NonNullList.withSize(27,net.minecraft.world.item.ItemStack.EMPTY);
                    contents.set(0,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND,i+3));expectedDiamonds+=i+3;
                    net.minecraft.world.ContainerHelper.saveAllItems(row.getCompound("BlockEntity"),contents,level.registryAccess());
                }else if(id.equals("slavicmyths:infernal_furnace")){
                    var contents=net.minecraft.core.NonNullList.withSize(3,net.minecraft.world.item.ItemStack.EMPTY);
                    contents.set(1,new net.minecraft.world.item.ItemStack(org.slavicmyths.infernalfurnace.InfernalFurnace.COAL.get(),8));
                    net.minecraft.world.ContainerHelper.saveAllItems(row.getCompound("BlockEntity"),contents,level.registryAccess());
                }
            }
            t.assertTrue(expectedDiamonds>0,"Storage fixture has no valuables "+kind);
            var palette=ShipModularBlockHull.localMotionPalette(config,cargo);
            int minX=palette.keySet().stream().mapToInt(BlockPos::getX).min().orElseThrow()-4,maxX=palette.keySet().stream().mapToInt(BlockPos::getX).max().orElseThrow()+4;
            int minZ=palette.keySet().stream().mapToInt(BlockPos::getZ).min().orElseThrow()-4,maxZ=palette.keySet().stream().mapToInt(BlockPos::getZ).max().orElseThrow()+4;
            for(int x=minX;x<=maxX;x++)for(int z=minZ;z<=maxZ;z++)for(int y=-1;y<=0;y++)level.setBlock(anchor.offset(x,y,z),Blocks.WATER.defaultBlockState(),2);
            t.assertTrue(ShipModularBlockHull.place(level,anchor,0,config,cargo),"Initial hull placement failed "+kind);
            var body=ShipMovingContraption.prepare(level,anchor,0,config);
            t.assertTrue(body!=null&&body.detach(level,anchor),"Cannot detach furnished hull "+kind);
            body.tick(level,new ShipRigidMotion.Control(1,0));
            for(int tick=0;tick<100;tick++)body.tick(level,ShipRigidMotion.Control.IDLE);
            t.assertTrue(body.startFlight(),"Cannot launch "+kind);body.addFlightCoal();
            for(int tick=0;tick<100&&body.height()<anchor.getY()+9;tick++)body.advanceFlight(level,1,false);
            t.assertTrue(body.height()>anchor.getY()+6,"Cannot climb above destination lake "+kind);
            var airborne=ShipMovingContraption.load(body.save());
            t.assertTrue(airborne!=null&&airborne.modularConfiguration().equals(config)&&!airborne.park(level),"Airborne reload/packing guard failed "+kind);
            for(int x=minX;x<=maxX;x++)for(int z=minZ;z<=maxZ;z++)for(int y=4;y<=5;y++)level.setBlock(anchor.offset(x,y,z),Blocks.WATER.defaultBlockState(),2);
            for(int tick=0;tick<240&&airborne.mode()==ShipMovingContraption.TravelMode.AIR;tick++)airborne.advanceFlight(level,-1,false);
            t.assertTrue(airborne.mode()==ShipMovingContraption.TravelMode.WATER&&airborne.waterlineY()==anchor.getY()+5,"Higher lake landing failed "+kind);
            t.assertTrue(airborne.park(level),"Cannot moor after flight "+kind);
            var moored=BlockPos.containing(airborne.pose().x(),airborne.waterlineY(),airborne.pose().z());
            var owner=Ocean26GameTests.player(level,"Lifecycle"+kind,new net.minecraft.world.phys.Vec3(moored.getX()+config.width()+16,moored.getY()+3,moored.getZ()));owner.getAbilities().instabuild=true;
            for(int i=0;i<cargo.size();i++)if(cargo.getCompound(i).getInt("Kind")==1){
                var row=cargo.getCompound(i);var chestPos=moored.offset(row.getInt("X"),row.getInt("Y"),row.getInt("Z"));
                owner.openMenu(level.getBlockState(chestPos).getMenuProvider(level,chestPos));
                t.assertTrue(owner.containerMenu instanceof net.minecraft.world.inventory.ChestMenu menu&&menu.getContainer().getContainerSize()==54,"Double chest menu lost after flight "+kind);
                owner.closeContainer();break;
            }
            long priorDay=level.getDayTime();level.setDayTime(18000L);level.updateSkyBrightness();
            for(int i=0;i<cargo.size();i++){
                var row=cargo.getCompound(i);if(!row.getCompound("State").contains("part"))continue;
                var bedPos=moored.offset(row.getInt("X"),row.getInt("Y"),row.getInt("Z"));
                owner.teleportTo(bedPos.getX()+.5D,bedPos.getY()+.1D,bedPos.getZ()+.5D);
                var sleep=owner.startSleepInBed(bedPos);
                t.assertTrue(sleep.right().isPresent()&&owner.isSleeping(),"Cannot sleep on moored hull "+kind+": "+sleep);
                var respawn=owner.getRespawnPosition();
                t.assertTrue(respawn!=null&&level.getBlockState(respawn).getBlock() instanceof net.minecraft.world.level.block.BedBlock,"Bed created an absent-hull respawn "+kind);
                owner.stopSleepInBed(true,true);break;
            }
            level.setDayTime(priorDay);level.updateSkyBrightness();
            owner.teleportTo(moored.getX()+config.width()+16,moored.getY()+3,moored.getZ());
            var kit=ShipyardModular.build(owner,config);var ship=RaftContent.FIRST_SHIP.get().create(level);ship.initializeNativeHull(moored,0);
            t.assertTrue(ship.loadPacked(kit)&&level.addFreshEntity(ship),"Cannot initialize landed vessel "+kind);
            owner.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,new net.minecraft.world.item.ItemStack(RaftContent.SHIPYARD_KEY.get()));
            t.assertTrue(ship.packWithKey(owner)==net.minecraft.world.InteractionResult.CONSUME,"Key cannot pack after flight "+kind);
            var absentBed=owner.findRespawnPositionAndUseSpawnBlock(false,net.minecraft.world.level.portal.DimensionTransition.DO_NOTHING);
            t.assertTrue(absentBed.missingRespawnBlock(),"Packed-away bed was accepted as an airborne respawn "+kind);
            net.minecraft.world.item.ItemStack packed=net.minecraft.world.item.ItemStack.EMPTY;int vessels=0;
            for(int slot=0;slot<owner.getInventory().getContainerSize();slot++)if(owner.getInventory().getItem(slot).is(RaftContent.FIRST_SHIP_ITEM.get())){packed=owner.getInventory().getItem(slot);vessels+=packed.getCount();}
            t.assertTrue(vessels==1&&ShipyardModular.configuration(packed).equals(config),"Packed vessel duplicated or appearance lost "+kind);
            var restored=RaftContent.FIRST_SHIP.get().create(level);
            t.assertTrue(restored.loadPacked(packed)&&ShipModularBlockHull.place(level,moored,0,config,restored.pendingBlockCargo()),"Cannot re-place packed vessel "+kind);
            int actualDiamonds=0,actualCoal=0,bedParts=0;
            for(var local:ShipModularBlockHull.localMotionPalette(config,restored.pendingBlockCargo()).keySet()){
                var pos=moored.offset(local);if(level.getBlockState(pos).getBlock() instanceof net.minecraft.world.level.block.BedBlock)bedParts++;
                if(level.getBlockEntity(pos) instanceof net.minecraft.world.Container storage)for(int slot=0;slot<storage.getContainerSize();slot++){
                    var item=storage.getItem(slot);if(item.is(net.minecraft.world.item.Items.DIAMOND))actualDiamonds+=item.getCount();if(item.is(org.slavicmyths.infernalfurnace.InfernalFurnace.COAL.get()))actualCoal+=item.getCount();
                }
            }
            t.assertTrue(actualDiamonds==expectedDiamonds&&actualCoal==8&&bedParts==2,"Cargo/fuel/bed changed across full voyage "+kind);
            System.out.println("SHIP_FLIGHT_LIFECYCLE_PASS class="+kind+" layers=16 diamonds="+actualDiamonds+" furnaceCoal="+actualCoal+" beds="+bedParts+" vessels="+vessels+" mooredSleep=true absentBedFallback=true");
            owner.discard();
        }
        t.succeed();
    }

    @GameTest(template="empty",timeoutTicks=120,batch="flight_engine_stack")
    public static void belowDeckHopperFuelConservation(GameTestHelper t){
        var level=t.getLevel();long originalTime=level.getGameTime();
        try{
            for(var kind:new ShipSectionPlan.ShipClass[]{ShipSectionPlan.ShipClass.LARGE,ShipSectionPlan.ShipClass.LARGEST}){
                var config=ShipBuildConfiguration.initial(kind);net.minecraft.nbt.ListTag cargo=null;BlockPos engine=null;
                for(int y=1;y<8&&cargo==null;y++)for(int x=-config.width()/2;x<=config.width()/2&&cargo==null;x++)for(int z=-config.length()/2;z<=config.length()/2&&cargo==null;z++){
                    var cell=new BlockPos(x,y,z);
                    var furnace=ShipModularBlockHull.withAddedMovingCargo(level,config,new net.minecraft.nbt.ListTag(),cell,org.slavicmyths.infernalfurnace.InfernalFurnace.BLOCK.get().defaultBlockState());
                    if(furnace==null)continue;
                    var hopper=ShipModularBlockHull.withAddedMovingCargo(level,config,furnace,cell.above(),Blocks.HOPPER.defaultBlockState());if(hopper==null)continue;
                    cargo=ShipModularBlockHull.withAddedMovingCargo(level,config,hopper,cell.above(2),Blocks.CHEST.defaultBlockState());if(cargo!=null)engine=cell;
                }
                t.assertTrue(cargo!=null&&engine!=null,"No under-deck furnace/hopper/chest stack on "+kind);
                var items=net.minecraft.core.NonNullList.withSize(27,net.minecraft.world.item.ItemStack.EMPTY);
                items.set(0,new net.minecraft.world.item.ItemStack(org.slavicmyths.infernalfurnace.InfernalFurnace.COAL.get(),10));
                net.minecraft.world.ContainerHelper.saveAllItems(cargo.getCompound(2).getCompound("BlockEntity"),items,level.registryAccess());
                var anchor=t.absolutePos(new BlockPos(25,150,25));var body=new net.minecraft.nbt.CompoundTag();
                body.putInt("Version",1);body.putString("TravelMode","WATER");body.putInt("Waterline",anchor.getY());body.putBoolean("Detached",true);body.put("Cargo",cargo);body.put(ShipBuildConfiguration.NBT_KEY,config.save());
                body.putDouble("X",anchor.getX()+.5D);body.putDouble("Z",anchor.getZ()+.5D);body.putDouble("Yaw",0);
                var moving=ShipMovingContraption.load(body);t.assertTrue(moving!=null&&moving.startFlight(),"Engine room flight setup failed");
                var actor=RaftContent.FIRST_SHIP.get().create(level);actor.initializeNativeHull(anchor,0);var tag=new net.minecraft.nbt.CompoundTag();actor.saveWithoutId(tag);
                tag.put("FirstShipMovingBody",moving.save());tag.put(ShipBuildConfiguration.NBT_KEY,config.save());tag.putInt("FirstShipGeometryVersion",9);actor.load(tag);level.addFreshEntity(actor);
                for(int tick=0;tick<18;tick++){level.getServer().getWorldData().overworldData().setGameTime((originalTime/8+tick+1)*8);actor.tick();}
                var saved=new net.minecraft.nbt.CompoundTag();actor.saveWithoutId(saved);var after=saved.getCompound("FirstShipMovingBody");
                int remaining=0;var rows=after.getList("Cargo",10);
                for(int i=0;i<rows.size();i++){
                    var contents=net.minecraft.core.NonNullList.withSize(27,net.minecraft.world.item.ItemStack.EMPTY);
                    net.minecraft.world.ContainerHelper.loadAllItems(rows.getCompound(i).getCompound("BlockEntity"),contents,level.registryAccess());
                    for(var stack:contents)if(stack.is(org.slavicmyths.infernalfurnace.InfernalFurnace.COAL.get()))remaining+=stack.getCount();
                }
                t.assertTrue(after.getDouble("FlightFuel")>0&&remaining==9,"Hopper engine lost/duplicated fuel on "+kind+": remaining="+remaining);
                actor.discard();
            }
        }finally{level.getServer().getWorldData().overworldData().setGameTime(originalTime);}
        t.succeed();
    }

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
        // A flight can arrive at a lake above the original departure waterline.
        for(int x=-10;x<=10;x++) for(int z=-10;z<=10;z++) {
            level.setBlock(origin.offset(x,5,z),Blocks.WATER.defaultBlockState(),2);
            level.setBlock(origin.offset(x,4,z),Blocks.WATER.defaultBlockState(),2);
        }
        var higher=landing.copy(); higher.putDouble("AirY",origin.getY()+5.01D);
        var higherBody=ShipMovingContraption.load(higher);
        higherBody.advanceFlight(level,-1,false);
        t.assertTrue(higherBody.mode()==ShipMovingContraption.TravelMode.WATER
                && higherBody.waterlineY()==origin.getY()+5
                && higherBody.cargo().equals(landingBody.cargo()),"Higher water landing lost mode or cargo");
        var malformed=saved.copy();malformed.remove("AirY");
        t.assertTrue(ShipMovingContraption.load(malformed)==null,"Malformed air height accepted");

        t.succeed();
    }

    @GameTest(template="empty", timeoutTicks=60, batch="flight_cargo")
    public static void furnitureAndBelowDeckFurnace(GameTestHelper t) {
        var world=t.getLevel();
        for (var type : ShipSectionPlan.ShipClass.values()) {
            var config=ShipBuildConfiguration.initial(type);
            int deck=type==ShipSectionPlan.ShipClass.LARGEST ? 12
                    : type==ShipSectionPlan.ShipClass.LARGE ? 11 : (int)FirstShipHull.MAIN_DECK;
            net.minecraft.nbt.ListTag engine=null;
            for(int y=1;y<deck && engine==null;y++)
                for(int x=-config.width()/2;x<=config.width()/2 && engine==null;x++)
                    for(int z=-config.length()/2;z<=config.length()/2 && engine==null;z++) {
                        BlockPos cell=new BlockPos(x,y,z);
                        if (!ShipModularBlockHull.movingCargoCell(config,cell)) continue;
                        engine=ShipModularBlockHull.withAddedMovingCargo(world,config,
                                new net.minecraft.nbt.ListTag(),cell,
                                org.slavicmyths.infernalfurnace.InfernalFurnace.BLOCK.get().defaultBlockState());
                    }
            t.assertTrue(engine!=null,"No valid below-deck engine placement for "+type);
        }
        var config=ShipBuildConfiguration.initial(ShipSectionPlan.ShipClass.SMALL);
        BlockPos first=null;
        for(int y=1;y<15 && first==null;y++)
            for(int x=-3;x<=3 && first==null;x++)
                for(int z=-5;z<=5 && first==null;z++) {
                    var p=new BlockPos(x,y,z);
                    if (ShipModularBlockHull.movingCargoCell(config,p)
                            && ShipModularBlockHull.movingCargoCell(config,p.east())) first=p;
                }
        t.assertTrue(first!=null,"No adjacent furniture cells");
        var facing=net.minecraft.core.Direction.NORTH;
        var chest=Blocks.CHEST.defaultBlockState().setValue(net.minecraft.world.level.block.ChestBlock.FACING,facing);
        var one=ShipModularBlockHull.withAddedMovingCargo(world,config,new net.minecraft.nbt.ListTag(),first,chest);
        var pair=ShipModularBlockHull.withAddedMovingCargo(world,config,one,first.east(),chest,true);
        t.assertTrue(pair!=null && pair.size()==2,"Double chest placement lost cargo");
        var palette=ShipModularBlockHull.localMotionPalette(config,pair);
        var property=net.minecraft.world.level.block.ChestBlock.TYPE;
        var single=net.minecraft.world.level.block.state.properties.ChestType.SINGLE;
        t.assertTrue(palette.get(first).getValue(property)!=single && palette.get(first.east()).getValue(property)!=single,
                "Double chest was not joined");
        var reduced=ShipModularBlockHull.withoutMovingBlock(config,pair,first);
        t.assertTrue(reduced!=null && reduced.size()==1
                && ShipModularBlockHull.localMotionPalette(config,reduced).get(first.east()).getValue(property)==single,
                "Remaining chest did not become single");
        var bed=Blocks.RED_BED.defaultBlockState().setValue(net.minecraft.world.level.block.BedBlock.FACING,
                net.minecraft.core.Direction.EAST);
        var beds=ShipModularBlockHull.withAddedMovingCargo(world,config,new net.minecraft.nbt.ListTag(),first,bed);
        t.assertTrue(beds!=null && beds.size()==2,"A bed must have exactly two cells");
        var bedPalette=ShipModularBlockHull.localMotionPalette(config,beds);
        t.assertTrue(bedPalette.get(first).getValue(net.minecraft.world.level.block.BedBlock.PART)
                        ==net.minecraft.world.level.block.state.properties.BedPart.FOOT
                && bedPalette.get(first.east()).getValue(net.minecraft.world.level.block.BedBlock.PART)
                        ==net.minecraft.world.level.block.state.properties.BedPart.HEAD,"Invalid bed parts");
        t.assertTrue(ShipModularBlockHull.withoutMovingBlock(config,beds,first.east()).isEmpty(),
                "Bed breaking left a second bed");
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
        level.setBlock(origin.above(3),Blocks.AIR.defaultBlockState(),2);
        level.setBlock(origin.offset(-2,-1,0),Blocks.STONE.defaultBlockState(),2);
        level.setBlock(origin.offset(2,-1,0),Blocks.STONE.defaultBlockState(),2);
        var landed=new ShipRigidMotion.SpatialPose(from.x(),origin.getY()+.02D,from.z(),0,0,0);
        t.assertTrue(ShipMovingClearance.groundedForPacking(level,landed,palette),"Supported dry landing not packable");
        t.assertTrue(!ShipMovingClearance.groundedForPacking(level,from,palette),"Hover incorrectly accepted as landing");
        level.setBlock(origin.offset(-2,-1,0),Blocks.AIR.defaultBlockState(),2);
        t.assertTrue(!ShipMovingClearance.groundedForPacking(level,landed,palette),"Unsupported hull accepted as landed");
        t.succeed();
    }
}
