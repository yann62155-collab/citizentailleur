package fr.citizen.tailleur.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/** Petit encart en haut à droite (vers le milieu de l'écran) quand le joueur est chez un tailleur. */
public final class TailleurHud {
    private static final float SCALE = 0.8f;
    private static final int GOLD = 0xFFB8892B;

    private TailleurHud() {}

    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.screen != null || !ClientState.inZone()) return;

        Font font = mc.font;
        String title = "✂ Tailleur";
        String zone = ClientState.zone();
        String hint = "[" + ClientEvents.CHANGER.getTranslatedKeyMessage().getString() + "] Se changer";

        int textW = Math.max(font.width(title + " · " + zone), font.width(hint));
        int w = textW + 12;
        int h = 2 * font.lineHeight + 9;

        // Coordonnées dans l'espace réduit (SCALE) : collé à droite, à ~30 % de la hauteur.
        float invW = g.guiWidth() / SCALE;
        float invH = g.guiHeight() / SCALE;
        int x = (int) (invW - w - 6);
        int y = (int) (invH * 0.30f);

        g.pose().pushPose();
        g.pose().scale(SCALE, SCALE, 1f);
        g.fill(x, y, x + w, y + h, 0xC0120C08);          // fond noir/brun
        g.fill(x, y, x + w, y + 1, GOLD);                 // liseré or ancien
        g.fill(x, y + h - 1, x + w, y + h, GOLD);
        g.fill(x, y, x + 1, y + h, 0xFF6E1414);           // touche rouge sombre à gauche
        g.drawString(font, title, x + 6, y + 4, 0xFFF2D27A, true);
        g.drawString(font, " · " + zone, x + 6 + font.width(title), y + 4, 0xFFE9D8AE, true);
        g.drawString(font, hint, x + 6, y + 5 + font.lineHeight, 0xFFFFFFFF, true);
        g.pose().popPose();
    }
}
