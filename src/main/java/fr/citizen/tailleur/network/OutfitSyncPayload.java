package fr.citizen.tailleur.network;

import fr.citizen.tailleur.CitizenTailleur;
import fr.citizen.tailleur.Outfit;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.UUID;

/** Serveur → client : la tenue d'un joueur (pour l'afficher sur son skin). */
public record OutfitSyncPayload(UUID player, Outfit outfit) implements CustomPacketPayload {
    public static final Type<OutfitSyncPayload> TYPE = new Type<>(CitizenTailleur.id("outfit_sync"));

    public static final StreamCodec<ByteBuf, OutfitSyncPayload> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, OutfitSyncPayload::player,
            Outfit.STREAM_CODEC, OutfitSyncPayload::outfit,
            OutfitSyncPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
