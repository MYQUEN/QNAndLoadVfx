package org.quen.qnandloadvfx.papi;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.quen.qnandloadvfx.Listeners;

import java.util.UUID;

public class AndLoadVfxPapi extends PlaceholderExpansion {

    @Override
    public String getIdentifier() {
        return "andLoadVfx";
    }

    @Override
    public String getAuthor() {
        return "";
    }

    @Override
    public String getVersion() {
        return "1.0.0";
    }

    @Override
    public String onRequest(OfflinePlayer offlinePlayer, String string) {
        try {
            Player player = offlinePlayer.getPlayer();
            if (player == null) return "0";
            
            UUID uuid = player.getUniqueId();
            String[] strings = string.split("_");
            
            if (strings.length == 1) {
                if (strings[0].equalsIgnoreCase("loadTime")) {
                    return String.valueOf(Listeners.loadTime.getOrDefault(uuid, 0.0));
                }
                if (strings[0].equalsIgnoreCase("loadTimeMax")) {
                    return String.valueOf(Listeners.loadTimeMax.getOrDefault(uuid, 0.0));
                }
            }
        } catch (Exception e) {
            return "0";
        }
        return "0";
    }
}