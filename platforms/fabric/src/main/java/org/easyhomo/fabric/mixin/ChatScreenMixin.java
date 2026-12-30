//? if <1.16.5 {
/*package org.easyhomo.fabric.mixin;

import net.minecraft.client.gui.screens.ChatScreen;
import org.easyhomo.fabric.EasyHomoFabric;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin {
    @Inject(method = "keyPressed(III)Z", at = @At("HEAD"))
    private void easyhomo$handleChatKey(int keyCode, int scanCode, int modifiers,
                                        CallbackInfoReturnable<Boolean> callback) {
        EasyHomoFabric.handleLegacyChatKey();
    }
}
*///?}
