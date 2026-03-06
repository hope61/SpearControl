package org.hope.spearControl.Listeners;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCreativeEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.hope.spearControl.Utils;

import java.util.HashMap;
import java.util.UUID;

public class LungeListener implements Listener {
    private final Plugin plugin;
    private final HashMap<UUID, Long> messageCooldown = new HashMap<>();

    private final ConfigurationSection section;
    private final ConfigurationSection messagesSection;

    /**
     * Constructs a new LungeListener.
     * @param plugin the plugin instance
     */
    public LungeListener(Plugin plugin) {
        this.plugin = plugin;
        this.section = plugin.getConfig().getConfigurationSection("lunge");
        this.messagesSection = plugin.getConfig().getConfigurationSection("messages");
    }

    /**
     * Handles creative inventory click events.
     * @param event the inventory creative event
     */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onCreativeClick(InventoryCreativeEvent event) {
        ScheduleCheckAndStrip((Player) event.getWhoClicked());
    }

    /**
     * Handles inventory click events.
     * @param event the inventory click event
     */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        ScheduleCheckAndStrip((Player) event.getWhoClicked());
    }

    /**
     * Handles hotbar switch events.
     * @param event the player item held event
     */
    @EventHandler
    public void onHotbarSwitch(PlayerItemHeldEvent event) {
        ScheduleCheckAndStrip(event.getPlayer());
    }

    /**
     * Handles player join events.
     * @param event the player join event
     */
    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        ScheduleCheckAndStrip(event.getPlayer());
    }

    @EventHandler
    public void onLeave(PlayerQuitEvent event){
        messageCooldown.remove(event.getPlayer().getUniqueId());
    }

    /**
     * Schedules a scan of the player's inventory for the next tick.
     * This bypasses the Creative "packet-fight" that deletes items.
     * @param player the player to check
     */
    private void ScheduleCheckAndStrip(Player player) {
        boolean lungeEnabled = section.getBoolean("enabled", true);
        boolean hasPerm = !section.getBoolean("require_permission") || player.hasPermission("spearcontrol.lunge");

        if (lungeEnabled && hasPerm) {
            return;
        }

        Bukkit.getScheduler().runTask(plugin, () -> {
            if (!player.isOnline()) return;

            boolean changed = false;
            for (ItemStack item : player.getInventory().getContents()) {
                if (checkAndStrip(player, item)) {
                    changed = true;
                }
            }

            if (checkAndStrip(player, player.getItemOnCursor())) {
                changed = true;
            }

            if (changed) {
                player.updateInventory();
            }
        });
    }

    /**
     * Checks and strips lunge enchantment from an item if needed.
     * @param player the player owning the item
     * @param item the item to check
     * @return true if the item was modified, false otherwise
     */
    private boolean checkAndStrip(Player player, ItemStack item) {
        if (!Utils.isSpear(item)) return false;

        Enchantment lungeEnchant = Utils.getLungeEnchantment();
        if (lungeEnchant != null && item.containsEnchantment(lungeEnchant)) {
            plugin.getLogger().info("Removing LUNGE enchantment from " + item.getType().name() + " for player " + player.getName());
            item.removeEnchantment(lungeEnchant);
            notifyPlayer(player);
            return true;
        }
        return false;
    }

    /**
     * Notifies the player with a restriction message.
     * @param player the player to notify
     */
    private void notifyPlayer(Player player) {
        long now = System.currentTimeMillis();
        UUID uuid = player.getUniqueId();

        if (!messageCooldown.containsKey(uuid) || (now - messageCooldown.get(uuid) > 3000)) {
            boolean lungeEnabledGlobally = section.getBoolean("enabled", true);
            String messageKey = lungeEnabledGlobally ? "lunge_permission" : "lunge_disabled";

            String prefix = messagesSection.getString("prefix", "&6[SpearControl] ");
            String message = messagesSection.getString(messageKey, "&cAction restricted!");

            String fullLegacyMessage = prefix + message;
            Component finalComponent = LegacyComponentSerializer.legacyAmpersand().deserialize(fullLegacyMessage);

            player.sendMessage(finalComponent);
            player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_LAND, 0.5f, 2.0f);

            messageCooldown.put(uuid, now);
        }
    }
}