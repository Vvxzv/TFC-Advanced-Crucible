package net.vvxzv.tfcadvancedcrucible.mixin;

import com.ljuangbminecraft.tfcchannelcasting.common.blockentities.MoldBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Optional;

@Mixin(MoldBlockEntity.class)
public interface MoldBlockEntityAccessor {

    @Accessor(value = "sourcePosition", remap = false)
    Optional<BlockPos> getSourcePosition();
}
