package org.slavicmyths.entity.registry;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import org.slavicmyths.entity.creatures.spirits.BannikEntity;
import org.slavicmyths.entity.creatures.spirits.DomovoyEntity;
import org.slavicmyths.entity.creatures.spirits.IgoshaEntity;
import org.slavicmyths.entity.creatures.spirits.KikimoraEntity;
import org.slavicmyths.entity.creatures.spirits.LeshyEntity;
import org.slavicmyths.entity.creatures.spirits.NochnitsaEntity;
import org.slavicmyths.entity.creatures.spirits.PolevikEntity;
import org.slavicmyths.entity.creatures.spirits.PoludnitsaEntity;
import org.slavicmyths.entity.creatures.water.BolotnikEntity;
import org.slavicmyths.entity.creatures.water.RusalkaEntity;
import org.slavicmyths.entity.creatures.water.VodyanoyEntity;
import org.slavicmyths.entity.creatures.wildlife.RiverFish;
import org.slavicmyths.entity.creatures.wildlife.WildlifeEntity;

/** Original ordinary-creature deferred factories; registration holders stay in native content owners. */
public final class CreatureEntityRegistry {
    private CreatureEntityRegistry(){}
    public static EntityType<DomovoyEntity> domovoy(){return EntityType.Builder.<DomovoyEntity>of(DomovoyEntity::new, MobCategory.CREATURE)
                    .sized(0.55F, 1.1F).clientTrackingRange(8).build("slavicmyths:domovoy");}
    public static EntityType<LeshyEntity> leshy(){return EntityType.Builder.<LeshyEntity>of(LeshyEntity::new, MobCategory.MONSTER)
                    .sized(0.8F, 2.8F).clientTrackingRange(8).build("slavicmyths:leshy");}
    public static EntityType<KikimoraEntity> kikimora(){return EntityType.Builder.<KikimoraEntity>of(KikimoraEntity::new, MobCategory.MONSTER).sized(0.55F,2.25F).clientTrackingRange(10).build("slavicmyths:kikimora");}
    public static EntityType<PoludnitsaEntity> poludnitsa(){return EntityType.Builder.<PoludnitsaEntity>of(PoludnitsaEntity::new, MobCategory.MONSTER).sized(0.6F,1.98F).clientTrackingRange(10).build("slavicmyths:poludnitsa");}
    public static EntityType<PolevikEntity> polevik(){return EntityType.Builder.<PolevikEntity>of(PolevikEntity::new, MobCategory.MONSTER).sized(0.6F,2.1F).clientTrackingRange(10).build("slavicmyths:polevik");}
    public static EntityType<BannikEntity> bannik(){return EntityType.Builder.<BannikEntity>of(BannikEntity::new, MobCategory.MONSTER).sized(0.9F,1.45F).clientTrackingRange(10).build("slavicmyths:bannik");}
    public static EntityType<IgoshaEntity> igosha(){return EntityType.Builder.<IgoshaEntity>of(IgoshaEntity::new, MobCategory.MONSTER).sized(0.5F,0.75F).clientTrackingRange(10).build("slavicmyths:igosha");}
    public static EntityType<BolotnikEntity> bolotnik(){return EntityType.Builder.<BolotnikEntity>of(BolotnikEntity::new,MobCategory.MONSTER).sized(1.15F,2.0F).clientTrackingRange(10).build("slavicmyths:bolotnik");}
    public static EntityType<VodyanoyEntity> vodyanoy(){return EntityType.Builder.<VodyanoyEntity>of(VodyanoyEntity::new,MobCategory.MONSTER).sized(.9F,1.7F).clientTrackingRange(10).build("slavicmyths:vodyanoy");}
    public static EntityType<RusalkaEntity> rusalka(){return EntityType.Builder.<RusalkaEntity>of(RusalkaEntity::new,MobCategory.MONSTER).sized(.55F,1.85F).clientTrackingRange(10).build("slavicmyths:rusalka");}
    public static EntityType<WildlifeEntity> wildlife(String id,WildlifeEntity.Kind kind,float width,float height){return EntityType.Builder.<WildlifeEntity>of((type,world) -> new WildlifeEntity(type,world,kind), MobCategory.CREATURE).sized(width,height).clientTrackingRange(10).build("slavicmyths:"+id);}
    public static EntityType<RiverFish> pike(){return EntityType.Builder.<RiverFish>of((t,w)->new RiverFish(t,w,0),MobCategory.WATER_AMBIENT).sized(.85F,.35F).clientTrackingRange(8).build("slavicmyths:pike");}
    public static EntityType<RiverFish> carp(){return EntityType.Builder.<RiverFish>of((t,w)->new RiverFish(t,w,1),MobCategory.WATER_AMBIENT).sized(.65F,.5F).clientTrackingRange(8).build("slavicmyths:carp");}
    public static EntityType<RiverFish> crayfish(){return EntityType.Builder.<RiverFish>of((t,w)->new RiverFish(t,w,2),MobCategory.WATER_AMBIENT).sized(.45F,.2F).clientTrackingRange(8).build("slavicmyths:crayfish");}
    public static EntityType<NochnitsaEntity> nochnitsa(){return EntityType.Builder.<NochnitsaEntity>of(NochnitsaEntity::new,MobCategory.MONSTER).sized(.72F,2.15F).clientTrackingRange(12).updateInterval(1).build("slavicmyths:nochnitsa");}

    public static EntityType<org.slavicmyths.entity.boss.water.ElderVodyanoy> elderVodyanoy() {
        return EntityType.Builder.of(org.slavicmyths.entity.boss.water.ElderVodyanoy::new,MobCategory.MONSTER).sized(1.4F,2.35F).clientTrackingRange(10).build("slavicmyths:elder_vodyanoy");
    }
}
