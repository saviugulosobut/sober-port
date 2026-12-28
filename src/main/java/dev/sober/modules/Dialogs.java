package dev.sober.modules;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;

// EM ESPERA: diálogos de servidor não existem na 1.21.1. current() sempre devolve null.
// Código original (e DialogScreenAccessor): commit 7743c500.
final class Dialogs {
   private Dialogs() {
   }

   static Dialogs.View current(MinecraftClient mc) {
      return null;
   }

   static String visibleText(Text component) {
      StringBuilder out = new StringBuilder();
      appendVisible(component, out);
      return out.toString();
   }

   private static void appendVisible(Text component, StringBuilder out) {
      component.getContent().visit(text -> {
         out.append(text);
         return Optional.empty();
      });

      for (Text sibling : component.getSiblings()) {
         appendVisible(sibling, out);
      }
   }

   static boolean press(MinecraftClient mc, Dialogs.View view, Dialogs.Button button, Map<String, String> text) {
      return false;
   }

   static void close(MinecraftClient mc) {
   }

   private static boolean isGreen(int rgb) {
      int r = rgb >> 16 & 0xFF;
      int g = rgb >> 8 & 0xFF;
      int b = rgb & 0xFF;
      return g >= 192 && r < 144 && b < 144;
   }

   record Button(Object raw, String label, String key, Text component) {
      boolean green() {
         boolean[] found = new boolean[]{false};
         this.component.visit((style, text) -> {
            TextColor color = style.getColor();
            if (!text.isBlank() && color != null && Dialogs.isGreen(color.getRgb())) {
               found[0] = true;
            }

            return Optional.empty();
         }, Style.EMPTY);
         return found[0];
      }
   }

   record View(Object dialog, String title, List<Dialogs.Button> buttons, List<String> body, List<String> textInputs, List<ItemStack> items) {
      Dialogs.Button find(Predicate<Dialogs.Button> test) {
         for (Dialogs.Button button : this.buttons) {
            if (test.test(button)) {
               return button;
            }
         }

         return null;
      }

      Dialogs.Button labelled(String... words) {
         for (String word : words) {
            String wanted = ServerText.key(word);
            Dialogs.Button exact = this.find(button -> button.key().equals(wanted));
            if (exact != null) {
               return exact;
            }
         }

         for (String wordx : words) {
            String wanted = ServerText.key(wordx);
            Dialogs.Button partial = this.find(button -> button.key().contains(wanted));
            if (partial != null) {
               return partial;
            }
         }

         return null;
      }

      boolean titled(String text) {
         return this.title.contains(text);
      }

      String describe() {
         List<String> labels = new ArrayList<>();

         for (Dialogs.Button button : this.buttons) {
            if (!button.label().isBlank()) {
               labels.add(button.label());
            }

            if (labels.size() >= 12) {
               break;
            }
         }

         return "'" + this.title + "' buttons: " + (labels.isEmpty() ? "(none)" : String.join(", ", labels));
      }
   }
}
