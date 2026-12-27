package com.xauatcraft.festivallight;

import io.papermc.paper.datapack.Datapack;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Objects;

/** Discover an embedded server data pack before level creation. No world files are replaced. */
public final class LightBootstrap implements PluginBootstrap {
    static final String ID = "ambient";

    @Override
    public void bootstrap(BootstrapContext context) {
        context.getLifecycleManager().registerEventHandler(LifecycleEvents.DATAPACK_DISCOVERY, event -> {
            try {
                var root = Objects.requireNonNull(getClass().getResource("/festival_light"), "Missing festival_light");
                event.registrar().discoverPack(root.toURI(), ID,
                        pack -> pack.autoEnableOnServerStart(true).position(false, Datapack.Position.TOP));
            } catch (IOException | URISyntaxException | RuntimeException error) {
                context.getLogger().error("Failed to register FestivalLight ambient data. Leaving normal lighting in place.", error);
            }
        });
    }
}
