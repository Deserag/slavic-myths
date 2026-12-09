package org.slavicmyths.worldgen;

import java.util.*;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slavicmyths.world.dimensions.end.*;
import org.slavicmyths.world.structures.SiteFootprint;

/** Explicit operator generation in the End. Reuses native geometry; never clears an occupied site. */
@EventBusSubscriber(modid="slavicmyths")
public final class LighthouseGenerationJobs {
    private static final Map<ServerLevel,Job> ACTIVE=new HashMap<>();
    private static final ResourceLocation ID=ResourceLocation.fromNamespaceAndPath("slavicmyths","great_lighthouse");
    public static int start(CommandSourceStack source,BlockPos origin){
        ServerLevel w=source.getLevel();
        if(!w.dimension().equals(Level.END)){source.sendFailure(Component.literal("Great Lighthouse: the End dimension is required."));return 0;}
        if(ACTIVE.containsKey(w)){source.sendFailure(Component.literal("Great Lighthouse generation already active. Use generation status or cancel."));return 0;}
        try{
            var job=new Job(source,origin);
            ACTIVE.put(w,job);
            source.sendSuccess(()->Component.literal("Great Lighthouse: preparing "+origin.toShortString()+" (201 x 201 blocks)."),false);
            return 1;
        }catch(RuntimeException e){source.sendFailure(Component.literal("Great Lighthouse: "+e.getMessage()));return 0;}
    }
    public static int control(CommandSourceStack source,boolean cancel){
        Job job=ACTIVE.get(source.getLevel());if(job==null)return 0;
        if(cancel){
            job.finish(false,job.reserved?"Cancelled; partial site remains reserved.":"Cancelled; no construction blocks changed.");
        }else source.sendSuccess(()->Component.literal(job.progress()),false);
        return 1;
    }
    private static final class Job {
        final CommandSourceStack source;final ServerLevel w;final BlockPos origin,arrival;
        final UUID token=UUID.randomUUID();final SiteChunks chunks;final GreatLighthousePiece piece;
        final Structure structure;final BoundingBox box;final List<ChunkPos> footprint=new ArrayList<>();
        final List<BoundingBox> clips=new ArrayList<>();
        int phase,chunk,scanColumn,scanY,clip;boolean reserved;long nextNotice;
        Job(CommandSourceStack source,BlockPos origin){
            this.source=source;this.w=source.getLevel();this.origin=origin.immutable();
            arrival=origin.offset(30,1,0);chunks=new SiteChunks(w);
            piece=new GreatLighthousePiece(origin,w.getSeed()^origin.asLong());box=piece.getBoundingBox();
            if(box.minY()<w.getMinBuildHeight()||box.maxY()>=w.getMaxBuildHeight())throw new IllegalArgumentException("Invalid Y: base must fit the whole island and tower.");
            if(!w.getWorldBorder().isWithinBounds(new BlockPos(box.minX(),origin.getY(),box.minZ()))||
                !w.getWorldBorder().isWithinBounds(new BlockPos(box.maxX(),origin.getY(),box.maxZ())))throw new IllegalArgumentException("Outside world border.");
            if(!ManualStructureRecords.get(w).overlapping(box).isEmpty())throw new IllegalArgumentException("Site already reserved.");
            structure=w.registryAccess().registryOrThrow(Registries.STRUCTURE).get(ID);
            if(!(structure instanceof GreatLighthouseStructure))throw new IllegalStateException("Missing native structure registry.");
            SiteFootprint.appendChunks(box,footprint);
            // Put the heart/arena chunk last, preventing the resident from spawning during most of construction.
            ChunkPos owner=new ChunkPos(origin);footprint.remove(owner);footprint.add(owner);
            for(ChunkPos cp:footprint)for(int y=box.minY();y<=box.maxY();y+=8)
                clips.add(SiteFootprint.clip(cp,y,Math.min(y+7,box.maxY())));
            scanY=box.minY();
        }
        String progress(){return "Great Lighthouse: "+(phase==0?"loading ":phase==1?"checking ": "building ")+(phase==2?clip+"/"+clips.size():chunk+"/"+footprint.size());}
        void step(){
            try{
                if(w.getGameTime()>=nextNotice){nextNotice=w.getGameTime()+100;source.sendSuccess(()->Component.literal(progress()),false);}
                if(phase==0){
                    chunks.prefetch(footprint,chunk);
                    if(chunks.ready(footprint.get(chunk))&&++chunk==footprint.size()){phase=1;chunk=0;}
                    return;
                }
                long deadline=System.nanoTime()+Math.min(3_000_000L,chunks.budgetNanos());
                if(phase==1){
                    int checks=0;
                    while(chunk<footprint.size()&&checks++<8192&&System.nanoTime()<deadline){
                        ChunkPos cp=footprint.get(chunk);
                        if(w.getChunkSource().getChunkNow(cp.x,cp.z)==null)throw new IllegalStateException("Prepared chunk unavailable.");
                        if(scanColumn==0&&scanY==box.minY()){
                            var c=w.getChunkSource().getChunkNow(cp.x,cp.z);
                            if(!c.getAllStarts().isEmpty()&&c.getAllStarts().values().stream().anyMatch(StructureStart::isValid))
                                throw new IllegalStateException("Existing structure at chunk "+cp);
                            if(c.getAllReferences().values().stream().anyMatch(v->!v.isEmpty()))throw new IllegalStateException("Existing structure reference at "+cp);
                        }
                        int x=cp.getMinBlockX()+(scanColumn&15),z=cp.getMinBlockZ()+(scanColumn>>4);
                        if(x>=box.minX()&&x<=box.maxX()&&z>=box.minZ()&&z<=box.maxZ()){
                            int top=Math.min(box.maxY(),w.getHeight(Heightmap.Types.WORLD_SURFACE,x,z)-1);
                            if(scanY<=top){
                                var pos=new BlockPos(x,scanY,z);
                                if(!w.getBlockState(pos).isAir()||w.getBlockEntity(pos)!=null)
                                    throw new IllegalStateException("Occupied position "+pos.toShortString()+"; choose empty void.");
                                scanY++;continue;
                            }
                        }
                        scanY=box.minY();if(++scanColumn==256){scanColumn=0;chunk++;}
                    }
                    if(chunk==footprint.size()){
                        if(!ManualStructureRecords.get(w).overlapping(box).isEmpty())throw new IllegalStateException("Site became reserved.");
                        ManualStructureRecords.get(w).add(token,"construction",0,arrival,box);reserved=true;phase=2;
                    }
                    return;
                }
                while(clip<clips.size()&&System.nanoTime()<deadline){
                    BoundingBox c=clips.get(clip++);
                    ChunkPos cp=new ChunkPos(new BlockPos(c.minX(),origin.getY(),c.minZ()));
                    piece.postProcess(w,w.structureManager(),w.getChunkSource().getGenerator(),w.random,c,cp,origin);
                }
                if(clip<clips.size())return;
                ChunkPos owner=new ChunkPos(origin);
                var center=w.getChunkSource().getChunkNow(owner.x,owner.z);
                if(center==null)throw new IllegalStateException("Owner chunk unavailable.");
                center.setStartForStructure(structure,new StructureStart(structure,owner,0,new PiecesContainer(List.of(piece))));
                center.setUnsaved(true);
                for(ChunkPos cp:footprint){var c=w.getChunkSource().getChunkNow(cp.x,cp.z);if(c!=null){c.addReferenceForStructure(structure,owner.toLong());c.setUnsaved(true);}}
                ManualStructureRecords.get(w).replace(token,"site/great_lighthouse",0,arrival,box);
                finish(true,"Created. Entrance: "+arrival.toShortString()+"; center: "+origin.toShortString());
            }catch(RuntimeException ex){finish(false,ex.getMessage());}
        }
        void finish(boolean success,String message){
            chunks.close();ACTIVE.remove(w,this);
            if(success)source.sendSuccess(()->Component.literal("Great Lighthouse: "+message),true);
            else source.sendFailure(Component.literal("Great Lighthouse: "+message+(reserved?" Partial site remains reserved.":"")));
        }
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){for(Job j:List.copyOf(ACTIVE.values()))if(j.w.getServer()==e.getServer())j.step();}
    @SubscribeEvent public static void unload(LevelEvent.Unload e){if(e.getLevel() instanceof ServerLevel w){Job j=ACTIVE.get(w);if(j!=null)j.finish(false,"World unloaded.");}}
    @SubscribeEvent public static void stop(ServerStoppingEvent e){for(Job j:List.copyOf(ACTIVE.values()))if(j.w.getServer()==e.getServer())j.finish(false,"Server stopping.");}
    private LighthouseGenerationJobs(){}
}
