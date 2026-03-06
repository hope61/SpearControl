package org.hope.spearControl;

import org.bukkit.enchantments.Enchantment;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import java.util.Set;
import java.util.HashSet;

public class Utils {
    private static final Set<Material> SPEAR_MATERIALS = Set.of(
        Material.WOODEN_SPEAR,
        Material.STONE_SPEAR,
        Material.IRON_SPEAR,
        Material.GOLDEN_SPEAR,
        Material.DIAMOND_SPEAR,
        Material.NETHERITE_SPEAR
    );
    
    /**
     * Safely checks if the LUNGE enchantment exists in the current Minecraft version.
     * @return the LUNGE enchantment if it exists, null otherwise
     */
    public static Enchantment getLungeEnchantment() {
        try {
            return Enchantment.LUNGE;
        } catch (NoSuchFieldError | NullPointerException e) {
            return null;
        }
    }
    
    /**
     * Checks if the LUNGE enchantment is available in the current version.
     * @return true if LUNGE enchantment exists, false otherwise
     */
    public static boolean hasLungeEnchantment() {
        return getLungeEnchantment() != null;
    }
    
    /**
     * Checks if the given material is a spear.
     * @param material the material to check
     * @return true if the material is a spear, false otherwise
     */
    public static boolean isSpear(Material material) {
        return material != null && SPEAR_MATERIALS.contains(material);
    }
    
    /**
     * Checks if the given ItemStack is a spear.
     * @param item the ItemStack to check
     * @return true if the item is a spear, false otherwise
     */
    public static boolean isSpear(org.bukkit.inventory.ItemStack item) {
        return item != null && isSpear(item.getType());
    }
}
