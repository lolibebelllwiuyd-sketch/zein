package dev.zein;

import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.EnderCrystal;
import org.bukkit.entity.Item;
import org.bukkit.entity.SpectralArrow;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.event.entity.ProjectileHitEvent;

/** Event-driven cleanup. Damage, knockback, totems, pearls and XP are never touched. */
final class CleanupListener implements Listener {

    private static final int ITEM_DESPAWN_AGE = 6000;       // vanilla: 5 minutes
    private static final int ITEM_LIFETIME = 60 * 20;       // 60 seconds
    private static final int ARROW_DESPAWN_AGE = 1200;      // vanilla: 60 seconds
    private static final int STUCK_ARROW_LIFETIME = 10 * 20; // 10 seconds

    /** Dropped items disappear after 60 seconds instead of 5 minutes. */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onItemSpawn(ItemSpawnEvent event) {
        Item item = event.getEntity();
        // Leave alone display items other plugins keep forever.
        if (item.isUnlimitedLifetime() || item.getPickupDelay() >= Short.MAX_VALUE) {
            return;
        }
        int age = ITEM_DESPAWN_AGE - ITEM_LIFETIME;
        if (item.getTicksLived() < age) {
            item.setTicksLived(age);
        }
    }

    /** Arrows stuck in blocks disappear after 10 seconds. Tridents are not affected. */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onArrowHit(ProjectileHitEvent event) {
        if (event.getHitBlock() == null) {
            return;
        }
        if (event.getEntity() instanceof Arrow || event.getEntity() instanceof SpectralArrow) {
            ((AbstractArrow) event.getEntity()).setLifetimeTicks(ARROW_DESPAWN_AGE - STUCK_ARROW_LIFETIME);
        }
    }

    /** Blocks broken by end crystals drop no items. Explosion damage is unchanged. */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onCrystalExplode(EntityExplodeEvent event) {
        if (event.getEntity() instanceof EnderCrystal) {
            event.setYield(0.0f);
        }
    }

    /** Same for respawn anchors and beds. */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        event.setYield(0.0f);
    }
}
