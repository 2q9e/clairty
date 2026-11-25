package need.clarity.modules.visual;

import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;

public class NoRender extends ModuleBase {
   public static volatile NoRender a;

   public NoRender() {
      super("NoRender", "Visual");
      a = this;
      Hooks.bool0("NoRender.nausea", this::b);
      Hooks.bool0("NoRender.portal", this::c);
      Hooks.bool0("NoRender.spyglass", this::d);
      Hooks.bool0("NoRender.scoreboard", this::e);
      Hooks.bool0("NoRender.vignette", this::f);
      Hooks.bool0("NoRender.fire", this::a);
      Hooks.bool0("NoRender.totem", this::g);
      Hooks.bool0("NoRender.explosion", this::h);
      Hooks.bool1("NoRender.hideExplosionAt", var0 -> {
         double[] var7 = (double[])var0;
         return hideExplosionParticlesAt(var7[0], var7[1], var7[2]);
      });
   }

   public boolean a() {
      return !this.isEnabled() ? false : this.getSetting("Fire Overlay", true);
   }

   public boolean b() {
      return !this.isEnabled() ? false : this.getSetting("Nausea Overlay", true);
   }

   public boolean c() {
      return !this.isEnabled() ? false : this.getSetting("Portal Overlay", true);
   }

   public boolean d() {
      return !this.isEnabled() ? false : this.getSetting("Spyglass Overlay", true);
   }

   public boolean e() {
      return !this.isEnabled() ? false : this.getSetting("Scoreboard", false);
   }

   public boolean f() {
      return !this.isEnabled() ? false : this.getSetting("Vignette", false);
   }

   public boolean g() {
      return !this.isEnabled() ? false : this.getSetting("Totem Animation", false);
   }

   public static boolean hideExplosionParticlesAt(double var0, double var2, double var4) {
      NoRender var11 = a;
      return var11 != null && var11.h() ? true : CrystalView.b(var0, var2, var4);
   }

   public boolean h() {
      return !this.isEnabled() ? false : this.getSetting("Explosion Particles", false);
   }
}
