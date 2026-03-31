package io.github.lijinhong11.mittelbackpack.managers;

import io.github.lijinhong11.mdatabase.serialization.ObjectConverter;
import io.github.lijinhong11.mittelbackpack.api.objects.BackpackContents;
import io.github.lijinhong11.mittellib.item.MittelItem;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public class BackpackContentsConverter implements ObjectConverter<BackpackContents> {
    @Override
    public BackpackContents convert(Object o) {
        if (o instanceof String s) {
            if (s.isEmpty()) {
                return new BackpackContents();
            }

            YamlConfiguration config = new YamlConfiguration();
            try {
                config.loadFromString(decompressString(s));
            } catch (InvalidConfigurationException e) {
                throw new RuntimeException("Failed to deserialize BackpackContents", e);
            }

            Map<Integer, ItemStack> map = new HashMap<>();
            for (String key : config.getKeys(false)) {
                int slot;
                try {
                    slot = Integer.parseInt(key);
                } catch (NumberFormatException ex) {
                    continue;
                }

                ConfigurationSection cs = config.getConfigurationSection(key);
                if (cs == null) {
                    continue;
                }

                MittelItem mi = MittelItem.readFromSection(cs);
                ItemStack item = mi.get();
                map.put(slot, item);
            }

            return new BackpackContents(map);
        }

        if (o instanceof BackpackContents bc) {
            return bc;
        }

        return new BackpackContents();
    }

    @Override
    public Object convertBack(BackpackContents backpackContents) {
        if (backpackContents == null || backpackContents.isEmpty()) {
            return "";
        }

        YamlConfiguration config = new YamlConfiguration();

        backpackContents.forEach((slot, item) -> {
            if (item == null) {
                return;
            }

            MittelItem mi = new MittelItem(item);
            ConfigurationSection cs = config.createSection(String.valueOf(slot));
            mi.write(cs);
        });

        String yaml = config.saveToString();
        return compressString(yaml);
    }

    @Override
    public String getSqlType() {
        return "TEXT";
    }

    private static String compressString(String input) {
        if (input.isEmpty()) {
            return "";
        }

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             GZIPOutputStream gzip = new GZIPOutputStream(baos)) {
            gzip.write(input.getBytes(StandardCharsets.UTF_8));
            gzip.finish();
            return Base64.getEncoder().encodeToString(baos.toByteArray());
        } catch (IOException e) {
            throw new RuntimeException("Failed to compress BackpackContents", e);
        }
    }

    private static String decompressString(String input) {
        if (input.isEmpty()) {
            return "";
        }

        byte[] compressed = Base64.getDecoder().decode(input);
        try (ByteArrayInputStream bais = new ByteArrayInputStream(compressed);
             GZIPInputStream gzip = new GZIPInputStream(bais);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            byte[] buffer = new byte[256];
            int len;
            while ((len = gzip.read(buffer)) != -1) {
                baos.write(buffer, 0, len);
            }

            return baos.toString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Failed to decompress BackpackContents", e);
        }
    }
}
