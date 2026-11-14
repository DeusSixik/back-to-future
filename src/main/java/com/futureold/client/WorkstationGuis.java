package com.futureold.client;

import java.util.List;

import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.futureold.FutureOld;
import com.futureold.block.BlockGrindstone;
import com.futureold.block.BlockStonecutter;

/** The stonecutter's and the grindstone's screens, as 26.3's StonecutterScreen and GrindstoneScreen. */
final class WorkstationGuis {

    private WorkstationGuis() {}

    static ResourceLocation texture(String path) {
        return new ResourceLocation(FutureOld.MOD_ID, "textures/" + path + ".png");
    }

    /** A whole sprite (its own texture) at a place. */
    static void sprite(net.minecraft.client.Minecraft mc, ResourceLocation tex, int x, int y, int w, int h) {
        mc.getTextureManager()
            .bindTexture(tex);
        // 26.3's GUI sprites are blended (their clear pixels are not black)
        org.lwjgl.opengl.GL11.glPushAttrib(org.lwjgl.opengl.GL11.GL_ENABLE_BIT | org.lwjgl.opengl.GL11.GL_COLOR_BUFFER_BIT);
        org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_BLEND);
        org.lwjgl.opengl.GL11.glBlendFunc(org.lwjgl.opengl.GL11.GL_SRC_ALPHA, org.lwjgl.opengl.GL11.GL_ONE_MINUS_SRC_ALPHA);
        Gui.func_146110_a(x, y, 0, 0, w, h, w, h);
        org.lwjgl.opengl.GL11.glPopAttrib();
    }

    static final class Cutter extends GuiContainer {

        private static final ResourceLocation BG = texture("gui/container/stonecutter");
        private static final ResourceLocation RECIPE = texture("gui/stonecutter/recipe");
        private static final ResourceLocation SELECTED = texture("gui/stonecutter/recipe_selected");
        private static final ResourceLocation HIGHLIGHTED = texture("gui/stonecutter/recipe_highlighted");
        private static final ResourceLocation SCROLLER = texture("gui/stonecutter/scroller");
        private static final ResourceLocation SCROLLER_OFF = texture("gui/stonecutter/scroller_disabled");
        private static final int LEFT = 52, TOP = 14, COLS = 4, ROWS = 3, W = 16, H = 18;

        private final BlockStonecutter.ContainerCutter menu;
        private final InventoryPlayer player;
        /** The first row shown; whether the scroller is held. */
        private int row;
        private boolean scrolling;

        Cutter(InventoryPlayer player, World world, int x, int y, int z) {
            super(new BlockStonecutter.ContainerCutter(player, world, x, y, z));
            this.menu = (BlockStonecutter.ContainerCutter) this.inventorySlots;
            this.player = player;
            this.ySize = 166;
        }

        private int rows() {
            return (this.menu.recipes()
                .size() + COLS - 1) / COLS;
        }

        private int hidden() {
            return Math.max(0, rows() - ROWS);
        }

        @Override
        protected void drawGuiContainerForegroundLayer(int mx, int my) {
            this.fontRendererObj.drawString(I18n.format("container.stonecutter"), 8, 5, 0x404040);
            this.fontRendererObj.drawString(I18n.format(this.player.getInventoryName()), 8, this.ySize - 94, 0x404040);
        }

        @Override
        protected void drawGuiContainerBackgroundLayer(float partial, int mx, int my) {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.mc.getTextureManager()
                .bindTexture(BG);
            drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
            this.row = Math.min(this.row, hidden());
            int sy = hidden() == 0 ? 0 : 41 * this.row / hidden();
            sprite(this.mc, hidden() > 0 ? SCROLLER : SCROLLER_OFF, this.guiLeft + 119, this.guiTop + 15 + sy, 12, 15);
            List<ItemStack> r = this.menu.recipes();
            int x0 = this.guiLeft + LEFT, y0 = this.guiTop + TOP;
            for (int i = this.row * COLS; i < Math.min(r.size(), (this.row + ROWS) * COLS); i++) {
                int k = i - this.row * COLS;
                int x = x0 + k % COLS * W, y = y0 + k / COLS * H;
                boolean over = mx >= x && my >= y && mx < x + W && my < y + H;
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                sprite(this.mc, i == this.menu.selected ? SELECTED : over ? HIGHLIGHTED : RECIPE, x, y, W, H);
            }
            GL11.glEnable(GL12.GL_RESCALE_NORMAL);
            RenderHelper.enableGUIStandardItemLighting();
            for (int i = this.row * COLS; i < Math.min(r.size(), (this.row + ROWS) * COLS); i++) {
                int k = i - this.row * COLS;
                itemRender.renderItemAndEffectIntoGUI(
                    this.fontRendererObj,
                    this.mc.getTextureManager(),
                    r.get(i),
                    x0 + k % COLS * W,
                    y0 + k / COLS * H + 1);
            }
            RenderHelper.disableStandardItemLighting();
            GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        }

        @Override
        public void drawScreen(int mx, int my, float partial) {
            super.drawScreen(mx, my, partial);
            List<ItemStack> r = this.menu.recipes();
            int i = at(mx, my);
            if (i >= 0 && i < r.size()) {
                renderToolTip(r.get(i), mx, my);
            }
        }

        /** The recipe under the mouse, or -1. */
        private int at(int mx, int my) {
            int x = mx - this.guiLeft - LEFT, y = my - this.guiTop - TOP;
            if (x < 0 || y < 0 || x >= COLS * W || y >= ROWS * H) {
                return -1;
            }
            int i = (this.row + y / H) * COLS + x / W;
            return i < this.menu.recipes()
                .size() ? i : -1;
        }

        @Override
        protected void mouseClicked(int mx, int my, int button) {
            int i = at(mx, my);
            if (i >= 0 && this.menu.enchantItem(this.mc.thePlayer, i)) {
                this.mc.getSoundHandler()
                    .playSound(
                        PositionedSoundRecord.func_147674_a(
                            new ResourceLocation(FutureOld.MOD_ID, "ui.stonecutter.select_recipe"),
                            1.0F));
                this.mc.playerController.sendEnchantPacket(this.menu.windowId, i);
                return;
            }
            int x = mx - this.guiLeft - 119, y = my - this.guiTop - 9;
            this.scrolling = x >= 0 && x < 12 && y >= 0 && y < 54 && hidden() > 0;
            super.mouseClicked(mx, my, button);
        }

        @Override
        protected void mouseClickMove(int mx, int my, int button, long time) {
            if (this.scrolling) {
                float f = (my - this.guiTop - 15 - 7.5F) / 39.0F;
                this.row = Math.max(0, Math.min(hidden(), Math.round(f * hidden())));
                return;
            }
            super.mouseClickMove(mx, my, button, time);
        }

        @Override
        protected void mouseMovedOrUp(int mx, int my, int button) {
            if (button != -1) {
                this.scrolling = false;
            }
            super.mouseMovedOrUp(mx, my, button);
        }

        @Override
        public void handleMouseInput() {
            super.handleMouseInput();
            int wheel = Mouse.getEventDWheel();
            if (wheel != 0 && hidden() > 0) {
                this.row = Math.max(0, Math.min(hidden(), this.row - Integer.signum(wheel)));
            }
        }
    }

    static final class Grind extends GuiContainer {

        private static final ResourceLocation BG = texture("gui/container/grindstone");
        private static final ResourceLocation ERROR = texture("gui/grindstone/error");

        private final InventoryPlayer player;

        Grind(InventoryPlayer player, World world, int x, int y, int z) {
            super(new BlockGrindstone.ContainerGrind(player, world, x, y, z));
            this.player = player;
            this.ySize = 166;
        }

        @Override
        protected void drawGuiContainerForegroundLayer(int mx, int my) {
            this.fontRendererObj.drawString(I18n.format("container.grindstone_title"), 8, 6, 0x404040);
            this.fontRendererObj.drawString(I18n.format(this.player.getInventoryName()), 8, this.ySize - 94, 0x404040);
        }

        @Override
        protected void drawGuiContainerBackgroundLayer(float partial, int mx, int my) {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.mc.getTextureManager()
                .bindTexture(BG);
            drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
            boolean in = this.inventorySlots.getSlot(0)
                .getHasStack()
                || this.inventorySlots.getSlot(1)
                    .getHasStack();
            if (in && !this.inventorySlots.getSlot(2)
                .getHasStack()) {
                sprite(this.mc, ERROR, this.guiLeft + 92, this.guiTop + 31, 28, 21);
            }
        }
    }

}
