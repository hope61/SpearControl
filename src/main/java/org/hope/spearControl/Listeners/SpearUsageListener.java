package org.hope.spearControl.Listeners;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.hope.spearControl.Utils;

import java.util.HashMap;
import java.util.UUID;

public class SpearUsageListener implements Listener {
    private final Plugin plugin;
    private final HashMap<UUID, Long> messageCooldown = new HashMap<>();

    /**
     * Constructs a new SpearUsageListener.
     * @param plugin the plugin instance
     */
    public SpearUsageListener(Plugin plugin) {
        this.plugin = plugin;
        registerPacketListeners();
    }

    @EventHandler
    public void onLeave(PlayerQuitEvent event){
        messageCooldown.remove(event.getPlayer().getUniqueId());
    }

    /**
     * Registers packet listeners to intercept spear usage actions.
     */
    private void registerPacketListeners() {
        ProtocolLibrary.getProtocolManager().addPacketListener(new PacketAdapter(
                plugin,
                ListenerPriority.HIGHEST,
                PacketType.Play.Client.ARM_ANIMATION,
                PacketType.Play.Client.USE_ENTITY,
                PacketType.Play.Client.USE_ITEM,
                PacketType.Play.Client.USE_ITEM_ON,
                PacketType.Play.Client.BLOCK_DIG
        ) {
            @Override
            public void onPacketReceiving(PacketEvent event) {
                Player player = event.getPlayer();
                ItemStack item = player.getInventory().getItemInMainHand();

                if (!Utils.isSpear(item)) return;

                ConfigurationSection usage = plugin.getConfig().getConfigurationSection("usage");
                if (usage == null) return;

                boolean usageEnabled = usage.getBoolean("enabled", true);
                boolean requirePerm = usage.getBoolean("require_permission", false);

                boolean hasPerm = !requirePerm || player.hasPermission("spearcontrol.use");

                if (usageEnabled && hasPerm) return;

                event.setCancelled(true);

                String messageKey = "usage_disabled";
                if (!hasPerm) messageKey = "usage_permission";

                String finalKey = messageKey;
                Bukkit.getScheduler().runTask(plugin, () -> notifyPlayer(player, finalKey));
            }
        });
    }

    /**
     * Notifies the player with a restriction message.
     * @param player the player to notify
     * @param messageKey the message key to use
     */
    private void notifyPlayer(Player player, String messageKey) {
        long now = System.currentTimeMillis();
        UUID uuid = player.getUniqueId();

        if (!messageCooldown.containsKey(uuid) || (now - messageCooldown.get(uuid) > 3000)) {
            ConfigurationSection msgs = plugin.getConfig().getConfigurationSection("messages");
            if (msgs == null) return;

            String prefix = msgs.getString("prefix", "&6[SpearControl] ");
            String message = msgs.getString(messageKey, "&cAction restricted!");

            Component component = LegacyComponentSerializer.legacyAmpersand().deserialize(prefix + message);
            player.sendMessage(component);
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 0.5f, 0.5f);

            messageCooldown.put(uuid, now);
        }
    }
}