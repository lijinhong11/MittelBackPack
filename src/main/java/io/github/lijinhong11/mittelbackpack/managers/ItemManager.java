package io.github.lijinhong11.mittelbackpack.managers;

import io.github.lijinhong11.mittelbackpack.MittelBackPack;
import io.github.lijinhong11.mittelbackpack.api.objects.ItemBackpack;
import io.github.lijinhong11.mittellib.item.MittelItem;
import io.github.lijinhong11.mittellib.message.MessageReplacement;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ItemManager {
    private static final NamespacedKey BACKPACK_KEY = new NamespacedKey(MittelBackPack.getInstance(), "backpack_item");
    private static final NamespacedKey UUID_KEY = new NamespacedKey(MittelBackPack.getInstance(), "uuid");

    private final Map<String, ItemBackpack> items = new HashMap<>();

    public ItemManager() {
        load();
    }

    private void load() {
        File file = new File(MittelBackPack.getInstance().getDataFolder(), "backpacks.yml");
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);

        for (String id : config.getKeys(false)) {
            ConfigurationSection cs = config.getConfigurationSection(id);
            if (cs == null) {
                continue;
            }

            ConfigurationSection item = cs.getConfigurationSection("item");
            if (item == null) {
                MittelBackPack.getInstance()
                        .getLanguageManager()
                        .sendMessage(Bukkit.getConsoleSender(), "backpack.no-item", MessageReplacement.replace("%id%", id));
                continue;
            }

            boolean requireRenaming = cs.getBoolean("requireRenaming", false);

            MittelItem mi = MittelItem.readFromSection(item);

            ItemBackpack ib = new ItemBackpack(id, mi.get(), requireRenaming);

            items.put(id, ib);
        }
    }

    public void registerBackpack(@NotNull ItemBackpack itemBackpack) {
        items.put(itemBackpack.id(), itemBackpack);
    }

    public @Nullable ItemBackpack getItemBackpack(@NotNull String id) {
        return items.get(id);
    }

    public @Nullable ItemBackpack getItemBackpackByItem(@NotNull ItemStack item) {
        PersistentDataContainer pdc = item.getItemMeta().getPersistentDataContainer();
        if (!pdc.has(BACKPACK_KEY)) {
            return null;
        }

        String k = pdc.get(BACKPACK_KEY, PersistentDataType.STRING);

        return items.get(k);
    }

    public boolean isBackpack(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        return pdc.has(BACKPACK_KEY);
    }

    public @Nullable UUID getBackpackUUID(@NotNull ItemStack item) {
        if (!isBackpack(item)) {
            return null;
        }

        ItemMeta meta = item.getItemMeta();
        PersistentDataContainer pdc = meta.getPersistentDataContainer();

        if (!pdc.has(BACKPACK_KEY)) {
            return null;
        }

        String uuidStr = pdc.get(UUID_KEY, PersistentDataType.STRING);

        if (uuidStr == null) {
            return null;
        }

        try {
            return UUID.fromString(uuidStr);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public @Nullable String getBackpackId(ItemStack item) {
        if (!isBackpack(item)) {
            return null;
        }

        ItemMeta meta = item.getItemMeta();
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        return pdc.get(BACKPACK_KEY, PersistentDataType.STRING);
    }

    public @NotNull ItemStack createBackpackItem(String id, UUID backpackUUID) {
        ItemBackpack itemBackpack = items.get(id);
        if (itemBackpack == null) {
            throw new IllegalArgumentException("Backpack item with id '" + id + "' is not registered");
        }

        ItemStack item = itemBackpack.item().clone();
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            throw new IllegalStateException("ItemStack must have ItemMeta");
        }

        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        pdc.set(BACKPACK_KEY, PersistentDataType.STRING, id);
        pdc.set(UUID_KEY, PersistentDataType.STRING, backpackUUID.toString());

        item.setItemMeta(meta);
        return item;
    }
}
