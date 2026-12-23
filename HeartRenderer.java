package pl.xmas.helper;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Vec3d;

public class HeartRenderer {
    public static void render(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        VertexConsumerProvider consumers = context.consumers();
        MatrixStack matrices = context.matrixStack();
        if (!Config.INSTANCE.hearts || client.world == null || consumers == null || matrices == null) return;

        float delta = context.tickCounter().getTickDelta(false);
        Vec3d camera = context.camera().getPos();
        TextRenderer font = client.textRenderer;

        for (PlayerEntity p : client.world.getPlayers()) {
            if (p == client.player || p.isInvisible() || p.isSpectator()) continue;
            if (p.squaredDistanceTo(client.player) > 48 * 48) continue;

            Text text = hearts(p);
            Vec3d pos = p.getLerpedPos(delta).subtract(camera);
            matrices.push();
            matrices.translate(pos.x, pos.y + p.getHeight() + 0.8, pos.z);
            matrices.multiply(context.camera().getRotation());
            matrices.scale(0.025f, -0.025f, 0.025f);
            // NORMAL = serca nie są widoczne przez ściany
            font.draw(text, -font.getWidth(text) / 2f, 0, 0xFFFFFFFF, false,
                    matrices.peek().getPositionMatrix(), consumers,
                    TextRenderer.TextLayerType.NORMAL, 0x60000000, LightmapTextureManager.MAX_LIGHT_COORDINATE);
            matrices.pop();
        }
    }

    /** 1 serce = 2 HP. Działa dla dowolnej liczby serc. */
    private static Text hearts(PlayerEntity p) {
        float hp = p.getHealth() / 2f;
        float max = p.getMaxHealth() / 2f;
        float gold = p.getAbsorptionAmount() / 2f;
        MutableText text = Text.empty();
        int total = (int) Math.ceil(max);
        if (total <= 10) {
            int full = (int) Math.ceil(hp);
            text.append(Text.literal("❤".repeat(Math.min(full, total))).formatted(Formatting.RED));
            text.append(Text.literal("❤".repeat(Math.max(0, total - full))).formatted(Formatting.DARK_GRAY));
            text.append(Text.literal(" "));
        }
        text.append(Text.literal(String.format("%.1f/%.0f❤", hp, max)).formatted(Formatting.WHITE));
        if (gold > 0) text.append(Text.literal(String.format(" +%.1f", gold)).formatted(Formatting.GOLD));
        return text;
    }
}
