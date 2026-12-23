package pl.xmas.helper;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class XmasHelper implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.load();
        KeyBinding menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.xmashelper.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_P, "category.xmashelper"));

        // Klawisz F (zamiana z lewą ręką) omija ekran ekwipunku, więc blokujemy go tutaj
        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            if (client.player == null || client.currentScreen != null) return;
            if (SlotLock.blocksHandSwap(client.player)) {
                while (client.options.swapHandsKey.wasPressed()) { /* pochłaniamy */ }
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) {
                if (client.player != null) client.setScreen(new XmasScreen());
            }
            PearlCalculator.tick(client);
        });

        WorldRenderEvents.AFTER_ENTITIES.register(HeartRenderer::render);
        HudRenderCallback.EVENT.register((context, tickCounter) -> PearlCalculator.renderHud(context));
    }
}
