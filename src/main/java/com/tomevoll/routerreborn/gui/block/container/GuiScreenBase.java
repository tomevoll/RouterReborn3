package com.tomevoll.routerreborn.gui.block.container;

import org.lwjgl.opengl.GL11;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.platform.GlStateManager;
import com.tomevoll.routerreborn.gui.block.GuiModuleClient;
import com.tomevoll.routerreborn.gui.block.GuiModuleComon;
import com.tomevoll.routerreborn.gui.block.slots.GuiSlot;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.components.Button;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.network.chat.Component;

public class GuiScreenBase extends AbstractContainerScreen<GuiContainerBase> {

	private static final ResourceLocation	GUI_ICONS	= new ResourceLocation("routerreborn", "textures/gui/icons.png");
	private static final ResourceLocation	GUI_TEXTURE	= new ResourceLocation("routerreborn", "textures/gui/libgui.png");
	private static final int				tabHeight	= 20;
	private static final int				tabWidth	= 21;

	@SuppressWarnings("deprecation")
	public static void drawRect(int left, int top, int right, int bottom, int color) {
		if (left < right) {
			final int i = left;
			left = right;
			right = i;
		}

		if (top < bottom) {
			final int j = top;
			top = bottom;
			bottom = j;
		}

		final float			f3				= (color >> 24 & 255) / 255.0F;
		final float			f				= (color >> 16 & 255) / 255.0F;
		final float			f1				= (color >> 8 & 255) / 255.0F;
		final float			f2				= (color & 255) / 255.0F;
		final Tesselator	tessellator		= Tesselator.getInstance();
		final BufferBuilder	bufferbuilder	= tessellator.getBuilder();
		GlStateManager._enableBlend();
		GlStateManager._disableTexture();
		GlStateManager._color4f(f, f1, f2, f3);
		bufferbuilder.begin(7, DefaultVertexFormat.POSITION);
		bufferbuilder.vertex(left, bottom, 0.0D).endVertex();
		bufferbuilder.vertex(right, bottom, 0.0D).endVertex();
		bufferbuilder.vertex(right, top, 0.0D).endVertex();
		bufferbuilder.vertex(left, top, 0.0D).endVertex();
		tessellator.end();
		GlStateManager._enableTexture();
		GlStateManager._disableBlend();
	}

	private int	activeTab		= 0;
	int			bk				= new Color(150, 150, 150).getRGB();
	int			cornerBorder	= new Color(155, 155, 155).getRGB();
	int			darkBorder		= new Color(80, 80, 80).getRGB();

	int			lightBorder		= new Color(255, 255, 255).getRGB();

	public GuiScreenBase(GuiContainerBase screenContainer, Inventory inv, Component titleIn) {
		super(screenContainer, inv, titleIn);

	}

	@SuppressWarnings("deprecation")
	public void draw3DBorder(int x, int y, int width, int height, boolean sunken, boolean filled) {

		final int	darkBorder		= new Color(80, 80, 80).getRGB();
		final int	lightBorder		= new Color(255, 255, 255).getRGB();
		final int	cornerBorder	= new Color(155, 155, 155).getRGB();
		final int	bk				= new Color(150, 150, 150).getRGB();

		final int	guiLeft			= (this.width - this.imageWidth) / 2;
		final int	guiTop			= (this.height - this.imageHeight) / 2;

		final int	x1				= (guiLeft + x) * 2;
		final int	y1				= (guiTop + y) * 2;
		final int	x2				= x1 + (width * 2);
		final int	y2				= y1 + (height * 2);

		GL11.glPushMatrix();
		GL11.glScalef(0.5f, 0.5f, 1.0f);
		if (filled)
			drawRect(x1, y1, x2, y2, bk);

		drawRect(x1, y1 - 1, x1 - 1, y2 + 1, sunken ? darkBorder : lightBorder);
		drawRect(x1, y1, x2, y1 - 1, sunken ? darkBorder : lightBorder);

		drawRect(x1, y2, x2, y2 + 1, sunken ? lightBorder : darkBorder);
		drawRect(x2, y1 - 1, x2 + 1, y2 + 1, sunken ? lightBorder : darkBorder);

		drawRect(x1, y2, x1 - 1, y2 + 1, cornerBorder);
		drawRect(x2, y1, x2 + 1, y1 - 1, cornerBorder);

		GL11.glPopMatrix();
		GlStateManager._color4f(1, 1, 1, 1);
	}

	private void DrawActiveTabBK(int index) {
		final int	k	= (this.width - this.imageWidth) / 2;
		final int	l	= (this.height - this.imageHeight) / 2;

		if (index > 6)
			this.drawTexturedModalRect(k + ((index - 7) * (tabWidth + 2)), l + this.imageHeight - 3, 232, 24, GuiScreenBase.tabWidth + 3, GuiScreenBase.tabHeight + 3);
		else
			this.drawTexturedModalRect(k + (index * (tabWidth + 2)), l, 232, 0, GuiScreenBase.tabWidth + 2, GuiScreenBase.tabHeight + 3);
	}

	@SuppressWarnings("deprecation")
	public void drawBurnBar(int x, int y, int max, int val, boolean bkOnly) {
		final int	Left	= (this.width - this.imageWidth) / 2;
		final int	Top		= (this.height - this.imageHeight) / 2;
		Minecraft.getInstance().getTextureManager().bindTexture(GUI_ICONS);

		GlStateManager._pushMatrix();
		GlStateManager._scalef(0.25f, 0.25f, 1.0f);
		this.drawTexturedModalRect((Left + x) * 4, (Top + y) * 4, 48, 0, 48, 48);
		GlStateManager._popMatrix();

		if (bkOnly)
			return;
		if (val <= 0 || max <= 0)
			return;

		final float	p	= (float) (max - val) / (float) max;
		int			w	= (int) (48 * p);

		w = 48 - w;

		int l = Left + x;
		l = l * 4;
		int t = Top + y;
		t = t * 4;

		GlStateManager._pushMatrix();
		GlStateManager._scalef(0.25f, 0.25f, 1.0f);
		this.drawTexturedModalRect(l, t + w, 0, w, 48, 48 - w);
		GlStateManager._popMatrix();
		GlStateManager._color4f(1, 1, 1, 1);
	}

	@SuppressWarnings("deprecation")
	public void drawEnergyBar(int x, int y, int width, int height, int maxEnergy, int storedEnergy) {

		if (storedEnergy > 0) {
			final float	per	= (float) storedEnergy / (float) maxEnergy;
			final int	si	= (int) (height * per);
			this.drawFilledRect(x, y + (height - si), width, height - (height - si), new Color(150, 0, 0).getRGB(), new Color(150, 0, 0).getRGB());
		}
		// draw3DBorder(9, 27, 12, 52, false, false);
		this.draw3DBorder(x, y, width, height, true, false);
		GlStateManager._color4f(1, 1, 1, 1);
	}

	@SuppressWarnings("deprecation")
	public void drawFilledRect(int x, int y, int width, int height, int borderColor, int fillColor) {

		final int	guiLeft	= (this.width - this.imageWidth) / 2;
		final int	guiTop	= (this.height - this.imageHeight) / 2;

		final int	x1		= (guiLeft + x) * 2;
		final int	y1		= (guiTop + y) * 2;
		final int	x2		= x1 + (width * 2);
		final int	y2		= y1 + (height * 2);

		GL11.glPushMatrix();
		GL11.glScalef(0.5f, 0.5f, 1.0f);
		drawRect(x1, y1, x2, y2, fillColor);

		drawRect(x1, y1 - 1, x1 - 1, y2 + 1, borderColor);
		drawRect(x1, y1, x2, y1 - 1, borderColor);

		drawRect(x1, y2, x2, y2 + 1, borderColor);
		drawRect(x2, y1 - 1, x2 + 1, y2 + 1, borderColor);

		// drawRect(x1, y2, x1 - 1, y2 + 1, borderColor);
		// drawRect(x2, y1, x2 + 1, y1 - 1, borderColor);

		GL11.glPopMatrix();
		GlStateManager._color4f(1, 1, 1, 1);
	}

	@SuppressWarnings("deprecation")
	@Override
	protected void renderBg(MatrixStack matrixStack, float partialTicks, int mouseX, int mouseY) {
		this.renderBackground(matrixStack);

		GlStateManager._color4f(1, 1, 1, 1);
		this.minecraft.getTextureManager().bindTexture(GUI_TEXTURE);
		final int	left	= (this.width - this.imageWidth) / 2;
		final int	top		= (this.height - this.imageHeight) / 2;

		final int	ySize	= this.imageHeight;
		this.blit(matrixStack, left, top, 0, 0, this.imageWidth, ySize);

		GlStateManager._color4f(1, 1, 1, 1);

		for (int i = 0; i < this.container.modules.size(); i++)
			if (i != this.activeTab)
				this.DrawInactiveTabBK(i);

		if (this.container.modules.size() > 0) {
			this.DrawActiveTabBK(this.activeTab);

			this.getActiveModule().drawBackground(matrixStack, this, this.container);
		}

		for (final Slot s : this.container.slots)
			if (s instanceof GuiSlot && ((GuiSlot) s).isVisible())
				this.drawSlot(left, top, s.x, s.y);

		GlStateManager._color4f(1, 1, 1, 1);

	}

	@Override
	protected void renderLabels(MatrixStack matrixStack, int mouseX, int mouseY) {

		for (int i = 0; i < this.container.modules.size(); i++)
			this.DrawTabIcon(i);

		if (this.container.modules.size() > 0)
			this.getActiveModule().drawForeground(matrixStack, mouseX, mouseY, this, this.container);

		// All this does is render the text "Inventory" and the GuiName at top
		// super.renderLabels(matrixStack, mouseX, mouseY);
	}

	private void DrawInactiveTabBK(int index) {
		final int	k	= (this.width - this.imageWidth) / 2;
		final int	l	= (this.height - this.imageHeight) / 2;

		if (index > 6)
			this.drawTexturedModalRect(k + ((index - 7) * (tabWidth + 2)), l + this.imageHeight - 1, 232, 24 + 2, GuiScreenBase.tabWidth + 3, GuiScreenBase.tabHeight - 1);
		else
			this.drawTexturedModalRect(k + (index * (tabWidth + 2)), l, 232, 0, GuiScreenBase.tabWidth + 2, GuiScreenBase.tabHeight);
	}

	@SuppressWarnings("deprecation")
	private void drawItemStack2(ItemStack stack, int x, int y) {
		// GlStateManager._pushLightingAttributes();
		GlStateManager._pushMatrix();

		GlStateManager._translatef(0.0F, 0.0F, 32.0F);
		// this.blitOffset = 200;
		this.itemRenderer.blitOffset = 200.0F;
		net.minecraft.client.gui.Font font = stack.getItem().getFont(stack);
		if (font == null)
			font = this.font;

		Lighting.turnBackOn();
		GlStateManager._enableDepthTest();
		GlStateManager._color4f(1.0F, 1.0F, 1.0F, 1.0F);

		this.itemRenderer.renderAndDecorateItem(stack, x, y);
		// this.blitOffset = 0;
		this.itemRenderer.blitOffset = 0.0F;
		Lighting.turnOff();
		GlStateManager._color4f(1.0F, 1.0F, 1.0F, 1.0F);
		GlStateManager._popMatrix();
		// GlStateManager._popAttributes();

	}

	@SuppressWarnings("deprecation")
	public void drawProgressBar(int x, int y, int max, int val, boolean bkOnly) {
		final int	Left	= (this.width - this.imageWidth) / 2;
		final int	Top		= (this.height - this.imageHeight) / 2;
		Minecraft.getInstance().getTextureManager().bindTexture(GUI_ICONS);
		GlStateManager._color4f(1, 1, 1, 1);
		GlStateManager._pushMatrix();
		GlStateManager._scalef(0.25f, 0.25f, 1.0f);
		this.drawTexturedModalRect((Left + x) * 4, (Top + y) * 4, 96, 48, 96, 48);
		GlStateManager._popMatrix();

		if (val > 0 && !bkOnly) {

			final float per = (float) val / (float) max;

			GlStateManager._pushMatrix();
			GlStateManager._scalef(0.25f, 0.25f, 1.0f);
			this.drawTexturedModalRect((Left + x) * 4, (Top + y) * 4, 0, 48, (int) (96 * per), 48);
			GlStateManager._popMatrix();
		}
		GlStateManager._color4f(1, 1, 1, 1);

	}

	private void drawSlot(int left, int top, int xPos, int yPos) {
		int x1, x2, y1, y2;

		x1 = (left + xPos) * 2;
		y1 = (top + yPos) * 2;
		x2 = x1 + 32;
		y2 = y1 + 32;

		// gui.itemRender.renderIcon(p_94149_1_, p_94149_2_, p_94149_3_, p_94149_4_, p_94149_5_);

		GL11.glPushMatrix();
		GL11.glScalef(0.5f, 0.5f, 1.0f);
		drawRect(x1, y1, x2, y2, this.bk);

		drawRect(x1, y1 - 1, x1 - 1, y2 + 1, this.darkBorder);
		drawRect(x1, y1, x2, y1 - 1, this.darkBorder);

		drawRect(x1, y2, x2, y2 + 1, this.lightBorder);
		drawRect(x2, y1 - 1, x2 + 1, y2 + 1, this.lightBorder);

		drawRect(x1, y2, x1 - 1, y2 + 1, this.cornerBorder);
		drawRect(x2, y1, x2 + 1, y1 - 1, this.cornerBorder);

		// gui.drawTexturedModalRect(width + (xpos - 2) + (space * i) + (((16 * 2)) * (i)), height + (ypos - 2), 0, 202, 36, 36);
		GL11.glPopMatrix();
	}

	private void DrawTabIcon(int index) {

		if (index >= this.container.modules.size())
			return;
		final GuiModuleClient tab = (GuiModuleClient) this.container.modules.get(index);

		if (index > 6)
			this.drawItemStack2(tab.GetItem(), 1 + ((index - 7) * (tabWidth + 2)) + 3, this.imageHeight - 1);
		else
			this.drawItemStack2(tab.GetItem(), 1 + (index * (tabWidth + 2)) + 3, 3);
	}

	public void drawTexturedModalRect(int x, int y, int textureX, int textureY, int width, int height) {
		// float f = 0.00390625F;
		// float f1 = 0.00390625F;
		final Tesselator	tessellator		= Tesselator.getInstance();
		final BufferBuilder	bufferbuilder	= tessellator.getBuilder();
		bufferbuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
		bufferbuilder.vertex(x + 0, y + height, 0.0D).uv(((textureX + 0) * 0.00390625F), ((textureY + height) * 0.00390625F)).endVertex();
		bufferbuilder.vertex(x + width, y + height, 0.0D).uv(((textureX + width) * 0.00390625F), ((textureY + height) * 0.00390625F)).endVertex();
		bufferbuilder.vertex(x + width, y + 0, 0.0D).uv(((textureX + width) * 0.00390625F), ((textureY + 0) * 0.00390625F)).endVertex();
		bufferbuilder.vertex(x + 0, y + 0, 0.0D).uv(((textureX + 0) * 0.00390625F), ((textureY + 0) * 0.00390625F)).endVertex();
		tessellator.end();

	}

	private GuiModuleComon getActiveModule() {

		if (this.activeTab > this.container.modules.size() - 1) {
			this.activeTab = this.container.modules.size() - 1;

			this.container.modules.get(this.activeTab).showTitle(this.container);
		}
		return this.container.modules.get(this.activeTab);

	}

	private int getTabFromCoord(double x, double y) {
		final int	k	= (this.width - this.imageWidth) / 2;
		final int	l	= (this.height - this.imageHeight) / 2;

		int			yi	= l;								// + this.imageHeight - 3;
		int			xi	= 0;

		for (int index = 0; index < 7; index++) {
			xi = k + (index * (tabWidth + 2));

			if (x > xi)
				if (x < xi + tabWidth)
					if (y > yi)
						if (y < yi + tabHeight)
							return index;
		}

		yi = l + this.imageHeight - 3;
		for (int index = 7; index < 11; index++) {
			xi = k + ((index - 7) * (tabWidth + 2));

			if (x > xi)
				if (x < xi + tabWidth)
					if (y > yi)
						if (y < yi + tabHeight)
							return index;
		}

		return -1;
	}

	@Override
	protected void slotClicked(Slot slotIn, int slotId, int mouseButton, ClickType type) {
		if (slotIn != null)
			slotId = slotIn.index;

		this.minecraft.gameMode.handleInventoryMouseClick(this.container.containerId, slotId, mouseButton, type, this.minecraft.player);
	}

	@Override
	protected void init() {
		super.init();

		for (final GuiModuleComon mod : this.container.modules)
			((GuiModuleClient) mod).initScreen(this);

		this.activeTab = 0;

		for (final GuiModuleComon module : this.container.modules)
			module.hide(this.container);

		// modules.get(t).showTitle(this);;

		if (this.container.modules.size() > 0)
			this.container.modules.get(0).showTitle(this.container);

	}

	@Override
	public boolean mouseClicked(double x, double y, int button) {

		if (button == 0) {
			final int i = this.getTabFromCoord(x, y);
			if (i > -1)
				if (i < this.container.modules.size() && i != this.activeTab) {
					this.container.modules.get(this.activeTab).hide(this.container);
					this.activeTab = i;
					this.container.modules.get(this.activeTab).showTitle(this.container);
					Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
					return true;
				}
		}
		// container.hidePlayerSlots();
		return super.mouseClicked(x, y, button);
	}

	public void registerButton(Button button) {
		this.addButton(button);
	}

	public void removeModule(GuiModuleClient guiModuleClient, Direction side) {
		this.removeModule(guiModuleClient, side, false);
	}

	public void removeModule(GuiModuleClient guiModuleClient, Direction side, boolean dontShow) {
		guiModuleClient.hide(this.container);
		this.container.modules.remove(guiModuleClient);
		for (final GuiModuleComon mod : this.container.modules)
			mod.hide(this.container);
		if (!dontShow)
			this.getActiveModule().showTitle(this.container);
	}

	public void removeModule(String modId, Direction side, boolean show) {
		final List<GuiModuleComon> lst = new ArrayList<GuiModuleComon>();
		for (final GuiModuleComon mod : this.container.modules)
			if (mod.getModuleID().equalsIgnoreCase(modId))
				lst.add(mod);

		for (final GuiModuleComon mod : lst)
			this.removeModule((GuiModuleClient) mod, side, true);
		if (show)
			this.getActiveModule().showTitle(this.container);
	}

	@Override
	public void render(MatrixStack matrixStack, int p_render_1_, int p_render_2_, float p_render_3_) {
		super.render(matrixStack, p_render_1_, p_render_2_, p_render_3_);
		this.renderTooltip(matrixStack, p_render_1_, p_render_2_);
	}

}
