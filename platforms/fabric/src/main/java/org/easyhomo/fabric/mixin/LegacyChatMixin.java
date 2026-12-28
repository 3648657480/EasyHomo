package org.easyhomo.fabric.mixin;

import net.minecraft.client.player.LocalPlayer;
import org.easyhomo.fabric.EasyHomoFabric;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Fabric API did not expose ClientSendMessageEvents on 1.16.5.
 * This mixin is only registered by the legacy fabric.mod.json variant.
 */
@Mixin(LocalPlayer.class)
public abstract class LegacyChatMixin {
    @ModifyVariable(method = "chat", at = @At("HEAD"), argsOnly = true, require = 0)
    private String easyhomo$appendSuffix(String message) {
        return EasyHomoFabric.composeOutgoing(message);
    }

    /**
     * 1.19.2 introduced signed chat and renamed the outgoing method.
     */
    @ModifyVariable(method = "chatSigned", at = @At("HEAD"), argsOnly = true, require = 0)
    private String easyhomo$appendSignedSuffix(String message) {
        return EasyHomoFabric.composeOutgoing(message);
    }
}
