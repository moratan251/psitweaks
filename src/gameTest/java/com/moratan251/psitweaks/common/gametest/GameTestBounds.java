package com.moratan251.psitweaks.common.gametest;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

/** The world-space box of a test's structure. {@code GameTestHelper#getBounds} is private in 1.20.1. */
final class GameTestBounds {
    private static final Method GET_BOUNDS = ObfuscationReflectionHelper.findMethod(GameTestHelper.class, "m_177448_");

    private GameTestBounds() {
    }

    static AABB of(GameTestHelper helper) {
        try {
            return (AABB) GET_BOUNDS.invoke(helper);
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw new IllegalStateException("Cannot read the GameTest bounds", e);
        }
    }
}
