package dev.sober.gui;

import dev.sober.module.Module;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

/** Avisos em cartoes no canto da tela. Versao leve: sem animacao, blur ou shimmer. */
public final class Notifications {
   private static final int WIDTH = 170;
   private static final int HEIGHT = 26;
   private static final int MAX_VISIBLE = 3;
   private static final long DURATION_MS = 2500L;
   private static final List<Notifications.Entry> ENTRIES = new ArrayList<>();

   static {
      HudRenderCallback.EVENT.register((context, tick) -> render(context));
   }

   private Notifications() {
   }

   public static void push(String title, String message, Notifications.Type type) {
      MinecraftClient mc = MinecraftClient.getInstance();
      mc.execute(() -> {
         // Mesmo titulo substitui o aviso anterior em vez de empilhar
         ENTRIES.removeIf(entry -> entry.title.equals(title));
         ENTRIES.add(new Notifications.Entry(title, message, type, System.currentTimeMillis() + DURATION_MS));
         while (ENTRIES.size() > MAX_VISIBLE) {
            ENTRIES.remove(0);
         }
      });
   }

   public static void toggled(Module module) {
      if (!(module instanceof dev.sober.module.BusModule bus) || bus.notificationsOn()) {
         push(module.name, module.isActive() ? "ligado" : "desligado", module.isActive() ? Notifications.Type.SUCCESS : Notifications.Type.INFO);
      }
   }

   public static void render(DrawContext context) {
      render(context, false);
   }

   public static void render(DrawContext context, boolean onScreen) {
      MinecraftClient mc = MinecraftClient.getInstance();
      long now = System.currentTimeMillis();
      ENTRIES.removeIf(entry -> entry.until <= now);
      if (ENTRIES.isEmpty() || (!onScreen && (mc.currentScreen != null || mc.options.hudHidden))) {
         return;
      }

      TextRenderer font = mc.textRenderer;
      int x = mc.getWindow().getScaledWidth() - WIDTH - 4;
      int y = 4;

      for (Notifications.Entry entry : ENTRIES) {
         context.fill(x, y, x + WIDTH, y + HEIGHT, 0xD0101014);
         context.fill(x, y, x + 2, y + HEIGHT, entry.type.color == 0 ? 0xFFD5D9DE : entry.type.color);
         context.drawTextWithShadow(font, font.trimToWidth(entry.title, WIDTH - 12), x + 7, y + 4, 0xFFFFFFFF);
         context.drawTextWithShadow(font, font.trimToWidth(entry.message, WIDTH - 12), x + 7, y + 15, 0xFFAAAAAA);
         y += HEIGHT + 3;
      }
   }

   private static final class Entry {
      final String title;
      final String message;
      final Notifications.Type type;
      final long until;

      Entry(String title, String message, Notifications.Type type, long until) {
         this.title = title;
         this.message = message;
         this.type = type;
         this.until = until;
      }
   }

   public static enum Type {
      INFO(0),
      SUCCESS(-11746422),
      WARNING(-1525686),
      ERROR(-2075307);

      final int color;

      private Type(int color) {
         this.color = color;
      }
   }
}
