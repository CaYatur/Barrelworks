package com.cayadev.barrelworks.compat.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Modun ekranları: çizim {@link #draw} içindedir. */
public abstract class ModScreen extends Screen {
    protected ModScreen(Component title) {
        super(title);
    }

    protected abstract void draw(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial);

    @Override
    public final void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
        super.extractRenderState(g, mouseX, mouseY, partial);
        draw(g, mouseX, mouseY, partial);
    }
}
