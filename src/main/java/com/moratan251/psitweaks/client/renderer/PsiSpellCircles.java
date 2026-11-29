package com.moratan251.psitweaks.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Quaternionf;
import vazkii.psi.client.render.entity.RenderSpellCircle;

/**
 * Draws Psi's spell circle facing a direction. Psi 1.20.1's {@code RenderSpellCircle#renderSpellCircle} turns the circle
 * by an angle in degrees that JOML reads as radians, so any direction other than straight along Z comes out at a wrong,
 * jumping tilt. The turn is made here as Psi 1.21.1 makes it, and Psi is handed the Z direction, which it does not turn.
 */
public final class PsiSpellCircles {
    private PsiSpellCircles() {
    }

    public static void render(float time, float alpha, float scale, float x, float y, float z, int color,
                              PoseStack poseStack, MultiBufferSource buffers) {
        poseStack.pushPose();
        float length = (float) Math.sqrt(x * x + y * y + z * z);
        if (length > 1.0E-6F) {
            float nx = x / length;
            float ny = y / length;
            float nz = z / length;
            // The turn from +Z to the direction: about Z x direction = (-y, x, 0), by the angle between them.
            float axisX = -ny;
            float axisY = nx;
            if (Math.sqrt(axisX * axisX + axisY * axisY) < 1.0E-6) {
                if (nz < 0.0F) {
                    poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
                }
            } else {
                poseStack.mulPose(new Quaternionf().fromAxisAngleRad(axisX, axisY, 0.0F, (float) Math.acos(nz)));
            }
        }
        RenderSpellCircle.renderSpellCircle(time, alpha, scale, 0.0F, 0.0F, 1.0F, color, poseStack, buffers);
        poseStack.popPose();
    }
}
