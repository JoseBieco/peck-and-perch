package dev.peckandperch.coop;

import dev.peckandperch.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/** Only keeps the name given to the board in an anvil, like a renamed chest, for the notebook's title. */
public class CoopBoardBlockEntity extends BlockEntity {

    private static final String NAME = "CustomName";
    private @Nullable Component name;

    public CoopBoardBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COOP_BOARD.get(), pos, state);
    }

    public Component title() {
        return name != null ? name : getBlockState().getBlock().getName();
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        name = components.get(DataComponents.CUSTOM_NAME);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(DataComponents.CUSTOM_NAME, name);
    }

    @Override
    public void removeComponentsFromTag(ValueOutput output) {
        output.discard(NAME);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        name = input.read(NAME, ComponentSerialization.CODEC).orElse(null);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.storeNullable(NAME, ComponentSerialization.CODEC, name);
    }
}
