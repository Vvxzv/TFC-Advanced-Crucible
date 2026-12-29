package net.vvxzv.tfcadvancedcrucible.mixin;

import com.ljuangbminecraft.tfcchannelcasting.common.blockentities.ChannelBlockEntity;
import net.dries007.tfc.common.blockentities.TFCBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.vvxzv.tfcadvancedcrucible.common.block.entity.AbstractCrucibleBlockEntity;
import org.apache.commons.lang3.tuple.Pair;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


@Mixin(value = ChannelBlockEntity.class, remap = false)
public abstract class ChannelBlockEntityMixin extends TFCBlockEntity {

    @Shadow
    public abstract Pair<Direction, Byte> getFlowSource();

    @Shadow
    public abstract boolean isConnectedToAnotherChannel();

    public ChannelBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Inject(method = "isLinkBroken", at = @At(value = "RETURN"), cancellable = true)
    private void onIsLinkBroken(CallbackInfoReturnable<Boolean> cir) {
        if (isConnectedToAnotherChannel()) {
            return;
        }

        BlockPos targetPos = this.worldPosition.relative(getFlowSource().getLeft(), getFlowSource().getRight());
        Level level = this.getLevel();
        if (level == null) return;

        boolean originalResult = cir.getReturnValue();
        if (!originalResult) return;

        BlockEntity be = level.getBlockEntity(targetPos);
        if (be instanceof AbstractCrucibleBlockEntity<?>) {
            cir.setReturnValue(false);
        }
    }
}
