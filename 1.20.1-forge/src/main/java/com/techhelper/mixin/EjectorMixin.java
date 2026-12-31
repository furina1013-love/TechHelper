package com.techhelper.mixin;

import com.techhelper.TechHelperConfig;
import mekanism.common.tile.component.TileComponentEjector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Lets every Mekanism machine try to eject its items once per tick instead of once every 10 ticks.
 *
 * <p>Mekanism's {@link TileComponentEjector} keeps the item eject interval in a private
 * {@code tickDelay}: {@code tickServer()} calls {@code outputItems()} when it is 0 and otherwise
 * counts down, and {@code outputItems()} re-arms it after each run (10 in 1.20.1,
 * {@code TICKS_PER_HALF_SECOND} in 1.21.1). Zeroing it at the head of {@code tickServer()} makes the
 * machine eject on every tick. The amount per ejection is untouched: {@code outputItems()} still
 * builds the same transit request from the machine's output slots, so it pushes whatever Mekanism
 * would push in one go (the full output map that fits into the target inventory). Chemical, fluid
 * and energy ejection already use their own rate suppliers and are not affected by this counter.
 *
 * <p>Controlled by {@code features.enableFastMekanismItemOutput} (default true) and
 * {@code features.mekanismItemOutputInterval} (1-10, default 1 = every tick). Only applied when
 * Mekanism is installed, see {@link MekanismMixinPlugin}.
 */
@Mixin(TileComponentEjector.class)
public abstract class EjectorMixin {
    // Mekanism fields are not in the Minecraft mappings: no refmap entry exists for them.
    @Shadow(remap = false)
    private int tickDelay;

    // tickServer is a Mekanism method, not an override of a vanilla one: never remap it.
    @Inject(method = "tickServer", at = @At("HEAD"), remap = false)
    private void techhelper$fastItemOutput(CallbackInfo ci) {
        if (!TechHelperConfig.fastMekanismItemOutput()) {
            return;
        }
        int interval = TechHelperConfig.mekanismItemOutputInterval();
        if (interval <= 1) {
            // Every tick: zero the counter so tickServer() runs outputItems() right away.
            this.tickDelay = 0;
        } else if (this.tickDelay > interval - 1) {
            // Shorten Mekanism's own 10-tick countdown to the configured interval.
            this.tickDelay = interval - 1;
        }
    }
}
