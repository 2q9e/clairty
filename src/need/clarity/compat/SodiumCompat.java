package need.clarity.compat;

public final class SodiumCompat {
   private static final boolean SODIUM_PRESENT = detect();

   private SodiumCompat() {
   }

   private static boolean detect() {
      String[] var9 = new String[2];
      String var2 = "net.caffeinemc.mods.sodium.client.SodiumClientMod";
      var9[0] = var2;
      String var25 = "me.jellysquid.mods.sodium.client.SodiumClientMod";
      var9[1] = var25;

      for (String var7 : var9) {
         try {
            Class.forName(var7);
            return true;
         } catch (ClassNotFoundException var26) {
         }
      }

      return false;
   }

   public static boolean isSodiumPresent() {
      return SODIUM_PRESENT;
   }
}
