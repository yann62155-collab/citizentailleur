package fr.citizen.tailleur.paint;

import java.util.List;
import java.util.function.Consumer;

import static fr.citizen.tailleur.paint.Canvas.*;
import static fr.citizen.tailleur.paint.Canvas.Face.*;

/**
 * Tous les modèles du tailleur, emplacement par emplacement.
 * Chaque style dit quelles parties du corps il recouvre et comment il se dessine.
 */
public final class ClothingStyles {
    public record Style(String id, String label, boolean head, boolean body, boolean arms, boolean legs,
                        Consumer<Canvas> painter) {}

    private ClothingStyles() {}

    private static Style s(String id, String label, String parts, Consumer<Canvas> p) {
        return new Style(id, label, parts.contains("H"), parts.contains("B"), parts.contains("A"), parts.contains("L"), p);
    }

    /** Liste des styles d'un emplacement (id de {@code Garment}). */
    public static List<Style> forSlot(String slot) {
        return switch (slot) {
            case "teeshirt" -> List.of(
                    s("tee", "Tee-shirt", "BA", ClothingStyles::tee),
                    s("colv", "Tee-shirt col V", "BA", ClothingStyles::teeV),
                    s("manchelongue", "Manches longues", "BA", ClothingStyles::teeLong),
                    s("debardeur", "Débardeur", "B", ClothingStyles::debardeur),
                    s("chemise", "Chemise", "BA", ClothingStyles::chemise),
                    s("polo", "Polo", "BA", ClothingStyles::polo),
                    s("tunique", "Tunique lacée", "BAL", ClothingStyles::tunique));
            case "pull" -> List.of(
                    s("pull", "Pull", "BA", ClothingStyles::pull),
                    s("colroule", "Col roulé", "HBA", ClothingStyles::colRoule),
                    s("sweat", "Sweat", "BA", ClothingStyles::sweat),
                    s("hoodie", "Sweat à capuche", "BA", ClothingStyles::hoodie),
                    s("hoodieup", "Sweat capuche relevée", "HBA", ClothingStyles::hoodieUp),
                    s("cardigan", "Cardigan", "BA", ClothingStyles::cardigan),
                    s("gilet", "Gilet sans manches", "B", ClothingStyles::gilet));
            case "veste" -> List.of(
                    s("veste", "Veste", "BA", ClothingStyles::veste),
                    s("costard", "Costard", "BA", ClothingStyles::costard),
                    s("croise", "Costard croisé", "BA", ClothingStyles::croise),
                    s("smoking", "Smoking", "BA", ClothingStyles::smoking),
                    s("manteau", "Manteau long", "BAL", ClothingStyles::manteau),
                    s("pourpoint", "Pourpoint", "BA", ClothingStyles::pourpoint),
                    s("cuir", "Veste en cuir", "BA", ClothingStyles::cuir));
            case "pantalon" -> List.of(
                    s("pantalon", "Pantalon", "BL", ClothingStyles::pantalon),
                    s("costard", "Pantalon de costume", "BL", ClothingStyles::pantalonCostard),
                    s("jean", "Jean", "BL", ClothingStyles::jean),
                    s("short", "Short", "BL", ClothingStyles::shortPant),
                    s("braies", "Braies lacées", "BL", ClothingStyles::braies),
                    s("jupe", "Jupe longue", "BL", ClothingStyles::jupe),
                    s("bretelles", "Pantalon à bretelles", "BL", ClothingStyles::bretelles));
            case "chaussures" -> List.of(
                    s("bottes", "Bottes", "L", ClothingStyles::bottes),
                    s("chaussures", "Chaussures", "L", ClothingStyles::chaussures),
                    s("bottines", "Bottines", "L", ClothingStyles::bottines),
                    s("cuissardes", "Cuissardes", "L", ClothingStyles::cuissardes),
                    s("mocassins", "Mocassins", "L", ClothingStyles::mocassins),
                    s("sandales", "Sandales", "L", ClothingStyles::sandales));
            case "gants" -> List.of(
                    s("gants", "Gants", "A", ClothingStyles::gants),
                    s("mitaines", "Mitaines", "A", ClothingStyles::mitaines),
                    s("longs", "Gants longs", "A", ClothingStyles::gantsLongs),
                    s("gantelets", "Gantelets", "A", ClothingStyles::gantelets));
            case "cagoule" -> List.of(
                    s("cagoule", "Cagoule", "H", ClothingStyles::cagoule),
                    s("troistrous", "Cagoule 3 trous", "H", ClothingStyles::cagoule3),
                    s("ouverte", "Cagoule ouverte", "H", ClothingStyles::cagouleOuverte),
                    s("capuche", "Capuche", "HB", ClothingStyles::capuche),
                    s("chaperon", "Chaperon", "HBA", ClothingStyles::chaperon),
                    s("bonnet", "Bonnet", "H", ClothingStyles::bonnet),
                    s("beret", "Béret", "H", ClothingStyles::beret),
                    s("bandana", "Bandana", "H", ClothingStyles::bandanaTete));
            case "masque" -> List.of(
                    s("tissu", "Masque de tissu", "H", ClothingStyles::masqueTissu),
                    s("bandit", "Bandana de bandit", "H", ClothingStyles::bandit),
                    s("loup", "Loup vénitien", "H", ClothingStyles::loup),
                    s("demi", "Demi-masque", "H", ClothingStyles::demiMasque),
                    s("crane", "Masque de crâne", "H", ClothingStyles::crane),
                    s("fer", "Masque de fer", "H", ClothingStyles::fer),
                    s("theatre", "Masque de théâtre", "H", ClothingStyles::theatre),
                    s("peste", "Masque de peste", "H", ClothingStyles::peste),
                    s("renard", "Masque de renard", "H", ClothingStyles::renard));
            default -> List.of();
        };
    }

    // =================================================================== aides communes

    private static void torso(Canvas c) {
        c.sides(BODY, 0, 12, c.fab());
        c.top(BODY, c.fab(1.08));
        c.bottom(BODY, c.fab(0.85));
    }

    private static void sleeves(Canvas c, int rows) {
        for (Part a : ARMS) {
            c.sides(a, 0, rows, c.sec());
            c.top(a, c.sec(1.08));
        }
    }

    private static void cuffs(Canvas c, int row, double f) {
        for (Part a : ARMS) c.row(a, row, c.hemSec(f));
    }

    private static void roundCollar(Canvas c) {
        c.clear(BODY, FRONT, 3, 0, 5, 1);
        c.dot(BODY, FRONT, 2, 0, c.hem(0.7));
        c.dot(BODY, FRONT, 5, 0, c.hem(0.7));
        c.hline(BODY, FRONT, 1, 3, 5, c.hem(0.75));
    }

    private static void legs(Canvas c, int r0, int r1) {
        c.sides(RLEG, r0, r1, c.fab());
        c.sides(LLEG, r0, r1, c.sec());
        if (r0 == 0) {
            c.top(RLEG, c.fab());
            c.top(LLEG, c.sec());
        }
    }

    private static void waist(Canvas c, int beltRgb, int buckle) {
        c.sides(BODY, 9, 12, c.fab());
        c.bottom(BODY, c.fab(0.9));
        c.row(BODY, 9, solid(beltRgb));
        c.hline(BODY, FRONT, 9, 3, 5, solid(buckle));
    }

    private static void headAll(Canvas c, Tone t) {
        for (Face f : Face.values()) c.face(HEAD, f, t);
    }

    // =================================================================== HAUTS (sous-couche)

    private static void tee(Canvas c) {
        torso(c);
        sleeves(c, 4);
        cuffs(c, 3, 0.8);
        roundCollar(c);
        c.row(BODY, 11, c.hem(0.85));
    }

    private static void teeV(Canvas c) {
        torso(c);
        sleeves(c, 4);
        cuffs(c, 3, 0.8);
        c.clear(BODY, FRONT, 2, 0, 6, 1);
        c.clear(BODY, FRONT, 3, 1, 5, 2);
        c.dot(BODY, FRONT, 1, 0, c.hem(0.7));
        c.dot(BODY, FRONT, 6, 0, c.hem(0.7));
        c.dot(BODY, FRONT, 2, 1, c.hem(0.7));
        c.dot(BODY, FRONT, 5, 1, c.hem(0.7));
        c.hline(BODY, FRONT, 2, 3, 5, c.hem(0.72));
        c.row(BODY, 11, c.hem(0.85));
    }

    private static void teeLong(Canvas c) {
        torso(c);
        sleeves(c, 12);
        cuffs(c, 11, 0.8);
        roundCollar(c);
        c.row(BODY, 11, c.hem(0.85));
    }

    private static void debardeur(Canvas c) {
        torso(c);
        c.clear(BODY, FRONT, 2, 0, 6, 1);
        c.clear(BODY, FRONT, 3, 1, 5, 2);
        c.clear(BODY, BACK, 2, 0, 6, 1);
        c.clear(BODY, RIGHT, 0, 0, 4, 2);
        c.clear(BODY, LEFT, 0, 0, 4, 2);
        c.dot(BODY, FRONT, 2, 1, c.hem(0.75));
        c.dot(BODY, FRONT, 5, 1, c.hem(0.75));
        c.hline(BODY, FRONT, 2, 3, 5, c.hem(0.75));
        c.row(BODY, 11, c.hem(0.85));
    }

    private static void chemise(Canvas c) {
        torso(c);
        sleeves(c, 12);
        int btn = c.darkBase ? 0xEEE8DC : 0x3A2A1E;
        c.vline(BODY, FRONT, 3, 0, 12, c.fab(0.86));
        for (int r : new int[]{2, 5, 8}) c.dot(BODY, FRONT, 3, r, btn);
        c.clear(BODY, FRONT, 3, 0, 5, 1);
        c.hline(BODY, FRONT, 0, 1, 3, c.fab(1.15));
        c.hline(BODY, FRONT, 0, 5, 7, c.fab(1.15));
        c.dot(BODY, FRONT, 2, 1, c.fab(1.15));
        c.dot(BODY, FRONT, 5, 1, c.fab(1.15));
        c.row(BODY, 0, c.fab(1.1));
        c.clear(BODY, FRONT, 3, 0, 5, 1);
        c.fill(BODY, FRONT, 5, 3, 7, 5, c.fab(0.88));
        c.hline(BODY, FRONT, 3, 5, 7, c.fab(0.78));
        for (Part a : ARMS) {
            c.sides(a, 10, 12, c.sec(0.9));
            c.dot(a, FRONT, 1, 11, btn);
        }
    }

    private static void polo(Canvas c) {
        torso(c);
        sleeves(c, 4);
        cuffs(c, 3, 0.78);
        c.hline(BODY, BACK, 0, 0, 8, c.fab(1.15));
        c.clear(BODY, FRONT, 3, 0, 5, 1);
        c.hline(BODY, FRONT, 0, 1, 3, c.fab(1.18));
        c.hline(BODY, FRONT, 0, 5, 7, c.fab(1.18));
        c.vline(BODY, FRONT, 3, 1, 4, c.fab(0.8));
        c.vline(BODY, FRONT, 4, 1, 4, c.fab(0.9));
        c.dot(BODY, FRONT, 3, 2, c.detail());
        c.dot(BODY, FRONT, 6, 3, c.trim);
        c.row(BODY, 11, c.hem(0.85));
    }

    private static void tunique(Canvas c) {
        torso(c);
        sleeves(c, 12);
        cuffs(c, 11, 0.8);
        legs(c, 0, 4);
        for (Part l : LEGS) c.row(l, 3, c.hem(0.78));
        c.vline(BODY, FRONT, 3, 0, 5, c.fab(0.55));
        c.vline(BODY, FRONT, 4, 0, 5, c.fab(0.55));
        for (int r = 0; r < 5; r++) {
            c.dot(BODY, FRONT, r % 2 == 0 ? 3 : 4, r, LEATHER);
            c.dot(BODY, FRONT, r % 2 == 0 ? 4 : 3, r, shade(LEATHER, 1.4));
        }
        c.row(BODY, 8, solid(LEATHER));
        c.hline(BODY, FRONT, 8, 3, 5, solid(BRASS));
    }

    // =================================================================== PULLS / SWEATS

    private static void pullBase(Canvas c) {
        torso(c);
        sleeves(c, 12);
        c.row(BODY, 10, c.rib(0.78));
        c.row(BODY, 11, c.rib(0.72));
        for (Part a : ARMS) {
            c.row(a, 10, c.rib(0.78));
            c.row(a, 11, c.rib(0.72));
        }
    }

    private static void pull(Canvas c) {
        pullBase(c);
        c.hline(BODY, FRONT, 0, 0, 8, c.hem(0.72));
        c.hline(BODY, BACK, 0, 0, 8, c.hem(0.72));
        if ("uni".equals(c.motif))
            for (int r = 2; r < 10; r += 3)
                for (int x = 0; x < 8; x += 2) c.dot(BODY, FRONT, x, r, c.fab(0.9));
    }

    private static void colRoule(Canvas c) {
        pullBase(c);
        c.row(BODY, 0, c.rib(0.85));
        c.row(HEAD, 7, c.rib(0.88));
        c.bottom(HEAD, c.fab(0.85));
    }

    private static void sweat(Canvas c) {
        pullBase(c);
        c.hline(BODY, FRONT, 0, 2, 6, c.rib(0.7));
        c.hline(BODY, BACK, 0, 1, 7, c.rib(0.7));
        c.hline(BODY, FRONT, 3, 1, 7, solid(c.second));
        c.hline(BODY, FRONT, 4, 1, 7, solid(shade(c.second, 0.8)));
        c.dot(BODY, FRONT, 3, 3, c.detail());
        c.dot(BODY, FRONT, 4, 3, c.detail());
    }

    private static void hoodieDetails(Canvas c) {
        int cord = c.darkBase ? 0xE6E0D4 : 0x2A2420;
        c.vline(BODY, FRONT, 2, 1, 4, solid(cord));
        c.vline(BODY, FRONT, 5, 1, 4, solid(cord));
        c.hline(BODY, FRONT, 7, 1, 7, c.fab(0.8));
        c.vline(BODY, FRONT, 1, 7, 10, c.fab(0.8));
        c.vline(BODY, FRONT, 6, 7, 10, c.fab(0.8));
    }

    private static void hoodie(Canvas c) {
        pullBase(c);
        hoodieDetails(c);
        c.fill(BODY, BACK, 0, 0, 8, 3, c.fab(0.82));
        c.hline(BODY, BACK, 3, 1, 7, c.fab(0.7));
        c.top(BODY, c.fab(0.85));
        c.hline(BODY, FRONT, 0, 1, 7, c.fab(0.75));
    }

    private static void hoodieUp(Canvas c) {
        pullBase(c);
        hoodieDetails(c);
        c.top(HEAD, c.fab(1.05));
        c.face(HEAD, RIGHT, c.fab(0.95));
        c.face(HEAD, LEFT, c.fab(0.95));
        c.face(HEAD, BACK, c.fab());
        c.bottom(HEAD, c.fab(0.8));
        c.hline(HEAD, FRONT, 0, 0, 8, c.fab(0.85));
        c.vline(HEAD, FRONT, 0, 0, 8, c.fab(0.85));
        c.vline(HEAD, FRONT, 7, 0, 8, c.fab(0.85));
        c.vline(HEAD, RIGHT, 7, 0, 8, c.fab(0.78));
        c.vline(HEAD, LEFT, 0, 0, 8, c.fab(0.78));
    }

    private static void cardigan(Canvas c) {
        pullBase(c);
        c.clear(BODY, FRONT, 3, 0, 5, 12);
        int btn = c.darkBase ? 0xD8CDB4 : 0x3A2A1E;
        c.vline(BODY, FRONT, 2, 0, 12, c.rib(0.8));
        c.vline(BODY, FRONT, 5, 0, 12, c.rib(0.8));
        for (int r : new int[]{3, 6, 9}) c.dot(BODY, FRONT, 2, r, btn);
    }

    private static void gilet(Canvas c) {
        torso(c);
        c.clear(BODY, FRONT, 2, 0, 6, 1);
        c.clear(BODY, FRONT, 3, 1, 5, 3);
        c.vline(BODY, FRONT, 3, 3, 12, c.fab(0.6));
        for (int r : new int[]{4, 6, 8, 10}) c.dot(BODY, FRONT, 2, r, BRASS);
        c.hline(BODY, FRONT, 7, 0, 2, c.fab(0.72));
        c.hline(BODY, FRONT, 7, 6, 8, c.fab(0.72));
        c.fill(BODY, BACK, 0, 0, 8, 12, c.sec(0.9));
        c.row(BODY, 11, c.hem(0.8));
    }

    // =================================================================== VESTES / COSTUMES

    private static void veste(Canvas c) {
        torso(c);
        sleeves(c, 12);
        int dark = shade(c.base, 0.62);
        c.vline(BODY, FRONT, 3, 0, 12, solid(dark));
        c.vline(BODY, FRONT, 4, 0, 12, c.fab(0.7));
        for (int i = 0; i < 4; i++) {
            c.hline(BODY, FRONT, i, 1, 3 - i / 2, c.hem(0.8));
            c.hline(BODY, FRONT, i, 5 + i / 2, 7, c.hem(0.8));
        }
        c.hline(BODY, BACK, 0, 0, 8, c.hem(0.8));
        for (int r : new int[]{4, 6, 8}) c.dot(BODY, FRONT, 2, r, BRASS);
        c.hline(BODY, FRONT, 7, 0, 2, solid(dark));
        c.hline(BODY, FRONT, 7, 6, 8, solid(dark));
        c.row(BODY, 11, c.hem(0.75));
        cuffs(c, 10, 0.7);
        cuffs(c, 11, 0.7);
        for (Part a : ARMS) c.dot(a, FRONT, 1, 10, BRASS);
    }

    /** Chemise blanche + cravate visibles dans l'encolure du costume. */
    private static void shirtAndTie(Canvas c, int rows, boolean bowTie) {
        c.hline(BODY, FRONT, 0, 2, 6, solid(SHIRT));
        c.fill(BODY, FRONT, 2, 1, 6, 3, solid(SHIRT));
        c.fill(BODY, FRONT, 3, 3, 5, rows, solid(SHIRT));
        int tie = c.second == c.base ? 0x821E1E : c.second;
        if (bowTie) {
            c.hline(BODY, FRONT, 1, 2, 6, solid(INK));
            c.hline(BODY, FRONT, 1, 3, 5, solid(0x050505));
            for (int r = 3; r < rows; r += 2) c.dot(BODY, FRONT, 3, r, INK);
        } else {
            c.hline(BODY, FRONT, 0, 3, 5, solid(shade(tie, 0.85)));
            for (int r = 1; r < rows; r++) c.hline(BODY, FRONT, r, 3, 5, solid(r % 2 == 0 ? tie : shade(tie, 0.82)));
        }
    }

    private static void suitSleeves(Canvas c) {
        sleeves(c, 12);
        for (Part a : ARMS) {
            c.row(a, 11, c.hemSec(0.82));
            c.dot(a, FRONT, 1, 10, shade(c.base, 0.5));
            c.dot(a, FRONT, 2, 10, shade(c.base, 0.5));
        }
    }

    private static void costard(Canvas c) {
        torso(c);
        suitSleeves(c);
        shirtAndTie(c, 6, false);
        Tone lapel = c.hem(0.78);
        c.vline(BODY, FRONT, 1, 0, 4, lapel);
        c.vline(BODY, FRONT, 6, 0, 4, lapel);
        c.dot(BODY, FRONT, 2, 3, lapel);
        c.dot(BODY, FRONT, 5, 3, lapel);
        c.dot(BODY, FRONT, 2, 4, lapel);
        c.dot(BODY, FRONT, 5, 4, lapel);
        c.vline(BODY, FRONT, 4, 6, 12, c.fab(0.7));
        c.dot(BODY, FRONT, 3, 7, shade(c.base, 0.45));
        c.dot(BODY, FRONT, 3, 9, shade(c.base, 0.45));
        c.dot(BODY, FRONT, 6, 4, SHIRT);
        c.hline(BODY, FRONT, 9, 0, 2, c.fab(0.7));
        c.hline(BODY, FRONT, 9, 6, 8, c.fab(0.7));
        c.vline(BODY, BACK, 4, 8, 12, c.fab(0.75));
        c.hline(BODY, BACK, 0, 0, 8, c.fab(0.85));
    }

    private static void croise(Canvas c) {
        torso(c);
        suitSleeves(c);
        shirtAndTie(c, 4, false);
        Tone lapel = c.hem(0.75);
        c.vline(BODY, FRONT, 0, 0, 4, lapel);
        c.vline(BODY, FRONT, 1, 0, 5, lapel);
        c.vline(BODY, FRONT, 6, 0, 5, lapel);
        c.vline(BODY, FRONT, 7, 0, 4, lapel);
        c.dot(BODY, FRONT, 2, 4, lapel);
        c.vline(BODY, FRONT, 5, 4, 12, c.fab(0.65));
        for (int r : new int[]{5, 8}) {
            c.dot(BODY, FRONT, 2, r, shade(c.base, 0.45));
            c.dot(BODY, FRONT, 4, r, shade(c.base, 0.45));
        }
        c.hline(BODY, FRONT, 9, 0, 2, c.fab(0.7));
        c.hline(BODY, FRONT, 9, 6, 8, c.fab(0.7));
    }

    private static void smoking(Canvas c) {
        torso(c);
        suitSleeves(c);
        shirtAndTie(c, 7, true);
        Tone satin = (x, y) -> shade(c.base, (x + y) % 3 == 0 ? 0.75 : 0.58);
        if ("brode".equals(c.motif)) satin = c.hem(0.6);
        c.fill(BODY, FRONT, 0, 0, 2, 6, satin);
        c.fill(BODY, FRONT, 6, 0, 8, 6, satin);
        c.fill(BODY, FRONT, 2, 3, 3, 7, satin);
        c.fill(BODY, FRONT, 5, 3, 6, 7, satin);
        c.dot(BODY, FRONT, 3, 8, shade(c.base, 0.4));
        c.vline(BODY, FRONT, 4, 7, 12, c.fab(0.75));
    }

    private static void manteau(Canvas c) {
        torso(c);
        sleeves(c, 12);
        cuffs(c, 11, 0.75);
        for (Part l : LEGS) {
            c.sides(l, 0, 8, c.fab());
            c.row(l, 7, c.hem(0.75));
        }
        c.row(BODY, 0, c.fab(1.15));
        c.vline(BODY, FRONT, 3, 0, 12, c.fab(0.62));
        for (int r : new int[]{3, 6, 10}) c.dot(BODY, FRONT, 2, r, BRASS);
        c.vline(BODY, FRONT, 1, 0, 3, c.hem(0.8));
        c.vline(BODY, FRONT, 6, 0, 3, c.hem(0.8));
        c.row(BODY, 8, c.fab(0.7));
        c.hline(BODY, FRONT, 8, 3, 5, solid(BRASS));
        c.vline(RLEG, FRONT, 3, 0, 8, c.fab(0.7));
        c.vline(LLEG, FRONT, 0, 0, 8, c.fab(0.7));
    }

    private static void pourpoint(Canvas c) {
        torso(c);
        sleeves(c, 12);
        for (Face f : new Face[]{FRONT, BACK})
            for (int x = 0; x < 8; x += 2) c.vline(BODY, f, x, 0, 12, c.fab(0.82));
        for (int r = 0; r < 10; r++) c.dot(BODY, FRONT, r % 2 == 0 ? 3 : 4, r, c.trim);
        for (Part a : ARMS) {
            c.sides(a, 0, 3, c.sec(1.15));
            for (int x = 0; x < 16; x += 3) c.fill(a, x < 4 ? RIGHT : x < 8 ? FRONT : x < 12 ? LEFT : BACK, x % 4, 1, x % 4 + 1, 2, solid(c.second == c.base ? c.trim : c.second));
            c.row(a, 11, c.hemSec(0.75));
        }
        c.row(BODY, 11, (x, y) -> x % 2 == 0 ? c.trim : shade(c.base, 0.7));
    }

    private static void cuir(Canvas c) {
        c.sides(BODY, 0, 12, (x, y) -> c.cloth(x, y, (x * 7 + y * 3) % 11 == 0 ? 1.25 : 0.9, false));
        c.top(BODY, c.fab(0.8));
        c.bottom(BODY, c.fab(0.8));
        sleeves(c, 12);
        c.vline(BODY, FRONT, 2, 0, 12, (x, y) -> y % 2 == 0 ? SILVER : 0x9A9CA2);
        c.row(BODY, 0, c.fab(0.7));
        c.fill(BODY, FRONT, 0, 0, 2, 3, c.fab(0.72));
        c.dot(BODY, FRONT, 2, 3, c.fab(0.72));
        c.hline(BODY, FRONT, 7, 5, 7, solid(SILVER));
        c.row(BODY, 11, c.hem(0.7));
        for (Part a : ARMS) {
            c.row(a, 11, c.hemSec(0.7));
            c.dot(a, FRONT, 1, 11, SILVER);
        }
    }

    // =================================================================== BAS

    private static void pantalon(Canvas c) {
        legs(c, 0, 12);
        for (Part l : LEGS) {
            c.vline(l, RIGHT, 1, 0, 11, c.fab(0.85));
            c.row(l, 11, c.hem(0.72));
        }
        waist(c, LEATHER, BRASS);
    }

    private static void pantalonCostard(Canvas c) {
        legs(c, 0, 12);
        c.vline(RLEG, FRONT, 1, 0, 12, c.fab(1.12));
        c.vline(LLEG, FRONT, 2, 0, 12, c.sec(1.12));
        for (Part l : LEGS) c.row(l, 11, c.hem(0.9));
        waist(c, 0x151515, SILVER);
    }

    private static void jean(Canvas c) {
        legs(c, 0, 12);
        Tone stitch = (x, y) -> y % 2 == 0 ? 0xC88A3A : c.cloth(x, y, 1, false);
        c.vline(RLEG, RIGHT, 2, 0, 12, stitch);
        c.vline(LLEG, LEFT, 1, 0, 12, stitch);
        for (Part l : LEGS) {
            c.fill(l, FRONT, 0, 5, 4, 7, c.fab(1.12));
            c.row(l, 11, c.fab(0.8));
        }
        waist(c, LEATHER, SILVER);
        c.dot(BODY, FRONT, 1, 10, 0xC88A3A);
        c.dot(BODY, FRONT, 6, 10, 0xC88A3A);
        c.dot(BODY, FRONT, 0, 10, BRASS);
        c.dot(BODY, FRONT, 7, 10, BRASS);
        c.hline(BODY, BACK, 10, 1, 3, solid(0xC88A3A));
        c.hline(BODY, BACK, 10, 5, 7, solid(0xC88A3A));
    }

    private static void shortPant(Canvas c) {
        legs(c, 0, 6);
        for (Part l : LEGS) c.row(l, 5, c.hem(0.75));
        waist(c, LEATHER, BRASS);
    }

    private static void braies(Canvas c) {
        legs(c, 0, 12);
        for (Part l : LEGS)
            c.sides(l, 6, 12, (x, y) -> ((x + y) % 4 == 0 || Math.floorMod(x - y, 4) == 0) ? LEATHER : c.cloth(x, y, 0.95, l == LLEG));
        waist(c, 0xB89A6A, 0x8A7048);
    }

    private static void jupe(Canvas c) {
        legs(c, 0, 12);
        c.vline(RLEG, FRONT, 1, 0, 10, c.fab(0.86));
        c.vline(LLEG, FRONT, 2, 0, 10, c.sec(0.86));
        for (Part l : LEGS) {
            c.row(l, 10, c.hem(0.8));
            c.row(l, 11, c.hem(0.72));
        }
        c.sides(BODY, 9, 12, c.fab());
        c.row(BODY, 9, solid(c.trim));
    }

    private static void bretelles(Canvas c) {
        legs(c, 0, 12);
        for (Part l : LEGS) {
            c.fill(l, FRONT, 0, 5, 4, 7, c.fab(0.85));
            c.hline(l, FRONT, 5, 0, 4, c.fab(0.7));
            c.row(l, 11, c.hem(0.72));
        }
        c.fill(RLEG, RIGHT, 0, 3, 4, 6, c.fab(0.78));
        c.fill(LLEG, LEFT, 0, 3, 4, 6, c.sec(0.78));
        waist(c, LEATHER, BRASS);
        c.vline(BODY, FRONT, 1, 0, 9, solid(LEATHER));
        c.vline(BODY, FRONT, 6, 0, 9, solid(LEATHER));
        c.dot(BODY, FRONT, 1, 8, BRASS);
        c.dot(BODY, FRONT, 6, 8, BRASS);
        for (int r = 0; r < 9; r++) {
            c.dot(BODY, BACK, Math.min(7, 1 + r * 6 / 8), r, LEATHER);
            c.dot(BODY, BACK, Math.max(0, 6 - r * 6 / 8), r, LEATHER);
        }
        c.hline(BODY, TOP, 1, 1, 2, solid(LEATHER));
        c.hline(BODY, TOP, 1, 6, 7, solid(LEATHER));
    }

    // =================================================================== CHAUSSURES (couleur = cuir)

    private static void sole(Canvas c) {
        for (Part l : LEGS) {
            c.row(l, 11, solid(0x2A1E14));
            c.bottom(l, solid(0x2A1E14));
        }
    }

    private static void bottes(Canvas c) {
        for (Part l : LEGS) {
            c.sides(l, 5, 11, c.fab(0.9));
            c.row(l, 5, c.hem(1.12));
            c.hline(l, FRONT, 10, 1, 3, c.fab(1.18));
        }
        sole(c);
    }

    private static void chaussures(Canvas c) {
        for (Part l : LEGS) {
            c.sides(l, 9, 11, c.fab(0.9));
            c.hline(l, FRONT, 9, 1, 3, solid(c.detail()));
            c.hline(l, FRONT, 10, 0, 4, c.fab(1.15));
        }
        sole(c);
    }

    private static void bottines(Canvas c) {
        for (Part l : LEGS) {
            c.sides(l, 7, 11, c.fab(0.9));
            c.row(l, 7, c.hem(1.05));
            for (int r = 8; r < 11; r++) c.dot(l, FRONT, r % 2 == 0 ? 1 : 2, r, c.detail());
            c.hline(l, BACK, 10, 0, 4, c.fab(0.7));
        }
        sole(c);
    }

    private static void cuissardes(Canvas c) {
        for (Part l : LEGS) {
            c.sides(l, 1, 11, c.fab(0.88));
            c.row(l, 1, c.hem(1.12));
            c.row(l, 2, c.hem(1.05));
            c.dot(l, RIGHT, 2, 6, BRASS);
            c.dot(l, LEFT, 1, 6, BRASS);
            c.hline(l, FRONT, 10, 1, 3, c.fab(1.2));
        }
        sole(c);
    }

    private static void mocassins(Canvas c) {
        for (Part l : LEGS) {
            c.row(l, 10, c.fab(0.92));
            c.hline(l, FRONT, 10, 1, 3, solid(c.detail()));
        }
        sole(c);
    }

    private static void sandales(Canvas c) {
        for (Part l : LEGS) {
            c.row(l, 10, c.fab());
            c.hline(l, FRONT, 9, 1, 3, c.fab());
            c.dot(l, FRONT, 1, 8, c.fab(0.9));
            c.row(l, 11, solid(0x4A3220));
            c.bottom(l, solid(0x4A3220));
        }
    }

    // =================================================================== GANTS

    private static void gants(Canvas c) {
        for (Part a : ARMS) {
            c.sides(a, 9, 12, c.fab(0.9));
            c.row(a, 9, c.hem(0.75));
            c.bottom(a, c.fab(0.85));
            c.hline(a, FRONT, 11, 0, 4, (x, y) -> x % 2 == 0 ? shade(c.base, 0.7) : c.cloth(x, y, 0.9, false));
        }
    }

    private static void mitaines(Canvas c) {
        for (Part a : ARMS) {
            c.sides(a, 9, 11, c.fab(0.92));
            c.row(a, 9, c.rib(0.78));
            c.row(a, 10, c.rib(0.85));
        }
    }

    private static void gantsLongs(Canvas c) {
        for (Part a : ARMS) {
            c.sides(a, 5, 12, c.fab(0.95));
            c.row(a, 5, c.hem(0.75));
            c.bottom(a, c.fab(0.85));
        }
    }

    private static void gantelets(Canvas c) {
        for (Part a : ARMS) {
            c.sides(a, 7, 12, c.fab(0.85));
            c.row(a, 7, c.hem(1.15));
            c.row(a, 8, c.fab(1.05));
            c.dot(a, FRONT, 1, 9, BRASS);
            c.dot(a, FRONT, 2, 11, BRASS);
            c.dot(a, BACK, 1, 10, BRASS);
            c.bottom(a, c.fab(0.8));
        }
    }

    // =================================================================== COUVRE-CHEFS

    private static void cagoule(Canvas c) {
        headAll(c, c.fab());
        c.top(HEAD, c.sec(1.08));
        c.fill(HEAD, RIGHT, 0, 0, 8, 4, c.sec());
        c.fill(HEAD, LEFT, 0, 0, 8, 4, c.sec());
        c.fill(HEAD, BACK, 0, 0, 8, 4, c.sec());
        c.clear(HEAD, FRONT, 1, 3, 7, 6);
        c.hline(HEAD, FRONT, 2, 1, 7, c.hem(0.75));
        c.hline(HEAD, FRONT, 6, 1, 7, c.hem(0.75));
        c.row(HEAD, 7, c.rib(0.8));
    }

    private static void cagoule3(Canvas c) {
        headAll(c, c.fab());
        c.top(HEAD, c.fab(1.08));
        c.clear(HEAD, FRONT, 1, 3, 3, 5);
        c.clear(HEAD, FRONT, 5, 3, 7, 5);
        c.clear(HEAD, FRONT, 3, 6, 5, 7);
        c.hline(HEAD, FRONT, 2, 1, 3, c.hem(0.72));
        c.hline(HEAD, FRONT, 2, 5, 7, c.hem(0.72));
        c.hline(HEAD, FRONT, 7, 2, 6, c.hem(0.72));
        c.row(HEAD, 7, c.rib(0.8));
        for (int r = 0; r < 7; r += 2) c.hline(HEAD, BACK, r, 0, 8, c.fab(0.9));
    }

    private static void cagouleOuverte(Canvas c) {
        headAll(c, c.fab());
        c.top(HEAD, c.sec(1.08));
        c.clear(HEAD, FRONT, 1, 2, 7, 7);
        c.hline(HEAD, FRONT, 1, 1, 7, c.hem(0.8));
        c.hline(HEAD, FRONT, 7, 1, 7, c.hem(0.8));
        c.vline(HEAD, FRONT, 0, 1, 8, c.hem(0.8));
        c.vline(HEAD, FRONT, 7, 1, 8, c.hem(0.8));
    }

    private static void capuche(Canvas c) {
        c.top(HEAD, c.fab(1.05));
        c.face(HEAD, RIGHT, c.fab(0.95));
        c.face(HEAD, LEFT, c.fab(0.95));
        c.face(HEAD, BACK, c.fab());
        c.bottom(HEAD, c.fab(0.8));
        c.hline(HEAD, FRONT, 0, 0, 8, c.hem(0.85));
        c.hline(HEAD, FRONT, 1, 1, 7, c.fab(0.6));
        c.vline(HEAD, FRONT, 0, 0, 8, c.hem(0.85));
        c.vline(HEAD, FRONT, 7, 0, 8, c.hem(0.85));
        c.vline(HEAD, RIGHT, 7, 0, 8, c.fab(0.75));
        c.vline(HEAD, LEFT, 0, 0, 8, c.fab(0.75));
        c.top(BODY, c.fab(0.9));
        c.fill(BODY, BACK, 0, 0, 8, 3, c.fab(0.88));
        c.hline(BODY, FRONT, 0, 0, 2, c.fab(0.85));
        c.hline(BODY, FRONT, 0, 6, 8, c.fab(0.85));
    }

    private static void chaperon(Canvas c) {
        c.top(HEAD, c.fab(1.05));
        c.face(HEAD, RIGHT, c.fab(0.95));
        c.face(HEAD, LEFT, c.fab(0.95));
        c.face(HEAD, BACK, c.fab());
        c.bottom(HEAD, c.fab(0.85));
        c.hline(HEAD, FRONT, 0, 0, 8, c.hem(0.85));
        c.vline(HEAD, FRONT, 0, 0, 8, c.hem(0.85));
        c.vline(HEAD, FRONT, 7, 0, 8, c.hem(0.85));
        c.dot(HEAD, FRONT, 1, 1, c.hem(0.85));
        c.dot(HEAD, FRONT, 6, 1, c.hem(0.85));
        // pèlerine dentelée sur les épaules
        c.top(BODY, c.sec());
        c.sides(BODY, 0, 3, c.sec());
        c.row(BODY, 3, (x, y) -> x % 2 == 0 ? c.cloth(x, y, 0.8, true) : 0);
        for (Part a : ARMS) {
            c.top(a, c.sec());
            c.sides(a, 0, 2, c.sec());
            c.row(a, 2, (x, y) -> x % 2 == 0 ? c.cloth(x, y, 0.8, true) : 0);
        }
        cleanZeroAlpha(c);
    }

    /** Les teintes qui renvoient 0 « percent » le tissu (bord dentelé). */
    private static void cleanZeroAlpha(Canvas c) {
        int[] p = c.pixels();
        for (int i = 0; i < p.length; i++) if ((p[i] & 0xFFFFFF) == 0 && p[i] != 0) p[i] = 0;
    }

    private static void bonnet(Canvas c) {
        c.top(HEAD, c.fab());
        c.sides(HEAD, 0, 2, c.fab());
        c.sides(HEAD, 2, 4, c.rib(1.15));
        int pompon = c.second == c.base ? c.detail() : c.second;
        c.fill(HEAD, TOP, 3, 3, 5, 5, c.grain(pompon, 1.0));
    }

    private static void beret(Canvas c) {
        c.top(HEAD, c.fab());
        c.row(HEAD, 0, c.fab(0.95));
        c.row(HEAD, 1, c.hem(0.7));
        c.fill(HEAD, RIGHT, 0, 0, 8, 3, c.fab(0.9));
        c.vline(HEAD, RIGHT, 0, 2, 4, c.fab(0.85));
        c.dot(HEAD, TOP, 3, 3, shade(c.base, 0.6));
    }

    private static void bandanaTete(Canvas c) {
        Tone paisley = (x, y) -> (x * 3 + y * 2) % 7 == 0 ? (c.darkBase ? 0xE6DFD0 : INK) : c.cloth(x, y, 1, false);
        c.top(HEAD, paisley);
        c.sides(HEAD, 0, 2, paisley);
        c.hline(HEAD, FRONT, 2, 0, 8, c.hem(0.8));
        c.fill(HEAD, BACK, 3, 2, 5, 4, c.fab(0.82));
        c.dot(HEAD, BACK, 3, 4, c.fab(0.9));
        c.dot(HEAD, BACK, 4, 5, c.fab(0.9));
    }

    // =================================================================== MASQUES

    private static void masqueTissu(Canvas c) {
        c.fill(HEAD, FRONT, 0, 4, 8, 8, c.fab());
        c.hline(HEAD, FRONT, 4, 1, 7, c.hem(1.05));
        c.dot(HEAD, FRONT, 0, 4, c.fab(0.9));
        c.dot(HEAD, FRONT, 7, 4, c.fab(0.9));
        c.hline(HEAD, FRONT, 5, 0, 8, c.fab(0.86));
        c.hline(HEAD, FRONT, 6, 1, 7, c.fab(1.08));
        c.hline(HEAD, FRONT, 7, 1, 7, c.fab(0.86));
        c.fill(HEAD, RIGHT, 5, 4, 8, 8, c.fab(0.95));
        c.fill(HEAD, LEFT, 0, 4, 3, 8, c.fab(0.95));
        int strap = c.darkBase ? shade(c.base, 1.4) : shade(c.base, 0.7);
        c.hline(HEAD, RIGHT, 5, 0, 5, solid(strap));
        c.hline(HEAD, LEFT, 5, 3, 8, solid(strap));
        c.hline(HEAD, BACK, 5, 0, 8, solid(strap));
    }

    private static void bandit(Canvas c) {
        Tone motif = (x, y) -> (x * 3 + y) % 5 == 0 ? (c.darkBase ? 0xE6DFD0 : INK) : c.cloth(x, y, 1, false);
        c.hline(HEAD, FRONT, 3, 0, 8, motif);
        c.hline(HEAD, FRONT, 4, 0, 8, motif);
        c.hline(HEAD, FRONT, 5, 1, 7, motif);
        c.hline(HEAD, FRONT, 6, 2, 6, motif);
        c.hline(HEAD, FRONT, 7, 3, 5, motif);
        c.fill(HEAD, RIGHT, 0, 3, 8, 5, motif);
        c.fill(HEAD, LEFT, 0, 3, 8, 5, motif);
        c.fill(HEAD, BACK, 0, 3, 8, 5, motif);
        c.fill(HEAD, BACK, 3, 3, 5, 6, c.fab(0.8));
        c.dot(HEAD, BACK, 3, 6, c.fab(0.85));
        c.dot(HEAD, BACK, 4, 7, c.fab(0.85));
    }

    private static void loup(Canvas c) {
        c.fill(HEAD, FRONT, 0, 2, 8, 5, c.fab());
        c.dot(HEAD, FRONT, 0, 1, c.fab(1.1));
        c.dot(HEAD, FRONT, 7, 1, c.fab(1.1));
        c.clear(HEAD, FRONT, 1, 3, 3, 4);
        c.clear(HEAD, FRONT, 5, 3, 7, 4);
        c.hline(HEAD, FRONT, 2, 1, 3, solid(c.trim));
        c.hline(HEAD, FRONT, 2, 5, 7, solid(c.trim));
        c.hline(HEAD, FRONT, 4, 1, 3, solid(shade(c.trim, 0.8)));
        c.hline(HEAD, FRONT, 4, 5, 7, solid(shade(c.trim, 0.8)));
        c.dot(HEAD, FRONT, 0, 1, c.trim);
        c.dot(HEAD, FRONT, 7, 1, c.trim);
        c.fill(HEAD, RIGHT, 6, 2, 8, 5, c.fab(0.95));
        c.fill(HEAD, LEFT, 0, 2, 2, 5, c.fab(0.95));
        int ribbon = c.second == c.base ? shade(c.base, 0.6) : c.second;
        c.hline(HEAD, RIGHT, 3, 0, 6, solid(ribbon));
        c.hline(HEAD, LEFT, 3, 2, 8, solid(ribbon));
        c.hline(HEAD, BACK, 3, 0, 8, solid(ribbon));
    }

    private static void demiMasque(Canvas c) {
        c.fill(HEAD, FRONT, 0, 0, 4, 8, c.fab(1.05));
        c.clear(HEAD, FRONT, 1, 3, 3, 4);
        c.vline(HEAD, FRONT, 3, 0, 8, solid(c.trim));
        c.hline(HEAD, FRONT, 2, 1, 3, solid(shade(c.base, 0.55)));
        c.dot(HEAD, FRONT, 2, 6, shade(c.base, 0.8));
        c.fill(HEAD, RIGHT, 5, 0, 8, 8, c.fab());
        c.vline(HEAD, RIGHT, 5, 0, 8, solid(c.trim));
    }

    private static void crane(Canvas c) {
        int bone = c.darkBase ? 0xE2DCCB : c.base;
        int dark = c.darkBase ? c.base : INK;
        Tone b = c.grain(bone, 1.0);
        c.face(HEAD, FRONT, b);
        c.fill(HEAD, RIGHT, 5, 0, 8, 8, c.grain(bone, 0.92));
        c.fill(HEAD, LEFT, 0, 0, 3, 8, c.grain(bone, 0.92));
        c.fill(HEAD, FRONT, 1, 2, 3, 5, solid(dark));
        c.fill(HEAD, FRONT, 5, 2, 7, 5, solid(dark));
        c.dot(HEAD, FRONT, 1, 2, b);
        c.dot(HEAD, FRONT, 6, 2, b);
        c.hline(HEAD, FRONT, 5, 3, 5, solid(dark));
        c.dot(HEAD, FRONT, 3, 4, shade(bone, 0.8));
        c.dot(HEAD, FRONT, 4, 4, shade(bone, 0.8));
        c.hline(HEAD, FRONT, 6, 1, 7, solid(shade(dark, 1.0)));
        c.hline(HEAD, FRONT, 7, 1, 7, (x, y) -> x % 2 == 0 ? bone : dark);
        c.vline(HEAD, RIGHT, 6, 2, 5, solid(shade(bone, 0.75)));
        c.vline(HEAD, LEFT, 1, 2, 5, solid(shade(bone, 0.75)));
    }

    private static void fer(Canvas c) {
        int steel = mix(c.base, 0x8A8E94, 0.65);
        Tone st = (x, y) -> shade(steel, 0.95 + ((x * 13 + y * 7) % 5) * 0.03);
        c.face(HEAD, FRONT, st);
        c.fill(HEAD, RIGHT, 4, 0, 8, 8, (x, y) -> shade(steel, 0.88));
        c.fill(HEAD, LEFT, 0, 0, 4, 8, (x, y) -> shade(steel, 0.88));
        c.top(HEAD, solid(shade(steel, 1.05)));
        c.vline(HEAD, FRONT, 3, 0, 5, solid(shade(steel, 1.25)));
        c.vline(HEAD, FRONT, 4, 0, 5, solid(shade(steel, 1.12)));
        c.clear(HEAD, FRONT, 1, 3, 3, 4);
        c.clear(HEAD, FRONT, 5, 3, 7, 4);
        int rivet = shade(steel, 0.55);
        for (int[] p : new int[][]{{0, 0}, {7, 0}, {0, 7}, {7, 7}, {1, 6}, {6, 6}}) c.dot(HEAD, FRONT, p[0], p[1], rivet);
        for (int x = 2; x <= 5; x++) c.dot(HEAD, FRONT, x, x % 2 == 0 ? 5 : 6, shade(steel, 0.35));
        c.hline(HEAD, RIGHT, 2, 0, 4, solid(LEATHER));
        c.hline(HEAD, LEFT, 2, 4, 8, solid(LEATHER));
        c.hline(HEAD, BACK, 2, 0, 8, solid(LEATHER));
    }

    private static void theatre(Canvas c) {
        int dark = c.darkBase ? shade(c.base, 0.35) : 0x241A14;
        c.face(HEAD, FRONT, c.fab(1.05));
        c.hline(HEAD, FRONT, 0, 0, 8, solid(c.trim));
        c.vline(HEAD, FRONT, 0, 0, 8, solid(c.trim));
        c.vline(HEAD, FRONT, 7, 0, 8, solid(c.trim));
        c.dot(HEAD, FRONT, 2, 2, dark);
        c.dot(HEAD, FRONT, 5, 2, dark);
        c.clear(HEAD, FRONT, 1, 3, 3, 4);
        c.clear(HEAD, FRONT, 5, 3, 7, 4);
        int cheek = c.second == c.base ? 0xC05050 : c.second;
        c.dot(HEAD, FRONT, 1, 5, cheek);
        c.dot(HEAD, FRONT, 6, 5, cheek);
        c.dot(HEAD, FRONT, 2, 5, dark);
        c.dot(HEAD, FRONT, 5, 5, dark);
        c.hline(HEAD, FRONT, 6, 2, 6, solid(dark));
        c.hline(HEAD, FRONT, 7, 3, 5, solid(shade(dark, 1.3)));
        c.hline(HEAD, RIGHT, 3, 0, 8, solid(c.trim));
        c.hline(HEAD, LEFT, 3, 0, 8, solid(c.trim));
        c.hline(HEAD, BACK, 3, 0, 8, solid(c.trim));
    }

    private static void peste(Canvas c) {
        c.face(HEAD, FRONT, c.fab(0.9));
        c.fill(HEAD, RIGHT, 5, 0, 8, 8, c.fab(0.85));
        c.fill(HEAD, LEFT, 0, 0, 3, 8, c.fab(0.85));
        int rim = shade(c.base, 0.4);
        int lens = c.trim == GOLD ? 0xD8B850 : 0x9AB8C0;
        for (int x0 : new int[]{1, 5}) {
            c.hline(HEAD, FRONT, 1, x0, x0 + 2, solid(rim));
            c.hline(HEAD, FRONT, 4, x0, x0 + 2, solid(rim));
            c.fill(HEAD, FRONT, x0, 2, x0 + 2, 4, solid(lens));
            c.dot(HEAD, FRONT, x0, 2, shade(lens, 1.3));
        }
        c.fill(HEAD, FRONT, 3, 3, 5, 8, c.fab(0.68));
        c.vline(HEAD, FRONT, 3, 3, 8, c.fab(0.85));
        c.dot(HEAD, FRONT, 4, 7, shade(c.base, 0.45));
        c.hline(HEAD, RIGHT, 1, 0, 5, solid(LEATHER));
        c.hline(HEAD, LEFT, 1, 3, 8, solid(LEATHER));
        c.hline(HEAD, BACK, 1, 0, 8, solid(LEATHER));
    }

    private static void renard(Canvas c) {
        int cream = 0xEEE4D0;
        c.face(HEAD, FRONT, c.fab());
        c.fill(HEAD, RIGHT, 6, 0, 8, 8, c.fab(0.9));
        c.fill(HEAD, LEFT, 0, 0, 2, 8, c.fab(0.9));
        c.fill(HEAD, FRONT, 2, 4, 6, 8, c.grain(cream, 1.0));
        c.fill(HEAD, FRONT, 1, 5, 2, 7, c.grain(cream, 0.95));
        c.fill(HEAD, FRONT, 6, 5, 7, 7, c.grain(cream, 0.95));
        c.hline(HEAD, FRONT, 4, 3, 5, solid(INK));
        c.clear(HEAD, FRONT, 1, 3, 3, 4);
        c.clear(HEAD, FRONT, 5, 3, 7, 4);
        c.hline(HEAD, FRONT, 2, 1, 3, c.fab(0.6));
        c.hline(HEAD, FRONT, 2, 5, 7, c.fab(0.6));
        c.fill(HEAD, FRONT, 0, 0, 2, 1, solid(shade(c.base, 0.45)));
        c.fill(HEAD, FRONT, 6, 0, 8, 1, solid(shade(c.base, 0.45)));
        c.hline(HEAD, FRONT, 1, 0, 2, c.fab(1.15));
        c.hline(HEAD, FRONT, 1, 6, 8, c.fab(1.15));
    }
}
