package org.slavicmyths.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import com.mojang.logging.LogUtils;

/** Opt-in CI probe only. No gameplay, resource reload or shutdown behavior. */
@EventBusSubscriber(modid = "slavicmyths", value = Dist.CLIENT)
public final class CiClientLaunchProbe {
    private static final boolean ENABLED = "1".equals(System.getenv("SLAVICMYTHS_CI_CLIENT_SMOKE"));
    private static int stableTicks;
    private static boolean reported;

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        if (!ENABLED || reported) return;
        Minecraft mc = Minecraft.getInstance();
        if (!(mc.screen instanceof TitleScreen) || mc.getOverlay() != null || mc.level != null) {
            stableTicks = 0;
            return;
        }
        if (++stableTicks >= 100) {
            reported = true;
            LogUtils.getLogger().info("SLAVICMYTHS_CI_CLIENT_READY title_screen_stable_ticks=100");
        }
    }

    private CiClientLaunchProbe() {}
}
