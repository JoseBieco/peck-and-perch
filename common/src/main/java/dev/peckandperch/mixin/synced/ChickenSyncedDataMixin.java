package dev.peckandperch.mixin.synced;

import dev.peckandperch.chicken.ChickenFlag;
import dev.peckandperch.chicken.SyncedChickenFlags;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fabric and Forge only (peckandperch.synced.mixins.json): NeoForge rejects synched data added to a foreign entity. */
@Mixin(Chicken.class)
public abstract class ChickenSyncedDataMixin extends Animal implements SyncedChickenFlags {

    @Unique
    private static final EntityDataAccessor<Boolean> PECKANDPERCH$DATA_ROOSTER = SynchedEntityData.defineId(Chicken.class, EntityDataSerializers.BOOLEAN);
    @Unique
    private static final EntityDataAccessor<Boolean> PECKANDPERCH$DATA_BROODY = SynchedEntityData.defineId(Chicken.class, EntityDataSerializers.BOOLEAN);
    @Unique
    private static final EntityDataAccessor<Boolean> PECKANDPERCH$DATA_PERCHED = SynchedEntityData.defineId(Chicken.class, EntityDataSerializers.BOOLEAN);

    protected ChickenSyncedDataMixin(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void peckandperch$defineData(SynchedEntityData.Builder builder, CallbackInfo ci) {
        builder.define(PECKANDPERCH$DATA_ROOSTER, false);
        builder.define(PECKANDPERCH$DATA_BROODY, false);
        builder.define(PECKANDPERCH$DATA_PERCHED, false);
    }

    @Override
    public boolean peckandperch$getFlag(ChickenFlag flag) {
        return entityData.get(peckandperch$accessor(flag));
    }

    @Override
    public void peckandperch$setFlag(ChickenFlag flag, boolean value) {
        entityData.set(peckandperch$accessor(flag), value);
    }

    @Unique
    private static EntityDataAccessor<Boolean> peckandperch$accessor(ChickenFlag flag) {
        return switch (flag) {
            case ROOSTER -> PECKANDPERCH$DATA_ROOSTER;
            case BROODY -> PECKANDPERCH$DATA_BROODY;
            case PERCHED -> PECKANDPERCH$DATA_PERCHED;
        };
    }
}
