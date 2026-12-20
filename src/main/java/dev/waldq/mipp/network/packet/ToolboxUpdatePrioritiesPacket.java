package dev.waldq.mipp.network.packet;

import dev.waldq.mipp.MIPPComponents;
import dev.waldq.mipp.item.component.ToolboxPriorities;
import dev.waldq.mipp.item.toolbox.ToolboxItem;
import dev.waldq.mipp.network.MIPPCustomPacket;

import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

import net.swedz.tesseract.neoforge.packet.PacketContext;

public record ToolboxUpdatePrioritiesPacket(ToolboxPriorities priorities) implements MIPPCustomPacket {
    public static StreamCodec<ByteBuf, ToolboxUpdatePrioritiesPacket> STREAM_CODEC = ToolboxPriorities.STREAM_CODEC.map(
            ToolboxUpdatePrioritiesPacket::new, ToolboxUpdatePrioritiesPacket::priorities
    );

    @Override
    public void handle(PacketContext context) {
        context.assertServerbound();
        var main = context.getPlayer().getMainHandItem();
        var toolbox = main.getItem() instanceof ToolboxItem ? main : context.getPlayer().getOffhandItem();
        changePriorities(toolbox, priorities);
    }

    private static void changePriorities(ItemStack stack, ToolboxPriorities priorities) {
        if (!stack.isEmpty() && stack.getItem() instanceof ToolboxItem) {
            var previous = stack.get(MIPPComponents.TOOLBOX_PRIORITIES);
            if (previous == null || previous.priorities() == null || previous.priorities().isEmpty()) {
                stack.set(MIPPComponents.TOOLBOX_PRIORITIES, priorities);
                return;
            }
            for (var type : previous.priorities().keySet()) {
                previous.priorities().put(type, priorities.priorities().get(type));
            }
            stack.set(MIPPComponents.TOOLBOX_PRIORITIES, previous);
        }
    }
}
