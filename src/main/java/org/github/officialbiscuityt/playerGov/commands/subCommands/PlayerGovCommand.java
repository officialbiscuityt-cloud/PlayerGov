package org.github.officialbiscuityt.playerGov.commands.subCommands;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.github.officialbiscuityt.playerGov.managers.ConfigManager;

public class PlayerGovCommand implements CommandExecutor {

    private final CommandManager manager;
    private final ConfigManager configManager;

    public PlayerGovCommand(CommandManager manager, ConfigManager configManager) {
        this.manager = manager;
        this.configManager = configManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (args.length == 0) {
            sender.sendMessage(configManager.getPrefix() + " Use /playergov help");
            return true;
        }

        SubCommand sub = manager.get(args[0]);

        if (sub == null) {
            sender.sendMessage(configManager.getPrefix() + " Unkown command.");
            return true;
        }

        sub.execute(sender, args);
        return true;
    }
}