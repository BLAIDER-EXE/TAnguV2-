package com.blaider.tanguv2.module.movement;

import com.blaider.tanguv2.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

public class SpeedModule extends Module {
    public double multiplier = 1.25;

    public SpeedModule() {
        super("Speed", "Movement", false);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        if ((mc.player.forwardSpeed != 0 || mc.player.sidewaysSpeed != 0) && mc.player.isOnGround()) {
            Vec3d vel = mc.player.getVelocity();
            mc.player.setVelocity(vel.x * multiplier, vel.y, vel.z * multiplier);
        }
    }
}
