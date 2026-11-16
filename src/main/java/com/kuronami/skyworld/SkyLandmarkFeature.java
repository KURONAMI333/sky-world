package com.kuronami.skyworld;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

import java.util.Locale;

/**
 * Builds one ruined landmark on the island surface: a broken gate ({@code gate}), a ring of
 * standing stones ({@code ring}) or a snapped obelisk ({@code spire}).
 *
 * <p>Geometry is axis aligned around the origin and stays inside a 9 block radius, so the
 * placement stage's held chunks always cover it. Everything is derived from
 * {@code FeaturePlaceContext#random}, so a seed always yields the same landmark.
 *
 * <p>The feature refuses a site whose ground under the footprint is missing (island edge) and
 * skips a cell that already holds a solid block; the gaps read as erosion rather than as a hole
 * punched into the terrain.
 *
 * <p>JSON: {@code {"type":"sky_world:sky_landmark","config":{"variant":"gate","material":{...},"accent":{...}}}}.
 */
public class SkyLandmarkFeature extends Feature<SkyLandmarkFeature.Config> {

    private static final int[][] GATE_SIDES = {{-3, -2}, {2, 3}};
    private static final int[][] RING_OFFSETS = new int[8][2];

    static {
        for (int i = 0; i < RING_OFFSETS.length; i++) {
            double angle = i * Math.PI / 4.0;
            RING_OFFSETS[i][0] = (int) Math.round(Math.cos(angle) * 3.5);
            RING_OFFSETS[i][1] = (int) Math.round(Math.sin(angle) * 3.5);
        }
    }

    public enum Variant {
        GATE, RING, SPIRE
    }

    public record Config(BlockStateProvider material, BlockStateProvider accent, Variant variant)
            implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(i -> i.group(
                BlockStateProvider.CODEC.fieldOf("material").forGetter(Config::material),
                BlockStateProvider.CODEC.fieldOf("accent").forGetter(Config::accent),
                Codec.STRING.comapFlatMap(
                        name -> {
                            try {
                                return DataResult.success(Variant.valueOf(name.toUpperCase(Locale.ROOT)));
                            } catch (IllegalArgumentException e) {
                                return DataResult.error(() -> "unknown landmark variant: " + name);
                            }
                        },
                        variant -> variant.name().toLowerCase(Locale.ROOT)
                ).optionalFieldOf("variant", Variant.GATE).forGetter(Config::variant)
        ).apply(i, Config::new));
    }

    public SkyLandmarkFeature(Codec<Config> codec) {
        super(codec);
    }

    public SkyLandmarkFeature() {
        this(Config.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> ctx) {
        WorldGenLevel level = ctx.level();
        RandomSource random = ctx.random();
        BlockPos origin = ctx.origin();
        int ground = origin.getY() - 1;
        Config config = ctx.config();
        return switch (config.variant()) {
            case GATE -> gate(level, random, origin, ground, config);
            case RING -> ring(level, random, origin, ground, config);
            case SPIRE -> spire(level, random, origin, ground, config);
        };
    }

    private static boolean gate(WorldGenLevel level, RandomSource random, BlockPos origin, int ground, Config config) {
        for (int[] side : GATE_SIDES) {
            for (int x : side) {
                for (int z = -1; z <= 0; z++) {
                    if (!standable(level, origin, x, z, ground)) return false;
                }
            }
        }

        boolean placed = false;
        int lowTop = Integer.MAX_VALUE;
        for (int[] side : GATE_SIDES) {
            int height = 6 + random.nextInt(3);
            for (int x : side) {
                for (int z = -1; z <= 0; z++) {
                    int top = ground + height - random.nextInt(3);
                    placed |= column(level, random, origin, x, z, ground, top, config.material());
                    lowTop = Math.min(lowTop, top);
                }
            }
        }

        for (int x = -3; x <= 3; x++) {
            for (int z = -1; z <= 0; z++) {
                if (random.nextFloat() < 0.3f) continue;
                boolean cap = x == 0 || Math.abs(x) == 3;
                BlockStateProvider palette = cap ? config.accent() : config.material();
                placed |= put(level, random, at(origin, x, lowTop + 1, z), palette);
            }
        }
        return rubble(level, random, origin, ground, 8, config.material()) | placed;
    }

    private static boolean ring(WorldGenLevel level, RandomSource random, BlockPos origin, int ground, Config config) {
        for (int[] offset : RING_OFFSETS) {
            if (!standable(level, origin, offset[0], offset[1], ground)) return false;
        }
        if (!standable(level, origin, 0, 0, ground)) return false;

        boolean placed = put(level, random, at(origin, 0, ground + 1, 0), config.accent());
        for (int[] offset : RING_OFFSETS) {
            if (random.nextFloat() < 0.25f) continue;
            int top = ground + 2 + random.nextInt(3);
            placed |= column(level, random, origin, offset[0], offset[1], ground, top, config.material());
        }
        return rubble(level, random, origin, ground, 5, config.material()) | placed;
    }

    private static boolean spire(WorldGenLevel level, RandomSource random, BlockPos origin, int ground, Config config) {
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (!standable(level, origin, x, z, ground)) return false;
            }
        }

        boolean placed = false;
        int height = 9 + random.nextInt(5);
        int top = ground + height - random.nextInt(4);
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (x != 0 && z != 0 && random.nextFloat() < 0.4f) continue;
                for (int y = ground + 1; y <= ground + 2; y++) {
                    boolean accent = x == 0 && z == 0 && y == ground + 1;
                    placed |= put(level, random, at(origin, x, y, z), accent ? config.accent() : config.material());
                }
            }
        }
        placed |= column(level, random, origin, 0, 0, ground + 2, top, config.material());
        return rubble(level, random, origin, ground, 6, config.material()) | placed;
    }

    private static boolean rubble(WorldGenLevel level, RandomSource random, BlockPos origin, int ground, int attempts,
                                  BlockStateProvider provider) {
        boolean placed = false;
        for (int i = 0; i < attempts; i++) {
            int dx = random.nextInt(9) - 4;
            int dz = random.nextInt(9) - 4;
            if (Math.abs(dx) <= 3 && Math.abs(dz) <= 1) continue;
            for (int y = ground + 1; y >= ground - 2; y--) {
                BlockPos pos = at(origin, dx, y, dz);
                if (!level.getBlockState(pos).isAir()) continue;
                if (level.getBlockState(pos.below()).isAir()) continue;
                placed |= put(level, random, pos, provider);
                break;
            }
        }
        return placed;
    }

    private static boolean column(WorldGenLevel level, RandomSource random, BlockPos origin, int x, int z, int fromY,
                                  int toY, BlockStateProvider provider) {
        boolean placed = false;
        for (int y = fromY + 1; y <= toY; y++) {
            placed |= put(level, random, at(origin, x, y, z), provider);
        }
        return placed;
    }

    private static boolean standable(WorldGenLevel level, BlockPos origin, int dx, int dz, int ground) {
        BlockState below = level.getBlockState(at(origin, dx, ground, dz));
        if (below.isAir() || !below.getFluidState().isEmpty()) return false;
        for (int dy = 1; dy <= 3; dy++) {
            BlockState above = level.getBlockState(at(origin, dx, ground + dy, dz));
            if (!above.getFluidState().isEmpty()) return false;
            if (!above.isAir() && !above.canBeReplaced()) return false;
        }
        return true;
    }

    private static boolean put(WorldGenLevel level, RandomSource random, BlockPos pos, BlockStateProvider provider) {
        BlockState existing = level.getBlockState(pos);
        if (!existing.getFluidState().isEmpty()) return false;
        if (!existing.isAir() && !existing.canBeReplaced()) return false;
        return level.setBlock(pos, provider.getState(random, pos), 2);
    }

    private static BlockPos at(BlockPos origin, int dx, int y, int dz) {
        return new BlockPos(origin.getX() + dx, y, origin.getZ() + dz);
    }
}
