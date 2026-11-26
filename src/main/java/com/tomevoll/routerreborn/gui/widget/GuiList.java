package com.tomevoll.routerreborn.gui.widget;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** Scrollable text list (single or multi select) from the original mod. Mouse wheel scrolls it too. */
public class GuiList extends AbstractWidget {
	public interface IListSelected {
		void onPress(ListItem selection);
	}

	public interface IMultiListSelected {
		void onPress(List<ListItem> selection);
	}

	public static class ListItem {
		public String	text;
		public String	realname;
		public boolean	selected	= false;

		public ListItem(String text, String realName) {
			this.text = text;
			this.realname = realName;
		}
	}

	public boolean						canScollUp		= false;
	public boolean						canScrollDown	= false;
	public final ArrayList<ListItem>	lst				= new ArrayList<>();
	protected boolean					enabled			= true;
	private boolean						multiselect;
	private IListSelected				single;
	private IMultiListSelected			multi;
	private int							startindex		= 0;

	public GuiList(int x, int y, int width, int height, IListSelected selectionAction) {
		super(x, y, width, height, Component.empty());
		this.single = selectionAction;
	}

	public GuiList(int x, int y, int width, int height, IMultiListSelected selectionAction) {
		super(x, y, width, height, Component.empty());
		this.multi = selectionAction;
		this.multiselect = true;
	}

	/** Convenience used by the modules: add an entry. */
	public void add(String displayName, String realName) {
		this.lst.add(new ListItem(displayName, realName));
	}

	private Font font() {
		return Minecraft.getInstance().font;
	}

	private int lineH() {
		return this.font().lineHeight;
	}

	public ListItem getselectedindex() {
		for (final ListItem i : this.lst)
			if (i.selected)
				return i;
		return null;
	}

	public ArrayList<ListItem> getselectedList() {
		final ArrayList<ListItem> l = new ArrayList<>();
		for (final ListItem i : this.lst)
			if (i.selected)
				l.add(i);
		return l;
	}

	@Override
	public void onClick(MouseButtonEvent event, boolean doubleClick) {
		if (!this.enabled)
			return;
		final int row = (int) ((event.y() - this.getY()) / this.lineH()) + this.startindex;
		if (row < 0 || row >= this.lst.size())
			return;
		final ListItem item = this.lst.get(row);
		if (this.multiselect) {
			item.selected = !item.selected;
			if (this.multi != null)
				this.multi.onPress(this.getselectedList());
		} else if (!item.selected) {
			this.unselectAll();
			item.selected = true;
			if (this.single != null)
				this.single.onPress(item);
		}
	}

	@Override
	public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
		if (!this.visible || !this.isMouseOver(x, y))
			return false;
		if (scrollY > 0)
			this.scrollUp();
		else if (scrollY < 0)
			this.scrollDown();
		return true;
	}

	@Override
	protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		final int x = this.getX(), y = this.getY(), w = this.width, h = this.height, lh = this.lineH();
		g.fill(x, y, x + w, y + h, 0xFF000000);
		// bevel
		g.fill(x - 1, y - 1, x + w + 1, y, 0xFF4D4D4D);
		g.fill(x - 1, y - 1, x, y + h, 0xFF4D4D4D);
		g.fill(x - 1, y + h, x + w + 1, y + h + 1, 0xFFFFFFFF);
		g.fill(x + w, y - 1, x + w + 1, y + h + 1, 0xFFFFFFFF);

		this.canScollUp = this.startindex > 0;
		this.canScrollDown = false;
		final Font font = this.font();
		for (int i = this.startindex; i < this.lst.size(); i++) {
			final int ry = y + (i - this.startindex) * lh;
			if (ry + lh > y + h) {
				this.canScrollDown = true;
				break;
			}
			final ListItem item = this.lst.get(i);
			if (item.selected)
				g.fill(x, ry, x + w, ry + lh, 0xFF4D6699);
			final boolean hover = mouseX >= x && mouseX < x + w && mouseY >= ry && mouseY < ry + lh;
			final int color = !this.enabled ? 0xFFA0A0A0 : hover ? 0xFFFFFFA0 : 0xFFE0E0E0;
			final List<FormattedCharSequence> lines = font.split(Component.literal(item.text), w - 2);
			if (!lines.isEmpty())
				g.text(font, lines.get(0), x + 2, ry + 1, color, false);
		}
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput output) {
	}

	public void scrollDown() {
		final int maxItems = this.height / this.lineH();
		if (maxItems < this.lst.size() && this.startindex < this.lst.size() - maxItems)
			this.startindex++;
	}

	public void scrollUp() {
		if (this.startindex > 0)
			this.startindex--;
	}

	public void selectFromText(String txt) {
		if (!this.multiselect)
			this.unselectAll();
		for (final ListItem e : this.lst)
			if (txt.equalsIgnoreCase(e.realname)) {
				e.selected = true;
				break;
			}
	}

	public void setselectedIndex(int index) {
		if (!this.multiselect)
			this.unselectAll();
		if (index > -1 && index < this.lst.size())
			this.lst.get(index).selected = true;
	}

	public void unselectAll() {
		for (final ListItem i : this.lst)
			i.selected = false;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public boolean isVisible() {
		return this.visible;
	}
}
