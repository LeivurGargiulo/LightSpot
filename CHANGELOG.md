# Changelog

## Unreleased
- Light level grid: floor tiles are coloured by block light (red 0, yellow 1-3, green 4+), like MiniHUD. Settings: `showGrid`, `gridRadius`, `lowColor`.
- The suggestion now follows the by-hand method: one spot, `insideDepth` (4) tiles past the first dark tile. Replaces the greedy cover and the `maxSpots` / `minGain` settings.
- The overlay now draws through the game's own render queue with vanilla render types, so it shows with shader packs (Iris). "See through terrain" still uses its own pipelines and is ignored while a shader pack is running.

## 0.1.0
- Light overlay that turns on when you hold a light source: dark spawnable tiles, suggested torch spots, light level at your feet.
- Planner for the spots, using the held item's real light level, run off the game thread.
- `G` cycles the mode, settings screen, `config/lightspot.json`.
