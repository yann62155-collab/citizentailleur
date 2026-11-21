package fr.citizen.tailleur.client;

import com.mojang.blaze3d.platform.NativeImage;
import fr.citizen.tailleur.CitizenTailleur;
import fr.citizen.tailleur.Garment;
import fr.citizen.tailleur.Wardrobe;
import fr.citizen.tailleur.paint.Canvas;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

/** Dessine chaque variante une seule fois (au premier affichage) et la garde en mémoire graphique. */
public final class ClothingTextures {
    private static final Map<String, ResourceLocation> CACHE = new HashMap<>();

    private ClothingTextures() {}

    public static ResourceLocation get(Garment g, Wardrobe.Variant v) {
        String key = g.id + "/" + v.id();
        ResourceLocation rl = CACHE.get(key);
        if (rl != null) return rl;

        Canvas c = new Canvas(v.color().rgb(), Wardrobe.accent(v.color()).rgb(), v.motif().id(), v.id().hashCode());
        v.style().painter().accept(c);
        c.finish();

        NativeImage img = new NativeImage(Canvas.SIZE, Canvas.SIZE, true);
        int[] px = c.pixels();
        for (int y = 0; y < Canvas.SIZE; y++) {
            for (int x = 0; x < Canvas.SIZE; x++) {
                int argb = px[y * Canvas.SIZE + x];
                // NativeImage attend de l'ABGR
                int abgr = (argb & 0xFF00FF00) | ((argb >> 16) & 0xFF) | ((argb & 0xFF) << 16);
                img.setPixelRGBA(x, y, abgr);
            }
        }
        rl = CitizenTailleur.id("generated/" + g.id + "/" + v.id());
        Minecraft.getInstance().getTextureManager().register(rl, new DynamicTexture(img));
        CACHE.put(key, rl);
        return rl;
    }
}
