package dev.waldq.mipp.item.toolbox.gui.screens;

import aztech.modern_industrialization.MI;

import dev.waldq.mipp.item.toolbox.gui.ToolboxMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ToolboxInventoryScreen extends AbstractContainerScreen<ToolboxMenu> {
    private static final ResourceLocation SLOT_ATLAS = MI.id("textures/gui/container/slot_atlas.png");
    private static final ResourceLocation BACKGROUND = MI.id("textures/gui/container/background.png");

    private int tabLeft;
    private int tabTop;

    public ToolboxInventoryScreen(ToolboxMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);

        this.imageWidth = 176;
        this.imageHeight = 154;
        this.inventoryLabelY = 60;
    }

    @Override
    protected void init() {
        super.init();
        leftPos = (width - imageWidth) / 2;
        topPos = (height - ToolboxWheelScreen.SIZE - 26) / 2 + 26;

        tabLeft = leftPos + (imageWidth - 80) / 2;
        tabTop = topPos - 28;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        ToolboxScreenTypes.renderTabTooltip(graphics, mouseX, mouseY, tabLeft, tabTop);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        ItemStack toolbox = minecraft.player.getInventory().getItem(menu.toolboxSlotIndex);

        ToolboxScreenTypes.renderTabs(graphics, ToolboxScreenTypes.INVENTORY, true, tabLeft, tabTop, toolbox);
        graphics.blit(BACKGROUND, leftPos, topPos + 4,
                0, 256 - imageHeight + 4, 176, imageHeight - 4);
        graphics.blit(BACKGROUND, leftPos, topPos, 0, 0, 176, 4);
        ToolboxScreenTypes.renderTabs(graphics, ToolboxScreenTypes.INVENTORY, false, tabLeft, tabTop, toolbox);

        for (int i = 0; i < 18; i++) {
            Slot slot = menu.slots.get(i);
            graphics.blit(SLOT_ATLAS, leftPos + slot.x - 1, topPos + slot.y - 1,
                    0, 0, 18, 18);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (ToolboxScreenTypes.INVENTORY.mouseClicked(mouseX, mouseY, button, tabLeft, tabTop,
                minecraft.player.getInventory().getItem(menu.toolboxSlotIndex))) return true;
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
