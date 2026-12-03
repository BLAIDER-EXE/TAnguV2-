package com.blaider.tanguv2.module;

import com.blaider.tanguv2.module.combat.AimAssistModule;
import com.blaider.tanguv2.module.movement.SpeedModule;
import com.blaider.tanguv2.module.visuals.EspModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class ModuleManager {
    private final List<Module> modules = new ArrayList<>();
    private String targetPlayerName = "";
    private int menuKeyCode = GLFW.GLFW_KEY_RIGHT_SHIFT;

    public ModuleManager() {
        modules.add(new AimAssistModule());
        modules.add(new EspModule());
        modules.add(new SpeedModule());
    }

    public List<Module> getModules() {
        return modules;
    }

    public <T extends Module> T getModule(Class<T> clazz) {
        for (Module m : modules) {
            if (clazz.isInstance(m)) {
                return clazz.cast(m);
            }
        }
        return null;
    }

    public void setTargetPlayerName(String name) {
        this.targetPlayerName = name == null ? "" : name.trim();
    }

    public String getTargetPlayerName() {
        return targetPlayerName;
    }

    public int getMenuKeyCode() {
        return menuKeyCode;
    }

    public void setMenuKeyCode(int keyCode) {
        this.menuKeyCode = keyCode;
    }

    public String getMenuKeyName() {
        String name = GLFW.glfwGetKeyName(menuKeyCode, 0);
        if (name != null && !name.isBlank()) {
            return name.toUpperCase();
        }
        return switch (menuKeyCode) {
            case GLFW.GLFW_KEY_RIGHT_SHIFT -> "RIGHT SHIFT";
            case GLFW.GLFW_KEY_LEFT_SHIFT -> "LEFT SHIFT";
            case GLFW.GLFW_KEY_RIGHT_CONTROL -> "RIGHT CTRL";
            case GLFW.GLFW_KEY_LEFT_ALT -> "LEFT ALT";
            case GLFW.GLFW_KEY_INSERT -> "INSERT";
            default -> "KEY_" + menuKeyCode;
        };
    }

    // Player Coords Finder helper
    public String getTargetCoordsSummary() {
        if (targetPlayerName.isEmpty()) {
            return "No target player set";
        }
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null) {
            return "Not in world";
        }

        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player) continue;
            if (p.getName().getString().equalsIgnoreCase(targetPlayerName)) {
                double dist = mc.player.distanceTo(p);
                return String.format(
                        "%s -> X: %d, Y: %d, Z: %d (%.1fm | HP: %.1f)",
                        p.getName().getString(),
                        p.getBlockX(),
                        p.getBlockY(),
                        p.getBlockZ(),
                        dist,
                        p.getHealth()
                );
            }
        }
        return targetPlayerName + " -> Not loaded in render range";
    }

    public void onTick() {
        for (Module m : modules) {
            if (m.isEnabled()) {
                m.onTick();
            }
        }
    }
}
