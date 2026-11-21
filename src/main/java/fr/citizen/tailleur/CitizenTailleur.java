package fr.citizen.tailleur;

import com.mojang.logging.LogUtils;
import fr.citizen.tailleur.network.ModNetwork;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(CitizenTailleur.MODID)
public class CitizenTailleur {
    public static final String MODID = "citizentailleur";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CitizenTailleur(IEventBus modBus) {
        ModAttachments.ATTACHMENTS.register(modBus);
        modBus.addListener(ModNetwork::register);
        LOGGER.info("[Citizen Tailleur] Garde-robe prête : veste, pull, tee-shirt, pantalon, cagoule, masque.");
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
