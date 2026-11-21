package fr.citizen.tailleur.client;

import fr.citizen.tailleur.CitizenTailleur;
import fr.citizen.tailleur.Garment;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Un modèle de joueur légèrement « gonflé » par pièce de vêtement (bras normaux et bras fins). */
public final class ClothingModels {
    private ClothingModels() {}

    public static ModelLayerLocation layer(Garment g, boolean slim) {
        return new ModelLayerLocation(CitizenTailleur.id("clothing_" + g.id + (slim ? "_slim" : "_wide")), "main");
    }

    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        for (Garment g : Garment.values()) {
            for (boolean slim : new boolean[]{false, true}) {
                event.registerLayerDefinition(layer(g, slim),
                        () -> LayerDefinition.create(PlayerModel.createMesh(new CubeDeformation(g.inflate), slim), 64, 64));
            }
        }
    }
}
