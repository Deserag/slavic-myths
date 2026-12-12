package org.slavicmyths.buyan;

import java.nio.file.Files;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.slavicmyths.combat.WeaponInputHandler.Action;
import org.slavicmyths.combat.WeaponInputNetwork;
import org.slavicmyths.content.accessories.marine.MarineAccessories;
import org.slavicmyths.registry.ModItems;
import top.theillusivec4.curios.api.CuriosApi;

/** Native framebuffer capture only. No desktop, mouse, keyboard or existing save access. */
@EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT)
public final class BuyanVisualAuditClient {
    private static boolean opened,configured;
    private static int ticks;
    private static volatile String capture;
    private static long started=System.nanoTime();
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!Boolean.getBoolean("buyan.visualAudit"))return;
        var mc=Minecraft.getInstance();
        if(System.nanoTime()-started>8L*60*1_000_000_000L){mc.stop();return;}
        if(!opened&&mc.screen instanceof TitleScreen){
            opened=true;mc.options.getSoundSourceOptionInstance(SoundSource.MASTER).set(.1D);
            mc.options.guiScale().set(3);
            var rules=new GameRules();rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false,null);
            var settings=new LevelSettings("Buyan visual QA",GameType.SURVIVAL,false,Difficulty.NORMAL,false,rules,WorldDataConfiguration.DEFAULT);
            mc.createWorldOpenFlows().createFreshLevel("buyan-visual-"+UUID.randomUUID(),settings,new WorldOptions(0,false,false),
                registry->registry.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),mc.screen);
            return;
        }
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null)return;
        if(!configured){
            configured=true;var id=mc.player.getUUID();
            mc.getSingleplayerServer().execute(()->{
                var p=mc.getSingleplayerServer().getPlayerList().getPlayer(id);p.setHealth(4);p.getFoodData().setFoodLevel(17);
                p.getInventory().setItem(0,new ItemStack(ModItems.SEVEN_SEAS_STAFF.get()));
                p.getInventory().setItem(1,new ItemStack(MarineAccessories.SEA_LORD_CROWN.get()));
                p.setYRot(0);p.setXRot(0);p.teleportTo(p.getX(),p.getY()+1,p.getZ());
                var head=CuriosApi.getCuriosInventory(p).orElseThrow().getCurios().get("head");head.getStacks().setStackInSlot(0,new ItemStack(MarineAccessories.SEA_LORD_CROWN.get()));
                var zombie=EntityType.HUSK.create(p.serverLevel());zombie.setNoAi(true);zombie.setNoGravity(true);zombie.moveTo(p.position().add(0,0,8));p.serverLevel().addFreshEntity(zombie);
                p.serverLevel().setDayTime(6000);
            });
        }
        ticks++;
        if(ticks==80){mc.player.setYRot(0);mc.player.setXRot(0);mc.gui.getChat().clearMessages(true);mc.setScreen(inventory(mc,ticks==80));}
        if(ticks==110)capture="buyan-01-inventory.png";
        if(ticks==140){mc.setScreen(null);mc.player.setYRot(0);mc.player.setXRot(0);}
        if(ticks==170)capture="buyan-02-staff-hud.png";
        if(ticks==190)action(mc,Action.LEFT_CLICK);
        if(ticks==195)capture="buyan-03-living-water.png";
        if(ticks==220)action(mc,Action.RIGHT_CLICK);
        if(ticks==225)capture="buyan-04-water-prison.png";
        if(ticks==250)action(mc,Action.SHIFT_LEFT_CLICK);
        if(ticks==255)capture="buyan-05-binding-tide.png";
        if(ticks==280)action(mc,Action.SHIFT_RIGHT_CLICK);
        if(ticks==285)capture="buyan-06-blessing.png";
        if(ticks==320){mc.gui.getChat().clearMessages(true);mc.setScreen(inventory(mc,ticks==80));}
        if(ticks==340)capture="buyan-07-inventory-equipped-crown.png";
        if(ticks==420){
            try{Files.writeString(mc.gameDirectory.toPath().resolve("visual-audit-completed.txt"),"Native client rendered seven scenes; images require visual review.\n");}catch(Exception e){throw new RuntimeException(e);}
            mc.stop();
        }
    }
    private static InventoryScreen inventory(Minecraft mc,boolean crown){
        return new InventoryScreen(mc.player){
            @Override public void render(net.minecraft.client.gui.GuiGraphics graphics,int mouseX,int mouseY,float partial){
                super.render(graphics,leftPos+8+(crown?18:0)+8,topPos+142+8,partial);
            }
        };
    }
    private static void action(Minecraft mc,Action action){
        mc.player.connection.send(new ServerboundPlayerCommandPacket(mc.player,action.shifted()?ServerboundPlayerCommandPacket.Action.PRESS_SHIFT_KEY:ServerboundPlayerCommandPacket.Action.RELEASE_SHIFT_KEY));
        PacketDistributor.sendToServer(new WeaponInputNetwork.Input(action.id()));
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post event){
        if(capture==null)return;var mc=Minecraft.getInstance();String name=capture;capture=null;
        Screenshot.grab(mc.gameDirectory,name,mc.getMainRenderTarget(),message->{});
    }
}
