package com.blaider.tanguv2.render;

import com.blaider.tanguv2.TanguV2Mod;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;

public class HudOverlayRenderer {

    public static void render(DrawContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;

        int fps = mc.getCurrentFps();
        int playersCount = mc.world.getPlayers().size();
        int ping = 0;

        if (mc.getNetworkHandler() != null) {
            PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) ping = entry.getLatency();
        }

        int x = mc.getWindow().getScaledWidth() - 135;
        int y = 10;

        context.fill(x, y, x + 125, y + 48, 0xAA0A1628);
        context.drawBorder(x, y, 125, 48, 0xFF1E90FF);

        context.drawText(mc.textRenderer, "FPS: " + fps, x + 6, y + 5, 0xFFFFFFFF, true);
        context.drawText(mc.textRenderer, "Ping: " + ping + "ms", x + 6, y + 15, 0xFFFFFFFF, true);
        context.drawText(mc.textRenderer, "Players: " + playersCount, x + 6, y + 25, 0xFFFFFFFF, true);
        context.drawText(
                mc.textRenderer,
                String.format("Coords: %d, %d, %d", mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ()),
                x + 6,
                y + 35,
                0xFF7EC8FF,
                true
        );

        String target = TanguV2Mod.INSTANCE.getModuleManager().getTargetPlayerName();
        if (!target.isEmpty()) {
            String finderText = TanguV2Mod.INSTANCE.getModuleManager().getTargetCoordsSummary();
            context.drawText(mc.textRenderer, finderText, 10, mc.getWindow().getScaledHeight() - 28, 0xFFFF7777, true);
        }
    }
}
