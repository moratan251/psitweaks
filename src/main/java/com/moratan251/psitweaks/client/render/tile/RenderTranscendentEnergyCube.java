package com.moratan251.psitweaks.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.moratan251.psitweaks.common.tile.machine.TileEntityTranscendentEnergyCube;
import mekanism.client.model.ModelEnergyCore;
import mekanism.client.render.RenderTickHandler;
import mekanism.client.render.tileentity.ModelTileEntityRenderer;
import mekanism.client.render.tileentity.RenderEnergyCube;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.FastColor;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

/**
 * 超越エネルギーキューブの中で回るコア。Mekanism の {@code RenderEnergyCube} と同じ動きで、濃さは蓄えたエネルギーの割合。
 * 半透明なので、Mekanism の半透明描画の列に積み、カメラから遠い順に描かせる。
 */
public class RenderTranscendentEnergyCube extends ModelTileEntityRenderer<TileEntityTranscendentEnergyCube, ModelEnergyCore> {
    /**
     * コアの色（RGB）。角のテクスチャの青 (109, 92, 232) を、いちばん強い成分が 255 になるまで明るくし、弱い成分を少し持ち上げた色。
     * Mekanism の各ティアのコアの色も、角の色をこのように明るくしたもの。
     */
    public static final int CORE_RGB = 0x8270FF;

    /** 蓄えたエネルギーの割合を不透明度にした、コアの頂点色（ARGB）。 */
    public static int coreColor(float energyScale) {
        return FastColor.ARGB32.color(FastColor.as8BitChannel(energyScale), CORE_RGB);
    }

    public RenderTranscendentEnergyCube(BlockEntityRendererProvider.Context context) {
        super(context, ModelEnergyCore::new);
    }

    @Override
    protected void render(TileEntityTranscendentEnergyCube tile, float partialTick, PoseStack matrix, MultiBufferSource renderer,
                          int light, int overlayLight, ProfilerFiller profiler) {
        final float energyScale = tile.getEnergyScale();
        final Vec3 renderPos = tile.getBlockPos().getCenter();
        final int color = coreColor(energyScale);
        RenderTickHandler.addTransparentRenderer(new RenderTickHandler.LazyRender() {
            @Override
            public void render(Camera camera, VertexConsumer buffer, PoseStack poseStack, int renderTick, float partialTick,
                               ProfilerFiller profiler) {
                float ticks = renderTick + partialTick;
                float rotation = 4.0F * ticks;
                poseStack.pushPose();
                Vec3 offset = renderPos.subtract(camera.getPosition());
                poseStack.translate(offset.x, offset.y, offset.z);
                poseStack.scale(0.4F, 0.4F, 0.4F);
                poseStack.translate(0.0D, Math.sin(Math.toRadians(3.0F * ticks)) / 7.0D, 0.0D);
                poseStack.mulPose(Axis.YP.rotationDegrees(rotation));
                poseStack.mulPose(RenderEnergyCube.coreVec.rotationDegrees(36.0F + rotation));
                model.renderToBuffer(poseStack, buffer, LightTexture.FULL_BRIGHT, overlayLight, color);
                poseStack.popPose();
            }

            @NotNull
            @Override
            public Vec3 getCenterPos(float partialTick) {
                return renderPos;
            }

            @NotNull
            @Override
            public String getProfilerSection() {
                return "psitweaks_transcendent_energy_cube.core";
            }

            @NotNull
            @Override
            public RenderType getRenderType() {
                return ModelEnergyCore.BATCHED_RENDER_TYPE;
            }
        });
    }

    @Override
    protected String getProfilerSection() {
        return "psitweaks_transcendent_energy_cube";
    }

    @Override
    public boolean shouldRender(TileEntityTranscendentEnergyCube tile, Vec3 camera) {
        return tile.getEnergyScale() > 0.0F && super.shouldRender(tile, camera);
    }
}
