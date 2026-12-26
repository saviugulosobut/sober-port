package dev.sober.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.sober.modules.FakeStats;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({InGameHud.class})
public abstract class InGameHudMixin {
   @Unique
   private int sober$drawIndex;
   @Unique
   private int sober$widthIndex;

   @Inject(
      method = {"method_1757(Lnet/minecraft/class_332;Lnet/minecraft/class_266;)V"},
      at = {@At("HEAD")}
   )
   private void sober$sidebarStart(DrawContext context, ScoreboardObjective objective, CallbackInfo ci) {
      this.sober$drawIndex = 0;
      this.sober$widthIndex = 0;
      FakeStats.beginSidebar();
   }

   @WrapOperation(
      method = {"method_1757(Lnet/minecraft/class_332;Lnet/minecraft/class_266;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_332;method_51439(Lnet/minecraft/class_327;Lnet/minecraft/class_2561;IIIZ)V"
      )}
   )
   private void sober$sidebarRole(DrawContext context, TextRenderer renderer, Text text, int x, int y, int color, boolean shadow, Operation<Void> original) {
      int index = this.sober$drawIndex++;
      if (index == 0) {
         original.call(new Object[]{context, renderer, text, x, y, color, shadow});
      } else {
         int line = (index - 1) / 2 + 1;
         if ((index - 1) % 2 == 1) {
            Text score = FakeStats.applyScore(line, text);
            int shift = score == text ? 0 : renderer.getWidth(text) - renderer.getWidth(score);
            original.call(new Object[]{context, renderer, score, x + shift, y, color, shadow});
         } else {
            original.call(new Object[]{context, renderer, FakeStats.applyLine(line, text), x, y, color, shadow});
         }
      }
   }

   @WrapOperation(
      method = {"method_1757(Lnet/minecraft/class_332;Lnet/minecraft/class_266;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_327;method_27525(Lnet/minecraft/class_5348;)I"
      )}
   )
   private int sober$sidebarWidth(TextRenderer renderer, StringVisitable text, Operation<Integer> original) {
      int index = this.sober$widthIndex++;
      return text instanceof Text value
         ? index == 0
            ? (Integer)original.call(new Object[]{renderer, value})
            : (Integer)original.call(new Object[]{renderer, FakeStats.applyLine(index, value)})
         : (Integer)original.call(new Object[]{renderer, text});
   }
}
