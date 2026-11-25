package need.clarity.modules.visual;

import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;

public class NoFOV extends ModuleBase {
   public static NoFOV a;
   private Double b;

   public NoFOV() {
      super("No FOV", "Visual");
      a = this;
      if (this.isEnabled()) {
         this.a();
      }
   }

   @Override
   public void onEnable() {
      this.a();
   }

   @Override
   public void onDisable() {
      this.b();
   }

   private void a() {
      Minecraft var3 = Minecraft.getInstance();
      if (var3 != null && var3.options != null) {
         if (this.b == null) {
            this.b = (Double)var3.options.fovEffectScale().get();
         }

         var3.options.fovEffectScale().set(0.0);
      }
   }

   private void b() {
      Minecraft var3 = Minecraft.getInstance();
      if (var3 != null && var3.options != null && this.b != null) {
         var3.options.fovEffectScale().set(this.b);
         this.b = null;
      }
   }
}
