package fr.citizen.tailleur.zone;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Lit la sélection WorldEdit (//pos1 //pos2 ou la hache en bois) d'un joueur, par réflexion :
 * pas de dépendance de compilation, le mod marche aussi si WorldEdit n'est pas installé.
 */
public final class WorldEditBridge {

    public record Selection(BlockPos min, BlockPos max) {}

    /** Erreur lisible pour le joueur. */
    public static final class SelectionException extends Exception {
        public SelectionException(String msg) { super(msg); }
    }

    private WorldEditBridge() {}

    public static boolean isInstalled() {
        try {
            Class.forName("com.sk89q.worldedit.WorldEdit");
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    public static Selection getSelection(ServerPlayer player) throws SelectionException {
        if (!isInstalled()) {
            throw new SelectionException("WorldEdit n'est pas installé sur le serveur. Utilise : /tailleur zone creer <nom> <x1 y1 z1> <x2 y2 z2>");
        }
        try {
            Class<?> weClass = Class.forName("com.sk89q.worldedit.WorldEdit");
            Object we = weClass.getMethod("getInstance").invoke(null);
            Object sessions = weClass.getMethod("getSessionManager").invoke(we);
            Class<?> smClass = Class.forName("com.sk89q.worldedit.session.SessionManager");
            Object session = smClass.getMethod("findByName", String.class)
                    .invoke(sessions, player.getGameProfile().getName());
            if (session == null) throw new SelectionException("Aucune sélection WorldEdit. Fais //pos1 et //pos2 (ou la hache en bois) puis recommence.");

            Class<?> lsClass = Class.forName("com.sk89q.worldedit.LocalSession");
            Object world = lsClass.getMethod("getSelectionWorld").invoke(session);
            if (world == null) throw new SelectionException("Aucune sélection WorldEdit. Fais //pos1 et //pos2 (ou la hache en bois) puis recommence.");

            Class<?> worldClass = Class.forName("com.sk89q.worldedit.world.World");
            Object region;
            try {
                region = lsClass.getMethod("getSelection", worldClass).invoke(session, world);
            } catch (InvocationTargetException e) {
                throw new SelectionException("Sélection WorldEdit incomplète : il faut //pos1 ET //pos2.");
            }
            Class<?> regionClass = Class.forName("com.sk89q.worldedit.regions.Region");
            Object min = regionClass.getMethod("getMinimumPoint").invoke(region);
            Object max = regionClass.getMethod("getMaximumPoint").invoke(region);
            return new Selection(toPos(min), toPos(max));
        } catch (SelectionException e) {
            throw e;
        } catch (Throwable t) {
            throw new SelectionException("Impossible de lire la sélection WorldEdit (" + t.getClass().getSimpleName()
                    + "). Utilise : /tailleur zone creer <nom> <x1 y1 z1> <x2 y2 z2>");
        }
    }

    private static BlockPos toPos(Object vec) throws ReflectiveOperationException {
        return new BlockPos(coord(vec, "x"), coord(vec, "y"), coord(vec, "z"));
    }

    /** WorldEdit 7.3 : x() ; versions plus anciennes : getX() / getBlockX(). */
    private static int coord(Object vec, String axis) throws ReflectiveOperationException {
        String up = axis.toUpperCase();
        for (String name : new String[]{axis, "get" + up, "getBlock" + up}) {
            try {
                Method m = vec.getClass().getMethod(name);
                return ((Number) m.invoke(vec)).intValue();
            } catch (NoSuchMethodException ignored) {
                // on essaie le nom suivant
            }
        }
        throw new NoSuchMethodException("coordonnée " + axis);
    }
}
