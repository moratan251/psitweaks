package com.moratan251.psitweaks.common.blocks;

import com.moratan251.psitweaks.mixin.SkullBlockEntityAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 床に置いた魔法師の頭。村人の頭は高さ 10 なので、当たり判定もほかの頭 (高さ 8) より高くする。音符ブロックの上では
 * 村人の声で鳴る（1.20.1 の頭はその音をブロックエンティティに持つ）。
 */
public class MagiciansHeadBlock extends SkullBlock {
    private static final VoxelShape SHAPE = Block.box(4.0, 0.0, 4.0, 12.0, 10.0, 12.0);

    public MagiciansHeadBlock(BlockBehaviour.Properties properties) {
        super(PsitweaksSkullTypes.MAGICIAN, properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        SkullBlockEntity head = new SkullBlockEntity(pos, state);
        ((SkullBlockEntityAccessor) head).psitweaks$setNoteBlockSound(SoundEvents.VILLAGER_AMBIENT.getLocation());
        return head;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
