package pl.xmas.helper;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

public class XmasScreen extends Screen {
    private static final int W = 220, H = 208, CELL = 20;
    private static final int RED = 0xFFB3262E, GREEN = 0xFF1F6B3A, DARK = 0xF0102418, GOLD = 0xFFF2C14E;

    public XmasScreen() {
        super(Text.literal("Świąteczny Pomocnik"));
    }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2; }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.renderBackground(ctx, mouseX, mouseY, delta);
        // padający śnieg
        long time = System.currentTimeMillis() / 30;
        for (int i = 0; i < 90; i++) {
            int x = (int) ((i * 97L + (time / 4) % Math.max(1, width)) % Math.max(1, width));
            int y = (int) ((i * 53L + time * (1 + i % 3) / 2) % Math.max(1, height));
            ctx.fill(x, y, x + 2, y + 2, 0xCCFFFFFF);
        }
        int l = left(), t = top();
        ctx.fill(l - 3, t - 3, l + W + 3, t + H + 3, GOLD);
        ctx.fill(l, t, l + W, t + H, DARK);
        ctx.fill(l, t, l + W, t + 22, RED);
        // światełka choinkowe
        int[] lights = {0xFFFF4444, 0xFFFFDD33, 0xFF44DD66, 0xFF55AAFF};
        for (int i = 0; i < 21; i++) {
            int color = lights[(int) ((i + System.currentTimeMillis() / 400) % lights.length)];
            ctx.fill(l + 6 + i * 10, t + 23, l + 10 + i * 10, t + 27, color);
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int l = left(), t = top();
        Config c = Config.INSTANCE;
        ctx.drawCenteredTextWithShadow(textRenderer, "❄ Świąteczny Pomocnik ❄", width / 2, t + 7, 0xFFFFFFFF);

        button(ctx, l + 10, t + 32, "Serca przeciwników", c.hearts);
        button(ctx, l + 10, t + 50, "Szansa wciśnięcia perłą", c.pearl);
        button(ctx, l + 10, t + 68, "Blokada slotów", c.locks);
        ctx.drawTextWithShadow(textRenderer, "LPM: blokada   PPM: miejsce na totem", l + 10, t + 89, GOLD);

        for (int i = 0; i <= SlotLock.OFFHAND; i++) {
            int x = slotX(i), y = slotY(i);
            int bg = c.lockedSlots.contains(i) ? RED : i == c.totemSlot ? GOLD : 0xFF33453A;
            ctx.fill(x, y, x + CELL - 2, y + CELL - 2, bg);
            ItemStack stack = client.player.getInventory().getStack(i);
            ctx.drawItem(stack, x + 1, y + 1);
        }
        ctx.drawTextWithShadow(textRenderer, "Zbroja+off →", l + 24, t + 190, 0xFFAAAAAA);
    }

    private void button(DrawContext ctx, int x, int y, String label, boolean on) {
        ctx.fill(x, y, x + W - 20, y + 15, on ? GREEN : 0xFF555555);
        ctx.drawTextWithShadow(textRenderer, label, x + 5, y + 4, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, on ? "WŁ" : "WYŁ", x + W - 42, y + 4, on ? GOLD : 0xFFCCCCCC);
    }

    // 0-8 pasek, 9-35 plecak, 36-40 osobny rząd
    private int slotX(int i) {
        int col = i < 36 ? i % 9 : 4 + (i - 36);
        return left() + 21 + col * CELL;
    }

    private int slotY(int i) {
        int t = top() + 102;
        if (i < 9) return t + 3 * CELL + 3;
        if (i < 36) return t + (i / 9 - 1) * CELL;
        return t + 4 * CELL + 3;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        Config c = Config.INSTANCE;
        int l = left(), t = top();
        if (button == 0 && mx >= l + 10 && mx < l + W - 10) {
            if (my >= t + 32 && my < t + 47) { c.hearts = !c.hearts; Config.save(); return true; }
            if (my >= t + 50 && my < t + 65) { c.pearl = !c.pearl; Config.save(); return true; }
            if (my >= t + 68 && my < t + 83) { c.locks = !c.locks; Config.save(); return true; }
        }
        for (int i = 0; i <= SlotLock.OFFHAND; i++) {
            int x = slotX(i), y = slotY(i);
            if (mx >= x && mx < x + CELL - 2 && my >= y && my < y + CELL - 2) {
                if (button == 0) {
                    if (!c.lockedSlots.remove(i)) c.lockedSlots.add(i);
                } else if (button == 1) {
                    c.totemSlot = c.totemSlot == i ? -1 : i;
                    c.lockedSlots.remove(i);
                }
                Config.save();
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }
}
