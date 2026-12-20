# Drills N' Bloom

A NeoForge addon for Minecraft 1.21.1, Create 6.0.x, and Create: New Age 1.2.0+.

This first implementation adds four handheld mining drills with tiered durability and mining speed. They use Minecraft pickaxe behavior, accept mining enchantments, and are crafted in progression using Create shafts and Create: New Age motors.

| Drill | Durability | Mining speed | Harvest tier |
|---|---:|---:|---|
| Copper | 220 | 5.5 | Stone |
| Iron | 550 | 8.0 | Iron |
| Diamond | 1,900 | 11.0 | Diamond |
| Netherite | 2,400 | 14.0 | Netherite |

## Requirements
- Minecraft 1.21.1
- Java 21
- NeoForge 21.1.268+
- Create 6.0.9 to below 6.1.0
- Create: New Age 1.2.0+

Install the required mods on both client and server.

## Build
With Java 21 and Gradle 8.14.5 installed, run `gradle build`. The JAR is created in `build/libs/`. GitHub Actions also builds the project on pushes and pull requests to `main` and uploads the JAR as a workflow artifact.

## Scope of this first version
The drills are handheld pickaxe-style mining tools. They do not yet consume stored FE or function as rotating blocks on a Create contraption. The current item models use vanilla pickaxe art as placeholders; dedicated drill textures are planned.
