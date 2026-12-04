package org.github.officialbiscuityt.playerGov.managers;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NationDataManager {

    private final JavaPlugin plugin;
    private Connection connection;
    private boolean isMySQL;

    public NationDataManager(JavaPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    private void connect() {
        FileConfiguration config = plugin.getConfig();
        String type = config.getString("database.type", "SQLITE").toUpperCase();
        this.isMySQL = type.equals("MYSQL");

        try {
            if (isMySQL) {
                String host = config.getString("database.host", "localhost");
                int port = config.getInt("database.port", 3306);
                String dbName = config.getString("database.database", "playergov");
                String username = config.getString("database.username", "root");
                String password = config.getString("database.password", "");
                boolean useSSL = config.getBoolean("database.useSSL", false);

                String url = "jdbc:mysql://" + host + ":" + port + "/" + dbName + "?useSSL=" + useSSL + "&autoReconnect=true";
                connection = DriverManager.getConnection(url, username, password);
                plugin.getLogger().info("Connected to MySQL database!");
            } else {
                File dataFolder = new File(plugin.getDataFolder(), "data");
                if (!dataFolder.exists()) {
                    dataFolder.mkdirs();
                }

                File dbFile = new File(dataFolder, "nations.db");
                connection = DriverManager.getConnection("jdbc:sqlite:" + dbFile.getAbsolutePath());
                plugin.getLogger().info("Connected to local SQLite database!");
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to connect to the database! Check your config.yml.");
            e.printStackTrace();
        }
    }

    private void createTables() {
        String idType = isMySQL ? "VARCHAR(64)" : "TEXT";
        String uuidType = isMySQL ? "VARCHAR(36)" : "TEXT";
        String nameType = isMySQL ? "VARCHAR(64)" : "TEXT";

        String nationsTable = "CREATE TABLE IF NOT EXISTS nations (" +
                "id " + idType + " PRIMARY KEY," +
                "name " + nameType + " NOT NULL," +
                "owner " + nameType + " NOT NULL," +
                "owner_uuid " + uuidType + " NOT NULL," +
                "type " + nameType + "," +
                "description TEXT," +
                "balance DOUBLE DEFAULT 0" +
                ");";

        String membersTable = "CREATE TABLE IF NOT EXISTS nation_members (" +
                "nation_id " + idType + " NOT NULL," +
                "member " + uuidType + " NOT NULL," +
                "PRIMARY KEY (nation_id, member)" +
                ");";

        String invitesTable = "CREATE TABLE IF NOT EXISTS nation_invites (" +
                "nation_id " + idType + " NOT NULL," +
                "player_uuid " + uuidType + " NOT NULL," +
                "PRIMARY KEY (nation_id, player_uuid)" +
                ");";

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(nationsTable);
            stmt.execute(membersTable);
            stmt.execute(invitesTable);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Create | Delete | Get | Transfer Nation

    public void createNation(String name, String id, String owner, String ownerUUID) {
        String sql = "INSERT INTO nations (id, name, owner, owner_uuid, balance) VALUES (?, ?, ?, ?, 0)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, name);
            ps.setString(3, owner);
            ps.setString(4, ownerUUID);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteNation(String id) {
        try {
            try (PreparedStatement ps = connection.prepareStatement("DELETE FROM nations WHERE id = ?")) {
                ps.setString(1, id);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = connection.prepareStatement("DELETE FROM nation_members WHERE nation_id = ?")) {
                ps.setString(1, id);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = connection.prepareStatement("DELETE FROM nation_invites WHERE nation_id = ?")) {
                ps.setString(1, id);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void transferNation(String id, String newOwner, String newOwnerUUID) {
        String sql = "UPDATE nations SET owner = ?, owner_uuid = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, newOwner);
            ps.setString(2, newOwnerUUID);
            ps.setString(3, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<String> getNationList() {
        List<String> ids = new ArrayList<>();
        String sql = "SELECT id FROM nations";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ids.add(rs.getString("id"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ids;
    }

    public List<String> getAllNationNames() {
        List<String> nationNames = new ArrayList<>();
        String sql = "SELECT name FROM nations";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String nationName = rs.getString("name");
                if (nationName != null) {
                    nationNames.add(nationName);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return nationNames;
    }

    // Add | Delete members

    public Boolean addMember(String id, String member) {
        String insertKeyword = isMySQL ? "INSERT IGNORE" : "INSERT OR IGNORE";
        String sql = insertKeyword + " INTO nation_members (nation_id, member) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, member);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public void removeMember(String id, String member) {
        String sql = "DELETE FROM nation_members WHERE nation_id = ? AND member = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, member);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Add | Get | Delete Nation Type

    public void addNationType(String id, String type) {
        String sql = "UPDATE nations SET type = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, type);
            ps.setString(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public String getNationType(String id) {
        String sql = "SELECT type FROM nations WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("type");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void delNationType(String type, String id) {
        addNationType(id, null);
    }

    // Add | Get | Delete Nation Description

    public void addNationDescription(String id, String description) {
        String sql = "UPDATE nations SET description = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, description);
            ps.setString(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public String getNationDescription(String id) {
        String sql = "SELECT description FROM nations WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("description");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void delNationDescription(String id) {
        addNationDescription(id, null);
    }

    // Get Automatically created nationId from nation's name

    public String getid(String name) {
        String sql = "SELECT id FROM nations WHERE LOWER(name) = LOWER(?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    // Add | Check | Remove a pending invite
    public void addPendingInvite(String id, String playerUUID) {
        String insertKeyword = isMySQL ? "INSERT IGNORE" : "INSERT OR IGNORE";
        String sql = insertKeyword + " INTO nation_invites (nation_id, player_uuid) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, playerUUID);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public boolean hasPendingInvite(String playerUUID) {
        String sql = "SELECT 1 FROM nation_invites WHERE player_uuid = ? LIMIT 1";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, playerUUID);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    public List getPendingInviteInfo(String playerUUID) {
        List invitedNations = new ArrayList<>();
        String sql = "SELECT nation_id FROM nation_invites WHERE player_uuid = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, playerUUID);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    invitedNations.add(rs.getString("nation_id"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return invitedNations;
    }
    public void removePendingInvite(String Id, String playerUUID) {
        String sql = "DELETE FROM nation_invites WHERE nation_id = ? AND player_uuid = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, Id);
            ps.setString(2, playerUUID);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    // Gets a player's owned nations
    public List getOwnedNations(String ownerUUID) {
        List ownedNations = new ArrayList<>();
        String sql = "SELECT name FROM nations WHERE owner_uuid = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, ownerUUID);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String nationName = rs.getString("name");
                    if (nationName != null) {
                        ownedNations.add(nationName);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ownedNations;
    }
    // Gets a player's owned nation ids
    public List getOwnedNationsId(String ownerUUID) {
        List ownedNations = new ArrayList<>();
        String sql = "SELECT id FROM nations WHERE LOWER(owner_uuid) = LOWER(?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, ownerUUID);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ownedNations.add(rs.getString("id"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ownedNations;
    }
    // Nation Treasury
    public void addBalance(String id, double amount) {
        double addAmount = getBalance(id) + amount;
        if (addAmount < Bukkit.getPluginManager().getPlugin("PlayerGov").getConfig().getDouble("economy.balanceMax")) {
            setBalance(id, addAmount);
        }
    }
    public void removeBalance(String id, double amount) {
        double removeAmount = getBalance(id) - amount;
        if (removeAmount > Bukkit.getPluginManager().getPlugin("PlayerGov").getConfig().getDouble("economy.balanceMin")) {
            setBalance(id, removeAmount);
        }
    }
    private void setBalance(String id, double balance) {
        String sql = "UPDATE nations SET balance = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setDouble(1, balance);
            ps.setString(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public Double getBalance(String id) {
        String sql = "SELECT balance FROM nations WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("balance");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }
    // Gets the amount of nation's a player owns
    public int getOwnedNationAmount(String ownerUUID) {
        String sql = "SELECT COUNT(*) AS count FROM nations WHERE owner_uuid = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, ownerUUID);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("count");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
    // Gets list of member's ids for a nation
    public List getMemberIds(String id) {
        List members = new ArrayList<>();
        String sql = "SELECT member FROM nation_members WHERE nation_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    members.add(rs.getString("member"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return members;
    }
    // Gets a nation's name from id
    public String getName(String id) {
        String sql = "SELECT name FROM nations WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("name");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    // Gets a nation's owner
    public String getOwner(String id) {
        String sql = "SELECT owner FROM nations WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("owner");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    // Gets a nation's ownerId
    public String getOwnerUUID(String id) {
        String sql = "SELECT owner_uuid FROM nations WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("owner_uuid");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    // Gets whether a nation exists
    public boolean exists(String id) {
        String sql = "SELECT 1 FROM nations WHERE id = ? LIMIT 1";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    // Kept for backwards compatibility with your other classes
    public void save() {
// SQL saves automatically on every query
    }
    public void reload() {
        close();
        connect();
        if (connection != null) {
            createTables();
        }
    }
}