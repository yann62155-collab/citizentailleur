package fr.citizen.tailleur.paint;

import java.util.Random;

/**
 * Toile 64x64 au format skin Minecraft (calque de base) sur laquelle on « coud » un vêtement.
 * Java pur, sans dépendance au jeu : les textures sont générées à la volée côté client.
 * Couleurs en ARGB (0xAARRGGBB).
 */
public final class Canvas {
    public static final int SIZE = 64;

    /** Un pavé du modèle joueur : origine UV (u,v) et dimensions (w,h,d). */
    public record Part(int u, int v, int w, int h, int d) {}

    public enum Face { TOP, BOTTOM, RIGHT, FRONT, LEFT, BACK }

    public static final Part HEAD = new Part(0, 0, 8, 8, 8);
    public static final Part BODY = new Part(16, 16, 8, 12, 4);
    public static final Part RARM = new Part(40, 16, 4, 12, 4);
    public static final Part LARM = new Part(32, 48, 4, 12, 4);
    public static final Part RLEG = new Part(0, 16, 4, 12, 4);
    public static final Part LLEG = new Part(16, 48, 4, 12, 4);
    public static final Part[] ARMS = {RARM, LARM};
    public static final Part[] LEGS = {RLEG, LLEG};
    public static final Face[] SIDES = {Face.RIGHT, Face.FRONT, Face.LEFT, Face.BACK};

    /** Une teinte, éventuellement dépendante de la position (motifs). */
    @FunctionalInterface
    public interface Tone { int at(int x, int y); }

    public static final int LEATHER = 0x3B2616;
    public static final int BRASS = 0xC4A048;
    public static final int GOLD = 0xD6AC40;
    public static final int SILVER = 0xC4C6CC;
    public static final int SHIRT = 0xECE8E0;
    public static final int INK = 0x1A1614;

    private final int[] px = new int[SIZE * SIZE];
    public final int base, second, trim;
    public final String motif;
    public final boolean darkBase;
    private final double contrast;
    private final Random rnd;

    public Canvas(int base, int second, String motif, long seed) {
        this.base = base & 0xFFFFFF;
        this.second = second & 0xFFFFFF;
        this.motif = motif;
        this.rnd = new Random(seed);
        double l = lum(this.base);
        this.darkBase = l < 110;
        this.contrast = darkBase ? 1.45 : 0.62;
        this.trim = l < 150 ? GOLD : 0x6E1818;
    }

    // ------------------------------------------------------------------ couleurs

    public static double lum(int rgb) {
        return 0.3 * ((rgb >> 16) & 255) + 0.59 * ((rgb >> 8) & 255) + 0.11 * (rgb & 255);
    }

    public static int shade(int rgb, double f) {
        int r = clamp((int) (((rgb >> 16) & 255) * f));
        int g = clamp((int) (((rgb >> 8) & 255) * f));
        int b = clamp((int) ((rgb & 255) * f));
        return (r << 16) | (g << 8) | b;
    }

    public static int mix(int a, int b, double t) {
        int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return (clamp(r) << 16) | (clamp(g) << 8) | clamp(bl);
    }

    private static int clamp(int v) {
        return Math.max(0, Math.min(255, v));
    }

    /** Couleur du tissu à cette position, motif compris. */
    public int cloth(int x, int y, double f, boolean useSecond) {
        int col = (useSecond && "bicolore".equals(motif)) ? second : base;
        double k = f;
        switch (motif) {
            case "raye" -> { if (x % 3 == 0) k *= contrast; }
            case "carreaux" -> {
                boolean ox = x % 4 == 0, oy = y % 4 == 0;
                if (ox && oy) k *= contrast < 1 ? contrast * contrast : 1.7;
                else if (ox || oy) k *= contrast;
                else if ((x + y) % 8 == 2) k *= 0.92;
            }
            default -> { }
        }
        double noise = "use".equals(motif) ? 0.11 : 0.05;
        return shade(col, k * (1.0 + (rnd.nextDouble() * 2 - 1) * noise));
    }

    // ------------------------------------------------------------------ teintes prêtes à l'emploi

    public Tone fab(double f) { return (x, y) -> cloth(x, y, f, false); }
    public Tone fab() { return fab(1.0); }
    /** Partie qui prend la 2ᵉ couleur en motif bicolore (manches, une jambe…). */
    public Tone sec(double f) { return (x, y) -> cloth(x, y, f, true); }
    public Tone sec() { return sec(1.0); }
    /** Ourlet, col, poignet : galon doré en motif brodé. */
    public Tone hem(double f) {
        return (x, y) -> "brode".equals(motif) ? (x % 3 != 0 ? trim : shade(trim, 0.7)) : cloth(x, y, f, false);
    }
    public Tone hemSec(double f) {
        return (x, y) -> "brode".equals(motif) ? (x % 3 != 0 ? trim : shade(trim, 0.7)) : cloth(x, y, f, true);
    }
    /** Côtes de tricot (alternance). */
    public Tone rib(double f) {
        return (x, y) -> "brode".equals(motif) ? (x % 3 != 0 ? trim : shade(trim, 0.7)) : cloth(x, y, x % 2 == 0 ? f : f * 0.9, false);
    }
    public static Tone solid(int rgb) { return (x, y) -> rgb; }
    /** Couleur unie avec un léger grain. */
    public Tone grain(int rgb, double f) { return (x, y) -> shade(rgb, f * (1.0 + (rnd.nextDouble() * 2 - 1) * 0.05)); }
    /** Détail lisible sur le tissu : clair sur tissu foncé, foncé sur tissu clair. */
    public int detail() { return darkBase ? 0xE6DFD0 : INK; }

    // ------------------------------------------------------------------ dessin

    public int[] faceRect(Part p, Face f) {
        return switch (f) {
            case TOP -> new int[]{p.u() + p.d(), p.v(), p.w(), p.d()};
            case BOTTOM -> new int[]{p.u() + p.d() + p.w(), p.v(), p.w(), p.d()};
            case RIGHT -> new int[]{p.u(), p.v() + p.d(), p.d(), p.h()};
            case FRONT -> new int[]{p.u() + p.d(), p.v() + p.d(), p.w(), p.h()};
            case LEFT -> new int[]{p.u() + p.d() + p.w(), p.v() + p.d(), p.d(), p.h()};
            case BACK -> new int[]{p.u() + 2 * p.d() + p.w(), p.v() + p.d(), p.w(), p.h()};
        };
    }

    public void set(int x, int y, int rgb) {
        if (x >= 0 && y >= 0 && x < SIZE && y < SIZE) px[y * SIZE + x] = 0xFF000000 | (rgb & 0xFFFFFF);
    }

    public void clearPx(int x, int y) {
        if (x >= 0 && y >= 0 && x < SIZE && y < SIZE) px[y * SIZE + x] = 0;
    }

    /** Remplit un rectangle local [lx0,lx1[ x [ly0,ly1[ d'une face (bornes automatiquement limitées). */
    public void fill(Part p, Face f, int lx0, int ly0, int lx1, int ly1, Tone t) {
        int[] r = faceRect(p, f);
        for (int ly = Math.max(0, ly0); ly < Math.min(r[3], ly1); ly++)
            for (int lx = Math.max(0, lx0); lx < Math.min(r[2], lx1); lx++)
                set(r[0] + lx, r[1] + ly, t.at(r[0] + lx, r[1] + ly));
    }

    public void face(Part p, Face f, Tone t) { fill(p, f, 0, 0, 99, 99, t); }

    public void dot(Part p, Face f, int lx, int ly, Tone t) { fill(p, f, lx, ly, lx + 1, ly + 1, t); }

    public void dot(Part p, Face f, int lx, int ly, int rgb) { dot(p, f, lx, ly, solid(rgb)); }

    public void clear(Part p, Face f, int lx0, int ly0, int lx1, int ly1) {
        int[] r = faceRect(p, f);
        for (int ly = Math.max(0, ly0); ly < Math.min(r[3], ly1); ly++)
            for (int lx = Math.max(0, lx0); lx < Math.min(r[2], lx1); lx++)
                clearPx(r[0] + lx, r[1] + ly);
    }

    /** Les 4 faces latérales, lignes [r0, r1[. */
    public void sides(Part p, int r0, int r1, Tone t) {
        for (Face f : SIDES) fill(p, f, 0, r0, 99, r1, t);
    }

    public void row(Part p, int r, Tone t) { sides(p, r, r + 1, t); }

    public void top(Part p, Tone t) { face(p, Face.TOP, t); }

    public void bottom(Part p, Tone t) { face(p, Face.BOTTOM, t); }

    /** Une ligne horizontale sur une face. */
    public void hline(Part p, Face f, int ly, int lx0, int lx1, Tone t) { fill(p, f, lx0, ly, lx1, ly + 1, t); }

    /** Une colonne sur une face. */
    public void vline(Part p, Face f, int lx, int ly0, int ly1, Tone t) { fill(p, f, lx, ly0, lx + 1, ly1, t); }

    /** Effets finaux (motif usé : pièces rapiécées, taches). */
    public void finish() {
        if (!"use".equals(motif)) return;
        int n = 0;
        int[] opaque = new int[SIZE * SIZE];
        for (int i = 0; i < px.length; i++) if (px[i] != 0) opaque[n++] = i;
        if (n == 0) return;
        int patch = darkBase ? 0xC9B48A : 0x5C3C24;
        for (int k = 0; k < 4; k++) {
            int i = opaque[rnd.nextInt(n)];
            int x = i % SIZE, y = i / SIZE;
            for (int dx = 0; dx < 2; dx++)
                for (int dy = 0; dy < 2; dy++) {
                    int j = (y + dy) * SIZE + x + dx;
                    if (x + dx < SIZE && y + dy < SIZE && px[j] != 0) set(x + dx, y + dy, shade(patch, 0.85 + rnd.nextDouble() * 0.15));
                }
        }
        for (int k = 0; k < 16; k++) {
            int i = opaque[rnd.nextInt(n)];
            set(i % SIZE, i / SIZE, shade(px[i], rnd.nextBoolean() ? 0.7 : 1.25));
        }
    }

    public int[] pixels() { return px; }
}
