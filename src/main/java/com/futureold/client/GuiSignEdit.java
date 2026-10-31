package com.futureold.client;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ChatAllowedCharacters;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import com.futureold.FutureOld;
import com.futureold.block.BakedModels;
import com.futureold.block.BlockModSign;
import com.futureold.block.TileModSign;
import com.futureold.network.SignNet;

/**
 * The editor of a sign's side, as 26.3's SignEditScreen and HangingSignEditScreen: the sign big in the middle (its 26.3
 * model; a hanging one its GUI picture), four lines in its text color, each as wide as the sign allows (90 or 60
 * pixels); up, down and enter move between lines. Done (or leaving) sends the text.
 */
final class GuiSignEdit extends GuiScreen {

    /** 26.3's text scales of the editors, and where the text's middle is. */
    private static final float SIGN_TEXT_SCALE = 0.9765628F;
    private static final float HANGING_SCALE = 4.5F;
    private static final int TEXT_Y = 90;

    private final TileModSign sign;
    private final BlockModSign block;
    private final boolean front;
    private final String[] lines = new String[4];
    private int line;
    private int frame;

    GuiSignEdit(TileModSign sign, BlockModSign block, boolean front) {
        this.sign = sign;
        this.block = block;
        this.front = front;
        System.arraycopy(sign.side(front).lines, 0, this.lines, 0, 4);
    }

    private boolean hanging() {
        return this.block.isHanging();
    }

    private int lineHeight() {
        return hanging() ? 9 : 10;
    }

    private int maxWidth() {
        return hanging() ? 60 : 90;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        this.buttonList.clear();
        this.buttonList.add(new GuiButton(0, this.width / 2 - 100, this.height / 4 + 144, I18n.format("gui.done")));
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        SignNet.sendText(this.sign.xCoord, this.sign.yCoord, this.sign.zCoord, this.front, this.lines);
    }

    @Override
    public void updateScreen() {
        this.frame++;
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == 0) {
            this.mc.displayGuiScreen(null);
        }
    }

    @Override
    protected void keyTyped(char c, int key) {
        if (key == Keyboard.KEY_UP) {
            this.line = (this.line + 3) & 3;
        } else if (key == Keyboard.KEY_DOWN || key == Keyboard.KEY_RETURN || key == Keyboard.KEY_NUMPADENTER) {
            this.line = (this.line + 1) & 3;
        } else if (key == Keyboard.KEY_BACK) {
            String s = this.lines[this.line];
            if (!s.isEmpty()) {
                this.lines[this.line] = s.substring(0, s.length() - 1);
            }
        } else if (key == Keyboard.KEY_ESCAPE) {
            this.mc.displayGuiScreen(null);
        } else if (ChatAllowedCharacters.isAllowedCharacter(c)) {
            String s = this.lines[this.line] + c;
            if (this.fontRendererObj.getStringWidth(s) <= maxWidth()) {
                this.lines[this.line] = s;
            }
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partial) {
        drawDefaultBackground();
        drawCenteredString(this.fontRendererObj, I18n.format("sign.edit"), this.width / 2, 40, 0xFFFFFF);
        if (hanging()) {
            drawHanging();
        } else {
            drawSign();
        }
        drawText();
        super.drawScreen(mouseX, mouseY, partial);
    }

    /** The sign's 26.3 model (standing, or on a wall), front on, its text's middle at TEXT_Y. */
    private void drawSign() {
        int meta = this.block.isWall() ? this.block.variants()
            .withVariant(
                this.block.variants()
                    .index(this.sign.getBlockMetadata()),
                0)
            : 0;
        float s = SIGN_TEXT_SCALE / 0.010416667F;
        // The text's origin is 0.8333 up the block (5/6 lower on a wall sign)
        float originY = this.block.isWall() ? 0.8333333F - 0.3125F : 0.8333333F;
        GL11.glPushMatrix();
        GL11.glTranslatef(this.width / 2.0F, TEXT_Y, 50.0F);
        GL11.glScalef(s, -s, s);
        GL11.glTranslatef(-0.5F, -originY, this.block.isWall() ? -0.0625F : -0.5F);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager()
            .bindTexture(TextureMap.locationBlocksTexture);
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        for (float[] q : BakedModels.quads(this.block.modelName(), meta)) {
            IIcon icon = BakedModels.icon((int) q[0]);
            for (int i = 0; i < 4; i++) {
                int o = 3 + i * 5;
                t.addVertexWithUV(
                    q[o],
                    q[o + 1],
                    q[o + 2],
                    icon.getInterpolatedU(q[o + 3]),
                    icon.getInterpolatedV(q[o + 4]));
            }
        }
        t.draw();
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glPopMatrix();
    }

    /** 26.3's hanging sign picture (16 x 16, 4.5 times), its board under the text. */
    private void drawHanging() {
        String wood = this.block.woodOf(this.sign.getBlockMetadata());
        this.mc.getTextureManager()
            .bindTexture(new ResourceLocation(FutureOld.MOD_ID, "textures/gui/hanging_signs/" + wood + ".png"));
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        float size = 16 * HANGING_SCALE;
        float x0 = this.width / 2.0F - size / 2;
        float y0 = TEXT_Y + 4.5F - 11 * HANGING_SCALE;
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        t.addVertexWithUV(x0, y0 + size, 0, 0, 1);
        t.addVertexWithUV(x0 + size, y0 + size, 0, 1, 1);
        t.addVertexWithUV(x0 + size, y0, 0, 1, 0);
        t.addVertexWithUV(x0, y0, 0, 0, 0);
        t.draw();
    }

    /** The lines in the side's color (26.3's editor shows the bright one), a blinking cursor on the line edited. */
    private void drawText() {
        int color = TileModSign.TEXT_COLORS[this.sign.side(this.front).color];
        int h = lineHeight();
        float scale = hanging() ? 1.0F : SIGN_TEXT_SCALE;
        GL11.glPushMatrix();
        GL11.glTranslatef(this.width / 2.0F, TEXT_Y, 100.0F);
        GL11.glScalef(scale, scale, 1.0F);
        for (int i = 0; i < 4; i++) {
            String s = this.lines[i];
            if (i == this.line && this.frame / 6 % 2 == 0) {
                s = s + "_";
            }
            int w = this.fontRendererObj.getStringWidth(this.lines[i]);
            this.fontRendererObj.drawString(s, -w / 2, i * h - h * 2, color);
        }
        GL11.glPopMatrix();
    }

}
