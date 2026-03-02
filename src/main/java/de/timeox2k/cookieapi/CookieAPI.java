package de.timeox2k.cookieapi;

import de.timeox2k.cookieapi.manager.CookieManager;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class CookieAPI extends JavaPlugin {

    private static CookieAPI instance;
    private CookieManager databaseManager;

    @Override
    public void onEnable() {
        final PluginManager pluginManager = getServer().getPluginManager();

        instance = this;

        final FileConfiguration config = getConfig();

        getConfig().addDefault("MySQL.host", "localhost");
        getConfig().addDefault("MySQL.username", "root");
        getConfig().addDefault("MySQL.password", "password");
        config.options().copyDefaults(true);
        saveConfig();

        databaseManager = new CookieManager();

        saveConfig();
    }

    public CookieManager getDatabaseManager() {
        return databaseManager;
    }

    @Override
    public void onDisable() {
        getDatabaseManager().getDataSource().close();

    }

    public static CookieAPI getInstance() {
        return instance;
    }
}