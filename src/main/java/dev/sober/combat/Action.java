package dev.sober.combat;

import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

class Action {
   Entity entity;
   CallbackInfoReturnable<Float> callback;
   boolean cancelled;

   void cancel() {
      this.cancelled = true;
   }
}
