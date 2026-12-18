# Victorian Age Furniture

Victorian Age Furniture is a Minecraft Forge 1.10.2 project built on
[Sky's Furniture Core](https://github.com/MinecraftModDevelopmentMods/SkysFurnitureCore/tree/master-1.10).

The `master-1.10` branch currently provides a working Forge entry point and
development environment. It does not add any furniture yet.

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

The second pair appears when the IAF 0.5.0.110021 development JAR exists
under `../../IAF110/IronAgeFurniture/build/libs-dev`. Build IAF with its
`jar` task or give VAF the path with `-PiafDeobfJar=<path>`. Regenerate
the launches after changing that JAR. Add `-PwithIaf` to `prepareEclipse`
to fail if the JAR is missing. Both dependencies load from the development
classpath, so leave their runtime JARs out of the development mods folders.

The equivalent Gradle commands are `runClient` and `runServer`. Append
`-PwithIaf` for the combined profile. A new server directory uses Minecraft's
usual first-run EULA process. The startup log reports whether IAF was loaded.
