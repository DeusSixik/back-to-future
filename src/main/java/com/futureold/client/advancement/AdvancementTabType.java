package com.futureold.client.advancement;

import net.minecraft.item.ItemStack;

/** 26.3's AdvancementTabType: tabs above the window, then below, left and right. */
enum AdvancementTabType {

    ABOVE("above", "left", "middle", "right", 28, 32, 8),
    BELOW("below", "left", "middle", "right", 28, 32, 8),
    LEFT("left", "top", "middle", "bottom", 32, 28, 5),
    RIGHT("right", "top", "middle", "bottom", 32, 28, 5);

    private final String side;
    private final String first;
    private final String middle;
    private final String last;
    final int width;
    final int height;
    final int max;

    AdvancementTabType(String side, String first, String middle, String last, int width, int height, int max) {
        this.side = side;
        this.first = first;
        this.middle = middle;
        this.last = last;
        this.width = width;
        this.height = height;
        this.max = max;
    }

    void render(int tabX, int tabY, boolean selected, int index) {
        String place = index == 0 ? this.first : index == this.max - 1 ? this.last : this.middle;
        GuiDraw.sprite(
            "tab_" + this.side + "_" + place + (selected ? "_selected" : ""),
            tabX,
            tabY,
            this.width,
            this.height);
    }

    void renderIcon(int xo, int yo, int index, ItemStack icon) {
        int x = xo + getX(index);
        int y = yo + getY(index);
        switch (this) {
            case ABOVE -> {
                x += 6;
                y += 9;
            }
            case BELOW -> {
                x += 6;
                y += 6;
            }
            case LEFT -> {
                x += 10;
                y += 5;
            }
            case RIGHT -> {
                x += 6;
                y += 5;
            }
        }
        GuiDraw.item(icon, x, y);
    }

    int getX(int index) {
        return switch (this) {
            case ABOVE, BELOW -> (this.width + 4) * index;
            case LEFT -> -this.width + 4;
            case RIGHT -> 248;
        };
    }

    int getY(int index) {
        return switch (this) {
            case ABOVE -> -this.height + 4;
            case BELOW -> 136;
            case LEFT, RIGHT -> this.height * index;
        };
    }

    boolean isMouseOver(int xo, int yo, int index, int mx, int my) {
        int x = xo + getX(index);
        int y = yo + getY(index);
        return mx > x && mx < x + this.width && my > y && my < y + this.height;
    }
}
