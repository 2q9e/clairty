package need.clarity.modules.visual;

import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;

public class NoBob extends ModuleBase {
   public static NoBob a;
   private Boolean b;

   public NoBob() {
      super("No Bob", "Visual");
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
            this.b = (Boolean)var3.options.bobView().get();
         }

         var3.options.bobView().set(false);
      }
   }

   private void b() {
      Minecraft var3 = Minecraft.getInstance();
      if (var3 != null && var3.options != null && this.b != null) {
         var3.options.bobView().set(this.b);
         this.b = null;
      }
   }
}
