package com.moratan251.psitweaks.mixin;

import com.moratan251.psitweaks.common.entities.SpellGram.EntityParadeCore;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import vazkii.psi.common.spell.operator.entity.PieceOperatorFocusedEntity;

/**
 * Trick: Parade: the core looks out from its image's eyes, so Operator: Focused Entity on the core skips the image it
 * stands in, as a player's own body never counts for their look. Psi 1.20.1 checks every entity near the look line,
 * so the image is taken out of that list.
 */
@Mixin(value = PieceOperatorFocusedEntity.class, remap = false)
public abstract class PieceOperatorFocusedEntityParadeMixin {
    @ModifyVariable(method = "getEntityLookedAt", at = @At("STORE"), ordinal = 0)
    private static List<Entity> psitweaks$coreLooksPastItsImage(List<Entity> entities, Entity looker) {
        if (!(looker instanceof EntityParadeCore core)) {
            return entities;
        }
        List<Entity> others = new ArrayList<>(entities);
        others.removeIf(core::isImage);
        return others;
    }
}
