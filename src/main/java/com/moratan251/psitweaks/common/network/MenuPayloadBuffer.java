package com.moratan251.psitweaks.common.network;

import java.io.ByteArrayOutputStream;
import java.util.UUID;

/** Owned by one open menu; incomplete data is discarded with the menu. */
public final class MenuPayloadBuffer {
    private UUID transfer;
    private int kind, sequence;
    private ByteArrayOutputStream bytes;

    public byte[] accept(MessageMenuFragment part) {
        if (part.sequence() == 0) {
            transfer = part.transfer(); kind = part.kind(); sequence = 0;
            bytes = new ByteArrayOutputStream();
        }
        int maxBytes = part.kind() == MessageMenuFragment.SPELL_EDIT
                ? MessageMenuFragment.MAX_SPELL_EDIT_BYTES : MessageMenuFragment.MAX_TOTAL;
        if (bytes == null || !part.transfer().equals(transfer) || kind != part.kind()
                || part.sequence() != sequence++ || part.data().length > maxBytes - bytes.size()) {
            bytes = null;
            return null;
        }
        bytes.writeBytes(part.data());
        if (!part.last()) return null;
        byte[] result = bytes.toByteArray();
        bytes = null;
        return result;
    }
}
