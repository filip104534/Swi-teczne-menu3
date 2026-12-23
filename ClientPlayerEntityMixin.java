package pl.xmas.helper.mixin;

import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.xmas.helper.SlotLock;

@Mixin(ClientPlayerEntity.class)
public class ClientPlayerEntityMixin {
    @Inject(method = "dropSelectedItem", at = @At("HEAD"), cancellable = true)
    private void xmas$noDrop(boolean entireStack, CallbackInfoReturnable<Boolean> cir) {
        if (SlotLock.blocksDrop((ClientPlayerEntity) (Object) this)) cir.setReturnValue(false);
    }
}
