package net.vvxzv.tfcadvancedcrucible.compat.tfcchannelcasting;

import com.ljuangbminecraft.tfcchannelcasting.common.blockentities.MoldBlockEntity;
import net.dries007.tfc.common.capabilities.MoldLike;
import net.dries007.tfc.config.TFCConfig;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.vvxzv.tfcadvancedcrucible.TFCAdvancedCrucible;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

import java.util.Optional;

public enum MoldTableComponentProvider implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip iTooltip, BlockAccessor blockAccessor, IPluginConfig iPluginConfig) {
        BlockEntity entity = blockAccessor.getBlockEntity();
        if (entity instanceof MoldBlockEntity mold) {
            Optional.of(mold.getInventory().getStackInSlot(0)).flatMap(drainStack -> Optional.ofNullable(MoldLike.get(drainStack))).ifPresent((moldItem) -> {
                float temperature = moldItem.getTemperature();
                MutableComponent heat = TFCConfig.CLIENT.heatTooltipStyle.get().formatColored(temperature);
                if (heat != null) {
                    iTooltip.add(heat);
                }

            });
        }
    }

    @Override
    public ResourceLocation getUid() {
        return ResourceLocation.fromNamespaceAndPath(TFCAdvancedCrucible.MODID, "mold_table");
    }
}
