package org.hope.spearControl;

import org.bstats.bukkit.Metrics;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.Bukkit;
import org.hope.spearControl.Commands.SpearControlCommand;
import org.hope.spearControl.Listeners.LungeListener;
import org.hope.spearControl.Listeners.SpearCraftListener;
import org.hope.spearControl.Listeners.SpearUsageListener;

//TODO add the option to disable spears entirely(remove them from inventorys)

public final class SpearControl extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        try {
            int pluginId = 29939;
            Metrics metrics = new Metrics(this, pluginId);
            getLogger().info("Successfully initialized bStats metrics");
        } catch (Exception e) {
            getLogger().warning("Failed to initialize bStats metrics: " + e.getMessage());
        }
        Bukkit.getPluginManager().registerEvents(new LungeListener(this), this);
        Bukkit.getPluginManager().registerEvents(new SpearUsageListener(this), this);
        Bukkit.getPluginManager().registerEvents(new SpearCraftListener(this), this);
        
        getCommand("spearcontrol").setExecutor(new SpearControlCommand(this));
    }

    @Override
    public void onDisable() {
    }
}
