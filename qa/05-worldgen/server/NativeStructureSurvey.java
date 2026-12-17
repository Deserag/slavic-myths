package org.slavicmyths.perfqa;

import com.google.gson.GsonBuilder;
import java.nio.file.*;
import java.util.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Fixed-cell native owner-chunk survey. No early stop after a successful structure. */
@EventBusSubscriber(modid="slavicmyths")
public final class NativeStructureSurvey {
    private static final TicketType<Long> TICKET=TicketType.create("qa_native_survey",Long::compare);
    private static final int RADIUS=2, CELLS=25;
    private static Session active;
    private record Member(String id,Structure structure){}
    private record Candidate(String set,int gx,int gz,ChunkPos pos,boolean eligible,List<Member> members,List<String> centerBiomeMatches){}
    @SubscribeEvent public static void start(ServerStartedEvent e)throws Exception{
        if(!Boolean.getBoolean("slavicmyths.perfqa.survey"))return;
        String dim=System.getProperty("slavicmyths.perfqa.dimension");
        var level=e.getServer().getLevel(switch(dim){case "minecraft:the_nether"->Level.NETHER;case "minecraft:the_end"->Level.END;default->throw new IllegalArgumentException(dim);});
        if(level==null)throw new IllegalStateException("Missing dimension "+dim);
        active=new Session(level);active.write(false,null);
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        if(active==null||active.done)return;
        try{active.step();}catch(Exception ex){ex.printStackTrace();try{active.finish(ex.toString());}catch(Exception io){io.printStackTrace();e.getServer().halt(false);}}
    }
    private static final class Session{
        final ServerLevel w;final Path output;
        final List<Candidate> candidates=new ArrayList<>();
        final List<Map<String,Object>> sets=new ArrayList<>(),rows=new ArrayList<>();
        final long started=System.nanoTime();
        Candidate pending;long requested,pressure;int cursor,cooldown;boolean done;
        Session(ServerLevel w)throws Exception{
            this.w=w;output=Path.of(System.getProperty("slavicmyths.perfqa.output"));Files.createDirectories(output);
            if(!w.getServer().getWorldData().worldGenOptions().generateStructures())throw new IllegalStateException("Structures disabled");
            var structures=w.registryAccess().registryOrThrow(Registries.STRUCTURE);
            var registry=w.registryAccess().registryOrThrow(Registries.STRUCTURE_SET);
            var cache=w.getChunkSource();var state=cache.getGeneratorState();var source=cache.getGenerator().getBiomeSource();var climate=cache.randomState().sampler();
            var entries=new ArrayList<>(registry.entrySet());
            entries.sort(Comparator.comparing(e->e.getKey().location().toString()));
            for(var entry:entries){
                ResourceLocation key=entry.getKey().location();
                if(!key.getNamespace().equals("slavicmyths"))continue;
                var set=entry.getValue();
                var members=new ArrayList<Member>();
                for(var choice:set.structures()){
                    var structure=choice.structure().value();
                    if(source.possibleBiomes().stream().anyMatch(structure.biomes()::contains))
                        members.add(new Member(Objects.requireNonNull(structures.getKey(structure)).toString(),structure));
                }
                if(members.isEmpty())continue;
                if(!(set.placement() instanceof RandomSpreadStructurePlacement placement))
                    throw new IllegalStateException("Unsupported compatible placement "+key);
                sets.add(Map.of("id",key.toString(),"spacing",placement.spacing(),"members",members.stream().map(Member::id).toList()));
                var unique=new HashSet<ChunkPos>();
                for(int gx=-RADIUS;gx<=RADIUS;gx++)for(int gz=-RADIUS;gz<=RADIUS;gz++){
                    var pos=placement.getPotentialStructureChunk(w.getSeed(),gx*placement.spacing(),gz*placement.spacing());
                    if(!unique.add(pos))throw new IllegalStateException("Duplicate placement cell "+key);
                    var center=new ArrayList<String>();
                    for(var member:members)for(int y:new int[]{8,16,24,32,40})if(member.structure().biomes().contains(source.getNoiseBiome(pos.x*4+2,y,pos.z*4+2,climate))){center.add(member.id());break;}
                    candidates.add(new Candidate(key.toString(),gx,gz,pos,placement.isStructureChunk(state,pos.x,pos.z),List.copyOf(members),center));
                }
            }
            if(sets.isEmpty()||candidates.size()!=sets.size()*CELLS)throw new IllegalStateException("No complete survey cells");
            System.out.println("QA_WORLD_SURVEY_BEGIN dimension="+w.dimension().location()+" seed="+w.getSeed()+" sets="+sets.size()+" cells="+candidates.size());
        }
        void release(){if(pending!=null){w.getChunkSource().removeRegionTicket(TICKET,pending.pos(),0,1L);pending=null;}}
        void record(Candidate c,boolean checked,List<Map<String,Object>> starts,double wait){
            rows.add(Map.of("set",c.set(),"grid",List.of(c.gx(),c.gz()),"owner",List.of(c.pos().x,c.pos().z),"placement_eligible",c.eligible(),"center_biome_matches",c.centerBiomeMatches(),"native_checked",checked,"native_starts",starts,"wait_ms",wait));
            cursor++;
        }
        void step()throws Exception{
            if(System.nanoTime()-started>3_000_000_000_000L)throw new IllegalStateException("50min survey budget");
            if(pending!=null){
                var chunk=w.getChunkSource().getChunkNow(pending.pos().x,pending.pos().z);
                if(chunk==null){if(System.nanoTime()-requested>180_000_000_000L)throw new IllegalStateException("FULL owner timeout "+pending.pos());return;}
                var starts=new ArrayList<Map<String,Object>>();
                for(var member:pending.members()){
                    var s=chunk.getStartForStructure(member.structure());
                    if(s==null||!s.isValid())continue;
                    var b=s.getBoundingBox();
                    starts.add(Map.of("id",member.id(),"bounds",List.of(b.minX(),b.minY(),b.minZ(),b.maxX(),b.maxY(),b.maxZ()),"pieces",s.getPieces().size()));
                }
                record(pending,true,starts,(System.nanoTime()-requested)/1e6);release();
                if(cursor%5==0)write(false,null);
                cooldown=w.getServer().getAverageTickTimeNanos()>35_000_000L?5:1;return;
            }
            if(cursor==candidates.size()){finish(null);return;}
            if(Files.exists(output.resolve("pressure.flag"))||java.lang.management.ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed()>Runtime.getRuntime().maxMemory()*.90){pressure++;return;}
            if(cooldown>0){cooldown--;return;}
            var c=candidates.get(cursor);
            if(!c.eligible()){record(c,false,List.of(),0);return;}
            pending=c;requested=System.nanoTime();w.getChunkSource().addRegionTicket(TICKET,c.pos(),0,1L);
        }
        void write(boolean complete,String error)throws Exception{
            var d=new LinkedHashMap<String,Object>();
            d.put("schema",1);d.put("complete",complete);d.put("error",error);d.put("seed",w.getSeed());d.put("dimension",w.dimension().location().toString());
            d.put("grid_radius",RADIUS);d.put("sets",sets);d.put("cells",rows);d.put("pressure_wait_ticks",pressure);
            d.put("scope","25 fixed placement cells per compatible mod structure set; FULL owner chunks only. Center biome probe is diagnostic, not rejection authority. No full footprint, manual homes or global encounter rate proof.");
            Path tmp=output.resolve("native-survey.json.tmp");Files.writeString(tmp,new GsonBuilder().setPrettyPrinting().create().toJson(d));Files.move(tmp,output.resolve("native-survey.json"),StandardCopyOption.REPLACE_EXISTING);
        }
        void finish(String error)throws Exception{
            done=true;release();write(error==null,error);
            if(error==null)System.out.println("QA_WORLD_SURVEY_COMPLETE sets="+sets.size()+" cells="+rows.size());
            else System.out.println("QA_WORLD_SURVEY_INCOMPLETE "+error);
            w.getServer().halt(false);
        }
    }
    private NativeStructureSurvey(){}
}
