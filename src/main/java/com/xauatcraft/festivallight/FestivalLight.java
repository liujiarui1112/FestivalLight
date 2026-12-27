package com.xauatcraft.festivallight;

import org.bukkit.plugin.java.JavaPlugin;

/** This check is run once. Rendering is performed by the client. */
public final class FestivalLight extends JavaPlugin {
    @Override
    public void onEnable() {
        String id = getName() + "/" + LightBootstrap.ID;
        var pack = getServer().getDatapackManager().getPack(id);
        if (pack == null || !pack.isEnabled()) {
            getLogger().severe(id + " is not enabled. Check data pack discovery and restart Paper.");
            return;
        }
        getLogger().info(id + " enabled | #585858 | minecraft:universal | all players");
    }
}
