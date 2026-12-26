package dusk.toys;

import net.minecraft.class_10055;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.MatrixStack.Entry;
import net.minecraft.entity.EntityType;
import net.minecraft.util.Identifier;
import org.joml.Matrix3x2fStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class ToyRenderer implements Toys.Mesh {
   private static final Identifier WHITE = Identifier.of("sobercord", "textures/toys/white.png");
   private final MatrixStack poses = new MatrixStack();
   private final VertexConsumer out;
   private final int light;
   private final boolean lobby;
   private static final int[][] FACES = new int[][]{
      {1, 3, 7, 5, 1, 0, 0}, {4, 6, 2, 0, -1, 0, 0}, {2, 6, 7, 3, 0, 1, 0}, {4, 0, 1, 5, 0, -1, 0}, {4, 5, 7, 6, 0, 0, 1}, {1, 0, 2, 3, 0, 0, -1}
   };

   public static void preview(DrawContext g, int x, int y, int w, int h, int toy, float angle, int mode) {
      Matrix3x2fStack mat = g.method_51448();
      int left = Math.round(mat.m00() * x + mat.m20());
      int top = Math.round(mat.m11() * y + mat.m21());
      int width = Math.round(mat.m00() * w);
      int height = Math.round(mat.m11() * h);
      if (width >= 3 && height >= 3) {
         ToyRenderer.Preview a = new ToyRenderer.Preview();
         a.field_58171 = EntityType.PLAYER;
         a.field_53520 = DefaultSkinHelper.method_62620();
         a.toy = toy;
         a.field_53446 = 180.0F + angle;
         float t = (float)(System.nanoTime() % 3600000000000L) * 1.0E-9F;
         a.field_53328 = t * 20.0F;
         a.field_53450 = t * 10.0F;
         a.field_53451 = mode == 1 ? 0.86F : 0.0F;
         a.jump = mode == 2 ? Math.max(0.0F, (float)Math.sin(t * 4.2F)) : 0.0F;
         a.field_61820 = 15728880;
         float scale = Wardrobe.sizes[toy] * 0.01F;
         float zoom = Math.min(width * 0.225F, height * (0.398F - 0.107F * scale))
            * (toy == 1 ? 0.81F : (toy == 2 ? 0.9F : (toy == 5 ? 0.93F : (toy >= 6 ? 0.8F : 1.0F))));
         a.radiusScale = Math.min(width * 0.218F, height * 0.5F) / zoom;
         Quaternionf tilt = new Quaternionf().rotateX(-0.17F);
         g.method_70856(
            a,
            zoom,
            new Vector3f(0.0F, height * 0.276F / zoom, 0.0F),
            new Quaternionf().rotateZ((float) Math.PI).mul(tilt),
            tilt,
            left,
            top,
            left + width,
            top + height
         );
      }
   }

   public static boolean submit(class_10055 a, MatrixStack stack, class_11659 nodes) {
      ClientPlayerEntity player = MinecraftClient.getInstance().player;
      ToyRenderer.Preview preview = a instanceof ToyRenderer.Preview p ? p : null;
      if (preview != null
         || player != null
            && player.getId() == a.field_53528
            && a.field_58171 == EntityType.PLAYER
            && !a.field_53333
            && !a.field_53542
            && !player.isSleeping()
            && Wardrobe.worn >= 0) {
         int toy = preview != null ? preview.toy : Wardrobe.worn;
         float jump = preview != null
            ? preview.jump
            : (
               !player.isOnGround() && !player.isTouchingWater() && !player.hasVehicle()
                  ? Math.min(1.0F, 0.55F + (float)Math.abs(player.getVelocity().y))
                  : 0.0F
            );
         float size = Wardrobe.sizes[toy] * 0.01F;
         float unit = size / 18.0F;
         float time = a.field_53328 * 0.05F;
         float walk = Math.min(1.0F, a.field_53451);
         float phase = a.field_53450 * 0.6662F;
         int light = a.field_61820;
         stack.push();
         if (preview != null) {
            stack.push();
            float radius = preview.radiusScale;
            stack.scale(radius, 1.0F, radius);
            nodes.method_73483(stack, class_12249.method_75994(WHITE), (pose, out) -> Stage.draw(pose, out, Wardrobe.colors[toy], jump, time, size / radius));
            nodes.method_73483(stack, class_12249.method_76002(WHITE), (pose, out) -> Stage.glow(pose, out, time));
            stack.pop();
            stack.translate(0.0F, jump * 0.28F, 0.0F);
         }

         stack.method_22907(new Quaternionf().rotateY((float)Math.toRadians(-a.field_53446)));
         if (a.field_53411 || preview == null && player.isSwimming()) {
            stack.translate(0.0F, 0.42F, -0.78F * size);
            stack.method_22907(new Quaternionf().rotateX(1.45F));
         }

         if (a.field_53410) {
            stack.translate(0.0F, 0.125F, 0.0F);
         }

         stack.scale(unit, a.field_53410 ? unit * 0.81F : unit, unit);
         nodes.method_73483(
            stack, class_12249.method_75994(WHITE), (pose, out) -> Toys.draw(new ToyRenderer(pose, out, light, preview != null), toy, time, phase, walk, jump)
         );
         stack.pop();
         return true;
      } else {
         return false;
      }
   }

   private ToyRenderer(Entry root, VertexConsumer out, int light, boolean lobby) {
      this.lobby = lobby;
      this.out = out;
      this.light = light;
      this.poses.peek().method_66521(root);
   }

   @Override
   public void pivot(float x, float y, float z, float pitch, float yaw, float roll) {
      this.poses.push();
      this.poses.translate(x, y, z);
      this.poses.method_22907(new Quaternionf().rotationYXZ(yaw, pitch, roll));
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

   private static final class Preview extends class_10055 {
      int toy;
      float jump;
      float radiusScale;
   }
}
