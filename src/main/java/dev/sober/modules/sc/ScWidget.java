package dev.sober.modules.sc;

import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.setting.IntSetting;
import dev.sober.setting.Setting;

public abstract class ScWidget extends Module {
   public float edgeX;
   public float edgeY;
   public float scale = 1.0F;
   public boolean right;
   public boolean bottom;
   public boolean placed;
   public float w;
   public float h;
   public final int defaultX;
   public final int defaultY;
   public final boolean defaultRight;
   public final boolean defaultBottom;
   protected Setting<Integer> glass;

   protected ScWidget(String var1, String var2, int var3, int var4, boolean var5, boolean var6) {
      this(var1, var2, Category.CLIENT, var3, var4, var5, var6);
   }

   protected ScWidget(String var1, String var2, Category var3, int var4, int var5, boolean var6, boolean var7) {
      super(var1, var2, var3);
      this.defaultX = var4;
      this.defaultY = var5;
      this.defaultRight = var6;
      this.defaultBottom = var7;
   }

   protected final void style() {
      this.group("Style");
      this.glass = this.add(new IntSetting("Glass", "How strong the liquid glass is, in percent.", 90, 10, 100));
   }

   public float glassStrength() {
      return this.glass == null ? 0.9F : this.glass.get().intValue() / 100.0F;
   }

   public void resetLayout() {
      this.edgeX = this.defaultX;
      this.edgeY = this.defaultY;
      this.right = this.defaultRight;
      this.bottom = this.defaultBottom;
      this.scale = 1.0F;
      this.placed = true;
   }

   @Override
   public boolean showInHud() {
      return false;
   }
}
