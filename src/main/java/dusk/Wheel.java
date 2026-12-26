package dusk;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class Wheel extends Screen {
   static final Dance[] choices = new Dance[]{Dance.kick, Dance.bounce, Dance.wave, Dance.slide};
   static final String[] labels = new String[]{"L-Step", "Billy Bounce", "Sky Wave", "Side Glide"};
   int hover = -1;

   public Wheel() {
      super(Text.literal("Emotes"));
   }

   public static void key(long var0, int var2, int var3) {
   }

   void pick() {
      if (this.hover >= 0) {
         choices[this.hover].setEnabled(true);
      } else if (Dance.live != null) {
         Dance.live.setEnabled(false);
      }

      this.close();
   }

   @Override
   public boolean shouldPause() {
      return false;
   }

   @Override
   public boolean mouseClicked(double x, double y, int b) {
      return clique_Wheel(dev.sober.compat.CliqueInput.de(x, y, b), dev.sober.compat.CliqueDuplo.checar(this, b));
   }

   public boolean clique_Wheel(dev.sober.compat.CliqueInput var1, boolean var2) {
      this.hover = slot(var1.comp_4798() - this.width / 2, var1.comp_4799() - this.height / 2);
      this.pick();
      return true;
   }

   static int slot(double var0, double var2) {
      if (var0 * var0 + var2 * var2 < 576.0) {
         return -1;
      } else {
         return Math.abs(var0) > Math.abs(var2) ? (var0 > 0.0 ? 1 : 3) : (var2 > 0.0 ? 2 : 0);
      }
   }

   static void box(DrawContext var0, int var1, int var2, int var3, int var4, int var5) {
      int var6 = var1 - var3 / 2;
      int var7 = var2 - var4 / 2;

      for (int var8 = 0; var8 < 5; var8++) {
         int var9 = (int)Math.round(5.0 - Math.sqrt(25.0 - (4.5 - var8) * (4.5 - var8)));
         var0.fill(var6 + var9, var7 + var8, var6 + var3 - var9, var7 + var8 + 1, var5);
         var0.fill(var6 + var9, var7 + var4 - var8 - 1, var6 + var3 - var9, var7 + var4 - var8, var5);
      }

      var0.fill(var6, var7 + 5, var6 + var3, var7 + var4 - 5, var5);
   }

   static void limb(DrawContext var0, int var1, int var2, int var3, int var4, int var5) {
      for (int var6 = 0; var6 <= 8; var6++) {
         int var7 = var1 + var3 * var6 / 8;
         int var8 = var2 + var4 * var6 / 8;
         var0.fill(var7 - 1, var8 - 1, var7 + 2, var8 + 2, var5);
      }
   }

   @Override
   public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
   }

   @Override
   public void render(DrawContext context, int mouseX, int mouseY, float delta) {
      int var5 = this.width / 2;
      int var6 = this.height / 2;
      this.hover = slot(mouseX - var5, mouseY - var6);
      int var7 = Math.min(100, var5 - 44);
      int var8 = Math.min(74, var6 - 31);
      context.fill(0, 0, this.width, this.height, 1644497174);
      double var9 = System.nanoTime() * 1.0E-9;

      for (int var11 = 0; var11 < 4; var11++) {
         int var12 = var5 + (var11 == 1 ? var7 : (var11 == 3 ? -var7 : 0));
         int var13 = var6 + (var11 == 0 ? -var8 : (var11 == 2 ? var8 : 0));
         boolean var14 = this.hover == var11;
         int var15 = var14 ? -1 : (choices[var11].isActive() ? -9046577 : -4400897);
         box(context, var12, var13, 88, 50, var14 ? -6893569 : -2141624191);
         box(context, var12, var13, 86, 48, var14 ? -15569198 : -266657230);
         int var16 = (int)(6.0 * Math.sin(var9 * (6 + var11) + var11));
         int var17 = var13 - 6 + (var11 == 1 ? Math.abs(var16) - 3 : 0);
         int var18 = var12 + (var11 == 3 ? var16 : 0);
         context.fill(var18 - 3, var17 - 11, var18 + 3, var17 - 5, var15);
         context.fill(var18 - 2, var17 - 4, var18 + 2, var17 + 4, var15);
         limb(context, var18, var17 - 3, -7, var11 == 0 ? -7 : (var11 == 2 ? -5 + var16 : 4 + var16), var15);
         limb(context, var18, var17 - 3, 7, var11 == 2 ? -6 - var16 : 4 - var16, var15);
         limb(context, var18, var17 + 3, -5 - (var11 == 3 ? var16 : 0), var11 == 0 ? 6 + var16 : 6, var15);
         limb(context, var18, var17 + 3, 5 - (var11 == 3 ? var16 : 0), var11 == 0 ? 6 - var16 : 6, var15);
         context.drawCenteredTextWithShadow(this.textRenderer, labels[var11], var12, var13 + 11, -1);
      }

      box(context, var5, var6, 60, 32, this.hover < 0 ? -13216126 : -300408267);
      context.drawCenteredTextWithShadow(this.textRenderer, "Emotes", var5, var6 - 10, -1);
      context.drawCenteredTextWithShadow(this.textRenderer, Dance.live == null ? "Cancel" : "Stop", var5, var6 + 2, -4400897);
   }
}
