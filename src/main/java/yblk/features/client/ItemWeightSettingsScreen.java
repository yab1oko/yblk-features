package yblk.features.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import yblk.features.Features;
import yblk.features.client.ui.BaseSettingsScreen;
import yblk.features.client.ui.ScrollBar;
import yblk.features.client.ui.TextField;
import yblk.features.config.FeaturesConfig;
import yblk.features.network.ItemWeightPacket;
import yblk.features.network.ModNetwork;
import yblk.features.restrict.Restrictions;
import yblk.features.weight.ItemWeights;

import java.util.ArrayList;
import java.util.List;

public class ItemWeightSettingsScreen extends BaseSettingsScreen {
    private static final int PANEL = yblk.features.client.ui.UiFrames.tint(0xFF121218, ItemWeightSettingsScreen.ACCENT, 8);
    private static final int ACCENT = 0xFFC4A15A;
    private static final int ROW = 16;

    private final List<Hit> hits = new ArrayList<>();
    private EditBox capacityBox;
    private EditBox slowBox;
    private EditBox sprintBox;
    private EditBox hungerBox;
    private EditBox strengthBox;
    private EditBox wetBox;
    private EditBox slotBox;
    private EditBox itemBox;
    private EditBox weightBox;
    private String pickedItem = "";
    private boolean canEdit;
    private int panelL;
    private int panelR;
    private int panelTop;
    private int panelBottom;
    private int listTop;
    private int listBottom;
    private final yblk.features.client.ui.ScrollMotion wheelMotion = new yblk.features.client.ui.ScrollMotion();
    private int scroll;
    private int maxScroll;
    private List<RegistrySuggest.Row> found = List.of();

    public ItemWeightSettingsScreen(Screen parent) {
        super(Component.translatable("screen." + Features.MODID + ".item_weight"), parent);
    }

    @Override
    protected void init() {
        clearWidgets();
        canEdit = Restrictions.canEdit(minecraft != null ? minecraft.player : null);
        panelL = (width - Math.min(430, width - 16)) / 2;
        panelR = width - panelL;
        panelTop = 22;
        pages(panelL+8,panelR-6,panelTop+5,"load items");
        panelBottom = height - 32;
        int col = (panelR - panelL) / 2;
        int x = panelL + col - 52;
        int form = panelTop + 24;
        capacityBox = num(capacityBox, x, form + 22, 38, FeaturesConfig.itemWeightCapacity);
        slowBox = num(slowBox, x, form + 40, 38, FeaturesConfig.itemWeightSlow * 100);
        sprintBox = num(sprintBox, x, form + 58, 38, FeaturesConfig.itemWeightSprint * 100);
        hungerBox = num(hungerBox, x, form + 76, 38, FeaturesConfig.itemWeightHunger * 100);
        strengthBox = num(strengthBox, x + col, form + 22, 38, FeaturesConfig.itemWeightStrength * 100);
        wetBox = num(wetBox, x + col, form + 40, 38, FeaturesConfig.itemWeightWet);
        slotBox = num(slotBox, x + col, form + 58, 38, FeaturesConfig.itemWeightSlotBonus);
        addRenderableWidget(capacityBox);
        addRenderableWidget(slowBox);
        addRenderableWidget(sprintBox);
        addRenderableWidget(hungerBox);
        addRenderableWidget(strengthBox);
        addRenderableWidget(wetBox);
        addRenderableWidget(slotBox);
        itemBox = field(panelL + 12, panelTop + 49, panelR - panelL - 136, itemBox == null ? pickedItem : itemBox.getValue(), "screen." + Features.MODID + ".item_weight.item");
        weightBox = field(panelR - 119, panelTop + 49, 44, weightBox == null ? "1" : weightBox.getValue(), "screen." + Features.MODID + ".item_weight.amount");
        addRenderableWidget(itemBox);
        addRenderableWidget(weightBox);
        add = darkButton(panelR - 70, panelTop + 48, 58, 16, tr("add"), this::addWeight);
        add.active = canEdit;
        addRenderableWidget(add);
        listTop = panelTop + 69;
        listBottom = panelBottom - 4;
        addRenderableWidget(reset = darkButton(width / 2 - 96, height - 26, 90, 18,
                Component.translatable("screen." + Features.MODID + ".reset_section"), this::resetNumbers));
        addRenderableWidget(darkButton(width / 2 + 6, height - 26, 90, 18, Component.translatable("gui.done"), this::saveAndClose));
        pageChanged();
    }

    private yblk.features.client.ui.DarkButton add, reset;
    @Override
    protected void pageChanged() {
        hits.clear();
        for (var field : List.of(capacityBox, slowBox, sprintBox, hungerBox, strengthBox, wetBox, slotBox))
            field.visible = page == 0;
        reset.visible = page == 0 && canEdit;
        itemBox.visible = weightBox.visible = add.visible = page == 1;
    }

    private EditBox num(EditBox previous, int x, int y, int w, float value) {
        EditBox box = field(x, y, w, previous == null ? trim(value) : previous.getValue(), "");
        box.setResponder(text -> markDirty());
        return box;
    }

    private EditBox field(int x, int y, int w, String value, String hint) {
        EditBox box = new TextField(font, x, y, Math.max(28, w), 14, Component.empty());
        box.setMaxLength(64);
        box.setValue(value);
        if (hint != null && !hint.isEmpty()) {
            box.setHint(Component.translatable(hint));
        }
        box.setEditable(canEdit);
        return box;
    }

    @Override
    protected void saveUnsaved() {
        commitNumbers();
    }

    private void saveAndClose() {
        commitNumbers();
        clearDirty();
        onClose();
    }

    private void commitNumbers() {
        if (canEdit) {
            FeaturesConfig.applyItemWeight(
                    FeaturesConfig.itemWeightEnabled,
                    parse(capacityBox.getValue(), FeaturesConfig.itemWeightCapacity),
                    parse(slowBox.getValue(), 100 * FeaturesConfig.itemWeightSlow) / 100f,
                    parse(sprintBox.getValue(), 100 * FeaturesConfig.itemWeightSprint) / 100f,
                    parse(hungerBox.getValue(), 100 * FeaturesConfig.itemWeightHunger) / 100f,
                    parse(wetBox.getValue(), FeaturesConfig.itemWeightWet),
                    parse(slotBox.getValue(), FeaturesConfig.itemWeightSlotBonus),
                    parse(strengthBox.getValue(), 100 * FeaturesConfig.itemWeightStrength) / 100f,
                    FeaturesConfig.itemWeightOverrides,
                    true);
            if (minecraft != null && minecraft.getConnection() != null) {
                ModNetwork.sendToServer(ItemWeightPacket.current());
            }
        }
    }

    private void resetNumbers() {
        capacityBox.setValue(trim(60f));
        slowBox.setValue("45");
        sprintBox.setValue("70");
        hungerBox.setValue("85");
        strengthBox.setValue("50");
        wetBox.setValue(trim(1.75f));
        slotBox.setValue(trim(4f));
        markDirty();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        scroll = wheelMotion.update(scroll, maxScroll);
        hits.clear();
        found = List.of();
        int content = 22 + Math.max(1, FeaturesConfig.itemWeightOverrides.size()) * ROW;
        maxScroll = Math.max(0, content - Math.max(1, listBottom - listTop));
        scroll = Mth.clamp(scroll, 0, maxScroll);
        renderBackground(graphics);
        graphics.drawCenteredString(font, title, width / 2, 6, 0xF0F0F0);
        graphics.fill(panelL, panelTop, panelR, panelBottom, PANEL);
        FeaturesScreen.drawGradientBorder(graphics, panelL, panelTop, panelR - panelL, panelBottom - panelTop, ACCENT, 0xFF0A0A0E);
        int x = panelL + 12;
        int col = (panelR - panelL) / 2;
        if (page == 0) {
            graphics.drawString(font, tr("load"), x, panelTop + 31, ACCENT, false);
            graphics.drawString(font, tr("modifiers"), x + col, panelTop + 31, ACCENT, false);
            float capacity = Math.max(1,parse(capacityBox.getValue(),60));
            row(graphics,capacityBox,"capacity",60,"",0);
            row(graphics,slowBox,"slow",45,"%",capacity);
            row(graphics,sprintBox,"sprint",70,"%",capacity);
            row(graphics,hungerBox,"hunger",85,"%",capacity);
            row(graphics,strengthBox,"strength",50,"%",0);
            row(graphics,wetBox,"wet",1.75f,"×",0);
            row(graphics,slotBox,"slots",4,"",0);
            int bar = panelTop+124;
            int span = panelR-x-12;
            graphics.fill(x,bar,x+span,bar+6,0xFF423C34);
            EditBox[] fields = {slowBox,sprintBox,hungerBox};
            int[] colors = {0xFF83D7C2,0xFFE0B964,0xFFF58888};
            for (int i=0;i<fields.length;i++) {
                float ratio = Mth.clamp(parse(fields[i].getValue(),0)/100f,0,1);
                int start = x+Math.round(ratio*(span-1));
                graphics.fill(start,bar,x+span,bar+6,colors[i]);
                graphics.fill(start,bar-2,start+1,bar+8,0xFFF5F5FF);
                graphics.fill(x-4,fields[i].getY()+2,x-2,fields[i].getY()+11,colors[i]);
            }
            graphics.drawString(font,Component.translatable("screen.features.ui.bar"),x,bar+12,0xFFDFD4BA,false);
        } else {
            yblk.features.client.ui.HintLines.draw(graphics,font,Component.translatable("screen.features.ui.help"),x,panelTop+27,panelR-x-125,0xFFDFD4BA,2);
            graphics.drawString(font,tr("amount"),panelR-119,panelTop+38,0xFFDFD4BA,false);
            graphics.enableScissor(panelL + 4, listTop, panelR - 4, listBottom);
            int y = listTop - scroll;
            int rowW = panelR - panelL - 28;
            if (y + 18 > listTop && y < listBottom) {
                graphics.fill(x, y, x + 18, y + 18, 0xFF101014);
                ItemStack icon = icon(itemBox.getValue());
                if (icon.isEmpty()) {
                    graphics.drawString(font, "+", x + 5, y + 5, 0xFFC4A15A, false);
                } else {
                    graphics.renderItem(icon, x + 1, y + 1);
                }
                if (canEdit) {
                    hits.add(new Hit(x, y, 18, 18, this::openPick));
                }
                String chosen = icon.isEmpty()
                        ? Component.translatable("screen.features.ui.choose").getString()
                        : icon.getHoverName().getString() + "  " + trim(ItemWeights.per(icon));
                graphics.drawString(font, font.plainSubstrByWidth(chosen, rowW - 24), x + 22, y + 5, 0xFFD0D0D8, false);
            }
            y += 22;
            if (FeaturesConfig.itemWeightOverrides.isEmpty() && y + ROW > listTop && y < listBottom) {
                graphics.drawString(font, Component.translatable("screen." + Features.MODID + ".item_weight.empty"),
                        x, y + 3, 0x6A6A72, false);
            }
            for (String line : FeaturesConfig.itemWeightOverrides) {
                if (y + ROW > listTop && y < listBottom) {
                    graphics.drawString(font, font.plainSubstrByWidth(line, rowW - 12), x, y + 4, 0xF0F0F0, false);
                    graphics.drawString(font, "x", x + rowW - 8, y + 4, 0xC96060, false);
                    if (canEdit && y >= listTop && y + ROW <= listBottom) {
                        String stored = line;
                        hits.add(new Hit(x, y, rowW, ROW, () -> remove(stored)));
                    }
                }
                y += ROW;
            }
            graphics.disableScissor();
            ScrollBar.draw(graphics, panelR, listTop, listBottom, scroll, maxScroll, ACCENT, v -> scroll = v);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void openPick() {
        if (minecraft == null) {
            return;
        }
        minecraft.setScreen(new ItemPickScreen(this, 1, ACCENT, stack -> {
            ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
            if (id != null) {
                pickedItem = id.toString();
                itemBox.setValue(pickedItem);
            }
        }));
    }

    private static ItemStack icon(String id) {
        ResourceLocation parsed = ResourceLocation.tryParse(id == null ? "" : id.trim());
        if (parsed == null) {
            return ItemStack.EMPTY;
        }
        var item = ForgeRegistries.ITEMS.getValue(parsed);
        return item == null ? ItemStack.EMPTY : new ItemStack(item);
    }

    private Component tr(String id) { return Component.translatable("screen.features.item_weight." + id); }

    private void row(GuiGraphics g, EditBox box, String key, float base, String unit, float capacity) {
        int col = (panelR-panelL)/2;
        int x = box.getX() - col + 64, y = box.getY();
        int right = box.getX() - 6;
        String suffix = capacity > 0 ? tr("from").getString() + " " + trim(Math.round(capacity * parse(box.getValue(),base) / 10f) / 10f) : "";
        int labelW = right - x - (suffix.isEmpty() ? 0 : font.width(suffix)+4);
        g.drawString(font, font.plainSubstrByWidth(tr(key).getString(),Math.max(1,labelW)), x,y+3,0xE2E2E8,false);
        g.drawString(font,suffix,right-font.width(suffix),y+3,0xFF83D7C2,false);
        g.drawString(font,unit,box.getX()+box.getWidth()+3,y+3,0xB6B6C0,false);
        dirtyDot(g,x-6,y+5,changed(box,base));
        tip(x,y,col-16,15,tr(key+".tip"));
    }

    private static float weightOf(String id) {
        if (id == null || id.startsWith("#")) {
            return 0f;
        }
        ResourceLocation parsed = ResourceLocation.tryParse(id);
        if (parsed == null) {
            return 0f;
        }
        var item = ForgeRegistries.ITEMS.getValue(parsed);
        return item == null ? 0f : ItemWeights.per(new ItemStack(item));
    }

    private void remove(String stored) {
        List<String> next = new ArrayList<>();
        for (String line : FeaturesConfig.itemWeightOverrides) {
            if (!line.equals(stored)) {
                next.add(line);
            }
        }
        FeaturesConfig.setItemWeightOverrides(next);
        push();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if ((keyCode == 257 || keyCode == 335) && (itemBox.isFocused() || weightBox.isFocused())) {
            addWeight();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void addWeight() {
            String stored = ItemWeights.line(itemBox.getValue().trim(), parse(weightBox.getValue(), 1f));
            if (stored != null && canEdit) {
                List<String> next = new ArrayList<>(FeaturesConfig.itemWeightOverrides);
                next.removeIf(line -> {
                    ItemWeights.Parsed parsed = ItemWeights.parse(line);
                    ItemWeights.Parsed added = ItemWeights.parse(stored);
                    return parsed != null && added != null && parsed.tag() == added.tag() && parsed.id().equals(added.id());
                });
                next.add(stored);
                FeaturesConfig.setItemWeightOverrides(next);
                itemBox.setValue("");
                pickedItem = "";
                push();
            }
    }

    private void push() {
        if (minecraft != null && minecraft.getConnection() != null) {
            ModNetwork.sendToServer(ItemWeightPacket.current());
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (asking) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        if (button == 0) {
            for (Hit hit : hits) {
                if (mouseX >= hit.x && mouseX < hit.x + hit.w && mouseY >= hit.y && mouseY < hit.y + hit.h
                        && mouseY >= listTop && mouseY < listBottom) {
                    hit.action.run();
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (mouseY >= listTop && mouseY < listBottom) {
            wheelMotion.wheel(scroll, -delta * ROW, maxScroll);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    private static boolean changed(EditBox box, float expected) {
        return box != null && Math.abs(parse(box.getValue(), expected) - expected) > 0.001f;
    }

    private static float parse(String raw, float fallback) {
        try {
            float v = Float.parseFloat(raw.trim().replace(',', '.'));
            return Float.isFinite(v) ? v : fallback;
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static String trim(float value) {
        if (value == (int) value) {
            return Integer.toString((int) value);
        }
        return Float.toString(Math.round(value * 1000f) / 1000f);
    }

    @Override
    protected int buttonAccent() {
        return ACCENT;
    }

    @Override
    protected int buttonHover() {
        return 0xFF3A3020;
    }

    private record Hit(int x, int y, int w, int h, Runnable action) {
    }
}
