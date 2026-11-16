package com.kuronami.skyworld;

import com.kuronami.isekaiapi.api.Isekai;
import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

import java.util.function.Supplier;

/**
 * Sky World is a datapack world. The create-world entry comes from the world preset
 * {@code sky_world:sky_world}; cloud height is a client-side effect
 * ({@code client/SkyWorldDimensionEffects}) registered on the effects id that the world's own
 * dimension type names.
 */
@Mod(SkyWorld.MODID)
public final class SkyWorld {
    public static final String MODID = "sky_world";
    public static final String VERSION = "3.0.0";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(BuiltInRegistries.FEATURE, MODID);

    public static final Supplier<SkyLandmarkFeature> SKY_LANDMARK =
            FEATURES.register("sky_landmark", () -> new SkyLandmarkFeature());

    public SkyWorld(IEventBus modBus) {
        FEATURES.register(modBus);
        LOGGER.info("Sky World v{} loading", VERSION);
        LOGGER.info("Sky World: Isekai API facade ready (query={}, remap={})",
                Isekai.query().getClass().getSimpleName(),
                Isekai.remap().getClass().getSimpleName());
    }
}
