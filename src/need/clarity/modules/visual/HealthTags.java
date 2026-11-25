package need.clarity.modules.visual;

import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;
import net.minecraft.world.entity.LivingEntity;

public class HealthTags extends ModuleBase {
   private static HealthTags instance;

   public HealthTags() {
      super("Health Tags", "Visual");
      instance = this;
      Hooks.bool0("HealthTags.enabled", HealthTags::isActive);
      Hooks.dbl1("HealthTags.displayHp", entity -> getDisplayedHealth((LivingEntity)entity));
      Hooks.obj2("HealthTags.color", (health, maxHealth) -> getHealthColor(((Float)health).floatValue(), ((Float)maxHealth).floatValue()));
   }

   public static HealthTags getModuleInstance() {
      return instance;
   }

   public static boolean isActive() {
      return instance != null && instance.isEnabled();
   }

   public static int getHealthColor(float health, float maxHealth) {
      if (maxHealth <= 0.0F) {
         return -1;
      } else {
         float healthRatio = health / maxHealth;
         if (healthRatio >= 0.8F) {
            return -11141291;
         } else if (healthRatio >= 0.5F) {
            return -171;
         } else {
            return healthRatio >= 0.25F ? -22016 : -43691;
         }
      }
   }

   public static int getDisplayedHealth(LivingEntity entity) {
      return Math.max(0, Math.round(entity.getHealth()));
   }
}
