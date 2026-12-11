package org.slavicmyths.worldgen;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.flat.FlatLayerInfo;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Only the exact Academy superflat template opts into one automatic, bounded campus build.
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
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        var level=e.getServer().overworld();
        if(!isAcademyPreset(level))return;
        var state=state(level);
        if(state.phase()==BUILDING&&!AcademyGenerationJobs.busy(level)){
            // A previous process stopped mid-construction. Never erase or duplicate the site.
            state.phase(FAILED);return;
        }
        if(state.phase()!=NEW||level.players().isEmpty()||AcademyGenerationJobs.busy(level)||ManualStructureJobs.active(level))return;
        state.phase(BUILDING);
        for(var player:level.players())player.sendSystemMessage(Component.literal("Академия: началось автоматическое строительство. Вход станет доступен после завершения."));
        if(AcademyGenerationJobs.startTestWorld(e.getServer().createCommandSourceStack().withLevel(level).withPermission(2),CENTER)==0)state.phase(FAILED);
    }
    static void finished(ServerLevel level,boolean ok,BlockPos entry,String message){
        var state=state(level);state.phase(ok?COMPLETE:FAILED);
        if(!ok){for(var player:level.players())player.sendSystemMessage(Component.literal("Академия: генерация остановлена. "+message));return;}
        level.setDefaultSpawnPos(entry,180F);
        for(var player:level.players()){
            // Only relocate initial visitors who stayed on the staging ground near the site.
            if(player.getY()<CENTER.getY()-50&&Math.abs(player.getX())<=128&&Math.abs(player.getZ())<=128)
                player.teleportTo(level,entry.getX()+.5,entry.getY(),entry.getZ()+.5,180F,0F);
            player.sendSystemMessage(Component.literal("Академия создана. Точка появления перенесена ко входу: "+entry.toShortString()));
        }
    }
    private AcademyTestWorld(){}
}
