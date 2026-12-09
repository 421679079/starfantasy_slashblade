package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.starfantasy.library.vfx.client.StarFantasyShaderCompat;
import com.starfantasy.library.vfx.client.StarFantasyTranslucentWorldRenderer;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.Random;
import java.util.WeakHashMap;
import mods.flammpfeil.slashblade.event.client.RenderOverrideEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@Mod.EventBusSubscriber(modid = "starfantasy_slashblade", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class DeniaFiveSparkles extends RenderType {
    private static final float[] STATIONS = {0, 12, 30, 52, 73, 95, 119, 145, 172, 199, 217, 231, 242, 248, 253};
    private static final float[] CENTER = {3.55f,3.41f,2.90f,1.93f,.72f,-.88f,-2.79f,-5.23f,-8.09f,-11.37f,-13.39f,-15.15f,-16.83f,-18.38f,-19.62f};
    private static final float[] WIDTH = {5.29f,5.40f,5.20f,5.04f,4.97f,4.91f,4.84f,4.67f,4.48f,4.30f,3.94f,3.29f,2.30f,1.07f,.06f};
    private static final Spark[] SPARKS = makeSparks();
    private static ShaderInstance shader;
    private static final RenderType GLOW = create("denia_5_sparkles", DefaultVertexFormat.POSITION_COLOR_TEX,
            VertexFormat.Mode.QUADS, 16384, false, false, CompositeState.builder()
                    .setShaderState(new ShaderStateShard(() -> shader))
                    .setTransparencyState(ADDITIVE_TRANSPARENCY).setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setWriteMaskState(COLOR_WRITE).setCullState(NO_CULL).createCompositeState(false));

    private DeniaFiveSparkles() {
        super("denia_5_sparkles", DefaultVertexFormat.POSITION_COLOR_TEX, VertexFormat.Mode.QUADS,
                16384, false, false, () -> {}, () -> {});
    }

    @SubscribeEvent
    public static void registerShader(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
                new ResourceLocation("star_fantasy", "denia_5_sparkles"), DefaultVertexFormat.POSITION_COLOR_TEX),
                loaded -> shader = loaded);
    }

    private record Spark(float station, float y, float phase, int cycles, float duration, float dx, float dy,
                         float dz, float wobble, float radius, boolean star, int green, int blue) {}

    private static Spark[] makeSparks() {
        var random = new Random(305221);
        var sparks = new Spark[162];
        for (int i = 0; i < sparks.length; i++) {
            float station = 4 + 246 * random.nextFloat();
            int j = 1;
            while (STATIONS[j] < station) j++;
            float t = (station - STATIONS[j-1]) / (STATIONS[j] - STATIONS[j-1]);
            float y = Mth.lerp(t, CENTER[j-1], CENTER[j])
                    + (2 * random.nextFloat() - 1) * Mth.lerp(t, WIDTH[j-1], WIDTH[j]);
            float angle = random.nextFloat() * Mth.TWO_PI;
            float spread = 7.2f + 27.2f * random.nextFloat();
            boolean star = random.nextFloat() < .13f;
            sparks[i] = new Spark(station, y, random.nextFloat(), 2 + random.nextInt(3),
                    .55f + .38f * random.nextFloat(), (random.nextFloat() - .35f) * -12.8f,
                    Mth.sin(angle) * spread + 7.2f, Mth.cos(angle) * spread * 1.25f,
                    random.nextFloat() * Mth.TWO_PI, star ? 2.8f + random.nextFloat()*1.9f : 1f + random.nextFloat()*1.45f,
                    star, star ? 179 : 98 + random.nextInt(40), star ? 232 : 186 + random.nextInt(32));
        }
        return sparks;
    }

    private record BirthPose(Matrix4f bladeToWorld, Vec3 camera, float scale) {}
    private record Mote(int index, BirthPose pose, double start, double duration, boolean deepBlue) {}
    private static final ArrayDeque<Mote> motes = new ArrayDeque<>();
    private static final WeakHashMap<ItemStack, Double> lastEmission = new WeakHashMap<>();
    private static WeakReference<ClientLevel> world = new WeakReference<>(null);

    static void render(RenderOverrideEvent event, boolean broken, boolean deepBlue) {
        var mc = Minecraft.getInstance();
        if (shader == null || mc.level == null || event.getBuffer() == null || StarFantasyShaderCompat.isRenderingShaderShadowPass()) return;
        double now = mc.level.getGameTime() + (double) mc.getFrameTime();
        int stride = stride(mc.options.particles().get());
        if (DeniaRibbonModel.inWorldPass() && !StarFantasyTranslucentWorldRenderer.isRendering()) {
            if (mc.options.getCameraType().isFirstPerson() && mc.player != null
                    && mc.getCameraEntity() == mc.player && event.getStack() == mc.player.getMainHandItem()) {
                StarFantasyTranslucentWorldRenderer.defer(event.getPoseStack(), -150, 0, 0,
                        (pose, buffers) -> drawHand(pose, buffers, now, stride, broken, deepBlue));
            } else {
                syncLevel(mc.level);
                emit(event, now, stride, broken, deepBlue);
            }
        } else {
            drawHand(event.getPoseStack(), event.getBuffer(), now, stride, broken, deepBlue);
        }
    }

    private static int stride(ParticleStatus setting) {
        return setting == ParticleStatus.MINIMAL ? 4 : setting == ParticleStatus.DECREASED ? 2 : 1;
    }

    private static void syncLevel(ClientLevel level) {
        if (level == world.get()) return;
        world = new WeakReference<>(level);
        motes.clear();
        lastEmission.clear();
    }

    private static void emit(RenderOverrideEvent event, double now, int stride, boolean broken, boolean deepBlue) {
        Double previous = lastEmission.put(event.getStack(), now);
        if (previous != null && previous == now) return;
        double since = previous == null || previous > now ? now - 1 : Math.max(previous, now - 1);
        BirthPose birth = null;
        for (int i = 0; i < SPARKS.length; i += stride) {
            var s = SPARKS[i];
            if (broken && s.station > 73) continue;
            double period = 80.0 / s.cycles;
            double start = (Math.floor(now / period + s.phase) - s.phase) * period;
            if (start <= since) continue;
            if (birth == null) {
                var pose = event.getPoseStack();
                var transform = new Matrix4f(DeniaRibbonModel.viewToWorld(pose)).mul(pose.last().pose());
                float scale = transform.transformDirection(new Vector3f(1,0,0)).length();
                birth = new BirthPose(transform, Minecraft.getInstance().gameRenderer.getMainCamera().getPosition(), scale);
            }
            if (motes.size() >= 2048) motes.removeFirst();
            motes.addLast(new Mote(i, birth, start, period * s.duration, deepBlue));
        }
    }

    static void renderWorld(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        var mc = Minecraft.getInstance();
        syncLevel(mc.level);
        if (mc.level == null || motes.isEmpty() || StarFantasyShaderCompat.isRenderingShaderShadowPass()) return;
        double now = mc.level.getGameTime() + (double) event.getPartialTick();
        motes.removeIf(m -> now >= m.start + m.duration || now + 1 < m.start);
        if (motes.isEmpty()) return;
        var camera = event.getCamera().getPosition();
        int stride = stride(mc.options.particles().get());
        StarFantasyTranslucentWorldRenderer.defer(event.getPoseStack(), (pose, buffers) -> {
            var basis = basis(RenderSystem.getModelViewMatrix());
            if (basis == null) return;
            var point = new Vector3f();
            var out = buffers.getBuffer(GLOW);
            for (var m : motes) {
                if (m.index % stride != 0) continue;
                var s = SPARKS[m.index];
                float age = (float) ((now - m.start) / m.duration);
                if (age < 0 || age >= 1) continue;
                position(s, age, point);
                m.pose.bladeToWorld.transformPosition(point);
                Vec3 origin = m.pose.camera;
                point.add((float)(origin.x-camera.x), (float)(origin.y-camera.y), (float)(origin.z-camera.z));
                pose.last().pose().transformPosition(point);
                quad(out, point, basis, m.pose.scale, s, age, m.deepBlue);
            }
        });
    }

    private record Basis(Vector3f right, Vector3f up) {}
    private static Basis basis(Matrix4f view) {
        if (Math.abs(view.determinant()) < 1e-10f) return null;
        var inverse = new Matrix4f(view).invert();
        return new Basis(inverse.transformDirection(new Vector3f(1,0,0)), inverse.transformDirection(new Vector3f(0,1,0)));
    }

    private static void drawHand(PoseStack pose, MultiBufferSource buffers, double now, int stride, boolean broken, boolean deepBlue) {
        var matrix = pose.last().pose();
        var view = RenderSystem.getModelViewMatrix();
        var basis = basis(view);
        float scale = new Matrix4f(view).mul(matrix).transformDirection(new Vector3f(1,0,0)).length();
        if (basis == null || !(scale > 0)) return;
        var point = new Vector3f();
        var out = buffers.getBuffer(GLOW);
        for (int i = 0; i < SPARKS.length; i += stride) {
            var s = SPARKS[i];
            if (broken && s.station > 73) continue;
            double phase = now * s.cycles / 80.0 + s.phase;
            float age = (float)((phase - Math.floor(phase)) / s.duration);
            if (age >= 1) continue;
            position(s, age, point);
            matrix.transformPosition(point);
            quad(out, point, basis, scale, s, age, deepBlue);
        }
    }

    private static void position(Spark s, float age, Vector3f point) {
        point.set(-35 - s.station + age*(s.dx + 1.45f*Mth.sin(4*age+s.wobble)),
                s.y + age*(s.dy + 4.22f*age), age*s.dz);
    }

    private static void quad(VertexConsumer out, Vector3f point, Basis basis, float scale, Spark s, float age, boolean deepBlue) {
        float fade = Math.min(1, age*8) * Math.min(1, (1-age)*3.5f) * (.82f + .18f*Mth.sin(9*age+s.wobble));
        int alpha = (int)(255 * fade);
        float u = s.star ? 2 : 0, r = s.radius * scale;
        corner(out,point,basis.right,basis.up,-r,-r,s,deepBlue,alpha,u,0);
        corner(out,point,basis.right,basis.up,r,-r,s,deepBlue,alpha,u+1,0);
        corner(out,point,basis.right,basis.up,r,r,s,deepBlue,alpha,u+1,1);
        corner(out,point,basis.right,basis.up,-r,r,s,deepBlue,alpha,u,1);
    }

    private static void corner(VertexConsumer out, Vector3f p, Vector3f right, Vector3f up, float x, float y,
                               Spark s, boolean deepBlue, int alpha, float u, float v) {
        out.vertex(p.x + right.x*x + up.x*y, p.y + right.y*x + up.y*y, p.z + right.z*x + up.z*y)
                .color(deepBlue ? 38 : 255, deepBlue ? (s.star ? 108 : 65) : s.green, deepBlue ? 239 : s.blue, alpha).uv(u,v).endVertex();
    }
}
