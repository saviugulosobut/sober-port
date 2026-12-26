package dev.sober.mixin;

import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({PlayerListHud.class})
public interface PlayerListHudAccessor {
   @Accessor("field_2153")
   Text sober$getHeader();

   @Accessor("field_2154")
   Text sober$getFooter();
}
