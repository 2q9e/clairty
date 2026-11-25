package need.clarity.compat;

public final class SodiumCompat {
   private static final boolean SODIUM_PRESENT = detect();

   private SodiumCompat() {
   }

   private static boolean detect() {
      String[] sodiumClassNames = new String[2];
      String modernSodiumClassName = "net.caffeinemc.mods.sodium.client.SodiumClientMod";
      sodiumClassNames[0] = modernSodiumClassName;
      String legacySodiumClassName = "me.jellysquid.mods.sodium.client.SodiumClientMod";
      sodiumClassNames[1] = legacySodiumClassName;

      for (String className : sodiumClassNames) {
         try {
            Class.forName(className);
            return true;
         } catch (ClassNotFoundException ignored) {
         }
      }

      return false;
   }

   public static boolean isSodiumPresent() {
      return SODIUM_PRESENT;
   }
}
