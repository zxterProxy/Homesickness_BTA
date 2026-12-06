package ru.ariamis.homesickness.client;

import com.google.gson.Gson;
import net.minecraft.client.render.renderer.BlendFactor;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.State;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.client.render.tileentity.TileEntityRenderer;
import org.joml.Matrix4f;
import ru.ariamis.homesickness.PortalTile;
import ru.ariamis.homesickness.RitualTile;
import ru.ariamis.homesickness.StatueBlock;
import ru.ariamis.homesickness.StatueTile;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public final class PortalRenderer extends TileEntityRenderer<PortalTile> {
    private static final int CLOSING_TICKS = 14;
    private static final String ASSETS = "/assets/homesickness/";
    private static final float[][][] STATUE = load("statue");
    private static final float[][][] CIRCLE = load("magic_circle");
    private static final float[][][] PORTAL = load("portal");
    private static final int[] COLORS = {0x2d076a, 0x3b0782, 0x5807b0, 0x7707db, 0x9407f8};

    private static float[][][] load(String model) {
        var stream = PortalRenderer.class.getResourceAsStream(ASSETS + "models/" + model + ".json");
        if (stream == null) throw new IllegalStateException("Missing Homesickness model " + model);
        try (var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            return new Gson().fromJson(reader, float[][][].class);
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Cannot load Homesickness model " + model, e);
        }
    }

    @Override
    public void doRender(TessellatorGeneral t, PortalTile tile, double x, double y, double z, float partial) {
        boolean cull = GLRenderer.isStateEnabled(State.CULL_FACE);
        boolean blend = GLRenderer.isStateEnabled(State.BLEND);
        float alpha = GLRenderer.getAlphaTest();
        var source = GLRenderer.getBlendSFactor();
        var destination = GLRenderer.getBlendDFactor();
        GLRenderer.disableState(State.CULL_FACE);
        GLRenderer.enableState(State.BLEND);
        GLRenderer.setBlendFunc(BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA);
        GLRenderer.setAlphaTest(.05f);
        try {
            draw(t, tile, x, y, z, partial);
        } finally {
            GLRenderer.setAlphaTest(alpha);
            GLRenderer.setBlendFunc(source, destination);
            if (cull) GLRenderer.enableState(State.CULL_FACE);
            if (!blend) GLRenderer.disableState(State.BLEND);
        }
    }

    private void draw(TessellatorGeneral t, PortalTile tile, double x, double y, double z, float partial) {
        double now = tile.openedAt < 0 ? 0 : tile.renderTick(partial);
        float closingScale = tile.closesAt < 0 ? 1f
            : (float) Math.max(0, Math.min(1, (tile.closesAt - now) / CLOSING_TICKS));
        if (tile instanceof StatueTile) {
            bindTexture(ASSETS + "textures/model/statue.png");
            Matrix4f transform = statueTransform(tile.getBlockMeta());
            for (float[][] element : STATUE) {
                mesh(t, element, transform, x, y, z, 0xffffff, 1f, false);
            }
        } else if (tile instanceof RitualTile && closingScale > 0) {
            bindTexture(ASSETS + "textures/model/magic_circle.png");
            Matrix4f circleScale = new Matrix4f().scale(closingScale, 1, closingScale);
            mesh(t, CIRCLE[0], circleScale, x + 1, y + .02, z + 1, 0xffffff, 1f, true);
        }

        if (tile.openedAt < 0 || closingScale <= 0) return;
        double cx = x + tile.centerX() - tile.tilePos.x();
        double cy = y + tile.centerY() - tile.tilePos.y();
        double cz = z + tile.centerZ() - tile.tilePos.z();
        double age = now - tile.openedAt;
        if (age < 0) {
            spiral(t, cx, cy, cz, 1 + age / PortalTile.OPENING_TICKS);
            if (age < -12) return;
        }

        float scale = (float) Math.min(1, Math.max(.01, (age + 12) / 18));
        scale *= closingScale;
        float yaw = (float) Math.toRadians(-renderDispatcher.viewLerpYaw);
        bindTexture(ASSETS + "textures/model/portal.png");
        boolean depthMask = GLRenderer.getDepthMask();
        // Drawn portal texels must occlude tile entities rendered afterwards.
        GLRenderer.setDepthMask(true);
        try {
            /* The camera looks toward positive local Z. Draw the farther layer first. */
            for (int i = 0; i < PORTAL.length; i++) {
                var transform = new Matrix4f().translate(0, 23f / 16, 0).rotateY(yaw)
                    .rotateZ((float) (age * (i == 0 ? .026 : -.018)))
                    .scale(scale).translate(0, -23f / 16, 0);
                mesh(t, PORTAL[i], transform, cx, cy, cz, 0xffffff, Math.min(1, scale * 1.5f), true);
            }
        } finally {
            GLRenderer.setDepthMask(depthMask);
        }
    }

    private static Matrix4f statueTransform(int data) {
        return new Matrix4f().translate(.5f, .5f, .5f)
            .mul(StatueBlock.rotation(data)).translate(0, -.5f, 0);
    }

    private void spiral(TessellatorGeneral t, double x, double y, double z, double progress) {
        if (progress <= 0) return;
        bindTexture(ASSETS + "textures/model/spark.png");
        float yaw = (float) Math.toRadians(-renderDispatcher.viewLerpYaw);
        var quad = SPARK;
        for (int i = 0; i < 32; i++) {
            double age = i * .012;
            double p = progress - age;
            if (p <= 0 || p >= 1) continue;
            double angle = p * Math.PI * 5 + (i % 2) * Math.PI;
            double radius = .2 + .8 * (1 - p);
            float size = (float) (.035 + .055 * Math.sin(p * Math.PI));
            Matrix4f transform = new Matrix4f().rotateY(yaw).scale(size);
            mesh(t, quad, transform, x + Math.cos(angle) * radius, y + .06 + p * 1.7,
                z + Math.sin(angle) * radius, COLORS[i % COLORS.length], (float) (1 - age), true);
        }
    }

    private static final float[][] SPARK = {
        {-1, -1, 0, 0, 1}, {1, -1, 0, 1, 1}, {1, 1, 0, 1, 0}, {-1, 1, 0, 0, 0}
    };

    private static void mesh(TessellatorGeneral t, float[][] vertices, Matrix4f transform,
                             double x, double y, double z, int rgb, float alpha, boolean fullbright) {
        t.startDrawingQuads();
        if (fullbright) t.setLightmapCoord2i(15, 15);
        t.setColor4i(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, (int) (255 * alpha));
        var point = new org.joml.Vector3f();
        for (float[] v : vertices) {
            transform.transformPosition(point.set(v[0], v[1], v[2]));
            t.addVertexWithUV(x + point.x, y + point.y, z + point.z, v[3], v[4]);
        }
        t.draw();
    }
}

