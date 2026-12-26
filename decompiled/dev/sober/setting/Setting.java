package dev.sober.setting;

import com.google.gson.JsonElement;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public abstract class Setting<T> {
   public final String name;
   public final String description;
   protected final T defaultValue;
   protected T value;
   private String group = "General";
   private BooleanSupplier visible = () -> true;
   private Consumer<T> onChanged;

   protected Setting(String var1, String var2, T var3) {
      this.name = var1;
      this.description = var2;
      this.defaultValue = (T)var3;
      this.value = (T)var3;
   }

   public T get() {
      return this.value;
   }

   public void set(T var1) {
      if (var1 != null) {
         Object var2 = this.validate((T)var1);
         if (var2 != null && !var2.equals(this.value)) {
            this.value = (T)var2;
            if (this.onChanged != null) {
               this.onChanged.accept(this.value);
            }
         }
      }
   }

   public void reset() {
      this.set(this.defaultValue);
   }

   public JsonElement defaultJson() {
      Object var1 = this.value;
      this.value = this.defaultValue;

      JsonElement var2;
      try {
         var2 = this.save();
      } finally {
         this.value = (T)var1;
      }

      return var2;
   }

   public void apply(JsonElement var1) {
      Object var2 = this.value;
      this.load(var1);
      if (this.onChanged != null && this.value != null && !this.value.equals(var2)) {
         this.onChanged.accept(this.value);
      }
   }

   protected T validate(T var1) {
      return (T)var1;
   }

   public Setting<T> visible(BooleanSupplier var1) {
      this.visible = var1;
      return this;
   }

   public Setting<T> onChanged(Consumer<T> var1) {
      this.onChanged = var1;
      return this;
   }

   public void setGroup(String var1) {
      this.group = var1;
   }

   public String getGroup() {
      return this.group;
   }

   public boolean isVisible() {
      return this.visible.getAsBoolean();
   }

   public abstract String display();

   public abstract JsonElement save();

   public abstract void load(JsonElement var1);
}
