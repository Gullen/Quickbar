
<div align="center">

<img src="docs/branding/quickbar-banner.png" alt="Quickbar - Calculate. Search. Craft." width="100%">

<br>

![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-62A34B)
![NeoForge](https://img.shields.io/badge/Loader-NeoForge-E58B38)
![Environment](https://img.shields.io/badge/Environment-Client--side-79CDB5)
![License](https://img.shields.io/badge/License-MIT-blue)

**Calculate. Search. Craft.**

A lightweight in-game calculator and recipe search overlay for Minecraft, inspired by Satisfactory's quick search functionality.

[Download](../../releases/latest) · [Features](#features) · [Compatibility](#compatibility) · [Report an Issue](../../issues)

</div>

---

## About

Quickbar brings a powerful calculator and item search directly into Minecraft through a compact, modern overlay.

Whether you're calculating factory production rates, working out how many resources you need for a build, or looking up a crafting recipe, Quickbar lets you do it without leaving your world.

Simply press **N** to get started.

## Features

### Instant Calculator

Perform calculations directly in-game with live results as you type.

- Arithmetic, brackets and nested expressions.
- Powers, square roots and mathematical functions.
- Decimal number support.
- Save and copy calculation results.
- Reuse your previous answer with `ans`.

<div align="center">
<img src="docs/media/quickbar-calculate.gif" alt="Quickbar live calculator" width="800">
</div>

Use `ans` to chain calculations together without retyping your previous result.

<div align="center">
<img src="docs/media/quickbar-ans.gif" alt="Using the previous calculation answer" width="800">
</div>

### Item and Recipe Search

Find items and blocks by name or identifier, with seamless integration into EMI and JEI.

- Search vanilla and modded items and blocks.
- View crafting and processing recipes.
- View item uses.
- Return directly to Quickbar when closing the recipe viewer.
- Automatically prioritises EMI when both recipe viewers are installed.

#### Vanilla Recipes

<div align="center">
<img src="docs/media/quickbar-recipe.gif" alt="Viewing a vanilla Minecraft recipe" width="800">
</div>

#### Modded Recipes

Quickbar isn't limited to vanilla Minecraft. Search for items, blocks and recipes from your installed content mods, including mods such as Create, Applied Energistics 2 and Storage Drawers.

<div align="center">
<img src="docs/media/quickbar-modded-recipe.gif" alt="Viewing a modded Minecraft recipe" width="800">
</div>

### Persistent History

Quickbar remembers your previous calculations and recently viewed recipes, even after restarting Minecraft.

- Separate calculation and recipe history tabs.
- Up to 50 entries per history.
- Three visible entries with mouse wheel scrolling.
- Click previous entries to reuse calculations or reopen recipes.
- Independent history clearing with confirmation.

#### Calculation History

<div align="center">
<img src="docs/media/quickbar-calculate-history.gif" alt="Browsing calculation history" width="800">
</div>

#### Recipe History

<div align="center">
<img src="docs/media/quickbar-recipe-history.gif" alt="Browsing recently viewed recipes" width="800">
</div>

### Designed to Stay Out of the Way

- Compact, translucent interface.
- Positioned between the crosshair and hotbar.
- Mouse interaction with no need to memorise additional shortcuts.
- Rebindable opening key.
- No fullscreen background blur.
- No additional blocks, items or gameplay mechanics.

## Installation

1. Install NeoForge for Minecraft 1.21.1.
2. Download the latest Quickbar JAR from the [Releases](../../releases) page.
3. Place the JAR in your Minecraft instance's `mods` folder.
4. Optionally install EMI or JEI to enable recipe viewing.
5. Launch Minecraft and press **N**.

When updating, remove the previous Quickbar JAR before installing the new version.

## Usage

| Action | Control |
| --- | --- |
| Open Quickbar | N (default) |
| Close Quickbar | Escape |
| Save calculation | Enter or Save button |
| Copy result | Copy button |
| View recipe | Click an item |
| View item uses | Uses button |
| Browse history | Mouse wheel |
| Reuse previous answer | Type `ans` |

The Quickbar opening key can be changed through Minecraft's Controls settings.

### Calculator Examples

| Expression | Result |
| --- | ---: |
| `64 * 9` | 576 |
| `(64 * 9) / 4` | 144 |
| `2^8` | 256 |
| `sqrt(144)` | 12 |
| `ceil(1000 / 64)` | 16 |
| `ans * 2` | Previous answer multiplied by 2 |

## Compatibility

### Supported Platforms

| Minecraft Version | Mod Loader | Status |
| --- | --- | --- |
| 1.21.1 | NeoForge | Supported |
| — | Fabric | Planned |
| — | Forge | Planned |

### Recipe Viewers

| Mod | Support |
| --- | --- |
| EMI | Supported |
| JEI | Supported |

EMI and JEI are optional dependencies. The calculator and item search functionality work without either recipe viewer installed.

### Modded Minecraft

Quickbar searches registered items and blocks from your installed mods, not just vanilla Minecraft.

Recipes and item uses are displayed through the installed recipe viewer, including supported modded crafting and processing recipes.

Quickbar does not require any specific content mods to be installed.

### Environment

Quickbar is a client-side mod. It does not add world content or require a dedicated server-side component.

Multiplayer compatibility has not yet been extensively tested.

## Roadmap

Potential future development includes:

- Fabric support.
- Forge support.
- Additional Minecraft version support.
- Shared multi-loader architecture.
- Automated builds and releases.
- Further calculator and search improvements.

## Building from Source

### Requirements

- Java Development Kit 21
- Git

Clone the repository and build using the included Gradle wrapper.

**Windows**

```powershell
.\gradlew.bat build
```

**Linux / macOS**

```bash
./gradlew build
```

The compiled JAR will be available in `build/libs/`.

## Feedback and Contributions

Bug reports, feature suggestions and contributions are welcome.

Please use the [Issues](../../issues) page to report problems or suggest improvements.

When reporting a bug, include your Minecraft version, mod loader version, Quickbar version and any relevant logs.

## Licence

Quickbar is licensed under the [MIT Licence](LICENSE).

---

<div align="center">

<img src="docs/branding/quickbar-icon.png" alt="Quickbar" width="64">

**Quickbar**

Calculate. Search. Craft.

</div>
