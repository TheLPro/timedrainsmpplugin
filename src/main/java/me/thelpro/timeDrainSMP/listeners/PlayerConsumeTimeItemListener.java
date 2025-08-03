package me.thelpro.timeDrainSMP.listeners;

import me.thelpro.timeDrainSMP.TimeDrainSMP;
import me.thelpro.timeDrainSMP.utils.PlayerTimeFactory;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.persistence.PersistentDataType;

public class PlayerConsumeTimeItemListener implements Listener {

    TimeDrainSMP plugin = TimeDrainSMP.instance;
    PlayerTimeFactory factory = TimeDrainSMP.factory;

    @EventHandler
    public void interactEvent(PlayerInteractEvent event) {

        Player player = event.getPlayer();

        if (event.getItem().getItemMeta().getPersistentDataContainer().has(new NamespacedKey(TimeDrainSMP.instance, "is_time_item"), PersistentDataType.INTEGER)) {
            int secondsToAdd = event.getItem().getItemMeta().getPersistentDataContainer().get(new NamespacedKey(TimeDrainSMP.instance, "time_value"), PersistentDataType.INTEGER);
            factory.addTime(player, secondsToAdd);
            event.setCancelled(true);
            player.getInventory().removeItem(event.getItem());
        }

    }

}