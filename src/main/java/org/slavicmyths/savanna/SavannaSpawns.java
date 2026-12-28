package org.slavicmyths.savanna;

import org.slavicmyths.entity.boss.savanna.Div;
import org.slavicmyths.entity.boss.savanna.SavannaAnimal;
import org.slavicmyths.entity.boss.savanna.Skarapeya;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import org.slavicmyths.registry.ModEntities;
public final class SavannaSpawns {
    private SavannaSpawns(){}
    public static void placements(RegisterSpawnPlacementsEvent event){
        event.register(ModEntities.AUROCHS.get(),SpawnPlacementTypes.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,(type,w,reason,pos,r)->canSpawn(type,w,reason,pos,r,SavannaAnimal.Kind.AUROCHS),RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.SAIGA.get(),SpawnPlacementTypes.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,(type,w,reason,pos,r)->canSpawn(type,w,reason,pos,r,SavannaAnimal.Kind.SAIGA),RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.SKARAPEYA.get(),SpawnPlacementTypes.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,(type,w,reason,pos,r)->reason!=MobSpawnType.CHUNK_GENERATION&&w.getLevel().dimension()==Level.OVERWORLD&&w.getLevel().getDifficulty()!=net.minecraft.world.Difficulty.PEACEFUL&&w.canSeeSky(pos)&&w.getBlockState(pos.below()).is(BlockTags.DIRT)&&w.getFluidState(pos).isEmpty()&&Mob.checkMobSpawnRules(type,w,reason,pos,r)&&!w.getLevel().isVillage(pos)&&regionalBossClear(w,reason,pos)&&w.getLevel().noCollision(new net.minecraft.world.phys.AABB(pos.getX()-2,pos.getY(),pos.getZ()-2,pos.getX()+3,pos.getY()+7,pos.getZ()+3))&&w.getLevel().getEntitiesOfClass(Skarapeya.class,new net.minecraft.world.phys.AABB(pos).inflate(256),Skarapeya::isAlive).isEmpty(),RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.DIV.get(),SpawnPlacementTypes.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,(type,w,reason,pos,r)->w.getLevel().dimension()==Level.OVERWORLD&&w.canSeeSky(pos)&&w.getBlockState(pos.below()).is(BlockTags.DIRT)&&w.getFluidState(pos).isEmpty()&&Mob.checkMobSpawnRules(type,w,reason,pos,r)&&regionalBossClear(w,reason,pos),RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.POLKAN.get(),SpawnPlacementTypes.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,(type,w,reason,pos,r)->w.getLevel().dimension()==Level.OVERWORLD&&w.canSeeSky(pos)&&w.getBlockState(pos.below()).is(BlockTags.DIRT)&&w.getFluidState(pos).isEmpty()&&Mob.checkMobSpawnRules(type,w,reason,pos,r)&&regionalBossClear(w,reason,pos),RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.TARPAN.get(),SpawnPlacementTypes.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,(type,w,reason,pos,r)->canSpawn(type,w,reason,pos,r,SavannaAnimal.Kind.TARPAN),RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.JAYRAN.get(),SpawnPlacementTypes.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,(type,w,reason,pos,r)->canSpawn(type,w,reason,pos,r,SavannaAnimal.Kind.JAYRAN),RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.STEPPE_PACK_JACKAL.get(),SpawnPlacementTypes.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,(type,w,reason,pos,r)->w.canSeeSky(pos)&&canSpawn(type,w,reason,pos,r,SavannaAnimal.Kind.JACKAL)&&regionalBossClear(w,reason,pos),RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.JACKAL.get(),SpawnPlacementTypes.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,(type,w,reason,pos,r)->canSpawn(type,w,reason,pos,r,SavannaAnimal.Kind.JACKAL),RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.BLACK_HYENA.get(),SpawnPlacementTypes.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,(type,w,reason,pos,r)->w.canSeeSky(pos)&&canSpawn(type,w,reason,pos,r,SavannaAnimal.Kind.STRIPED_HYENA)&&w.getBlockState(pos.above(2)).getCollisionShape(w,pos.above(2)).isEmpty()&&regionalBossClear(w,reason,pos),RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.STRIPED_HYENA.get(),SpawnPlacementTypes.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,(type,w,reason,pos,r)->canSpawn(type,w,reason,pos,r,SavannaAnimal.Kind.STRIPED_HYENA),RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.PERSIAN_LEOPARD.get(),SpawnPlacementTypes.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,(type,w,reason,pos,r)->canSpawn(type,w,reason,pos,r,SavannaAnimal.Kind.PERSIAN_LEOPARD),RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.PHEASANT.get(),SpawnPlacementTypes.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,(type,w,reason,pos,r)->canSpawn(type,w,reason,pos,r,SavannaAnimal.Kind.PHEASANT),RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.STEPPE_EAGLE.get(),SpawnPlacementTypes.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,(type,w,reason,pos,r)->canSpawn(type,w,reason,pos,r,SavannaAnimal.Kind.STEPPE_EAGLE),RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }
    /** Natural savanna bosses share a local separation gate; pack members created
     * by encounter logic are not additional natural boss placements. */
    private static boolean regionalBossClear(ServerLevelAccessor w,MobSpawnType reason,BlockPos pos){
        if(reason==MobSpawnType.CHUNK_GENERATION)return false;
        if(reason!=MobSpawnType.NATURAL)return true;
        if(!(w instanceof net.minecraft.server.level.ServerLevel level)||!w.getBiome(pos).is(org.slavicmyths.world.biomes.BiomeTagCatalog.CORE_SAVANNA))return false;
        return level.getEntitiesOfClass(Mob.class,new net.minecraft.world.phys.AABB(pos).inflate(192,level.getMaxBuildHeight()-level.getMinBuildHeight(),192),mob->{
            var type=mob.getType();
            return mob.isAlive()&&(type==ModEntities.SKARAPEYA.get()||type==ModEntities.DIV.get()||type==ModEntities.POLKAN.get()||type==ModEntities.STEPPE_PACK_JACKAL.get()||type==ModEntities.BLACK_HYENA.get());
        }).isEmpty();
    }
    private static boolean canSpawn(EntityType<SavannaAnimal> type,ServerLevelAccessor w,MobSpawnType reason,BlockPos pos,RandomSource random,SavannaAnimal.Kind kind){
        var soil=w.getBlockState(pos.below());
        boolean dry=kind==SavannaAnimal.Kind.JACKAL||kind==SavannaAnimal.Kind.STRIPED_HYENA||kind==SavannaAnimal.Kind.JAYRAN||kind==SavannaAnimal.Kind.STEPPE_EAGLE||kind==SavannaAnimal.Kind.PERSIAN_LEOPARD;
        if(w.getLevel().dimension()!=Level.OVERWORLD||!w.getFluidState(pos).isEmpty())return false;
        if(!(soil.is(BlockTags.DIRT)||soil.is(Blocks.MOSS_BLOCK)||dry&&(soil.is(BlockTags.SAND)||soil.is(Blocks.TERRACOTTA)||soil.is(Blocks.RED_TERRACOTTA)||soil.is(Blocks.ORANGE_TERRACOTTA)||soil.is(Blocks.YELLOW_TERRACOTTA)||soil.is(Blocks.WHITE_TERRACOTTA)||soil.is(Blocks.BROWN_TERRACOTTA))))return false;
        if(kind.herd()&&!w.canSeeSky(pos))return false;
        int height=kind==SavannaAnimal.Kind.STEPPE_EAGLE?3:2;
        for(int i=0;i<height;i++)if(!w.getFluidState(pos.above(i)).isEmpty()||!w.getBlockState(pos.above(i)).getCollisionShape(w,pos.above(i)).isEmpty())return false;
        return Mob.checkMobSpawnRules(type,w,reason,pos,random);
    }
}
