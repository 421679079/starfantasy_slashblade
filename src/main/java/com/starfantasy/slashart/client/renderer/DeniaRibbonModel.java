package com.starfantasy.slashart.client.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.starfantasy.library.vfx.client.StarFantasyShaderCompat;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.util.Map;
import mods.flammpfeil.slashblade.client.renderer.model.obj.Face;
import mods.flammpfeil.slashblade.client.renderer.model.obj.GroupObject;
import mods.flammpfeil.slashblade.client.renderer.model.obj.Vertex;
import java.util.WeakHashMap;
import mods.flammpfeil.slashblade.client.renderer.model.obj.WavefrontObject;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

final class DeniaRibbonModel extends WavefrontObject {
    private static final Map<ItemStack, DeniaRibbonModel> MODELS = new WeakHashMap<>();
    private static WeakReference<ClientLevel> levelRef = new WeakReference<>(null);
    private static CameraType cameraType;

    private static final Vector3f PENDANT_DOWN = new Vector3f(0.0122964F, -0.9768429F, 0.2136044F);
    private static final Vector3f[] LONG = {
            new Vector3f(60.172507F, 13.405294F, -2.105008F),
            new Vector3f(54.325176F, 5.249087F, -0.834918F),
            new Vector3f(54.335598F, -6.298405F, 2.101509F),
            new Vector3f(58.380339F, -20.856246F, 7.210341F)};
    private static final Vector3f[] SHORT = {
            new Vector3f(60.16549F, 13.63717F, 0.69442F),
            new Vector3f(53.41257F, 15.72069F, 1.84579F),
            new Vector3f(42.33494F, 22.05098F, 2.00382F)};

    private static final float BOW_ROOT_SPLAY = 0.62F;

    private static PoseStack worldStack;
    private static final Matrix4f cameraToWorld = new Matrix4f();

    static void worldPass(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY
                && !StarFantasyShaderCompat.isRenderingShaderShadowPass()) {
            worldStack = event.getPoseStack();
            cameraToWorld.set(worldStack.last().pose()).invert();
        } else if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL) {
            worldStack = null;
        }
    }

    static boolean inWorldPass() {
        return worldStack != null;
    }

    static Matrix4f viewToWorld(PoseStack pose) {
        if (pose == worldStack) return cameraToWorld;
        return new Matrix4f().rotation(Minecraft.getInstance().gameRenderer.getMainCamera().rotation())
                .rotateY(Mth.PI).mul(RenderSystem.getModelViewMatrix());
    }

    private static final Vector3f[] EX_CHAIN = {
            new Vector3f(-36.611111F, 1.483367F, 7.177778F),
            new Vector3f(-42.927900F, -1.291193F, 11.915369F),
            new Vector3f(-45.829951F, -9.018450F, 14.091908F),
            new Vector3f(-46.371473F, -17.635505F, 14.498049F),
            new Vector3f(-46.548081F, -26.158074F, 14.630505F),
            new Vector3f(-46.548081F, -34.854194F, 14.630505F),
            new Vector3f(-46.548081F, -43.500758F, 14.630505F),
            new Vector3f(-46.681414F, -84.072980F, 14.741616F)};
    private final Joint[] exChain;
    private final WavefrontObject source;
    private final Joint[] longSilk = joints("trailing_silk", LONG);
    private final Joint[] shortSilk = joints("folded_silk", SHORT);

    private final Joint[] sayaPink = sayaJoints("saya_pink", new Vector3f[] {
            new Vector3f(-81.000000F, 6.373667F, 3.868333F),
            new Vector3f(-71.970000F, 12.809333F, 4.388889F),
            new Vector3f(-62.940000F, 15.310852F, 4.524444F),
            new Vector3f(-51.330000F, 13.890815F, 4.596556F)});
    private final Joint[] sayaBlue = sayaJoints("saya_blue", new Vector3f[] {
            new Vector3f(-81.645000F, 7.018556F, 3.978333F),
            new Vector3f(-74.550000F, 15.396222F, 4.687222F),
            new Vector3f(-64.875000F, 17.914407F, 5.023889F)});

    private DeniaRibbonModel(WavefrontObject model, boolean ex) {
        super("denia_ribbons", InputStream.nullInputStream());
        source = model;
        exChain = ex ? sayaJoints("chain", EX_CHAIN) : null;
        if (!ex) {
            bindPanels(sayaPink);
            bindPanels(sayaBlue);
        }
    }

    private void bindPanels(Joint[] joints) {
        for (Joint joint : joints) {
            for (GroupObject group : source.groupObjects) {
                if (group.name.equals(joint.name)) {
                    joint.panel = new Panel(group);
                    break;
                }
            }
        }
    }

    static WavefrontObject forStack(ItemStack stack, WavefrontObject model, boolean ex) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || stack.isEmpty()) return model;
        var view = mc.options.getCameraType();
        if (levelRef.get() != mc.level || cameraType != view) {
            MODELS.clear();
            levelRef = new WeakReference<>(mc.level);
            cameraType = view;
        }
        var cached = MODELS.get(stack);
        if (cached == null || cached.source != model) {
            cached = new DeniaRibbonModel(model, ex);
            MODELS.put(stack, cached);
        }
        return cached;
    }

    private static Joint[] joints(String name, Vector3f[] pivots) {
        var joints = new Joint[pivots.length - 1];
        for (int i = 0; i < joints.length; i++) {
            String group = i == 0 ? name : name + "_" + (i + 1);
            joints[i] = new Joint(group, pivots[i], pivots[i + 1]);
        }
        return joints;
    }

    private static Joint[] sayaJoints(String name, Vector3f[] pivots) {
        Joint[] result = new Joint[pivots.length - 1];
        for (int i = 0; i < result.length; i++) {
            result[i] = new Joint(name + "_" + (i + 1), pivots[i], pivots[i + 1]);
        }
        return result;
    }

    @Override
    public void tessellateOnly(VertexConsumer vertices, PoseStack pose, int light, int color, String... targets) {
        for (String target : targets) {
            switch (target) {
                case "blade", "blade_damaged", "handle", "sheath" -> {
                    if (exChain != null) {
                        drawEx(target, vertices, pose, light, color);
                        continue;
                    }
                    boolean sheath = target.equals("sheath");
                    if (sheath) {
                        source.tessellatePart(vertices, pose, light, color, "rigid_sheath");
                    } else {
                        source.tessellatePart(vertices, pose, light, color, "rigid_grip");
                        if (!target.equals("handle")) {
                            source.tessellatePart(vertices, pose, light, color,
                                    target.equals("blade") ? "steel_full" : "steel_broken");
                        }
                    }
                    var mc = Minecraft.getInstance();
                    var camera = mc.gameRenderer.getMainCamera();
                    var viewToWorld = viewToWorld(pose);
                    double tick = mc.level.getGameTime() + (double)mc.getFrameTime();
                    boolean advance = !StarFantasyShaderCompat.isRenderingShaderShadowPass();
                    if (sheath) {
                        drawSaya(sayaPink, BOW_ROOT_SPLAY, vertices, pose, light, color, viewToWorld, camera.getPosition(), tick, advance);
                        drawSaya(sayaBlue, -BOW_ROOT_SPLAY, vertices, pose, light, color, viewToWorld, camera.getPosition(), tick, advance);
                        continue;
                    }
                    drawChain(longSilk, vertices, pose, light, color, viewToWorld, camera.getPosition(), tick, advance);
                    drawChain(shortSilk, vertices, pose, light, color, viewToWorld, camera.getPosition(), tick, advance);
                }
                case "handle_luminous", "blade_luminous", "blade_damaged_luminous" -> {
                    if (exChain != null) drawExLights(vertices, pose, LightTexture.FULL_BRIGHT, color);
                    else source.tessellatePart(vertices, pose, light, color, target);
                }
                case "sheath_luminous" -> drawProcession(vertices, pose, light, color, Minecraft.getInstance().level.getGameTime());
                default -> source.tessellatePart(vertices, pose, light, color, target);
            }
        }
    }

    private void drawProcession(VertexConsumer vertices, PoseStack pose, int light, int color, long tick) {
        int frame = (int) (tick & 63L);
        var uv = Face.uvOperator;
        try {
            Face.setUvOperator(uv.x, uv.y, uv.z + (frame % 8) * (100F / 2048F),
                    uv.w + (frame / 8) * (36F / 2560F));
            source.tessellatePart(vertices, pose, light, color, "procession");
        } finally {
            Face.uvOperator = uv;
        }
    }

    private void drawEx(String target, VertexConsumer vertices, PoseStack pose, int light, int color) {
        var mc = Minecraft.getInstance();
        long tick = mc.level.getGameTime();
        double time = tick + (double) mc.getFrameTime();
        if (target.equals("sheath")) {
            source.tessellatePart(vertices, pose, light, color, "rigid_sheath");
            drawProcession(vertices, pose, light, color, tick);
            drawChain(exChain, vertices, pose, light, color, viewToWorld(pose),
                    mc.gameRenderer.getMainCamera().getPosition(), time, !StarFantasyShaderCompat.isRenderingShaderShadowPass());
            return;
        }
        source.tessellatePart(vertices, pose, light, color, "rigid_grip");
        if (!target.equals("handle")) {
            source.tessellatePart(vertices, pose, light, color, target.equals("blade") ? "steel_full" : "steel_broken");
        }
        drawExLights(vertices, pose, light, color);
    }

    private void drawExLights(VertexConsumer vertices, PoseStack pose, int light, int color) {
        var mc = Minecraft.getInstance();
        double time = mc.level.getGameTime() % 120 + (double) mc.getFrameTime();
        pose.pushPose();
        try {
            pose.translate(47.555556, 3.216667, 0);
            pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees((float) (-3 * time)));
            pose.translate(-47.555556, -3.216667, 0);
            source.tessellatePart(vertices, pose, light, color, "oil_swirl");
        } finally {
            pose.popPose();
        }
        source.tessellatePart(vertices, pose, light, color, "painted_stars");
        source.tessellatePart(vertices, pose, light, color, "light_trim");
    }

    private void drawSaya(Joint[] chain, float rootSplay, VertexConsumer vertices, PoseStack pose, int light, int color,
                          Matrix4f viewToWorld, Vec3 camera, double tick, boolean advance) {
        Matrix4f toWorld = new Matrix4f(viewToWorld).mul(pose.last().pose());
        Vector3f head = new Vector3f(chain[0].pivot);
        Quaternionf preceding = null;
        for (Joint joint : chain) {
            Vector3f translation = new Vector3f(head).sub(joint.pivot);
            if (advance && tick != joint.lastTick) {
                joint.update(new Matrix4f(toWorld).translate(translation), camera, tick, joint == chain[0] ? rootSplay : 0, null);
            }
            Vector3f end = joint.rotation.transform(new Vector3f(joint.link)).add(head);
            if (joint.panel != null) {
                joint.panel.draw(vertices, pose, light, color, joint, head, end,
                        preceding == null ? joint.rotation : preceding);
            }
            head = end;
            preceding = joint.rotation;
        }
    }

    private static final class Panel {
        final GroupObject rest;
        final GroupObject bent;
        final Vector3f point = new Vector3f();

        Panel(GroupObject rest) {
            this.rest = rest;
            bent = new GroupObject(rest.name, rest.glDrawingMode);
            for (Face original : rest.faces) {
                Face face = new Face();
                face.textureCoordinates = original.textureCoordinates;
                face.texUSign = original.texUSign;
                face.texVSign = original.texVSign;
                face.vertices = new Vertex[original.vertices.length];
                for (int i = 0; i < face.vertices.length; i++) face.vertices[i] = new Vertex(0, 0, 0);
                bent.faces.add(face);
            }
        }

        void draw(VertexConsumer vertices, PoseStack pose, int light, int color, Joint joint,
                  Vector3f head, Vector3f end, Quaternionf headRotation) {
            for (int f = 0; f < rest.faces.size(); f++) {
                Face original = rest.faces.get(f), face = bent.faces.get(f);
                for (int i = 0; i < original.vertices.length; i++) {
                    Vertex v = original.vertices[i], dst = face.vertices[i];
                    point.set(v.x, v.y, v.z).sub(joint.pivot);
                    if (Math.abs(point.x) < Math.abs(point.x - joint.link.x)) {
                        headRotation.transform(point).add(head);
                    } else {
                        joint.rotation.transform(point.sub(joint.link)).add(end);
                    }
                    dst.x = point.x;
                    dst.y = point.y;
                    dst.z = point.z;
                }
                face.faceNormal = face.calculateFaceNormal();
            }
            bent.render(vertices, pose, light, color);
        }
    }

    private static final Vector3f GUIDE_HEADING = new Vector3f(-.8F, 0, .6F);
    private static final Quaternionf GUIDE_FRAME = new Quaternionf().lookAlong(GUIDE_HEADING, new Vector3f(0, 1, 0));

    private void drawExGuide(VertexConsumer vertices, PoseStack pose, int light, int color, Matrix4f toWorld) {
        var rotation = new Quaternionf();
        if (Math.abs(toWorld.determinant()) > 1e-12F) {
            var up = new Matrix4f(toWorld).invert().transformDirection(new Vector3f(0, 1, 0)).normalize();
            var heading = new Vector3f(GUIDE_HEADING).fma(-up.dot(GUIDE_HEADING), up);
            if (heading.lengthSquared() < 1e-5F) heading.set(0, 0, 1).fma(-up.z, up);
            rotation.lookAlong(heading.normalize(), up).conjugate().mul(GUIDE_FRAME);
        }
        var root = EX_CHAIN[0];
        pose.pushPose();
        try {
            pose.translate(root.x, root.y, root.z);
            pose.mulPose(rotation);
            pose.translate(-root.x, -root.y, -root.z);
            source.tessellatePart(vertices, pose, light, color, exChain[0].name);
            source.tessellatePart(vertices, pose, light, color, exChain[1].name);
        } finally {
            pose.popPose();
        }
        var rest = new Vector3f(EX_CHAIN[2]).sub(root);
        var shift = rotation.transform(new Vector3f(rest)).sub(rest);
        pose.translate(shift.x, shift.y, shift.z);
    }

    private void drawChain(Joint[] chain, VertexConsumer vertices, PoseStack pose, int light, int color,
                           Matrix4f viewToWorld, Vec3 camera, double tick, boolean advance) {
        pose.pushPose();
        try {
            Vec3 outward = null;
            if (chain == exChain) {
                var toWorld = new Matrix4f(viewToWorld).mul(pose.last().pose());
                var normal = toWorld.transformDirection(new Vector3f(0, 0, 1));
                drawExGuide(vertices, pose, light, color, toWorld);
                outward = new Vec3(normal.x, 0, normal.z).normalize();
            }
            for (int i = chain == exChain ? 2 : 0; i < chain.length; i++) {
                Joint joint = chain[i];
                if (advance && tick != joint.lastTick) {
                    joint.update(new Matrix4f(viewToWorld).mul(pose.last().pose()), camera, tick, 0, outward);
                }
                var p = joint.pivot;
                pose.translate(p.x, p.y, p.z);
                pose.mulPose(joint.rotation);
                pose.translate(-p.x, -p.y, -p.z);
                source.tessellatePart(vertices, pose, light, color, joint.name);
            }
            if (chain == longSilk) {
                var matrix = new Matrix4f(viewToWorld).mul(pose.last().pose());
                var anchor = LONG[LONG.length - 1];
                if (Math.abs(matrix.determinant()) > 1e-12F) {
                    var down = matrix.invert().transformDirection(new Vector3f(0, -1, 0)).normalize();
                    pose.translate(anchor.x, anchor.y, anchor.z);
                    pose.mulPose(new Quaternionf().rotationTo(PENDANT_DOWN, down));
                    pose.translate(-anchor.x, -anchor.y, -anchor.z);
                }
                source.tessellatePart(vertices, pose, light, color, "pendant");
            }
        } finally {
            pose.popPose();
        }
    }

    private static final class Joint {
        final String name;
        final Vector3f pivot, link;
        Panel panel;
        final Quaternionf rotation = new Quaternionf();
        double lastTick = Double.NaN;
        Vec3 lastAnchor;
        Vec3 offset = Vec3.ZERO, velocity = Vec3.ZERO;

        Joint(String name, Vector3f pivot, Vector3f tip) {
            this.name = name;
            this.pivot = pivot;
            this.link = new Vector3f(tip).sub(pivot);
        }

        void update(Matrix4f toWorld, Vec3 camera, double tick, float splay, Vec3 outward) {
            if (Math.abs(toWorld.determinant()) < 1e-12F) return;
            Vec3 anchor = camera.add(new Vec3(toWorld.transformPosition(pivot, new Vector3f())));
            Vec3 rest = new Vec3(toWorld.transformDirection(link, new Vector3f()));
            double length = rest.length();
            if (length < 1e-6) return;
            Vec3 equilibrium = new Vec3(0, -length, 0);
            if (splay != 0) {
                var alongSheath = toWorld.transformDirection(new Vector3f(1, 0, 0)).normalize();
                equilibrium = new Vec3(splay * alongSheath.x, -1, splay * alongSheath.z).normalize().scale(length);
            }
            double elapsed = tick - lastTick;
            if (lastAnchor == null || elapsed <= 0 || elapsed > 4 || lastAnchor.distanceToSqr(anchor) > 9) {
                offset = equilibrium;
                velocity = Vec3.ZERO;
            } else {
                int steps = (int)Math.ceil(elapsed * 4);
                double dt = elapsed / steps;
                Vec3 shift = lastAnchor.subtract(anchor).scale(1.0 / steps);
                for (int i = 0; i < steps; i++) {
                    offset = offset.add(shift);
                    velocity = velocity.add(equilibrium.subtract(offset).scale(.42 * dt)).scale(Math.exp(-.62 * dt));
                    Vec3 next = offset.add(velocity.scale(dt));
                    Vec3 normal = next.lengthSqr() < 1e-12 ? equilibrium.normalize() : next.normalize();
                    if (outward != null) {
                        double inward = Math.min(0, normal.dot(outward));
                        normal = normal.subtract(outward.scale(inward));
                        double horizontal = Math.sqrt(normal.horizontalDistanceSqr());
                        double limit = Math.sin(Math.toRadians(30));
                        double scale = horizontal > limit ? limit / horizontal : 1;
                        double x = normal.x * scale, z = normal.z * scale;
                        normal = new Vec3(x, -Math.sqrt(Math.max(0, 1 - x*x - z*z)), z);
                    }
                    offset = normal.scale(length);
                    velocity = velocity.subtract(normal.scale(velocity.dot(normal)));
                }
            }
            lastAnchor = anchor;
            lastTick = tick;
            var local = toWorld.invert().transformDirection(offset.toVector3f()).normalize();
            var axis = new Vector3f(link).normalize();
            rotation.rotationTo(axis, local);
        }
    }
}
