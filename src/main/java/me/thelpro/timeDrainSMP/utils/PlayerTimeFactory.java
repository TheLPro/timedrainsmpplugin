package me.thelpro.timeDrainSMP.utils;

import me.thelpro.timeDrainSMP.TimeDrainSMP;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class PlayerTimeFactory {
    private final TimeDrainSMP plugin = TimeDrainSMP.instance;
    private final FileConfiguration config = plugin.getConfig();
    private final DataFile dataFile = TimeDrainSMP.dataFile;
    private final FileConfiguration data = dataFile.getConfig();

    // Utility to convert seconds to absolute expire timestamp
    private long addTimeUtil(long expireAt, int secondsAdded) {
        return expireAt + secondsAdded * 1000L;
    }

    private long removeTimeUtil(long expireAt, int secondsRemoved) {
        return expireAt - secondsRemoved * 1000L;
    }

    // Register new player with initial time
    public void addPlayer(Player player) {
        String key = player.getUniqueId().toString();
        if (!data.contains(key)) {
            long now = System.currentTimeMillis();
            int startSeconds = config.getInt("initial-time");
            data.set(key, now + startSeconds * 1000L);
            dataFile.save();
        }
    }

    // Remove player record
    public void removePlayer(Player player) {
        String key = player.getUniqueId().toString();
        if (data.contains(key)) {
            data.set(key, null);
            dataFile.save();
        }
    }

    public boolean hasPlayer(Player player) {
        String key = player.getUniqueId().toString();
        return data.contains(key);
    }

    // Override expire timestamp
    public void setTime(Player player, long expireAt) {
        data.set(player.getUniqueId().toString(), expireAt);
        dataFile.save();
    }

    // Raw stored timestamp
    public long getRawTime(Player player) {
        return data.getLong(player.getUniqueId().toString());
    }

    // Time left in milliseconds
    public long getTimeLeftMs(Player player) {
        long expireAt = getRawTime(player);
        long now = System.currentTimeMillis();
        return Math.max(0, expireAt - now);
    }

    // Time left in seconds
    public int getTimeLeft(Player player) {
        return (int) TimeUnit.MILLISECONDS.toSeconds(getTimeLeftMs(player));
    }

    // Parsed as "##h ##m ##s"
    public String getTimeLeftParsed(Player player) {
        long ms = getTimeLeftMs(player);
        long hours = TimeUnit.MILLISECONDS.toHours(ms);
        long minutes = TimeUnit.MILLISECONDS.toMinutes(ms) - TimeUnit.HOURS.toMinutes(hours);
        long seconds = TimeUnit.MILLISECONDS.toSeconds(ms) - TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(ms));

        String color;
        if (hours >= 1) {
            color = "&a"; // white
        } else if (minutes >= 10) {
            color = "&6"; // orange
        } else {
            color = "&c"; // red
        }

        StringBuilder sb = new StringBuilder(color);

        if (hours >= 1) {
            sb.append(hours).append("h ");
        }
        if (hours >= 1 || minutes >= 1) {
            sb.append(minutes).append("m ");
        }
        sb.append(seconds).append("s");

        return sb.toString();
    }

    public String parseSeconds(int rawSeconds) {
        long ms = rawSeconds * 1000L;
        long hours = TimeUnit.MILLISECONDS.toHours(ms);
        long minutes = TimeUnit.MILLISECONDS.toMinutes(ms) - TimeUnit.HOURS.toMinutes(hours);
        long seconds = TimeUnit.MILLISECONDS.toSeconds(ms) - TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(ms));

        String color;
        if (hours >= 1) {
            color = "&a"; // white
        } else if (minutes >= 10) {
            color = "&6"; // orange
        } else {
            color = "&c"; // red
        }

        StringBuilder sb = new StringBuilder(color);

        if (hours >= 1) {
            sb.append(hours).append("h ");
        }
        if (hours >= 1 || minutes >= 1) {
            sb.append(minutes).append("m ");
        }
        sb.append(seconds).append("s");

        return sb.toString();
    }


    // Adjust expire timestamp
    public void addTime(Player player, int secondsAdded) {
        long newExpire = addTimeUtil(getRawTime(player), secondsAdded);
        setTime(player, newExpire);

        long hours = secondsAdded / 3600;
        long minutes = (secondsAdded % 3600) / 60;
        long seconds = secondsAdded % 60;

        StringBuilder timeString = new StringBuilder();
        if (hours > 0) timeString.append(hours).append("h ");
        if (minutes > 0 || hours > 0) timeString.append(minutes).append("m ");
        timeString.append(seconds).append("s");

        player.sendTitle("§a+" + timeString.toString().trim(), "", 10, 40, 10);
    }


    public void removeTime(Player player, int secondsRemoved) {
        long newExpire = removeTimeUtil(getRawTime(player), secondsRemoved);
        setTime(player, newExpire);

        long hours = secondsRemoved / 3600;
        long minutes = (secondsRemoved % 3600) / 60;
        long seconds = secondsRemoved % 60;

        StringBuilder timeString = new StringBuilder();
        if (hours > 0) timeString.append(hours).append("h ");
        if (minutes > 0 || hours > 0) timeString.append(minutes).append("m ");
        timeString.append(seconds).append("s");

        player.sendTitle("§c-" + timeString.toString().trim(), "", 10, 40, 10);
    }

    // Transfer time between players
    public void giveTimeTo(Player from, Player to, int seconds) {
        removeTime(from, seconds);
        addTime(to, seconds);
    }

    public void startDrainTask(Player player) {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!player.isOnline()) {
                    cancel();
                    return;
                }

                BaseComponent text = new TextComponent(ChatColor.translateAlternateColorCodes('&', getTimeLeftParsed(player)));

                player.spigot().sendMessage(ChatMessageType.ACTION_BAR, text);

                player.setPlayerListName(ChatColor.GRAY + "" + ChatColor.BOLD + "[" + ChatColor.RESET + "" + ChatColor.translateAlternateColorCodes('&', getTimeLeftParsed(player)) + ChatColor.GRAY + "" + ChatColor.BOLD + "] " + ChatColor.RESET + player.getName());
                player.setDisplayName(ChatColor.GRAY + "" + ChatColor.BOLD + "[" + ChatColor.RESET + "" + ChatColor.translateAlternateColorCodes('&', getTimeLeftParsed(player)) + ChatColor.GRAY + "" + ChatColor.BOLD + "] " + ChatColor.RESET + player.getName());

                Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
                Team team = scoreboard.getTeam(player.getName());
                if (team == null) team = scoreboard.registerNewTeam(player.getName());

                team.setPrefix(ChatColor.GRAY + "" + ChatColor.BOLD + "[" + ChatColor.RESET + "" + ChatColor.translateAlternateColorCodes('&', getTimeLeftParsed(player)) + ChatColor.GRAY + "" + ChatColor.BOLD + "] " + ChatColor.RESET);
                team.addEntry(player.getName());


                long left = getTimeLeftMs(player);
                if (left <= 0) {
                    cancel();
                    player.kickPlayer("You ran out of time!");
                }
            }
        }.runTaskTimer(plugin, 20L, 20L);
    }

    // Check if player still has time
    public boolean hasTimeLeft(Player player) {
        return getTimeLeftMs(player) > 0;
    }

    public static final List<EntityType> PASSIVE_MOBS = Arrays.asList(
            EntityType.COW,
            EntityType.SHEEP,
            EntityType.PIG,
            EntityType.CHICKEN,
            EntityType.RABBIT,
            EntityType.TURTLE,
            EntityType.CAT,
            EntityType.OCELOT,
            EntityType.FOX,
            EntityType.PANDA,
            EntityType.DONKEY,
            EntityType.HORSE,
            EntityType.MULE,
            EntityType.LLAMA,
            EntityType.PARROT,
            EntityType.BAT,
            EntityType.BEE,
            EntityType.AXOLOTL,
            EntityType.COD,
            EntityType.SALMON,
            EntityType.TROPICAL_FISH,
            EntityType.PUFFERFISH,
            EntityType.DOLPHIN,
            EntityType.GLOW_SQUID,
            EntityType.VILLAGER
    );

    public static final List<EntityType> AGGRESSIVE_MOBS = Arrays.asList(
            EntityType.ZOMBIE,
            EntityType.SKELETON,
            EntityType.CREEPER,
            EntityType.SPIDER,
            EntityType.CAVE_SPIDER,
            EntityType.SILVERFISH,
            EntityType.ENDERMITE,
            EntityType.MAGMA_CUBE,
            EntityType.GHAST,
            EntityType.SLIME,
            EntityType.PHANTOM,
            EntityType.BLAZE,
            EntityType.WITCH,
            EntityType.DROWNED,
            EntityType.HUSK,
            EntityType.ZOMBIFIED_PIGLIN,
            EntityType.PIGLIN,
            EntityType.PIGLIN_BRUTE,
            EntityType.HOGLIN,
            EntityType.ZOGLIN,
            EntityType.PILLAGER,
            EntityType.VINDICATOR,
            EntityType.EVOKER,
            EntityType.ILLUSIONER,
            EntityType.RAVAGER,
            EntityType.GUARDIAN,
            EntityType.ELDER_GUARDIAN
    );

    public static final List<EntityType> OTHER_MOBS = Arrays.asList(
            EntityType.WOLF,
            EntityType.IRON_GOLEM,
            EntityType.SNOWMAN,
            EntityType.TRADER_LLAMA,
            EntityType.STRIDER,
            EntityType.SHULKER,
            EntityType.MAGMA_CUBE // neutral instance
    );

    public static final List<EntityType> OTHER_ENTITIES = Arrays.asList(
            EntityType.BOAT,
            EntityType.MINECART,
            EntityType.MINECART_CHEST,
            EntityType.MINECART_FURNACE,
            EntityType.MINECART_HOPPER,
            EntityType.MINECART_TNT,
            EntityType.MINECART_MOB_SPAWNER,
            EntityType.ITEM_FRAME,
            EntityType.ARMOR_STAND,
            EntityType.DROPPED_ITEM,
            EntityType.EXPERIENCE_ORB,
            EntityType.ARROW,
            EntityType.SPECTRAL_ARROW
    );

    public static final Map<Material, Integer> BLOCK_TIME_REWARDS = Map.ofEntries(
            Map.entry(Material.COAL_ORE, 30),
            Map.entry(Material.DEEPSLATE_COAL_ORE, 30),
            Map.entry(Material.IRON_ORE, 60),
            Map.entry(Material.DEEPSLATE_IRON_ORE, 60),
            Map.entry(Material.LAPIS_ORE, 90),
            Map.entry(Material.DEEPSLATE_LAPIS_ORE, 90),
            Map.entry(Material.COPPER_ORE, 45),
            Map.entry(Material.DEEPSLATE_COPPER_ORE, 45),
            Map.entry(Material.GOLD_ORE, 75),
            Map.entry(Material.DEEPSLATE_GOLD_ORE, 75),
            Map.entry(Material.REDSTONE_ORE, 40),
            Map.entry(Material.DEEPSLATE_REDSTONE_ORE, 40),
            Map.entry(Material.EMERALD_ORE, 150),
            Map.entry(Material.DEEPSLATE_EMERALD_ORE, 150),
            Map.entry(Material.DIAMOND_ORE, 180),
            Map.entry(Material.DEEPSLATE_DIAMOND_ORE, 180),
            Map.entry(Material.NETHER_QUARTZ_ORE, 30),
            Map.entry(Material.NETHER_GOLD_ORE, 60),
            Map.entry(Material.ANCIENT_DEBRIS, 300),

            // Logs (all types)
            Map.entry(Material.OAK_LOG, 30),
            Map.entry(Material.SPRUCE_LOG, 30),
            Map.entry(Material.BIRCH_LOG, 30),
            Map.entry(Material.JUNGLE_LOG, 30),
            Map.entry(Material.ACACIA_LOG, 30),
            Map.entry(Material.DARK_OAK_LOG, 30),
            Map.entry(Material.MANGROVE_LOG, 30),
            Map.entry(Material.CHERRY_LOG, 30),
            Map.entry(Material.CRIMSON_STEM, 30),
            Map.entry(Material.WARPED_STEM, 30),

            // Rare Blocks
            Map.entry(Material.OBSIDIAN, 60),
            Map.entry(Material.SCULK_CATALYST, 60),
            Map.entry(Material.END_PORTAL_FRAME, 9999), // just for fun, unreachable

            // Other
            Map.entry(Material.GRASS, 1),
            Map.entry(Material.TALL_GRASS, 1),

            Map.entry(Material.DANDELION, 5),
            Map.entry(Material.POPPY, 5),
            Map.entry(Material.BLUE_ORCHID, 5),
            Map.entry(Material.ALLIUM, 5),
            Map.entry(Material.AZURE_BLUET, 5),
            Map.entry(Material.RED_TULIP, 5),
            Map.entry(Material.ORANGE_TULIP, 5),
            Map.entry(Material.WHITE_TULIP, 5),
            Map.entry(Material.PINK_TULIP, 5),
            Map.entry(Material.OXEYE_DAISY, 5),
            Map.entry(Material.CORNFLOWER, 5),
            Map.entry(Material.LILY_OF_THE_VALLEY, 5),
            Map.entry(Material.SUNFLOWER, 5),
            Map.entry(Material.LILAC, 5),
            Map.entry(Material.ROSE_BUSH, 5),
            Map.entry(Material.PEONY, 5),
            Map.entry(Material.WITHER_ROSE, 10)

    );


}
