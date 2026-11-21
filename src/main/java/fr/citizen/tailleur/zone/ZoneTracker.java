package fr.citizen.tailleur.zone;

import fr.citizen.tailleur.network.ModNetwork;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Sait dans quelle zone de tailleur se trouve chaque joueur et prévient son client quand ça change. */
public final class ZoneTracker {
    private static final Map<UUID, String> CURRENT = new HashMap<>();

    private ZoneTracker() {}

    public static ZoneData.Zone zoneOf(ServerPlayer player) {
        return ZoneData.get(player.server).find(player.level().dimension().location().toString(), player.blockPosition());
    }

    public static void update(ServerPlayer player) {
        ZoneData.Zone z = zoneOf(player);
        String name = z == null ? "" : z.name();
        String before = CURRENT.get(player.getUUID());
        if (name.equals(before)) return;
        CURRENT.put(player.getUUID(), name);
        ModNetwork.sendZoneState(player, name);
    }

    public static void forget(ServerPlayer player) {
        CURRENT.remove(player.getUUID());
    }

    /** Après suppression d'une zone : on force le recalcul pour tout le monde. */
    public static void resetAll() {
        CURRENT.clear();
    }
}
