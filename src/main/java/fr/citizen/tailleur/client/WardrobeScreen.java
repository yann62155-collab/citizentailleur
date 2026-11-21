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

/** Garde-robe du tailleur : choisir une couleur (ou rien) pour chaque pièce, aperçu en direct sur le joueur. */
public class WardrobeScreen extends Screen {
    private static final int PANEL_W = 300;
    private static final int PANEL_H = 210;
    private static final int ROW_H = 22;
    private static final int GOLD = 0xFFB8892B;

    private Outfit draft;
    private int left, top;

    public WardrobeScreen() {
        super(Component.literal("Tailleur"));
    }

    @Override
    protected void init() {
        if (draft == null) {
            Minecraft mc = Minecraft.getInstance();
            draft = mc.player == null ? Outfit.EMPTY : ClientState.outfit(mc.player.getUUID());
        }
        ClientState.setPreview(draft);

        left = (width - PANEL_W) / 2;
        top = (height - PANEL_H) / 2;
        int colX = left + 120;

        for (int i = 0; i < Garment.MENU_ORDER.length; i++) {
            Garment g = Garment.MENU_ORDER[i];
            int y = top + 30 + i * ROW_H;
            addRenderableWidget(Button.builder(Component.literal("<"), b -> cycle(g, -1))
                    .bounds(colX + 70, y, 20, 18).build());
            addRenderableWidget(Button.builder(Component.literal(">"), b -> cycle(g, 1))
                    .bounds(colX + 160, y, 20, 18).build());
        }

        int by = top + PANEL_H - 28;
        addRenderableWidget(Button.builder(Component.literal("Enfiler"), b -> apply())
                .bounds(left + 120, by, 56, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Tout retirer"), b -> {
                    draft = Outfit.EMPTY;
                    ClientState.setPreview(draft);
                })
                .bounds(left + 180, by, 60, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Fermer"), b -> onClose())
                .bounds(left + 244, by, 48, 20).build());
    }

    /** Fait défiler : aucun → couleur 1 → ... → couleur N → aucun. */
    private void cycle(Garment g, int dir) {
        int n = Wardrobe.FABRICS.size();
        int idx = Wardrobe.indexOf(draft.get(g)); // -1 = aucun
        int next = Math.floorMod(idx + 1 + dir, n + 1) - 1;
        draft = draft.with(g, next < 0 ? null : Wardrobe.FABRICS.get(next).id());
        ClientState.setPreview(draft);
    }

    private void apply() {
        PacketDistributor.sendToServer(new ChangeOutfitPayload(draft));
        onClose();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(g, mouseX, mouseY, partialTick);
        // Panneau façon parchemin sombre : noir, or ancien, rouge sombre.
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
            int y = top + 30 + i * ROW_H;
            g.drawString(font, gar.label, colX, y + 5, 0xFFE9D8AE, true);
            String id = draft.get(gar);
            Wardrobe.Fabric f = id == null ? null : Wardrobe.fabric(id);
            String value = f == null ? "— aucun —" : f.label();
            g.drawCenteredString(font, value, colX + 125, y + 5, f == null ? 0xFF8C7B62 : 0xFFF2D27A);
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
