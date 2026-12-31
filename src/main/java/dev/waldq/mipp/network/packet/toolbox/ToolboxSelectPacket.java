package dev.waldq.mipp.network.packet.toolbox;

import dev.waldq.mipp.MIPPComponents;
import dev.waldq.mipp.item.toolbox.ToolboxItem;
import dev.waldq.mipp.item.toolbox.utils.ToolboxUtils;
import dev.waldq.mipp.network.MIPPCustomPacket;

import io.netty.buffer.ByteBuf;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

import net.swedz.tesseract.neoforge.packet.PacketContext;

public record ToolboxSelectPacket(int slot) implements MIPPCustomPacket {
    public static final StreamCodec<ByteBuf, ToolboxSelectPacket> STREAM_CODEC = ByteBufCodecs.VAR_INT.map(ToolboxSelectPacket::new, ToolboxSelectPacket::slot);

    @Override
    public void handle(PacketContext context) {
        context.assertServerbound();
        if (slot < 0 || slot > ToolboxUtils.TOTAL_SLOTS) return;
        ItemStack main = context.getPlayer().getMainHandItem();
        ItemStack toolbox = main.getItem() instanceof ToolboxItem ? main : context.getPlayer().getOffhandItem();
        selectOrClear(toolbox, slot);

    }

    private static void selectOrClear(ItemStack stack, int selected) {
        if (!stack.isEmpty() && stack.getItem() instanceof ToolboxItem) {
            if (selected == ToolboxUtils.TOTAL_SLOTS) {
                stack.remove(MIPPComponents.TOOLBOX_SELECTED_SLOT);
                return;
            }
            ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
            if (contents == null || selected >= contents.getSlots() || contents.getStackInSlot(selected).isEmpty())
                return;
            stack.set(MIPPComponents.TOOLBOX_SELECTED_SLOT, selected);
        }
    }
}
