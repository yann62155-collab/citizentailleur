package fr.citizen.tailleur;

import fr.citizen.tailleur.network.ModNetwork;
import fr.citizen.tailleur.zone.ZoneTracker;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = CitizenTailleur.MODID)
public final class ServerEvents {
    private ServerEvents() {}

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent event) {
        TailleurCommands.register(event.getDispatcher());
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        ZoneTracker.forget(sp);
        ModNetwork.sendAllOutfitsTo(sp);
        ModNetwork.broadcastOutfit(sp);
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) ZoneTracker.forget(sp);
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) ModNetwork.broadcastOutfit(sp);
    }

    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post event) {
        // 2 fois par seconde suffit largement pour détecter l'entrée/sortie d'une zone.
        if (event.getEntity() instanceof ServerPlayer sp && sp.tickCount % 10 == 0) ZoneTracker.update(sp);
    }
}
