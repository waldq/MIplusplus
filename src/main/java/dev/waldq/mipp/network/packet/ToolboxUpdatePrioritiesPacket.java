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
        changePriorities(context.getPlayer().getMainHandItem(), priorities);
        changePriorities(context.getPlayer().getOffhandItem(), priorities);
    }

    private static void changePriorities(ItemStack stack, ToolboxPriorities priorities) {
        if (!stack.isEmpty() && stack.getItem() instanceof ToolboxItem) {
            stack.set(MIPPComponents.TOOLBOX_PRIORITIES, priorities);
        }
    }
}
