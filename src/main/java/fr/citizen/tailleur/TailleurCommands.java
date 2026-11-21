package fr.citizen.tailleur;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import fr.citizen.tailleur.network.ModNetwork;
import fr.citizen.tailleur.zone.WorldEditBridge;
import fr.citizen.tailleur.zone.ZoneData;
import fr.citizen.tailleur.zone.ZoneTracker;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * /tailleur zone creer &lt;nom&gt;                     → crée la zone depuis ta sélection WorldEdit
 * /tailleur zone creer &lt;nom&gt; &lt;pos1&gt; &lt;pos2&gt;       → sans WorldEdit
 * /tailleur zone supprimer &lt;nom&gt; | liste
 * /tailleur retirer &lt;joueur&gt;                     → enlève tous les vêtements d'un joueur
 */
public final class TailleurCommands {
    private TailleurCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> d) {
        d.register(Commands.literal("tailleur")
                .requires(s -> s.hasPermission(2))
                .then(Commands.literal("zone")
                        .then(Commands.literal("creer")
                                .then(Commands.argument("nom", StringArgumentType.word())
                                        .executes(TailleurCommands::createFromWorldEdit)
                                        .then(Commands.argument("pos1", BlockPosArgument.blockPos())
                                                .then(Commands.argument("pos2", BlockPosArgument.blockPos())
                                                        .executes(TailleurCommands::createFromCoords)))))
                        .then(Commands.literal("supprimer")
                                .then(Commands.argument("nom", StringArgumentType.word())
                                        .suggests((c, b) -> SharedSuggestionProvider.suggest(
                                                ZoneData.get(c.getSource().getServer()).all().values().stream()
                                                        .map(ZoneData.Zone::name), b))
                                        .executes(TailleurCommands::delete)))
                        .then(Commands.literal("liste").executes(TailleurCommands::list)))
                .then(Commands.literal("retirer")
                        .then(Commands.argument("joueur", EntityArgument.player())
                                .executes(TailleurCommands::strip))));
    }

    private static int createFromWorldEdit(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer player = c.getSource().getPlayerOrException();
        String name = StringArgumentType.getString(c, "nom");
        try {
            WorldEditBridge.Selection sel = WorldEditBridge.getSelection(player);
            return save(c.getSource(), name, player.level().dimension().location().toString(), sel.min(), sel.max());
        } catch (WorldEditBridge.SelectionException e) {
            c.getSource().sendFailure(Component.literal(e.getMessage()));
            return 0;
        }
    }

    private static int createFromCoords(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        String name = StringArgumentType.getString(c, "nom");
        BlockPos a = BlockPosArgument.getBlockPos(c, "pos1");
        BlockPos b = BlockPosArgument.getBlockPos(c, "pos2");
        return save(c.getSource(), name, c.getSource().getLevel().dimension().location().toString(), a, b);
    }

    private static int save(CommandSourceStack src, String name, String dim, BlockPos a, BlockPos b) {
        ZoneData.Zone z = ZoneData.Zone.of(name, dim, a, b);
        ZoneData.get(src.getServer()).put(z);
        ZoneTracker.resetAll();
        src.sendSuccess(() -> Component.literal("✂ Zone de tailleur enregistrée : " + z.describe())
                .withStyle(ChatFormatting.GOLD), true);
        return 1;
    }

    private static int delete(CommandContext<CommandSourceStack> c) {
        String name = StringArgumentType.getString(c, "nom");
        if (!ZoneData.get(c.getSource().getServer()).remove(name)) {
            c.getSource().sendFailure(Component.literal("Aucune zone de tailleur nommée « " + name + " »."));
            return 0;
        }
        ZoneTracker.resetAll();
        c.getSource().sendSuccess(() -> Component.literal("Zone de tailleur « " + name + " » supprimée.")
                .withStyle(ChatFormatting.GOLD), true);
        return 1;
    }

    private static int list(CommandContext<CommandSourceStack> c) {
        var zones = ZoneData.get(c.getSource().getServer()).all().values();
        if (zones.isEmpty()) {
            c.getSource().sendSuccess(() -> Component.literal("Aucune zone de tailleur. Sélectionne avec WorldEdit puis /tailleur zone creer <nom>.")
                    .withStyle(ChatFormatting.GRAY), false);
            return 0;
        }
        c.getSource().sendSuccess(() -> Component.literal("✂ Zones de tailleur (" + zones.size() + ") :")
                .withStyle(ChatFormatting.GOLD), false);
        for (ZoneData.Zone z : zones) {
            c.getSource().sendSuccess(() -> Component.literal(" • " + z.describe()).withStyle(ChatFormatting.YELLOW), false);
        }
        return zones.size();
    }

    private static int strip(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(c, "joueur");
        ModNetwork.setOutfit(target, Outfit.EMPTY);
        c.getSource().sendSuccess(() -> Component.literal("Vêtements retirés à " + target.getGameProfile().getName() + ".")
                .withStyle(ChatFormatting.GOLD), true);
        return 1;
    }
}
