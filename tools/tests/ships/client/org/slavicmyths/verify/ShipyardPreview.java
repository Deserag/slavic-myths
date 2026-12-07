package org.slavicmyths.verify;

import java.nio.file.Files;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.slavicmyths.ships.*;

/** Resource preview in a disposable generated world. No desktop input. */
@EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT)
public final class ShipyardPreview {
    private static int ticks,sailWorldTicks,engineClass=-1,engineTicks;
    private static volatile boolean engineReady,shutdownSaveReady;
    private static int shutdownAt=-1;
    private static boolean shutdownSaveRequested;
    private static final boolean PATTERNS=Boolean.getBoolean("shipyard.patternPreview");
    private static final boolean SAIL=Boolean.getBoolean("shipyard.sailPreview");
    private static final boolean WOOD=Boolean.getBoolean("shipyard.woodPreview");
    private static volatile boolean ready,sailWorldReady;
    private static BlockPos table;
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        try { runTick(); } catch (Throwable failure) {
            failure.printStackTrace();
            try { Files.writeString(Minecraft.getInstance().gameDirectory.toPath().resolve("shipyard-preview-result.txt"),"FAIL tick "+ticks+": "+failure); }
            catch (Exception writing) { failure.addSuppressed(writing); }
            Minecraft.getInstance().stop();
        }
    }
    private static void runTick() {
        if(!Boolean.getBoolean("shipyard.preview")) return;
        var mc=Minecraft.getInstance();var server=mc.getSingleplayerServer();
        if(mc.player==null || server==null || mc.level==null) return;
        if(ticks++==0) {
            var id=mc.player.getUUID();
            server.execute(()->{
                var p=server.getPlayerList().getPlayer(id);var level=p.serverLevel();
                table=new BlockPos(1024,120,1024);
                for(int x=-8;x<=8;x++) for(int z=-8;z<=8;z++) {
                    level.setBlock(table.offset(x,-1,z),Blocks.SPRUCE_PLANKS.defaultBlockState(),3);
                    for(int y=0;y<8;y++)level.setBlock(table.offset(x,y,z),Blocks.AIR.defaultBlockState(),3);
                }
                level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
                level.setBlock(table,RaftContent.SHIPYARD_BENCH.get().defaultBlockState(),3);
                p.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
                p.getAbilities().flying=false;p.onUpdateAbilities();p.getInventory().clearContent();p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
                p.teleportTo(table.getX()-1.6D,table.getY(),table.getZ()-2D);
                p.setYRot(-40F);p.setXRot(17F);
                p.connection.teleport(p.getX(),p.getY(),p.getZ(),-40F,17F);
                p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,net.minecraft.world.item.ItemStack.EMPTY);
                ready=true;
            });
        }
        if(!ready)return;
        if(shutdownAt>=0){
            // Let the generation requested by the last long-distance fixture
            // teleport settle while the integrated server is still ticking.
            if(ticks>=shutdownAt&&!shutdownSaveRequested){
                shutdownSaveRequested=true;
                server.execute(()->{server.saveEverything(true,false,true);System.out.println("SHIPYARD_PREVIEW_SAVE_COMPLETE");shutdownSaveReady=true;});
            }
            if(shutdownSaveReady)mc.stop();
            return;
        }
        mc.options.hideGui=ticks<120;
        if(ticks<120){mc.player.setYRot(-40F);mc.player.setXRot(17F);}
        if(ticks==90) mc.gui.getChat().clearMessages(true);
        if(ticks==100) Screenshot.grab(mc.gameDirectory,"shipyard-block.png",mc.getMainRenderTarget(),c->{});
        if(ticks==125) {
            var id=mc.player.getUUID();
            server.execute(()->{
                var p=server.getPlayerList().getPlayer(id);
                p.openMenu(new SimpleMenuProvider((i,inv,viewer)->new ShipyardMenu(i,inv,table),Component.literal("Верстак корабела")),buf->buf.writeBlockPos(table));
                if(SAIL){
                    var registry=p.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.BANNER_PATTERN);
                    var banner=new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BLUE_BANNER);
                    banner.set(net.minecraft.core.component.DataComponents.BANNER_PATTERNS,new net.minecraft.world.level.block.entity.BannerPatternLayers.Builder()
                        .add(registry.getHolderOrThrow(net.minecraft.world.level.block.entity.BannerPatterns.CREEPER),net.minecraft.world.item.DyeColor.YELLOW)
                        .add(registry.getHolderOrThrow(net.minecraft.world.level.block.entity.BannerPatterns.STRIPE_BOTTOM),net.minecraft.world.item.DyeColor.WHITE).build());
                    p.containerMenu.getSlot(1).set(banner);p.containerMenu.broadcastChanges();
                }
            });
        }
        if(ticks==150 && mc.screen instanceof org.slavicmyths.ships.client.ShipyardScreen screen)
            press(screen,"Торговый струг II");
        if(ticks==180) Screenshot.grab(mc.gameDirectory,"shipyard-screen.png",mc.getMainRenderTarget(),c->{});
        if(ticks==190 && mc.screen instanceof org.slavicmyths.ships.client.ShipyardScreen screen)
            press(screen,"Построить");
        if(ticks==200 && mc.screen instanceof org.slavicmyths.ships.client.ShipyardScreen screen) {
            System.out.println("SHIPYARD_PREVIEW_CLIENT_RESULT " + screen.getMenu().inspected());
            var id=mc.player.getUUID();
            server.execute(()->{
                var p=server.getPlayerList().getPlayer(id);
                System.out.println("SHIPYARD_PREVIEW_SERVER_RESULT " + p.containerMenu.getClass().getName()
                    + " " + (p.containerMenu instanceof ShipyardMenu m?m.inspected():"wrong menu"));
            });
        }
        if(ticks==210 && mc.screen instanceof org.slavicmyths.ships.client.ShipyardScreen screen)
            press(screen,WOOD||SAIL?"Оформление":"Корабль");
        if(SAIL&&ticks==225&&mc.screen instanceof org.slavicmyths.ships.client.ShipyardScreen screen){
            press(screen,"Паруса");
            press(screen,net.minecraft.world.item.Items.BLUE_DYE.getDescription().getString());
            press(screen,"Прямой");press(screen,"Размер: текущий");press(screen,"Размер: 1");if(!PATTERNS)press(screen,"Узор со знамени");
        }
        if(PATTERNS&&ticks==235&&mc.screen instanceof org.slavicmyths.ships.client.ShipyardScreen screen){
            press(screen,"Рисунки и слои");press(screen,"Славянские");
            // Locate a named motif using catalogue pagination through native buttons.
            findPattern(screen,"Солнце");press(screen,net.minecraft.world.item.Items.RED_DYE.getDescription().getString());press(screen,"+");
            press(screen,"Славянские");findPattern(screen,"Луна");press(screen,net.minecraft.world.item.Items.YELLOW_DYE.getDescription().getString());
            for(int i=0;i<5;i++)press(screen,"+");
        }
        if(PATTERNS&&ticks==263&&mc.screen instanceof org.slavicmyths.ships.client.ShipyardScreen screen)press(screen,"Предпросмотр");
        if(PATTERNS&&ticks==267)Screenshot.grab(mc.gameDirectory,"shipyard-pattern-preview.png",mc.getMainRenderTarget(),c->{});
        if(SAIL&&ticks==260)Screenshot.grab(mc.gameDirectory,"shipyard-sails.png",mc.getMainRenderTarget(),c->{});
        if(SAIL&&ticks==270&&mc.screen instanceof org.slavicmyths.ships.client.ShipyardScreen screen)press(screen,"Применить");
        if(SAIL&&ticks==310){
            boolean passed=false;
            if(mc.screen instanceof org.slavicmyths.ships.client.ShipyardScreen screen){
                var c=ShipyardModular.configuration(screen.getMenu().inspected());
                passed=c!=null&&c.sails().color()==net.minecraft.world.item.DyeColor.BLUE.getId()&&c.sails().type()==0&&c.hullRevision()==5&&c.sails().marks().size()==(PATTERNS?6:2)&&c.sailTiers().get(0)==2;
            }
            try{Files.writeString(mc.gameDirectory.toPath().resolve("shipyard-preview-result.txt"),passed?PATTERNS?"PASS six custom catalogue layers applied by server and rendered on tier-II rig":"PASS colored two-storey tier-II rig with vanilla banner layers applied by server":"FAIL sail refit");}
            catch(Exception e){throw new IllegalStateException(e);}
            if(!passed){mc.stop();return;}
            var id=mc.player.getUUID();
            server.execute(()->{
                var p=server.getPlayerList().getPlayer(id);var level=p.serverLevel();var menu=(ShipyardMenu)p.containerMenu;
                var item=menu.inspected().copy();var config=ShipyardModular.configuration(item);p.closeContainer();
                var anchor=table.offset(36,0,36);
                // This entire world is the disposable fixture. Older probe
                // versions created untagged actors here; remove those too so
                // two animated cloth surfaces cannot overlap in the screenshot.
                for(var old:level.getEntitiesOfClass(FirstShipEntity.class,new net.minecraft.world.phys.AABB(anchor).inflate(24,40,24))){
                    var savedLook=old.modularConfiguration();
                    if(PATTERNS&&old.getTags().contains("shipyard_preview_sail")&&savedLook!=null
                        &&savedLook.sails().marks().size()==6&&savedLook.sails().marks().get(0).id().equals("slavicmyths:sail_sun"))
                        System.out.println("SHIP_SAIL_RESTART_PASS existing custom layers=6");
                    old.discard();
                }
                for(int x=-18;x<=18;x++)for(int z=-18;z<=18;z++){
                    level.setBlock(anchor.offset(x,0,z),Blocks.WATER.defaultBlockState(),2);level.setBlock(anchor.offset(x,-1,z),Blocks.WATER.defaultBlockState(),2);
                    for(int y=1;y<=30;y++)level.setBlock(anchor.offset(x,y,z),Blocks.AIR.defaultBlockState(),2);
                }
                if(config==null||!ShipModularBlockHull.place(level,anchor,0,config,new net.minecraft.nbt.ListTag()))return;
                var actor=RaftContent.FIRST_SHIP.get().create(level);if(actor==null||!actor.loadPacked(item))return;
                actor.initializeNativeHull(anchor,0);actor.addTag("shipyard_preview_sail");level.addFreshEntity(actor);
                p.teleportTo(anchor.getX()+20D,anchor.getY()+10D,anchor.getZ()+24D);
                p.getAbilities().flying=true;p.onUpdateAbilities();
                p.connection.teleport(p.getX(),p.getY(),p.getZ(),140F,-4F);sailWorldReady=true;
            });
        }
        if(SAIL&&ticks>320){mc.options.hideGui=true;if(engineClass<0){mc.player.setYRot(140F);mc.player.setXRot(-4F);}}
        if(SAIL&&sailWorldReady&&ticks>320)sailWorldTicks++;
        if(SAIL&&sailWorldTicks==45)Screenshot.grab(mc.gameDirectory,"ship-sails-world.png",mc.getMainRenderTarget(),c->{});
        if(PATTERNS&&sailWorldTicks==75){
            try{Files.writeString(mc.gameDirectory.toPath().resolve("shipyard-preview-result.txt"),"RUNNING engine-room captures after successful layer confirmation");}catch(Exception e){throw new IllegalStateException(e);}
            engineClass=0;setupEngine(mc,server,engineClass);
        }
        if(PATTERNS&&engineReady){
            engineTicks++;
            if(engineTicks==25)Screenshot.grab(mc.gameDirectory,"ship-engine-"+ShipSectionPlan.ShipClass.values()[engineClass]+".png",mc.getMainRenderTarget(),c->{});
            if(engineTicks==45){engineReady=false;engineTicks=0;if(++engineClass<4)setupEngine(mc,server,engineClass);else{
                try{Files.writeString(mc.gameDirectory.toPath().resolve("shipyard-preview-result.txt"),"PASS six custom catalogue layers applied by server; four below-deck engine rooms captured, III/IV include hopper and fuel chest");}catch(Exception e){throw new IllegalStateException(e);}shutdownAt=ticks+200;}}
        }
        if(SAIL&&(!PATTERNS&&sailWorldTicks==75||ticks==1200)){
            if(!sailWorldReady)try{Files.writeString(mc.gameDirectory.toPath().resolve("shipyard-preview-result.txt"),"FAIL decorated world ship placement");}catch(Exception e){throw new IllegalStateException(e);}
            mc.stop();
        }
        if(WOOD&&ticks==230&&mc.screen instanceof org.slavicmyths.ships.client.ShipyardScreen screen){
            int page=ShipWoodTypes.available().indexOf("slavicmyths:linden_planks")/8;
            for(int i=0;i<page;i++)press(screen,"›");
            press(screen,ShipWoodTypes.label("slavicmyths:linden_planks"));
        }
        if(WOOD&&ticks==260)Screenshot.grab(mc.gameDirectory,"shipyard-wood.png",mc.getMainRenderTarget(),c->{});
        if(WOOD&&ticks==270&&mc.screen instanceof org.slavicmyths.ships.client.ShipyardScreen screen)press(screen,"Применить");
        if(WOOD&&ticks==310){
            boolean passed=mc.screen instanceof org.slavicmyths.ships.client.ShipyardScreen screen
                &&ShipyardModular.configuration(screen.getMenu().inspected())!=null
                &&ShipyardModular.configuration(screen.getMenu().inspected()).wood().equals("slavicmyths:linden_planks");
            try{Files.writeString(mc.gameDirectory.toPath().resolve("shipyard-preview-result.txt"),passed?"PASS actual wood catalogue, linden preview and server-applied refit":"FAIL wood refit");}
            catch(Exception e){throw new IllegalStateException(e);}mc.stop();
        }
        if(!WOOD&&!SAIL&&ticks==230) Screenshot.grab(mc.gameDirectory,"shipyard-screen-raft.png",mc.getMainRenderTarget(),c->{});
        if(!WOOD&&!SAIL&&ticks==240) {
            try{Files.writeString(mc.gameDirectory.toPath().resolve("shipyard-preview-result.txt"),
                mc.screen instanceof org.slavicmyths.ships.client.ShipyardScreen screen
                    && ShipyardModular.configuration(screen.getMenu().inspected()) != null
                    && ShipyardModular.configuration(screen.getMenu().inspected()).shipClass() == ShipSectionPlan.ShipClass.MEDIUM
                    && screen.children().stream().anyMatch(c->c instanceof net.minecraft.client.gui.components.Button b && b.getMessage().getString().equals("Плот"))
                    ? "PASS actual block, custom catalogue, 3D preview and server-crafted MEDIUM vessel and singular raft selector" : "FAIL preview or craft transaction");}
            catch(Exception e){throw new IllegalStateException(e);}
            mc.stop();
        }
    }
    private static void setupEngine(Minecraft mc,net.minecraft.server.MinecraftServer server,int index){
        var id=mc.player.getUUID();server.execute(()->{
            var p=server.getPlayerList().getPlayer(id);var level=p.serverLevel();var kind=ShipSectionPlan.ShipClass.values()[index];var config=ShipBuildConfiguration.initial(kind);
            net.minecraft.nbt.ListTag cargo=null;BlockPos engine=null;
            int deck=kind==ShipSectionPlan.ShipClass.LARGEST?12:kind==ShipSectionPlan.ShipClass.LARGE?11:(int)FirstShipHull.MAIN_DECK;
            for(int y=1;y<deck&&cargo==null;y++)for(int x=0;x<config.width()/2&&cargo==null;x++)for(int z=-config.length()/2+3;z<config.length()/2-3&&cargo==null;z++){
                var cell=new BlockPos(x,y,z);
                var furnace=ShipModularBlockHull.withAddedMovingCargo(level,config,new net.minecraft.nbt.ListTag(),cell,org.slavicmyths.infernalfurnace.InfernalFurnace.BLOCK.get().defaultBlockState().setValue(net.minecraft.world.level.block.FurnaceBlock.FACING,net.minecraft.core.Direction.SOUTH));if(furnace==null)continue;
                if(kind==ShipSectionPlan.ShipClass.LARGE||kind==ShipSectionPlan.ShipClass.LARGEST){
                    var hopper=ShipModularBlockHull.withAddedMovingCargo(level,config,furnace,cell.above(),Blocks.HOPPER.defaultBlockState());if(hopper==null)continue;
                    cargo=ShipModularBlockHull.withAddedMovingCargo(level,config,hopper,cell.above(2),Blocks.CHEST.defaultBlockState());
                }else cargo=furnace;
                if(cargo!=null)engine=cell;
            }
            if(cargo==null||engine==null)throw new IllegalStateException("No engine room for "+kind);
            var anchor=table.offset(160+160*index,0,36);
            var palette=ShipModularBlockHull.localMotionPalette(config,cargo);
            for(var cell:palette.keySet())level.setBlock(anchor.offset(cell),Blocks.AIR.defaultBlockState(),2);
            int minX=palette.keySet().stream().mapToInt(BlockPos::getX).min().orElseThrow()-3,maxX=palette.keySet().stream().mapToInt(BlockPos::getX).max().orElseThrow()+3;
            int minZ=palette.keySet().stream().mapToInt(BlockPos::getZ).min().orElseThrow()-3,maxZ=palette.keySet().stream().mapToInt(BlockPos::getZ).max().orElseThrow()+3;
            for(int x=minX;x<=maxX;x++)for(int z=minZ;z<=maxZ;z++){
                level.setBlock(anchor.offset(x,0,z),Blocks.WATER.defaultBlockState(),2);level.setBlock(anchor.offset(x,-1,z),Blocks.WATER.defaultBlockState(),2);
            }
            if(!ShipModularBlockHull.place(level,anchor,0,config,cargo))throw new IllegalStateException("Engine room placement failed "+kind);
            var target=anchor.offset(engine);p.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NIGHT_VISION,12000,0,false,false));
            double px=target.getX()+(kind==ShipSectionPlan.ShipClass.SMALL?-1.6:2.6),py=target.getY()+.2,pz=target.getZ()+(kind==ShipSectionPlan.ShipClass.SMALL?1.8:3.5);
            double dx=target.getX()+.5-px,dz=target.getZ()+.5-pz,dy=target.getY()+.7-(py+p.getEyeHeight());
            float yaw=(float)(Math.toDegrees(Math.atan2(dz,dx))-90),pitch=(float)-Math.toDegrees(Math.atan2(dy,Math.hypot(dx,dz)));
            p.teleportTo(px,py,pz);p.connection.teleport(px,py,pz,yaw,pitch);p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            System.out.println("SHIP_ENGINE_PREVIEW "+kind+" furnace="+target+" belowDeck="+(engine.getY()<deck)+" cargo="+cargo.size());engineReady=true;
        });
    }
    private static void findPattern(org.slavicmyths.ships.client.ShipyardScreen screen,String name){
        for(int page=0;page<20;page++){
            var found=screen.children().stream().filter(c->c instanceof net.minecraft.client.gui.components.Button b&&b.getMessage().getString().equals(name)).findFirst();
            if(found.isPresent()){((net.minecraft.client.gui.components.Button)found.get()).onPress();return;}
            // The first next-page control in editor order belongs to the catalogue.
            var button=screen.children().stream().filter(c->c instanceof net.minecraft.client.gui.components.Button b&&b.getMessage().getString().equals("›")&&b.active).map(c->(net.minecraft.client.gui.components.Button)c).findFirst().orElseThrow();
            button.onPress();
        }
        throw new IllegalStateException("Pattern not found: "+name);
    }
    private static void press(org.slavicmyths.ships.client.ShipyardScreen screen,String label) {
        screen.children().stream().filter(c->c instanceof net.minecraft.client.gui.components.Button b
                && b.getMessage().getString().equals(label))
            .map(c->(net.minecraft.client.gui.components.Button)c).findFirst()
            .orElseThrow(()->new IllegalStateException("Missing workshop control: "+label)).onPress();
        System.out.println("SHIPYARD_PREVIEW_PRESS " + label);
    }

}
