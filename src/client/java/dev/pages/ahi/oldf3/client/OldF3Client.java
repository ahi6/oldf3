package dev.pages.ahi.oldf3.client;

import dev.pages.ahi.oldf3.client.config.OldF3Config;
import eu.midnightdust.lib.config.MidnightConfig;
import net.fabricmc.api.ClientModInitializer;

public final class OldF3Client implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        MidnightConfig.register("oldf3", OldF3Config.class);
    }
}
