package org.slavicmyths.trophy;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ChunkEvent;
import org.slavicmyths.poloz.PolozTrophy;
import org.slavicmyths.marine.*;

/** Trim obsolete cells without breaking their valid owner or changing any existing item ID. */
@EventBusSubscriber(modid="slavicmyths")
public final class TrophySizeMigration {
 private TrophySizeMigration(){}
 @SubscribeEvent public static void loaded(ChunkEvent.Load event){
  if(!(event.getLevel() instanceof ServerLevel world)||!(event.getChunk() instanceof LevelChunk loaded))return;
  world.getServer().execute(()->{
   var chunks=world.getChunkSource();
   if(chunks.getChunkNow(loaded.getPos().x,loaded.getPos().z)!=loaded)return;
   // Check loaded neighbors too: old footprints and new display cells may cross a chunk edge.
   // Palette filtering avoids touching ordinary worldgen sections.
   for(int dz=-1;dz<=1;dz++)for(int dx=-1;dx<=1;dx++){
    var chunk=chunks.getChunkNow(loaded.getPos().x+dx,loaded.getPos().z+dz);
    if(chunk!=null)scan(world,chunk);
   }
  });
 }
 private static boolean candidate(BlockState s){
  var block=s.getBlock();
  return block instanceof TrophyHeadBlock trophy&&trophy.legacy(s)
   ||block instanceof TrophyHeadReserveBlock
   ||block instanceof PolozTrophy&&!PolozTrophy.validCell(s.getValue(PolozTrophy.CELL))
   ||block instanceof StratimBirdHeadBlock&&StratimBirdHeadBlock.legacy(s)
   ||block instanceof OceanZmeyHeadBlock ocean&&ocean.legacy(s)
   ||block instanceof DeepSeaSerpentTrophyBlock deep&&deep.legacy(s)
   ||block instanceof DisplayTrophyBlock;
 }
 private static void scan(ServerLevel world,LevelChunk chunk){
  var sections=chunk.getSections();
  for(int section=0;section<sections.length;section++){
   var cells=sections[section];if(cells.hasOnlyAir()||!cells.maybeHas(TrophySizeMigration::candidate))continue;
   int bottom=world.getMinBuildHeight()+section*16;
   for(int y=0;y<16;y++)for(int z=0;z<16;z++)for(int x=0;x<16;x++){
    var state=cells.getBlockState(x,y,z);if(!candidate(state))continue;
    BlockPos pos=new BlockPos(chunk.getPos().getMinBlockX()+x,bottom+y,chunk.getPos().getMinBlockZ()+z);
    if(state.getBlock() instanceof DisplayTrophyBlock display){repairDisplay(world,pos,state,display);continue;}
    if(state.getBlock() instanceof TrophyHeadReserveBlock&&!TrophyHeadReserveBlock.legacy(state,world,pos))continue;
    world.removeBlock(pos,false);
   }
  }
 }
 private static void repairDisplay(ServerLevel world,BlockPos pos,BlockState state,DisplayTrophyBlock block){
  int cell=state.getValue(DisplayTrophyBlock.CELL);var f=state.getValue(DisplayTrophyBlock.FACING);
  if(!DisplayTrophyBlock.valid(block.kind,cell)){world.removeBlock(pos,false);return;}
  if(cell!=0){
   var root=DisplayTrophyBlock.root(pos,state);
   if(world.hasChunkAt(root)&&!block.owns(world.getBlockState(root),f,0))world.removeBlock(pos,false);
   return;
  }
  for(int n=1;n<18;n++)if(DisplayTrophyBlock.valid(block.kind,n)){
   var at=DisplayTrophyBlock.pos(pos,f,n);
   if(world.hasChunkAt(at)&&!block.owns(world.getBlockState(at),f,n)){world.destroyBlock(pos,true);return;}
  }
 }
}
