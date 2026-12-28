package dusk.lighthooks;

import java.util.List;
import java.util.Map;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPart.Cuboid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({ModelPart.class})
public interface M1605 {
   @Accessor("cuboids")
   List<Cuboid> soberGlow$cubes();

   @Accessor("children")
   Map<String, ModelPart> soberGlow$children();
}
