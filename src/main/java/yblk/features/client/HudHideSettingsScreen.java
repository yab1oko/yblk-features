package yblk.features.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import yblk.features.Features;
import yblk.features.client.ui.BaseSettingsScreen;
import yblk.features.client.ui.Checks;
import yblk.features.client.ui.ScrollPanel;
import yblk.features.client.ui.SectionHeader;
import yblk.features.client.ui.UiFrames;
import yblk.features.config.FeaturesConfig;
import yblk.features.hud.HudElement;
import yblk.features.hud.HudHide;
import yblk.features.hud.HudHideStyle;

import java.util.ArrayList;
import java.util.List;

public class HudHideSettingsScreen extends BaseSettingsScreen {
        private static final int PANEL = yblk.features.client.ui.UiFrames.tint(0xFF121218, HudHideSettingsScreen.ACCENT, 8);
    private static final int ACCENT = 0xFFE05050;
    private static final int CHECK = 9;
    private static final int ROW = 15;
    private static final int CHOICE_H = 16;
    private static final int PANEL_W = 340;

    private final List<Hit> hits = new ArrayList<>();
    private final yblk.features.client.ui.ScrollMotion wheelMotion = new yblk.features.client.ui.ScrollMotion();
    private int scroll;
    private int maxScroll;
    private int panelL;
    private int panelR;
    private int panelTop;
    private int panelBottom;
    private int contentTop;
    private int contentH;
    private boolean canEdit;

    public HudHideSettingsScreen(Screen parent) {
        super(Component.translatable("screen." + Features.MODID + ".hud_hide"), parent);
    }

    @Override
    protected void init() {
        clearWidgets();
        hits.clear();
        canEdit = HudHide.canEdit(minecraft != null ? minecraft.player : null);

        int btnH = 18;
        int bottomPad = 6;
        panelL = (width - Math.min(PANEL_W, width - 16)) / 2;
        panelR = width - panelL;
        panelTop = 22;
        pages(panelL+8,panelR-6,panelTop+5,"hud style events");
        panelBottom = height - bottomPad - btnH - 6;
        contentTop = panelTop + 29;

        contentH = measureContentHeight();
        maxScroll = Math.max(0, contentH - Math.max(1, panelBottom - contentTop - 4));
        scroll = Mth.clamp(scroll, 0, maxScroll);

        addRenderableWidget(darkButton(width / 2 - 96, height - bottomPad - btnH, 90, btnH,
                Component.translatable("screen." + Features.MODID + ".reset_section"), this::resetSection));
        addRenderableWidget(darkButton(width / 2 + 6, height - bottomPad - btnH, 90, btnH,
                Component.translatable("gui.done"), this::onClose));
    }

    @Override
    protected void pageChanged() {
        scroll = 0;
        wheelMotion.snap(0);
        hits.clear();
    }

    private int measureContentHeight() {
        int y = 0;
        if (!canEdit) {
            y += 18;
        }
        if (page == 0) {
            y += 12; // hide section
            y += HudElement.values().length * ROW;
        }
        if (page == 1) {
            y += 6 + 12 + CHOICE_H + 6; // style
        }
        if (page == 2) {
            y += 4 + 12 + 12; // show-on-change section + hint
            for (HudElement element : HudElement.values()) {
                if (element.supportsShowOnChange()) {
                    y += ROW;
                }
            }
        }
        if (page == 1 && canSeeAdminLock()) {
            y += 8 + 12 + ROW; // admin
        }
        y += 6;
        return y;
    }

    private boolean canSeeAdminLock() {
        return minecraft != null && minecraft.player != null && minecraft.player.hasPermissions(2);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        scroll = wheelMotion.update(scroll, maxScroll);
        hits.clear();
        contentH = measureContentHeight();
        maxScroll = Math.max(0, contentH - Math.max(1, panelBottom - contentTop - 4));
        scroll = Mth.clamp(scroll, 0, maxScroll);

        this.renderBackground(graphics);
        graphics.drawCenteredString(font, title, width / 2, 6, 0xF0F0F0);

        UiFrames.panel(graphics, panelL, panelTop, panelR - panelL, panelBottom - panelTop, PANEL, ACCENT);
        ScrollPanel.begin(graphics, panelL, contentTop - 5, panelR, panelBottom);

        int x = panelL + 12;
        int right = panelR - 12;
        int y = contentTop - scroll;

        if (!canEdit) {
            graphics.drawString(font,
                    Component.translatable("screen." + Features.MODID + ".hud_hide.locked"),
                    x, y, 0xE05050, false);
            y += 18;
        }

        if (page == 0) {
            y = drawSection(graphics, x, y, "screen." + Features.MODID + ".hud_hide.hide");
            for (HudElement element : HudElement.values()) {
                boolean hidden = FeaturesConfig.isHudElementHidden(element);
                dirtyDot(graphics, x - 6, y + 4, hidden);
                y = drawCheckRow(graphics, x, y, mouseX, mouseY, hidden,
                        () -> {
                            if (canEdit) {
                                FeaturesConfig.setHudElementHidden(element, !hidden);
                            }
                        },
                        element.langKey(), canEdit);
            }

        }
        if (page == 1) {
            y += 6;
            y = drawSection(graphics, x, y, "screen." + Features.MODID + ".hud_hide.style");
            dirtyDot(graphics, x - 6, y + 4, FeaturesConfig.hudHideStyle != HudHideStyle.FADE);
            y = drawStyleRow(graphics, x, right, y, mouseX, mouseY);

        }
        if (page == 2) {
            y += 4;
            y = drawSection(graphics, x, y, "screen." + Features.MODID + ".hud_hide.show_on_change");
            String hintKey = FeaturesConfig.hudHideStyle == HudHideStyle.SLIDE
                    ? "screen." + Features.MODID + ".hud_hide.show_on_change.hint_slide"
                    : "screen." + Features.MODID + ".hud_hide.show_on_change.hint";
            graphics.drawString(font, Component.translatable(hintKey), x, y, 0x808088, false);
            y += 12;
            for (HudElement element : HudElement.values()) {
                if (!element.supportsShowOnChange()) {
                    continue;
                }
                boolean on = FeaturesConfig.isHudShowOnChange(element);
                boolean enabledRow = canEdit && FeaturesConfig.isHudElementHidden(element);
                dirtyDot(graphics, x - 6, y + 4, !on);
                y = drawCheckRow(graphics, x, y, mouseX, mouseY, on,
                        () -> {
                            if (enabledRow) {
                                FeaturesConfig.setHudShowOnChange(element, !on);
                            }
                        },
                        element.showOnChangeLangKey(), enabledRow);
            }

        }
        if (page == 1 && canSeeAdminLock()) {
            y += 8;
            y = drawSection(graphics, x, y, "screen." + Features.MODID + ".hud_hide.admin");
            dirtyDot(graphics, x - 6, y + 4, FeaturesConfig.hudHideAdminLocked);
            drawCheckRow(graphics, x, y, mouseX, mouseY, FeaturesConfig.hudHideAdminLocked,
                    () -> {
                        FeaturesConfig.setHudHideAdminLocked(!FeaturesConfig.hudHideAdminLocked);
                        canEdit = HudHide.canEdit(minecraft != null ? minecraft.player : null);
                    },
                    FeaturesConfig.hudHideAdminLocked
                            ? "screen." + Features.MODID + ".hud_hide.admin.on"
                            : "screen." + Features.MODID + ".hud_hide.admin.off",
                    true);
        }

        ScrollPanel.end(graphics, panelR, contentTop - 3, panelBottom, scroll, maxScroll, ACCENT, v -> scroll = v);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private int drawSection(GuiGraphics g, int x, int y, String key) {
        return SectionHeader.colored(g, font, x, y, Component.translatable(key),12,ACCENT);
    }

    private int drawStyleRow(GuiGraphics g, int left, int right, int y, int mx, int my) {
        HudHideStyle[] values = HudHideStyle.values();
        int gap = 3;
        int w = Math.max(40, ((right - left) - gap * (values.length - 1)) / values.length);
        int x = left;
        for (HudHideStyle style : values) {
            boolean active = FeaturesConfig.hudHideStyle == style;
            boolean hover = canEdit && insidePanel(mx, my)
                    && mx >= x && mx < x + w && my >= y && my < y + CHOICE_H;
            yblk.features.client.ui.UiFrames.chip(g,font,x,y,w,CHOICE_H,Component.translatable(style.langKey()),active,hover,0,ACCENT);
            tipKey(x, y, w, CHOICE_H, style.langKey());
            if (canEdit) {
                hits.add(new Hit(x, y, w, CHOICE_H, () -> FeaturesConfig.setHudHideStyle(style)));
            }
            x += w + gap;
        }
        return y + CHOICE_H + 6;
    }

    private int drawCheckRow(GuiGraphics g, int x, int y, int mx, int my, boolean on,
                             Runnable action, String labelKey, boolean interactive) {
        int color = interactive ? (on ? 0xF0F0F0 : 0x9A9AA8) : 0x606068;
        drawCheck(g, x, y + 3, on && interactive || on && !interactive);
        if (!interactive) {
            g.fill(x, y + 3, x + CHECK, y + 3 + CHECK, 0x66000000);
        }
        g.drawString(font, Component.translatable(labelKey), x + CHECK + 6, y + 3, color, false);
        tipKey(x, y, panelR - 12 - x, ROW, labelKey);
        if (interactive) {
            hits.add(new Hit(x, y, panelR - 12 - x, ROW - 2, action));
        }
        return y + ROW;
    }

    private static void drawCheck(GuiGraphics g, int x, int y, boolean on) {
        Checks.box(g, x, y, CHECK, on, ACCENT);
    }

    private boolean insidePanel(double mx, double my) {
        return mx >= panelL && mx < panelR && my >= contentTop - 3 && my < panelBottom;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && insidePanel(mouseX, mouseY)) {
            for (Hit hit : hits) {
                if (mouseX >= hit.x && mouseX < hit.x + hit.w && mouseY >= hit.y && mouseY < hit.y + hit.h) {
                    hit.action.run();
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (!insidePanel(mouseX, mouseY) && maxScroll <= 0) {
            return super.mouseScrolled(mouseX, mouseY, delta);
        }
        if (maxScroll <= 0) {
            return super.mouseScrolled(mouseX, mouseY, delta);
        }
        wheelMotion.wheel(scroll, -delta * 16, maxScroll);
        return true;
    }

    private record Hit(int x, int y, int w, int h, Runnable action) {
    }


    private void resetSection() {
        if (!canEdit) {
            return;
        }
        FeaturesConfig.setHudHideStyle(HudHideStyle.FADE);
        FeaturesConfig.setHudHideAdminLocked(false);
        for (HudElement element : HudElement.values()) {
            FeaturesConfig.setHudElementHidden(element, false);
            if (element.supportsShowOnChange()) {
                FeaturesConfig.setHudShowOnChange(element, true);
            }
        }
    }

    @Override
    protected int buttonAccent() {
        return ACCENT;
    }

    @Override
    protected int buttonHover() {
        return 0xFF2A3A38;
    }
}
