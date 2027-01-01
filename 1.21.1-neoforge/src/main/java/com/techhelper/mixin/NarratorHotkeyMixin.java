package com.techhelper.mixin;

import com.techhelper.TechHelperConfig;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Blocks the vanilla Ctrl+B narrator toggle on the client when {@code features.disableNarratorHotkey}
 * is on (default true). Replicates vanilla's own guard so Ctrl+B still reaches an EditBox that can
 * consume input (e.g. the book editor's bold shortcut); the key press is only cancelled when vanilla
 * would actually toggle the narrator.
 */
@Mixin(KeyboardHandler.class)
public abstract class NarratorHotkeyMixin {
    @Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
    private void techhelper$disableNarratorHotkey(long window, int key, int scancode, int action, int modifiers,
                                                  CallbackInfo ci) {
        if (action == 0 || key != GLFW.GLFW_KEY_B || !Screen.hasControlDown()) {
            return;
        }
        if (!TechHelperConfig.disableNarratorHotkey()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (!minecraft.getNarrator().isActive() || !minecraft.options.narratorHotkey().get()) {
            return;
        }
        Screen screen = minecraft.screen;
        if (screen != null && screen.getFocused() instanceof EditBox editBox && editBox.canConsumeInput()) {
            return;
        }
        ci.cancel();
    }
}
