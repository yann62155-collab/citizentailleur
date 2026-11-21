package fr.citizen.tailleur.client;

import fr.citizen.tailleur.Garment;
import fr.citizen.tailleur.Outfit;
import fr.citizen.tailleur.Wardrobe;
import fr.citizen.tailleur.network.ChangeOutfitPayload;
import fr.citizen.tailleur.paint.ClothingStyles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Garde-robe du tailleur. Pour chaque emplacement : un style, une couleur (ou rien) et un motif.
 * Aperçu en direct sur le joueur.
 */
public class WardrobeScreen extends Screen {
    private static final int PANEL_W = 468;
    private static final int PANEL_H = 226;
    private static final int PREVIEW_W = 92;
    private static final int ROW_H = 20;
    private static final int GOLD = 0xFFB8892B;
    private static final int TEXT = 0xFFE9D8AE;
    private static final int TEXT_ON = 0xFFF2D27A;
    private static final int TEXT_OFF = 0xFF8C7B62;

    private Outfit draft;
    /** Style et motif choisis par emplacement, gardés même quand la pièce est retirée. */
    private final Map<Garment, String> styles = new EnumMap<>(Garment.class);
    private final Map<Garment, String> motifs = new EnumMap<>(Garment.class);
    private final Random random = new Random();
    private int left, top, colX;

    public WardrobeScreen() {
        super(Component.literal("Tailleur"));
    }

    @Override
    protected void init() {
        if (draft == null) {
            Minecraft mc = Minecraft.getInstance();
            draft = mc.player == null ? Outfit.EMPTY : ClientState.outfit(mc.player.getUUID()).sanitized();
            for (Garment g : Garment.values()) {
                Wardrobe.Variant v = Wardrobe.parse(g, draft.get(g));
                styles.put(g, v == null ? Wardrobe.styles(g).get(0).id() : v.style().id());
                motifs.put(g, v == null ? "uni" : v.motif().id());
            }
        }
        ClientState.setPreview(draft);

        left = (width - PANEL_W) / 2;
        top = (height - PANEL_H) / 2;
        colX = left + PREVIEW_W + 10;

        for (int i = 0; i < Garment.MENU_ORDER.length; i++) {
            Garment g = Garment.MENU_ORDER[i];
            int y = top + 34 + i * ROW_H;
            arrow(colX + 58, y, "<", () -> cycleStyle(g, -1));
            arrow(colX + 160, y, ">", () -> cycleStyle(g, 1));
            arrow(colX + 176, y, "<", () -> cycleColor(g, -1));
            arrow(colX + 264, y, ">", () -> cycleColor(g, 1));
            arrow(colX + 280, y, "<", () -> cycleMotif(g, -1));
            arrow(colX + 352, y, ">", () -> cycleMotif(g, 1));
        }

        int by = top + PANEL_H - 26;
        addRenderableWidget(Button.builder(Component.literal("Enfiler"), b -> apply())
                .bounds(colX + 58, by, 70, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Au hasard"), b -> randomize())
                .bounds(colX + 132, by, 72, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Tout retirer"), b -> setDraft(Outfit.EMPTY))
                .bounds(colX + 208, by, 76, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Fermer"), b -> onClose())
                .bounds(colX + 288, by, 76, 20).build());
    }

    private void arrow(int x, int y, String label, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> action.run()).bounds(x, y, 12, 16).build());
    }

    private void setDraft(Outfit o) {
        draft = o;
        ClientState.setPreview(draft);
    }

    private String colorOf(Garment g) {
        Wardrobe.Variant v = Wardrobe.parse(g, draft.get(g));
        return v == null ? null : v.color().id();
    }

    /** Style : si la pièce n'est pas portée, on l'enfile dans la première couleur. */
    private void cycleStyle(Garment g, int dir) {
        List<ClothingStyles.Style> list = Wardrobe.styles(g);
        String st = list.get(Math.floorMod(Wardrobe.styleIndex(g, styles.get(g)) + dir, list.size())).id();
        styles.put(g, st);
        String color = colorOf(g);
        if (color == null) color = Wardrobe.COLORS.get(0).id();
        setDraft(draft.with(g, Wardrobe.variant(st, color, motifs.get(g))));
    }

    /** Couleur : aucun → couleur 1 → … → couleur 14 → aucun. */
    private void cycleColor(Garment g, int dir) {
        int n = Wardrobe.COLORS.size();
        int next = Math.floorMod(Wardrobe.colorIndex(colorOf(g)) + 1 + dir, n + 1) - 1;
        setDraft(draft.with(g, next < 0 ? null
                : Wardrobe.variant(styles.get(g), Wardrobe.COLORS.get(next).id(), motifs.get(g))));
    }

    private void cycleMotif(Garment g, int dir) {
        int n = Wardrobe.MOTIFS.size();
        String motif = Wardrobe.MOTIFS.get(Math.floorMod(Wardrobe.motifIndex(motifs.get(g)) + dir, n)).id();
        motifs.put(g, motif);
        String color = colorOf(g);
        if (color == null) color = Wardrobe.COLORS.get(0).id();
        setDraft(draft.with(g, Wardrobe.variant(styles.get(g), color, motif)));
    }

    /** Tenue au hasard : haut + bas + chaussures toujours, le reste une fois sur trois. */
    private void randomize() {
        Outfit o = Outfit.EMPTY;
        for (Garment g : Garment.values()) {
            boolean always = g == Garment.TEESHIRT || g == Garment.PANTALON || g == Garment.CHAUSSURES;
            if (!always && random.nextInt(3) != 0) continue;
            List<ClothingStyles.Style> list = Wardrobe.styles(g);
            String st = list.get(random.nextInt(list.size())).id();
            String co = Wardrobe.COLORS.get(random.nextInt(Wardrobe.COLORS.size())).id();
            String mo = random.nextInt(3) == 0 ? Wardrobe.MOTIFS.get(random.nextInt(Wardrobe.MOTIFS.size())).id() : "uni";
            styles.put(g, st);
            motifs.put(g, mo);
            o = o.with(g, Wardrobe.variant(st, co, mo));
        }
        setDraft(o);
    }

    private void apply() {
        PacketDistributor.sendToServer(new ChangeOutfitPayload(draft));
        onClose();
    }

    /** Texte centré, réduit s'il est trop large pour sa case. */
    private void drawFit(GuiGraphics g, String text, int cx, int y, int maxW, int color) {
        int w = font.width(text);
        if (w <= maxW) {
            g.drawString(font, text, cx - w / 2, y, color, true);
            return;
        }
        float s = (float) maxW / w;
        g.pose().pushPose();
        g.pose().translate(cx - maxW / 2f, y + (1 - s) * font.lineHeight / 2f, 0);
        g.pose().scale(s, s, 1f);
        g.drawString(font, text, 0, 0, color, true);
        g.pose().popPose();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(g, mouseX, mouseY, partialTick);
        // Panneau sombre façon parchemin : noir, or ancien, rouge sombre.
        g.fill(left - 2, top - 2, left + PANEL_W + 2, top + PANEL_H + 2, GOLD);
        g.fill(left, top, left + PANEL_W, top + PANEL_H, 0xF01A120B);
        g.fill(left + 4, top + 24, left + PREVIEW_W + 4, top + PANEL_H - 6, 0xFF2B1D12);
        g.fill(left, top, left + PANEL_W, top + 20, 0xFF4A1010);
        g.fill(left, top + 20, left + PANEL_W, top + 21, GOLD);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        g.drawCenteredString(font, "✂ Chez le tailleur — " + ClientState.zone(), left + PANEL_W / 2, top + 6, TEXT_ON);

        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, left + 6, top + 26, left + PREVIEW_W + 2, top + PANEL_H - 8,
                    62, 0.0625f, mouseX, mouseY, mc.player);
        }

        // en-têtes de colonnes
        drawFit(g, "Style", colX + 115, top + 23, 80, TEXT_OFF);
        drawFit(g, "Couleur", colX + 226, top + 23, 80, TEXT_OFF);
        drawFit(g, "Motif", colX + 322, top + 23, 60, TEXT_OFF);

        for (int i = 0; i < Garment.MENU_ORDER.length; i++) {
            Garment gar = Garment.MENU_ORDER[i];
            int y = top + 34 + i * ROW_H;
            int ty = y + 4;
            Wardrobe.Variant v = Wardrobe.parse(gar, draft.get(gar));
            boolean worn = v != null;

            drawFit(g, gar.label, colX + 27, ty, 56, TEXT);

            ClothingStyles.Style st = Wardrobe.style(gar, styles.get(gar));
            drawFit(g, st == null ? "?" : st.label(), colX + 115, ty, 86, worn ? TEXT_ON : TEXT_OFF);

            if (!worn) {
                drawFit(g, "— aucun —", colX + 226, ty, 74, TEXT_OFF);
            } else {
                g.fill(colX + 190, y + 3, colX + 200, y + 13, GOLD);
                g.fill(colX + 191, y + 4, colX + 199, y + 12, 0xFF000000 | v.color().rgb());
                drawFit(g, v.color().label(), colX + 232, ty, 60, TEXT_ON);
            }

            Wardrobe.Motif m = Wardrobe.motif(motifs.get(gar));
            drawFit(g, m == null ? "Uni" : m.label(), colX + 322, ty, 56, worn ? TEXT : TEXT_OFF);
        }
    }

    @Override
    public void onClose() {
        ClientState.setPreview(null);
        super.onClose();
    }

    @Override
    public void removed() {
        ClientState.setPreview(null);
        super.removed();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
