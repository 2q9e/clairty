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
            ClientPlayConnectionEvents.JOIN.register((Join)(packetListener, packetSender, minecraftClient) -> {
               try {
                  applyForConnection(packetListener);
               } catch (Throwable ignoredJoinHandlerFailure) {
               }
            });
         } catch (Throwable ignoredRegistrationFailure) {
         }
      }
   }

   private static void applyForConnection(ClientPacketListener packetListener) {
      if (packetListener != null) {
         List<String> addressCandidates = candidates(resolveRawAddress(packetListener));
         if (!addressCandidates.isEmpty()) {
            JsonObject currentConfig = ClarityConfig.getCurrent();
            if (currentConfig != null) {
               JsonObject serverProfiles = asObject(currentConfig.get("__serverProfiles"));
               if (serverProfiles != null && serverProfiles.size() != 0) {
                  String profileId = matchProfile(serverProfiles, addressCandidates);
                  if (profileId != null && !profileId.isEmpty()) {
                     JsonObject profilesById = asObject(currentConfig.get("__profiles"));
                     if (profilesById != null) {
                        JsonObject profileSnapshot = asObject(profilesById.get(profileId));
                        if (profileSnapshot != null) {
                           ClarityConfig.applyProfileSnapshot(profileSnapshot);

                           try {
                              ClarityConfig.setActiveProfile(profileId);
                           } catch (Throwable ignoredActiveProfileFailure) {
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

   private static String resolveRawAddress(ClientPacketListener packetListener) {
      try {
         ServerData serverData = packetListener.getServerData();
         if (serverData != null && serverData.ip != null && !serverData.ip.isBlank()) {
            return serverData.ip;
         }
      } catch (Throwable ignoredServerDataLookupFailure) {
      }

      try {
         Connection connection = packetListener.getConnection();
         if (connection != null) {
            SocketAddress remoteAddress = connection.getRemoteAddress();
            if (remoteAddress != null) {
               return remoteAddress.toString();
            }
         }
      } catch (Throwable ignoredRemoteAddressLookupFailure) {
      }

      return null;
   }

   private static List<String> candidates(String rawAddress) {
      ArrayList<String> addressCandidates = new ArrayList<>(3);
      String normalizedAddress = normalise(rawAddress);
      if (normalizedAddress == null) {
         return addressCandidates;
      } else {
         addUnique(addressCandidates, normalizedAddress);
         String bareHostname = bareHost(normalizedAddress);
         if (bareHostname != null && !bareHostname.isEmpty()) {
            addUnique(addressCandidates, bareHostname);
            if (!hasPort(normalizedAddress)) {
               addUnique(addressCandidates, bareHostname + ":25565");
            }
         }

         return addressCandidates;
      }
   }

   private static void addUnique(List<String> addressCandidates, String candidateAddress) {
      if (candidateAddress != null && !candidateAddress.isEmpty() && !addressCandidates.contains(candidateAddress)) {
         addressCandidates.add(candidateAddress);
      }
   }

   private static String normalise(String rawAddress) {
      if (rawAddress == null) {
         return null;
      } else {
         String normalizedAddress = rawAddress.trim();
         if (normalizedAddress.isEmpty()) {
            return null;
         } else {
            int lastPathSeparator = normalizedAddress.lastIndexOf(47);
            if (lastPathSeparator >= 0 && lastPathSeparator < normalizedAddress.length() - 1) {
               normalizedAddress = normalizedAddress.substring(lastPathSeparator + 1);
            }

            return normalizedAddress.toLowerCase(Locale.ROOT);
         }
      }
   }

   private static String bareHost(String hostAndPort) {
      if (hostAndPort == null) {
         return null;
      } else {
         if (hostAndPort.startsWith("[")) {
            int closingBracketIndex = hostAndPort.indexOf(93);
            if (closingBracketIndex > 0) {
               int bracketedHostEnd = closingBracketIndex + 1;
               return hostAndPort.substring(0, bracketedHostEnd);
            }
         }

         int portSeparator = hostAndPort.indexOf(58);
         String hostname;
         if (portSeparator > 0) {
            hostname = hostAndPort.substring(0, portSeparator);
         } else {
            hostname = hostAndPort;
         }

         return hostname;
      }
   }

   private static boolean hasPort(String hostAndPort) {
      if (hostAndPort == null) {
         return false;
      } else if (!hostAndPort.startsWith("[")) {
         boolean hasColonPort;
         if (hostAndPort.indexOf(58) >= 0) {
            hasColonPort = true;
         } else {
            hasColonPort = false;
         }

         return hasColonPort;
      } else {
         int closingBracketIndex = hostAndPort.indexOf(93);
         boolean hasBracketedPort;
         if (closingBracketIndex >= 0 && closingBracketIndex + 1 < hostAndPort.length() && hostAndPort.charAt(closingBracketIndex + 1) == ':') {
            hasBracketedPort = true;
         } else {
            hasBracketedPort = false;
         }

         return hasBracketedPort;
      }
   }

   private static String matchProfile(JsonObject serverProfiles, List<String> addressCandidates) {
      for (String candidateAddress : addressCandidates) {
         for (Entry<String, JsonElement> profileEntry : serverProfiles.entrySet()) {
            String normalizedProfileAddress = normalise(profileEntry.getKey());
            if (normalizedProfileAddress != null && normalizedProfileAddress.equals(candidateAddress)) {
               JsonElement profileValue = profileEntry.getValue();
               if (profileValue != null && profileValue.isJsonPrimitive()) {
                  return profileValue.getAsString();
               }
            }
         }
      }

      return null;
   }

   private static JsonObject asObject(JsonElement jsonElement) {
      JsonObject jsonObject;
      if (jsonElement != null && jsonElement.isJsonObject()) {
         jsonObject = jsonElement.getAsJsonObject();
      } else {
         jsonObject = null;
      }

      return jsonObject;
   }
}
