package dev.leivur.lightspot.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PlannerTest {
	/** A flat room: stone floor at y = 0 (not a tile), air above it, tiles at y = 1, stone ceiling at y = 3. */
	private static Snapshot room(int size) {
		Snapshot s = new Snapshot(0, 0, 0, size, 4, size);

		for (int x = 0; x < size; x++) {
			for (int z = 0; z < size; z++) {
				s.set(x, 0, z, 15, 0, 0, 0);
				s.set(x, 1, z, 0, 0, 0, Snapshot.TILE | Snapshot.PLACEABLE);
				s.set(x, 2, z, 0, 0, 0, 0);
				s.set(x, 3, z, 15, 0, 0, 0);
			}
		}

		return s;
	}

	@Test
	void oneTorchInTheMiddleLightsASmallRoom() {
		Planner.Result r = Planner.plan(room(9), 14, 3, 1, 4, 1, 4);
		assertEquals(81, r.dark());
		assertEquals(1, r.spots().size());
		Planner.Spot spot = r.spots().get(0);
		assertEquals(4, spot.x(), "ties go to the spot nearest the player");
		assertEquals(4, spot.z());
		assertEquals(81, spot.gain());
		assertEquals(0, r.darkAfter());
	}

	@Test
	void aLongCorridorNeedsMoreThanOneTorchAndTheFirstSpotIsTheBest() {
		// A torch lights tiles up to 13 away, so 40 tiles in a row need 2 torches.
		Snapshot s = new Snapshot(0, 0, 0, 40, 4, 1);

		for (int x = 0; x < 40; x++) {
			s.set(x, 0, 0, 15, 0, 0, 0);
			s.set(x, 1, 0, 0, 0, 0, Snapshot.TILE | Snapshot.PLACEABLE);
			s.set(x, 2, 0, 0, 0, 0, 0);
			s.set(x, 3, 0, 15, 0, 0, 0);
		}

		Planner.Result r = Planner.plan(s, 14, 5, 1, 0, 1, 0);
		assertEquals(2, r.spots().size());
		assertEquals(0, r.darkAfter());
		assertTrue(r.spots().get(0).gain() >= r.spots().get(1).gain());
		
		// 27 tiles per torch at most: 13 each side plus its own.
		assertEquals(27, r.spots().get(0).gain());
	}

	@Test
	void lightDoesNotPassThroughWalls() {
		Snapshot s = room(9);

		for (int y = 1; y <= 2; y++) {
			for (int z = 0; z < 9; z++) {
				s.set(4, y, z, 15, 0, 0, 0);
			}
		}

		Planner.Result r = Planner.plan(s, 14, 5, 1, 0, 1, 0);
		// Each half needs its own torch.
		assertEquals(2, r.spots().size());
		assertEquals(0, r.darkAfter());
	}

	@Test
	void alreadyLitTilesAreNotCounted() {
		Snapshot s = room(5);
		s.set(2, 1, 2, 0, 14, 0, Snapshot.TILE | Snapshot.PLACEABLE);
		Planner.Result r = Planner.plan(s, 14, 3, 1, 0, 1, 0);
		// Light reaches the whole 5x5 floor from the torch already there.
		assertEquals(24, r.dark());
		assertEquals(0, Planner.plan(lit(), 14, 3, 1, 0, 1, 0).dark());
	}

	private static Snapshot lit() {
		Snapshot s = new Snapshot(0, 0, 0, 3, 4, 3);

		for (int x = 0; x < 3; x++) {
			for (int z = 0; z < 3; z++) {
				s.set(x, 0, z, 15, 0, 0, 0);
				s.set(x, 1, z, 0, 5, 0, Snapshot.TILE | Snapshot.PLACEABLE);
				s.set(x, 2, z, 0, 5, 0, 0);
				s.set(x, 3, z, 15, 0, 0, 0);
			}
		}

		return s;
	}

	@Test
	void minGainFiltersTinyImprovements() {
		Planner.Result r = Planner.plan(room(9), 14, 3, 100, 0, 1, 0);
		assertTrue(r.spots().isEmpty());
	}
}
