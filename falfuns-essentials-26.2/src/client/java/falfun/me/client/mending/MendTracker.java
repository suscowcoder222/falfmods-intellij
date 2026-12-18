package falfun.me.client.mending;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

/**
 * Tracks equipped armor and calculates how many XP bottles are needed
 * to fully mend each piece via the Mending enchantment.
 *
 * XP Bottle gives 3-11 XP (random), average 7.
 * Each XP point repairs 2 durability.
 * So average durability per bottle = 14.
 */
public class MendTracker {
    public static final MendTracker INSTANCE = new MendTracker();

    // Average XP per bottle = 7, each XP repairs 2 durability
    private static final double AVG_DURABILITY_PER_BOTTLE = 14.0;

    private ArmorPiece[] lastArmorData = new ArmorPiece[4];
    private int tickCounter = 0;

    private MendTracker() {}

    /** Get armor data (refreshes every 5 ticks to reduce overhead) */
    public ArmorPiece[] getArmorData() {
        tickCounter++;
        if (tickCounter % 5 == 0) {
            refresh();
        }
        return lastArmorData;
    }

    /** Force refresh on next call */
    public void markDirty() {
        tickCounter = 0;
    }

    private void refresh() {
        var client = Minecraft.getInstance();
        var player = client.player;
        if (player == null) {
            lastArmorData = new ArmorPiece[4];
            return;
        }

        var inventory = player.getInventory();
        // armor.get(0) = boots, (1) = leggings, (2) = chestplate, (3) = helmet
        var armorItems = inventory.armor;

        for (int i = 0; i < 4; i++) {
            ItemStack stack = armorItems.get(i);
            if (stack.isEmpty()) {
                lastArmorData[i] = new ArmorPiece(null, 0, 0, 0, false);
                continue;
            }

            int maxDamage = stack.getMaxDamage();
            int currentDamage = stack.getDamageValue();
            int damageToRepair = currentDamage; // damage value = how much it's been used

            // Check for Mending enchantment
            boolean hasMending = false;
            try {
                var level = client.level;
                if (level != null) {
                    var enchRegistry = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
                    var mending = enchRegistry.getOrThrow(Enchantments.MENDING);
                    hasMending = EnchantmentHelper.getItemEnchantmentLevel(mending, stack) > 0;
                }
            } catch (Exception e) {
                // Registry API might differ - try direct holder
                try {
                    hasMending = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.MENDING, stack) > 0;
                } catch (Exception e2) {
                    hasMending = false;
                }
            }

            // Calculate bottles needed
            int bottlesNeeded = 0;
            if (hasMending && damageToRepair > 0) {
                bottlesNeeded = (int) Math.ceil(damageToRepair / AVG_DURABILITY_PER_BOTTLE);
            }

            String itemName = stack.getItemHolder().unwrapKey()
                .map(k -> k.location().getPath())
                .orElse("?");

            lastArmorData[i] = new ArmorPiece(itemName, maxDamage, currentDamage, bottlesNeeded, hasMending);
        }
    }

    /** Data for one armor slot */
    public record ArmorPiece(
        String itemName,
        int maxDamage,
        int currentDamage,
        int bottlesNeeded,
        boolean hasMending
    ) {
        public float getDamagePercent() {
            return maxDamage > 0 ? (float) currentDamage / maxDamage : 0;
        }

        public boolean isEquipped() {
            return itemName != null;
        }

        public boolean needsMending() {
            return hasMending && currentDamage > 0 && maxDamage > 0;
        }
    }

    /** Slot name for each index */
    public static String slotName(int index) {
        return switch (index) {
            case 0 -> "Boots";
            case 1 -> "Legs";
            case 2 -> "Chest";
            case 3 -> "Helm";
            default -> "?";
        };
    }
}
