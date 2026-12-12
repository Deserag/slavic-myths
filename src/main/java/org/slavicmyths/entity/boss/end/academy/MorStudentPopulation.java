package org.slavicmyths.entity.boss.end.academy;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.slavicmyths.worldgen.ManualStructureRecords;
import org.slavicmyths.world.dimensions.end.academy.*;
@EventBusSubscriber(modid="slavicmyths")
public final class MorStudentPopulation {
    @SubscribeEvent public static void tick(LevelTickEvent.Post e){
        if(!(e.getLevel() instanceof ServerLevel w)||w.getDifficulty()==Difficulty.PEACEFUL||w.getGameTime()%200!=0)return;
        for(var p:w.players()){if(!p.isAlive()||p.isSpectator())continue;
            var at=p.blockPosition();var bounds=new net.minecraft.world.level.levelgen.structure.BoundingBox(at.getX()-24,at.getY()-10,at.getZ()-24,at.getX()+24,at.getY()+10,at.getZ()+24);
            for(var site:ManualStructureRecords.get(w).overlapping(bounds)){
                if(!site.family().equals("site/academy")||!site.bounds().isInside(at)||w.getEntitiesOfClass(MorStudent.class,p.getBoundingBox().inflate(40,12,40),s->!s.summoned()).size()>=6)continue;
                BlockPos origin=site.arrival().offset(0,-1,-55);var plan=new AcademyCampusPlan(w.getSeed()^origin.asLong());var rng=w.getRandom();
                for(int i=0;i<24;i++){int dx=rng.nextInt(41)-20,dz=rng.nextInt(41)-20;if(dx*dx+dz*dz<100)continue;
                    BlockPos base=at.offset(dx,0,dz);for(int dy=-3;dy<=3;dy++){BlockPos pos=base.offset(0,dy,0);if(!site.bounds().isInside(pos)||!w.hasChunkAt(pos))continue;BlockPos rel=pos.subtract(origin);if(rel.getY()<0&&Math.abs(rel.getX())<=65&&Math.abs(rel.getZ())<=60)continue;var floor=plan.material(rel.getX(),rel.getY()-1,rel.getZ());if(floor!=AcademyMainPlan.Material.FLOOR&&floor!=AcademyMainPlan.Material.DARK_TILE&&floor!=AcademyMainPlan.Material.PURPLE_RUNE&&floor!=AcademyMainPlan.Material.WOOD&&floor!=AcademyMainPlan.Material.TRIM&&floor!=AcademyMainPlan.Material.TILE)continue;
                        if(!w.getBlockState(pos.below()).isFaceSturdy(w,pos.below(),net.minecraft.core.Direction.UP)||!w.getBlockState(pos).isAir()||!w.getBlockState(pos.above()).isAir())continue;
                        var m=(rng.nextBoolean()?MorStudentContent.SPIRIT:MorStudentContent.ZOMBIE).get().create(w);if(m==null)continue;Vec3 v=Vec3.atBottomCenterOf(pos);m.moveTo(v.x,v.y,v.z,0,0);if(!w.noCollision(m,m.getBoundingBox()))continue;m.bind(site.id(),pos);m.initialize();if(w.addFreshEntity(m)){i=24;break;}}
                }break;
            }
        }
    }
    public static boolean summon(ServerLevel w,LivingEntity owner,Vec3 at,boolean spirit,int life){if(!w.hasChunkAt(BlockPos.containing(at)))return false;var m=(spirit?MorStudentContent.SPIRIT:MorStudentContent.ZOMBIE).get().create(w);if(m==null)return false;m.moveTo(at.x,at.y,at.z,0,0);if(!w.noCollision(m,m.getBoundingBox()))return false;m.bindSummon(owner,life);return w.addFreshEntity(m);}
    @SubscribeEvent public static void excludeNaturalUnderground(net.neoforged.neoforge.event.entity.living.MobSpawnEvent.PositionCheck e){
        if(!(e.getLevel().getLevel() instanceof ServerLevel w)||e.getSpawnType()!=net.minecraft.world.entity.MobSpawnType.NATURAL)return;
        var pos=e.getEntity().blockPosition();var box=new net.minecraft.world.level.levelgen.structure.BoundingBox(pos.getX(),pos.getY(),pos.getZ(),pos.getX(),pos.getY(),pos.getZ());
        for(var site:ManualStructureRecords.get(w).overlapping(box)){if(!site.family().equals("site/academy")&&!site.family().equals("site/academy_main"))continue;
            BlockPos rel=pos.subtract(site.arrival().offset(0,-1,-55));
            if(new AcademyUndergroundPlan(0).contains(rel.getX(),rel.getY(),rel.getZ())){e.setResult(net.neoforged.neoforge.event.entity.living.MobSpawnEvent.PositionCheck.Result.FAIL);return;}
        }
    }
    private MorStudentPopulation(){}
}
