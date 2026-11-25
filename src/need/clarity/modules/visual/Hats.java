package need.clarity.modules.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.combat.AimAssist;
import need.clarity.modules.visual.cosmetics.CosmeticAnchor;
import need.clarity.modules.visual.cosmetics.CosmeticTransform;
import need.clarity.modules.visual.cosmetics.CosmeticEntityPose;
import need.clarity.render.worldfx.CosmeticFx;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ClarityRenderUtils$CosmeticBatch;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;
import need.clarity.util.OpaqueControlFlow;

public class Hats extends ModuleBase {
   public static Hats a;
   private final WorldRenderEvent$Listener b = this::a;
   private boolean c = false;
   private final long d = System.nanoTime();

   public Hats() {
      super("Hats", "Visual");
      a = this;
      if (this.isEnabled()) {
         this.a();
      }
   }

   @Override
   public void onEnable() {
      this.a();
   }

   @Override
   public void onDisable() {
      this.b();
   }

   private void a() {
      if (!this.c) {
         this.c = true;
         WorldRenderEvent.register(this.b);
      }
   }

   private void b() {
      if (this.c) {
         this.c = false;
         WorldRenderEvent.unregister(this.b);
      }
   }

   private void a(PoseStack var1, float var2) {
      if (this.isEnabled()) {
         Minecraft var21 = Minecraft.getInstance();
         if (var21 != null && var21.level != null && var21.player != null) {
            boolean var68;
            if (var21.options.getCameraType().isFirstPerson() && !Freecam.isActive()) {
               var68 = true;
            } else {
               var68 = false;
            }

            if (!var68 || !this.getSetting("Hide In First Person", true)) {
               LocalPlayer var23 = var21.player;
               String var24 = this.getSetting("Hat", "China Hat");
               int var25 = CosmeticFx.hatStyle(var24);
               need.clarity.modules.visual.cosmetics.hats.HatStyle var26 = need.clarity.modules.visual.cosmetics.hats.HatStyle.b(var24);
               float var27 = this.getSetting("Scale", 1.0F);
               float var28 = a(this.getSetting("Opacity", 1.0F));
               float var29 = this.getSetting("Height", 0.0F);
               boolean var30 = this.getSetting("Animate", true);
               boolean var31 = this.getSetting("Through Walls", false);
               boolean var32 = this.getSetting("Follow Head Tilt", true);
               boolean var33 = this.getSetting("Bob", true);
               int var34 = ThemeColors.resolveRgb(this.getSetting("Color", ""), -8090, false) & 16777215;
               int var35 = ThemeColors.resolveRgb(this.getSetting("Second Color", ""), -26052, true) & 16777215;
               int[] var237 = this.c();
               double var288 = a(this.getSetting("Center Alpha", 1.0F));
               double var336 = a(this.getSetting("Edge Alpha", 0.4F));
               double var356 = this.getSetting("Rotation Speed", -0.2F).floatValue();
               double var375 = this.getSetting("Spin", 0.15F).floatValue();
               boolean var397;
               if (!var23.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
                  var397 = true;
               } else {
                  var397 = false;
               }

               need.clarity.modules.visual.cosmetics.hats.HatRenderSettings var120 = new need.clarity.modules.visual.cosmetics.hats.HatRenderSettings(
                  var237, var288, var336, var356, var375, var397, var33
               );
               double var37 = var23.xOld + (var23.getX() - var23.xOld) * var2;
               double var39 = var23.yOld + (var23.getY() - var23.yOld) * var2;
               double var41 = var23.zOld + (var23.getZ() - var23.zOld) * var2;
               float var43 = Mth.rotLerp(var2, var23.yBodyRotO, var23.yBodyRot);
               float var44 = Mth.rotLerp(var2, var23.yHeadRotO, var23.yHeadRot);
               float var184;
               if (ServerRotations.shouldApply() && AimAssist.hasSilentRotation()) {
                  var184 = ServerRotations.lerpPitch(var2);
               } else {
                  var184 = Mth.lerp(var2, var23.xRotO, var23.getXRot());
               }

               Pose var46 = var23.getPose();
               double var362 = var43;
               double var383 = var44;
               double var400 = var184;
               double var403 = var23.getBbHeight();
               boolean var405;
               if (var46 == Pose.CROUCHING) {
                  var405 = true;
               } else {
                  var405 = false;
               }

               boolean var407;
               if (var46 == Pose.SWIMMING) {
                  var407 = true;
               } else {
                  var407 = false;
               }

               boolean var409;
               if (var46 == Pose.FALL_FLYING) {
                  var409 = true;
               } else {
                  var409 = false;
               }

               double var411;
               if (var32) {
                  var411 = 1.0;
               } else {
                  var411 = 0.0;
               }

               CosmeticEntityPose var145 = new CosmeticEntityPose(
                  var37, var39, var41, var362, var383, var400, var403, var405, var407, var409, var411
               );
               CosmeticAnchor var146 = CosmeticAnchor.a;
               CosmeticTransform var48 = var146.a(var145).b(0.0, 0.234 + var29, 0.0);
               if (var25 >= 0) {
                  double var49 = (System.nanoTime() - this.d) / 1.0E9;
                  double var271 = var27;
                  float[] var319 = CosmeticFx.rgb(var34);
                  float[] var344 = CosmeticFx.rgb(var35);
                  double var368;
                  if (var30) {
                     var368 = var49 % 3600.0;
                  } else {
                     var368 = 0.0;
                  }

                  float var367 = (float)var368;
                  float var380 = this.getSetting("Spin", 0.15F);
                  boolean var390;
                  if (var33 && var30) {
                     var390 = true;
                  } else {
                     var390 = false;
                  }

                  CosmeticFx.hat(var25, var48, var271, var319, var344, var28, var31, var367, var380, var390);
               } else {
                  byte var413;
                  if (Chams.instance != null && Chams.instance.isEnabled() && Chams.throughWalls() && !Chams.hideSelf()) {
                     var413 = 2;
                  } else {
                     byte var185;
                     if (var31) {
                        var185 = 1;
                     } else {
                        var185 = 0;
                     }

                     var413 = var185;
                  }

                  double var10000 = (System.nanoTime() - this.d) / 1.0E9;
                  ClarityRenderUtils$CosmeticBatch var53 = ClarityRenderUtils.beginCosmetics(var1, var413);
                  double var346 = var28;
                  double var359 = var10000;
                  need.clarity.modules.visual.cosmetics.CosmeticRenderContext var175 = new need.clarity.modules.visual.cosmetics.CosmeticRenderContext(var53, var34, var35, var346, var359, var30);
                  Vec3 var55 = ClarityRenderUtils.getCameraPos();
                  double[] var210 = new double[3];
                  double var322 = var55.x;
                  var210[0] = var322;
                  double var325 = var55.y;
                  var210[1] = var325;
                  double var328 = var55.z;
                  var210[2] = var328;
                  var175.f = var210;
                  var175.a(var48, var27);
                  var26.a(var120).a(var175);
                  var53.end();
               }
            }
         }
      }
   }

   private int[] c() {
      if (!"Custom".equals(this.getSetting("Color Mode", "Sync"))) {
         int[] var33 = new int[1];
         int var72 = ThemeColors.resolveArgb("", -16714844, false);
         var33[0] = var72;
         return var33;
      } else {
         String var8 = this.getSetting("Color Count", "Quartet");
         byte var9 = -1;
         int var106 = var8.hashCode() ^ 1897650355;
         switch (OpaqueControlFlow.transformSwitchKey(var106)) {
            case 186879129:
               if (var8.equals("Duo")) {
                  var9 = 1;
               }
               break;
            case 190581592:
               if (var8.equals("Triple")) {
                  var9 = 2;
               }
               break;
            case 191227055:
               if (var8.equals("Solo")) {
                  var9 = 0;
               }
         }

         var106 = var9 ^ 1361317637;
         int[] var22;
         switch (OpaqueControlFlow.transformSwitchKey(var106)) {
            case 221613107:
               var22 = new int[2];
               int var54 = this.a("Color 1", "#FFE96B", false);
               var22[0] = var54;
               int var56 = this.a("Color 2", "#3B5B30", true);
               var22[1] = var56;
               break;
            case 221613113:
               var22 = new int[3];
               int var66 = this.a("Color 1", "#FFE96B", false);
               var22[0] = var66;
               int var68 = this.a("Color 2", "#3B5B30", true);
               var22[1] = var68;
               int var70 = this.a("Color 3", "#9A4676", false);
               var22[2] = var70;
               break;
            case 221613117:
               var22 = new int[1];
               int var52 = this.a("Color 1", "#FFE96B", false);
               var22[0] = var52;
               break;
            default:
               var22 = new int[4];
               int var58 = this.a("Color 1", "#FFE96B", false);
               var22[0] = var58;
               int var60 = this.a("Color 2", "#3B5B30", true);
               var22[1] = var60;
               int var62 = this.a("Color 3", "#9A4676", false);
               var22[2] = var62;
               int var64 = this.a("Color 4", "#F9B9EB", true);
               var22[3] = var64;
         }

         return var22;
      }
   }

   private int a(String var1, String var2, boolean var3) {
      return ThemeColors.resolveArgb(this.getSetting(var1, var2), -16714844, var3);
   }

   private static float a(float var0) {
      float var6;
      if (var0 < 0.0F) {
         var6 = 0.0F;
      } else if (var0 > 1.0F) {
         var6 = 1.0F;
      } else {
         var6 = var0;
      }

      return var6;
   }
}
