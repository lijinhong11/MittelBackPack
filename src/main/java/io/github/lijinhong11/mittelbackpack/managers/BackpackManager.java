package io.github.lijinhong11.mittelbackpack.managers;

import io.github.lijinhong11.mdatabase.DatabaseConnection;
import io.github.lijinhong11.mdatabase.sql.conditions.Conditions;
import io.github.lijinhong11.mittelbackpack.api.objects.Backpack;
import io.github.lijinhong11.mittelbackpack.api.objects.BackpackContents;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class BackpackManager {
    private final Map<UUID, Backpack> backpacks = new HashMap<>();

    private final DatabaseConnection connection;

    public BackpackManager(DatabaseConnection connection) {
        this.connection = connection;
        load();
    }

    private void load() {
        try {
            List<Backpack> list = connection.selectMulti(Backpack.class);
            list.forEach(l -> backpacks.put(l.getUUID(), l));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void close() {
        saveAll();
        try {
            this.connection.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void saveAll() {
        for (Backpack backpack : backpacks.values()) {
            try {
                connection.insertObject(Backpack.class, backpack, true);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public @Nullable Backpack getBackpackByUUID(@NotNull UUID uuid) {
        return backpacks.get(uuid);
    }

    public @NotNull Backpack createBackpack(@NotNull UUID uuid) {
        if (backpacks.containsKey(uuid)) {
            return backpacks.get(uuid);
        }

        Backpack backpack = new Backpack(uuid, new BackpackContents());
        backpacks.put(uuid, backpack);
        saveBackpack(backpack);
        return backpack;
    }

    public @NotNull Backpack createBackpack(UUID uuid, BackpackContents contents) {
        if (backpacks.containsKey(uuid)) {
            Backpack existing = backpacks.get(uuid);
            existing.setContents(contents);
            saveBackpack(existing);
            return existing;
        }

        Backpack backpack = new Backpack(uuid, contents);
        backpacks.put(uuid, backpack);
        saveBackpack(backpack);
        return backpack;
    }

    public void saveBackpack(Backpack backpack) {
        try {
            connection.insertObject(Backpack.class, backpack, true);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save backpack: " + backpack.getUUID(), e);
        }
    }

    public void deleteBackpack(UUID uuid) {
        Backpack backpack = backpacks.remove(uuid);
        if (backpack != null) {
            try {
                connection.deleteObject(Backpack.class, Conditions.eq("uuid", uuid));
            } catch (SQLException e) {
                throw new RuntimeException("Failed to delete backpack: " + uuid, e);
            }
        }
    }

    public boolean hasBackpack(UUID uuid) {
        return backpacks.containsKey(uuid);
    }
}
