package dev.pages.ahi.oldf3.client.mixin;

import dev.pages.ahi.oldf3.client.debug.ClassicDebugRenderer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.debug.DebugColumn;
import net.minecraft.client.gui.components.debug.DebugGroupContents;
import net.minecraft.client.renderer.Rect2i;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Suppresses vanilla's grouped text rendering during classic frames. */
@Mixin(DebugGroupContents.class)
public abstract class DebugGroupContentsMixin {
    @Inject(method = "extract", at = @At("HEAD"), cancellable = true)
    private void oldf3$skipGroupedRendering(
            GuiGraphicsExtractor graphics,
            int y,
            Font font,
            DebugColumn.Side side,
            int width,
            CallbackInfoReturnable<Rect2i> cir
    ) {
        if (ClassicDebugRenderer.isFrameActive()) {
            // DebugColumn still expects a rectangle for bookkeeping.
            cir.setReturnValue(new Rect2i(0, y, 0, 0));
        }
    }
}
