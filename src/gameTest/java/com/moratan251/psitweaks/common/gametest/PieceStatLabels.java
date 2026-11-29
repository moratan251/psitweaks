package com.moratan251.psitweaks.common.gametest;

import java.util.Map;
import vazkii.psi.api.spell.EnumSpellStat;
import vazkii.psi.api.spell.SpellPiece;

/** The stat labels Psi shows for a piece. Psi 1.20.1 keeps them in a private field. */
final class PieceStatLabels {
    private PieceStatLabels() {
    }

    static String get(SpellPiece piece, EnumSpellStat stat) {
        try {
            var field = SpellPiece.class.getDeclaredField("statLabels");
            field.setAccessible(true);
            return String.valueOf(((Map<?, ?>) field.get(piece)).get(stat));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read the stat labels of " + piece, e);
        }
    }
}
