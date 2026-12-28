package dusk.light;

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
