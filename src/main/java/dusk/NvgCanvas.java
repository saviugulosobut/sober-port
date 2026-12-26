package dusk;

import dev.sober.SoberClient;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_10799;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.nanovg.NanoVGGL3;
import org.lwjgl.opengl.GL33C;
import org.lwjgl.system.MemoryUtil;

final class NvgCanvas {
   private static final int RING = 3;
   static long vg;
   static boolean broken;
   static int sans;
   static int sansBold;
   static int mono;
   private static boolean cjk;
   private static final List<ByteBuffer> fontData = new ArrayList<>();
   private static final NvgCanvas.GlState state = new NvgCanvas.GlState();
   private static int serial;
   private final String label;
   private int fbo;
   private int color;
   private int depth;
   private int width;
   private int height;
   private final int[] pbo = new int[3];
   private final int[] pboW = new int[3];
   private final int[] pboH = new int[3];
   private int frame;
   private NativeImage image;
   private NativeImageBackedTexture texture;
   private Identifier id;
   private int texW;
   private int texH;
   private boolean ready;

   NvgCanvas(String var1) {
      this.label = var1;
   }

   static boolean available() {
      if (vg != 0L) {
         return true;
      } else if (broken) {
         return false;
      } else {
         state.save();

         boolean var1;
         try {
            GL33C.glActiveTexture(33984);
            GL33C.glBindSampler(0, 0);
            vg = NanoVGGL3.nvgCreate(3);
            if (vg == 0L) {
               throw new IllegalStateException("nvgCreate returned null");
            }

            sansBold = font("geist-semibold", "/assets/sober/font/geist-semibold.ttf");
            sans = font("geist-medium", "/assets/sober/font/geist-medium.ttf");
            mono = font("robotomono-medium", "/assets/sober/font/robotomono-medium.ttf");
            if (sansBold < 0 || sans < 0 || mono < 0) {
               throw new IllegalStateException("Spotify overlay fonts are missing");
            }

            int var0 = systemFont("segoeui", "segoeui.ttf", 0);
            if (var0 >= 0) {
               fallback(var0);
            }

            return true;
         } catch (Throwable var7) {
            broken = true;
            if (vg != 0L) {
               try {
                  NanoVGGL3.nvgDelete(vg);
               } catch (Throwable var6) {
               }
            }

            vg = 0L;
            SoberClient.LOG.warn("NanoVG could not start, the Spotify overlay uses the plain style", var7);
            var1 = false;
         } finally {
            state.restore();
         }

         return var1;
      }
   }

   static void needCjk(String var0) {
      if (!cjk && var0 != null) {
         for (int var1 = 0; var1 < var0.length(); var1++) {
            char var2 = var0.charAt(var1);
            if (var2 >= 11904 && var2 <= '鿿' || var2 >= '가' && var2 <= '\ud7af' || var2 >= '豈' && var2 <= '\ufaff' || var2 >= '\uff00' && var2 <= '\uffef') {
               cjk = true;
               int var3 = systemFont("yahei", "msyh.ttc", 0);
               if (var3 >= 0) {
                  fallback(var3);
               }

               int var4 = systemFont("malgun", "malgun.ttf", 0);
               if (var4 >= 0) {
                  fallback(var4);
               }

               int var5 = systemFont("yugothic", "YuGothM.ttc", 0);
               if (var5 >= 0) {
                  fallback(var5);
               }

               return;
            }
         }
      }
   }

   private static void fallback(int var0) {
      NanoVG.nvgAddFallbackFontId(vg, sans, var0);
      NanoVG.nvgAddFallbackFontId(vg, sansBold, var0);
      NanoVG.nvgAddFallbackFontId(vg, mono, var0);
   }

   private static int font(String var0, String var1) {
      try {
         int var5;
         try (InputStream var2 = NvgCanvas.class.getResourceAsStream(var1)) {
            if (var2 == null) {
               return -1;
            }

            byte[] var3 = var2.readAllBytes();
            ByteBuffer var4 = MemoryUtil.memAlloc(var3.length).put(var3).flip();
            fontData.add(var4);
            var5 = NanoVG.nvgCreateFontMem(vg, var0, var4, false);
         }

         return var5;
      } catch (Exception var8) {
         return -1;
      }
   }

   private static int systemFont(String var0, String var1, int var2) {
      try {
         String var3 = System.getenv("WINDIR");
         Path var4 = Path.of(var3 == null ? "C:\\Windows" : var3, "Fonts", var1);
         if (!Files.isRegularFile(var4)) {
            return -1;
         } else {
            byte[] var5 = Files.readAllBytes(var4);
            ByteBuffer var6 = MemoryUtil.memAlloc(var5.length).put(var5).flip();
            int var7 = var1.endsWith(".ttc") ? NanoVG.nvgCreateFontMemAtIndex(vg, var0, var6, false, var2) : NanoVG.nvgCreateFontMem(vg, var0, var6, false);
            if (var7 < 0) {
               MemoryUtil.memFree(var6);
            } else {
               fontData.add(var6);
            }

            return var7;
         }
      } catch (Throwable var8) {
         return -1;
      }
   }

   boolean render(int var1, int var2, float var3, NvgCanvas.Painter var4) {
      if (var1 > 0 && var2 > 0 && available()) {
         if (this.image == null || this.texW != var1 || this.texH != var2) {
            this.recreateTexture(var1, var2);
         }

         boolean var5 = false;
         state.save();

         label155: {
            boolean var7;
            try {
               this.ensureTarget(var1, var2);
               GL33C.glBindFramebuffer(36160, this.fbo);
               GL33C.glViewport(0, 0, var1, var2);
               GL33C.glDisable(3089);
               GL33C.glDisable(2929);
               GL33C.glDisable(3058);
               GL33C.glColorMask(true, true, true, true);
               GL33C.glStencilMask(255);
               GL33C.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
               GL33C.glClearStencil(0);
               GL33C.glClear(17408);
               GL33C.glActiveTexture(33984);
               GL33C.glBindSampler(0, 0);
               GL33C.glBindBuffer(35052, 0);
               float var6 = var1 / var3;
               float var29 = var2 / var3;
               NanoVG.nvgBeginFrame(vg, var6, var29, var3);

               try {
                  var4.paint(vg, var6, var29);
               } finally {
                  NanoVG.nvgEndFrame(vg);
               }

               int var8 = this.frame % 3;
               GL33C.glBindBuffer(35051, this.pbo[var8]);
               GL33C.glPixelStorei(3333, 4);
               GL33C.glPixelStorei(3330, 0);
               GL33C.glPixelStorei(3332, 0);
               GL33C.glPixelStorei(3331, 0);
               GL33C.glReadBuffer(36064);
               GL33C.glReadPixels(0, 0, var1, var2, 6408, 5121, 0L);
               this.pboW[var8] = var1;
               this.pboH[var8] = var2;
               this.frame++;
               int var9 = this.frame % 3;
               if (this.pboW[var9] == var1 && this.pboH[var9] == var2) {
                  GL33C.glBindBuffer(35051, this.pbo[var9]);
                  ByteBuffer var10 = GL33C.glMapBufferRange(35051, 0L, (long)var1 * var2 * 4L, 1);
                  if (var10 != null) {
                     try {
                        this.copy(var10, var1, var2);
                        var5 = true;
                     } finally {
                        GL33C.glUnmapBuffer(35051);
                     }
                  }
               }
               break label155;
            } catch (Throwable var27) {
               broken = true;
               SoberClient.LOG.warn("NanoVG drawing failed, the Spotify overlay uses the plain style", var27);
               var7 = false;
            } finally {
               state.restore();
            }

            return var7;
         }

         if (var5) {
            this.texture.upload();
            this.ready = true;
         }

         return this.ready;
      } else {
         return false;
      }
   }

   void draw(DrawContext var1, float var2, float var3, float var4, float var5) {
      if (this.ready && this.id != null) {
         dev.sober.compat.Matriz2D var6 = dev.sober.compat.Matriz2D.of(var1);
         var6.pushMatrix();

         try {
            var6.translate(var2, var3);
            var6.scale(var4 / this.texW, var5 / this.texH);
            dev.sober.compat.Gui2D.textura(var1, this.id, 0, 0, 0.0F, 0.0F, this.texW, this.texH, this.texW, this.texH, this.texW, this.texH, -1);
         } finally {
            var6.popMatrix();
         }
      }
   }

   private void copy(ByteBuffer var1, int var2, int var3) {
      for (int var4 = 0; var4 < var3; var4++) {
         int var5 = (var3 - 1 - var4) * var2 * 4;

         for (int var6 = 0; var6 < var2; var6++) {
            int var7 = var5 + var6 * 4;
            int var8 = var1.get(var7 + 3) & 255;
            if (var8 == 0) {
               dev.sober.compat.Imagem.gravarArgb(this.image, var6, var4, 0);
            } else {
               int var9 = var1.get(var7) & 255;
               int var10 = var1.get(var7 + 1) & 255;
               int var11 = var1.get(var7 + 2) & 255;
               if (var8 < 255) {
                  var9 = Math.min(255, (var9 * 255 + var8 / 2) / var8);
                  var10 = Math.min(255, (var10 * 255 + var8 / 2) / var8);
                  var11 = Math.min(255, (var11 * 255 + var8 / 2) / var8);
               }

               dev.sober.compat.Imagem.gravarArgb(this.image, var6, var4, var8 << 24 | var9 << 16 | var10 << 8 | var11);
            }
         }
      }
   }

   private void recreateTexture(int var1, int var2) {
      MinecraftClient var3 = MinecraftClient.getInstance();
      if (this.id != null) {
         var3.getTextureManager().destroyTexture(this.id);
      }

      this.image = new NativeImage(var1, var2, false);
      this.texture = new NativeImageBackedTexture(() -> "sober " + this.label, this.image);
      this.id = Identifier.of("soberbeats", "canvas/" + this.label + "_" + serial++);
      var3.getTextureManager().registerTexture(this.id, this.texture);
      this.texW = var1;
      this.texH = var2;
      this.ready = false;
      this.frame = 0;

      for (int var4 = 0; var4 < 3; var4++) {
         this.pboW[var4] = 0;
         this.pboH[var4] = 0;
      }
   }

   private void ensureTarget(int var1, int var2) {
      if (this.fbo == 0) {
         this.fbo = GL33C.glGenFramebuffers();
         this.color = GL33C.glGenTextures();
         this.depth = GL33C.glGenRenderbuffers();

         for (int var3 = 0; var3 < 3; var3++) {
            this.pbo[var3] = GL33C.glGenBuffers();
         }
      }

      if (this.width != var1 || this.height != var2) {
         this.width = var1;
         this.height = var2;
         GL33C.glBindTexture(3553, this.color);
         GL33C.glTexImage2D(3553, 0, 32856, var1, var2, 0, 6408, 5121, (ByteBuffer)null);
         GL33C.glTexParameteri(3553, 10241, 9728);
         GL33C.glTexParameteri(3553, 10240, 9728);
         GL33C.glBindTexture(3553, 0);
         GL33C.glBindRenderbuffer(36161, this.depth);
         GL33C.glRenderbufferStorage(36161, 35056, var1, var2);
         GL33C.glBindRenderbuffer(36161, 0);
         GL33C.glBindFramebuffer(36160, this.fbo);
         GL33C.glFramebufferTexture2D(36160, 36064, 3553, this.color, 0);
         GL33C.glFramebufferRenderbuffer(36160, 33306, 36161, this.depth);
         int var5 = GL33C.glCheckFramebufferStatus(36160);
         if (var5 != 36053) {
            throw new IllegalStateException("Spotify canvas framebuffer incomplete: " + var5);
         }

         for (int var4 = 0; var4 < 3; var4++) {
            GL33C.glBindBuffer(35051, this.pbo[var4]);
            GL33C.glBufferData(35051, (long)var1 * var2 * 4L, 35041);
            this.pboW[var4] = 0;
            this.pboH[var4] = 0;
         }

         GL33C.glBindBuffer(35051, 0);
      }
   }

   private static final class GlState {
      int drawFbo;
      int readFbo;
      final int[] viewport = new int[4];
      final int[] scissorBox = new int[4];
      int program;
      int vao;
      int arrayBuffer;
      int packBuffer;
      int unpackBuffer;
      int uniformBuffer;
      int ubo0;
      long ubo0Start;
      long ubo0Size;
      int activeTexture;
      int texture0;
      int sampler0;
      boolean blend;
      boolean cull;
      boolean depthTest;
      boolean stencilTest;
      boolean scissorTest;
      boolean logicOp;
      int blendSrcRgb;
      int blendDstRgb;
      int blendSrcAlpha;
      int blendDstAlpha;
      int blendEqRgb;
      int blendEqAlpha;
      final int[] colorMask = new int[4];
      boolean depthMask;
      int cullMode;
      int frontFace;
      int stencilWriteMask;
      int stencilFunc;
      int stencilRef;
      int stencilValueMask;
      int stencilFail;
      int stencilPassDepthFail;
      int stencilPassDepthPass;
      final float[] clearColor = new float[4];
      int clearStencil;
      int unpackAlignment;
      int unpackRowLength;
      int unpackSkipPixels;
      int unpackSkipRows;
      int packAlignment;
      int packRowLength;
      int packSkipPixels;
      int packSkipRows;

      void save() {
         this.drawFbo = GL33C.glGetInteger(36006);
         this.readFbo = GL33C.glGetInteger(36010);
         GL33C.glGetIntegerv(2978, this.viewport);
         GL33C.glGetIntegerv(3088, this.scissorBox);
         this.program = GL33C.glGetInteger(35725);
         this.vao = GL33C.glGetInteger(34229);
         this.arrayBuffer = GL33C.glGetInteger(34964);
         this.packBuffer = GL33C.glGetInteger(35053);
         this.unpackBuffer = GL33C.glGetInteger(35055);
         this.uniformBuffer = GL33C.glGetInteger(35368);
         this.ubo0 = GL33C.glGetIntegeri(35368, 0);
         this.ubo0Start = GL33C.glGetInteger64i(35369, 0);
         this.ubo0Size = GL33C.glGetInteger64i(35370, 0);
         this.activeTexture = GL33C.glGetInteger(34016);
         GL33C.glActiveTexture(33984);
         this.texture0 = GL33C.glGetInteger(32873);
         this.sampler0 = GL33C.glGetInteger(35097);
         GL33C.glActiveTexture(this.activeTexture);
         this.blend = GL33C.glIsEnabled(3042);
         this.cull = GL33C.glIsEnabled(2884);
         this.depthTest = GL33C.glIsEnabled(2929);
         this.stencilTest = GL33C.glIsEnabled(2960);
         this.scissorTest = GL33C.glIsEnabled(3089);
         this.logicOp = GL33C.glIsEnabled(3058);
         this.blendSrcRgb = GL33C.glGetInteger(32969);
         this.blendDstRgb = GL33C.glGetInteger(32968);
         this.blendSrcAlpha = GL33C.glGetInteger(32971);
         this.blendDstAlpha = GL33C.glGetInteger(32970);
         this.blendEqRgb = GL33C.glGetInteger(32777);
         this.blendEqAlpha = GL33C.glGetInteger(34877);
         GL33C.glGetIntegerv(3107, this.colorMask);
         this.depthMask = GL33C.glGetInteger(2930) != 0;
         this.cullMode = GL33C.glGetInteger(2885);
         this.frontFace = GL33C.glGetInteger(2886);
         this.stencilWriteMask = GL33C.glGetInteger(2968);
         this.stencilFunc = GL33C.glGetInteger(2962);
         this.stencilRef = GL33C.glGetInteger(2967);
         this.stencilValueMask = GL33C.glGetInteger(2963);
         this.stencilFail = GL33C.glGetInteger(2964);
         this.stencilPassDepthFail = GL33C.glGetInteger(2965);
         this.stencilPassDepthPass = GL33C.glGetInteger(2966);
         GL33C.glGetFloatv(3106, this.clearColor);
         this.clearStencil = GL33C.glGetInteger(2961);
         this.unpackAlignment = GL33C.glGetInteger(3317);
         this.unpackRowLength = GL33C.glGetInteger(3314);
         this.unpackSkipPixels = GL33C.glGetInteger(3316);
         this.unpackSkipRows = GL33C.glGetInteger(3315);
         this.packAlignment = GL33C.glGetInteger(3333);
         this.packRowLength = GL33C.glGetInteger(3330);
         this.packSkipPixels = GL33C.glGetInteger(3332);
         this.packSkipRows = GL33C.glGetInteger(3331);
      }

      void restore() {
         GL33C.glBindFramebuffer(36009, this.drawFbo);
         GL33C.glBindFramebuffer(36008, this.readFbo);
         GL33C.glViewport(this.viewport[0], this.viewport[1], this.viewport[2], this.viewport[3]);
         GL33C.glScissor(this.scissorBox[0], this.scissorBox[1], this.scissorBox[2], this.scissorBox[3]);
         GL33C.glUseProgram(this.program);
         GL33C.glBindVertexArray(this.vao);
         GL33C.glBindBuffer(34962, this.arrayBuffer);
         GL33C.glBindBuffer(35051, this.packBuffer);
         GL33C.glBindBuffer(35052, this.unpackBuffer);
         if (this.ubo0 != 0 && this.ubo0Size > 0L) {
            GL33C.glBindBufferRange(35345, 0, this.ubo0, this.ubo0Start, this.ubo0Size);
         } else {
            GL33C.glBindBufferBase(35345, 0, this.ubo0);
         }

         GL33C.glBindBuffer(35345, this.uniformBuffer);
         GL33C.glActiveTexture(33984);
         GL33C.glBindTexture(3553, this.texture0);
         GL33C.glBindSampler(0, this.sampler0);
         GL33C.glActiveTexture(this.activeTexture);
         toggle(3042, this.blend);
         toggle(2884, this.cull);
         toggle(2929, this.depthTest);
         toggle(2960, this.stencilTest);
         toggle(3089, this.scissorTest);
         toggle(3058, this.logicOp);
         GL33C.glBlendFuncSeparate(this.blendSrcRgb, this.blendDstRgb, this.blendSrcAlpha, this.blendDstAlpha);
         GL33C.glBlendEquationSeparate(this.blendEqRgb, this.blendEqAlpha);
         GL33C.glColorMask(this.colorMask[0] != 0, this.colorMask[1] != 0, this.colorMask[2] != 0, this.colorMask[3] != 0);
         GL33C.glDepthMask(this.depthMask);
         GL33C.glCullFace(this.cullMode);
         GL33C.glFrontFace(this.frontFace);
         GL33C.glStencilMask(this.stencilWriteMask);
         GL33C.glStencilFunc(this.stencilFunc, this.stencilRef, this.stencilValueMask);
         GL33C.glStencilOp(this.stencilFail, this.stencilPassDepthFail, this.stencilPassDepthPass);
         GL33C.glClearColor(this.clearColor[0], this.clearColor[1], this.clearColor[2], this.clearColor[3]);
         GL33C.glClearStencil(this.clearStencil);
         GL33C.glPixelStorei(3317, this.unpackAlignment);
         GL33C.glPixelStorei(3314, this.unpackRowLength);
         GL33C.glPixelStorei(3316, this.unpackSkipPixels);
         GL33C.glPixelStorei(3315, this.unpackSkipRows);
         GL33C.glPixelStorei(3333, this.packAlignment);
         GL33C.glPixelStorei(3330, this.packRowLength);
         GL33C.glPixelStorei(3332, this.packSkipPixels);
         GL33C.glPixelStorei(3331, this.packSkipRows);
      }

      private static void toggle(int var0, boolean var1) {
         if (var1) {
            GL33C.glEnable(var0);
         } else {
            GL33C.glDisable(var0);
         }
      }
   }

   interface Painter {
      void paint(long var1, float var3, float var4);
   }
}
