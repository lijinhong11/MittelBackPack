package io.github.lijinhong11.mittelbackpack.listeners;

import io.github.lijinhong11.mittelbackpack.MittelBackPack;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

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


    }
}
