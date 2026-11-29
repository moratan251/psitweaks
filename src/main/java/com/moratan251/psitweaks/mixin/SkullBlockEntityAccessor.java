package com.moratan251.psitweaks.mixin;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SkullBlockEntity.class)
public interface SkullBlockEntityAccessor {
    @Accessor("noteBlockSound")
    void psitweaks$setNoteBlockSound(ResourceLocation sound);
}
