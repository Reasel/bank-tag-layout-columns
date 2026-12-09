# Bank Tag Layout Columns

Companion plugin: install alongside the built-in **Bank Tags** and the **Bank Resizer** hub plugin.
When a Bank Tags layout is open and Bank Resizer has widened the bank, this re-places the layout's item
slots on the wider grid (detected from the bank width, up to 28) instead of the fixed 8 columns.
Nothing is forked; it only moves widgets Bank Tags already drew (widget index = layout position, so drag/save still work).

Config: **Columns** — `0` auto-detect (default), or force 8–28.
Layouts are a flat order, so they reflow when the column count changes.

Build: `./gradlew jar` / `./gradlew run` (or `nix-shell --run "./gradlew run"` on NixOS)
