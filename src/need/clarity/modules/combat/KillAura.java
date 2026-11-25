package need.clarity.modules.combat;

import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import need.clarity.EventStartAttack;
import need.clarity.LocalPlayerRotationState;
import need.clarity.PerAttackEvents;
import need.clarity.PerFrameEvents;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.utility.Targets;
import need.clarity.sec.Diag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public class KillAura extends ModuleBase {
   private static volatile KillAura instance;
   private static long lastStatusLogMs = 0L;
   private static long lastAimLogMs = 0L;
   private static long lastFrameLogMs = 0L;
   private final Random random;
   private long lastFrameTimeMs;
   private boolean isRotating;
   private LivingEntity previousTarget;
   private final double[] targetPoint;
   private final double[] currentPoint;
   private final double[] pointVelocity;
   private long nextAimPointChangeAtMs;
   private long reactionCompleteAtMs;
   private float yawTurnVelocity;
   private float pitchTurnVelocity;
   private double currentSpeedScale;
   private double targetSpeedScale;
   private long nextSpeedScaleChangeAtMs;
   private final double[] noisePhases;
   private volatile LivingEntity target;
   private boolean attackPending;
   private long nextAttackAtMs;

   public KillAura() {
      super("Kill Aura", "Combat");
      Random var33 = new Random();
      this.random = var33;
      this.lastFrameTimeMs = -1L;
      this.isRotating = false;
      this.previousTarget = null;
      double[] var39 = new double[3];
      double var5 = 0.5;
      var39[0] = var5;
      double var82 = 0.65;
      var39[1] = var82;
      double var84 = 0.5;
      var39[2] = var84;
      this.targetPoint = var39;
      double[] var41 = new double[3];
      double var86 = 0.5;
      var41[0] = var86;
      double var88 = 0.65;
      var41[1] = var88;
      double var90 = 0.5;
      var41[2] = var90;
      this.currentPoint = var41;
      double[] var43 = new double[3];
      double var92 = 0.0;
      var43[0] = var92;
      double var94 = 0.0;
      var43[1] = var94;
      double var96 = 0.0;
      var43[2] = var96;
      this.pointVelocity = var43;
      this.nextAimPointChangeAtMs = 0L;
      this.reactionCompleteAtMs = -1L;
      this.yawTurnVelocity = 0.0F;
      this.pitchTurnVelocity = 0.0F;
      this.currentSpeedScale = 1.0;
      this.targetSpeedScale = 1.0;
      this.nextSpeedScaleChangeAtMs = 0L;
      this.noisePhases = new double[24];
      this.target = null;
      this.attackPending = false;
      this.nextAttackAtMs = -1L;
      instance = this;

      for (int var7 = 0; var7 < this.noisePhases.length; var7++) {
         this.noisePhases[var7] = this.random.nextDouble() * Math.PI * 2.0;
      }

      PerFrameEvents.register(this::onFrame);
   }

   public static boolean isRunning() {
      KillAura var1 = instance;
      boolean var5;
      if (var1 != null && var1.isEnabled()) {
         var5 = true;
      } else {
         var5 = false;
      }

      return var5;
   }

   public static LivingEntity getTarget() {
      KillAura var1 = instance;
      LivingEntity var4;
      if (var1 == null) {
         var4 = null;
      } else {
         var4 = var1.target;
      }

      return var4;
   }

   @Override
   public void onEnable() {
      this.lastFrameTimeMs = -1L;
      this.clearAttackCooldown();
   }

   @Override
   public void onDisable() {
      this.target = null;
      this.clearAttackCooldown();
      AimAssist.clearTargetIfInactive();
   }

   private void onFrame() {
      Minecraft var14 = Minecraft.getInstance();
      long var15 = System.currentTimeMillis();
      long var83;
      if (this.lastFrameTimeMs < 0L) {
         var83 = 1L;
      } else {
         var83 = Math.min(var15 - this.lastFrameTimeMs, 100L);
      }

      this.lastFrameTimeMs = var15;
      if (Diag.enabled()) {
         long var19 = System.currentTimeMillis();
         if (var19 - lastFrameLogMs >= 3000L) {
            lastFrameLogMs = var19;
            boolean var97 = this.isEnabled();
            boolean var611;
            if (var14.player != null) {
               var611 = true;
            } else {
               var611 = false;
            }

            boolean var623;
            if (var14.level != null) {
               var623 = true;
            } else {
               var623 = false;
            }

            Diag.log("killaura-frame en=" + var97 + " player=" + var611 + " level=" + var623);
         }
      }

      if (var14.player != null && var14.level != null) {
         if (!this.isEnabled()) {
            this.target = null;
            this.previousTarget = null;
            AimAssist.clearTargetIfInactive();
            if (this.isRotating) {
               this.easeBackToPlayerRotation(var14, var83);
            }
         } else if (!this.canRun(var14)) {
            this.target = null;
            this.previousTarget = null;
            AimAssist.clearTargetIfInactive();
            if (this.isRotating) {
               this.easeBackToPlayerRotation(var14, var83);
            }
         } else {
            LivingEntity var1029 = this.findTarget(var14);
            this.target = var1029;
            if (Diag.enabled()) {
               long var21 = System.currentTimeMillis();
               if (var21 - lastStatusLogMs >= 3000L) {
                  lastStatusLogMs = var21;
                  boolean var131 = this.isEnabled();
                  boolean var492 = this.canRun(var14);
                  int var636 = var14.level.players().size();
                  String var868;
                  if (var1029 == null) {
                     var868 = "none";
                  } else {
                     String var10000 = var1029.getName().getString();
                     Object[] var963 = new Object[1];
                     Double var1016 = Math.sqrt(var1029.distanceToSqr(var14.player));
                     var963[0] = var1016;
                     var868 = var10000 + " d=" + String.format("%.2f", var963);
                  }

                  Diag.log("killaura en=" + var131 + " canRun=" + var492 + " playersNear=" + var636 + " target=" + var868);
               }
            }

            if (var1029 == null) {
               this.previousTarget = null;
               AimAssist.clearTargetIfInactive();
               if (this.isRotating) {
                  this.easeBackToPlayerRotation(var14, var83);
               }
            } else {
               AimAssist.setTarget(var1029);
               boolean var1030 = this.getSetting("Humanize", true);
               String var23 = this.getSetting("Aim At", "Dynamic");
               double var24 = Math.min(var83, 50L) / 1000.0;
               double var26 = System.nanoTime() / 1.0E9;
               if (var1029 != this.previousTarget) {
                  boolean var474;
                  if (this.previousTarget != null && this.isRotating) {
                     var474 = true;
                  } else {
                     var474 = false;
                  }

                  this.previousTarget = var1029;
                  this.updateAimPoint(var23);
                  this.nextAimPointChangeAtMs = var15 + this.randomBetweenSetting("Point Change", 500, 1400);
                  if (var1030) {
                     long var29 = this.randomBetweenSetting("Reaction Delay", 60, 180);
                     long var817;
                     if (var474) {
                        var817 = var29 / 2L;
                     } else {
                        var817 = var29;
                     }

                     long var508 = var15 + var817;
                     this.reactionCompleteAtMs = var508;
                  } else {
                     this.reactionCompleteAtMs = -1L;
                  }

                  if (!var474) {
                     this.yawTurnVelocity = 0.0F;
                     this.pitchTurnVelocity = 0.0F;
                  }
               }

               if (var1030 && var15 < this.reactionCompleteAtMs) {
                  if (Diag.enabled()) {
                     long var1031 = System.currentTimeMillis();
                     if (var1031 - lastAimLogMs >= 1000L) {
                        lastAimLogMs = var1031;
                        Diag.log("killaim react-wait t=" + var1029.getName().getString() + " msLeft=" + (this.reactionCompleteAtMs - var15) + " rotating=" + this.isRotating);
                     }
                  }

                  if (this.isRotating) {
                     AimAssist.setSilentRotation(AimAssist.getSilentServerYaw(), AimAssist.getSilentServerPitch());
                  }
               } else {
                  Vec3 var1033 = var14.player.getEyePosition();
                  Vec3 var472;
                  if (var1030) {
                     var472 = this.getHumanizedAimPoint(var1029, var1033, var23, var15, var24, var26);
                  } else {
                     var472 = this.getAimPoint(var1029, var1033);
                  }

                  Vec3 var31 = var472.subtract(var1033);
                  if (!(var31.lengthSqr() < 1.0E-6)) {
                     double var32 = Math.sqrt(var31.x * var31.x + var31.z * var31.z);
                     float var1035;
                     float var1036;
                     if (this.isRotating) {
                        var1035 = AimAssist.getSilentServerYaw();
                        var1036 = AimAssist.getSilentServerPitch();
                     } else {
                        var1035 = var14.player.getYRot();
                        var1036 = var14.player.getXRot();
                     }

                     float var34 = this.getSetting("Max Pitch", 90.0F);
                     float var477;
                     if (var32 < 0.05) {
                        var477 = var1035;
                     } else {
                        var477 = (float)(Math.atan2(var31.x * -1.0, var31.z) * 180.0 / Math.PI);
                     }

                     float var35 = var477;
                     float var1047 = (float)(Math.atan2(var31.y, Math.max(var32, 1.0E-4)) * -1.0 * 180.0 / Math.PI);
                     float var242 = var34 * -1.0F;
                     float var681 = var1047;
                     float var523 = Math.min(var34, var681);
                     float var1037 = Math.max(var242, var523);
                     if (Float.isFinite(var1037)) {
                        int var38 = this.getSetting("Horizontal Speed", 15);
                        int var39 = this.getSetting("Vertical Speed", 15);
                        boolean var40 = this.getSetting("Aim Horizontally", true);
                        boolean var41 = this.getSetting("Aim Vertically", true);
                        float var1038;
                        float var1040;
                        if (var1030) {
                           float var1044 = this.getSetting("Jitter", 30).intValue() / 100.0F * 0.8F;
                           var35 = var477 + (float)(this.sampleAimNoise(var26, 0) * var1044);
                           var1037 += (float)(this.sampleAimNoise(var26, 1) * var1044 * 0.6F);
                           int var1045 = this.getSetting("Speed Variation", 30);
                           if (var15 >= this.nextSpeedScaleChangeAtMs) {
                              this.nextSpeedScaleChangeAtMs = var15 + 250L + (long)(this.random.nextFloat() * 700.0F);
                              this.targetSpeedScale = 1.0 + (this.random.nextDouble() * 2.0 - 1.0) * (var1045 / 100.0) * 0.5;
                           }

                           double var586 = this.currentSpeedScale + (this.targetSpeedScale - this.currentSpeedScale) * Math.min(1.0, var24 * 3.0);
                           this.currentSpeedScale = var586;
                           float var1046 = wrapDegrees(var35 - var1035);
                           float var46 = var1037 - var1036;
                           double var47 = Math.sqrt((double)var1046 * var1046 + (double)var46 * var46);
                           int var1048 = this.getSetting("Overshoot", 25);
                           double var344 = 1.0;
                           double var729 = var1048 / 100.0 * 0.45;
                           double var50 = var344 - var729;
                           if (var47 < 1.5) {
                              var50 = 1.0;
                           } else if (var47 > 35.0) {
                              var50 = Math.max(0.5, var50 - 0.08);
                           }

                           double var53 = this.getSetting("Max Turn Speed", 800).intValue() * (0.85 + 0.3 * Math.abs(this.sampleAimNoise(var26 * 0.35, 2)));
                           double var55 = var38 * 1.1 * this.currentSpeedScale;
                           double var57 = var39 * 1.1 * this.currentSpeedScale;
                           int var598 = (int)Math.ceil(var24 / 0.008);
                           int var59 = Math.max(1, var598);
                           double var60 = var24 / var59;
                           double var62 = var1046;
                           double var64 = var46;
                           double var66 = this.yawTurnVelocity;
                           double var68 = this.pitchTurnVelocity;
                           double var70 = var53 * -1.0;

                           for (int var72 = 0; var72 < var59; var72++) {
                              if (var40) {
                                 double var927 = var66 + (var55 * var55 * var62 - 2.0 * var50 * var55 * var66) * var60;
                                 double var794 = Math.min(var53, var927);
                                 var66 = Math.max(var70, var794);
                                 var62 -= var66 * var60;
                              } else {
                                 var66 = 0.0;
                              }

                              if (var41) {
                                 double var909 = var68 + (var57 * var57 * var64 - 2.0 * var50 * var57 * var68) * var60;
                                 double var776 = Math.min(var53, var909);
                                 var68 = Math.max(var70, var776);
                                 var64 -= var68 * var60;
                              } else {
                                 var68 = 0.0;
                              }
                           }

                           this.yawTurnVelocity = (float)var66;
                           this.pitchTurnVelocity = (float)var68;
                           float var415;
                           if (var40) {
                              var415 = (float)(var35 - var62);
                           } else {
                              var415 = var1035;
                           }

                           var1038 = var415;
                           float var478;
                           if (var41) {
                              var478 = (float)(var1037 - var64);
                           } else {
                              var478 = var1036;
                           }

                           var1040 = var478;
                        } else {
                           float var42 = wrapDegrees(var477 - var1035);
                           float var43 = wrapDegrees(var1037 - var1036);
                           float var44 = clampSigned(var42 * (var38 / 20.0F) * ((float)var83 / 50.0F), Math.abs(var42));
                           float var45 = clampSigned(var43 * (var39 / 20.0F) * ((float)var83 / 50.0F), Math.abs(var43));
                           float var303;
                           if (var40) {
                              var303 = var1035 + var44;
                           } else {
                              var303 = var1035;
                           }

                           var1038 = var303;
                           float var479;
                           if (var41) {
                              var479 = var1036 + var45;
                           } else {
                              var479 = var1036;
                           }

                           var1040 = var479;
                        }

                        float var1039 = Math.max(-90.0F, Math.min(90.0F, var1040));
                        if (Float.isFinite(var1038) && Float.isFinite(var1039)) {
                           AimAssist.setSilentRotation(var1038, var1039);
                           this.isRotating = true;
                           if (Diag.enabled()) {
                              long var1041 = System.currentTimeMillis();
                              if (var1041 - lastAimLogMs >= 1000L) {
                                 lastAimLogMs = var1041;
                                 String var1049 = var1029.getName().getString();
                                 Object[] var700 = new Object[1];
                                 Float var938 = var1035;
                                 var700[0] = var938;
                                 String var10001 = String.format("%.1f", var700);
                                 Object[] var824 = new Object[1];
                                 Float var965 = var1036;
                                 var824[0] = var965;
                                 String var10002 = String.format("%.1f", var824);
                                 Object[] var876 = new Object[1];
                                 Float var990 = var35;
                                 var876[0] = var990;
                                 String var10003 = String.format("%.1f", var876);
                                 Object[] var941 = new Object[1];
                                 Float var1006 = var1037;
                                 var941[0] = var1006;
                                 String var10004 = String.format("%.1f", var941);
                                 Object[] var968 = new Object[1];
                                 Float var1017 = var1038;
                                 var968[0] = var1017;
                                 String var10005 = String.format("%.1f", var968);
                                 Object[] var993 = new Object[1];
                                 Float var1027 = var1039;
                                 var993[0] = var1027;
                                 Diag.log(
                                    "killaim set t="
                                       + var1049
                                       + " cur="
                                       + var10001
                                       + ","
                                       + var10002
                                       + " tgt="
                                       + var10003
                                       + ","
                                       + var10004
                                       + " new="
                                       + var10005
                                       + ","
                                       + String.format("%.1f", var993)
                                       + " human="
                                       + var1030
                                       + " aimH="
                                       + var40
                                       + " aimV="
                                       + var41
                                       + " silent="
                                       + AimAssist.hasSilentRotation()
                                 );
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      } else {
         this.isRotating = false;
         this.target = null;
         AimAssist.clearTargetIfInactive();
      }
   }

   private long randomBetweenSetting(String var1, int var2, int var3) {
      int var9 = this.getSetting(var1 + "_lo", var2);
      int var10 = this.getSetting(var1 + "_hi", var3);
      return var10 <= var9 ? Math.max(0, var9) : var9 + (long)(this.random.nextFloat() * (var10 - var9));
   }

   private double sampleAimNoise(double var1, int var3) {
      int var14 = var3 * 3 % (this.noisePhases.length - 2);
      return 0.5 * Math.sin(1.7 * var1 + this.noisePhases[var14]) + 0.3 * Math.sin(3.1 * var1 + this.noisePhases[var14 + 1]) + 0.2 * Math.sin(7.3 * var1 + this.noisePhases[var14 + 2]);
   }

   private static double clamp(double var0, double var2, double var4) {
      return Math.max(var2, Math.min(var4, var0));
   }

   private void updateAimPoint(String var1) {
      int var10000 = this.getSetting("Randomization", 40);
      int var10001 = this.getSetting("Hitbox Margin", 15);
      double var38 = 0.03;
      double var161 = var10001 / 100.0;
      double var14 = Math.max(var38, var161);
      double var16 = Math.max(0.04, var14 * 0.4);
      double var46 = 0.1;
      double var167 = 0.14;
      double var257 = var10000 / 100.0;
      double var169 = var167 * var257;
      double var18 = var46 + var169;
      double var22 = 0.5;
      double var24 = 0.5;
      double var20;
      if ("Center".equals(var1)) {
         var20 = 0.5;
      } else {
         var22 = 0.5 + this.random.nextGaussian() * var18;
         var24 = 0.5 + this.random.nextGaussian() * var18;
         if ("Head".equals(var1)) {
            var20 = 0.8 + this.random.nextDouble() * 0.17;
         } else if ("Chest".equals(var1)) {
            var20 = 0.55 + this.random.nextDouble() * 0.25;
         } else if ("Legs".equals(var1)) {
            var20 = 0.08 + this.random.nextDouble() * 0.37;
         } else if ("Random".equals(var1)) {
            var20 = 0.08 + this.random.nextDouble() * 0.87;
         } else {
            int var140 = this.getSetting("Head Weight", 30);
            int var26 = Math.max(0, var140);
            int var144 = this.getSetting("Body Weight", 50);
            int var27 = Math.max(0, var144);
            int var148 = this.getSetting("Legs Weight", 20);
            var10000 = Math.max(0, var148);
            int var103 = var26 + var27;
            int var150 = var10000;
            int var29 = var103 + var150;
            int var127;
            if (var29 <= 0) {
               var127 = 0;
            } else {
               var127 = this.random.nextInt(var29);
            }

            if (var29 <= 0) {
               var20 = 0.55 + this.random.nextDouble() * 0.25;
            } else if (var127 < var26) {
               var20 = 0.8 + this.random.nextDouble() * 0.17;
            } else if (var127 < var26 + var27) {
               var20 = 0.5 + this.random.nextDouble() * 0.3;
            } else {
               var20 = 0.08 + this.random.nextDouble() * 0.4;
            }
         }
      }

      double[] var260 = this.targetPoint;
      double var173 = clamp(var22, var14, 1.0 - var14);
      var260[0] = var173;
      double[] var261 = this.targetPoint;
      double var177 = clamp(var20, var16, 1.0 - var16);
      var261[1] = var177;
      double[] var262 = this.targetPoint;
      double var181 = clamp(var24, var14, 1.0 - var14);
      var262[2] = var181;
   }

   private Vec3 getHumanizedAimPoint(LivingEntity var1, Vec3 var2, String var3, long var4, double var6, double var8) {
      AABB var22 = var1.getBoundingBox();
      if (var4 >= this.nextAimPointChangeAtMs) {
         this.updateAimPoint(var3);
         this.nextAimPointChangeAtMs = var4 + this.randomBetweenSetting("Point Change", 500, 1400);
      }

      int var10000 = this.getSetting("Point Drift", 40);
      double var54 = 1.5;
      double var171 = var10000 / 100.0 * 9.0;
      double var24 = var54 + var171;
      int var151 = (int)Math.ceil(var6 / 0.008);
      int var26 = Math.max(1, var151);
      double var27 = var6 / var26;

      for (int var29 = 0; var29 < 3; var29++) {
         for (int var30 = 0; var30 < var26; var30++) {
            double[] var69 = this.pointVelocity;
            double var178 = var69[var29] + (var24 * var24 * (this.targetPoint[var29] - this.currentPoint[var29]) - 2.0 * var24 * this.pointVelocity[var29]) * var27;
            var69[var29] = var178;
            double[] var71 = this.currentPoint;
            double var182 = var71[var29] + this.pointVelocity[var29] * var27;
            var71[var29] = var182;
         }
      }

      int var431 = this.getSetting("Randomization", 40);
      double var432 = 0.035 * (var431 / 100.0);
      double var440 = this.currentPoint[0] + this.sampleAimNoise(var8 * 0.6, 2) * var432;
      double var33 = this.currentPoint[1] + this.sampleAimNoise(var8 * 0.6, 3) * var432;
      double var35 = this.currentPoint[2] + this.sampleAimNoise(var8 * 0.6, 4) * var432;
      double var434 = clamp(var440, 0.02, 0.98);
      double var436 = clamp(var33, 0.02, 0.98);
      double var438 = clamp(var35, 0.02, 0.98);
      if ("Closest".equals(var3)) {
         Vec3 var37 = this.getAimPoint(var1, var2);
         double var441 = (var434 - 0.5) * (var22.maxX - var22.minX) * 0.5;
         double var40 = (var436 - 0.5) * (var22.maxY - var22.minY) * 0.25;
         double var42 = (var438 - 0.5) * (var22.maxZ - var22.minZ) * 0.5;
         double var241 = var37.x;
         double var311 = var441;
         double var245 = clamp(var241 + var311, var22.minX, var22.maxX);
         double var321 = clamp(var37.y + var40, var22.minY, var22.maxY);
         double var373 = clamp(var37.z + var42, var22.minZ, var22.maxZ);
         return new Vec3(var245, var321, var373);
      } else {
         double var250 = var22.minX + var434 * (var22.maxX - var22.minX);
         double var330 = var22.minY + var436 * (var22.maxY - var22.minY);
         double var387 = var22.minZ + var438 * (var22.maxZ - var22.minZ);
         return new Vec3(var250, var330, var387);
      }
   }

   private void easeBackToPlayerRotation(Minecraft var1, long var2) {
      float var10000 = var1.player.getYRot();
      float var8 = var1.player.getXRot();
      float var9 = AimAssist.getSilentServerYaw();
      float var10 = AimAssist.getSilentServerPitch();
      float var11 = wrapDegrees(var10000 - var9);
      float var12 = wrapDegrees(var8 - var10);
      if (Math.abs(var11) < 0.5F && Math.abs(var12) < 0.5F) {
         this.isRotating = false;
         this.yawTurnVelocity = 0.0F;
         this.pitchTurnVelocity = 0.0F;
         AimAssist.clearSilentRotation();
      } else {
         int var84 = this.getSetting("Horizontal Speed", 15);
         int var14 = this.getSetting("Vertical Speed", 15);
         float var67 = var84 / 20.0F;
         var10000 = clampSigned(var11 * var67 * ((float)var2 / 50.0F), Math.abs(var11));
         float var16 = clampSigned(var12 * (var14 / 20.0F) * ((float)var2 / 50.0F), Math.abs(var12));
         float var83 = var10000;
         AimAssist.setSilentRotation(var9 + var83, var10 + var16);
         AimAssist.clearSilentRotation();
      }
   }

   @Override
   public void onTick() {
      Minecraft var6 = Minecraft.getInstance();
      if (var6.player != null && var6.level != null && var6.gameMode != null) {
         if (!this.canRun(var6)) {
            this.clearAttackCooldown();
         } else {
            LivingEntity var7 = this.target;
            if (var7 == null || !var7.isAlive() || var7.isRemoved()) {
               this.clearAttackCooldown();
            } else if (this.getSetting("Check Shielding", true) && var7.isBlocking()) {
               this.clearAttackCooldown();
            } else {
               float var8 = this.getSetting("Cooldown Threshold_lo", 0.9F);
               float var10000 = this.getSetting("Cooldown Threshold_hi", 1.0F);
               float var101 = this.random.nextFloat();
               float var125 = 0.0F;
               float var142 = var10000 - var8;
               float var126 = Math.max(var125, var142);
               float var102 = var101 * var126;
               var10000 = var8 + var102;
               float var52 = var6.player.getAttackStrengthScale(0.0F);
               float var104 = var10000;
               if (var52 < var104) {
                  this.clearAttackCooldown();
               } else if (this.getSetting("Prioritize Criticals", true) && !this.isReadyForCritical(var6)) {
                  this.clearAttackCooldown();
               } else if (!this.hasLineOfSightAndWithinRange(var6, var7)) {
                  this.clearAttackCooldown();
               } else {
                  int var11 = this.getSetting("Extra Delay_lo", 0);
                  int var12 = this.getSetting("Extra Delay_hi", 0);
                  long var13 = System.currentTimeMillis();
                  if (!this.attackPending) {
                     long var92;
                     if (var12 > var11) {
                        var92 = (long)(this.random.nextFloat() * (var12 - var11)) + var11;
                     } else {
                        var92 = var11;
                     }

                     long var113 = var13 + var92;
                     this.nextAttackAtMs = var113;
                     this.attackPending = true;
                  }

                  if (var13 >= this.nextAttackAtMs) {
                     this.attackTarget(var6, var7);
                     this.clearAttackCooldown();
                  }
               }
            }
         }
      } else {
         this.clearAttackCooldown();
      }
   }

   private boolean hasLineOfSightAndWithinRange(Minecraft var1, LivingEntity var2) {
      float var10000 = this.getSetting("Attack Range", 3.0F);
      double var23 = 1.0;
      double var85 = var10000 - 0.05;
      double var13 = Math.max(var23, var85);
      Vec3 var15 = var1.player.getEyePosition();
      AABB var16 = var2.getBoundingBox();
      Vec3 var104;
      if (this.getSetting("Only When Aimed", true)) {
         if (!this.isRotating) {
            return false;
         }

         float var106;
         float var107;
         if (LocalPlayerRotationState.tickServerTick == var1.player.tickCount) {
            var106 = LocalPlayerRotationState.tickServerYaw;
            var107 = LocalPlayerRotationState.tickServerPitch;
         } else {
            var106 = AimAssist.getSilentServerYaw();
            var107 = AimAssist.getSilentServerPitch();
         }

         Vec3 var75 = AimAssist.rotationVector(var107, var106).scale(var13 + 1.0);
         Vec3 var93 = var15.add(var75);
         Optional var19 = var16.clip(var15, var93);
         if (var19.isEmpty()) {
            return false;
         }

         var104 = (Vec3)var19.get();
      } else {
         var104 = closestPointOnAabb(var16, var15);
      }

      if (var15.distanceToSqr(var104) > var13 * var13) {
         return false;
      } else {
         ClientLevel var108 = var1.level;
         Block var9 = Block.OUTLINE;
         Fluid var10 = Fluid.NONE;
         LocalPlayer var103 = var1.player;
         ClipContext var78 = new ClipContext(var15, var104, var9, var10, var103);
         boolean var62;
         if (var108.clip(var78).getType() == Type.MISS) {
            var62 = true;
         } else {
            var62 = false;
         }

         return var62;
      }
   }

   private void attackTarget(Minecraft var1, LivingEntity var2) {
      LocalPlayer var13 = var1.player;
      EventStartAttack var3 = new EventStartAttack(var13, var2);
      PerAttackEvents.fire(var3);
      var1.gameMode.attack(var1.player, var2);
      var1.player.swing(InteractionHand.MAIN_HAND);
   }

   private boolean canRun(Minecraft var1) {
      if (var1.player != null && var1.level != null) {
         if (this.getSetting("Not in GUI", true) && var1.screen != null) {
            return false;
         } else {
            return this.getSetting("Not While Using", true) && var1.player.isUsingItem()
               ? false
               : !this.getSetting("Only Weapon", false) || isAttackWeapon(var1.player.getMainHandItem());
         }
      } else {
         return false;
      }
   }

   private LivingEntity findTarget(Minecraft var1) {
      int var11 = this.getSetting("Range", 6);
      double var10000 = (double)var11 * var11;
      int var14 = this.getSetting("FOV", 360);
      float var15 = var1.player.getYRot();
      float var16 = var1.player.getXRot();
      Vec3 var17 = var1.player.getEyePosition();
      Stream<Entity> var44 = StreamSupport.stream(var1.level.entitiesForRendering().spliterator(), false);
      double var5 = var10000;
      Predicate<Entity> var56 = var8 -> {
         boolean var33;
         if (!(var8 instanceof Player)
            || AimAssist.isSelfOrVehicle(var8)
            || !var8.isAlive()
            || var8.isSpectator()
            || !(var8.distanceToSqr(var1.player) <= var5)
            || AntiBot.isBot((LivingEntity)var8)
            || var14 < 360 && !this.isWithinFov((LivingEntity)var8, var17, var15, var16, var14)) {
            var33 = false;
         } else {
            var33 = true;
         }

         return var33;
      };
      List<LivingEntity> var18 = var44.filter(var56).map(var0 -> (LivingEntity)var0).collect(Collectors.toList());
      LivingEntity var52;
      if (var18.isEmpty()) {
         var52 = null;
      } else {
         var52 = Targets.selectTarget(var18, var1.player);
      }

      return var52;
   }

   private boolean isWithinFov(LivingEntity var1, Vec3 var2, float var3, float var4, int var5) {
      Vec3 var12 = this.getAimPoint(var1, var2).subtract(var2);
      double var10000 = Math.sqrt(var12.x * var12.x + var12.z * var12.z);
      float var15 = (float)(Math.atan2(var12.x * -1.0, var12.z) * 180.0 / Math.PI);
      double var44 = var12.y;
      double var93 = var10000;
      float var95 = (float)(Math.atan2(var44, var93) * -1.0 * 180.0 / Math.PI);
      float var17 = wrapDegrees(var15 - var3);
      float var18 = wrapDegrees(var95 - var4);
      boolean var69;
      if (Math.sqrt(var17 * var17 + var18 * var18) <= var5 / 2.0F) {
         var69 = true;
      } else {
         var69 = false;
      }

      return var69;
   }

   private Vec3 getAimPoint(LivingEntity var1, Vec3 var2) {
      AABB var15 = var1.getBoundingBox();
      if ("Center".equals(this.getSetting("Aim At", "Closest"))) {
         double var117 = (var15.minX + var15.maxX) / 2.0;
         double var174 = (var15.minY + var15.maxY) / 2.0;
         double var218 = (var15.minZ + var15.maxZ) / 2.0;
         return new Vec3(var117, var174, var218);
      } else if (var2.x > var15.minX - 0.25 && var2.x < var15.maxX + 0.25 && var2.z > var15.minZ - 0.25 && var2.z < var15.maxZ + 0.25) {
         double var82 = (var15.minX + var15.maxX) / 2.0;
         double var133 = var15.minY + (var15.maxY - var15.minY) * 0.6;
         double var187 = (var15.minZ + var15.maxZ) / 2.0;
         return new Vec3(var82, var133, var187);
      } else {
         double var16 = Math.min(0.08, (var15.maxX - var15.minX) * 0.25);
         double var18 = Math.min(0.08, (var15.maxY - var15.minY) * 0.25);
         double var20 = Math.min(0.08, (var15.maxZ - var15.minZ) * 0.25);
         double var110 = Math.max(var15.minX + var16, Math.min(var2.x, var15.maxX - var16));
         double var162 = Math.max(var15.minY + var18, Math.min(var2.y, var15.maxY - var18));
         double var206 = Math.max(var15.minZ + var20, Math.min(var2.z, var15.maxZ - var20));
         return new Vec3(var110, var162, var206);
      }
   }

   private static Vec3 closestPointOnAabb(AABB var0, Vec3 var1) {
      double var10 = Math.max(var0.minX, Math.min(var1.x, var0.maxX));
      double var19 = Math.max(var0.minY, Math.min(var1.y, var0.maxY));
      double var31 = Math.max(var0.minZ, Math.min(var1.z, var0.maxZ));
      return new Vec3(var10, var19, var31);
   }

   private boolean isReadyForCritical(Minecraft var1) {
      if (var1.player.onGround()) {
         return true;
      } else if (var1.player.isInWater() || var1.player.isInLava()) {
         return false;
      } else if (var1.player.isPassenger()) {
         return false;
      } else {
         boolean var25;
         if (var1.player.getDeltaMovement().y <= -0.1) {
            var25 = true;
         } else {
            var25 = false;
         }

         return var25;
      }
   }

   private static boolean isAttackWeapon(ItemStack var0) {
      if (var0.isEmpty()) {
         return false;
      } else {
         boolean var14;
         if (!(var0.getItem() instanceof TridentItem) && !var0.is(ItemTags.SWORDS) && !var0.is(ItemTags.AXES) && !var0.is(ItemTags.MACE_ENCHANTABLE)) {
            var14 = false;
         } else {
            var14 = true;
         }

         return var14;
      }
   }

   private void clearAttackCooldown() {
      this.attackPending = false;
      this.nextAttackAtMs = -1L;
   }

   private static float wrapDegrees(float var0) {
      float var17 = var0 % 360.0F;
      if (var17 >= 180.0F) {
         var17 -= 360.0F;
      }

      if (var17 < -180.0F) {
         var17 += 360.0F;
      }

      return var17;
   }

   private static float clampSigned(float var0, float var1) {
      if (var0 > var1) {
         return var1;
      } else {
         float var4 = var1 * -1.0F;
         return var0 < var4 ? var4 : var0;
      }
   }
}
