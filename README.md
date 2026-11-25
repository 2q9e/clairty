# Clarity — Minecraft 1.21.11 port

This is the separate Minecraft 1.21.11 source/build tree. It uses Fabric Loom's remapping plugin, Mojang mappings, Fabric Loader 0.19.3, Fabric API 0.141.6+1.21.11, and Java 21 bytecode. The 26.1.2 build remains in the sibling `clarity-deob` directory.

Build the distributable JAR after the required Gradle, Minecraft, Fabric, and library artifacts have been cached:

```sh
./gradlew --offline clean remapJar
```

An offline build succeeds only after those dependencies are present in Gradle's cache. The runtime has no separate Clarity backend. Web GUI mode binds its optional local service to `127.0.0.1:7420`; the game still connects to the selected Minecraft server.
