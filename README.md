# Zylrex Client

Premium **client-side** Fabric mod for Minecraft **1.21.11**.

Handcrafted UI, original design language, modules, HUDs and deep launcher integration.  
No unfair advantages. VulkanMod-compatible (DrawContext / GuiGraphics only).

## Requirements

- Minecraft 1.21.11
- Fabric Loader ≥ 0.18.0
- Fabric API
- Java 21

## Building

```bash
./gradlew build
```

The jar will be in `build/libs/`.

## Development

```bash
./gradlew runClient
```

## Architecture

- `core` – event bus, module registry, services
- `modules` – one class per feature
- `hud` – HUD elements + editor
- `ui` – design system + widgets + screens
- `config` – versioned JSON with atomic saves
- `accounts` – launcher account & skin handling (tokens never logged)
- `mixin` – minimal, coexistence-friendly mixins

## License

MIT – see [LICENSE](LICENSE)
