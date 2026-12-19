package jeresources.util;

import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Quaternionf;

public class RenderHelper {
    public static void drawLine(GuiGraphicsExtractor guiGraphics, int xBegin, int yBegin, int xEnd, int yEnd, int color) {
        xEnd += xBegin == xEnd ? 1 : 0;
        yEnd += yBegin == yEnd ? 1 : 0;
        guiGraphics.fill(xBegin, yBegin, xEnd, yEnd, color);
    }

    public static void renderChest(GuiGraphicsExtractor guiGraphics, float x, float y, float rotate, float scale, float lidAngle) {
        // RenderType rendertype = RenderType.guiTextured(Resources.Vanilla.CHEST);
        // VertexConsumer buffer = Minecraft.getInstance().renderBuffers().bufferSource().getBuffer(rendertype);
        // TODO: Reimplement
        // ChestModel modelchest = new ChestModel();

        PoseStack poseStack = new PoseStack();
        // RenderSystem.enableRescaleNormal();
        // RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.translate(x, y, 50.0F);
        poseStack.rotate(new Quaternionf(-160.0F, 1.0F, 0.0F, 0.0F));
        poseStack.scale(scale, -scale, -scale);
        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.rotate(new Quaternionf(rotate, 0.0F, 1.0F, 0.0F));
        poseStack.translate(-0.5F, -0.5F, -0.5F);

        float lidAngleF = lidAngle / 180;
        lidAngleF = 1.0F - lidAngleF;
        lidAngleF = 1.0F - lidAngleF * lidAngleF * lidAngleF;
        // modelchest.getLid().rotateAngleX = -(lidAngleF * (float) Math.PI / 2.0F);
        // modelchest.field_78233_c.offsetX += 0.1F;
        // modelchest.field_78233_c.offsetZ += 0.12F; // chestKnob
        // modelchest.field_78232_b.offsetX -= 0.755F; // chestBelow
        // modelchest.field_78232_b.offsetY -= 0.4F; // chestBelow
        // modelchest.field_78232_b.offsetZ -= 0.9F; // chestBelow
        // modelchest.renderAll();
        // RenderSystem.disableRescaleNormal();
    }

    public static void renderBlock(GuiGraphicsExtractor guiGraphics, BlockState block, float x, float y, float z, float rotate, float scale) {
        Minecraft mc = Minecraft.getInstance();
        PoseStack poseStack = new PoseStack();
        poseStack.translate(x, y, z);
        poseStack.scale(-scale, -scale, -scale);
        poseStack.translate(-0.5F, -0.5F, 0);
        poseStack.rotate(Axis.XP.rotationDegrees(-30F));
        poseStack.translate(0.5F, 0, -0.5F);
        poseStack.rotate(Axis.YP.rotationDegrees(rotate));
        poseStack.translate(-0.5F, 0, 0.5F);

        poseStack.pushPose();
        poseStack.translate(0, 0, -1);

        // MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
        // TODO find replacement to render the block
        // mc.getBlockRenderer().renderSingleBlock(block, poseStack, bufferSource, 15728880, OverlayTexture.NO_OVERLAY);
        // bufferSource.endBatch();
    }

    public static void drawTexture(GuiGraphicsExtractor guiGraphics, Identifier resource, int x, int y, int u, int v, int width, int height) {
        drawTexturedModalRect(guiGraphics, resource, x, y, u, v, width, height);
    }

    public static void drawTexturedModalRect(GuiGraphicsExtractor guiGraphics, Identifier resource, int x, int y, int u, int v, int width, int height) {
        guiGraphics.blit(
                GuiPipeline.TEXTURED,
                resource,
                x,
                y,
                u,
                v,
                width,
                height,
                256,
                256
        );
    }
}
