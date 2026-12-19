package dev.peckandperch;

import dev.peckandperch.chicken.ChickenFlag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

/** NeoForge forbids mixin-added synched entity data, so chicken flags are synced attachments here. Saving is done by ChickenMixin. */
public final class NeoForgeAttachments {

    public static final DeferredRegister<AttachmentType<?>> TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Constants.MOD_ID);
    private static final Supplier<AttachmentType<Boolean>> ROOSTER = flag("rooster");
    private static final Supplier<AttachmentType<Boolean>> BROODY = flag("broody");
    private static final Supplier<AttachmentType<Boolean>> PERCHED = flag("perched");

    private NeoForgeAttachments() {
    }

    public static AttachmentType<Boolean> of(ChickenFlag flag) {
        return (switch (flag) {
            case ROOSTER -> ROOSTER;
            case BROODY -> BROODY;
            case PERCHED -> PERCHED;
        }).get();
    }

    private static Supplier<AttachmentType<Boolean>> flag(String name) {
        return TYPES.register(name, () -> AttachmentType.builder(() -> false).sync(ByteBufCodecs.BOOL).build());
    }
}
