package com.tomevoll.routerreborn.gui.craftgrid.beta;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.tomevoll.routerreborn.gui.block.container.ContainerScrolling;
import com.tomevoll.routerreborn.gui.widget.FlatButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ImageButton;
import com.mojang.blaze3d.vertex.BufferBuilder;
import net.minecraft.client.renderer.MultiBufferSource;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.world.item.TooltipFlag;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.RecipeHolder;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.Util;
import net.minecraft.util.Mth;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.TranslatableComponent;
import org.lwjgl.opengl.GL11;

import javax.annotation.Nullable;
import java.awt.*;
import java.util.Comparator;
import java.util.Locale;
import java.util.Objects;

public class ScreenGridBase extends AbstractContainerScreen<ContainerGridBase> implements RecipeUpdateListener {
    private boolean         isScrolling;
    private EditBox searchField;
    private boolean         mouseOutside;
    private boolean         field_195377_F;
    private int lastClickButton;
    private long lastClickTime;
    private boolean ignoreMouseUp;
    private final RecipeBookComponent recipeBookGui = new RecipeBookComponent();
    private boolean widthTooNarrow;
    private static final ResourceLocation RECIPE_BUTTON_TEXTURE = new ResourceLocation("textures/gui/recipe_button.png");
    private FlatButton btnClear;

    public ScreenGridBase(ContainerGridBase screenContainer, Inventory inv, Component titleIn) {
        super(screenContainer, inv, titleIn);
        inv.player.containerMenu = this.container;
        this.passEvents = true;
        this.imageHeight = 136;
        this.imageWidth = 178;

        container.scrollTo(0);
   }

    protected void init() {
        super.init();
        this.widthTooNarrow = this.width < 379;
        this.recipeBookComponent.init(this.width, this.height, this.minecraft, this.widthTooNarrow, this.container);
        this.leftPos = this.recipeBookComponent.updateScreenPosition(this.widthTooNarrow, this.width, this.imageWidth);
        this.children.add(this.recipeBookComponent);
        this.setInitialFocus(this.recipeBookComponent);
        this.addButton(new ImageButton(this.leftPos + 5, this.height / 2 - 3, 20, 18, 0, 0, 19, RECIPE_BUTTON_TEXTURE, (button) -> {
            this.recipeBookComponent.initVisuals(this.widthTooNarrow);
            this.recipeBookComponent.toggleVisibility();
            this.leftPos = this.recipeBookComponent.updateScreenPosition(this.widthTooNarrow, this.width, this.imageWidth);
            ((ImageButton)button).setPosition(this.leftPos + 5, this.height / 2 - 3);
            searchField.x = this.leftPos + 72 + 9;
            btnClear.x = guiLeft + 85;
        }));


        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        this.searchBox = new EditBox(this.font, this.leftPos + 72 + 9, this.topPos - 40, 88, 9, new TranslatableComponent("itemGroup.search"));
        this.searchBox.setMaxLength(50);
        this.searchBox.setBordered(true);
        this.searchBox.setVisible(false);
        this.searchBox.setTextColor(16777215);
        this.children.add(this.searchBox);
        searchField.setCanLoseFocus(true);
        this.selectTab();
        // this.minecraft.player.container.removeSlotListener(this.listener);
        // this.listener = new CreativeCraftingListener(this.minecraft);
        // this.minecraft.player.container.addListener(this.listener);
        refreshSearchResults(true);
        this.btnClear = new FlatButton(guiLeft + 85, this.height / 2 - 3 -18, 7,7, -1,0,"X", button ->
        {
            container.clearCraftingGrid(this.inventory.player);

        });
           btnClear.allowTooltip(false);
        addButton(btnClear);


    }

    public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {

        super.render(matrixStack, mouseX, mouseY, partialTicks);

        this.renderBackground(matrixStack);


        // matrixStack.scale(0.5f, 0.5f, 1);

        if (this.recipeBookComponent.isVisible() && this.widthTooNarrow) {
            this.renderBg(matrixStack, partialTicks, mouseX, mouseY);
            this.recipeBookComponent.render(matrixStack, mouseX, mouseY, partialTicks);
        } else {
            this.recipeBookComponent.render(matrixStack, mouseX, mouseY, partialTicks);
            super.render(matrixStack, mouseX, mouseY, partialTicks);
            this.recipeBookComponent.renderGhostRecipe(matrixStack, this.leftPos, this.topPos, true, partialTicks);
        }


        for (GridSlot slot : container.gridSlots) {
           if(slot.isInWorldBounds())  renderSlot(matrixStack, slot, mouseX, mouseY);
        }

        RenderSystem._color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.renderTooltip(matrixStack, mouseX, mouseY);
        this.recipeBookComponent.renderTooltip(matrixStack, this.leftPos, this.topPos, mouseX, mouseY);

    }

    private void renderSlot(MatrixStack matrixStack, GridSlot slot, float mouseX, float mouseY) {
            int       i         = slot.x + guiLeft;
            int       j         = slot.y + guiTop;
            ItemStack itemstack = slot.getItem();
            if (itemstack.isEmpty())
                return;
            String s = null;
            RenderSystem._pushMatrix();
            this.setBlitOffset(50);
            this.itemRenderer.blitOffset = 50.0F;
            RenderSystem._pushMatrix();
            RenderSystem._translatef(0, 0, getBlitOffset());
            RenderSystem._enableDepthTest();
            this.itemRenderer.renderAndDecorateItem(this.minecraft.player, itemstack, i, j);
            RenderSystem._popMatrix();

        this.setBlitOffset(-300);
        this.itemRenderer.blitOffset = -300.0F;

     //  RenderSystem._translatef(0, 0, getBlitOffset());
            this.renderGuiItemDecorations(this.font, itemstack, i, j, s);
            this.itemRenderer.blitOffset = 0F;


            if (this.isHovering(slot, (double) mouseX, (double) mouseY)) {
                this.hoveredSlot = null;
                RenderSystem._enableDepthTest();
                int j1 = slot.x;
                int k1 = slot.y;
                RenderSystem._colorMask(true, true, true, false);
                int slotColor = this.getSlotColor(0);
                this.setBlitOffset(350);
                RenderSystem._translatef(0, 0, getBlitOffset());
                this.drawFilledRect(j1, k1, 16, 16, 0, slotColor);
                // this.fillGradient(matrixStack, j1, k1, j1 + 16, k1 + 16, slotColor, slotColor);
                RenderSystem._colorMask(true, true, true, true);
                renderTooltip(matrixStack,itemstack,(int)mouseX,(int)mouseY);
                // RenderSystem._enableDepthTest();
            }
            this.setBlitOffset(0);
            RenderSystem._popMatrix();

    }
    protected void renderTooltip(MatrixStack matrixStack, ItemStack itemStack, int mouseX, int mouseY) {

        super.renderTooltip(matrixStack, itemStack, mouseX, mouseY);

    }

    public void renderGuiItemDecorations(Font fr, ItemStack stack, int xPosition, int yPosition, @Nullable String text) {
        if (!stack.isEmpty()) {
            MatrixStack matrixstack = new MatrixStack();

            String      s           = text == null ? String.valueOf(stack.getCount()) : text;
            if (!InputConstants.isKeyDown(minecraft.getWindow().getWindow(), 340) && !InputConstants.isKeyDown(minecraft.getWindow().getWindow(), 344)) {

                if (stack.getCount() > 1000000)
                    s = ((int) Math.floor(stack.getCount() / 1000000)) + "M";
                else if (stack.getCount() < 1000000 && stack.getCount() > 10000)
                    s = ((int) Math.floor(stack.getCount() / 1000)) + "k";
            }
            matrixstack.translate(0.0D, 0.0D, (double) (this.blitOffset + 200.0F));
            MultiBufferSource.Impl irendertypebuffer$impl = MultiBufferSource.immediateWithBuffers(Tesselator.getInstance().getBuffer());
            matrixstack.pushPose();
            matrixstack.translate((float) (xPosition + 18 - 2), (float) (yPosition + 6 + 6), 0);
            matrixstack.pushPose();
            matrixstack.scale(0.5f, 0.5f, 0.5f);

            fr.drawInBatch(s, -fr.width(s), 0, 16777215, true, matrixstack.lastOf().getMatrix(), irendertypebuffer$impl, false, 0, 15728880);
            matrixstack.popPose();
            matrixstack.popPose();

            irendertypebuffer$impl.finish();

            if (stack.getItem().showDurabilityBar(stack)) {
                RenderSystem._disableDepthTest();
                RenderSystem._disableTexture();
                RenderSystem._disableAlphaTest();
                RenderSystem._disableBlend();
                Tesselator   tessellator   = Tesselator.getInstance();
                BufferBuilder bufferbuilder = tessellator.getBuffer();
                double        health        = stack.getItem().getDurabilityForDisplay(stack);
                int           i             = Math.round(13.0F - (float) health * 13.0F);
                int           j             = stack.getItem().getRGBDurabilityForDisplay(stack);
                this.end(bufferbuilder, xPosition + 2, yPosition + 13, 13, 2, 0, 0, 0, 255);
                this.end(bufferbuilder, xPosition + 2, yPosition + 13, i, 1, j >> 16 & 255, j >> 8 & 255, j & 255, 255);
                RenderSystem._enableBlend();
                RenderSystem._enableAlphaTest();
                RenderSystem._enableTexture();
                RenderSystem._enableDepthTest();
            }

            LocalPlayer clientplayerentity = Minecraft.getInstance().player;
            float              f3                 = clientplayerentity == null ? 0.0F : clientplayerentity.getCooldowns().getCooldown(stack.getItem(), Minecraft.getInstance().getFrameTime());
            if (f3 > 0.0F) {
                RenderSystem._disableDepthTest();
                RenderSystem._disableTexture();
                RenderSystem._enableBlend();
                RenderSystem.defaultBlendFunc();
                Tesselator   tessellator1   = Tesselator.getInstance();
                BufferBuilder bufferbuilder1 = tessellator1.getBuffer();
                this.end(bufferbuilder1, xPosition, yPosition + Mth.floor(16.0F * (1.0F - f3)), 16, Mth.ceil(16.0F * f3), 255, 255, 255, 127);
                RenderSystem._enableTexture();
                RenderSystem._enableDepthTest();
            }

        }
    }
    int bk           = new Color(150, 150, 150).getRGB();
    int cornerBorder = new Color(155, 155, 155).getRGB();
    int darkBorder   = new Color(80, 80, 80).getRGB();

    int lightBorder  = new Color(255, 255, 255).getRGB();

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

        final float         f3            = (color >> 24 & 255) / 255.0F;
        final float         f             = (color >> 16 & 255) / 255.0F;
        final float         f1            = (color >> 8 & 255) / 255.0F;
        final float         f2            = (color & 255) / 255.0F;
        final Tesselator   tessellator   = Tesselator.getInstance();
        final BufferBuilder bufferbuilder = tessellator.getBuffer();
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

    @SuppressWarnings("deprecation")
    public void drawFilledRect(int x, int y, int width, int height, int borderColor, int fillColor) {

      //  final int guiLeft = (this.width - this.imageWidth) / 2;
       // final int guiTop  = (this.height - this.imageHeight) / 2;

        final int x1      = (guiLeft + x) * 2;
        final int y1      = (guiTop + y) * 2;
        final int x2      = x1 + (width * 2);
        final int y2      = y1 + (height * 2);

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
    public void draw3DBorder(int x, int y, int width, int height, boolean sunken, boolean filled) {

        final int darkBorder   = new Color(80, 80, 80).getRGB();
        final int lightBorder  = new Color(255, 255, 255).getRGB();
        final int cornerBorder = new Color(155, 155, 155).getRGB();
        final int bk           = new Color(150, 150, 150).getRGB();
        final int bk2          = new Color(210, 210, 210).getRGB();

       // final int guiLeft      = (this.width - this.imageWidth) / 2;
       // final int guiTop       = (this.height - this.imageHeight) / 2;

        final int x1           = (guiLeft + x) * 2;
        final int y1           = (guiTop + y) * 2;
        final int x2           = x1 + (width * 2);
        final int y2           = y1 + (height * 2);

        GL11.glPushMatrix();
        GL11.glScalef(0.5f, 0.5f, 1.0f);
        if (filled)
            drawRect(x1, y1, x2, y2, sunken ? bk : bk2);

        drawRect(x1, y1 - 1, x1 - 1, y2 + 1, sunken ? darkBorder : lightBorder);
        drawRect(x1, y1, x2, y1 - 1, sunken ? darkBorder : lightBorder);

        drawRect(x1, y2, x2, y2 + 1, sunken ? lightBorder : darkBorder);
        drawRect(x2, y1 - 1, x2 + 1, y2 + 1, sunken ? lightBorder : darkBorder);

        drawRect(x1, y2, x1 - 1, y2 + 1, cornerBorder);
        drawRect(x2, y1, x2 + 1, y1 - 1, cornerBorder);

        GL11.glPopMatrix();
        GlStateManager._color4f(1, 1, 1, 1);
    }
    private void end(BufferBuilder renderer, int x, int y, int width, int height, int red, int green, int blue, int alpha) {
        renderer.begin(7, DefaultVertexFormat.POSITION_COLOR);
        renderer.vertex((double) (x + 0), (double) (y + 0), 0.0D).color(red, green, blue, alpha).endVertex();
        renderer.vertex((double) (x + 0), (double) (y + height), 0.0D).color(red, green, blue, alpha).endVertex();
        renderer.vertex((double) (x + width), (double) (y + height), 0.0D).color(red, green, blue, alpha).endVertex();
        renderer.vertex((double) (x + width), (double) (y + 0), 0.0D).color(red, green, blue, alpha).endVertex();
        Tesselator.getInstance().end();
    }
    float zLevel = 100;
    private boolean isHovering(GridSlot slotIn, double mouseX, double mouseY) {
        return this.isHovering(slotIn.x, slotIn.y, 16, 16, mouseX, mouseY);
    }

    public void resize(Minecraft minecraft, int width, int height) {
        String s = this.searchBox.getValue();
        super.resize(minecraft,width,height);
       // this.init(minecraft, width, height);
        this.searchBox.setValue(s);
        this.refreshSearchResults(false);
    }
    public boolean charTyped(char codePoint, int modifiers) {
        if(!this.searchBox.isFocused())if(recipeBookGui.charTyped(codePoint, modifiers)) return true;
        else searchField.setFocus(true);


        if (this.ignoreTextInput) {
            return false;

        } else {

                String s = this.searchBox.getValue();
                if (this.searchBox.charTyped(codePoint, modifiers)) {
                    if (!Objects.equals(s, this.searchBox.getValue())) {
                        this.refreshSearchResults(true);
                    }

                    return true;
                } else {
                    return false;
                }
       }
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if(!this.searchBox.isFocused())
            if(recipeBookGui.keyPressed(keyCode,scanCode,modifiers)) return true;
        this.ignoreTextInput = false;

        boolean flag  = hoveredSlot != null && this.hoveredSlot.hasItem();
        boolean flag1 = InputConstants.getKey(keyCode, scanCode).getNumericKeyValue().isPresent();
        if (flag && flag1 && this.checkHotbarKeyPressed(keyCode, scanCode)) {
            this.ignoreTextInput = true;
            return true;
        } else {

            String s = this.searchBox.getValue();
            if (this.searchBox.keyPressed(keyCode, scanCode, modifiers)) {
                if (!Objects.equals(s, this.searchBox.getValue())) {
                    this.refreshSearchResults(true);
                }

                return true;
            } else {
                return this.searchBox.isFocused() && this.searchBox.isVisible() && keyCode != 256 ? true : super.keyPressed(keyCode, scanCode, modifiers);
            }
        }

    }

    private void refreshSearchResults(boolean resetScroll) {
        (this.container).gridItemsView.clear();

        container.gridItemsView.addAll(container.gridItems);
        // tab.fill(container.items);

        if (!this.searchBox.getValue().isEmpty()) {
            // TODO: Make this a SearchTree not a manual search
            String                        search = this.searchBox.getValue().toLowerCase(Locale.ROOT);
            java.util.Iterator<GridItem> itr    = container.gridItemsView.iterator();
            while (itr.hasNext()) {
                GridItem grid   = itr.next();
                ItemStack stack = grid.getItem();
                boolean   matches = false;
                if (!stack.isEmpty())
                    for (Component line : stack.getTooltipLines(this.minecraft.player, this.minecraft.options.advancedItemTooltips ? TooltipFlag.TooltipFlags.ADVANCED : TooltipFlag.TooltipFlags.NORMAL)) {
                        if (ChatFormatting.stripFormatting(line.getString()).toLowerCase(Locale.ROOT).contains(search)) {
                            matches = true;
                            break;
                        }
                    }
                if (!matches)
                    itr.remove();
            }
            container.gridItemsView.sort(Comparator.comparingInt(item -> ((GridItem)item).getItem().getCount()).reversed());


        } else {
            java.util.Iterator<GridItem> itr = container.gridItemsView.iterator();
            while (itr.hasNext()) {
                GridItem grid = itr.next();
                if (grid.getItem().isEmpty())
                    itr.remove();
            }
            container.gridItemsView.sort(Comparator.comparingInt(item -> ((GridItem)item).getItem().getCount()).reversed());
        }

        if (resetScroll) {

            this.container.scrollOffs = 0.0F;
            container.scrollTo(0.0F);
        } else
            container.scrollTo(this.container.scrollOffs);
        return;

    }
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        this.ignoreTextInput = false;
        return super.keyReleased(keyCode, scanCode, modifiers);
    }
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        searchField.mouseClicked(mouseX,mouseY,button);


        long i = Util.getMillis();
        if (button == 0) {
            if (this.isScrollBarHit(mouseX, mouseY)) {
                this.isScrolling = this.canScroll();
                return true;
            }
        }
        if((button == 0 || button == 1))
        {
            for(GridSlot slot : container.gridSlots)
            {
                if(isPointInRegion(slot.x,slot.y,16,16,mouseX,mouseY))
                {
                    container.GridItemClick((int)mouseX,(int)mouseY,slot.getGridItem(), hasShiftDown() ? ClickType.QUICK_MOVE : ClickType.PICKUP, getMinecraft().player, button);
                    this.lastClickTime = i;
                    this.lastClickButton = button;
                    this.skipNextRelease = true;

                    return true;
                }

            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }



    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            this.isScrolling = false;

        }

        if(ignoreMouseUp)
        {
            this.skipNextRelease = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }
    private boolean canScroll() {
        return this.container.canScroll();
    }


    public void tick() {
        this.recipeBookComponent.tick();
        if (this.searchBox != null) {
            this.searchBox.tick();
        }

        if (container.isDirty()) {
           refreshSearchResults(false);
            recipeBookGui.recipesUpdated();
        }
    }

    private void selectTab() {

        this.container.gridItemsView.clear();
        this.container.gridItemsView.addAll(container.gridItems);

        if (this.searchBox != null) {

            this.searchBox.setVisible(true);
            this.searchBox.setCanLoseFocus(true);
            this.searchBox.setFocus(true);

            // this.searchBox.setWidth(50);

            this.refreshSearchResults(true);

        }

        this.container.scrollOffs = 0.0F;
        this.container.scrollTo(0.0F);
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (!this.canScroll()) {
            return false;
        } else {
            int i = ((this.container).gridItemsView.size() + 9 - 1) / 9 - this.container.gridRows;
            this.container.scrollOffs = (float) ((double) this.container.scrollOffs - delta / (double) i);
            this.container.scrollOffs = Mth.clamp(this.container.scrollOffs, 0.0F, 1.0F);
            this.container.scrollTo(this.container.scrollOffs);
            return true;
        }
    }



    protected void slotClicked(@Nullable Slot slotIn, int slotId, int mouseButton, ClickType type) {
            this.searchBox.moveCursorToEnd();
            this.searchBox.setHighlightPos(0);

            super.slotClicked(slotIn,slotId,mouseButton,type);
    }

    protected boolean isScrollBarHit(double x, double y) {
        int i  = this.leftPos;
        int j  = this.topPos;
        int k  = i + 172;
        int l  = j - 27;
        int i1 = k + 14;
        int j1 = l + 90 - 18;

        return x >= (double) k && y >= (double) l && x < (double) i1 && y < (double) j1;
    }

    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.isScrolling) {
            int i = this.topPos - 27;
            int j = i + 90 - 18;
            this.container.scrollOffs = ((float) mouseY - (float) i - 7.5F) / ((float) (j - i) - 15.0F);
            this.container.scrollOffs = Mth.clamp(this.container.scrollOffs, 0.0F, 1.0F);
            this.container.scrollTo(this.container.scrollOffs);
            return true;
        } else {
            return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
        }
    }

    protected boolean isMouseOverGrid(double x, double y) {

        boolean insidex = x > container.gridSlots.get(0).x && x < container.gridSlots.get(8).x + 18;
        boolean insidey = y > container.gridSlots.get(0).y && y < container.gridSlots.get(35).y + 18;

        return insidex && insidey;
    }

    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeftIn, int guiTopIn, int mouseButton) {

        float left = 4;
        float top = 0 - (this.imageHeight / 3);
        float right = left + this.imageWidth - 8;
        float bottom = top + this.imageHeight + ((this.imageHeight / 3) * 2);

        boolean flag = mouseX-guiLeft < (double) left || mouseY-guiTop < (double) top || mouseX-guiLeft >= (double) right || mouseY-guiTop >= (double) bottom;
        this.mouseOutside = flag;// && !this.isMouseOverGrid(mouseX, mouseY);

        return this.mouseOutside;
    }

        @Override
    protected void renderBg(MatrixStack matrixStack, float partialTicks, int x, int y) {
            RenderSystem._color4f(1.0F, 1.0F, 1.0F, 1.0F);

            // this.blit(matrixStack, this.leftPos, this.topPos - (this.imageHeight / 3), 0, 0, this.imageWidth, this.imageHeight + ((this.imageHeight / 3) * 2));
            draw3DBorder(4, 0 - (this.imageHeight / 3), this.imageWidth - 8, this.imageHeight + ((this.imageHeight / 3) * 2), false, true);
            draw3DBorder(this.imageWidth - 8 + 4, 0 - (this.imageHeight / 3), 14, 92, false, true);
            drawFilledRect(this.imageWidth - 8 + 4 - 1, 0 - (this.imageHeight / 3) +1, 14, 90, new Color(210, 210, 210).getRGB(), new Color(210, 210, 210).getRGB());

            draw3DBorder(this.searchBox.x - this.leftPos, this.searchBox.y - this.topPos  - 2, this.searchBox.getWidth(), this.searchBox.getHeight() + 4, true, true);

            this.searchBox.setBordered(false);
            this.searchBox.render(matrixStack, x, y, partialTicks);
            RenderSystem._color4f(1.0F, 1.0F, 1.0F, 1.0F);
            int i =  172;
            int j = -27;
            int k = j + 90;
            minecraft.getTextureManager().bindTexture(CreativeModeTab.TAB_SEARCH.getTabsImage());
            draw3DBorder(172, -27, 12, (16*container.gridRows) + (2*(container.gridRows-1)), true, true);
            minecraft.getTextureManager().bindTexture(CreativeModeTab.TAB_SEARCH.getBackgroundImage());

            draw3DBorder(i+1, j +1  + (int) ((float) (k - j - 35) * this.container.scrollOffs),10,13, false, true);
            //blit(matrixStack, i, j + (int) ((float) (k - j - 35) * this.container.scrollOffs), 232 + 12, 0, 12, 15);

            for (Slot slot : container.slots) {
                if(slot instanceof ResultSlot)
                    draw3DBorder(slot.x-4, slot.y-4, 24, 24, true, true);
                else
                    draw3DBorder(slot.x, slot.y, 16, 16, true, true);
            }
            for (GridSlot slot : container.gridSlots) {
                draw3DBorder(slot.x, slot.y, 16, 16, true, true);
            }
    }

    @Override
    protected void renderLabels(MatrixStack matrixStack, int x, int y) {

    }

    @Override
    public void recipesUpdated() {

    }

    @Override
    public RecipeBookComponent getRecipeBookComponent() {
        return this.recipeBookComponent;
    }
}
