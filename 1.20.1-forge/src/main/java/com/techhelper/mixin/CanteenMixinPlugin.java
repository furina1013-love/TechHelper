package com.techhelper.mixin;

import java.util.List;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Applies the Mekanism canteen mixin only when Mekanism is installed, so the mod keeps working
 * (and never fails to load) on packs without Mekanism. Uses a class-resource lookup instead of
 * {@code Class.forName} to avoid loading a mixin target before the mixin transformer runs.
 */
public final class CanteenMixinPlugin implements IMixinConfigPlugin {
    private static final String CANTEEN_TARGET = "mekanism.common.item.gear.ItemCanteen";
    private boolean mekanismPresent;

    @Override
    public void onLoad(String mixinPackage) {
        String resource = CANTEEN_TARGET.replace('.', '/') + ".class";
        mekanismPresent = CanteenMixinPlugin.class.getClassLoader().getResource(resource) != null;
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (CANTEEN_TARGET.equals(targetClassName)) {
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
