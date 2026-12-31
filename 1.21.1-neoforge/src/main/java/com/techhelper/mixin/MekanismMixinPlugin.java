package com.techhelper.mixin;

import java.util.List;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Applies the Mekanism mixins only when Mekanism is installed, so the mod keeps working (and never
 * fails to load) on packs without Mekanism. Every target under {@code mekanism.*} is gated on a
 * class-resource lookup instead of {@code Class.forName} (loading a mixin target before the mixin
 * transformer runs would throw).
 */
public final class MekanismMixinPlugin implements IMixinConfigPlugin {
    private static final String MEKANISM_PREFIX = "mekanism.";
    /** Mixins that target vanilla classes but only make sense with Mekanism installed. */
    private static final java.util.Set<String> MEKANISM_ONLY_MIXINS = java.util.Set.of(
            "com.techhelper.mixin.ItemMixin",
            "com.techhelper.mixin.ItemCanteenMixin",
            "com.techhelper.mixin.EjectorMixin",
            "com.techhelper.mixin.IItemExtensionMixin");
    private boolean mekanismPresent;

    @Override
    public void onLoad(String mixinPackage) {
        mekanismPresent = MekanismMixinPlugin.class.getClassLoader()
                .getResource("mekanism/common/tile/component/TileComponentEjector.class") != null;
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (targetClassName.startsWith(MEKANISM_PREFIX) || MEKANISM_ONLY_MIXINS.contains(mixinClassName)) {
            return mekanismPresent;
        }
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
