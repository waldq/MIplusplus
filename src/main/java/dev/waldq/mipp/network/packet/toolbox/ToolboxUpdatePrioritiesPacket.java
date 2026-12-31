package dev.waldq.mipp.network.packet.toolbox;

import dev.waldq.mipp.MIPPComponents;
import dev.waldq.mipp.item.component.ToolboxPriorities;
import dev.waldq.mipp.item.toolbox.ToolboxItem;
import dev.waldq.mipp.item.toolbox.utils.TargetType;
import dev.waldq.mipp.network.MIPPCustomPacket;

import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import net.swedz.tesseract.neoforge.packet.PacketContext;

import java.util.EnumMap;
import java.util.List;

public record ToolboxUpdatePrioritiesPacket(ToolboxPriorities priorities) implements MIPPCustomPacket {
    public static StreamCodec<ByteBuf, ToolboxUpdatePrioritiesPacket> STREAM_CODEC = ToolboxPriorities.STREAM_CODEC.map(
            ToolboxUpdatePrioritiesPacket::new, ToolboxUpdatePrioritiesPacket::priorities
    );

    @Override
    public void handle(PacketContext context) {
        context.assertServerbound();
        ItemStack main = context.getPlayer().getMainHandItem();
        ItemStack toolbox = main.getItem() instanceof ToolboxItem ? main : context.getPlayer().getOffhandItem();
        changePriorities(toolbox, priorities);
    }

    private static void changePriorities(ItemStack stack, ToolboxPriorities priorities) {
        if (stack.isEmpty() || !(stack.getItem() instanceof ToolboxItem)) return;

        ToolboxPriorities previous = stack.get(MIPPComponents.TOOLBOX_PRIORITIES);
        var merged = new EnumMap<TargetType, List<ResourceLocation>>(TargetType.class);
        if (previous != null) merged.putAll(previous.priorities());
        merged.putAll(priorities.priorities());

        stack.set(MIPPComponents.TOOLBOX_PRIORITIES, new ToolboxPriorities(merged));
    }
}
