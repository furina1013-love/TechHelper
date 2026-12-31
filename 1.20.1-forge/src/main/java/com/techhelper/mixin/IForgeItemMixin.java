package com.techhelper.mixin;

import com.techhelper.compat.CanteenCompat;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.extensions.IForgeItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/**
 * Makes the stack-aware food lookup {@code IForgeItem#getFoodProperties(ItemStack, LivingEntity)}
 * (used by the Sophisticated Backpacks feeding upgrade) return the canteen's dynamic food view.
 * The interface default has no access to the stack's fluid amount, so it cannot do this itself.
 *
 * <p>Mixin does not support injectors in interface mixins, so this uses {@link Overwrite} and
 * delegates every non-canteen item back to the original default ({@code ((Item) this).getFoodProperties()}).
 * Items that override the stack-aware method themselves keep their own implementation.
 */
@Mixin(IForgeItem.class)
public interface IForgeItemMixin {
    /**
     * @author furina1013-love
     * @reason Canteen dynamic food view; non-canteens keep the vanilla default.
     */
    @Overwrite(remap = false)
    default FoodProperties getFoodProperties(ItemStack stack, LivingEntity entity) {
        if (CanteenCompat.isCanteen(stack)) {
            return CanteenCompat.foodProperties(stack);
        }
        // IForgeItem#self() is a private interface method, so cast directly (the implementor is always an Item).
        return ((Item) this).getFoodProperties();
    }
}
