package org.slavicmyths.entity.registry;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.entity.boss.desert.AntMinionEntity;
import org.slavicmyths.entity.boss.desert.AntQueenEntity;
import org.slavicmyths.entity.boss.desert.HalaEntity;
import org.slavicmyths.entity.boss.desert.IndrikEntity;
import org.slavicmyths.entity.boss.desert.LamyaEntity;
import org.slavicmyths.entity.boss.desert.SandKingEntity;
import org.slavicmyths.entity.boss.desert.StormIdolEntity;
import org.slavicmyths.registry.ModEntities;

/**
 * Entity-only registrations, lazily initialized per original Content class.
 * Do not eagerly initialize every nested group: original bootstrap order matters.
 */
public final class DesertEntityRegistry {
    private DesertEntityRegistry() {}

    public static final class Ant {
        public static final DeferredHolder<EntityType<?>,EntityType<AntQueenEntity>> QUEEN=ModEntities.ENTITIES.register("ant_queen",()->EntityType.Builder.of(AntQueenEntity::new,MobCategory.MONSTER).sized(2.4F,2.8F).clientTrackingRange(32).updateInterval(1).build("slavicmyths:ant_queen"));
        public static final DeferredHolder<EntityType<?>,EntityType<AntMinionEntity>> WORKER=ModEntities.ENTITIES.register("desert_ant",()->EntityType.Builder.<AntMinionEntity>of((t,w)->new AntMinionEntity(t,w,false),MobCategory.MONSTER).sized(.72F,.60F).clientTrackingRange(10).updateInterval(2).build("slavicmyths:desert_ant"));
        public static final DeferredHolder<EntityType<?>,EntityType<AntMinionEntity>> FLYING=ModEntities.ENTITIES.register("flying_desert_ant",()->EntityType.Builder.<AntMinionEntity>of((t,w)->new AntMinionEntity(t,w,true),MobCategory.MONSTER).sized(.72F,.60F).clientTrackingRange(12).updateInterval(2).build("slavicmyths:flying_desert_ant"));

        public static void attributes(EntityAttributeCreationEvent e){e.put(QUEEN.get(),AntQueenEntity.attributes().build());e.put(WORKER.get(),AntMinionEntity.attributes(false).build());e.put(FLYING.get(),AntMinionEntity.attributes(true).build());}

        private Ant() {}
    }

    public static final class Hala {
        public static final DeferredHolder<EntityType<?>,EntityType<HalaEntity>> BOSS=ModEntities.ENTITIES.register("hala",()->EntityType.Builder.of(HalaEntity::new,MobCategory.MONSTER).sized(2.8F,6.4F).fireImmune().clientTrackingRange(32).updateInterval(1).build("slavicmyths:hala"));

        public static void attributes(EntityAttributeCreationEvent e){e.put(BOSS.get(),HalaEntity.attributes().build());}

        private Hala() {}
    }

    public static final class Indrik {
        public static final DeferredHolder<EntityType<?>,EntityType<IndrikEntity>> BOSS=ModEntities.ENTITIES.register("indrik_zmey",()->EntityType.Builder.of(IndrikEntity::new,MobCategory.MONSTER).sized(3.2F,3.8F).clientTrackingRange(32).updateInterval(1).build("slavicmyths:indrik_zmey"));

        public static void attributes(EntityAttributeCreationEvent e){e.put(BOSS.get(),IndrikEntity.attributes().build());}

        private Indrik() {}
    }

    public static final class Lamya {
        public static final DeferredHolder<EntityType<?>,EntityType<LamyaEntity>> BOSS=ModEntities.ENTITIES.register("lamya",()->EntityType.Builder.of(LamyaEntity::new,MobCategory.MONSTER).sized(2.4F,6.8F).clientTrackingRange(32).updateInterval(1).build("slavicmyths:lamya"));

        public static void attributes(EntityAttributeCreationEvent e){e.put(BOSS.get(),LamyaEntity.attributes().build());}

        private Lamya() {}
    }

    public static final class SandKing {
        public static final DeferredHolder<EntityType<?>,EntityType<SandKingEntity>> BOSS=ModEntities.ENTITIES.register("sand_king",()->EntityType.Builder.of(SandKingEntity::new,MobCategory.MONSTER).sized(3.0F,2.6F).clientTrackingRange(32).updateInterval(1).build("slavicmyths:sand_king"));

        public static void attributes(EntityAttributeCreationEvent e){e.put(BOSS.get(),SandKingEntity.attributes().build());}

        private SandKing() {}
    }

    public static final class StormIdol {
        public static final DeferredHolder<EntityType<?>,EntityType<StormIdolEntity>> BOSS=ModEntities.ENTITIES.register("storm_idol",()->EntityType.Builder.of(StormIdolEntity::new,MobCategory.MONSTER).sized(1.8F,5.2F).clientTrackingRange(32).updateInterval(1).build("slavicmyths:storm_idol"));

        public static void attributes(EntityAttributeCreationEvent e){e.put(BOSS.get(),StormIdolEntity.attributes().build());}

        private StormIdol() {}
    }
}
