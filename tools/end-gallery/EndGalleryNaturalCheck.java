package org.slavicmyths.verify.safety;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slavicmyths.world.dimensions.end.EndNaturalHomesLayout;
import org.slavicmyths.world.dimensions.end.academy.AcademyCampusPlan;
import org.slavicmyths.world.dimensions.end.academy.AcademyResearchPlan;
import org.slavicmyths.world.structures.koschei.KoscheiCastlePlan;

@EventBusSubscriber(modid="ship_client_safety")
public final class EndGalleryNaturalCheck {
    private static volatile boolean finished;
    private static EndNaturalHomesLayout.Site academy,castle;
    private static int stage,ticks;
    private static final String[] IDS={
        "academy_magister","academy_mentor","academy_bookworm","academy_dream_eater",
        "academy_archalchemist","academy_void_architect","academy_primordial_mor","koschei"
    };

    static boolean finished(){
        return !Boolean.getBoolean("slavicmyths.endGalleryNatural")||finished;
    }

    @SubscribeEvent
    public static void verify(ServerTickEvent.Post event){
        if(!Boolean.getBoolean("slavicmyths.endGalleryNatural")||finished||!EndGalleryWalk.finished())return;
        var server=event.getServer();
        var end=server.getLevel(Level.END);
        if(end==null||server.getPlayerList().getPlayers().isEmpty())return;
        if(!server.getWorldData().worldGenOptions().generateStructures())
            throw new IllegalStateException("Natural End check requires structures enabled");
        if(academy==null){
            academy=find(end.getSeed(),EndNaturalHomesLayout.Kind.ACADEMY);
            castle=find(end.getSeed(),EndNaturalHomesLayout.Kind.KOSCHEI);
        }
        ServerPlayer player=server.getPlayerList().getPlayers().getFirst();
        if(stage>=IDS.length){
            player.teleportTo(server.overworld(),3.5,65,.5,-90,0);
            finished=true;
            System.out.println("END_NATURAL_HOMES_VERIFICATION_COMPLETE");
            return;
        }
        var site=stage==IDS.length-1?castle:academy;
        var at=arena(end.getSeed(),site,stage);
        if(++ticks==1){
            end.getChunkAt(at);
            player.teleportTo(end,at.getX()+.5,at.getY()+2,at.getZ()+6.5,0,0);
        }
        if(ticks<60)return;
        long count=end.getEntitiesOfClass(net.minecraft.world.entity.Mob.class,new AABB(at).inflate(20),
            mob->BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getPath().equals(IDS[stage])).size();
        if(count==0&&ticks<240)return;
        var marker=site.marker(at.getX()>>4,at.getZ()>>4);
        if(count!=1||!end.getBlockState(marker).is(Blocks.STRUCTURE_VOID))
            throw new IllegalStateException("Natural arena missing or duplicated: "+IDS[stage]+" "+at+" count="+count);
        System.out.printf("END_NATURAL_BOSS %s position=%s count=%d%n",IDS[stage],at.toShortString(),count);
        stage++;
        ticks=0;
    }

    private static EndNaturalHomesLayout.Site find(long seed,EndNaturalHomesLayout.Kind kind){
        for(int z=-2;z<=2;z++)for(int x=-2;x<=2;x++){
            var site=EndNaturalHomesLayout.at(seed,x*EndNaturalHomesLayout.GRID,z*EndNaturalHomesLayout.GRID);
            if(site.isPresent()&&site.get().kind()==kind)return site.get();
        }
        throw new IllegalStateException("No site of type "+kind);
    }

    private static BlockPos arena(long seed,EndNaturalHomesLayout.Site site,int stage){
        BlockPos origin=site.origin();
        if(stage==7)return origin.above(KoscheiCastlePlan.ARENA_Y+1);
        var plan=new AcademyCampusPlan(seed^origin.asLong());
        return switch(stage){
            case 0 -> origin.offset(0,51,16);
            case 1 -> origin.offset(AcademyCampusPlan.TRAINING_X,plan.trainingHeight()+1,0);
            case 2 -> origin.offset(AcademyCampusPlan.LIBRARY_X+8,plan.libraryHeight()+1,0);
            case 3 -> origin.offset(0,plan.dormHeight()+1,AcademyCampusPlan.DORM_Z);
            case 4 -> origin.offset(-19,plan.alchemyHeight()-9,AcademyCampusPlan.ALCHEMY_Z-19);
            case 5 -> {
                var tower=java.util.Arrays.stream(plan.researchSites())
                    .filter(t->t.plan().kind()==AcademyResearchPlan.Kind.SPACE).findFirst().orElseThrow();
                yield origin.offset(tower.x(),tower.height()+61,tower.z());
            }
            default -> origin.offset(0,-47,-10);
        };
    }

    private EndGalleryNaturalCheck(){}
}
