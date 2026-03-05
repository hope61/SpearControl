package org.hope.spearControl;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.inventory.PrepareSmithingEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.List;

public class SpearCraftListener implements Listener {
    private final Plugin plugin;

    /**
     * Enum to track why the action is blocked.
     */
    private enum RestrictionReason { NONE, DISABLED, NO_PERMISSION }

    /**
     * Constructs a new SpearCraftListener.
     * @param plugin the plugin instance
     */
    public SpearCraftListener(Plugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Handles spear crafting preparation events.
     * @param event the prepare item craft event
     */
    @EventHandler
    public void onPrepareSpearCraft(PrepareItemCraftEvent event) {
        ItemStack result = event.getInventory().getResult();
        if (result == null || !result.getType().name().contains("SPEAR")) return;

        Player player = (Player) event.getViewers().get(0);
        RestrictionReason reason = getRestrictionReason(player, "crafting");

        if (reason != RestrictionReason.NONE) {
            event.getInventory().setResult(createRestrictionIndicator("crafting", reason));
        }
    }

    /**
     * Handles netherite spear smithing preparation events.
     * @param event the prepare smithing event
     */
    @EventHandler
    public void onPrepareSmithing(PrepareSmithingEvent event) {
        ItemStack result = event.getResult();
        if (result == null || !result.getType().name().equals("NETHERITE_SPEAR")) return;

        Player player = (Player) event.getViewers().get(0);
        RestrictionReason reason = getRestrictionReason(player, "netherite_upgrade");

        if (reason != RestrictionReason.NONE) {
            event.setResult(createRestrictionIndicator("upgrade", reason));
        }
    }

    /**
     * Handles inventory click events for restriction items.
     * @param event the inventory click event
     */
    @EventHandler
    public void onTakeRestrictionItem(InventoryClickEvent event) {
        if (event.getSlotType() == InventoryType.SlotType.RESULT) {
            ItemStack clicked = event.getCurrentItem();

            if (clicked != null && clicked.getType() == Material.RED_STAINED_GLASS_PANE) {
                ItemMeta meta = clicked.getItemMeta();
                if (meta != null && meta.hasDisplayName()) {
                    ConfigurationSection msgSec = plugin.getConfig().getConfigurationSection("messages");
                    String checkName = "";

                    if (msgSec != null && msgSec.getBoolean("crafting_pane_prefix", false)) {
                        checkName = msgSec.getString("prefix", "");
                    }

                    String displayName = LegacyComponentSerializer.legacyAmpersand().serialize(meta.displayName());
                    if (displayName.contains(checkName)) {
                        event.setCancelled(true);
                        Player player = (Player) event.getWhoClicked();
                        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 0.5f, 0.5f);
                    }
                }
            }
        }
    }

    /**
     * Gets the restriction reason for a player and section.
     * @param player the player to check
     * @param sectionName the configuration section name
     * @return the restriction reason
     */
    private RestrictionReason getRestrictionReason(Player player, String sectionName) {
        ConfigurationSection config = plugin.getConfig().getConfigurationSection(sectionName);
        if (config == null) return RestrictionReason.NONE;

        if (!config.getBoolean("enabled", true)) return RestrictionReason.DISABLED;

        boolean requirePerm = config.getBoolean("require_permission", false);
        String perm = switch (sectionName) {
            case "crafting" -> "spearcontrol.craft";
            case "netherite_upgrade" -> "spearcontrol.upgrade";
            default -> "spearcontrol." + sectionName;
        };

        if (requirePerm && !player.hasPermission(perm)) return RestrictionReason.NO_PERMISSION;

        return RestrictionReason.NONE;
    }

    /**
     * Creates a restriction indicator item stack.
     * @param category the category of restriction
     * @param reason the reason for restriction
     * @return the restriction indicator item stack
     */
    private ItemStack createRestrictionIndicator(String category, RestrictionReason reason) {
        ConfigurationSection msgs = plugin.getConfig().getConfigurationSection("messages");
        if (msgs == null) return new ItemStack(Material.BARRIER);

        String title = msgs.getString("crafting_title", "&cRECIPE LOCKED");

        if (msgs.getBoolean("crafting_pane_prefix", false)) {
            String prefix = msgs.getString("prefix", "&6[SpearControl] ");
            title = prefix + title;
        }

        String loreKey = category + "_" + (reason == RestrictionReason.DISABLED ? "disabled" : "permission");
        String loreMsg = msgs.getString(loreKey, "&cAction Restricted");

        ItemStack pane = new ItemStack(Material.RED_STAINED_GLASS_PANE);
        ItemMeta meta = pane.getItemMeta();

        if (meta != null) {
            meta.displayName(LegacyComponentSerializer.legacyAmpersand().deserialize(title));
            List<Component> lore = new ArrayList<>();
            lore.add(Component.empty());
            lore.add(LegacyComponentSerializer.legacyAmpersand().deserialize(loreMsg));
            meta.lore(lore);
            pane.setItemMeta(meta);
        }
        return pane;
    }
}