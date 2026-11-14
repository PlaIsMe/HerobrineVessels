package com.pla.herobrine_vessels.mixin.client;

import com.pla.herobrine_vessels.client.engine.PlayerPossessionClient;
import net.minecraft.client.gui.Gui;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class PossessionMountHintMixin {
    @Inject(method = "setOverlayMessage", at = @At("HEAD"), cancellable = true)
    private void herobrineVessels$hideDismountHint(Component message, boolean animateColor, CallbackInfo ci) {
        if (PlayerPossessionClient.active() && message.getContents() instanceof TranslatableContents text
                && text.getKey().equals("mount.onboard")) ci.cancel();
    }
}
