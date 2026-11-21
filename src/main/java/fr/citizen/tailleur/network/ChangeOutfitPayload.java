package fr.citizen.tailleur.network;

import fr.citizen.tailleur.CitizenTailleur;
import fr.citizen.tailleur.Outfit;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client → serveur : le joueur valide sa nouvelle tenue dans la garde-robe. */
public record ChangeOutfitPayload(Outfit outfit) implements CustomPacketPayload {
    public static final Type<ChangeOutfitPayload> TYPE = new Type<>(CitizenTailleur.id("change_outfit"));

    public static final StreamCodec<ByteBuf, ChangeOutfitPayload> STREAM_CODEC =
            Outfit.STREAM_CODEC.map(ChangeOutfitPayload::new, ChangeOutfitPayload::outfit);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
