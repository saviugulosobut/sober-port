package dev.sober.combat;

import dev.sober.setting.BoolSetting;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class TotemOffhandModule extends SoberModule {
   private final SoberModule.NumberOption switchDelay;
   private final SoberModule.NumberOption equipDelay;
   private final SoberModule.NumberOption healthThreshold;
   private final BoolSetting switchBack;
   private final BoolSetting healthCheck;
   private int remainingTicks;
   private int previousSlot = -1;
   private boolean active;
   private boolean equipWaiting;
   private boolean swapped;

   public TotemOffhandModule() {
      super("Totem Offhand", "Switch to a hotbar totem and equip it offhand");
      this.group("Timing");
      this.switchDelay = this.number("Switch delay", 0.0, 5.0, 0.0, 1.0);
      this.equipDelay = this.number("Equip delay", 1.0, 5.0, 1.0, 1.0);
      this.group("Options");
      this.switchBack = this.flag("Switch back", false);
      this.healthCheck = this.flag("Health check", false);
      this.healthThreshold = this.number("Health threshold", 2.0, 20.0, 1.0, 0.5);
   }

   @Override
   public void onEnable() {
      this.reset();
   }

   private void reset() {
      this.remainingTicks = 0;
      this.previousSlot = -1;
      this.active = this.equipWaiting = this.swapped = false;
   }

   @Override
   public void tick(Action event) {
      if (mc.currentScreen == null && mc.player != null && mc.getNetworkHandler() != null) {
         if (this.remainingTicks > 0) {
            this.remainingTicks--;
         } else if (!this.active) {
            if (!mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
               if (!this.healthCheck.get() || !(mc.player.getHealth() > this.healthThreshold.getDoubleValue())) {
                  this.reset();
                  this.active = true;
                  this.remainingTicks = this.switchDelay.getIntValue();
               }
            }
         } else {
            if (this.previousSlot == -1) {
               this.previousSlot = mc.player.getInventory().getSelectedSlot();
            }

            if (!InventoryUtils.selectHotbarItem(Items.TOTEM_OF_UNDYING)) {
               this.reset();
            } else if (!this.equipWaiting) {
               this.remainingTicks = this.equipDelay.getIntValue();
               this.equipWaiting = true;
            } else if (!this.swapped) {
               mc.getNetworkHandler()
                  .getConnection()
                  .send(
                     new PlayerActionC2SPacket(
                        net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ORIGIN, Direction.DOWN
                     )
                  );
               this.swapped = true;
               if (this.switchBack.get()) {
                  this.remainingTicks = this.switchDelay.getIntValue();
               } else {
                  this.reset();
               }
            } else {
               if (this.previousSlot != -1) {
                  InventoryUtils.selectHotbarSlot(this.previousSlot);
               }

               this.reset();
            }
         }
      }
   }
}
