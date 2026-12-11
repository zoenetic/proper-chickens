package dev.zoenetic.properchickens.mixin;

//? if >=1.21.5 {

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.zoenetic.properchickens.ChickenLayers;
import net.minecraft.client.model.animal.chicken.ColdChickenModel;
import net.minecraft.client.model.geom.builders.LayerDefinition;

@Mixin(ColdChickenModel.class)
public abstract class ColdChickenModelMixin {
    @Inject(method = "createBodyLayer", at = @At("HEAD"), cancellable = true)
    private static void properchickens$replaceBodyLayer(CallbackInfoReturnable<LayerDefinition> cir) {
        cir.setReturnValue(ChickenLayers.cold());
    }
}

//?}