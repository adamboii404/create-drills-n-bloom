# Drills N' Bloom

A **Minecraft 1.21.1 NeoForge** addon for **Create 6.0.x** and **Create: New Age 1.2.0+**.

Drills N' Bloom adds four electrically powered, tiered virtual ore extractors. The machines do not bore into the world, scan a tunnel, or remove terrain. They process a selected ore and generate its normal loot directly into an internal 9-slot inventory.

## Extractor tiers

| Machine | FE buffer | Max input | Base time | Tier power |
|---|---:|---:|---:|---:|
| Copper | 32,000 FE | 512 FE/t | 1.45x | 0.70x |
| Iron | 64,000 FE | 768 FE/t | 1.10x | 0.95x |
| Diamond | 128,000 FE | 1,024 FE/t | 0.80x | 1.30x |
| Netherite | 256,000 FE | 1,024 FE/t | 0.60x | 1.80x |

## Control panel

Right-click a machine to open its sci-fi control screen. Select a material with the left and right arrows, then start or pause extraction.

### Power profiles

| Mode | Time multiplier | Energy multiplier |
|---|---:|---:|
| ECO | 1.55x | 0.60x |
| STANDARD | 1.00x | 1.00x |
| TURBO | 0.78x | 1.45x |
| OVERDRIVE | 0.58x | 2.10x |

Faster profiles consume more FE per tick. Each material has its own processing time and energy cost based on its block/ore category.

### Material selection

The catalogue includes:
- Auto / Random Ore (default): chooses a random vanilla or tagged modded ore for each extraction cycle.
- Stone, Deepslate, Cobbled Deepslate, and Coal Block.
- Coal, Copper, Iron, Gold, Redstone, Lapis, Diamond, and Emerald ore variants.
- Nether Quartz Ore, Nether Gold Ore, and Ancient Debris.
- Third-party ores using the common `c:ores`, `forge:ores`, or `neoforge:ores` block tags.

For a selected ore block, the machine evaluates that block's normal loot table with its tier's drill tool and places the resulting item drops into its internal inventory. For example, selecting Diamond Ore produces the normal diamond ore drops; the machine does not need a diamond ore block in the world.

## Inventory and item output

- Every machine has a persistent **9-slot internal inventory** shown in its control screen.
- Mined/generated items never spill onto the ground.
- Use the machine GUI to move items into your player inventory.
- Place a vanilla **Dropper directly underneath** the extractor and it will automatically transfer stored items into the dropper's inventory.
- If the machine inventory and the dropper are both full, extraction pauses safely rather than deleting drops.
- Dropper transfer works even while extraction is paused.

## Power connection

1. Place the extractor.
2. Attach a Create: New Age Electrical Connector to one of its faces.
3. Connect it to your New Age electrical network with a wire.
4. Right-click the extractor, choose a material and power profile, then press START.

A redstone signal pauses extraction. The machine never checks, changes, or removes blocks in its surrounding terrain.

## 3D machine models

Each tier has its own low-poly housing and procedural animated cutter assembly:
- **Copper:** compact single-head model.
- **Iron:** larger reinforced single-head model.
- **Diamond:** wider three-head assembly.
- **Netherite:** largest five-head armored assembly.

The models remain visually distinct by geometry, head count, and size.

## Ore processing profiles

| Target group | Base processing time | Base draw |
|---|---:|---:|
| Stone | 8 ticks | 3 FE/t |
| Deepslate | 15 ticks | 7 FE/t |
| Ordinary block | 12 ticks | 5 FE/t |
| Common ore | 34 ticks | 20 FE/t |
| Uncommon ore | 58 ticks | 48 FE/t |
| Rare/high-value ore | 110 ticks | 112 FE/t |
| Unclassified tagged modded ore | 64 ticks | 56 FE/t |

Tier and power-mode multipliers are applied on top of these base profiles.

## Requirements

- Minecraft Java Edition 1.21.1
- Java 21
- NeoForge 21.1.268 or newer in the 21.1 line
- Create 6.0.9 up to (but not including) 6.1.0
- Create: New Age 1.2.0 or newer

Install the required mods on both client and server.

## Build

With Java 21 and Gradle 8.14.5 installed:

```bash
gradle build
```

The JAR is created in `build/libs/`. GitHub Actions builds the project on pushes and pull requests to `main`, then uploads the JAR as a workflow artifact.

## Current limitations

- Extraction is virtual and does not simulate mining a real world block.
- Modded material discovery relies on common ore tags; other custom materials may not appear in the selection catalogue.
- The selected block's loot table determines what enters the inventory; loot requiring special world conditions may behave differently from a naturally placed block.
- The latest JAR still needs in-game testing with the exact Create and Create: New Age versions in your modpack.
