package org.kill.wpr.client.blocks;

import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.render.*;
import net.minecraft.client.render.block.entity.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.*;
import org.joml.Matrix4f;
import org.kill.wpr.blocks.PlainsGlassBlockEntity;

// Draws one quad on each visible face of the block.
// The shader (plainsglass.fsh) paints a fake superflat plains on those quads,
// using the camera position, so neighbouring blocks line up into one scene.
public class PlainsGlassRenderer implements BlockEntityRenderer<PlainsGlassBlockEntity> {
    public static ShaderProgram SHADER;
    static double groundY = Double.NaN; // virtual plains floor height

    public static void registerShader() {
        CoreShaderRegistrationCallback.EVENT.register(ctx ->
            ctx.register(Identifier.of("wpr", "plainsglass"), VertexFormats.POSITION,
                program -> SHADER = program));
    }

    public void render(PlainsGlassBlockEntity be, float tick, MatrixStack ms,
                       VertexConsumerProvider vcp, int light, int overlay) {
        if (SHADER == null) return;
        Vec3d cam = MinecraftClient.getInstance().gameRenderer.getCamera().getPos();
        BlockPos bp = be.getPos();

        // floor stays put while jumping, catches up smoothly when you move far --- scrapped for now
        /*double target = Math.floor(cam.y - 1.62);
        if (Double.isNaN(groundY)) groundY = target;
        if (Math.abs(target - groundY) > 1.5) groundY += (target - groundY) * 0.2;*/
        groundY = 82;

        var camU=SHADER.getUniform("CamPos"); if(camU!=null) camU.set((float) cam.x, (float) cam.y, (float) cam.z);
        var gU=SHADER.getUniform("GroundY"); if(gU!=null) gU.set((float) groundY);

        RenderLayer layer = RenderLayer.of("plainsglass", VertexFormats.POSITION,
            VertexFormat.DrawMode.QUADS, 256, false, false,
            RenderLayer.MultiPhaseParameters.builder()
                .program(new RenderPhase.ShaderProgram(() -> SHADER))
                .texture(new RenderPhase.Texture(
                    Identifier.ofVanilla("textures/block/grass_block_top.png"), false, false))
                .build(false));
        VertexConsumer vc = vcp.getBuffer(layer);

        for (Direction dir : Direction.values()) {
            Vec3d n = Vec3d.of(dir.getVector());               // face normal
            Vec3d faceCenter = Vec3d.ofCenter(bp).add(n.multiply(0.5));
            if (cam.subtract(faceCenter).dotProduct(n) <= 0) continue; // facing away
            if (be.getWorld() != null && be.getWorld().getBlockState(bp.offset(dir)).isOpaqueFullCube(be.getWorld(), bp.offset(dir))) continue; // hidden by wall

            // two axes spanning the face
            Vec3d u = Math.abs(n.y) > 0.5 ? new Vec3d(1, 0, 0)
                                          : new Vec3d(0, 1, 0).crossProduct(n).normalize();
            Vec3d v = n.crossProduct(u);

            // quad corners, in world space relative to camera (shader adds CamPos back)
            for (double[] o : new double[][]{{-0.5,-0.5},{0.5,-0.5},{0.5,0.5},{-0.5,0.5}}) {
                Vec3d q = new Vec3d(0.5, 0.5, 0.5).add(n.multiply(0.49))
                        .add(u.multiply(o[0])).add(v.multiply(o[1]))
                        .add(Vec3d.of(bp)).subtract(cam);
                vc.vertex(new Matrix4f(), (float) q.x, (float) q.y, (float) q.z);
            }
        }
    }
}
