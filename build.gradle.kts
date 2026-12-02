import gg.meza.stonecraft.mod

plugins {
    id("gg.meza.stonecraft")
}

if (mod.isForge) {
    loom {
        forge {
            mixinConfig("vineclipper.mixins.json")
        }
    }
}

// Fabric API's 1.16.x branch has two release-artifact quirks that break Stonecraft's
// generic Fabric dependency wiring:
// 1. It never published a fabric-gametest-api-v1 module (Minecraft's GameTest framework
//    wasn't wrapped by Fabric API until the 1.17 line), so Stonecraft's unconditional
//    modApi dependency on that module is unresolvable.
// 2. Every 1.16.x fabric-api release's POM pins a stray transitive compile dependency on
//    net.fabricmc:fabric-loader:0.10.5+build.213 (an artifact of how that branch was last
//    published). Loom treats it as a mod dependency and puts it on the runtime classpath,
//    where it collides with our declared loader_version at launch
//    ("duplicate fabric loader classes found on classpath").
// Both must be excluded for 1.16.5-fabric to resolve/run at all.
if (mod.isFabric && stonecutter.current.version == "1.16.5") {
    configurations.named("modApi") {
        exclude(group = "net.fabricmc.fabric-api", module = "fabric-gametest-api-v1")
        exclude(group = "net.fabricmc", module = "fabric-loader")
    }
}

publishMods {
    changelog = providers.environmentVariable("CHANGELOG")
        .orElse("See https://github.com/123FLO321/vineclipper/blob/main/CHANGELOG.md")

    // Stonecraft 1.10.x set dryRun equal to DO_PUBLISH, inverting its own documented
    // contract ("DO_PUBLISH=true publishes"). 1.15.x fixed this; the explicit set is kept
    // so publishing never depends on the plugin version. This block runs after
    // Stonecraft's configuration, so the later set wins.
    dryRun = providers.environmentVariable("DO_PUBLISH")
        .getOrElse("false").toBoolean().not()

    // CurseForge rejects uploads without an environment declaration, and Stonecraft
    // doesn't set one. The mixin adds a blockstate property to VineBlock, so the mod
    // must be present on both sides.
    platforms.withType<me.modmuss50.mpp.platforms.curseforge.Curseforge>().configureEach {
        clientRequired = true
        serverRequired = true
    }
}
