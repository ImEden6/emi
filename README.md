# EMI

> **NeoForge 26.1.2 fork.** This tree builds a single NeoForge mod from `src/main`. See [PORT.md](PORT.md) for JDK 25, build/run commands, JEI version, in-game checks, and release steps. Upstream: [emilyploszaj/emi](https://github.com/emilyploszaj/emi).

EMI is a featureful and accessible item and recipe viewer for Minecraft.

![EMI Interface](https://user-images.githubusercontent.com/14813658/224562247-1588064e-39ef-475a-9108-d7a357af6939.png)

![Recipe Tree](https://user-images.githubusercontent.com/14813658/224562258-1a5ee67a-fd7f-489f-9eed-ae67c184ddac.png)

## Developers

This fork publishes **NeoForge 26.1.2** artifacts only. Full port notes: [PORT.md](PORT.md).

```gradle
repositories {
	maven {
		name = "TerraformersMC"
		url = "https://maven.terraformersmc.com/"
	}
}

dependencies {
	compileOnly "dev.emi:emi-neoforge:${emi_version}:api"
	runtimeOnly "dev.emi:emi-neoforge:${emi_version}"
}
```

Set `emi_version` to EMI’s version plus Minecraft (for example `1.1.24+26.1.2`).
