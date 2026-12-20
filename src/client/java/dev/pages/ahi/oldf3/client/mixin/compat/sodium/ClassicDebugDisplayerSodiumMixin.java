package dev.pages.ahi.oldf3.client.mixin.compat.sodium;

import dev.pages.ahi.oldf3.client.debug.ClassicDebugDisplayer;
import net.caffeinemc.mods.sodium.client.util.DebugScreenOverlayExtension;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Implements Sodium's {@code DebugScreenOverlayExtension} on {@link ClassicDebugDisplayer}
 * so Sodium's {@code DebugEntryFpsMixin} cast succeeds, forwarding lines to the left
 * priority column. Only applied when Sodium is loaded (see {@code OldF3MixinPlugin}).
 */
@Mixin(ClassicDebugDisplayer.class)
public abstract class ClassicDebugDisplayerSodiumMixin implements DebugScreenOverlayExtension {
    @Override
    public void sodium$addPriorityLineLeft(String line) {
        ((ClassicDebugDisplayer) (Object) this).oldf3$addPriorityLineLeft(line);
    }
}
