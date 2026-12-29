package com.cayadev.barrelworks.compat.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/** Ekrana doku çizimi. */
public final class Gui {
    private Gui() {
    }

    /** Kare dokuyu sol üstten verilen boyda çizer. */
    public static void texture(GuiGraphicsExtractor g, Identifier texture, int size) {
        texture(g, texture, 0, 0, size, size);
    }

    public static void texture(GuiGraphicsExtractor g, Identifier texture, int x, int y, int width, int height) {
        g.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0F, 0F, width, height, width, height);
    }
}
