package io.github.lijinhong11.mittelbackpack.api.objects;

import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

public class BackpackContents extends HashMap<Integer, ItemStack> {
    public BackpackContents() {}

    public BackpackContents(Map<Integer, ItemStack> map) {
        this.putAll(map);
    }
}
