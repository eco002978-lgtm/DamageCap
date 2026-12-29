package me.damagecap;

import java.util.Arrays;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.inventory.*;
import org.bukkit.inventory.*;

public final class AdminPanel implements Listener {
    private final DamageCapPlugin plugin;

    AdminPanel(DamageCapPlugin plugin) { this.plugin = plugin; }

    private static final class Holder implements InventoryHolder {
        Inventory inventory;
        @Override public Inventory getInventory() { return inventory; }
    }

    void open(Player p) {
        Holder holder = new Holder();
        holder.inventory = Bukkit.createInventory(holder, 27, Component.text("Damage Cap Admin"));
        draw(holder.inventory, p);
        p.openInventory(holder.inventory);
    }

    private void draw(Inventory inv, Player p) {
        for (WeaponType t : WeaponType.values()) {
            boolean on = plugin.enabled(t);
            inv.setItem(t.ordinal(), item(t.icon, t.name(), on,
                    "Cap: " + plugin.cap(t) + " (" + plugin.cap(t) / 2 + " hearts)",
                    on ? "ENABLED" : "DISABLED",
                    "Hits capped since restart: " + plugin.capped.getOrDefault(t, 0),
                    "Left / Right: +1 / -1",
                    "Shift-Left / Shift-Right: +0.5 / -0.5",
                    "Press Q: enable / disable"));
        }
        boolean all = plugin.getConfig().getBoolean("enabled");
        boolean players = plugin.getConfig().getBoolean("players-only");
        boolean inspect = plugin.inspectors.contains(p.getUniqueId());
        inv.setItem(20, item(all ? Material.LIME_DYE : Material.GRAY_DYE, "Plugin", all, all ? "ON" : "OFF"));
        inv.setItem(22, item(Material.PLAYER_HEAD, "Players only", players,
                players ? "Mobs take full damage" : "Mobs are capped too"));
        inv.setItem(24, item(Material.SPYGLASS, "Inspect my hits", inspect,
                inspect ? "ON: see damage above your hotbar" : "OFF"));
        inv.setItem(26, item(Material.BOOK, "Reload config.yml", true, "Click to reload"));
    }

    private ItemStack item(Material material, String name, boolean on, String... lore) {
        ItemStack stack = new ItemStack(material);
        stack.editMeta(meta -> {
            meta.displayName(text(name, on ? NamedTextColor.GREEN : NamedTextColor.RED));
            meta.lore(Arrays.stream(lore).map(s -> text(s, NamedTextColor.GRAY)).toList());
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        });
        return stack;
    }

    private Component text(String s, NamedTextColor color) {
        return Component.text(s, color).decoration(TextDecoration.ITALIC, false);
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        if (e.getInventory().getHolder() instanceof Holder) e.setCancelled(true);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getInventory().getHolder() instanceof Holder)) return;
        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player p) || !p.hasPermission("damagecap.admin")) return;

        int slot = e.getRawSlot();
        if (slot >= 0 && slot < WeaponType.values().length) {
            WeaponType t = WeaponType.values()[slot];
            switch (e.getClick()) {
                case LEFT -> plugin.setCap(t, plugin.cap(t) + 1);
                case RIGHT -> plugin.setCap(t, plugin.cap(t) - 1);
                case SHIFT_LEFT -> plugin.setCap(t, plugin.cap(t) + 0.5);
                case SHIFT_RIGHT -> plugin.setCap(t, plugin.cap(t) - 0.5);
                case DROP, CONTROL_DROP -> plugin.flip(t.key() + ".enabled");
                default -> { return; }
            }
        } else if (slot == 20) plugin.flip("enabled");
        else if (slot == 22) plugin.flip("players-only");
        else if (slot == 24) {
            if (!plugin.inspectors.remove(p.getUniqueId())) plugin.inspectors.add(p.getUniqueId());
        } else if (slot == 26) plugin.reloadConfig();
        else return;
        draw(e.getInventory(), p);
    }
}
