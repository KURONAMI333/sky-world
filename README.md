# Sky World

> A selectable world type: three bands of floating islands with open void between them.
> Vanilla ores, structures, and mobs are remapped into the island rock via [Isekai API](https://github.com/KURONAMI333/isekai-api).

[![License: All Rights Reserved](https://img.shields.io/badge/License-All%20Rights%20Reserved-lightgrey.svg)](LICENSE)
[![NeoForge 1.21.1](https://img.shields.io/badge/NeoForge-1.21.1-orange.svg)](https://neoforged.net)
[![Depends on Isekai API](https://img.shields.io/badge/Depends-Isekai%20API%203.0.0-9333ea)](https://github.com/KURONAMI333/isekai-api)

---

## Concept

The world is generated as islands at three altitudes with empty air between them, so the layers read as separate levels rather than one thick slab.

| Band | Y | Character |
|---|---|---|
| Lower | ~32–72 | Large islands, widely spaced. Long crossings. |
| Middle | ~124–168 | Where you live. Denser, most of the land. |
| Upper | ~220–244 | Small and rare. Stepping stones near the clouds. |

Villages and ores relocate into the island volume — you mine *through* an island instead of *down* to bedrock. The stronghold is the exception: strongholds are placed against the world's sea level, which is at the bottom here, so they come out as rock masses buried in the void at Y −62 to −40, far below the islands. Eyes of ender still point at them; getting there is a long deliberate descent. Caves and ravines carve the islands as well: a cave can split an island into an upper and a lower slab where it passes through, and the lower band is where the ravines cut.

Each island carries its own trees (stripped-birch trunks under birch canopies, mostly on the middle band), and the undersides grow moss, cave vines and stalactites. Ruined stone gates of cracked and mossy stone bricks stand on the surface, roughly one per 85 chunks. Fog is thickest on the lower band and thins as you climb (far distance 120 / 160 / 224 blocks), and the sky pales toward the top.

Pairs naturally with bridge mods (YUNG's Bridges), airship mods (Create: Aeronautics), and view-distance mods (Distant Horizons).

## How it works

All of it is datapack JSON apart from a few small Java classes: the mod entry point, a client events hook, the sky effects, and the ruined-gate feature (`SkyLandmarkFeature`, a dimension-guarded feature rather than a jigsaw structure, so it never reaches a vanilla world). The create-world entry is a world preset, and its own sky effects put the cloud plane above the top band.

1. **`data/sky_world/worldgen/world_preset/sky_world.json`** — the world type shown in the create-world screen, plus `data/sky_world/dimension_type/sky.json`, which names the effects id `sky_world:sky`. That id is registered client-side with vanilla's overworld sky values and a cloud plane at Y 264; another world's dimension type that keeps `minecraft:overworld` keeps vanilla's clouds at Y 192. No vanilla file is replaced.
2. **`data/sky_world/worldgen/noise_settings/sky.json`** — this world type's own noise settings. Terrain is three `isekai_api:band_density` layers joined with `minecraft:max`, and all three read the *same* `isekai_api:blended_noise` field declared once in `data/sky_world/worldgen/density_function/island_field.json`. Each band shifts the field in Y by its own `isekai_api:translate` so it samples the same slab around the band's centre (the offset is the band centre minus 52), and shifts it in XZ to one of three points a wavelength apart on a 192-block triangle — so the bands read the same noise without ever lining up vertically. A per-band `isekai_api:scale_coord` in XZ restores the old footprint ladder (460 / 300 / 150 blocks), and a per-band constant bias sets how much of the slab becomes rock. The point of sharing one field is that the bands cannot drift apart with the seed: the middle band stays the densest, the lower band the largest and sparsest, the upper band the smallest. The surface layer is the one-line `isekai_api:vanilla_overworld_surface` delegate, so the grass/sand/badlands/snow rules stay exactly vanilla without copying the 30 KB rule tree.
3. **`data/sky_world/isekai/layered_worldshape/sky.json`** — the worldshape, split into three Y layers (one per band) so each band has its own fog distance and sky colour. It applies only to dimensions using this world type's dimension type (`required_dimension_types`), remaps ores with `isekai_api:column_local` so they follow each island's own top and bottom rather than absolute depth, keeps the vanilla cave and ravine carvers and excludes only the nether one, excludes the vanilla spring placement (a spring anywhere in the island volume just fills the rock) and the underground lava lakes that would pour off an island rim, and sets the fog distances. In place of the vanilla springs it adds `data/sky_world/worldgen/placed_feature/spring_water_rim.json`: the same vanilla spring feature, cut down by `isekai_api:slope_filter` to columns whose heightmap drops at least 0.9 across a 2-block sample, which is the island wall where it meets the void, so the water that appears there runs off the rim as a waterfall. Its default structure predicate (an island Y band plus a solid floor under the candidate) covers every structure except the stronghold, which is exempted with `isekai_api:always` because vanilla tests strongholds at a point that is always below the band. Caves come out dry: aquifers are off and the carvers' lava level sits below the lowest island, so a carved cave holds no water and no lava.
4. **`data/sky_world/worldgen/{configured,placed}_feature/pond_water.json`** — the water, and the ocean's materials with it. There is no ocean, so ponds carved into the islands are the whole supply. A pond's basin is lined with one material — grass, sand or clay — picked by a `minecraft:noise_provider` from the pond's position, so some ponds come out as sand banks and some as clay banks, and that is where sand and clay come from. `placed_feature/sugar_cane_shore.json` puts vanilla's cane patch at the edge of pond water (`isekai_api:fluid_edge`), the only place sugar cane grows. Both go in through `additions.features`, so they stay inside this world type. The shore feature is registered in the `strongholds` decoration step on purpose: vanilla seeds each feature from its index inside its own step's list, so adding one to `vegetal_decoration` would reshuffle every grass patch and tree in the world, while `strongholds` holds no vanilla placed features and leaves the rest of the world alone.
Same Isekai primitives any third-party modder gets — Sky World is just one application.

## How to play

1. Install [Isekai API](https://github.com/KURONAMI333/isekai-api) and Sky World together.
2. Create a new world and pick **Sky World** in the world type list. Worlds made by an earlier version keep the chunks you already explored, but anything not yet generated comes out as vanilla terrain, so the boundary is a visible seam. An older save is best played on the version that created it.
3. You spawn on a middle-band island. Falling off the edge is the main way to die.
4. Mine through the island for ores. Bridge or fly to nearby islands.

## Dependencies

- NeoForge 1.21.1
- [Isekai API 3.0.0+](https://github.com/KURONAMI333/isekai-api) (required)

## Building from source

```bash
./gradlew build
```

Produces `build/libs/sky_world-<version>.jar`.

## Compatibility

Sky World replaces no vanilla file, so it does not fight overrides from terrain mods (Terralith, BYG, the other Isekai world mods). It only affects worlds created with its own world type. It coexists with:

- Bridge mods (YUNG's Bridges)
- Airship / flight mods (Create: Aeronautics, Iron Jetpacks)
- View-distance mods (Distant Horizons)
- Most QoL mods (JEI, Sodium, Iris, etc.)

## License

[All Rights Reserved](LICENSE) — modpack inclusion welcome, no credit required. Source is published so you can read exactly what it does.

## Credits

- Author: KURONAMI
- Built on [Isekai API](https://github.com/KURONAMI333/isekai-api)

## Downloads and support

Downloads: [CurseForge](https://www.curseforge.com/minecraft/mc-mods/sky-world) · [GitHub Releases](https://github.com/KURONAMI333/sky-world/releases).

For bugs and questions, comment on the [CurseForge page](https://www.curseforge.com/minecraft/mc-mods/sky-world) or DM [@kuronami333 on X](https://x.com/kuronami333).

[Source](https://github.com/KURONAMI333/sky-world) · [License](LICENSE)
