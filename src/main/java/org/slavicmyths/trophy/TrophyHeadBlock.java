package org.slavicmyths.trophy;

import com.mojang.serialization.*;
import net.minecraft.core.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.shapes.*;
import net.minecraft.world.level.material.PushReaction;

/** One or two occupied cells, one rendering/loot anchor, following Poloz's removal model. */
public final class TrophyHeadBlock extends HorizontalDirectionalBlock implements EntityBlock {
 public static final EnumProperty<DoubleBlockHalf> HALF=BlockStateProperties.DOUBLE_BLOCK_HALF;
 public enum Quarter implements net.minecraft.util.StringRepresentable {
  NW("nw",0,0), NE("ne",1,0), SW("sw",0,1), SE("se",1,1);
  public final String name;public final int dx,dz;
  Quarter(String name,int dx,int dz){this.name=name;this.dx=dx;this.dz=dz;}
  @Override public String getSerializedName(){return name;}
 }
 public static final EnumProperty<Quarter> QUARTER=EnumProperty.create("quarter",Quarter.class);
 public enum Cell implements net.minecraft.util.StringRepresentable {
  A("a",0,0),B("b",1,0),C("c",2,0),D("d",3,0),E("e",4,0),F("f",0,1),G("g",1,1),H("h",2,1),I("i",3,1),J("j",4,1),K("k",0,2),L("l",1,2),M("m",2,2),N("n",3,2),O("o",4,2),P("p",0,3),Q("q",1,3),R("r",2,3),S("s",3,3),T("t",4,3),U("u",0,4),V("v",1,4),W("w",2,4),X("x",3,4),Y("y",4,4);
  public final String name;public final int dx,dz;Cell(String n,int x,int z){name=n;dx=x;dz=z;}
  @Override public String getSerializedName(){return name;}
 }
 public static final EnumProperty<Cell> CELL=EnumProperty.create("cell",Cell.class);
 public static boolean nineCell(Cell cell,Direction face){return cell.dx<(face.getAxis()==Direction.Axis.X?TrophyHeads.NINE_DEPTH:TrophyHeads.NINE_WIDTH)&&cell.dz<(face.getAxis()==Direction.Axis.X?TrophyHeads.NINE_WIDTH:TrophyHeads.NINE_DEPTH);}
 private boolean nineMor(){return kind==TrophyHeads.Kind.NINE_MOR_SERPENT;}
 private static BlockPos nineAnchor(BlockPos pos,BlockState state){Cell cell=state.getValue(CELL);return pos.offset(-cell.dx,0,-cell.dz);}

 private static BlockPos widePos(BlockPos anchor,Direction face,Quarter quarter){
  return anchor.relative(face.getClockWise(),quarter.dx).relative(face.getOpposite(),quarter.dz);
 }
 private static BlockPos wideAnchor(BlockPos pos,BlockState state){
  Quarter q=state.getValue(QUARTER);Direction f=state.getValue(FACING);
  return pos.relative(f.getCounterClockWise(),q.dx).relative(f,q.dz);
 }
 public final TrophyHeads.Kind kind;
 private boolean owl(){return kind==TrophyHeads.Kind.WINTER_OWL;}
 public static BlockPos owlPos(BlockPos anchor,Direction face,int index){return anchor.relative(face.getClockWise(),index%4).relative(face.getOpposite(),index/4%3).above(index/12);}
 public static int owlIndex(BlockState s){return s.getValue(CELL).ordinal()+(s.getValue(HALF)==DoubleBlockHalf.UPPER?24:0);}
 private BlockState owlCell(BlockState s,int index){return s.setValue(CELL,Cell.values()[index%24]).setValue(HALF,index>=24?DoubleBlockHalf.UPPER:DoubleBlockHalf.LOWER);}
 private static BlockPos owlAnchor(BlockPos p,BlockState s){return p.subtract(owlPos(BlockPos.ZERO,s.getValue(FACING),owlIndex(s)));}
 public static boolean validOwlCell(int i){return i>=0&&i<24&&i%4<3&&i/4%3<2;}
 private boolean oldTallKind(){return kind==TrophyHeads.Kind.LIKHO||kind==TrophyHeads.Kind.MOR_LIKHO||kind==TrophyHeads.Kind.PODZEMNIK;}
 public boolean legacy(BlockState s){return owl()&&!validOwlCell(owlIndex(s))||nineMor()&&!nineCell(s.getValue(CELL),s.getValue(FACING))||oldTallKind()&&s.getValue(HALF)==DoubleBlockHalf.UPPER;}
 private boolean ravenLong(){return kind==TrophyHeads.Kind.MOROVOY_RAVEN;}
 public TrophyHeadBlock(TrophyHeads.Kind k){this(k,Properties.of().strength(3).sound(SoundType.BONE_BLOCK).noOcclusion().pushReaction(PushReaction.BLOCK));}
 private TrophyHeadBlock(TrophyHeads.Kind k,Properties p){super(p.requiresCorrectToolForDrops());kind=k;registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(HALF,DoubleBlockHalf.LOWER).setValue(QUARTER,Quarter.NW).setValue(CELL,Cell.A));}
 private static final MapCodec<TrophyHeadBlock> CODEC=com.mojang.serialization.codecs.RecordCodecBuilder.mapCodec(i->i.group(Codec.STRING.xmap(TrophyHeads.Kind::valueOf,Enum::name).fieldOf("kind").forGetter(b->b.kind),propertiesCodec()).apply(i,TrophyHeadBlock::new));
 @Override protected MapCodec<TrophyHeadBlock> codec(){return CODEC;}
 @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState>b){b.add(FACING,HALF,QUARTER,CELL);}
 @Override public BlockState rotate(BlockState s,Rotation r){return s.setValue(FACING,r.rotate(s.getValue(FACING)));}
 @Override public BlockState mirror(BlockState s,Mirror m){return rotate(s,m.getRotation(s.getValue(FACING)));}
 @Override public BlockState getStateForPlacement(BlockPlaceContext c){
  if(owl()){var w=c.getLevel();var anchor=c.getClickedPos();Direction face=c.getHorizontalDirection().getOpposite();for(int i=0;i<36;i++){if(!validOwlCell(i))continue;BlockPos at=owlPos(anchor,face,i);if(!w.hasChunkAt(at)||at.getY()<w.getMinBuildHeight()||at.getY()>=w.getMaxBuildHeight()||!w.getWorldBorder().isWithinBounds(at)||!w.getBlockState(at).canBeReplaced(c)||c.getPlayer()!=null&&!c.getPlayer().mayUseItemAt(at,c.getClickedFace(),c.getItemInHand()))return null;}return defaultBlockState().setValue(FACING,face);}
  if(nineMor()){
   var world=c.getLevel();BlockPos anchor=c.getClickedPos();Direction face=c.getHorizontalDirection().getOpposite();
   for(Cell cell:Cell.values())if(nineCell(cell,face))for(int y=0;y<TrophyHeads.NINE_HEIGHT;y++){BlockPos at=anchor.offset(cell.dx,y,cell.dz);
    if(!world.hasChunkAt(at)||at.getY()>=world.getMaxBuildHeight()||!world.getWorldBorder().isWithinBounds(at)||!world.getBlockState(at).canBeReplaced(c)||c.getPlayer()!=null&&!c.getPlayer().mayUseItemAt(at,c.getClickedFace(),c.getItemInHand()))return null;
   }
   return defaultBlockState().setValue(FACING,c.getHorizontalDirection().getOpposite());
  }
  if(ravenLong()){
   var world=c.getLevel();BlockPos anchor=c.getClickedPos();Direction face=c.getHorizontalDirection().getOpposite();
   for(BlockPos at:new BlockPos[]{anchor,anchor.relative(face)}){
    if(!world.hasChunkAt(at)||at.getY()>=world.getMaxBuildHeight()||!world.getWorldBorder().isWithinBounds(at)||!world.getBlockState(at).canBeReplaced(c)||c.getPlayer()!=null&&!c.getPlayer().mayUseItemAt(at,c.getClickedFace(),c.getItemInHand()))return null;
   }
   return defaultBlockState().setValue(FACING,face).setValue(QUARTER,Quarter.NW);
  }
  if(kind.wide()){
   var w=c.getLevel();BlockPos p=c.getClickedPos();
   Direction face=c.getHorizontalDirection().getOpposite();
   for(Quarter q:Quarter.values()){
    BlockPos at=widePos(p,face,q);
    if(!w.hasChunkAt(at)||at.getY()>=w.getMaxBuildHeight()||!w.getWorldBorder().isWithinBounds(at)||!w.getBlockState(at).canBeReplaced(c)||c.getPlayer()!=null&&!c.getPlayer().mayUseItemAt(at,c.getClickedFace(),c.getItemInHand()))return null;
   }
   return defaultBlockState().setValue(FACING,face).setValue(QUARTER,Quarter.NW);
  }
  var w=c.getLevel();var p=c.getClickedPos();
  for(int k=0;k<kind.height;k++){
   var at=p.above(k);
   if(!w.hasChunkAt(at)||at.getY()>=w.getMaxBuildHeight()||!w.getWorldBorder().isWithinBounds(at)||!w.getBlockState(at).canBeReplaced(c)||c.getPlayer()!=null&&!c.getPlayer().mayUseItemAt(at,c.getClickedFace(),c.getItemInHand()))return null;
  }
  return defaultBlockState().setValue(FACING,(kind==TrophyHeads.Kind.MAGMA_LORD||kind.ordinal()>=TrophyHeads.Kind.GROVE_GUARDIAN.ordinal())&&c.getClickedFace().getAxis().isHorizontal()?c.getClickedFace():c.getHorizontalDirection().getOpposite());
 }
 @Override public void setPlacedBy(Level w,BlockPos p,BlockState s,LivingEntity e,ItemStack stack){
  if(w.isClientSide)return;
  if(owl()){for(int i=1;i<36;i++)if(validOwlCell(i))w.setBlock(owlPos(p,s.getValue(FACING),i),owlCell(s,i),3);return;}
  if(nineMor()){
   for(Cell cell:Cell.values())if(cell!=Cell.A&&nineCell(cell,s.getValue(FACING)))w.setBlock(p.offset(cell.dx,0,cell.dz),s.setValue(CELL,cell),3);
   BlockState reserve=TrophyHeads.NINE_RESERVE.get().defaultBlockState();
   for(int y=1;y<TrophyHeads.NINE_HEIGHT;y++)for(Cell cell:Cell.values())if(nineCell(cell,s.getValue(FACING))){
    w.setBlock(p.offset(cell.dx,y,cell.dz),reserve.setValue(TrophyHeadReserveBlock.CELL,cell).setValue(TrophyHeadReserveBlock.Y_OFFSET,y),3);
   }
   return;
  }
  if(ravenLong()){w.setBlock(p.relative(s.getValue(FACING)),s.setValue(QUARTER,Quarter.NE),3);return;}
  if(kind.wide()){
   for(Quarter q:Quarter.values())if(q!=Quarter.NW)w.setBlock(widePos(p,s.getValue(FACING),q),s.setValue(QUARTER,q),3);
   return;
  }
  if(kind.height==2)w.setBlock(p.above(),s.setValue(HALF,DoubleBlockHalf.UPPER),3);
 }
 @Override public RenderShape getRenderShape(BlockState s){return RenderShape.ENTITYBLOCK_ANIMATED;}
 private boolean singleZmeyHead(){return kind==TrophyHeads.Kind.FIRE_SERPENT||kind==TrophyHeads.Kind.MOR_SERPENT||kind==TrophyHeads.Kind.MOROVOY_FIRE_ZMEY;}
 private static final VoxelShape ZMEY_SHAPE=Block.box(2.0D,0.0D,2.0D,14.0D,12.0D,14.0D);
 /** The raven occupies its anchor block; the narrow beak projects into one front cell. */
 private static VoxelShape ravenShape(BlockState state){
  if(state.getValue(QUARTER)==Quarter.NW)return Block.box(2,0,2,14,15,14);
  if(state.getValue(QUARTER)!=Quarter.NE)return Shapes.empty();
  return switch(state.getValue(FACING)){
   case NORTH->Block.box(5,2,3,11,10,16);
   case SOUTH->Block.box(5,2,0,11,10,13);
   case EAST->Block.box(0,2,5,13,10,11);
   case WEST->Block.box(3,2,5,16,10,11);
   default->Shapes.empty();
  };
 }
 @Override public VoxelShape getShape(BlockState s,BlockGetter w,BlockPos p,CollisionContext c){if(legacy(s))return Shapes.empty();if(owl())return TrophyCollisionShapes.owl(s.getValue(FACING),owlIndex(s));if(nineMor()){var cell=s.getValue(CELL);return TrophyCollisionShapes.nine(s.getValue(FACING),cell.dx,0,cell.dz);}if(ravenLong())return ravenShape(s);if(kind==TrophyHeads.Kind.MOROVOY_FIRE_ZMEY)return TrophyTwinShapes.get(s.getValue(FACING),s.getValue(QUARTER));if(singleZmeyHead())return ZMEY_SHAPE;var b=kind.bounds();int offset=s.getValue(HALF)==DoubleBlockHalf.UPPER?1:0;double bottom=Math.max(0,b[1]-offset),top=Math.min(1,b[4]-offset);if(top<=bottom)return Shapes.empty();if(s.getValue(FACING).getAxis()==Direction.Axis.X)return Shapes.box(b[2],bottom,b[0],b[5],top,b[3]);return Shapes.box(b[0],bottom,b[2],b[3],top,b[5]);}
 @Override public VoxelShape getCollisionShape(BlockState s,BlockGetter w,BlockPos p,CollisionContext c){return getShape(s,w,p,c);}
 /** The factory and BlockState.hasBlockEntity must agree for every possible state. */
 public boolean ownsBlockEntity(BlockState s){return (!owl()||owlIndex(s)==0)&&s.getValue(HALF)==DoubleBlockHalf.LOWER&&(!kind.wide()||s.getValue(QUARTER)==Quarter.NW)&&(!nineMor()||s.getValue(CELL)==Cell.A);}
 @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return ownsBlockEntity(s)?new Tile(p,s):null;}
 private BlockPos anchor(BlockPos p,BlockState s){return s.getValue(HALF)==DoubleBlockHalf.UPPER?p.below():p;}
 @Override public BlockState playerWillDestroy(Level w,BlockPos p,BlockState s,Player player){
  if(legacy(s))return super.playerWillDestroy(w,p,s,player);
  if(owl()){if(!w.isClientSide&&player.isCreative()&&owlIndex(s)!=0){BlockPos at=owlAnchor(p,s);BlockState core=w.getBlockState(at);if(core.is(this)&&owlIndex(core)==0&&core.getValue(FACING)==s.getValue(FACING))w.destroyBlock(at,false);}return super.playerWillDestroy(w,p,s,player);}
  if(nineMor()&&!w.isClientSide&&player.isCreative()&&s.getValue(CELL)!=Cell.A){BlockPos at=nineAnchor(p,s);if(w.getBlockState(at).is(this))w.destroyBlock(at,false);}
  if(ravenLong()&&!w.isClientSide&&player.isCreative()&&s.getValue(QUARTER)==Quarter.NE){
   BlockPos anchor=p.relative(s.getValue(FACING).getOpposite());
   if(w.getBlockState(anchor).is(this))w.destroyBlock(anchor,false);
  }
  if(kind.wide()&&!ravenLong()&&!w.isClientSide&&player.isCreative()&&s.getValue(QUARTER)!=Quarter.NW){BlockPos anchor=wideAnchor(p,s);if(w.getBlockState(anchor).is(this))w.destroyBlock(anchor,false);}if(!w.isClientSide&&player.isCreative()&&s.getValue(HALF)==DoubleBlockHalf.UPPER){var at=p.below();var lower=w.getBlockState(at);if(lower.is(this)&&lower.getValue(HALF)==DoubleBlockHalf.LOWER)w.destroyBlock(at,false);}return super.playerWillDestroy(w,p,s,player);}
 @Override protected void onRemove(BlockState s,Level w,BlockPos p,BlockState next,boolean moving){
  super.onRemove(s,w,p,next,moving);
  if(w.isClientSide||s.is(next.getBlock())||legacy(s))return;
  if(owl()){BlockPos root=owlAnchor(p,s);Direction face=s.getValue(FACING);if(owlIndex(s)!=0){BlockState core=w.getBlockState(root);if(core.is(this)&&owlIndex(core)==0&&core.getValue(FACING)==face)org.slavicmyths.trophy.TrophyHarvest.removeAnchor(w,root);}else{breakBurst(w,p);for(int i=1;i<36;i++){BlockPos at=owlPos(root,face,i);BlockState other=w.getBlockState(at);if(other.is(this)&&owlIndex(other)==i&&other.getValue(FACING)==face)w.removeBlock(at,false);}}return;}
  if(nineMor()){
   if(s.getValue(CELL)==Cell.A){
    breakBurst(w,p);
    for(Cell cell:Cell.values())if(cell!=Cell.A){
     BlockPos at=p.offset(cell.dx,0,cell.dz);
     BlockState other=w.getBlockState(at);
     if(other.is(this)&&other.getValue(CELL)==cell)w.removeBlock(at,false);
    }
    for(int y=1;y<6;y++)for(Cell cell:Cell.values()){
     BlockPos at=p.offset(cell.dx,y,cell.dz);
     BlockState other=w.getBlockState(at);
     if(other.is(TrophyHeads.NINE_RESERVE.get())&&other.getValue(TrophyHeadReserveBlock.CELL)==cell&&other.getValue(TrophyHeadReserveBlock.Y_OFFSET)==y)w.removeBlock(at,false);
    }
   }
   else{BlockPos at=nineAnchor(p,s);if(w.getBlockState(at).is(this))org.slavicmyths.trophy.TrophyHarvest.removeAnchor(w,at);}
   return;
  }
  if(ravenLong()){
   Direction face=s.getValue(FACING);
   if(s.getValue(QUARTER)==Quarter.NW){
    breakBurst(w,p);
    BlockPos front=p.relative(face);BlockState other=w.getBlockState(front);
    if(other.is(this)&&other.getValue(QUARTER)==Quarter.NE&&other.getValue(FACING)==face)w.removeBlock(front,false);
   }else if(s.getValue(QUARTER)==Quarter.NE){
    BlockPos anchor=p.relative(face.getOpposite());BlockState other=w.getBlockState(anchor);
    if(other.is(this)&&other.getValue(QUARTER)==Quarter.NW&&other.getValue(FACING)==face)org.slavicmyths.trophy.TrophyHarvest.removeAnchor(w,anchor);
   }
   return;
  }
  if(kind.wide()){
   if(s.getValue(QUARTER)==Quarter.NW){
    breakBurst(w,p);
    for(Quarter q:Quarter.values())if(q!=Quarter.NW){
     BlockPos at=widePos(p,s.getValue(FACING),q);
     BlockState other=w.getBlockState(at);if(other.is(this)&&other.getValue(QUARTER)==q&&other.getValue(FACING)==s.getValue(FACING))w.removeBlock(at,false);
    }
   }else{
    BlockPos anchor=wideAnchor(p,s);
    BlockState core=w.getBlockState(anchor);if(core.is(this)&&core.getValue(QUARTER)==Quarter.NW&&core.getValue(FACING)==s.getValue(FACING))org.slavicmyths.trophy.TrophyHarvest.removeAnchor(w,anchor);
   }
   return;
  }
  if(s.getValue(HALF)==DoubleBlockHalf.LOWER)breakBurst(w,p);
  if(kind.height==1){if(oldTallKind()&&s.getValue(HALF)==DoubleBlockHalf.LOWER){var upper=w.getBlockState(p.above());if(upper.is(this)&&upper.getValue(HALF)==DoubleBlockHalf.UPPER&&upper.getValue(FACING)==s.getValue(FACING))w.removeBlock(p.above(),false);}return;}
  var at=s.getValue(HALF)==DoubleBlockHalf.LOWER?p.above():p.below();
  var other=w.getBlockState(at);
  if(other.is(this)&&other.getValue(HALF)!=s.getValue(HALF)&&other.getValue(FACING)==s.getValue(FACING)){
   if(s.getValue(HALF)==DoubleBlockHalf.UPPER)org.slavicmyths.trophy.TrophyHarvest.removeAnchor(w,at);else w.removeBlock(at,false);
  }
 }
 private void breakBurst(Level world,BlockPos anchor){
  if(!(world instanceof net.minecraft.server.level.ServerLevel server))return;
  var particle=switch(kind){case WINTER_OWL,NORTH_WOLVERINE->net.minecraft.core.particles.ParticleTypes.SNOWFLAKE;case GROVE_GUARDIAN->net.minecraft.core.particles.ParticleTypes.ASH;case ZHARENITSA->net.minecraft.core.particles.ParticleTypes.SMALL_FLAME;case POSTEN->net.minecraft.core.particles.ParticleTypes.SOUL;case MAGMA_LORD->net.minecraft.core.particles.ParticleTypes.SMALL_FLAME;case TUGARIN->net.minecraft.core.particles.ParticleTypes.DRAGON_BREATH;case SKIM->net.minecraft.core.particles.ParticleTypes.CLOUD;case VOLKOLAK->net.minecraft.core.particles.ParticleTypes.SMOKE;case PODZEMNIK->net.minecraft.core.particles.ParticleTypes.ASH;case LIKHO->net.minecraft.core.particles.ParticleTypes.SOUL;case MOR_LIKHO->net.minecraft.core.particles.ParticleTypes.CRIMSON_SPORE;case MOROVOY_RAVEN->net.minecraft.core.particles.ParticleTypes.ASH;case MOR_SERPENT->net.minecraft.core.particles.ParticleTypes.SOUL;case MOROVOY_FIRE_ZMEY->net.minecraft.core.particles.ParticleTypes.DRAGON_BREATH;case FIRE_SERPENT->net.minecraft.core.particles.ParticleTypes.DRAGON_BREATH;case NINE_MOR_SERPENT->net.minecraft.core.particles.ParticleTypes.SOUL;};
  double height=Math.min(kind.height,1.8);
  double cx=anchor.getX()+(ravenLong()?.5:nineMor()?TrophyHeads.NINE_WIDTH*.5:kind.wide()?1:.5),cz=anchor.getZ()+(ravenLong()?.5:nineMor()?TrophyHeads.NINE_WIDTH*.5:kind.wide()?1:.5);
  server.sendParticles(particle,cx,anchor.getY()+height*.5,cz,kind.wide()?45:24,kind.wide()?.62:.325,height*.35,kind.wide()?.62:.325,.06);
  if(kind==TrophyHeads.Kind.MOROVOY_FIRE_ZMEY)server.sendParticles(net.minecraft.core.particles.ParticleTypes.SMALL_FLAME,cx+.40,anchor.getY()+.45,cz-.20,18,.24,.17,.3,.035);
 }
 public static final class Tile extends BlockEntity {public long clientLastFxTick=Long.MIN_VALUE;public float maskAngle,maskPrevious;public int maskCycle,guardianBurst;public boolean magmaAwake;public float magmaOpenness;public long magmaPoseTick=Long.MIN_VALUE;public Tile(BlockPos p,BlockState s){super(TrophyHeads.TILE.get(),p,s);}
 @Override public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket(){return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);}
 @Override public net.minecraft.nbt.CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider lookup){return saveWithoutMetadata(lookup);}
public net.minecraft.world.phys.AABB getRenderBoundingBox(){
 TrophyHeadBlock block=(TrophyHeadBlock)getBlockState().getBlock();
 if(block.owl())return new net.minecraft.world.phys.AABB(worldPosition).inflate(4);
 if(block.kind==TrophyHeads.Kind.NINE_MOR_SERPENT){boolean eastWest=getBlockState().getValue(FACING).getAxis()==Direction.Axis.X;return new net.minecraft.world.phys.AABB(worldPosition).expandTowards((eastWest?TrophyHeads.NINE_DEPTH:TrophyHeads.NINE_WIDTH)-1,TrophyHeads.NINE_HEIGHT-1,(eastWest?TrophyHeads.NINE_WIDTH:TrophyHeads.NINE_DEPTH)-1);}
 if(block.kind==TrophyHeads.Kind.MOROVOY_RAVEN){Direction face=getBlockState().getValue(FACING);return new net.minecraft.world.phys.AABB(worldPosition).expandTowards(face.getStepX(),0,face.getStepZ()).inflate(.125);}
 return new net.minecraft.world.phys.AABB(worldPosition).expandTowards(block.kind.wide()?1:0,block.kind.height-1,block.kind.wide()?1:0);
}}

 @Override public boolean onDestroyedByPlayer(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.player.Player player, boolean willHarvest, net.minecraft.world.level.material.FluidState fluid) {
  return org.slavicmyths.trophy.TrophyHarvest.duringPlayerBreak(player,willHarvest,()->super.onDestroyedByPlayer(state,level,pos,player,willHarvest,fluid));
 }
}
