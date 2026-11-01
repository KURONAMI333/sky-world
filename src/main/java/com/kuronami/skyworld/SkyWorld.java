package com.kuronami.skyworld;

import com.kuronami.isekaiapi.api.Isekai;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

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

    public SkyWorld(IEventBus modBus) {
        LOGGER.info("Sky World v{} loading", VERSION);
        LOGGER.info("Sky World: Isekai API facade ready (query={}, remap={})",
                Isekai.query().getClass().getSimpleName(),
                Isekai.remap().getClass().getSimpleName());
    }
}
