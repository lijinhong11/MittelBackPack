package io.github.lijinhong11.mittelbackpack.api.objects;

import org.bukkit.inventory.ItemStack;

public record ItemBackpack(String id, ItemStack item, boolean requireRenaming) {

}
