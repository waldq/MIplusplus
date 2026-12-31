package dev.waldq.mipp.item.toolbox.gui.screens;

import dev.waldq.mipp.MIPP;
import dev.waldq.mipp.item.toolbox.utils.ToolboxUtils;
import dev.waldq.mipp.network.packet.toolbox.ToolboxOpenInventoryPacket;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

enum ToolboxScreenTypes {
    INVENTORY(MIPP.text().toolbox().tabs().inventory()),
    PRIORITIES(MIPP.text().toolbox().tabs().priorities()),
    WHEEL(MIPP.text().toolbox().tabs().wheel());

    private final Component text;

    ToolboxScreenTypes(Component text) {
        this.text = text;
    }

    private static final ToolboxScreenTypes[] VALUES = ToolboxScreenTypes.values();

    static final ResourceLocation SELECTED_TAB = ResourceLocation.withDefaultNamespace("container/creative_inventory/tab_top_selected_2");
    static final ResourceLocation UNSELECTED_TAB = ResourceLocation.withDefaultNamespace("container/creative_inventory/tab_top_unselected_2");

    private int getTabX() {
        return 27 * ordinal();
    }

    public static void renderTabs(GuiGraphics graphics, ToolboxScreenTypes selectedTab, boolean skipSelected, int left, int top, ItemStack stack) {
        for (ToolboxScreenTypes type : VALUES) {
            if (skipSelected == (selectedTab == type)) continue;
            int l = left + type.getTabX();
            int t = top;
            ResourceLocation resloc = selectedTab == type ? SELECTED_TAB : UNSELECTED_TAB;

            graphics.blitSprite(resloc, l, t, 26, 32);
            graphics.pose().pushPose();
            graphics.pose().translate(0, 0, 100);
            l += 5;
            t += 8;
            switch (type) {
                case INVENTORY -> graphics.renderItem(stack, l, t);
                case PRIORITIES -> graphics.blitSprite(MIPP.id("toolbox/priorities"), l, t, 16, 16);
                case WHEEL -> graphics.blitSprite(MIPP.id("toolbox/select"), l, t, 16, 16);
            }

            graphics.pose().popPose();
        }
    }

    public static void renderTabTooltip(GuiGraphics graphics, double mouseX, double mouseY, int left, int top) {
        for (ToolboxScreenTypes type : VALUES) {
            int x = left + type.getTabX();
            if (mouseX <= x || mouseX > x + 26 || mouseY <= top || mouseY > top + 31) continue;

            graphics.renderTooltip(Minecraft.getInstance().font, type.text, (int) mouseX, (int) mouseY);
        }
    }

    public static ToolboxScreenTypes getClickedTab(
            double mouseX, double mouseY, int left, int top) {
        for (ToolboxScreenTypes tab : VALUES) {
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

        ToolboxScreenTypes tab = getClickedTab(mouseX, mouseY, left, top);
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
                case PRIORITIES -> Minecraft.getInstance().setScreen(new ToolboxPriorityScreen(
                        ToolboxUtils.getHeldToolboxOrEmpty(mc.player)
                ));
                case WHEEL -> Minecraft.getInstance().setScreen(new ToolboxWheelScreen(toolbox));
            }
            return true;
        }
        return false;
    }
}
