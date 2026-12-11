package dev.zoenetic.properchickens.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.zoenetic.properchickens.Constants;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.screens.TitleScreen;

@Mixin(TitleScreen.class)
public class MixinTitleScreen {

    @Inject(at = @At("HEAD"), method = "init()V")
    private void init(CallbackInfo info) {

        Constants.LOG.info("This line is printed by an example mod mixin from NeoForge!");
        Constants.LOG.info("MC Version: {}", SharedConstants.getCurrentVersion().name());
    }
}