package dusk;

import dev.sober.setting.BoolSetting;
import java.util.Collections;
import java.util.Properties;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;

public final class Landing {
   public static final BoolSetting burst = new BoolSetting("Impact Burst", "A small ring of sparks when your pearl lands.", true);
   public static final BoolSetting sound = new BoolSetting("Impact Sound", "A soft amethyst chime on landing.", true);
   static boolean loading;
   static final Set<EnderPearlEntity> played = Collections.newSetFromMap(new WeakHashMap<>());

   public static void load(Properties var0) {
      Fullbright.load(var0);
      loading = true;

      try {
         burst.set(Boolean.parseBoolean(var0.getProperty("pearl.burst", "true")));
         sound.set(Boolean.parseBoolean(var0.getProperty("pearl.sound", "true")));
      } finally {
         loading = false;
      }
   }

   public static void save(Properties var0) {
      Fullbright.save(var0);
      var0.setProperty("pearl.burst", burst.get().toString());
      var0.setProperty("pearl.sound", sound.get().toString());
   }

   public static int decode(int var0, int var1) {
      return var1 == 3 ? Math.max(0, var0 - 3) : Panorama.decode(var0, var1);
   }

   public static int encode(int var0, int var1) {
      return var1 == 3 ? var0 + 3 : Panorama.encode(var0, var1);
   }

   public static void hit(EnderPearlEntity var0, double var1, double var3, double var5, boolean var7) {
      if (var0.getEntityWorld() instanceof ClientWorld var8 && Dusk.mode(3) >= 0) {
         MinecraftClient var18 = MinecraftClient.getInstance();
         ClientPlayerEntity var10 = var18.player;
         if (var10 != null && var8 == var18.world && var0.getOwner() == var10) {
            if (var7) {
               double var11 = var10.getX() - var1;
               double var13 = var10.getY() - var3;
               double var15 = var10.getZ() - var5;
               if (var11 * var11 + var13 * var13 + var15 * var15 > 9.0) {
                  return;
               }

               var1 = var10.getX();
               var3 = var10.getY();
               var5 = var10.getZ();
            }

            if (played.add(var0)) {
               if (sound.get()) {
                  var10.playSound(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 0.55F, 1.35F);
               }

               if (burst.get()) {
                  for (int var19 = 0; var19 < 16; var19++) {
                     double var12 = var19 * Math.PI / 8.0;
                     double var14 = Math.cos(var12);
                     double var16 = Math.sin(var12);
                     var8.addParticleClient(
                        ParticleTypes.END_ROD, var1 + 0.23 * var14, var3 + 0.16, var5 + 0.23 * var16, 0.115 * var14, 0.045 + 0.025 * (var19 % 3), 0.115 * var16
                     );
                  }
               }
            }
         }
      }
   }

   static {
      burst.onChanged(var0 -> {
         if (!loading) {
            Dusk.save();
         }
      });
      sound.onChanged(var0 -> {
         if (!loading) {
            Dusk.save();
         }
      });
   }
}
