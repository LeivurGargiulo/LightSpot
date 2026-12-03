# LightSpot

![LightSpot](docs/thumbnail.png)

**Report issues to:** https://github.com/LeivurGargiulo/LightSpot/issues

A client-side light overlay for Minecraft 26.3 (Fabric, Java 25) that answers one question: where does the next torch go?

Hold a torch, lantern or any other light source and LightSpot shows:

- **Dark tiles**, the floor spots where hostile mobs can spawn (block light 0). Red spawn now, yellow only when the sky is dark.
- **Suggested spots**, the fewest places to put your light so the most dark tiles are covered, best first. Each is marked with a cyan beam and outline, and the tiles it fixes turn green.
- **Light level**, block and sky, where you stand, and the light of the item in your hand.

Nothing needs a game option or a command: the overlay turns on by itself when you pick up a light and off when you put it away.

## How the spots are chosen

For every place a light could stand, LightSpot spreads its light the way the game does (one level less per block, stopped by solid blocks) and records which dark tiles would reach level 1 or more. Then it takes the spot that lights the most dark tiles, marks those as done, and repeats. This is greedy set cover: it is not always the mathematical minimum, but the first spot is always the best single placement and the whole list is near minimal. The planning runs on a worker thread, so a large cave never drops a frame.

It uses the item's real light level, so soul torches (10) and lanterns (15) give different spots than torches (14).

## Use

- `G` cycles the mode: only while holding a light (default), always on, off.
- The settings are in Mod Menu (optional), or bind **Open settings** in Controls.
- Everything is also in `config/lightspot.json`: scan radius, how many spots, the smallest improvement worth suggesting, colours, and so on.

## Limits

- Overworld rules: it treats block light 0 as spawnable. Nether and End have their own spawn light limits and are not modelled.
- A light is placed on the floor tile. Wall torches are not suggested.
- Only the area around you is scanned (12 blocks by default), and unloaded chunks count as dark.

## Credits

The idea of a light overlay comes from [Lighty](https://codeberg.org/SchmarrnDevs/Lighty) (Apache-2.0), which was inspired by LightLevel and Light Overlay. No Lighty code is used here.

## Build

`./gradlew build` with JDK 25. Output is in `build/libs/`.
