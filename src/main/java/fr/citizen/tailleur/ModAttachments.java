package fr.citizen.tailleur;

import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public final class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, CitizenTailleur.MODID);

    /** Tenue sauvegardée sur le joueur (survit à la mort et aux redémarrages). */
    public static final Supplier<AttachmentType<Outfit>> OUTFIT = ATTACHMENTS.register("outfit",
            () -> AttachmentType.builder(() -> Outfit.EMPTY)
                    .serialize(Outfit.CODEC)
                    .copyOnDeath()
                    .build());

    private ModAttachments() {}
}
