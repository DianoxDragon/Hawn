package fr.dianox.hawn.modules.cosmetics;

import java.util.Locale;
import java.util.function.Consumer;

/**
 * Where the particles of an aura or of an arrival go around the player (since 1.8.1): a few points at each step, which
 * turn from one step to the next.
 */
enum Shape {
	BODY, RING, HELIX, HALO, ORBIT, CLOUD;

	static Shape of(String name) {
		try {
			return name == null ? BODY : valueOf(name.trim().toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			return BODY;
		}
	}

	/**
	 * @param step   grows by one at each call
	 * @param radius in blocks
	 * @param point  gets x, y and z from the feet of the player
	 */
	void at(int step, double radius, Consumer<double[]> point) {
		switch (this) {
			case RING:
				turn(4, step * 0.2, radius, 0.15, point);
				break;
			case HELIX:
				// From the feet to above the head in 25 steps
				turn(2, step * 0.3, radius, (step % 25) * 0.09, point);
				break;
			case HALO:
				turn(3, step * 0.35, radius, 2.15, point);
				break;
			case ORBIT:
				turn(1, step * 0.25, radius, 1.1 + Math.sin(step * 0.12) * 0.6, point);
				break;
			case CLOUD:
				point.accept(new double[] {0, 2.7, 0});
				break;
			default:
				point.accept(new double[] {0, 1, 0});
		}
	}

	private static void turn(int points, double angle, double radius, double y, Consumer<double[]> point) {
		for (int i = 0; i < points; i++) {
			double a = angle + i * 2 * Math.PI / points;
			point.accept(new double[] {Math.cos(a) * radius, y, Math.sin(a) * radius});
		}
	}
}
