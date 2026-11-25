package need.clarity.modules.utility.crystaloptimizer;

import net.minecraft.resources.Identifier;

final class PayloadIds {
   private static final String NAMESPACE = "marlowcrystal";

   private PayloadIds() {
   }

   static Identifier id(String path) {
      return Identifier.fromNamespaceAndPath(NAMESPACE, path);
   }
}
