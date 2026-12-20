# Drills N' Bloom

A Minecraft **1.21.1 NeoForge** addon for **Create 6.0.x** and **Create: New Age 1.2.0+**.

Drills N' Bloom adds four placeable, electrically powered bore-drill machines. Each machine faces horizontally and drills a straight tunnel in front of itself. The bore is limited to 64 blocks. Mined drops are delivered at the machine's front/output face, where Create belts, funnels, or item collectors can pick them up.

## Drill machine progression

| Machine | FE buffer | Max input | Time multiplier | Power multiplier |
|---|---:|---:|---:|---:|
| Copper | 32,000 FE | 512 FE/t | 1.45x | 0.70x |
| Iron | 64,000 FE | 768 FE/t | 1.10x | 0.95x |
| Diamond | 128,000 FE | 1,024 FE/t | 0.80x | 1.30x |
| Netherite | 256,000 FE | 1,024 FE/t | 0.60x | 1.80x |

Higher-tier machines finish a block faster, but draw more power per tick. The power buffer is saved when the world is closed.

## Ore rarity and power draw

The base mining profile is selected from common ore tags (c:ores, forge:ores, neoforge:ores) and block registry names. This allows many modded ores to be recognized without a hardcoded list of every mod.

| Target | Base mining time | Base power draw |
|---|---:|---:|
| Ordinary block | 12 ticks | 5 FE/t |
| Common ore | 34 ticks | 20 FE/t |
| Uncommon ore | 58 ticks | 48 FE/t |
| Rare/high-value ore | 110 ticks | 112 FE/t |
| Unclassified third-party ore | 64 ticks | 56 FE/t |

Rare groups include diamond, emerald, ancient debris, uranium, iridium, platinum, tungsten, thorium and similar registry names. Modded ores that use common ore tags are detected; unusual modded names that do not use common tags may need a tag or rarity rule added.

## Using a drill

1. Craft and place a drill machine. Its front points in the direction you were facing when placing it.
2. Attach a **Create: New Age Electrical Connector** to any face of the machine.
3. Connect that connector to your New Age electrical network using a wire.
4. Power the network. The machine stores incoming FE and begins boring when it has enough energy.
5. Put a belt, funnel, or item collector at the front/output area to collect the drops.

Right-click the machine with an empty hand to pause or resume it. Shift-right-click resets the bore to its starting depth. A redstone signal pauses the machine.

The drill advances through the blocks directly in front of it, returning drops to the surface/output face. It does not force-load chunks. It stops at protected block entities (for example chests or machines), unbreakable blocks, or the 64-block bore limit. It is a horizontal fixed machine in this version, not a moving Create contraption.

## Create: New Age power connection

The machine exposes a NeoForge energy-storage capability. Mounting a New Age Electrical Connector directly onto the drill's block face lets the New Age wire network supply that buffer. New Age connectors are face-mounted network nodes; the connector is a separate block/item attached to the machine, not a built-in GUI socket.

## Requirements

- Minecraft Java Edition 1.21.1
- Java 21
- NeoForge 21.1.268 or newer in the 21.1 line
- Create 6.0.9 up to (but not including) 6.1.0
- Create: New Age 1.2.0 or newer for Minecraft 1.21.1

Install the required mods on both the client and server.

## Build

With Java 21 and Gradle 8.14.5 installed, run gradle build. The JAR is created in build/libs/. GitHub Actions builds the project on pushes and pull requests to main, then uploads the JAR as a workflow artifact.

## Current art and scope

The machine models are first-pass placeholders using tier-colored vanilla block textures and an observer face for the drill head. Dedicated drill geometry, animations, a status screen, configurable bore depth, and mobile contraption support are future improvements.
