# Victorian Age Furniture

Victorian Age Furniture is a Minecraft Forge 1.10.2 project built on
[Sky's Furniture Core](https://github.com/MinecraftModDevelopmentMods/SkysFurnitureCore/tree/master-1.10).

## Phase 1 seating

The Victorian Parlour Chair has a carved balloon back. The Victorian Armchair
has a broad upholstered back, a panelled wooden reverse and two padded arms.
The Victorian Short Stool and Victorian Tall Stool share a tufted seat with
brass trim. The tall stool also has a footrest.

Each design comes in 16 upholstery colours per wood. Search for **Victorian**
in Creative. Red is the default and keeps the wood-only name. Other colours
appear before the wood name.

### Crafting

Use a crafting table with matching planks (`P`), one carpet in your chosen
colour (`C`) and wooden sticks (`S`). Leave the dots empty. The same recipes
work with or without Iron Age Furniture.

| Design | Top row | Middle row | Bottom row |
| --- | :---: | :---: | :---: |
| Parlour Chair | `P..` | `PCP` | `S.S` |
| Short Stool | `...` | `PCP` | `S.S` |
| Tall Stool | `PCP` | `S.S` | `S.S` |
| Armchair | `PPP` | `PCP` | `S.S` |

The Parlour Chair recipe can be mirrored. The Short Stool fits in either
pair of adjacent rows.

Right-click to sit and sneak to get up. A comparator reads strength 1 while
the seat is occupied. Mining or picking a seat preserves its wood and
upholstery. Parlour Chairs from the original single-colour build remain red.

Oak, spruce, birch, jungle, acacia and dark oak are always available.
Installing Biomes O' Plenty adds 16 woods, Natura adds 13, Forestry adds 29
and Immersive Engineering adds treated wood. All three treated plank styles
work for each design. Each integration can be disabled in
`config/victorianagefurniture.cfg`. Keep the settings in sync on both sides.

## Building

Use the Gradle 9.6.1 wrapper with JDK 17 for Gradle and Temurin 8 for
compilation and Minecraft. The target is Forge 12.18.3.2511 with stable
29 mappings. From the project root on Windows, run

```powershell
.\gradlew.bat build
```

The remapped runtime JAR is in `build/libs`. Install it alongside
[Sky's Furniture Core 0.1.0.110021](https://www.curseforge.com/minecraft/mc-mods/skysfurniturecore/files/10394577)
on both sides. Iron Age Furniture (IAF) is optional. The `-deobf.jar` under
`build/libs-dev` is for development only.

Clean checkouts resolve Core from MMD Maven and verify both JAR hashes.
With a sibling checkout at `../../SkysFurnitureCore110/SkysFurnitureCore`,
Gradle builds Core from source. Add
`-PfurnitureCoreMavenUrl=https://maven.moddev.zone/releases` to select the
published artifacts instead. Eclipse attaches the matching Core sources.

The wood names, plank inputs and textures live in
[`woods.json`](src/main/resources/assets/victorianagefurniture/woods.json).
Gradle's `generateChairAssets` task uses this catalogue to generate blockstates,
wood models and English names during builds and Eclipse synchronisation.
Core's upholstery loader selects the colour for placed and inventory models.
VAF's velvet model loader maps that choice to the plain and tufted fabric
textures, leaving the wood and brass unchanged.
Edit the [model templates](src/main/resources/assets/victorianagefurniture/models/block)
and keep their dimensions aligned with the corresponding Core seat definitions
in [the seating classes](src/main/java/zone/moddev/mc/victorianagefurniture).
The four styles use one block ID per wood and style. Core stores the colour
on the item and tile, keeping block metadata available for facing.

## Eclipse

Use an Eclipse workspace containing the `VictorianAgeFurniture` project.
Configure JavaSE-1.8 to use Temurin 8 and import the project with Buildship
as an existing Gradle project. To generate or refresh the launch files, run

```powershell
.\gradlew.bat prepareEclipse verifyEclipseProductionClasspath
```

Refresh the project in Eclipse after running this command. The launches use
the project's live `bin/main` output. Each combination has separate client
and server directories, including its own saves and configuration.

| Loaded mods | Eclipse client | Eclipse server | Run directory |
| --- | --- | --- | --- |
| VAF and Core | `runClient` | `runServer` | `run/core/<side>` |
| VAF, Core and IAF | `runClientWithIAF` | `runServerWithIAF` | `run/with-iaf/<side>` |

Both clients include Just Enough Items (JEI) 3.14.7.420. In your inventory,
search for `@victorianagefurniture` and hover over a seat. Press **R** for
its recipe or **U** over a carpet to see its uses. Gradle verifies and maps
JEI for development. Leave JEI out of the launch directories' `mods` folders.
Servers and the distributed mod have no JEI dependency.

The second pair appears when the IAF 0.5.0.110021 development JAR exists
under `../../IAF110/IronAgeFurniture/build/libs-dev`. Build IAF with its
`jar` task or give VAF the path with `-PiafDeobfJar=<path>`. Regenerate
the launches after changing that JAR. Add `-PwithIaf` to `prepareEclipse`
to fail if the JAR is missing. Both dependencies load from the development
classpath, so leave their runtime JARs out of the development mods folders.

The equivalent Gradle commands are `runClient` and `runServer`. Append
`-PwithIaf` for the combined profile. A new server directory uses Minecraft's
usual first-run EULA process. The startup log reports whether IAF was loaded.
