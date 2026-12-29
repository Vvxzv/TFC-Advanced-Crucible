package net.vvxzv.tfcadvancedcrucible.mixin;

import net.dries007.tfc.common.blockentities.MoldTableBlockEntity;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Optional;

@Mixin(MoldTableBlockEntity.class)
public interface MoldTableBlockEntityAccessor {

    @Accessor("sourcePosition")
    Optional<BlockPos> getSourcePosition();
}
