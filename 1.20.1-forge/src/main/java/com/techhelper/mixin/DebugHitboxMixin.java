package com.techhelper.mixin;

import com.techhelper.TechHelperConfig;
import net.minecraft.client.KeyboardHandler;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Blocks the F3+B debug hitbox toggle when {@code features.disableHitboxHotkey} is on (off by default).
 * Note: F3+B toggles hitboxes, not the narrator; the narrator hotkey (Ctrl+B) is handled by
 * {@link NarratorHotkeyMixin}.
 */
@Mixin(KeyboardHandler.class)
public abstract class DebugHitboxMixin {
    @Inject(method = "handleDebugKeys", at = @At("HEAD"), cancellable = true)
    private void techhelper$disableHitboxKey(int key, CallbackInfoReturnable<Boolean> cir) {
        if (key == GLFW.GLFW_KEY_B && TechHelperConfig.disableHitboxHotkey()) {
            cir.setReturnValue(Boolean.TRUE);
        }
    }
}
