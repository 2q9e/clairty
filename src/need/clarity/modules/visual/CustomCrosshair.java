package need.clarity.modules.visual;

import need.clarity.EventStartAttack;
import need.clarity.PerAttackEvents;
import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class CustomCrosshair extends ModuleBase {
   public static CustomCrosshair instance;

   private long lastHitNanos = -1L;
   private long lastKillNanos = -1L;
   private LivingEntity lastTarget;
   private long lastTargetSeenAtNanos;

   public CustomCrosshair() {
      super("Custom Crosshair", "Visual");
      instance = this;
      PerAttackEvents.register(this::onAttack);
   }

   public static boolean isActive() {
      CustomCrosshair crosshair = instance;
      return crosshair != null && crosshair.isEnabled();
   }

   private void onAttack(EventStartAttack event) {
      if (this.isEnabled() && event.getTarget() instanceof LivingEntity target && target.isAlive()) {
         if (!this.getSetting("Players Only", true) || target instanceof Player) {
            long attackTimeNanos = System.nanoTime();
            this.lastHitNanos = attackTimeNanos;
            this.lastTarget = target;
            this.lastTargetSeenAtNanos = attackTimeNanos;
         }
      }
   }

   public float hitAgeSeconds(long currentTimeNanos) {
      LivingEntity target = this.lastTarget;
      if (target != null) {
         if (currentTimeNanos - this.lastTargetSeenAtNanos > 1_500_000_000L) {
            this.lastTarget = null;
         } else if (target.isDeadOrDying()
            || target.isRemoved() && target.getRemovalReason() != null && target.getRemovalReason().shouldDestroy()) {
            if (this.getSetting("Kill Effect", true)) {
               this.lastKillNanos = currentTimeNanos;
            }
            this.lastTarget = null;
         }
      }

      if (this.lastHitNanos < 0L) {
         return -1.0F;
      }
      return Math.min(5.0F, (float)(currentTimeNanos - this.lastHitNanos) / 1.0E9F);
   }

   public float killAgeSeconds(long currentTimeNanos) {
      if (this.lastKillNanos < 0L) {
         return -1.0F;
      }
      return Math.min(5.0F, (float)(currentTimeNanos - this.lastKillNanos) / 1.0E9F);
   }

   public String style() {
      return this.getSetting("Style", "Cross");
   }

   public String colorMode() {
      return this.getSetting("Color Mode", "Custom");
   }

   public String primaryColor() {
      return this.getSetting("Color", "#FFFFFF");
   }

   public String secondaryColor() {
      return this.getSetting("Second Colour", "#7A8CFF");
   }

   public String hitColor() {
      return this.getSetting("Hit Color", "#FF3B3B");
   }

   public String targetColor() {
      return this.getSetting("Target Colour", "#FF5050");
   }

   public float size() {
      return this.getSetting("Size", 6.0F);
   }

   public float gap() {
      return this.getSetting("Gap", 3.0F);
   }

   public float thickness() {
      return this.getSetting("Thickness", 2.0F);
   }

   public float dotSize() {
      return this.getSetting("Dot Size", 3.0F);
   }

   public float rotation() {
      return this.getSetting("Rotation", 0.0F);
   }

   public float spinSpeed() {
      return this.getSetting("Spin", 0.0F);
   }

   public boolean outlineEnabled() {
      return this.getSetting("Outline", true);
   }

   public float outlineThickness() {
      return this.getSetting("Outline Thickness", 1.0F);
   }

   public float glow() {
      return this.getSetting("Glow", 0.6F);
   }

   public boolean dynamicSpreadEnabled() {
      return this.getSetting("Dynamic Spread", false);
   }

   public boolean hitmarkerEnabled() {
      return this.getSetting("Hitmarker", true);
   }

   public boolean expandOnHit() {
      return this.getSetting("Hit Expand", true);
   }

   public boolean hitFlashEnabled() {
      return this.getSetting("Hit Flash", true);
   }

   public boolean shockwaveEnabled() {
      return this.getSetting("Shockwave", false);
   }

   public boolean cooldownRingEnabled() {
      return this.getSetting("Cooldown Ring", true);
   }

   public boolean targetHighlightEnabled() {
      return this.getSetting("Target Color", false);
   }

   public static Minecraft minecraft() {
      return Minecraft.getInstance();
   }
}
