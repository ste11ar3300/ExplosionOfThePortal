package com.ste11ar.explosionOfThePortal.listeners;

import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.world.PortalCreateEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class PortalListener implements Listener {

    private static Plugin plugin;

    private Set<Location> latestPortals = new HashSet<>();

    private static boolean youCanCreateAPortalInTheLake;

    public static void setPlugin(Plugin plugins) {
        plugin = plugins;
        youCanCreateAPortalInTheLake = plugin.getConfig().getBoolean("PortalToNetherAllowed");
    }

    public static void appointThePossibilityToCreateAPortal(boolean selection) {
        youCanCreateAPortalInTheLake = selection;
        plugin.getConfig().set("PortalToNetherAllowed", selection);
    }


    @EventHandler
    public void ActivatingthePortalToNether() {

    }

    @EventHandler
    public void ActivationAttempt(PlayerInteractEvent event) {

        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        EquipmentSlot hand = event.getHand();
        if (hand == null) return;

        ItemStack activeItem = event.getPlayer().getInventory().getItem(hand);

        if (activeItem.getType() != Material.FLINT_AND_STEEL) return;

        if (event.getClickedBlock().getType() != Material.OBSIDIAN) return;

        Location above = event.getClickedBlock().getRelative(BlockFace.UP).getLocation();

        Bukkit.getScheduler().runTask(plugin,() -> {
            if (above.getBlock().getType() == Material.FIRE) {
                above.getBlock().setType(Material.AIR);
            }
        });



    }

    public void chargingPortal(Location center, World world, List<BlockState> blocks) {
        final int duration = 50;

        world.playSound(center, Sound.BLOCK_PORTAL_TRIGGER, 1.0f,1.0f);

        new BukkitRunnable() {
            int tick = 0;

            @Override
            public void run() {
                if (tick >= duration) {
                    this.cancel();

                    if (youCanCreateAPortalInTheLake) {
                        Bukkit.getScheduler().runTaskLater(plugin,() -> {
                            world.playSound(center, Sound.BLOCK_PORTAL_TRAVEL, 1.0f,1.0f);
                            for (BlockState block : blocks) {
                                Material current = block.getWorld().getBlockAt(block.getLocation()).getType();
                                if (current == Material.AIR || current == Material.FIRE) {
                                    block.update(true,false);
                                }
                            }
                        }, 40L);
                    } else {

                        Bukkit.getScheduler().runTaskLater(plugin,() -> {
                            PortaleExplosion(center,world);
                        }, 40L);


                    }





                    return;
                }


                int particlePerTick = 3 + (tick / 10);

                for (int i = 0; i < particlePerTick; i++) {

                    double rx = Math.random() * 2.0 - 1.0;
                    double ry = Math.random() * 2.0 - 1.0;
                    double rz = Math.random() * 2.0 - 1.0;

                    Vector direction = new Vector(rx,ry,rz).normalize().multiply(2.0 + Math.random() * 2.0);


                    world.spawnParticle(Particle.PORTAL, center, 0, direction.getX(), direction.getY() - 1.0,direction.getZ(), 1.0);
                }

                tick++;

            }
        }.runTaskTimer(plugin, 0L, 1L);


    }


    public void PortaleExplosion(Location center, World world) {
        world.createExplosion(center,6.0f,false,false);
        PortalExplosionAnimation(center,world);

        Bukkit.getScheduler().runTaskLater(plugin,() -> {
            latestPortals.remove(center);
        }, 400L);
    }


    public void PortalExplosionAnimation(Location center, World world) {
        final int amount = 300;

        for (int i = 0; i <= amount; i++) {
            double rx = Math.random() * 2.0 - 1.0;
            double ry = Math.random() * 2.0 - 1.0;
            double rz = Math.random() * 2.0 - 1.0;

            Vector direction = new Vector(rx,ry,rz).normalize().multiply(0.5 + Math.random() * 2.5);

            world.spawnParticle(Particle.FLAME, center, 0, direction.getX(), direction.getY(),direction.getZ(), 1.0);

        }

        List<LivingEntity> entities = (List<LivingEntity>) center.getNearbyLivingEntities(10.0);

        for (LivingEntity entity : entities) {
            entity.setFireTicks(100);
        }
    }


    @EventHandler
    public void ActivePortalAlternftive(PortalCreateEvent event) {

        event.setCancelled(true);



        if (event.getReason() != PortalCreateEvent.CreateReason.FIRE) return;

        List<BlockState> blocks = event.getBlocks();
        if (blocks.isEmpty()) return;

        double sumX = 0, sumY = 0, sumZ = 0;
        for (BlockState block : blocks) {
            Location location = block.getLocation();
            sumX += location.getX();
            sumY += location.getY();
            sumZ += location.getZ();
        }

        int count = blocks.size();
        Location center = new Location(blocks.get(0).getWorld(),
                sumX / count + 0.5,
                sumY / count + 0.5,
                sumZ / count + 0.5);



        latestPortals.add(center);

        chargingPortal(center, blocks.get(0).getWorld(), blocks);

    }


    @EventHandler
    public void CheckingTheDeathOfPlayers(PlayerDeathEvent event) {

        if (event.getDamageSource().getDamageType() != DamageType.EXPLOSION) return;

        Location loactionDeath = event.getPlayer().getLocation();


        for (Location location : latestPortals) {
            if (loactionDeath.getWorld().equals(location.getWorld())) {
                if (loactionDeath.distanceSquared(loactionDeath) <= 50 * 50) {
                    event.deathMessage(Component.text(event.getPlayer().getName() + " не выдержил законов мироздания"));
                }
            }
        }


    }





}
