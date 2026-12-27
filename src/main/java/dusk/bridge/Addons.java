package dusk.bridge;

import com.google.gson.JsonParser;
import dev.sober.SoberClient;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.module.ModuleManager;
import dev.sober.modules.AuctionSniper;
import dev.sober.modules.AutoJump;
import dev.sober.modules.AutoLog;
import dev.sober.modules.AutoMine;
import dev.sober.modules.AutoReconnect;
import dev.sober.modules.AutoSell;
import dev.sober.modules.AutoShop;
import dev.sober.modules.AutoTool;
import dev.sober.modules.AutoWalk;
import dev.sober.modules.BoatNoclip;
import dev.sober.modules.Boatfly;
import dev.sober.modules.ClickTp;
import dev.sober.modules.Criticals;
import dev.sober.modules.ElytraFly;
import dev.sober.modules.ElytraSwap;
import dev.sober.modules.EntityControl;
import dev.sober.modules.EntitySpeed;
import dev.sober.modules.FakePay;
import dev.sober.modules.FakeStats;
import dev.sober.modules.Fly;
import dev.sober.modules.FlySpeed;
import dev.sober.modules.Gamble;
import dev.sober.modules.HomeReset;
import dev.sober.modules.Jesus;
import dev.sober.modules.KeyHomesetter;
import dev.sober.modules.KillAura;
import dev.sober.modules.NetheriteFinder;
import dev.sober.modules.NoFall;
import dev.sober.modules.NoJumpDelay;
import dev.sober.modules.PanicPay;
import dev.sober.modules.Reach;
import dev.sober.modules.RelogMethod;
import dev.sober.modules.RtpMethod;
import dev.sober.modules.Sneak;
import dev.sober.modules.Speed;
import dev.sober.modules.SpeedMine;
import dev.sober.modules.Spider;
import dev.sober.modules.Sprint;
import dev.sober.modules.StaffLive;
import dev.sober.modules.TridentBoost;
import dev.sober.modules.Velocity;
import dev.sober.setting.Setting;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;

public final class Addons implements ClientModInitializer {
   static final List<Module> items = new ArrayList<>();
   static final Set<Integer> held = new HashSet<>();
   static boolean joined;
   static boolean open;
   static Path file;
   static final Properties p = new Properties();

   static String id(Module var0) {
      return var0.getClass().getSimpleName() + ".";
   }

   static boolean secret(String var0) {
      return var0.toLowerCase(Locale.ROOT).contains("api key");
   }

   public static boolean belongs(Module var0, Category var1) {
      return var0.category == var1 || var1 == Category.BASE_FINDING && var0 instanceof AutoTool;
   }

   public static Module find(ModuleManager var0, Class<?> var1) {
      for (Module var3 : var0.all()) {
         if (var3.getClass() == var1) {
            return var3;
         }
      }

      return null;
   }

   public static Module byName(ModuleManager var0, String var1) {
      for (Module var3 : var0.all()) {
         if (var3.name.equalsIgnoreCase(var1)) {
            return var3;
         }
      }

      return null;
   }

   public static boolean share(Module var0) {
      return var0.category != Category.DONUT
         || !Set.of("Gamble", "PanicPay", "AutoShop", "RtpMethod", "RelogMethod", "HomeReset", "KeyHomesetter", "AuctionSniper", "AutoSell", "AutoReconnect")
            .contains(var0.getClass().getSimpleName());
   }

   public static void add(Module var0) {
      items.add(var0);
      SoberClient.MODULES.add(var0);

      try {
         var0.setKey(Integer.parseInt(p.getProperty(id(var0) + "key", var0.getKey() + "")));
      } catch (Exception var6) {
      }

      for (Setting var2 : var0.getSettings()) {
         String var3 = id(var0) + "s." + var2.name;
         if (!secret(var2.name) && p.containsKey(var3)) {
            try {
               var2.load(JsonParser.parseString(p.getProperty(var3)));
            } catch (Exception var5) {
            }
         }
      }
   }

   public void onInitializeClient() {
      file = FabricLoader.getInstance().getConfigDir().resolve("sober-donut-movement.properties");
      if (Files.exists(file)) {
         try (InputStream var1 = Files.newInputStream(file)) {
            p.load(var1);
         } catch (Exception var6) {
            System.err.println(var6);
         }
      }

      add(new AuctionSniper());
      add(new AutoSell());
      add(new AutoShop());
      add(new RtpMethod());
      add(new RelogMethod());
      add(new AutoReconnect());
      add(new AutoLog());
      add(new FakeStats());
      add(new FakePay());
      add(new StaffLive());
      add(new Gamble());
      add(new NetheriteFinder());
      add(new PanicPay());
      add(new HomeReset());
      add(new KeyHomesetter());
      add(new FlySpeed());
      add(new Boatfly());
      add(new Fly());
      add(new Speed());
      add(new Sprint());
      add(new Jesus());
      add(new Spider());
      add(new ElytraFly());
      add(new ElytraSwap());
      add(new BoatNoclip());
      add(new EntityControl());
      add(new EntitySpeed());
      add(new AutoWalk());
      add(new AutoJump());
      add(new ClickTp());
      add(new Sneak());
      add(new NoJumpDelay());
      add(new TridentBoost());
      add(new KillAura());
      add(new Criticals());
      add(new Velocity());
      add(new NoFall());
      add(new Reach());
      add(new SpeedMine());
      add(new AutoMine());
   }

   static void save() {
      Properties var0 = new Properties();

      for (Module var2 : items) {
         var0.setProperty(id(var2) + "key", var2.getKey() + "");

         for (Setting var4 : var2.getSettings()) {
            if (!secret(var4.name)) {
               try {
                  var0.setProperty(id(var2) + "s." + var4.name, var4.save().toString());
               } catch (Exception var7) {
               }
            }
         }
      }

      if (!var0.equals(p)) {
         try (OutputStream var10 = Files.newOutputStream(file)) {
            var0.store(var10, "Donut and AC Off settings");
            p.clear();
            p.putAll(var0);
         } catch (Exception var9) {
            System.err.println(var9);
         }
      }
   }

   public static void tick(MinecraftClient var0) {
      if (!items.isEmpty()) {
         if (open && var0.currentScreen == null) {
            save();
         }

         open = var0.currentScreen != null;
         if (var0.player != null && var0.world != null) {
            joined = true;
            HashSet var6 = new HashSet();

            for (Module var3 : items) {
               try {
                  int var4 = var3.getKey();
                  if (var4 >= 32 && var4 <= 348 && InputUtil.isKeyPressed(var0.getWindow().getHandle(), var4)) {
                     var6.add(var4);
                     if (!open && !held.contains(var4)) {
                        var3.toggle();
                     }
                  }

                  if (var3.isActive()) {
                     var3.onTick();
                  }
               } catch (RuntimeException var5) {
                  var3.setEnabled(false);
                  System.err.println(var5);
               }
            }

            held.clear();
            held.addAll(var6);
         } else {
            if (joined) {
               for (Module var2 : items) {
                  if (var2.isActive()) {
                     var2.onGameLeft();
                  }
               }

               held.clear();
               joined = false;
            }
         }
      }
   }
}
