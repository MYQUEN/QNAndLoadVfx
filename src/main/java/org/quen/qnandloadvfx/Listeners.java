package org.quen.qnandloadvfx;

import eos.moe.dragoncore.api.ModelAPI;
import eos.moe.dragoncore.api.gui.event.CustomPacketEvent;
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
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class Listeners implements Listener {
    public static Map<UUID, Double> loadTime = new HashMap<>();
    public static Map<UUID, Double> loadTimeMax = new HashMap<>();

    @EventHandler
    public void onReloadCache(CustomPacketEvent event) {
        if (!"DragonCore".equals(event.getIdentifier()) || event.getData().size() != 1)
            return;
        if (!"cache_loaded".equals(event.getData().get(0)))
            return;
        Player player = event.getPlayer();
        if (Config.config.getBoolean("isReload")) {
            // 改为异步，避免阻塞主线程
            QNAndLoadVfx.main.getServer().getScheduler().runTaskAsynchronously(QNAndLoadVfx.main, () -> {
                UUID uuid = player.getUniqueId();
                loadTime.put(uuid, 0.0);
                loadTimeMax.put(uuid, (double) (Config.config.getLong("loadDelay") * 
                    Config.config.getStringList("loadModel").size() * 
                    Config.config.getStringList("loadParticle").size()));
                try {
                    loadModel(player);
                    loadParticle(player);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            });
        }
    }

    @EventHandler
    public void onPlayerJoinEvent(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (!Config.config.getBoolean("isReload")) {
            // 改为异步，避免阻塞主线程
            QNAndLoadVfx.main.getServer().getScheduler().runTaskLaterAsynchronously(QNAndLoadVfx.main, () -> {
                UUID uuid = player.getUniqueId();
                loadTime.put(uuid, 0.0);
                loadTimeMax.put(uuid, (double) (Config.config.getLong("loadDelay") * 
                    Config.config.getStringList("loadModel").size() * 
                    Config.config.getStringList("loadParticle").size()));
                try {
                    loadModel(player);
                    loadParticle(player);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }, 20);
        }
    }
    
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        loadTime.remove(uuid);
        loadTimeMax.remove(uuid);
    }

    public static void loadModel(Player player) throws InterruptedException {
        List<String> models = Config.entityModelName;
        UUID uuid = player.getUniqueId();
        long loadDelay = Config.config.getLong("loadDelay");
        long removeDelay = Config.config.getLong("removeDelay");
        int generateLocation = Config.config.getInt("generateLocation");
        
        for (String model : models) {
            Location add = player.getLocation().clone().add(0, generateLocation, 0);
            final Location finalAdd = add;
            final String finalModel = model;
            
            // 提交到主线程执行
            QNAndLoadVfx.main.getServer().getScheduler().runTask(QNAndLoadVfx.main, () -> {
                Entity entity = createEntity(player.getWorld(), finalAdd);
                if (entity != null) {
                    ModelAPI.setEntityModel(player, entity.getUniqueId(), finalModel);
                    removeEntity(entity, removeDelay);
                }
            });
            
            // 在异步线程中等待，不会阻塞主线程
            Thread.sleep(loadDelay);
            
            loadTime.put(uuid, loadTime.getOrDefault(uuid, 0.0) + loadDelay);
        }
        
        String loadSuccess = Config.config.getString("loadSuccess");
        if (loadSuccess != null && !loadSuccess.isEmpty()) {
            player.sendMessage(loadSuccess.replace("&", "§"));
        }
    }

    public static ArmorStand createEntity(World world, Location location) {
        if (world == null || location == null) return null;
        try {
            ArmorStand entity = (ArmorStand) world.spawnEntity(location, EntityType.ARMOR_STAND);
            entity.setInvulnerable(true);
            entity.setGravity(false);
            entity.setCustomNameVisible(false);
            entity.setVisible(false);
            return entity;
        } catch (Exception e) {
            return null;
        }
    }

    public static void removeEntity(Entity entity, long delay) {
        if (entity != null && !entity.isDead()) {
            long delayTicks = Math.max(1, delay / 50);
            QNAndLoadVfx.main.getServer().getScheduler().runTaskLater(QNAndLoadVfx.main, () -> {
                if (!entity.isDead()) {
                    entity.remove();
                }
            }, delayTicks);
        }
    }

    public static void loadParticle(Player player) throws InterruptedException {
        List<String> particles = Config.entityParticleName;
        UUID uuid = player.getUniqueId();
        long loadDelay = Config.config.getLong("loadDelay");
        long removeDelay = Config.config.getLong("removeDelay");
        
        for (String particle : particles) {
            final String finalParticle = particle;
            
            // 提交到主线程执行
            QNAndLoadVfx.main.getServer().getScheduler().runTask(QNAndLoadVfx.main, () -> {
                createParticle(player, finalParticle, removeDelay);
            });
            
            // 在异步线程中等待，不会阻塞主线程
            Thread.sleep(loadDelay);
            
            loadTime.put(uuid, loadTime.getOrDefault(uuid, 0.0) + loadDelay);
        }
    }

    public static void createParticle(Player player, String particle, long delay) {
        String uuid = UUID.randomUUID().toString();
        PacketSender.addParticle(player, particle, uuid, "false", "0,0,0", 
            "0," + Config.config.getInt("generateLocation") + ",0", Config.config.getInt("existParticle"));
        removeParticle(player, uuid, delay);
    }

    public static void removeParticle(Player player, String uuid, long delay) {
        long delayTicks = Math.max(1, delay / 50);
        QNAndLoadVfx.main.getServer().getScheduler().runTaskLater(QNAndLoadVfx.main, 
            () -> PacketSender.removeParticle(player, uuid), delayTicks);
    }
}