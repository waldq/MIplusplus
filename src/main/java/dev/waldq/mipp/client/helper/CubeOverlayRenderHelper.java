package dev.waldq.mipp.client.helper;

import com.google.common.base.Suppliers;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.waldq.mipp.MIPP;
import net.minecraft.Util;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderBuffersEvent;

import java.util.function.Function;
import java.util.function.Supplier;

import static net.minecraft.client.renderer.LightTexture.FULL_BRIGHT;
import static net.minecraft.client.renderer.RenderStateShard.*;

/**
 * This is code from Tesseract API, just slightly changed.
 */
@EventBusSubscriber(modid = MIPP.ID, value = Dist.CLIENT)
public final class CubeOverlayRenderHelper {
    public static final RenderType CUBE_OVERLAY         = createRenderType("cube_overlay", MIPP.id("textures/block/cube_overlay.png"));
    public static final RenderType CUBE_OUTLINE         = createRenderType("cube_outline", MIPP.id("textures/block/cube_outline.png"));
    public static final RenderType VANILLA_CUBE_OUTLINE = createOutlineRenderType("vanulla_cube_outline");

    public static RenderType createRenderType(String name, ResourceLocation texture) {
        return RenderType.create(
                name,
                DefaultVertexFormat.BLOCK,
                VertexFormat.Mode.QUADS,
                65536, false, false,
                RenderType.CompositeState.builder()
                        .setShaderState(POSITION_COLOR_TEX_LIGHTMAP_SHADER)
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                        .setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
                        .setLightmapState(LIGHTMAP)
                        .createCompositeState(false)
        );
    }

    public static RenderType createOutlineRenderType(String name) {
        return RenderType.create(
                name,
                DefaultVertexFormat.POSITION_COLOR_NORMAL,
                VertexFormat.Mode.LINES,
                65536, false, false,
                RenderType.CompositeState.builder()
                        .setShaderState(RENDERTYPE_LINES_SHADER)
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                        .setWriteMaskState(COLOR_WRITE)
                        .setCullState(RenderStateShard.NO_CULL)
                        .setDepthTestState(NO_DEPTH_TEST)
                        .createCompositeState(false)
        );
    }

    @SubscribeEvent
    private static void registerRenderBuffers(RegisterRenderBuffersEvent event) {
        event.registerRenderBuffer(CUBE_OVERLAY);
        event.registerRenderBuffer(CUBE_OUTLINE);
        event.registerRenderBuffer(VANILLA_CUBE_OUTLINE);
    }

    private static final Function<Direction, BakedQuad> SIDE_QUADS = Util.memoize(CubeOverlayRenderHelper::createQuadForFace);

    private static final Supplier<BakedQuad[]> CUBE_QUADS = Suppliers.memoize(() -> {
        BakedQuad[] quads = new BakedQuad[6];
        int index = 0;
        for(Direction direction : Direction.values())
        {
            quads[index++] = SIDE_QUADS.apply(direction);
        }
        return quads;
    });

    private static BakedQuad createQuadForFace(Direction direction) {
        float[][] positions = switch (direction) {
            case UP -> new float[][]{{0, 1, 0}, {0, 1, 1}, {1, 1, 1}, {1, 1, 0}};
            case DOWN -> new float[][]{{0, 0, 0}, {1, 0, 0}, {1, 0, 1}, {0, 0, 1}};
            case NORTH -> new float[][]{{0, 0, 0}, {0, 1, 0}, {1, 1, 0}, {1, 0, 0}};
            case SOUTH -> new float[][]{{0, 0, 1}, {1, 0, 1}, {1, 1, 1}, {0, 1, 1}};
            case WEST -> new float[][]{{0, 0, 0}, {0, 0, 1}, {0, 1, 1}, {0, 1, 0}};
            case EAST -> new float[][]{{1, 0, 0}, {1, 1, 0}, {1, 1, 1}, {1, 0, 1}};
        };
        return new BakedQuad(createVertexData(positions, direction), 0, direction, null, false);
    }

    private static int[] createVertexData(float[][] positions, Direction direction) {
        int[] vertexData = new int[positions.length * 8];
        for(int i = 0; i < positions.length; i++) {
            float x = positions[i][0];
            float y = positions[i][1];
            float z = positions[i][2];

            float u = switch (direction.getAxis()) {
                case X -> z;
                case Y, Z -> x;
            };
            float v = switch (direction.getAxis()) {
                case X, Z -> y;
                case Y -> z;
            };

            int index = i * 8;
            vertexData[index] = Float.floatToRawIntBits(x);
            vertexData[index + 1] = Float.floatToRawIntBits(y);
            vertexData[index + 2] = Float.floatToRawIntBits(z);
            vertexData[index + 3] = -1; // Color
            vertexData[index + 4] = Float.floatToRawIntBits(u);
            vertexData[index + 5] = Float.floatToRawIntBits(v);
            vertexData[index + 6] = 0; // Lightmap
            vertexData[index + 7] = 0; // Overlay
        }
        return vertexData;
    }

    public static void render(PoseStack matrices, VertexConsumer consumer, Direction direction, float red, float green, float blue, float alpha, int packedLight, int overlay) {
        var overlayQuad = SIDE_QUADS.apply(direction);
        consumer.putBulkData(matrices.last(), overlayQuad, red, green, blue, alpha, packedLight, overlay);
    }

    public static void render(PoseStack matrices, VertexConsumer consumer, Direction direction, float red, float green, float blue, float alpha, int overlay) {
        render(matrices, consumer, direction, red, green, blue, alpha, FULL_BRIGHT, overlay);
    }

    public static void render(PoseStack matrices, VertexConsumer consumer, Direction direction, float red, float green, float blue, int overlay) {
        render(matrices, consumer, direction, red, green, blue, 1f, FULL_BRIGHT, overlay);
    }

    public static void render(PoseStack matrices, MultiBufferSource bufferSource, RenderType type, float red, float green, float blue, float alpha, int packedLight, int overlay) {
        VertexConsumer consumer = bufferSource.getBuffer(type);
        for(BakedQuad overlayQuad : CUBE_QUADS.get()) {
            consumer.putBulkData(matrices.last(), overlayQuad, red, green, blue, alpha, packedLight, overlay);
        }
    }

    public static void render(PoseStack matrices, MultiBufferSource bufferSource, RenderType type, float red, float green, float blue, float alpha, int overlay) {
        render(matrices, bufferSource, type, red, green, blue, alpha, FULL_BRIGHT, overlay);
    }

    public static void render(PoseStack matrices, MultiBufferSource bufferSource, RenderType type, float red, float green, float blue, int overlay) {
        render(matrices, bufferSource, type, red, green, blue, 1f, FULL_BRIGHT, overlay);
    }
}
