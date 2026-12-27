package dusk.cord;

import dev.sober.compat.gpu.Sistema;
import dev.sober.compat.gpu.RenderPipeline;
import dev.sober.compat.gpu.RenderPipeline.Snippet;
import dev.sober.compat.gpu.DepthTestFunction;
import dev.sober.compat.gpu.CommandEncoder;
import dev.sober.compat.gpu.GpuDevice;
import dev.sober.compat.gpu.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.sober.compat.gpu.FilterMode;
import net.minecraft.client.render.VertexFormat.DrawMode;
import dev.sober.SoberClient;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.setting.EnumSetting;
import dev.sober.setting.Setting;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.OptionalInt;
import java.util.Properties;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStopping;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.Last;
import net.fabricmc.loader.api.FabricLoader;
import dev.sober.compat.gpu.UniformType;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class Shaders extends Module implements ClientModInitializer {
   private final Setting<Shaders.Look> look;
   private final Path state = FabricLoader.getInstance().getConfigDir().resolve("sober-lumen.properties");
   private final RenderPipeline[] variants = new RenderPipeline[6];
   private SimpleFramebuffer copy;
   private boolean ready;

   public Shaders() {
      super("Shaders", "Lumen lighting, contact shadows and block detail.", Category.VISUALS);
      this.look = this.add(new EnumSetting<>("Look", "Natural daylight, warm Amber or cool Alpine", Shaders.Look.Natural));
      this.look.onChanged(value -> this.save());
   }

   public void onInitializeClient() {
      SoberClient.MODULES.add(this);
      if (Files.isRegularFile(this.state)) {
         try (InputStream in = Files.newInputStream(this.state)) {
            Properties p = new Properties();
            p.load(in);
            this.look.set(Shaders.Look.valueOf(p.getProperty("look", "Natural")));
            this.setEnabledSilently(Boolean.parseBoolean(p.getProperty("nativeEnabled", "false")));
         } catch (Exception var6) {
            System.err.println("Lumen settings: " + var6);
         }
      }

      this.ready = true;
      ClientLifecycleEvents.CLIENT_STOPPING.register((ClientStopping)mc -> this.release());
      WorldRenderEvents.LAST.register((Last)context -> {
         if (this.isActive()) {
            MinecraftClient mc = MinecraftClient.getInstance();

            try {
               this.render(mc);
            } catch (RuntimeException var4) {
               this.setEnabled(false);
               var4.printStackTrace();
               mc.inGameHud.setOverlayMessage(Text.literal("Lumen disabled after a render error. Check the log."), false);
            }
         }
      });
   }

   @Override
   public void onEnable() {
      this.save();
   }

   @Override
   public void onDisable() {
      this.release();
      this.save();
   }

   private void release() {
      if (this.copy != null) {
         this.copy.delete();
         this.copy = null;
      }
   }

   private void save() {
      if (this.ready) {
         Properties p = new Properties();
         p.setProperty("look", this.look.get().name());
         p.setProperty("nativeEnabled", Boolean.toString(this.isActive()));

         try (OutputStream out = Files.newOutputStream(this.state)) {
            p.store(out, "Sober Lumen");
         } catch (IOException var7) {
            System.err.println("Lumen settings: " + var7);
         }
      }
   }

   private RenderPipeline pipeline(boolean underwater) {
      int index = this.look.get().ordinal() + (underwater ? 3 : 0);
      if (this.variants[index] == null) {
         this.variants[index] = RenderPipeline.builder(new Snippet[0])
            .withLocation(Identifier.of("sobercord", "lumen_" + index))
            .withVertexShader("core/screenquad")
            .withFragmentShader(Identifier.of("sobercord", "core/lumen"))
            .withShaderDefine("LOOK", index % 3)
            .withShaderDefine("SUBMERGED", underwater ? 1 : 0)
            .withUniform("Projection", UniformType.UNIFORM_BUFFER)
            .withSampler("Scene")
            .withSampler("Depth")
            .withDepthWrite(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withCull(false)
            .withVertexFormat(null, DrawMode.TRIANGLES)
            .build();
      }

      return this.variants[index];
   }

   private void render(MinecraftClient mc) {
      Framebuffer target = mc.getFramebuffer();
      if (target.textureWidth > 0 && target.textureHeight > 0 && dev.sober.compat.gpu.Alvo.profundidade(target) != null) {
         GpuDevice device = Sistema.getDevice();
         RenderPipeline pipe = this.pipeline(!ClearView.on() && mc.gameRenderer.getCamera().getSubmersionType() == CameraSubmersionType.WATER);
         if (!device.precompilePipeline(pipe).isValid()) {
            throw new IllegalStateException("Lumen compile failed");
         } else {
            if (this.copy == null) {
               this.copy = new SimpleFramebuffer(target.textureWidth, target.textureHeight, false, net.minecraft.client.MinecraftClient.IS_SYSTEM_MAC);
            } else if (this.copy.textureWidth != target.textureWidth || this.copy.textureHeight != target.textureHeight) {
               this.copy.resize(target.textureWidth, target.textureHeight, false);
            }

            CommandEncoder encoder = device.createCommandEncoder();
            encoder.copyTextureToTexture(dev.sober.compat.gpu.Alvo.texCor(target), dev.sober.compat.gpu.Alvo.texCor(this.copy), 0, 0, 0, 0, 0, target.textureWidth, target.textureHeight);
            RenderPass pass = encoder.createRenderPass(() -> "Lumen", dev.sober.compat.gpu.Alvo.cor(target), OptionalInt.empty());

            try {
               pass.setPipeline(pipe);
               Sistema.bindDefaultUniforms(pass);
               pass.bindTexture("Scene", dev.sober.compat.gpu.Alvo.cor(this.copy), Sistema.getSamplerCache().method_75294(FilterMode.LINEAR));
               pass.bindTexture("Depth", dev.sober.compat.gpu.Alvo.profundidade(target), Sistema.getSamplerCache().method_75294(FilterMode.NEAREST));
               pass.draw(0, 3);
            } catch (Throwable var10) {
               if (pass != null) {
                  try {
                     pass.close();
                  } catch (Throwable var9) {
                     var10.addSuppressed(var9);
                  }
               }

               throw var10;
            }

            if (pass != null) {
               pass.close();
            }
         }
      }
   }

   public static enum Look {
      Natural,
      Amber,
      Alpine;
   }
}
