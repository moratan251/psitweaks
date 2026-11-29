package com.moratan251.psitweaks.common.gametest;

import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.io.IOException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

/**
 * Whether a {@code curios:curio} tag file lists an item. 1.20.1 only: in this dev run the loaded tag can be empty,
 * because another mod's file lists a missing item, which voids the whole tag. So the tests read the files themselves.
 */
final class CurioTagFiles {
    private CurioTagFiles() {
    }

    static boolean list(GameTestHelper helper, String itemId) {
        var location = ResourceLocation.fromNamespaceAndPath("curios", "tags/items/curio.json");
        for (Resource resource : helper.getLevel().getServer().getResourceManager().getResourceStack(location)) {
            try (var reader = resource.openAsReader()) {
                if (JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("values").contains(new JsonPrimitive(itemId))) {
                    return true;
                }
            } catch (IOException | RuntimeException e) {
                return false;
            }
        }
        return false;
    }
}
