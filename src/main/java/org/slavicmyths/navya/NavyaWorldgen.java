package org.slavicmyths.navya;

import org.slavicmyths.world.structures.StructureRegistry;

import org.slavicmyths.world.biomes.NetherBiomeCatalog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.structure.*;
import net.neoforged.neoforge.registries.DeferredHolder;
@net.neoforged.fml.common.EventBusSubscriber(modid="slavicmyths")
public final class NavyaWorldgen {
    public static final ResourceKey<Biome> BIOME=NetherBiomeCatalog.NAVYA_GROVE;
    public static final DeferredHolder<StructureType<?>,StructureType<NavyaHeartStructure>> HEART=StructureRegistry.STRUCTURES.register("navya_heart",()->()->NavyaHeartStructure.CODEC);
    public static final DeferredHolder<net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType,net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType> PIECE=StructureRegistry.PIECES.register("navya_heart",()->(context,tag)->new NavyaHeartPiece(tag));
    public static ResourceLocation id(String name){return ResourceLocation.fromNamespaceAndPath("slavicmyths",name);}
    public static boolean protectedChunk(WorldGenLevel world,BlockPos pos){
        for(var entry:world.getChunk(pos).getAllReferences().entrySet()) {
            var key=world.registryAccess().registryOrThrow(Registries.STRUCTURE).getKey(entry.getKey());
            if(!entry.getValue().isEmpty() && (key==null || !key.equals(id("navya_heart"))))return true;
        }
        return false;
    }
    public static boolean heartChunk(WorldGenLevel world,BlockPos pos){
        for(var entry:world.getChunk(pos).getAllReferences().entrySet())
            if(!entry.getValue().isEmpty() && id("navya_heart").equals(world.registryAccess().registryOrThrow(Registries.STRUCTURE).getKey(entry.getKey())))return true;
        return false;
    }
    @net.neoforged.bus.api.SubscribeEvent public static void loaded(net.neoforged.neoforge.event.server.ServerAboutToStartEvent event){
        NetherBiomeCatalog.appendToPreset(event.getServer().registryAccess(), BIOME);
    }
    public static void init(){ }
    private NavyaWorldgen(){ }
}
