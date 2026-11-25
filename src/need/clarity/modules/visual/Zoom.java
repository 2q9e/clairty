package need.clarity.modules.visual;

import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;

public class Zoom extends ModuleBase {
   public static Zoom a;
   private Integer b;
   private static float c = 30.0F;
   private static float d = 70.0F;

   public Zoom() {
      super("Zoom", "Visual");
      a = this;
      Hooks.bool0("Zoom.isActive", Zoom::a);
      Hooks.act1("Zoom.scroll", var0 -> a(((Double)var0).doubleValue()));
      if (this.isEnabled()) {
         this.onEnable();
      }
   }

   @Override
   public void onEnable() {
      Minecraft var4 = Minecraft.getInstance();
      if (var4 != null && var4.options != null) {
         if (this.b == null) {
            this.b = (Integer)var4.options.fov().get();
         }

         c = this.getSetting("FOV", 30).intValue();
         d = ((Integer)var4.options.fov().get()).intValue();
      }
   }

   @Override
   public void onDisable() {
      Minecraft var3 = Minecraft.getInstance();
      if (var3 != null && var3.options != null && this.b != null) {
         var3.options.fov().set(this.b);
         this.b = null;
      }
   }

   @Override
   public void onTick() {
      if (this.isEnabled()) {
         Minecraft var4 = Minecraft.getInstance();
         if (var4 != null && var4.options != null) {
            d = d + (c - d) * 0.3F;
            if (Math.abs(d - c) < 0.5F) {
               d = c;
            }

            var4.options.fov().set(Math.round(d));
         }
      }
   }

   public static void a(double var0) {
      if (a()) {
         c = Math.max(10.0F, Math.min(70.0F, c - (float)var0 * 2.0F));
      }
   }

   public static boolean a() {
      boolean var3;
      if (a != null && a.isEnabled()) {
         var3 = true;
      } else {
         var3 = false;
      }

      return var3;
   }
}
