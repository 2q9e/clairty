package need.clarity.modules.visual;

import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;

public class NoRender extends ModuleBase {
   public static volatile NoRender instance;

   public NoRender() {
      super("NoRender", "Visual");
      instance = this;
      Hooks.bool0("NoRender.nausea", this::shouldHideNauseaOverlay);
      Hooks.bool0("NoRender.portal", this::shouldHidePortalOverlay);
      Hooks.bool0("NoRender.spyglass", this::shouldHideSpyglassOverlay);
      Hooks.bool0("NoRender.scoreboard", this::shouldHideScoreboard);
      Hooks.bool0("NoRender.vignette", this::shouldHideVignette);
      Hooks.bool0("NoRender.fire", this::shouldHideFireOverlay);
      Hooks.bool0("NoRender.totem", this::shouldHideTotemAnimation);
      Hooks.bool0("NoRender.explosion", this::shouldHideExplosionParticles);
      Hooks.bool1("NoRender.hideExplosionAt", coordinates -> {
         double[] position = (double[])coordinates;
         return hideExplosionParticlesAt(position[0], position[1], position[2]);
      });
   }

   public boolean shouldHideFireOverlay() {
      return this.isEnabled() && this.getSetting("Fire Overlay", true);
   }

   public boolean shouldHideNauseaOverlay() {
      return this.isEnabled() && this.getSetting("Nausea Overlay", true);
   }

   public boolean shouldHidePortalOverlay() {
      return this.isEnabled() && this.getSetting("Portal Overlay", true);
   }

   public boolean shouldHideSpyglassOverlay() {
      return this.isEnabled() && this.getSetting("Spyglass Overlay", true);
   }

   public boolean shouldHideScoreboard() {
      return this.isEnabled() && this.getSetting("Scoreboard", false);
   }

   public boolean shouldHideVignette() {
      return this.isEnabled() && this.getSetting("Vignette", false);
   }

   public boolean shouldHideTotemAnimation() {
      return this.isEnabled() && this.getSetting("Totem Animation", false);
   }

   public static boolean hideExplosionParticlesAt(double x, double y, double z) {
      NoRender noRender = instance;
      return noRender != null && noRender.shouldHideExplosionParticles() ? true : CrystalView.shouldHideVanillaParticlesAt(x, y, z);
   }

   public boolean shouldHideExplosionParticles() {
      return this.isEnabled() && this.getSetting("Explosion Particles", false);
   }
}
