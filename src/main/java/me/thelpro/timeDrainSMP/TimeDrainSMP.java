package me.thelpro.timeDrainSMP;

import me.thelpro.timeDrainSMP.commands.MainCommand;
import me.thelpro.timeDrainSMP.listeners.PlayerBlockBreakListener;
import me.thelpro.timeDrainSMP.listeners.PlayerConsumeTimeItemListener;
import me.thelpro.timeDrainSMP.listeners.PlayerJoinListener;
import me.thelpro.timeDrainSMP.listeners.PlayerKillEntityListener;
import me.thelpro.timeDrainSMP.utils.DataFile;
import me.thelpro.timeDrainSMP.utils.PlayerTimeFactory;
import org.bukkit.plugin.java.JavaPlugin;

public final class TimeDrainSMP extends JavaPlugin {

    public static DataFile dataFile;
    public static TimeDrainSMP instance;
    public static PlayerTimeFactory factory;

    @Override
    public void onEnable() {

        saveDefaultConfig();
        reloadConfig();
        dataFile = new DataFile(this);

        instance = this;

        factory = new PlayerTimeFactory();

        getServer().getPluginManager().registerEvents(new PlayerJoinListener(), this);
        getServer().getPluginManager().registerEvents(new PlayerKillEntityListener(), this);
        getServer().getPluginManager().registerEvents(new PlayerBlockBreakListener(), this);
        getServer().getPluginManager().registerEvents(new PlayerConsumeTimeItemListener(), this);

        getCommand("timedrain").setExecutor(new MainCommand());

    }
}