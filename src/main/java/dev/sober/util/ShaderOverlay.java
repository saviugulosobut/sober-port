package dev.sober.util;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.VertexSorter;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;

/** Com shader pack do Iris, o desenho por cima do mundo fica para depois do shader. */
public final class ShaderOverlay {
   private static final MethodHandle SHADER_PACK_IN_USE = irisProbe();
   private static final List<Runnable> LATER = new ArrayList<>();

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

   /** Desenha agora ou, com shader pack, no fim do quadro. */
   public static void draw(Runnable work) {
      if (shaderPackInUse()) {
         LATER.add(work);
      } else {
         work.run();
      }
   }

   public static void render(Matrix4f viewRotation, Matrix4f projection) {
      Matrix4fStack modelView = RenderSystem.getModelViewStack();
      RenderSystem.backupProjectionMatrix();
      RenderSystem.setProjectionMatrix(projection, VertexSorter.BY_DISTANCE);
      modelView.pushMatrix();
      modelView.identity();
      modelView.mul(viewRotation);
      RenderSystem.applyModelViewMatrix();

      try {
         FoglessLines.flush();
         LATER.forEach(Runnable::run);
      } finally {
         LATER.clear();
         modelView.popMatrix();
         RenderSystem.applyModelViewMatrix();
         RenderSystem.restoreProjectionMatrix();
      }
   }
}
