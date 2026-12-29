package me.damagecap;

import org.bukkit.Material;

/**
 * EDIT YOUR DEFAULTS HERE: icon, default cap (in damage points, 2 = 1 heart), enabled.
 * These are written to config.yml on first start. After that, config.yml wins.
 */
public enum WeaponType {
    SWORD(Material.DIAMOND_SWORD, 8, true),
    AXE(Material.DIAMOND_AXE, 10, true),
    SPEAR(Material.DIAMOND_SPEAR, 10, true),
    MACE(Material.MACE, 12, true),
    TNT_CART(Material.TNT_MINECART, 12, true),
    TRIDENT(Material.TRIDENT, 9, true),
    BOW(Material.BOW, 9, true),
    CROSSBOW(Material.CROSSBOW, 9, true),
    PICKAXE(Material.DIAMOND_PICKAXE, 6, true),
    SHOVEL(Material.DIAMOND_SHOVEL, 6, true),
    HOE(Material.DIAMOND_HOE, 4, true),
    END_CRYSTAL(Material.END_CRYSTAL, 12, false);

    public final Material icon;
    public final double defaultCap;
    public final boolean defaultEnabled;

    WeaponType(Material icon, double defaultCap, boolean defaultEnabled) {
        this.icon = icon;
        this.defaultCap = defaultCap;
        this.defaultEnabled = defaultEnabled;
    }

    public String key() { return "caps." + name().toLowerCase(java.util.Locale.ROOT); }

    public static WeaponType fromItem(Material m) {
        String n = m.name();
        if (m == Material.MACE) return MACE;
        if (m == Material.TRIDENT) return TRIDENT;
        for (WeaponType t : new WeaponType[]{SWORD, AXE, SPEAR, PICKAXE, SHOVEL, HOE}) {
            if (n.endsWith("_" + t.name())) return t;
        }
        return null;
    }
}
