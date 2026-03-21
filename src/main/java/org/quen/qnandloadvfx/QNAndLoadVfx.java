package org.quen.qnandloadvfx;

import org.bukkit.plugin.java.JavaPlugin;
import org.quen.qnandloadvfx.network.Client;
import org.quen.qnandloadvfx.papi.AndLoadVfxPapi;

public final class QNAndLoadVfx extends JavaPlugin {
    public static QNAndLoadVfx main;

    @Override
    public void onEnable() {
        main = this;
        Config.reload();
        if (!Client.authorization(main, "Mc80.starmc.cn", 42657, Config.config.getString("user"), Config.config.getString("authorization"))) {
            getLogger().severe("===================================");
            getLogger().severe(main.getName() + "插件授权失败！");
            getLogger().severe("===================================");
            main.getServer().getPluginManager().disablePlugin(this);
            return;
        } else {
            getLogger().info("§a§l" + main.getName() + "插件授权成功");
        }
        main.getServer().getPluginManager().registerEvents(new Listeners(), main);
        main.getCommand("AndLoadVfx").setExecutor(new Commands());
        new AndLoadVfxPapi().register();
    }
}
