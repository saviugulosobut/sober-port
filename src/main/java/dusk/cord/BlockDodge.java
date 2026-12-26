package dusk.cord;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

final class BlockDodge {
   private FlightPlan.Heading last;
   private int timer;
   private boolean blocked;
   private int climbTicks;

   void reset() {
      this.climbTicks = 0;
      this.last = null;
      this.timer = 0;
      this.blocked = false;
   }

   boolean diverting() {
      return this.blocked || this.last != null;
   }

   boolean waterAhead(MinecraftClient game, FlightPlan.Heading goal) {
      ClientPlayerEntity player = game.player;
      Vec3d v = player.getVelocity();
      Vec3d aim = Vec3d.fromPolar((float)goal.pitch(), (float)goal.yaw());
      double reach = Math.clamp(v.length() * 21.0, 18.0, 54.0);
      if (this.wet(game, v.normalize(), reach) || this.wet(game, aim, reach)) {
         this.climbTicks = 10;
      } else if (this.climbTicks > 0) {
         this.climbTicks--;
      }

      return this.climbTicks > 0;
   }

   private boolean wet(MinecraftClient game, Vec3d direction, double reach) {
      Box box = game.player.getBoundingBox().expand(0.45, 0.1, 0.45).stretch(0.0, -4.0, 0.0);
      Vec3d step = direction.multiply(2.0);

      for (int i = 0; i < reach; i += 2) {
         Box area = box.stretch(step);
         if (!this.loaded(game, area)) {
            break;
         }

         if (game.world.containsFluid(area)) {
            return true;
         }

         box = box.offset(step);
      }

      return false;
   }

   private boolean loaded(MinecraftClient game, Box box) {
      return game.world.isRegionLoaded((int)Math.floor(box.minX), (int)Math.floor(box.minZ), (int)Math.floor(box.maxX), (int)Math.floor(box.maxZ));
   }

   boolean clearForBoost(MinecraftClient game, boolean detour) {
      ClientPlayerEntity player = game.player;
      Vec3d velocity = player.getVelocity();
      Vec3d look = player.getRotationVector();
      FlightPlan.Heading aim = new FlightPlan.Heading(player.getYaw(), player.getPitch());
      if (this.blocked) {
         return false;
      } else {
         if (this.last != null) {
            Vec3d intended = Vec3d.fromPolar((float)this.last.pitch(), (float)this.last.yaw());
            if (look.dotProduct(intended) < 0.94) {
               return false;
            }
         }

         double distance = 36.0;
         return !this.wet(game, look, distance) && !(this.scan(game, aim, velocity, distance) < distance) && !(this.scan(game, aim, look, distance) < distance)
            ? velocity.lengthSquared() < 0.01 || !this.wet(game, velocity.normalize(), 10.0)
            : false;
      }
   }

   FlightPlan.Heading choose(MinecraftClient game, FlightPlan.Heading goal, double distance) {
      if (this.timer-- > 0 && this.last != null && this.climbTicks == 0 && this.scan(game, this.last, game.player.getVelocity(), 24.0) >= 24.0) {
         return this.last;
      } else {
         ClientPlayerEntity player = game.player;
         Vec3d velocity = player.getVelocity();
         double range = Math.min(distance, Math.clamp(velocity.length() * 32.0, 36.0, 88.0));
         FlightPlan.Heading result = FlightPlan.select(
            goal, this.last, range, h -> this.climbTicks > 0 && h.pitch() > 0.0 ? 0.0 : this.scan(game, h, velocity, range)
         );
         if (result == null && this.climbTicks > 0) {
            FlightPlan.Heading escape = new FlightPlan.Heading(player.getYaw(), -38.0);
            if (this.scan(game, escape, Vec3d.ZERO, 8.0) >= 8.0) {
               result = escape;
            }
         }

         if (result != null) {
            this.blocked = false;
            this.last = result.equals(goal) ? null : result;
            this.timer = 2;
            return result;
         } else {
            if (!this.blocked || player.age % 30 == 0) {
               game.inGameHud.setOverlayMessage(Text.literal("Block Dodge: no clear route - steer manually"), false);
            }

            this.blocked = true;
            this.last = null;
            return null;
         }
      }
   }

   private double scan(MinecraftClient game, FlightPlan.Heading h, Vec3d velocity, double range) {
      ClientWorld level = game.world;
      ClientPlayerEntity player = game.player;
      Box box = player.getBoundingBox().expand(0.35, 0.12, 0.35);
      Vec3d desired = Vec3d.fromPolar((float)h.pitch(), (float)h.yaw());
      Vec3d current = velocity.normalize();
      double inertia = Math.clamp(velocity.length() * 6.0, 2.0, 24.0);

      for (double d = 0.0; d < range; d += 2.0) {
         Vec3d dir = current.lerp(desired, Math.min(1.0, (d + 1.0) / inertia)).normalize();
         if (dir.lengthSquared() < 0.5) {
            return d;
         }

         Vec3d step = dir.multiply(Math.min(2.0, range - d));
         Box sweep = box.stretch(step);
         if (!this.loaded(game, sweep) || level.containsFluid(sweep) || !level.getWorldBorder().contains(sweep) || !level.isBlockSpaceEmpty(player, sweep)) {
            return d;
         }

         box = box.offset(step);
      }

      return range;
   }
}
