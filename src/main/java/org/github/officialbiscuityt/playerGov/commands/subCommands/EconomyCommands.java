package org.github.officialbiscuityt.playerGov.commands.subCommands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.github.officialbiscuityt.playerGov.PlayerGov;
import org.github.officialbiscuityt.playerGov.managers.ConfigManager;
import org.github.officialbiscuityt.playerGov.managers.NationDataManager;

public class EconomyCommands implements SubCommand {
    private final NationDataManager nationDataManager;
    private final ConfigManager configManager;

    public EconomyCommands(NationDataManager nationDataManager, ConfigManager configManager) {
        this.nationDataManager = nationDataManager;
        this.configManager = configManager;
    }

    @Override
    public String getName() {
        return "treasury";
    }

    @Override
    public String getDescription() {
        return "Manage your nation's treasury";
    }

    @Override
    public void execute(CommandSender sender, String[] args) {

        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "Usage: /pg treasury <deposit/withdraw/balance> <nation>");
            return;
        }

        // Treasury Deposit
        if (args[1].equalsIgnoreCase("deposit")) {

            if (!sender.hasPermission("playergov.treasury.deposit")) {
                sender.sendMessage(configManager.getMessage("no-permission", sender.getName(), "", ""));
                return;
            }

            if (args.length != 4) {
                sender.sendMessage(
                        ChatColor.RED + "Usage: /pg treasury deposit <nation> <amount>"
                );
                return;
            }
            Double depositAmount = Double.valueOf(args[3]);
            String nation = args[2];
            String nationId = nationDataManager.getid(nation);
            double currentBalance = nationDataManager.getBalance(nationId);
            double newBalance = currentBalance + depositAmount;

            double amount;

            try {
                amount = Double.parseDouble(args[3]);
            } catch (NumberFormatException e) {
                sender.sendMessage(ChatColor.RED + "Amount must be a valid number!");
                return;
            }

            if (amount <= 0) {
                sender.sendMessage(ChatColor.RED + "Amount must be greater than 0!");
                return;
            }

            if (sender instanceof Player player) {
                if (!nationDataManager.exists(nationId)) {
                    player.sendMessage(configManager.getMessage("unknown-nation", sender.getName(), nation, ""));
                    return;
                }

                if (!nationDataManager.getOwnerUUID(nationId).toString().equals(player.getUniqueId().toString()) && !(sender.hasPermission("playergov.treasury.deposit.other"))) {
                    sender.sendMessage(configManager.getMessage("not-owner", sender.getName().toString(), nation, ""));
                    return;
                }

                Double balMax = Bukkit.getPluginManager().getPlugin
                    ("PlayerGov").getConfig().getDouble("economy.balanceMax");

                if (balMax != null && (balMax == -1.0 || newBalance <= balMax)) {
                    PlayerGov.getEconomy().withdrawPlayer(player.getName(), depositAmount);
                    nationDataManager.addBalance(nationId, depositAmount);
                    sender.sendMessage(configManager.getEconMessage("depositFunds", player.getName().toString(), nation, String.valueOf(depositAmount)));
                }
                else {
                    sender.sendMessage(configManager.getEconMessage("depositMax-error", player.getName().toString(), nation, String.valueOf(depositAmount)));
                }
            }
        }

        // Treasury Withdraw
        if (args[1].equalsIgnoreCase("withdraw")) {
            if (args.length != 4) {
                sender.sendMessage(
                        ChatColor.RED + "Usage: /pg treasury withdraw <nation> <amount>"
                );
                return;
            }

            if (!sender.hasPermission("playergov.treasury.withdraw")) {
                sender.sendMessage(configManager.getMessage("no-permission", sender.getName(), "", ""));
                return;
            }

            Double withdrawAmount = Double.valueOf(args[3]);
            String nation = args[2];
            String nationId = nationDataManager.getid(nation);
            double currentBalance = nationDataManager.getBalance(nationId);
            double newBalance = currentBalance - withdrawAmount;

            if (sender instanceof Player player) {
                if (!nationDataManager.exists(nationId)) {
                    player.sendMessage(configManager.getMessage("unknown-nation", sender.getName(), nation, ""));
                    return;
                }
                String ownerUUID = nationDataManager.getOwnerUUID(nationId).toString();
                if (!nationDataManager.getOwnerUUID(nationId).toString().equals(player.getUniqueId().toString()) && !(sender.hasPermission("playergov.treasury.withdraw.other"))) {
                    sender.sendMessage(configManager.getMessage("not-owner", sender.getName().toString(), nation, ""));
                    return;
                }

                if (newBalance > Bukkit.getPluginManager().getPlugin("PlayerGov").getConfig().getDouble("economy.balanceMin")) {
                    PlayerGov.getEconomy().depositPlayer(player.getName(), withdrawAmount);
                    nationDataManager.removeBalance(nationId, withdrawAmount);
                    sender.sendMessage(configManager.getEconMessage("withdrawFunds", player.getName().toString(), nation, String.valueOf(withdrawAmount)));
                } else {
                    sender.sendMessage(configManager.getEconMessage("withdrawMax-error", player.getName().toString(), nation, String.valueOf(withdrawAmount)));
                }
            }
        }

        if (args[1].equalsIgnoreCase("balance")) {
            if (args.length != 3) {
                sender.sendMessage(
                        ChatColor.RED + "Usage: /pg treasury balance <nation>"
                );
                return;
            }

            if (!sender.hasPermission("playergov.treasury.balance")) {
                sender.sendMessage(configManager.getMessage("no-permission", sender.getName(), "", ""));
                return;
            }

            String nation = args[2];
            String nationId = nationDataManager.getid(nation);
            if (sender instanceof Player player) {
                if (!nationDataManager.exists(nationId)) {
                    player.sendMessage(configManager.getMessage("unknown-nation", sender.getName(), nation, ""));
                    return;
                }
                if (!nationDataManager.getOwnerUUID(nationId).toString().equals(player.getUniqueId().toString()) &&  !(sender.hasPermission("playergov.treasury.balance.other"))) {
                    sender.sendMessage(configManager.getMessage("not-owner", sender.getName().toString(), nation, ""));
                    return;
                }
                sender.sendMessage(configManager.getEconMessage("balance", player.getName().toString(), nation, String.valueOf(nationDataManager.getBalance(nationId))));
            }
        }
    }
}