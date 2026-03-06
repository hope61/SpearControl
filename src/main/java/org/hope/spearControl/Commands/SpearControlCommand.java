package org.hope.spearControl.Commands;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.Plugin;
import org.hope.spearControl.Utils;

import java.util.ArrayList;
import java.util.List;

public class SpearControlCommand implements CommandExecutor, TabCompleter {
    private final Plugin plugin;

    public SpearControlCommand(Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("spearcontrol.admin")) {
            sendMessage(sender, "&cYou don't have permission to use this command!");
            return true;
        }

        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "reload" -> {
                reloadConfig(sender);
                return true;
            }
            case "status" -> {
                sendStatus(sender);
                return true;
            }
            default -> {
                sendHelp(sender);
                return true;
            }
        }
    }

    private void reloadConfig(CommandSender sender) {
        plugin.reloadConfig();
        sendMessage(sender, "&aConfiguration reloaded successfully!");
    }

    private void sendStatus(CommandSender sender) {
        sendMessage(sender, "&6=== SpearControl Status ===");
        
        // Crafting status
        boolean craftingEnabled = plugin.getConfig().getBoolean("crafting.enabled", true);
        boolean craftingRequiresPerm = plugin.getConfig().getBoolean("crafting.require_permission", false);
        sendMessage(sender, "&7Crafting: " + (craftingEnabled ? "&aEnabled" : "&cDisabled") + 
                     (craftingRequiresPerm ? " &7(Requires Permission)" : ""));

        // Usage status
        boolean usageEnabled = plugin.getConfig().getBoolean("usage.enabled", true);
        boolean usageRequiresPerm = plugin.getConfig().getBoolean("usage.require_permission", false);
        sendMessage(sender, "&7Usage: " + (usageEnabled ? "&aEnabled" : "&cDisabled") + 
                     (usageRequiresPerm ? " &7(Requires Permission)" : ""));

        // Lunge status
        boolean lungeEnabled = plugin.getConfig().getBoolean("lunge.enabled", true);
        boolean lungeRequiresPerm = plugin.getConfig().getBoolean("lunge.require_permission", false);
        boolean lungeEnchantExists = Utils.hasLungeEnchantment();
        sendMessage(sender, "&7Lunge: " + (lungeEnabled ? "&aEnabled" : "&cDisabled") + 
                     (lungeRequiresPerm ? " &7(Requires Permission)" : "") +
                     (!lungeEnchantExists ? " &7(Enchantment Not Available)" : ""));

        // Netherite upgrade status
        boolean upgradeEnabled = plugin.getConfig().getBoolean("netherite_upgrade.enabled", true);
        boolean upgradeRequiresPerm = plugin.getConfig().getBoolean("netherite_upgrade.require_permission", false);
        sendMessage(sender, "&7Netherite Upgrade: " + (upgradeEnabled ? "&aEnabled" : "&cDisabled") + 
                     (upgradeRequiresPerm ? " &7(Requires Permission)" : ""));
    }

    private void sendHelp(CommandSender sender) {
        sendMessage(sender, "&6=== SpearControl Commands ===");
        sendMessage(sender, "&7/spearcontrol reload &f- Reload the configuration");
        sendMessage(sender, "&7/spearcontrol status &f- Show current plugin status");
    }

    private void sendMessage(CommandSender sender, String message) {
        String prefix = plugin.getConfig().getString("messages.prefix", "&6[SpearControl] ");
        String fullMessage = prefix + message;
        Component component = LegacyComponentSerializer.legacyAmpersand().deserialize(fullMessage);
        sender.sendMessage(component);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("spearcontrol.admin")) {
            return new ArrayList<>();
        }

        if (args.length == 1) {
            List<String> completions = new ArrayList<>();
            completions.add("reload");
            completions.add("status");
            
            List<String> matches = new ArrayList<>();
            String input = args[0].toLowerCase();
            for (String completion : completions) {
                if (completion.toLowerCase().startsWith(input)) {
                    matches.add(completion);
                }
            }
            return matches;
        }

        return new ArrayList<>();
    }
}
