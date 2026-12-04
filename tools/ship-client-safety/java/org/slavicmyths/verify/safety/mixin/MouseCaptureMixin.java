package org.slavicmyths.verify.safety.mixin;

import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseCaptureMixin {
    @Inject(method = "grabMouse", at = @At("HEAD"), cancellable = true)
    private void shipQaKeepDesktopCursor(CallbackInfo callback) {
        if (Boolean.getBoolean("shipqa.isolated") && Boolean.getBoolean("shipqa.visible")) {
            System.out.println("SHIP_QA_CURSOR_CAPTURE_BLOCKED");
            callback.cancel();
        }
    }
}
