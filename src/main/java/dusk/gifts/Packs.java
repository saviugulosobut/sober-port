package dusk.gifts;

import dev.sober.gui.MenuFace;
import dusk.cord.LobbyGlass;
import java.util.ArrayList;
import java.util.Random;
import net.minecraft.class_10799;
import net.minecraft.class_11909;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;

public final class Packs {
   private static final String[] names = PackLoot.names;
   private double soundAt;
   private final double[] tears = new double[16];
   private int previous = -1;
   private static final Identifier glass = Identifier.of("sobercord", "textures/toys/dark.png");
   private static final Identifier[] box = new Identifier[3];
   private static final int[] color;
   private static final Packs pane;
   private static final Identifier[] lids;
   private static final Identifier[] open;
   private static Screen owner;
   private static float left;
   private static float top;
   private static float right;
   private static float bottom;
   private final ArrayList<Packs.Scrap> scraps = new ArrayList<>();
   private final Random random = new Random();

   private static void sound(SoundEvent e, float pitch, float gain) {
      MinecraftClient.getInstance().getSoundManager().method_4873(PositionedSoundInstance.master(e, pitch, gain));
   }

   public static void reset() {
      owner = null;
   }

   public static boolean press(Screen s, class_11909 e) {
      if (s != owner || e.method_74245() != 0 || e.comp_4798() < left || e.comp_4798() >= right || e.comp_4799() < top || e.comp_4799() >= bottom) {
         return false;
      } else if (PackLoot.reel.phase != 1 && PackLoot.reel.phase != 2) {
         PackLoot.reel.spin(clock());
         return true;
      } else {
         return false;
      }
   }

   private static double clock() {
      return System.nanoTime() * 1.0E-9;
   }

   private static boolean in(double x, double y, int a, int b, int w, int h) {
      return x >= a && x < a + w && y >= b && y < b + h;
   }

   private static void label(DrawContext g, String s, int x, int y, int c) {
      MenuFace.centered(g, s, x, y, c);
   }

   private static void card(DrawContext g, int x, int y, int w, int h, boolean on) {
      if (h > 25) {
         dev.sober.compat.Matriz2D.of(g).pushMatrix();
         dev.sober.compat.Matriz2D.of(g).translate(x, y);
         dev.sober.compat.Matriz2D.of(g).scale(w / 240.0F, 1.0F);
         LobbyGlass.lens(g, 0, 0, 240, h);
         dev.sober.compat.Matriz2D.of(g).popMatrix();
      }

      int r = Math.min(9, h / 2);

      for (int j = 0; j < 3; j++) {
         for (int i = 0; i < 3; i++) {
            int dx = i == 0 ? 0 : (i == 1 ? r : w - r);
            int dy = j == 0 ? 0 : (j == 1 ? r : h - r);
            int dw = i == 1 ? w - r * 2 : r;
            int dh = j == 1 ? h - r * 2 : r;
            if (dw > 0 && dh > 0) {
               g.method_25293(class_10799.field_56883, glass, x + dx, y + dy, i * 40.0F, j * 40.0F, dw, dh, 40, 40, 120, 120, on ? -1 : -813135736);
            }
         }
      }
   }

   private static void chip(DrawContext g, String text, int x, int y, int w, boolean on) {
      card(g, x, y, w, 19, on);
      label(g, text, x + w / 2, y + 6, on ? -1 : -2171170);
   }

   private void spray(double t, float x, float y, int n, int c) {
      for (int i = 0; i < n; i++) {
         this.scraps.add(new Packs.Scrap(t, x, y, this.random.nextFloat(-100.0F, 100.0F), this.random.nextFloat(-148.0F, -32.0F), i % 5 == 0 ? -10121 : c));
      }
   }

   private void particles(DrawContext g, double t) {
      this.scraps.removeIf(px -> t - px.time > 0.8);

      for (Packs.Scrap p : this.scraps) {
         float f = (float)(t - p.time);
         dev.sober.compat.Matriz2D.of(g).pushMatrix();
         dev.sober.compat.Matriz2D.of(g).translate(p.x + p.vx * f, p.y + p.vy * f + 180.0F * f * f);
         dev.sober.compat.Matriz2D.of(g).rotate(f * 12.0F + p.vx);
         g.fill(-2, -1, 3, 2, p.tint);
         g.fill(-2, -1, 2, 0, 2013265919);
         dev.sober.compat.Matriz2D.of(g).popMatrix();
      }
   }

   private void prize(DrawContext g, int i, int x, int y, int w, int h) {
      int tw = Reel.foil(i) ? 128 : 2048;
      int th = tw == 128 ? 128 : 1024;
      g.fill(x - 1, y - 1, x + w + 1, y + h + 1, -1);
      g.method_25293(class_10799.field_56883, PackLoot.tex(i), x, y, 0.0F, 0.0F, w, h, tw, th, tw, th, -1);
   }

   private void present(DrawContext g, int i, float x, float y, float size, int torn) {
      dev.sober.compat.Matriz2D.of(g).pushMatrix();
      dev.sober.compat.Matriz2D.of(g).translate(x, y);
      dev.sober.compat.Matriz2D.of(g).scale(size / 96.0F, size / 96.0F);
      if (torn == 0) {
         g.method_25290(class_10799.field_56883, box[i], -48, -48, 0.0F, 0.0F, 96, 96, 96, 96);
         double phase = clock() * 2.9 + i * 2;

         for (int star = 0; star < 3; star++) {
            int sx = star == 0 ? -23 : (star == 1 ? 21 : 0);
            int sy = star == 2 ? -24 : 9;
            int z = (int)(3.7 * Math.max(0.0, Math.sin(phase + star * 2)));
            if (z > 0) {
               g.fill(sx - z, sy, sx + z + 1, sy + 1, -1);
               g.fill(sx, sy - z, sx + 1, sy + z + 1, -1);
            }
         }
      } else {
         g.method_25290(class_10799.field_56883, open[i], -48, -48, 0.0F, 0.0F, 96, 96, 96, 96);

         for (int k = 0; k < 16; k++) {
            int l = k * 6 - 48;
            if ((torn & 1 << k) == 0) {
               g.method_25290(class_10799.field_56883, box[i], l, -48, k * 6.0F, 0.0F, 6, 96, 96, 96);
            } else if (k > 0 && k < 15) {
               int edge = 13 + k * 7 % 12;
               float f = (float)((clock() - this.tears[k]) / 0.19);
               if (f >= 0.0F && f < 1.0F) {
                  dev.sober.compat.Matriz2D.of(g).pushMatrix();
                  dev.sober.compat.Matriz2D.of(g).translate(l + 3.0F, -9.0F);
                  dev.sober.compat.Matriz2D.of(g).translate((k < 8 ? -1 : 1) * f * 13.0F, -f * 18.0F);
                  dev.sober.compat.Matriz2D.of(g).rotate((k < 8 ? -1 : 1) * f * 0.7F);
                  dev.sober.compat.Matriz2D.of(g).scale(1.0F - f * 0.78F, 1.0F - f);
                  g.method_25290(class_10799.field_56883, box[i], -3, -39, l + 48.0F, 0.0F, 6, edge + 48, 96, 96);
                  dev.sober.compat.Matriz2D.of(g).popMatrix();
               }

               for (int j = 0; j < 3; j++) {
                  int ox = l + j * 2;
                  int oy = edge + (j == 1 ? -2 : 1);
                  g.fill(ox, oy, ox + 2, oy + 3, -4129);
                  g.method_25290(class_10799.field_56883, box[i], ox, oy + 3, ox + 48.0F, oy + 51.0F, 2, 45 - oy, 96, 96);
               }
            }
         }
      }

      dev.sober.compat.Matriz2D.of(g).popMatrix();
   }

   public static void draw(Screen s, DrawContext g, int x, int y, int w, int h, int mx, int my) {
      if (w > 0 && h > 0) {
         float scale = Math.min(w / 330.0F, h / 180.0F);
         float x0 = x + w * 0.5F;
         float y0 = y + h * 0.5F;
         g.enableScissor(x, y, x + w, y + h);
         dev.sober.compat.Matriz2D.of(g).pushMatrix();
         dev.sober.compat.Matriz2D.of(g).translate(x0, y0);
         dev.sober.compat.Matriz2D.of(g).scale(scale, scale);
         dev.sober.compat.Matriz2D.of(g).translate(-165.0F, -90.0F);
         dev.sober.compat.Matriz2D mat = dev.sober.compat.Matriz2D.of(g);
         left = mat.m20() + 110.0F * mat.m00();
         right = mat.m20() + 220.0F * mat.m00();
         top = mat.m21() + 153.0F * mat.m11();
         bottom = mat.m21() + 172.0F * mat.m11();
         owner = s;
         pane.paint(g, (mx - x0) / scale + 165.0F, (my - y0) / scale + 90.0F);
         dev.sober.compat.Matriz2D.of(g).popMatrix();
         g.disableScissor();
      }
   }

   private void paint(DrawContext g, double x, double y) {
      double t = clock();
      double pos = PackLoot.reel.offset(t);
      int win = PackLoot.reel.stop % 3;
      card(g, 1, 1, 328, 178, false);
      if (this.previous != PackLoot.reel.phase) {
         if (PackLoot.reel.phase == 2) {
            sound(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 1.25F, 0.45F);
         }

         this.previous = PackLoot.reel.phase;
      }

      if (PackLoot.reel.phase == 2) {
         int before = PackLoot.reel.wrap.torn;
         int count = PackLoot.reel.tear(t, (x - 165.0) * 0.89, (y - 82.0) * 0.89);
         if (count > 0) {
            for (int k = 0; k < 16; k++) {
               if (((before ^ PackLoot.reel.wrap.torn) & 1 << k) != 0) {
                  this.tears[k] = t;
               }
            }

            this.spray(t, (float)x, (float)y, count * 5, color[win]);
            if (t > this.soundAt) {
               sound(SoundEvents.BLOCK_WOOL_BREAK, 1.15F + PackLoot.reel.wrap.progress() * 0.04F, 0.32F);
               this.soundAt = t + 0.085;
            }
         }

         if (PackLoot.reel.phase == 3) {
            this.spray(t, 165.0F, 88.0F, 54, color[win]);
            this.spray(t, 165.0F, 80.0F, 17, -5458);
            sound(SoundEvents.ITEM_BUNDLE_DROP_CONTENTS, 1.3F, 0.6F);
            sound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1.55F, 0.38F);
         }
      }

      double age = t - PackLoot.reel.start;
      label(g, PackLoot.reel.phase == 3 ? names[PackLoot.reel.won] : "Packs", 165, 10, -1);
      g.enableScissor(6, 21, 324, 134);
      if (PackLoot.reel.phase < 3) {
         float focus = PackLoot.reel.phase == 2 ? (float)(1.0 - Math.pow(1.0 - Math.min(1.0, age / 0.32), 3.0)) : 0.0F;

         for (int kx = (int)Math.floor(pos) - 3; kx <= (int)Math.floor(pos) + 3; kx++) {
            double d = kx - pos;
            double dist = Math.abs(d);
            if (!(dist > 3.1)) {
               boolean center = focus > 0.0F && kx == PackLoot.reel.stop;
               float u = 165.0F + (float)d * (65.0F + focus * 34.0F);
               float v = 79.0F + (float)(Math.sin(2.7 * t + kx) * 2.0 * (1.0F - focus)) + 3.0F * focus;
               float size = 52.0F + (float)(25.0 * Math.exp(-3.0 * d * d)) + (center ? 27 : -16) * focus;
               double elapsed = t - PackLoot.reel.lastTear;
               if (center) {
                  u += 5.0F * (float)(Math.sin(95.0 * elapsed) * Math.exp(-13.0 * elapsed));
               }

               dev.sober.compat.Matriz2D.of(g).pushMatrix();
               dev.sober.compat.Matriz2D.of(g).translate(u, v);
               dev.sober.compat.Matriz2D.of(g)
                  .rotate(
                     (float)(0.07 * Math.sin(t * 3.0 + kx) * (1.0F - focus) + (center ? 0.15 * Math.sin(90.0 * elapsed) * Math.exp(-12.0 * elapsed) : 0.0))
                  );
               this.present(g, Math.floorMod(kx, 3), 0.0F, 0.0F, size, center ? PackLoot.reel.wrap.torn : 0);
               dev.sober.compat.Matriz2D.of(g).popMatrix();
            }
         }

         if (PackLoot.reel.phase < 2) {
            for (int n = 0; n < 6; n++) {
               g.fill(159 + n, 25 + n, 172 - n, 26 + n, -328966);
            }

            for (int n = 0; n < 6; n++) {
               g.fill(159 + n, 131 - n, 172 - n, 132 - n, -328966);
            }
         }
      } else {
         float rise = (float)(1.0 - Math.pow(1.0 - Math.min(1.0, age / 0.68), 3.0));
         dev.sober.compat.Matriz2D.of(g).pushMatrix();
         dev.sober.compat.Matriz2D.of(g).translate(165.0F, 82.0F + 12.0F * rise);
         float z = 1.08F - 0.26F * rise;
         dev.sober.compat.Matriz2D.of(g).scale(z, z);
         g.method_25290(class_10799.field_56883, open[win], -48, -48, 0.0F, 0.0F, 96, 96, 96, 96);
         dev.sober.compat.Matriz2D.of(g).popMatrix();
         if (age < 0.8) {
            dev.sober.compat.Matriz2D.of(g).pushMatrix();
            dev.sober.compat.Matriz2D.of(g).translate(165.0F - 124.0F * rise, 82.0F - (float)(40.0 * Math.sin(age * 5.0)));
            dev.sober.compat.Matriz2D.of(g).rotate((float)(-age * 6.0));
            float q = (float)(1.08 * (1.0 - age / 0.8));
            dev.sober.compat.Matriz2D.of(g).scale(q, q);
            g.method_25290(class_10799.field_56883, lids[win], -48, -48, 0.0F, 0.0F, 96, 96, 96, 96);
            dev.sober.compat.Matriz2D.of(g).popMatrix();
         }

         dev.sober.compat.Matriz2D.of(g).pushMatrix();
         dev.sober.compat.Matriz2D.of(g).translate(165.0F, 90.0F - 37.0F * rise + (float)Math.sin(age * 3.0) * 2.0F);
         float kxx = rise + 0.12F * (float)Math.sin(10.0 * age) * (float)Math.exp(-2.0 * age);
         dev.sober.compat.Matriz2D.of(g).scale(kxx, kxx);
         if (Reel.foil(PackLoot.reel.won)) {
            dev.sober.compat.Matriz2D.of(g).rotate(0.7854F + 0.07F * (float)Math.sin(age * 2.0));
            this.prize(g, PackLoot.reel.won, -18, -18, 36, 36);
         } else {
            this.prize(g, PackLoot.reel.won, -49, -24, 98, 48);
         }

         dev.sober.compat.Matriz2D.of(g).popMatrix();
      }

      this.particles(g, t);
      g.disableScissor();

      label(g, switch (PackLoot.reel.phase) {
         case 0 -> "Spin for a glint or sky";
         case 1 -> "Spinning...";
         case 2 -> "Sweep across the wrapping";
         default -> Reel.foil(PackLoot.reel.won) ? "Saved to Custom Glint" : "Saved to Custom Sky";
      }, 165, 138, -1);
      if (PackLoot.reel.phase == 2) {
         g.fill(110, 160, 220, 163, 1358954495);
         g.fill(110, 160, 110 + PackLoot.reel.wrap.progress() * 110 / 14, 163, -1);
      } else if (PackLoot.reel.phase != 1) {
         chip(g, PackLoot.reel.phase == 3 ? "Spin again" : "Spin", 110, 153, 110, in(x, y, 110, 153, 110, 19));
      }
   }

   static {
      for (int i = 0; i < 3; i++) {
         box[i] = Identifier.of("sobercord", "textures/packs/box" + i + ".png");
      }

      color = new int[]{-48056, -6497482, -11297793};
      pane = new Packs();
      lids = new Identifier[3];
      open = new Identifier[3];

      for (int i = 0; i < 3; i++) {
         lids[i] = Identifier.of("sobercord", "textures/packs/lid" + i + ".png");
         open[i] = Identifier.of("sobercord", "textures/packs/open" + i + ".png");
      }
   }

   private record Scrap(double time, float x, float y, float vx, float vy, int tint) {
   }
}
