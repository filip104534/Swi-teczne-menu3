package pl.xmas.helper.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.xmas.helper.SlotLock;

@Mixin(HandledScreen.class)
public class HandledScreenMixin {
    @Inject(method = "onMouseClick(Lnet/minecraft/screen/slot/Slot;IILnet/minecraft/screen/slot/SlotActionType;)V",
            at = @At("HEAD"), cancellable = true)
    private void xmas$lock(Slot slot, int slotId, int button, SlotActionType action, CallbackInfo ci) {
        var player = MinecraftClient.getInstance().player;
        if (player != null && SlotLock.blocksClick(player, slot, button, action)) ci.cancel();
    }
}
