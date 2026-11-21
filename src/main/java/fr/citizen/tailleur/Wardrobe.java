package fr.citizen.tailleur;

import fr.citizen.tailleur.paint.ClothingStyles;
import fr.citizen.tailleur.paint.ClothingStyles.Style;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Catalogue du tailleur : pour chaque emplacement, des styles (costard, sweat à capuche, masque de crâne…),
 * chacun en 14 couleurs x 6 motifs. Une variante s'écrit "style_couleur_motif", ex. "costard_noir_raye".
 * Les textures sont dessinées à la volée côté client (aucun PNG fixe).
 */
public final class Wardrobe {
    public record Color(String id, String label, int rgb) {}
    public record Motif(String id, String label) {}
    public record Variant(Style style, Color color, Motif motif) {
        public String id() { return style.id() + "_" + color.id() + "_" + motif.id(); }
    }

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

    /** Couleur secondaire (motif bicolore, cravates, pompons…). */
    private static final Map<String, String> ACCENT = Map.ofEntries(
            Map.entry("noir", "rouge"), Map.entry("gris", "noir"), Map.entry("blanc", "bleu"),
            Map.entry("lin", "brun"), Map.entry("sable", "vert"), Map.entry("brun", "lin"),
            Map.entry("rouille", "noir"), Map.entry("rouge", "moutarde"), Map.entry("bordeaux", "lin"),
            Map.entry("moutarde", "bordeaux"), Map.entry("olive", "brun"), Map.entry("vert", "sable"),
            Map.entry("bleu", "blanc"), Map.entry("violet", "moutarde"));

    public static final List<Motif> MOTIFS = List.of(
            new Motif("uni", "Uni"),
            new Motif("raye", "Rayé"),
            new Motif("carreaux", "Carreaux"),
            new Motif("brode", "Brodé"),
            new Motif("use", "Usé"),
            new Motif("bicolore", "Bicolore"));

    private static final Map<Garment, List<Style>> STYLES = new EnumMap<>(Garment.class);
    static {
        for (Garment g : Garment.values()) STYLES.put(g, ClothingStyles.forSlot(g.id));
    }

    private Wardrobe() {}

    public static List<Style> styles(Garment g) {
        return STYLES.get(g);
    }

    public static Style style(Garment g, String id) {
        for (Style s : STYLES.get(g)) if (s.id().equals(id)) return s;
        return null;
    }

    public static Color color(String id) {
        for (Color c : COLORS) if (c.id().equals(id)) return c;
        return null;
    }

    public static Color accent(Color c) {
        Color a = color(ACCENT.getOrDefault(c.id(), c.id()));
        return a == null ? c : a;
    }

    public static Motif motif(String id) {
        for (Motif m : MOTIFS) if (m.id().equals(id)) return m;
        return null;
    }

    public static int colorIndex(String id) {
        for (int i = 0; i < COLORS.size(); i++) if (COLORS.get(i).id().equals(id)) return i;
        return -1;
    }

    public static int motifIndex(String id) {
        for (int i = 0; i < MOTIFS.size(); i++) if (MOTIFS.get(i).id().equals(id)) return i;
        return 0;
    }

    public static int styleIndex(Garment g, String id) {
        List<Style> l = STYLES.get(g);
        for (int i = 0; i < l.size(); i++) if (l.get(i).id().equals(id)) return i;
        return 0;
    }

    /**
     * Lit une variante. Accepte aussi les anciens formats ("couleur_motif" et "couleur") :
     * le style par défaut de l'emplacement est alors utilisé.
     */
    public static Variant parse(Garment g, String v) {
        if (v == null || v.isEmpty()) return null;
        String[] p = v.split("_");
        String st, co, mo;
        if (p.length == 3) { st = p[0]; co = p[1]; mo = p[2]; }
        else if (p.length == 2) { st = STYLES.get(g).get(0).id(); co = p[0]; mo = p[1]; }
        else if (p.length == 1) { st = STYLES.get(g).get(0).id(); co = p[0]; mo = "uni"; }
        else return null;
        Style s = style(g, st);
        Color c = color(co);
        Motif m = motif(mo);
        if (s == null || c == null || m == null) return null;
        return new Variant(s, c, m);
    }

    public static String normalize(Garment g, String v) {
        Variant var = parse(g, v);
        return var == null ? null : var.id();
    }

    public static String variant(String style, String color, String motif) {
        return style + "_" + color + "_" + motif;
    }

    /** Nombre total de combinaisons proposées. */
    public static int combinations() {
        int n = 0;
        for (List<Style> l : STYLES.values()) n += l.size();
        return n * COLORS.size() * MOTIFS.size();
    }
}
