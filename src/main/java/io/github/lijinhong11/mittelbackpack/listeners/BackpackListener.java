package io.github.lijinhong11.mittelbackpack.listeners;

import io.github.lijinhong11.mittelbackpack.MittelBackPack;
import io.github.lijinhong11.mittelbackpack.api.objects.Backpack;
import io.github.lijinhong11.mittelbackpack.api.objects.ItemBackpack;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

public class BackpackListener implements Listener {
    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void openBackpack(PlayerInteractEvent e) {
        if (e.getHand() != EquipmentSlot.HAND) {
            return;
        }

        ItemStack item = e.getItem();

        if (!MittelBackPack.getInstance().getItemManager().isBackpack(item)) {
            return;
        }

        if (item == null) {
            return;
        }

        ItemBackpack backpackItem = MittelBackPack.getInstance().getItemManager().getItemBackpackByItem(item);
        UUID uuid = MittelBackPack.getInstance().getItemManager().getBackpackUUID(item);

        if (backpackItem == null) {
            return;
        }

        Backpack backpack;
        if (uuid == null) {
            backpack = MittelBackPack.getInstance().getBackpackManager().createBackpack(UUID.randomUUID());
        } else {
            backpack = MittelBackPack.getInstance().getBackpackManager().getBackpackByUUID(uuid);

            if (backpack == null) {
                backpack = MittelBackPack.getInstance().getBackpackManager().createBackpack(uuid);
            }
        }


    }
}
