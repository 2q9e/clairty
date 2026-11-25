package need.clarity.modules.visual.cosmetics.hats;

/** Settings shared by the cosmetic renderers. */
public record HatRenderSettings(
   int[] gradient,
   double centerAlpha,
   double edgeAlpha,
   double chinaSpin,
   double spin,
   boolean helmet,
   boolean bob
) {
   public static HatRenderSettings defaults() {
      return new HatRenderSettings(new int[]{-16714844}, 1.0, 0.4, -0.2, 0.15, false, true);
   }
}
