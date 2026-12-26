package dev.sober.util;

import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.util.StringIdentifiable;
import net.minecraft.util.dynamic.CodecHolder;
import net.minecraft.world.gen.densityfunction.DensityFunction;
import net.minecraft.world.gen.densityfunction.DensityFunction.DensityFunctionVisitor;
import net.minecraft.world.gen.densityfunction.DensityFunction.EachApplier;
import net.minecraft.world.gen.densityfunction.DensityFunction.NoisePos;
import net.minecraft.world.gen.densityfunction.DensityFunction.UnblendedNoisePos;
import net.minecraft.world.gen.densityfunction.DensityFunctionTypes.Wrapping;

public final class ExactDensity {
   private ExactDensity() {
   }

   public static DensityFunction of(DensityFunction root) {
      return root.apply(df -> {
         if (df instanceof Wrapping w) {
            Object type = w.type();
            String name = type instanceof StringIdentifiable id ? id.asString() : String.valueOf(type);
            if ("interpolated".equals(name)) {
               return new ExactDensity.Interpolated(w.wrapped());
            }

            if ("flat_cache".equals(name)) {
               return new ExactDensity.Flat(w.wrapped());
            }
         }

         return df;
      });
   }

   private static long key(int x, int y, int z) {
      return (x & 67108863L) << 38 | (y & 4095L) << 26 | z & 67108863L;
   }

   private static double lerp(double t, double a, double b) {
      return a + (b - a) * t;
   }

   private record Flat(DensityFunction wrapped, ConcurrentHashMap<Long, Double> cells) implements DensityFunction {
      Flat(DensityFunction wrapped) {
         this(wrapped, new ConcurrentHashMap<>());
      }

      @Override
      public double sample(NoisePos pos) {
         int qx = Math.floorDiv(pos.blockX(), 4);
         int qz = Math.floorDiv(pos.blockZ(), 4);
         long k = ExactDensity.key(qx, 0, qz);
         Double v = this.cells.get(k);
         if (v == null) {
            v = this.wrapped.sample(new UnblendedNoisePos(qx * 4, 0, qz * 4));
            if (this.cells.size() > 500000) {
               this.cells.clear();
            }

            this.cells.put(k, v);
         }

         return v;
      }

      @Override
      public void fill(double[] densities, EachApplier applier) {
         applier.fill(densities, this);
      }

      @Override
      public DensityFunction apply(DensityFunctionVisitor visitor) {
         return visitor.apply(new ExactDensity.Flat(this.wrapped.apply(visitor)));
      }

      @Override
      public double minValue() {
         return this.wrapped.minValue();
      }

      @Override
      public double maxValue() {
         return this.wrapped.maxValue();
      }

      @Override
      public CodecHolder<? extends DensityFunction> getCodecHolder() {
         return this.wrapped.getCodecHolder();
      }
   }

   private record Interpolated(DensityFunction wrapped, ConcurrentHashMap<Long, Double> corners) implements DensityFunction {
      Interpolated(DensityFunction wrapped) {
         this(wrapped, new ConcurrentHashMap<>());
      }

      private double corner(int cx, int cy, int cz) {
         long k = ExactDensity.key(cx, cy, cz);
         Double v = this.corners.get(k);
         if (v == null) {
            v = this.wrapped.sample(new UnblendedNoisePos(cx * 4, cy * 8, cz * 4));
            if (this.corners.size() > 1500000) {
               this.corners.clear();
            }

            this.corners.put(k, v);
         }

         return v;
      }

      @Override
      public double sample(NoisePos pos) {
         int x = pos.blockX();
         int y = pos.blockY();
         int z = pos.blockZ();
         int cx = Math.floorDiv(x, 4);
         int cy = Math.floorDiv(y, 8);
         int cz = Math.floorDiv(z, 4);
         double tx = (x - cx * 4) / 4.0;
         double ty = (y - cy * 8) / 8.0;
         double tz = (z - cz * 4) / 4.0;
         double x00 = ExactDensity.lerp(tx, this.corner(cx, cy, cz), this.corner(cx + 1, cy, cz));
         double x10 = ExactDensity.lerp(tx, this.corner(cx, cy + 1, cz), this.corner(cx + 1, cy + 1, cz));
         double x01 = ExactDensity.lerp(tx, this.corner(cx, cy, cz + 1), this.corner(cx + 1, cy, cz + 1));
         double x11 = ExactDensity.lerp(tx, this.corner(cx, cy + 1, cz + 1), this.corner(cx + 1, cy + 1, cz + 1));
         return ExactDensity.lerp(tz, ExactDensity.lerp(ty, x00, x10), ExactDensity.lerp(ty, x01, x11));
      }

      @Override
      public void fill(double[] densities, EachApplier applier) {
         applier.fill(densities, this);
      }

      @Override
      public DensityFunction apply(DensityFunctionVisitor visitor) {
         return visitor.apply(new ExactDensity.Interpolated(this.wrapped.apply(visitor)));
      }

      @Override
      public double minValue() {
         return this.wrapped.minValue();
      }

      @Override
      public double maxValue() {
         return this.wrapped.maxValue();
      }

      @Override
      public CodecHolder<? extends DensityFunction> getCodecHolder() {
         return this.wrapped.getCodecHolder();
      }
   }
}
