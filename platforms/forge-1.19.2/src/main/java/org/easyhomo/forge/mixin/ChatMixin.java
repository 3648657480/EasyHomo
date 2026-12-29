package org.easyhomo.forge.mixin;

import net.minecraft.client.player.LocalPlayer;
import org.easyhomo.forge.EasyHomoForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LocalPlayer.class)
public abstract class ChatMixin {
    @ModifyVariable(method = "chatSigned", at = @At("HEAD"), argsOnly = true)
    private String easyhomo$appendSuffix(String message) {
        return EasyHomoForge.composeOutgoing(message);
    }
}
