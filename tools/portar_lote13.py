#!/usr/bin/env python3
"""Smooth.brandTexture: fluxo que o descompilador quebrou."""
from pathlib import Path

p = Path("src/main/java/dev/sober/gui/Smooth.java")
t = p.read_text()
if "label42:" in t:
    a = t.index("   private static Identifier brandTexture(int var0) {")
    b = t.index("   public static void brandCrisp(", a)
    t = t[:a] + '''   private static Identifier brandTexture(int var0) {
      Identifier var1 = BRANDS.get(var0);
      if (var1 != null) {
         return var1;
      }

      if (brandSource == null) {
         if (brandFailed) {
            return null;
         }

         try (InputStream var2 = MinecraftClient.getInstance().getResourceManager().open(Identifier.of("sober", "textures/gui/brand.png"))) {
            brandSource = NativeImage.read(var2);
         } catch (Exception var7) {
            brandFailed = true;
            SoberClient.LOG.error("Could not load brand logo", var7);
            return null;
         }
      }

      if (BRANDS.size() >= 12) {
         Iterator var8 = BRANDS.entrySet().iterator();
         MinecraftClient.getInstance().getTextureManager().destroyTexture((Identifier)((Entry)var8.next()).getValue());
         var8.remove();
      }

      Identifier var9 = Identifier.of("sober", "dynamic/brand_" + var0);
      register(var9, downscale(brandSource, var0, 1.7F));
      BRANDS.put(var0, var9);
      return var9;
   }

''' + t[b:]
    p.write_text(t)
