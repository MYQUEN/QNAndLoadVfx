package org.quen.qnandloadvfx;

import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class Commands implements CommandExecutor, TabExecutor {
    @Override
    public boolean onCommand(CommandSender commandSender, org.bukkit.command.Command command, String s, String[] strings) {
        if (commandSender instanceof Player) {
            Player player = (Player) commandSender;
            if (strings.length == 1) {
                if (strings[0].equalsIgnoreCase("reload")) {
                    Config.reload();
                    player.sendRawMessage("重载成功");
                    return true;
                }
            }
        } else {
            if (strings.length == 1) {
                if (strings[0].equalsIgnoreCase("reload")) {
                    Config.reload();
                    System.out.println("重载成功");
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public List<String> onTabComplete(CommandSender commandSender, org.bukkit.command.Command command, String s, String[] strings) {
        List<String> list = new ArrayList<>();
        if (strings.length == 1) {
            list.add("reload");
        }
        return pick(list, strings);
    }

    public List<String> pick(List<String> lists, String[] exists) {
        List<String> list = new ArrayList<>();
        if (!exists[exists.length - 1].isEmpty()) {
            for (String s : lists) {
                if (s.startsWith(exists[exists.length - 1])) {
                    list.add(s);
                }
            }
            return list;
        }
        return lists;
    }
}
