package dev.sober.module;

import dev.sober.gui.Notifications;
import dev.sober.render.Render3D;
import dev.sober.setting.Setting;
import dev.sober.util.Chat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.WorldChunk;

public abstract class Module {
   protected static MinecraftClient mc = MinecraftClient.getInstance();
   public final String name;
   public final String description;
   public final Category category;
   private final List<Setting<?>> settings = new ArrayList<>();
   private String currentGroup = "General";
   private boolean enabled;
   private int key = -1;
   private long enabledAt;

   public static void bindClient() {
      if (mc == null) {
         mc = MinecraftClient.getInstance();
      }
   }

   protected Module(String var1, String var2, Category var3) {
      this.name = var1;
      this.description = var2;
      this.category = var3;
   }

   protected void group(String var1) {
      this.currentGroup = var1;
   }

   protected <T> Setting<T> add(Setting<T> var1) {
      var1.setGroup(this.currentGroup);
      this.settings.add(var1);
      return var1;
   }

   public List<Setting<?>> getSettings() {
      return Collections.unmodifiableList(this.settings);
   }

   public boolean isActive() {
      return Exclusions.allow(this.enabled, this);
   }

   public void toggle() {
      this.setEnabled(!this.enabled);
   }

   public void setEnabled(boolean var1) {
      var1 = Exclusions.allow(var1, this);
      if (this.enabled != var1) {
         this.enabled = Exclusions.allow(var1, this);
         if (var1) {
            this.enabledAt = System.currentTimeMillis();
            this.onEnable();
         } else {
            this.onDisable();
         }

         Notifications.toggled(this);
      }
   }

   public float fadeIn() {
      float var1 = Math.min(1.0F, (float)(System.currentTimeMillis() - this.enabledAt) / 600.0F);
      float var2 = 1.0F - var1;
      return 1.0F - var2 * var2 * var2;
   }

   public void setEnabledSilently(boolean var1) {
      var1 = Exclusions.allow(var1, this);
      this.enabled = Exclusions.allow(var1, this);
   }

   public int getKey() {
      return this.key;
   }

   public void setKey(int var1) {
      this.key = var1;
   }

   public String getInfoString() {
      return null;
   }

   public boolean showInHud() {
      return true;
   }

   public boolean bindable() {
      return true;
   }

   public void onEnable() {
   }

   public void onDisable() {
   }

   public void onTick() {
   }

   public void onRender(Render3D var1) {
   }

   public void onChunkLoad(WorldChunk var1) {
   }

   public void onBlockUpdate(BlockPos var1, BlockState var2, BlockState var3) {
   }

   public void onGameLeft() {
   }

   public boolean onEntitySpawn(EntitySpawnS2CPacket var1) {
      return false;
   }

   protected void info(String var1, Object... var2) {
      Chat.info(this.name, String.format(var1, var2));
   }

   protected void warning(String var1, Object... var2) {
      Chat.warning(this.name, String.format(var1, var2));
   }

   protected void error(String var1, Object... var2) {
      Chat.error(this.name, String.format(var1, var2));
   }
}
