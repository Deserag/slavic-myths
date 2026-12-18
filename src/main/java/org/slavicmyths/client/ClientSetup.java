package org.slavicmyths.client;

import org.slavicmyths.registry.ModItems;

import net.minecraft.client.renderer.RenderType;

import net.minecraft.client.renderer.ItemBlockRenderTypes;

import net.neoforged.api.distmarker.Dist;

import net.neoforged.bus.api.SubscribeEvent;

import net.neoforged.fml.common.Mod;

import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

import org.slavicmyths.SlavicMyths;

import org.slavicmyths.registry.ModBlocks;

import org.slavicmyths.registry.ModEntities;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class ClientSetup {

    public static void registerModListeners(net.neoforged.bus.api.IEventBus bus) {
        bus.addListener(org.slavicmyths.client.screens.storage.ImprovedStorageRenderer::registerModels);

        bus.addListener(org.slavicmyths.ships.client.RaftClient::renderers);
        bus.addListener(org.slavicmyths.badlands.kingdom.MalachiteGuardClient::renderers);
        bus.addListener(org.slavicmyths.burningislands.client.IslandsClient::register);

        bus.addListener(GreatswordClient::extensions);

        bus.addListener(InfernalFurnaceClient::screens);
        bus.addListener(org.slavicmyths.znakharstvo.client.ZnakharScreen::register);

        bus.addListener(NetherTrophyKeys.Registration::register);


        bus.addListener(PosadBossRenderer::register);
        bus.addListener(org.slavicmyths.auka.client.AukaRenderers::register);
        RegionalEntityClientListeners.marine(bus);

        RegionalEntityClientListeners.desert(bus);

        RegionalEntityClientListeners.marineTrophies(bus);

        bus.addListener(org.slavicmyths.losthalls.client.HallsClient::register);

        bus.addListener(org.slavicmyths.navya.NavyaClient::setup);

        bus.addListener(org.slavicmyths.navya.NavyaClient::renderers);

        bus.addListener(org.slavicmyths.client.armor.nethersmithing.NetherArmorClient::register);

        bus.addListener(org.slavicmyths.client.armor.sisters.SistersArmorClient::register);

        bus.addListener(org.slavicmyths.client.armor.nethersmithing.NetherArmorGlow::layers);

        bus.addListener(KalinClient::renderers);

        bus.addListener(PolozClient::renderers);

        bus.addListener(PolozClient::extensions);

        bus.addListener(PolozClient::setup);

        bus.addListener(UndergroundClient::renderers);

        bus.addListener(TrophyHeadsClient::renderers);

        bus.addListener(TrophyHeadsClient::items);

        RegionalEntityClientListeners.undergroundCreatures(bus);

        bus.addListener(WeaponMotionClient::register);

        bus.addListener(org.slavicmyths.client.runeglow.RuneGlowRenderTypes::shaders);

        bus.addListener(org.slavicmyths.client.runeglow.RuneGlowRenderTypes::buffers);

        bus.addListener(NightClient.Registration::keys);

        bus.addListener(NightClient.Registration::renderers);

        bus.addListener(NightClient.Registration::layers);

        bus.addListener(NightClient.Registration::models);

        bus.addListener(NightClient.Registration::extension);

        bus.addListener(Quest185Client.Registration::particles);

        bus.addListener(Quest185Client.Registration::models);

        bus.addListener(Quest185Client.Registration::extensions);

        bus.addListener(Quest185Client.Registration::renderers);

        bus.addListener(BogatyrClient.Registration::keys);

        bus.addListener(ViyRewardClient.Registration::keys);

        bus.addListener(BogatyrClient.Registration::renderers);

        bus.addListener(WintersClient.Setup::ready);
        RegionalEntityClientListeners.winterCreatures(bus);

        bus.addListener(FrostClient.Registration::keys);

        bus.addListener(FrostClient.Registration::renderers);

        bus.addListener(FrostClient.Registration::models);

        bus.addListener(FrostClient.Registration::extension);

        bus.addListener(org.slavicmyths.wood.WoodlandClient::setup);

        bus.addListener(org.slavicmyths.wood.WoodlandClient::renderers);

        bus.addListener(SanctuaryClient::renderers);

        bus.addListener(org.slavicmyths.furniture.FurnitureClient::setup);

        bus.addListener(BayunClient::register);

        bus.addListener(MarinkaClient.Registration::renderers);

        bus.addListener(FlailClient::models);

        bus.addListener(FlailClient::bake);

        bus.addListener(FlailClient::extensions);

        bus.addListener(WhipClient::additional);

        bus.addListener(WhipClient::bake);

        bus.addListener(BrightFalconClient.Registration::renderers);

        bus.addListener(SivkaClient.Setup::keys);

        bus.addListener(SivkaClient.Setup::renderers);

        bus.addListener(GuardianClient.Registration::renderers);

        bus.addListener(IndustryClient::screens);

        bus.addListener(CuriosAccessories::setup);
        bus.addListener(TravelerBagClient::setup);
        bus.addListener(TravelerBagClient::keys);
        bus.addListener(TravelerBagClient::screens);
        bus.addListener(TravelerBagClient::colors);

        bus.addListener(MiningGogglesRenderer::setup);

        bus.addListener(BowDrawClient::extensions);

        bus.addListener(GorynychClient::renderers);

        bus.addListener(GorynychClient::extensions);

        bus.addListener(GorynychClient::setup);

        bus.addListener(ArmorStandClothingLayer::layers);

        bus.addListener(BasicArmorModels::register);

        bus.addListener(ChudPeopleClient::renderers);

        bus.addListener(KitchenDisplay::models);

        bus.addListener(ThrowingMotionClient::register);

        bus.addListener(FirebirdClient::renderers);
        bus.addListener(EndFaunaClient::renderers);
        bus.addListener(GreatSkyWhaleRenderer::register);
        bus.addListener(SirinGuardRenderer::register);
        bus.addListener(EndFamilyDragonRenderer::register);
        bus.addListener(MotherDragonRenderer::register);
        bus.addListener(ChernorizetsRenderer::register);
        bus.addListener(MotherBoneConstructRenderer::register);
        bus.addListener(SirinRenderer::register);
        bus.addListener(GreatLighthouseRenderer::register);
        bus.addListener(LighthouseGuardianRenderer::register);
        bus.addListener(KoscheiRenderer::register);
        bus.addListener(KoscheiMinionRenderer::register);
        bus.addListener(KoscheiMinionRenderer::layers);
        bus.addListener(StargazerRenderer::register);
        bus.addListener(MagisterRenderer::register);
        bus.addListener(MentorRenderer::register);
        bus.addListener(BookwormRenderer::register);
        bus.addListener(ArchalchemistRenderer::register);
        bus.addListener(DreamEaterRenderer::register);
        bus.addListener(VoidArchitectRenderer::register);
        bus.addListener(MorStudentRenderer::register);
        bus.addListener(PrimordialMorRenderer::register);

        bus.addListener(KuzyaClient::renderers);

        bus.addListener(SkimClient.Registration::renderers);

        bus.addListener(ThirdPersonWeaponMotion::additional);

        bus.addListener(ThirdPersonWeaponMotion::bake);

        bus.addListener(UniqueArmorModels::register);
        bus.addListener(SnowArmorModel::register);
        bus.addListener(SteppeArmorModel::register);
        bus.addListener(RegionalArmorModel::register);
        bus.addListener(AcademyArmorClient::register);

        bus.addListener(ClientSetup::navigationKeys);

        bus.addListener(ClientSetup::tugarinModels);

        bus.addListener(ClientSetup::tugarinBake);

        bus.addListener(ClientSetup::tugarinLayers);

        bus.addListener(ClientSetup::setup);

        bus.addListener(ClientSetup::morParticles);

        bus.addListener(ClientSetup::renderers);

        bus.addListener(ClientSetup::screens);

        bus.addListener(ClientSetup::extensions);

        bus.addListener(ClientSetup::keys);

        bus.addListener(ClientSetup::modelLayers);

        bus.addListener(ClientSetup::layers);

    }

    @SubscribeEvent

    public static void navigationKeys(net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent event) {

        org.slavicmyths.navigation.client.NavigationClient.keys(event);

    }

    @SubscribeEvent public static void tugarinModels(net.neoforged.neoforge.client.event.ModelEvent.RegisterAdditional event){TugarinPairClient.registerModels(event);FolkInstrumentRender.registerModels(event);AcademyWornWeapons.registerModels(event);}

    @SubscribeEvent public static void tugarinBake(net.neoforged.neoforge.client.event.ModelEvent.ModifyBakingResult event){TugarinPairClient.bake(event);}

    @SubscribeEvent public static void tugarinLayers(EntityRenderersEvent.AddLayers event){TugarinPairClient.layers(event);AcademyWornWeapons.layers(event);}

    @SubscribeEvent

    public static void setup(FMLClientSetupEvent event) {

        net.neoforged.neoforge.client.gui.IConfigScreenFactory factory=(container,parent)->new ClassSettingsScreen(parent);

        net.neoforged.fml.ModList.get().getModContainerById(SlavicMyths.MOD_ID).orElseThrow().registerExtensionPoint(net.neoforged.neoforge.client.gui.IConfigScreenFactory.class,factory);

        event.enqueueWork(() -> {

            MorJadeCompat.install();

            FieldBowClient.properties();FinistClient.properties();
            SteppeWeaponClient.properties();
            AcademyArmorClient.properties();
            BadlandsWeaponClient.properties();
            for(var item:new net.minecraft.world.item.Item[]{ModItems.WINTER_HUNT_BOW.get(),ModItems.ICE_CROSSBOW.get(),ModItems.MIRAGE_BOW.get()}){
                net.minecraft.client.renderer.item.ItemProperties.register(item,net.minecraft.resources.ResourceLocation.withDefaultNamespace("pulling"),(stack,level,entity,seed)->entity!=null&&entity.isUsingItem()&&entity.getUseItem()==stack&&(!(item instanceof net.minecraft.world.item.CrossbowItem)||!net.minecraft.world.item.CrossbowItem.isCharged(stack))?1:0);
                net.minecraft.client.renderer.item.ItemProperties.register(item,net.minecraft.resources.ResourceLocation.withDefaultNamespace("pull"),(stack,level,entity,seed)->entity==null||!entity.isUsingItem()||entity.getUseItem()!=stack||item instanceof net.minecraft.world.item.CrossbowItem&&net.minecraft.world.item.CrossbowItem.isCharged(stack)?0:net.minecraft.util.Mth.clamp((stack.getUseDuration(entity)-entity.getUseItemRemainingTicks())/(float)(item instanceof net.minecraft.world.item.CrossbowItem?Math.max(1,net.minecraft.world.item.CrossbowItem.getChargeDuration(stack,entity)):20),0,1));
            }
            net.minecraft.client.renderer.item.ItemProperties.register(ModItems.ICE_CROSSBOW.get(),net.minecraft.resources.ResourceLocation.withDefaultNamespace("charged"),(stack,level,entity,seed)->net.minecraft.world.item.CrossbowItem.isCharged(stack)?1:0);

            net.minecraft.client.renderer.item.ItemProperties.register(ModItems.ICE_CROSSBOW.get(),net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths","winter_charged"),(stack,level,entity,seed)->org.slavicmyths.content.weapons.winter.WinterRanged.charged(stack)?1:0);
            net.minecraft.client.renderer.item.ItemProperties.register(ModItems.ICE_QUEEN_SPEAR_STAFF.get(),net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths","staff_mode"),(stack,level,entity,seed)->org.slavicmyths.content.weapons.winter.WinterLegendItem.staffMode(stack)?1:0);
            org.slavicmyths.ships.client.RaftClient.itemProperties();

            net.minecraft.client.renderer.Sheets.addWoodType(org.slavicmyths.garden.Gardens.APPLE_TYPE);

            for(String berry:org.slavicmyths.garden.Gardens.BERRIES)ItemBlockRenderTypes.setRenderLayer(org.slavicmyths.garden.Gardens.block(berry+"_bush"),RenderType.cutout());

            for(String name:new String[]{"apple_leaves","apple_sapling","apple_door","apple_trapdoor"})ItemBlockRenderTypes.setRenderLayer(org.slavicmyths.garden.Gardens.block(name),RenderType.cutoutMipped());

            ItemBlockRenderTypes.setRenderLayer(ModBlocks.YAGA_DRIED_HERBS.get(),RenderType.cutout());

            ItemBlockRenderTypes.setRenderLayer(ModBlocks.YAGA_BONE_CHARM.get(),RenderType.cutout());

            for(String kind:new String[]{"door","trapdoor"})ItemBlockRenderTypes.setRenderLayer(org.slavicmyths.kurgan.DarkenedWood.get(kind),RenderType.cutout());

            ItemBlockRenderTypes.setRenderLayer(ModBlocks.REED.get(),RenderType.cutout());

            ItemBlockRenderTypes.setRenderLayer(ModBlocks.WATER_GRASS.get(),RenderType.cutout());

            ItemBlockRenderTypes.setRenderLayer(ModBlocks.WHITE_LILY.get(),RenderType.cutout());

            net.minecraft.client.Minecraft.getInstance().getBlockColors().register((state,world,pos,tint)->state.getBlock()==ModBlocks.RASPBERRY_BUSH.get()?0x668d41:0x355b43,ModBlocks.RASPBERRY_BUSH.get(),ModBlocks.BLUEBERRY_BUSH.get());

            ItemBlockRenderTypes.setRenderLayer(ModBlocks.RASPBERRY_BUSH.get(),RenderType.cutout());

            ItemBlockRenderTypes.setRenderLayer(ModBlocks.BLUEBERRY_BUSH.get(),RenderType.cutout());

            for (net.minecraft.world.item.Item shield : new net.minecraft.world.item.Item[] {

                    org.slavicmyths.registry.ModItems.RETAINER_SHIELD.get(),

                    org.slavicmyths.registry.ModItems.PERUNITE_SHIELD.get(),

                    org.slavicmyths.content.armor.unique.UniqueEquipment.WARD_SHIELD.get(),org.slavicmyths.rewards.RewardContent.item("gift_ilya_shield"), ModItems.BASILISK_MIRROR_SHIELD.get() }) {

                net.minecraft.client.renderer.item.ItemProperties.register(shield, net.minecraft.resources.ResourceLocation.parse("blocking"),

                        (stack, world, entity, seed) -> entity != null && entity.isUsingItem()

                                && entity.getUseItem() == stack ? 1.0F : 0.0F);

            }

            org.slavicmyths.farming.Farming.crops().forEach(crop -> ItemBlockRenderTypes.setRenderLayer(crop, RenderType.cutout()));

            ItemBlockRenderTypes.setRenderLayer(ModBlocks.FLAX.get(), RenderType.cutout());

            ItemBlockRenderTypes.setRenderLayer(ModBlocks.WORMWOOD.get(), RenderType.cutout());

            ItemBlockRenderTypes.setRenderLayer(ModBlocks.ST_JOHNS_WORT.get(), RenderType.cutout());

            ItemBlockRenderTypes.setRenderLayer(ModBlocks.NETTLE.get(), RenderType.cutout());

            ItemBlockRenderTypes.setRenderLayer(ModBlocks.FIREWEED.get(), RenderType.cutout());

            ItemBlockRenderTypes.setRenderLayer(ModBlocks.JUNIPER_BERRIES.get(), RenderType.cutout());

            ItemBlockRenderTypes.setRenderLayer(ModBlocks.RITUAL_CANDLE.get(), RenderType.cutout());

        });

    }

    @SubscribeEvent public static void morParticles(net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent event){event.registerSpriteSet(org.slavicmyths.mor.MorContent.SPARK.get(),s->MorParticle.provider(s,false));event.registerSpriteSet(org.slavicmyths.mor.MorContent.ASH.get(),s->MorParticle.provider(s,true));}

    @SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers event){
        org.slavicmyths.client.HelmsmanRenderer.register(event);
        event.registerEntityRenderer(org.slavicmyths.marine.cursedship.crew.CursedCrewContent.DROWNED.get(), net.minecraft.client.renderer.entity.DrownedRenderer::new);
        event.registerEntityRenderer(org.slavicmyths.marine.cursedship.crew.CursedCrewContent.SKELETON.get(), DrownedSkeletonRenderer::new);
        event.registerEntityRenderer(org.slavicmyths.marine.forbiddencity.MorCityContent.DROWNED.get(), MorCityGuardRenderers.DrownedGuard::new);
        event.registerEntityRenderer(org.slavicmyths.marine.forbiddencity.MorCityContent.SKELETON.get(), MorCityGuardRenderers.SkeletonGuard::new);

        event.registerEntityRenderer(ModEntities.POSAD_RESIDENT.get(), PosadResidentRenderer::new);

        SistersClientBindings.registerFirst(event);
        event.registerEntityRenderer(org.slavicmyths.posad.boss.ShackledSickleContent.PROJECTILE.get(), ShackledSickleRenderer::new);
        SistersClientBindings.registerRemaining(event);

        MorovoyRavenClientBindings.renderers(event);

        NetherEncounterClientBindings.renderers(event);

        event.registerEntityRenderer(org.slavicmyths.content.runes.RuneVisual.TYPE.get(),RuneVisualRenderer::new);

        org.slavicmyths.client.HusbandryRenderer.register(event);

        event.registerBlockEntityRenderer(org.slavicmyths.storage.Household.TYPE.get(),StorageDisplay::new);
        event.registerBlockEntityRenderer(org.slavicmyths.systems.storage.ImprovedStorage.TILE.get(),
                org.slavicmyths.client.screens.storage.ImprovedStorageRenderer::new);

        event.registerBlockEntityRenderer(org.slavicmyths.brewing.Brewing.TYPE.get(),BrewDisplay::new);

        event.registerBlockEntityRenderer(org.slavicmyths.kitchen.KitchenII.TABLE.get(),KitchenDisplay.Table::new);

        event.registerBlockEntityRenderer(org.slavicmyths.kitchen.KitchenII.TILE.get(),KitchenDisplay.Kitchen::new);

        event.registerEntityRenderer(org.slavicmyths.textile.Textiles.CARCASS.get(),CarcassRenderer::new);

        event.registerBlockEntityRenderer(org.slavicmyths.textile.Textiles.STATION.get(),SpinningWheelRenderer::new);

        KurganClientBindings.renderers(event);

        event.registerEntityRenderer(ModEntities.NIGHTINGALE.get(),NightingaleRenderer::new);

        event.registerEntityRenderer(ModEntities.ELDER_VODYANOY.get(),ElderVodyanoyRenderer::new);

        BanditClientBindings.renderers(event);

        event.registerEntityRenderer(ModEntities.THROWN_NET.get(),m->new net.minecraft.client.renderer.entity.ThrownItemRenderer<>(m));

        event.registerEntityRenderer(ModEntities.WEAPON_PROJECTILE.get(),WeaponProjectileRenderer::new);

        event.registerEntityRenderer(org.slavicmyths.marine.forbiddencity.MorCityContent.LORD.get(), AbyssLordRenderer::new);
        WaterCreatureClientBindings.renderers(event);

        event.registerEntityRenderer(ModEntities.FLYING_BROOM.get(),FlightRenderer::new);

        event.registerEntityRenderer(ModEntities.FLYING_MORTAR.get(),FlightRenderer::new);

        SpiritClientBindings.renderers(event);

        HuntClientBindings.renderers(event);

        event.registerEntityRenderer(ModEntities.GREY_WOLF.get(),GreyWolfRenderer::new);

        event.registerEntityRenderer(ModEntities.FINIST_ARROW.get(),FinistArrowRenderer::new);

        WildlifeClientBindings.renderers(event);

        SavannaClientBindings.renderers(event);
        BadlandsClientBindings.renderers(event);
        SavannaClientBindings.eagle(event);
        WildlifeClientBindings.remaining(event);

        event.registerEntityRenderer(ModEntities.BABA_YAGA.get(),BabaYagaRenderer::new);

        event.registerBlockEntityRenderer(org.slavicmyths.registry.ModTiles.BURIAL_COFFIN.get(),BurialCoffinRenderer::new);

        event.registerBlockEntityRenderer(org.slavicmyths.garden.Gardens.SIGN.get(),net.minecraft.client.renderer.blockentity.SignRenderer::new);

        event.registerBlockEntityRenderer(org.slavicmyths.garden.Gardens.HANGING_SIGN.get(),net.minecraft.client.renderer.blockentity.HangingSignRenderer::new);

    }

    @SubscribeEvent public static void screens(net.neoforged.neoforge.client.event.RegisterMenuScreensEvent event){

        event.register(org.slavicmyths.military.MilitaryMenu.TYPE.get(),MilitaryScreen::new);

        event.register(org.slavicmyths.village.SettlementMenu.TYPE.get(),SettlementScreen::new);

        event.register(org.slavicmyths.storage.SackMenu.TYPE.get(),SackScreen::new);
        event.register(org.slavicmyths.systems.storage.ImprovedStorage.MENU.get(),
                org.slavicmyths.client.screens.storage.ImprovedStorageScreen::new);
        event.register(org.slavicmyths.ships.ShipyardMenu.TYPE.get(),org.slavicmyths.ships.client.ShipyardScreen::new);

            event.<org.slavicmyths.rpg.RpgMenu,net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<org.slavicmyths.rpg.RpgMenu>>register(org.slavicmyths.rpg.RpgMenu.TYPE.get(),(menu,inventory,title)->menu.anvil?new RuneAnvilScreen(menu,inventory,title):new RpgScreen(menu,inventory,title));

            event.register(org.slavicmyths.yaga.YagaMenu.TYPE.get(),YagaScreen::new);
            event.register(org.slavicmyths.content.accessories.ExchangeAccessoryMenu.TYPE.get(),ExchangeAccessoryScreen::new);

            event.register(org.slavicmyths.hunt.PouchMenu.TYPE.get(),PouchScreen::new);

            event.register(org.slavicmyths.kurgan.BurialCoffinMenu.TYPE.get(),BurialCoffinScreen::new);

            event.register(org.slavicmyths.armorer.ArmorerMenu.TYPE.get(),ArmorerScreen::new);

            event.register(org.slavicmyths.kitchen.KitchenMenu.TYPE.get(),KitchenScreen::new);
            event.register(org.slavicmyths.woodcarving.WoodcarvingMenu.TYPE.get(),WoodcarvingScreen::new);

            event.register(org.slavicmyths.brewing.VatMenu.TYPE.get(),VatScreen::new);

    }

    @SubscribeEvent public static void extensions(net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent e){e.registerItem(new RewardArmor(0),org.slavicmyths.rewards.RewardContent.item("trophy_idol_chest"));e.registerItem(new RewardArmor(1),org.slavicmyths.rewards.RewardContent.item("trophy_marinka_cloak"));e.registerItem(new RewardArmor(2),org.slavicmyths.rewards.RewardContent.item("trophy_kartaus_mantle"));e.registerItem(new PeruniteArmor(),org.slavicmyths.registry.ModItems.PERUNITE_HELMET.get(),org.slavicmyths.registry.ModItems.PERUNITE_CHESTPLATE.get(),org.slavicmyths.registry.ModItems.PERUNITE_LEGGINGS.get(),org.slavicmyths.registry.ModItems.PERUNITE_BOOTS.get());}

    private ClientSetup() { }

    @SubscribeEvent public static void keys(net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent e){e.register(WolfStoryClient.RING);RpgClient.keys(e);FlightClient.keys(e);}

    @SubscribeEvent public static void modelLayers(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions event) {

        SistersClientBindings.layers(event);

    }

    @SubscribeEvent public static void layers(net.neoforged.neoforge.client.event.EntityRenderersEvent.AddLayers e){FolkEquipmentLayer.layers(e);BasiliskStoneLayer.layers(e);TextileClient.layers(e);FlightClient.renderers(e.getContext());GusliClient.renderers(e.getContext());}

}
