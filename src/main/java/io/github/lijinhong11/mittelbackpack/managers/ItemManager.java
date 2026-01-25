package io.github.lijinhong11.mittelbackpack.managers;

import io.github.lijinhong11.mittelbackpack.MittelBackPack;
import io.github.lijinhong11.mittelbackpack.api.objects.ItemBackpack;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ItemManager {
    private static final NamespacedKey BACKPACK_KEY = new NamespacedKey(MittelBackPack.getInstance(), "backpack_item");
    private static final NamespacedKey UUID_KEY = new NamespacedKey(MittelBackPack.getInstance(), "uuid");
    private static final NamespacedKey BACKPACK_ID_KEY = new NamespacedKey(MittelBackPack.getInstance(), "backpack_id");

    private final Map<String, ItemBackpack> items = new HashMap<>();

    public void registerBackpack(ItemBackpack itemBackpack) {
        items.put(itemBackpack.id(), itemBackpack);
    }

    public @Nullable ItemBackpack getItemBackpack(String id) {
        return items.get(id);
    }

    public boolean isBackpack(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        return pdc.has(BACKPACK_KEY);
    }

    public @Nullable UUID getBackpackUUID(ItemStack item) {
        if (!isBackpack(item)) {
            return null;
        }

        ItemMeta meta = item.getItemMeta();
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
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
        return pdc.get(BACKPACK_ID_KEY, PersistentDataType.STRING);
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
        pdc.set(BACKPACK_KEY, PersistentDataType.BOOLEAN, true);
        pdc.set(UUID_KEY, PersistentDataType.STRING, backpackUUID.toString());
        pdc.set(BACKPACK_ID_KEY, PersistentDataType.STRING, id);

        item.setItemMeta(meta);
        return item;
    }
}
