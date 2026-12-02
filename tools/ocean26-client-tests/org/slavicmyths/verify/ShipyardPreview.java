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
    private static int ticks;
    private static final boolean WOOD=Boolean.getBoolean("shipyard.woodPreview");
    private static volatile boolean ready;
    private static BlockPos table;
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        if(!Boolean.getBoolean("shipyard.preview")) return;
        var mc=Minecraft.getInstance();var server=mc.getSingleplayerServer();
        if(mc.player==null || server==null || mc.level==null) return;
        if(ticks++==0) {
            var id=mc.player.getUUID();
            server.execute(()->{
                var p=server.getPlayerList().getPlayer(id);var level=p.serverLevel();
                table=new BlockPos(p.getBlockX(),90,p.getBlockZ());
                for(int x=-8;x<=8;x++) for(int z=-8;z<=8;z++) {
                    level.setBlock(table.offset(x,-1,z),Blocks.SPRUCE_PLANKS.defaultBlockState(),3);
                    for(int y=0;y<8;y++)level.setBlock(table.offset(x,y,z),Blocks.AIR.defaultBlockState(),3);
                }
                level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
                level.setBlock(table,RaftContent.SHIPYARD_BENCH.get().defaultBlockState(),3);
                p.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
                p.teleportTo(table.getX()-1.6D,table.getY(),table.getZ()-2D);
                p.setYRot(-40F);p.setXRot(17F);
                p.connection.teleport(p.getX(),p.getY(),p.getZ(),-40F,17F);
                p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,net.minecraft.world.item.ItemStack.EMPTY);
                ready=true;
            });
        }
        if(!ready)return;
        mc.options.hideGui=ticks<120;
        if(ticks<120){mc.player.setYRot(-40F);mc.player.setXRot(17F);}
        if(ticks==90) mc.gui.getChat().clearMessages(true);
        if(ticks==100) Screenshot.grab(mc.gameDirectory,"shipyard-block.png",mc.getMainRenderTarget(),c->{});
        if(ticks==125) {
            var id=mc.player.getUUID();
            server.execute(()->{
                var p=server.getPlayerList().getPlayer(id);
                p.openMenu(new SimpleMenuProvider((i,inv,viewer)->new ShipyardMenu(i,inv,table),Component.literal("Верстак корабела")),buf->buf.writeBlockPos(table));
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
            press(screen,WOOD?"Оформление":"Корабль");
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
        if(!WOOD&&ticks==230) Screenshot.grab(mc.gameDirectory,"shipyard-screen-raft.png",mc.getMainRenderTarget(),c->{});
        if(!WOOD&&ticks==240) {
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
    private static void press(org.slavicmyths.ships.client.ShipyardScreen screen,String label) {
        screen.children().stream().filter(c->c instanceof net.minecraft.client.gui.components.Button b
                && b.getMessage().getString().equals(label))
            .map(c->(net.minecraft.client.gui.components.Button)c).findFirst()
            .orElseThrow(()->new IllegalStateException("Missing workshop control: "+label)).onPress();
        System.out.println("SHIPYARD_PREVIEW_PRESS " + label);
    }

}
