package com.multiwaypoints.client;

import com.multiwaypoints.PingType;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Minecraft-style 8x8 pixel icons drawn with plain rectangles, so no texture files are needed
 * (and nothing depends on the texture-drawing API, which changes between versions).
 * The order must match {@link PingType}.
 *
 * Performance: every icon is merged once into a handful of rectangles, so drawing one costs
 * about 2 x (number of rectangles) fill calls instead of one call per pixel and outline pass.
 */
public final class Icons {
	private static final String[][] BITS = {
		// ENEMY - cross
		{ "X......X", ".X....X.", "..X..X..", "...XX...", "...XX...", "..X..X..", ".X....X.", "X......X" },
		// HELP - exclamation mark
		{ "...XX...", "...XX...", "...XX...", "...XX...", "...XX...", "........", "...XX...", "...XX..." },
		// BOX - crate
		{ "XXXXXXXX", "XX....XX", "X.X..X.X", "X..XX..X", "X..XX..X", "X.X..X.X", "XX....XX", "XXXXXXXX" },
		// LOOT - gem
		{ "..XXXX..", ".X.XX.X.", "XXXXXXXX", ".XXXXXX.", "..XXXX..", "...XX...", "....X...", "........" },
		// GO - arrow down
		{ "...XX...", "...XX...", "...XX...", "XXXXXXXX", ".XXXXXX.", "..XXXX..", "...XX...", "........" },
		// DANGER - warning triangle
		{ "...XX...", "...XX...", "..XXXX..", "..X..X..", ".X.XX.X.", ".X.XX.X.", "XXXXXXXX", "........" },
		// WAIT - hourglass
		{ "XXXXXXXX", ".XXXXXX.", "..XXXX..", "...XX...", "...XX...", "..X..X..", ".X.XX.X.", "XXXXXXXX" },
	};

	/** Per icon: rectangles {x0, y0, x1, y1} in icon pixels (end exclusive). */
	private static final int[][][] RECTS = new int[BITS.length][][];

	static {
		for (int i = 0; i < BITS.length; i++) {
			RECTS[i] = merge(BITS[i]);
		}
	}

	private Icons() {
	}

	private static int[][] merge(String[] rows) {
		int h = rows.length;
		int w = rows[0].length();
		boolean[][] used = new boolean[h][w];
		List<int[]> out = new ArrayList<>();
		for (int r = 0; r < h; r++) {
			for (int c = 0; c < w; c++) {
				if (rows[r].charAt(c) != 'X' || used[r][c]) {
					continue;
				}
				int c1 = c;
				while (c1 + 1 < w && rows[r].charAt(c1 + 1) == 'X' && !used[r][c1 + 1]) {
					c1++;
				}
				int r1 = r;
				boolean grow = true;
				while (grow && r1 + 1 < h) {
					for (int k = c; k <= c1; k++) {
						if (rows[r1 + 1].charAt(k) != 'X' || used[r1 + 1][k]) {
							grow = false;
							break;
						}
					}
					if (grow) {
						r1++;
					}
				}
				for (int rr = r; rr <= r1; rr++) {
					for (int cc = c; cc <= c1; cc++) {
						used[rr][cc] = true;
					}
				}
				out.add(new int[] { c, r, c1 + 1, r1 + 1 });
			}
		}
		return out.toArray(new int[0][]);
	}

	/**
	 * Draws the icon with its top-left corner at (x, y); each icon pixel is {@code scale} gui pixels
	 * (may be fractional, so icons can shrink smoothly with distance).
	 */
	public static void draw(GuiGraphicsExtractor g, PingType type, int x, int y, float scale, boolean outline) {
		int[][] rects = RECTS[Math.min(type.ordinal(), RECTS.length - 1)];
		if (outline) {
			for (int[] r : rects) {
				int x1 = x + Math.round(r[0] * scale);
				int y1 = y + Math.round(r[1] * scale);
				int x2 = Math.max(x1 + 1, x + Math.round(r[2] * scale));
				int y2 = Math.max(y1 + 1, y + Math.round(r[3] * scale));
				g.fill(x1 - 1, y1 - 1, x2 + 1, y2 + 1, 0xFF000000);
			}
		}
		int color = type.color();
		for (int[] r : rects) {
			int x1 = x + Math.round(r[0] * scale);
			int y1 = y + Math.round(r[1] * scale);
			int x2 = Math.max(x1 + 1, x + Math.round(r[2] * scale));
			int y2 = Math.max(y1 + 1, y + Math.round(r[3] * scale));
			g.fill(x1, y1, x2, y2, color);
		}
	}
}
