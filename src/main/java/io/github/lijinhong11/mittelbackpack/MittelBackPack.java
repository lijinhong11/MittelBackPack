package io.github.lijinhong11.mittelbackpack;

import io.github.lijinhong11.mdatabase.DatabaseConnection;
import io.github.lijinhong11.mdatabase.DatabaseParameters;
import io.github.lijinhong11.mdatabase.enums.DatabaseType;
import io.github.lijinhong11.mdatabase.impl.DatabaseConnections;
import io.github.lijinhong11.mittelbackpack.managers.BackpackManager;
import io.github.lijinhong11.mittelbackpack.managers.ItemManager;
import io.github.lijinhong11.mittelbackpack.listeners.BackpackListener;
import io.github.lijinhong11.mittellib.MittelLib;
import io.github.lijinhong11.mittellib.message.LanguageManager;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public class MittelBackPack extends JavaPlugin {
    private static MittelBackPack instance;

    private LanguageManager languageManager;
    private BackpackManager backpackManager;
    private ItemManager itemManager;

    @Override
    public void onLoad() {
        instance = this;
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();
        DatabaseConnection databaseConnection = readDatabase();

        languageManager = MittelLib.getInstance().getLanguageManager(this);
        backpackManager = new BackpackManager(databaseConnection);
        itemManager = new ItemManager();

        getServer().getPluginManager().registerEvents(new BackpackListener(), this);

        getLogger().info("MittelBackPack v" + getDescription().getVersion() + " is enabled!");
    }

    private DatabaseConnection readDatabase() {
        ConfigurationSection cs = getConfig().getConfigurationSection("database");
        String typeStr = cs.getString("type", "null");
        DatabaseType type = DatabaseType.getByName(typeStr);
        if (type == null) {
            getLogger().severe("Failed to read the database type: " + typeStr + ", fallback to SQLITE.");
            type = DatabaseType.SQLITE;
        }

        String host = cs.getString("host");
        int port = cs.getInt("port");
        String database = cs.getString("database");
        String username = cs.getString("username");
        String password = cs.getString("password");

        File file = new File(getDataFolder(), "data.db");

        return DatabaseConnections.createByType(type, file, host, port, database, username, password, new DatabaseParameters());
    }

    @Override
    public void onDisable() {
        backpackManager.close();

        getLogger().info("MittelBackPack is disabled!");
    }

    public static MittelBackPack getInstance() {
        return instance;
    }

    public BackpackManager getBackpackManager() {
        return backpackManager;
    }

    public ItemManager getItemManager() {
        return itemManager;
    }

    public LanguageManager getLanguageManager() {
        return languageManager;
    }
}
