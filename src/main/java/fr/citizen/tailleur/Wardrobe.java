package fr.citizen.tailleur;

import java.util.List;

/** Catalogue du tailleur : chaque pièce existe dans toutes ces couleurs (une texture par pièce et par couleur). */
public final class Wardrobe {
    public record Fabric(String id, String label) {}

    public static final List<Fabric> FABRICS = List.of(
            new Fabric("noir", "Noir"),
            new Fabric("brun", "Brun"),
            new Fabric("rouge", "Rouge sombre"),
            new Fabric("vert", "Vert forêt"),
            new Fabric("bleu", "Bleu nuit"),
            new Fabric("gris", "Gris"),
            new Fabric("lin", "Lin"),
            new Fabric("blanc", "Blanc"));

    private Wardrobe() {}

    public static Fabric fabric(String id) {
        for (Fabric f : FABRICS) if (f.id().equals(id)) return f;
        return null;
    }

    public static int indexOf(String id) {
        for (int i = 0; i < FABRICS.size(); i++) if (FABRICS.get(i).id().equals(id)) return i;
        return -1;
    }

    /** Chemin de texture : assets/citizentailleur/textures/clothing/&lt;piece&gt;_&lt;couleur&gt;.png */
    public static String texturePath(Garment g, String fabric) {
        return "textures/clothing/" + g.id + "_" + fabric + ".png";
    }
}
