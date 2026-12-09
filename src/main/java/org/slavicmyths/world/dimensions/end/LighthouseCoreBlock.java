package org.slavicmyths.world.dimensions.end;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.end.lighthouse.GuardianContent;
import org.slavicmyths.entity.boss.end.lighthouse.LighthouseGuardian;

/** One natural guardian per generated heart. Crafted hearts do not summon residents. */
public final class LighthouseCoreBlock extends Block implements EntityBlock {
    public static final BooleanProperty MONUMENT=BooleanProperty.create("monument");
    public static final IntegerProperty OPTICAL= IntegerProperty.create("optical",0,2);
    public LighthouseCoreBlock(Properties properties){
        super(properties);registerDefaultState(defaultBlockState().setValue(MONUMENT,false).setValue(OPTICAL,0));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){builder.add(MONUMENT,OPTICAL);}
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new Tile(pos,state);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world,BlockState state,BlockEntityType<T> type){
        if(world.isClientSide||!state.getValue(MONUMENT))return null;
        return (w,p,s,t)->{if(t instanceof Tile tile&&w instanceof ServerLevel server)tile.serverTick(server);};
    }
    public static final class Tile extends BlockEntity {
        private boolean spawned;
        private java.util.UUID guardian;
        public Tile(BlockPos pos,BlockState state){super(LighthouseBlocks.CORE_TILE.get(),pos,state);}
        public boolean monument(){return getBlockState().getValue(MONUMENT);}
        public int opticalMode(){return getBlockState().getValue(OPTICAL);}
        public void opticalMode(int mode){
            if(level instanceof ServerLevel w&&monument()&&opticalMode()!=mode)w.setBlock(worldPosition,getBlockState().setValue(OPTICAL,Math.clamp(mode,0,2)),2);
        }
        private void serverTick(ServerLevel w){
            if(w.getGameTime()%40!=0)return;
            trySpawnGuardian(w);
        }
        private void trySpawnGuardian(ServerLevel w){
            if(!w.dimension().equals(Level.END)&&!w.dimension().equals(Level.OVERWORLD))return;
            BlockPos arena=worldPosition.below(111);
            if(spawned){
                if(opticalMode()!=0&&(guardian==null||!(w.getEntity(guardian) instanceof LighthouseGuardian g)||!g.isAlive()||!g.fighting()))opticalMode(0);
                return;
            }
            if(w.getDifficulty()==Difficulty.PEACEFUL||!w.hasChunkAt(arena))return;
            Vec3 center=Vec3.atBottomCenterOf(arena);
            if(w.players().stream().noneMatch(p->p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&p.position().distanceToSqr(center)<42*42))return;
            var mob=GuardianContent.TYPE.get().create(w);if(mob==null)return;
            mob.moveTo(center.x,center.y,center.z,0,0);mob.bind(arena,worldPosition);
            if(!w.noCollision(mob,mob.getBoundingBox()))return;
            if(w.addFreshEntity(mob)){guardian=mob.getUUID();spawned=true;setChanged();}
        }
        @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider provider){super.saveAdditional(tag,provider);tag.putBoolean("GuardianSpawned",spawned);if(guardian!=null)tag.putUUID("Guardian",guardian);}
        @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider provider){super.loadAdditional(tag,provider);spawned=tag.getBoolean("GuardianSpawned");guardian=tag.hasUUID("Guardian")?tag.getUUID("Guardian"):null;}
    }
}
