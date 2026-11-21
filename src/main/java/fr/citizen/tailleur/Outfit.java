package fr.citizen.tailleur;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.HashMap;
import java.util.Map;

/** Tenue d'un joueur : pièce (id) → variante "style_couleur_motif". Une pièce absente = pas portée. */
public record Outfit(Map<String, String> pieces) {
    public static final Outfit EMPTY = new Outfit(Map.of());

    public static final Codec<Outfit> CODEC =
            Codec.unboundedMap(Codec.STRING, Codec.STRING).xmap(Outfit::new, Outfit::pieces);

    public static final StreamCodec<ByteBuf, Outfit> STREAM_CODEC =
            ByteBufCodecs.<ByteBuf, String, String, HashMap<String, String>>map(
                            HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.STRING_UTF8, 16)
                    .map(Outfit::new, o -> new HashMap<>(o.pieces()));

    public Outfit {
        pieces = Map.copyOf(pieces);
    }

    public String get(Garment g) {
        return pieces.get(g.id);
    }

    public boolean isEmpty() {
        return pieces.isEmpty();
    }

    public Outfit with(Garment g, String variant) {
        Map<String, String> m = new HashMap<>(pieces);
        if (variant == null) m.remove(g.id);
        else m.put(g.id, variant);
        return new Outfit(m);
    }

    /** Garde uniquement les pièces et couleurs qui existent (protection contre un client modifié). */
    public Outfit sanitized() {
        Map<String, String> m = new HashMap<>();
        pieces.forEach((k, v) -> {
            Garment g = Garment.byId(k);
            String variant = g == null ? null : Wardrobe.normalize(g, v);
            if (variant != null) m.put(k, variant);
        });
        return new Outfit(m);
    }
}
