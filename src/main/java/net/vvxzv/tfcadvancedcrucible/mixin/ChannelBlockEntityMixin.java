package net.vvxzv.tfcadvancedcrucible.mixin;

import net.dries007.tfc.common.blockentities.ChannelBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.vvxzv.tfcadvancedcrucible.common.block.entity.AbstractCrucibleBlockEntity;
import org.apache.commons.lang3.tuple.Pair;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChannelBlockEntity.class)
public abstract class ChannelBlockEntityMixin {

    @Inject(
            method = "isFlowing",
            at = @At(value = "RETURN"),
            cancellable = true
    )
    private void extendCrucibleCheck(CallbackInfoReturnable<Boolean> cir) {
        ChannelBlockEntity self = (ChannelBlockEntity) (Object) this;

        boolean originalRet = cir.getReturnValue();
        if (originalRet) {
            return;
        }

        if (!self.hasFlow()) {
            return;
        }
        if (self.isConnectedToAnotherChannel()) {
            return;
        }

        Pair<Direction, Byte> fs = self.getFlowSource();
        Direction dir = fs.getLeft();
        byte dist = fs.getRight();
        BlockPos sourcePos = self.getBlockPos().relative(dir, dist);
        Level level = self.getLevel();
        if (level == null) {
            return;
        }

        BlockEntity be = level.getBlockEntity(sourcePos);
        if (be instanceof AbstractCrucibleBlockEntity<?>) {
            cir.setReturnValue(true);
        }
    }
}
