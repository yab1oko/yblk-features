package yblk.features.client.ui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import yblk.features.client.FeaturesScreen;

/**
 * Done / action button used across Features screens.
 * Accent and hover fill stay per-screen so each menu keeps its current colors.
 */
public final class DarkButton extends AbstractWidget {
    public static final int IDLE_FILL = 0xFF1A1A22;
    public static final int BORDER_BOTTOM = 0xFF0A0A0E;

    public enum Symbol {
        GENERAL(8,127,8,0,32,127,32), LIST(0,95,0,95,0,95,0),
        KIT(34,28,127,73,127,73,127), USER(28,62,62,28,0,62,127),
        MOD(6,15,30,44,64,3,31), GRID(127,85,127,85,127,85,127),
        SHIELD(8,62,127,107,54,28,8), BOOK(126,66,94,66,94,66,126);
        final int[] rows;
        Symbol(int... rows) { this.rows = rows; }
        void draw(GuiGraphics g, int x, int y, int color) {
            for (int j=0;j<7;j++) for(int i=0;i<7;i++)
                if ((rows[j] & (64 >> i)) != 0) g.fill(x+i,y+j,x+i+1,y+j+1,color);
        }
    }
    private Symbol symbol;
    private java.util.function.BooleanSupplier selected;
    public DarkButton tab(Symbol symbol, java.util.function.BooleanSupplier selected) {
        this.symbol = symbol;
        this.selected = selected;
        return this;
    }
    private final Font font;
    private final Runnable action;
    private final int accent;
    private final int hoverFill;
    private final int idleFill;

    public DarkButton(Font font, int x, int y, int w, int h, Component message, Runnable action,
                      int accent, int hoverFill) {
        this(font, x, y, w, h, message, action, accent, hoverFill, IDLE_FILL);
    }

    public DarkButton(Font font, int x, int y, int w, int h, Component message, Runnable action,
                      int accent, int hoverFill, int idleFill) {
        super(x, y, w, h, message);
        this.font = font;
        this.action = action;
        this.accent = accent;
        this.hoverFill = hoverFill;
        this.idleFill = idleFill;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        boolean hover = isHovered() || (isFocused() && net.minecraft.client.Minecraft.getInstance().getLastInputType().isKeyboard());
        if (selected != null) {
            boolean on = selected.getAsBoolean();
            int color = UiFrames.tint(accent,0xFFFFFFFF,on?40:18);
            graphics.fill(getX(),getY(),getX()+width,getY()+height,UiFrames.tint(0xFF16161C,accent,on?36:hover?23:10));
            FeaturesScreen.drawGradientBorder(graphics,getX(),getY(),width,height,on?color:UiFrames.tint(0xFF16161C,accent,50),BORDER_BOTTOM);
            int icon = symbol == null ? 0 : 11;
            int textWidth = Math.min(width-icon-5,font.width(getMessage()));
            if (symbol != null) symbol.draw(graphics,getX()+(width-icon-textWidth)/2,getY()+(height-7)/2,color);
            UiFrames.centered(graphics,font,getMessage(),getX()+icon,getY(),width-icon,height,on?0xFFFFFFFF:0xFFDFDCE6);
            return;
        }
        graphics.fill(getX(), getY(), getX() + width, getY() + height, UiFrames.tint(hover ? hoverFill : idleFill,accent,hover ? 24 : 9));
        FeaturesScreen.drawGradientBorder(graphics, getX(), getY(), width, height, accent, BORDER_BOTTOM);
        UiFrames.centered(graphics,font,getMessage(),getX(),getY(),width,height,hover?0xFFFFFFFF:0xFFDDDDE4);
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        action.run();
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
