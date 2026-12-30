package boldy;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;

public class BoldyHud {
    public static final int GREEN = 0xFF00FF00, BLACK = 0xE6000000, WHITE = 0xFFFFFFFF;
    private static final EquipmentSlot[] ARMOR = {
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };

    public static void box(GuiGraphicsExtractor g, int x, int y, int w, int h, int border) {
        g.fill(x, y, x + w, y + h, border);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, BLACK);
    }

    public static void register() {
        // Green plus instead of the normal crosshair
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, old -> (g, delta) -> {
            int x = g.guiWidth() / 2, y = g.guiHeight() / 2;
            g.fill(x - 4, y, x + 5, y + 1, GREEN);
            g.fill(x, y - 4, x + 1, y + 5, GREEN);
        });
        // FPS, top right
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("boldy", "fps"), (g, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            String text = mc.getFps() + " FPS";
            int w = mc.font.width(text) + 8, x = g.guiWidth() - w - 4;
            box(g, x, 4, w, 15, GREEN);
            g.text(mc.font, text, x + 4, 8, GREEN);
        });
        // Health bar and armor boxes, left side above the hotbar
        HudElementRegistry.replaceElement(VanillaHudElements.HEALTH_BAR, old -> (g, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;
            int x = g.guiWidth() / 2 - 91, y = g.guiHeight() - 40;
            float part = Math.min(1f, mc.player.getHealth() / mc.player.getMaxHealth());
            box(g, x, y, 82, 9, WHITE);
            g.fill(x + 1, y + 1, x + 1 + (int) (80 * part), y + 8, GREEN);
            for (int i = 0; i < ARMOR.length; i++) {
                int ax = x + i * 20;
                box(g, ax, y - 34, 18, 18, GREEN);
                g.item(mc.player.getItemBySlot(ARMOR[i]), ax + 1, y - 33);
            }
        });
        HudElementRegistry.replaceElement(VanillaHudElements.ARMOR_BAR, old -> (g, delta) -> {});
    }
}
