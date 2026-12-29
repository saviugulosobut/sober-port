package dev.sober.gui;

import dev.sober.module.Module;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.OrderedText;
import net.minecraft.util.Identifier;

public final class Notifications {
   private static final int WIDTH = 228;
   private static final int MAX_VISIBLE = 3;
   private static final float OPEN = 0.55F;
   private static final float CLOSE = 0.38F;
   private static final String BOLD = "inter-bold.ttf";
   private static final String REG = "inter-regular.ttf";

   private Notifications() {
   }

   public static void push(String var0, String var1, Notifications.Type var2) {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc.player != null) {
         boolean chat = var2 == Notifications.Type.WARNING || var2 == Notifications.Type.ERROR;
         mc.player.sendMessage(net.minecraft.text.Text.literal("[" + var0 + "] " + var1), !chat);
      }
   }

   public static void toggled(Module var0) {
      if (!(var0 instanceof dev.sober.module.BusModule bus) || bus.notificationsOn()) {
         push(var0.name, var0.isActive() ? "ligado" : "desligado", Notifications.Type.INFO);
      }
   }

   private static void add(Notifications.Entry var0) {
   }

   private static void sound(MinecraftClient var0, Module var1, Notifications.Type var2) {
   }

   private static float clamp(float var0) {
      return 0.0F;
   }

   private static float easeOutCubic(float var0) {
      return 0.0F;
   }

   private static float spring(float var0) {
      return 0.0F;
   }

   private static int withAlpha(int var0, float var1) {
      return 0;
   }

   public static void render(DrawContext var0) {
   }

   public static void render(DrawContext var0, boolean var1) {
   }

   private static void drawToggle(DrawContext var0, Notifications.Entry var1, int var2, int var3, int var4, float var5) {
   }

   private static void drawMessage(
      DrawContext var0, TextRenderer var1, Notifications.Entry var2, List<OrderedText> var3, int var4, int var5, int var6, float var7
   ) {
   }

   private static final class Entry {
      final String title;
      final String message;
      final Notifications.Type type;
      final float duration;
      float age;
      float shownY = 6.0F;
      float flip = 1.0F;
      float bump;
      int count = 1;
      boolean toggle;
      boolean on;
      Identifier icon;

      Entry(String var1, String var2, Notifications.Type var3, float var4) {
         this.title = var1;
         this.message = var2;
         this.type = var3;
         this.duration = var4;
      }
   }

   public static enum Type {
      INFO(0),
      SUCCESS(-11746422),
      WARNING(-1525686),
      ERROR(-2075307);

      final int color;

      private Type(int var3) {
         this.color = var3;
      }
   }
}
