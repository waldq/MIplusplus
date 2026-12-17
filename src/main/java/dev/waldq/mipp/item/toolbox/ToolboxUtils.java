package dev.waldq.mipp.item.toolbox;

import dev.waldq.mipp.MIPPComponents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

public class ToolboxUtils {
    public static final int TOOL_SLOTS = 9;
    public static final int TOTAL_SLOTS = 18;
    public static final int TOTAL_SLOTS_HALF = TOTAL_SLOTS / 2;

    public static ItemStack getStackOrSelf(ItemStack toolbox, Level level, BlockHitResult hit) {
        if (!(toolbox.has(DataComponents.CONTAINER) && toolbox.getItem() instanceof ToolboxItem)) return toolbox;
        var priorities = toolbox.get(MIPPComponents.TOOLBOX_PRIORITIES);
        if (priorities == null || priorities.priorities() == null || priorities.priorities().isEmpty()) return toolbox;

        var contents = toolbox.get(DataComponents.CONTAINER);
        if (contents == null || contents.getSlots() == 0) return toolbox;

        var target = TargetType.getTypeFor(level, hit);
        var pr = priorities.priorities().get(target);
        if (pr == null || pr.isEmpty()) return toolbox;


        for (var resloc : pr) {
            for (int j = 0; j < contents.getSlots(); j++) {
                var stack = contents.getStackInSlot(j);
                if (!stack.isEmpty() && resloc.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()))) {
                    return stack;
                }
            }
        }
        return toolbox;
    }

    public static int getPrioritySlotOrSelf(ItemStack toolbox, Level level, BlockHitResult hit) {
        if (!(toolbox.has(DataComponents.CONTAINER) && toolbox.getItem() instanceof ToolboxItem)) return ToolboxUtils.TOTAL_SLOTS;
        var priorities = toolbox.get(MIPPComponents.TOOLBOX_PRIORITIES);
        if (priorities == null || priorities.priorities() == null || priorities.priorities().isEmpty()) return ToolboxUtils.TOTAL_SLOTS;

        var contents = toolbox.get(DataComponents.CONTAINER);
        if (contents == null || contents.getSlots() == 0) return ToolboxUtils.TOTAL_SLOTS;

        var target = TargetType.getTypeFor(level, hit);
        var pr = priorities.priorities().get(target);
        if (pr == null || pr.isEmpty()) return ToolboxUtils.TOTAL_SLOTS;


        for (var resloc : pr) {
            for (int i = 0; i < contents.getSlots(); i++) {
                var stack = contents.getStackInSlot(i);
                if (!stack.isEmpty() && resloc.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()))) {
                    return i;
                }
            }
        }
        return ToolboxUtils.TOTAL_SLOTS;
    }

    public static ItemStack getHeldToolboxOrEmpty(Player player) {
        if (player.getMainHandItem().getItem() instanceof ToolboxItem) return player.getMainHandItem();
        if (player.getOffhandItem().getItem() instanceof ToolboxItem) return player.getOffhandItem();
        return ItemStack.EMPTY;
    }

    private ToolboxUtils() {}
}
