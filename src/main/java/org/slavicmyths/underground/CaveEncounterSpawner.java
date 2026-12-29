package org.slavicmyths.underground;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.slavicmyths.entity.boss.underground.EncounterMob;
import org.slavicmyths.entity.boss.underground.RoomBoss;
import org.slavicmyths.worldgen.ManualStructureRecords;

/** Loaded-only, bounded exploration survey. Never generates chunks or edits terrain. */
public final class CaveEncounterSpawner {
    private static final int[] HEIGHTS={0,-1,1,-2,2,-3,3,-4,4};
    private CaveEncounterSpawner() {}
    public static boolean enabled(ServerLevel level) {
        return level.dimension() == Level.OVERWORLD && level.getDifficulty() != Difficulty.PEACEFUL
            && level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING);
    }
    private static boolean player(ServerPlayer player) {
        return player.isAlive() && !player.isCreative() && !player.isSpectator()
            && !(player instanceof net.neoforged.neoforge.common.util.FakePlayer);
    }
    public static void survey(ServerLevel level) {
        if (!enabled(level)) return;
        var players = level.players().stream().filter(CaveEncounterSpawner::player)
            .filter(p -> CaveEncounterRules.eligibleDepth(p.blockPosition().getY(), level.getMinBuildHeight())).toList();
        if (players.isEmpty()) return;
        int first = Math.floorMod(level.getGameTime() / 200, players.size());
        for (int i = 0; i < Math.min(2, players.size()); i++) {
            var explorer = players.get((first + i) % players.size());
            var random = new Random(level.getSeed() ^ explorer.getUUID().getLeastSignificantBits() ^ level.getGameTime() / 200);
            columns:for (int probe = 0; probe < 8; probe++) {
                double angle = random.nextDouble() * Math.PI * 2;
                int distance = 26 + random.nextInt(13);
                var column = explorer.blockPosition().offset((int)Math.round(Math.cos(angle)*distance), 0, (int)Math.round(Math.sin(angle)*distance));
                for(int height:HEIGHTS)if(tryPlan(level,column.above(height)))break columns;
            }
        }
    }
    public static boolean tryPlan(ServerLevel level, BlockPos at) {
        if (!enabled(level)) return false;
        var data = EncounterPopulation.data(level);
        String root = CaveEncounterRules.cell(level.dimension().location().toString(), at.getX(), at.getY(), at.getZ());
        if (data.cavePlanned(root) || !environment(level, at) || protectedSite(level, at)) return false;
        long seed = CaveEncounterRules.seed(level.getSeed(), at.getX(), at.getY(), at.getZ());
        String kind = CaveEncounterRules.pick(seed);
        if (kind.equals("none")) return data.planCave(root, kind, List.of(), new BoundingBox(at), seed);
        if (!spawnAllowed(level, at, kind) || !arena(level, at, kind)) return false;
        int radius = kind.equals("large_podzemnik") ? 10 : kind.equals("kladovik") ? 8 : 5;
        int height = kind.equals("large_podzemnik") ? 6 : 4;
        var room = new BoundingBox(at.getX()-radius, at.getY()-2, at.getZ()-radius, at.getX()+radius, at.getY()+height, at.getZ()+radius);
        if (!loaded(level, room)) return false;
        int present = ordinaryCount(level, at);
        int count = CaveEncounterRules.boss(kind)?1:Math.min(CaveEncounterRules.ORDINARY_CAP-present,CaveEncounterRules.group(kind,seed));
        if(count<1||kind.equals("zlyden")&&count<2)return false;
        List<BlockPos> positions = new ArrayList<>();
        for (int i = 0; i < count; i++) positions.add(at.offset(i == 0 ? 0 : i == 1 ? -2 : 2, 0, i == 0 ? 0 : 2));
        return data.planCave(root, kind, positions, room, seed);
    }
    public static boolean environment(ServerLevel level, BlockPos at) {
        return CaveEncounterRules.eligibleDepth(at.getY(), level.getMinBuildHeight())
            && level.getWorldBorder().isWithinBounds(at)
            && level.getChunkSource().getChunkNow(at.getX() >> 4, at.getZ() >> 4) != null
            && !level.getBiome(at).is(net.minecraft.world.level.biome.Biomes.DEEP_DARK)
            && !level.getBiome(at).is(net.minecraft.world.level.biome.Biomes.MUSHROOM_FIELDS)
            && !level.canSeeSky(at) && level.getBrightness(LightLayer.BLOCK, at) == 0
            && level.getBrightness(LightLayer.SKY, at) == 0
            && level.getBlockState(at.below()).isFaceSturdy(level, at.below(), Direction.UP)
            && level.getBlockState(at).getCollisionShape(level, at).isEmpty() && level.getFluidState(at).isEmpty();
    }
    public static boolean spawnAllowed(ServerLevel level, BlockPos at, String kind) {
        if (!enabled(level) || !environment(level, at)) return false;
        if(kind.equals("skarbnik")&&CaveFolkloreHabitat.ore(level,at).isEmpty())return false;
        return populationAllowed(level,at,kind);
    }
    /** A slot may search around a bad floor; player/cap admission remains valid independently. */
    public static boolean populationAllowed(ServerLevel level, BlockPos at, String kind) {
        if(!enabled(level))return false;
        var nearest = level.players().stream().filter(CaveEncounterSpawner::player)
            .mapToDouble(p -> p.distanceToSqr(at.getCenter())).min();
        if (nearest.isEmpty() || !CaveEncounterRules.playerDistance(nearest.getAsDouble())) return false;
        var area = new net.minecraft.world.phys.AABB(at).inflate(64);
        if (level.getEntitiesOfClass(Monster.class, area, e -> e.isAlive()).size() >= 48) return false;
        if (!CaveEncounterRules.boss(kind)) return ordinaryCount(level, at) < CaveEncounterRules.ORDINARY_CAP;
        return level.getEntitiesOfClass(RoomBoss.class, new net.minecraft.world.phys.AABB(at).inflate(CaveEncounterRules.BOSS_RADIUS), e -> e.isAlive()).isEmpty();
    }
    private static int ordinaryCount(ServerLevel level, BlockPos at) {
        return level.getEntitiesOfClass(EncounterMob.class, new net.minecraft.world.phys.AABB(at).inflate(64), e -> e.isAlive() && !(e instanceof RoomBoss)).size();
    }
    public static boolean loaded(ServerLevel level, BoundingBox box) {
        for (int x=box.minX()>>4; x<=box.maxX()>>4; x++) for (int z=box.minZ()>>4; z<=box.maxZ()>>4; z++)
            if (level.getChunkSource().getChunkNow(x,z)==null) return false;
        return true;
    }
    private static boolean protectedSite(ServerLevel level, BlockPos at) {
        var chunk = level.getChunkSource().getChunkNow(at.getX()>>4, at.getZ()>>4);
        if (chunk == null) return true;
        var registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        for (var entry : chunk.getAllReferences().entrySet()) {
            var id = registry.getKey(entry.getKey());
            if (!entry.getValue().isEmpty() && id != null && (id.getNamespace().equals("slavicmyths") || id.toString().equals("minecraft:ancient_city"))) return true;
        }
        for (var entry : chunk.getAllStarts().entrySet()) {
            var id = registry.getKey(entry.getKey());
            if (entry.getValue().isValid() && id != null && id.getNamespace().equals("slavicmyths")) return true;
        }
        return !ManualStructureRecords.get(level).overlapping(new BoundingBox(at).inflatedBy(12)).isEmpty();
    }
    private static boolean arena(ServerLevel level, BlockPos at, String kind) {
        int radius = kind.equals("large_podzemnik") ? 7 : kind.equals("kladovik") ? 5 : 1;
        int height = kind.equals("large_podzemnik") ? 4 : 2;
        if (!loaded(level, new BoundingBox(at).inflatedBy(radius+1))) return false;
        // Natural caves may have gentle slopes. Require a walkable column within two blocks
        // throughout the arena, rather than flattening terrain or demanding an artificial slab.
        for (int x=-radius; x<=radius; x++) for (int z=-radius; z<=radius; z++) {
            boolean clear = false;
            for (int dy : new int[]{0,-1,1,-2,2}) {
                var floor = at.offset(x,dy-1,z);
                if (!level.getBlockState(floor).isFaceSturdy(level,floor,Direction.UP)) continue;
                boolean air = true;
                for (int y=1; y<=height; y++) {
                    var p=floor.above(y);
                    if (!level.getBlockState(p).getCollisionShape(level,p).isEmpty() || !level.getFluidState(p).isEmpty()) {air=false;break;}
                }
                if (air) {clear=true;break;}
            }
            if (!clear) return false;
        }
        return true;
    }
}
