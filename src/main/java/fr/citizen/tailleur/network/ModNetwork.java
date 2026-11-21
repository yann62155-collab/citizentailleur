package fr.citizen.tailleur.network;

import fr.citizen.tailleur.ModAttachments;
import fr.citizen.tailleur.Outfit;
import fr.citizen.tailleur.client.ClientState;
import fr.citizen.tailleur.zone.ZoneTracker;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ModNetwork {
    private ModNetwork() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        // optional() : les joueurs sans le mod (console via Geyser/ViaProxy) peuvent quand même se connecter.
        PayloadRegistrar r = event.registrar("1").optional();

        r.playToClient(OutfitSyncPayload.TYPE, OutfitSyncPayload.STREAM_CODEC,
                (p, ctx) -> ClientState.setOutfit(p.player(), p.outfit()));

        r.playToClient(ZoneStatePayload.TYPE, ZoneStatePayload.STREAM_CODEC,
                (p, ctx) -> ClientState.setZone(p.zone()));

        r.playToServer(ChangeOutfitPayload.TYPE, ChangeOutfitPayload.STREAM_CODEC,
                (p, ctx) -> {
                    if (ctx.player() instanceof ServerPlayer sp) changeOutfit(sp, p.outfit());
                });
    }

    private static void changeOutfit(ServerPlayer player, Outfit requested) {
        // Le serveur revérifie la zone : impossible de se changer ailleurs avec un client modifié (sauf staff).
        if (ZoneTracker.zoneOf(player) == null && !player.hasPermissions(2)) {
            player.sendSystemMessage(Component.literal("Tu dois être chez un tailleur pour te changer.")
                    .withStyle(ChatFormatting.RED));
            return;
        }
        setOutfit(player, requested.sanitized());
        player.sendSystemMessage(Component.literal("✂ Tu as changé de tenue.").withStyle(ChatFormatting.GOLD));
    }

    public static void setOutfit(ServerPlayer player, Outfit outfit) {
        player.setData(ModAttachments.OUTFIT, outfit);
        broadcastOutfit(player);
    }

    /** Envoie la tenue de ce joueur à tous les joueurs connectés qui ont le mod. */
    public static void broadcastOutfit(ServerPlayer player) {
        OutfitSyncPayload payload = new OutfitSyncPayload(player.getUUID(), player.getData(ModAttachments.OUTFIT));
        for (ServerPlayer other : player.server.getPlayerList().getPlayers()) {
            if (other.connection.hasChannel(OutfitSyncPayload.TYPE)) PacketDistributor.sendToPlayer(other, payload);
        }
    }

    /** Envoie à ce joueur les tenues de tous les joueurs connectés. */
    public static void sendAllOutfitsTo(ServerPlayer target) {
        if (!target.connection.hasChannel(OutfitSyncPayload.TYPE)) return;
        for (ServerPlayer other : target.server.getPlayerList().getPlayers()) {
            PacketDistributor.sendToPlayer(target,
                    new OutfitSyncPayload(other.getUUID(), other.getData(ModAttachments.OUTFIT)));
        }
    }

    public static void sendZoneState(ServerPlayer player, String zone) {
        if (!player.connection.hasChannel(ZoneStatePayload.TYPE)) return;
        PacketDistributor.sendToPlayer(player, new ZoneStatePayload(zone));
    }
}
