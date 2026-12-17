package org.slavicmyths.verify;
import java.nio.file.*;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.slavicmyths.content.runes.RuneCraftRecipe;
import org.slavicmyths.kitchen.KitchenRecipe;

@EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT)
public final class CompatClientQa {
    private static int ticks;
    private static boolean done;
    @SubscribeEvent public static void tick(ClientTickEvent.Post e)throws Exception{
        String root=System.getProperty("slavicmyths.compatqa");if(root==null||done)return;
        var mc=Minecraft.getInstance();var dir=Path.of(root);
        mc.options.pauseOnLostFocus=false;mc.options.renderDistance().set(2);mc.options.framerateLimit().set(20);
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()!=null)return;
        if(++ticks<100)return;
        boolean expected=Boolean.parseBoolean(System.getProperty("slavicmyths.compatqa.jei"));
        boolean loaded=ModList.get().isLoaded("jei"),curios=ModList.get().isLoaded("curios");
        var manager=mc.level.getRecipeManager();
        int runes=manager.getAllRecipesFor(RuneCraftRecipe.TYPE.get()).size(),kitchen=manager.getAllRecipesFor(KitchenRecipe.TYPE.get()).size();
        if(expected&&!Files.isRegularFile(dir.resolve("jei-receipt.txt"))&&ticks<2400)return;
        boolean plugin=!expected||Files.isRegularFile(dir.resolve("jei-receipt.txt"))&&Files.readString(dir.resolve("jei-receipt.txt")).startsWith("PASS ");
        boolean pass=expected==loaded&&curios&&runes>0&&kitchen>0&&plugin&&BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths","silver_sword"))!=Items.AIR;
        done=true;Files.writeString(dir.resolve("result.txt"),(pass?"PASS":"FAIL")+" expectedJei="+expected+" loadedJei="+loaded+" curios="+curios+" runes="+runes+" kitchen="+kitchen+" plugin="+plugin);
        mc.stop();
    }
}
