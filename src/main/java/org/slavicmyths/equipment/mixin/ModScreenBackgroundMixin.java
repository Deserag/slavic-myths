package org.slavicmyths.equipment.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Native Screen.render may draw darkness/blur after custom content.
 * Only our screens own their backgrounds; leave vanilla and other mods untouched. */
@Mixin(Screen.class)
public abstract class ModScreenBackgroundMixin {
    @Inject(method="renderBackground",at=@At("HEAD"),cancellable=true)
    private void slavicmyths$skipDefaultBackground(GuiGraphics graphics,int mouseX,int mouseY,float partial,CallbackInfo ci){
        if(getClass().getName().startsWith("org.slavicmyths."))ci.cancel();
    }
}
