package org.hope.spearControl;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

//TODO add the option to disable spears entirely(remove them from inventorys)

public final class SpearControl extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        Bukkit.getPluginManager().registerEvents(new LungeListener(this), this);
        Bukkit.getPluginManager().registerEvents(new SpearUsageListener(this), this);
        Bukkit.getPluginManager().registerEvents(new SpearCraftListener(this), this);
    }

    @Override
    public void onDisable() {
    }
}
