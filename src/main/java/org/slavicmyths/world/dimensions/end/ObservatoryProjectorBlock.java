package org.slavicmyths.world.dimensions.end;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.BlockHitResult;

/** Three persistent, per-observatory activations. No worldgen-thread saved-data access or forced chunk loads. */
public final class ObservatoryProjectorBlock extends Block implements EntityBlock {
    public static final BooleanProperty ACTIVE=BooleanProperty.create("active");
    public ObservatoryProjectorBlock(Properties p){super(p);registerDefaultState(defaultBlockState().setValue(ACTIVE,false));}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){builder.add(ACTIVE);}
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new Tile(pos,state);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world,BlockState state,BlockEntityType<T> type){
        if(world.isClientSide)return null;
        return (w,p,s,t)->{if(t instanceof Tile tile&&w instanceof ServerLevel server)tile.tickResident(server);};
    }
    @Override protected InteractionResult useWithoutItem(BlockState state,Level world,BlockPos pos,Player player,BlockHitResult hit){
        if(player.isSpectator())return InteractionResult.PASS;
        if(world instanceof ServerLevel server&&server.getBlockEntity(pos) instanceof Tile tile)tile.activate(server,player);
        return InteractionResult.sidedSuccess(world.isClientSide);
    }
    public static final class Tile extends BlockEntity {
        private BlockPos origin;
        private int index=-1;
        public Tile(BlockPos pos,BlockState state){super(StarObservatoryBlocks.PROJECTOR_TILE.get(),pos,state);}
        public void bind(BlockPos center,int slot){origin=center.immutable();index=slot;setChanged();}
        private void tickResident(ServerLevel level){
            if(level.getGameTime()%40==0)trySpawnResident(level);
        }
        private void trySpawnResident(ServerLevel level){
            if(index!=StarObservatoryPlan.RESIDENT_DEVICE||origin==null)return;
            var expected=StarObservatoryPlan.DEVICES.get(StarObservatoryPlan.RESIDENT_DEVICE);
            if(!worldPosition.equals(origin.offset(expected.x(),expected.y(),expected.z())))return;
            var ledger=Progress.get(level);
            if(ledger.spawned(origin))return;
            if(org.slavicmyths.entity.boss.end.stargazer.StarEncounter.trySpawn(level,origin))ledger.recordSpawn(origin);
        }
        public boolean spawnStargazerForCommand(ServerLevel level){
            if(index!=StarObservatoryPlan.RESIDENT_DEVICE||origin==null)return false;
            var expected=StarObservatoryPlan.DEVICES.get(StarObservatoryPlan.RESIDENT_DEVICE);
            if(!worldPosition.equals(origin.offset(expected.x(),expected.y(),expected.z())))return false;
            var ledger=Progress.get(level);if(ledger.spawned(origin))return false;
            if(!org.slavicmyths.entity.boss.end.stargazer.StarEncounter.spawnForCommand(level,origin))return false;
            ledger.recordSpawn(origin);return true;
        }
        private void activate(ServerLevel level,Player player){
            if(origin==null||index<0||index>3||(!level.dimension().equals(Level.END)&&!level.dimension().equals(Level.OVERWORLD)))return;
            var expected=index==3?StarObservatoryPlan.LOCK:StarObservatoryPlan.DEVICES.get(index);
            if(!worldPosition.equals(origin.offset(expected.x(),expected.y(),expected.z())))return;
            var ledger=Progress.get(level);
            int mask=index<3?ledger.activate(origin,index):ledger.mask(origin);
            if(index<3){
                level.setBlock(worldPosition,getBlockState().setValue(ACTIVE,true),3);
                player.displayClientMessage(Component.translatable("slavicmyths.observatory.calibrated",Integer.bitCount(mask&7)),true);
                return;
            }
            if((mask&7)!=7){player.displayClientMessage(Component.translatable("slavicmyths.observatory.locked",Integer.bitCount(mask&7)),true);return;}
            // The lock is within reach of the gate. Never load a remote chunk or clear unrelated blocks.
            for(int dx=-1;dx<=1;dx++)for(int dy=-11;dy<=-8;dy++)if(!level.hasChunkAt(origin.offset(dx,dy,5)))return;
            for(int dx=-1;dx<=1;dx++)for(int dy=-11;dy<=-8;dy++){
                var p=origin.offset(dx,dy,5);
                if(level.getBlockState(p).is(StarObservatoryBlocks.GATE.get()))level.removeBlock(p,false);
            }
            level.setBlock(worldPosition,getBlockState().setValue(ACTIVE,true),3);
            player.displayClientMessage(Component.translatable("slavicmyths.observatory.open"),true);
        }
        @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider provider){super.saveAdditional(tag,provider);if(origin!=null){tag.putLong("Origin",origin.asLong());tag.putInt("Index",index);}}
        @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider provider){super.loadAdditional(tag,provider);origin=tag.contains("Origin")?BlockPos.of(tag.getLong("Origin")):null;index=tag.contains("Index")?tag.getInt("Index"):-1;}
    }
    private static final class Progress extends SavedData {
        private final CompoundTag masks=new CompoundTag(),residents=new CompoundTag();
        static Progress get(ServerLevel level){return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(Progress::new,(tag,lookup)->load(tag),null),"slavicmyths_star_observatory");}
        static Progress load(CompoundTag tag){var p=new Progress();p.masks.merge(tag.getCompound("Masks"));p.residents.merge(tag.getCompound("Residents"));return p;}
        boolean spawned(BlockPos origin){return residents.getBoolean(Long.toString(origin.asLong()));}
        void recordSpawn(BlockPos origin){residents.putBoolean(Long.toString(origin.asLong()),true);setDirty();}
        int mask(BlockPos origin){return masks.getInt(Long.toString(origin.asLong()))&7;}
        int activate(BlockPos origin,int slot){int old=mask(origin),next=old|1<<slot;if(old!=next){masks.putInt(Long.toString(origin.asLong()),next);setDirty();}return next;}
        @Override public CompoundTag save(CompoundTag tag,HolderLookup.Provider provider){tag.put("Masks",masks.copy());tag.put("Residents",residents.copy());return tag;}
    }
}
