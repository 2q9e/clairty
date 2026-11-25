package need.clarity.render.esp;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.pipeline.RenderTarget;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import need.clarity.api.Hooks;
import need.clarity.modules.visual.ItemESP;
import need.clarity.modules.visual.ShaderESP;
import need.clarity.modules.visual.SkyShaders;
import need.clarity.render.RawFramebufferUtil;
import need.clarity.render.RawGlStateCapture;
import need.clarity.render.Shader;
import need.clarity.render.ShaderHelper;
import need.clarity.render.sky.SkyShaderRenderer;
import need.clarity.render.worldfx.CorpseFx;
import need.clarity.render.worldfx.CorpseFx$Slot;
import need.clarity.util.ClarityRenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.LevelRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL33;

public final class ShaderEspRenderer {
   private static final Map<EntityRenderState, Integer> tagged = new IdentityHashMap<>();
   private static boolean taggedThisFrame = false;
   private static long frame = 0L;
   private static long maskFrame = -1L;
   private static long compositeFrame = -1L;
   private static final Set<Object> outlinePasses = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
   private static Shader downShader;
   private static Shader blurShader;
   private static Shader glowShader;
   private static Shader blurModeShader;
   private static Shader galaxyShader;
   private static Shader prismShader;
   private static Shader neonShader;
   private static Shader scanShader;
   private static boolean initDone = false;
   private static boolean initFailed = false;
   private static final ShaderEspRenderer$Target mask = new ShaderEspRenderer$Target();
   private static final ShaderEspRenderer$Target g2a = new ShaderEspRenderer$Target();
   private static final ShaderEspRenderer$Target g2b = new ShaderEspRenderer$Target();
   private static final ShaderEspRenderer$Target g4a = new ShaderEspRenderer$Target();
   private static final ShaderEspRenderer$Target g4b = new ShaderEspRenderer$Target();
   private static final ShaderEspRenderer$Target s2a = new ShaderEspRenderer$Target();
   private static final ShaderEspRenderer$Target s2b = new ShaderEspRenderer$Target();
   private static final ShaderEspRenderer$Target s4a = new ShaderEspRenderer$Target();
   private static final ShaderEspRenderer$Target s4b = new ShaderEspRenderer$Target();
   private static int samplerLinear = 0;
   private static final long START = System.nanoTime();
   private static double animTime = 0.0;
   private static long lastNanos = 0L;
   public static final int COMBO_TAG = 16646398;
   private static volatile int comboId = Integer.MIN_VALUE;
   private static volatile int comboTagColor = 16646398;
   private static volatile int pendingId = Integer.MIN_VALUE;
   private static volatile int pendingStyle = 0;
   private static volatile long pendingAt = 0L;
   private static final Map<Integer, Long> hidden = new ConcurrentHashMap<>();
   private static Shader capShader;

   private ShaderEspRenderer() {
   }

   public static void setComboTarget(int var0) {
      if (pendingId == Integer.MIN_VALUE) {
         comboId = var0;
      }
   }

   public static void requestCorpse(int var0, int var1) {
      pendingId = var0;
      pendingStyle = var1;
      pendingAt = System.nanoTime();
      comboId = var0;
   }

   public static boolean isHidden(int var0) {
      Long var1 = hidden.get(var0);
      if (var1 == null) {
         return false;
      } else if (System.nanoTime() - var1 > 4000000000L) {
         hidden.remove(var0);
         return false;
      } else {
         return true;
      }
   }

   private static boolean espOn() {
      return ShaderESP.a() || ItemESP.a();
   }

   private static boolean anyOn() {
      return espOn() || comboId != Integer.MIN_VALUE;
   }

   public static void tagState(Entity var0, EntityRenderState var1) {
      int var2 = -1;
      if (var0 instanceof Player var3 && ShaderESP.a() && ShaderESP.a(var3)) {
         var2 = ShaderESP.b(var3) & 16777215;
      } else if (var0 instanceof ItemEntity && ItemESP.a() && ItemESP.a(var0)) {
         var2 = ItemESP.b() & 16777215;
      }

      boolean var9 = var0 != null && var0.getId() == comboId;
      if (var2 >= 0 || var9) {
         if (var2 < 0) {
            var2 = 16646398;
         } else {
            int var4 = var2 >> 16 & 0xFF;
            int var5 = var2 >> 8 & 0xFF;
            int var6 = var2 & 0xFF;
            if (Math.max(var4, Math.max(var5, var6)) < 8) {
               var2 = 526344;
            }

            if (var2 == 0) {
               var2 ^= 65793;
            }

            if (var2 == 16646398) {
               var2 ^= 131072;
            }
         }

         if (var9) {
            comboTagColor = var2;
         }

         var1.outlineColor = var2;
         synchronized (tagged) {
            tagged.put(var1, var2);
         }
      }
   }

   public static void afterExtract(LevelRenderState var0) {
      frame++;
      boolean var1 = false;
      synchronized (tagged) {
         if (!tagged.isEmpty() && anyOn() && var0 != null && var0.entityRenderStates != null) {
            for (EntityRenderState var4 : var0.entityRenderStates) {
               Integer var5 = tagged.get(var4);
               if (var5 != null) {
                  var4.outlineColor = var5;
                  var1 = true;
               }
            }
         }

         tagged.clear();
      }

      taggedThisFrame = var1;
      if (var1) {
         var0.haveGlowingEntities = true;
      }
   }

   public static void captureMask() {
      if (taggedThisFrame && anyOn()) {
         Minecraft var0 = Minecraft.getInstance();
         if (var0 != null && var0.levelRenderer != null) {
            RenderTarget var1 = var0.levelRenderer.entityOutlineTarget();
            if (var1 != null && var1.width > 0 && var1.height > 0) {
               try {
                  try (RawGlStateCapture var2 = RawGlStateCapture.capture()) {
                     if (ensure(mask, var1.width, var1.height, false)) {
                        if (!RawFramebufferUtil.bindDirect(var1)) {
                           return;
                        }

                        GlStateManager._disableScissorTest();
                        GL30.glBindFramebuffer(36009, mask.fbo);
                        GL30.glBlitFramebuffer(0, 0, var1.width, var1.height, 0, 0, mask.w, mask.h, 16384, 9728);
                        maskFrame = frame;
                        return;
                     }
                  }
               } catch (Throwable var7) {
               }
            }
         }
      }
   }

   public static void registerOutlinePasses(List<?> var0) {
      if (var0 != null) {
         for (Object var2 : var0) {
            if (var2 != null) {
               outlinePasses.add(var2);
            }
         }
      }
   }

   public static boolean onOutlinePass(Object var0) {
      if (taggedThisFrame && anyOn() && outlinePasses.contains(var0)) {
         if (compositeFrame != frame) {
            captureMask();
            if (maskFrame == frame) {
               processCorpse();
               if (espOn()) {
                  drawComposite();
               }
            }

            compositeFrame = frame;
         }

         return true;
      } else {
         return false;
      }
   }

   public static boolean onDoEntityOutline() {
      if (taggedThisFrame && anyOn()) {
         if (compositeFrame != frame && maskFrame == frame) {
            processCorpse();
            if (espOn()) {
               drawComposite();
            }

            compositeFrame = frame;
         }

         return true;
      } else {
         return false;
      }
   }

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private static void drawComposite() {
      if (ensureInit()) {
         RenderTarget var1 = Minecraft.getInstance().getMainRenderTarget();
         if (var1 != null && var1.width > 0 && var1.height > 0 && mask.fbo != 0) {
            tick();

            try (RawGlStateCapture var2 = RawGlStateCapture.capture()) {
               int[] var3 = new int[3];

               for (int var4 = 0; var4 < 3; var4++) {
                  GlStateManager._activeTexture(33984 + var4);
                  var3[var4] = GL11.glGetInteger(35097);
               }

               boolean var11 = false /* VF: Semaphore variable */;

               try {
                  var11 = true;
                  draw(var1);
                  var11 = false;
               } finally {
                  if (var11) {
                     for (int var6 = 0; var6 < 3; var6++) {
                        GL33.glBindSampler(var6, var3[var6]);
                     }

                     GlStateManager._activeTexture(33984);
                  }
               }

               for (int var16 = 0; var16 < 3; var16++) {
                  GL33.glBindSampler(var16, var3[var16]);
               }

               GlStateManager._activeTexture(33984);
            } catch (Throwable var15) {
            }
         }
      }
   }

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private static void processCorpse() {
      if (pendingId != Integer.MIN_VALUE) {
         int var0 = pendingId;
         if (System.nanoTime() - pendingAt > 1500000000L) {
            pendingId = Integer.MIN_VALUE;
            comboId = Integer.MIN_VALUE;
         } else {
            Minecraft var1 = Minecraft.getInstance();
            Entity var2 = var1.level == null ? null : var1.level.getEntity(var0);
            RenderTarget var3 = var1.getMainRenderTarget();
            if (var2 != null && var3 != null && mask.fbo != 0) {
               try (RawGlStateCapture var4 = RawGlStateCapture.capture()) {
                  if (capShader == null) {
                     capShader = new Shader("esp", "corpse_cap");
                  }

                  if (ensureInit()) {
                     Matrix4f var5 = new Matrix4f();
                     if (SkyShaderRenderer.levelViewProjection(var5)) {
                        Vec3 var6 = ClarityRenderUtils.getCameraPos();
                        float var7 = var1.getDeltaTracker().getGameTimeDeltaPartialTick(false);
                        Vec3 var8 = var2.getPosition(var7);
                        AABB var9 = var2.getBoundingBox().move(var8.x - var2.getX(), var8.y - var2.getY(), var8.z - var2.getZ());
                        double var10 = (var9.minX + var9.maxX) * 0.5;
                        double var12 = (var9.minY + var9.maxY) * 0.5;
                        double var14 = (var9.minZ + var9.maxZ) * 0.5;
                        double var16 = Math.max(var9.getXsize(), var9.getYsize()) * 0.65 + 0.15;
                        double var18 = 9.0;
                        double var20 = 9.0;
                        double var22 = -9.0;
                        double var24 = -9.0;
                        Vector4f var26 = new Vector4f();

                        for (int var27 = 0; var27 < 8; var27++) {
                           var26.set(
                              (float)(var10 + ((var27 & 1) == 0 ? -var16 : var16) - var6.x),
                              (float)(var12 + ((var27 & 2) == 0 ? -var16 : var16) - var6.y),
                              (float)(var14 + ((var27 & 4) == 0 ? -var16 : var16) - var6.z),
                              1.0F
                           );
                           var5.transform(var26);
                           if (var26.w <= 0.05F) {
                              pendingId = Integer.MIN_VALUE;
                              comboId = Integer.MIN_VALUE;
                              return;
                           }

                           var18 = Math.min(var18, (double)(var26.x / var26.w));
                           var22 = Math.max(var22, (double)(var26.x / var26.w));
                           var20 = Math.min(var20, (double)(var26.y / var26.w));
                           var24 = Math.max(var24, (double)(var26.y / var26.w));
                        }

                        var18 = Math.max(-1.0, var18);
                        var20 = Math.max(-1.0, var20);
                        var22 = Math.min(1.0, var22);
                        var24 = Math.min(1.0, var24);
                        if (!(var22 - var18 < 0.005) && !(var24 - var20 < 0.005)) {
                           double var82 = (var22 - var18) * 0.5 * var3.width;
                           double var29 = (var24 - var20) * 0.5 * var3.height;
                           double var31 = Math.min(1.0, 512.0 / Math.max(var82, var29));
                           int var33 = Math.max(8, (int)Math.round(var82 * var31));
                           int var34 = Math.max(8, (int)Math.round(var29 * var31));
                           CorpseFx$Slot var35 = CorpseFx.acquire(var33, var34);
                           int[] var36 = new int[2];

                           for (int var37 = 0; var37 < 2; var37++) {
                              GlStateManager._activeTexture(33984 + var37);
                              var36[var37] = GL11.glGetInteger(35097);
                           }

                           boolean var72 = false /* VF: Semaphore variable */;

                           try {
                              var72 = true;
                              GlStateManager._disableBlend();
                              GlStateManager._disableDepthTest();
                              GlStateManager._disableScissorTest();
                              GlStateManager._disableCull();
                              GL30.glBindFramebuffer(36160, CorpseFx.fbo(var35));
                              GL11.glDrawBuffer(36064);
                              GlStateManager._viewport(0, 0, var33, var34);
                              bind(0, mask.tex);
                              bind(1, RawFramebufferUtil.getColorTextureId(var3));
                              capShader.bind();
                              capShader.setUniform1i("Mask", 0);
                              capShader.setUniform1i("Scene", 1);
                              capShader.setUniform4f(
                                 "uRect", (float)(var18 * 0.5 + 0.5), (float)(var20 * 0.5 + 0.5), (float)(var22 * 0.5 + 0.5), (float)(var24 * 0.5 + 0.5)
                              );
                              int var83 = comboTagColor;
                              capShader.setUniform3f("uTag", (var83 >> 16 & 0xFF) / 255.0F, (var83 >> 8 & 0xFF) / 255.0F, (var83 & 0xFF) / 255.0F);
                              ShaderHelper.drawFullScreenQuad();
                              capShader.unbind();
                              var72 = false;
                           } finally {
                              if (var72) {
                                 for (int var39 = 0; var39 < 2; var39++) {
                                    GL33.glBindSampler(var39, var36[var39]);
                                 }

                                 GlStateManager._activeTexture(33984);
                              }
                           }

                           for (int var84 = 0; var84 < 2; var84++) {
                              GL33.glBindSampler(var84, var36[var84]);
                           }

                           GlStateManager._activeTexture(33984);
                           float[] var85 = new float[3];
                           float[] var38 = new float[3];
                           float[] var86 = new float[3];
                           SkyShaderRenderer.cameraAxes(var85, var38, var86);
                           double var40 = var10 - var6.x;
                           double var42 = var12 - var6.y;
                           double var44 = var14 - var6.z;
                           var26.set((float)var40, (float)var42, (float)var44, 1.0F);
                           var5.transform(var26);
                           double var46 = var26.x / var26.w;
                           double var48 = var26.y / var26.w;
                           var26.set((float)(var40 + var85[0]), (float)(var42 + var85[1]), (float)(var44 + var85[2]), 1.0F);
                           var5.transform(var26);
                           double var50 = var26.x / var26.w - var46;
                           var26.set((float)(var40 + var38[0]), (float)(var42 + var38[1]), (float)(var44 + var38[2]), 1.0F);
                           var5.transform(var26);
                           double var52 = var26.y / var26.w - var48;
                           if (!(Math.abs(var50) < 1.0E-5) && !(Math.abs(var52) < 1.0E-5)) {
                              double var54 = (var22 - var18) / var50;
                              double var56 = (var24 - var20) / var52;
                              double var58 = ((var18 + var22) * 0.5 - var46) / var50;
                              double var60 = ((var20 + var24) * 0.5 - var48) / var52;
                              CorpseFx.addAnchored(var35, new double[]{var10, var12, var14}, var58, var60, var54, var56, var9.minY, pendingStyle);
                              hidden.put(var0, System.nanoTime());
                           }
                        } else {
                           pendingId = Integer.MIN_VALUE;
                           comboId = Integer.MIN_VALUE;
                        }
                     }
                  }
               } catch (Throwable var76) {
               } finally {
                  pendingId = Integer.MIN_VALUE;
                  comboId = Integer.MIN_VALUE;
               }
            } else {
               pendingId = Integer.MIN_VALUE;
               comboId = Integer.MIN_VALUE;
            }
         }
      }
   }

   private static double[] unproject(Matrix4f var0, double var1, double var3, float var5, Vec3 var6) {
      Vector4f var7 = new Vector4f((float)var1, (float)var3, var5, 1.0F);
      var0.transform(var7);
      return new double[]{var7.x / var7.w + var6.x, var7.y / var7.w + var6.y, var7.z / var7.w + var6.z};
   }

   private static boolean draw(RenderTarget var0) {
      int var1 = var0.width;
      int var2 = var0.height;
      float var3 = var2 / 1080.0F;
      boolean var4 = ShaderESP.a();
      String var5 = var4 ? ShaderESP.b() : "Glow";
      boolean var6 = "Blur".equals(var5);
      GlStateManager._disableBlend();
      GlStateManager._disableDepthTest();
      GlStateManager._disableScissorTest();
      GlStateManager._disableCull();
      float var7 = var4 ? ShaderESP.e() : ItemESP.c();
      float var8 = var6 ? Math.min(var7, 8.0F) : var7;
      float var9 = Math.max(0.5F, var8 * var3 / 1.6F);
      int var10 = var9 <= 6.0F ? 2 : 4;
      ShaderEspRenderer$Target var11 = var10 == 2 ? g2a : g4a;
      ShaderEspRenderer$Target var12 = var10 == 2 ? g2b : g4b;
      if (ensure(var11, var1 / var10, var2 / var10, true) && ensure(var12, var1 / var10, var2 / var10, true)) {
         bind(0, mask.tex);
         target(var11);
         downShader.bind();
         downShader.setUniform1i("Mask", 0);
         downShader.setUniform3f("uSkip", 0.99607843F, 0.0F, 0.99607843F);
         downShader.setUniform2f("srcTexel", 1.0F / mask.w, 1.0F / mask.h);
         downShader.setUniform1f("spread", var10 == 2 ? 0.5F : 1.0F);
         ShaderHelper.drawFullScreenQuad();
         downShader.unbind();
         blur(var11, var12, var9 / var10);
         ShaderEspRenderer$Target var13 = null;
         if (var6) {
            float var14 = ShaderESP.i() * var3;
            int var15 = var14 <= 8.0F ? 2 : 4;
            var13 = var15 == 2 ? s2a : s4a;
            ShaderEspRenderer$Target var16 = var15 == 2 ? s2b : s4b;
            if (!ensure(var13, var1 / var15, var2 / var15, true) || !ensure(var16, var1 / var15, var2 / var15, true)) {
               return false;
            }

            if (!RawFramebufferUtil.bindDirect(var0)) {
               return false;
            }

            GL30.glBindFramebuffer(36009, var13.fbo);
            GL30.glBlitFramebuffer(0, 0, var1, var2, 0, 0, var13.w, var13.h, 16384, 9729);
            if (var14 / var15 > 0.3F) {
               blur(var13, var16, var14 / var15);
            }
         }

         if (!RawFramebufferUtil.bindDirect(var0)) {
            return false;
         } else {
            GlStateManager._enableBlend();
            GlStateManager._blendFuncSeparate(1, 771, 1, 771);
            GL14.glBlendEquation(32774);
            bind(0, mask.tex);
            bind(2, var11.tex);
            if (var13 != null) {
               bind(1, var13.tex);
            }
            Shader var17 = switch (var5) {
               case "Blur" -> blurModeShader;
               case "Galaxy" -> galaxyShader;
               case "Prism" -> prismShader;
               case "Neon" -> neonShader;
               case "Scan" -> scanShader;
               default -> glowShader;
            };
            float var18 = (float)(animTime % 3600.0);
            var17.bind();
            var17.setUniform1i("Mask", 0);
            var17.setUniform1i("Scene", 1);
            var17.setUniform1i("Glow", 2);
            var17.setUniform2f("texel", 1.0F / var1, 1.0F / var2);
            var17.setUniform1f("pxScale", var3);
            var17.setUniform1f("time", var18);
            var17.setUniform1i("chroma", var4 && ShaderESP.d() ? 1 : 0);
            var17.setUniform1f("outline", var4 && !ShaderESP.h() ? 0.0F : 1.0F);
            var17.setUniform1f("intensity", var4 ? ShaderESP.f() : 1.0F);
            var17.setUniform1f("fill", var4 ? ShaderESP.g() : 0.3F);
            var17.setUniform3f("uSkip", 0.99607843F, 0.0F, 0.99607843F);
            var17.setUniform1f("tintAmount", ShaderESP.j());
            var17.setUniform1f("aspect", (float)var1 / var2);
            if (var17 == prismShader) {
               float[][] var20 = SkyShaders.j();
               var17.setUniform3f("uAccent", var20[0][0], var20[0][1], var20[0][2]);
               var17.setUniform3f("uAccent2", var20[1][0], var20[1][1], var20[1][2]);
            }

            ShaderHelper.drawFullScreenQuad();
            var17.unbind();
            return true;
         }
      } else {
         return false;
      }
   }

   private static void blur(ShaderEspRenderer$Target var0, ShaderEspRenderer$Target var1, float var2) {
      var2 = Math.min(var2, 16.0F);
      blurShader.bind();
      blurShader.setUniform1i("Source", 2);
      blurShader.setUniform1f("sigma", var2);
      target(var1);
      bind(2, var0.tex);
      blurShader.setUniform2f("direction", 1.0F / var0.w, 0.0F);
      ShaderHelper.drawFullScreenQuad();
      target(var0);
      bind(2, var1.tex);
      blurShader.setUniform2f("direction", 0.0F, 1.0F / var1.h);
      ShaderHelper.drawFullScreenQuad();
      blurShader.unbind();
   }

   private static void tick() {
      long var0 = System.nanoTime();
      double var2 = lastNanos == 0L ? 0.0 : Math.min(0.1, (var0 - lastNanos) / 1.0E9);
      lastNanos = var0;
      animTime = animTime + var2 * (ShaderESP.a() ? ShaderESP.k() : 1.0F);
   }

   private static boolean ensureInit() {
      if (initDone) {
         return true;
      } else if (initFailed) {
         return false;
      } else {
         try {
            downShader = new Shader("esp", "esp_down");
            blurShader = new Shader("hand", "fx_blur");
            glowShader = new Shader("esp", "esp_glow");
            blurModeShader = new Shader("esp", "esp_blur");
            galaxyShader = new Shader("esp", "esp_galaxy");
            prismShader = new Shader("esp", "esp_prism");
            neonShader = new Shader("esp", "esp_neon");
            scanShader = new Shader("esp", "esp_scan");
            samplerLinear = GL33.glGenSamplers();
            GL33.glSamplerParameteri(samplerLinear, 10241, 9729);
            GL33.glSamplerParameteri(samplerLinear, 10240, 9729);
            GL33.glSamplerParameteri(samplerLinear, 10242, 33071);
            GL33.glSamplerParameteri(samplerLinear, 10243, 33071);
            initDone = true;
         } catch (Exception var0) {
            initFailed = true;
         }

         return initDone;
      }
   }

   private static void target(ShaderEspRenderer$Target var0) {
      GL30.glBindFramebuffer(36160, var0.fbo);
      GL11.glDrawBuffer(36064);
      GlStateManager._viewport(0, 0, var0.w, var0.h);
   }

   private static void bind(int var0, int var1) {
      GlStateManager._activeTexture(33984 + var0);
      GlStateManager._bindTexture(var1);
      GL33.glBindSampler(var0, samplerLinear);
      GlStateManager._activeTexture(33984);
   }

   private static boolean ensure(ShaderEspRenderer$Target var0, int var1, int var2, boolean var3) {
      var1 = Math.max(1, var1);
      var2 = Math.max(1, var2);
      if (var0.fbo != 0 && var0.w == var1 && var0.h == var2) {
         return true;
      } else {
         if (var0.tex == 0) {
            var0.tex = GL11.glGenTextures();
         }

         GlStateManager._activeTexture(33984);
         int var4 = GL11.glGetInteger(32873);
         GlStateManager._bindTexture(var0.tex);
         GL11.glTexParameteri(3553, 10241, 9729);
         GL11.glTexParameteri(3553, 10240, 9729);
         GL11.glTexParameteri(3553, 10242, 33071);
         GL11.glTexParameteri(3553, 10243, 33071);
         GL11.glTexParameteri(3553, 33085, 0);
         int var5 = GL11.glGetInteger(35055);
         GL15.glBindBuffer(35052, 0);
         if (var3) {
            GL11.glTexImage2D(3553, 0, 34842, var1, var2, 0, 6408, 5126, (FloatBuffer)null);
         } else {
            GL11.glTexImage2D(3553, 0, 32856, var1, var2, 0, 6408, 5121, (ByteBuffer)null);
         }

         GL15.glBindBuffer(35052, var5);
         GlStateManager._bindTexture(var4);
         if (var0.fbo == 0) {
            var0.fbo = GL30.glGenFramebuffers();
         }

         int var6 = GL11.glGetInteger(36006);
         GL30.glBindFramebuffer(36160, var0.fbo);
         GL30.glFramebufferTexture2D(36160, 36064, 3553, var0.tex, 0);
         boolean var7 = GL30.glCheckFramebufferStatus(36160) == 36053;
         GL30.glBindFramebuffer(36160, var6);
         var0.w = var7 ? var1 : 0;
         var0.h = var7 ? var2 : 0;
         if (!var7) {
         }

         return var7;
      }
   }

   static {
      Hooks.act1("ShaderEsp.tagState", var0 -> {
         Object[] var1 = (Object[])var0;
         tagState((Entity)var1[0], (EntityRenderState)var1[1]);
      });
      Hooks.act1("ShaderEsp.afterExtract", var0 -> afterExtract((LevelRenderState)var0));
      Hooks.act0("ShaderEsp.captureMask", ShaderEspRenderer::captureMask);
      Hooks.bool0("ShaderEsp.onDoEntityOutline", ShaderEspRenderer::onDoEntityOutline);
      Hooks.act1("ShaderEsp.registerOutlinePasses", var0 -> registerOutlinePasses((List<?>)var0));
      Hooks.bool1("ShaderEsp.onOutlinePass", ShaderEspRenderer::onOutlinePass);
      Hooks.bool1("ShaderEsp.isHidden", var0 -> isHidden(((Number)var0).intValue()));
   }
}
