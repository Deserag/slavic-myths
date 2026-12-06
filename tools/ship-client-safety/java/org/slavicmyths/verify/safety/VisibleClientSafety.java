package org.slavicmyths.verify.safety;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.minecraft.client.Minecraft;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.lwjgl.glfw.GLFW;

/** Development source set only; never included in the shipped mod. */
@Mod(value = "ship_client_safety", dist = Dist.CLIENT)
@EventBusSubscriber(modid = "ship_client_safety", value = Dist.CLIENT)
public final class VisibleClientSafety {
    private static boolean reported;
    public VisibleClientSafety() {
        System.out.println("SHIP_QA_VISIBLE_INPUT_SAFETY_LOADED");
    }
    @SubscribeEvent
    public static void verifyWindow(ClientTickEvent.Post event) {
        if (!Boolean.getBoolean("shipqa.isolated") || !Boolean.getBoolean("shipqa.visible")) return;
        var client = Minecraft.getInstance();
        if (client.mouseHandler.isMouseGrabbed()) {
            client.mouseHandler.releaseMouse();
            throw new IllegalStateException("Visible QA must never capture the desktop cursor");
        }
        if (!reported) {
            if (GLFW.glfwGetWindowAttrib(client.getWindow().getWindow(), GLFW.GLFW_VISIBLE) == 0)
                throw new IllegalStateException("Visible QA window is hidden");
            System.out.println("SHIP_QA_VISIBLE_WINDOW cursorGrabbed=false visible=true");
            reported = true;
        }
    }
}
