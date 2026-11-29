package com.moratan251.psitweaks.common.blocks;

import net.minecraft.world.level.block.SkullBlock;

/** PsiTweaks の頭ブロックの種類。1.20.1 の頭の種類は名前を持たない目印で、描き方はクライアントの登録で決まる。 */
public enum PsitweaksSkullTypes implements SkullBlock.Type {
    MAGICIAN("psitweaks_magician");

    private final String name;

    PsitweaksSkullTypes(String name) {
        this.name = name;
    }

    public String getSerializedName() {
        return this.name;
    }
}
