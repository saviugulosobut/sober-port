package dusk.air;

import dusk.Atmosphere;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.client.sound.SoundInstance.AttenuationType;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap.Type;

public final class o {
   private static final SoundEvent RAIN = event("rain");
   private static final SoundEvent SNOW = event("snow");
   private static final SoundEvent FIRE = event("rain");
   private static final SoundEvent WIND = event("wind");
   private static final SoundEvent THUNDER = event("thunder");
   private static final List<o.r> retiring = new ArrayList<>();
   private static final List<o.r> oneShots = new ArrayList<>();
   private static final List<o.m> pending = new ArrayList<>();
   private static ClientWorld level;
   private static o.r bed;
   private static o.r wind;
   private static String playingMode = "";
   private static long ticks;
   private static int generation;
   private static float exposure = 1.0F;
   private static boolean active;

   private o() {
   }

   private static SoundEvent event(String var0) {
      return SoundEvent.of(Atmosphere.id("weather." + var0));
   }

   public static void tick(MinecraftClient var0) {
      if (!allowed(var0)) {
         stop();
      } else {
         if (level != var0.world) {
            stop();
            level = var0.world;
            exposure = exposure(var0);
         }

         active = true;
         ticks++;
         String var1 = (String)Atmosphere.WEATHER.mode.get();
         if (!var1.equals(playingMode)) {
            if (bed != null) {
               retire(bed);
            }

            bed = null;
            playingMode = var1;
            cancelThunder(var0);
         }

         if (ticks % 5L == 1L) {
            exposure = exposure + (exposure(var0) - exposure) * 0.3F;
         }

         float var2 = Atmosphere.WEATHER.volume.floatValue() * exposure;
         float var3 = Math.clamp(Atmosphere.WEATHER.intensity.floatValue(), 0.1F, 2.0F);
         float var4 = Math.clamp(Atmosphere.WEATHER.wind.floatValue(), 0.0F, 2.0F);
         boolean var5 = var1.equals("Rain") && Atmosphere.WEATHER.storm.enabled();

         SoundEvent var6 = switch (var1) {
            case "Snow" -> SNOW;
            case "Fire" -> FIRE;
            default -> RAIN;
         };
         bed = ensure(var0, bed, var6);
         float var7 = var1.equals("Snow") ? 0.4F : (var1.equals("Fire") ? 0.72F : 0.85F);
         bed.target(var2 * var7 * (0.35F + 0.4F * var3), 1.0F);
         float var13 = var2 * (0.045F + var4 * 0.1F + (var5 ? 0.17F : 0.0F));
         wind = ensure(var0, wind, WIND);
         wind.target(var13, 0.9F + var4 * 0.05F);
         clean(var0, retiring);
         clean(var0, oneShots);
         if (!var5) {
            cancelThunder(var0);
         } else {
            for (int var9 = pending.size() - 1; var9 >= 0; var9--) {
               o.m var10 = pending.get(var9);
               if (ticks >= var10.due) {
                  pending.remove(var9);
                  if (oneShots.size() < 4) {
                     float var11 = (float)(1.0 / (1.0 + var10.distance / 180.0));
                     o.r var12 = new o.r(
                        THUNDER, false, Atmosphere.WEATHER.volume.floatValue() * var11 * (0.4F + 0.6F * exposure), 0.9F + (float)Math.random() * 0.13F
                     );
                     oneShots.add(var12);
                     var0.getSoundManager().play(var12);
                  }
               }
            }
         }
      }
   }

   public static void thunder(double var0) {
      MinecraftClient var2 = MinecraftClient.getInstance();
      if (active
         && level == var2.world
         && allowed(var2)
         && Atmosphere.WEATHER.storm.enabled()
         && Atmosphere.WEATHER.mode.is("Rain")
         && Double.isFinite(var0)
         && pending.size() < 6) {
         var0 = Math.max(0.0, var0);
         long var3 = Math.clamp((long)Math.ceil(var0 / 343.0 * 20.0), 1, 80);
         pending.add(new o.m(ticks + var3, var0));
      }
   }

   public static void stop() {
      if (active || level != null || bed != null || wind != null || !retiring.isEmpty() || !oneShots.isEmpty() || !pending.isEmpty()) {
         MinecraftClient var0 = MinecraftClient.getInstance();
         active = false;
         generation++;
         if (bed != null) {
            bed.finish(var0);
         }

         if (wind != null) {
            wind.finish(var0);
         }

         for (o.r var2 : retiring) {
            var2.finish(var0);
         }

         for (o.r var4 : oneShots) {
            var4.finish(var0);
         }

         retiring.clear();
         oneShots.clear();
         pending.clear();
         wind = null;
         bed = null;
         level = null;
         playingMode = "";
         ticks = 0L;
         exposure = 1.0F;
      }
   }

   public static int ownedVoices() {
      return (bed != null && !bed.isDone() ? 1 : 0)
         + (wind != null && !wind.isDone() ? 1 : 0)
         + (int)retiring.stream().filter(var0 -> !var0.isDone()).count()
         + (int)oneShots.stream().filter(var0 -> !var0.isDone()).count();
   }

   public static int pendingThunder() {
      return pending.size();
   }

   private static boolean allowed(MinecraftClient var0) {
      return var0.world != null && var0.player != null && Atmosphere.WEATHER.enabled() && Atmosphere.WEATHER.sound.enabled();
   }

   private static float exposure(MinecraftClient var0) {
      if (var0.player.isSubmergedInWater()) {
         return 0.035F;
      } else {
         int var1 = var0.player.getBlockX();
         int var2 = var0.player.getBlockZ();
         int var3 = var0.world.getTopY(Type.MOTION_BLOCKING, var1, var2);
         double var4 = var3 - var0.player.getEyeY();
         return var4 <= 0.0 ? 1.0F : (float)(0.28 * Math.clamp(1.0 - var4 / 20.0, 0.0, 1.0));
      }
   }

   private static void cancelThunder(MinecraftClient var0) {
      pending.clear();

      for (o.r var2 : oneShots) {
         var2.finish(var0);
      }

      oneShots.clear();
   }

   private static o.r ensure(MinecraftClient var0, o.r var1, SoundEvent var2) {
      if (var1 == null || var1.isDone() || ticks - var1.createdAt >= 40L && !var0.getSoundManager().isPlaying(var1)) {
         if (var1 != null) {
            var1.finish(var0);
         }

         o.r var3 = new o.r(var2, true, 0.0F, 1.0F);
         var0.getSoundManager().play(var3);
         return var3;
      } else {
         return var1;
      }
   }

   private static void retire(o.r var0) {
      var0.retiring = true;
      var0.target(0.0F, 1.0F);
      retiring.add(var0);
   }

   private static void clean(MinecraftClient var0, List<o.r> var1) {
      var1.removeIf(var1x -> {
         if (var1x.isDone() || ticks - var1x.createdAt >= 40L && !var0.getSoundManager().isPlaying(var1x)) {
            var1x.finish(var0);
            return true;
         } else {
            return false;
         }
      });
   }

   private record m(long due, double distance) {
   }

   private static final class r extends MovingSoundInstance {
      private final ClientWorld owner = o.level;
      private final int ownerGeneration = o.generation;
      private final long createdAt = o.ticks;
      private final boolean continuous;
      private final float oneShotGain;
      private float targetVolume;
      private float targetPitch;
      private boolean retiring;
      private int age;

      r(SoundEvent var1, boolean var2, float var3, float var4) {
         super(var1, SoundCategory.WEATHER, Random.create());
         this.continuous = this.repeat = var2;
         this.oneShotGain = var3 / Math.max(0.001F, Atmosphere.WEATHER.volume.floatValue());
         this.repeatDelay = 0;
         this.relative = true;
         this.attenuationType = AttenuationType.NONE;
         this.x = this.y = this.z = 0.0;
         this.volume = this.targetVolume = var3;
         this.pitch = this.targetPitch = var4;
      }

      void target(float var1, float var2) {
         this.targetVolume = Math.clamp(var1, 0.0F, 1.0F);
         this.targetPitch = Math.clamp(var2, 0.5F, 2.0F);
      }

      @Override
      public boolean shouldAlwaysPlay() {
         return this.continuous;
      }

      @Override
      public boolean canPlay() {
         MinecraftClient var1 = MinecraftClient.getInstance();
         return !this.isDone()
            && o.active
            && this.ownerGeneration == o.generation
            && this.owner == var1.world
            && o.allowed(var1)
            && (this.continuous || Atmosphere.WEATHER.storm.enabled() && Atmosphere.WEATHER.mode.is("Rain"));
      }

      @Override
      public void tick() {
         MinecraftClient var1 = MinecraftClient.getInstance();
         this.age++;
         if (this.canPlay() && (this.continuous || this.age <= 320)) {
            if (!this.continuous) {
               this.targetVolume = this.oneShotGain * Atmosphere.WEATHER.volume.floatValue();
            }

            this.volume = this.volume + (this.targetVolume - this.volume) * 0.13F;
            this.pitch = this.pitch + (this.targetPitch - this.pitch) * 0.1F;
            if (this.retiring && this.volume < 0.001F) {
               this.finish(var1);
            }
         } else {
            this.finish(var1);
         }
      }

      void finish(MinecraftClient var1) {
         this.setDone();
         var1.getSoundManager().stop(this);
      }
   }
}
