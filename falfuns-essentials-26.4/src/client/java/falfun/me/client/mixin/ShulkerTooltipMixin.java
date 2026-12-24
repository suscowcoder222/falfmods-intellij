package falfun.me.client.mixin;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(ItemStack.class)
public class ShulkerTooltipMixin {

    @Inject(method = "getTooltip", at = @At("RETURN"))
    private void onGetTooltip(CallbackInfoReturnable<List<Component>> cir) {
        ItemStack self = (ItemStack) (Object) this;
        List<Component> tooltip = cir.getReturnValue();
        if (tooltip == null || tooltip.isEmpty()) return;

        // Only show detailed tooltip when holding shift
        boolean details = Screen.hasShiftDown();

        // Check for shulker box
        if (self.getItem() instanceof BlockItem blockItem) {
            Block block = blockItem.getBlock();
            if (block instanceof ShulkerBoxBlock) {
                addShulkerTooltip(self, tooltip, details);
            }
        }

        // Check for bundle
        if (self.getItem() instanceof BundleItem) {
            addBundleTooltip(self, tooltip, details);
        }
    }

    private void addShulkerTooltip(ItemStack stack, List<Component> tooltip, boolean details) {
        ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
        if (contents == null) return;

        // Get all non-empty items
        List<ItemStack> nonEmpty = new java.util.ArrayList<>();
        for (int i = 0; i < contents.getSlots(); i++) {
            ItemStack slot = contents.getStackInSlot(i);
            if (!slot.isEmpty()) {
                nonEmpty.add(slot);
            }
        }

        if (nonEmpty.isEmpty()) {
            tooltip.add(Component.literal("§7Empty").italic());
            return;
        }

        // Count total items
        int totalItems = 0;
        for (ItemStack s : nonEmpty) totalItems += s.getCount();

        tooltip.add(Component.literal(""));

        if (details) {
            // Detailed: show each item type with count and name
            java.util.Map<Item, Integer> uniqueItems = new java.util.LinkedHashMap<>();
            java.util.Map<Item, Integer> uniqueCounts = new java.util.LinkedHashMap<>();
            for (ItemStack s : nonEmpty) {
                uniqueItems.merge(s.getItem(), s.getCount(), Integer::sum);
                uniqueCounts.merge(s.getItem(), 1, Integer::sum);
            }

            for (java.util.Map.Entry<Item, Integer> entry : uniqueItems.entrySet()) {
                Item item = entry.getKey();
                int count = entry.getValue();
                int stacks = uniqueCounts.get(item);
                String name = item.getName(ItemStack.EMPTY).getString();
                if (stacks > 1) {
                    tooltip.add(Component.literal(" §7" + count + "x §f" + name + " §7(" + stacks + " stacks)"));
                } else {
                    tooltip.add(Component.literal(" §7" + count + "x §f" + name));
                }
            }
            tooltip.add(Component.literal("§8Total: " + totalItems + " items"));
        } else {
            // Compact: show count per item, grouped
            java.util.Map<Item, Integer> itemCounts = new java.util.LinkedHashMap<>();
            for (ItemStack s : nonEmpty) {
                itemCounts.merge(s.getItem(), s.getCount(), Integer::sum);
            }

            int shown = 0;
            for (java.util.Map.Entry<Item, Integer> entry : itemCounts.entrySet()) {
                if (shown >= 5) {
                    tooltip.add(Component.literal(" §7...and " + (itemCounts.size() - shown) + " more"));
                    break;
                }
                Item item = entry.getKey();
                int count = entry.getValue();
                String name = item.getName(ItemStack.EMPTY).getString();
                tooltip.add(Component.literal(" §7" + count + "x §f" + name));
                shown++;
            }
            tooltip.add(Component.literal("§8Total: " + totalItems + " items"));
            tooltip.add(Component.literal("§7Hold §fShift§7 for details"));
        }
    }

    private void addBundleTooltip(ItemStack stack, List<Component> tooltip, boolean details) {
        BundleContents contents = stack.get(DataComponents.BUNDLE_CONTENTS);
        if (contents == null) return;

        List<ItemStack> items = contents.items();
        if (items.isEmpty()) {
            tooltip.add(Component.literal("§7Empty").italic());
            return;
        }

        int total = 0;
        for (ItemStack s : items) total += s.getCount();

        tooltip.add(Component.literal(""));

        if (details) {
            java.util.Map<Item, Integer> itemCounts = new java.util.LinkedHashMap<>();
            for (ItemStack s : items) {
                itemCounts.merge(s.getItem(), s.getCount(), Integer::sum);
            }
            for (java.util.Map.Entry<Item, Integer> entry : itemCounts.entrySet()) {
                String name = entry.getKey().getName(ItemStack.EMPTY).getString();
                tooltip.add(Component.literal(" §7" + entry.getValue() + "x §f" + name));
            }
            tooltip.add(Component.literal("§8Total: " + total + " items"));
        } else {
            tooltip.add(Component.literal("§7" + items.size() + " item types, " + total + " total"));
            tooltip.add(Component.literal("§7Hold §fShift§7 for details"));
        }
    }
}