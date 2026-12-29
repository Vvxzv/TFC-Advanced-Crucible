package net.vvxzv.tfcadvancedcrucible.mixin;

import com.ljuangbminecraft.tfcchannelcasting.common.blocks.MoldBlock;
import com.ljuangbminecraft.tfcchannelcasting.compat.JadeIntegration;
import net.vvxzv.tfcadvancedcrucible.compat.tfcchannelcasting.MoldTableComponentProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import snownee.jade.api.IWailaClientRegistration;

@Mixin(JadeIntegration.class)
public class JadeIntegrationMixin {

    @Inject(method = "registerClient", at = @At("HEAD"), remap = false, cancellable = true)
    private void registerClient(IWailaClientRegistration registry, CallbackInfo ci) {
        registry.registerBlockComponent(MoldTableComponentProvider.INSTANCE, MoldBlock.class);
        ci.cancel();
    }
}
