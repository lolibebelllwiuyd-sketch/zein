package dev.zein;

import org.bukkit.plugin.java.JavaPlugin;

/** Optimization plugin: no commands, one light task, nothing saved to disk. */
public final class Zein extends JavaPlugin {

    private PlayerOptimizer optimizer;

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(new CleanupListener(), this);
        optimizer = new PlayerOptimizer(getServer());
        // Runs once a second on the main thread.
        getServer().getScheduler().runTaskTimer(this, optimizer, 20L, 20L);
    }

    @Override
    public void onDisable() {
        getServer().getScheduler().cancelTasks(this);
        if (optimizer != null) {
            optimizer.restore();
        }
    }
}
