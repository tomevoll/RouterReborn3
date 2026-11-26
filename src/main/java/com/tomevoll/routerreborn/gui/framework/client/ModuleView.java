package com.tomevoll.routerreborn.gui.framework.client;

import java.util.ArrayList;
import java.util.List;

import com.tomevoll.routerreborn.gui.framework.GuiModule;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;

/**
 * Client-side half of a {@link GuiModule}: widgets and drawing for one tab.
 * <p>
 * Override {@link #init()} to add widgets with {@link #add}; positions are relative to the GUI's top-left corner
 * (the framework offsets them). {@link #drawBackground} and {@link #drawForeground} also use GUI-relative coordinates.
 * Widgets are shown and hidden automatically with the tab.
 */
public class ModuleView {
	protected final GuiModule			module;
	protected ModularScreen				screen;
	protected final Minecraft			mc	= Minecraft.getInstance();
	final List<AbstractWidget>			widgets	= new ArrayList<>();
	final List<int[]>					widgetPos	= new ArrayList<>();

	public ModuleView(GuiModule module) {
		this.module = module;
	}

	/** Add widgets here. Called every time the screen is (re)initialised. */
	protected void init() {
	}

	/** Called each frame while the tab is active, before slots are drawn. GUI-relative coordinates. */
	public void drawBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
	}

	/** Called each frame while the tab is active, after slots. GUI-relative coordinates (mouse too). */
	public void drawForeground(GuiGraphicsExtractor g, int mouseX, int mouseY) {
	}

	/** Called every client tick while the tab is active. */
	public void tick() {
	}

	/** Add a widget at GUI-relative (x, y); the widget's own x/y are overwritten. */
	protected <W extends AbstractWidget> W add(W widget, int x, int y) {
		this.widgets.add(widget);
		this.widgetPos.add(new int[] { x, y });
		widget.setX(this.screen.getGuiLeft() + x);
		widget.setY(this.screen.getGuiTop() + y);
		this.screen.addModuleWidget(widget);
		return widget;
	}

	public GuiModule getModule() {
		return this.module;
	}

	public ModularScreen getScreen() {
		return this.screen;
	}

	protected Font font() {
		return this.mc.font;
	}

	protected int left() {
		return this.screen.getGuiLeft();
	}

	protected int top() {
		return this.screen.getGuiTop();
	}

	void setVisible(boolean visible) {
		for (final AbstractWidget w : this.widgets)
			w.visible = visible;
	}

	void reset(ModularScreen screen) {
		this.screen = screen;
		this.widgets.clear();
		this.widgetPos.clear();
	}
}
