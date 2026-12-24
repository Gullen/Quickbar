# Quickbar 1.0.1 — Minecraft 1.21.1 / NeoForge

Quickbar is an original, client-side, non-pausing calculator and item recipe launcher inspired by the convenience of in-game quick search. The world remains visible, the mouse is released, and normal movement/interaction controls are unavailable while the overlay has focus.

## What changed in 1.0.1

* The overlay is now capped at 272 GUI pixels (previously 360). Its inner panel has 78% opacity; the border is drawn separately, so the world is visible through the panel.
* The three recent calculations read chronologically, with the newest closest to the input field. Existing saved history and the meaning of `ans` are unchanged.
* History clicking still recalls the calculation corresponding to its visual row.

## Install the compiled mod
In Prism Launcher, right-click a **Minecraft 1.21.1 / NeoForge** instance, choose **Edit → Mods → Add file**, and choose the Quickbar JAR. If upgrading, close Minecraft and remove the older Quickbar JAR before adding the new one. Keep the config folder to retain history. Use a copied instance or a disposable test world for the initial smoke test. Java 21 is required. Do not add the source ZIP as a mod.
EMI and JEI are optional. EMI gets priority if both are installed. Without either, calculations and item search still work, but clicking an item explains that a recipe viewer is required.

## Use
* Press **N** in the world. Rebind it under Options → Controls → Key Binds → Quickbar → Open Quickbar if it conflicts.
* Type a calculation to see its live result. **Enter** saves it and closes; click **Save** (or Shift+Enter) to save and stay open. Click **Copy** to copy the answer.
* The most recent three calculations appear on opening, oldest at the top and newest closest to the input; click one to recall it. Up/Down browse up to 50 recent entries. History is shared across worlds within the instance, stored locally in `config/quickbar-history.json`. Type `ans` to refer to the last saved result.
* Type an item name or registry ID, e.g. `andesite alloy`, `create:large_cogwheel` or `ae2:controller`. Click its result to open recipes, or click **Uses** to see recipes consuming that item. Scroll or use arrow keys for more results; Enter opens recipes, Shift+Enter opens uses.
* Press Escape or click × to close. Minecraft does not pause; your surroundings can remain active.
* Prefix an ambiguous item query with `?`, e.g. `?2x item`; prefix math with `=` if needed. Search covers registered item variants/default stacks, not every NBT/component variant, fluid or block without an item form.

## Calculator examples

| Input | Expected |
|---|---|
| `(64*9)/3` | 192 |
| `(32+16)*4` | 192 |
| `2^3^2` | 512 |
| `1.5e3+2` | 1502 |
| `ceil(1000/64)` | 16 |
| `sqrt(144)` | 12 |
| `max(40,64,16)` | 64 |
| `ans/16` | Previous result divided by 16 |
| `10%3` | 1 (remainder, not percentage) |

Supports +, -, *, /, %, ^, parentheses (including implicit multiplication before a parenthesis), decimals, scientific notation, negative numbers, pi, e, ans, sqrt, abs, ceil, floor, round, min and max. Calculations use BigDecimal at 24 significant digits; non-integer powers use double arithmetic. Oversized values are rejected.

## Build from source (Windows)

Install a **Java 21 JDK** (not only a JRE); open PowerShell in the extracted project directory:
```powershell
java -version
javac -version
.\gradlew.bat clean build
```
The first build downloads Gradle, NeoForge, Minecraft development artifacts and API dependencies. The resulting mod is `build/libs/quickbar-neoforge-1.21.1-1.0.1.jar`.
On Linux/macOS use `./gradlew clean build`.

The build targets NeoForge 21.1.268 and uses optional compile-only EMI 1.1.24+1.21.1 and JEI 19.76.1.484 API artifacts. Dependencies are not bundled into the Quickbar JAR. To build/test against a specific 21.1.x loader, adjust the NeoForge version in build.gradle.

## Verification checklist
1. Open a disposable singleplayer world, press N, verify the lower-centre overlay, unlocked mouse and no movement.
2. Type `(64*9)/3`: the preview is 192. Click Save, close and reopen; 192 should appear. Relaunch Minecraft and verify persistence.
3. Type `andesite alloy` with Create installed, click its entry and verify EMI opens the correct recipes; click Uses for the relevant ingredient recipes.
4. Repeat with JEI only, and without either viewer to confirm optional compatibility.
5. Test GUI scale, window resizing, key rebinding, Escape and normal gameplay after closing.
6. Test invalid expressions, e.g. `1/0` or `(3+4`. The screen should report an error and not save the invalid result.

Numeric AE2-style queries such as `64k storage cell` and `256k` are treated as item searches automatically.

## Build verification (release 1.0.1)
* Updated screen and layout classes compiled against the Minecraft 1.21.1 / NeoForge 21.1.268 development JAR using Java 21. The remaining classes are identical to the compiled 1.0.0 release.
* All 35 calculator checks and 16 new layout checks passed, including order and mouse row mapping.
* The revised appearance has not yet been visually verified in a running game.

## Previous build verification (release 1.0.0)
* Gradle 8.14.3 build completed successfully using Java 21 and NeoForge 21.1.268 development artifacts.
* All 35 dependency-free calculator checks passed through the Gradle build, including numeric item query detection.
* The optional integration methods compiled against the official EMI and JEI API artifacts. JEI's legacy getRecipesGui method is retained for backwards compatibility within the 19.x series.
* In-game graphics, GUI scaling, movement, actual recipe viewer opening and compatibility with a complete modpack have not yet been tested in a running Minecraft client. Follow the smoke-test checklist before using a production world.
