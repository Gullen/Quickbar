# Quickbar 1.0.4 — Minecraft 1.21.1 / NeoForge

Quickbar is an original, client-side, non-pausing calculator and item recipe launcher inspired by the convenience of in-game quick search. The world remains visible, the mouse is released, and normal movement/interaction controls are unavailable while the overlay has focus.

## What changed in 1.0.4

* Added the Workbench icon to the mod JAR and registered it in NeoForge metadata as the mod logo.
* No code or gameplay changes from 1.0.3. All compiled classes are identical to the previous release.
* The matching Workbench banner is a separate publication asset for the Modrinth description.

Packaging verification: the root logo PNG is present and referenced by the mod metadata. The archive was checked for integrity and all unchanged entries were compared against 1.0.3. The logo has not been tested in a running Minecraft client.

## What changed in 1.0.3

* When Escape closes a recipe or uses viewer opened by Quickbar, it returns to the original Quickbar screen instead of the temporary inventory.
* Search text, matching item selection and scroll position are retained on return. Press Escape again to return to gameplay.
* The redirect only applies to the exact inventory screen created for that Quickbar lookup. Recipe screens opened normally from an inventory, non-Escape recipe transfers, and unrelated screens retain their original behaviour.
* The viewer's own close and history logic still runs; the NeoForge screen-opening event substitutes the destination. Both EMI and JEI bridges register their actual parent screen.

## What changed in 1.0.2

* The blank search bar shows one compact history panel with Calculations and Recipes tabs. At most three entries appear at a time, oldest-to-newest in the visible window.
* Scroll up for older entries or down for newer entries. Each history is capped at 50, and successful recipe/uses lookups move that unique item to the newest position.
* Click a recipe-history item to reopen its recipe or click Uses to reopen its uses. Items from removed mods remain identifiable but cannot be opened until the mod is installed again.
* Click Clear, then Sure?, to clear only the selected tab. Calculation clear resets `ans`; recipe clear does not affect calculations.
* Both histories persist locally per instance. Existing `config/quickbar-history.json` is unchanged in format; recipe history uses `config/quickbar-recipe-history.json`.
* Quickbar starts on Calculations after launching Minecraft. In the same session it remembers your active history tab, switching to Recipes after a successful lookup and Calculations after saving a calculation.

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
* While the search bar is empty, switch between Calculations and Recipes. The three latest entries are shown in chronological order; scroll to browse older ones. Click a calculation to recall it. Up/Down also recall calculations from the Calculations tab. Click Clear and then Sure? to clear just the active history. Type `ans` to refer to the last saved result.
* Type an item name or registry ID, e.g. `andesite alloy`, `create:large_cogwheel` or `ae2:controller`. Click its result to open recipes, or click **Uses** to see recipes consuming that item. Successfully opened items are saved in Recipes history. Escape from the viewer returns to Quickbar; another Escape returns to gameplay. Scroll or use arrow keys for more results; Enter opens recipes, Shift+Enter opens uses.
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
The first build downloads Gradle, NeoForge, Minecraft development artifacts and API dependencies. The resulting mod is `build/libs/quickbar-neoforge-1.21.1-1.0.4.jar`.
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

## Build verification (release 1.0.3)
* Updated key binding/event registration, screen, EMI/JEI bridges and return routing compiled against the Minecraft 1.21.1 / NeoForge 21.1.268 development JAR and the explicit EMI/JEI API artifacts using Java 21; unchanged classes were carried forward from 1.0.2.
* 35 calculator checks, 35 layout checks, 44 history storage checks and 38 routing checks passed. Routing tests include exact identity, one-shot return, related recipe pages, ordinary inventory recipes, non-Escape transfers, temporary JEI refreshes and stale-state cleanup.
* The routing was not tested inside a running Minecraft client in this environment.

### Additional in-game checks for 1.0.3
1. Search for an item, scroll the results, open its recipe, then press Esc. Verify Quickbar returns with the same query and selection; Esc again should close Quickbar.
2. Repeat from recipe history and the Uses button. Navigate to another recipe within the viewer before pressing Esc.
3. Open the inventory normally, view a recipe using EMI/JEI, then Esc; it should still return to the inventory.
4. Repeat with JEI only and EMI only, including any recipe transfer or resize action, and verify that no ordinary inventory navigation is redirected.

## Previous build verification (release 1.0.2)
* Revised screen, layout and history classes compiled against the Minecraft 1.21.1 / NeoForge 21.1.268 development JAR using Java 21; unchanged calculator, search, key binding and recipe integration classes were carried forward from the previous release.
* 35 calculator checks, 35 layout checks and 44 history storage checks passed, including legacy JSON, persistent clearing, bounds, deduplication, independent stores, and failure handling.
* The new history tabs and recipe tracking have not yet been smoke-tested in a running Minecraft client.

### Additional in-game checks for 1.0.2
1. Save four or more calculations, confirm that only three are visible, scroll both directions, and click a scrolled row to recall it.
2. Open an EMI/JEI recipe and return to the world. Press N, verify its icon/name in Recipes, and click to reopen it. Repeat to check deduplication; cancel/no-match lookups should not add history.
3. Clear one tab (two clicks), verify the other tab stays unchanged, and restart Minecraft to verify both lists persist correctly.

## Previous build verification (release 1.0.1)
* Updated screen and layout classes compiled against the Minecraft 1.21.1 / NeoForge 21.1.268 development JAR using Java 21. The remaining classes are identical to the compiled 1.0.0 release.
* All 35 calculator checks and 16 new layout checks passed, including order and mouse row mapping.
* The revised appearance has not yet been visually verified in a running game.

## Previous build verification (release 1.0.0)
* Gradle 8.14.3 build completed successfully using Java 21 and NeoForge 21.1.268 development artifacts.
* All 35 dependency-free calculator checks passed through the Gradle build, including numeric item query detection.
* The optional integration methods compiled against the official EMI and JEI API artifacts. JEI's legacy getRecipesGui method is retained for backwards compatibility within the 19.x series.
* In-game graphics, GUI scaling, movement, actual recipe viewer opening and compatibility with a complete modpack have not yet been tested in a running Minecraft client. Follow the smoke-test checklist before using a production world.
