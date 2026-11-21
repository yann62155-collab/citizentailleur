package fr.citizen.tailleur.client;

import fr.citizen.tailleur.Garment;
import fr.citizen.tailleur.Outfit;
import fr.citizen.tailleur.Wardrobe;
import fr.citizen.tailleur.network.ChangeOutfitPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.EnumMap;
import java.util.Map;

/**
 * Garde-robe du tailleur. Pour chaque pièce : une couleur (ou rien) et un motif.
 * 14 couleurs x 6 motifs = 84 variantes par pièce, aperçu en direct sur le joueur.
 */
public class WardrobeScreen extends Screen {
    private static final int PANEL_W = 412;
    private static final int PANEL_H = 214;
    private static final int ROW_H = 22;
    private static final int GOLD = 0xFFB8892B;

    private Outfit draft;
    /** Motif choisi pour chaque pièce, gardé en mémoire même quand la pièce est retirée. */
    private final Map<Garment, String> motifs = new EnumMap<>(Garment.class);
    private int left, top;

    public WardrobeScreen() {
        super(Component.literal("Tailleur"));
    }

    @Override
    protected void init() {
        if (draft == null) {
            Minecraft mc = Minecraft.getInstance();
            draft = mc.player == null ? Outfit.EMPTY : ClientState.outfit(mc.player.getUUID()).sanitized();
            for (Garment g : Garment.values()) {
                String v = draft.get(g);
                motifs.put(g, v == null ? "uni" : Wardrobe.motifOf(v));
            }
        }
        ClientState.setPreview(draft);

        left = (width - PANEL_W) / 2;
        top = (height - PANEL_H) / 2;
        int colX = left + 120;

        for (int i = 0; i < Garment.MENU_ORDER.length; i++) {
            Garment g = Garment.MENU_ORDER[i];
            int y = top + 28 + i * ROW_H;
            addRenderableWidget(Button.builder(Component.literal("<"), b -> cycleColor(g, -1)).bounds(colX + 54, y, 16, 18).build());
            addRenderableWidget(Button.builder(Component.literal(">"), b -> cycleColor(g, 1)).bounds(colX + 162, y, 16, 18).build());
            addRenderableWidget(Button.builder(Component.literal("<"), b -> cycleMotif(g, -1)).bounds(colX + 186, y, 16, 18).build());
            addRenderableWidget(Button.builder(Component.literal(">"), b -> cycleMotif(g, 1)).bounds(colX + 268, y, 16, 18).build());
        }

        int by = top + PANEL_H - 26;
        addRenderableWidget(Button.builder(Component.literal("Enfiler"), b -> apply())
                .bounds(colX + 54, by, 70, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Tout retirer"), b -> {
                    draft = Outfit.EMPTY;
                    ClientState.setPreview(draft);
                })
                .bounds(colX + 130, by, 76, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Fermer"), b -> onClose())
                .bounds(colX + 212, by, 72, 20).build());
    }

    /** Couleur : aucun → couleur 1 → ... → couleur 14 → aucun. */
    private void cycleColor(Garment g, int dir) {
        int n = Wardrobe.COLORS.size();
        int idx = Wardrobe.colorIndex(Wardrobe.colorOf(draft.get(g))); // -1 = aucun
        int next = Math.floorMod(idx + 1 + dir, n + 1) - 1;
        draft = draft.with(g, next < 0 ? null : Wardrobe.variant(Wardrobe.COLORS.get(next).id(), motifs.get(g)));
        ClientState.setPreview(draft);
    }

    /** Motif : si la pièce n'est pas portée, on l'enfile dans la première couleur. */
    private void cycleMotif(Garment g, int dir) {
        int n = Wardrobe.MOTIFS.size();
        String motif = Wardrobe.MOTIFS.get(Math.floorMod(Wardrobe.motifIndex(motifs.get(g)) + dir, n)).id();
        motifs.put(g, motif);
        String color = Wardrobe.colorOf(draft.get(g));
        if (color == null) color = Wardrobe.COLORS.get(0).id();
        draft = draft.with(g, Wardrobe.variant(color, motif));
        ClientState.setPreview(draft);
    }

    private void apply() {
        PacketDistributor.sendToServer(new ChangeOutfitPayload(draft));
        onClose();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(g, mouseX, mouseY, partialTick);
        // Panneau sombre façon parchemin : noir, or ancien, rouge sombre.
        g.fill(left - 2, top - 2, left + PANEL_W + 2, top + PANEL_H + 2, GOLD);
        g.fill(left, top, left + PANEL_W, top + PANEL_H, 0xF01A120B);
        g.fill(left + 4, top + 22, left + 112, top + PANEL_H - 6, 0xFF2B1D12); // cadre de l'aperçu
        g.fill(left, top, left + PANEL_W, top + 20, 0xFF4A1010);
        g.fill(left, top + 20, left + PANEL_W, top + 21, GOLD);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        g.drawCenteredString(font, "✂ Chez le tailleur — " + ClientState.zone(), left + PANEL_W / 2, top + 6, 0xFFF2D27A);

        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, left + 6, top + 24, left + 110, top + PANEL_H - 8,
                    70, 0.0625f, mouseX, mouseY, mc.player);
        }

        int colX = left + 120;
        for (int i = 0; i < Garment.MENU_ORDER.length; i++) {
            Garment gar = Garment.MENU_ORDER[i];
            int y = top + 28 + i * ROW_H;
            g.drawString(font, gar.label, colX, y + 5, 0xFFE9D8AE, true);

            String variant = draft.get(gar);
            Wardrobe.Color c = variant == null ? null : Wardrobe.color(Wardrobe.colorOf(variant));
            if (c == null) {
                g.drawCenteredString(font, "— aucun —", colX + 116, y + 5, 0xFF8C7B62);
            } else {
                // pastille de couleur bordée d'or
                g.fill(colX + 74, y + 4, colX + 84, y + 14, GOLD);
                g.fill(colX + 75, y + 5, colX + 83, y + 13, 0xFF000000 | c.rgb());
                g.drawCenteredString(font, c.label(), colX + 122, y + 5, 0xFFF2D27A);
            }

            Wardrobe.Motif m = Wardrobe.motif(motifs.get(gar));
            int motifColor = c == null ? 0xFF8C7B62 : 0xFFE9D8AE;
            g.drawCenteredString(font, m == null ? "Uni" : m.label(), colX + 235, y + 5, motifColor);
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
