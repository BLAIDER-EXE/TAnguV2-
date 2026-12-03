package com.blaider.tanguv2.module.combat;

import com.blaider.tanguv2.TanguV2Mod;
import com.blaider.tanguv2.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;

public class AimAssistModule extends Module {
    public double reach = 4.5;
    public float smoothSpeed = 0.25f;

    public AimAssistModule() {
        super("Aim Assist", "Combat", false);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;

        String targetName = TanguV2Mod.INSTANCE.getModuleManager().getTargetPlayerName();
        PlayerEntity chosen = null;

        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player || !p.isAlive()) continue;
            double dist = mc.player.distanceTo(p);
            if (dist > reach) continue;

            if (!targetName.isEmpty() && p.getName().getString().equalsIgnoreCase(targetName)) {
                chosen = p;
                break;
            }
            if (chosen == null || mc.player.distanceTo(p) < mc.player.distanceTo(chosen)) {
                chosen = p;
            }
        }

        if (chosen != null) {
            double dx = chosen.getX() - mc.player.getX();
            double dy = (chosen.getY() + chosen.getEyeHeight(chosen.getPose()))
                    - (mc.player.getY() + mc.player.getEyeHeight(mc.player.getPose()));
            double dz = chosen.getZ() - mc.player.getZ();
            double horiz = Math.sqrt(dx * dx + dz * dz);

            float targetYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
            float targetPitch = (float) (-Math.toDegrees(Math.atan2(dy, horiz)));

            mc.player.setYaw(mc.player.getYaw() + MathHelper.wrapDegrees(targetYaw - mc.player.getYaw()) * smoothSpeed);
            mc.player.setPitch(mc.player.getPitch() + (targetPitch - mc.player.getPitch()) * smoothSpeed);
        }
    }
}
