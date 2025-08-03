package me.thelpro.timeDrainSMP.listeners;

import me.thelpro.timeDrainSMP.TimeDrainSMP;
import me.thelpro.timeDrainSMP.utils.PlayerTime;
import me.thelpro.timeDrainSMP.utils.PlayerTimeFactory;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;

public class PlayerJoinListener implements Listener {

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {

        PlayerTimeFactory factory = TimeDrainSMP.factory;

        if (!event.getPlayer().hasPlayedBefore() || !factory.hasPlayer(event.getPlayer()))
            System.out.println("not in config");
            factory.addPlayer(event.getPlayer());
        System.out.println("starting");
        factory.startDrainTask(event.getPlayer());

        if (!factory.hasTimeLeft(event.getPlayer())) {
            event.getPlayer().kickPlayer("You don't have enough time left");
        }

    }
}