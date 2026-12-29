package me.damagecap;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;

@SuppressWarnings("deprecation") // DamageModifier is needed to count absorption hearts
public final class DamageListener implements Listener {
    private final DamageCapPlugin plugin;

    DamageListener(DamageCapPlugin plugin) { this.plugin = plugin; }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent e) {
        if (!plugin.getConfig().getBoolean("enabled")) return;
        if (plugin.getConfig().getBoolean("players-only") && !(e.getEntity() instanceof Player)) return;
        if (plugin.getConfig().getStringList("disabled-worlds").contains(e.getEntity().getWorld().getName())) return;

        WeaponType type = typeOf(e);
        if (type == null || !plugin.enabled(type)) return;

        Entity attacker = e.getDamageSource().getCausingEntity();
        if (attacker != null && attacker.hasPermission("damagecap.bypass")) return;

        double cap = plugin.cap(type);
        double before = dealt(e);
        if (before > cap) {
            // Armor math isn't linear, so search for the base damage that lands on the cap.
            double low = 0, high = e.getDamage();
            for (int i = 0; i < 30; i++) {
                double mid = (low + high) / 2;
                e.setDamage(mid);
                if (dealt(e) > cap) high = mid; else low = mid;
            }
            e.setDamage(low);
            plugin.capped.merge(type, 1, Integer::sum);
        }

        if (attacker instanceof Player p && plugin.inspectors.contains(p.getUniqueId())) {
            p.sendActionBar(Component.text(String.format("%s: %.1f -> %.1f (cap %.1f)",
                    type, before, dealt(e), cap)));
        }
    }

    /** Damage after armor and effects, including what absorption hearts soak up. */
    private double dealt(EntityDamageByEntityEvent e) {
        double total = e.getFinalDamage();
        if (e.isApplicable(EntityDamageEvent.DamageModifier.ABSORPTION)) {
            total -= e.getDamage(EntityDamageEvent.DamageModifier.ABSORPTION);
        }
        return total;
    }

    private WeaponType typeOf(EntityDamageByEntityEvent e) {
        Entity d = e.getDamager();
        if (d.getType() == EntityType.TNT_MINECART) return WeaponType.TNT_CART;
        if (d.getType() == EntityType.END_CRYSTAL) return WeaponType.END_CRYSTAL;
        if (d instanceof Trident) return WeaponType.TRIDENT;
        if (d instanceof AbstractArrow arrow) {
            var weapon = arrow.getWeapon();
            if (weapon == null) return null;
            return switch (weapon.getType()) {
                case BOW -> WeaponType.BOW;
                case CROSSBOW -> WeaponType.CROSSBOW;
                default -> null;
            };
        }
        if (d instanceof LivingEntity living && e.getCause() != EntityDamageEvent.DamageCause.THORNS) {
            // Spears can also hit from the off hand, so check the damage type first.
            if (e.getDamageSource().getDamageType().getKey().getKey().equals("spear")) return WeaponType.SPEAR;
            var equipment = living.getEquipment();
            return equipment == null ? null : WeaponType.fromItem(equipment.getItemInMainHand().getType());
        }
        return null;
    }
}
