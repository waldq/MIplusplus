package dev.waldq.mipp.network.packet.toolbox;

import dev.waldq.mipp.item.toolbox.ToolboxItem;
import dev.waldq.mipp.item.toolbox.gui.ToolboxMenu;
import dev.waldq.mipp.network.MIPPCustomPacket;

import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;

import net.swedz.tesseract.neoforge.packet.PacketContext;

public record ToolboxOpenInventoryPacket() implements MIPPCustomPacket {
    public static final StreamCodec<ByteBuf, ToolboxOpenInventoryPacket> STREAM_CODEC = StreamCodec.unit(new ToolboxOpenInventoryPacket());

    @Override
    public void handle(PacketContext context) {
        context.assertServerbound();
        var player = context.getPlayer();
        var inv = player.getInventory();
        int slot = inv.selected;
        var toolbox = inv.getItem(slot);

        if (!(toolbox.getItem() instanceof ToolboxItem)) {
            slot = Inventory.SLOT_OFFHAND;
            toolbox = inv.getItem(slot);
            if (!(toolbox.getItem() instanceof ToolboxItem)) return;
        }

        final var actualToolbox = toolbox;
        final int actualSlot = slot;

        player.openMenu(new SimpleMenuProvider(
                        (id, inventory, otherPlayer) -> new ToolboxMenu(
                                id, inventory, actualToolbox, actualSlot
                        ),
                        toolbox.getHoverName()),
                buf -> buf.writeVarInt(actualSlot)
        );
    }
}
