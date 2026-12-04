package org.github.officialbiscuityt.playerGov.commands.subCommands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.github.officialbiscuityt.playerGov.managers.ConfigManager;
import org.github.officialbiscuityt.playerGov.managers.NationDataManager;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MemberCommands implements SubCommand {
    private final NationDataManager nationDataManager;
    private final ConfigManager configManager;

    public MemberCommands(NationDataManager nationDataManager, ConfigManager configManager) {
        this.nationDataManager = nationDataManager;
        this.configManager = configManager;
    }

    @Override
    public String getName() {
        return "member";
    }

    @Override
    public String getDescription() {
        return "Invite a player to your nation!";
    }

    @Override
    public void execute(CommandSender sender, String[] args) {

        // Check arg length
        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "Usage: /pg member <invite/kick/list/accept/deny> [nation] [player]");
            return;
        }

        // /pg member invite
        if (args[1].equalsIgnoreCase("invite")) {
            if (args.length != 4) {
                sender.sendMessage(ChatColor.RED + "Usage: /pg member invite <nation> <player>");
                return;
            }
            if (!(sender instanceof Player player)) {
                sender.sendMessage("Note to Self - Change Later");
                return;
            }

            String nationName = args[2];
            String invitedPlayerArg = args[3];
            OfflinePlayer targetOffline = Bukkit.getOfflinePlayer(invitedPlayerArg);
            String invitedPlayerName = targetOffline.getName() != null ? targetOffline.getName() : invitedPlayerArg;
            String invitedPlayerId = targetOffline.getUniqueId().toString();

            String nationId = nationDataManager.getid(nationName);
            if (nationId == null || !nationDataManager.exists(nationId)) {
                sender.sendMessage(configManager.getMessage("unknown-nation", sender.getName(), nationName, invitedPlayerName));
                return;
            }

            if (player.getUniqueId().toString().equals(invitedPlayerId)) {
                sender.sendMessage(configManager.getPrefix() + " " + ChatColor.RED + "You cannot invite yourself!");
                return;
            }

            String senderUUID = player.getUniqueId().toString();
            if (!nationDataManager.getOwnerUUID(nationId).equals(senderUUID) && !sender.hasPermission("playergov.admininvite")) {
                sender.sendMessage(configManager.getPrefix() + " " + ChatColor.RED + "You are not the owner of this nation!");
                return;
            }

            Player invited = Bukkit.getPlayer(UUID.fromString(invitedPlayerId));
            if (invited != null) {
                invited.sendMessage(configManager.getMessage("pending-invite", sender.getName(), nationName, invitedPlayerName));
            }

            nationDataManager.addPendingInvite(nationId, invitedPlayerId);
            sender.sendMessage(configManager.getMessage("invite-success", sender.getName(), nationName, invitedPlayerName));
            return;
        }

        // /pg member kick
        if (args[1].equalsIgnoreCase("kick")) {
            if (args.length != 4) {
                sender.sendMessage(ChatColor.RED + "Usage: /pg member kick <nation> <player>");
                return;
            }
            if (!sender.hasPermission("playergov.kick")) {
                sender.sendMessage(configManager.getPrefix() + " " + ChatColor.RED + "You do not have permission to use this command!");
                return;
            }
            if (!(sender instanceof Player player)) {
                sender.sendMessage(ChatColor.RED + "Only players can kick players from nations!");
                return;
            }

            String nationName = args[2];
            String kickedPlayerArg = args[3];
            OfflinePlayer targetOffline = Bukkit.getOfflinePlayer(kickedPlayerArg);
            String kickedPlayerName = targetOffline.getName() != null ? targetOffline.getName() : kickedPlayerArg;
            String kickedPlayerId = targetOffline.getUniqueId().toString();

            String nationId = nationDataManager.getid(nationName);
            if (nationId == null || !nationDataManager.exists(nationId)) {
                sender.sendMessage(configManager.getMessage("unknown-nation", sender.getName(), nationName, kickedPlayerName));
                return;
            }

            String senderUUID = player.getUniqueId().toString();
            if (!nationDataManager.getOwnerUUID(nationId).equals(senderUUID) && !sender.hasPermission("playergov.adminkick")) {
                sender.sendMessage(configManager.getPrefix() + " " + ChatColor.RED + "You are not the owner of this nation!");
                return;
            }

            nationDataManager.removeMember(nationId, kickedPlayerId);
            sender.sendMessage(configManager.getMessage("kick-success", sender.getName(), nationName, kickedPlayerName));
            return;
        }

        // /pg member list
        if (args[1].equalsIgnoreCase("list")) {
            if (args.length != 3) {
                sender.sendMessage(ChatColor.RED + "Usage: /pg member list <nation>");
                return;
            }
            if (!sender.hasPermission("playergov.member.list")) {
                sender.sendMessage(configManager.getMessageWithoutPrefix("no-permission", sender.getName(), "", ""));
                return;
            }

            String nationName = args[2];
            String nationId = nationDataManager.getid(nationName);
            if (nationId == null || !nationDataManager.exists(nationId)) {
                sender.sendMessage(configManager.getMessage("unknown-nation", sender.getName(), nationName, ""));
                return;
            }

            List<String> playerUUIDs = nationDataManager.getMemberIds(nationId);
            List<String> playerNames = new ArrayList<>();

            for (String uuid : playerUUIDs) {
                OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(UUID.fromString(uuid));
                playerNames.add(offlinePlayer.getName() != null ? offlinePlayer.getName() : uuid);
            }

            sender.sendMessage(playerNames.toString());
            return;
        }

        // /pg member accept
        if (args[1].equalsIgnoreCase("accept")) {
            if (args.length != 2) {
                sender.sendMessage(ChatColor.RED + "Usage: /pg member accept");
                return;
            }
            if (!sender.hasPermission("playergov.member.accept")) {
                sender.sendMessage(ChatColor.RED + "You do not have permission to use this command!");
                return;
            }
            if (!(sender instanceof Player player)) {
                sender.sendMessage(ChatColor.RED + "Only players can use this command!");
                return;
            }

            String playerUUID = player.getUniqueId().toString();

            if (nationDataManager.hasPendingInvite(playerUUID)) {
                List<String> invitedNations = nationDataManager.getPendingInviteInfo(playerUUID);
                String firstInviteNation = invitedNations.getFirst();
                String firstInviteNationName = nationDataManager.getName(firstInviteNation);

                nationDataManager.removePendingInvite(firstInviteNation, playerUUID);
                nationDataManager.addMember(firstInviteNation, playerUUID);
                sender.sendMessage(configManager.getMessage("invite-accepted", sender.getName(), firstInviteNationName, ""));
            } else {
                sender.sendMessage(configManager.getPrefix() + " " + ChatColor.RED + "You have no pending invites!");
            }
            return;
        }

        // /pg member deny
        if (args[1].equalsIgnoreCase("deny")) {
            if (args.length != 2) {
                sender.sendMessage(ChatColor.RED + "Usage: /pg member deny");
                return;
            }
            if (!sender.hasPermission("playergov.member.deny")) {
                sender.sendMessage(ChatColor.RED + "You do not have permission to use this command!");
                return;
            }
            if (!(sender instanceof Player player)) {
                sender.sendMessage(ChatColor.RED + "Only players can use this command!");
                return;
            }

            String playerUUID = player.getUniqueId().toString();

            if (nationDataManager.hasPendingInvite(playerUUID)) {
                List<String> invitedNations = nationDataManager.getPendingInviteInfo(playerUUID);
                String firstInviteNation = invitedNations.getFirst();
                String firstInviteNationName = nationDataManager.getName(firstInviteNation);

                nationDataManager.removePendingInvite(firstInviteNation, playerUUID);
                sender.sendMessage(configManager.getMessage("invite-denied", sender.getName(), firstInviteNationName, ""));
            } else {
                sender.sendMessage(configManager.getPrefix() + " " + ChatColor.RED + "You have no pending invites!");
            }
        }
    }
}