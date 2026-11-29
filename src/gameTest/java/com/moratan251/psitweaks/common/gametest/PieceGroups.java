package com.moratan251.psitweaks.common.gametest;

import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import vazkii.psi.api.PsiAPI;

/** The research group a registered piece is in. Psi 1.20.1 keeps groups in code, keyed by the piece class. */
final class PieceGroups {
    private PieceGroups() {
    }

    static Optional<ResourceLocation> of(ResourceLocation pieceId) {
        var piece = PsiAPI.getSpellPiece(pieceId);
        return piece == null ? Optional.empty() : Optional.ofNullable(PsiAPI.getGroupForPiece(piece));
    }
}
