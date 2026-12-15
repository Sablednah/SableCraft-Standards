package com.sablednah.standards.mixin.fabric;

import com.sablednah.standards.platform.FabricHooks;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * FABRIC LINE ONLY, CLIENT: NeoForge's {@code ContainerScreenEvent.Render.Foreground}, which the
 * action bar draws in. It has to be this layer rather than Fabric's {@code afterRender}: the GUI
 * draws in strata and tooltips are deferred to the end of the frame, so anything drawn after the
 * screen's render lands ON TOP of every tooltip (see {@code ActionBar.onRender}). NeoForge fires
 * its event at the end of {@code renderContents}, still inside the translate to the screen's
 * corner, and this injects at the same point: before the one {@code popMatrix} there.
 */
@Mixin(AbstractContainerScreen.class)
public abstract class ContainerForegroundMixin {

    @Inject(method = "extractContents", at = @At(value = "INVOKE",
            target = "Lorg/joml/Matrix3x2fStack;popMatrix()Lorg/joml/Matrix3x2fStack;"))
    private void standards$foreground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partial,
            CallbackInfo ci) {
        FabricHooks.containerForeground.draw(this, graphics, mouseX, mouseY);
    }
}
