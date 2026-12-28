package dev.sober.util;

import dev.sober.compat.gpu.Sistema;
import dev.sober.compat.gpu.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderSystem;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_10366;
import net.minecraft.class_11286;
import net.minecraft.class_12075;
import net.minecraft.class_12160;
import net.minecraft.class_12180;
import net.minecraft.class_12185;
import net.minecraft.class_12180.class_12181;
import net.minecraft.class_12185.class_12186;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Util;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Quaternionf;

public final class ShaderOverlay {
   private static final MethodHandle SHADER_PACK_IN_USE = irisProbe();
   private static final class_12185 COLLECTOR = new class_12185();
   private static class_11286 projectionBuffer;

   private ShaderOverlay() {
   }

   private static MethodHandle irisProbe() {
      if (!FabricLoader.getInstance().isModLoaded("iris")) {
         return null;
      } else {
         try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            Object instance = api.getMethod("getInstance").invoke(null);
            return MethodHandles.publicLookup().findVirtual(api, "isShaderPackInUse", MethodType.methodType(boolean.class)).bindTo(instance);
         } catch (LinkageError | ReflectiveOperationException | RuntimeException var21) {
            return null;
         }
      }
   }

   public static boolean shaderPackInUse() {
      if (SHADER_PACK_IN_USE == null) {
         return false;
      } else {
         try {
            return (boolean)SHADER_PACK_IN_USE.invokeExact();
         } catch (Throwable var1) {
            return false;
         }
      }
   }

   public static class_12181 capture() {
      if (!shaderPackInUse()) {
         return null;
      } else {
         if (pending()) {
            COLLECTOR.method_75558();
         }

         return class_12180.method_75554(COLLECTOR);
      }
   }

   public static boolean pending() {
      return !COLLECTOR.method_75560().isEmpty();
   }

   public static void render(Camera camera, Matrix4f viewRotation, Matrix4f projection, GpuBufferSlice fog, GpuBufferSlice onTopFog) {
      if (pending()) {
         class_12160 standard = new class_12160();
         class_12160 onTop = new class_12160();
         long now = Util.getMeasuringTimeMs();

         for (class_12186 instance : COLLECTOR.method_75558()) {
            instance.method_75563().method_75531(instance.method_75562() ? onTop : standard, instance.method_75857(now));
         }

         if (!standard.method_76659() || !onTop.method_76659()) {
            class_12075 state = new class_12075();
            state.field_63079 = camera.isReady();
            state.field_63078 = camera.getPos();
            state.field_63077 = camera.getBlockPos();
            state.field_63081 = new Quaternionf(camera.getRotation());
            MinecraftClient mc = MinecraftClient.getInstance();
            if (projectionBuffer == null) {
               projectionBuffer = new class_11286("sober overlay");
            }

            Immediate buffers = mc.getBufferBuilders().getEntityVertexConsumers();
            MatrixStack poseStack = new MatrixStack();
            Matrix4fStack modelView = RenderSystem.getModelViewStack();
            GpuBufferSlice previousFog = Sistema.getShaderFog();
            RenderSystem.backupProjectionMatrix();
            RenderSystem.setProjectionMatrix(projectionBuffer.method_71123(projection), class_10366.field_54953);
            modelView.pushMatrix();
            modelView.mul(viewRotation);

            try {
               if (!standard.method_76659()) {
                  Sistema.setShaderFog(fog);
                  standard.method_75477(poseStack, buffers, state, viewRotation);
                  buffers.draw();
               }

               if (!onTop.method_76659()) {
                  Sistema.getDevice().createCommandEncoder().clearDepthTexture(dev.sober.compat.gpu.Alvo.texProfundidade(mc.getFramebuffer()), 1.0);
                  Sistema.setShaderFog(onTopFog);
                  onTop.method_75477(poseStack, buffers, state, viewRotation);
                  buffers.draw();
               }
            } finally {
               modelView.popMatrix();
               RenderSystem.restoreProjectionMatrix();
               Sistema.setShaderFog(previousFog);
            }
         }
      }
   }
}
