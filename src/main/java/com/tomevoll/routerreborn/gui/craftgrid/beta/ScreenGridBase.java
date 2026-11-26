package com.tomevoll.routerreborn.gui.craftgrid.beta;

import com.tomevoll.routerreborn.ClientConfig;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Locale;

import com.mojang.blaze3d.platform.InputConstants;
import com.tomevoll.routerreborn.gui.framework.client.GuiDraw;
import com.tomevoll.routerreborn.gui.widget.FlatButton;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.recipebook.CraftingRecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Storage terminal screen: search box + scrolling storage grid above a 3x3 crafting grid, with the recipe book. */
public class ScreenGridBase extends AbstractRecipeBookScreen<ContainerGridBase> {
	// old GUI size; AbstractRecipeBookScreen fixes imageWidth/imageHeight at 176 x 166, so the layout uses these
	private static final int					XSIZE			= 178;
	private static final int					YSIZE			= 136;
	private static final int					RAISED_FILL		= 0xFFD2D2D2;
	private static final int					SCROLL_X		= 175;
	private static final int					SCROLL_W		= 7;
	private static final int					STRIP_W			= 10;
	/** Row-count cycle of the size button; 0 = auto. */
	private static final int[]					ROW_MODES		= { 0, 3, 4, 6, 8 };
	/** Panel height without any storage rows (search box, crafting grid, inventory). */
	/** Height of the flip tabs (search box, row button) sticking up above the panel. */
	private static final int					TAB_H			= 14;
	/** Search tab on the panel top: label at SEARCH_TAB_X + 4, then the input field (placed after the label's width). */
	private static final int					SEARCH_TAB_X	= 8;
	private int									searchFieldX	= 48;
	private static final int					SEARCH_FIELD_W	= 90;
	/** Panel + tabs height without any storage rows. */
	private static final int					PANEL_BOTTOM	= 187;
	private static final int					BASE_HEIGHT		= PANEL_BOTTOM + 31 + TAB_H - 4 * 18;

	/** Storage rows shown, and how far (px) the panel grows upwards compared to the original 4 rows. */
	private int									rows			= 4;
	private int									extra			= 0;
	private TerminalSizeButton					btnRows;

	private final RecipeBookComponent<?>		recipeBook;
	private boolean								isScrolling;
	private EditBox								searchField;
	private FlatButton							btnClear;
	private boolean								ignoreMouseUp;

	public ScreenGridBase(ContainerGridBase menu, Inventory inv, Component titleIn) {
		this(menu, new CraftingRecipeBookComponent(menu), inv, titleIn);
	}

	private ScreenGridBase(ContainerGridBase menu, RecipeBookComponent<?> recipeBook, Inventory inv, Component titleIn) {
		super(menu, recipeBook, inv, titleIn);
		this.recipeBook = recipeBook;
		menu.scrollTo(0);
	}

	/** Panel top: 4px above the storage grid (the search box lives in a tab above it). */
	private int panelTop() {
		return -31 - this.extra;
	}

	/** Panel bottom stays below the hotbar. */
	private int panelHeight() {
		return PANEL_BOTTOM - panelTop();
	}

	private int scrollY() {
		return -27 - this.extra;
	}

	private int trackHeight() {
		return 18 * this.rows - 2;
	}

	private static int rowMode() {
		try {
			return ClientConfig.TERMINAL_ROWS.get();
		} catch (final IllegalStateException e) {
			return 0; // client config not loaded yet
		}
	}

	private void cycleRows() {
		final int mode = rowMode();
		int next = ROW_MODES[0];
		for (int i = 0; i < ROW_MODES.length; i++)
			if (ROW_MODES[i] == mode) {
				next = ROW_MODES[(i + 1) % ROW_MODES.length];
				break;
			}
		ClientConfig.TERMINAL_ROWS.set(next);
		ClientConfig.TERMINAL_ROWS.save();
		this.rebuildWidgets();
	}

	/** Vertical position of the GUI origin for the current row count (panel + tabs centred in the window). */
	private int computeTop() {
		return (this.height - (panelHeight() + TAB_H)) / 2 - (panelTop() - TAB_H);
	}

	@Override
	protected void init() {
		// grid size first: fixed from the client config, or as many rows as fit the window (AE2 style "auto").
		// super.init() places the recipe book button, which already needs the final layout.
		final int mode = rowMode();
		this.rows = mode > 0 ? mode : Mth.clamp((this.height - BASE_HEIGHT - 10) / 18, 3, 12);
		this.extra = 18 * (this.rows - 4);
		if (this.menu.gridRows != this.rows) {
			this.menu.gridRows = this.rows;
			this.menu.addGridSlots();
		}
		super.init();
		this.topPos = computeTop();
		final String oldSearch = this.searchField != null ? this.searchField.getValue() : "";
		// field starts after the (translated) label plus a gap, so the label never overlaps the field frame
		this.searchFieldX = SEARCH_TAB_X + 4 + this.font.width(Component.translatable("gui.routerreborn.terminal.search")) + 6;
		this.searchField = new EditBox(this.font, this.leftPos + this.searchFieldX, this.topPos + panelTop() - 10, SEARCH_FIELD_W, 9, Component.translatable("itemGroup.search"));
		this.searchField.setMaxLength(50);
		this.searchField.setBordered(false);
		this.searchField.setTextColor(0xFFFFFFFF);
		this.searchField.setCanLoseFocus(true);
		this.searchField.setValue(oldSearch);
		this.searchField.setResponder(s -> updateSearch(true));
		this.addRenderableWidget(this.searchField);
		this.setFocused(this.searchField);

		this.btnClear = new FlatButton(this.leftPos + 85, this.topPos + 47, 7, 7, -1, 0, "X", b -> this.menu.clearCraftingGrid(this.minecraft.player));
		this.btnClear.allowTooltip(false);
		this.addRenderableWidget(this.btnClear);

		// settings toolbar on the left of the panel (AE2 style)
		this.btnRows = new TerminalSizeButton(this.leftPos - 15, this.topPos + panelTop() + 7, mode == 0, this.rows, this::cycleRows);
		this.btnRows.visible = !this.recipeBook.isVisible();
		this.addRenderableWidget(this.btnRows);

		updateSearch(oldSearch.isEmpty());
	}

	@Override
	protected ScreenPosition getRecipeBookButtonPosition() {
		// beside the 3x3 crafting grid (which starts at x 30, y 48)
		return new ScreenPosition(this.leftPos + 7, computeTop() + 66);
	}

	@Override
	protected void onRecipeBookButtonClick() {
		this.searchField.setX(this.leftPos + this.searchFieldX);
		this.btnClear.setX(this.leftPos + 85);
		if (this.btnRows != null) {
			this.btnRows.setX(this.leftPos - 15);
			this.btnRows.visible = !this.recipeBook.isVisible();
		}
	}

	// ------------------------------------------------------------------ rendering

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		super.extractBackground(g, mouseX, mouseY, partialTick);
		final int l = this.leftPos, t = this.topPos;

		// search box flip tab on top of the panel; drawn first so the panel
		// covers their bottom edge and they look attached
		final int tabTop = t + panelTop() - TAB_H;
		final int tabRight = this.searchFieldX + SEARCH_FIELD_W + 4;
		raised(g, l + SEARCH_TAB_X, tabTop, tabRight - SEARCH_TAB_X, TAB_H + 2);
		// settings tab on the left edge holding the size button (drawn before the panel so they merge)
		final boolean leftTab = this.btnRows != null && this.btnRows.visible;
		if (leftTab)
			raised(g, l - 18, t + panelTop() + 4, 24, 22);
		raised(g, l + 4, t + panelTop(), XSIZE - 8, panelHeight());
		if (leftTab)
			g.fill(l + 3, t + panelTop() + 4, l + 5, t + panelTop() + 26, RAISED_FILL);
		g.fill(l + SEARCH_TAB_X, t + panelTop() - 1, l + tabRight, t + panelTop() + 1, RAISED_FILL);
		// scrollbar strip on the right, merged with the main panel (no seam line between them)
		final int stripH = 78 + this.extra;
		raised(g, l + XSIZE - 4, t + panelTop(), STRIP_W, stripH);
		g.fill(l + XSIZE - 5, t + panelTop(), l + XSIZE - 3, t + panelTop() + stripH, RAISED_FILL);

		// search box frame
		GuiDraw.border3D(g, this.searchField.getX(), this.searchField.getY() - 2, this.searchField.getWidth(), this.searchField.getHeight() + 4, true, true);

		// scroll bar track and thumb
		GuiDraw.border3D(g, l + SCROLL_X, t + scrollY(), SCROLL_W, trackHeight(), true, true);
		raised(g, l + SCROLL_X + 1, t + scrollY() + 1 + (int) ((trackHeight() - 15) * this.menu.currentScroll), SCROLL_W - 2, 13);

		for (final Slot slot : this.menu.slots) {
			if (slot instanceof ResultSlot)
				GuiDraw.border3D(g, l + slot.x - 4, t + slot.y - 4, 24, 24, true, true);
			else
				GuiDraw.border3D(g, l + slot.x, t + slot.y, 16, 16, true, true);
		}
		for (final GridSlot slot : this.menu.gridSlots)
			GuiDraw.border3D(g, l + slot.x, t + slot.y, 16, 16, true, true);
	}

	private static void raised(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		g.fill(x, y, x + w, y + h, RAISED_FILL);
		GuiDraw.border3D(g, x, y, w, h, false, false);
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor g, int xm, int ym) {
		// GUI-relative (pose translated to leftPos/topPos)
		g.text(this.font, Component.translatable("container.crafting"), 120, 50, GuiDraw.TEXT, false);
		g.text(this.font, Component.translatable("container.inventory"), 9, 103, GuiDraw.TEXT, false);
		g.text(this.font, Component.translatable("gui.routerreborn.terminal.search"), SEARCH_TAB_X + 4, panelTop() - 10, GuiDraw.TEXT, false);
	}

	/** GUI-relative (the pose is translated to leftPos/topPos here): draws the storage cells after the real slots. */
	@Override
	protected void extractSlots(GuiGraphicsExtractor g, int mouseX, int mouseY) {
		super.extractSlots(g, mouseX, mouseY);
		for (final GridSlot slot : this.menu.gridSlots)
			if (slot.isValid())
				extractGridSlot(g, slot, mouseX, mouseY);
	}

	private void extractGridSlot(GuiGraphicsExtractor g, GridSlot slot, int mouseX, int mouseY) {
		final ItemStack stack = slot.getStack();
		if (stack.isEmpty())
			return;
		final int x = slot.x, y = slot.y;
		g.item(stack, x, y);
		g.itemDecorations(this.font, stack, x, y, ""); // bar/cooldown only, the count is drawn small below

		String s = String.valueOf(stack.getCount());
		if (!this.minecraft.hasShiftDown()) {
			if (stack.getCount() > 1000000)
				s = (stack.getCount() / 1000000) + "M";
			else if (stack.getCount() > 10000)
				s = (stack.getCount() / 1000) + "k";
		}
		g.pose().pushMatrix();
		g.pose().translate(x + 16, y + 12);
		g.pose().scale(0.5f, 0.5f);
		g.text(this.font, s, -this.font.width(s), 0, 0xFFFFFFFF, true);
		g.pose().popMatrix();

		if (isGridSlotHovered(slot, mouseX, mouseY))
			g.fill(x, y, x + 16, y + 16, 0x80FFFFFF);
	}

	@Override
	protected void extractTooltip(GuiGraphicsExtractor g, int mouseX, int mouseY) {
		super.extractTooltip(g, mouseX, mouseY);
		if (!this.menu.getCarried().isEmpty())
			return;
		final GridSlot slot = getGridSlotAt(mouseX, mouseY);
		if (slot != null && slot.isValid()) {
			final ItemStack stack = slot.getStack();
			if (!stack.isEmpty())
				g.setTooltipForNextFrame(this.font, this.getTooltipFromContainerItem(stack), stack.getTooltipImage(), stack, mouseX, mouseY);
		}
	}

	private boolean isGridSlotHovered(GridSlot slot, double mouseX, double mouseY) {
		return this.isHovering(slot.x, slot.y, 16, 16, mouseX, mouseY);
	}

	private GridSlot getGridSlotAt(double mouseX, double mouseY) {
		for (final GridSlot slot : this.menu.gridSlots)
			if (isGridSlotHovered(slot, mouseX, mouseY))
				return slot;
		return null;
	}

	// ------------------------------------------------------------------ search

	private void updateSearch(boolean resetScroll) {
		this.menu.gridItemsView.clear();
		this.menu.gridItemsView.addAll(this.menu.gridItems);

		final String text = this.searchField == null ? "" : this.searchField.getValue();
		final Iterator<GridItem> itr = this.menu.gridItemsView.iterator();
		if (!text.isEmpty()) {
			// TODO: Make this a SearchTree not a manual search
			final String search = text.toLowerCase(Locale.ROOT);
			while (itr.hasNext()) {
				final ItemStack stack = itr.next().getStack();
				boolean matches = false;
				if (!stack.isEmpty())
					for (final Component line : this.getTooltipFromContainerItem(stack)) {
						final String plain = ChatFormatting.stripFormatting(line.getString());
						if (plain != null && plain.toLowerCase(Locale.ROOT).contains(search)) {
							matches = true;
							break;
						}
					}
				if (!matches)
					itr.remove();
			}
		} else
			while (itr.hasNext())
				if (itr.next().getStack().isEmpty())
					itr.remove();

		this.menu.gridItemsView.sort(Comparator.comparingInt((GridItem item) -> item.getStack().getCount()).reversed());

		if (resetScroll) {
			this.menu.currentScroll = 0.0F;
			this.menu.scrollTo(0.0F);
		} else
			this.menu.scrollTo(this.menu.currentScroll);
	}

	@Override
	public void containerTick() {
		super.containerTick();
		if (this.menu.isDirty()) {
			updateSearch(false);
			// storage changed: make the recipe book recount what can be crafted
			this.minecraft.player.getInventory().setChanged();
		}
	}

	// ------------------------------------------------------------------ input

	@Override
	public boolean charTyped(CharacterEvent event) {
		if (this.searchField.isFocused() && this.searchField.charTyped(event))
			return true;
		return super.charTyped(event);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (this.searchField.isFocused()) {
			final boolean pressingNumber = InputConstants.getKey(event).getNumericKeyValue().isPresent();
			if (pressingNumber && this.hoveredSlot != null && this.hoveredSlot.hasItem() && this.checkHotbarKeyPressed(event))
				return true;
			if (this.searchField.keyPressed(event))
				return true;
			if (this.searchField.capturesInput() && !event.isEscape())
				return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean isInputCaptured() {
		return super.isInputCaptured() || this.searchField.capturesInput();
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		final double mouseX = event.x(), mouseY = event.y();
		// 26.x numbers mouse buttons 1=left, 3=right; the grid logic uses the old 0=left, 1=right
		final int button = event.button() == InputConstants.MOUSE_BUTTON_LEFT ? 0 : event.button() == InputConstants.MOUSE_BUTTON_RIGHT ? 1 : -1;
		if (!(this.recipeBook.isVisible() && this.width < 379)) {
			if (button == 0 && this.isScrollBarHit(mouseX, mouseY)) {
				this.isScrolling = this.needsScrollBars();
				return true;
			}
			if (button == 0 || button == 1) {
				final GridSlot slot = getGridSlotAt(mouseX, mouseY);
				if (slot != null) {
					this.menu.GridItemClick(slot.getGridItem(), event.hasShiftDown() ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP, this.minecraft.player, button);
					this.ignoreMouseUp = true;
					return true;
				}
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		if (event.button() == InputConstants.MOUSE_BUTTON_LEFT)
			this.isScrolling = false;

		if (this.ignoreMouseUp) {
			this.ignoreMouseUp = false;
			return true;
		}
		return super.mouseReleased(event);
	}

	private boolean needsScrollBars() {
		return this.menu.canScroll();
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		if (!this.needsScrollBars())
			return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
		final int i = (this.menu.gridItemsView.size() + 9 - 1) / 9 - this.menu.gridRows;
		if (i <= 0)
			return false;
		this.menu.currentScroll = Mth.clamp((float) (this.menu.currentScroll - scrollY / i), 0.0F, 1.0F);
		this.menu.scrollTo(this.menu.currentScroll);
		return true;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		if (this.isScrolling) {
			final int i = this.topPos + scrollY();
			final int j = i + 18 * this.rows;
			this.menu.currentScroll = Mth.clamp(((float) event.y() - i - 7.5F) / ((j - i) - 15.0F), 0.0F, 1.0F);
			this.menu.scrollTo(this.menu.currentScroll);
			return true;
		}
		return super.mouseDragged(event, dx, dy);
	}

	@Override
	protected void slotClicked(Slot slot, int slotId, int buttonNum, ContainerInput containerInput) {
		this.searchField.moveCursorToEnd(false);
		this.searchField.setHighlightPos(0);
		super.slotClicked(slot, slotId, buttonNum, containerInput);
	}

	protected boolean isScrollBarHit(double x, double y) {
		final int k = this.leftPos + SCROLL_X;
		final int l = this.topPos + scrollY();
		final int i1 = k + SCROLL_W + 2;
		final int j1 = l + 18 * this.rows;
		return x >= k && y >= l && x < i1 && y < j1;
	}

	@Override
	protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeftIn, int guiTopIn) {
		final double left = this.btnRows != null && this.btnRows.visible ? -18 : 4;
		final double top = panelTop() - TAB_H;
		final double right = left + XSIZE - 8 + STRIP_W;
		final double bottom = panelTop() + panelHeight();
		final double rx = mouseX - guiLeftIn, ry = mouseY - guiTopIn;
		final boolean outside = rx < left || ry < top || rx >= right || ry >= bottom;
		return outside && this.recipeBook.hasClickedOutside(mouseX, mouseY, this.leftPos, this.topPos + panelTop(), XSIZE, panelHeight());
	}
}
