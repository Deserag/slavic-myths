package org.slavicmyths.trophy;

import com.mojang.serialization.*;
import net.minecraft.core.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.*;

public final class DisplayTrophyBlock extends HorizontalDirectionalBlock {
 public static final IntegerProperty CELL=IntegerProperty.create("cell",0,17);
 public final DisplayTrophies.Kind kind;
 private final VoxelShape[][] shapes=new VoxelShape[4][18];
 private static final MapCodec<DisplayTrophyBlock> CODEC=com.mojang.serialization.codecs.RecordCodecBuilder.mapCodec(i->i.group(Codec.STRING.xmap(DisplayTrophies.Kind::valueOf,Enum::name).fieldOf("kind").forGetter(b->b.kind),propertiesCodec()).apply(i,DisplayTrophyBlock::new));
 public DisplayTrophyBlock(DisplayTrophies.Kind k){this(k,Properties.of().strength(3F).sound(SoundType.BONE_BLOCK).noOcclusion().pushReaction(PushReaction.BLOCK));}
 private DisplayTrophyBlock(DisplayTrophies.Kind k,Properties p){super(p.requiresCorrectToolForDrops());kind=k;registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(CELL,0));for(Direction f:Direction.Plane.HORIZONTAL)for(int c=0;c<18;c++)shapes[f.get2DDataValue()][c]=shape(k,c,f);}
 @Override protected MapCodec<DisplayTrophyBlock> codec(){return CODEC;}
 @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState>b){b.add(FACING,CELL);}
 public static int cell(int x,int y,int z){return x+3*z+9*y;}
 public static boolean valid(DisplayTrophies.Kind k,int c){return c>=0&&c<18&&c%3<k.width&&c/9<k.height&&c/3%3<k.depth;}
 public static BlockPos pos(BlockPos root,Direction f,int c){return root.relative(f.getClockWise(),c%3).relative(f.getOpposite(),c/3%3).above(c/9);}
 public static BlockPos root(BlockPos p,BlockState s){return p.subtract(pos(BlockPos.ZERO,s.getValue(FACING),s.getValue(CELL)));}
 public boolean owns(BlockState s,Direction face,int c){return s.is(this)&&s.getValue(FACING)==face&&s.getValue(CELL)==c;}
 @Override public BlockState getStateForPlacement(BlockPlaceContext c){
  var w=c.getLevel();var p=c.getClickedPos();var face=c.getHorizontalDirection().getOpposite();
  for(int n=0;n<18;n++)if(valid(kind,n)){
   var at=pos(p,face,n);var state=defaultBlockState().setValue(FACING,face).setValue(CELL,n);
   if(!w.hasChunkAt(at)||at.getY()<w.getMinBuildHeight()||at.getY()>=w.getMaxBuildHeight()||!w.getWorldBorder().isWithinBounds(at)||!w.getBlockState(at).canBeReplaced(c)||!w.isUnobstructed(state,at,CollisionContext.empty())||c.getPlayer()!=null&&!c.getPlayer().mayUseItemAt(at,c.getClickedFace(),c.getItemInHand()))return null;
  }
  return defaultBlockState().setValue(FACING,face);
 }
 @Override public void setPlacedBy(Level w,BlockPos p,BlockState s,LivingEntity placer,ItemStack stack){
  if(w.isClientSide)return;
  for(int n=1;n<18;n++)if(valid(kind,n))w.setBlock(pos(p,s.getValue(FACING),n),s.setValue(CELL,n),3);
 }
 @Override public BlockState playerWillDestroy(Level w,BlockPos p,BlockState s,Player player){
  if(!w.isClientSide&&player.isCreative()&&s.getValue(CELL)!=0){var at=root(p,s);if(w.hasChunkAt(at)&&owns(w.getBlockState(at),s.getValue(FACING),0))w.destroyBlock(at,false);}
  return super.playerWillDestroy(w,p,s,player);
 }
 @Override protected void onRemove(BlockState s,Level w,BlockPos p,BlockState next,boolean moving){
  super.onRemove(s,w,p,next,moving);if(w.isClientSide||s.is(next.getBlock()))return;
  Direction f=s.getValue(FACING);BlockPos at=root(p,s);
  if(s.getValue(CELL)!=0){if(w.hasChunkAt(at)&&owns(w.getBlockState(at),f,0))org.slavicmyths.trophy.TrophyHarvest.removeAnchor(w,at);return;}
  for(int n=1;n<18;n++)if(valid(kind,n)){BlockPos other=pos(at,f,n);if(w.hasChunkAt(other)&&owns(w.getBlockState(other),f,n))w.removeBlock(other,false);}
 }
 @Override public void animateTick(BlockState state,Level world,BlockPos pos,net.minecraft.util.RandomSource random){
  if(state.getValue(CELL)!=0||random.nextInt(8)!=0)return;
  Direction f=state.getValue(FACING);
  double side=(random.nextDouble()-.5)*kind.width*.72;
  double forward=.32+random.nextDouble()*.35;
  double cx=pos.getX()+.5+f.getClockWise().getStepX()*((kind.width-1)*.5+side)+f.getStepX()*forward;
  double cz=pos.getZ()+.5+f.getClockWise().getStepZ()*((kind.width-1)*.5+side)+f.getStepZ()*forward;
  var particle=switch(kind){
   case ANT_QUEEN->net.minecraft.core.particles.ParticleTypes.MYCELIUM;
   case BLACK_HYENA->net.minecraft.core.particles.ParticleTypes.SMOKE;
   case JACKAL->net.minecraft.core.particles.ParticleTypes.ASH;
   case SKARAPEYA->net.minecraft.core.particles.ParticleTypes.SPORE_BLOSSOM_AIR;
   case INDRIK->net.minecraft.core.particles.ParticleTypes.ENCHANT;
   case BASILISK->net.minecraft.core.particles.ParticleTypes.WITCH;
   case ASPID->net.minecraft.core.particles.ParticleTypes.SMALL_FLAME;
   case SKY_WHALE->net.minecraft.core.particles.ParticleTypes.REVERSE_PORTAL;
  };
  world.addParticle(particle,cx,pos.getY()+kind.height*.6,cz,0,.018,0);
 }
 @Override public BlockState rotate(BlockState s,Rotation r){return s.setValue(FACING,r.rotate(s.getValue(FACING)));}
 @Override public BlockState mirror(BlockState s,Mirror m){return rotate(s,m.getRotation(s.getValue(FACING)));}
 @Override public VoxelShape getShape(BlockState s,BlockGetter w,BlockPos p,CollisionContext c){return shapes[s.getValue(FACING).get2DDataValue()][s.getValue(CELL)];}
 @Override public VoxelShape getCollisionShape(BlockState s,BlockGetter w,BlockPos p,CollisionContext c){return getShape(s,w,p,c);}
 private static VoxelShape shape(DisplayTrophies.Kind k,int cell,Direction f){
  if(!valid(k,cell))return Shapes.empty();int dx=16*(cell%3),dy=16*(cell/9),dz=16*(cell/3%3);VoxelShape result=Shapes.empty();
  for(int[] b:k.boxes){int x=Math.max(0,b[0]-dx),y=Math.max(0,b[1]-dy),z=Math.max(0,b[2]-dz),X=Math.min(16,b[3]-dx),Y=Math.min(16,b[4]-dy),Z=Math.min(16,b[5]-dz);if(x>=X||y>=Y||z>=Z)continue;
   VoxelShape piece=switch(f){case EAST->Block.box(16-Z,y,x,16-z,Y,X);case SOUTH->Block.box(16-X,y,16-Z,16-x,Y,16-z);case WEST->Block.box(z,y,16-X,Z,Y,16-x);default->Block.box(x,y,z,X,Y,Z);};result=Shapes.or(result,piece);
  }
  return result.optimize();
 }

 @Override public boolean onDestroyedByPlayer(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.player.Player player, boolean willHarvest, net.minecraft.world.level.material.FluidState fluid) {
  return org.slavicmyths.trophy.TrophyHarvest.duringPlayerBreak(player,willHarvest,()->super.onDestroyedByPlayer(state,level,pos,player,willHarvest,fluid));
 }
}
