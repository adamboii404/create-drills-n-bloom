# Drills N' Bloom

A **Minecraft 1.21.1 NeoForge** addon for **Create 6.0.x** and **Create: New Age 1.2.0+**.

Drills N' Bloom adds four placeable, electrically powered mining machines with an animated drill shaft and a sci-fi control panel.

## Drill machine tiers

| Machine | FE buffer | Max input | Base time | Tier power |
|---|---:|---:|---:|---:|
| Copper | 32,000 FE | 512 FE/t | 1.45x | 0.70x |
| Iron | 64,000 FE | 768 FE/t | 1.10x | 0.95x |
| Diamond | 128,000 FE | 1,024 FE/t | 0.80x | 1.30x |
| Netherite | 256,000 FE | 1,024 FE/t | 0.60x | 1.80x |

## Control panel

Right-click a machine to open the control screen.

### Four power buttons

| Mode | Speed multiplier | Energy multiplier |
|---|---:|---:|
| ECO | 1.55x time | 0.60x |
| STANDARD | 1.00x time | 1.00x |
| TURBO | 0.78x time | 1.45x |
| OVERDRIVE | 0.58x time | 2.10x |

The mode changes both mining time and FE consumption. Higher power profiles consume more energy to finish blocks sooner.

### Target material

The left and right arrows cycle the output target. The catalogue includes:

- Any Block (default)
- Stone, Deepslate, Cobbled Deepslate, and Coal Block
- Coal Ore and Deepslate Coal Ore
- Copper, Iron, Gold, Redstone, Lapis, Diamond, and Emerald ore variants
- Nether Quartz Ore, Nether Gold Ore, and Ancient Debris
- Third-party ores that use the common `c:ores`, `forge:ores`, or `neoforge:ores` block tags

**Output-filter behavior:** the drill clears every safe block in its bore path so it can continue forward. When a specific target is selected, only that block type produces drops; other blocks are treated as spoil. Select **Any Block** to collect all drops.

## Animation

The machine now has a low-poly metal housing and a rotating, stepped steel drill shaft. The client-side block-entity renderer spins the shaft while the machine is set to RUNNING. The copper, iron, diamond, and netherite variants use tier-specific housing textures.

## Using the machine

1. Place a drill machine. It faces in the direction you are facing when placing it.
2. Attach a Create: New Age Electrical Connector to one of its faces.
3. Connect the connector to your New Age electrical network with a wire.
4. Right-click the drill and choose a power profile and target material.
5. Press START / PAUSE to control drilling. RESET BORE returns the tunnel cursor to the first block.
6. Collect drops from the front/output face with a Create belt, funnel, or item collector.

Redstone pauses the machine. The bore is horizontal and limited to 64 blocks. The drill never force-loads chunks and stops before block entities or unbreakable blocks.

## Ore mining profiles

Block tags are used to recognize modded ores. Ore rarity is also estimated from registry names to assign an energy/time profile.

| Target group | Base mining time | Base draw |
|---|---:|---:|
| Stone | 8 ticks | 3 FE/t |
| Deepslate | 15 ticks | 7 FE/t |
| Ordinary block | 12 ticks | 5 FE/t |
| Common ore | 34 ticks | 20 FE/t |
| Uncommon ore | 58 ticks | 48 FE/t |
| Rare/high-value ore | 110 ticks | 112 FE/t |
| Unclassified tagged modded ore | 64 ticks | 56 FE/t |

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

- This is a stationary horizontal bore machine, not a moving Create contraption.
- The drill housing and shaft are first-pass low-poly geometry; dedicated custom pixel textures and a more elaborate bit model are still planned.
- The power connector is a separate New Age connector mounted to a machine face, not a built-in visual cable socket.
- Modded ore detection relies on common ore tags or registry-name heuristics.
- The output filter clears non-selected blocks as spoil; use Any Block to keep every drop.
- The latest JAR still needs in-game testing with the exact Create and Create: New Age versions in your modpack.
