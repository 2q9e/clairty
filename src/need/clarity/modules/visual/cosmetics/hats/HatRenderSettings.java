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
   public static HatRenderSettings a() {
      return new HatRenderSettings(new int[]{-16714844}, 1.0, 0.4, -0.2, 0.15, false, true);
   }

   // Keep the deobfuscated method names used by the existing renderer classes.
   public String b() {
      return toString();
   }

   public int c() {
      return hashCode();
   }

   public boolean a(Object other) {
      return equals(other);
   }

   public int[] d() {
      return gradient;
   }

   public double e() {
      return centerAlpha;
   }

   public double f() {
      return edgeAlpha;
   }

   public double g() {
      return chinaSpin;
   }

   public double h() {
      return spin;
   }

   public boolean i() {
      return helmet;
   }

   public boolean j() {
      return bob;
   }
}
