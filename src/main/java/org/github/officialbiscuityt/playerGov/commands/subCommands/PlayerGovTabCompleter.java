package org.github.officialbiscuityt.playerGov.commands.subCommands;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.github.officialbiscuityt.playerGov.managers.NationDataManager;

import java.util.ArrayList;
import java.util.List;

public class PlayerGovTabCompleter implements TabCompleter {

    private final NationDataManager nationDataManager;

    public PlayerGovTabCompleter(NationDataManager nationDataManager) {
        this.nationDataManager = nationDataManager;
    }

    @Override
    public List<String> onTabComplete(
            CommandSender sender,
            Command command,
            String s,
            String[] args) {

        List<String> completions = new ArrayList<>();

        // Subcommands
        if (args.length == 1) {
            completions.add("create");
            completions.add("reload");
            completions.add("disband");
            completions.add("info");
            completions.add("transfer");
            completions.add("description");
            completions.add("member");
            completions.add("list");
            completions.add("treasury");
        }

        // Nation names
        if (args.length == 2 &&
                (args[0].equalsIgnoreCase("disband") ||
                        args[0].equalsIgnoreCase("info") ||
                        args[0].equalsIgnoreCase("transfer"))) {

            if (!(sender instanceof Player player)) {
                return completions;
            }

            String input = args[1].toLowerCase();

            return nationDataManager.getOwnedNations(
                            player.getUniqueId().toString()
                    ).stream()
                    .filter(nation ->
                            nation.toLowerCase().startsWith(input))
                    .toList();
        }

        // Player names for transfer
        if (args.length == 3 &&
                (args[0].equalsIgnoreCase("transfer"))) {

            String input = args[2].toLowerCase();

            return Bukkit.getOnlinePlayers().stream().map(Player::getName).filter(name -> name.toLowerCase().startsWith(input)).toList();
        }

        // Description SubCommands
        if (args.length == 2 && args[0].equalsIgnoreCase("description")) {

            if (!(sender instanceof Player player)) {
                return completions;
            }

            String input = args[1].toLowerCase();
            completions.add("set");
            completions.add("delete");

        }
        // Set Description
        if ((args.length == 3)
                && args[0].equalsIgnoreCase("description")
                && args[1].equalsIgnoreCase("set")) {

            String input = args[2].toLowerCase();

            return nationDataManager.getOwnedNations(
                            ((Player) sender).getUniqueId().toString()
                    ).stream()
                    .filter(name -> name.toLowerCase().startsWith(input))
                    .toList();
        }


        // Delete Description
        if ((args.length == 3)
                && args[0].equalsIgnoreCase("description")
                && args[1].equalsIgnoreCase("delete")) {

            String input = args[2].toLowerCase();

            return nationDataManager.getOwnedNations(
                            ((Player) sender).getUniqueId().toString()
                    ).stream()
                    .filter(name -> name.toLowerCase().startsWith(input))
                    .toList();
        }


// Member SubCommands

        if (args.length == 2 && args[0].equalsIgnoreCase("member")) {

            if (!(sender instanceof Player player)) {
                return completions;
            }

            String input = args[1].toLowerCase();
            completions.add("invite");
            completions.add("kick");
            completions.add("list");
            completions.add("accept");
            completions.add("deny");
        }

        // Invite Members | Nation Names
        if ((args.length == 3)
                && (args[0].equalsIgnoreCase("member")
                && (args[1].equalsIgnoreCase("invite")))) {

            String input = args[2].toLowerCase();

            return nationDataManager.getOwnedNations(
                            ((Player) sender).getUniqueId().toString()
                    ).stream()
                    .filter(name -> name.toLowerCase().startsWith(input))
                    .toList();
        }

        // Invite Members | Player names
        if ((args.length == 4)
                && (args[0].equalsIgnoreCase("member")
                && (args[1].equalsIgnoreCase("invite")))) {

            String input = args[3].toLowerCase();

            return Bukkit.getOnlinePlayers().stream().map(Player::getName).filter(name -> name.toLowerCase().startsWith(input)).toList();
        }

        // Kick Members | Nation Names
        if ((args.length == 3)
                && (args[0].equalsIgnoreCase("member")
                && (args[1].equalsIgnoreCase("kick")))) {

            String input = args[2].toLowerCase();

            return nationDataManager.getOwnedNations(((Player) sender).getUniqueId().toString()).stream().filter(name -> name.toLowerCase().startsWith(input))
                    .toList();
        }

        // Kick Members | Player names
        if ((args.length == 4)
                && (args[0].equalsIgnoreCase("member")
                && (args[1].equalsIgnoreCase("kick")))) {

            String input = args[3].toLowerCase();

            return Bukkit.getOnlinePlayers().stream().map(Player::getName).filter(name -> name.toLowerCase().startsWith(input)).toList();
        }

        // List Members
        if ((args.length == 3)
                && (args[0].equalsIgnoreCase("member")
                && (args[1].equalsIgnoreCase("list")))) {

            String input = args[2].toLowerCase();

            return nationDataManager.getOwnedNations(
                            ((Player) sender).getUniqueId().toString()
                    ).stream()
                    .filter(name -> name.toLowerCase().startsWith(input))
                    .toList();
        }


        // Treasury SubCommands
        if ((args.length == 2) && args[0].equalsIgnoreCase("treasury")) {

            if (!(sender instanceof Player player)) {
                return completions;
            }

            String input = args[1].toLowerCase();
            completions.add("deposit");
            completions.add("withdraw");
            completions.add("balance");
        }
        // Treasury Deposit
        if ((args.length == 3)
                && args[0].equalsIgnoreCase("treasury")
                && args[1].equalsIgnoreCase("deposit")) {

            String input = args[2].toLowerCase();

            return nationDataManager.getAllNationNames().stream().filter(name -> name.toLowerCase().startsWith(input)).toList();
        }

        // Treasury Withdraw
        if ((args.length == 3)
                && args[0].equalsIgnoreCase("treasury")
                && args[1].equalsIgnoreCase("withdraw")) {

            String input = args[2].toLowerCase();

            return nationDataManager.getAllNationNames().stream().filter(name -> name.toLowerCase().startsWith(input)).toList();
        }

        // Treasury Balance
        if ((args.length == 3)
                && args[0].equalsIgnoreCase("treasury")
                && args[1].equalsIgnoreCase("balance")) {

            String input = args[2].toLowerCase();

            return nationDataManager.getAllNationNames().stream().filter(name -> name.toLowerCase().startsWith(input)).toList();
        }
        return completions;
    }
}
