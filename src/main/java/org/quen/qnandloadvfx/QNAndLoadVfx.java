package org.quen.qnandloadvfx;

import org.bukkit.plugin.java.JavaPlugin;
import org.quen.qnandloadvfx.papi.AndLoadVfxPapi;

public final class QNAndLoadVfx extends JavaPlugin {
    public static QNAndLoadVfx main;

    @Override
    public void onEnable() {
        main = this;
        Config.reload();
        main.getServer().getPluginManager().registerEvents(new Listeners(), main);
        main.getCommand("AndLoadVfx").setExecutor(new Commands());
        new AndLoadVfxPapi().register();
    }
}
