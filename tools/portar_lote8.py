#!/usr/bin/env python3
"""Modelos de itens (totem, perola) no sistema da 1.21.1."""
from pathlib import Path

J = Path("src/main/java/dusk")

items = J / "mix/Items.java"
if "class_10442" in items.read_text():
    items.write_text('''package dusk.mix;

import dusk.Dusk;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ItemRenderer.class})
abstract class Items {
   @Inject(method = {"getModel"}, at = {@At("RETURN")}, cancellable = true)
   private void sober$model(ItemStack stack, World world, LivingEntity entity, int seed, CallbackInfoReturnable<BakedModel> cir) {
      Identifier id = Registries.ITEM.getId(stack.getItem());
      Identifier custom = Dusk.item(id);
      if (!custom.equals(id)) {
         Identifier model = Identifier.of(custom.getNamespace(), "item/" + custom.getPath());
         BakedModel baked = MinecraftClient.getInstance().getBakedModelManager().getModel(model);
         if (baked != null) {
            cir.setReturnValue(baked);
         }
      }
   }
}
''')

entry = J / "light/Entry.java"
t = entry.read_text()
if "ModelLoadingPlugin" not in t:
    t = t.replace("import net.fabricmc.api.ClientModInitializer;\n",
        "import net.fabricmc.api.ClientModInitializer;\n"
        "import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;\n"
        "import net.minecraft.util.Identifier;\n")
    t = t.replace("   public void onInitializeClient() {\n",
        "   public void onInitializeClient() {\n"
        "      ModelLoadingPlugin.register(ctx -> {\n"
        "         for (int i = 0; i <= 37; i++) {\n"
        "            ctx.addModels(Identifier.of(\"dusk\", \"item/v2_\" + i));\n"
        "         }\n"
        "      });\n")
    entry.write_text(t)
