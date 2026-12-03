package com.blaider.tanguv2;

import com.blaider.tanguv2.gui.ClickGuiScreen;
import com.blaider.tanguv2.module.ModuleManager;
import com.blaider.tanguv2.render.HudOverlayRenderer;
import com.blaider.tanguv2.render.WorldEspRenderer;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class TanguV2Mod implements ClientModInitializer {
    public static TanguV2Mod INSTANCE;
    private ModuleManager moduleManager;
    private boolean prevKeyDown = false;

    @Override
    public void onInitializeClient() {
        INSTANCE = this;
        this.moduleManager = new ModuleManager();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            long handle = client.getWindow().getHandle();
            int keyCode = moduleManager.getMenuKeyCode();
            boolean isDown = InputUtil.isKeyPressed(handle, keyCode);

            if (isDown && !prevKeyDown && client.currentScreen == null) {
                client.setScreen(new ClickGuiScreen());
            }
            prevKeyDown = isDown;

            moduleManager.onTick();
        });

        // Command: /tangu coords <PlayerName>
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("tangu")
                        .then(ClientCommandManager.literal("coords")
                                .then(ClientCommandManager.argument("player", StringArgumentType.word())
                                        .executes(ctx -> {
                                            String name = StringArgumentType.getString(ctx, "player");
                                            moduleManager.setTargetPlayerName(name);
                                            ctx.getSource().sendFeedback(Text.literal(moduleManager.getTargetCoordsSummary()));
                                            return 1;
                                        }))))
        );

        WorldRenderEvents.AFTER_ENTITIES.register(ctx ->
                WorldEspRenderer.render(ctx.matrixStack(), ctx.tickCounter().getTickDelta(true))
        );

        HudRenderCallback.EVENT.register((ctx, tickCounter) ->
                HudOverlayRenderer.render(ctx)
        );
    }

    public ModuleManager getModuleManager() {
        return moduleManager;
    }
}
