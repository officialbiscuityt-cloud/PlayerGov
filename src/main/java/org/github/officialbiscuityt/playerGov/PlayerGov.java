package org.github.officialbiscuityt.playerGov;

import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;
import org.github.officialbiscuityt.playerGov.hooks.PlaceHolderAPIExpansion;
import org.github.officialbiscuityt.playerGov.managers.ConfigManager;
import net.milkbowl.vault.economy.Economy;
import org.github.officialbiscuityt.playerGov.managers.NationDataManager;
import org.github.officialbiscuityt.playerGov.commands.subCommands.*;
import org.github.officialbiscuityt.playerGov.listeners.PlayerJoinListener;

public class PlayerGov extends JavaPlugin {

    private NationDataManager nationDataManager;
    private static Economy econ = null;

    @Override
    public void onEnable() {

        // Save config
        saveDefaultConfig();

        // Load Nation Data Manager (Before Placeholder API)
        nationDataManager = new NationDataManager(this);

        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) { //
            new PlaceHolderAPIExpansion(this, nationDataManager).register();
        }

        if (!setupEconomy()) {
            getLogger().severe("Failed to setup Economy (Is vault installed & economy enabled?)");
            getConfig().set("economy.economyEnabled", false);
            saveConfig();
            return;
        }

        // Welcome message
        getLogger().info("Enjoy PlayerGov! :)");


        // Load other managers
        ConfigManager configManager = new ConfigManager(this);
        CommandManager manager = new CommandManager();
        manager.register(new NationCreateCommand(nationDataManager, configManager));
        manager.register(new ReloadCommand(this, configManager));
        manager.register(new NationDisbandCommand(nationDataManager, configManager));
        manager.register(new NationInfoCommand(nationDataManager, configManager));
        manager.register(new NationTransferCommand(nationDataManager, configManager));
        manager.register(new DescriptionCommand(nationDataManager, configManager));
        manager.register(new MemberCommands(nationDataManager, configManager));
        manager.register(new NationListCommand(nationDataManager, configManager));
        manager.register(new EconomyCommands(nationDataManager, configManager));
        manager.register(new HelpCommand(configManager));

        // Load Listeners
        getServer().getPluginManager().registerEvents(new PlayerJoinListener(nationDataManager, configManager), this);

        // Register commands
        getCommand("playergov").setExecutor(new PlayerGovCommand(manager, configManager));
        getCommand("playergov").setTabCompleter(new PlayerGovTabCompleter(nationDataManager));
    }

    @Override
    public void onDisable() {
    }

    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            return false;
        }
        if (!getConfig().getBoolean("economy.economyEnabled")) {
            return false;
        }
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return false;
        }
        econ = rsp.getProvider();
        return econ != null;
    }

    public static Economy getEconomy() {
        return econ;
    }
}