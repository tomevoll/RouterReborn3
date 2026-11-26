package com.tomevoll.routerreborn.gui.framework.client;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;

import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.gui.framework.ModularMenu;
import com.tomevoll.routerreborn.gui.framework.ModuleSlot;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/** Screen for every {@link ModularMenu}: a panel with up to 11 tabs (7 on top, 4 below). */
public class ModularScreen extends AbstractContainerScreen<ModularMenu> {
	private static final int		TAB_W		= 21;
	private static final int		TAB_H		= 20;
	private static final int		TOP_TABS	= 7;
	private static final int		MAX_TABS	= 11;

	private final List<ModuleView>	views		= new ArrayList<>();

	public ModularScreen(ModularMenu menu, Inventory inv, Component title) {
		super(menu, inv, title, 176, 166);
		for (final GuiModule m : menu.getModules())
			this.views.add(m.createView());
	}

	@Override
	protected void init() {
		super.init();
		for (final ModuleView v : this.views) {
			v.reset(this);
			v.init();
		}
		this.updateVisibility();
	}

	void addModuleWidget(AbstractWidget w) {
		this.addRenderableWidget(w);
	}

	private void updateVisibility() {
		final int active = this.menu.getActiveIndex();
		for (int i = 0; i < this.views.size(); i++)
			this.views.get(i).setVisible(i == active);
	}

	private ModuleView activeView() {
		final int i = this.menu.getActiveIndex();
		return i >= 0 && i < this.views.size() ? this.views.get(i) : null;
	}

	public void selectTab(int index) {
		if (index == this.menu.getActiveIndex() || index < 0 || index >= this.views.size())
			return;
		this.menu.setActiveModule(index);
		this.updateVisibility();
		this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
	}

	// ---- tabs -------------------------------------------------------------------------------------------------

	private int tabX(int i) {
		return this.leftPos + (i < TOP_TABS ? i : i - TOP_TABS) * (TAB_W + 2);
	}

	private int tabY(int i) {
		return i < TOP_TABS ? this.topPos : this.topPos + this.imageHeight - 3;
	}

	private int tabAt(double x, double y) {
		for (int i = 0; i < Math.min(this.views.size(), MAX_TABS); i++) {
			final int tx = this.tabX(i), ty = this.tabY(i);
			if (x > tx && x < tx + TAB_W && y > ty && y < ty + TAB_H)
				return i;
		}
		return -1;
	}

	private boolean overRemoveButton(double x, double y) {
		final ModuleView v = this.activeView();
		if (v == null || !v.module.isRemovable())
			return false;
		final int bx = this.leftPos + 168, by = this.topPos + 21;
		return x >= bx && x < bx + 6 && y >= by && y < by + 6;
	}

	// ---- rendering --------------------------------------------------------------------------------------------

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		super.extractBackground(g, mouseX, mouseY, partialTick);
		final int x = this.leftPos, y = this.topPos;
		GuiDraw.blit256(g, GuiDraw.GUI_TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight);

		final int active = this.menu.getActiveIndex();
		final int count = Math.min(this.views.size(), MAX_TABS);
		for (int i = 0; i < count; i++)
			if (i != active)
				this.drawTab(g, i, false);
		if (active >= 0 && active < count)
			this.drawTab(g, active, true);
		for (int i = 0; i < count; i++)
			g.item(this.views.get(i).module.getIcon(), this.tabX(i) + 4, i < TOP_TABS ? this.tabY(i) + 3 : this.tabY(i) + 3);

		for (final Slot s : this.menu.slots)
			if (s.isActive() && s instanceof ModuleSlot)
				GuiDraw.slot(g, x + s.x, y + s.y);

		final ModuleView v = this.activeView();
		if (v != null) {
			g.pose().pushMatrix();
			g.pose().translate(x, y);
			v.drawBackground(g, mouseX - x, mouseY - y, partialTick);
			g.pose().popMatrix();
			if (v.module.isRemovable()) {
				final int bx = x + 168, by = y + 21;
				g.fill(bx, by, bx + 6, by + 6, this.overRemoveButton(mouseX, mouseY) ? 0xFFFF5555 : 0xFFAA2222);
			}
		}
	}

	private void drawTab(GuiGraphicsExtractor g, int i, boolean active) {
		final int x = this.tabX(i), y = this.tabY(i);
		if (i < TOP_TABS)
			GuiDraw.blit256(g, GuiDraw.GUI_TEXTURE, x, y, 232, 0, TAB_W + 2, active ? TAB_H + 3 : TAB_H);
		else if (active)
			GuiDraw.blit256(g, GuiDraw.GUI_TEXTURE, x, y, 232, 24, TAB_W + 3, TAB_H + 3);
		else
			GuiDraw.blit256(g, GuiDraw.GUI_TEXTURE, x, y + 2, 232, 26, TAB_W + 3, TAB_H - 1);
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
		// labels are drawn with the pose already translated to the GUI corner
		final ModuleView v = this.activeView();
		if (v != null)
			v.drawForeground(g, mouseX - this.leftPos, mouseY - this.topPos);
	}

	@Override
	protected void extractTooltip(GuiGraphicsExtractor g, int mouseX, int mouseY) {
		super.extractTooltip(g, mouseX, mouseY);
		final int t = this.tabAt(mouseX, mouseY);
		if (t >= 0)
			g.setTooltipForNextFrame(this.font, this.views.get(t).module.getTitle(), mouseX, mouseY);
		else if (this.overRemoveButton(mouseX, mouseY))
			g.setTooltipForNextFrame(this.font, Component.translatable("gui.routerreborn.uninstall"), mouseX, mouseY);
	}

	@Override
	protected void containerTick() {
		super.containerTick();
		final ModuleView v = this.activeView();
		if (v != null)
			v.tick();
	}

	// ---- input ------------------------------------------------------------------------------------------------

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
			final int t = this.tabAt(event.x(), event.y());
			if (t >= 0) {
				this.selectTab(t);
				return true;
			}
			if (this.overRemoveButton(event.x(), event.y())) {
				final ModuleView v = this.activeView();
				this.menu.requestRemove(v.module);
				this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
				return true;
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	protected boolean hasClickedOutside(double mx, double my, int xo, int yo) {
		return super.hasClickedOutside(mx, my, xo, yo) && this.tabAt(mx, my) < 0;
	}
}
