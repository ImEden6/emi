## 1.1.24+26.1.2 — NeoForge port

### Port
* NeoForge **26.1.2** single-module build (`src/main`), JDK **25** toolchain
* Restored search syntax highlighting in `EmiSearchWidget` (`addFormatter`, token styling)
* Legacy `fabric/`, `forge/`, `neoforge/`, and `xplat/` trees moved to `archive/`
* See [PORT.md](PORT.md) for build, run, in-game verification, and release commands

### Tweaks
* Adjusted mixin notification logging to properly avoid printing when empty.

### Fixes
* Fix inconsistent crashes due to mixin order, typically on Fabric 1.19.2 or 1.20.1 #1171
* Fixed double applications of self-mutation mixins