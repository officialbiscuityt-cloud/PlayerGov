package org.github.officialbiscuityt.playerGov.hooks;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.github.officialbiscuityt.playerGov.PlayerGov;
import org.github.officialbiscuityt.playerGov.managers.NationDataManager;
import org.jetbrains.annotations.NotNull;

public class PlaceHolderAPIExpansion extends PlaceholderExpansion {

    private final PlayerGov plugin;
    private final NationDataManager nationDataManager;

    public PlaceHolderAPIExpansion(PlayerGov plugin, NationDataManager nationDataManager) {
        this.plugin = plugin;
        this.nationDataManager = nationDataManager;
    }

    @Override
    public @NotNull String getAuthor() {
        return "BiscuitPlays";
    }

    @Override
    public @NotNull String getIdentifier() {
        return "playergov"; // Used as %playergov_<params>% (PAPI lowercases this automatically)
    }

    @Override
    public @NotNull String getVersion() {
        return plugin.getDescription().getVersion(); // Syncs automatically with plugin.yml
    }

    @Override
    public boolean persist() {
        return true; // Prevents /papi reload from unregistering your internal expansion
    }

    @Override
    public String onRequest(OfflinePlayer player, @NotNull String params) {
        if (player == null) {
            return "";
        }

        // Matches
        if (params.equalsIgnoreCase("nation_amount")) {
            return String.valueOf(nationDataManager.getOwnedNationAmount(player.getUniqueId().toString()));
        }

        return null; // Placeholder is unknown by the expansion
    }
}