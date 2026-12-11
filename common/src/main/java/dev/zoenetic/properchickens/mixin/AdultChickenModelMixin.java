package dev.zoenetic.properchickens.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.zoenetic.properchickens.ChickenLayers;
import net.minecraft.client.model.animal.chicken.AdultChickenModel;
import net.minecraft.client.model.geom.builders.LayerDefinition;

@Mixin(AdultChickenModel.class)
public abstract class AdultChickenModelMixin {
    @Inject(method = "createBodyLayer", at = @At("HEAD"), cancellable = true)
    private static void properchickens$replaceBodyLayer(CallbackInfoReturnable<LayerDefinition> cir) {
        cir.setReturnValue(ChickenLayers.temperate());
    }
}