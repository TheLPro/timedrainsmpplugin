package me.thelpro.timeDrainSMP.items;

import me.thelpro.timeDrainSMP.TimeDrainSMP;
import me.thelpro.timeDrainSMP.utils.PlayerTimeFactory;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

public class ItemMaker {

    TimeDrainSMP plugin = TimeDrainSMP.instance;
    PlayerTimeFactory factory = TimeDrainSMP.factory;
    FileConfiguration config = plugin.getConfig();

    Player giver;
    int seconds;

    public ItemMaker(Player giver, int seconds) {
        this.giver = giver;
        this.seconds = seconds;
    }

    public void giveItem() {

        ItemStack item = new ItemStack(Enum.valueOf(Material.class, config.getString("time-item.material")));
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', config.getString("time-item.name").replace("%player%", giver.getName()).replace("%time%", factory.parseSeconds(seconds))));

        List<String> lore = new ArrayList<>();

        for (String raw : config.getStringList("time-item.lore")) {
            raw = raw.replace("%player%", giver.getName());
            raw = raw.replace("%time%", factory.parseSeconds(seconds));
            raw = ChatColor.translateAlternateColorCodes('&', raw);
            lore.add(raw);
        }

        meta.setLore(lore);

        NamespacedKey key = new NamespacedKey(plugin, "time_value");
        meta.getPersistentDataContainer().set(key, PersistentDataType.INTEGER, seconds);

        NamespacedKey key2 = new NamespacedKey(plugin, "is_time_item");
        meta.getPersistentDataContainer().set(key2, PersistentDataType.INTEGER, 1);

        item.setItemMeta(meta);

        giver.getInventory().addItem(item);

    }

}