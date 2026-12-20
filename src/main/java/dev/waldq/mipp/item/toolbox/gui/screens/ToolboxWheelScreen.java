package dev.waldq.mipp.item.toolbox.gui.screens;

import com.mojang.blaze3d.vertex.VertexConsumer;

import dev.waldq.mipp.item.toolbox.ToolboxUtils;
import dev.waldq.mipp.network.packet.toolbox.ToolboxSelectPacket;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

import org.joml.Matrix4f;

import java.util.List;

public class ToolboxWheelScreen extends Screen {
    private static final float STEP = Mth.TWO_PI / (ToolboxUtils.TOTAL_SLOTS_HALF + 1);
    private static final float GROW = 1;
    private static final float GAP = 2;
    private static final int SEGMENTS = 6;

    private static final float INNER_RADIUS = 38;
    private static final float INNER_MIDDLE_RADIUS = 68;
    private static final float OUTER_MIDDLE_RADIUS = 70;
    private static final float OUTER_RADIUS = 100;

    private static final int BG_COLOR = 0x601f1f1f;
    private static final int SECTOR_COLOR = 0xff444444;
    private static final int HOVERED_COLOR = 0xffaaaaaa;

    private final ItemStack toolbox;
    private final List<ItemStack> stacks;
    private int centerX;
    private int centerY;


    public ToolboxWheelScreen(ItemStack toolbox) {
        super(toolbox.getHoverName());

        if (toolbox.get(DataComponents.CONTAINER) == null) throw new IllegalStateException("Opened toolbox wheel without a toolbox");
        var contents = toolbox.get(DataComponents.CONTAINER);
        this.toolbox = toolbox;
        var slots = NonNullList.withSize(ToolboxUtils.TOTAL_SLOTS, ItemStack.EMPTY);
        contents.copyInto(slots);
        this.stacks = slots;
    }

    @Override
    protected void init() {
        centerX = width / 2;
        centerY = height / 2;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);

        int hovered = getHoveredSlotAt(mouseX, mouseY);
        var pose = graphics.pose();
        var buf = graphics.bufferSource().getBuffer(RenderType.gui());

        renderBackgroundCircle(buf, pose.last().pose(), OUTER_RADIUS + 20, BG_COLOR);
        for (int i = 0; i <= ToolboxUtils.TOTAL_SLOTS; i++) {
            if (i != hovered) renderSector(buf, pose.last().pose(), i, false);
        }
        graphics.flush();

        for (int i = 0; i <= ToolboxUtils.TOTAL_SLOTS; i++) {
            if (i == hovered) continue;
            var stack = stackForSector(i);
            if (!stack.isEmpty()) renderItem(graphics, stack, i, false);
        }

        if (hovered < 0) return;

        var stack = stackForSector(hovered);
        pose.pushPose();
        pose.translate(0, 0, 220);
        buf = graphics.bufferSource().getBuffer(RenderType.gui());

        renderSector(buf, pose.last().pose(), hovered, !stack.isEmpty());
        graphics.flush();

        if (!stack.isEmpty()) renderItem(graphics, stack, hovered, true);
        pose.popPose();

        if (!stack.isEmpty()) graphics.renderTooltip(this.font, stack.getHoverName(), mouseX, mouseY);

    }

    private void renderSector(VertexConsumer buf, Matrix4f pose, int index, boolean hovered) {
        int pos = index == ToolboxUtils.TOTAL_SLOTS ? 0 : index % ToolboxUtils.TOTAL_SLOTS_HALF + 1;
        float mid = -Mth.HALF_PI + pos * STEP;
        float a0 = mid - STEP / 2;
        float a1 = mid + STEP / 2;

        boolean innerCircle = index < ToolboxUtils.TOTAL_SLOTS_HALF;
        boolean isToolboxSector = index == ToolboxUtils.TOTAL_SLOTS;

        float inner = (isToolboxSector
                ? INNER_RADIUS
                : (innerCircle ? INNER_RADIUS : OUTER_MIDDLE_RADIUS)
        )
                - (hovered ? GROW : 0);
        float outer = (isToolboxSector
                ? OUTER_RADIUS
                : (innerCircle ? INNER_MIDDLE_RADIUS : OUTER_RADIUS)
        )
                + (hovered ? GROW : 0);

        int color = hovered ? HOVERED_COLOR : SECTOR_COLOR;
        renderAbstractSector(buf, pose, inner, outer, a0, a1, 0f, 0xFF000000, hovered);
        renderAbstractSector(buf, pose, inner, outer, a0, a1, 1f, 0xFFEEEEEE, hovered);
        renderAbstractSector(buf, pose, inner, outer, a0, a1, 3f, color, hovered);
    }

    private ItemStack stackForSector(int index) {
        if (index == ToolboxUtils.TOTAL_SLOTS) return toolbox;
        return index < stacks.size() ? stacks.get(index) : ItemStack.EMPTY;
    }

    private void renderItem(GuiGraphics graphics, ItemStack stack, int index, boolean hovered) {
        int pos = index == ToolboxUtils.TOTAL_SLOTS ? 0 : index % ToolboxUtils.TOTAL_SLOTS_HALF + 1;
        float mid = -Mth.HALF_PI + pos * STEP;

        boolean innerCircle = index < ToolboxUtils.TOTAL_SLOTS_HALF;
        boolean isToolboxSector = index == ToolboxUtils.TOTAL_SLOTS;
        float inner = (isToolboxSector
                ? INNER_RADIUS
                : (innerCircle ? INNER_RADIUS : OUTER_MIDDLE_RADIUS));
        float outer = (isToolboxSector
                ? OUTER_RADIUS
                : (innerCircle ? INNER_MIDDLE_RADIUS : OUTER_RADIUS));

        float r = (inner + outer) / 2;
        int x = Math.round(centerX + Mth.cos(mid) * r) - 8;
        int y = Math.round(centerY + Mth.sin(mid) * r) - 8;

        graphics.renderItem(stack, x, y);
        graphics.renderItemDecorations(this.font, stack, x, y);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            var hovered = getHoveredSlotAt(mouseX, mouseY);
            if (hovered >= 0 && (hovered == ToolboxUtils.TOTAL_SLOTS || !stacks.get(hovered).isEmpty())) {
                new ToolboxSelectPacket(hovered).sendToServer();
                this.onClose();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private int getHoveredSlotAt(double mouseX, double mouseY) {
        double dx = mouseX - centerX;
        double dy = mouseY - centerY;
        double dist = dx * dx + dy * dy;
        if (dist <= INNER_RADIUS * INNER_RADIUS || dist > OUTER_RADIUS * OUTER_RADIUS) return -1;

        double theta = Math.atan2(dy, dx) + Mth.HALF_PI;
        theta = (theta + Mth.TWO_PI) % Mth.TWO_PI;
        if (theta <= STEP / 2 || theta >= Mth.TWO_PI - STEP / 2) return ToolboxUtils.TOTAL_SLOTS;

        int hovered = (int) ((theta - STEP / 2) / STEP);
        return dist <= OUTER_MIDDLE_RADIUS * OUTER_MIDDLE_RADIUS ? hovered : hovered + 9;
    }

    private void renderAbstractSector(
            VertexConsumer buf,
            Matrix4f pose,
            float r0, float r1,
            float a0, float a1,
            float inset,
            int argb,
            boolean hovered
    ) {
        r0 += inset;
        r1 -= inset;
        float sideInset = GAP / 2 - (hovered ? GROW : 0) + inset;

        float d0 = (float) Math.asin(sideInset / r0);
        float d1 = (float) Math.asin(sideInset / r1);
        float step = (a1 - a0) / SEGMENTS;

        for (int s = 0; s < SEGMENTS; s++) {
            boolean first = s == 0;
            boolean last = s == SEGMENTS - 1;

            float b0 = a0 + s * step;
            float b1 = a0 + (s + 1) * step;

            vertex(buf, pose, r0, b0 + (first ? d0 : 0f), argb);
            vertex(buf, pose, r0, b1 - (last  ? d0 : 0f), argb);
            vertex(buf, pose, r1, b1 - (last  ? d1 : 0f), argb);
            vertex(buf, pose, r1, b0 + (first ? d1 : 0f), argb);
        }
    }

    private void renderBackgroundCircle(VertexConsumer buf, Matrix4f pose, float r, int argb) {
        int segments = SEGMENTS * (ToolboxUtils.TOTAL_SLOTS_HALF + 1);
        float incr = Mth.TWO_PI / segments;

        for (int s = 0; s < segments; s += 2) {
            vertex(buf, pose, 0, 0, argb);
            vertex(buf, pose, r, (s + 2) * incr, argb);
            vertex(buf, pose, r, (s + 1) * incr, argb);
            vertex(buf, pose, r, s * incr, argb);
        }
    }

    private void vertex(VertexConsumer buf, Matrix4f pose, float r, float a, int argb) {
        buf.addVertex(pose, centerX + Mth.cos(a) * r, centerY + Mth.sin(a) * r, 0).setColor(argb);
    }
}
