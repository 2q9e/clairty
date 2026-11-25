package need.clarity.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map.Entry;
import need.clarity.modules.ModuleRegistry;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Join;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.Connection;

public final class ServerProfileLoader {
   private static final int DEFAULT_PORT = 25565;
   private static volatile boolean registered = false;

   private ServerProfileLoader() {
   }

   public static void register() {
      if (!registered) {
         registered = true;

         try {
            ClientPlayConnectionEvents.JOIN.register((Join)(var0x, var1, var2) -> {
               try {
                  applyForConnection(var0x);
               } catch (Throwable var3) {
               }
            });
         } catch (Throwable var0) {
         }
      }
   }

   private static void applyForConnection(ClientPacketListener var0) {
      if (var0 != null) {
         List var3 = candidates(resolveRawAddress(var0));
         if (!var3.isEmpty()) {
            JsonObject var4 = ClarityConfig.getCurrent();
            if (var4 != null) {
               JsonObject var5 = asObject(var4.get("__serverProfiles"));
               if (var5 != null && var5.size() != 0) {
                  String var6 = matchProfile(var5, var3);
                  if (var6 != null && !var6.isEmpty()) {
                     JsonObject var7 = asObject(var4.get("__profiles"));
                     if (var7 != null) {
                        JsonObject var8 = asObject(var7.get(var6));
                        if (var8 != null) {
                           ClarityConfig.applyProfileSnapshot(var8);

                           try {
                              ClarityConfig.setActiveProfile(var6);
                           } catch (Throwable var9) {
                           }

                           ModuleRegistry.syncFromConfig();
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static String resolveRawAddress(ClientPacketListener var0) {
      try {
         ServerData var2 = var0.getServerData();
         if (var2 != null && var2.ip != null && !var2.ip.isBlank()) {
            return var2.ip;
         }
      } catch (Throwable var27) {
      }

      try {
         Connection var25 = var0.getConnection();
         if (var25 != null) {
            SocketAddress var3 = var25.getRemoteAddress();
            if (var3 != null) {
               return var3.toString();
            }
         }
      } catch (Throwable var26) {
      }

      return null;
   }

   private static List<String> candidates(String var0) {
      ArrayList var1 = new ArrayList(3);
      String var4 = normalise(var0);
      if (var4 == null) {
         return var1;
      } else {
         addUnique(var1, var4);
         String var5 = bareHost(var4);
         if (var5 != null && !var5.isEmpty()) {
            addUnique(var1, var5);
            if (!hasPort(var4)) {
               addUnique(var1, var5 + ":25565");
            }
         }

         return var1;
      }
   }

   private static void addUnique(List<String> var0, String var1) {
      if (var1 != null && !var1.isEmpty() && !var0.contains(var1)) {
         var0.add(var1);
      }
   }

   private static String normalise(String var0) {
      if (var0 == null) {
         return null;
      } else {
         String var4 = var0.trim();
         if (var4.isEmpty()) {
            return null;
         } else {
            int var5 = var4.lastIndexOf(47);
            if (var5 >= 0 && var5 < var4.length() - 1) {
               var4 = var4.substring(var5 + 1);
            }

            return var4.toLowerCase(Locale.ROOT);
         }
      }
   }

   private static String bareHost(String var0) {
      if (var0 == null) {
         return null;
      } else {
         if (var0.startsWith("[")) {
            int var5 = var0.indexOf(93);
            if (var5 > 0) {
               int var23 = var5 + 1;
               return var0.substring(0, var23);
            }
         }

         int var25 = var0.indexOf(58);
         String var18;
         if (var25 > 0) {
            var18 = var0.substring(0, var25);
         } else {
            var18 = var0;
         }

         return var18;
      }
   }

   private static boolean hasPort(String var0) {
      if (var0 == null) {
         return false;
      } else if (!var0.startsWith("[")) {
         boolean var10;
         if (var0.indexOf(58) >= 0) {
            var10 = true;
         } else {
            var10 = false;
         }

         return var10;
      } else {
         int var4 = var0.indexOf(93);
         boolean var18;
         if (var4 >= 0 && var4 + 1 < var0.length() && var0.charAt(var4 + 1) == ':') {
            var18 = true;
         } else {
            var18 = false;
         }

         return var18;
      }
   }

   private static String matchProfile(JsonObject var0, List<String> var1) {
      for (String var5 : var1) {
         for (Entry var7 : var0.entrySet()) {
            String var8 = normalise((String)var7.getKey());
            if (var8 != null && var8.equals(var5)) {
               JsonElement var9 = (JsonElement)var7.getValue();
               if (var9 != null && var9.isJsonPrimitive()) {
                  return var9.getAsString();
               }
            }
         }
      }

      return null;
   }

   private static JsonObject asObject(JsonElement var0) {
      JsonObject var5;
      if (var0 != null && var0.isJsonObject()) {
         var5 = var0.getAsJsonObject();
      } else {
         var5 = null;
      }

      return var5;
   }
}
