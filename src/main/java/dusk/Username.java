package dusk;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.yggdrasil.ProfileResult;
import com.mojang.authlib.ProfileLookupCallback;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import dev.sober.module.Module;
import dev.sober.setting.StringSetting;
import java.util.Optional;
import java.util.Properties;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.SkinTextures;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public final class Username extends StringSetting {
   public static final Username field = new Username();
   private static String saved = "";
   private static String status = "";
   public static Module owner;
   private static int ticket;
   private static boolean pending;
   private static SkinTextures skin;

   public static int count(int var0, int var1) {
      return var1 == 5 ? 0 : var0;
   }

   private Username() {
      super("Minecraft username", "Press Enter to look up a Java skin. Clear or choose a preset to reset.", "");
   }

   @Override
   public String display() {
      resume();
      return !status.isEmpty() ? status : (this.get().isEmpty() ? "Type name..." : this.get());
   }

   public static void load(Properties var0) {
      ticket++;
      skin = null;
      status = "";
      saved = var0.getProperty("skin.username", "");
      if (!valid(saved)) {
         saved = "";
      }

      field.value = saved;
      pending = !saved.isEmpty();
   }

   static boolean valid(String var0) {
      return var0.matches("[A-Za-z0-9_]{1,16}");
   }

   public static void save(Properties var0) {
      var0.setProperty("skin.username", saved);
   }

   static void resume() {
      if (pending) {
         pending = false;
         field.search(saved, false);
      }
   }

   public void set(String var1) {
      this.search(var1, true);
   }

   private void search(String var1, boolean var2) {
      int var3 = ++ticket;
      pending = false;
      this.value = var1.trim();
      if (this.value.isEmpty()) {
         skin = null;
         status = "";
         saved = "";
         Dusk.save();
      } else if (!valid(this.value)) {
         status = "Invalid username";
      } else {
         String var4 = this.value;
         status = "Searching...";
         MinecraftClient var5 = MinecraftClient.getInstance();
         CompletableFuture.<GameProfile>supplyAsync(() -> {
               GameProfile[] found = new GameProfile[1];
               new YggdrasilAuthenticationService(var5.getNetworkProxy()).createProfileRepository()
                  .findProfilesByNames(new String[]{var4}, new ProfileLookupCallback() {
                     @Override
                     public void onProfileLookupSucceeded(GameProfile profile) {
                        found[0] = profile;
                     }

                     @Override
                     public void onProfileLookupFailed(String name, Exception error) {
                     }
                  });
               if (found[0] == null) {
                  return null;
               } else {
                  ProfileResult var3x = var5.getSessionService().fetchProfile(found[0].getId(), true);
                  if (var3x == null) {
                     throw new IllegalStateException();
                  } else {
                     return var3x.profile();
                  }
               }
            })
            .thenComposeAsync(
               var1x -> var1x == null
                  ? CompletableFuture.completedFuture(Optional.<SkinTextures>empty())
                  : var5.getSkinProvider().fetchSkinTextures(var1x).thenApply(Optional::of),
               var5
            )
            .orTimeout(20L, TimeUnit.SECONDS)
            .whenCompleteAsync((var3x, var4x) -> {
               if (ticket == var3) {
                  if (var4x != null) {
                     status = "Lookup failed";
                  } else if (var3x.isEmpty()) {
                     status = "No skin found";
                  } else {
                     skin = (SkinTextures)var3x.get();
                     saved = var4;
                     status = "";
                     if (var2) {
                        owner.setEnabled(true);
                     }

                     Dusk.save();
                  }
               }
            }, var5);
      }
   }

   public static void preset(int var0) {
      if (var0 == 5 && !field.get().isEmpty()) {
         field.set("");
      }
   }

   public static boolean active(boolean var0, int var1) {
      return var0 && (var1 != 5 || skin == null);
   }

   public static String title(String var0, Module var1) {
      return var1 != null && "Custom Skins".equals(var1.name) ? (skin != null ? saved : "Your skin") : var0;
   }

   public static void equip(CallbackInfoReturnable<SkinTextures> var0) {
      if (owner != null && owner.isActive()) {
         resume();
         if (skin != null) {
            SkinTextures var1 = (SkinTextures)var0.getReturnValue();
            if (var1.texture() != skin.texture() || var1.model() != skin.model()) {
               var0.setReturnValue(new SkinTextures(skin.texture(), skin.textureUrl(), var1.capeTexture(), var1.elytraTexture(), skin.model(), var1.secure() && skin.secure()));
            }
         }
      }
   }

   public static boolean draw(DrawContext var0, Module var1, float var2, float var3, float var4, float var5, float var6) {
      if (var1 != null && "Custom Skins".equals(var1.name)) {
         resume();
         SkinTextures var7 = skin;
         if (var7 == null) {
            MinecraftClient var8 = MinecraftClient.getInstance();
            var7 = var8.player != null ? var8.player.getSkinTextures() : DefaultSkinHelper.getSkinTextures(var8.getGameProfile().getId());
         }

         int var19 = (int)Math.min(var5 / 36.0F, var4 / 20.0F);
         if (var19 < 1) {
            return true;
         } else {
            int var9 = Math.round(var2 + var4 / 2.0F);
            int var10 = Math.round(var3 + var5 / 2.0F) - 16 * var19;
            int var11 = Math.clamp((long)Math.round(var6 * 255.0F), 0, 255);
            var0.fill(Math.round(var2), Math.round(var3), Math.round(var2 + var4), Math.round(var3 + var5), var11 * 4 / 5 << 24 | 1383469);
            int var12 = var7.model() == SkinTextures.Model.SLIM ? 3 : 4;
            int[][] var13 = new int[][]{
               {-4, 0, 8, 8, 8, 8, 40, 8},
               {-4, 8, 8, 12, 20, 20, 20, 36},
               {-4 - var12, 8, var12, 12, 44, 20, 44, 36},
               {4, 8, var12, 12, 36, 52, 52, 52},
               {-4, 20, 4, 12, 4, 20, 4, 36},
               {0, 20, 4, 12, 20, 52, 4, 52}
            };

            for (int[] var17 : var13) {
               for (byte var18 = 4; var18 <= 6; var18 += 2) {
                  dev.sober.compat.Gui2D.textura(var0, var7.texture(),
                     var9 + var17[0] * var19,
                     var10 + var17[1] * var19,
                     var17[var18],
                     var17[var18 + 1],
                     var17[2] * var19,
                     var17[3] * var19,
                     var17[2],
                     var17[3],
                     64,
                     64,
                     var11 << 24 | 16777215
                  );
               }
            }

            return true;
         }
      } else {
         return false;
      }
   }
}
