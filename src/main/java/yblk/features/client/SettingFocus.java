package yblk.features.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

/** One settings row to outline after a search jump. Cleared when that screen closes. */
public final class SettingFocus {
    private static String key = "";

    private SettingFocus() {
    }

    public static void arm(String translationKey) {
        key = translationKey == null ? "" : translationKey;
    }

    /** Initial tab only. Subsequent clicks and resizes must preserve the user's selection. */
    public static int pageFor(String translationKey) {
        String[] parts = translationKey.split("[.]",5);
        if (parts.length < 4) return 0;
        String field = parts[3];
        return switch (parts[2]) {
            case "item_weight" -> switch (field) {
                case "item","amount","override","add","how","empty","preset_armor","preset_other" -> 1;
                default -> 0;
            };
            case "inventory_revamp" -> switch (field) {
                case "bonuses","add","remove","reset","item_hint" -> 1;
                default -> 0;
            };
            case "hud_hide" -> field.equals("show_on_change") ? 2 : field.equals("style") || field.equals("admin") ? 1 : 0;
            case "true_night" -> field.equals("fog") ? 1 : 0;
            case "wetness" -> field.startsWith("heat_") ? 1 : field.equals("freeze") || field.equals("armor_slow") ? 2 : 0;
            case "real_first_person" -> field.equals("compat") ? 2 : field.startsWith("offset") || field.equals("tune") ? 1 : 0;
            case "border_danger" -> field.startsWith("warn") ? 1 : switch (field) {
                case "barrier","vanilla_red","fx" -> 2;
                default -> 0;
            };
            case "server_tweaks" -> switch (field.equals("tab") && parts.length == 5 ? parts[4] : field) {
                case "tab","header","footer","hide_ping","sort","prefix","tab_hint" -> 1;
                case "kits","kit","give","from_inventory","starter","save_kit" -> 2;
                case "roles","role","player_role","op","mod","tp","perm" -> 3;
                case "moderation","mute","unmute","ban","kick","reason","minutes","freeze" -> 4;
                case "inventory","look","curios","armor","ender","edit","slot","pick_player" -> 5;
                case "checks","speed","fly","reach","dupe","fall","fast_break","xray","action","kick_action" -> 6;
                case "log" -> 7;
                default -> 0;
            };
            default -> 0;
        };
    }

    public static void clear() {
        key = "";
    }

    public static void mark(GuiGraphics graphics, Component label, int x, int y, int w, int h) {
        if (key.isEmpty() || !(label.getContents() instanceof TranslatableContents contents)) {
            return;
        }
        if (!key.equals(contents.getKey())) {
            return;
        }
        graphics.fill(x - 2, y - 1, x + Math.max(8, w) + 2, y + h + 1, 0x66E8C36A);
    }
}
