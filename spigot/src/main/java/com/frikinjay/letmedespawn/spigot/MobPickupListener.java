package com.frikinjay.letmedespawn.spigot;

import com.frikinjay.almanac.Almanac;
import com.frikinjay.letmedespawn.LetMeDespawn;
import org.bukkit.Bukkit;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.EntityRemoveEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public class MobPickupListener implements Listener {
    
    @EventHandler(ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        if (event.getEntity() instanceof Mob mob && mob.getRemoveWhenFarAway() && mob.getCustomName() == null
                && !LetMeDespawn.config.getMobNames().contains(mob.getType().getKey().toString())) {
            // the server makes the mob persistent after this event
            Bukkit.getScheduler().runTask(JavaPlugin.getProvidingPlugin(getClass()), () -> mob.setRemoveWhenFarAway(true));
        }
    }

    @EventHandler
    public void onEntityRemove(EntityRemoveEvent event) {
        Entity entity = event.getEntity();
                
        if (entity instanceof Mob mob && event.getCause() == EntityRemoveEvent.Cause.DESPAWN) {
            dropEquipmentOnPickup(mob);
        }

        // check if it was an interactable mob
        if (Almanac.pickedItems && (entity instanceof Villager || entity instanceof ZombieVillager)) {
            
            // check if it was removed from a conflicting plugin (to prevent lagfixers from making you loose items)
            if (event.getCause() == EntityRemoveEvent.Cause.PLUGIN) {
                
                dropEquipmentOnPickup((LivingEntity) entity);
            }
        }
    }
    
    public static void dropEquipmentOnPickup(LivingEntity entity) {
        
        EntityEquipment equipment = entity.getEquipment();
        if (equipment != null) {
            // drop every piece on them
            dropItemIfPresent(entity, equipment.getHelmet(), equipment.getHelmetDropChance());
            dropItemIfPresent(entity, equipment.getChestplate(), equipment.getChestplateDropChance());  
            dropItemIfPresent(entity, equipment.getLeggings(), equipment.getLeggingsDropChance());
            dropItemIfPresent(entity, equipment.getBoots(), equipment.getBootsDropChance());
            dropItemIfPresent(entity, equipment.getItemInMainHand(), equipment.getItemInMainHandDropChance());
            dropItemIfPresent(entity, equipment.getItemInOffHand(), equipment.getItemInOffHandDropChance());
        }
    }
    
    private static void dropItemIfPresent(LivingEntity entity, ItemStack item, float dropChance) {
        // the server gives picked up items a drop chance above 1
        if (item != null && !item.getType().isAir() && dropChance > 1.0F) {
            ItemStack dropStack = item.clone();
            entity.getWorld().dropItemNaturally(entity.getLocation(), dropStack);
        }
    }
}