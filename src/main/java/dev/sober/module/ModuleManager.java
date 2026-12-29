package dev.sober.module;

import dev.sober.SoberClient;
import dev.sober.gui.MenuOptions;
import dev.sober.render.Render3D;
import dusk.bridge.Addons;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.WorldChunk;

public final class ModuleManager {
   private final List<Module> modules = new ArrayList<>();
   private final Set<Integer> heldKeys = new HashSet<>();
   /** Estado de cada modulo no tick anterior. */
   private final Map<Module, Boolean> lastState = new HashMap<>();
   /** Teclas apertadas, esperando um tick para ver se outro sistema ja alternou o modulo. */
   private final Map<Module, Boolean> pending = new HashMap<>();

   public void add(Module var1) {
      this.modules.add(var1);
   }

   public List<Module> all() {
      return Collections.unmodifiableList(this.modules);
   }

   public List<Module> inCategory(Category var1) {
      ArrayList<Module> var2 = new ArrayList<>();

      for (Module var4 : this.modules) {
         if (var4.category == var1) {
            var2.add(var4);
         }
      }

      return var2;
   }

   @SuppressWarnings("unchecked")
   public <T extends Module> T get(Class<T> var1) {
      return (T)(var1 == MenuOptions.class ? SoberClient.MENU : Addons.find(this, var1));
   }

   public Module byName(String var1) {
      return Addons.byName(this, var1);
   }

   public boolean isBound(int key) {
      for (Module m : this.modules) {
         if (m.bindable() && m.getKey() == key) {
            return true;
         }
      }

      return false;
   }

   public void pollKeybinds(MinecraftClient mc) {
      if (mc.player == null || mc.world == null) {
         this.heldKeys.clear();
         this.lastState.clear();
         this.pending.clear();
         return;
      }

      this.pending.forEach((m, before) -> {
         if (m.isActive() == before) {
            safely(m, m::toggle);
         }
      });
      this.pending.clear();

      boolean blocked = mc.currentScreen != null || !mc.isWindowFocused();
      Set<Integer> down = new HashSet<>();

      for (Module m : this.modules) {
         // A tecla do menu ja e tratada pelo ClickGuiKey
         if (m instanceof MenuOptions) {
            continue;
         }

         int key = m.getKey();
         if (key >= 32 && key <= 348 && InputUtil.isKeyPressed(mc.getWindow().getHandle(), key)) {
            down.add(key);
            if (!blocked && m.bindable() && !this.heldKeys.contains(key)) {
               this.pending.put(m, this.lastState.getOrDefault(m, m.isActive()));
            }
         }

         this.lastState.put(m, m.isActive());
      }

      this.heldKeys.clear();
      this.heldKeys.addAll(down);
   }

   public void onTick() {
   }

   public void onRender(Render3D var1) {
   }

   public void onChunkLoad(WorldChunk var1) {
   }

   public void onBlockUpdate(BlockPos var1, BlockState var2, BlockState var3) {
   }

   public void onGameLeft() {
   }

   public boolean onEntitySpawn(EntitySpawnS2CPacket var1) {
      return false;
   }

   private static void safely(Module module, Runnable action) {
      try {
         action.run();
      } catch (RuntimeException e) {
         SoberClient.LOG.error("Sober: falha em {}", module.name, e);
      }
   }
}
