package dev.sober.modules.speed;

import dev.sober.modules.Speed;
import dev.sober.compat.Teclas;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.Vec3d;

public final class VanillaSpeedMode extends SpeedMode {
   private static final double DIAGONAL = 1.0 / Math.sqrt(2.0);

   public VanillaSpeedMode(Speed settings) {
      super(settings);
   }

   @Override
   public Vec3d onMove(ClientPlayerEntity player, Vec3d movement) {
      Vec3d vel = horizontalVelocity(player, this.settings.vanillaSpeed());
      double velX = vel.x;
      double velZ = vel.z;
      StatusEffectInstance speedEffect = player.getStatusEffect(StatusEffects.SPEED);
      if (speedEffect != null) {
         double value = (speedEffect.getAmplifier() + 1) * 0.205;
         velX += velX * value;
         velZ += velZ * value;
      }

      return new Vec3d(velX, movement.y, velZ);
   }

   private static Vec3d horizontalVelocity(ClientPlayerEntity player, double bps) {
      float yaw = player.getYaw();
      Vec3d forward = Vec3d.fromPolar(0.0F, yaw);
      Vec3d right = Vec3d.fromPolar(0.0F, yaw + 90.0F);
      Teclas keys = dev.sober.compat.Teclas.de(player.input);
      double velX = 0.0;
      double velZ = 0.0;
      boolean a = false;
      if (keys.comp_3159()) {
         velX += forward.x / 20.0 * bps;
         velZ += forward.z / 20.0 * bps;
         a = true;
      }

      if (keys.comp_3160()) {
         velX -= forward.x / 20.0 * bps;
         velZ -= forward.z / 20.0 * bps;
         a = true;
      }

      boolean b = false;
      if (keys.comp_3162()) {
         velX += right.x / 20.0 * bps;
         velZ += right.z / 20.0 * bps;
         b = true;
      }

      if (keys.comp_3161()) {
         velX -= right.x / 20.0 * bps;
         velZ -= right.z / 20.0 * bps;
         b = true;
      }

      if (a && b) {
         velX *= DIAGONAL;
         velZ *= DIAGONAL;
      }

      return new Vec3d(velX, 0.0, velZ);
   }
}
