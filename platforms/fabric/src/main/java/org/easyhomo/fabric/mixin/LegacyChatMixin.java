package org.easyhomo.fabric.mixin;

import net.minecraft.client.player.LocalPlayer;
import org.easyhomo.fabric.EasyHomoFabric;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Fabric API did not expose ClientSendMessageEvents on these old versions.
 * This mixin is only registered by the legacy fabric.mod.json variant.
 */
@Mixin(LocalPlayer.class)
public abstract class LegacyChatMixin {
    @ModifyVariable(
        method = {
            "chat(Ljava/lang/String;)V",
            "chat(Ljava/lang/String;Lnet/minecraft/network/chat/Component;)V",
            "chatSigned(Ljava/lang/String;Lnet/minecraft/network/chat/Component;)V"
        },
        at = @At("HEAD"),
        argsOnly = true,
        require = 0
    )
    private String easyhomo$appendSuffix(String message) {
        return EasyHomoFabric.composeOutgoing(message);
    }
}
