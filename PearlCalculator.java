package pl.xmas.helper;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.item.Items;
import net.minecraft.until.shape.VoxelShape;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

import java.util.List;
import java.util.Random;

/** Symulacja Monte Carlo: wiele rzutów perłą z losowym rozrzutem. Wynik to SZACUNEK. */
public class PearlCalculator {
    private static final int SAMPLES = 200;
    private static final double SPREAD = 0.0172275;
    private static final Random RANDOM = new Random();

    private static int stuck = -1; // %
    private static int painting = 0; // %
    private static int age = 0;

    public static void tick(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null || client.world == null || !Config.INSTANCE.pearl
                || !(p.getMainHandStack().isOf(Items.ENDER_PEARL) || p.getOffHandStack().isOf(Items.ENDER_PEARL))) {
            stuck = -1;
            return;
        }
        if (age++ % 5 != 0) return;

        Vec3d start = p.getEyePos().subtract(0, 0.1, 0);
        List<PaintingEntity> paintings = client.world.getEntitiesByClass(
                PaintingEntity.class, p.getBoundingBox().expand(40), e -> true);
        int hits = 0, inside = 0, onPainting = 0;

        for (int i = 0; i < SAMPLES; i++) {
            Vec3d pos = start;
            Vec3d vel = velocity(p);
            for (int t = 0; t < 60; t++) {
                vel = vel.add(0, -0.03, 0).multiply(0.99);
                Vec3d next = pos.add(vel);
                HitResult block = client.world.raycast(new RaycastContext(pos, next,
                        RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, p));
                Vec3d end = block.getType() == HitResult.Type.MISS ? next : block.getPos();
                boolean hitPainting = false;
                for (PaintingEntity e : paintings) {
                    if (e.getBoundingBox().expand(0.125).raycast(pos, end).isPresent()) {
                        hitPainting = true;
                        break;
                    }
                }
                if (hitPainting || block.getType() != HitResult.Type.MISS) {
                    hits++;
                    if (hitPainting) onPainting++;
                    // Gracz ląduje tam, gdzie perła była przed uderzeniem
                    if (collides(client, p, pos)) inside++;
                    break;
                }
                pos = next;
            }
        }
        stuck = hits == 0 ? -1 : inside * 100 / hits;
        painting = hits == 0 ? 0 : onPainting * 100 / hits;
    }

    private static Vec3d velocity(ClientPlayerEntity p) {
        float yaw = p.getYaw() * MathHelper.RADIANS_PER_DEGREE;
        float pitch = p.getPitch() * MathHelper.RADIANS_PER_DEGREE;
        Vec3d dir = new Vec3d(-MathHelper.sin(yaw) * MathHelper.cos(pitch), -MathHelper.sin(pitch),
                MathHelper.cos(yaw) * MathHelper.cos(pitch)).normalize();
        Vec3d own = p.getVelocity();
        return dir.add(noise(), noise(), noise()).multiply(1.5)
                .add(own.x, p.isOnGround() ? 0 : own.y, own.z);
    }

    private static double noise() {
        return SPREAD * (RANDOM.nextDouble() - RANDOM.nextDouble());
    }

    /** Czy hitbox gracza w tym miejscu wchodzi w blok (kraty, płoty, klapy itd.)? */
    private static boolean collides(MinecraftClient client, ClientPlayerEntity p, Vec3d at) {
        Box box = new Box(at.x - 0.3, at.y, at.z - 0.3, at.x + 0.3, at.y + 1.8, at.z + 0.3).contract(1.0E-4);
        for (VoxelShape shape : client.world.getBlockCollisions(p, box)) {
            if (!shape.isEmpty()) return true;
        }
        return false;
    }

    public static void renderHud(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (stuck < 0 || client.options.hudHidden) return;
        String text = "❄ Wciśnięcie: ~" + stuck + "%" + (painting > 0 ? "  (obraz: " + painting + "%)" : "");
        int color = stuck >= 60 ? 0xFF55FF55 : stuck >= 25 ? 0xFFFFDD44 : 0xFFFF5555;
        context.drawCenteredTextWithShadow(client.textRenderer, text,
                context.getScaledWindowWidth() / 2, context.getScaledWindowHeight() / 2 + 14, color);
    }
}
