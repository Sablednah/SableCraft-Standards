package com.sablednah.standards.mixin.fabric;

import com.sablednah.standards.platform.FabricHooks;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * FABRIC 1.21.1 ONLY, CLIENT: NeoForge's {@code ScreenEvent.MouseDragged.Pre} for a container
 * screen. Fabric's screen API gained a drag event in 1.21.9; on 1.21.1 there is none, and a panel's
 * scrollbar is dragged on the inventory. Taking the drag returns true, as a cancelled event does.
 */
@Mixin(AbstractContainerScreen.class)
public abstract class ContainerDragMixin {

    @Inject(method = "mouseDragged", at = @At("HEAD"), cancellable = true)
    private void standards$drag(double mouseX, double mouseY, int button, double dragX,
            double dragY, CallbackInfoReturnable<Boolean> cir) {
        if (FabricHooks.containerDrag.drag(this, mouseX, mouseY, button, dragX, dragY)) {
            cir.setReturnValue(true);
        }
    }
}
