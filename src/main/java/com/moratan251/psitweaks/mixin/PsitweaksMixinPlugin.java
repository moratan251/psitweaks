package com.moratan251.psitweaks.mixin;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class PsitweaksMixinPlugin implements IMixinConfigPlugin {
    /** Mixins whose target is an optional mod's class: applied only when that class is present. */
    private static final Map<String, String> OPTIONAL_TARGETS = Map.of(
            "com.moratan251.psitweaks.mixin.RadiationManagerMixin",
            "mekanism.common.lib.radiation.RadiationManager",
            "com.moratan251.psitweaks.mixin.BlazeBurnerHeatZoneMixin",
            "com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity",
            "com.moratan251.psitweaks.mixin.WindGeneratorTurbulenceMixin",
            "mekanism.generators.common.tile.TileEntityWindGenerator",
            "com.moratan251.psitweaks.mixin.WindmillTurbulenceMixin",
            "blusunrize.immersiveengineering.common.blocks.wooden.WindmillBlockEntity"
    );
    private static final Set<String> GAMETEST_CLASS_FILTER_MIXINS = Set.of(
            "com.moratan251.psitweaks.mixin.GameTestRegistryClassFilterMixin",
            "com.moratan251.psitweaks.mixin.GameTestServerClassFilterMixin");
    /** 走らせる GameTest のクラス名（カンマ区切り）。空なら絞らない（build.gradle の gameTestServer の run が Gradle プロパティから渡す）。 */
    private static final String GAMETEST_CLASSES_PROPERTY = "psitweaks.gametest.classes";

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (GAMETEST_CLASS_FILTER_MIXINS.contains(mixinClassName)) {
            return !System.getProperty(GAMETEST_CLASSES_PROPERTY, "").isBlank();
        }
        String optionalTarget = OPTIONAL_TARGETS.get(mixinClassName);
        return optionalTarget == null || isClassPresent(optionalTarget);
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

    /**
     * Looks for the class file without loading the class. Loading it here (Class.forName) would load the target
     * before Mixin transforms it, so the mixin would silently never apply.
     */
    private static boolean isClassPresent(String className) {
        String classResource = className.replace('.', '/') + ".class";
        ClassLoader[] classLoaders = {
                Thread.currentThread().getContextClassLoader(),
                PsitweaksMixinPlugin.class.getClassLoader()
        };
        for (ClassLoader classLoader : classLoaders) {
            if (classLoader != null && classLoader.getResource(classResource) != null) {
                return true;
            }
        }
        return false;
    }
}
