package org.slavicmyths.hellqa;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.slavicmyths.world.dimensions.end.academy.AcademyMainPlan;
import org.slavicmyths.worldgen.AcademyGenerationJobs;
import org.slavicmyths.furniture.Furniture;

/** Actual registered block states, shape updates, and block entities in a disposable game-test world. */
@GameTestHolder("slavicmyths_hellqa")
@PrefixGameTestTemplate(false)
public final class AcademyNativeQA {
    private static void check(boolean yes,String message){if(!yes)throw new GameTestAssertException(message);}
    private static void place(GameTestHelper t,AcademyMainPlan p,BlockPos target,int x,int y,int z){
        var desired=AcademyGenerationJobs.plannedState(p,x,y,z);
        var w=t.getLevel();
        if(!w.getBlockState(target).equals(desired))check(w.setBlock(target,desired,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE),"placement failed "+target);
    }
    @GameTest(template="empty",timeoutTicks=200)
    public static void academyFixtures(GameTestHelper t){
        var w=t.getLevel();var p=new AcademyMainPlan(581L);
        var origin=t.absolutePos(new BlockPos(2,2,2));
        // Real gallery floor and connected brass fence.
        var rail=origin;
        for(int i=-1;i<=1;i++){place(t,p,rail.offset(i,-1,0),i,10,3);place(t,p,rail.offset(i,0,0),i,11,3);}
        // Two halves of a generated dark-oak door, placed in the same order as the preview builder.
        var door=origin.offset(0,0,4);
        place(t,p,door.below(),31,0,4);place(t,p,door,31,1,4);place(t,p,door.above(),31,2,4);
        // Actual table and usable chair from a generated lecture room.
        var table=origin.offset(0,0,8);var chair=table.north();
        place(t,p,table.below(),27,11,10);place(t,p,chair.below(),27,11,9);
        place(t,p,table,27,12,10);place(t,p,chair,27,12,9);
        var sign=origin.offset(4,0,4);
        place(t,p,sign.south(),34,3,4);place(t,p,sign,34,3,3);
        var crystal=origin.offset(5,0,6);place(t,p,crystal,0,59,0);
        var orrery=origin.offset(5,0,8);place(t,p,orrery,27,22,12);
        var rune=origin.offset(5,-1,10);place(t,p,rune,0,50,10);
        var layers=java.util.List.of(new net.minecraft.world.level.levelgen.flat.FlatLayerInfo(1,Blocks.BEDROCK),new net.minecraft.world.level.levelgen.flat.FlatLayerInfo(120,Blocks.STONE),new net.minecraft.world.level.levelgen.flat.FlatLayerInfo(1,Blocks.CHISELED_DEEPSLATE),new net.minecraft.world.level.levelgen.flat.FlatLayerInfo(3,Blocks.DIRT),new net.minecraft.world.level.levelgen.flat.FlatLayerInfo(1,Blocks.GRASS_BLOCK));
        check(org.slavicmyths.worldgen.AcademyTestWorld.matchesLayers(layers),"academy preset signature");
        check(!org.slavicmyths.worldgen.AcademyTestWorld.matchesLayers(layers.subList(0,4)),"ordinary flat accepted");
        var persisted=new org.slavicmyths.worldgen.AcademyTestWorld.State();
        persisted.phase(org.slavicmyths.worldgen.AcademyTestWorld.COMPLETE);
        check(org.slavicmyths.worldgen.AcademyTestWorld.State.load(persisted.save(new net.minecraft.nbt.CompoundTag(),w.registryAccess())).phase()==org.slavicmyths.worldgen.AcademyTestWorld.COMPLETE,"academy saved phase");
        var campus=new org.slavicmyths.world.dimensions.end.academy.AcademyCampusPlan(581L);
        int cx=org.slavicmyths.world.dimensions.end.academy.AcademyCampusPlan.TRAINING_X,hy=campus.trainingHeight();
        var dummy=origin.offset(7,0,2);
        var lowerDummy=AcademyGenerationJobs.plannedState(campus,cx+20,hy+1,8);
        var upperDummy=AcademyGenerationJobs.plannedState(campus,cx+20,hy+2,8);
        w.setBlock(dummy.below(),Blocks.POLISHED_BLACKSTONE.defaultBlockState(),2);
        check(w.setBlock(dummy,lowerDummy,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE),"training dummy placement");
        check(w.getBlockState(dummy.above()).equals(upperDummy),"automatic upper dummy half");
        var rack=origin.offset(7,0,4);
        var rackState=AcademyGenerationJobs.plannedState(campus,cx+37,hy+1,-9);
        check(w.setBlock(rack,rackState,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE),"training weapon rack placement");
        int lx=org.slavicmyths.world.dimensions.end.academy.AcademyCampusPlan.LIBRARY_X,ly=campus.libraryHeight();
        var libraryShelf=origin.offset(7,0,6);var libraryCase=origin.offset(7,0,8);var libraryAtlas=origin.offset(7,0,10);
        var shelfState=AcademyGenerationJobs.plannedState(campus,lx+26,ly+2,9);
        var caseState=AcademyGenerationJobs.plannedState(campus,lx-33,ly-9,-30);
        var atlasState=AcademyGenerationJobs.plannedState(campus,lx+36,ly+21,-16);
        check(w.setBlock(libraryShelf,shelfState,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE),"library shelf placement");
        check(w.setBlock(libraryCase,caseState,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE),"library display placement");
        check(w.setBlock(libraryAtlas,atlasState,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE),"library atlas placement");
        var src=w.getServer().createCommandSourceStack().withLevel(w).withPermission(2);
        for(String command:new String[]{"slavicmyths dev generate academy_main","slavicmyths dev generate academy_main 5000 200 5000","slavicmyths dev generate academy","slavicmyths dev generate academy 5000 200 5000"}){
            var parsed=w.getServer().getCommands().getDispatcher().parse(command,src);
            check(!parsed.getReader().canRead()&&parsed.getContext().getCommand()!=null,"academy command "+command);
        }
        t.runAfterDelay(3,()->{
            var middle=w.getBlockState(rail);
            check(middle.getBlock() instanceof FenceBlock,"missing brass fence");
            check(middle.getValue(BlockStateProperties.WEST)&&middle.getValue(BlockStateProperties.EAST),"unconnected gallery fence");
            var lower=w.getBlockState(door);var upper=w.getBlockState(door.above());
            check(lower.is(Blocks.DARK_OAK_DOOR)&&upper.is(Blocks.DARK_OAK_DOOR),"missing door halves");
            check(lower.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF)==DoubleBlockHalf.LOWER&&upper.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF)==DoubleBlockHalf.UPPER,"incorrect door halves");
            check(lower.canSurvive(w,door)&&upper.canSurvive(w,door.above()),"unsupported door");
            check(w.getBlockState(table).is(Furniture.get("blackwood_table"))&&w.getBlockEntity(table)!=null,"real table and tile entity");
            check(w.getBlockState(chair).is(Furniture.get("blackwood_chair")),"real chair");
            check(w.getBlockState(sign).is(Blocks.DARK_OAK_WALL_SIGN)&&w.getBlockEntity(sign) instanceof net.minecraft.world.level.block.entity.SignBlockEntity,"room sign");
            check(w.getBlockState(sign).canSurvive(w,sign),"sign support");
            check(w.getBlockState(crystal).is(org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.CORE.get()),"registered arcane core");
            check(w.getBlockState(orrery).is(org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.ORRERY.get()),"registered research instrument");
            check(w.getBlockState(rune).is(org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.RUNE.get()),"registered rune tile");
            check(w.getBlockState(dummy).equals(lowerDummy)&&w.getBlockState(dummy.above()).equals(upperDummy),"dummy survived");
            check(w.getBlockState(rack).is(Furniture.get("blackwood_weapon_rack"))&&w.getBlockEntity(rack)!=null,"weapon rack tile");
            check(w.getBlockState(libraryShelf).is(org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.LIBRARY_SHELF.get()),"library bookcase");
            check(w.getBlockState(libraryShelf).getValue(RotatedPillarBlock.AXIS)==net.minecraft.core.Direction.Axis.X,"shelf axis");
            check(w.getBlockState(libraryCase).is(org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.LIBRARY_CASE.get()),"library manuscript display");
            check(w.getBlockState(libraryAtlas).is(org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.LIBRARY_ATLAS.get()),"library atlas");
            System.out.println("ACADEMY_NATIVE_FIXTURES_PASS connected rail, door, table tile, chair, room sign, crystal, orrery, rune tile, command");
            t.succeed();
        });
    }
    @GameTest(template="empty",timeoutTicks=200)
    public static void academyAlchemyFixtures(GameTestHelper t){
        var w=t.getLevel();
        var p=new org.slavicmyths.world.dimensions.end.academy.AcademyAlchemyPlan(581L);
        var plant=t.absolutePos(new BlockPos(2,2,2));
        var planter=AcademyGenerationJobs.plannedState(p,52,1,7);
        var pot=AcademyGenerationJobs.plannedState(p,52,2,7);
        check(planter.is(Blocks.MOSS_BLOCK)&&pot.getBlock() instanceof FlowerPotBlock,"conservatory planter palette");
        check(w.setBlock(plant.below(),planter,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE),"planter placement");
        check(w.setBlock(plant,pot,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE)&&pot.canSurvive(w,plant),"potted plant placement");
        var channel=t.absolutePos(new BlockPos(6,2,6));
        for(int i=0;i<2;i++){
            var cell=channel.south(i);
            w.setBlock(cell.below(),AcademyGenerationJobs.plannedState(p,70,0,6+i),2);
            w.setBlock(cell.west(),AcademyGenerationJobs.plannedState(p,69,1,6+i),2);
            w.setBlock(cell.east(),AcademyGenerationJobs.plannedState(p,71,1,6+i),2);
        }
        var cap=AcademyGenerationJobs.plannedState(p,70,1,5);
        w.setBlock(channel.north(),cap,2);w.setBlock(channel.south(2),cap,2);
        var water=AcademyGenerationJobs.plannedState(p,70,1,6);
        check(water.is(Blocks.WATER)&&water.getFluidState().isSource(),"irrigation source palette");
        w.setBlock(channel,water,3);w.setBlock(channel.south(),water,3);
        t.runAfterDelay(12,()->{
            check(w.getBlockState(plant).equals(pot),"potted plant survives");
            check(w.getFluidState(channel).isSource()&&w.getFluidState(channel.south()).isSource(),"contained source water");
            check(w.getFluidState(channel.east(2)).isEmpty()&&w.getFluidState(channel.west(2)).isEmpty(),"channel leakage");
            t.succeed();
        });
    }

    @GameTest(template="empty",timeoutTicks=200)
    public static void academyUndergroundFixtures(GameTestHelper t){
        var w=t.getLevel();var p=new AcademyMainPlan(581L);
        var stair=t.absolutePos(new BlockPos(2,2,2));
        var stairState=AcademyGenerationJobs.plannedState(p,-29,-6,48);
        check(stairState.getBlock() instanceof StairBlock&&stairState.getValue(StairBlock.FACING)==net.minecraft.core.Direction.SOUTH,"underground stair orientation");
        w.setBlock(stair.below(),Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(),2);
        w.setBlock(stair,stairState,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
        var sign=t.absolutePos(new BlockPos(2,2,5));
        w.setBlock(sign.south(),AcademyGenerationJobs.plannedState(p,18,-9,6),2);
        var signState=AcademyGenerationJobs.plannedState(p,18,-9,5);
        check(signState.is(Blocks.DARK_OAK_WALL_SIGN),"underground sign palette");
        w.setBlock(sign,signState,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
        var door=t.absolutePos(new BlockPos(2,2,8));
        w.setBlock(door.below(),AcademyGenerationJobs.plannedState(p,-17,-12,6),2);
        var lower=AcademyGenerationJobs.plannedState(p,-17,-11,6);
        var upper=AcademyGenerationJobs.plannedState(p,-17,-10,6);
        w.setBlock(door,lower,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
        w.setBlock(door.above(),upper,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
        var relic=t.absolutePos(new BlockPos(5,2,5));
        w.setBlock(relic.below(),AcademyGenerationJobs.plannedState(p,15,-35,15),2);
        var relicState=AcademyGenerationJobs.plannedState(p,15,-34,15);
        check(relicState.is(org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.LIBRARY_CASE.get()),"vault display palette");
        w.setBlock(relic,relicState,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
        var core=t.absolutePos(new BlockPos(5,2,8));
        var coreState=AcademyGenerationJobs.plannedState(p,0,-40,0);
        check(coreState.is(org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.CORE.get()),"ancient core palette");
        w.setBlock(core,coreState,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
        t.runAfterDelay(3,()->{
            check(w.getBlockState(stair).equals(stairState),"stair placement");
            check(w.getBlockState(sign).canSurvive(w,sign)&&w.getBlockEntity(sign)!=null,"supported dungeon sign");
            check(w.getBlockState(door).equals(lower)&&w.getBlockState(door.above()).equals(upper)&&lower.canSurvive(w,door)&&upper.canSurvive(w,door.above()),"dungeon door halves");
            check(w.getBlockState(relic).equals(relicState)&&w.getBlockState(core).equals(coreState),"vault and core fixtures");
            t.succeed();
        });
    }

    @GameTest(template="empty",timeoutTicks=200)
    public static void academyMechanismCircuit(GameTestHelper t){
        var w=t.getLevel();
        var core=t.absolutePos(new BlockPos(2,2,2));
        var conduit=core.east();var cell=core.east(2);var seal=core.east(3);var activator=conduit.south();
        var blocks=org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.class;
        var source=org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.ENERGY_CORE.get().defaultBlockState();
        var wire=org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.CONDUIT.get().defaultBlockState();
        var battery=org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.ENERGY_CELL.get().defaultBlockState();
        var lock=org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.SEAL.get().defaultBlockState();
        var switchState=org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.ACTIVATOR.get().defaultBlockState();
        var charge=org.slavicmyths.world.dimensions.end.academy.AcademyMechanismBlock.CHARGE;
        var fault=org.slavicmyths.world.dimensions.end.academy.AcademyMechanismBlock.FAULT;
        w.setBlock(core,source,3);w.setBlock(conduit,wire,3);w.setBlock(cell,battery,3);w.setBlock(seal,lock,3);w.setBlock(activator,switchState,3);
        check(!org.slavicmyths.world.dimensions.end.academy.AcademyMechanismBlock.draw(w,seal),"no free charge");
        check(org.slavicmyths.world.dimensions.end.academy.AcademyMechanismBlock.supply(w,core),"source supplies four units");
        check(!org.slavicmyths.world.dimensions.end.academy.AcademyMechanismBlock.supply(w,core),"cannot refill charged core");
        check(org.slavicmyths.world.dimensions.end.academy.AcademyMechanismBlock.draw(w,cell),"storage transfer");
        check(w.getBlockState(core).getValue(charge)==3&&w.getBlockState(cell).getValue(charge)==1,"conserved charge");
        w.setBlock(conduit,wire.setValue(fault,true),3);
        check(!org.slavicmyths.world.dimensions.end.academy.AcademyMechanismBlock.draw(w,activator),"broken wire isolates endpoint");
        check(org.slavicmyths.world.dimensions.end.academy.AcademyMechanismBlock.draw(w,seal),"storage powers isolated seal");
        check(w.getBlockState(cell).getValue(charge)==0&&w.getBlockState(seal).getValue(charge)==1,"seal consumes exactly one unit");
        check(w.getBlockState(seal).getCollisionShape(w,seal).toAabbs().size()>1,"open seal has frame-only collision");
        check(!org.slavicmyths.world.dimensions.end.academy.AcademyMechanismBlock.draw(w,seal),"fault interrupts source path");
        w.setBlock(conduit,wire,3);
        check(org.slavicmyths.world.dimensions.end.academy.AcademyMechanismBlock.draw(w,activator),"repaired circuit transmits");
        check(w.getBlockState(activator).getSignal(w,activator,net.minecraft.core.Direction.NORTH)==15,"charged activator emits redstone");
        check(w.getBlockState(core).getValue(charge)==2,"source charge conserved");
        t.succeed();
    }

    @GameTest(template="empty",timeoutTicks=200)
    public static void academyMagisterAndVoidBlight(GameTestHelper t){
        var w=t.getLevel();
        var boss=org.slavicmyths.entity.boss.end.academy.MagisterContent.TYPE.get().create(w);
        check(boss!=null&&boss.getMaxHealth()==2400F&&boss.getHealth()==2400F,"magister native HP");
        var plague=org.slavicmyths.registry.ModEffects.VOID_BLIGHT;
        var ordinary=org.slavicmyths.registry.ModEffects.MOROVA_PLAGUE;
        check(!boss.addEffect(new net.minecraft.world.effect.MobEffectInstance(plague,400,4))&&!boss.addEffect(new net.minecraft.world.effect.MobEffectInstance(ordinary,400,2)),"boss disease immunity");
        var pig=net.minecraft.world.entity.EntityType.PIG.create(w);check(pig!=null,"target entity");
        pig.addEffect(new net.minecraft.world.effect.MobEffectInstance(ordinary,400,2));
        for(int i=0;i<7;i++)org.slavicmyths.entity.boss.end.academy.VoidBlight.infect(pig);
        check(!pig.hasEffect(ordinary)&&pig.getEffect(plague)!=null&&pig.getEffect(plague).getAmplifier()==4,"void blight replaces Mor and caps at V");
        pig.setHealth(2);pig.heal(4);check(Math.abs(pig.getHealth()-4)<.001,"void blight healing reduction");
        check(org.slavicmyths.entity.boss.end.academy.MagisterSkill.phase(1561,2400)==1&&org.slavicmyths.entity.boss.end.academy.MagisterSkill.phase(1560,2400)==2&&org.slavicmyths.entity.boss.end.academy.MagisterSkill.phase(720,2400)==3,"phase boundaries");
        check(org.slavicmyths.entity.boss.end.academy.MagisterContent.BOOK.get().create(w)!=null&&org.slavicmyths.entity.boss.end.academy.MagisterContent.ECHO.get().create(w)!=null,"projection registrations");
        t.succeed();
    }

    @GameTest(template="empty",timeoutTicks=200)
    public static void academySealLedger(GameTestHelper t){
        var w=t.getLevel();var id=java.util.UUID.randomUUID();var other=java.util.UUID.randomUUID();
        var p=new org.slavicmyths.entity.boss.end.academy.AcademyProgress();
        var seals=org.slavicmyths.entity.boss.end.academy.AcademyProgress.Seal.values();
        check(p.record(id,seals[0])&&!p.record(id,seals[0])&&p.count(id)==1&&!p.complete(id),"unique first seal");
        check(p.count(other)==0,"site isolation");
        var reload=org.slavicmyths.entity.boss.end.academy.AcademyProgress.load(p.save(new net.minecraft.nbt.CompoundTag(),w.registryAccess()));
        check(reload.has(id,seals[0])&&!reload.has(other,seals[0]),"seal persistence");
        for(int i=1;i<seals.length;i++)check(reload.record(id,seals[i]),"distinct seal");
        check(reload.count(id)==6&&reload.complete(id)&&!reload.complete(other),"six distinct victories unlock only same site");
        for(int i=1;i<=3;i++)for(int n=0;n<32;n++){
            int pitch=org.slavicmyths.entity.boss.end.academy.MagisterScore.melody(i,n);
            float ratio=org.slavicmyths.entity.boss.end.academy.MagisterScore.pitch(pitch,60);
            check(ratio>=.5F&&ratio<=2F,"safe music pitch");
        }
        t.succeed();
    }

    @GameTest(template="empty",timeoutTicks=200)
    public static void academyMentorRegistrationAndCharge(GameTestHelper t){
        var w=t.getLevel();var boss=org.slavicmyths.entity.boss.end.academy.MentorContent.TYPE.get().create(w);
        check(boss!=null&&boss.getMaxHealth()==2800F&&boss.getHealth()==2800F,"mentor native HP");
        var plague=org.slavicmyths.registry.ModEffects.VOID_BLIGHT;var ordinary=org.slavicmyths.registry.ModEffects.MOROVA_PLAGUE;
        check(!boss.addEffect(new net.minecraft.world.effect.MobEffectInstance(plague,400,4))&&!boss.addEffect(new net.minecraft.world.effect.MobEffectInstance(ordinary,400,2)),"mentor disease immunity");
        boss.addCharge(99);check(boss.charge()==99&&!boss.consumeCharge(),"charge below threshold");
        boss.addCharge(8);check(boss.charge()==100&&boss.consumeCharge()&&boss.charge()==0&&!boss.consumeCharge(),"charge cap and one-time consumption");
        boss.addCharge(77);var tag=boss.saveWithoutId(new net.minecraft.nbt.CompoundTag());tag.putFloat("Health",600);
        var reload=org.slavicmyths.entity.boss.end.academy.MentorContent.TYPE.get().create(w);reload.load(tag);
        check(reload.charge()==77&&reload.phase()==3&&reload.form()==3,"phase and charge persistence");
        var special=org.slavicmyths.entity.boss.end.academy.MentorSkill.ABSOLUTE;
        try{
            var publish=reload.getClass().getDeclaredMethod("publish",special.getClass(),int.class);publish.setAccessible(true);
            publish.invoke(reload,special,50);check(reload.form()==4,"absolute Mor fourth form");
            int old=reload.charge();reload.addCharge(10);check(reload.charge()==old,"no recharge during ultimate");
            publish.invoke(reload,special,special.duration-1);check(reload.form()==3,"absolute Mor reversion");
        }catch(ReflectiveOperationException ex){throw new AssertionError(ex);}
        check(org.slavicmyths.entity.boss.end.academy.MentorSkill.values().length==24,"23 combat skills");
        check(org.slavicmyths.entity.boss.end.academy.MentorSkill.phase(1961,2800)==1&&org.slavicmyths.entity.boss.end.academy.MentorSkill.phase(1960,2800)==2&&org.slavicmyths.entity.boss.end.academy.MentorSkill.phase(840,2800)==3,"mentor phase bounds");
        var egg=org.slavicmyths.entity.boss.end.academy.MentorContent.EGG.get();
        check(egg instanceof net.minecraft.world.item.SpawnEggItem&&net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(egg).toString().equals("slavicmyths:academy_mentor_spawn_egg"),"registered creative spawn egg");
        check(org.slavicmyths.entity.boss.end.academy.MentorContent.STUDENT.get().create(w)!=null&&org.slavicmyths.entity.boss.end.academy.MentorContent.ROOT.get().create(w)!=null&&org.slavicmyths.entity.boss.end.academy.MentorContent.CORE.get().create(w)!=null,"mentor support registrations");
        t.succeed();
    }

    @GameTest(template="empty",timeoutTicks=200)
    public static void academyBookwormRegistrationPoseAndCharge(GameTestHelper t){
        var w=t.getLevel();var boss=org.slavicmyths.entity.boss.end.academy.BookwormContent.TYPE.get().create(w);
        check(boss!=null&&boss.getMaxHealth()==2600F&&boss.getHealth()==2600F,"bookworm HP");
        check(boss.isMultipartEntity()&&boss.getParts().length==14,"head plus thirteen damageable body sections");
        var plague=org.slavicmyths.registry.ModEffects.VOID_BLIGHT;
        check(!boss.addEffect(new net.minecraft.world.effect.MobEffectInstance(plague,400,4)),"bookworm immunity");
        boss.addCharge(99);check(!boss.consumeCharge(),"charge must reach 100");boss.addCharge(2);check(boss.charge()==100&&boss.consumeCharge()&&boss.charge()==0,"single charge consumption");
        boss.addCharge(71);boss.bind(new BlockPos(100,70,100));var tag=boss.saveWithoutId(new net.minecraft.nbt.CompoundTag());tag.putFloat("Health",600);
        var reload=org.slavicmyths.entity.boss.end.academy.BookwormContent.TYPE.get().create(w);reload.load(tag);
        check(reload.charge()==71&&reload.phase()==3&&reload.arena().equals(new BlockPos(100,70,100)),"site pose and charge persistence");
        var skill=org.slavicmyths.entity.boss.end.academy.BookwormSkill.FUSION;
        try{var publish=reload.getClass().getDeclaredMethod("publish",skill.getClass(),int.class);publish.setAccessible(true);publish.invoke(reload,skill,100);check(reload.form()==4,"charged fusion form");int c=reload.charge();reload.addCharge(10);check(c==reload.charge(),"no recharge during fusion");publish.invoke(reload,org.slavicmyths.entity.boss.end.academy.BookwormSkill.IDLE,0);check(reload.form()==3,"normal form restored");}catch(ReflectiveOperationException ex){throw new AssertionError(ex);}
        for(var s:org.slavicmyths.entity.boss.end.academy.BookwormSkill.values())for(int k=0;k<=10;k++){
            var p=org.slavicmyths.entity.boss.end.academy.BookwormPose.compute(s,s.duration*k/10D,new net.minecraft.world.phys.Vec3(4,0,6),new net.minecraft.world.phys.Vec3(4,0,6),new net.minecraft.world.phys.Vec3(0,1,0),0);
            check(p.body().length==14&&p.legs().length==13,"pose parts");
            for(int n=0;n<p.body().length;n++){var f=p.body()[n];check(Double.isFinite(f.o().x)&&Math.abs(f.x().length()-1)<.01&&Math.abs(f.y().length()-1)<.01&&Math.abs(f.z().length()-1)<.01&&Math.abs(f.x().dot(f.z()))<.01,"rigid orthonormal frame");if(n>0)check(f.o().distanceTo(p.body()[n-1].o())<=(n==1?2.02:1.51),"fixed arc distance bounds");}
        }
        check(org.slavicmyths.entity.boss.end.academy.BookwormContent.EGG.get() instanceof net.minecraft.world.item.SpawnEggItem&&org.slavicmyths.entity.boss.end.academy.BookwormContent.BOOK.get().create(w)!=null,"spawn egg and destructible book registration");
        t.succeed();
    }


    @GameTest(template="empty",timeoutTicks=200)
    public static void academyArchalchemistRegistrationAndPersistence(GameTestHelper t){
        var w=t.getLevel();var boss=org.slavicmyths.entity.boss.end.academy.ArchalchemistContent.TYPE.get().create(w);
        check(boss!=null&&boss.getMaxHealth()==3000F&&boss.getHealth()==3000F,"archalchemist HP");
        check(boss.phase()==1&&!boss.instinct(),"human first phase");
        check(!boss.addEffect(new net.minecraft.world.effect.MobEffectInstance(org.slavicmyths.registry.ModEffects.VOID_BLIGHT,400,4)),"void blight immunity");
        var skill=org.slavicmyths.entity.boss.end.academy.ArchalchemistSkill.class;
        check(org.slavicmyths.entity.boss.end.academy.ArchalchemistSkill.phase(2401,3000)==1&&org.slavicmyths.entity.boss.end.academy.ArchalchemistSkill.phase(2400,3000)==2&&org.slavicmyths.entity.boss.end.academy.ArchalchemistSkill.phase(1500,3000)==3,"20/30/50 phase bounds");
        boss.addCharge(99);check(!boss.consumeCharge(),"charge threshold");boss.addCharge(3);check(boss.charge()==100&&boss.consumeCharge()&&boss.overload()==240,"first overload");
        boss.addCharge(25);check(boss.charge()==0&&!boss.consumeCharge(),"no charging during overload");
        boss.bind(new BlockPos(100,70,100));var tag=boss.saveWithoutId(new net.minecraft.nbt.CompoundTag());tag.putFloat("Health",1400);tag.putInt("Form",3);tag.putInt("Overload",0);tag.putInt("MorCharge",73);
        var reload=org.slavicmyths.entity.boss.end.academy.ArchalchemistContent.TYPE.get().create(w);reload.load(tag);
        check(reload.phase()==3&&reload.instinct()&&reload.charge()==73&&reload.arena().equals(new BlockPos(100,70,100)),"third phase and charge persistence");
        check(reload.getBbWidth()>boss.getBbWidth(),"phase-dependent collision bounds");
        check(org.slavicmyths.entity.boss.end.academy.ArchalchemistContent.EGG.get() instanceof net.minecraft.world.item.SpawnEggItem,"spawn egg");
        t.succeed();
    }

    @GameTest(template="empty",timeoutTicks=200)
    public static void academyDreamEaterRegistrationAndDrowsiness(GameTestHelper t){
        var w=t.getLevel();var boss=org.slavicmyths.entity.boss.end.academy.DreamEaterContent.TYPE.get().create(w);
        check(boss!=null&&boss.getMaxHealth()==2400F&&boss.getHealth()==2400F,"dream eater health");
        check(boss.getBbHeight()==7.7F&&boss.phase()==1,"same fixed model");
        check(!boss.addEffect(new net.minecraft.world.effect.MobEffectInstance(org.slavicmyths.registry.ModEffects.DROWSINESS,80,2)),"sleep immunity");
        boss.addCharge(99);check(!boss.consumeCharge(),"charge threshold");boss.addCharge(5);check(boss.consumeCharge()&&boss.overload()==300,"resonance");
        boss.addCharge(10);check(boss.charge()==0,"no accumulation during resonance");
        boss.bind(new BlockPos(100,70,100));var tag=boss.saveWithoutId(new net.minecraft.nbt.CompoundTag());tag.putFloat("Health",800);tag.putInt("Phase",3);
        var reload=org.slavicmyths.entity.boss.end.academy.DreamEaterContent.TYPE.get().create(w);reload.load(tag);
        check(reload.phase()==3&&reload.getBbHeight()==boss.getBbHeight()&&reload.arena().equals(new BlockPos(100,70,100)),"same form and site persistence");
        var target=net.minecraft.world.entity.EntityType.PIG.create(w);check(target!=null,"target");
        for(int n=0;n<3;n++)check(org.slavicmyths.entity.boss.end.academy.Drowsiness.accumulate(target),"sleep accumulation");
        var effect=target.getEffect(org.slavicmyths.registry.ModEffects.DROWSINESS);check(effect!=null&&effect.getAmplifier()==2&&effect.getDuration()==50,"short third-stage sleep");
        check(!org.slavicmyths.entity.boss.end.academy.Drowsiness.accumulate(target),"sleep does not refresh");
        check(org.slavicmyths.entity.boss.end.academy.DreamEaterContent.MIRROR.get().create(w)!=null,"destroyable mirror entity");
        t.succeed();
    }

    @GameTest(template="empty",timeoutTicks=200)
    public static void academyVoidArchitectContracts(GameTestHelper t){
        var b=org.slavicmyths.entity.boss.end.academy.VoidArchitectContent.TYPE.get().create(t.getLevel());
        check(b!=null&&b.getMaxHealth()==5000F&&b.getHealth()==5000F,"architect health");
        check(b.getBbWidth()==.6F&&b.getBbHeight()==1.8F&&b.phase()==1,"vanilla player dimensions");
        var skills=org.slavicmyths.entity.boss.end.academy.VoidArchitectSkill.values();
        check(java.util.Arrays.stream(skills).filter(s->s.attack()).count()==24,"24 attacks");
        for(int i=0;i<6;i++){final int stance=i;check(java.util.Arrays.stream(skills).filter(s->s.stance==stance).count()==3,"three skills per stance");for(int r=0;r<5;r++)check(org.slavicmyths.entity.boss.end.academy.VoidArchitectSkill.nextStance(i,r)!=i,"no consecutive identical stance");}
        check(org.slavicmyths.entity.boss.end.academy.VoidArchitectSkill.SWITCH.duration==40,"two second change");
        b.addCharge(99);check(!b.consumeCharge(),"charge threshold");b.addCharge(5);check(b.consumeCharge()&&b.overload()==120,"major attack lock");
        b.bind(new BlockPos(100,70,100));var tag=b.saveWithoutId(new net.minecraft.nbt.CompoundTag());tag.putInt("Stance",5);tag.putFloat("Health",1500);tag.putInt("MorCharge",44);
        var reload=org.slavicmyths.entity.boss.end.academy.VoidArchitectContent.TYPE.get().create(t.getLevel());reload.load(tag);
        check(reload.phase()==1&&reload.stance()==5&&reload.charge()==44&&reload.arena().equals(new BlockPos(100,70,100)),"stance persistence independent of health");
        t.succeed();
    }

    @GameTest(template="empty",timeoutTicks=200)
    public static void academyMorStudentContracts(GameTestHelper t){
        var w=t.getLevel();var spirit=org.slavicmyths.entity.boss.end.academy.MorStudentContent.SPIRIT.get().create(w);var zombie=org.slavicmyths.entity.boss.end.academy.MorStudentContent.ZOMBIE.get().create(w);
        check(spirit!=null&&zombie!=null&&spirit.getMaxHealth()==50F&&zombie.getMaxHealth()==80F,"student health");
        check(spirit.spirit()&&!spirit.tangible()&&!spirit.isPickable()&&!zombie.spirit()&&zombie.tangible(),"spirit default intangible");
        check(!spirit.hurt(spirit.damageSources().magic(),10)&&spirit.getHealth()==50F,"intangible damage immunity");
        check(!spirit.eligible(zombie)&&!zombie.eligible(spirit)&&!org.slavicmyths.entity.boss.end.academy.VoidBlight.infect(zombie),"same faction");
        var pig=net.minecraft.world.entity.EntityType.PIG.create(w);check(pig!=null&&spirit.eligible(pig)&&zombie.eligible(pig),"all living enemy targeting");
        check(org.slavicmyths.entity.boss.end.academy.MorStudent.weaponForRoll(70)==org.slavicmyths.registry.ModItems.PERUNITE_SWORD.get(),"perunite sword");
        check(org.slavicmyths.entity.boss.end.academy.MorStudent.weaponForRoll(85)==org.slavicmyths.registry.ModItems.PERUNITE_AXE.get(),"perunite axe");
        zombie.initialize();var tag=zombie.saveWithoutId(new net.minecraft.nbt.CompoundTag());var restored=org.slavicmyths.entity.boss.end.academy.MorStudentContent.ZOMBIE.get().create(w);restored.load(tag);restored.initialize();
        check(restored.female()==zombie.female()&&net.minecraft.world.item.ItemStack.matches(restored.getMainHandItem(),zombie.getMainHandItem()),"gender and equipment persist");
        t.succeed();
    }

    @GameTest(template="empty",timeoutTicks=200)
    public static void academyPrimordialMorContracts(GameTestHelper t){
        var b=org.slavicmyths.entity.boss.end.academy.PrimordialMorContent.TYPE.get().create(t.getLevel());
        check(b!=null&&b.getHealth()==6000F&&b.getMaxHealth()==6000F,"final boss health");
        b.addCharge(49);check(b.nextThreshold()==0,"no early major");b.addCharge(1);check(b.nextThreshold()==50,"half threshold");
        var tag=b.saveWithoutId(new net.minecraft.nbt.CompoundTag());tag.putBoolean("Half",true);tag.putInt("Charge",50);
        b.load(tag);check(b.half()&&b.charge()==50&&b.nextThreshold()==0,"half does not reset or repeat");b.addCharge(50);check(b.nextThreshold()==100,"full threshold");
        check(org.slavicmyths.entity.boss.end.academy.PrimordialMorSkill.nextThreshold(0,false)==0,"new cycle");
        check(!org.slavicmyths.entity.boss.end.academy.VoidBlight.infect(b),"mor immunity");
        check(org.slavicmyths.entity.boss.end.academy.PrimordialMorSkill.CRUSH.damage==28&&org.slavicmyths.entity.boss.end.academy.PrimordialMorSkill.CRUSH.recovery==80,"heavy attack recovery");
        check(org.slavicmyths.entity.boss.end.academy.PrimordialMorContent.EGG.get() instanceof net.minecraft.world.item.SpawnEggItem,"spawn egg");
        t.succeed();
    }

    @GameTest(template="empty",timeoutTicks=100)
    public static void academyMirrorRightClick(GameTestHelper t){
        var w=t.getLevel();
        var at=t.absolutePos(new BlockPos(5,4,5));
        for(int x=-5;x<=5;x++)for(int z=-5;z<=5;z++)for(int y=0;y<7;y++)w.setBlock(at.offset(x,y,z),Blocks.AIR.defaultBlockState(),2);
        var p=net.neoforged.neoforge.common.util.FakePlayerFactory.get(w,new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"MirrorSkillQA"));
        p.moveTo(at.getX()+.5,at.getY()+.1,at.getZ()+.5,0,0);
        p.setShiftKeyDown(false);
        var stack=new net.minecraft.world.item.ItemStack(org.slavicmyths.content.weapons.academy.AcademyRewards.item(org.slavicmyths.content.weapons.academy.AcademyWeaponSpec.DREAM));
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,stack);
        var action=org.slavicmyths.combat.WeaponInputHandler.Action.RIGHT_CLICK;
        var handler=(org.slavicmyths.combat.WeaponInputHandler)stack.getItem();
        check(handler.intercepts(action),"mirror skill must intercept RMB");
        var mode=org.slavicmyths.content.weapons.academy.AcademyRewardMode.DREAM;
        var skill=mode.skill(action.ordinal());
        var ledger=org.slavicmyths.content.weapons.academy.AcademyRewardState.ledger(p);
        ledger.remove(skill.key());
        handler.onWeaponAction(p,stack,action);
        var mirrors=w.getEntitiesOfClass(org.slavicmyths.entity.boss.end.academy.DreamMirror.class,p.getBoundingBox().inflate(12),m->m.getPersistentData().hasUUID("AcademyRewardOwner")&&m.getPersistentData().getUUID("AcademyRewardOwner").equals(p.getUUID()));
        try{
            check(mirrors.size()==3,"RMB must spawn three owned mirrors without a target");
            check(ledger.getLong(skill.key())>org.slavicmyths.content.weapons.academy.AcademyRewardState.now(p),"successful cast must set cooldown");
            long cd=ledger.getLong(skill.key());
            handler.onWeaponAction(p,stack,action);
            check(ledger.getLong(skill.key())==cd,"cooldown must reject repeated activation");
            check(w.getEntitiesOfClass(org.slavicmyths.entity.boss.end.academy.DreamMirror.class,p.getBoundingBox().inflate(12),m->m.getPersistentData().hasUUID("AcademyRewardOwner")&&m.getPersistentData().getUUID("AcademyRewardOwner").equals(p.getUUID())).size()==3,"cooldown must prevent extra mirrors");
        }finally{for(var m:mirrors)m.discard();p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,net.minecraft.world.item.ItemStack.EMPTY);}
        t.succeed();
    }
}
