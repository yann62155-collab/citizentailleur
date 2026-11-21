package fr.citizen.tailleur.client;

import fr.citizen.tailleur.Outfit;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Données reçues du serveur (côté client uniquement). Pas d'import client : chargeable sans risque. */
public final class ClientState {
    private static final Map<UUID, Outfit> OUTFITS = new ConcurrentHashMap<>();
    private static volatile String zone = "";
    /** Tenue en cours d'essayage dans la garde-robe (aperçu sur le joueur local), sinon null. */
    private static volatile Outfit preview;

    private ClientState() {}

    public static void setOutfit(UUID player, Outfit outfit) {
        if (outfit == null || outfit.isEmpty()) OUTFITS.remove(player);
        else OUTFITS.put(player, outfit);
    }

    public static Outfit outfit(UUID player) {
        return OUTFITS.getOrDefault(player, Outfit.EMPTY);
    }

    public static void setZone(String name) {
        zone = name == null ? "" : name;
    }

    public static String zone() {
        return zone;
    }

    public static boolean inZone() {
        return !zone.isEmpty();
    }

    public static Outfit preview() {
        return preview;
    }

    public static void setPreview(Outfit o) {
        preview = o;
    }

    public static void reset() {
        OUTFITS.clear();
        zone = "";
        preview = null;
    }
}
