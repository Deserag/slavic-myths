package org.slavicmyths.worldgen;

import java.util.*;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slavicmyths.world.dimensions.end.academy.AcademyMainPlan;
import org.slavicmyths.world.dimensions.end.academy.AcademyVoxelPlan;
import org.slavicmyths.world.dimensions.end.academy.AcademyCampusPlan;
import org.slavicmyths.world.structures.SiteFootprint;

/** Operator-only central-island preview. Two passes: verify the entire volume, then place only in air. */
@EventBusSubscriber(modid="slavicmyths")
public final class AcademyGenerationJobs {
    private static final Map<ServerLevel,Job> ACTIVE=new HashMap<>();
    public static boolean busy(ServerLevel world){return ACTIVE.containsKey(world);}
    public static BlockPos defaultOrigin(CommandSourceStack s){return BlockPos.containing(s.getPosition()).atY(s.getLevel().dimension().equals(Level.END)?150:200);}
    public static int start(CommandSourceStack s,BlockPos origin){return start(s,origin,false);}
    public static int startCampus(CommandSourceStack s,BlockPos origin){return start(s,origin,true);}
    private static int start(CommandSourceStack s,BlockPos origin,boolean campus){
        var w=s.getLevel();
        if(!w.dimension().equals(Level.END)&&!w.dimension().equals(Level.OVERWORLD)){s.sendFailure(Component.literal("Академия: доступно в Крае и обычном мире."));return 0;}
        if(busy(w)||ManualStructureJobs.active(w)||ObservatoryGenerationJobs.busy(w)||LighthouseGenerationJobs.busy(w)){s.sendFailure(Component.literal("Уже выполняется генерация сооружения."));return 0;}
        try{var j=new Job(s,origin,campus);ACTIVE.put(w,j);s.sendSuccess(()->Component.literal((campus?"Академия: проверка площадки комплекса ":"Академия: проверка площадки главного корпуса ")+origin.toShortString()),false);return 1;}
        catch(RuntimeException e){s.sendFailure(Component.literal("Академия: "+e.getMessage()));return 0;}
    }
    public static int control(CommandSourceStack s,boolean cancel){var j=ACTIVE.get(s.getLevel());if(j==null)return 0;if(cancel)j.finish(false,"Отменено.");else s.sendSuccess(()->Component.literal(j.progress()),false);return 1;}
    private static BlockState bed(Direction d,net.minecraft.world.level.block.state.properties.BedPart p){return Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING,d).setValue(BedBlock.PART,p);}
    private static BlockState door(Direction facing,DoubleBlockHalf half){return Blocks.DARK_OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING,facing).setValue(DoorBlock.HALF,half);}
    private static BlockState furnishing(String id,Direction d){return org.slavicmyths.furniture.Furniture.get(id).defaultBlockState().setValue(HorizontalDirectionalBlock.FACING,d);}
    private static BlockState wardrobe(Direction d,DoubleBlockHalf h){return furnishing("blackwood_wardrobe",d).setValue(org.slavicmyths.furniture.WardrobeBlock.HALF,h);}
    private static BlockState dummy(Direction d,DoubleBlockHalf h){return furnishing("training_dummy",d).setValue(org.slavicmyths.furniture.TrainingDummyBlock.HALF,h);}
    private static BlockState stair(Direction d){return Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,d);}
    private static BlockState state(AcademyMainPlan.Material m){return switch(m){
        case ROCK -> Blocks.DEEPSLATE.defaultBlockState();case LAND -> Blocks.END_STONE.defaultBlockState();
        case BRICK -> Blocks.DEEPSLATE_BRICKS.defaultBlockState();case TRIM -> Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        case COLUMN -> Blocks.POLISHED_BASALT.defaultBlockState();case ROOF -> Blocks.DEEPSLATE_TILES.defaultBlockState();
        case GLASS -> Blocks.PURPLE_STAINED_GLASS.defaultBlockState();case FLOOR -> Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        case WOOD,BEAM -> Blocks.DARK_OAK_PLANKS.defaultBlockState();case BOOKS -> Blocks.BOOKSHELF.defaultBlockState();
        case LECTERN -> Blocks.LECTERN.defaultBlockState();case BARREL -> Blocks.BARREL.defaultBlockState();
        case BOARD -> Blocks.BLACK_CONCRETE.defaultBlockState();case CRYSTAL,AMETHYST -> Blocks.AMETHYST_BLOCK.defaultBlockState();
        case FENCE -> org.slavicmyths.world.dimensions.end.StarObservatoryBlocks.BRASS_FENCE.get().defaultBlockState();
        case STAIR_SOUTH -> stair(Direction.SOUTH);case STAIR_NORTH -> stair(Direction.NORTH);case STAIR_EAST -> stair(Direction.EAST);case STAIR_WEST -> stair(Direction.WEST);
        case MULLION -> Blocks.POLISHED_BLACKSTONE.defaultBlockState();
        case DOOR_NORTH_LOWER -> door(Direction.NORTH,DoubleBlockHalf.LOWER);case DOOR_NORTH_UPPER -> door(Direction.NORTH,DoubleBlockHalf.UPPER);
        case DOOR_SOUTH_LOWER -> door(Direction.SOUTH,DoubleBlockHalf.LOWER);case DOOR_SOUTH_UPPER -> door(Direction.SOUTH,DoubleBlockHalf.UPPER);
        case CANDLE_LIGHT -> Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.LIT,true);case UNLIT_CANDLE -> Blocks.CANDLE.defaultBlockState();
        case SOUL_LIGHT -> Blocks.SOUL_LANTERN.defaultBlockState();case SOUL_WALL_N -> Blocks.SOUL_WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING,Direction.NORTH);
        case SOUL_WALL_S -> Blocks.SOUL_WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING,Direction.SOUTH);
        case CHAIN -> Blocks.CHAIN.defaultBlockState();case CAULDRON -> Blocks.CAULDRON.defaultBlockState();case BREWING -> Blocks.BREWING_STAND.defaultBlockState();
        case ENCHANT -> Blocks.ENCHANTING_TABLE.defaultBlockState();case IRON_BARS -> Blocks.IRON_BARS.defaultBlockState();
        case BRASS -> org.slavicmyths.world.dimensions.end.StarObservatoryBlocks.BRASS.get().defaultBlockState();
        case CHISELED -> Blocks.CHISELED_DEEPSLATE.defaultBlockState();case TUFF -> Blocks.POLISHED_TUFF.defaultBlockState();
        case ROOF_TEAL -> Blocks.DARK_PRISMARINE.defaultBlockState();case WINDOW_AMBER -> Blocks.ORANGE_STAINED_GLASS.defaultBlockState();
        case WINDOW_VIOLET -> Blocks.MAGENTA_STAINED_GLASS.defaultBlockState();case TILE -> org.slavicmyths.world.dimensions.end.StarObservatoryBlocks.TILE.get().defaultBlockState();
        case DARK_TILE -> Blocks.DEEPSLATE_TILES.defaultBlockState();case TABLE -> furnishing("blackwood_table",Direction.NORTH);
        case CHAIR_N -> furnishing("blackwood_chair",Direction.NORTH);case CHAIR_S -> furnishing("blackwood_chair",Direction.SOUTH);
        case CHAIR_E -> furnishing("blackwood_chair",Direction.EAST);case CHAIR_W -> furnishing("blackwood_chair",Direction.WEST);
        case BENCH_N -> furnishing("blackwood_bench",Direction.NORTH);case BENCH_S -> furnishing("blackwood_bench",Direction.SOUTH);
        case CABINET -> furnishing("blackwood_bedside_cabinet",Direction.NORTH);case CRATE -> furnishing("wooden_crate",Direction.NORTH);
        case WARDROBE_N_LOWER -> wardrobe(Direction.NORTH,DoubleBlockHalf.LOWER);case WARDROBE_N_UPPER -> wardrobe(Direction.NORTH,DoubleBlockHalf.UPPER);
        case WARDROBE_S_LOWER -> wardrobe(Direction.SOUTH,DoubleBlockHalf.LOWER);case WARDROBE_S_UPPER -> wardrobe(Direction.SOUTH,DoubleBlockHalf.UPPER);
        case BOOK_CASE -> Blocks.BOOKSHELF.defaultBlockState();
        case ARCANE_CORE -> org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.CORE.get().defaultBlockState();
        case ARCANE_TIP_UP -> org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.TIP_UP.get().defaultBlockState();
        case ARCANE_TIP_DOWN -> org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.TIP_DOWN.get().defaultBlockState();
        case ARCANE_ORRERY -> org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.ORRERY.get().defaultBlockState();
        case ARCANE_BOOKS -> org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.BOOKS.get().defaultBlockState();
        case ARCANE_DIAGRAM -> org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.DIAGRAM.get().defaultBlockState();
        case ARCANE_LAMP -> org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.LAMP.get().defaultBlockState();
        case PURPLE_RUNE -> org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.RUNE.get().defaultBlockState();
        case STONE_RIB -> Blocks.POLISHED_BLACKSTONE.defaultBlockState();
        case ROOM_SIGN_N -> Blocks.DARK_OAK_WALL_SIGN.defaultBlockState().setValue(WallSignBlock.FACING,Direction.NORTH);
        case ROOM_SIGN_S -> Blocks.DARK_OAK_WALL_SIGN.defaultBlockState().setValue(WallSignBlock.FACING,Direction.SOUTH);
        case TARGET -> Blocks.TARGET.defaultBlockState();case ANVIL -> Blocks.ANVIL.defaultBlockState();case SMITHING -> Blocks.SMITHING_TABLE.defaultBlockState();
        case WEAPON_RACK_N -> furnishing("blackwood_weapon_rack",Direction.NORTH);case WEAPON_RACK_S -> furnishing("blackwood_weapon_rack",Direction.SOUTH);
        case DUMMY_N_LOWER -> dummy(Direction.NORTH,DoubleBlockHalf.LOWER);case DUMMY_N_UPPER -> dummy(Direction.NORTH,DoubleBlockHalf.UPPER);
        case DUMMY_S_LOWER -> dummy(Direction.SOUTH,DoubleBlockHalf.LOWER);case DUMMY_S_UPPER -> dummy(Direction.SOUTH,DoubleBlockHalf.UPPER);
        case LIBRARY_SHELF_X -> org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.LIBRARY_SHELF.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS,Direction.Axis.X);
        case LIBRARY_SHELF_Z -> org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.LIBRARY_SHELF.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS,Direction.Axis.Z);
        case LIBRARY_CASE -> org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.LIBRARY_CASE.get().defaultBlockState();
        case LIBRARY_ATLAS -> org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.LIBRARY_ATLAS.get().defaultBlockState();
        case BED_N_FOOT -> bed(Direction.NORTH,net.minecraft.world.level.block.state.properties.BedPart.FOOT);case BED_N_HEAD -> bed(Direction.NORTH,net.minecraft.world.level.block.state.properties.BedPart.HEAD);
        case BED_S_FOOT -> bed(Direction.SOUTH,net.minecraft.world.level.block.state.properties.BedPart.FOOT);case BED_S_HEAD -> bed(Direction.SOUTH,net.minecraft.world.level.block.state.properties.BedPart.HEAD);
        case FURNACE -> Blocks.FURNACE.defaultBlockState();case MOSS_PLANTER -> Blocks.MOSS_BLOCK.defaultBlockState();
        case POTTED_FERN -> Blocks.POTTED_FERN.defaultBlockState();case POTTED_WARPED_ROOTS -> Blocks.POTTED_WARPED_ROOTS.defaultBlockState();case POTTED_CRIMSON_ROOTS -> Blocks.POTTED_CRIMSON_ROOTS.defaultBlockState();
        case POTTED_ALLIUM -> Blocks.POTTED_ALLIUM.defaultBlockState();case POTTED_AZURE_BLUET -> Blocks.POTTED_AZURE_BLUET.defaultBlockState();case WATER -> Blocks.WATER.defaultBlockState();
        case WINDOW_GREEN -> Blocks.LIME_STAINED_GLASS.defaultBlockState();case WINDOW_LIGHT -> Blocks.WHITE_STAINED_GLASS.defaultBlockState();case MAGMA -> Blocks.MAGMA_BLOCK.defaultBlockState();case BLUE_ICE -> Blocks.BLUE_ICE.defaultBlockState();
        case MECH_ENERGY_CORE -> org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.ENERGY_CORE.get().defaultBlockState();
        case MECH_CONDUIT -> org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.CONDUIT.get().defaultBlockState();
        case MECH_ENERGY_CELL -> org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.ENERGY_CELL.get().defaultBlockState();
        case MECH_ACTIVATOR -> org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.ACTIVATOR.get().defaultBlockState();
        case MECH_SEAL -> org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.SEAL.get().defaultBlockState();
        case MECH_ANCHOR -> org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.ANCHOR.get().defaultBlockState();
        case MECH_PORTAL -> org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.PORTAL.get().defaultBlockState();
        case MECH_ELEMENT_ALTAR -> org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.ELEMENT_ALTAR.get().defaultBlockState();
        case MECH_RUNE_DESK -> org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.RUNE_DESK.get().defaultBlockState();
        case MECH_CULTIVATOR -> org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.CULTIVATOR.get().defaultBlockState();
        case MECH_REACTOR -> org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.REACTOR.get().defaultBlockState();
        case MECH_CONTAINMENT -> org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.CONTAINMENT.get().defaultBlockState();
        case MECH_ABSORBER -> org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.ABSORBER.get().defaultBlockState();
        case MECH_FAULT_CONDUIT -> org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.CONDUIT.get().defaultBlockState().setValue(org.slavicmyths.world.dimensions.end.academy.AcademyMechanismBlock.FAULT,true);
        case MECH_FAULT_REACTOR -> org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.REACTOR.get().defaultBlockState().setValue(org.slavicmyths.world.dimensions.end.academy.AcademyMechanismBlock.FAULT,true);
        case BANNER -> org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.BANNER.get().defaultBlockState();
    };}
    private static boolean rail(AcademyMainPlan.Material m){return m==AcademyMainPlan.Material.FENCE||m==AcademyMainPlan.Material.IRON_BARS;}
    private static boolean railJoin(AcademyMainPlan.Material m){return rail(m)||m==AcademyMainPlan.Material.COLUMN||m==AcademyMainPlan.Material.TUFF||m==AcademyMainPlan.Material.TRIM||m==AcademyMainPlan.Material.BRICK;}
    private static BlockState railState(AcademyVoxelPlan plan,int x,int y,int z,BlockState s){
        return s.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.NORTH,railJoin(plan.material(x,y,z-1)))
            .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.SOUTH,railJoin(plan.material(x,y,z+1)))
            .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WEST,railJoin(plan.material(x-1,y,z)))
            .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.EAST,railJoin(plan.material(x+1,y,z)));
    }
    /** Exact placement state used by native QA and by the bounded generation job's cached palette. */
    public static BlockState plannedState(AcademyVoxelPlan plan,int x,int y,int z){
        var m=plan.material(x,y,z);if(m==null)return Blocks.AIR.defaultBlockState();
        var s=state(m);return rail(m)?railState(plan,x,y,z,s):s;
    }
    public static void writePlannedSign(net.minecraft.world.level.BlockGetter world,BlockPos pos,AcademyVoxelPlan plan,int dx,int dy,int dz){
        writeSign(world,pos,plan,plan.material(dx,dy,dz),dx,dy,dz);
    }

    private static void writeSign(net.minecraft.world.level.BlockGetter w,BlockPos pos,AcademyVoxelPlan plan,AcademyMainPlan.Material m,int dx,int dy,int dz){
if((m==AcademyMainPlan.Material.ROOM_SIGN_N||m==AcademyMainPlan.Material.ROOM_SIGN_S)&&w.getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.SignBlockEntity sign){
String name=plan.roomName(dx,dy,dz);int split=name.indexOf(' ');
var front=sign.getFrontText().setMessage(0,Component.literal(split<0?name:name.substring(0,split)));
if(split>=0)front=front.setMessage(1,Component.literal(name.substring(split+1)));
front=front.setMessage(3,Component.literal(dz<=-136?"Алхимия":dz>=130?"Общежитие":dx<-130?"Тренировки":dx>=130?"Библиотека":dy<0?"Подземелья "+(-Math.floorDiv(dy,12)):"Этаж "+(dy/10+1)));
if(sign.getLevel()==null&&w instanceof net.minecraft.world.level.WorldGenLevel generation){
    var registries=generation.registryAccess();
    var ops=net.minecraft.resources.RegistryOps.create(net.minecraft.nbt.NbtOps.INSTANCE,registries);
    var tag=sign.saveWithoutMetadata(registries);
    tag.put("front_text",net.minecraft.world.level.block.entity.SignText.DIRECT_CODEC.encodeStart(ops,front).getOrThrow());
    sign.loadWithComponents(tag,registries);
}else sign.setText(front,true);
sign.setChanged();
}
    }
    private static boolean placeExpected(ServerLevel w,BlockPos pos,BlockState desired){
        var actual=w.getBlockState(pos);
        // TrainingDummyBlock.onPlace creates its upper half. Accept ONLY that exact expected state.
        if(actual.equals(desired)&&desired.getBlock() instanceof org.slavicmyths.furniture.TrainingDummyBlock&&desired.getValue(org.slavicmyths.furniture.TrainingDummyBlock.HALF)==DoubleBlockHalf.UPPER)return true;
        return actual.isAir()&&w.setBlock(pos,desired,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
    }
    private static boolean fillWater(ServerLevel w,BlockPos pos,BlockState desired){
        var actual=w.getBlockState(pos);
        return actual.equals(desired)||(actual.isAir()||actual.is(Blocks.WATER))&&w.setBlock(pos,desired,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
    }
    private static boolean fixtureValid(ServerLevel w,BlockPos pos,BlockState desired){
        var actual=w.getBlockState(pos);
        if(!actual.equals(desired)||!actual.canSurvive(w,pos))return false;
        if(actual.getBlock() instanceof BedBlock){
            var facing=actual.getValue(BedBlock.FACING);
            var part=actual.getValue(BedBlock.PART);
            boolean foot=part==net.minecraft.world.level.block.state.properties.BedPart.FOOT;
            var other=w.getBlockState(pos.relative(foot?facing:facing.getOpposite()));
            return other.is(actual.getBlock())&&other.getValue(BedBlock.FACING)==facing&&other.getValue(BedBlock.PART)!=part;
        }
        return true;
    }
    private static boolean supportSensitive(AcademyMainPlan.Material m,BlockState desired){
        return rail(m)||desired.getBlock() instanceof BedBlock||desired.getBlock() instanceof DoorBlock||desired.getBlock() instanceof org.slavicmyths.furniture.WardrobeBlock||desired.getBlock() instanceof FlowerPotBlock||desired.getBlock() instanceof CandleBlock||desired.getBlock() instanceof LanternBlock||desired.getBlock() instanceof WallTorchBlock||desired.getBlock() instanceof WallSignBlock||desired.getBlock() instanceof org.slavicmyths.furniture.TrainingDummyBlock;
    }
    private static BoundingBox bounds(BlockPos origin,boolean campus){
        if(campus)return new BoundingBox(origin.getX()+AcademyCampusPlan.MIN_X,origin.getY()+AcademyCampusPlan.BOTTOM,origin.getZ()+AcademyCampusPlan.MIN_Z,origin.getX()+AcademyCampusPlan.MAX_X,origin.getY()+AcademyCampusPlan.TOP,origin.getZ()+AcademyCampusPlan.MAX_Z);
        return new BoundingBox(origin.getX()-AcademyMainPlan.RX,origin.getY()+AcademyMainPlan.BOTTOM,origin.getZ()-AcademyMainPlan.RZ,origin.getX()+AcademyMainPlan.RX,origin.getY()+AcademyMainPlan.TOP,origin.getZ()+AcademyMainPlan.RZ);
    }
    /** Dedicated test preset only: same block plan and palette as manual generation, before login.
     * Three chunk-local passes without holding the entire site in region tickets. */
    static BlockPos buildBeforeLogin(ServerLevel w,BlockPos origin){
        if(!AcademyTestWorld.isAcademyPreset(w)||!w.players().isEmpty())throw new IllegalStateException("Only a pre-login academy test world may use synchronous construction");
        var box=bounds(origin,true);
        if(box.minY()<w.getMinBuildHeight()||box.maxY()>=w.getMaxBuildHeight())throw new IllegalStateException("Academy exceeds world height");
        var records=ManualStructureRecords.get(w);
        if(!records.overlapping(box).isEmpty())throw new IllegalStateException("Academy footprint already reserved");
        var plan=new AcademyCampusPlan(w.getSeed()^origin.asLong());
        var palette=new EnumMap<AcademyMainPlan.Material,BlockState>(AcademyMainPlan.Material.class);
        for(var m:AcademyMainPlan.Material.values())palette.put(m,state(m));
        var footprint=new ArrayList<ChunkPos>();SiteFootprint.appendChunks(box,footprint);
        var pos=new BlockPos.MutableBlockPos();var token=UUID.randomUUID();var arrival=origin.offset(0,1,55);
        for(int phase=0;phase<3;phase++){
            if(phase==1)records.add(token,"construction",0,arrival,box);
            for(var cp:footprint){
                w.getChunk(cp.x,cp.z);
                for(int z=Math.max(box.minZ(),cp.z<<4);z<=Math.min(box.maxZ(),(cp.z<<4)+15);z++)
                    for(int x=Math.max(box.minX(),cp.x<<4);x<=Math.min(box.maxX(),(cp.x<<4)+15);x++)
                        for(int y=box.minY();y<=box.maxY();y++){
                            int dx=x-origin.getX(),dy=y-origin.getY(),dz=z-origin.getZ();
                            pos.set(x,y,z);
                            if(phase==0){
                                if(!w.getBlockState(pos).isAir()||w.getBlockEntity(pos)!=null)throw new IllegalStateException("Occupied academy footprint: "+pos.toShortString());
                                continue;
                            }
                            var m=plan.material(dx,dy,dz);if(m==null)continue;
                            var desired=palette.get(m);if(rail(m))desired=railState(plan,dx,dy,dz,desired);
                            if(phase==1){
                                if(m==AcademyMainPlan.Material.WATER)continue;
                                if(!placeExpected(w,pos,desired))throw new IllegalStateException("Academy placement failed: "+pos.toShortString());
                                writeSign(w,pos,plan,m,dx,dy,dz);
                            }else if(m==AcademyMainPlan.Material.WATER){
                                if(!fillWater(w,pos,desired))throw new IllegalStateException("Academy irrigation placement failed: "+pos.toShortString());
                            }else if(supportSensitive(m,desired)){
                                var actual=w.getBlockState(pos);
                                if(!fixtureValid(w,pos,desired))throw new IllegalStateException("Invalid academy fixture: "+pos.toShortString());
                            }
                        }
            }
        }
        if(!w.getBlockState(arrival).isAir()||!w.getBlockState(arrival.above()).isAir()||w.getBlockState(arrival.below()).isAir())throw new IllegalStateException("Invalid academy spawn");
        records.replace(token,"site/academy",0,arrival,box);
        return arrival;
    }
    private static final class Job {
        final CommandSourceStack s;final ServerLevel w;final BlockPos origin;final BoundingBox box;final boolean campus;
        final AcademyVoxelPlan plan;final UUID token=UUID.randomUUID();final List<ChunkPos> footprint=new ArrayList<>();
        final EnumMap<AcademyMainPlan.Material,BlockState> palette=new EnumMap<>(AcademyMainPlan.Material.class);
        final SiteChunks chunks;int phase,index,column,y;long changed,nextNotice;boolean reserved;
        Job(CommandSourceStack s,BlockPos origin,boolean campus){
            this.s=s;w=s.getLevel();this.origin=origin.immutable();this.campus=campus;
            box=bounds(origin,campus);
            if(box.minY()<w.getMinBuildHeight()||box.maxY()>=w.getMaxBuildHeight())throw new IllegalArgumentException("Корпус не помещается по высоте.");
            if(w.dimension().equals(Level.END)&&Math.hypot(origin.getX(),origin.getZ())<2000)throw new IllegalArgumentException("Выберите место вне центрального острова и входного кольца (не менее 2000 блоков от центра).");
            if(!w.getWorldBorder().isWithinBounds(new BlockPos(box.minX(),origin.getY(),box.minZ()))||!w.getWorldBorder().isWithinBounds(new BlockPos(box.maxX(),origin.getY(),box.maxZ())))throw new IllegalArgumentException("Площадка за границей мира.");
            if(!ManualStructureRecords.get(w).overlapping(box).isEmpty())throw new IllegalArgumentException("Площадка занята.");
            plan=campus?new AcademyCampusPlan(w.getSeed()^origin.asLong()):new AcademyMainPlan(w.getSeed()^origin.asLong());for(var m:AcademyMainPlan.Material.values())palette.put(m,state(m));
            SiteFootprint.appendChunks(box,footprint);chunks=new SiteChunks(w);y=box.minY();
        }
        String progress(){return "Академия: "+(phase==0?"загрузка":phase==1?"проверка":phase==2?"строительство":"проверка блоков")+" "+index+"/"+footprint.size()+", блоков: "+changed;}
        void step(){
            try{
                if(w.getGameTime()>=nextNotice){nextNotice=w.getGameTime()+100;s.sendSuccess(()->Component.literal(progress()),false);}
                if(phase==0){chunks.prefetch(footprint,index);if(chunks.ready(footprint.get(index))&&++index==footprint.size()){phase=1;index=0;}return;}
                long deadline=System.nanoTime()+Math.min(3_000_000L,chunks.budgetNanos());var pos=new BlockPos.MutableBlockPos();
                for(int ops=0;index<footprint.size()&&ops<4096&&(ops%32!=0||System.nanoTime()<deadline);ops++){
                    var cp=footprint.get(index);int x=(cp.x<<4)+(column&15),z=(cp.z<<4)+(column>>4);
                    if(w.getChunkSource().getChunkNow(cp.x,cp.z)==null)throw new IllegalStateException("Чанк недоступен.");
                    if(x>=box.minX()&&x<=box.maxX()&&z>=box.minZ()&&z<=box.maxZ()){
                        pos.set(x,y,z);
                        if(phase==1){if(!w.getBlockState(pos).isAir()||w.getBlockEntity(pos)!=null)throw new IllegalStateException("Площадка не свободна: "+pos.toShortString());}
                        else{int dx=x-origin.getX(),dy=y-origin.getY(),dz=z-origin.getZ();var m=plan.material(dx,dy,dz);
                            if(m!=null){var desired=palette.get(m);if(rail(m))desired=railState(plan,dx,dy,dz,desired);
                                if(phase==2){if(m!=AcademyMainPlan.Material.WATER){if(!placeExpected(w,pos,desired))throw new IllegalStateException("Не удалось поставить блок: "+pos.toShortString());changed++;
                                    writeSign(w,pos,plan,m,dx,dy,dz);}
                                }
                                else if(m==AcademyMainPlan.Material.WATER){if(!fillWater(w,pos,desired))throw new IllegalStateException("Не удалось заполнить канал: "+pos.toShortString());changed++;}
                                else if(supportSensitive(m,desired)){
                                    var actual=w.getBlockState(pos);
                                    if(!fixtureValid(w,pos,desired))throw new IllegalStateException("Некорректное состояние декора или двери: "+pos.toShortString());
                                }
                            }}
                    }
                    if(++y>box.maxY()){y=box.minY();if(++column==256){column=0;index++;}}
                }
                if(index==footprint.size()){
                    if(phase==1){if(!ManualStructureRecords.get(w).overlapping(box).isEmpty())throw new IllegalStateException("Площадка занята при проверке.");ManualStructureRecords.get(w).add(token,"construction",0,origin.offset(0,1,55),box);reserved=true;phase=2;index=0;}
                    else if(phase==2){phase=3;index=0;}
                    else {ManualStructureRecords.get(w).replace(token,campus?"site/academy":"site/academy_main",0,origin.offset(0,1,55),box);finish(true,(campus?"Комплекс создан. Вход: ":"Главный корпус создан. Вход: ")+origin.offset(0,1,55).toShortString());}
                }
            }catch(RuntimeException e){finish(false,e.getMessage());}
        }
        void finish(boolean ok,String message){chunks.close();ACTIVE.remove(w,this);if(ok)s.sendSuccess(()->Component.literal("Академия: "+message),true);else s.sendFailure(Component.literal("Академия: "+message+(reserved?" Частичная площадка сохранена и зарезервирована.":"")));}
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){for(var j:List.copyOf(ACTIVE.values()))if(j.w.getServer()==e.getServer())j.step();}
    @SubscribeEvent public static void unload(LevelEvent.Unload e){if(e.getLevel() instanceof ServerLevel w){var j=ACTIVE.get(w);if(j!=null)j.finish(false,"Мир выгружен.");}}
    @SubscribeEvent public static void stop(ServerStoppingEvent e){for(var j:List.copyOf(ACTIVE.values()))if(j.w.getServer()==e.getServer())j.finish(false,"Сервер остановлен.");}
    private AcademyGenerationJobs(){}
}
