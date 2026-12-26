package dev.sober.combat;

import dev.sober.setting.BoolSetting;
import net.minecraft.entity.player.PlayerEntity;

public final class HitBoxModule extends SoberModule {
   private final SoberModule.NumberOption expansion;
   private final BoolSetting renderExpansion;

   public HitBoxModule() {
      super("Hit Box", "Adjust player targeting margins");
      this.group("Options");
      this.expansion = this.number("Expansion", 0.0, 2.0, 0.5, 0.05);
      this.renderExpansion = this.flag("Render expansion", true);
   }

   @Override
   public void margin(Action event) {
      if (event.entity instanceof PlayerEntity) {
         event.callback.setReturnValue((float)this.expansion.getDoubleValue());
      }
   }

   public double getRenderExpansion() {
      return this.renderExpansion.get() ? this.expansion.getDoubleValue() : 0.0;
   }
}
