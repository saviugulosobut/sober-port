package dev.sober.gui;

import dev.sober.SoberClient;
import dev.sober.setting.BlockListSetting;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.block.Block;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Text;

public class BlockPickerScreen extends Screen {
   private static final int CELL = 22;
   private static final int PAD = 12;
   private static final int HEADER = 54;
   private static final int FOOTER = 54;
   private static final int SWATCH = 14;
   private static final int[] PALETTE = new int[]{
      15022416, 16747069, 16765514, 10215773, 4183707, 4186342, 5219327, 5793266, 10975743, 16740277, 16053496, 10133678, 11565642, 3158845
   };
   private static List<Block> allBlocks;
   private final Screen parent;
   private final BlockListSetting setting;
   private final List<Block> shown = new ArrayList<>();
   private String search = "";
   private boolean onlySelected;
   private Block focused;
   private float scroll;
   private float shownScroll;
   private long opened = System.nanoTime();
   private long lastFrame = this.opened;
   private int px;
   private int py;
   private int pw;
   private int ph;
   private int columns;
   private int rows;

   public BlockPickerScreen(Screen var1, BlockListSetting var2) {
      super(Text.literal("Select blocks"));
      this.parent = var1;
      this.setting = var2;
      if (allBlocks == null) {
         allBlocks = new ArrayList<>();

         for (Block var4 : Registries.BLOCK) {
            if (var4.asItem() != Items.AIR) {
               allBlocks.add(var4);
            }
         }

         allBlocks.sort(Comparator.comparing(var0 -> var0.getName().getString()));
      }

      this.filter();
   }

   @Override
   public boolean shouldPause() {
      return false;
   }

   private void filter() {
      this.shown.clear();
      String var1 = this.search.toLowerCase(Locale.ROOT);

      for (Block var3 : allBlocks) {
         if (!this.onlySelected || this.setting.contains(var3)) {
            if (!var1.isEmpty()) {
               String var4 = var3.getName().getString().toLowerCase(Locale.ROOT);
               String var5 = Registries.BLOCK.getId(var3).getPath();
               if (!var4.contains(var1) && !var5.contains(var1.replace(' ', '_'))) {
                  continue;
               }
            }

            this.shown.add(var3);
         }
      }

      this.scroll = Math.min(this.scroll, this.maxScroll());
   }

   private void layout() {
      this.pw = Math.min(this.width - 40, 376);
      this.ph = Math.min(this.height - 30, 420);
      this.px = (this.width - this.pw) / 2;
      this.py = (this.height - this.ph) / 2;
      this.columns = Math.max(1, (this.pw - 24) / 22);
      this.rows = Math.max(1, (this.ph - 54 - 54) / 22);
   }

   private float maxScroll() {
      int var1 = (this.shown.size() + Math.max(1, this.columns) - 1) / Math.max(1, this.columns);
      return Math.max(0, (var1 - this.rows) * 22);
   }

   @Override
   public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
      context.fillGradient(0, 0, this.width, this.height, 1342177280, -1879048192);
   }

   @Override
   public void render(DrawContext context, int mouseX, int mouseY, float delta) {
      this.layout();
      long var5 = System.nanoTime();
      float var7 = Math.min(0.1F, (float)(var5 - this.lastFrame) / 1.0E9F);
      this.lastFrame = var5;
      float var8 = Math.min(1.0F, (float)(var5 - this.opened) / 2.6E8F);
      float var9 = 1.0F - (1.0F - var8) * (1.0F - var8) * (1.0F - var8) * (1.0F - var8);
      this.shownScroll = MenuKit.approach(this.shownScroll, this.scroll, 16.0F, var7);
      int var10 = Theme.accent();
      dev.sober.compat.Matriz2D var11 = dev.sober.compat.Matriz2D.of(context);
      var11.pushMatrix();
      float var12 = 0.96F + 0.04F * var9;
      var11.translate(this.width / 2.0F, this.height / 2.0F + (1.0F - var9) * 6.0F);
      var11.scale(var12, var12);
      var11.translate(-this.width / 2.0F, -this.height / 2.0F);
      int var13 = Math.round(255.0F * var9);

      for (int var14 = 0; var14 < 4; var14++) {
         int var15 = 7 - var14 * 2;
         Smooth.rect(
            context,
            this.px - var15,
            this.py - var15 + 3,
            this.pw + var15 * 2,
            this.ph + var15 * 2,
            12 + var15,
            new int[]{12, 20, 30, 42}[var14] * var13 / 255 << 24
         );
      }

      Smooth.rect(context, this.px, this.py, this.pw, this.ph, 12, withAlpha(Theme.panelSolid(242), var13));
      Smooth.outline(context, this.px, this.py, this.pw, this.ph, 12, withAlpha(352321535, var13));
      context.method_51439(this.textRenderer, Theme.bold(Theme.label(this.setting.name)), this.px + 12, this.py + 10, withAlpha(Theme.text(), var13), false);
      String var42 = this.setting.get().size() + " selected";
      context.method_51439(
         this.textRenderer,
         Theme.text(Theme.label(var42)),
         this.px + this.pw - 12 - this.textRenderer.getWidth(Theme.text(Theme.label(var42))),
         this.py + 10,
         withAlpha(lerp(-6383190, var10, 0.6F), var13),
         false
      );
      int var43 = this.px + 12;
      int var16 = this.py + 26;
      int var17 = this.pw - 24 - 74;
      byte var18 = 18;
      Smooth.rect(context, var43, var16, var17, var18, 9, withAlpha(452984831, var13));
      Smooth.outline(context, var43, var16, var17, var18, 9, withAlpha(this.search.isEmpty() ? 318767103 : var10 & 16777215 | -1610612736, var13));
      Object var19 = this.search.isEmpty() ? Theme.text(Theme.label("Search blocks...")) : Text.literal(this.search).setStyle(Theme.style());
      context.method_51439(this.textRenderer, (Text)var19, var43 + 9, var16 + 5, withAlpha(this.search.isEmpty() ? -8618872 : Theme.text(), var13), false);
      if (!this.search.isEmpty() && System.currentTimeMillis() / 530L % 2L == 0L) {
         int var20 = var43 + 10 + this.textRenderer.getWidth((StringVisitable)var19);
         context.fill(var20, var16 + 4, var20 + 1, var16 + 13, withAlpha(Theme.text(), var13));
      }

      int var44 = var43 + var17 + 6;
      byte var21 = 68;
      boolean var22 = mouseX >= var44 && mouseX < var44 + var21 && mouseY >= var16 && mouseY < var16 + var18;
      Smooth.rect(context, var44, var16, var21, var18, 9, withAlpha(this.onlySelected ? var10 & 16777215 | 1342177280 : (var22 ? 620756991 : 452984831), var13));
      Text var23 = Theme.text(Theme.label("Selected"));
      context.method_51439(
         this.textRenderer,
         var23,
         var44 + (var21 - this.textRenderer.getWidth(var23)) / 2,
         var16 + 5,
         withAlpha(this.onlySelected ? -1 : -4934466, var13),
         false
      );
      int var24 = this.px + 12 + (this.pw - 24 - this.columns * 22) / 2;
      int var25 = this.py + 54;
      int var26 = this.rows * 22;
      context.enableScissor(this.px + 2, var25 - 2, this.px + this.pw - 2, var25 + var26 + 2);
      Block var27 = null;
      int var28 = Math.max(0, (int)(this.shownScroll / 22.0F) * this.columns);

      for (int var29 = var28; var29 < this.shown.size(); var29++) {
         int var30 = var29 % this.columns;
         int var31 = var29 / this.columns;
         int var32 = var24 + var30 * 22;
         int var33 = var25 + var31 * 22 - Math.round(this.shownScroll);
         if (var33 > var25 + var26) {
            break;
         }

         Block var34 = this.shown.get(var29);
         boolean var35 = this.setting.contains(var34);
         boolean var36 = mouseX >= var32 && mouseX < var32 + 22 && mouseY >= var33 && mouseY < var33 + 22 && mouseY >= var25 && mouseY < var25 + var26;
         if (var36) {
            var27 = var34;
         }

         if (var35) {
            Smooth.rect(context, var32 + 1, var33 + 1, 20, 20, 6, withAlpha(var10 & 16777215 | 1426063360, var13));
            Smooth.outline(context, var32 + 1, var33 + 1, 20, 20, 6, withAlpha(var10 & 16777215 | -1073741824, var13));
         } else if (var36) {
            Smooth.rect(context, var32 + 1, var33 + 1, 20, 20, 6, withAlpha(486539263, var13));
         }

         if (var13 > 150) {
            context.drawItem(new ItemStack(var34.asItem()), var32 + 3, var33 + 3);
         }

         Integer var37 = this.setting.color(var34);
         if (var35 && var37 != null) {
            Smooth.rect(context, var32 + 22 - 8, var33 + 22 - 8, 6, 6, 3, withAlpha(0xFF000000 | var37, var13));
            Smooth.outline(context, var32 + 22 - 8, var33 + 22 - 8, 6, 6, 3, withAlpha(-1056964609, var13));
         }

         if (var34 == this.focused) {
            Smooth.outline(context, var32, var33, 22, 22, 7, withAlpha(-1, var13));
         }
      }

      context.disableScissor();
      if (this.shown.isEmpty()) {
         Text var45 = Theme.text(Theme.label(this.onlySelected ? "No blocks selected" : "Nothing found"));
         context.method_51439(
            this.textRenderer, var45, this.px + (this.pw - this.textRenderer.getWidth(var45)) / 2, var25 + var26 / 2 - 4, withAlpha(-8618872, var13), false
         );
      }

      float var46 = this.maxScroll();
      if (var46 > 0.0F) {
         int var48 = Math.max(18, Math.round(var26 * (var26 / (var26 + var46))));
         int var52 = var25 + Math.round((var26 - var48) * (this.shownScroll / var46));
         Smooth.rect(context, this.px + this.pw - 7, var52, 3, var48, 1, withAlpha(1090519039, var13));
      }

      int var47 = this.py + this.ph - 54 + 4;
      if (this.focused != null && this.setting.contains(this.focused)) {
         String var50 = this.focused.getName().getString();
         int var53 = this.paletteX(-1) - this.px - 12 - 6;

         while (var50.length() > 1 && this.textRenderer.getWidth(Theme.text(var50)) > var53) {
            var50 = var50.substring(0, var50.length() - 2) + "…";
         }

         context.method_51439(this.textRenderer, Theme.text(var50), this.px + 12, var47 + 4, withAlpha(Theme.text(), var13), false);
         Integer var55 = this.setting.color(this.focused);
         int var57 = this.paletteX(-1);
         byte var59 = 30;
         boolean var61 = mouseX >= var57 && mouseX < var57 + var59 && mouseY >= var47 && mouseY < var47 + 14 + 2;
         Smooth.rect(context, var57, var47, var59, 16, 7, withAlpha(var55 == null ? var10 & 16777215 | 1879048192 : (var61 ? 822083583 : 452984831), var13));
         Text var63 = Theme.text(Theme.label("Auto"));
         context.method_51439(this.textRenderer, var63, var57 + (var59 - this.textRenderer.getWidth(var63)) / 2, var47 + 4, withAlpha(-1, var13), false);

         for (int var38 = 0; var38 < PALETTE.length; var38++) {
            int var39 = this.paletteX(var38);
            boolean var40 = var55 != null && var55 == PALETTE[var38];
            boolean var41 = mouseX >= var39 && mouseX < var39 + 14 && mouseY >= var47 + 1 && mouseY < var47 + 1 + 14;
            Smooth.rect(context, var39, var47 + 1, 14, 14, 7, withAlpha(0xFF000000 | PALETTE[var38], var13));
            if (var40 || var41) {
               Smooth.outline(context, var39 - 2, var47 - 1, 18, 18, 9, withAlpha(var40 ? -1 : -1862270977, var13));
            }
         }
      } else {
         Text var49 = Theme.text(Theme.label("Right click a block to give it its own color"));
         context.method_51439(this.textRenderer, var49, this.px + 12, var47 + 4, withAlpha(-8618872, var13), false);
      }

      int var51 = this.py + this.ph - 24;
      Text var54 = var27 != null ? Theme.text(var27.getName().getString()) : Theme.text(Theme.label("Click to select"));
      context.method_51439(this.textRenderer, var54, this.px + 12, var51 + 5, withAlpha(var27 != null ? Theme.text() : -8618872, var13), false);
      byte var56 = 54;
      int var58 = this.px + this.pw - 12 - var56;
      boolean var60 = mouseX >= var58 && mouseX < var58 + var56 && mouseY >= var51 && mouseY < var51 + 18;
      Smooth.rect(context, var58, var51, var56, 18, 9, withAlpha(var10 & 16777215 | (var60 ? -805306368 : -1879048192), var13));
      Text var62 = Theme.bold(Theme.label("Done"));
      context.method_51439(this.textRenderer, var62, var58 + (var56 - this.textRenderer.getWidth(var62)) / 2, var51 + 5, withAlpha(-1, var13), false);
      byte var64 = 50;
      int var65 = var58 - var64 - 6;
      boolean var66 = mouseX >= var65 && mouseX < var65 + var64 && mouseY >= var51 && mouseY < var51 + 18;
      Smooth.rect(context, var65, var51, var64, 18, 9, withAlpha(var66 ? 822083583 : 452984831, var13));
      Text var67 = Theme.text(Theme.label("Clear"));
      context.method_51439(this.textRenderer, var67, var65 + (var64 - this.textRenderer.getWidth(var67)) / 2, var51 + 5, withAlpha(-1775634, var13), false);
      var11.popMatrix();
   }

   private int paletteX(int var1) {
      int var2 = this.px + this.pw - 12;
      int var3 = var2 - PALETTE.length * 18 - 34;
      return var1 < 0 ? var3 : var3 + 34 + var1 * 18;
   }

   private static int withAlpha(int var0, int var1) {
      int var2 = (var0 >>> 24) * Math.max(0, Math.min(255, var1)) / 255;
      return var2 << 24 | var0 & 16777215;
   }

   private static int lerp(int var0, int var1, float var2) {
      int var3 = var0 >> 16 & 0xFF;
      int var4 = var0 >> 8 & 0xFF;
      int var5 = var0 & 0xFF;
      int var6 = var1 >> 16 & 0xFF;
      int var7 = var1 >> 8 & 0xFF;
      int var8 = var1 & 0xFF;
      return 0xFF000000 | (int)(var3 + (var6 - var3) * var2) << 16 | (int)(var4 + (var7 - var4) * var2) << 8 | (int)(var5 + (var8 - var5) * var2);
   }

   @Override
   public boolean mouseClicked(double x, double y, int b) {
      return clique_BlockPickerScreen(dev.sober.compat.CliqueInput.de(x, y, b), dev.sober.compat.CliqueDuplo.checar(this, b));
   }

   public boolean clique_BlockPickerScreen(dev.sober.compat.CliqueInput var1, boolean var2) {
      this.layout();
      double var3 = var1.comp_4798();
      double var5 = var1.comp_4799();
      int var7 = this.py + 26;
      int var8 = this.pw - 24 - 74;
      int var9 = this.px + 12 + var8 + 6;
      if (var3 >= var9 && var3 < var9 + 68 && var5 >= var7 && var5 < var7 + 18) {
         this.onlySelected = !this.onlySelected;
         this.scroll = 0.0F;
         this.filter();
         UiSounds.click();
         return true;
      } else {
         int var10 = this.py + this.ph - 24;
         int var11 = this.px + this.pw - 12 - 54;
         int var12 = var11 - 56;
         if (var3 >= var11 && var3 < var11 + 54 && var5 >= var10 && var5 < var10 + 18) {
            this.close();
            return true;
         } else if (var3 >= var12 && var3 < var12 + 50 && var5 >= var10 && var5 < var10 + 18) {
            this.setting.clear();
            this.focused = null;
            this.filter();
            UiSounds.click();
            return true;
         } else {
            int var13 = this.py + this.ph - 54 + 4;
            if (this.focused != null && this.setting.contains(this.focused) && var5 >= var13 - 1 && var5 < var13 + 14 + 3) {
               int var14 = this.paletteX(-1);
               if (var3 >= var14 && var3 < var14 + 30) {
                  this.setting.setColor(this.focused, null);
                  UiSounds.click();
                  return true;
               }

               for (int var15 = 0; var15 < PALETTE.length; var15++) {
                  int var16 = this.paletteX(var15);
                  if (var3 >= var16 - 1 && var3 < var16 + 14 + 1) {
                     this.setting.setColor(this.focused, PALETTE[var15]);
                     UiSounds.click();
                     return true;
                  }
               }
            }

            int var21 = this.px + 12 + (this.pw - 24 - this.columns * 22) / 2;
            int var22 = this.py + 54;
            int var23 = this.rows * 22;
            if (var5 >= var22 && var5 < var22 + var23 && var3 >= var21 && var3 < var21 + this.columns * 22) {
               int var17 = (int)((var3 - var21) / 22.0);
               int var18 = (int)((var5 - var22 + this.shownScroll) / 22.0);
               int var19 = var18 * this.columns + var17;
               if (var19 >= 0 && var19 < this.shown.size()) {
                  Block var20 = this.shown.get(var19);
                  if (var1.method_74245() == 1) {
                     if (!this.setting.contains(var20)) {
                        this.setting.toggle(var20);
                     }

                     this.focused = var20;
                     UiSounds.click();
                  } else {
                     this.setting.toggle(var20);
                     this.focused = this.setting.contains(var20) ? var20 : null;
                     UiSounds.toggle(this.setting.contains(var20));
                     if (this.onlySelected) {
                        this.filter();
                     }
                  }
               }

               return true;
            } else if (!(var3 < this.px) && !(var3 > this.px + this.pw) && !(var5 < this.py) && !(var5 > this.py + this.ph)) {
               return super.mouseClicked(var1.comp_4798(), var1.comp_4799(), var1.method_74245());
            } else {
               this.close();
               return true;
            }
         }
      }
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      this.scroll = Math.max(0.0F, Math.min(this.maxScroll(), this.scroll - (float)verticalAmount * 22.0F * 2.0F));
      return true;
   }

   @Override
   public boolean keyPressed(int k, int s, int m) {
      return tecla_BlockPickerScreen(new dev.sober.compat.TeclaInput(k, s, m));
   }

   public boolean tecla_BlockPickerScreen(dev.sober.compat.TeclaInput var1) {
      int var2 = var1.comp_4795();
      if (var2 == 256) {
         if (!this.search.isEmpty()) {
            this.search = "";
            this.filter();
         } else {
            this.close();
         }

         return true;
      } else if (var2 == 259 && !this.search.isEmpty()) {
         this.search = this.search.substring(0, this.search.length() - 1);
         this.scroll = 0.0F;
         this.filter();
         return true;
      } else {
         return super.keyPressed(var1.comp_4795(), var1.comp_4796(), var1.comp_4797());
      }
   }

   @Override
   public boolean charTyped(char c, int m) {
      return caractere_BlockPickerScreen(new dev.sober.compat.CaractereInput(c, m));
   }

   public boolean caractere_BlockPickerScreen(dev.sober.compat.CaractereInput var1) {
      if (var1.method_74227() && this.search.length() < 32) {
         this.search = this.search + var1.method_74226();
         this.scroll = 0.0F;
         this.filter();
         return true;
      } else {
         return true;
      }
   }

   @Override
   public void close() {
      SoberClient.CONFIG.save();
      this.client.setScreen(this.parent);
   }
}
