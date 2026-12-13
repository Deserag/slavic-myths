package org.slavicmyths.worldgen;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.flat.FlatLayerInfo;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/** Only the exact Academy superflat template opts into one automatic pre-login campus build.
 * A persisted attempt prevents duplication or unsafe overwrites after shutdown. */
@EventBusSubscriber(modid="slavicmyths")
public final class AcademyTestWorld {
    public static final BlockPos CENTER=new BlockPos(0,200,0);
    private static final String KEY="slavicmyths_academy_test_world";
    public static final int NEW=0,BUILDING=1,COMPLETE=2,FAILED=3;
    public static boolean isAcademyPreset(ServerLevel level){
        return level.getChunkSource().getGenerator() instanceof FlatLevelSource flat&&matchesLayers(flat.settings().getLayersInfo());
    }
    public static boolean matchesLayers(List<FlatLayerInfo> l){
        return l.size()==5&&layer(l.get(0),1,Blocks.BEDROCK)&&layer(l.get(1),120,Blocks.STONE)
            &&layer(l.get(2),1,Blocks.CHISELED_DEEPSLATE)&&layer(l.get(3),3,Blocks.DIRT)&&layer(l.get(4),1,Blocks.GRASS_BLOCK);
    }
    private static boolean layer(FlatLayerInfo layer,int count,net.minecraft.world.level.block.Block block){
        return layer.getHeight()==count&&layer.getBlockState().is(block);
    }
    public static final class State extends SavedData{
        private int phase=NEW;
        public int phase(){return phase;}
        public void phase(int value){phase=value;setDirty();}
        public static State load(CompoundTag tag){var s=new State();s.phase=tag.getInt("Phase");return s;}
        @Override public CompoundTag save(CompoundTag tag,HolderLookup.Provider registries){tag.putInt("Phase",phase);return tag;}
    }
    private static State state(ServerLevel level){return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(State::new,(tag,registries)->State.load(tag)),KEY);}
    @SubscribeEvent
    public static void explainEncounters(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ServerLevel level = player.getServer().overworld();
        if (!isAcademyPreset(level) || state(level).phase() != COMPLETE) return;
        String message = level.getDifficulty() == Difficulty.PEACEFUL
                ? "slavicmyths.academy.test_world.peaceful"
                : "slavicmyths.academy.test_world.encounters";
        player.sendSystemMessage(Component.translatable(message));
    }
    @SubscribeEvent public static void beforePlayers(ServerStartedEvent e){
        var level=e.getServer().overworld();
        if(!isAcademyPreset(level))return;
        var state=state(level);
        if(state.phase()==COMPLETE)return;
        if(state.phase()!=NEW){
            state.phase(FAILED);
            LogUtils.getLogger().error("Academy test world contains an interrupted build; create a fresh preset world. No automatic overwrite.");
            return;
        }
        // Persist the attempt before touching any chunks. Never replay a partial construction.
        state.phase(BUILDING);level.getDataStorage().save();
        long begin=System.nanoTime();
        try{
            var entry=AcademyGenerationJobs.buildBeforeLogin(level,CENTER);
            level.setDefaultSpawnPos(entry,180F);
            state.phase(COMPLETE);
            level.getDataStorage().save();
            LogUtils.getLogger().info("Academy ready before player login; elapsed {} ms", (System.nanoTime()-begin)/1_000_000L);
        }catch(RuntimeException ex){
            state.phase(FAILED);level.getDataStorage().save();
            LogUtils.getLogger().error("Academy pre-spawn build incomplete; use a fresh test world",ex);
        }
    }
    private AcademyTestWorld(){}
}
