package fr.citizen.tailleur;

import java.util.List;

/**
 * Catalogue du tailleur : chaque pièce existe dans 14 couleurs x 6 motifs = 84 variantes
 * (6 pièces → 504 textures). Une variante s'écrit "couleur_motif", ex. "rouge_raye".
 */
public final class Wardrobe {
    public record Color(String id, String label, int rgb) {}
    public record Motif(String id, String label) {}

    public static final List<Color> COLORS = List.of(
            new Color("noir", "Noir", 0x262220),
            new Color("gris", "Gris", 0x6C6A66),
            new Color("blanc", "Blanc", 0xE6E0D4),
            new Color("lin", "Lin", 0xC9B48A),
            new Color("sable", "Sable", 0xB09260),
            new Color("brun", "Brun", 0x5C3C24),
            new Color("rouille", "Rouille", 0x964E26),
            new Color("rouge", "Rouge", 0x821E1E),
            new Color("bordeaux", "Bordeaux", 0x581628),
            new Color("moutarde", "Moutarde", 0xB8922E),
            new Color("olive", "Olive", 0x626630),
            new Color("vert", "Vert forêt", 0x2C4C2A),
            new Color("bleu", "Bleu nuit", 0x223254),
            new Color("violet", "Violet", 0x4A285C));

    public static final List<Motif> MOTIFS = List.of(
            new Motif("uni", "Uni"),
            new Motif("raye", "Rayé"),
            new Motif("carreaux", "Carreaux"),
            new Motif("brode", "Brodé"),
            new Motif("use", "Usé"),
            new Motif("bicolore", "Bicolore"));

    private Wardrobe() {}

    public static Color color(String id) {
        for (Color c : COLORS) if (c.id().equals(id)) return c;
        return null;
    }

    public static Motif motif(String id) {
        for (Motif m : MOTIFS) if (m.id().equals(id)) return m;
        return null;
    }

    public static String variant(String color, String motif) {
        return color + "_" + motif;
    }

    /** Partie couleur d'une variante ("rouge_raye" → "rouge"). Ancien format sans motif accepté. */
    public static String colorOf(String variant) {
        if (variant == null) return null;
        int i = variant.indexOf('_');
        return i < 0 ? variant : variant.substring(0, i);
    }

    public static String motifOf(String variant) {
        if (variant == null) return null;
        int i = variant.indexOf('_');
        return i < 0 ? "uni" : variant.substring(i + 1);
    }

    /** Remet une variante au bon format, ou null si elle n'existe pas. */
    public static String normalize(String variant) {
        String c = colorOf(variant), m = motifOf(variant);
        if (color(c) == null || motif(m) == null) return null;
        return variant(c, m);
    }

    public static boolean isValid(String variant) {
        return normalize(variant) != null;
    }

    public static int colorIndex(String id) {
        for (int i = 0; i < COLORS.size(); i++) if (COLORS.get(i).id().equals(id)) return i;
        return -1;
    }

    public static int motifIndex(String id) {
        for (int i = 0; i < MOTIFS.size(); i++) if (MOTIFS.get(i).id().equals(id)) return i;
        return 0;
    }

    /** Chemin de texture : assets/citizentailleur/textures/clothing/&lt;piece&gt;_&lt;couleur&gt;_&lt;motif&gt;.png */
    public static String texturePath(Garment g, String variant) {
        return "textures/clothing/" + g.id + "_" + variant + ".png";
    }
}
