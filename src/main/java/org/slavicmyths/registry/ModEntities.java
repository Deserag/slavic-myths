package org.slavicmyths.registry;

import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import org.slavicmyths.SlavicMyths;
import org.slavicmyths.entity.DomovoyEntity;
import org.slavicmyths.entity.LeshyEntity;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, SlavicMyths.MOD_ID);
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.posad.PosadResidentEntity>> POSAD_RESIDENT = ENTITIES.register("posad_resident", () -> EntityType.Builder.of(org.slavicmyths.posad.PosadResidentEntity::new, MobCategory.CREATURE).sized(.6F, 1.95F).fireImmune().clientTrackingRange(10).build("slavicmyths:posad_resident"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.posad.boss.PosadBoss>> CURSED_MYTAR = ENTITIES.register("cursed_mytar", () -> EntityType.Builder.<org.slavicmyths.posad.boss.PosadBoss>of((type, level) -> new org.slavicmyths.posad.boss.PosadBoss(type, level, org.slavicmyths.posad.boss.PosadBoss.Kind.MYTAR), MobCategory.MONSTER).sized(1.1F, 3.5F).clientTrackingRange(16).fireImmune().build("slavicmyths:cursed_mytar"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.posad.boss.PosadBoss>> BAUK = ENTITIES.register("bauk", () -> EntityType.Builder.<org.slavicmyths.posad.boss.PosadBoss>of((type, level) -> new org.slavicmyths.posad.boss.PosadBoss(type, level, org.slavicmyths.posad.boss.PosadBoss.Kind.BAUK), MobCategory.MONSTER).sized(2.5F, 3F).clientTrackingRange(16).fireImmune().build("slavicmyths:bauk"));
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.entity.EntityType<?>,net.minecraft.world.entity.EntityType<org.slavicmyths.finist.FinistArrow>> FINIST_ARROW = ENTITIES.register("finist_magic_arrow",()->net.minecraft.world.entity.EntityType.Builder.<org.slavicmyths.finist.FinistArrow>of(org.slavicmyths.finist.FinistArrow::new,net.minecraft.world.entity.MobCategory.MISC).sized(.5F,.5F).clientTrackingRange(4).updateInterval(1).build("finist_magic_arrow"));
    public static final DeferredHolder<EntityType<?>, EntityType<DomovoyEntity>> DOMOVOY = ENTITIES.register("domovoy",
            () -> EntityType.Builder.of(DomovoyEntity::new, MobCategory.CREATURE)
                    .sized(0.55F, 1.1F).clientTrackingRange(8).build("slavicmyths:domovoy"));
    public static final DeferredHolder<EntityType<?>, EntityType<LeshyEntity>> LESHY = ENTITIES.register("leshy",
            () -> EntityType.Builder.of(LeshyEntity::new, MobCategory.MONSTER)
                    .sized(0.8F, 2.8F).clientTrackingRange(8).build("slavicmyths:leshy"));

    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.entity.KikimoraEntity>> KIKIMORA = ENTITIES.register("kikimora", () -> EntityType.Builder.of(org.slavicmyths.entity.KikimoraEntity::new, MobCategory.MONSTER).sized(0.55F,2.25F).clientTrackingRange(10).build("slavicmyths:kikimora"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.entity.PoludnitsaEntity>> POLUDNITSA = ENTITIES.register("poludnitsa", () -> EntityType.Builder.of(org.slavicmyths.entity.PoludnitsaEntity::new, MobCategory.MONSTER).sized(0.6F,1.98F).clientTrackingRange(10).build("slavicmyths:poludnitsa"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.entity.PolevikEntity>> POLEVIK = ENTITIES.register("polevik", () -> EntityType.Builder.of(org.slavicmyths.entity.PolevikEntity::new, MobCategory.MONSTER).sized(0.6F,2.1F).clientTrackingRange(10).build("slavicmyths:polevik"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.entity.BannikEntity>> BANNIK = ENTITIES.register("bannik", () -> EntityType.Builder.of(org.slavicmyths.entity.BannikEntity::new, MobCategory.MONSTER).sized(0.9F,1.45F).clientTrackingRange(10).build("slavicmyths:bannik"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.entity.IgoshaEntity>> IGOSHA = ENTITIES.register("igosha", () -> EntityType.Builder.of(org.slavicmyths.entity.IgoshaEntity::new, MobCategory.MONSTER).sized(0.5F,0.75F).clientTrackingRange(10).build("slavicmyths:igosha"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.entity.boss.hunt.OvinnikEntity>> OVINNIK = ENTITIES.register("ovinnik", () -> EntityType.Builder.of(org.slavicmyths.entity.boss.hunt.OvinnikEntity::new, MobCategory.MONSTER).sized(1.15F,2.45F).clientTrackingRange(12).fireImmune().build("slavicmyths:ovinnik"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.entity.projectile.HotStoneEntity>> HOT_STONE = ENTITIES.register("hot_stone", () -> EntityType.Builder.<org.slavicmyths.entity.projectile.HotStoneEntity>of(org.slavicmyths.entity.projectile.HotStoneEntity::new, MobCategory.MISC).sized(.25F,.25F).clientTrackingRange(4).updateInterval(10).build("slavicmyths:hot_stone"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.entity.WildlifeEntity>> BROWN_BEAR = wildlife("brown_bear", org.slavicmyths.entity.WildlifeEntity.Kind.BEAR, 1.35F, 1.65F);
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.entity.WildlifeEntity>> BEAR_CUB = wildlife("bear_cub", org.slavicmyths.entity.WildlifeEntity.Kind.CUB, .72F, .78F);
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.entity.WildlifeEntity>> FOREST_WOLF = wildlife("forest_wolf", org.slavicmyths.entity.WildlifeEntity.Kind.WOLF, .82F, 1.05F);
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.entity.WildlifeEntity>> BOAR = wildlife("boar", org.slavicmyths.entity.WildlifeEntity.Kind.BOAR, 1.05F, 1.0F);
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.entity.WildlifeEntity>> STAG = wildlife("stag", org.slavicmyths.entity.WildlifeEntity.Kind.STAG, 1.0F, 2.1F);
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.entity.WildlifeEntity>> DOE = wildlife("doe", org.slavicmyths.entity.WildlifeEntity.Kind.DOE, .9F, 1.8F);
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.savanna.SavannaAnimal>> AUROCHS = savannaAnimal(org.slavicmyths.savanna.SavannaAnimal.Kind.AUROCHS, 1.3F, 1.95F);
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.savanna.SavannaAnimal>> SAIGA = savannaAnimal(org.slavicmyths.savanna.SavannaAnimal.Kind.SAIGA, 0.7F, 1.45F);
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.savanna.SavannaAnimal>> TARPAN = savannaAnimal(org.slavicmyths.savanna.SavannaAnimal.Kind.TARPAN, 1F, 1.95F);
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.savanna.SavannaAnimal>> JAYRAN = savannaAnimal(org.slavicmyths.savanna.SavannaAnimal.Kind.JAYRAN, 0.65F, 1.5F);
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.savanna.SavannaAnimal>> STEPPE_PACK_JACKAL = ENTITIES.register("steppe_pack_jackal",()->EntityType.Builder.<org.slavicmyths.savanna.SavannaAnimal>of((type,world)->new org.slavicmyths.savanna.SavannaAnimal(type,world,org.slavicmyths.savanna.SavannaAnimal.Kind.JACKAL,true),MobCategory.CREATURE).sized(.65F*1.5F,.85F*1.5F).clientTrackingRange(10).build("slavicmyths:steppe_pack_jackal"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.savanna.SavannaAnimal>> JACKAL = savannaAnimal(org.slavicmyths.savanna.SavannaAnimal.Kind.JACKAL, 0.65F, 0.85F);
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.savanna.SavannaAnimal>> BLACK_HYENA = ENTITIES.register("black_hyena",()->EntityType.Builder.<org.slavicmyths.savanna.SavannaAnimal>of((type,world)->new org.slavicmyths.savanna.SavannaAnimal(type,world,org.slavicmyths.savanna.SavannaAnimal.Kind.STRIPED_HYENA,org.slavicmyths.savanna.SavannaAnimal.HyenaRole.LEADER),MobCategory.CREATURE).sized(.85F*2.5F,1.1F*2.5F).clientTrackingRange(10).build("slavicmyths:black_hyena"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.savanna.SavannaAnimal>> HYENA_BODYGUARD = ENTITIES.register("hyena_bodyguard",()->EntityType.Builder.<org.slavicmyths.savanna.SavannaAnimal>of((type,world)->new org.slavicmyths.savanna.SavannaAnimal(type,world,org.slavicmyths.savanna.SavannaAnimal.Kind.STRIPED_HYENA,org.slavicmyths.savanna.SavannaAnimal.HyenaRole.GUARD),MobCategory.CREATURE).sized(.85F*2F,1.1F*2F).clientTrackingRange(10).build("slavicmyths:hyena_bodyguard"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.savanna.SavannaAnimal>> HYENA_RETINUE = ENTITIES.register("hyena_retinue",()->EntityType.Builder.<org.slavicmyths.savanna.SavannaAnimal>of((type,world)->new org.slavicmyths.savanna.SavannaAnimal(type,world,org.slavicmyths.savanna.SavannaAnimal.Kind.STRIPED_HYENA,org.slavicmyths.savanna.SavannaAnimal.HyenaRole.RETINUE),MobCategory.CREATURE).sized(.85F*1F,1.1F*1F).clientTrackingRange(10).build("slavicmyths:hyena_retinue"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.savanna.SavannaAnimal>> STRIPED_HYENA = savannaAnimal(org.slavicmyths.savanna.SavannaAnimal.Kind.STRIPED_HYENA, 0.85F, 1.1F);
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.savanna.SavannaAnimal>> PERSIAN_LEOPARD = savannaAnimal(org.slavicmyths.savanna.SavannaAnimal.Kind.PERSIAN_LEOPARD, 0.85F, 1.1F);
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.savanna.SavannaAnimal>> PHEASANT = savannaAnimal(org.slavicmyths.savanna.SavannaAnimal.Kind.PHEASANT, 0.45F, 0.65F);
    public static final DeferredHolder<EntityType<?>,EntityType<org.slavicmyths.badlands.Aspid>> ASPID=ENTITIES.register("aspid",()->EntityType.Builder.of(org.slavicmyths.badlands.Aspid::new,MobCategory.MONSTER).sized(2.2F,3.8F).clientTrackingRange(32).updateInterval(1).build("slavicmyths:aspid"));
    public static final DeferredHolder<EntityType<?>,EntityType<org.slavicmyths.badlands.kingdom.CopperMistress>> COPPER_MISTRESS=ENTITIES.register("copper_mistress",()->EntityType.Builder.of(org.slavicmyths.badlands.kingdom.CopperMistress::new,MobCategory.MONSTER).sized(1.45F,3.5F).clientTrackingRange(16).updateInterval(1).build("slavicmyths:copper_mistress"));
    public static final DeferredHolder<EntityType<?>,EntityType<org.slavicmyths.badlands.kingdom.CopperTrialGolem>> COPPER_TRIAL_GOLEM=ENTITIES.register("copper_trial_golem",()->EntityType.Builder.of(org.slavicmyths.badlands.kingdom.CopperTrialGolem::new,MobCategory.MISC).sized(.77F,1.48F).clientTrackingRange(10).build("slavicmyths:copper_trial_golem"));
    public static final DeferredHolder<EntityType<?>,EntityType<org.slavicmyths.badlands.kingdom.CopperTrialVisual>> COPPER_TRIAL_VISUAL=ENTITIES.register("copper_trial_visual",()->EntityType.Builder.of(org.slavicmyths.badlands.kingdom.CopperTrialVisual::new,MobCategory.MISC).sized(.65F,1.7F).clientTrackingRange(12).updateInterval(1).build("slavicmyths:copper_trial_visual"));
    public static final DeferredHolder<EntityType<?>,EntityType<org.slavicmyths.badlands.Basilisk>> BASILISK=ENTITIES.register("basilisk",()->EntityType.Builder.of(org.slavicmyths.badlands.Basilisk::new,MobCategory.MONSTER).sized(2.5F,4.6F).clientTrackingRange(32).updateInterval(1).build("slavicmyths:basilisk"));
    public static final DeferredHolder<EntityType<?>,EntityType<org.slavicmyths.badlands.BasiliskGuard>> BASILISK_GUARD=ENTITIES.register("basilisk_guard",()->EntityType.Builder.of(org.slavicmyths.badlands.BasiliskGuard::new,MobCategory.MONSTER).sized(.9F,1.8F).clientTrackingRange(16).build("slavicmyths:basilisk_guard"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.badlands.GriffonBoss>> GREAT_GRIFFON_VULTURE = ENTITIES.register("great_griffon_vulture",()->EntityType.Builder.of(org.slavicmyths.badlands.GriffonBoss::new,MobCategory.CREATURE).sized(2.2F,4.5F).clientTrackingRange(32).updateInterval(1).build("slavicmyths:great_griffon_vulture"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.badlands.GoldLizard>> GOLD_LIZARD = ENTITIES.register("gold_lizard",()->EntityType.Builder.of(org.slavicmyths.badlands.GoldLizard::new,MobCategory.MONSTER).sized(4.5F,4.3F).clientTrackingRange(32).updateInterval(1).build("slavicmyths:gold_lizard"));
    public static final DeferredHolder<EntityType<?>,EntityType<org.slavicmyths.badlands.ClayGolem>> CLAY_GOLEM=ENTITIES.register("clay_ivanushka",()->EntityType.Builder.of(org.slavicmyths.badlands.ClayGolem::new,MobCategory.MONSTER).sized(2.5F,7.5F).fireImmune().clientTrackingRange(32).updateInterval(1).build("slavicmyths:clay_ivanushka"));
    public static final DeferredHolder<EntityType<?>,EntityType<org.slavicmyths.badlands.ClayGolemMinion>> CLAY_GOLEM_MINION=ENTITIES.register("clay_ivanushka_minion",()->EntityType.Builder.of(org.slavicmyths.badlands.ClayGolemMinion::new,MobCategory.MONSTER).sized(1.15F,1.8F).fireImmune().clientTrackingRange(12).updateInterval(2).build("slavicmyths:clay_ivanushka_minion"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.badlands.GriffonVulture>> GRIFFON_VULTURE = ENTITIES.register("griffon_vulture",()->EntityType.Builder.of(org.slavicmyths.badlands.GriffonVulture::new,MobCategory.CREATURE).sized(.85F,1.25F).clientTrackingRange(16).updateInterval(2).build("slavicmyths:griffon_vulture"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.savanna.SavannaAnimal>> STEPPE_EAGLE = savannaAnimal(org.slavicmyths.savanna.SavannaAnimal.Kind.STEPPE_EAGLE, 0.75F, 1.05F);
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.savanna.Skarapeya>> SKARAPEYA = ENTITIES.register("skarapeya",()->EntityType.Builder.<org.slavicmyths.savanna.Skarapeya>of(org.slavicmyths.savanna.Skarapeya::new,MobCategory.MONSTER).sized(4.5F,7F).clientTrackingRange(32).updateInterval(1).build("slavicmyths:skarapeya"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.savanna.Div>> DIV = ENTITIES.register("div",()->EntityType.Builder.<org.slavicmyths.savanna.Div>of(org.slavicmyths.savanna.Div::new,MobCategory.MONSTER).sized(4.5F,8.8F).clientTrackingRange(16).updateInterval(2).build("slavicmyths:div"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.savanna.Polkan>> POLKAN = ENTITIES.register("polkan",()->EntityType.Builder.<org.slavicmyths.savanna.Polkan>of(org.slavicmyths.savanna.Polkan::new,MobCategory.CREATURE).sized(1.7F,3.5F).clientTrackingRange(12).build("slavicmyths:polkan"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.savanna.SavannaAnimal>> POLKAN_TARPAN = ENTITIES.register("polkan_tarpan",()->EntityType.Builder.<org.slavicmyths.savanna.SavannaAnimal>of((type,w)->new org.slavicmyths.savanna.SavannaAnimal(type,w,org.slavicmyths.savanna.SavannaAnimal.Kind.TARPAN),MobCategory.CREATURE).sized(1F,1.95F).clientTrackingRange(10).build("slavicmyths:polkan_tarpan"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.savanna.PolkanMissile>> POLKAN_MISSILE = ENTITIES.register("polkan_missile",()->EntityType.Builder.<org.slavicmyths.savanna.PolkanMissile>of(org.slavicmyths.savanna.PolkanMissile::new,MobCategory.MISC).sized(.35F,.35F).clientTrackingRange(12).updateInterval(1).build("slavicmyths:polkan_missile"));
    private static DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.savanna.SavannaAnimal>> savannaAnimal(org.slavicmyths.savanna.SavannaAnimal.Kind kind,float width,float height){
        return ENTITIES.register(kind.id,()->EntityType.Builder.<org.slavicmyths.savanna.SavannaAnimal>of((type,world)->new org.slavicmyths.savanna.SavannaAnimal(type,world,kind),MobCategory.CREATURE).sized(width,height).clientTrackingRange(10).build("slavicmyths:"+kind.id));
    }
    private static DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.entity.WildlifeEntity>> wildlife(String id, org.slavicmyths.entity.WildlifeEntity.Kind kind, float width, float height) {
        return ENTITIES.register(id, () -> EntityType.Builder.<org.slavicmyths.entity.WildlifeEntity>of((type,world) -> new org.slavicmyths.entity.WildlifeEntity(type,world,kind), MobCategory.CREATURE).sized(width,height).clientTrackingRange(10).build("slavicmyths:"+id));
    }

    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.bandit.NightingaleEntity>> NIGHTINGALE = ENTITIES.register("nightingale", () -> EntityType.Builder.of(org.slavicmyths.bandit.NightingaleEntity::new, MobCategory.MONSTER).sized(.95F,1.85F).eyeHeight(1.25F).clientTrackingRange(12).build("slavicmyths:nightingale"));

    public static final DeferredHolder<EntityType<?>,EntityType<org.slavicmyths.swamp.BolotnikEntity>> BOLOTNIK=ENTITIES.register("bolotnik",()->EntityType.Builder.of(org.slavicmyths.swamp.BolotnikEntity::new,MobCategory.MONSTER).sized(1.15F,2.0F).clientTrackingRange(10).build("slavicmyths:bolotnik"));

    public static final DeferredHolder<EntityType<?>,EntityType<org.slavicmyths.wolf.GreyWolf>> GREY_WOLF=ENTITIES.register("grey_wolf",()->EntityType.Builder.of(org.slavicmyths.wolf.GreyWolf::new,MobCategory.CREATURE).sized(2.2F,3.5F).clientTrackingRange(16).build("slavicmyths:grey_wolf"));

    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent event) {
        event.put(org.slavicmyths.maslenitsa.MaslenitsaContent.BOSS.get(),org.slavicmyths.maslenitsa.MaslenitsaBoss.attributes().build());
        event.put(org.slavicmyths.kupala.KupalaContent.BOSS.get(),org.slavicmyths.kupala.KupalaBoss.attributes().build());
        event.put(org.slavicmyths.dozhinnik.DozhinnikContent.BOSS.get(),org.slavicmyths.dozhinnik.DozhinnikBoss.attributes().build());
        event.put(POSAD_RESIDENT.get(), org.slavicmyths.posad.PosadResidentEntity.attributes().build());
        event.put(CURSED_MYTAR.get(), org.slavicmyths.posad.boss.PosadBoss.attributes(org.slavicmyths.posad.boss.PosadBoss.Kind.MYTAR).build());
        event.put(BAUK.get(), org.slavicmyths.posad.boss.PosadBoss.attributes(org.slavicmyths.posad.boss.PosadBoss.Kind.BAUK).build());
        event.put(GREY_WOLF.get(),org.slavicmyths.wolf.GreyWolf.attributes().build());
        event.put(NETHER_RETAINER.get(),net.minecraft.world.entity.monster.Zombie.createAttributes().build());
        event.put(MOROVA_DEVA.get(),org.slavicmyths.netherboss.NetherSummonBoss.attributes(true).build());
        event.put(TRIZNA_PRINCE.get(),org.slavicmyths.netherboss.NetherSummonBoss.attributes(false).build());
        event.put(NIGHTINGALE.get(),org.slavicmyths.bandit.NightingaleEntity.attributes().build());
        event.put(BANDIT_FIGHTER.get(),org.slavicmyths.bandit.BanditEntity.attributes(0).build());
        event.put(BANDIT_ARCHER.get(),org.slavicmyths.bandit.BanditEntity.attributes(1).build());
        event.put(BANDIT_HEAVY.get(),org.slavicmyths.bandit.BanditEntity.attributes(2).build());
        event.put(BANDIT_SENIOR.get(),org.slavicmyths.bandit.BanditEntity.attributes(3).build());
        event.put(ATAMAN.get(),org.slavicmyths.bandit.BanditEntity.attributes(4).build());
        event.put(ELDER_VODYANOY.get(),org.slavicmyths.depth.ElderVodyanoy.attributes().build());
        event.put(VODYANOY.get(),org.slavicmyths.water.VodyanoyEntity.attributes().build());
        event.put(RUSALKA.get(),org.slavicmyths.water.RusalkaEntity.attributes().build());
        event.put(PIKE.get(),org.slavicmyths.water.RiverFish.createAttributes().add(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH,8).add(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED,.7).build());
        event.put(CARP.get(),org.slavicmyths.water.RiverFish.createAttributes().add(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH,6).add(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED,.5).build());
        event.put(CRAYFISH.get(),org.slavicmyths.water.RiverFish.createAttributes().add(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH,4).add(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED,.25).build());
        event.put(UPYR.get(),org.slavicmyths.kurgan.KurganCreature.attributes(org.slavicmyths.kurgan.KurganFighter.Kind.UPYR).build());
        event.put(NAV.get(),org.slavicmyths.kurgan.KurganCreature.attributes(org.slavicmyths.kurgan.KurganFighter.Kind.NAV).build());
        event.put(DRUZHINNIK.get(),org.slavicmyths.kurgan.KurganCreature.attributes(org.slavicmyths.kurgan.KurganFighter.Kind.DRUZHINNIK).build());
        event.put(VOEVODA.get(),org.slavicmyths.kurgan.KurganCreature.attributes(org.slavicmyths.kurgan.KurganFighter.Kind.VOEVODA).build());
        event.put(VOLKHV.get(),org.slavicmyths.kurgan.KurganCreature.attributes(org.slavicmyths.kurgan.KurganFighter.Kind.VOLKHV).build());
        event.put(PRINCE.get(),org.slavicmyths.kurgan.KurganCreature.attributes(org.slavicmyths.kurgan.KurganFighter.Kind.PRINCE).build());
        event.put(BABA_YAGA.get(),org.slavicmyths.yaga.BabaYaga.attributes().build());
        event.put(DOMOVOY.get(), DomovoyEntity.attributes().build());
        event.put(LESHY.get(), LeshyEntity.attributes().build());
        event.put(BOLOTNIK.get(),org.slavicmyths.swamp.BolotnikEntity.attributes().build());
        event.put(KIKIMORA.get(), org.slavicmyths.entity.KikimoraEntity.attributes().build());
        event.put(POLUDNITSA.get(), org.slavicmyths.entity.PoludnitsaEntity.attributes().build());
        event.put(POLEVIK.get(), org.slavicmyths.entity.PolevikEntity.attributes().build());
        event.put(BANNIK.get(), org.slavicmyths.entity.BannikEntity.attributes().build());
        event.put(IGOSHA.get(), org.slavicmyths.entity.IgoshaEntity.attributes().build());
        event.put(FIRE_SERPENT.get(),org.slavicmyths.hunt.ElementHuntMob.attributes(true).build());
        event.put(LIKHO_ONE_EYED.get(),org.slavicmyths.hunt.WorldBoss.attributes(org.slavicmyths.hunt.BossKind.LIKHO).build());
        event.put(TUGARIN_ZMEY.get(),org.slavicmyths.hunt.WorldBoss.attributes(org.slavicmyths.hunt.BossKind.TUGARIN).build());
        event.put(PODVEY.get(),org.slavicmyths.hunt.ElementHuntMob.attributes(false).build());
        event.put(SERPENT_PROJECTION.get(),org.slavicmyths.hunt.SerpentProjection.attributes().build());
        event.put(VOLKOLAK.get(),org.slavicmyths.entity.boss.hunt.VolkolakEntity.attributes().build());
        event.put(CURSED_VOLKOLAK.get(),org.slavicmyths.volkolak.CursedVolkolak.attributes().build());
        event.put(OVINNIK.get(), org.slavicmyths.entity.boss.hunt.OvinnikEntity.attributes().build());
        event.put(BROWN_BEAR.get(), org.slavicmyths.entity.WildlifeEntity.attributes(org.slavicmyths.entity.WildlifeEntity.Kind.BEAR).build());
        event.put(BEAR_CUB.get(), org.slavicmyths.entity.WildlifeEntity.attributes(org.slavicmyths.entity.WildlifeEntity.Kind.CUB).build());
        event.put(AUROCHS.get(),org.slavicmyths.savanna.SavannaAnimal.attributes(org.slavicmyths.savanna.SavannaAnimal.Kind.AUROCHS).build());
        event.put(SAIGA.get(),org.slavicmyths.savanna.SavannaAnimal.attributes(org.slavicmyths.savanna.SavannaAnimal.Kind.SAIGA).build());
        event.put(DIV.get(),org.slavicmyths.savanna.Div.attributes().build());
        event.put(SKARAPEYA.get(),org.slavicmyths.savanna.Skarapeya.attributes().build());
        event.put(POLKAN.get(),org.slavicmyths.savanna.Polkan.attributes().build());
        event.put(POLKAN_TARPAN.get(),org.slavicmyths.savanna.SavannaAnimal.attributes(org.slavicmyths.savanna.SavannaAnimal.Kind.TARPAN).add(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH,50).add(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE,14).build());
        event.put(TARPAN.get(),org.slavicmyths.savanna.SavannaAnimal.attributes(org.slavicmyths.savanna.SavannaAnimal.Kind.TARPAN).build());
        event.put(JAYRAN.get(),org.slavicmyths.savanna.SavannaAnimal.attributes(org.slavicmyths.savanna.SavannaAnimal.Kind.JAYRAN).build());
        event.put(STEPPE_PACK_JACKAL.get(),org.slavicmyths.savanna.SavannaAnimal.packAttributes().build());
        event.put(JACKAL.get(),org.slavicmyths.savanna.SavannaAnimal.attributes(org.slavicmyths.savanna.SavannaAnimal.Kind.JACKAL).build());
        event.put(BLACK_HYENA.get(),org.slavicmyths.savanna.SavannaAnimal.hyenaAttributes(org.slavicmyths.savanna.SavannaAnimal.HyenaRole.LEADER).build());
        event.put(HYENA_BODYGUARD.get(),org.slavicmyths.savanna.SavannaAnimal.hyenaAttributes(org.slavicmyths.savanna.SavannaAnimal.HyenaRole.GUARD).build());
        event.put(HYENA_RETINUE.get(),org.slavicmyths.savanna.SavannaAnimal.hyenaAttributes(org.slavicmyths.savanna.SavannaAnimal.HyenaRole.RETINUE).build());
        event.put(STRIPED_HYENA.get(),org.slavicmyths.savanna.SavannaAnimal.attributes(org.slavicmyths.savanna.SavannaAnimal.Kind.STRIPED_HYENA).build());
        event.put(PERSIAN_LEOPARD.get(),org.slavicmyths.savanna.SavannaAnimal.attributes(org.slavicmyths.savanna.SavannaAnimal.Kind.PERSIAN_LEOPARD).build());
        event.put(PHEASANT.get(),org.slavicmyths.savanna.SavannaAnimal.attributes(org.slavicmyths.savanna.SavannaAnimal.Kind.PHEASANT).build());
        event.put(ASPID.get(),org.slavicmyths.badlands.Aspid.attributes().build());
        event.put(COPPER_MISTRESS.get(),org.slavicmyths.badlands.kingdom.CopperMistress.attributes().build());
        event.put(COPPER_TRIAL_GOLEM.get(),org.slavicmyths.badlands.kingdom.CopperTrialGolem.attributes().build());
        event.put(BASILISK.get(),org.slavicmyths.badlands.Basilisk.attributes().build());
        event.put(BASILISK_GUARD.get(),org.slavicmyths.badlands.BasiliskGuard.attributes().build());
        event.put(GREAT_GRIFFON_VULTURE.get(),org.slavicmyths.badlands.GriffonBoss.attributes().build());
        event.put(GOLD_LIZARD.get(),org.slavicmyths.badlands.GoldLizard.attributes().build());
        event.put(CLAY_GOLEM.get(),org.slavicmyths.badlands.ClayGolem.attributes().build());
        event.put(CLAY_GOLEM_MINION.get(),org.slavicmyths.badlands.ClayGolemMinion.attributes().build());
        event.put(GRIFFON_VULTURE.get(),org.slavicmyths.badlands.GriffonVulture.attributes().build());
        event.put(STEPPE_EAGLE.get(),org.slavicmyths.savanna.SavannaAnimal.attributes(org.slavicmyths.savanna.SavannaAnimal.Kind.STEPPE_EAGLE).build());
        event.put(FOREST_WOLF.get(), org.slavicmyths.entity.WildlifeEntity.attributes(org.slavicmyths.entity.WildlifeEntity.Kind.WOLF).build());
        event.put(BOAR.get(), org.slavicmyths.entity.WildlifeEntity.attributes(org.slavicmyths.entity.WildlifeEntity.Kind.BOAR).build());
        event.put(STAG.get(), org.slavicmyths.entity.WildlifeEntity.attributes(org.slavicmyths.entity.WildlifeEntity.Kind.STAG).build());
        event.put(DOE.get(), org.slavicmyths.entity.WildlifeEntity.attributes(org.slavicmyths.entity.WildlifeEntity.Kind.DOE).build());

    }
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.water.RiverFish>> PIKE=ENTITIES.register("pike",()->EntityType.Builder.<org.slavicmyths.water.RiverFish>of((t,w)->new org.slavicmyths.water.RiverFish(t,w,0),MobCategory.WATER_AMBIENT).sized(.85F,.35F).clientTrackingRange(8).build("slavicmyths:pike"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.water.RiverFish>> CARP=ENTITIES.register("carp",()->EntityType.Builder.<org.slavicmyths.water.RiverFish>of((t,w)->new org.slavicmyths.water.RiverFish(t,w,1),MobCategory.WATER_AMBIENT).sized(.65F,.5F).clientTrackingRange(8).build("slavicmyths:carp"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.water.RiverFish>> CRAYFISH=ENTITIES.register("crayfish",()->EntityType.Builder.<org.slavicmyths.water.RiverFish>of((t,w)->new org.slavicmyths.water.RiverFish(t,w,2),MobCategory.WATER_AMBIENT).sized(.45F,.2F).clientTrackingRange(8).build("slavicmyths:crayfish"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.water.VodyanoyEntity>> VODYANOY=ENTITIES.register("vodyanoy",()->EntityType.Builder.of(org.slavicmyths.water.VodyanoyEntity::new,MobCategory.MONSTER).sized(.9F,1.7F).clientTrackingRange(10).build("slavicmyths:vodyanoy"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.water.RusalkaEntity>> RUSALKA=ENTITIES.register("rusalka",()->EntityType.Builder.of(org.slavicmyths.water.RusalkaEntity::new,MobCategory.MONSTER).sized(.55F,1.85F).clientTrackingRange(10).build("slavicmyths:rusalka"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.depth.ThrownNet>> THROWN_NET=ENTITIES.register("thrown_net",()->EntityType.Builder.<org.slavicmyths.depth.ThrownNet>of(org.slavicmyths.depth.ThrownNet::new,MobCategory.MISC).sized(.3F,.3F).clientTrackingRange(4).updateInterval(5).build("slavicmyths:thrown_net"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.depth.ElderVodyanoy>> ELDER_VODYANOY=ENTITIES.register("elder_vodyanoy",()->EntityType.Builder.of(org.slavicmyths.depth.ElderVodyanoy::new,MobCategory.MONSTER).sized(1.4F,2.35F).clientTrackingRange(10).build("slavicmyths:elder_vodyanoy"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.bandit.BanditEntity>> BANDIT_FIGHTER=ENTITIES.register("bandit_fighter",()->EntityType.Builder.<org.slavicmyths.bandit.BanditEntity>of((t,w)->new org.slavicmyths.bandit.BanditEntity(t,w,0),MobCategory.MONSTER).sized(.6F,1.95F).clientTrackingRange(10).build("slavicmyths:bandit_fighter"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.bandit.BanditEntity>> BANDIT_ARCHER=ENTITIES.register("bandit_archer",()->EntityType.Builder.<org.slavicmyths.bandit.BanditEntity>of((t,w)->new org.slavicmyths.bandit.BanditEntity(t,w,1),MobCategory.MONSTER).sized(.6F,1.95F).clientTrackingRange(10).build("slavicmyths:bandit_archer"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.bandit.BanditEntity>> BANDIT_HEAVY=ENTITIES.register("bandit_heavy",()->EntityType.Builder.<org.slavicmyths.bandit.BanditEntity>of((t,w)->new org.slavicmyths.bandit.BanditEntity(t,w,2),MobCategory.MONSTER).sized(.6F,1.95F).clientTrackingRange(10).build("slavicmyths:bandit_heavy"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.bandit.BanditEntity>> BANDIT_SENIOR=ENTITIES.register("bandit_senior",()->EntityType.Builder.<org.slavicmyths.bandit.BanditEntity>of((t,w)->new org.slavicmyths.bandit.BanditEntity(t,w,3),MobCategory.MONSTER).sized(.6F,1.95F).clientTrackingRange(10).build("slavicmyths:bandit_senior"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.bandit.BanditEntity>> ATAMAN=ENTITIES.register("ataman",()->EntityType.Builder.<org.slavicmyths.bandit.BanditEntity>of((t,w)->new org.slavicmyths.bandit.BanditEntity(t,w,4),MobCategory.MONSTER).sized(.6F,1.95F).clientTrackingRange(10).build("slavicmyths:ataman"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.kurgan.KurganCreature>> UPYR=ENTITIES.register("upyr",()->EntityType.Builder.<org.slavicmyths.kurgan.KurganCreature>of((t,world)->new org.slavicmyths.kurgan.KurganCreature(t,world,org.slavicmyths.kurgan.KurganFighter.Kind.UPYR),MobCategory.MONSTER).sized(0.65F,1.9F).clientTrackingRange(12).build("slavicmyths:upyr"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.kurgan.KurganCreature>> NAV=ENTITIES.register("nav",()->EntityType.Builder.<org.slavicmyths.kurgan.KurganCreature>of((t,world)->new org.slavicmyths.kurgan.KurganCreature(t,world,org.slavicmyths.kurgan.KurganFighter.Kind.NAV),MobCategory.MONSTER).sized(0.6F,2.1F).clientTrackingRange(12).build("slavicmyths:nav"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.kurgan.KurganCreature>> DRUZHINNIK=ENTITIES.register("kurgan_druzhinnik",()->EntityType.Builder.<org.slavicmyths.kurgan.KurganCreature>of((t,world)->new org.slavicmyths.kurgan.KurganCreature(t,world,org.slavicmyths.kurgan.KurganFighter.Kind.DRUZHINNIK),MobCategory.MONSTER).sized(0.8F,2F).clientTrackingRange(12).build("slavicmyths:kurgan_druzhinnik"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.kurgan.KurganCreature>> VOEVODA=ENTITIES.register("kurgan_voevoda",()->EntityType.Builder.<org.slavicmyths.kurgan.KurganCreature>of((t,world)->new org.slavicmyths.kurgan.KurganCreature(t,world,org.slavicmyths.kurgan.KurganFighter.Kind.VOEVODA),MobCategory.MONSTER).sized(1F,2.3F).clientTrackingRange(12).build("slavicmyths:kurgan_voevoda"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.kurgan.KurganCreature>> VOLKHV=ENTITIES.register("buried_volkhv",()->EntityType.Builder.<org.slavicmyths.kurgan.KurganCreature>of((t,world)->new org.slavicmyths.kurgan.KurganCreature(t,world,org.slavicmyths.kurgan.KurganFighter.Kind.VOLKHV),MobCategory.MONSTER).sized(0.7F,2.1F).clientTrackingRange(12).build("slavicmyths:buried_volkhv"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.kurgan.KurganCreature>> PRINCE=ENTITIES.register("unresting_prince",()->EntityType.Builder.<org.slavicmyths.kurgan.KurganCreature>of((t,world)->new org.slavicmyths.kurgan.KurganCreature(t,world,org.slavicmyths.kurgan.KurganFighter.Kind.PRINCE),MobCategory.MONSTER).sized(1.1F,2.6F).clientTrackingRange(12).build("slavicmyths:unresting_prince"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.kurgan.KurganBolt>> KURGAN_BOLT=ENTITIES.register("kurgan_bolt",()->EntityType.Builder.of(org.slavicmyths.kurgan.KurganBolt::new,MobCategory.MISC).sized(.25F,.25F).clientTrackingRange(8).updateInterval(2).build("slavicmyths:kurgan_bolt"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.hunt.ElementHuntMob>> FIRE_SERPENT=ENTITIES.register("fire_serpent",()->EntityType.Builder.of(org.slavicmyths.hunt.ElementHuntMob::new,MobCategory.MONSTER).sized(1.25F,1.55F).clientTrackingRange(12).fireImmune().build("slavicmyths:fire_serpent"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.hunt.ElementHuntMob>> PODVEY=ENTITIES.register("podvey",()->EntityType.Builder.of(org.slavicmyths.hunt.ElementHuntMob::new,MobCategory.MONSTER).sized(1.1F,2.55F).clientTrackingRange(12).build("slavicmyths:podvey"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.hunt.SerpentProjection>> SERPENT_PROJECTION=ENTITIES.register("serpent_projection",()->EntityType.Builder.of(org.slavicmyths.hunt.SerpentProjection::new,MobCategory.MISC).sized(1.25F,1.55F).clientTrackingRange(12).updateInterval(2).fireImmune().build("slavicmyths:serpent_projection"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.entity.boss.hunt.VolkolakEntity>> VOLKOLAK=ENTITIES.register("volkolak",()->EntityType.Builder.of(org.slavicmyths.entity.boss.hunt.VolkolakEntity::new,MobCategory.MONSTER).sized(1.05F,2.25F).clientTrackingRange(12).build("slavicmyths:volkolak"));
    public static final DeferredHolder<EntityType<?>,EntityType<org.slavicmyths.volkolak.CursedVolkolak>> CURSED_VOLKOLAK=ENTITIES.register("cursed_volkolak",()->EntityType.Builder.of(org.slavicmyths.volkolak.CursedVolkolak::new,MobCategory.MONSTER).sized(1.65F,1.9F).eyeHeight(1.55F).clientTrackingRange(12).build("slavicmyths:cursed_volkolak"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.hunt.EmberClump>> EMBER_CLUMP=ENTITIES.register("ember_clump",()->EntityType.Builder.of(org.slavicmyths.hunt.EmberClump::new,MobCategory.MISC).sized(.3F,.3F).clientTrackingRange(8).updateInterval(2).build("slavicmyths:ember_clump"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.hunt.WorldBoss>> LIKHO_ONE_EYED=ENTITIES.register("likho_one_eyed",()->EntityType.Builder.of(org.slavicmyths.hunt.WorldBoss::new,MobCategory.MONSTER).sized(.95F,3.25F).clientTrackingRange(12).build("slavicmyths:likho_one_eyed"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.hunt.WorldBoss>> TUGARIN_ZMEY=ENTITIES.register("tugarin_zmey",()->EntityType.Builder.of(org.slavicmyths.hunt.WorldBoss::new,MobCategory.MONSTER).sized(3.5F,4.85F).eyeHeight(4.15F).clientTrackingRange(12).build("slavicmyths:tugarin_zmey"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.hunt.BossStone>> TUGARIN_STONE=ENTITIES.register("tugarin_stone",()->EntityType.Builder.of(org.slavicmyths.hunt.BossStone::new,MobCategory.MISC).sized(.4F,.4F).clientTrackingRange(8).updateInterval(2).build("slavicmyths:tugarin_stone"));
    public static final DeferredHolder<EntityType<?>,EntityType<org.slavicmyths.netherboss.NetherRetainer>> NETHER_RETAINER=ENTITIES.register("nether_retainer",()->EntityType.Builder.<org.slavicmyths.netherboss.NetherRetainer>of(org.slavicmyths.netherboss.NetherRetainer::new,MobCategory.MONSTER).sized(.6F,1.95F).fireImmune().clientTrackingRange(8).build("slavicmyths:nether_retainer"));
    public static final DeferredHolder<EntityType<?>,EntityType<org.slavicmyths.netherboss.NetherSummonBoss>> MOROVA_DEVA=ENTITIES.register("morova_deva",()->EntityType.Builder.<org.slavicmyths.netherboss.NetherSummonBoss>of((t,w)->new org.slavicmyths.netherboss.NetherSummonBoss(t,w,org.slavicmyths.netherboss.NetherSummonBoss.MOROVA),MobCategory.MONSTER).sized(.88F,2.65F).clientTrackingRange(12).updateInterval(2).build("slavicmyths:morova_deva"));
    public static final DeferredHolder<EntityType<?>,EntityType<org.slavicmyths.netherboss.NetherSummonBoss>> TRIZNA_PRINCE=ENTITIES.register("trizna_prince",()->EntityType.Builder.<org.slavicmyths.netherboss.NetherSummonBoss>of((t,w)->new org.slavicmyths.netherboss.NetherSummonBoss(t,w,org.slavicmyths.netherboss.NetherSummonBoss.TRIZNA),MobCategory.MONSTER).sized(1.18F,2.95F).fireImmune().clientTrackingRange(12).updateInterval(2).build("slavicmyths:trizna_prince"));
    private ModEntities() { }
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.flight.FlyingVessel>> FLYING_BROOM=ENTITIES.register("flying_broom",()->EntityType.Builder.<org.slavicmyths.flight.FlyingVessel>of((t,w)->new org.slavicmyths.flight.FlyingVessel(t,w,false),MobCategory.MISC).sized(1F,.45F).clientTrackingRange(10).updateInterval(3).build("slavicmyths:flying_broom"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.flight.FlyingVessel>> FLYING_MORTAR=ENTITIES.register("flying_mortar",()->EntityType.Builder.<org.slavicmyths.flight.FlyingVessel>of((t,w)->new org.slavicmyths.flight.FlyingVessel(t,w,true),MobCategory.MISC).sized(.95F,1.2F).clientTrackingRange(10).updateInterval(3).build("slavicmyths:flying_mortar"));
 public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.yaga.BabaYaga>> BABA_YAGA=ENTITIES.register("baba_yaga",()->EntityType.Builder.of(org.slavicmyths.yaga.BabaYaga::new,MobCategory.CREATURE).sized(.6F,1.75F).clientTrackingRange(8).build("slavicmyths:baba_yaga"));
    public static final DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.combat.WeaponProjectile>> WEAPON_PROJECTILE=ENTITIES.register("weapon_projectile",()->EntityType.Builder.<org.slavicmyths.combat.WeaponProjectile>of(org.slavicmyths.combat.WeaponProjectile::new,MobCategory.MISC).sized(.25F,.25F).clientTrackingRange(8).updateInterval(1).build("slavicmyths:weapon_projectile"));
}
