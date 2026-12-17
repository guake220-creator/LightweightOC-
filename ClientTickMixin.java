package com.salt.mixin;

import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public class ClientTickMixin {

    private int saltTickCounter = 0;

    @Inject(method = "tick()V", at = @At("TAIL"))
    private void salt$optimizeMemoryTick(CallbackInfo ci) {
        saltTickCounter++;
        // Проверяем память раз в 100 тиков (~5 секунд), чтобы не тратить ресурсы каждый кадр
        if (saltTickCounter >= 100) {
            saltTickCounter = 0;
            Runtime runtime = Runtime.getRuntime();
            long usedMemory = runtime.totalMemory() - runtime.freeMemory();
            long maxMemory = runtime.maxMemory();

            // Если занято больше 88% выделенной памяти, мягко подсказываем JVM очистить мусор
            if (maxMemory > 0 && (double) usedMemory / (double) maxMemory > 0.88) {
                runtime.gc();
            }
        }
    }
}
