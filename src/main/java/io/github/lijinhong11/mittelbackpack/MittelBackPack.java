package io.github.lijinhong11.mittelbackpack;

import io.github.lijinhong11.mdatabase.DatabaseConnection;
import io.github.lijinhong11.mdatabase.DatabaseParameters;
import io.github.lijinhong11.mdatabase.enums.DatabaseType;
import io.github.lijinhong11.mdatabase.impl.SQLConnections;
import io.github.lijinhong11.mittelbackpack.managers.BackpackManager;
import io.github.lijinhong11.mittelbackpack.managers.ItemManager;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public class MittelBackPack extends JavaPlugin {
    private static MittelBackPack instance;

    private BackpackManager backpackManager;
    private ItemManager itemManager;

    @Override
    public void onLoad() {
        instance = this;
    }

    @Override
    public void onEnable() {
        DatabaseConnection databaseConnection = readDatabase();

        backpackManager = new BackpackManager(databaseConnection);
        itemManager = new ItemManager();
    }

    private DatabaseConnection readDatabase() {
        ConfigurationSection cs = getConfig().getConfigurationSection("database");
        String typeStr = cs.getString("type");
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

        return switch (type) {
            case SQLITE -> SQLConnections.sqlite(file.getAbsolutePath(), new DatabaseParameters());
            case MYSQL -> SQLConnections.mysql(host, port, database, username, password, new DatabaseParameters());
            case MARIADB -> SQLConnections.mariadb(host, port, database, username, password, new DatabaseParameters());
            case POSTGRESQL -> SQLConnections.postgresql(host, port, database, username, password, new DatabaseParameters());
        };
    }

    @Override
    public void onDisable() {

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
}
