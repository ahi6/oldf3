package dev.pages.ahi.oldf3.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.pages.ahi.oldf3.client.debug.ClassicDebugRenderer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Replaces the grouped text pass while leaving vanilla charts and caching intact. */
@Mixin(DebugScreenOverlay.class)
public abstract class DebugScreenOverlayMixin {
    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void oldf3$beginClassicFrame(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        ClassicDebugRenderer.beginFrame();
    }

    /** Suppresses vanilla's entry pass via WrapOperation so other mods' wraps (e.g. Sodium) still apply. */
    @WrapOperation(
            method = "extractRenderState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/debug/DebugScreenEntry;display(Lnet/minecraft/client/gui/components/debug/DebugScreenDisplayer;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/chunk/LevelChunk;Lnet/minecraft/world/level/chunk/LevelChunk;)V"
            )
    )
    private void oldf3$skipGroupedEntryDisplay(
            DebugScreenEntry entry,
            DebugScreenDisplayer displayer,
            Level level,
            LevelChunk clientChunk,
            LevelChunk serverChunk,
            Operation<Void> original
    ) {
    }

    /** The second nextStratum call follows vanilla's grouped-column pass. */
    @Inject(
            method = "extractRenderState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;nextStratum()V",
                    ordinal = 1
            )
    )
    private void oldf3$renderClassicText(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        ClassicDebugRenderer.render((DebugScreenOverlayAccessor) (Object) this, graphics);
    }

    /** Keeps the profiler on the same bottom level as the FPS/TPS charts. */
    @Inject(
            method = "extractRenderState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/debugchart/ProfilerPieChart;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;II)V"
            )
    )
    private void oldf3$alignProfilerWithFpsCharts(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        DebugScreenOverlay overlay = (DebugScreenOverlay) (Object) this;
        if (overlay.showFpsCharts()) {
            overlay.getProfilerPieChart().setBottomOffset(10);
        }
    }

    @Inject(method = "extractRenderState", at = @At("RETURN"))
    private void oldf3$endClassicFrame(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        ClassicDebugRenderer.endFrame();
    }
}
