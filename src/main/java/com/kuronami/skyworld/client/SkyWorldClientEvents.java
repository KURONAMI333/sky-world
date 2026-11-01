package com.kuronami.skyworld.client;

import com.kuronami.skyworld.SkyWorld;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;

/**
 * Client-only wiring. {@code value = Dist.CLIENT} keeps this class off the dedicated server's
 * class path, so {@link SkyWorldDimensionEffects} (which extends a client-only Minecraft type)
 * is never loaded there.
 *
 * <p>The effects id is registered under Sky World's own namespace and is named only by
 * {@code data/sky_world/dimension_type/sky.json}. Registering it against
 * {@code minecraft:overworld} instead would move the clouds in every vanilla overworld
 * dimension as well — including worlds other terrain mods own — which is not what this mod
 * is for. An id nobody registers falls back to {@code OverworldEffects}, so a broken
 * registration loses the raised clouds rather than the sky.
 */
@EventBusSubscriber(modid = SkyWorld.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class SkyWorldClientEvents {

    /** Matches {@code effects} in {@code data/sky_world/dimension_type/sky.json}. */
    public static final ResourceLocation SKY_EFFECTS =
            ResourceLocation.fromNamespaceAndPath(SkyWorld.MODID, "sky");

    private SkyWorldClientEvents() {}

    @SubscribeEvent
    public static void registerDimensionEffects(RegisterDimensionSpecialEffectsEvent event) {
        event.register(SKY_EFFECTS, new SkyWorldDimensionEffects());
    }
}
