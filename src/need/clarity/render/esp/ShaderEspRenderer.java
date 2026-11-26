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
   private static final ShaderEspRenderer$Target entityMaskTarget = new ShaderEspRenderer$Target();
   private static final ShaderEspRenderer$Target glowDownsample2Target = new ShaderEspRenderer$Target();
   private static final ShaderEspRenderer$Target glowDownsample2ScratchTarget = new ShaderEspRenderer$Target();
   private static final ShaderEspRenderer$Target glowDownsample4Target = new ShaderEspRenderer$Target();
   private static final ShaderEspRenderer$Target glowDownsample4ScratchTarget = new ShaderEspRenderer$Target();
   private static final ShaderEspRenderer$Target sceneDownsample2Target = new ShaderEspRenderer$Target();
   private static final ShaderEspRenderer$Target sceneDownsample2ScratchTarget = new ShaderEspRenderer$Target();
   private static final ShaderEspRenderer$Target sceneDownsample4Target = new ShaderEspRenderer$Target();
   private static final ShaderEspRenderer$Target sceneDownsample4ScratchTarget = new ShaderEspRenderer$Target();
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

   public static void setComboTarget(int targetId) {
      if (pendingId == Integer.MIN_VALUE) {
         comboId = targetId;
      }
   }

   public static void requestCorpse(int targetId, int style) {
      pendingId = targetId;
      pendingStyle = style;
      pendingAt = System.nanoTime();
      comboId = targetId;
   }

   public static boolean isHidden(int entityId) {
      Long hiddenAtNanos = hidden.get(entityId);
      if (hiddenAtNanos == null) {
         return false;
      } else if (System.nanoTime() - hiddenAtNanos > 4000000000L) {
         hidden.remove(entityId);
         return false;
      } else {
         return true;
      }
   }

   private static boolean espOn() {
      return ShaderESP.isActive() || ItemESP.usesShaderGlow();
   }

   private static boolean anyOn() {
      return espOn() || comboId != Integer.MIN_VALUE;
   }

   public static void tagState(Entity entity, EntityRenderState renderState) {
      int outlineColor = -1;
      if (entity instanceof Player player && ShaderESP.isActive() && ShaderESP.shouldRenderPlayer(player)) {
         outlineColor = ShaderESP.getPlayerRgb(player) & 16777215;
      } else if (entity instanceof ItemEntity && ItemESP.usesShaderGlow() && ItemESP.isEntityWithinMaxDistance(entity)) {
         outlineColor = ItemESP.getGlowColorRgb() & 16777215;
      }

      boolean isComboTarget = entity != null && entity.getId() == comboId;
      if (outlineColor >= 0 || isComboTarget) {
         if (outlineColor < 0) {
            outlineColor = 16646398;
         } else {
            int red = outlineColor >> 16 & 0xFF;
            int green = outlineColor >> 8 & 0xFF;
            int blue = outlineColor & 0xFF;
            if (Math.max(red, Math.max(green, blue)) < 8) {
               outlineColor = 526344;
            }

            if (outlineColor == 0) {
               outlineColor ^= 65793;
            }

            if (outlineColor == 16646398) {
               outlineColor ^= 131072;
            }
         }

         if (isComboTarget) {
            comboTagColor = outlineColor;
         }

         renderState.outlineColor = outlineColor;
         synchronized (tagged) {
            tagged.put(renderState, outlineColor);
         }
      }
   }

   public static void afterExtract(LevelRenderState renderState) {
      frame++;
      boolean hasTaggedEntities = false;
      synchronized (tagged) {
         if (!tagged.isEmpty() && anyOn() && renderState != null && renderState.entityRenderStates != null) {
            for (EntityRenderState entityState : renderState.entityRenderStates) {
               Integer outlineColor = tagged.get(entityState);
               if (outlineColor != null) {
                  entityState.outlineColor = outlineColor;
                  hasTaggedEntities = true;
               }
            }
         }

         tagged.clear();
      }

      taggedThisFrame = hasTaggedEntities;
      if (hasTaggedEntities) {
         renderState.haveGlowingEntities = true;
      }
   }

   public static void captureMask() {
      if (taggedThisFrame && anyOn()) {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft != null && minecraft.levelRenderer != null) {
            RenderTarget outlineTarget = minecraft.levelRenderer.entityOutlineTarget();
            if (outlineTarget != null && outlineTarget.width > 0 && outlineTarget.height > 0) {
               try {
                  try (RawGlStateCapture glStateCapture = RawGlStateCapture.capture()) {
                     if (ensure(entityMaskTarget, outlineTarget.width, outlineTarget.height, false)) {
                        if (!RawFramebufferUtil.bindDirect(outlineTarget)) {
                           return;
                        }

                        GlStateManager._disableScissorTest();
                        GL30.glBindFramebuffer(36009, entityMaskTarget.framebufferId);
                        GL30.glBlitFramebuffer(0, 0, outlineTarget.width, outlineTarget.height, 0, 0, entityMaskTarget.width, entityMaskTarget.height, 16384, 9728);
                        maskFrame = frame;
                        return;
                     }
                  }
               } catch (Throwable ignored) {
               }
            }
         }
      }
   }

   public static void registerOutlinePasses(List<?> passes) {
      if (passes != null) {
         for (Object renderPass : passes) {
            if (renderPass != null) {
               outlinePasses.add(renderPass);
            }
         }
      }
   }

   public static boolean onOutlinePass(Object renderPass) {
      if (taggedThisFrame && anyOn() && outlinePasses.contains(renderPass)) {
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
         RenderTarget mainTarget = Minecraft.getInstance().getMainRenderTarget();
         if (mainTarget != null && mainTarget.width > 0 && mainTarget.height > 0 && entityMaskTarget.framebufferId != 0) {
            tick();

            try (RawGlStateCapture glStateCapture = RawGlStateCapture.capture()) {
               int[] samplerBindings = new int[3];

               for (int samplerIndex = 0; samplerIndex < 3; samplerIndex++) {
                  GlStateManager._activeTexture(33984 + samplerIndex);
                  samplerBindings[samplerIndex] = GL11.glGetInteger(35097);
               }

               boolean restoreSamplerBindingsOnExit = false /* VF: Semaphore variable */;

               try {
                  restoreSamplerBindingsOnExit = true;
                  draw(mainTarget);
                  restoreSamplerBindingsOnExit = false;
               } finally {
                  if (restoreSamplerBindingsOnExit) {
                     for (int restoredSamplerIndex = 0; restoredSamplerIndex < 3; restoredSamplerIndex++) {
                        GL33.glBindSampler(restoredSamplerIndex, samplerBindings[restoredSamplerIndex]);
                     }

                     GlStateManager._activeTexture(33984);
                  }
               }

               for (int samplerIndex = 0; samplerIndex < 3; samplerIndex++) {
                  GL33.glBindSampler(samplerIndex, samplerBindings[samplerIndex]);
               }

               GlStateManager._activeTexture(33984);
            } catch (Throwable ignored) {
            }
         }
      }
   }

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private static void processCorpse() {
      if (pendingId != Integer.MIN_VALUE) {
         int entityId = pendingId;
         if (System.nanoTime() - pendingAt > 1500000000L) {
            pendingId = Integer.MIN_VALUE;
            comboId = Integer.MIN_VALUE;
         } else {
            Minecraft minecraft = Minecraft.getInstance();
            Entity entity = minecraft.level == null ? null : minecraft.level.getEntity(entityId);
            RenderTarget mainTarget = minecraft.getMainRenderTarget();
            if (entity != null && mainTarget != null && entityMaskTarget.framebufferId != 0) {
               try (RawGlStateCapture glStateCapture = RawGlStateCapture.capture()) {
                  if (capShader == null) {
                     capShader = new Shader("esp", "corpse_cap");
                  }

                  if (ensureInit()) {
                     Matrix4f viewProjection = new Matrix4f();
                     if (SkyShaderRenderer.levelViewProjection(viewProjection)) {
                        Vec3 cameraPosition = ClarityRenderUtils.getCameraPos();
                        float partialTick = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false);
                        Vec3 interpolatedPosition = entity.getPosition(partialTick);
                        AABB entityBounds = entity.getBoundingBox().move(interpolatedPosition.x - entity.getX(), interpolatedPosition.y - entity.getY(), interpolatedPosition.z - entity.getZ());
                        double centerX = (entityBounds.minX + entityBounds.maxX) * 0.5;
                        double centerY = (entityBounds.minY + entityBounds.maxY) * 0.5;
                        double centerZ = (entityBounds.minZ + entityBounds.maxZ) * 0.5;
                        double boundsRadius = Math.max(entityBounds.getXsize(), entityBounds.getYsize()) * 0.65 + 0.15;
                        double minScreenX = 9.0;
                        double minScreenY = 9.0;
                        double maxScreenX = -9.0;
                        double maxScreenY = -9.0;
                        Vector4f clipPosition = new Vector4f();

                        for (int cornerIndex = 0; cornerIndex < 8; cornerIndex++) {
                           clipPosition.set(
                              (float)(centerX + ((cornerIndex & 1) == 0 ? -boundsRadius : boundsRadius) - cameraPosition.x),
                              (float)(centerY + ((cornerIndex & 2) == 0 ? -boundsRadius : boundsRadius) - cameraPosition.y),
                              (float)(centerZ + ((cornerIndex & 4) == 0 ? -boundsRadius : boundsRadius) - cameraPosition.z),
                              1.0F
                           );
                           viewProjection.transform(clipPosition);
                           if (clipPosition.w <= 0.05F) {
                              pendingId = Integer.MIN_VALUE;
                              comboId = Integer.MIN_VALUE;
                              return;
                           }

                           minScreenX = Math.min(minScreenX, (double)(clipPosition.x / clipPosition.w));
                           maxScreenX = Math.max(maxScreenX, (double)(clipPosition.x / clipPosition.w));
                           minScreenY = Math.min(minScreenY, (double)(clipPosition.y / clipPosition.w));
                           maxScreenY = Math.max(maxScreenY, (double)(clipPosition.y / clipPosition.w));
                        }

                        minScreenX = Math.max(-1.0, minScreenX);
                        minScreenY = Math.max(-1.0, minScreenY);
                        maxScreenX = Math.min(1.0, maxScreenX);
                        maxScreenY = Math.min(1.0, maxScreenY);
                        if (!(maxScreenX - minScreenX < 0.005) && !(maxScreenY - minScreenY < 0.005)) {
                           double capturePixelWidth = (maxScreenX - minScreenX) * 0.5 * mainTarget.width;
                           double capturePixelHeight = (maxScreenY - minScreenY) * 0.5 * mainTarget.height;
                           double captureScale = Math.min(1.0, 512.0 / Math.max(capturePixelWidth, capturePixelHeight));
                           int captureWidth = Math.max(8, (int)Math.round(capturePixelWidth * captureScale));
                           int captureHeight = Math.max(8, (int)Math.round(capturePixelHeight * captureScale));
                           CorpseFx$Slot corpseSlot = CorpseFx.acquire(captureWidth, captureHeight);
                           int[] samplerBindings = new int[2];

                           for (int samplerIndex = 0; samplerIndex < 2; samplerIndex++) {
                              GlStateManager._activeTexture(33984 + samplerIndex);
                              samplerBindings[samplerIndex] = GL11.glGetInteger(35097);
                           }

                           boolean restoreSamplerBindingsOnExit = false /* VF: Semaphore variable */;

                           try {
                              restoreSamplerBindingsOnExit = true;
                              GlStateManager._disableBlend();
                              GlStateManager._disableDepthTest();
                              GlStateManager._disableScissorTest();
                              GlStateManager._disableCull();
                              GL30.glBindFramebuffer(36160, CorpseFx.fbo(corpseSlot));
                              GL11.glDrawBuffer(36064);
                              GlStateManager._viewport(0, 0, captureWidth, captureHeight);
                              bind(0, entityMaskTarget.textureId);
                              bind(1, RawFramebufferUtil.getColorTextureId(mainTarget));
                              capShader.bind();
                              capShader.setUniform1i("Mask", 0);
                              capShader.setUniform1i("Scene", 1);
                              capShader.setUniform4f(
                                 "uRect", (float)(minScreenX * 0.5 + 0.5), (float)(minScreenY * 0.5 + 0.5), (float)(maxScreenX * 0.5 + 0.5), (float)(maxScreenY * 0.5 + 0.5)
                              );
                              int tagColor = comboTagColor;
                              capShader.setUniform3f("uTag", (tagColor >> 16 & 0xFF) / 255.0F, (tagColor >> 8 & 0xFF) / 255.0F, (tagColor & 0xFF) / 255.0F);
                              ShaderHelper.drawFullScreenQuad();
                              capShader.unbind();
                              restoreSamplerBindingsOnExit = false;
                           } finally {
                              if (restoreSamplerBindingsOnExit) {
                                 for (int restoredSamplerIndex = 0; restoredSamplerIndex < 2; restoredSamplerIndex++) {
                                    GL33.glBindSampler(restoredSamplerIndex, samplerBindings[restoredSamplerIndex]);
                                 }

                                 GlStateManager._activeTexture(33984);
                              }
                           }

                           for (int samplerIndex = 0; samplerIndex < 2; samplerIndex++) {
                              GL33.glBindSampler(samplerIndex, samplerBindings[samplerIndex]);
                           }

                           GlStateManager._activeTexture(33984);
                           float[] cameraRightAxis = new float[3];
                           float[] cameraUpAxis = new float[3];
                           float[] cameraForwardAxis = new float[3];
                           SkyShaderRenderer.cameraAxes(cameraRightAxis, cameraUpAxis, cameraForwardAxis);
                           double relativeCenterX = centerX - cameraPosition.x;
                           double relativeCenterY = centerY - cameraPosition.y;
                           double relativeCenterZ = centerZ - cameraPosition.z;
                           clipPosition.set((float)relativeCenterX, (float)relativeCenterY, (float)relativeCenterZ, 1.0F);
                           viewProjection.transform(clipPosition);
                           double clipCenterX = clipPosition.x / clipPosition.w;
                           double clipCenterY = clipPosition.y / clipPosition.w;
                           clipPosition.set((float)(relativeCenterX + cameraRightAxis[0]), (float)(relativeCenterY + cameraRightAxis[1]), (float)(relativeCenterZ + cameraRightAxis[2]), 1.0F);
                           viewProjection.transform(clipPosition);
                           double clipRightDelta = clipPosition.x / clipPosition.w - clipCenterX;
                           clipPosition.set((float)(relativeCenterX + cameraUpAxis[0]), (float)(relativeCenterY + cameraUpAxis[1]), (float)(relativeCenterZ + cameraUpAxis[2]), 1.0F);
                           viewProjection.transform(clipPosition);
                           double clipUpDelta = clipPosition.y / clipPosition.w - clipCenterY;
                           if (!(Math.abs(clipRightDelta) < 1.0E-5) && !(Math.abs(clipUpDelta) < 1.0E-5)) {
                              double screenWidthPerUnit = (maxScreenX - minScreenX) / clipRightDelta;
                              double screenHeightPerUnit = (maxScreenY - minScreenY) / clipUpDelta;
                              double horizontalOffset = ((minScreenX + maxScreenX) * 0.5 - clipCenterX) / clipRightDelta;
                              double verticalOffset = ((minScreenY + maxScreenY) * 0.5 - clipCenterY) / clipUpDelta;
                              CorpseFx.addAnchored(corpseSlot, new double[]{centerX, centerY, centerZ}, horizontalOffset, verticalOffset, screenWidthPerUnit, screenHeightPerUnit, entityBounds.minY, pendingStyle);
                              hidden.put(entityId, System.nanoTime());
                           }
                        } else {
                           pendingId = Integer.MIN_VALUE;
                           comboId = Integer.MIN_VALUE;
                        }
                     }
                  }
               } catch (Throwable ignored) {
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

   private static double[] unproject(Matrix4f viewProjection, double screenX, double screenY, float depth, Vec3 cameraPosition) {
      Vector4f clipPosition = new Vector4f((float)screenX, (float)screenY, depth, 1.0F);
      viewProjection.transform(clipPosition);
      return new double[]{clipPosition.x / clipPosition.w + cameraPosition.x, clipPosition.y / clipPosition.w + cameraPosition.y, clipPosition.z / clipPosition.w + cameraPosition.z};
   }

   private static boolean draw(RenderTarget mainTarget) {
      int width = mainTarget.width;
      int height = mainTarget.height;
      float pixelScale = height / 1080.0F;
      boolean useShaderEsp = ShaderESP.isActive();
      String mode = useShaderEsp ? ShaderESP.getMode() : "Glow";
      boolean blurMode = "Blur".equals(mode);
      GlStateManager._disableBlend();
      GlStateManager._disableDepthTest();
      GlStateManager._disableScissorTest();
      GlStateManager._disableCull();
      float configuredStrength = useShaderEsp ? ShaderESP.getGlowRadius() : ItemESP.getGlowRadius();
      float effectStrength = blurMode ? Math.min(configuredStrength, 8.0F) : configuredStrength;
      float blurRadius = Math.max(0.5F, effectStrength * pixelScale / 1.6F);
      int downsampleFactor = blurRadius <= 6.0F ? 2 : 4;
      ShaderEspRenderer$Target glowTarget = downsampleFactor == 2 ? glowDownsample2Target : glowDownsample4Target;
      ShaderEspRenderer$Target glowScratchTarget = downsampleFactor == 2 ? glowDownsample2ScratchTarget : glowDownsample4ScratchTarget;
      if (ensure(glowTarget, width / downsampleFactor, height / downsampleFactor, true) && ensure(glowScratchTarget, width / downsampleFactor, height / downsampleFactor, true)) {
         bind(0, entityMaskTarget.textureId);
         target(glowTarget);
         downShader.bind();
         downShader.setUniform1i("Mask", 0);
         downShader.setUniform3f("uSkip", 0.99607843F, 0.0F, 0.99607843F);
         downShader.setUniform2f("srcTexel", 1.0F / entityMaskTarget.width, 1.0F / entityMaskTarget.height);
         downShader.setUniform1f("spread", downsampleFactor == 2 ? 0.5F : 1.0F);
         ShaderHelper.drawFullScreenQuad();
         downShader.unbind();
         blur(glowTarget, glowScratchTarget, blurRadius / downsampleFactor);
         ShaderEspRenderer$Target blurredSceneTarget = null;
         if (blurMode) {
            float sceneBlurStrength = ShaderESP.getBlurAmount() * pixelScale;
            int sceneDownsampleFactor = sceneBlurStrength <= 8.0F ? 2 : 4;
            blurredSceneTarget = sceneDownsampleFactor == 2 ? sceneDownsample2Target : sceneDownsample4Target;
            ShaderEspRenderer$Target sceneScratchTarget = sceneDownsampleFactor == 2 ? sceneDownsample2ScratchTarget : sceneDownsample4ScratchTarget;
            if (!ensure(blurredSceneTarget, width / sceneDownsampleFactor, height / sceneDownsampleFactor, true) || !ensure(sceneScratchTarget, width / sceneDownsampleFactor, height / sceneDownsampleFactor, true)) {
               return false;
            }

            if (!RawFramebufferUtil.bindDirect(mainTarget)) {
               return false;
            }

            GL30.glBindFramebuffer(36009, blurredSceneTarget.framebufferId);
            GL30.glBlitFramebuffer(0, 0, width, height, 0, 0, blurredSceneTarget.width, blurredSceneTarget.height, 16384, 9729);
            if (sceneBlurStrength / sceneDownsampleFactor > 0.3F) {
               blur(blurredSceneTarget, sceneScratchTarget, sceneBlurStrength / sceneDownsampleFactor);
            }
         }

         if (!RawFramebufferUtil.bindDirect(mainTarget)) {
            return false;
         } else {
            GlStateManager._enableBlend();
            GlStateManager._blendFuncSeparate(1, 771, 1, 771);
            GL14.glBlendEquation(32774);
            bind(0, entityMaskTarget.textureId);
            bind(2, glowTarget.textureId);
            if (blurredSceneTarget != null) {
               bind(1, blurredSceneTarget.textureId);
            }
            Shader effectShader = switch (mode) {
               case "Blur" -> blurModeShader;
               case "Galaxy" -> galaxyShader;
               case "Prism" -> prismShader;
               case "Neon" -> neonShader;
               case "Scan" -> scanShader;
               default -> glowShader;
            };
            float animationTime = (float)(animTime % 3600.0);
            effectShader.bind();
            effectShader.setUniform1i("Mask", 0);
            effectShader.setUniform1i("Scene", 1);
            effectShader.setUniform1i("Glow", 2);
            effectShader.setUniform2f("texel", 1.0F / width, 1.0F / height);
            effectShader.setUniform1f("pxScale", pixelScale);
            effectShader.setUniform1f("time", animationTime);
            effectShader.setUniform1i("chroma", useShaderEsp && ShaderESP.isChromaEnabled() ? 1 : 0);
            effectShader.setUniform1f("outline", useShaderEsp && !ShaderESP.isOutlineEnabled() ? 0.0F : 1.0F);
            effectShader.setUniform1f("intensity", useShaderEsp ? ShaderESP.getIntensity() : 1.0F);
            effectShader.setUniform1f("fill", useShaderEsp ? ShaderESP.getFillOpacity() : 0.3F);
            effectShader.setUniform3f("uSkip", 0.99607843F, 0.0F, 0.99607843F);
            effectShader.setUniform1f("tintAmount", ShaderESP.getTintAmount());
            effectShader.setUniform1f("aspect", (float)width / height);
            if (effectShader == prismShader) {
               float[][] skyAccentColors = SkyShaders.animatedThemeColors();
               effectShader.setUniform3f("uAccent", skyAccentColors[0][0], skyAccentColors[0][1], skyAccentColors[0][2]);
               effectShader.setUniform3f("uAccent2", skyAccentColors[1][0], skyAccentColors[1][1], skyAccentColors[1][2]);
            }

            ShaderHelper.drawFullScreenQuad();
            effectShader.unbind();
            return true;
         }
      } else {
         return false;
      }
   }

   private static void blur(ShaderEspRenderer$Target sourceTarget, ShaderEspRenderer$Target scratchTarget, float blurRadius) {
      blurRadius = Math.min(blurRadius, 16.0F);
      blurShader.bind();
      blurShader.setUniform1i("Source", 2);
      blurShader.setUniform1f("sigma", blurRadius);
      target(scratchTarget);
      bind(2, sourceTarget.textureId);
      blurShader.setUniform2f("direction", 1.0F / sourceTarget.width, 0.0F);
      ShaderHelper.drawFullScreenQuad();
      target(sourceTarget);
      bind(2, scratchTarget.textureId);
      blurShader.setUniform2f("direction", 0.0F, 1.0F / scratchTarget.height);
      ShaderHelper.drawFullScreenQuad();
      blurShader.unbind();
   }

   private static void tick() {
      long currentNanos = System.nanoTime();
      double deltaSeconds = lastNanos == 0L ? 0.0 : Math.min(0.1, (currentNanos - lastNanos) / 1.0E9);
      lastNanos = currentNanos;
      animTime = animTime + deltaSeconds * (ShaderESP.isActive() ? ShaderESP.getSpeed() : 1.0F);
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
         } catch (Exception ignored) {
            initFailed = true;
         }

         return initDone;
      }
   }

   private static void target(ShaderEspRenderer$Target renderTarget) {
      GL30.glBindFramebuffer(36160, renderTarget.framebufferId);
      GL11.glDrawBuffer(36064);
      GlStateManager._viewport(0, 0, renderTarget.width, renderTarget.height);
   }

   private static void bind(int textureUnit, int textureId) {
      GlStateManager._activeTexture(33984 + textureUnit);
      GlStateManager._bindTexture(textureId);
      GL33.glBindSampler(textureUnit, samplerLinear);
      GlStateManager._activeTexture(33984);
   }

   private static boolean ensure(ShaderEspRenderer$Target renderTarget, int width, int height, boolean floatingPoint) {
      width = Math.max(1, width);
      height = Math.max(1, height);
      if (renderTarget.framebufferId != 0 && renderTarget.width == width && renderTarget.height == height) {
         return true;
      } else {
         if (renderTarget.textureId == 0) {
            renderTarget.textureId = GL11.glGenTextures();
         }

         GlStateManager._activeTexture(33984);
         int previousTexture = GL11.glGetInteger(32873);
         GlStateManager._bindTexture(renderTarget.textureId);
         GL11.glTexParameteri(3553, 10241, 9729);
         GL11.glTexParameteri(3553, 10240, 9729);
         GL11.glTexParameteri(3553, 10242, 33071);
         GL11.glTexParameteri(3553, 10243, 33071);
         GL11.glTexParameteri(3553, 33085, 0);
         int previousPixelUnpackBuffer = GL11.glGetInteger(35055);
         GL15.glBindBuffer(35052, 0);
         if (floatingPoint) {
            GL11.glTexImage2D(3553, 0, 34842, width, height, 0, 6408, 5126, (FloatBuffer)null);
         } else {
            GL11.glTexImage2D(3553, 0, 32856, width, height, 0, 6408, 5121, (ByteBuffer)null);
         }

         GL15.glBindBuffer(35052, previousPixelUnpackBuffer);
         GlStateManager._bindTexture(previousTexture);
         if (renderTarget.framebufferId == 0) {
            renderTarget.framebufferId = GL30.glGenFramebuffers();
         }

         int previousFramebuffer = GL11.glGetInteger(36006);
         GL30.glBindFramebuffer(36160, renderTarget.framebufferId);
         GL30.glFramebufferTexture2D(36160, 36064, 3553, renderTarget.textureId, 0);
         boolean framebufferComplete = GL30.glCheckFramebufferStatus(36160) == 36053;
         GL30.glBindFramebuffer(36160, previousFramebuffer);
         renderTarget.width = framebufferComplete ? width : 0;
         renderTarget.height = framebufferComplete ? height : 0;
         if (!framebufferComplete) {
         }

         return framebufferComplete;
      }
   }

   static {
      Hooks.act1("ShaderEsp.tagState", hookArgument -> {
         Object[] hookArguments = (Object[])hookArgument;
         tagState((Entity)hookArguments[0], (EntityRenderState)hookArguments[1]);
      });
      Hooks.act1("ShaderEsp.afterExtract", hookArgument -> afterExtract((LevelRenderState)hookArgument));
      Hooks.act0("ShaderEsp.captureMask", ShaderEspRenderer::captureMask);
      Hooks.bool0("ShaderEsp.onDoEntityOutline", ShaderEspRenderer::onDoEntityOutline);
      Hooks.act1("ShaderEsp.registerOutlinePasses", hookArgument -> registerOutlinePasses((List<?>)hookArgument));
      Hooks.bool1("ShaderEsp.onOutlinePass", ShaderEspRenderer::onOutlinePass);
      Hooks.bool1("ShaderEsp.isHidden", hookArgument -> isHidden(((Number)hookArgument).intValue()));
   }
}
