package fr.citizen.tailleur;

/**
 * Les pièces de vêtement. L'ordre de l'enum = l'ordre de rendu (de la plus proche du skin à la plus éloignée).
 * "inflate" = épaisseur ajoutée au modèle du joueur (le calque extérieur du skin est à 0.25, le chapeau à 0.5).
 */
public enum Garment {
    TEESHIRT("teeshirt", "Tee-shirt", 0.27f, false, true, true, false),
    PANTALON("pantalon", "Pantalon", 0.29f, false, true, false, true),
    PULL("pull", "Pull", 0.32f, false, true, true, false),
    VESTE("veste", "Veste", 0.38f, false, true, true, false),
    CAGOULE("cagoule", "Cagoule", 0.55f, true, false, false, false),
    MASQUE("masque", "Masque", 0.62f, true, false, false, false);

    /** Ordre d'affichage dans la garde-robe (de la tête aux pieds). */
    public static final Garment[] MENU_ORDER = {CAGOULE, MASQUE, VESTE, PULL, TEESHIRT, PANTALON};

    public final String id;
    public final String label;
    public final float inflate;
    public final boolean head, body, arms, legs;

    Garment(String id, String label, float inflate, boolean head, boolean body, boolean arms, boolean legs) {
        this.id = id;
        this.label = label;
        this.inflate = inflate;
        this.head = head;
        this.body = body;
        this.arms = arms;
        this.legs = legs;
    }

    public static Garment byId(String id) {
        for (Garment g : values()) if (g.id.equals(id)) return g;
        return null;
    }
}
