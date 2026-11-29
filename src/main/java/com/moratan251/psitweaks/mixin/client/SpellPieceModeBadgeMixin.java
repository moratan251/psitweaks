package com.moratan251.psitweaks.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.moratan251.psitweaks.client.spells.ModeOverlayRenderer;
import com.moratan251.psitweaks.common.spells.spellpiece.operator.PieceMacroCasterAxialOffsetBase;
import com.moratan251.psitweaks.common.spells.spellpiece.operator.PieceOperatorBlockResourceBase;
import com.moratan251.psitweaks.common.spells.spellpiece.operator.PieceOperatorFixedModeBase;
import com.moratan251.psitweaks.common.spells.spellpiece.operator.PieceOperatorListDistanceBase;
import com.moratan251.psitweaks.common.spells.spellpiece.operator.PieceOperatorMatrixCasterBasis;
import com.moratan251.psitweaks.common.spells.spellpiece.operator.PieceOperatorMatrixCuboidCorners;
import com.moratan251.psitweaks.common.spells.spellpiece.operator.PieceOperatorMatrixCuboidRegion;
import com.moratan251.psitweaks.common.spells.spellpiece.operator.PieceOperatorMatrixTransformVector;
import com.moratan251.psitweaks.common.spells.spellpiece.operator.PieceOperatorModeConversionBase;
import com.moratan251.psitweaks.common.spells.spellpiece.operator.PieceOperatorModeListBase;
import com.moratan251.psitweaks.common.spells.spellpiece.operator.PieceOperatorRegionFilterBase;
import com.moratan251.psitweaks.common.spells.spellpiece.selector.PieceSelectorIdeaStorageResourceBase;
import com.moratan251.psitweaks.common.spells.spellpiece.selector.PieceSelectorNbtNumberList;
import com.moratan251.psitweaks.common.spells.spellpiece.selector.PieceSelectorNbtValue;
import com.moratan251.psitweaks.common.spells.spellpiece.selector.PieceSelectorStoredValue;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickGravityZone;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickIdeaStorageResourceBase;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickItemTransferBase;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickShowRegion;
import com.moratan251.psitweaksqol.api.PsitweaksModeOption;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vazkii.psi.api.spell.SpellPiece;

/**
 * Draws the mode badge of the pieces with modes on the background plane, before Psi lifts the pose for drawAdditional.
 * The programmer draws the red "!!" compile-error marker at that same depth afterwards, so the marker stays visible over
 * the badge. {@code SpellPiece#draw} is client-only, so this mixin is in the client list.
 */
@Mixin(value = SpellPiece.class, remap = false)
public abstract class SpellPieceModeBadgeMixin {
    @Inject(method = "draw", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lvazkii/psi/api/spell/SpellPiece;drawBackground(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"))
    private void psitweaks$drawModeBadge(PoseStack poses, MultiBufferSource buffers, int light, CallbackInfo ci) {
        SpellPiece piece = (SpellPiece) (Object) this;
        if (hasModes(piece)) {
            ModeOverlayRenderer.drawModeOverlay(poses, buffers, light, modeOf(piece));
        }
    }

    private static boolean hasModes(SpellPiece piece) {
        return piece instanceof PieceMacroCasterAxialOffsetBase || piece instanceof PieceOperatorModeConversionBase
                || piece instanceof PieceOperatorModeListBase || piece instanceof PieceSelectorStoredValue
                || piece instanceof PieceTrickItemTransferBase || piece instanceof PieceSelectorIdeaStorageResourceBase
                || piece instanceof PieceTrickIdeaStorageResourceBase || piece instanceof PieceOperatorRegionFilterBase
                || piece instanceof PieceOperatorListDistanceBase || piece instanceof PieceSelectorNbtValue
                || piece instanceof PieceSelectorNbtNumberList || piece instanceof PieceOperatorMatrixCasterBasis
                || piece instanceof PieceOperatorMatrixCuboidRegion || piece instanceof PieceOperatorMatrixCuboidCorners
                || piece instanceof PieceOperatorMatrixTransformVector || piece instanceof PieceTrickShowRegion
                || piece instanceof PieceOperatorBlockResourceBase || piece instanceof PieceTrickGravityZone
                || piece instanceof PieceOperatorFixedModeBase;
    }

    /** The piece's mode, or null when it has none chosen (the badge then shows the string mode, as on 1.21.1). */
    private static PsitweaksModeOption modeOf(SpellPiece piece) {
        if (piece instanceof PieceMacroCasterAxialOffsetBase custom) {
            return custom.getModeOption();
        } else if (piece instanceof PieceOperatorModeConversionBase custom) {
            return custom.getModeOption();
        } else if (piece instanceof PieceOperatorModeListBase custom) {
            return custom.getModeOption();
        } else if (piece instanceof PieceSelectorStoredValue custom) {
            return custom.getModeOption();
        } else if (piece instanceof PieceTrickItemTransferBase custom) {
            return custom.getModeOption();
        } else if (piece instanceof PieceSelectorIdeaStorageResourceBase custom) {
            return custom.getModeOption();
        } else if (piece instanceof PieceTrickIdeaStorageResourceBase custom) {
            return custom.getModeOption();
        } else if (piece instanceof PieceOperatorRegionFilterBase custom) {
            return custom.getModeOption();
        } else if (piece instanceof PieceOperatorListDistanceBase custom) {
            return custom.getModeOption();
        } else if (piece instanceof PieceSelectorNbtValue custom) {
            return custom.getModeOption();
        } else if (piece instanceof PieceSelectorNbtNumberList custom) {
            return custom.getModeOption();
        } else if (piece instanceof PieceOperatorMatrixCasterBasis custom) {
            return custom.getModeOption();
        } else if (piece instanceof PieceOperatorMatrixCuboidRegion custom) {
            return custom.getModeOption();
        } else if (piece instanceof PieceOperatorMatrixCuboidCorners custom) {
            return custom.getModeOption();
        } else if (piece instanceof PieceOperatorMatrixTransformVector custom) {
            return custom.getModeOption();
        } else if (piece instanceof PieceTrickShowRegion custom) {
            return custom.getModeOption();
        } else if (piece instanceof PieceOperatorBlockResourceBase custom) {
            return custom.getModeOption();
        } else if (piece instanceof PieceTrickGravityZone custom) {
            return custom.getModeOption();
        } else if (piece instanceof PieceOperatorFixedModeBase custom) {
            return custom.getModeOption();
        }
        return null;
    }
}
