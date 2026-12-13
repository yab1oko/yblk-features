package yblk.features.client.ui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import yblk.features.client.FeaturesScreen;

/** Panel chrome and choice chips shared by the settings screens. */
public final class UiFrames {
    private UiFrames() {
    }

    public static int tint(int base, int accent, int percent) {
        int result = 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            int a = (base >>> shift) & 255, b = (accent >>> shift) & 255;
            result |= ((a * (100-percent) + b * percent) / 100) << shift;
        }
        return result;
    }

    public static void centered(GuiGraphics g, Font font, Component label, int x, int y, int w, int h, int color) {
        float scale = Math.min(1f,(w-5f)/Math.max(1,font.width(label)));
        var pose = g.pose();
        pose.pushPose();
        pose.translate(x+(w-font.width(label)*scale)/2f, y+(h-8*scale)/2f, 0);
        pose.scale(scale,scale,1);
        g.drawString(font,label,0,0,color,false);
        pose.popPose();
    }

    public static void panel(GuiGraphics graphics, int x, int y, int w, int h, int fill, int accent) {
        graphics.fill(x, y, x + w, y + h, fill);
        FeaturesScreen.drawGradientBorder(graphics, x, y, w, h, accent, DarkButton.BORDER_BOTTOM);
    }

    public static void chip(GuiGraphics graphics, Font font, int x, int y, int w, int h,
                            Component label, boolean active, boolean hover, int activeFill, int accent) {
        int fill = tint(0xFF16161C, accent, active ? 36 : hover ? 21 : 10);
        graphics.fill(x,y,x+w,y+h,fill);
        FeaturesScreen.drawGradientBorder(graphics,x,y,w,h,tint(0xFF202029,accent,active?100:45),0xFF101016);
        centered(graphics,font,label,x,y,w,h,active?0xFFFFFFFF:0xFFDDDCE4);
    }
}
