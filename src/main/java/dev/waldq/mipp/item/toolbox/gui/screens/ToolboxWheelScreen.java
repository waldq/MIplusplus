package dev.waldq.mipp.item.toolbox.gui.screens;

import com.mojang.blaze3d.vertex.VertexConsumer;

import dev.waldq.mipp.MIPPComponents;
import dev.waldq.mipp.item.toolbox.ToolboxItem;
import dev.waldq.mipp.item.toolbox.utils.ToolboxUtils;
import dev.waldq.mipp.network.packet.toolbox.ToolboxSelectPacket;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

import org.joml.Matrix4f;

import java.util.List;

public class ToolboxWheelScreen extends Screen {
    private static final ResourceLocation PANEL = ResourceLocation.withDefaultNamespace("recipe_book/overlay_recipe");
    static final int SIZE = 208;

    private static final float STEP = Mth.TWO_PI / (ToolboxUtils.TOTAL_SLOTS_HALF + 1);
    private static final float GAP = 2;
    private static final int SEGMENTS = 6;

    private static final float OUTER_RADIUS = SIZE / 2f - 7;
    private static final float OUTER_MIDDLE_RADIUS = OUTER_RADIUS - 30;
    private static final float INNER_MIDDLE_RADIUS = OUTER_MIDDLE_RADIUS - 2;
    private static final float INNER_RADIUS = INNER_MIDDLE_RADIUS - 30;

    private static final int BORDER_INSET = 1;
    private static final int BEVEL_INSET = BORDER_INSET + 2;

    private static final int SECTOR_COLOR = 0xffc6c6c6;
    private static final int INDENTED_SECTOR_COLOR = 0xff8b8b8b;
    private static final int DARK = 0xff555555;
    private static final int LIGHT = 0xffffffff;

    private final ItemStack toolbox;
    private final List<ItemStack> stacks;

    private int centerX;
    private int centerY;
    private int left;
    private int top;

    private int tabLeft;
    private int tabTop;


    public ToolboxWheelScreen(ItemStack toolbox) {
        super(toolbox.getHoverName());

        if (!(toolbox.getItem() instanceof ToolboxItem) || toolbox.get(DataComponents.CONTAINER) == null)
            throw new IllegalStateException("Opened toolbox wheel without a toolbox");
        var contents = toolbox.get(DataComponents.CONTAINER);
        this.toolbox = toolbox;
        NonNullList<ItemStack> slots = NonNullList.withSize(ToolboxUtils.TOTAL_SLOTS, ItemStack.EMPTY);
        contents.copyInto(slots);
        this.stacks = slots;
    }

    @Override
    protected void init() {
        left = (width - SIZE) / 2;
        top = (height - SIZE - 26) / 2 + 26;
        centerX = left + SIZE / 2;
        centerY = top + SIZE / 2;

        tabLeft = (width - 80) / 2;
        tabTop = top - 28;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);

        int hovered = getHoveredSlotAt(mouseX, mouseY);
        int current = getSelectedIndexOrSelf();
        var pose = graphics.pose();
        var buf = graphics.bufferSource().getBuffer(RenderType.gui());

        ToolboxScreenTypes.renderTabs(graphics, ToolboxScreenTypes.WHEEL, true, tabLeft, tabTop, toolbox);
        graphics.blitSprite(PANEL, left, top, SIZE, SIZE);
        ToolboxScreenTypes.renderTabs(graphics, ToolboxScreenTypes.WHEEL, false, tabLeft, tabTop, toolbox);

        buf = graphics.bufferSource().getBuffer(RenderType.gui());

        for (int i = 0; i <= ToolboxUtils.TOTAL_SLOTS; i++) {
            if (i != hovered) renderSector(buf, pose.last().pose(), i, false, i == current);
        }
        graphics.flush();

        for (int i = 0; i <= ToolboxUtils.TOTAL_SLOTS; i++) {
            if (i == hovered) continue;
            ItemStack stack = stackForSector(i);
            if (!stack.isEmpty()) renderItem(graphics, stack, i);
        }

        ToolboxScreenTypes.renderTabTooltip(graphics, mouseX, mouseY, tabLeft, tabTop);

        if (hovered < 0) return;

        ItemStack stack = stackForSector(hovered);
        pose.pushPose();
        pose.translate(0, 0, 1);
        buf = graphics.bufferSource().getBuffer(RenderType.gui());

        renderSector(buf, pose.last().pose(), hovered, !stack.isEmpty(), hovered == current);
        graphics.flush();

        if (!stack.isEmpty()) renderItem(graphics, stack, hovered);

        pose.translate(0, 0, 2);
        if (!stack.isEmpty()) graphics.renderTooltip(this.font, stack.getHoverName(), mouseX, mouseY);
        pose.popPose();
    }

    private void renderSector(VertexConsumer buf, Matrix4f pose, int index, boolean hovered, boolean indented) {
        int pos = index == ToolboxUtils.TOTAL_SLOTS ? 0 : index % ToolboxUtils.TOTAL_SLOTS_HALF + 1;
        float mid = -Mth.HALF_PI + pos * STEP;
        float a0 = mid - STEP / 2;
        float a1 = mid + STEP / 2;

        boolean innerCircle = index < ToolboxUtils.TOTAL_SLOTS_HALF;
        boolean isToolboxSector = index == ToolboxUtils.TOTAL_SLOTS;

        float inner = (isToolboxSector
                ? INNER_RADIUS
                : (innerCircle ? INNER_RADIUS : OUTER_MIDDLE_RADIUS)
        );
        float outer = (isToolboxSector
                ? OUTER_RADIUS
                : (innerCircle ? INNER_MIDDLE_RADIUS : OUTER_RADIUS)
        );

        renderAbstractSector(buf, pose, inner, outer, a0, a1, 0f, 0xFF000000, hovered, indented);
        renderBevel(buf, pose, inner, outer, a0, a1, indented);
        renderAbstractSector(buf, pose, inner, outer, a0, a1, BEVEL_INSET, SECTOR_COLOR, hovered, indented);
    }

    private ItemStack stackForSector(int index) {
        if (index == ToolboxUtils.TOTAL_SLOTS) return toolbox;
        return index < stacks.size() ? stacks.get(index) : ItemStack.EMPTY;
    }

    private void renderItem(GuiGraphics graphics, ItemStack stack, int index) {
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
        if (!isToolboxSector) graphics.renderItemDecorations(this.font, stack, x, y);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (ToolboxScreenTypes.WHEEL.mouseClicked(mouseX, mouseY, button, tabLeft, tabTop, toolbox)) return true;

        if (button == 0) {
            int hovered = getHoveredSlotAt(mouseX, mouseY);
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

    private int getSelectedIndexOrSelf() {
        var selected = toolbox.get(MIPPComponents.TOOLBOX_SELECTED_SLOT);
        return selected == null ? ToolboxUtils.TOTAL_SLOTS : selected;
    }

    private float angle(float a0, float a1, float d, int s) {
        return Mth.lerp((float) s / SEGMENTS, a0 + d, a1 - d);
    }

    private void renderAbstractSector(
            VertexConsumer buf,
            Matrix4f pose,
            float r0, float r1,
            float a0, float a1,
            float inset,
            int argb,
            boolean hovered,
            boolean indented
    ) {
        int color;
        if (inset == BEVEL_INSET) {
            color = indented ? INDENTED_SECTOR_COLOR : argb;
            if (hovered) color = FastColor.ARGB32.lerp(0.25f, color, LIGHT);
        } else {
            color = argb;
        }
        r0 += inset;
        r1 -= inset;
        float sideInset = GAP / 2 + inset;

        float d0 = (float) Math.asin(sideInset / r0);
        float d1 = (float) Math.asin(sideInset / r1);

        for (int s = 0; s < SEGMENTS; s++) {
            vertex(buf, pose, r0, angle(a0, a1, d0, s), color);
            vertex(buf, pose, r0, angle(a0, a1, d0, s + 1), color);
            vertex(buf, pose, r1, angle(a0, a1, d1, s + 1), color);
            vertex(buf, pose, r1, angle(a0, a1, d1, s), color);
        }
    }

    private void renderBevel(
            VertexConsumer buf,
            Matrix4f pose,
            float r0, float r1,
            float a0, float a1,
            boolean indented
    ) {
        float sideInset = GAP / 2;

        float ar0 = r0 + BORDER_INSET;
        float ar1 = r1 - BORDER_INSET;
        float br0 = r0 + BEVEL_INSET;
        float br1 = r1 - BEVEL_INSET;

        float ai0 = (float) Math.asin((sideInset + BORDER_INSET) / ar0);
        float ai1 = (float) Math.asin((sideInset + BORDER_INSET) / ar1);
        float bi0 = (float) Math.asin((sideInset + BEVEL_INSET) / br0);
        float bi1 = (float) Math.asin((sideInset + BEVEL_INSET) / br1);

        float mid = (a0 + a1) / 2;
        float cos = Mth.cos(mid);
        float sin = Mth.sin(mid);

        boolean innerLit = cos + sin > 0;
        boolean side0Lit = cos - sin > 0;

        int innerColor = innerLit != indented ? LIGHT : DARK;
        int outerColor = innerLit != indented ? DARK : LIGHT;
        int side0Color = side0Lit != indented ? LIGHT : DARK;
        int side1Color = side0Lit != indented ? DARK : LIGHT;

        for (int s = 0; s < SEGMENTS; s++) {
            // inner bevel
            vertex(buf, pose, ar0, angle(a0, a1, ai0, s), innerColor);
            vertex(buf, pose, ar0, angle(a0, a1, ai0, s + 1), innerColor);
            vertex(buf, pose, br0, angle(a0, a1, bi0, s + 1), innerColor);
            vertex(buf, pose, br0, angle(a0, a1, bi0, s), innerColor);

            //outer bevel
            vertex(buf, pose, br1, angle(a0, a1, bi1, s), outerColor);
            vertex(buf, pose, br1, angle(a0, a1, bi1, s + 1), outerColor);
            vertex(buf, pose, ar1, angle(a0, a1, ai1, s + 1), outerColor);
            vertex(buf, pose, ar1, angle(a0, a1, ai1, s), outerColor);
        }

        // side 0 bevel
        vertex(buf, pose, ar0, a0 + ai0, side0Color);
        vertex(buf, pose, br0, a0 + bi0, side0Color);
        vertex(buf, pose, br1, a0 + bi1, side0Color);
        vertex(buf, pose, ar1, a0 + ai1, side0Color);

        // side 1 bevel
        vertex(buf, pose, br0, a1 - bi0, side1Color);
        vertex(buf, pose, ar0, a1 - ai0, side1Color);
        vertex(buf, pose, ar1, a1 - ai1, side1Color);
        vertex(buf, pose, br1, a1 - bi1, side1Color);

    }

    private void vertex(VertexConsumer buf, Matrix4f pose, float r, float a, int argb) {
        buf.addVertex(pose, centerX + Mth.cos(a) * r, centerY + Mth.sin(a) * r, 0).setColor(argb);
    }
}
