package yblk.features.client.ui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import yblk.features.client.SettingFocus;

public final class SectionHeader {
    private SectionHeader() {
    }

    public static int draw(GuiGraphics graphics, Font font, int x, int y, Component text) {
        return draw(graphics, font, x, y, text, 12);
    }

    public static int draw(GuiGraphics graphics, Font font, int x, int y, Component text, int advance) {
        return colored(graphics,font,x,y,text,advance,0xFFC79DF6);
    }

    public static int colored(GuiGraphics graphics, Font font, int x, int y, Component text, int advance, int accent) {
        graphics.fill(x-3,y-2,x+font.width(text)+5,y+9,UiFrames.tint(0xFF16161C,accent,19));
        graphics.fill(x-3,y-2,x-1,y+9,accent);
        SettingFocus.mark(graphics, text, x, y, font.width(text), 8);
        graphics.drawString(font, text, x, y, UiFrames.tint(accent,0xFFFFFFFF,65), false);
        return y + advance;
    }
}
