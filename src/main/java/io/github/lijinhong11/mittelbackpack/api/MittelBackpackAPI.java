package io.github.lijinhong11.mittelbackpack.api;

import io.github.lijinhong11.mittelbackpack.MittelBackPack;
import io.github.lijinhong11.mittelbackpack.api.objects.Backpack;
import io.github.lijinhong11.mittelbackpack.api.objects.BackpackContents;
import io.github.lijinhong11.mittelbackpack.api.objects.ItemBackpack;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * @author lijinhong11
 * @version 1.0
 */
public class MittelBackpackAPI {
    @Nullable
    public static Backpack getBackpack(@NotNull UUID uuid) {
        return MittelBackPack.getInstance().getBackpackManager().getBackpackByUUID(uuid);
    }
    
    @NotNull
    public static Backpack createBackpack(@NotNull UUID uuid) {
        return MittelBackPack.getInstance().getBackpackManager().createBackpack(uuid);
    }
    
    @NotNull
    public static Backpack createBackpack(@NotNull UUID uuid, @NotNull BackpackContents contents) {
        return MittelBackPack.getInstance().getBackpackManager().createBackpack(uuid, contents);
    }
    
    public static void saveBackpack(@NotNull Backpack backpack) {
        MittelBackPack.getInstance().getBackpackManager().saveBackpack(backpack);
    }
    
    public static void deleteBackpack(@NotNull UUID uuid) {
        MittelBackPack.getInstance().getBackpackManager().deleteBackpack(uuid);
    }
    
    public static boolean hasBackpack(@NotNull UUID uuid) {
        return MittelBackPack.getInstance().getBackpackManager().hasBackpack(uuid);
    }
    
    public static void registerBackpackItem(@NotNull String id, @NotNull ItemStack item) {
        MittelBackPack.getInstance().getItemManager().registerBackpack(new ItemBackpack(id, item));
    }
    
    @Nullable
    public static ItemBackpack getBackpackItem(@NotNull String id) {
        return MittelBackPack.getInstance().getItemManager().getItemBackpack(id);
    }
    
    public static boolean isBackpackItem(@Nullable ItemStack item) {
        return MittelBackPack.getInstance().getItemManager().isBackpack(item);
    }

    @Nullable
    public static UUID getBackpackUUID(@Nullable ItemStack item) {
        return MittelBackPack.getInstance().getItemManager().getBackpackUUID(item);
    }

    @Nullable
    public static String getBackpackItemId(@Nullable ItemStack item) {
        return MittelBackPack.getInstance().getItemManager().getBackpackId(item);
    }
    
    @NotNull
    public static ItemStack createBackpackItem(@NotNull String id, @NotNull UUID backpackUUID) {
        return MittelBackPack.getInstance().getItemManager().createBackpackItem(id, backpackUUID);
    }
    
    @Nullable
    public static Backpack getBackpackFromItem(@Nullable ItemStack item) {
        if (!isBackpackItem(item)) {
            return null;
        }

        UUID uuid = getBackpackUUID(item);
        if (uuid == null) {
            return null;
        }

        return getBackpack(uuid);
    }
}
