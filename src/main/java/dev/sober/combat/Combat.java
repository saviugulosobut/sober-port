package dev.sober.combat;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.sober.setting.Setting;
import dusk.bridge.Addons;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.Entity;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public final class Combat implements ClientModInitializer {
   static List<SoberModule> modules = List.of();
   static Path file;
   static boolean dirty;

   public static <T> T find(Class<T> type) {
      for (SoberModule m : modules) {
         if (type.isInstance(m)) {
            return type.cast(m);
         }
      }

      return null;
   }

   public static boolean standing() {
      StaticHitBoxesModule m = find(StaticHitBoxesModule.class);
      return m != null && m.isActive();
   }

   public static boolean optimize() {
      CrystalOptimizerModule m = find(CrystalOptimizerModule.class);
      return m != null && m.isActive();
   }

   public static void margin(Entity p, CallbackInfoReturnable<Float> ci) {
      HitBoxModule m = find(HitBoxModule.class);
      if (m != null && m.isActive()) {
         Action e = new Action();
         e.entity = p;
         e.callback = ci;
         m.margin(e);
      }
   }

   static boolean pressed(int key) {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc.currentScreen == null && key >= 0) {
         long h = mc.getWindow().getHandle();
         return (key < 8 ? GLFW.glfwGetMouseButton(h, key) : GLFW.glfwGetKey(h, key)) == 1;
      } else {
         return false;
      }
   }

   static boolean world() {
      MinecraftClient mc = MinecraftClient.getInstance();
      return mc.player != null && mc.world != null && mc.interactionManager != null && !mc.isPaused() && mc.isWindowFocused();
   }

   public static boolean fire(String kind) {
      if (!world()) {
         return false;
      } else {
         Action event = new Action();

         for (SoberModule m : modules) {
            if (m.isActive() && allowed(m, kind)) {
               switch (kind) {
                  case "attack":
                     m.attack(event);
                     break;
                  case "use":
                     m.use(event);
                     break;
                  case "mine":
                     m.mine(event);
                     break;
                  case "pop":
                     m.pop(event);
                     break;
                  case "tick":
                     m.tick(event);
                     break;
                  case "frame":
                     m.frame(event);
               }
            }
         }

         return event.cancelled;
      }
   }

   static boolean allowed(SoberModule m, String kind) {
      MinecraftClient mc = MinecraftClient.getInstance();
      return mc.currentScreen != null && !kind.equals("pop")
         ? mc.currentScreen instanceof InventoryScreen && (m instanceof AutoInvTotemModule || m instanceof HoverTotemModule)
         : true;
   }

   static void save() {
      JsonObject root = new JsonObject();

      for (SoberModule m : modules) {
         JsonObject obj = new JsonObject();

         for (Setting<?> s : m.getSettings()) {
            obj.add(s.name, s.save());
         }

         root.add(m.name, obj);
      }

      try {
         Files.writeString(file, root.toString());
      } catch (Exception var6) {
         var6.printStackTrace();
      }

      dirty = false;
   }

   public void onInitializeClient() {
      modules = List.of(
         new AimAssistModule(),
         new AnchorMacroModule(),
         new AutoCrystalModule(),
         new AutoDoubleHandModule(),
         new AutoHitCrystalModule(),
         new AutoInvTotemModule(),
         new AutoJumpResetModule(),
         new AutoTotemModule(),
         new CrystalOptimizerModule(),
         new DoubleAnchorModule(),
         new ElytraSwapModule(),
         new HitBoxModule(),
         new HoverTotemModule(),
         new MaceBomberModule(),
         new MaceSwapModule(),
         new NoHitDelayModule(),
         new ShieldBreakerModule(),
         new SpearSwapModule(),
         new StaticHitBoxesModule(),
         new TotemOffhandModule(),
         new TriggerBotModule()
      );
      file = FabricLoader.getInstance().getConfigDir().resolve("sober-combat.json");
      JsonObject root = new JsonObject();
      if (Files.isRegularFile(file)) {
         try {
            root = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
         } catch (Exception var8) {
            var8.printStackTrace();
         }
      }

      for (SoberModule m : modules) {
         Addons.add(m);

         for (Setting<?> s : m.getSettings()) {
            try {
               if (root.has(m.name) && root.getAsJsonObject(m.name).has(s.name)) {
                  s.load(root.getAsJsonObject(m.name).get(s.name));
               }
            } catch (Exception var7) {
               var7.printStackTrace();
            }

            s.onChanged(v -> dirty = true);
         }
      }

      ClientTickEvents.END_CLIENT_TICK.register((EndTick)mc -> {
         if (dirty) {
            save();
         }

         fire("tick");
      });
      HudRenderCallback.EVENT.register((HudRenderCallback)(g, t) -> fire("frame"));
   }
}
