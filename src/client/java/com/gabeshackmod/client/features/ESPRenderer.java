package com.gabeshackmod.client.features;

import com.gabeshackmod.client.ModConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class ESPRenderer {

    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(ESPRenderer::onRenderWorld);
    }

    private static void onRenderWorld(WorldRenderContext ctx) {
        if (!ModConfig.playerESP && !ModConfig.chestESP && !ModConfig.shulkerESP) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;

        PoseStack poseStack = ctx.matrixStack();
        if (poseStack == null) return;

        // Use the context's buffer source if available, otherwise fall back to mc's
        MultiBufferSource.BufferSource bufferSource =
                (ctx.consumers() instanceof MultiBufferSource.BufferSource bs)
                        ? bs
                        : mc.renderBuffers().bufferSource();

        Vec3 camPos = ctx.camera().getPosition();

        poseStack.pushPose();
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);

        // ── Player ESP ─────────────────────────────────────────────────────
        if (ModConfig.playerESP) {
            for (Entity entity : mc.level.entitiesForRendering()) {
                if (!(entity instanceof Player)) continue;
                if (entity == mc.player) continue;
                drawBox(poseStack, bufferSource, entity.getBoundingBox(),
                        0.0f, 0.8f, 1.0f, 0.8f);
            }
        }

        // ── Chest + Ender Chest ESP ────────────────────────────────────────
        if (ModConfig.chestESP) {
            for (BlockEntity be : mc.level.blockEntityList) {
                if (be instanceof ChestBlockEntity) {
                    drawBox(poseStack, bufferSource, new AABB(be.getBlockPos()),
                            1.0f, 0.85f, 0.0f, 0.8f);
                } else if (be instanceof EnderChestBlockEntity) {
                    drawBox(poseStack, bufferSource, new AABB(be.getBlockPos()),
                            0.6f, 0.0f, 1.0f, 0.8f);
                }
            }
        }

        // ── Shulker ESP ────────────────────────────────────────────────────
        if (ModConfig.shulkerESP) {
            for (BlockEntity be : mc.level.blockEntityList) {
                if (be instanceof ShulkerBoxBlockEntity) {
                    drawBox(poseStack, bufferSource, new AABB(be.getBlockPos()),
                            1.0f, 0.3f, 0.8f, 0.8f);
                }
            }
        }

        poseStack.popPose();

        // Only flush our specific render layer
        bufferSource.endBatch(RenderType.lines());
    }

    /**
     * Draws a wireframe AABB using the lines render type.
     */
    private static void drawBox(PoseStack poseStack, MultiBufferSource bufferSource,
                                 AABB box, float r, float g, float b, float a) {
        VertexConsumer vc  = bufferSource.getBuffer(RenderType.lines());
        Matrix4f        mat = poseStack.last().pose();

        float x0 = (float) box.minX, y0 = (float) box.minY, z0 = (float) box.minZ;
        float x1 = (float) box.maxX, y1 = (float) box.maxY, z1 = (float) box.maxZ;

        // Bottom
        line(vc, mat, x0,y0,z0, x1,y0,z0, r,g,b,a);
        line(vc, mat, x1,y0,z0, x1,y0,z1, r,g,b,a);
        line(vc, mat, x1,y0,z1, x0,y0,z1, r,g,b,a);
        line(vc, mat, x0,y0,z1, x0,y0,z0, r,g,b,a);
        // Top
        line(vc, mat, x0,y1,z0, x1,y1,z0, r,g,b,a);
        line(vc, mat, x1,y1,z0, x1,y1,z1, r,g,b,a);
        line(vc, mat, x1,y1,z1, x0,y1,z1, r,g,b,a);
        line(vc, mat, x0,y1,z1, x0,y1,z0, r,g,b,a);
        // Verticals
        line(vc, mat, x0,y0,z0, x0,y1,z0, r,g,b,a);
        line(vc, mat, x1,y0,z0, x1,y1,z0, r,g,b,a);
        line(vc, mat, x1,y0,z1, x1,y1,z1, r,g,b,a);
        line(vc, mat, x0,y0,z1, x0,y1,z1, r,g,b,a);
    }

    private static void line(VertexConsumer vc, Matrix4f mat,
                              float x0, float y0, float z0,
                              float x1, float y1, float z1,
                              float r, float g, float b, float a) {
        float nx = x1 - x0, ny = y1 - y0, nz = z1 - z0;
        float len = (float) Math.sqrt(nx*nx + ny*ny + nz*nz);
        if (len == 0f) return;
        nx /= len; ny /= len; nz /= len;

        vc.addVertex(mat, x0, y0, z0).setColor(r, g, b, a).setNormal(nx, ny, nz);
        vc.addVertex(mat, x1, y1, z1).setColor(r, g, b, a).setNormal(nx, ny, nz);
    }
}
