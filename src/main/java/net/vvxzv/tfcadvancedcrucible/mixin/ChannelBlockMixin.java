package net.vvxzv.tfcadvancedcrucible.mixin;

import com.ljuangbminecraft.tfcchannelcasting.common.blocks.ChannelBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.vvxzv.tfcadvancedcrucible.common.block.entity.AbstractCrucibleBlockEntity;
import net.vvxzv.tfcadvancedcrucible.compat.tfcchannelcasting.ChannelFlow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChannelBlock.class)
public class ChannelBlockMixin {

    @Inject(method = "activate", at = @At("HEAD"), cancellable = true, remap = false)
    private void activate(LevelAccessor level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        for(Direction dir : Direction.Plane.HORIZONTAL) {
            if (level.getBlockEntity(pos.relative(dir)) instanceof AbstractCrucibleBlockEntity<?> abstractCrucible) {
                ChannelFlow.fromCrucible(level, abstractCrucible, pos);
                cir.setReturnValue(true);
            }
        }
    }
}
