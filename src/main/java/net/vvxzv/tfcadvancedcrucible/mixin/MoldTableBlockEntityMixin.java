package net.vvxzv.tfcadvancedcrucible.mixin;

import net.dries007.tfc.common.blockentities.MoldTableBlockEntity;
import net.dries007.tfc.common.capabilities.ItemCapabilities;
import net.dries007.tfc.common.component.mold.IMold;
import net.dries007.tfc.common.recipes.CastingRecipe;
import net.dries007.tfc.util.Helpers;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.vvxzv.tfcadvancedcrucible.common.block.entity.AbstractCrucibleBlockEntity;
import net.vvxzv.tfcadvancedcrucible.common.utils.ChannelFlow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(MoldTableBlockEntity.class)
public class MoldTableBlockEntityMixin {

    @Inject(method = "serverTick", at = @At("HEAD"))
    private static void serverTick(Level level, BlockPos pos, BlockState state, MoldTableBlockEntity mold, CallbackInfo ci) {
        mold.checkForLastTickSync();
        if (!mold.getOutputStack().isEmpty()) {
            if (mold.hasSource()) {
                mold.finishFlow();
            }

        } else {
            if (mold.hasSource() && level.getGameTime() % 2L == 0L) {
                BlockEntity be = level.getBlockEntity(((MoldTableBlockEntityAccessor)mold).getSourcePosition().get());
                if(be instanceof AbstractCrucibleBlockEntity<?> crucible) {
                    Optional<IFluidHandler> fluidHandler = ChannelFlow.getFluidHandlerIfAppropriate(crucible, Optional.of(mold.getFluidToRender()));
                    if (fluidHandler.isPresent() && mold.isFlowing()) {
                        FluidStack outputDrop = fluidHandler.get().drain(1, IFluidHandler.FluidAction.SIMULATE);
                        FluidStack outputRemainder = Helpers.mergeOutputFluidIntoSlot(mold.getInventory(), outputDrop, crucible.getTemperature(), 0);
                        Optional.ofNullable(mold.getMoldStack().getCapability(ItemCapabilities.HEAT)).ifPresent((heatCap) -> heatCap.setTemperature(crucible.getTemperature()));
                        if (outputRemainder.isEmpty()) {
                            fluidHandler.get().drain(1, IFluidHandler.FluidAction.EXECUTE);
                            crucible.markForSync();
                            mold.markForSync();
                        } else {
                            mold.finishFlow();
                        }

                    } else {
                        mold.finishFlow();
                    }

                }
            }

            ItemStack drainStack = mold.getInventory().getStackInSlot(0);
            IMold moldItem = IMold.get(drainStack);
            if (moldItem != null && !moldItem.isMolten()) {
                CastingRecipe recipe = CastingRecipe.get(moldItem);
                if (recipe != null) {
                    Optional.of(recipe.assemble(moldItem)).ifPresent((stack) -> {
                        mold.getInventory().setStackInSlot(1, stack);
                        moldItem.drainIgnoringTemperature(Integer.MAX_VALUE, IFluidHandler.FluidAction.EXECUTE);
                    });
                }
            }

        }
    }
}
