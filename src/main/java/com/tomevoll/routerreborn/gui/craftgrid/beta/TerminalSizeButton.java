package com.tomevoll.routerreborn.gui.craftgrid.beta;

import com.tomevoll.routerreborn.gui.framework.client.GuiDraw;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;

/**
 * AE2-style 16x16 icon button for the storage terminal size. The icon shows the row count as bars, or up/down arrows for
 * "auto" (fill the window).
 */
public class TerminalSizeButton extends AbstractButton {
	// same look as the mod's FlatButton
	private static final int	BG		= 0xFFADB6C1;
	private static final int	BG_HOV	= 0xFF7C95C0;
	private static final int	LINE	= 0xFF333333;
	private static final int	LINE_HOV	= 0xFF111111;
	private static final int	ICON	= 0xFF1E1E1E;

	private final boolean		auto;
	private final int			rows;
	private final Runnable		onPress;

	public TerminalSizeButton(int x, int y, boolean auto, int rows, Runnable onPress) {
		super(x, y, 16, 16, Component.translatable("gui.routerreborn.terminal.size"));
		this.auto = auto;
		this.rows = rows;
		this.onPress = onPress;
		this.setTooltip(Tooltip.create(Component.translatable("gui.routerreborn.terminal.size").append("\n")
				.append(auto ? Component.translatable("gui.routerreborn.terminal.size.auto", rows) : Component.translatable("gui.routerreborn.terminal.size.rows", rows))));
	}

	@Override
	public void onPress(InputWithModifiers input) {
		this.onPress.run();
	}

	@Override
	protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		final int x = this.getX(), y = this.getY();
		g.fill(x, y, x + 16, y + 16, this.isHovered() ? BG_HOV : BG);
		GuiDraw.thinOutline(g, x, y, 16, 16, this.isHovered() ? LINE_HOV : LINE);

		// icon in half-pixel units: a 24x24 area centred in the 16x16 button (x+2..x+14)
		g.pose().pushMatrix();
		g.pose().translate(x + 2, y + 2);
		g.pose().scale(0.5f, 0.5f);
		if (this.auto) {
			// up arrow, shaft, down arrow
			for (int i = 0; i < 6; i++) {
				g.fill(11 - i, 1 + i, 13 + i, 2 + i, ICON);
				g.fill(11 - i, 22 - i, 13 + i, 23 - i, ICON);
			}
			g.fill(11, 7, 13, 17, ICON);
		} else {
			// frame with one bar per row (max 8 shown)
			g.outline(0, 0, 24, 24, ICON);
			final int n = Math.min(this.rows, 8);
			final float step = 20f / n;
			for (int i = 0; i < n; i++) {
				final int by = 2 + Math.round(i * step);
				g.fill(3, by, 21, by + Math.max(1, Math.round(step) - 1), ICON);
			}
		}
		g.pose().popMatrix();
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput output) {
		this.defaultButtonNarrationText(output);
	}
}
