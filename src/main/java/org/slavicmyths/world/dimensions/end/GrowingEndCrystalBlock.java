package org.slavicmyths.world.dimensions.end;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** One registered block, with a persistent anchor and real, individually lit occupied cells. */
public final class GrowingEndCrystalBlock extends Block {
    // Preserve the actual legacy property instance: the lighthouse and natural feature use it directly.
    public static final EnumProperty<Direction> TIP = SilentStoneGrowthBlock.TIP;
    public static final EnumProperty<Direction> MOUNT = EnumProperty.create("mount",Direction.class,
        Direction.UP,Direction.NORTH,Direction.SOUTH,Direction.EAST,Direction.WEST);
    public static final IntegerProperty STAGE = IntegerProperty.create("stage",1,5);
    public static final IntegerProperty PART = IntegerProperty.create("part",0,17);

    public GrowingEndCrystalBlock(Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(TIP,Direction.UP).setValue(MOUNT,Direction.UP)
            .setValue(STAGE,1).setValue(PART,0));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) {
        b.add(TIP,MOUNT,STAGE,PART);
    }
    public static int light(BlockState s) { return EndCrystalGeometry.light(s.getValue(STAGE)); }
    private static Direction direction(BlockState s) {
        return s.getValue(MOUNT)==Direction.UP?s.getValue(TIP):s.getValue(MOUNT);
    }
    private static BlockPos anchor(BlockPos p,BlockState s) {
        BlockPos off=EndCrystalGeometry.offset(s.getValue(PART),direction(s));
        return p.offset(-off.getX(),-off.getY(),-off.getZ());
    }
    private boolean matches(BlockState cell,BlockState root,int part) {
        return cell.is(this)&&cell.getValue(PART)==part&&cell.getValue(STAGE)==root.getValue(STAGE)
            &&direction(cell)==direction(root);
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) {
        Direction d=c.getClickedFace();
        BlockState s=defaultBlockState().setValue(TIP,d==Direction.DOWN?Direction.DOWN:Direction.UP)
            .setValue(MOUNT,d.getAxis().isHorizontal()?d:Direction.UP);
        return canSurvive(s,c.getLevel(),c.getClickedPos())?s:null;
    }
    @Override public boolean canSurvive(BlockState s,LevelReader world,BlockPos pos) {
        BlockPos root=anchor(pos,s);
        if (!world.hasChunkAt(root)) return true;
        if(s.getValue(PART)!=0) return matches(world.getBlockState(root),s,0);
        Direction d=direction(s);
        BlockPos support=root.relative(d.getOpposite());
        if (!world.hasChunkAt(support)) return true;
        BlockState base=world.getBlockState(support);
        return !base.is(this)&&base.isFaceSturdy(world,support,d);
    }
    @Override public VoxelShape getShape(BlockState s,BlockGetter world,BlockPos p,CollisionContext c) {
        return EndCrystalGeometry.shape(s.getValue(STAGE),s.getValue(PART),direction(s));
    }
    @Override public ItemInteractionResult useItemOn(ItemStack stack,BlockState s,Level world,BlockPos pos,
                                                     Player player,InteractionHand hand,BlockHitResult hit) {
        if(!stack.is(asItem())) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if(world.isClientSide) return ItemInteractionResult.SUCCESS;
        if(player.isSpectator()||!player.mayBuild()) return ItemInteractionResult.FAIL;
        BlockPos root=anchor(pos,s);
        if(!world.hasChunkAt(root)) return ItemInteractionResult.FAIL;
        BlockState current=world.getBlockState(root);
        if(!matches(current,s,0)||!growTo(world,root,current.getValue(STAGE)+1,player))
            return ItemInteractionResult.FAIL;
        if(!player.getAbilities().instabuild) stack.shrink(1);
        world.playSound(null,root,SoundEvents.AMETHYST_BLOCK_PLACE,SoundSource.BLOCKS,1F,1F);
        return ItemInteractionResult.CONSUME;
    }

    /** Server-side preflight and placement, usable by the island's future generation jobs. */
    public boolean growTo(Level world,BlockPos root,int stage,Player player) {
        if(world.isClientSide||stage<1||stage>EndCrystalGeometry.MAX_STAGE||!world.hasChunkAt(root)) return false;
        BlockState old=world.getBlockState(root);
        if(!old.is(this)||old.getValue(PART)!=0||stage<=old.getValue(STAGE)||!canSurvive(old,world,root)) return false;
        int previous=old.getValue(STAGE);
        Direction d=direction(old);
        BlockState next=old.setValue(STAGE,stage);
        BlockState[] previousStates=new BlockState[EndCrystalGeometry.count(stage)];
        for(int i=0;i<EndCrystalGeometry.count(stage);i++) {
            BlockPos at=root.offset(EndCrystalGeometry.offset(i,d));
            if(world.isOutsideBuildHeight(at)||!world.hasChunkAt(at)||!world.getWorldBorder().isWithinBounds(at)) return false;
            BlockState found=world.getBlockState(at);
            previousStates[i]=found;
            if(i<EndCrystalGeometry.count(previous)) {
                if(!matches(found,old,i)) return false;
            } else if(!found.isAir()) return false;
            if(player!=null&&(!world.mayInteract(player,at)||!world.isUnobstructed(next.setValue(PART,i),at,CollisionContext.empty()))) return false;
        }
        // Suppress neighbor shape propagation until all cells are committed.
        // Each cell retains its own collision and light; no renderer or ticking block entity.
        for(int i=0;i<EndCrystalGeometry.count(stage);i++) {
            BlockPos at=root.offset(EndCrystalGeometry.offset(i,d));
            if(!world.setBlock(at,next.setValue(PART,i),Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE)) {
                // Undo only the cells already changed by this transaction.
                for(int j=0;j<i;j++) {
                    BlockPos restore=root.offset(EndCrystalGeometry.offset(j,d));
                    if(matches(world.getBlockState(restore),next,j))
                        world.setBlock(restore,previousStates[j],Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
                }
                return false;
            }
        }
        boolean crossChunk=spansChunks(root,next);
        for(int i=0;i<EndCrystalGeometry.count(stage);i++) {
            BlockPos at=root.offset(EndCrystalGeometry.offset(i,d));
            world.updateNeighborsAt(at,this);
            if(crossChunk) world.scheduleTick(at,this,100);
        }
        return true;
    }

    @Override protected BlockState updateShape(BlockState s,Direction d,BlockState neighbor,LevelAccessor world,
                                               BlockPos p,BlockPos neighborPos) {
        if(s.getValue(PART)==0&&d==direction(s).getOpposite()&&!canSurvive(s,world,p))
            return Blocks.AIR.defaultBlockState();
        if(s.getValue(STAGE)>1) world.scheduleTick(p,this,1);
        return super.updateShape(s,d,neighbor,world,p,neighborPos);
    }
    @Override protected boolean isRandomlyTicking(BlockState s) { return s.getValue(STAGE)>1; }
    @Override public void randomTick(BlockState s,ServerLevel world,BlockPos p,RandomSource random) {
        validate(s,world,p);
    }
    @Override public void tick(BlockState s,ServerLevel world,BlockPos p,RandomSource random) {
        validate(s,world,p);
        // Persist a sparse retry only for formations whose support/cells cross chunk boundaries.
        // Ticks survive saving and resume when the corresponding chunk becomes active.
        if(s.getValue(STAGE)>1&&world.getBlockState(p).equals(s)&&spansChunks(anchor(p,s),s))
            world.scheduleTick(p,this,100);
    }
    private static boolean sameChunk(BlockPos a,BlockPos b) {
        return (a.getX()>>4)==(b.getX()>>4)&&(a.getZ()>>4)==(b.getZ()>>4);
    }
    private static boolean spansChunks(BlockPos root,BlockState s) {
        Direction d=direction(s);
        if(!sameChunk(root,root.relative(d.getOpposite()))) return true;
        for(int i=1;i<EndCrystalGeometry.count(s.getValue(STAGE));i++)
            if(!sameChunk(root,root.offset(EndCrystalGeometry.offset(i,d)))) return true;
        return false;
    }
    private void validate(BlockState s,ServerLevel world,BlockPos p) {
        if(!world.getBlockState(p).equals(s)) return;
        if(s.getValue(PART)>=EndCrystalGeometry.count(s.getValue(STAGE))) {world.removeBlock(p,false);return;}
        BlockPos root=anchor(p,s);
        if(!world.hasChunkAt(root)) return;
        BlockState core=world.getBlockState(root);
        if(!matches(core,s,0)) {world.removeBlock(p,false);return;}
        if(!canSurvive(core,world,root)) {world.destroyBlock(root,true);return;}
        if(s.getValue(PART)==0) {
            for(int i=1;i<EndCrystalGeometry.count(s.getValue(STAGE));i++) {
                BlockPos at=root.offset(EndCrystalGeometry.offset(i,direction(s)));
                if(world.hasChunkAt(at)&&!matches(world.getBlockState(at),s,i)) {
                    // Incomplete or externally edited formation: remove without duplicating drops.
                    world.removeBlock(root,false);return;
                }
            }
        }
    }

    @Override public BlockState playerWillDestroy(Level world,BlockPos p,BlockState s,Player player) {
        if(!world.isClientSide&&s.getValue(PART)!=0) {
            BlockPos root=anchor(p,s);
            if(world.hasChunkAt(root)) {
                BlockState core=world.getBlockState(root);
                if(matches(core,s,0)) {
                    if(!player.getAbilities().instabuild&&player.hasCorrectToolForDrops(core))
                        Block.dropResources(core,world,root,null,player,player.getMainHandItem());
                    // Leave the clicked cell in place for the normal mining path
                    // (tool wear and break statistics); onRemove handles the whole formation.
                }
            }
        }
        return super.playerWillDestroy(world,p,s,player);
    }
    @Override protected void onRemove(BlockState s,Level world,BlockPos p,BlockState next,boolean moving) {
        super.onRemove(s,world,p,next,moving);
        if(world.isClientSide||next.is(this)) return;
        BlockPos root=anchor(p,s);
        if(s.getValue(PART)!=0) {
            if(world.hasChunkAt(root)&&matches(world.getBlockState(root),s,0)) world.removeBlock(root,false);
            return;
        }
        for(int i=1;i<EndCrystalGeometry.count(s.getValue(STAGE));i++) {
            BlockPos at=root.offset(EndCrystalGeometry.offset(i,direction(s)));
            if(world.hasChunkAt(at)&&matches(world.getBlockState(at),s,i)) world.removeBlock(at,false);
        }
    }
}
