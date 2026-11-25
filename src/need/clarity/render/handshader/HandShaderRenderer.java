package need.clarity.render.handshader;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelPart.Visitor;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector.CustomGeometryRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import org.joml.Vector3fc;

public class HandShaderRenderer {
   public static boolean itemGlowContext = false;
   private static Identifier whiteTextureId = null;
   private static DynamicTexture whiteTexture = null;
   private static Identifier glowRampTextureId = null;
   private static DynamicTexture glowRampTexture = null;

   public static Identifier getWhiteTexture() {
      if (whiteTextureId == null) {
         whiteTextureId = Identifier.fromNamespaceAndPath("clarity", "textures/misc/white.png");

         try {
            NativeImage var8 = new NativeImage(1, 1, false);
            var8.setPixel(0, 0, -1);
            Supplier var18 = () -> "hand_shader_white";
            DynamicTexture var10 = new DynamicTexture(var18, var8);
            whiteTexture = var10;
            Minecraft.getInstance().getTextureManager().register(whiteTextureId, whiteTexture);
         } catch (Throwable var22) {
         }
      }

      return whiteTextureId;
   }

   public static Identifier getGlowRampTexture() {
      if (glowRampTextureId == null) {
         glowRampTextureId = Identifier.fromNamespaceAndPath("clarity", "textures/misc/glow_ramp.png");

         try {
            NativeImage var18 = new NativeImage(64, 4, false);
            NativeImage var8 = var18;

            for (int var9 = 0; var9 < 4; var9++) {
               for (int var10 = 0; var10 < 64; var10++) {
                  float var11 = (float)var10 / 63;
                  int var66 = Math.round((float)(Math.exp(var11 * var11 * 3.5) * (1.0 - var11 * var11)) * 255.0F);
                  int var53 = Math.min(255, var66);
                  int var72 = Math.max(0, var53) << 24 | 16777215;
                  var8.setPixel(var10, var9, var72);
               }
            }

            Supplier var55 = () -> "hand_shader_glow_ramp";
            DynamicTexture var21 = new DynamicTexture(var55, var8);
            glowRampTexture = var21;
            Minecraft.getInstance().getTextureManager().register(glowRampTextureId, glowRampTexture);
         } catch (Throwable var73) {
         }
      }

      return glowRampTextureId;
   }

   public static void renderCustomArm(PoseStack var0, SubmitNodeCollector var1, int var2, Identifier var3, ModelPart var4) {
      int var17 = HandShaderConfig.getEffectiveLight(var2);
      Identifier var25;
      if (HandShaderConfig.textured) {
         var25 = var3;
      } else {
         var25 = getWhiteTexture();
      }

      RenderType var37;
      if (HandShaderConfig.fullbright) {
         var37 = RenderTypes.entityTranslucentEmissive(var25);
      } else {
         var37 = RenderTypes.entityTranslucent(var25);
      }

      int var20 = HandShaderConfig.getArmColor();
      int var10 = OverlayTexture.NO_OVERLAY;
      Object var11 = null;
      Object var15 = null;
      var1.submitModelPart(var4, var0, var37, var17, var10, (TextureAtlasSprite)var11, false, false, var20, (CrumblingOverlay)var15, 0);
      if (HandShaderConfig.outline) {
         int var10000 = HandShaderConfig.getEffectiveOutlineColor();
         float var22 = (float)HandShaderConfig.outlineWidth;
         Visitor var40 = (var4x, var5, var6, var7) -> {
            float var20x = var7.minX / 16.0F;
            float var21 = var7.maxX / 16.0F;
            float var22x = var7.minY / 16.0F;
            float var23 = var7.maxY / 16.0F;
            float var24 = var7.minZ / 16.0F;
            float var25x = var7.maxZ / 16.0F;
            if (HandShaderConfig.outlineGlow) {
               float var26 = (float)HandShaderConfig.glowSpread;
               int var27 = var10000 >> 16 & 0xFF;
               int var28 = var10000 >> 8 & 0xFF;
               int var29 = var10000 & 0xFF;
               int var148 = Math.round((var10000 >> 24 & 0xFF) * 0.55F);
               int var114 = Math.min(255, var148);
               int var10000x = Math.max(1, var114) << 24 | var27 << 16 | var28 << 8 | var29;
               float var33 = 0.04F + 0.035F * var26;
               int var16 = var10000x;
               renderSilhouetteGlow(var1, var0, var20x, var22x, var24, var21, var23, var25x, var16, var33);
            }

            var1.submitCustomGeometry(
               var0,
               RenderTypes.linesTranslucent(),
               (var8, var9) -> drawBoxEdges(var9, var8, var20x, var22x, var24, var21, var23, var25x, var10000, var22, 7.0E-4F)
            );
            if (HandShaderConfig.antialiasing) {
               int var177 = var10000 >> 16 & 0xFF;
               int var178 = var10000 >> 8 & 0xFF;
               int var179 = var10000 & 0xFF;
               int var135 = Math.round((var10000 >> 24 & 0xFF) * 0.22F);
               int var182 = Math.max(1, var135) << 24 | var177 << 16 | var178 << 8 | var179;
               float var183 = var22 + 0.6F;
               float var184 = 7.0E-4F * (var183 / var22);
               var1.submitCustomGeometry(
                  var0,
                  RenderTypes.linesTranslucent(),
                  (var9, var10x) -> drawBoxEdges(var10x, var9, var20x, var22x, var24, var21, var23, var25x, var182, var183, var184)
               );
            }
         };
         var4.visit(var0, var40);
      }
   }

   private static void drawBoxEdges(
      VertexConsumer var0, Pose var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8, float var9, float var10
   ) {
      float var21 = var2 - var10;
      float var22 = var5 + var10;
      float var23 = var3 - var10;
      float var24 = var6 + var10;
      float var25 = var4 - var10;
      float var26 = var7 + var10;
      drawEdge(var0, var1, var21, var3, var4, var22, var3, var4, var8, var9);
      drawEdge(var0, var1, var5, var3, var25, var5, var3, var26, var8, var9);
      drawEdge(var0, var1, var22, var3, var7, var21, var3, var7, var8, var9);
      drawEdge(var0, var1, var2, var3, var26, var2, var3, var25, var8, var9);
      drawEdge(var0, var1, var21, var6, var4, var22, var6, var4, var8, var9);
      drawEdge(var0, var1, var5, var6, var25, var5, var6, var26, var8, var9);
      drawEdge(var0, var1, var22, var6, var7, var21, var6, var7, var8, var9);
      drawEdge(var0, var1, var2, var6, var26, var2, var6, var25, var8, var9);
      drawEdge(var0, var1, var2, var23, var4, var2, var24, var4, var8, var9);
      drawEdge(var0, var1, var5, var23, var4, var5, var24, var4, var8, var9);
      drawEdge(var0, var1, var5, var23, var7, var5, var24, var7, var8, var9);
      drawEdge(var0, var1, var2, var23, var7, var2, var24, var7, var8, var9);
   }

   private static void drawEdge(VertexConsumer var0, Pose var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8, float var9) {
      float var15 = var5 - var2;
      float var16 = var6 - var3;
      float var17 = var7 - var4;
      float var18 = (float)Math.sqrt(var15 * var15 + var16 * var16 + var17 * var17);
      if (var18 > 1.0E-5F) {
         var15 /= var18;
         var16 /= var18;
         var17 /= var18;
      }

      var0.addVertex(var1, var2, var3, var4).setColor(var8).setNormal(var1, var15, var16, var17).setLineWidth(var9);
      var0.addVertex(var1, var5, var6, var7).setColor(var8).setNormal(var1, var15, var16, var17).setLineWidth(var9);
   }

   private static void renderSilhouetteGlow(
      SubmitNodeCollector var0, PoseStack var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8, float var9
   ) {
      var0.submitCustomGeometry(var1, RenderTypes.entityTranslucentEmissive(getWhiteTexture()), (var8x, var9x) -> {
         float[][] var64 = new float[8][];
         float[] var240 = new float[]{var2, var3, var4};
         var64[0] = var240;
         float[] var242 = new float[]{var5, var3, var4};
         var64[1] = var242;
         float[] var244 = new float[]{var5, var6, var4};
         var64[2] = var244;
         float[] var246 = new float[]{var2, var6, var4};
         var64[3] = var246;
         float[] var248 = new float[]{var2, var3, var7};
         var64[4] = var248;
         float[] var250 = new float[]{var5, var3, var7};
         var64[5] = var250;
         float[] var252 = new float[]{var5, var6, var7};
         var64[6] = var252;
         float[] var254 = new float[]{var2, var6, var7};
         var64[7] = var254;
         float[][] var26 = var64;
         float var27 = 0.70710677F;
         float[][] var67 = new float[12][];
         float[] var256 = new float[5];
         float var388 = 7.0F;
         var256[0] = var388;
         float var389 = 6.0F;
         var256[1] = var389;
         float var390 = 0.0F;
         var256[2] = var390;
         float var391 = 0.70710677F;
         var256[3] = var391;
         float var392 = 0.70710677F;
         var256[4] = var392;
         var67[0] = var256;
         float[] var258 = new float[5];
         float var393 = 6.0F;
         var258[0] = var393;
         float var394 = 2.0F;
         var258[1] = var394;
         float var395 = 0.70710677F;
         var258[2] = var395;
         float var396 = 0.70710677F;
         var258[3] = var396;
         float var397 = 0.0F;
         var258[4] = var397;
         var67[1] = var258;
         float[] var260 = new float[5];
         float var398 = 2.0F;
         var260[0] = var398;
         float var399 = 3.0F;
         var260[1] = var399;
         float var400 = 0.0F;
         var260[2] = var400;
         var260[3] = var27;
         var260[4] = var27;
         var67[2] = var260;
         float[] var262 = new float[5];
         float var403 = 3.0F;
         var262[0] = var403;
         float var404 = 7.0F;
         var262[1] = var404;
         var262[2] = var27;
         var262[3] = var27;
         float var407 = 0.0F;
         var262[4] = var407;
         var67[3] = var262;
         float[] var264 = new float[5];
         float var408 = 4.0F;
         var264[0] = var408;
         float var409 = 5.0F;
         var264[1] = var409;
         float var410 = 0.0F;
         var264[2] = var410;
         var264[3] = var27;
         var264[4] = var27;
         var67[4] = var264;
         float[] var266 = new float[5];
         float var413 = 5.0F;
         var266[0] = var413;
         float var414 = 1.0F;
         var266[1] = var414;
         var266[2] = var27;
         var266[3] = var27;
         float var417 = 0.0F;
         var266[4] = var417;
         var67[5] = var266;
         float[] var268 = new float[5];
         float var418 = 1.0F;
         var268[0] = var418;
         float var419 = 0.0F;
         var268[1] = var419;
         float var420 = 0.0F;
         var268[2] = var420;
         var268[3] = var27;
         var268[4] = var27;
         var67[6] = var268;
         float[] var270 = new float[5];
         float var423 = 0.0F;
         var270[0] = var423;
         float var424 = 4.0F;
         var270[1] = var424;
         var270[2] = var27;
         var270[3] = var27;
         float var427 = 0.0F;
         var270[4] = var427;
         var67[7] = var270;
         float[] var272 = new float[5];
         float var428 = 4.0F;
         var272[0] = var428;
         float var429 = 7.0F;
         var272[1] = var429;
         var272[2] = var27;
         float var431 = 0.0F;
         var272[3] = var431;
         var272[4] = var27;
         var67[8] = var272;
         float[] var274 = new float[5];
         float var433 = 5.0F;
         var274[0] = var433;
         float var434 = 6.0F;
         var274[1] = var434;
         float var435 = 0.70710677F;
         var274[2] = var435;
         float var436 = 0.0F;
         var274[3] = var436;
         float var437 = 0.70710677F;
         var274[4] = var437;
         var67[9] = var274;
         float[] var276 = new float[5];
         float var438 = 1.0F;
         var276[0] = var438;
         float var439 = 2.0F;
         var276[1] = var439;
         var276[2] = var27;
         float var441 = 0.0F;
         var276[3] = var441;
         var276[4] = var27;
         var67[10] = var276;
         float[] var278 = new float[5];
         float var443 = 0.0F;
         var278[0] = var443;
         float var444 = 3.0F;
         var278[1] = var444;
         var278[2] = var27;
         float var446 = 0.0F;
         var278[3] = var446;
         var278[4] = var27;
         var67[11] = var278;
         float var29 = var9 * var27;

         for (float[] var33 : var67) {
            int var34 = (int)var33[0];
            int var35 = (int)var33[1];
            float var36 = var33[2];
            float var37 = var33[3];
            float var38 = var33[4];
            float var39 = var26[var34][0];
            float var40 = var26[var34][1];
            float var41 = var26[var34][2];
            float var42 = var26[var35][0];
            float var43 = var26[var35][1];
            float var44 = var26[var35][2];
            float var45 = var42 - var39;
            float var46 = var43 - var40;
            float var47 = var44 - var41;
            float var48 = (float)Math.sqrt(var45 * var45 + var46 * var46 + var47 * var47);
            float var124;
            if (var48 > 1.0E-4F) {
               var124 = var45 / var48;
            } else {
               var124 = 0.0F;
            }

            float var127;
            if (var48 > 1.0E-4F) {
               var127 = var46 / var48;
            } else {
               var127 = 0.0F;
            }

            float var164;
            if (var48 > 1.0E-4F) {
               var164 = var47 / var48;
            } else {
               var164 = 0.0F;
            }

            float var52 = var36 * var9;
            float var53 = var37 * var9;
            float var54 = var38 * var9;
            float var55 = var124 * var29;
            float var56 = var127 * var29;
            float var57 = var164 * var29;
            float var10000 = var39 + var52 - var55;
            float var59 = var40 + var53 - var56;
            float var60 = var41 + var54 - var57;
            float var10001 = var42 + var52 + var55;
            float var62 = var43 + var53 + var56;
            float var63 = var44 + var54 + var57;
            float var16 = var10001;
            float var19 = var10000;
            emitGlowQuad(var9x, var8x, var39, var40, var41, var42, var43, var44, var16, var62, var63, var19, var59, var60, var36, var37, var38, var8);
         }
      });
   }

   private static void emitGlowQuad(
      VertexConsumer var0,
      Pose var1,
      float var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      float var9,
      float var10,
      float var11,
      float var12,
      float var13,
      float var14,
      float var15,
      float var16,
      int var17
   ) {
      int var23 = var17 & 16777215;
      var0.addVertex(var1, var2, var3, var4)
         .setColor(var17)
         .setUv(0.0F, 0.5F)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(15728880)
         .setNormal(var1, var14, var15, var16);
      var0.addVertex(var1, var5, var6, var7)
         .setColor(var17)
         .setUv(0.0F, 0.5F)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(15728880)
         .setNormal(var1, var14, var15, var16);
      var0.addVertex(var1, var8, var9, var10)
         .setColor(var23)
         .setUv(1.0F, 0.5F)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(15728880)
         .setNormal(var1, var14, var15, var16);
      var0.addVertex(var1, var11, var12, var13)
         .setColor(var23)
         .setUv(1.0F, 0.5F)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(15728880)
         .setNormal(var1, var14, var15, var16);
      var0.addVertex(var1, var11, var12, var13)
         .setColor(var23)
         .setUv(1.0F, 0.5F)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(15728880)
         .setNormal(var1, var14, var15, var16);
      var0.addVertex(var1, var8, var9, var10)
         .setColor(var23)
         .setUv(1.0F, 0.5F)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(15728880)
         .setNormal(var1, var14, var15, var16);
      var0.addVertex(var1, var5, var6, var7)
         .setColor(var17)
         .setUv(0.0F, 0.5F)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(15728880)
         .setNormal(var1, var14, var15, var16);
      var0.addVertex(var1, var2, var3, var4)
         .setColor(var17)
         .setUv(0.0F, 0.5F)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(15728880)
         .setNormal(var1, var14, var15, var16);
   }

   public static void renderItemGlowBox(
      PoseStack var0, SubmitNodeCollector var1, double var2, double var4, double var6, double var8, double var10, double var12
   ) {
      if (HandShaderConfig.outline) {
         int var25 = HandShaderConfig.getEffectiveOutlineColor();
         float var26 = (float)HandShaderConfig.outlineWidth;
         float var27 = (float)var2;
         float var28 = (float)var4;
         float var29 = (float)var6;
         float var30 = (float)var8;
         float var31 = (float)var10;
         float var32 = (float)var12;
         if (HandShaderConfig.outlineGlow) {
            float var33 = (float)HandShaderConfig.glowSpread;
            int var34 = var25 >> 16 & 0xFF;
            int var35 = var25 >> 8 & 0xFF;
            int var36 = var25 & 0xFF;
            int var109 = Math.round((var25 >> 24 & 0xFF) * 0.55F);
            int var96 = Math.min(255, var109);
            int var10000 = Math.max(1, var96) << 24 | var34 << 16 | var35 << 8 | var36;
            float var40 = 0.04F + 0.035F * var33;
            int var22 = var10000;
            renderSilhouetteGlow(var1, var0, var27, var28, var29, var30, var31, var32, var22, var40);
         }

         var1.submitCustomGeometry(
            var0, RenderTypes.linesTranslucent(), (var8x, var9) -> drawBoxEdges(var9, var8x, var27, var28, var29, var30, var31, var32, var25, var26, 7.0E-4F)
         );
      }
   }

   public static void renderItemGlowQuads(PoseStack var0, SubmitNodeCollector var1, List<BakedQuad> var2) {
      if (HandShaderConfig.outline) {
         if (var2 != null && !var2.isEmpty()) {
            int var13 = HandShaderConfig.getEffectiveOutlineColor();
            float var14 = (float)HandShaderConfig.outlineWidth;
            double var15 = Double.MAX_VALUE;
            double var17 = Double.MAX_VALUE;
            double var19 = Double.MAX_VALUE;
            double var21 = -Double.MAX_VALUE;
            double var23 = -Double.MAX_VALUE;
            double var25 = -Double.MAX_VALUE;

            for (BakedQuad var220 : var2) {
               for (byte var221 = 0; var221 < 4; var221 += 1) {
                  Vector3fc var222 = var220.position(var221);
                  if (var222 != null) {
                     if (var222.x() < var15) {
                        var15 = var222.x();
                     }

                     if (var222.y() < var17) {
                        var17 = var222.y();
                     }

                     if (var222.z() < var19) {
                        var19 = var222.z();
                     }

                     if (var222.x() > var21) {
                        var21 = var222.x();
                     }

                     if (var222.y() > var23) {
                        var23 = var222.y();
                     }

                     if (var222.z() > var25) {
                        var25 = var222.z();
                     }
                  }
               }
            }

            float var219 = (float)Math.max(var21 - var15, Math.max(var23 - var17, var25 - var19));
            if (!(var219 > 0.0F)) {
               var219 = 1.0F;
            }

            var1.submitCustomGeometry(var0, RenderTypes.linesTranslucent(), (var3, var4) -> {
               for (BakedQuad var16 : var2) {
                  Vector3fc var17x = var16.position0();
                  Vector3fc var18 = var16.position1();
                  Vector3fc var19x = var16.position2();
                  Vector3fc var20 = var16.position3();
                  drawEdge(var4, var3, var17x.x(), var17x.y(), var17x.z(), var18.x(), var18.y(), var18.z(), var13, var14);
                  drawEdge(var4, var3, var18.x(), var18.y(), var18.z(), var19x.x(), var19x.y(), var19x.z(), var13, var14);
                  drawEdge(var4, var3, var19x.x(), var19x.y(), var19x.z(), var20.x(), var20.y(), var20.z(), var13, var14);
                  drawEdge(var4, var3, var20.x(), var20.y(), var20.z(), var17x.x(), var17x.y(), var17x.z(), var13, var14);
               }
            });
            if (HandShaderConfig.outlineGlow) {
               float var10000 = (float)HandShaderConfig.glowSpread;
               int var10001 = var13 >> 16 & 0xFF;
               int var30 = var13 >> 8 & 0xFF;
               int var31 = var13 & 0xFF;
               int var188 = Math.round((var13 >> 24 & 0xFF) * 0.55F);
               int var166 = Math.min(255, var188);
               int var88 = Math.max(1, var166) << 24;
               int var169 = var10001 << 16;
               int var34 = var88 | var169 | var30 << 8 | var31;
               float var173 = 0.045F;
               float var191 = 0.04F;
               float var209 = var10000;
               float var192 = var191 * var209;
               float var174 = var173 + var192;
               var10000 = var219 * var174;
               RenderType var194 = RenderTypes.entityTranslucentEmissive(getWhiteTexture());
               float var218 = var10000;
               CustomGeometryRenderer var211 = (var3, var4) -> {
                  for (BakedQuad var19x : var2) {
                     Direction var20 = var19x.direction();
                     float var21x = var20.getStepX();
                     float var22 = var20.getStepY();
                     float var23x = var20.getStepZ();
                     Vector3fc var24 = var19x.position0();
                     Vector3fc var25x = var19x.position1();
                     Vector3fc var26 = var19x.position2();
                     Vector3fc var27 = var19x.position3();
                     drawEdgeGlow(var4, var3, var24.x(), var24.y(), var24.z(), var25x.x(), var25x.y(), var25x.z(), var21x, var22, var23x, var34, var218);
                     drawEdgeGlow(var4, var3, var25x.x(), var25x.y(), var25x.z(), var26.x(), var26.y(), var26.z(), var21x, var22, var23x, var34, var218);
                     drawEdgeGlow(var4, var3, var26.x(), var26.y(), var26.z(), var27.x(), var27.y(), var27.z(), var21x, var22, var23x, var34, var218);
                     drawEdgeGlow(var4, var3, var27.x(), var27.y(), var27.z(), var24.x(), var24.y(), var24.z(), var21x, var22, var23x, var34, var218);
                  }
               };
               var1.submitCustomGeometry(var0, var194, var211);
            }
         }
      }
   }

   private static void drawEdgeGlow(
      VertexConsumer var0,
      Pose var1,
      float var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      float var9,
      float var10,
      int var11,
      float var12
   ) {
      float var31 = var5 - var2;
      float var32 = var6 - var3;
      float var33 = var7 - var4;
      float var34 = (float)Math.sqrt(var31 * var31 + var32 * var32 + var33 * var33);
      float var35 = 0.0F;
      float var36 = 0.0F;
      float var37 = 0.0F;
      if (var34 > 1.0E-5F) {
         var35 = var31 / var34;
         var36 = var32 / var34;
         var37 = var33 / var34;
      }

      float var38 = var12 * 0.70710677F;
      float var39 = var8 * var12;
      float var40 = var9 * var12;
      float var41 = var10 * var12;
      float var42 = var35 * var38;
      float var43 = var36 * var38;
      float var44 = var37 * var38;
      emitGlowQuad(
         var0,
         var1,
         var2,
         var3,
         var4,
         var5,
         var6,
         var7,
         var5 + var39 + var42,
         var6 + var40 + var43,
         var7 + var41 + var44,
         var2 + var39 - var42,
         var3 + var40 - var43,
         var4 + var41 - var44,
         var8,
         var9,
         var10,
         var11
      );
   }
}
