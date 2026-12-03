package com.blaider.tanguv2.gui;

import com.blaider.tanguv2.TanguV2Mod;
import com.blaider.tanguv2.module.Module;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class ClickGuiScreen extends Screen {
    private TextFieldWidget playerNameField;
    private ButtonWidget recordKeyButton;
    private boolean recordingKey = false;
    private String coordsResult = "";

    public ClickGuiScreen() {
        super(Text.literal("TANGU V2 Mode Menu"));
    }

    @Override
    protected void init() {
        int startX = 25;
        int startY = 32;

        // Player Name Input + Coords Finder
        playerNameField = new TextFieldWidget(
                this.textRenderer,
                startX,
                startY,
                160,
                20,
                Text.literal("Player Name")
        );
        playerNameField.setPlaceholder(Text.literal("Enter Player Name..."));
        playerNameField.setText(TanguV2Mod.INSTANCE.getModuleManager().getTargetPlayerName());
        this.addDrawableChild(playerNameField);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Find Coords"), btn -> {
            String name = playerNameField.getText();
            TanguV2Mod.INSTANCE.getModuleManager().setTargetPlayerName(name);
            coordsResult = TanguV2Mod.INSTANCE.getModuleManager().getTargetCoordsSummary();
        }).dimensions(startX + 166, startY, 90, 20).build());

        // Keybind Recorder Button in Menu Settings
        int keyBtnY = startY + 26;
        recordKeyButton = ButtonWidget.builder(
                Text.literal("Menu Key: [" + TanguV2Mod.INSTANCE.getModuleManager().getMenuKeyName() + "] (Click to Record)"),
                btn -> {
                    recordingKey = true;
                    recordKeyButton.setMessage(Text.literal("Press any key to record..."));
                }
        ).dimensions(startX, keyBtnY, 256, 20).build();
        this.addDrawableChild(recordKeyButton);

        // Module Toggles
        int btnY = keyBtnY + 28;
        for (Module m : TanguV2Mod.INSTANCE.getModuleManager().getModules()) {
            this.addDrawableChild(ButtonWidget.builder(
                    Text.literal(m.getName() + " [" + m.getCategory() + "]: " + (m.isEnabled() ? "ON" : "OFF")),
                    btn -> {
                        m.toggle();
                        btn.setMessage(Text.literal(m.getName() + " [" + m.getCategory() + "]: " + (m.isEnabled() ? "ON" : "OFF")));
                    }
            ).dimensions(startX, btnY, 256, 20).build());
            btnY += 23;
        }

        coordsResult = TanguV2Mod.INSTANCE.getModuleManager().getTargetCoordsSummary();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (recordingKey) {
            if (keyCode != GLFW.GLFW_KEY_ESCAPE) {
                TanguV2Mod.INSTANCE.getModuleManager().setMenuKeyCode(keyCode);
            }
            recordingKey = false;
            recordKeyButton.setMessage(Text.literal("Menu Key: [" + TanguV2Mod.INSTANCE.getModuleManager().getMenuKeyName() + "] (Click to Record)"));
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x88040B16);
        context.drawCenteredTextWithShadow(this.textRenderer, "TANGU V2 — MODE MENU", this.width / 2, 12, 0xFF38BDF8);
        super.render(context, mouseX, mouseY, delta);

        // Show Player Coords Finder result
        context.drawTextWithShadow(
                this.textRenderer,
                "Player Coords: " + coordsResult,
                25,
                this.height - 22,
                0xFF38BDF8
        );
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
