package com.pulpy.visual.mixin;

import com.pulpy.visual.Config;
import com.pulpy.visual.Module;
import com.pulpy.visual.fx.Palette;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Меняет цвет неба (Custom Sky). Если в версии игры сигнатура другая — просто не применяется. */
@Mixin(ClientWorld.class)
public abstract class ClientWorldMixin {
    @Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true)
    private void pulpy$sky(Vec3d cameraPos, float tickDelta, CallbackInfoReturnable<Integer> cir) {
        try {
            if (Config.on(Module.CUSTOM_SKY)) cir.setReturnValue(Palette.tintSky(cir.getReturnValue()));
        } catch (Throwable ignored) {
        }
    }
}
