package com.techhelper.mixin;

import com.techhelper.compat.CanteenCompat;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 1.20.1's canteen returns {@code InteractionResultHolder.success} from {@code use()}, while the
 * Sophisticated Backpacks feeding upgrade only accepts {@code InteractionResult.CONSUME}. When the
 * canteen is actually drinkable we return {@code consume} instead (same threshold and hunger check
 * as Mekanism). Applied only when Mekanism is installed, see {@link MekanismMixinPlugin}.
 */
@Mixin(targets = "mekanism.common.item.gear.ItemCanteen")
public abstract class ItemCanteenMixin {
    @Inject(method = "use", at = @At("RETURN"), cancellable = true)
    private void techhelper$consumeWhenDrinkable(Level level, Player player, InteractionHand hand,
                                                 CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        ItemStack stack = player.getItemInHand(hand);
        if (CanteenCompat.canDrink(player, stack)) {
            cir.setReturnValue(InteractionResultHolder.consume(stack));
        }
    }
}
