package org.quen.andloadvfx;

import org.bukkit.plugin.java.JavaPlugin;

public final class AndLoadVfx extends JavaPlugin {
    public static AndLoadVfx main;

    @Override
    public void onEnable() {
        main = this;
        Config.reload();
        main.getServer().getPluginManager().registerEvents(new Listeners(), main);
        main.getCommand("AndLoadVfx").setExecutor(new Commands());
    }
}
