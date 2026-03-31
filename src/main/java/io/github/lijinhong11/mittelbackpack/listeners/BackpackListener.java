package io.github.lijinhong11.mittelbackpack.listeners;

import io.github.lijinhong11.mittelbackpack.MittelBackPack;
import io.github.lijinhong11.mittelbackpack.api.objects.Backpack;
import io.github.lijinhong11.mittelbackpack.api.objects.BackpackContents;
import io.github.lijinhong11.mittelbackpack.api.objects.ItemBackpack;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BackpackListener implements Listener {
    private static final Map<Inventory, UUID> OPEN_BACKPACKS = new HashMap<>();
    private static final Map<UUID, Long> OPEN_COOLDOWN = new HashMap<>();

    private static final long OPEN_INTERVAL = 200L;

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void openBackpack(PlayerInteractEvent e) {
        if (e.getHand() != EquipmentSlot.HAND) {
            return;
        }

        ItemStack item = e.getItem();
        if (item == null) {
            return;
        }

        if (!MittelBackPack.getInstance().getItemManager().isBackpack(item)) {
            return;
        }

        Player player = e.getPlayer();

        ItemBackpack backpackItem = MittelBackPack.getInstance().getItemManager().getItemBackpackByItem(item);
        if (backpackItem == null) {
            return;
        }

        long now = System.currentTimeMillis();
        long last = OPEN_COOLDOWN.getOrDefault(player.getUniqueId(), 0L);
        if (now - last < OPEN_INTERVAL) {
            e.setCancelled(true);
            return;
        }
        OPEN_COOLDOWN.put(player.getUniqueId(), now);

        UUID uuid = MittelBackPack.getInstance().getItemManager().getBackpackUUID(item);

        Backpack backpack;
        if (uuid == null) {
            uuid = UUID.randomUUID();
            backpack = MittelBackPack.getInstance().getBackpackManager().createBackpack(uuid);

            ItemStack newItem = MittelBackPack.getInstance().getItemManager().createBackpackItem(backpackItem.id(),
                    uuid);
            player.getInventory().setItemInMainHand(newItem);
        } else {
            backpack = MittelBackPack.getInstance().getBackpackManager().getBackpackByUUID(uuid);

            if (backpack == null) {
                backpack = MittelBackPack.getInstance().getBackpackManager().createBackpack(uuid);
            }
        }

        BackpackContents contents = backpack.getContents();
        Inventory inv = Bukkit.createInventory(player, 54, "");

        contents.forEach((slot, stack) -> {
            if (slot >= 0 && slot < inv.getSize() && stack != null) {
                inv.setItem(slot, stack);
            }
        });

        OPEN_BACKPACKS.put(inv, backpack.getUUID());
        player.openInventory(inv);
        e.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void closeBackpack(InventoryCloseEvent e) {
        Inventory inv = e.getInventory();
        UUID uuid = OPEN_BACKPACKS.remove(inv);
        if (uuid == null) {
            return;
        }

        Backpack backpack = MittelBackPack.getInstance().getBackpackManager().getBackpackByUUID(uuid);
        if (backpack == null) {
            return;
        }

        BackpackContents contents = new BackpackContents();
        for (int i = 0; i < inv.getSize(); i++) {
            ItemStack item = inv.getItem(i);
            if (item != null) {
                contents.put(i, item);
            }
        }

        backpack.setContents(contents);
        MittelBackPack.getInstance().getBackpackManager().saveBackpack(backpack);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent e) {
        Inventory top = e.getView().getTopInventory();
        if (!OPEN_BACKPACKS.containsKey(top)) {
            return;
        }

        ItemStack current = e.getCurrentItem();
        ItemStack cursor = e.getCursor();

        if (isBackpackItem(current) || isBackpackItem(cursor)) {
            e.setCancelled(true);

            if (e.getWhoClicked() instanceof Player player) {
                MittelBackPack.getInstance()
                        .getLanguageManager()
                        .sendMessage(player, "backpack.cannot-put-backpack");
            }
        }
    }

    private boolean isBackpackItem(ItemStack item) {
        if (item == null) {
            return false;
        }

        return MittelBackPack.getInstance().getItemManager().isBackpack(item);
    }
}
