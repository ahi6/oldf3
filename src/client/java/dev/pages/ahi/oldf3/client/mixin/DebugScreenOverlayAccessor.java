package dev.pages.ahi.oldf3.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(DebugScreenOverlay.class)
public interface DebugScreenOverlayAccessor {
    @Accessor("minecraft")
    Minecraft oldf3$minecraft();

    @Accessor("font")
    Font oldf3$font();

    @Accessor("renderProfilerChart")
    boolean oldf3$renderProfilerChart();

    @Accessor("renderFpsCharts")
    boolean oldf3$renderFpsCharts();

    @Accessor("renderNetworkCharts")
    boolean oldf3$renderNetworkCharts();

    @Invoker("getLevel")
    Level oldf3$getLevel();

    @Invoker("getClientChunk")
    LevelChunk oldf3$getClientChunk();

    @Invoker("getServerChunk")
    LevelChunk oldf3$getServerChunk();

    @Invoker("showLightmapTexture")
    boolean oldf3$showLightmapTexture();
}
