#!/usr/bin/env python3
"""Brilho (radiance) sem o submit collector da 1.21.11."""
import re
from pathlib import Path

J = Path("src/main/java/dusk")

def troca(t, velho, novo):
    assert velho in t, "nao achei: " + velho[:60]
    return t.replace(velho, novo)

def bloco(t, inicio, fim, novo):
    a = t.index(inicio)
    b = t.index(fim, a)
    return t[:a] + novo + t[b:]

sp = J / "light/s.java"
s = sp.read_text()
if "class_11659" in s:
    s = troca(s, "import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;\n", "")
    s = troca(s, "import net.minecraft.class_10017;\n", "")
    s = troca(s, "import net.minecraft.class_11659;\n", "import net.minecraft.client.render.VertexConsumerProvider;\n")
    s = re.sub(r"   private static final RenderStateDataKey<s\.k> MARK = .*\n", "", s)
    s = troca(s, "public static void extract(Entity var0, class_10017 var1) {", "public static int extract(Entity var0, float tickDelta) {")
    s = troca(s, "if (active && inLevel && !var1.field_53333) {", "if (active && inLevel && !var0.isInvisible()) {")
    a = s.index("public static int extract(")
    b = s.index("private static boolean radiates(")
    m = s[a:b]
    m = troca(m, "return;\n            }\n\n            double var4 = Math.sqrt(var1.field_53332);",
        "return 0;\n            }\n\n            Vec3d pos = var0.getLerpedPos(tickDelta);\n"
        "            double var4 = var3.gameRenderer.getCamera().getPos().distanceTo(pos);")
    m = troca(m, "if (var4 > var6) {\n               return;", "if (var4 > var6) {\n               return 0;")
    m = m.replace("var1.field_53329", "var0.getWidth()").replace("var1.field_53330", "var0.getHeight()")
    for campo, eixo in (("53325", "x"), ("53326", "y"), ("53327", "z")):
        m = m.replace("var1.field_" + campo, "pos." + eixo)
    m = troca(m, "var1.setData(MARK, new s.k(frame, var24));", "return var24;")
    m = troca(m, "            fail(var20);\n         }\n      }\n", "            fail(var20);\n         }\n      }\n\n      return 0;\n")
    s = s[:a] + m + s[b:]
    s = bloco(s, "   public static class_11659 collector(", "   public static void onDamage(",
        """   public static VertexConsumerProvider collector(int slot, VertexConsumerProvider root) {
      if (slot > 0 && active) {
         int marker = MARKER | slot;
         return new w(root, () -> marker);
      } else {
         return root;
      }
   }

""")
    s = bloco(s, "   public static void hudProjection(", "   public static float handLight(", "")
    s = bloco(s, "   public static class_11659 handCollector(", "   public static void submittingItem(",
        """   public static void beginHand() {
      if (active) {
         handMatrix.set(RenderSystem.getProjectionMatrix()).mul(RenderSystem.getModelViewMatrix());
         reset(armBounds);
         reset(heldBounds);
         submittingItem = false;
         heldNow[0] = heldNow[1] = null;
      }
   }

   public static VertexConsumerProvider handCollector(VertexConsumerProvider root) {
      ItemGlow glowing = ItemGlow.RADIANCE;
      boolean arm = glowing.hand.enabled();
      boolean held = glowing.items.enabled();
      return active && (arm || held) ? new w(root, new s.i(arm, held)) : root;
   }

""")
    s = re.sub(r"      @Override\n      public void model\(Model var1.*?(?=   private static final class n )",
        """      @Override
      public VertexConsumer measure() {
         return new s.medida(this.bounds());
      }
   }

   private static final class medida extends s.n {
      private static final Matrix4f IDENTIDADE = new Matrix4f();
      private final float[] bounds;

      medida(float[] bounds) {
         this.bounds = bounds;
      }

      @Override
      public VertexConsumer vertex(float x, float y, float z) {
         s.include(IDENTIDADE, x, y, z, this.bounds);
         return this;
      }
   }

""", s, flags=re.S)
    s = troca(s, "private static final class n implements VertexConsumer {", "private static class n implements VertexConsumer {")
    s = bloco(s, "   private static void measure(ModelPart", "   private static void include(", "")
    for imp in ("net.minecraft.client.model.Model", "net.minecraft.client.model.ModelPart",
                "net.minecraft.client.model.ModelPart.Cuboid", "net.minecraft.client.render.model.BakedQuad",
                "net.minecraft.client.util.math.MatrixStack", "dusk.lighthooks.M1605", "org.joml.Vector3fc"):
        s = s.replace("import %s;\n" % imp, "")
    sp.write_text(s)

    (J / "light/w.java").write_text('''package dusk.light;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexConsumers;

/** Desenha normalmente e copia os vertices para a mascara do brilho. */
final class w implements VertexConsumerProvider {
   private final VertexConsumerProvider root;
   private final w.a marker;

   w(VertexConsumerProvider root, w.a marker) {
      this.root = root;
      this.marker = marker;
   }

   @Override
   public VertexConsumer getBuffer(RenderLayer layer) {
      VertexConsumer base = this.root.getBuffer(layer);
      int id = layer.isOutline() ? 0 : this.marker.marker();
      VertexConsumer mask = id == 0 ? null : s.maskBuffer(id, layer);
      if (mask == null) {
         return base;
      }

      VertexConsumer measure = this.marker.measure();
      return measure == null ? VertexConsumers.union(mask, base) : VertexConsumers.union(measure, mask, base);
   }

   interface a {
      int marker();

      default VertexConsumer measure() {
         return null;
      }
   }
}
''')

    (J / "lighthooks/M1670.java").write_text('''package dusk.lighthooks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dusk.light.s;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({EntityRenderDispatcher.class})
public abstract class M1670 {
   @WrapOperation(
      method = {"render"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/entity/EntityRenderer;render(Lnet/minecraft/entity/Entity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"
      )}
   )
   private void soberGlow$radiance(EntityRenderer<?> renderer, Entity entity, float yaw, float tickDelta, MatrixStack matrices,
         VertexConsumerProvider consumers, int light, Operation<Void> original) {
      int slot = s.extract(entity, tickDelta);
      original.call(new Object[]{renderer, entity, yaw, tickDelta, matrices, s.collector(slot, consumers), light});
   }
}
''')

    (J / "lighthooks/M1671.java").write_text('''package dusk.lighthooks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dusk.light.s;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({GameRenderer.class})
public abstract class M1671 {
   @WrapOperation(
      method = {"renderHand"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;Lnet/minecraft/client/network/ClientPlayerEntity;I)V"
      )}
   )
   private void soberGlow$radianceHand(HeldItemRenderer renderer, float tickDelta, MatrixStack matrices,
         VertexConsumerProvider.Immediate consumers, ClientPlayerEntity player, int light, Operation<Void> original) {
      s.beginHand();
      original.call(new Object[]{renderer, tickDelta, matrices, consumers, player, light});
      s.drawHandMask();
   }

   @Inject(method = {"renderWorld"}, at = {@At("TAIL")})
   private void soberGlow$radianceLight(RenderTickCounter counter, CallbackInfo ci) {
      s.composite();
   }
}
''')

    hp = J / "lighthooks/M1672.java"
    h = hp.read_text()
    h = troca(h, "public abstract class M1672 {\n", '''public abstract class M1672 {
   @WrapOperation(
      method = {"renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;Lnet/minecraft/client/network/ClientPlayerEntity;I)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderFirstPersonItem(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/util/Hand;FLnet/minecraft/item/ItemStack;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"
      )}
   )
   private void soberGlow$radianceProvider(HeldItemRenderer renderer, AbstractClientPlayerEntity player, float tickDelta, float pitch,
         Hand hand, float swing, ItemStack stack, float equip, MatrixStack matrices, VertexConsumerProvider consumers, int light,
         Operation<Void> original) {
      original.call(new Object[]{renderer, player, tickDelta, pitch, hand, swing, stack, equip, matrices, s.handCollector(consumers), light});
   }

''')
    h = troca(h, "import dusk.light.s;\n",
        "import dusk.light.s;\nimport net.minecraft.client.network.AbstractClientPlayerEntity;\nimport net.minecraft.util.Hand;\n")
    hp.write_text(h)
