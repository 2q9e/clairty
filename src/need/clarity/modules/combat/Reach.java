package need.clarity.modules.combat;

import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.ModuleRegistry;

public class Reach extends ModuleBase {
   public Reach() {
      super("Reach", "Combat");
      Hooks.dbl0("Reach.block", Reach::getBlockReach);
      Hooks.dbl0("Reach.entity", Reach::getEntityReach);
   }

   public static float getBlockReach() {
      Reach reach = (Reach)ModuleRegistry.get("Reach");
      return reach != null && reach.isEnabled() ? reach.getSetting("Block Reach", 4.5F) : -1.0F;
   }

   public static float getEntityReach() {
      Reach reach = (Reach)ModuleRegistry.get("Reach");
      return reach != null && reach.isEnabled() ? reach.getSetting("Entity Reach", 3.0F) : -1.0F;
   }
}
