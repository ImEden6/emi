# EMI NeoForge 26.1.2 port

This repository is a **NeoForge 26.1.2-only** public fork of [EMI](https://github.com/emilyploszaj/emi) by Emily Ploszaj. Upstream multi-loader sources are archived under `archive/`.

## Requirements

- **JDK 25** (Gradle Java toolchain; do not set `org.gradle.java.home` in committed `gradle.properties`)
- **NeoForge** `26.1.2.70-beta` (see `gradle.properties`)
- **Minecraft** `26.1.2`
- **JEI** (optional runtime): `29.6.2.31` (`jei_version` in `gradle.properties`)

## Build

```bash
./gradlew build
```

Artifacts are written to `build/libs/` (main mod JAR, `-api`, `-sources`).

### Source Patches

> [!IMPORTANT]
> **Do not delete the `patches/` directory or its contents.**
> 
> This project relies on source patches to inject custom hooks directly into the decompiled Minecraft source classes during workspace setup:
> * **`patches/net/minecraft/client/gui/components/EditBox.java.patch`**: Adds `setFilter` and `getTextShadow` to `EditBox`.
> * **Why it is required**: This is strictly required for compilation since `src/main/java/dev/emi/emi/screen/widget/config/IntEdit.java` calls `setFilter()`.

## Run client

```bash
./gradlew runClient
```

## Dependency snippet (mod developers)

```gradle
repositories {
    maven { url = 'https://maven.terraformersmc.com/' }
}

dependencies {
    compileOnly "dev.emi:emi-neoforge:${emi_version}:api"
    runtimeOnly "dev.emi:emi-neoforge:${emi_version}"
}
```

Set `emi_version` to this fork’s release (for example `1.1.24+26.1.2`).

## In-game verification (manual)

CI and local builds cannot exercise the GUI here. After installing the mod JAR, verify:

- [ ] EMI overlay opens and search accepts input
- [ ] Search syntax highlighting: `@` mod, `#` tag, `$` tooltip, `/regex/`, negation `-`
- [ ] Recipe categories and recipe fill / craft helpers
- [ ] Bill of Materials (BoM) tree and costs
- [ ] Config screen and keybinds

## Known port TODOs (source)

- `TreeCost.java` — partial chanced remainders
- `BoMScreen.java` — ingredient width when higher
- `VanillaPlugin.java` — damageable / max damage check vs older `isDamageable`

## GitHub release (manual)

If `gh` is authenticated:

```bash
git checkout -b 26.1.2-neoforge   # or: git branch 26.1.2-neoforge
git push -u origin 26.1.2-neoforge

gh release create "1.1.24+26.1.2" build/libs/emi-*.jar \
  --title "EMI 1.1.24 for NeoForge 26.1.2" \
  --notes "NeoForge 26.1.2 port. See PORT.md for build and test notes."
```

Adjust the tag and JAR glob to match `build/libs/` after `./gradlew build`.
