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

## Modpacks

The `recipes` section in `config/victorianagefurniture.cfg` controls the
built-in recipes for each design. For example, set `B:armchair=false` and
restart to remove the Armchair recipes across all woods and colours. The
items, placed seats and recipes added by scripts remain available. All
four switches default to true. The separate `integrations` switches
control block registration, so keep those enabled for woods used in a save.

### CraftTweaker 3.0.26

CraftTweaker is optional. To change one recipe, put a `.zs` file in the
pack's `scripts` folder. This replaces only the white oak Armchair recipe.

```zenscript
import mods.victorianagefurniture.Seating;

val armchair = Seating.get("armchair", "oak", "white");
val chair = Seating.get("parlour", "oak", "white");
recipes.remove(armchair);
recipes.addShaped(armchair, [[<minecraft:planks:0>, chair, <minecraft:planks:0>]]);
```

Use the returned stacks with CraftTweaker's ordinary crafting methods.
`Seating.get(design, wood, colour)` includes Core's colour tag and item
metadata. `Seating.carpet(colour)` returns the matching vanilla carpet.
Red seats use item value 0 and red carpet uses 14. White uses the reverse.
Unknown names produce an error in `minetweaker.log`.

| Method | Returns |
| --- | --- |
| `Seating.styles()` | `parlour`, `stool_short`, `stool_tall`, `armchair` |
| `Seating.woods()` | Enabled wood IDs, including `big_oak` for dark oak |
| `Seating.colours()` | All 16 colour names, including `light_blue` and `light_gray` |

Use `for wood in Seating.woods() { print(wood); }` after the import to
list exact IDs in the log. Distribute the same scripts and config to both
sides. Use `/mt reload` to apply script edits. Removing the script and
reloading restores the previous recipes, including their JEI listings.
If Windows locks the file, comment out its contents and reload.

The [Armchair example](examples/crafttweaker/armchair.zs) works with
CraftTweaker, VAF and Core. The [IAF upgrade example](examples/crafttweaker/iaf-upgrades.zs)
replaces the oak Parlour Chair and both oak stool recipes in every colour.
It requires Iron Age Furniture's oak Classic Chair and both oak stools.
Each takes one carpet to upholster. Neither script is installed automatically.

CraftTweaker 3.0.26 can log `JEI is already defined in that package` during
client startup. Check `minetweaker.log` for script errors and use **R** on
the seat in JEI to verify the result after joining a world.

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
Compilation uses the verified CraftTweaker 3.0.26 API from Curse Maven
(project 239197, file 2433444). Use `-PcraftTweakerJar=<path>` for a local
copy of that file. The distributed VAF JAR requires only Core.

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
| VAF, Core and CraftTweaker | `runClientWithCraftTweaker` | `runServerWithCraftTweaker` | `run/crafttweaker/core/<side>` |
| VAF, Core, IAF and CraftTweaker | `runClientWithIAFAndCraftTweaker` | `runServerWithIAFAndCraftTweaker` | `run/crafttweaker/with-iaf/<side>` |

All clients include Just Enough Items (JEI) 3.14.7.420. In your inventory,
search for `@victorianagefurniture` and hover over a seat. Press **R** for
its recipe or **U** over a carpet to see its uses. Gradle verifies and maps
JEI for development. Leave JEI out of the launch directories' `mods` folders.
Servers and the distributed mod have no JEI dependency.

The IAF launches appear when the IAF 0.5.0.110021 development JAR exists
under `../../IAF110/IronAgeFurniture/build/libs-dev`. Build IAF with its
`jar` task or give VAF the path with `-PiafDeobfJar=<path>`. Regenerate
the launches after changing that JAR. Add `-PwithIaf` to `prepareEclipse`
to fail if the JAR is missing. The profiles load their dependencies from
the classpath. Leave the runtime JARs out of the development mods folders.

The equivalent Gradle commands are `runClient` and `runServer`. Append
`-PwithIaf`, `-PwithCraftTweaker` or both. Put test scripts in the selected
run directory's `scripts` folder. A new server directory uses Minecraft's
usual first-run EULA process. The startup log reports whether IAF was loaded.
