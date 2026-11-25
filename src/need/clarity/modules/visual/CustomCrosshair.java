package need.clarity.modules.visual;

import need.clarity.EventStartAttack;
import need.clarity.PerAttackEvents;
import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class CustomCrosshair extends ModuleBase {
   public static CustomCrosshair a;
   private long b = -1L;
   private long c = -1L;
   private LivingEntity d;
   private long e = 0L;

   public CustomCrosshair() {
      super("Custom Crosshair", "Visual");
      a = this;
      PerAttackEvents.register(this::a);
   }

   public static boolean a() {
      CustomCrosshair var1 = a;
      boolean var5;
      if (var1 != null && var1.isEnabled()) {
         var5 = true;
      } else {
         var5 = false;
      }

      return var5;
   }

   private void a(EventStartAttack var1) {
      if (this.isEnabled() && var1.getTarget() instanceof LivingEntity var5 && var5.isAlive()) {
         if (!this.getSetting("Players Only", true) || var5 instanceof Player) {
            this.b = System.nanoTime();
            this.d = var5;
            this.e = this.b;
         }
      }
   }

   public float a(long var1) {
      LivingEntity var7 = this.d;
      if (var7 != null) {
         if (var1 - this.e > 1500000000L) {
            this.d = null;
         } else if (var7.isDeadOrDying() || var7.isRemoved() && var7.getRemovalReason() != null && var7.getRemovalReason().shouldDestroy()) {
            if (this.getSetting("Kill Effect", true)) {
               this.c = var1;
            }

            this.d = null;
         }
      }

      float var36;
      if (this.b < 0L) {
         var36 = -1.0F;
      } else {
         var36 = Math.min(5.0F, (float)(var1 - this.b) / 1.0E9F);
      }

      return var36;
   }

   public float b(long var1) {
      float var12;
      if (this.c < 0L) {
         var12 = -1.0F;
      } else {
         var12 = Math.min(5.0F, (float)(var1 - this.c) / 1.0E9F);
      }

      return var12;
   }

   public String b() {
      return this.getSetting("Style", "Cross");
   }

   public String c() {
      return this.getSetting("Color Mode", "Custom");
   }

   public String d() {
      return this.getSetting("Color", "#FFFFFF");
   }

   public String e() {
      return this.getSetting("Second Colour", "#7A8CFF");
   }

   public String f() {
      return this.getSetting("Hit Color", "#FF3B3B");
   }

   public String g() {
      return this.getSetting("Target Colour", "#FF5050");
   }

   public float h() {
      return this.getSetting("Size", 6.0F);
   }

   public float i() {
      return this.getSetting("Gap", 3.0F);
   }

   public float j() {
      return this.getSetting("Thickness", 2.0F);
   }

   public float k() {
      return this.getSetting("Dot Size", 3.0F);
   }

   public float l() {
      return this.getSetting("Rotation", 0.0F);
   }

   public float m() {
      return this.getSetting("Spin", 0.0F);
   }

   public boolean n() {
      return this.getSetting("Outline", true);
   }

   public float o() {
      return this.getSetting("Outline Thickness", 1.0F);
   }

   public float p() {
      return this.getSetting("Glow", 0.6F);
   }

   public boolean q() {
      return this.getSetting("Dynamic Spread", false);
   }

   public boolean r() {
      return this.getSetting("Hitmarker", true);
   }

   public boolean s() {
      return this.getSetting("Hit Expand", true);
   }

   public boolean t() {
      return this.getSetting("Hit Flash", true);
   }

   public boolean u() {
      return this.getSetting("Shockwave", false);
   }

   public boolean v() {
      return this.getSetting("Cooldown Ring", true);
   }

   public boolean w() {
      return this.getSetting("Target Color", false);
   }

   public static Minecraft x() {
      return Minecraft.getInstance();
   }
}
