package dusk.toys;

public final class Toys {
   private static final int INK = 2432820;
   private static final int CREAM = 16772555;
   private static final int GOLD = 16759877;
   private static final int RED = 14829894;
   private static final int ICE = 8975855;
   private static final int[] MAIN = new int[]{12349509, 16771308, 12286288, 16774884, 15234871, 3556456};
   private static final int[] TRIM = new int[]{8929830, 14981548, 7750445, 3617091, 7484717, 16755778};
   private static final int[] ACCENT = new int[]{16171659, 16756423, 16770238, 10478781, 16772046, 16315369};
   private static final int[] SIDES = new int[]{-1, 1};

   private static float sin(float a) {
      return (float)Math.sin(a);
   }

   public static void draw(Toys.Mesh m, int id, float t, float phase, float speed, float jump) {
      if (id >= 6) {
         holiday(m, id == 7, t, phase, speed, jump);
      } else {
         int base = MAIN[id];
         int dark = TRIM[id];
         int accent = ACCENT[id];
         float step = sin(phase) * speed * (1.0F - jump);
         float breath = sin(t * 2.7F + id);
         float stride = step * (id == 3 ? 0.88F : (id == 4 ? 0.66F : (id == 5 ? 0.96F : 0.78F)));
         float lift = (float)(8.0 * Math.cos(stride) + 4.56 * Math.abs(Math.sin(stride)) - 8.0) * (1.0F - jump) + jump * 1.36F;
         m.pivot(0.0F, lift, 0.0F, 0.0F, 0.0F, 0.0F);

         for (int s : SIDES) {
            m.pivot(s * 2.85F, 8.0F, 0.0F, s * stride + (s == 1 ? -0.86F : 0.48F) * jump, 0.0F, s * jump * 0.18F);
            m.box(0.0F, -3.0F, 0.0F, 4.6F, 6.0F, 4.8F, id == 0 ? base : dark);
            m.box(0.0F, -6.35F, 1.0F, 5.0F, 3.3F, 7.0F, base);
            m.box(0.0F, -7.45F, 1.0F, 5.15F, 1.1F, 7.12F, dark);
            m.box(0.0F, -6.0F, 4.55F, 3.4F, 1.45F, 0.5F, accent);
            m.end();
         }

         m.pivot(0.0F, 8.0F + 0.18F * breath, 0.0F, 0.0F, step * 0.13F, step * (id == 5 ? 0.2F : 0.05F));
         m.box(0.0F, 4.0F, 0.0F, 11.0F, 10.0F, 8.0F, base);
         m.box(0.0F, 3.0F, 4.0F, 7.0F, 6.0F, 1.0F, accent);
         if (id == 0) {
            m.box(0.0F, 2.0F, -4.5F, 4.0F, 4.0F, 3.0F, accent);
         } else {
            m.pivot(0.0F, 2.0F, -4.0F, 0.45F + 0.2F * breath + 0.3F * jump, 0.5F * sin(t * 3.0F) + 0.4F * step, 0.0F);
            if (id == 4) {
               m.box(0.0F, 0.0F, -4.0F, 5.0F, 5.0F, 9.0F, base);
               m.box(0.0F, 1.0F, -10.0F, 4.0F, 4.0F, 4.0F, 16772555);
            } else {
               m.box(0.0F, 0.0F, -1.0F, 4.0F, 4.0F, 4.0F, id == 3 ? dark : 16772555);
            }

            m.end();
         }

         for (int s : SIDES) {
            m.pivot(s * 7.3F, 7.0F, 0.0F, -s * stride - 0.28F * jump, 0.0F, s * (0.1F + jump * (id == 5 ? 1.55F : 1.03F) + breath * (id == 5 ? 0.25F : 0.05F)));
            m.box(0.0F, -3.0F, 0.0F, id == 5 ? 3.0F : 4.0F, 8.0F, 5.0F, id == 3 ? dark : base);
            m.box(0.0F, -6.0F, 0.0F, 4.4F, 3.7F, 5.4F, id == 3 ? dark : base);
            m.box(0.0F, -6.0F, 2.75F, 2.5F, 2.2F, 0.5F, accent);
            m.end();
         }

         m.pivot(0.0F, 9.0F, 0.0F, 0.045F * breath - 0.13F * jump, 0.115F * sin(t * 1.7F), -0.08F * step);
         m.box(0.0F, 6.0F, 0.0F, 15.0F, 11.0F, 12.0F, base);
         m.box(0.0F, 11.0F, 0.0F, 13.0F, 2.0F, 10.0F, base);

         for (int s : SIDES) {
            m.pivot(s * 5, 11.0F, 0.0F, 0.15F * step, 0.0F, -s * (0.18F + 0.09F * breath + 0.29F * jump));
            if (id == 1) {
               m.box(0.0F, 4.0F, 0.0F, 4.0F, 10.0F, 3.0F, base);
               m.box(0.0F, 4.0F, 1.55F, 2.0F, 7.0F, 1.0F, accent);
               m.box(0.0F, 9.0F, 0.0F, 3.0F, 1.0F, 3.0F, base);
            } else if (id == 2) {
               m.box(0.0F, 3.0F, 0.0F, 1.8F, 7.0F, 2.0F, dark);
               m.box(s * 1.5F, 3.0F, 0.0F, 4.0F, 1.7F, 2.0F, dark);
               m.box(s * 3, 4.0F, 0.0F, 1.5F, 3.0F, 2.0F, dark);
               m.box(s * 3, -2.0F, 0.0F, 5.0F, 3.0F, 3.0F, base);
               m.box(s * 3, -2.0F, 1.5F, 3.0F, 1.0F, 1.0F, accent);
            } else if (id != 4) {
               if (id != 5) {
                  m.box(s, 0.0F, 0.0F, 5.0F, 5.0F, 4.0F, id == 3 ? dark : base);
                  m.box(s, 0.0F, 2.0F, 3.0F, 3.0F, 1.0F, id == 3 ? 2432820 : 15901571);
               }
            } else {
               for (int i = 0; i < 3; i++) {
                  m.box(0.0F, 2 * i, 0.0F, 6 - i * 2, 2.0F, 4.0F, i == 2 ? dark : base);
               }

               m.box(0.0F, 1.0F, 2.0F, 3.0F, 2.0F, 1.0F, 16772555);
            }

            m.end();
            if (id == 3 || id == 5) {
               m.box(s * 3.45F, 5.0F, 6.0F, 6.0F, 7.0F, 1.0F, id == 3 ? dark : 16772555);
            }

            if (id == 4) {
               m.box(s * 4, 3.0F, 6.0F, 6.0F, 4.0F, 1.0F, 16772555);
            }

            m.box(s * 5, 4.0F, 6.7F, 2.0F, 1.0F, 1.0F, 15962515);
            float eye = sin(t * 3.0F + id) > 0.991F ? 0.55F : 2.7F;
            m.box(s * 3.65F, 6.5F, 7.0F, 2.25F, eye, 1.0F, 2432820);
            if (eye > 1.0F) {
               m.box(s * 3.65F - 0.4F, 7.1F, 7.55F, 0.85F, 0.85F, 0.4F, 16777215);
            }
         }

         if (id == 5) {
            m.box(0.0F, 5.0F, 7.6F, 4.0F, 2.0F, 3.0F, 16759877);
            m.box(0.0F, 4.0F, 8.0F, 3.0F, 1.0F, 2.0F, dark);
         } else {
            m.box(0.0F, 3.6F, 7.0F, 6.0F, 4.0F, 3.0F, id == 0 ? accent : 16772555);
            m.box(0.0F, 4.8F, 8.7F, 3.0F, 2.0F, id == 2 ? 2.0F : 1.0F, id == 2 ? 14829894 : (id == 1 ? dark : 2432820));
            m.box(0.0F, 3.5F, 8.6F, 0.6F, 1.4F, 0.45F, 2432820);

            for (int s : SIDES) {
               m.box(s * 0.8F, 2.9F, 8.6F, 1.4F, 0.5F, 0.45F, 2432820);
            }

            if (id == 1) {
               m.box(0.0F, 2.1F, 8.6F, 1.6F, 1.1F, 0.7F, 16777215);
            }
         }

         m.end();
         m.end();
         m.end();
      }
   }

   private static void holiday(Toys.Mesh m, boolean elf, float t, float phase, float speed, float jump) {
      int coat = elf ? 2458194 : 13118777;
      int fur = elf ? 14829894 : 16775146;
      int skin = 16760721;
      int boot = 3548728;
      float breath = sin(t * 3.0F);
      float step = sin(phase) * speed * (1.0F - jump);
      float stride = step * (elf ? 0.89F : 0.72F);
      float lift = (float)(8.0 * Math.cos(stride) + 4.56 * Math.abs(Math.sin(stride)) - 8.0) * (1.0F - jump) + jump * 1.36F;
      m.pivot(0.0F, lift, 0.0F, 0.0F, 0.0F, 0.0F);

      for (int s : SIDES) {
         m.pivot(s * 2.85F, 8.0F, 0.0F, s * stride + (s == 1 ? -0.86F : 0.48F) * jump, 0.0F, s * jump * 0.18F);
         m.box(0.0F, -3.0F, 0.0F, 4.6F, 6.0F, 5.0F, elf ? 16772555 : coat);
         if (elf) {
            for (int i = 1; i < 4; i++) {
               m.box(0.0F, -i * 1.5F, 0.0F, 4.7F, 0.8F, 5.1F, 14829894);
            }
         }

         m.box(0.0F, -6.4F, 1.0F, 5.0F, 3.2F, 7.12F, boot);
         m.box(0.0F, -5.0F, 0.0F, 5.2F, 1.1F, 5.6F, elf ? coat : fur);
         if (elf) {
            m.box(0.0F, -5.8F, 4.3F, 1.6F, 1.6F, 1.6F, 16759877);
         }

         m.end();
      }

      m.pivot(0.0F, 8.0F + 0.16F * breath, 0.0F, 0.0F, step * 0.13F, step * 0.06F);
      float w = elf ? 10.0F : 13.0F;
      m.box(0.0F, 4.0F, 0.0F, w, 10.0F, 9.0F, coat);
      m.box(0.0F, 0.0F, 0.0F, w + 0.4F, 1.8F, 9.4F, fur);
      m.box(0.0F, 4.0F, 4.6F, 1.6F, 8.0F, 1.0F, fur);
      m.box(0.0F, 2.5F, 0.0F, w + 0.6F, 2.0F, 10.0F, boot);
      m.box(0.0F, 2.5F, 5.3F, 3.8F, 2.8F, 1.0F, 16759877);
      m.box(0.0F, 2.5F, 5.9F, 2.0F, 1.4F, 0.3F, boot);

      for (int s : SIDES) {
         m.pivot(s * (w / 2.0F + 1.6F), 7.0F, 0.0F, -s * stride - 0.34F * jump, 0.0F, s * (0.12F + 0.07F * breath + jump * (elf ? 1.48F : 1.1F)));
         m.box(0.0F, -2.0F, 0.0F, 4.0F, 7.0F, 5.0F, coat);
         m.box(0.0F, -5.0F, 0.0F, 4.5F, 2.0F, 5.5F, fur);
         m.box(0.0F, -7.0F, 0.0F, 4.0F, 3.0F, 4.0F, elf ? 14829894 : boot);
         m.end();
      }

      m.pivot(0.0F, 9.0F, 0.0F, 0.04F * breath - 0.13F * jump, 0.1F * sin(t * 2.0F), -0.09F * step);
      m.box(0.0F, 6.0F, 0.0F, 15.0F, 11.0F, 12.0F, skin);
      m.box(0.0F, 7.0F, -4.0F, 15.4F, 9.0F, 5.0F, elf ? 10242341 : fur);

      for (int s : SIDES) {
         if (elf) {
            m.pivot(s * 7, 6.0F, 0.0F, 0.0F, 0.0F, s * (0.47F + breath * 0.08F));
            m.box(s * 1.5F, 0.0F, 0.0F, 4.0F, 3.0F, 2.0F, skin);
            m.box(s * 4, 0.0F, 0.0F, 2.0F, 1.6F, 2.0F, skin);
            m.end();
            m.box(s * 5, 9.0F, 6.0F, 4.0F, 2.0F, 1.0F, 10242341);
         } else {
            m.box(s * 6, 3.0F, 6.0F, 3.0F, 5.0F, 2.0F, fur);
            m.box(s * 3.6F, 8.0F, 6.0F, 3.5F, 1.0F, 1.0F, fur);
         }

         m.box(s * 3.6F, 6.4F, 6.5F, 2.0F, 2.2F, 1.0F, 2432820);
         m.box(s * 3.6F - 0.4F, 7.0F, 7.1F, 0.8F, 0.8F, 0.4F, 16777215);
         m.box(s * 4.8F, 4.6F, 7.0F, 2.0F, 1.0F, 1.0F, 15892856);
      }

      if (!elf) {
         for (int i = 0; i < 3; i++) {
            m.box(0.0F, 2 - 2 * i, 6.0F, 13 - 3 * i, 2.4F, 3.0F, fur);
         }

         m.box(0.0F, 3.5F, 7.0F, 10.0F, 2.0F, 2.0F, 16777215);
      }

      m.box(0.0F, 4.8F, 7.0F, 2.6F, 1.8F, 2.6F, 15566692);
      m.box(0.0F, 2.5F, elf ? 6.2F : 7.7F, 2.8F, 0.7F, 0.6F, 8533043);
      m.box(0.0F, 10.8F, 0.0F, 16.0F, 2.6F, 13.0F, fur);
      m.box(0.0F, 13.0F, 0.0F, 13.0F, 3.0F, 11.0F, coat);
      m.pivot(0.0F, 14.0F, 0.0F, 0.2F * step, 0.0F, 0.1F * breath + 0.25F * jump);

      for (int i = 0; i < 4; i++) {
         m.box(i * 1.7F, i * 1.3F, 0.0F, 10 - i * 2, 2.0F, 9 - i * 2, coat);
      }

      m.box(8.0F, 3.0F, 0.0F, 3.5F, 3.5F, 3.5F, elf ? 16759877 : fur);
      m.end();
      m.end();
      m.end();
      m.end();
   }

   public interface Mesh {
      void pivot(float var1, float var2, float var3, float var4, float var5, float var6);

      void end();

      void box(float var1, float var2, float var3, float var4, float var5, float var6, int var7);
   }
}
