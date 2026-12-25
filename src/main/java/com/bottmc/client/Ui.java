package com.bottmc.client;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;

// smooth font and line icons, so the menu does not look like vanilla Minecraft
public final class Ui {
    private static final FontDescription FONT = new FontDescription.Resource(Identifier.fromNamespaceAndPath("bottclient", "ui"));

    public static Component t(String s) { return Component.literal(s).withStyle(st -> st.withFont(FONT)); }

    public static void icon(GuiGraphicsExtractor g, String name, int x, int y, int size) {
        g.blit(GuiPipeline.TEXTURED, Identifier.fromNamespaceAndPath("bottclient", "textures/ui/" + name + ".png"), x, y, 0, 0, size, size, size, size);
    }

    public static void round(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        int r = Math.min(6, Math.min(w, h) / 2);
        g.fill(x, y + r, x + w, y + h - r, color);
        for (int i = 0; i < r; i++) {
            int cut = r - (int) Math.round(Math.sqrt(r * r - (r - i - 0.5) * (r - i - 0.5)));
            g.fill(x + cut, y + i, x + w - cut, y + i + 1, color);
            g.fill(x + cut, y + h - i - 1, x + w - cut, y + h - i, color);
        }
    }

    public static void text(GuiGraphicsExtractor g, net.minecraft.client.gui.Font font, String s, int x, int y, int color) { g.text(font, t(s), x, y, color); }

    public static void toggle(GuiGraphicsExtractor g, int x, int y, boolean on) {
        round(g, x, y, 18, 10, on ? Hub.accent : 0xFF3A3C48);
        round(g, x + (on ? 9 : 1), y + 1, 8, 8, 0xFFFFFFFF);
    }

    // hides the vanilla look; the widgets still handle clicks and typing
    public static void prepare(java.util.List<?> widgets) {
        for (Object o : widgets) {
            if (o instanceof net.minecraft.client.gui.components.AbstractButton b) b.setAlpha(0f);
            if (o instanceof net.minecraft.client.gui.components.AbstractSliderButton s) s.setAlpha(0f);
        }
    }

    public static void skin(GuiGraphicsExtractor g, net.minecraft.client.gui.Font font, java.util.List<?> widgets) {
        for (Object o : widgets) {
            if (o instanceof net.minecraft.client.gui.components.AbstractSliderButton s) {
                int x = s.getX(), y = s.getY(), w = s.getWidth();
                double value = 0;
                try {
                    var f = net.minecraft.client.gui.components.AbstractSliderButton.class.getDeclaredField("value");
                    f.setAccessible(true);
                    value = f.getDouble(s);
                } catch (Exception ignored) {}
                round(g, x, y, w, 20, 0xF01B1C24);
                round(g, x + 6, y + 15, w - 12, 3, 0xFF3A3C48);
                round(g, x + 6, y + 15, Math.max(3, (int) ((w - 12) * value)), 3, Hub.accent);
                round(g, x + 3 + (int) ((w - 12) * value), y + 13, 7, 7, 0xFFFFFFFF);
                text(g, font, s.getMessage().getString(), x + 7, y + 3, 0xFFF2F2F7);
            } else if (o instanceof net.minecraft.client.gui.components.Button b) {
                String label = b.getMessage().getString();
                int x = b.getX(), y = b.getY(), w = b.getWidth();
                boolean side = w == 78, selected = label.startsWith("> "), on = label.endsWith(": ON"), sw = on || label.endsWith(": OFF");
                if (selected) label = label.substring(2);
                if (sw) label = label.substring(0, label.lastIndexOf(':'));
                if (!side || selected || b.isHovered()) round(g, x, y, w, 20, selected ? Hub.accent : b.isHovered() ? 0xF02C2E3A : 0xF01B1C24);
                if (side) {
                    String icon = switch (label) {
                        case "Sizes" -> "sliders"; case "Auction" -> "coin"; case "HUD" -> "monitor"; case "Settings" -> "key";
                        case "Crosshair" -> "eye"; default -> "grid";
                    };
                    icon(g, icon, x + 6, y + 5, 10);
                }
                text(g, font, label, x + (side ? 20 : 7), y + 5, 0xFFF2F2F7);
                if (sw) toggle(g, x + w - 23, y + 5, on);
            }
        }
    }
}
