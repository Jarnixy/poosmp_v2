package embinmc.mod.poosmp.client;

import embinmc.mod.poosmp.PooSMPMod;
import embinmc.mod.poosmp.item.PooEnchantments;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.player.LocalPlayer;

public class ClientEnchantmentEffects {
    private static boolean usedDoubleJump = false;
    private static boolean wasJumpHeld = false;
    private static double lastFallSpeed = 0;

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(PooSMPMod.id("jumptastic"), client -> {
            // movement is client-authoritative, so the double jump only has to happen here
            LocalPlayer player = client.player;
            if (player == null) return;
            // Bouncy: landing bounces you back up at 80% of your fall speed (sneak to land normally)
            if (player.onGround() && lastFallSpeed < -0.5 && !player.isShiftKeyDown() && PooEnchantments.level(player, PooEnchantments.BOUNCY) > 0)
                player.setDeltaMovement(player.getDeltaMovement().x, -lastFallSpeed * 0.8, player.getDeltaMovement().z);
            lastFallSpeed = player.getDeltaMovement().y;
            boolean jumpHeld = player.input.keyPresses.jump();
            if (player.onGround() || player.isInWater() || player.onClimbable()) {
                usedDoubleJump = false;
            } else if (jumpHeld && !wasJumpHeld && !usedDoubleJump && !player.getAbilities().flying && !player.isFallFlying()
                && PooEnchantments.level(player, PooEnchantments.JUMPTASTIC) > 0) {
                player.jumpFromGround();
                usedDoubleJump = true;
            }
            wasJumpHeld = jumpHeld;
        });
    }
}
