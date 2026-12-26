package dev.sober.combat;

import dev.sober.setting.BlockListSetting;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.ItemSetting;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;

public final class NoHitDelayModule extends SoberModule {
   private final BoolSetting onlyItem;
   private final ItemSetting item;
   private final BoolSetting air;
   private final BoolSetting blocks;
   private final BlockListSetting whitelist;

   public NoHitDelayModule() {
      super("No Hit Delay", "Filter missed attacks and block swings");
      this.group("Options");
      this.onlyItem = this.flag("Only item", true);
      this.item = this.item("Item", Items.AIR);
      this.air = this.flag("Air", true);
      this.blocks = this.flag("Blocks", false);
      this.whitelist = this.blocks("Allowed blocks");
   }

   private boolean matchesItem() {
      return mc.player != null && (!this.onlyItem.get() || mc.player.getMainHandStack().getItem() == this.item.get());
   }

   private boolean cancelBlockAction() {
      if (!this.blocks.get()) {
         return false;
      } else if (this.whitelist.get().isEmpty()) {
         return true;
      } else {
         return mc.world != null && mc.crosshairTarget instanceof BlockHitResult hit
            ? !this.whitelist.get().contains(mc.world.getBlockState(hit.getBlockPos()).getBlock())
            : true;
      }
   }

   @Override
   public void attack(Action event) {
      if (this.matchesItem() && mc.crosshairTarget != null) {
         switch (mc.crosshairTarget.getType()) {
            case MISS:
               if (this.air.get()) {
                  event.cancel();
               }
               break;
            case BLOCK:
               if (this.cancelBlockAction()) {
                  event.cancel();
               }
         }
      }
   }

   @Override
   public void mine(Action event) {
      if (this.matchesItem() && mc.crosshairTarget != null && mc.crosshairTarget.getType() == Type.BLOCK && this.cancelBlockAction()) {
         event.cancel();
      }
   }
}
