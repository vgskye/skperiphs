package vg.skye.ccaddon.mixin;

import dan200.computercraft.client.ClientHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vg.skye.ccaddon.speaker.client.SpeakerManager;

@Mixin(ClientHooks.class)
public class ClientHooksMixin {
    @Inject(method = "onWorldUnload", at = @At("HEAD"), remap = false)
    private static void onWorldUnload(CallbackInfo ci) {
        SpeakerManager.reset();
    }
}
