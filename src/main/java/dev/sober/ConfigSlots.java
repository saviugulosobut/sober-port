package dev.sober;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.sober.module.Module;
import java.util.zip.DataFormatException;

public final class ConfigSlots {
   public static final int COUNT = 5;
   public static final String FORMAT = "soberclient-config";
   public static final String PREFIX = "SC-";
   private static final String OLD_PREFIX = "YC-";

   private ConfigSlots() {
   }

   public static void reset() {
   }

   private static void ensureLoaded() {
   }

   private static void write() {
   }

   public static String name(int var0) {
      return "";
   }

   public static boolean empty(int var0) {
      return false;
   }

   public static int active() {
      return 0;
   }

   public static long savedAt(int var0) {
      return 0L;
   }

   public static int firstEmpty() {
      return 0;
   }

   public static int enabledCount(int var0) {
      return 0;
   }

   public static String unpack(String var0) {
      return "";
   }

   public static void delete(int var0) {
   }

   public static void rename(int var0, String var1) {
   }

   private static JsonElement clean(JsonElement var0) {
      return null;
   }

   private static boolean sensitive(Module var0) {
      return false;
   }

   public static void save(int var0) {
   }

   public static boolean activate(int var0) {
      return false;
   }

   public static boolean imported(int var0) {
      return false;
   }

   public static String export(int var0) {
      return "";
   }

   private static String version() {
      return "";
   }

   private static boolean flag(JsonObject var0, String var1) {
      return false;
   }

   private static int number(JsonObject var0, String var1, int var2) {
      return 0;
   }

   private static long stamp(JsonObject var0, String var1) {
      return 0L;
   }

   private static String text(JsonObject var0, String var1) {
      return "";
   }

   private static String store(int var0, JsonObject var1, JsonElement var2, String var3, long var4) {
      return "";
   }

   private static String decode(String var0) throws DataFormatException {
      return "";
   }

   private static String importCode(int var0, String var1) {
      return "";
   }

   public static String importJson(int var0, String var1) {
      return "";
   }

   private static Module module(String var0) {
      return null;
   }
}
