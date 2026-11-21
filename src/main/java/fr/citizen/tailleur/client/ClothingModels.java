package fr.citizen.tailleur.client;

import fr.citizen.tailleur.CitizenTailleur;
import fr.citizen.tailleur.Garment;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Un modèle de joueur légèrement « gonflé » par emplacement (bras normaux et bras fins). */
public final class ClothingModels {
    private ClothingModels() {}

    public static ModelLayerLocation layer(Garment g, boolean slim) {
        return new ModelLayerLocation(CitizenTailleur.id("clothing_" + g.id + (slim ? "_slim" : "_wide")), "main");
    }

    private static LayerDefinition create(Garment g, boolean slim) {
        MeshDefinition mesh = PlayerModel.createMesh(new CubeDeformation(g.inflate), slim);
        // la tête passe toujours au-dessus du « chapeau » du skin (cheveux, casquettes…)
        mesh.getRoot().addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F,
                        new CubeDeformation(g.headInflate)),
                PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        for (Garment g : Garment.values()) {
            event.registerLayerDefinition(layer(g, false), () -> create(g, false));
            event.registerLayerDefinition(layer(g, true), () -> create(g, true));
        }
    }
}
