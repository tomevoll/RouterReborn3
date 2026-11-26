package com.tomevoll.routerreborn.gui.framework.client;

import com.tomevoll.routerreborn.RouterReborn;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/**
 * Drawing helpers shared by the modular GUI and its widgets. Coordinates are absolute screen coordinates unless a
 * method says otherwise. Colours are ARGB: remember the alpha byte (0xFF......), text without it is invisible.
 */
public final class GuiDraw {
	public static final Identifier	GUI_TEXTURE		= tex("textures/gui/libgui.png");
	public static final Identifier	GUI_ICONS		= tex("textures/gui/icons.png");
	public static final Identifier	BUTTONS			= tex("textures/gui/buttons.png");

	public static final int			TEXT			= 0xFF404040;
	public static final int			TEXT_WHITE		= 0xFFFFFFFF;
	public static final int			DARK_BORDER		= 0xFF505050;
	public static final int			LIGHT_BORDER	= 0xFFFFFFFF;
	public static final int			CORNER_BORDER	= 0xFF9B9B9B;
	public static final int			SLOT_BG			= 0xFF969696;

	private GuiDraw() {
	}

	public static Identifier tex(String path) {
		return Identifier.fromNamespaceAndPath(RouterReborn.MODID, path);
	}

	/** Blit from a texture laid out on a 256x256 grid (the mod's GUI textures are drawn at that scale). */
	public static void blit256(GuiGraphicsExtractor g, Identifier tex, int x, int y, int u, int v, int w, int h) {
		g.blit(RenderPipelines.GUI_TEXTURED, tex, x, y, u, v, w, h, 256, 256);
	}

	/** Blit a (srcW x srcH) region of a 256-grid texture scaled to (w x h) on screen. */
	public static void blitScaled(GuiGraphicsExtractor g, Identifier tex, int x, int y, int w, int h, float u, float v, int srcW, int srcH) {
		g.blit(RenderPipelines.GUI_TEXTURED, tex, x, y, u, v, w, h, srcW, srcH, 256, 256);
	}

	public static void rect(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
		g.fill(x, y, x + w, y + h, color);
	}

	/**
	 * Bevelled frame like the old GUI: sunken = dark top/left, light bottom/right. Lines are half a GUI pixel wide, as in
	 * the original (it drew them at 0.5 scale).
	 */
	public static void border3D(GuiGraphicsExtractor g, int x, int y, int w, int h, boolean sunken, boolean filled) {
		if (filled)
			g.fill(x, y, x + w, y + h, SLOT_BG);
		final int tl = sunken ? DARK_BORDER : LIGHT_BORDER;
		final int br = sunken ? LIGHT_BORDER : DARK_BORDER;
		g.pose().pushMatrix();
		g.pose().scale(0.5f, 0.5f);
		final int x1 = x * 2, y1 = y * 2, x2 = x1 + w * 2, y2 = y1 + h * 2;
		g.fill(x1 - 1, y1 - 1, x2, y1, tl);
		g.fill(x1 - 1, y1 - 1, x1, y2, tl);
		g.fill(x1, y2, x2 + 1, y2 + 1, br);
		g.fill(x2, y1, x2 + 1, y2 + 1, br);
		g.fill(x1 - 1, y2, x1, y2 + 1, CORNER_BORDER);
		g.fill(x2, y1 - 1, x2 + 1, y1, CORNER_BORDER);
		g.pose().popMatrix();
	}

	/** Rectangle outline with half-GUI-pixel lines (inside the given box). */
	public static void thinOutline(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
		g.pose().pushMatrix();
		g.pose().scale(0.5f, 0.5f);
		g.outline(x * 2, y * 2, w * 2, h * 2, color);
		g.pose().popMatrix();
	}

	/** Frame drawn behind a slot at slot coordinates (sx, sy). */
	public static void slot(GuiGraphicsExtractor g, int sx, int sy) {
		border3D(g, sx, sy, 16, 16, true, true);
	}

	public static void filledRect(GuiGraphicsExtractor g, int x, int y, int w, int h, int border, int fill) {
		g.fill(x, y, x + w, y + h, fill);
		g.pose().pushMatrix();
		g.pose().scale(0.5f, 0.5f);
		g.outline(x * 2 - 1, y * 2 - 1, w * 2 + 2, h * 2 + 2, border);
		g.pose().popMatrix();
	}

	/** Vertical energy bar filling bottom-up. */
	public static void energyBar(GuiGraphicsExtractor g, int x, int y, int w, int h, long max, long stored) {
		if (stored > 0 && max > 0) {
			final int filled = (int) Math.min(h, h * stored / max);
			g.fill(x, y + h - filled, x + w, y + h, 0xFF960000);
		}
		border3D(g, x, y, w, h, true, false);
	}

	/** Horizontal arrow-style progress bar from icons.png (24x12 on screen). */
	public static void progressBar(GuiGraphicsExtractor g, int x, int y, int max, int val, boolean backgroundOnly) {
		blitScaled(g, GUI_ICONS, x, y, 24, 12, 96, 48, 96, 48);
		if (!backgroundOnly && val > 0 && max > 0) {
			final float p = Math.min(1f, (float) val / max);
			final int w = (int) (24 * p);
			blitScaled(g, GUI_ICONS, x, y, w, 12, 0, 48, (int) (96 * p), 48);
		}
	}

	/** Flame-style burn indicator from icons.png (12x12 on screen), emptying top-down. */
	public static void burnBar(GuiGraphicsExtractor g, int x, int y, int max, int val, boolean backgroundOnly) {
		blitScaled(g, GUI_ICONS, x, y, 12, 12, 48, 0, 48, 48);
		if (backgroundOnly || val <= 0 || max <= 0)
			return;
		final float p = Math.min(1f, (float) val / max);
		final int src = (int) (48 * p);
		final int top = 48 - src;
		final int screenTop = 12 - (int) (12 * p);
		blitScaled(g, GUI_ICONS, x, y + screenTop, 12, 12 - screenTop, 0, top, 48, src);
	}
}
