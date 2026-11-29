package com.moratan251.psitweaks.common.compat;

import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Pushing Sable sub-levels (assembled ships) with zones. Sable does not exist on 1.20.1, so there is never a sub-level
 * to push; zone code that calls this behaves as on 1.21.1 without Sable.
 */
public final class SablePhysicsCompat {
    private SablePhysicsCompat() {
    }

    public static boolean isLoaded() {
        return false;
    }

    public static boolean zoneLinkAvailable() {
        return false;
    }

    public static int accelerateSubLevels(Level level, AABB bounds, Function<BlockPos, Vec3> pushAt) {
        return 0;
    }
}
