package org.github.officialbiscuityt.playerGov.commands.subCommands;

import org.bukkit.command.CommandSender;

public interface SubCommand {

    String getName();
    String getDescription();

    void execute(CommandSender sender, String[] args);
}