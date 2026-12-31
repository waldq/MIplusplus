package dev.waldq.mipp.item.toolbox.gui.screens;

import aztech.modern_industrialization.MI;

import dev.waldq.mipp.MIPPComponents;
import dev.waldq.mipp.item.component.ToolboxPriorities;
import dev.waldq.mipp.item.toolbox.utils.TargetType;
import dev.waldq.mipp.item.toolbox.utils.ToolboxUtils;
import dev.waldq.mipp.network.packet.toolbox.ToolboxUpdatePrioritiesPacket;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.*;

public class ToolboxPriorityScreen extends Screen {
    private static final ResourceLocation SLOT_ATLAS = MI.id("textures/gui/container/slot_atlas.png");
    private static final ResourceLocation PANEL = ResourceLocation.withDefaultNamespace("recipe_book/overlay_recipe");

    private ItemStack toolbox;

    private int left;
    private int top;
    private int tabLeft;
    private int tabTop;

    private int dragRow = -1;
    private int dragFrom = -1;
    private final Set<TargetType> changedRows = EnumSet.noneOf(TargetType.class);
    private double pressX;
    private double pressY;
    private boolean dragging;

    private final Map<TargetType, List<PriorityEntry>> priorities;

    public ToolboxPriorityScreen(ItemStack toolbox) {
        super(toolbox.getHoverName());

        this.toolbox = toolbox;

        if (toolbox.get(DataComponents.CONTAINER) == null)
            throw new IllegalStateException("Opened toolbox priority screen without a toolbox");
        var contents = toolbox.get(DataComponents.CONTAINER);

        ToolboxPriorities pr = toolbox.get(MIPPComponents.TOOLBOX_PRIORITIES);
        Map<TargetType, List<ResourceLocation>> savedByType =
                pr == null || pr.priorities() == null ? Map.of() : pr.priorities();

        List<PriorityEntry> entries = contents.stream()
                .limit(ToolboxUtils.TOOL_SLOTS)
                .filter(stack -> !stack.isEmpty())
                .map(stack -> new PriorityEntry(
                        BuiltInRegistries.ITEM.getKey(stack.getItem()), stack))
                .toList();

        Map<TargetType, List<PriorityEntry>> temp = new HashMap<>();

        for (TargetType type : TargetType.VALUES) {
            List<ResourceLocation> saved = savedByType.getOrDefault(type, List.of());
            List<PriorityEntry> row = new ArrayList<>(entries);

            row.sort(Comparator.comparingInt(entry -> {
                int position = saved.indexOf(entry.id());
                return position >= 0 ? position : Integer.MAX_VALUE;
            }));

            temp.put(type, row);
        }

        priorities = temp;
    }

    @Override
    protected void init() {
        left = (width - 176) / 2;
        top = (height - ToolboxWheelScreen.SIZE - 26) / 2 + 26;

        tabLeft = (width - 80) / 2;
        tabTop = top - 28;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);

        graphics.drawString(this.font, this.title, left + 8, top + 6, 0xff404040, false);

        for (int i = 0; i < TargetType.VALUES.length; i++) {
            int slotY = slotY(i);
            TargetType type = TargetType.VALUES[i];
            graphics.drawString(this.font, type.text, left + 8, labelY(i), 0xff404040, false);

            List<PriorityEntry> list = priorities.get(type);
            boolean moving = dragging && i == dragRow;
            int to = moving ? getHoveredSlotIndex(mouseX, list.size()) : -1;
            if (moving && to < 0) to = dragFrom;

            for (int j = 0; j < ToolboxUtils.TOOL_SLOTS; j++) {
                int slotX = slotX(j);
                graphics.blit(SLOT_ATLAS, slotX, slotY, 0, 0, 18, 18);

                if (j >= list.size()) continue;

                int index = j;
                if (moving) {
                    if (j == to) continue;

                    if (dragFrom < to && j >= dragFrom && j < to) {
                        index++;
                    } else if (dragFrom > to && j > to && j <= dragFrom) {
                        index--;
                    }
                }
                graphics.renderItem(list.get(index).stack, slotX + 1, slotY + 1);
            }
        }

        if (dragRow >= 0 && dragging) {
            List<PriorityEntry> row = priorities.get(TargetType.VALUES[dragRow]);
            int slot = getHoveredSlotIndex(mouseX, row.size());
            int y = slotY(dragRow);

            if (slot >= 0) {
                AbstractContainerScreen.renderSlotHighlight(graphics, slotX(slot) + 1, y + 1, 0);
            }

            graphics.pose().pushPose();
            graphics.pose().translate(0, 0, 100);
            graphics.renderItem(row.get(dragFrom).stack(), mouseX - 8, mouseY - 8);
            graphics.pose().popPose();
        }

        ToolboxScreenTypes.renderTabTooltip(graphics, mouseX, mouseY, tabLeft, tabTop);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        ToolboxScreenTypes.renderTabs(graphics, ToolboxScreenTypes.PRIORITIES, true, tabLeft, tabTop, toolbox);
        graphics.blitSprite(PANEL, left, top, 176, 152);
        ToolboxScreenTypes.renderTabs(graphics, ToolboxScreenTypes.PRIORITIES, false, tabLeft, tabTop, toolbox);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (ToolboxScreenTypes.PRIORITIES.mouseClicked(mouseX, mouseY, button, tabLeft, tabTop, toolbox)) return true;

        if (button == 0 && mouseX >= slotX(0)) {
            int col = (int) ((mouseX - slotX(0)) / 18);
            for (int i = 0; i < TargetType.VALUES.length; i++) {
                List<PriorityEntry> row = priorities.get(TargetType.VALUES[i]);
                int y = slotY(i);
                if (mouseY >= y && mouseY < y + 18 && col < row.size()) {
                    dragRow = i;
                    dragFrom = col;
                    pressX = mouseX;
                    pressY = mouseY;
                    dragging = false;
                    return true;
                }
            }

        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (button != 0 || dragRow < 0) {
            return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
        }

        double x = mouseX - pressX;
        double y = mouseY - pressY;
        if (x * x + y * y >= 9) {
            dragging = true;
        }
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button != 0 || dragRow < 0) {
            return super.mouseReleased(mouseX, mouseY, button);
        }

        TargetType type = TargetType.VALUES[dragRow];
        List<PriorityEntry> row = priorities.get(type);
        int to = dragging ? getHoveredSlotIndex(mouseX, row.size()) : -1;
        int from = dragFrom;
        dragRow = -1;
        dragFrom = -1;
        dragging = false;

        if (to >= 0 && to != from) {
            PriorityEntry entry = row.remove(from);
            row.add(to, entry);
            changedRows.add(type);
        }
        return true;
    }

    @Override
    public void removed() {
        if (!changedRows.isEmpty()) {
            var updates = new EnumMap<TargetType, List<ResourceLocation>>(TargetType.class);
            for (TargetType type : changedRows) {
                updates.put(type, priorities.get(type).stream()
                        .map(PriorityEntry::id)
                        .toList());
            }
            new ToolboxUpdatePrioritiesPacket(new ToolboxPriorities(updates)).sendToServer();
        }

        super.removed();
    }

    private int getHoveredSlotIndex(double mouseX, int size) {
        if (mouseX < slotX(0) || mouseX > slotX(ToolboxUtils.TOOL_SLOTS)) {
            return -1;
        }
        return Math.min(size - 1, (int) ((mouseX - slotX(0)) / 18));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private int slotX(int col) {
        return left + 7 + col * 18;
    }

    private int slotY(int row) {
        return top + 31 + row * 32;
    }

    private int labelY(int row) {
        return slotY(row) - 11;
    }

    private record PriorityEntry(ResourceLocation id, ItemStack stack) {}
}
