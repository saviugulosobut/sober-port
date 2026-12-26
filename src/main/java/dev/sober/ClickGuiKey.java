package dev.sober;

import dev.sober.gui.MenuOptions;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.class_304.class_11900;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.InputUtil.Key;
import net.minecraft.client.util.InputUtil.Type;
import net.minecraft.util.Identifier;

public final class ClickGuiKey {
   private static KeyBinding binding;
   private static Key lastBound;
   private static int lastModuleKey;

   private ClickGuiKey() {
   }

   public static void register() {
      binding = KeyBindingHelper.registerKeyBinding(
         new KeyBinding("key.sober.clickgui", Type.KEYSYM, 344, class_11900.method_74698(Identifier.of("sober", "main")))
      );
   }

   public static void sync(MinecraftClient var0) {
      MenuOptions var1 = SoberClient.MODULES.get(MenuOptions.class);
      if (binding != null && var1 != null) {
         push(var0, var1.getKey());
      }
   }

   public static void tick(MinecraftClient var0) {
      while (binding.wasPressed()) {
         if (var0.currentScreen == null) {
            SoberClient.MENU.onEnable();
         }
      }
   }

   private static void push(MinecraftClient var0, int var1) {
      Key var2 = var1 < 0 ? InputUtil.UNKNOWN_KEY : Type.KEYSYM.createFromCode(var1);
      lastModuleKey = var1;
      lastBound = var2;
      if (!KeyBindingHelper.getBoundKeyOf(binding).equals(var2)) {
         binding.setBoundKey(var2);
         KeyBinding.updateKeysByCode();
         if (var0.options != null) {
            var0.options.write();
         }
      }
   }
}
