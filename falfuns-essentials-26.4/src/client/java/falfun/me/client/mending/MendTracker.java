package falfun.me.client.mending;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EquipmentSlot;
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

    private static final double AVG_DURABILITY_PER_BOTTLE = 14.0;

    private static final EquipmentSlot[] ARMOR_SLOTS = {
        EquipmentSlot.FEET,    // boots
        EquipmentSlot.LEGS,    // leggings
        EquipmentSlot.CHEST,   // chestplate
        EquipmentSlot.HEAD     // helmet
    };

    private ArmorPiece[] lastArmorData = new ArmorPiece[] {
        new ArmorPiece(null, 0, 0, 0, 0, false),
        new ArmorPiece(null, 0, 0, 0, 0, false),
        new ArmorPiece(null, 0, 0, 0, 0, false),
        new ArmorPiece(null, 0, 0, 0, 0, false)
    };
    private int tickCounter = 5; // force refresh on first call

    private MendTracker() {}

    public ArmorPiece[] getArmorData() {
        tickCounter++;
        if (tickCounter % 5 == 0) {
            refresh();
        }
        return lastArmorData;
    }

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

        for (int i = 0; i < 4; i++) {
            ItemStack stack = player.getItemBySlot(ARMOR_SLOTS[i]);
            if (stack.isEmpty()) {
                lastArmorData[i] = new ArmorPiece(null, 0, 0, 0, 0, false);
                continue;
            }

            int maxDamage = stack.getMaxDamage();
            int currentDamage = stack.getDamageValue();
            int damageToRepair = currentDamage;

            boolean hasMending = false;
            try {
                var level = client.level;
                if (level != null) {
                    var enchRegistry = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
                    var mendingHolder = enchRegistry.getOrThrow(Enchantments.MENDING);
                    hasMending = EnchantmentHelper.getItemEnchantmentLevel(mendingHolder, stack) > 0;
                }
            } catch (Exception e) {
                hasMending = false;
            }

            int bottlesNeeded = 0;
            int bottlesWorstCase = 0;
            if (hasMending && damageToRepair > 0) {
                bottlesNeeded = (int) Math.ceil(damageToRepair / AVG_DURABILITY_PER_BOTTLE);
                bottlesWorstCase = (int) Math.ceil(damageToRepair / 6.0); // min 3 XP × 2 durability
            }

            String itemName = "?";
            try {
                var itemKey = BuiltInRegistries.ITEM.getKey(stack.getItem());
                if (itemKey != null) itemName = itemKey.getPath();
            } catch (Exception e) {
                itemName = "?";
            }

            lastArmorData[i] = new ArmorPiece(itemName, maxDamage, currentDamage, bottlesNeeded, bottlesWorstCase, hasMending);
        }
    }

    public record ArmorPiece(
        String itemName,
        int maxDamage,
        int currentDamage,
        int bottlesNeeded,
        int bottlesWorstCase,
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