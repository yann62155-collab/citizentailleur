package fr.citizen.tailleur.network;

import fr.citizen.tailleur.CitizenTailleur;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Serveur → client : nom de la zone de tailleur où se trouve le joueur ("" = aucune). */
public record ZoneStatePayload(String zone) implements CustomPacketPayload {
    public static final Type<ZoneStatePayload> TYPE = new Type<>(CitizenTailleur.id("zone_state"));

    public static final StreamCodec<ByteBuf, ZoneStatePayload> STREAM_CODEC =
            ByteBufCodecs.STRING_UTF8.map(ZoneStatePayload::new, ZoneStatePayload::zone);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
