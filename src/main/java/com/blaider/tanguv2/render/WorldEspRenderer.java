package com.blaider.tanguv2.render;

import com.blaider.tanguv2.TanguV2Mod;
import com.blaider.tanguv2.module.visuals.EspModule;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class WorldEspRenderer {

    public static void render(MatrixStack matrices, float tickDelta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null) return;

        EspModule esp = TanguV2Mod.INSTANCE.getModuleManager().getModule(EspModule.class);
        if (esp == null || !esp.isEnabled()) return;

        String targetName = TanguV2Mod.INSTANCE.getModuleManager().getTargetPlayerName();
        Vec3d camPos = mc.gameRenderer.getCamera().getPos();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

        Matrix4f mat = matrices.peek().getPositionMatrix();

        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player == mc.player) continue;

            boolean isTarget = !targetName.isEmpty()
                    && player.getName().getString().equalsIgnoreCase(targetName);

            float r = isTarget ? 1.0f : 0.15f;
            float g = isTarget ? 0.25f : 0.65f;
            float b = isTarget ? 0.25f : 1.0f;
            float a = 1.0f;

            double x = player.prevX + (player.getX() - player.prevX) * tickDelta - camPos.x;
            double y = player.prevY + (player.getY() - player.prevY) * tickDelta - camPos.y;
            double z = player.prevZ + (player.getZ() - player.prevZ) * tickDelta - camPos.z;

            Box box = new Box(
                    x - player.getWidth() / 2.0,
                    y,
                    z - player.getWidth() / 2.0,
                    x + player.getWidth() / 2.0,
                    y + player.getHeight(),
                    z + player.getWidth() / 2.0
            );

            if (esp.boxEsp) {
                drawBoxOutline(buffer, mat, box, r, g, b, a);
            }

            if (esp.tracers) {
                Vec3d start = new Vec3d(0, 0, 1)
                        .rotateX(-(float) Math.toRadians(mc.gameRenderer.getCamera().getPitch()))
                        .rotateY(-(float) Math.toRadians(mc.gameRenderer.getCamera().getYaw()));

                buffer.vertex(mat, (float) start.x, (float) start.y, (float) start.z).color(r, g, b, a);
                buffer.vertex(mat, (float) x, (float) (y + player.getHeight() / 2.0), (float) z).color(r, g, b, a);
            }
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    private static void drawBoxOutline(BufferBuilder buf, Matrix4f m, Box b, float r, float g, float bl, float a) {
        float minX = (float) b.minX, minY = (float) b.minY, minZ = (float) b.minZ;
        float maxX = (float) b.maxX, maxY = (float) b.maxY, maxZ = (float) b.maxZ;

        line(buf, m, minX, minY, minZ, maxX, minY, minZ, r, g, bl, a);
        line(buf, m, maxX, minY, minZ, maxX, minY, maxZ, r, g, bl, a);
        line(buf, m, maxX, minY, maxZ, minX, minY, maxZ, r, g, bl, a);
        line(buf, m, minX, minY, maxZ, minX, minY, minZ, r, g, bl, a);

        line(buf, m, minX, maxY, minZ, maxX, maxY, minZ, r, g, bl, a);
        line(buf, m, maxX, maxY, minZ, maxX, maxY, maxZ, r, g, bl, a);
        line(buf, m, maxX, maxY, maxZ, minX, maxY, maxZ, r, g, bl, a);
        line(buf, m, minX, maxY, maxZ, minX, maxY, minZ, r, g, bl, a);

        line(buf, m, minX, minY, minZ, minX, maxY, minZ, r, g, bl, a);
        line(buf, m, maxX, minY, minZ, maxX, maxY, minZ, r, g, bl, a);
        line(buf, m, maxX, minY, maxZ, maxX, maxY, maxZ, r, g, bl, a);
        line(buf, m, minX, minY, maxZ, minX, maxY, maxZ, r, g, bl, a);
    }

    private static void line(BufferBuilder buf, Matrix4f m, float x1, float y1, float z1, float x2, float y2, float z2,
                             float r, float g, float b, float a) {
        buf.vertex(m, x1, y1, z1).color(r, g, b, a);
        buf.vertex(m, x2, y2, z2).color(r, g, b, a);
    }
}
