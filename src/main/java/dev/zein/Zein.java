package dev.zein;

import org.bukkit.plugin.java.JavaPlugin;

/**
 * Optimization only. No commands, no tasks, no threads, no stored data,
 * so there is nothing to clean up on shutdown (Bukkit removes the listener).
 */
public final class Zein extends JavaPlugin {

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(new CleanupListener(), this);
    }
}
