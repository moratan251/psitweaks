package com.moratan251.psitweaks.common.blocks.machine;

import com.moratan251.psitweaks.common.registries.PsitweaksMekanismBlockTypes;
import com.moratan251.psitweaks.common.tile.machine.TileEntityTranscendentEnergyCube;
import mekanism.api.RelativeSide;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.block.prefab.BlockTile;
import mekanism.common.content.blocktype.BlockTypeTile;
import mekanism.common.lib.transmitter.TransmissionType;
import mekanism.common.tile.component.config.ConfigInfo;
import mekanism.common.tile.component.config.slot.ISlotInfo;
import mekanism.common.util.VoxelShapeUtils;
import mekanism.common.util.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

/**
 * 超越エネルギーキューブ。形は Mekanism の {@code BlockEnergyCube} と同じで、枠とエネルギーの面設定で有効な面のパネルだけを持つ。
 * 形が全面を覆うと、隣のブロックは接する面を描かない。枠の隙間から、その抜けた面が見えてしまう。
 */
public class BlockTranscendentEnergyCube extends BlockTile.BlockTileModel<TileEntityTranscendentEnergyCube, BlockTypeTile<TileEntityTranscendentEnergyCube>> {
    private static final VoxelShape[] SHAPES = new VoxelShape[256];

    public BlockTranscendentEnergyCube() {
        // 形がタイルの面設定で変わるので、形のキャッシュを持たせない。
        super(PsitweaksMekanismBlockTypes.TRANSCENDENT_ENERGY_CUBE, properties -> properties.dynamicShape());
    }

    @Override
    @Deprecated
    public boolean isPathfindable(@NotNull BlockState state, @NotNull BlockGetter world, @NotNull BlockPos pos,
                                  @NotNull PathComputationType pathType) {
        return false;
    }

    @NotNull
    @Override
    @Deprecated
    public VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter world, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        TileEntityTranscendentEnergyCube cube = WorldUtils.getTileEntity(TileEntityTranscendentEnergyCube.class, world, pos, true);
        ConfigInfo energyConfig = cube == null ? null : cube.getConfig().getConfig(TransmissionType.ENERGY);
        if (energyConfig == null) {
            return SHAPES[index(1, 1, 1, 1, 1, 1, false, false)];
        }
        Direction facing = Attribute.getFacing(state);
        return SHAPES[index(
                sideEnabled(energyConfig, facing, Direction.UP),
                sideEnabled(energyConfig, facing, Direction.DOWN),
                sideEnabled(energyConfig, facing, Direction.SOUTH),
                sideEnabled(energyConfig, facing, Direction.NORTH),
                sideEnabled(energyConfig, facing, Direction.EAST),
                sideEnabled(energyConfig, facing, Direction.WEST),
                facing == Direction.EAST || facing == Direction.WEST,
                facing == Direction.DOWN || facing == Direction.UP
        )];
    }

    private static int sideEnabled(ConfigInfo energyConfig, Direction facing, Direction side) {
        ISlotInfo slotInfo = energyConfig.getSlotInfo(RelativeSide.fromDirections(facing, side));
        return slotInfo != null && slotInfo.isEnabled() ? 1 : 0;
    }

    private static int index(int top, int bottom, int front, int back, int left, int right, boolean rotateVertical, boolean rotateHorizontal) {
        return top | bottom << 1 | front << 2 | back << 3 | left << 4 | right << 5
                | (rotateVertical ? 1 : 0) << 6 | (rotateHorizontal ? 1 : 0) << 7;
    }

    static {
        VoxelShape frame = VoxelShapeUtils.combine(
                box(0, 0, 0, 3, 3, 16),
                box(0, 3, 0, 3, 16, 3),
                box(0, 3, 13, 3, 16, 16),
                box(0, 13, 3, 3, 16, 13),
                box(3, 0, 0, 16, 3, 3),
                box(3, 0, 13, 16, 3, 16),
                box(3, 13, 0, 16, 16, 3),
                box(3, 13, 13, 16, 16, 16),
                box(13, 0, 3, 16, 3, 13),
                box(13, 3, 0, 16, 13, 3),
                box(13, 3, 13, 16, 13, 16),
                box(13, 13, 3, 16, 16, 13),
                box(12.5, 15, 7.5, 13.5, 15.9, 8.5),
                box(2.5, 15, 7.5, 3.5, 15.9, 8.5),
                box(12.5, 7.5, 0.1, 13.5, 8.5, 1),
                box(2.5, 7.5, 0.1, 3.5, 8.5, 1),
                box(2.5, 0.1, 7.5, 3.5, 1, 8.5),
                box(12.5, 0.1, 7.5, 13.5, 1, 8.5),
                box(12.5, 7.5, 15, 13.5, 8.5, 15.9),
                box(2.5, 7.5, 15, 3.5, 8.5, 15.9),
                box(0.1, 7.5, 2.5, 1, 8.5, 3.5),
                box(0.1, 7.5, 12.5, 1, 8.5, 13.5),
                box(15, 7.5, 2.5, 15.9, 8.5, 3.5),
                box(15, 7.5, 12.5, 15.9, 8.5, 13.5)
        );
        VoxelShape frontPanel = VoxelShapeUtils.combine(box(3, 5, 14, 13, 11, 15), box(4, 4, 15, 12, 12, 16));
        VoxelShape rightPanel = VoxelShapeUtils.combine(box(1, 5, 3, 2, 11, 13), box(0, 4, 4, 1, 12, 12));
        VoxelShape leftPanel = VoxelShapeUtils.combine(box(14, 5, 3, 15, 11, 13), box(15, 4, 4, 16, 12, 12));
        VoxelShape backPanel = VoxelShapeUtils.combine(box(3, 5, 1, 13, 11, 2), box(4, 4, 0, 12, 12, 1));
        VoxelShape topPanel = VoxelShapeUtils.combine(box(3, 14, 5, 13, 15, 11), box(4, 15, 4, 12, 16, 12));
        VoxelShape bottomPanel = VoxelShapeUtils.combine(box(3, 1, 5, 13, 2, 11), box(4, 0, 4, 12, 1, 12));
        VoxelShape frameRotated = VoxelShapeUtils.rotate(frame, Rotation.CLOCKWISE_90);
        VoxelShape topRotated = VoxelShapeUtils.rotate(topPanel, Rotation.CLOCKWISE_90);
        VoxelShape bottomRotated = VoxelShapeUtils.rotate(bottomPanel, Rotation.CLOCKWISE_90);
        VoxelShape frameRotatedAlt = VoxelShapeUtils.rotate(frame, Direction.NORTH);
        VoxelShape rightRotated = VoxelShapeUtils.rotate(rightPanel, Direction.NORTH);
        VoxelShape leftRotated = VoxelShapeUtils.rotate(leftPanel, Direction.NORTH);

        for (int rotated = 0; rotated < 3; rotated++) {
            boolean rotateVertical = rotated == 1;
            boolean rotateHorizontal = rotated == 2;
            VoxelShape baseFrame = rotateVertical ? frameRotated : rotateHorizontal ? frameRotatedAlt : frame;
            for (int top = 0; top < 2; top++) {
                VoxelShape withTop = top == 0 ? baseFrame : Shapes.or(baseFrame, rotateVertical ? topRotated : topPanel);
                for (int bottom = 0; bottom < 2; bottom++) {
                    VoxelShape withBottom = bottom == 0 ? withTop : Shapes.or(withTop, rotateVertical ? bottomRotated : bottomPanel);
                    for (int front = 0; front < 2; front++) {
                        VoxelShape withFront = front == 0 ? withBottom : Shapes.or(withBottom, frontPanel);
                        for (int back = 0; back < 2; back++) {
                            VoxelShape withBack = back == 0 ? withFront : Shapes.or(withFront, backPanel);
                            for (int left = 0; left < 2; left++) {
                                VoxelShape withLeft = left == 0 ? withBack : Shapes.or(withBack, rotateHorizontal ? leftRotated : leftPanel);
                                for (int right = 0; right < 2; right++) {
                                    VoxelShape withRight = right == 0 ? withLeft : Shapes.or(withLeft, rotateHorizontal ? rightRotated : rightPanel);
                                    SHAPES[index(top, bottom, front, back, left, right, rotateVertical, rotateHorizontal)] = withRight;
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
