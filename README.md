# Cracked Armor (Fabric 1.21.11, client-side)

Worn armor shows cracks as durability drops:

| Durability left | Look |
|---|---|
| above 70% | normal |
| 70% or less | a few cracks |
| 45% or less | many more cracks |
| 20% or less | almost shattered |

Works on any armor with a humanoid equipment model (vanilla and most modded), keeps trims, dyes and glint.
Client-only: works on any server, nothing needs installing server-side. Fabric API not required.

## Build
1. JDK 21 installed.
2. In this folder run `gradle wrapper` once (needs Gradle installed), or copy `gradlew`, `gradlew.bat` and `gradle/`
   from a fresh template made at https://fabricmc.net/develop (pick 1.21.11).
3. `./gradlew build` -> jar in `build/libs/crackedarmor-1.0.0.jar`. Drop it in `.minecraft/mods`.
   (Ignore the `-sources` jar.)

If Gradle says a version doesn't exist, change `loom_version`, `loader_version` or `yarn_mappings` in `gradle.properties`
to what the fabricmc.net/develop generator shows for 1.21.11.

## Tweaking
- Thresholds: `CrackStages.java` (`STAGE_1_AT` etc.)
- Crack look: edit `tools/gen_cracks.py` and run `python3 tools/gen_cracks.py` (needs Pillow), or paint the six
  PNGs in `assets/crackedarmor/textures/armor/` by hand. They are 64x32 and use the vanilla armor UV layout,
  so you can open a vanilla armor texture next to them as a guide.
  `humanoid_*` = helmet/chestplate/boots layer, `humanoid_leggings_*` = leggings layer.
