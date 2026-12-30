package boldy.mixin;

import boldy.BoldyClient;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public class FovMixin {
    @Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
    private void boldyFov(float partialTicks, CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue((float) BoldyClient.fov);
    }
}
