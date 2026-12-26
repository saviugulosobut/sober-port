package dusk.cord.input;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.EnderPearlItem;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({EnderPearlItem.class})
public abstract class PearlHook {
   @Inject(
      method = {"method_7836"},
      at = {@At("RETURN")}
   )
   private void sober$bubble(World level, PlayerEntity player, Hand hand, CallbackInfoReturnable<ActionResult> result) {
      if (level.isClient() && player == MinecraftClient.getInstance().player && ((ActionResult)result.getReturnValue()).isAccepted()) {
         MinecraftClient.getInstance()
            .getSoundManager()
            .method_4873(PositionedSoundInstance.master(SoundEvent.of(Identifier.of("sobercord", "bubble")), 1.0F, 0.52F));
      }
   }
}
