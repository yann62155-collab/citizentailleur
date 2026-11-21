package fr.citizen.tailleur;

/**
 * Les emplacements de vêtement. L'ordre de l'enum = l'ordre de rendu (du plus proche du skin au plus éloigné).
 * inflate = épaisseur ajoutée au modèle (calque extérieur du skin : 0.25, chapeau : 0.5) ;
 * headInflate = épaisseur sur la tête (toujours au-dessus du chapeau du skin).
 */
public enum Garment {
    TEESHIRT("teeshirt", "Haut", 0.27f, 0.51f),
    PANTALON("pantalon", "Bas", 0.29f, 0.51f),
    CHAUSSURES("chaussures", "Chaussures", 0.31f, 0.51f),
    PULL("pull", "Pull / Sweat", 0.33f, 0.52f),
    VESTE("veste", "Veste", 0.39f, 0.53f),
    GANTS("gants", "Gants", 0.42f, 0.51f),
    CAGOULE("cagoule", "Tête", 0.55f, 0.56f),
    MASQUE("masque", "Masque", 0.62f, 0.62f);

    /** Ordre d'affichage dans la garde-robe (de la tête aux pieds). */
    public static final Garment[] MENU_ORDER = {CAGOULE, MASQUE, VESTE, PULL, TEESHIRT, GANTS, PANTALON, CHAUSSURES};

    public final String id;
    public final String label;
    public final float inflate;
    public final float headInflate;

    Garment(String id, String label, float inflate, float headInflate) {
        this.id = id;
        this.label = label;
        this.inflate = inflate;
        this.headInflate = headInflate;
    }

    public static Garment byId(String id) {
        for (Garment g : values()) if (g.id.equals(id)) return g;
        return null;
    }
}
