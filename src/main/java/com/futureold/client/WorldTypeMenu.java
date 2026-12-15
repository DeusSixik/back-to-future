package com.futureold.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.WorldType;

import org.lwjgl.input.Mouse;

import com.futureold.worldgen.platform.WorldTypes26;

/**
 * The drop-down list of world types under the world type button of the world creation screen, in place of 1.7.10's
 * cycling (not 26.3: its button cycles too). The screen keeps its button; the list only opens from it, draws over the
 * screen and takes the clicks while open (`MixinGuiCreateWorld`). Order: 26.3's type first, then the others by id, each
 * as 1.7.10 lists them (present and to be made).
 */
public final class WorldTypeMenu {

    private static final int ROW = 12;

    private int[] ids = new int[0];
    private int x, y, width, visible, scroll;
    private boolean open;

    public boolean isOpen() {
        return open;
    }

    public void close() {
        open = false;
    }

    /** Opens under the button, or over it when there is more room there; rows past the screen scroll. */
    public void open(GuiButton button, int screenHeight, FontRenderer font) {
        ids = order();
        width = button.width;
        for (int id : ids) {
            width = Math.max(width, font.getStringWidth(name(id)) + 8);
        }
        x = button.xPosition + button.width - width;
        int below = screenHeight - 4 - (button.yPosition + button.height);
        int above = button.yPosition - 4;
        int room = Math.max(below, above);
        visible = Math.max(1, Math.min(ids.length, (room - 2) / ROW));
        int h = visible * ROW + 2;
        y = below >= h || below >= above ? button.yPosition + button.height : button.yPosition - h;
        scroll = 0;
        Mouse.getDWheel();
        open = true;
    }

    /** A click while open: the type clicked, or -1 outside the rows. Closes the list either way. */
    public int click(int mx, int my) {
        int row = row(mx, my);
        open = false;
        if (row < 0) {
            return -1;
        }
        click();
        return ids[row + scroll];
    }

    public void draw(Minecraft mc, int mx, int my, int current) {
        if (!open) {
            return;
        }
        int wheel = Mouse.getDWheel();
        if (wheel != 0) {
            scroll = Math.max(0, Math.min(ids.length - visible, scroll - Integer.signum(wheel)));
        }
        FontRenderer font = mc.fontRenderer;
        int h = visible * ROW + 2;
        Gui.drawRect(x, y, x + width, y + h, 0xFFA0A0A0);
        Gui.drawRect(x + 1, y + 1, x + width - 1, y + h - 1, 0xF0101010);
        int hover = row(mx, my);
        for (int r = 0; r < visible; r++) {
            int id = ids[r + scroll];
            int ry = y + 1 + r * ROW;
            if (r == hover) {
                Gui.drawRect(x + 1, ry, x + width - 1, ry + ROW, 0x50FFFFFF);
            }
            int color = id == current ? 0xFFFFA0 : r == hover ? 0xFFFFFF : 0xE0E0E0;
            font.drawStringWithShadow(name(id), x + 4, ry + 2, color);
        }
        if (ids.length > visible) {
            int bar = Math.max(4, (h - 2) * visible / ids.length);
            int by = y + 1 + (h - 2 - bar) * scroll / (ids.length - visible);
            Gui.drawRect(x + width - 3, by, x + width - 1, by + bar, 0xFF808080);
        }
    }

    private int row(int mx, int my) {
        if (mx < x + 1 || mx >= x + width - 1 || my < y + 1 || my >= y + 1 + visible * ROW) {
            return -1;
        }
        return (my - y - 1) / ROW;
    }

    private static String name(int id) {
        return I18n.format(WorldType.worldTypes[id].getTranslateName());
    }

    private static void click() {
        Minecraft.getMinecraft()
            .getSoundHandler()
            .playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
    }

    /** The types to list: 26.3's first, then every other one 1.7.10 would cycle through, by id. */
    static int[] order() {
        List<Integer> list = new ArrayList<>();
        int first = WorldTypes26.first() != null ? WorldTypes26.first().getWorldTypeID() : -1;
        if (first >= 0) {
            list.add(first);
        }
        for (int id = 0; id < WorldType.worldTypes.length; id++) {
            WorldType type = WorldType.worldTypes[id];
            if (id != first && type != null && type.getCanBeCreated() && WorldTypes26.listed(type)) {
                list.add(id);
            }
        }
        int[] out = new int[list.size()];
        for (int i = 0; i < out.length; i++) {
            out[i] = list.get(i);
        }
        return out;
    }
}
