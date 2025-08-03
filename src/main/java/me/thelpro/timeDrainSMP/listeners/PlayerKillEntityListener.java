package me.thelpro.timeDrainSMP.listeners;

import me.thelpro.timeDrainSMP.TimeDrainSMP;
import me.thelpro.timeDrainSMP.utils.PlayerTimeFactory;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;

public class PlayerKillEntityListener implements Listener {

    TimeDrainSMP plugin = TimeDrainSMP.instance;
    FileConfiguration config = plugin.getConfig();

    PlayerTimeFactory factory = TimeDrainSMP.factory;

    @EventHandler
    public void onPlayerKillEntity(EntityDeathEvent event) {
        if (event.getEntity() instanceof Player victim) {
            System.out.println("player dead");

            if (victim.getKiller() == null) {
                System.out.println("null killer");
                long currentTimeMs = factory.getTimeLeft(victim) * 1000L;
                double percentToRemove = config.getDouble("time-adds.player-death");
                int secondsToRemove = (int) Math.round((currentTimeMs / 1000.0) * (percentToRemove / 100.0));
                factory.removeTime(victim, secondsToRemove);
            }

            if (victim.getKiller() != null) {
                long currentTimeMs = factory.getTimeLeft(victim) * 1000L;
                double percentToGive = config.getDouble("time-adds.player-to-player");
                int secondsToGive = (int) Math.round((currentTimeMs / 1000.0) * (percentToGive / 100.0));
                factory.addTime(victim.getKiller(), secondsToGive);
            }

            return;
        }

        Player killer = event.getEntity().getKiller();

        if (killer == null) return;

        EntityType type = event.getEntityType();

        if (type == EntityType.ENDER_DRAGON) {
            factory.addTime(killer, config.getInt("time-adds.ender-dragon"));
        } else if (type == EntityType.WARDEN) {
            factory.addTime(killer, config.getInt("time-adds.warden"));
        } else if (type == EntityType.WITHER) {
            factory.addTime(killer, config.getInt("time-adds.wither"));
        } else if (PlayerTimeFactory.PASSIVE_MOBS.contains(type)) {
            factory.addTime(killer, config.getInt("time-adds.passive"));
        } else if (PlayerTimeFactory.AGGRESSIVE_MOBS.contains(type)) {
            factory.addTime(killer, config.getInt("time-adds.aggressive"));
        } else if (PlayerTimeFactory.OTHER_MOBS.contains(type)) {
            factory.addTime(killer, config.getInt("time-adds.other"));
        } else if (PlayerTimeFactory.OTHER_ENTITIES.contains(type)) {
            factory.addTime(killer, config.getInt("time-adds.misc"));
        }
    }

}
