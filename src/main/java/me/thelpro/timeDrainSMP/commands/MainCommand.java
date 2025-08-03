package me.thelpro.timeDrainSMP.commands;

import me.thelpro.timeDrainSMP.TimeDrainSMP;
import me.thelpro.timeDrainSMP.items.ItemMaker;
import me.thelpro.timeDrainSMP.utils.PlayerTimeFactory;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class MainCommand implements TabExecutor {

    TimeDrainSMP plugin = TimeDrainSMP.instance;
    PlayerTimeFactory factory = TimeDrainSMP.factory;

    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String s, String[] strings) {

//            if (strings.length != 2) {
//                commandSender.sendMessage(ChatColor.RED + "Usage /timedrain withdraw <amount (seconds)>");
//                return true;
//            }
            if (strings[0].equalsIgnoreCase("withdraw")) {
                int amount;
                try {
                    amount = Integer.parseInt(strings[1]);
                } catch (NumberFormatException e) {
                    commandSender.sendMessage("Invalid number!");
                    return true;
                }

                if (factory.getTimeLeft((Player) commandSender) <= amount) {
                    commandSender.sendMessage(ChatColor.RED + "You don't have enough time left!");
                    return true;
                }

                ItemMaker itemMaker = new ItemMaker((Player) commandSender, amount);
                itemMaker.giveItem();
                factory.removeTime((Player) commandSender, amount);
                return true;

            }
            if (strings[0].equalsIgnoreCase("give")) {
                if (commandSender.hasPermission("timedrain.give")) {
                    if (strings.length != 3) {
                        commandSender.sendMessage(ChatColor.RED + "Usage /timedrain give <player> <amount (seconds)>");
                        return true;
                    }

                    int amount;
                    try {
                        amount = Integer.parseInt(strings[2]);
                    } catch (NumberFormatException e) {
                        commandSender.sendMessage("Invalid number!");
                        return true;
                    }

                    factory.addTime(Bukkit.getPlayer(strings[1]), amount);

                }
            }

        return true;
    }

    List<String> arguments = new ArrayList<String>();
    List<String> amount = new ArrayList<String>();

    @Override
    public @Nullable List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {

        if (arguments.isEmpty()) {
            arguments.add("withdraw");
        }

        if (sender.hasPermission("timedrain.give"))
            arguments.add("give");

        if (amount.isEmpty()) {
            amount.add("amount");
        }


        List<String> result = new ArrayList<String>();
        if (args.length == 1) {
            for (String a : arguments) {
                if (a.toLowerCase().startsWith(args[0].toLowerCase()))
                    result.add(a);
            }
            return result;
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("withdraw")) {
            for (String a : amount) {
                if (a.toLowerCase().startsWith(args[0].toLowerCase()))
                    result.add(a);
            }
            return result;
        }

        if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
            for (String a : amount) {
                if (a.toLowerCase().startsWith(args[0].toLowerCase()))
                    result.add(a);
            }
            return result;
        }

        return null;
    }
}