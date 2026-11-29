package com.moratan251.psitweaks.common.compat;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import vazkii.psi.api.internal.Vector3;

/**
 * The positions Psitweaks' effects use. On 1.21.1 a position inside a Sable sub-level (an assembled ship) is moved to
 * where the ship is in the world. Sable does not exist on 1.20.1, so every position stays where it is.
 */
public final class SableRangeCompat {
    private SableRangeCompat() {
    }

    @Nullable
    public static Vec3 projectForEffect(Level level, @Nullable Vector3 position) {
        return position == null ? null : position.toVec3D();
    }

    @Nullable
    public static Vec3 projectForEffect(Level level, @Nullable Vec3 position) {
        return position;
    }

    @Nullable
    public static Vector3 projectVectorForEffect(Level level, @Nullable Vector3 position) {
        return position;
    }

    @Nullable
    public static Vec3 projectDirectionForEffect(Level level, @Nullable Vector3 origin, @Nullable Vector3 direction) {
        return direction == null ? null : direction.toVec3D();
    }

    @Nullable
    public static Vec3 projectDirectionForEffect(Level level, @Nullable Vec3 origin, @Nullable Vec3 direction) {
        return direction;
    }

    /** The pose of the sub-level at a position; there are none on 1.20.1. */
    @Nullable
    public static double[] subLevelPoseAt(Level level, Vec3 position) {
        return null;
    }

    public static List<double[]> subLevelPosesIntersecting(Level level, AABB bounds) {
        return List.of();
    }

    public static BlockPos worldBlockOf(Level level, BlockPos pos) {
        return pos;
    }
}
