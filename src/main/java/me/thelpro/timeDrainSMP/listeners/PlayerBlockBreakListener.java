package me.thelpro.timeDrainSMP.listeners;

import me.thelpro.timeDrainSMP.TimeDrainSMP;
import me.thelpro.timeDrainSMP.utils.PlayerTimeFactory;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

public class PlayerBlockBreakListener implements Listener {

    TimeDrainSMP plugin = TimeDrainSMP.instance;
    FileConfiguration config = plugin.getConfig();

    PlayerTimeFactory factory = TimeDrainSMP.factory;

    @EventHandler
    public void onPlayerBlockBreak(BlockBreakEvent event) {

        if (event.isCancelled()) return;

        Material material = event.getBlock().getType();

        if (PlayerTimeFactory.BLOCK_TIME_REWARDS.containsKey(material)) {
            factory.addTime(event.getPlayer(), PlayerTimeFactory.BLOCK_TIME_REWARDS.get(material));
        }

    }

}