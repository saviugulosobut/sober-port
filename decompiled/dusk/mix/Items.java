package dusk.mix;

import dusk.Dusk;
import net.minecraft.client.item.ItemModelManager;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({ItemModelManager.class})
abstract class Items {
   @ModifyVariable(
      method = {"method_65596"},
      at = @At("STORE"),
      ordinal = 0
   )
   private Identifier model(Identifier var1) {
      return Dusk.item(var1);
   }
}
