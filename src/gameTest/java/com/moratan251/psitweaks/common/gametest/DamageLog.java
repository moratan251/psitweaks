package com.moratan251.psitweaks.common.gametest;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDamageEvent;

/** The hits an entity takes while it is recorded, for a test's failure message. */
final class DamageLog implements AutoCloseable {
    private final List<String> hits = new ArrayList<>();
    private final Consumer<LivingDamageEvent> listener;

    private DamageLog(LivingEntity entity) {
        listener = event -> {
            if (event.getEntity() == entity) {
                hits.add(event.getSource().getMsgId() + " " + event.getAmount());
            }
        };
        MinecraftForge.EVENT_BUS.addListener(listener);
    }

    static DamageLog of(LivingEntity entity) {
        return new DamageLog(entity);
    }

    @Override
    public void close() {
        MinecraftForge.EVENT_BUS.unregister(listener);
    }

    @Override
    public String toString() {
        return hits.toString();
    }
}
