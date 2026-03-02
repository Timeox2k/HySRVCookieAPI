package de.timeox2k.cookieapi.manager;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import de.timeox2k.cookieapi.CookieAPI;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.sql.*;

public class CookieManager {
    private HikariDataSource dataSource;

    public CookieManager() {
        final FileConfiguration configuration = CookieAPI.getInstance().getConfig();
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(configuration.getString("MySQL.host"));
        config.setUsername(configuration.getString("MySQL.username"));
        config.setPassword(configuration.getString("MySQL.password"));
        config.setMaximumPoolSize(10);
        config.setMaxLifetime(600000); // 10 Minuten

        config.setDriverClassName("org.mariadb.jdbc.Driver");

        // Initialize the dataSource
        dataSource = new HikariDataSource(config);

        createCookieTable();
    }

    public HikariDataSource getDataSource() {
        return dataSource;
    }


    private void createCookieTable() {
        String sql = "CREATE TABLE IF NOT EXISTS player_cookies (" +
                "uuid VARCHAR(36) NOT NULL PRIMARY KEY, " +
                "cookies INT DEFAULT 0" +
                ")";

        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
        } catch (SQLException e) {
            e.printStackTrace();
            CookieAPI.getInstance().getLogger().severe("Fehler beim Erstellen der player_cookies Tabelle: " + e.getMessage());
        }
    }

    public void addCoins(Player player, int amount) {
        String sql = "INSERT INTO player_cookies (uuid, cookies) VALUES (?, ?) ON DUPLICATE KEY UPDATE cookies = cookies + ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, player.getUniqueId().toString());
            statement.setInt(2, amount);
            statement.setInt(3, amount);
            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            CookieAPI.getInstance().getLogger().severe("Fehler beim Hinzufügen von Cookies: " + e.getMessage());
        }
    }

    public void deductCoins(Player player, int amount) {
        String sql = "UPDATE player_cookies SET cookies = cookies - ? WHERE uuid = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, amount);
            statement.setString(2, player.getUniqueId().toString());
            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            CookieAPI.getInstance().getLogger().severe("Fehler beim Abziehen von Cookies: " + e.getMessage());
        }
    }

    public int getCoins(Player player) {
        String sql = "SELECT cookies FROM player_cookies WHERE uuid = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, player.getUniqueId().toString());
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt("cookies");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            CookieAPI.getInstance().getLogger().severe("Fehler beim Abrufen der Cookies: " + e.getMessage());
        }
        return 0;
    }

    public boolean hasEnoughCoins(Player player, int amount) {
        return getCoins(player) >= amount;
    }
}