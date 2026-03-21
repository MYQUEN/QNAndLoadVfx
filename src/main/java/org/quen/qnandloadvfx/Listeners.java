package org.quen.qnandloadvfx;

import eos.moe.dragoncore.api.ModelAPI;
import eos.moe.dragoncore.network.PacketSender;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.List;
import java.util.UUID;

public class Listeners implements Listener {
    public static double loadTime;
    public static double loadTimeMax;

    @EventHandler
    public void onPlayerJoinEvent(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        QNAndLoadVfx.main.getServer().getScheduler().runTaskLaterAsynchronously(QNAndLoadVfx.main, () -> {
            try {
                loadModel(player);
                loadParticle(player);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }, 20);
    }

    public static void loadModel(Player player) throws InterruptedException {
        long loadDelay = Config.config.getLong("loadDelay");
        List<String> loadModel = Config.config.getStringList("loadModel");
        loadTime = 0;
        loadTimeMax = loadDelay * loadModel.size();
        for (String model : Config.entityModelName) {
            Location add = player.getLocation().add(0, Config.config.getLong("generateLocation"), 0);
            QNAndLoadVfx.main.getServer().getScheduler().runTask(QNAndLoadVfx.main, () -> {
                Entity entity = createEntity(player.getWorld(), add);
                ModelAPI.setEntityModel(player, entity.getUniqueId(), model);
                removeEntity(entity, Config.config.getLong("removeDelay"));
            });
            Thread.sleep(loadDelay);
        }
        String loadSuccess = Config.config.getString("loadSuccess");
        if (loadSuccess != null) {
            player.sendMessage(loadSuccess.replace("&", "§"));
        }
    }

    public static ArmorStand createEntity(World world, Location location) {
        ArmorStand entity = (ArmorStand) world.spawnEntity(location, EntityType.ARMOR_STAND);
        entity.setInvulnerable(true);
        entity.setGravity(false);
        entity.setCustomNameVisible(false);
        entity.setVisible(false);
        return entity;
    }

    public static void removeEntity(Entity entity, long delay) {
        if (entity != null) {
            QNAndLoadVfx.main.getServer().getScheduler().runTaskLater(QNAndLoadVfx.main, () -> {
                entity.remove();
                loadTime += Config.config.getLong("loadDelay");
            }, delay);
        }
    }

    public static void loadParticle(Player player) throws InterruptedException {
        for (String particle : Config.entityParticleName) {
            createParticle(player, particle, Config.config.getLong("removeDelay"));
            Thread.sleep(Config.config.getLong("loadDelay"));
        }
    }

    public static void createParticle(Player player, String particle, long delay) {
        String uuid = UUID.randomUUID().toString();
        PacketSender.addParticle(player, particle, uuid, "false", "0,0,0", "0," + Config.config.getInt("generateLocation") + ",0", Config.config.getInt("existParticle"));
        removeParticle(player, uuid, delay);
    }

    public static void removeParticle(Player player, String uuid, long delay) {
        QNAndLoadVfx.main.getServer().getScheduler().runTaskLater(QNAndLoadVfx.main, () -> PacketSender.removeParticle(player, uuid), delay);
    }
}
