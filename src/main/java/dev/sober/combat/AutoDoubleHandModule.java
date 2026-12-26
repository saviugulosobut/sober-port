package dev.sober.combat;

import dev.sober.setting.BoolSetting;
import net.minecraft.item.Items;

public final class AutoDoubleHandModule extends SoberModule {
   private final BoolSetting skipWhileBlocking;
   private final BoolSetting whenOffhandMissing;
   private final BoolSetting whenLowHealth;
   private final BoolSetting whenAirborne;
   private final SoberModule.NumberOption healthThreshold;
   private boolean healthTriggered;
   private boolean offhandTriggered;
   private boolean airborneTriggered;

   public AutoDoubleHandModule() {
      super("Auto Double Hand", "Select a hotbar totem when a chosen condition triggers");
      this.group("Options");
      this.skipWhileBlocking = this.flag("Skip while blocking", false);
      this.whenOffhandMissing = this.flag("When offhand missing", false);
      this.whenLowHealth = this.flag("When low health", false);
      this.whenAirborne = this.flag("When airborne", false);
      this.healthThreshold = this.number("Health threshold", 1.0, 20.0, 2.0, 1.0);
   }

   @Override
   public void frame(Action event) {
      if (mc.player != null && (!this.skipWhileBlocking.get() || !mc.player.isBlocking())) {
         boolean hasOffhandTotem = mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING);
         if (!hasOffhandTotem && this.whenOffhandMissing.get() && !this.offhandTriggered) {
            this.offhandTriggered = true;
            Inventory.selectHotbarItem(mc, Items.TOTEM_OF_UNDYING);
         }

         if (hasOffhandTotem) {
            this.offhandTriggered = false;
         }

         if (mc.player.getHealth() <= this.healthThreshold.getDoubleValue()) {
            if (this.whenLowHealth.get() && !this.healthTriggered) {
               this.healthTriggered = true;
               Inventory.selectHotbarItem(mc, Items.TOTEM_OF_UNDYING);
            }
         } else {
            this.healthTriggered = false;
         }

         if (!mc.player.isOnGround()) {
            if (this.whenAirborne.get() && !this.airborneTriggered) {
               this.airborneTriggered = true;
               Inventory.selectHotbarItem(mc, Items.TOTEM_OF_UNDYING);
            }
         } else {
            this.airborneTriggered = false;
         }
      }
   }
}
