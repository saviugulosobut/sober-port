package dev.sober.util;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.sober.mixin.GameRendererAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3fc;

public final class FoglessLines {
   private static final double NEAR = 0.05;
   private static final BufferAllocator ALLOCATOR = new BufferAllocator(65536);
   private static BufferBuilder pending;
   private final Vec3d eye;
   private final Vector3fc forward;
   private final double pixelPerDepth;

   private FoglessLines(Vec3d eye, Vector3fc forward, double pixelPerDepth) {
      this.eye = eye;
      this.forward = forward;
      this.pixelPerDepth = pixelPerDepth;
   }

   public static FoglessLines forFrame(float partialTick) {
      Camera camera = MinecraftClient.getInstance().gameRenderer.getCamera();
      return new FoglessLines(camera.getPos(), camera.getHorizontalPlane(), pixelScale(partialTick));
   }

   public static double pixelScale(float partialTick) {
      MinecraftClient mc = MinecraftClient.getInstance();
      Camera camera = mc.gameRenderer.getCamera();
      float fov = (float)((GameRendererAccessor)mc.gameRenderer).sober$getFov(camera, partialTick, true);
      return 2.0 * Math.tan(Math.toRadians(fov) * 0.5) / Math.max(1, mc.getWindow().getFramebufferHeight());
   }

   public static FoglessLines forView(Vec3d eye, Vector3fc forward, double pixelPerDepth) {
      return new FoglessLines(eye, forward, pixelPerDepth);
   }

   /** Desenha, por cima do mundo e sem neblina, tudo o que foi acumulado. */
   public static void flush() {
      if (pending != null) {
         BuiltBuffer built = pending.endNullable();
         pending = null;
         if (built != null) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableDepthTest();
            RenderSystem.disableCull();
            RenderSystem.setShader(GameRenderer::getPositionColorProgram);
            BufferRenderer.drawWithGlobalProgram(built);
            RenderSystem.enableCull();
            RenderSystem.enableDepthTest();
            RenderSystem.disableBlend();
         }
      }
   }

   private static void quad(int argb, double ax, double ay, double az, double bx, double by, double bz, double cx, double cy, double cz, double dx, double dy, double dz) {
      if (pending == null) {
         pending = new BufferBuilder(ALLOCATOR, VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
      }

      Vec3d cam = MinecraftClient.getInstance().gameRenderer.getCamera().getPos();
      pending.vertex((float)(ax - cam.x), (float)(ay - cam.y), (float)(az - cam.z)).color(argb);
      pending.vertex((float)(bx - cam.x), (float)(by - cam.y), (float)(bz - cam.z)).color(argb);
      pending.vertex((float)(cx - cam.x), (float)(cy - cam.y), (float)(cz - cam.z)).color(argb);
      pending.vertex((float)(dx - cam.x), (float)(dy - cam.y), (float)(dz - cam.z)).color(argb);
   }

   public void line(Vec3d from, Vec3d to, int argb, float width) {
      this.scalarLine(from.x, from.y, from.z, to.x, to.y, to.z, argb, width);
   }

   public void line(double fromX, double fromY, double fromZ, double toX, double toY, double toZ, int argb, float width) {
      this.scalarLine(fromX, fromY, fromZ, toX, toY, toZ, argb, width);
   }

   private void scalarLine(double fromX, double fromY, double fromZ, double toX, double toY, double toZ, int argb, float width) {
      double depthFrom = this.depth(fromX, fromY, fromZ);
      double depthTo = this.depth(toX, toY, toZ);
      if (!(depthFrom < NEAR) || !(depthTo < NEAR)) {
         if (depthFrom < NEAR) {
            double amount = (NEAR - depthFrom) / (depthTo - depthFrom);
            fromX = MathHelper.lerp(amount, fromX, toX);
            fromY = MathHelper.lerp(amount, fromY, toY);
            fromZ = MathHelper.lerp(amount, fromZ, toZ);
            depthFrom = NEAR;
         } else if (depthTo < NEAR) {
            double amount = (NEAR - depthTo) / (depthFrom - depthTo);
            toX = MathHelper.lerp(amount, toX, fromX);
            toY = MathHelper.lerp(amount, toY, fromY);
            toZ = MathHelper.lerp(amount, toZ, fromZ);
            depthTo = NEAR;
         }

         double ax = fromX - this.eye.x;
         double ay = fromY - this.eye.y;
         double az = fromZ - this.eye.z;
         double bx = toX - fromX;
         double by = toY - fromY;
         double bz = toZ - fromZ;
         double sx = ay * bz - az * by;
         double sy = az * bx - ax * bz;
         double sz = ax * by - ay * bx;
         double length = Math.sqrt(sx * sx + sy * sy + sz * sz);
         if (!(length < 1.0E-9)) {
            double scale = width * 0.5 * this.pixelPerDepth / length;
            double startScale = scale * depthFrom;
            double endScale = scale * depthTo;
            double fx = sx * startScale;
            double fy = sy * startScale;
            double fz = sz * startScale;
            double tx = sx * endScale;
            double ty = sy * endScale;
            double tz = sz * endScale;
            quad(argb,
               fromX + fx, fromY + fy, fromZ + fz,
               toX + tx, toY + ty, toZ + tz,
               toX - tx, toY - ty, toZ - tz,
               fromX - fx, fromY - fy, fromZ - fz);
         }
      }
   }

   public void box(Box box, int argb, float width) {
      double x0 = box.minX;
      double y0 = box.minY;
      double z0 = box.minZ;
      double x1 = box.maxX;
      double y1 = box.maxY;
      double z1 = box.maxZ;

      for (int level = 0; level < 2; level++) {
         double y = level == 0 ? y0 : y1;
         this.scalarLine(x0, y, z0, x1, y, z0, argb, width);
         this.scalarLine(x1, y, z0, x1, y, z1, argb, width);
         this.scalarLine(x1, y, z1, x0, y, z1, argb, width);
         this.scalarLine(x0, y, z1, x0, y, z0, argb, width);
      }

      this.scalarLine(x0, y0, z0, x0, y1, z0, argb, width);
      this.scalarLine(x1, y0, z0, x1, y1, z0, argb, width);
      this.scalarLine(x1, y0, z1, x1, y1, z1, argb, width);
      this.scalarLine(x0, y0, z1, x0, y1, z1, argb, width);
   }

   private double depth(double x, double y, double z) {
      return (x - this.eye.x) * this.forward.x() + (y - this.eye.y) * this.forward.y() + (z - this.eye.z) * this.forward.z();
   }
}
