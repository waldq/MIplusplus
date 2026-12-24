package dev.waldq.mipp.item.toolbox.gui.screens;

import dev.waldq.mipp.network.packet.toolbox.ToolboxOpenInventoryPacket;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

enum ToolboxScreenTypes {
    INVENTORY(Items.CHEST),
    PRIORITIES(Items.ITEM_FRAME),
    WHEEL(Items.BUCKET);

    private ItemStack stack;

    ToolboxScreenTypes(Item item) {
        this.stack = new ItemStack(item);
    }

    private static final ToolboxScreenTypes[] VALUES = ToolboxScreenTypes.values();

    static final ResourceLocation SELECTED_TAB = ResourceLocation.withDefaultNamespace("container/creative_inventory/tab_top_selected_2");
    static final ResourceLocation UNSELECTED_TAB = ResourceLocation.withDefaultNamespace("container/creative_inventory/tab_top_unselected_2");

    private int getTabX() {
        return 27 * ordinal();
    }

    public static void renderTabs(GuiGraphics graphics, ToolboxScreenTypes selectedTab, boolean skipSelected, int top, int left) {
        for (var type : VALUES) {
            if (skipSelected == (selectedTab == type)) continue;
            int l = left + type.getTabX();
            int t = top;
            var resloc = selectedTab == type ? SELECTED_TAB : UNSELECTED_TAB;

            graphics.blitSprite(resloc, l, t, 26, 32);
            graphics.pose().pushPose();
            graphics.pose().translate(0, 0, 100);
            l += 5;
            t += 8;
            graphics.renderItem(type.stack, l, t);
            graphics.renderItemDecorations(Minecraft.getInstance().font, type.stack, l, t);
            graphics.pose().popPose();
        }
    }

    public static ToolboxScreenTypes getClickedTab(
            double mouseX, double mouseY, int left, int top) {
        for (var tab : VALUES) {
            int x = left + tab.getTabX();
            if (mouseX >= x && mouseX < x + 26
                    && mouseY >= top && mouseY < top + 28) {
                return tab;
            }
        }
        return null;
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button, int left, int top, ItemStack toolbox) {
        if (button != 0) return false;

        var tab = getClickedTab(mouseX, mouseY, left, top);
        if (tab != null) {
            if (tab == this) return true;
            var mc = Minecraft.getInstance();

            if (this == INVENTORY) {
                var player = mc.player;
                player.connection.send(new ServerboundContainerClosePacket(
                        player.containerMenu.containerId));
                player.containerMenu = player.inventoryMenu;
            }
            switch (tab) {
                case INVENTORY -> new ToolboxOpenInventoryPacket().sendToServer();
                case PRIORITIES -> Minecraft.getInstance().setScreen(new ToolboxPriorityScreen(toolbox));
                case WHEEL -> Minecraft.getInstance().setScreen(new ToolboxWheelScreen(toolbox));
            }
            return true;
        }
        return false;
    }
}
