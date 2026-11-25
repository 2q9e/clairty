package need.clarity.modules.combat;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import need.clarity.PerFrameEvents;
import need.clarity.api.Bus;
import need.clarity.api.IRotation;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.utility.Targets;
import need.clarity.sec.Diag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class AimAssist extends ModuleBase {
   private long lastFrameTimeMs = -1L;
   private static float serverYaw = 0.0F;
   private static float serverPitch = 0.0F;
   private static boolean silentRotationSet = false;
   private static boolean hadSilentRotationLastFrame = false;
   private static boolean returningToPlayerRotation = false;
   private static boolean hasPreviousSilentAim = false;
   private static long lastDiagnosticLogMs = 0L;
   private static boolean activelyTracking = false;
   private static volatile LivingEntity currentTarget = null;
   public static float lastReturnedYaw = 0.0F;
   public static float lastReturnedPitch = 0.0F;
   private static boolean useItemRotationPending = false;
   private static float useItemYaw = 0.0F;
   private static float useItemPitch = 0.0F;
   private static volatile AimAssist instance;

   public static LivingEntity getTarget() {
      LivingEntity var1 = currentTarget;
      if (var1 == null || var1.isAlive() && !var1.isRemoved()) {
         return var1;
      } else {
         currentTarget = null;
         return null;
      }
   }

   public static void clearTargetIfInactive() {
      AimAssist var1 = instance;
      if (var1 == null || !var1.isEnabled()) {
         currentTarget = null;
      }
   }

   public static void setTarget(LivingEntity var0) {
      LivingEntity var4;
      if (var0 != null && var0.isAlive()) {
         var4 = var0;
      } else {
         var4 = null;
      }

      currentTarget = var4;
   }

   public static void clearTarget() {
      currentTarget = null;
   }

   public static void setUseItemRotation(float var0, float var1) {
      useItemRotationPending = true;
      useItemYaw = var0;
      useItemPitch = var1;
   }

   public static boolean hasUseItemRotation() {
      return useItemRotationPending;
   }

   public static float getUseItemYaw() {
      return useItemYaw;
   }

   public static float getUseItemPitch() {
      return useItemPitch;
   }

   public static void clearUseItemRotation() {
      useItemRotationPending = false;
   }

   public static boolean isSelfOrVehicle(Entity var0) {
      LocalPlayer var4 = Minecraft.getInstance().player;
      if (var4 == null || var0 == null) {
         return false;
      } else if (var0 == var4) {
         return true;
      } else {
         return var0.getUUID().equals(var4.getUUID()) ? true : var4.getVehicle() == var0 || var0.getVehicle() == var4;
      }
   }

   public static boolean hasSilentRotation() {
      return silentRotationSet;
   }

   public static boolean isActivelyTracking() {
      return activelyTracking;
   }

   public static float getSilentServerYaw() {
      return serverYaw;
   }

   public static float getSilentServerPitch() {
      return serverPitch;
   }

   public static Vec3 rotationVector(float var0, float var1) {
      float var10 = var0 * (float) (Math.PI / 180.0);
      float var11 = var1 * (float) (-Math.PI / 180.0);
      float var12 = Mth.cos(var10);
      float var10000 = Mth.sin(var10);
      float var14 = Mth.cos(var11);
      double var38 = Mth.sin(var11) * var12;
      double var41 = var10000 * -1.0F;
      double var44 = var14 * var12;
      return new Vec3(var38, var41, var44);
   }

   public AimAssist() {
      super("Aim Assist", "Combat");
      instance = this;
      AimAssistRotationAdapter var11 = new AimAssistRotationAdapter();
      Bus.register(IRotation.class, var11);
      PerFrameEvents.register(this::onFrame);
   }

   public static boolean isRotationControlActive() {
      AimAssist var1 = instance;
      boolean var6;
      if ((var1 == null || !var1.isEnabled()) && !KillAura.isRunning()) {
         var6 = false;
      } else {
         var6 = true;
      }

      return var6;
   }

   @Override
   public void onEnable() {
      this.lastFrameTimeMs = -1L;
      returningToPlayerRotation = false;
   }

   @Override
   public void onDisable() {
      currentTarget = null;
      if (!silentRotationSet && !hadSilentRotationLastFrame) {
         silentRotationSet = false;
         hadSilentRotationLastFrame = false;
         returningToPlayerRotation = false;
         activelyTracking = false;
      } else {
         activelyTracking = false;
      }
   }

   private void onFrame() {
      if (KillAura.isRunning()) {
         returningToPlayerRotation = false;
         hasPreviousSilentAim = false;
      } else {
         hadSilentRotationLastFrame = silentRotationSet;
         silentRotationSet = false;
         activelyTracking = false;
         Minecraft var11 = Minecraft.getInstance();
         if (var11.player != null && var11.level != null) {
            long var12 = System.currentTimeMillis();
            long var327;
            if (this.lastFrameTimeMs < 0L) {
               var327 = 1L;
            } else {
               var327 = Math.min(var12 - this.lastFrameTimeMs, 100L);
            }

            this.lastFrameTimeMs = var12;
            boolean var16 = this.getSetting("Silent Rotations", false);
            boolean var319;
            if (!this.isEnabled()
               || this.getSetting("Not in GUI", true) && var11.screen != null
               || this.getSetting("Not While Using", false) && var11.player.isUsingItem()
               || this.getSetting("Only Weapon", false) && !isHoldingAttackWeapon(var11.player)) {
               var319 = false;
            } else {
               var319 = true;
            }

            if (Diag.enabled()) {
               long var18 = System.currentTimeMillis();
               if (var18 - lastDiagnosticLogMs >= 3000L) {
                  lastDiagnosticLogMs = var18;
                  boolean var105 = this.isEnabled();
                  boolean var6 = KillAura.isRunning();
                  String var520;
                  if (currentTarget != null) {
                     var520 = currentTarget.getName().getString();
                  } else {
                     var520 = "null";
                  }

                  Diag.log("aimassist en=" + var105 + " silent=" + var16 + " should=" + var319 + " killActive=" + var6 + " target=" + var520);
               }
            }

            if (!var319) {
               currentTarget = null;
               if (var16 && hadSilentRotationLastFrame && hasPreviousSilentAim) {
                  this.returnToPlayerRotation(var11, var327);
               } else {
                  returningToPlayerRotation = false;
               }
            } else {
               int var627 = this.getSetting("Range", 5);
               double var10000 = (double)var627 * var627;
               Stream<Entity> var127 = StreamSupport.stream(var11.level.entitiesForRendering().spliterator(), false);
               double var413 = var10000;
               Predicate<Entity> var338 = var3 -> {
                  boolean var18x;
                  if (var3 instanceof Player && !isSelfOrVehicle(var3) && var3.distanceToSqr(var11.player) <= var413 && !AntiBot.isBot((LivingEntity)var3)) {
                     var18x = true;
                  } else {
                     var18x = false;
                  }

                  return var18x;
               };
               List<LivingEntity> var22 = var127.filter(var338).map(var0 -> (LivingEntity)var0).collect(Collectors.toList());
               LivingEntity var134;
               if (var22.isEmpty()) {
                  var134 = null;
               } else {
                  var134 = Targets.selectTarget(var22, var11.player);
               }

               if (var134 == null) {
                  currentTarget = null;
                  if (var16 && hadSilentRotationLastFrame && hasPreviousSilentAim) {
                     this.returnToPlayerRotation(var11, var327);
                  } else {
                     returningToPlayerRotation = false;
                  }
               } else {
                  currentTarget = var134;
                  returningToPlayerRotation = false;
                  Vec3 var24 = var11.player.getEyePosition();
                  String var633 = this.getSetting("Aim At", "Closest");
                  String var150 = "Center";
                  String var343 = var633;
                  Vec3 var628;
                  if (var150.equals(var343)) {
                     AABB var26 = var134.getBoundingBox();
                     double var423 = (var26.minX + var26.maxX) / 2.0;
                     double var531 = (var26.minY + var26.maxY) / 2.0;
                     double var574 = (var26.minZ + var26.maxZ) / 2.0;
                     Vec3 var154 = new Vec3(var423, var531, var574);
                     var628 = var154;
                  } else {
                     AABB var630 = var134.getBoundingBox();
                     if (var24.x > var630.minX - 0.25 && var24.x < var630.maxX + 0.25 && var24.z > var630.minZ - 0.25 && var24.z < var630.maxZ + 0.25) {
                        double var504 = (var630.minX + var630.maxX) / 2.0;
                        double var553 = var630.minY + (var630.maxY - var630.minY) * 0.6;
                        double var588 = (var630.minZ + var630.maxZ) / 2.0;
                        Vec3 var316 = new Vec3(var504, var553, var588);
                        var628 = var316;
                     } else {
                        double var509 = Math.max(var630.minX, Math.min(var24.x, var630.maxX));
                        double var563 = Math.max(var630.minY, Math.min(var24.y, var630.maxY));
                        double var601 = Math.max(var630.minZ, Math.min(var24.z, var630.maxZ));
                        Vec3 var317 = new Vec3(var509, var563, var601);
                        var628 = var317;
                     }
                  }

                  Vec3 var629 = var628.subtract(var24);
                  if (!(var629.lengthSqr() < 1.0E-6)) {
                     double var27 = Math.sqrt(var629.x * var629.x + var629.z * var629.z);
                     if (var27 < 0.05) {
                        if (var16 && hadSilentRotationLastFrame && hasPreviousSilentAim) {
                           this.returnToPlayerRotation(var11, var327);
                        }
                     } else {
                        float var29 = (float)(Math.atan2(var629.x * -1.0, var629.z) * 180.0 / Math.PI);
                        float var30 = (float)(Math.atan2(var629.y, var27) * -1.0 * 180.0 / Math.PI);
                        if (var16 && !hadSilentRotationLastFrame) {
                           serverYaw = var11.player.getYRot();
                           serverPitch = var11.player.getXRot();
                        }

                        float var324;
                        if (var16 && hadSilentRotationLastFrame) {
                           var324 = serverYaw;
                        } else {
                           var324 = var11.player.getYRot();
                        }

                        float var295;
                        if (var16 && hadSilentRotationLastFrame) {
                           var295 = serverPitch;
                        } else {
                           var295 = var11.player.getXRot();
                        }

                        float var33 = wrapDegrees(var29 - var324);
                        float var34 = wrapDegrees(var30 - var295);
                        int var634 = this.getSetting("FOV", 90);
                        float var37 = var11.player.getXRot();
                        float var349 = var11.player.getYRot();
                        float var38 = wrapDegrees(var29 - var349);
                        float var39 = wrapDegrees(var30 - var37);
                        float var243 = (float)Math.sqrt(var38 * var38 + var39 * var39);
                        float var356 = var634 / 2.0F;
                        if (var243 > var356) {
                           if (var16 && hadSilentRotationLastFrame && hasPreviousSilentAim) {
                              this.returnToPlayerRotation(var11, var327);
                           }
                        } else {
                           int var635 = this.getSetting("Horizontal Speed", 10);
                           int var42 = this.getSetting("Vertical Speed", 10);
                           boolean var43 = this.getSetting("Aim Horizontally", true);
                           boolean var44 = this.getSetting("Aim Vertically", true);
                           float var363 = var635 / 20.0F;
                           float var636 = var33 * var363 * ((float)var327 / 50.0F);
                           float var46 = var34 * (var42 / 20.0F) * ((float)var327 / 50.0F);
                           float var631 = clampSigned(var636, Math.abs(var33));
                           float var632 = clampSigned(var46, Math.abs(var34));
                           if (var16) {
                              float var326;
                              if (var43) {
                                 var326 = var324 + var631;
                              } else {
                                 var326 = var324;
                              }

                              float var325;
                              if (var44) {
                                 var325 = var295 + var632;
                              } else {
                                 var325 = var295;
                              }

                              serverYaw = serverYaw + wrapDegrees(var326 - serverYaw);
                              float var282 = -90.0F;
                              float var386 = 90.0F;
                              float var387 = Math.min(var386, var325);
                              serverPitch = Math.max(var282, var387);
                              silentRotationSet = true;
                              activelyTracking = true;
                              hasPreviousSilentAim = true;
                           } else {
                              if (var43) {
                                 var11.player.setYRot(var324 + var631);
                              }

                              if (var44) {
                                 var11.player.setXRot(Math.max(-90.0F, Math.min(90.0F, var295 + var632)));
                              }
                           }
                        }
                     }
                  }
               }
            }
         } else {
            returningToPlayerRotation = false;
            hadSilentRotationLastFrame = false;
         }
      }
   }

   private void returnToPlayerRotation(Minecraft var1, long var2) {
      returningToPlayerRotation = true;
      float var8 = var1.player.getYRot();
      float var9 = var1.player.getXRot();
      float var10 = wrapDegrees(var8 - serverYaw);
      float var11 = wrapDegrees(var9 - serverPitch);
      if (Math.abs(var10) < 0.5F && Math.abs(var11) < 0.5F) {
         silentRotationSet = false;
         hadSilentRotationLastFrame = false;
         returningToPlayerRotation = false;
         activelyTracking = false;
         hasPreviousSilentAim = false;
         serverYaw = var8;
         serverPitch = var9;
         lastReturnedYaw = var8;
         lastReturnedPitch = var9;
      } else {
         int var10000 = this.getSetting("Horizontal Speed", 10);
         int var13 = this.getSetting("Vertical Speed", 10);
         float var71 = var10000 / 20.0F;
         float var88 = clampSigned(var10 * var71 * ((float)var2 / 50.0F), Math.abs(var10));
         float var15 = clampSigned(var11 * (var13 / 20.0F) * ((float)var2 / 50.0F), Math.abs(var11));
         float var59 = serverYaw;
         float var87 = var88;
         serverYaw = var59 + var87;
         serverPitch = Math.max(-90.0F, Math.min(90.0F, serverPitch + var15));
         silentRotationSet = true;
      }
   }

   public static void setSilentRotation(float var0, float var1) {
      serverYaw = var0;
      serverPitch = Math.max(-90.0F, Math.min(90.0F, var1));
      silentRotationSet = true;
      activelyTracking = true;
      hasPreviousSilentAim = false;
   }

   public static void commitSnappedRotation(float var0, float var1) {
      serverYaw = var0;
      serverPitch = Math.max(-90.0F, Math.min(90.0F, var1));
   }

   public static void clearSilentRotation() {
      activelyTracking = false;
   }

   private static boolean isHoldingAttackWeapon(LocalPlayer var0) {
      ItemStack var3 = var0.getMainHandItem();
      Item var4 = var3.getItem();
      boolean var16;
      if (!var3.is(ItemTags.SWORDS) && !var3.is(ItemTags.AXES) && !var3.is(ItemTags.MACE_ENCHANTABLE) && !(var4 instanceof TridentItem)) {
         var16 = false;
      } else {
         var16 = true;
      }

      return var16;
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
      float var4 = var1 * -1.0F;
      if (var0 > var1) {
         return var1;
      } else {
         return var0 < var4 ? var4 : var0;
      }
   }
}
