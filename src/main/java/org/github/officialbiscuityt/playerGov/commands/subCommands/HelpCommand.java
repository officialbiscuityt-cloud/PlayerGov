package org.github.officialbiscuityt.playerGov.commands.subCommands;

import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.github.officialbiscuityt.playerGov.managers.ConfigManager;

public class HelpCommand implements SubCommand{
    private final ConfigManager configManager;
    public HelpCommand(ConfigManager configManager) {
        this.configManager = configManager;
    }

    @Override
    public String getName() {
        return "help";
    }

    @Override
    public String getDescription() {
        return "Displays all available commands!";
    }

    @Override
    public void execute(CommandSender sender, String[] args) {

        if (sender.hasPermission("playergov.help")) {

            sender.sendMessage(ChatColor.DARK_GRAY.toString() + ChatColor.STRIKETHROUGH
                    + "--------" + ChatColor.RESET + ChatColor.WHITE + "  " + ChatColor.GOLD + ChatColor.BOLD
                    + "PlayerGov Commands" + ChatColor.RESET + ChatColor.WHITE + "  " + ChatColor.DARK_GRAY.toString() + ChatColor.STRIKETHROUGH + "--------");

            sender.sendMessage(ChatColor.GRAY + "/pg help - Displays this menu");
            sender.sendMessage(ChatColor.GRAY + "/pg create <nation> - Create a nation");
            sender.sendMessage(ChatColor.GRAY + "/pg disband <nation> - Disband a nation");
            sender.sendMessage(ChatColor.GRAY + "/pg treasury - Manage your nation treasury");
            sender.sendMessage(ChatColor.GRAY + "/pg info <nation> - Give info about a nation");
            sender.sendMessage(ChatColor.GRAY + "/pg list - List all nations");
            sender.sendMessage(ChatColor.GRAY + "/pg member - Manage your members");
            sender.sendMessage(ChatColor.GRAY + "/pg treasury <nation> <player> - Transfer a nation");
            sender.sendMessage(ChatColor.DARK_GRAY.toString() + ChatColor.STRIKETHROUGH + "-------------------------");
        }
        else {
            sender.sendMessage(configManager.getMessageWithoutPrefix("no-permission", "", "", ""));
        }
}
}