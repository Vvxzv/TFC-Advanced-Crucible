package net.vvxzv.tfcadvancedcrucible.mixin;

import com.ljuangbminecraft.tfcchannelcasting.common.blockentities.MoldBlockEntity;
import net.dries007.tfc.common.capabilities.MoldLike;
import net.dries007.tfc.common.capabilities.heat.HeatCapability;
import net.dries007.tfc.common.recipes.CastingRecipe;
import net.dries007.tfc.util.Helpers;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.vvxzv.tfcadvancedcrucible.common.block.entity.AbstractCrucibleBlockEntity;
import net.vvxzv.tfcadvancedcrucible.compat.tfcchannelcasting.ChannelFlow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(MoldBlockEntity.class)
public class MoldBlockEntityMixin {

    @Inject(method = "serverTick", at = @At("HEAD"), remap = false)
    private static void serverTick(Level level, BlockPos pos, BlockState state, MoldBlockEntity mold, CallbackInfo ci)
    {
        // If output is already present, do not move or try to draw liquids
        if (!mold.getOutputStack().isEmpty())
        {
            if (mold.hasSource()) mold.finishFlow();
            return;
        }

        // Try to draw from crucible
        if (mold.hasSource() && level.getGameTime() % 2 == 0) {
            BlockEntity be = level.getBlockEntity(((MoldBlockEntityAccessor)mold).getSourcePosition().get());
            if(be instanceof AbstractCrucibleBlockEntity<?> crucible) {

                // This also ensures that the crucible's metal is the same as the one we
                // were expecting (mold.fluid) and rejects changes.
                // This ensures that we are not drawing two different fluids in the same "flow"
                Optional<IFluidHandler> fHandler = ChannelFlow.getFluidHandlerIfAppropriate(crucible, Optional.of(mold.getSourceFluid()));

                // If the chain of channels was broken also finish the flow
                if (fHandler.isEmpty() || mold.isLinkBroken())
                {
                    mold.finishFlow();
                    return;
                }

                final FluidStack outputDrop = fHandler.get().drain(1, IFluidHandler.FluidAction.SIMULATE);
                final FluidStack outputRemainder = Helpers.mergeOutputFluidIntoSlot(mold.getInventory(), outputDrop, crucible.getTemperature(), MoldBlockEntity.MOLD_SLOT);

                mold.getMoldStack().getCapability(HeatCapability.CAPABILITY).ifPresent(heatCap -> heatCap.setTemperature(crucible.getTemperature()));

                if (outputRemainder.isEmpty())
                {
                    // Remainder was emptied, so do the extraction for real
                    fHandler.get().drain(1, IFluidHandler.FluidAction.EXECUTE);
                    crucible.markForSync();
                    mold.markForBlockUpdate(); // Maybe overkill update, but markForSync will not work for rendering
                }
                else
                {
                    // Could not fill any longer, finish the flow
                    mold.finishFlow();
                }
            }
        }

        // Move results from mold item to output stack
        final ItemStack drainStack = mold.getInventory().getStackInSlot(0);
        MoldLike moldItem = MoldLike.get(drainStack);
        if (moldItem != null && !moldItem.isMolten())
        {
            final CastingRecipe recipe = CastingRecipe.get(moldItem);
            if (recipe != null)
            {
                Optional.ofNullable( recipe.assemble(moldItem, level.registryAccess()) ).ifPresent(
                        stack -> {
                            mold.getInventory().setStackInSlot(1, stack);
                            moldItem.drainIgnoringTemperature(Integer.MAX_VALUE, IFluidHandler.FluidAction.EXECUTE);
                        }
                );
            }
        }
    }
}
