package org.quen.qnandloadvfx.papi;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.quen.qnandloadvfx.Listeners;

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
    public String onRequest(OfflinePlayer player, String string) {
        try {
            String[] strings = string.split("_");
            if (strings.length == 1) {
                if (strings[0].equalsIgnoreCase("loadTime")) {
                    return String.valueOf(Listeners.loadTime);
                }
                if (strings[0].equalsIgnoreCase("loadTimeMax")) {
                    return String.valueOf(Listeners.loadTimeMax);
                }
            }
        } catch (NullPointerException e) {
            return "0";
        }
        return "0";
    }
}
