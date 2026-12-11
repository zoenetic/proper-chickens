package dev.zoenetic.properchickens.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.zoenetic.properchickens.ChickenLayers;
import net.minecraft.client.model.geom.builders.LayerDefinition;
//? if >=1.21.5 {
import net.minecraft.client.model.animal.chicken.AdultChickenModel;
//?} else {
/*import net.minecraft.client.model.ChickenModel;
 *///?}

//? if >=1.21.5 {
@Mixin(AdultChickenModel.class)
//?} else {
/*@Mixin(ChickenModel.class)
 *///?}
public abstract class ChickenModelMixin {
    @Inject(method = "createBodyLayer", at = @At("HEAD"), cancellable = true)
    private static void properchickens$replaceBodyLayer(CallbackInfoReturnable<LayerDefinition> cir) {
        cir.setReturnValue(ChickenLayers.temperate());
    }
}