package me.damagecap;

import java.util.*;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class DamageCapPlugin extends JavaPlugin {
    final Map<WeaponType, Integer> capped = new EnumMap<>(WeaponType.class);
    final Set<UUID> inspectors = new HashSet<>();

    @Override
    public void onEnable() {
        loadDefaults();
        AdminPanel panel = new AdminPanel(this);
        getServer().getPluginManager().registerEvents(panel, this);
        getServer().getPluginManager().registerEvents(new DamageListener(this), this);

        Objects.requireNonNull(getCommand("damagecap")).setExecutor((sender, cmd, label, args) -> {
            if (args.length == 0) {
                if (sender instanceof Player p) panel.open(p);
                else sender.sendMessage("Players only. Use reload, set or toggle.");
                return true;
            }
            if (args[0].equalsIgnoreCase("reload")) {
                reloadConfig();
                loadDefaults();
                sender.sendMessage("DamageCap reloaded.");
                return true;
            }
            try {
                WeaponType t = WeaponType.valueOf(args[1].toUpperCase(Locale.ROOT));
                if (args[0].equalsIgnoreCase("set")) setCap(t, Double.parseDouble(args[2]));
                else if (args[0].equalsIgnoreCase("toggle")) flip(t.key() + ".enabled");
                else return false;
                sender.sendMessage(t + ": cap " + cap(t) + ", enabled " + enabled(t));
                return true;
            } catch (RuntimeException e) {
                return false; // shows the usage line
            }
        });
    }

    private void loadDefaults() {
        getConfig().addDefault("enabled", true);
        getConfig().addDefault("players-only", true);
        getConfig().addDefault("disabled-worlds", new ArrayList<String>());
        for (WeaponType t : WeaponType.values()) {
            getConfig().addDefault(t.key() + ".enabled", t.defaultEnabled);
            getConfig().addDefault(t.key() + ".cap", t.defaultCap);
        }
        getConfig().options().copyDefaults(true);
        saveConfig();
    }

    double cap(WeaponType t) { return getConfig().getDouble(t.key() + ".cap"); }

    boolean enabled(WeaponType t) { return getConfig().getBoolean(t.key() + ".enabled"); }

    void setCap(WeaponType t, double value) {
        if (!Double.isFinite(value)) throw new IllegalArgumentException("bad number");
        getConfig().set(t.key() + ".cap", Math.max(0.5, Math.min(1000, value)));
        saveConfig();
    }

    void flip(String path) {
        getConfig().set(path, !getConfig().getBoolean(path));
        saveConfig();
    }
}
