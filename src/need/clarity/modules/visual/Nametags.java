package need.clarity.modules.visual;

import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;

public class Nametags extends ModuleBase {
   public static Nametags a;

   public Nametags() {
      super("Nametags", "Visual");
      a = this;
      Hooks.bool0("Nametags.active", Nametags::g);
      Hooks.bool0("Nametags.hideVanilla", Nametags::f);
   }

   public boolean a() {
      return this.getSetting("Health", true);
   }

   public boolean b() {
      return this.getSetting("Distance", true);
   }

   public boolean c() {
      return this.getSetting("Armour", true);
   }

   public boolean d() {
      return this.getSetting("Held Item", false);
   }

   public boolean e() {
      return this.getSetting("Ping", false);
   }

   public static boolean f() {
      boolean var7;
      if (a != null && a.getSetting("Hide Vanilla", true)) {
         var7 = true;
      } else {
         var7 = false;
      }

      return var7;
   }

   public static boolean g() {
      boolean var3;
      if (a != null && a.isEnabled()) {
         var3 = true;
      } else {
         var3 = false;
      }

      return var3;
   }

   public boolean h() {
      return this.getSetting("Mob Owners", false);
   }

   public boolean i() {
      return this.getSetting("Background", true);
   }

   public boolean j() {
      return this.getSetting("Hide Self", true);
   }

   public float k() {
      return Math.max(0.5F, Math.min(1.5F, this.getSetting("Scale", 1.0F)));
   }

   public float l() {
      return this.getSetting("Max Distance", 64.0F);
   }
}
