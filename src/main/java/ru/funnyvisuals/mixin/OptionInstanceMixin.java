
package ru.funnyvisuals.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import ru.funnyvisuals.client.VisualModule;
import ru.funnyvisuals.client.VisualSettings;

@Mixin(OptionInstance.class)
public abstract class OptionInstanceMixin<T> {

    @Inject(
        method = "get",
        at = @At("RETURN"),
        cancellable = true
    )
    private void funnyvisuals$overrideGamma(
            CallbackInfoReturnable<T> cir
    ) {
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft != null
                && (Object) this == minecraft.options.gamma()
                && VisualSettings.enabled(VisualModule.FULLBRIGHT)) {

            @SuppressWarnings("unchecked")
            T gamma = (T) (Object) 15.0D;

            cir.setReturnValue(gamma);
        }
    }
}
