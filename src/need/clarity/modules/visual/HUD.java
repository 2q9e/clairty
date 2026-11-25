package need.clarity.modules.visual;

import need.clarity.modules.ModuleBase;

public class HUD extends ModuleBase {
   public static HUD a;

   public HUD() {
      super("HUD", "Visual");
      a = this;
   }

   public boolean a() {
      return this.getSetting("Watermark", true);
   }

   public String b() {
      return this.getSetting("Watermark Text", "Clarity");
   }

   public boolean c() {
      return this.getSetting("FPS", true);
   }

   public boolean d() {
      return this.getSetting("Ping", true);
   }

   public boolean e() {
      return this.getSetting("Coords", true);
   }

   public boolean f() {
      return this.getSetting("Blur", false);
   }

   public int g() {
      int var10 = this.getSetting("Blur Strength", 2);
      int var7 = Math.min(4, var10);
      return Math.max(1, var7);
   }

   public float h() {
      return Math.max(0.0F, Math.min(1.0F, this.getSetting("Blur Tint", 0.45F)));
   }

   public boolean i() {
      return this.getSetting("Background", true);
   }

   public boolean j() {
      return this.getSetting("Border", true);
   }

   public boolean k() {
      return this.getSetting("Separators", true);
   }

   public boolean l() {
      return this.getSetting("Highlight", true);
   }

   public int m() {
      return this.getSetting("X", 12);
   }

   public int n() {
      return this.getSetting("Y", 12);
   }

   public float o() {
      return this.getSetting("Padding X", 13.0F);
   }

   public float p() {
      return this.getSetting("Padding Y", 6.0F);
   }

   public float q() {
      return this.getSetting("Item Gap", 13.0F);
   }

   public float r() {
      return this.getSetting("Corner Radius", 5.0F);
   }

   public boolean s() {
      return this.getSetting("Auto Scale", true);
   }

   public float t() {
      return this.getSetting("Overlay Scale", 1.0F);
   }

   public String u() {
      return this.getSetting("Supersample", "2x");
   }

   public float v() {
      return Math.max(0.5F, Math.min(1.5F, this.getSetting("Scale", 1.0F)));
   }
}
