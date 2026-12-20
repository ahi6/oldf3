package dev.pages.ahi.oldf3.client.mixin;

import net.fabricmc.loader.api.FabricLoader;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;

/** Gates optional compat mixins so they are not loaded without their target mod. */
public final class OldF3MixinPlugin implements IMixinConfigPlugin {
    private static final String SODIUM_COMPAT_MIXIN =
            "dev.pages.ahi.oldf3.client.mixin.compat.sodium.ClassicDebugDisplayerSodiumMixin";

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (SODIUM_COMPAT_MIXIN.equals(mixinClassName)) {
            return FabricLoader.getInstance().isModLoaded("sodium");
        }
        return true;
    }
}
