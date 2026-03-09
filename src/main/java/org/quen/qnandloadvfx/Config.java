package org.quen.qnandloadvfx;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class Config {

    public static List<String> entityModelName = new ArrayList<>();
    public static List<String> entityParticleName = new ArrayList<>();

    public static YamlConfiguration config;
    public static File configFile = new File(QNAndLoadVfx.main.getDataFolder(), "config.yml");

    public static void reload() {
        if (!configFile.exists()) {
            QNAndLoadVfx.main.saveResource("config.yml", false);
        }
        configFile = new File(QNAndLoadVfx.main.getDataFolder(), "config.yml");
        config = YamlConfiguration.loadConfiguration(configFile);

        entityModelName.clear();
        HashMap<String, YamlConfiguration> fileMap = eos.moe.dragoncore.config.Config.fileMap;
        for (String string : fileMap.keySet()) {
            if (string.contains("EntityModel")) {
                for (String key : fileMap.get(string).getKeys(true)) {
                    if (!key.contains(".")) {
                        try {
                            if (config.getStringList("loadModel").contains(key) || config.getStringList("loadModel").contains("*")) {
                                entityModelName.add(fileMap.get(string).getConfigurationSection(key).getString("entity"));
                            }
                        } catch (NullPointerException ignored) {
                        }
                    }
                }
            }
        }

        entityParticleName.clear();
        entityModelName.addAll(config.getStringList("loadParticle"));
        reloadModel();
    }

    public static void reloadModel() {
        for (Player player : QNAndLoadVfx.main.getServer().getOnlinePlayers()) {
            QNAndLoadVfx.main.getServer().getScheduler().runTaskAsynchronously(QNAndLoadVfx.main, () -> {
                try {
                    Listeners.loadModel(player);
                    Listeners.loadParticle(player);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            });
        }
    }
}
