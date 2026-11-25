package need.clarity.modules.visual;

import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;
import net.minecraft.world.entity.LivingEntity;

public class HealthTags extends ModuleBase {
   private static HealthTags a;

   public HealthTags() {
      super("Health Tags", "Visual");
      a = this;
      Hooks.bool0("HealthTags.enabled", () -> {
         boolean var3;
         if (a != null && a.isEnabled()) {
            var3 = true;
         } else {
            var3 = false;
         }

         return var3;
      });
      Hooks.dbl1("HealthTags.displayHp", var0 -> a((LivingEntity)var0));
      Hooks.obj2("HealthTags.color", (var0, var1) -> a(((Float)var0).floatValue(), ((Float)var1).floatValue()));
   }

   public static HealthTags a() {
      return a;
   }

   public static int a(float var0, float var1) {
      if (var1 <= 0.0F) {
         return -1;
      } else {
         float var4 = var0 / var1;
         if (var4 >= 0.8F) {
            return -11141291;
         } else if (var4 >= 0.5F) {
            return -171;
         } else {
            return var4 >= 0.25F ? -22016 : -43691;
         }
      }
   }

   public static int a(LivingEntity var0) {
      int var5 = Math.round(var0.getHealth());
      return Math.max(0, var5);
   }
}
