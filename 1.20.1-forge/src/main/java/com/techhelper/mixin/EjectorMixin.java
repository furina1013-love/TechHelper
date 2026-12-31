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
 * <p>Controlled by {@code features.enableFastMekanismItemOutput} (default true). Only applied when
 * Mekanism is installed, see {@link MekanismMixinPlugin}.
 */
@Mixin(TileComponentEjector.class)
public abstract class EjectorMixin {
    @Shadow
    private int tickDelay;

    @Inject(method = "tickServer", at = @At("HEAD"))
    private void techhelper$fastItemOutput(CallbackInfo ci) {
        if (TechHelperConfig.fastMekanismItemOutput()) {
            this.tickDelay = 0;
        }
    }
}
