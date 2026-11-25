package need.clarity.modules.visual;

import need.clarity.modules.ModuleBase;

public class TargetHud extends ModuleBase {
   public static TargetHud a;

   public TargetHud() {
      super("Target Hud", "Visual");
      a = this;
   }

   public int a() {
      return this.getSetting("X", 12);
   }

   public int b() {
      return this.getSetting("Y", 12);
   }

   public String c() {
      return this.getSetting("Anchor", "Bottom Right");
   }

   public int d() {
      int var8 = this.getSetting("Width", 224);
      return Math.max(120, var8);
   }

   public boolean e() {
      return this.getSetting("Show Health", true);
   }

   public boolean f() {
      return this.getSetting("Show Distance", true);
   }

   public boolean g() {
      return this.getSetting("Blur", false);
   }

   public int h() {
      int var10 = this.getSetting("Blur Strength", 2);
      int var7 = Math.min(4, var10);
      return Math.max(1, var7);
   }

   public float i() {
      return Math.max(0.0F, Math.min(1.0F, this.getSetting("Blur Tint", 0.45F)));
   }

   public boolean j() {
      return this.getSetting("Show Gear", true);
   }
}
