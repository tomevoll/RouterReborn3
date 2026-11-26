package com.tomevoll.routerreborn.gui.widget;

import java.util.function.Consumer;

import com.tomevoll.routerreborn.gui.framework.client.GuiDraw;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;

/**
 * Flat button from the original mod. Shows either an icon from {@code buttons.png} (xIcon/yIcon grid cell, a 24px
 * grid on the 256 texture) or, with xIcon == -1, its text centred. The title doubles as the tooltip for icon buttons.
 */
public class FlatButton extends AbstractButton {
	private static final float	CELL		= 256f / 10.66f;

	protected boolean			enabled		= true;
	protected boolean			enableTooltip	= true;
	public boolean				selected	= false;
	private int					xIndex;
	private int					yIndex;
	private int					iconColor	= 0xFFFFFFFF;
	private final Consumer<FlatButton>	onPress;

	public FlatButton(int x, int y, int width, int height, int xIcon, int yIcon, String title, Consumer<FlatButton> onPress) {
		super(x, y, width, height, Component.literal(title));
		this.xIndex = xIcon;
		this.yIndex = yIcon;
		this.onPress = onPress;
		this.updateTooltip();
	}

	private void updateTooltip() {
		final boolean iconButton = this.xIndex > -1;
		this.setTooltip(this.enableTooltip && iconButton && !this.getMessage().getString().isEmpty() ? Tooltip.create(this.getMessage()) : null);
	}

	@Override
	public void onPress(InputWithModifiers input) {
		if (this.enabled && this.onPress != null)
			this.onPress.accept(this);
	}

	@Override
	protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		final int x = this.getX(), y = this.getY(), w = this.width, h = this.height;
		final boolean hovered = this.isHovered();
		if (this.enabled && this.selected)
			GuiDraw.thinOutline(g, x - 1, y - 1, w + 2, h + 2, 0xFF00FF66);

		int fill, line;
		if (!this.enabled) {
			fill = 0xFF4D4D4D;
			line = 0xFF1A1A1A;
		} else if (hovered) {
			fill = 0xFF7C95C0;
			line = 0xFF111111;
		} else {
			fill = 0xFFADB6C1;
			line = 0xFF333333;
		}
		g.fill(x, y, x + w, y + h, fill);
		GuiDraw.thinOutline(g, x, y, w, h, line);

		if (this.xIndex > -1 && this.yIndex > -1) {
			final float u = this.xIndex * CELL, v = this.yIndex * CELL;
			final int cell = (int) CELL;
			// shadow, then icon
			g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, GuiDraw.BUTTONS, x + 2, y + 2, u, v, w - 3, h - 3, cell, cell, 256, 256, 0xB31A1A1A);
			g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, GuiDraw.BUTTONS, x + 1, y + 1, u, v, w - 3, h - 3, cell, cell, 256, 256,
					this.enabled ? this.iconColor : 0x99666666);
		} else if (this.yIndex > -1) {
			// the original drew button labels at half size
			final var font = Minecraft.getInstance().font;
			g.pose().pushMatrix();
			g.pose().translate(x + w / 2f, y + h / 2f);
			g.pose().scale(0.5f, 0.5f);
			g.centeredText(font, this.getMessage(), 0, -4, this.enabled ? 0xFFFFFFFF : 0xFFA0A0A0);
			g.pose().popMatrix();
		}
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput output) {
		this.defaultButtonNarrationText(output);
	}

	public void allowTooltip(boolean en) {
		this.enableTooltip = en;
		this.updateTooltip();
	}

	public void Hide() {
		this.visible = false;
	}

	public void Show() {
		this.visible = true;
	}

	public boolean isEnabled() {
		return this.enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public boolean isSelected() {
		return this.selected;
	}

	public boolean isVisible() {
		return this.visible;
	}

	public void Select() {
		this.selected = true;
	}

	public void UnSelect() {
		this.selected = false;
	}

	public void setColor(float red, float green, float blue, float alpha) {
		this.iconColor = ARGB.colorFromFloat(alpha, red, green, blue);
	}

	public void setImageIndex(int x, int y) {
		this.xIndex = x;
		this.yIndex = y;
		this.updateTooltip();
	}

	public void setMessageString(String message) {
		this.setMessage(Component.literal(message));
		this.updateTooltip();
	}
}
