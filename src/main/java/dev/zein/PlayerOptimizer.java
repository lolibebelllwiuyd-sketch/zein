package dev.zein;

import java.time.Duration;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.title.Title;
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.entity.Player;

/** AFK handling and automatic lower view distance when the server lags. */
final class PlayerOptimizer implements Runnable {

    private static final long WARN_AFTER = 60;       // seconds AFK: first countdown
    private static final long LOW_AFTER = 120;       // lower settings
    private static final long KICK_WARN_AFTER = 300; // kick countdown starts
    private static final long KICK_AFTER = 310;      // kicked
    private static final Title.Times TITLE_TIMES =
            Title.Times.times(Duration.ZERO, Duration.ofMillis(1500), Duration.ZERO);
    private static final int AFK_DISTANCE = 2;       // chunks, the minimum
    private static final int LAG_MIN_DISTANCE = 4;   // never lower than this for active players
    private static final int MAX_DISTANCE = 32;
    private static final double LAGGING_MSPT = 45.0; // 50 ms per tick is the limit
    private static final double HEALTHY_MSPT = 30.0;
    private static final int LAG_CHECK_SECONDS = 10;

    private final Server server;
    private int lagCap = MAX_DISTANCE;
    private int seconds;

    PlayerOptimizer(Server server) {
        this.server = server;
    }

    @Override
    public void run() {
        if (++seconds >= LAG_CHECK_SECONDS) {
            seconds = 0;
            updateLagCap();
        }
        // Copy the list because kicking changes it.
        for (Player player : List.copyOf(server.getOnlinePlayers())) {
            long idle = player.getIdleDuration().toSeconds();
            if (idle >= KICK_AFTER) {
                player.kick(Component.text("AFK"));
                continue;
            }
            if (idle >= KICK_WARN_AFTER) {
                countdown(player, "Kicking in " + (KICK_AFTER - idle) + "s");
            } else if (idle >= WARN_AFTER && idle < LOW_AFTER) {
                countdown(player, "Lower settings in " + Math.min(59, LOW_AFTER - idle) + "s");
            }
            World world = player.getWorld();
            if (idle >= LOW_AFTER) {
                apply(player, AFK_DISTANCE, AFK_DISTANCE);
            } else {
                int view = Math.max(AFK_DISTANCE, Math.min(world.getViewDistance(), lagCap));
                int simulation = Math.max(AFK_DISTANCE, Math.min(world.getSimulationDistance(), lagCap));
                apply(player, view, simulation);
            }
        }
    }

    /** Big red text in the middle of the screen. */
    private void countdown(Player player, String text) {
        player.showTitle(Title.title(
                Component.text(text, NamedTextColor.RED), Component.empty(), TITLE_TIMES));
    }

    private void updateLagCap() {
        double mspt = server.getAverageTickTime();
        if (mspt > LAGGING_MSPT) {
            int highest = LAG_MIN_DISTANCE;
            for (World world : server.getWorlds()) {
                highest = Math.max(highest, world.getViewDistance());
            }
            lagCap = Math.max(LAG_MIN_DISTANCE, Math.min(lagCap, highest) - 1);
        } else if (mspt < HEALTHY_MSPT && lagCap < MAX_DISTANCE) {
            lagCap++;
        }
    }

    /** Only sends a change when the value is really different. */
    private void apply(Player player, int view, int simulation) {
        if (player.getViewDistance() != view) {
            player.setViewDistance(view);
        }
        if (player.getSimulationDistance() != simulation) {
            player.setSimulationDistance(simulation);
        }
    }

    /** Puts everyone back to the world's normal settings. */
    void restore() {
        for (Player player : server.getOnlinePlayers()) {
            World world = player.getWorld();
            apply(player, Math.max(AFK_DISTANCE, world.getViewDistance()),
                    Math.max(AFK_DISTANCE, world.getSimulationDistance()));
        }
    }
}
