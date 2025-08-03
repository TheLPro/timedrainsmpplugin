package me.thelpro.timeDrainSMP.utils;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

public class PlayerTime {

    Player player;
    PlayerTimeFactory factory;

    public PlayerTime(Player player) {
        this.player = player;
        factory = new PlayerTimeFactory();
    }



}