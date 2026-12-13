package org.slavicmyths.verify.safety;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid="ship_client_safety")
public final class EndGallerySurvey {
    private static final String[] STRUCTURES={
        "chernorizets_temple","great_lighthouse","sirin_palace","star_observatory","dragon_mother_island"
    };
    private static int type,cell,accepted;
    private static final int SIDE=17;

    @SubscribeEvent
    public static void sample(ServerTickEvent.Post event) {
        if(!Boolean.getBoolean("slavicmyths.endGallery") || type>=STRUCTURES.length
                || event.getServer().overworld().players().isEmpty()) return;
        ServerLevel end=event.getServer().getLevel(Level.END);
        if(end==null)throw new IllegalStateException("Missing End dimension");
        String name=STRUCTURES[type];
        var key=ResourceLocation.fromNamespaceAndPath("slavicmyths",name);
        var structure=end.registryAccess().registryOrThrow(Registries.STRUCTURE).get(key);
        var set=end.registryAccess().registryOrThrow(Registries.STRUCTURE_SET).get(key);
        if(structure==null||set==null)throw new IllegalStateException("Missing structure "+name);
        var spread=(RandomSpreadStructurePlacement)set.placement();
        var generator=end.getChunkSource().getGenerator();
        for(int batch=0;batch<6&&cell<SIDE*SIDE;batch++,cell++){
            int x=cell%SIDE-SIDE/2,z=cell/SIDE-SIDE/2;
            var at=spread.getPotentialStructureChunk(end.getSeed(),x*spread.spacing(),z*spread.spacing());
            var start=structure.generate(end.registryAccess(),generator,generator.getBiomeSource(),
                end.getChunkSource().randomState(),end.getStructureManager(),end.getSeed(),at,0,end,structure.biomes()::contains);
            if(start.isValid()){
                if(accepted++==0)System.out.println("END_STRUCTURE_EXAMPLE "+name+" "+start.getBoundingBox());
            }
        }
        if(cell==SIDE*SIDE){
            System.out.printf("END_STRUCTURE_SURVEY %s accepted=%d/%d seed=%d spacing=%d separation=%d%n",
                name,accepted,cell,end.getSeed(),spread.spacing(),spread.separation());
            type++;cell=0;accepted=0;
        }
    }

    static boolean finished(){return type==STRUCTURES.length;}
}
