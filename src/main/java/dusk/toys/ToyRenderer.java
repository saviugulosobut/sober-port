package dusk.toys;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.MatrixStack.Entry;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.joml.Quaternionf;

public final class ToyRenderer implements Toys.Mesh {
   private static final Identifier WHITE = Identifier.of("sobercord", "textures/toys/white.png");
   private final MatrixStack poses = new MatrixStack();
   private final VertexConsumer out;
   private final int light;
   private final boolean lobby;
   private static final int[][] FACES = new int[][]{
      {1, 3, 7, 5, 1, 0, 0}, {4, 6, 2, 0, -1, 0, 0}, {2, 6, 7, 3, 0, 1, 0}, {4, 0, 1, 5, 0, -1, 0}, {4, 5, 7, 6, 0, 0, 1}, {1, 0, 2, 3, 0, 0, -1}
   };

   /** O que o desenho precisa saber do boneco, no jogo ou na previa. */
   private record Pose(int toy, float jump, float time, float walk, float phase, float bodyYaw, boolean swimming, boolean sneaking, int light) {
   }

   public static void preview(DrawContext g, int x, int y, int w, int h, int toy, float angle, int mode) {
      dev.sober.compat.Matriz2D mat = dev.sober.compat.Matriz2D.of(g);
      int left = Math.round(mat.m00() * x + mat.m20());
      int top = Math.round(mat.m11() * y + mat.m21());
      int width = Math.round(mat.m00() * w);
      int height = Math.round(mat.m11() * h);
      if (width >= 3 && height >= 3) {
         float t = (float)(System.nanoTime() % 3600000000000L) * 1.0E-9F;
         float jump = mode == 2 ? Math.max(0.0F, (float)Math.sin(t * 4.2F)) : 0.0F;
         Pose pose = new Pose(toy, jump, t, mode == 1 ? 0.86F : 0.0F, t * 10.0F * 0.6662F, 180.0F + angle, false, false, 15728880);
         float scale = Wardrobe.sizes[toy] * 0.01F;
         // em unidades locais: a matriz do DrawContext ja aplica a escala da tela
         float zoom = Math.min(w * 0.225F, h * (0.398F - 0.107F * scale))
            * (toy == 1 ? 0.81F : (toy == 2 ? 0.9F : (toy == 5 ? 0.93F : (toy >= 6 ? 0.8F : 1.0F))));
         float radius = Math.min(w * 0.218F, h * 0.5F) / zoom;
         Quaternionf tilt = new Quaternionf().rotateX(-0.17F);
         MatrixStack stack = g.getMatrices();
         g.enableScissor(left, top, left + width, top + height);
         stack.push();
         stack.translate(x + w * 0.5F, y + h * 0.5F, 50.0F);
         stack.scale(zoom, zoom, -zoom);
         stack.translate(0.0F, h * 0.276F / zoom, 0.0F);
         stack.multiply(new Quaternionf().rotateZ((float) Math.PI).mul(tilt));
         DiffuseLighting.method_34742();
         body(stack, g.getVertexConsumers(), pose, radius);
         g.draw();
         stack.pop();
         DiffuseLighting.enableGuiDepthLighting();
         g.disableScissor();
      }
   }

   public static boolean submit(AbstractClientPlayerEntity a, float delta, MatrixStack stack, VertexConsumerProvider buffers, int light) {
      ClientPlayerEntity player = MinecraftClient.getInstance().player;
      if (player == null || a != player || player.isInvisible() || player.isSpectator() || player.isSleeping() || Wardrobe.worn < 0) {
         return false;
      }

      float jump = !player.isOnGround() && !player.isTouchingWater() && !player.hasVehicle()
         ? Math.min(1.0F, 0.55F + (float)Math.abs(player.getVelocity().y))
         : 0.0F;
      Pose pose = new Pose(
         Wardrobe.worn,
         jump,
         (player.age + delta) * 0.05F,
         Math.min(1.0F, player.limbAnimator.getSpeed(delta)),
         player.limbAnimator.getPos(delta) * 0.6662F,
         MathHelper.lerpAngleDegrees(delta, player.prevBodyYaw, player.bodyYaw),
         player.isInSwimmingPose(),
         player.isInSneakingPose(),
         light
      );
      body(stack, buffers, pose, -1.0F);
      return true;
   }

   /** radius maior que zero significa previa, com o palco em volta. */
   private static void body(MatrixStack stack, VertexConsumerProvider buffers, Pose a, float radius) {
      boolean preview = radius > 0.0F;
      int toy = a.toy();
      float size = Wardrobe.sizes[toy] * 0.01F;
      float unit = size / 18.0F;
      stack.push();
      if (preview) {
         stack.push();
         stack.scale(radius, 1.0F, radius);
         Stage.draw(stack.peek(), buffers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE)), Wardrobe.colors[toy], a.jump(), a.time(), size / radius);
         Stage.glow(stack.peek(), buffers.getBuffer(RenderLayer.getEntityTranslucentEmissive(WHITE)), a.time());
         stack.pop();
         stack.translate(0.0F, a.jump() * 0.28F, 0.0F);
      }

      stack.multiply(new Quaternionf().rotateY((float)Math.toRadians(-a.bodyYaw())));
      if (a.swimming()) {
         stack.translate(0.0F, 0.42F, -0.78F * size);
         stack.multiply(new Quaternionf().rotateX(1.45F));
      }

      if (a.sneaking()) {
         stack.translate(0.0F, 0.125F, 0.0F);
      }

      stack.scale(unit, a.sneaking() ? unit * 0.81F : unit, unit);
      VertexConsumer out = buffers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE));
      Toys.draw(new ToyRenderer(stack.peek(), out, a.light(), preview), toy, a.time(), a.phase(), a.walk(), a.jump());
      stack.pop();
   }

   private ToyRenderer(Entry root, VertexConsumer out, int light, boolean lobby) {
      this.lobby = lobby;
      this.out = out;
      this.light = light;
      this.poses.peek().getPositionMatrix().set(root.getPositionMatrix());
      this.poses.peek().getNormalMatrix().set(root.getNormalMatrix());
   }

   @Override
   public void pivot(float x, float y, float z, float pitch, float yaw, float roll) {
      this.poses.push();
      this.poses.translate(x, y, z);
      this.poses.multiply(new Quaternionf().rotationYXZ(yaw, pitch, roll));
   }

   @Override
   public void end() {
      this.poses.pop();
   }

   @Override
   public void box(float x, float y, float z, float w, float h, float d, int rgb) {
      if (this.lobby && y < -4.0F && x == 0.0F && z >= 1.0F) {
         float k = y < -7.0F ? 0.7F : 0.33F;
         rgb = (int)((rgb >> 16) * (1.0F - k) + 64.0F * k) << 16
            | (int)((rgb >> 8 & 0xFF) * (1.0F - k) + 246.0F * k) << 8
            | (int)((rgb & 0xFF) * (1.0F - k) + 255.0F * k);
      }

      Entry pose = this.poses.peek();

      for (int[] face : FACES) {
         for (int i = 0; i < 4; i++) {
            int n = face[i];
            this.out
               .vertex(pose, x + ((n & 1) == 0 ? -w : w) * 0.5F, y + ((n & 2) == 0 ? -h : h) * 0.5F, z + ((n & 4) == 0 ? -d : d) * 0.5F)
               .color(0xFF000000 | rgb)
               .texture(0.5F, 0.5F)
               .overlay(OverlayTexture.DEFAULT_UV)
               .light(this.light)
               .normal(pose, face[4], face[5], face[6]);
         }
      }
   }
}
