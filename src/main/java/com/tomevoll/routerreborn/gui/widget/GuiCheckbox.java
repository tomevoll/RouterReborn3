package com.tomevoll.routerreborn.gui.widget;

import java.util.function.Consumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Small checkbox with a label; {@link #selected} is the checked state and toggles on click. */
public class GuiCheckbox extends FlatButton {
	private static final String CHECK = "✔";

	public GuiCheckbox(int x, int y, int width, int height, String title, Consumer<FlatButton> onPress, boolean checked) {
		super(x, y, width, height, 0, 0, title, b -> {
			b.selected = !b.selected;
			if (onPress != null)
				onPress.accept(b);
		});
		this.selected = checked;
		this.allowTooltip(false);
	}

	public boolean isChecked() {
		return this.selected;
	}

	public void setChecked(boolean checked) {
		this.selected = checked;
	}

	@Override
	protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		final var font = Minecraft.getInstance().font;
		final int x = this.getX(), y = this.getY();
		final int box = 7;
		final int fill = !this.enabled ? 0xFF777777 : this.isHovered() ? 0xFF7C95C0 : 0xFFADB6C1;
		g.fill(x, y, x + box, y + box, 0xFF555555);
		g.fill(x + 1, y + 1, x + box - 1, y + box - 1, fill);
		g.pose().pushMatrix();
		g.pose().translate(x, y);
		g.pose().scale(0.7f, 0.7f);
		g.text(font, this.getMessage(), 13, 1, this.enabled ? 0xFF404040 : 0xFF999999, false);
		if (this.selected) {
			g.text(font, CHECK, 3, 2, 0xFF404040, false);
			g.text(font, CHECK, 2, 1, this.enabled ? 0xFF00FF00 : 0xFF999999, false);
		}
		g.pose().popMatrix();
	}
}
