package dev.leivur.lightspot.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Picks the fewest spots for a light source that make the most dark tiles safe.
 *
 * <p>This is greedy set cover: every place a torch could stand lights a known set of dark tiles
 * (found by spreading light the way the game does, one level less per block, stopped by solid
 * blocks), then the spot that lights the most tiles that are still dark is taken, and repeated.
 * Greedy is not always the true minimum, but it is within a small factor of it and the spots
 * come out in a useful order: the first one is always the best single placement.
 */
public final class Planner {
	private Planner() {
	}

	/** One suggested spot, and the dark tiles it fixes that the spots before it did not. */
	public record Spot(int x, int y, int z, int gain, int[] covered) {
	}

	public record Result(int tiles, int dark, List<Spot> spots) {
		public static final Result EMPTY = new Result(0, 0, List.of());

		/** Dark tiles left once every suggested spot is lit. */
		public int darkAfter() {
			int fixed = 0;

			for (Spot spot : spots) {
				fixed += spot.gain();
			}

			return dark - fixed;
		}
	}

	/**
	 * @param emission light level of the source that will be placed (a torch is 14)
	 * @param maxSpots how many spots to suggest at most
	 * @param minGain a spot must light at least this many dark tiles to be worth suggesting
	 * @param px player position, used only to break ties in favour of the nearest spot
	 */
	public static Result plan(Snapshot s, int emission, int maxSpots, int minGain, int px, int py, int pz) {
		int n = s.size();
		int tiles = 0;
		int dark = 0;

		for (int i = 0; i < n; i++) {
			if (s.isTile(i)) {
				tiles++;

				if (s.blockLight(i) == 0) {
					dark++;
				}
			}
		}

		if (dark == 0 || emission < 1 || maxSpots < 1) {
			return new Result(tiles, dark, List.of());
		}

		Spread spread = new Spread(s, emission);
		List<Integer> candidates = new ArrayList<>();
		List<int[]> lit = new ArrayList<>();

		for (int i = 0; i < n; i++) {
			if (!s.isPlaceable(i)) {
				continue;
			}

			int[] reached = spread.darkReachedFrom(i);

			if (reached.length >= minGain) {
				candidates.add(i);
				lit.add(reached);
			}
		}

		boolean[] done = new boolean[n];
		List<Spot> spots = new ArrayList<>();

		for (int round = 0; round < maxSpots; round++) {
			int best = -1;
			int bestGain = 0;
			long bestDist = Long.MAX_VALUE;

			for (int c = 0; c < candidates.size(); c++) {
				int gain = 0;

				for (int t : lit.get(c)) {
					if (!done[t]) {
						gain++;
					}
				}

				if (gain < minGain) {
					continue;
				}

				int i = candidates.get(c);
				long dx = s.x(i) - px;
				long dy = s.y(i) - py;
				long dz = s.z(i) - pz;
				long dist = dx * dx + dy * dy + dz * dz;

				if (gain > bestGain || (gain == bestGain && dist < bestDist)) {
					best = c;
					bestGain = gain;
					bestDist = dist;
				}
			}

			if (best < 0) {
				break;
			}

			int[] fresh = new int[bestGain];
			int k = 0;

			for (int t : lit.get(best)) {
				if (!done[t]) {
					done[t] = true;
					fresh[k++] = t;
				}
			}

			int i = candidates.get(best);
			spots.add(new Spot(s.x(i), s.y(i), s.z(i), bestGain, fresh));
			candidates.remove(best);
			lit.remove(best);
		}

		return new Result(tiles, dark, List.copyOf(spots));
	}

	/** Spreads light from one cell. Scratch space is reused between calls. */
	private static final class Spread {
		private final Snapshot s;
		private final int emission;
		private final byte[] level;
		private final int[] touched;
		private int touchedCount;
		private final int[][] buckets = new int[16][];
		private final int[] counts = new int[16];

		Spread(Snapshot s, int emission) {
			this.s = s;
			this.emission = Math.min(emission, 15);
			this.level = new byte[s.size()];
			this.touched = new int[s.size()];

			for (int l = 0; l < buckets.length; l++) {
				buckets[l] = new int[64];
			}
		}

		/** Dark tiles that would end up with light level 1 or more, as snapshot indices. */
		int[] darkReachedFrom(int start) {
			touchedCount = 0;
			java.util.Arrays.fill(counts, 0);
			push(start, emission);
			int[] out = new int[16];
			int found = 0;

			for (int l = emission; l >= 1; l--) {
				for (int q = 0; q < counts[l]; q++) {
					int cell = buckets[l][q];

					if (level[cell] != l) {
						continue;
					}

					if (s.isDark(cell)) {
						if (found == out.length) {
							out = java.util.Arrays.copyOf(out, found * 2);
						}

						out[found++] = cell;
					}

					for (int dir = 0; dir < 6; dir++) {
						int next = s.neighbour(cell, dir);

						if (next < 0 || s.dampen(next) >= Snapshot.OPAQUE) {
							continue;
						}

						int nl = l - Math.max(1, s.dampen(next));

						if (nl >= 1 && nl > level[next]) {
							push(next, nl);
						}
					}
				}
			}

			for (int t = 0; t < touchedCount; t++) {
				level[touched[t]] = 0;
			}

			return java.util.Arrays.copyOf(out, found);
		}

		private void push(int cell, int l) {
			if (level[cell] == 0) {
				touched[touchedCount++] = cell;
			}

			level[cell] = (byte) l;

			if (counts[l] == buckets[l].length) {
				buckets[l] = java.util.Arrays.copyOf(buckets[l], counts[l] * 2);
			}

			buckets[l][counts[l]++] = cell;
		}
	}
}
