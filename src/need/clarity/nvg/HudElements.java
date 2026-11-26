package need.clarity.nvg;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.textures.GpuTexture;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import need.clarity.api.Modules;
import need.clarity.media.MediaBridge;
import need.clarity.media.MediaBridge$Snapshot;
import need.clarity.modules.visual.KeybindEntry;
import need.clarity.modules.visual.HUD;
import need.clarity.modules.visual.ItemTags;
import need.clarity.modules.visual.KeybindList;
import need.clarity.modules.visual.MusicPlayer;
import need.clarity.modules.visual.Nametags;
import need.clarity.modules.visual.Notifications;
import need.clarity.modules.visual.NotificationEntry;
import need.clarity.modules.visual.TNTTimer;
import need.clarity.modules.visual.TargetHud;
import need.clarity.modules.visual.Tracers;
import need.clarity.modules.visual.TracerMarker;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ThemeColors;
import need.clarity.render.RawFramebufferUtil;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.ClientAsset.Texture;
import org.lwjgl.BufferUtils;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.nanovg.NanoVGGL3;
import org.lwjgl.opengl.GL11;
import org.lwjgl.system.MemoryStack;

public final class HudElements {
   private static final NVGColor SCRATCH_COLOR = NVGColor.create();
   private static final Map<String, Float> HUD_ANIMATIONS;
   private static final Map<Integer, Integer> PLAYER_HEAD_IMAGE_CACHE;
   private static float canvasWidth = 1.0F;
   private static float canvasHeight = 1.0F;
   private static final Map<String, Float> keybindAnimations;
   private static float musicPlayerAnimation = 0.0F;
   private static int musicArtImage = 0;
   private static int musicArtVersion = -1;
   private static int blurImage = 0;
   private static int blurImageWidth = 0;
   private static int blurImageHeight = 0;
   private static float targetHudAnimation = 0.0F;
   private static String cachedTargetName = "";
   private static float cachedTargetHealthRatio = 1.0F;
   private static int cachedTargetDistance;
   private static String cachedTargetGearText = "";
   private static boolean cachedTargetShowGear;
   private static boolean cachedTargetShowDistance;
   private static boolean cachedTargetShowHealth;

   private HudElements() {
   }

   public static boolean enabled() {
      HUD hud = HUD.instance;
      TargetHud targetHud = TargetHud.instance;
      Nametags nametags = Nametags.instance;
      ItemTags itemTags = ItemTags.instance;
      TNTTimer tntTimer = TNTTimer.instance;
      if (HudLayout.isEditing()) {
         return true;
      } else if (Notifications.hasActiveNotifications()) {
         return true;
      } else if (KeybindList.instance != null && KeybindList.instance.isEnabled()) {
         return true;
      } else if (MusicPlayer.instance != null && MusicPlayer.instance.isEnabled()) {
         return true;
      } else {
         return hud != null && hud.isEnabled()
            || targetHud != null && targetHud.isEnabled()
            || nametags != null && nametags.isEnabled()
            || itemTags != null && itemTags.isEnabled()
            || tntTimer != null && tntTimer.isEnabled()
            || Tracers.isArrowStyleActive();
      }
   }

   public static void draw(long nanoVgContext, float screenWidth, float screenHeight) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft != null && minecraft.player != null) {
         canvasWidth = screenWidth;
         canvasHeight = screenHeight;
         drawInfo(nanoVgContext, minecraft);
         drawKeybindList(nanoVgContext, screenWidth, screenHeight);
         drawMusicPlayer(nanoVgContext, minecraft, screenWidth, screenHeight);
         drawNametags(nanoVgContext, minecraft, screenWidth, screenHeight);
         drawMobOwners(nanoVgContext, minecraft, screenWidth, screenHeight);
         drawItemTags(nanoVgContext, minecraft, screenWidth, screenHeight);
         drawTntTimers(nanoVgContext, minecraft, screenWidth, screenHeight);
         drawTarget(nanoVgContext, minecraft, screenWidth, screenHeight);
         drawNotifications(nanoVgContext, minecraft, screenWidth, screenHeight);
         drawTracerArrows(nanoVgContext, minecraft, screenWidth, screenHeight);
         HudLayout.drawOverlay(nanoVgContext, screenWidth, screenHeight);
      }
   }

   private static void drawTracerArrows(long nanoVgContext, Minecraft minecraft, float canvasWidth, float canvasHeight) {
      if (!Tracers.isArrowStyleActive() || minecraft.level == null || minecraft.player == null) {
         return;
      }

      Tracers tracers = Tracers.getInstance();
      int arrowImage = ClarityImages.get(nanoVgContext, tracers.getArrowTextureKey());
      if (arrowImage <= 0) {
         return;
      }

      float partialTick = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false);
      Camera camera = minecraft.gameRenderer.getMainCamera();
      if (camera == null) {
         return;
      }

      Vec3 cameraPosition = ClarityRenderUtils.getCameraPos();
      double yawRadians = Math.toRadians(camera.yRot());
      double pitchRadians = Math.toRadians(camera.xRot());
      double cosPitch = Math.cos(pitchRadians);
      double sinPitch = Math.sin(pitchRadians);
      double cosYaw = Math.cos(yawRadians);
      double sinYaw = Math.sin(yawRadians);
      Vec3 cameraRight = new Vec3(-cosYaw, 0.0, -sinYaw);
      Vec3 cameraUp = new Vec3(-sinYaw * sinPitch, cosPitch, cosYaw * sinPitch);

      Window window = minecraft.getWindow();
      int scaledWindowWidth = Math.max(1, window.getGuiScaledWidth());
      int scaledWindowHeight = Math.max(1, window.getGuiScaledHeight());
      float crosshairCenterX = ((scaledWindowWidth - 15) / 2 + 7.5F) / scaledWindowWidth * canvasWidth;
      float crosshairCenterY = ((scaledWindowHeight - 15) / 2 + 7.5F) / scaledWindowHeight * canvasHeight;
      float arrowDistance = tracers.getArrowDistance();
      float imageOffset = tracers.getArrowImageScale() * tracers.getArrowScale();
      float imageScale = tracers.getArrowScale();

      for (TracerMarker marker : tracers.getHudMarkers(partialTick)) {
         Vec3 projectedPosition = null;
         try {
            projectedPosition = minecraft.gameRenderer.projectPointToScreen(marker.pos());
         } catch (Throwable ignored) {
            // Fall back to the camera-relative direction if projection is unavailable.
         }

         double directionX;
         double directionY;
         double projectedX;
         double projectedY;
         boolean hasUsableProjection = projectedPosition != null
            && projectedPosition.z > 0.0
            && projectedPosition.z < 1.0
            && Double.isFinite(projectedPosition.x)
            && Double.isFinite(projectedPosition.y);
         if (hasUsableProjection) {
            projectedX = (projectedPosition.x * 0.5 + 0.5) * canvasWidth;
            projectedY = (1.0 - (projectedPosition.y * 0.5 + 0.5)) * canvasHeight;
            directionX = projectedX - crosshairCenterX;
            directionY = projectedY - crosshairCenterY;
         } else {
            directionX = 0.0;
            directionY = 0.0;
         }

         double directionLength = Math.hypot(directionX, directionY);
         if (!hasUsableProjection || directionLength < 0.25) {
            Vec3 cameraRelativePosition = marker.pos().subtract(cameraPosition);
            double horizontalDirection = cameraRelativePosition.dot(cameraRight);
            double verticalDirection = cameraRelativePosition.dot(cameraUp);
            directionLength = Math.hypot(horizontalDirection, verticalDirection);
            if (directionLength < 1.0E-6) {
               continue;
            }

            directionX = horizontalDirection / directionLength;
            directionY = -verticalDirection / directionLength;
         } else {
            directionX /= directionLength;
            directionY /= directionLength;
         }

         float rotation = (float)Math.atan2(directionX, -directionY);
         float markerX = (float)(crosshairCenterX + directionX * (arrowDistance + imageOffset));
         float markerY = (float)(crosshairCenterY + directionY * (arrowDistance + imageOffset));
         ClarityImages.draw(nanoVgContext, arrowImage, markerX, markerY, imageScale, rotation, marker.argb());
      }
   }

   private static void drawTntTimers(long nanoVgContext, Minecraft minecraft, float canvasWidth, float canvasHeight) {
      if (TNTTimer.isModuleEnabled() && minecraft.level != null) {
         for (Entity entity : minecraft.level.entitiesForRendering()) {
            if (entity instanceof PrimedTnt primedTnt) {
               Vec3 projectedPosition;
               try {
                  GameRenderer gameRenderer = minecraft.gameRenderer;
                  double entityX = primedTnt.getX();
                  double labelY = primedTnt.getY() + 1.1;
                  double entityZ = primedTnt.getZ();
                  Vec3 labelPosition = new Vec3(entityX, labelY, entityZ);
                  projectedPosition = gameRenderer.projectPointToScreen(labelPosition);
               } catch (Throwable ignored) {
                  continue;
               }

               if (projectedPosition != null && !(projectedPosition.z <= 0.0) && !(projectedPosition.z >= 1.0)) {
                  float screenX = (float)((projectedPosition.x * 0.5 + 0.5) * canvasWidth);
                  float screenY = (float)((1.0 - (projectedPosition.y * 0.5 + 0.5)) * canvasHeight);
                  Object[] timeFormatArguments = new Object[1];
                  Float remainingSeconds = primedTnt.getFuse() / 20.0F;
                  timeFormatArguments[0] = remainingSeconds;
                  String remainingTimeLabel = String.format("%.1fs", timeFormatArguments);
                  float labelWidth = ClarityDraw.textWidth(nanoVgContext, "inter-sb", 8.0F, 0.0F, remainingTimeLabel);
                  float backgroundX = screenX - labelWidth / 2.0F - 4.0F;
                  float backgroundY = screenY - 6.0F;
                  float backgroundWidth = labelWidth + 8.0F;
                  int surfaceRgb = ThemeColors.getSurfaceRgb() & 16777215;
                  ClarityDraw.fillRRect(nanoVgContext, backgroundX, backgroundY, backgroundWidth, 12.0F, 3.0F, -687865856 | surfaceRgb);
                  backgroundX = screenX - labelWidth / 2.0F - 4.0F;
                  backgroundY = screenY - 6.0F;
                  backgroundWidth = labelWidth + 8.0F;
                  int borderRgb = ThemeColors.getBorderRgb();
                  ClarityDraw.strokeRRect(nanoVgContext, backgroundX, backgroundY, backgroundWidth, 12.0F, 3.0F, 1.0F, 0xFF000000 | borderRgb);
                  int textRgb = ThemeColors.getTextRgb();
                  ClarityDraw.text(nanoVgContext, "inter-sb", 8.0F, 0.0F, 0xFF000000 | textRgb, 18, screenX, screenY, remainingTimeLabel);
               }
            }
         }
      }
   }

   private static void drawItemTags(long nanoVgContext, Minecraft minecraft, float canvasWidth, float canvasHeight) {
      ItemTags itemTagsModule = ItemTags.instance;
      if (itemTagsModule != null && itemTagsModule.isEnabled() && minecraft.level != null) {
         float scaleFactor = itemTagsModule.getScaleFactor();
         NanoVG.nvgSave(nanoVgContext);
         NanoVG.nvgScale(nanoVgContext, scaleFactor, scaleFactor);

         for (Entity entity : minecraft.level.entitiesForRendering()) {
            if (entity instanceof ItemEntity itemEntity && !(minecraft.player.distanceTo(itemEntity) > itemTagsModule.getMaxDistance())) {
               Vec3 projectedPosition;
               try {
                  GameRenderer gameRenderer = minecraft.gameRenderer;
                  double entityX = itemEntity.getX();
                  double labelY = itemEntity.getY() + 0.4;
                  double entityZ = itemEntity.getZ();
                  Vec3 labelPosition = new Vec3(entityX, labelY, entityZ);
                  projectedPosition = gameRenderer.projectPointToScreen(labelPosition);
               } catch (Throwable ignored) {
                  continue;
               }

               if (projectedPosition != null && !(projectedPosition.z <= 0.0) && !(projectedPosition.z >= 1.0)) {
                  float screenX = (float)((projectedPosition.x * 0.5 + 0.5) * canvasWidth) / scaleFactor;
                  float screenY = (float)((1.0 - (projectedPosition.y * 0.5 + 0.5)) * canvasHeight) / scaleFactor;
                  ItemStack itemStack = itemEntity.getItem();
                  String itemLabel = itemStack.getHoverName().getString();
                  if (itemLabel.length() > 16) {
                     itemLabel = itemLabel.substring(0, 16);
                  }

                  if (itemTagsModule.isCountVisible() && itemStack.getCount() > 1) {
                     itemLabel = itemLabel + " x" + itemStack.getCount();
                  }

                  float labelWidth = ClarityDraw.textWidth(nanoVgContext, "inter-med", 6.5F, 0.0F, itemLabel);
                  if (itemTagsModule.isBackgroundEnabled()) {
                     setNvgColor(SCRATCH_COLOR, ThemeColors.getSurfaceRgb(), 0.65F);
                     ClarityDraw.fillRRect(nanoVgContext, screenX - labelWidth / 2.0F - 3.0F, screenY - 5.0F, labelWidth + 6.0F, 10.0F, 2.0F, SCRATCH_COLOR);
                     float backgroundX = screenX - labelWidth / 2.0F - 3.0F;
                     float backgroundY = screenY - 5.0F;
                     float backgroundWidth = labelWidth + 6.0F;
                     int borderRgb = ThemeColors.getBorderRgb();
                     ClarityDraw.strokeRRect(nanoVgContext, backgroundX, backgroundY, backgroundWidth, 10.0F, 2.0F, 1.0F, 0xFF000000 | borderRgb);
                  }

                  setNvgColor(SCRATCH_COLOR, ThemeColors.getTextRgb(), 0.95F);
                  ClarityDraw.text(nanoVgContext, "inter-med", 6.5F, 0.0F, SCRATCH_COLOR, 18, screenX, screenY, itemLabel);
               }
            }
         }

         NanoVG.nvgRestore(nanoVgContext);
      }
   }

   private static void drawNametags(long nanoVgContext, Minecraft minecraft, float canvasWidth, float canvasHeight) {
      Nametags nametagsModule = Nametags.instance;
      if (nametagsModule != null && nametagsModule.isEnabled() && minecraft.level != null) {
         float scaleFactor = nametagsModule.getScaleFactor();
         NanoVG.nvgSave(nanoVgContext);
         NanoVG.nvgScale(nanoVgContext, scaleFactor, scaleFactor);
         int accentRgb = ThemeColors.getAccentRgb();

         for (Player targetPlayer : minecraft.level.players()) {
            if ((targetPlayer != minecraft.player || !nametagsModule.isSelfHidden())
               && !(minecraft.player.distanceTo(targetPlayer) > nametagsModule.getMaxDistance())) {
               double playerX = targetPlayer.getX();
               double labelY = targetPlayer.getY() + targetPlayer.getBbHeight() + 0.4;
               double playerZ = targetPlayer.getZ();
               Vec3 labelPosition = new Vec3(playerX, labelY, playerZ);

               Vec3 projectedPosition;
               try {
                  projectedPosition = minecraft.gameRenderer.projectPointToScreen(labelPosition);
               } catch (Throwable ignored) {
                  continue;
               }

               if (projectedPosition != null && !(projectedPosition.z <= 0.0) && !(projectedPosition.z >= 1.0)) {
                  float screenX = (float)((projectedPosition.x * 0.5 + 0.5) * canvasWidth) / scaleFactor;
                  float screenY = (float)((1.0 - (projectedPosition.y * 0.5 + 0.5)) * canvasHeight) / scaleFactor;
                  List<String> infoLines = new ArrayList<>();
                  if (nametagsModule.isHealthVisible()) {
                     Object[] healthFormatArguments = new Object[1];
                     Float health = targetPlayer.getHealth();
                     healthFormatArguments[0] = health;
                     infoLines.add(String.format("%.0f HP", healthFormatArguments));
                  }

                  if (nametagsModule.isDistanceVisible()) {
                     infoLines.add((int)minecraft.player.distanceTo(targetPlayer) + "m");
                  }

                  if (nametagsModule.isPingVisible() && minecraft.getConnection() != null) {
                     PlayerInfo playerInfo = minecraft.getConnection().getPlayerInfo(targetPlayer.getUUID());
                     if (playerInfo != null) {
                        infoLines.add(playerInfo.getLatency() + "ms");
                     }
                  }

                  if (nametagsModule.isArmorVisible()) {
                     infoLines.add("A" + targetPlayer.getArmorValue());
                  }

                  if (nametagsModule.isHeldItemVisible()) {
                     ItemStack heldItem = targetPlayer.getItemInHand(InteractionHand.MAIN_HAND);
                     if (!heldItem.isEmpty()) {
                        String heldItemName = heldItem.getHoverName().getString();
                        String visibleHeldItemName;
                        if (heldItemName.length() > 14) {
                           visibleHeldItemName = heldItemName.substring(0, 14);
                        } else {
                           visibleHeldItemName = heldItemName;
                        }

                        infoLines.add(visibleHeldItemName);
                     }
                  }

                  String infoText = String.join("  ", infoLines);
                  float playerNameWidth = ClarityDraw.textWidth(nanoVgContext, "inter-sb", 7.0F, 0.0F, targetPlayer.getName().getString());
                  float infoTextWidth;
                  if (infoText.isEmpty()) {
                     infoTextWidth = 0.0F;
                  } else {
                     infoTextWidth = ClarityDraw.textWidth(nanoVgContext, "inter-med", 6.5F, 0.0F, infoText);
                  }

                  float panelWidth = Math.max(playerNameWidth, infoTextWidth) + 8.0F;
                  float panelHeight;
                  if (infoText.isEmpty()) {
                     panelHeight = 12.0F;
                  } else {
                     panelHeight = 21.0F;
                  }

                  float panelX = Math.round(screenX - panelWidth / 2.0F);
                  float panelY = Math.round(screenY - 17.0F);
                  if (nametagsModule.isBackgroundEnabled()) {
                     int surfaceRgb = ThemeColors.getSurfaceRgb() & 16777215;
                     ClarityDraw.fillRRect(nanoVgContext, panelX, panelY, panelWidth, panelHeight, 3.0F, -1023410176 | surfaceRgb);
                     int borderRgb = ThemeColors.getBorderRgb();
                     ClarityDraw.strokeRRect(nanoVgContext, panelX, panelY, panelWidth, panelHeight, 3.0F, 1.0F, 0xFF000000 | borderRgb);
                  }

                  int playerNameColor = 0xFF000000 | accentRgb;
                  float playerNameX = Math.round(screenX);
                  float playerNameY = Math.round(screenY) - 14.0F;
                  String playerName = targetPlayer.getName().getString();
                  ClarityDraw.text(nanoVgContext, "inter-sb", 7.0F, 0.0F, playerNameColor, 10, playerNameX, playerNameY, playerName);
                  if (!infoText.isEmpty()) {
                     int infoTextColor = 0xFF000000 | ThemeColors.getTextRgb();
                     float infoTextX = Math.round(screenX);
                     float infoTextY = Math.round(screenY) - 6.0F;
                     ClarityDraw.text(nanoVgContext, "inter-med", 6.5F, 0.0F, infoTextColor, 10, infoTextX, infoTextY, infoText);
                  }
               }
            }
         }

         NanoVG.nvgRestore(nanoVgContext);
      }
   }

   private static void drawMobOwners(long nanoVgContext, Minecraft minecraft, float canvasWidth, float canvasHeight) {
      Nametags nametagsModule = Nametags.instance;
      if (nametagsModule != null && nametagsModule.isEnabled() && nametagsModule.isMobOwnersEnabled() && minecraft.level != null) {
         float scaleFactor = nametagsModule.getScaleFactor();
         NanoVG.nvgSave(nanoVgContext);
         NanoVG.nvgScale(nanoVgContext, scaleFactor, scaleFactor);
         int accentRgb = ThemeColors.getAccentRgb();

         for (Entity entity : minecraft.level.entitiesForRendering()) {
            if (entity instanceof TamableAnimal tameAnimal && tameAnimal.isTame()
               && !(minecraft.player.distanceTo(tameAnimal) > nametagsModule.getMaxDistance())) {
               String ownerName = "?";

               try {
                  LivingEntity owner = EntityReference.getLivingEntity(tameAnimal.getOwnerReference(), minecraft.level);
                  if (owner != null) {
                     ownerName = owner.getName().getString();
                  }
               } catch (Throwable ignored) {
               }

               Vec3 projectedPosition;
               try {
                  GameRenderer gameRenderer = minecraft.gameRenderer;
                  double animalX = tameAnimal.getX();
                  double labelY = tameAnimal.getY() + tameAnimal.getBbHeight() + 0.4;
                  double animalZ = tameAnimal.getZ();
                  Vec3 labelPosition = new Vec3(animalX, labelY, animalZ);
                  projectedPosition = gameRenderer.projectPointToScreen(labelPosition);
               } catch (Throwable ignored) {
                  continue;
               }

               if (projectedPosition != null && !(projectedPosition.z <= 0.0) && !(projectedPosition.z >= 1.0)) {
                  float screenX = (float)((projectedPosition.x * 0.5 + 0.5) * canvasWidth) / scaleFactor;
                  float screenY = (float)((1.0 - (projectedPosition.y * 0.5 + 0.5)) * canvasHeight) / scaleFactor;
                  String label = tameAnimal.getName().getString() + "  " + ownerName;
                  float labelWidth = ClarityDraw.textWidth(nanoVgContext, "inter-med", 6.5F, 0.0F, label);
                  setNvgColor(SCRATCH_COLOR, ThemeColors.getSurfaceRgb(), 0.65F);
                  ClarityDraw.fillRRect(nanoVgContext, screenX - labelWidth / 2.0F - 3.0F, screenY - 5.0F, labelWidth + 6.0F, 10.0F, 2.0F, SCRATCH_COLOR);
                  ClarityDraw.strokeRRect(
                     nanoVgContext,
                     screenX - labelWidth / 2.0F - 3.0F,
                     screenY - 5.0F,
                     labelWidth + 6.0F,
                     10.0F,
                     2.0F,
                     1.0F,
                     0xFF000000 | ThemeColors.getBorderRgb()
                  );
                  setNvgColor(SCRATCH_COLOR, accentRgb, 1.0F);
                  ClarityDraw.text(nanoVgContext, "inter-med", 6.5F, 0.0F, SCRATCH_COLOR, 18, screenX, screenY, label);
               }
            }
         }

         NanoVG.nvgRestore(nanoVgContext);
      }
   }

   private static void drawInfo(long nanoVgContext, Minecraft minecraft) {
      HUD hudModule = HUD.instance;
      if (hudModule != null && hudModule.isEnabled()) {
         float scaleFactor = hudModule.getScaleFactor();
         NanoVG.nvgSave(nanoVgContext);
         NanoVG.nvgScale(nanoVgContext, scaleFactor, scaleFactor);
         List<String[]> infoRows = new ArrayList<>();
         if (hudModule.isFpsVisible()) {
            infoRows.add(new String[]{"FPS", String.valueOf(minecraft.getFps())});
         }

         if (hudModule.isPingVisible()) {
            infoRows.add(new String[]{"Ping", ping(minecraft) + "ms"});
         }

         if (hudModule.isCoordinatesVisible()) {
            Object[] coordinateFormatArguments = new Object[3];
            Double playerX = minecraft.player.getX();
            coordinateFormatArguments[0] = playerX;
            Double playerY = minecraft.player.getY();
            coordinateFormatArguments[1] = playerY;
            Double playerZ = minecraft.player.getZ();
            coordinateFormatArguments[2] = playerZ;
            String coordinates = String.format("%.0f %.0f %.0f", coordinateFormatArguments);
            infoRows.add(new String[]{"XYZ", coordinates});
         }

         boolean showWatermark = hudModule.isWatermarkEnabled();
         if (!showWatermark && infoRows.isEmpty()) {
            NanoVG.nvgRestore(nanoVgContext);
         } else {
            int accentRgb = ThemeColors.getAccentRgb();
            int textRgb = ThemeColors.getTextRgb();
            int mutedRgb = ThemeColors.getMutedRgb();
            float watermarkFontSize = 13.0F;
            float infoFontSize = 12.0F;
            float labelValueGap = 4.0F;
            float itemGap = hudModule.getItemGap();
            float horizontalPadding = hudModule.getHorizontalPadding();
            hudModule.getVerticalPadding();
            float cornerRadius = hudModule.getCornerRadius();
            float watermarkWidth;
            if (showWatermark) {
               watermarkWidth = ClarityDraw.textWidth(nanoVgContext, "inter-sb", watermarkFontSize, 0.0F, hudModule.getWatermarkText());
            } else {
               watermarkWidth = 0.0F;
            }

            float[] rowLabelWidths = new float[infoRows.size()];
            float[] rowValueWidths = new float[infoRows.size()];

            for (int rowIndex = 0; rowIndex < infoRows.size(); rowIndex++) {
               rowLabelWidths[rowIndex] = ClarityDraw.textWidth(nanoVgContext, "inter-med", infoFontSize, 0.0F, infoRows.get(rowIndex)[0]);
               rowValueWidths[rowIndex] = ClarityDraw.textWidth(nanoVgContext, "inter-med", infoFontSize, 0.0F, infoRows.get(rowIndex)[1]);
            }

            LinkedHashSet<String> visibleAnimationKeys = new LinkedHashSet<>();
            if (showWatermark) {
               visibleAnimationKeys.add("wm");
            }

            for (String[] infoRow : infoRows) {
               visibleAnimationKeys.add(infoRow[0]);
            }

            Set<String> existingAnimationKeys = HUD_ANIMATIONS.keySet();
            LinkedHashSet<String> animationKeysToUpdate = new LinkedHashSet<>(existingAnimationKeys);
            animationKeysToUpdate.addAll(visibleAnimationKeys);

            for (String animationKey : animationKeysToUpdate) {
               boolean shouldShowAnimation = visibleAnimationKeys.contains(animationKey);
               float currentAnimation = HUD_ANIMATIONS.getOrDefault(animationKey, 0.0F);
               float targetAnimation = shouldShowAnimation ? 1.0F : 0.0F;
               float nextAnimation = currentAnimation + (targetAnimation - currentAnimation) * 0.12F;
               if (!shouldShowAnimation && nextAnimation < 0.01F) {
                  HUD_ANIMATIONS.remove(animationKey);
               } else {
                  HUD_ANIMATIONS.put(animationKey, nextAnimation);
               }
            }

            float watermarkAnimation;
            if (showWatermark) {
               watermarkAnimation = HUD_ANIMATIONS.getOrDefault("wm", 0.0F);
            } else {
               watermarkAnimation = 0.0F;
            }

            float animatedContentWidth = 0.0F;
            byte visibleElementCount = 0;
            if (showWatermark && watermarkAnimation > 0.005F) {
               animatedContentWidth += watermarkWidth * watermarkAnimation;
               visibleElementCount = 1;
            }

            for (byte rowIndex = 0; rowIndex < infoRows.size(); rowIndex++) {
               float rowAnimation = HUD_ANIMATIONS.getOrDefault(infoRows.get(rowIndex)[0], 0.0F);
               if (rowAnimation > 0.005F) {
                  animatedContentWidth += (rowLabelWidths[rowIndex] + labelValueGap + rowValueWidths[rowIndex]) * rowAnimation;
                  visibleElementCount += 1;
               }
            }

            float panelWidthBeforeGaps = horizontalPadding * 2.0F + animatedContentWidth;
            int gapCount = visibleElementCount - 1;
            float panelWidth = panelWidthBeforeGaps + Math.max(0, gapCount) * itemGap;
            float panelHeight = 30.0F;
            int panelX = Math.round((float)hudModule.getHudX());
            int panelY = Math.round((float)hudModule.getHudY());
            HudLayout.report("HUD", panelX * scaleFactor, panelY * scaleFactor, panelWidth * scaleFactor, panelHeight * scaleFactor);
            if (hudModule.isBackgroundEnabled()) {
               int panelSurfaceRgb = blendRgb(ThemeColors.getSurfaceRgb(), accentRgb, 0.02F);
               boolean blurWasDrawn = hudModule.isBlurEnabled()
                  && fillBlurRRect(
                     nanoVgContext,
                     panelX,
                     panelY,
                     panelWidth,
                     panelHeight,
                     cornerRadius,
                     cornerRadius,
                     cornerRadius,
                     cornerRadius,
                     0.0F,
                     0.0F,
                     canvasWidth / scaleFactor,
                     canvasHeight / scaleFactor,
                     1.0F
                  );
               int panelColor;
               if (blurWasDrawn) {
                  panelColor = withAlpha(panelSurfaceRgb, hudModule.getBlurTint());
               } else {
                  panelColor = 0xFF000000 | panelSurfaceRgb;
               }

               ClarityDraw.fillRRect(nanoVgContext, panelX, panelY, panelWidth, panelHeight, cornerRadius, panelColor);
               if (hudModule.isBorderEnabled()) {
                  int borderRgb = blendRgb(ThemeColors.getBorderRgb(), accentRgb, 0.1F);
                  ClarityDraw.strokeRRect(nanoVgContext, panelX, panelY, panelWidth, panelHeight, cornerRadius, 1.0F, 0xFF000000 | borderRgb);
               }

               if (hudModule.isHighlightEnabled()) {
                  int highlightBaseRgb = ThemeColors.getSurfaceRgb();
                  int highlightTargetRgb;
                  if (ThemeColors.isLight()) {
                     highlightTargetRgb = 0;
                  } else {
                     highlightTargetRgb = 16777215;
                  }

                  float highlightMix = 0.12F;
                  int highlightRgb = blendRgb(highlightBaseRgb, highlightTargetRgb, highlightMix);
                  int highlightColor = 1711276032 | highlightRgb;
                  ClarityDraw.topHighlight(nanoVgContext, panelX, panelY, panelWidth, panelHeight, cornerRadius, highlightColor);
               }
            }

            float textBaselineY = Math.round(panelY + panelHeight * 0.5F + 1.0F);
            float cursorX = panelX + horizontalPadding;
            int separatorRgb = blendRgb(ThemeColors.getBorderRgb(), accentRgb, 0.1F);
            int separatorColor = -939524096 | separatorRgb;
            boolean firstVisibleElement = true;
            if (showWatermark && watermarkAnimation > 0.005F) {
               int watermarkColor = withAlpha(accentRgb, watermarkAnimation);
               String watermarkText = hudModule.getWatermarkText();
               ClarityDraw.text(nanoVgContext, "inter-sb", watermarkFontSize, 0.0F, watermarkColor, 17, cursorX, textBaselineY, watermarkText);
               cursorX += watermarkWidth * watermarkAnimation;
               firstVisibleElement = false;
            }

            for (int rowIndex = 0; rowIndex < infoRows.size(); rowIndex++) {
               float rowAnimation = HUD_ANIMATIONS.getOrDefault(infoRows.get(rowIndex)[0], 0.0F);
               if (!(rowAnimation <= 0.005F)) {
                  if (!firstVisibleElement) {
                     cursorX += itemGap;
                     if (hudModule.areSeparatorsEnabled()) {
                        ClarityDraw.fillRRect(nanoVgContext, Math.round(cursorX - itemGap * 0.5F), textBaselineY - 7.0F, 1.0F, 14.0F, 0.5F, separatorColor);
                     }
                  }

                  firstVisibleElement = false;
                  int labelColor = withAlpha(textRgb, rowAnimation);
                  String label = infoRows.get(rowIndex)[0];
                  ClarityDraw.text(nanoVgContext, "inter-med", infoFontSize, 0.0F, labelColor, 17, cursorX, textBaselineY, label);
                  float valueX = cursorX + (rowLabelWidths[rowIndex] + labelValueGap) * rowAnimation;
                  int valueColor = withAlpha(mutedRgb, rowAnimation);
                  String value = infoRows.get(rowIndex)[1];
                  ClarityDraw.text(nanoVgContext, "inter-med", infoFontSize, 0.0F, valueColor, 17, valueX, textBaselineY, value);
                  cursorX = valueX + rowValueWidths[rowIndex] * rowAnimation;
               }
            }

            NanoVG.nvgRestore(nanoVgContext);
         }
      }
   }

   private static int withAlpha(int rgb, float alpha) {
      int clampedAlpha = Math.round(Math.max(0.0F, Math.min(1.0F, alpha)) * 255.0F);
      return clampedAlpha << 24 | rgb & 16777215;
   }

   private static int blendRgb(int firstRgb, int secondRgb, float amount) {
      int firstRed = firstRgb >> 16 & 0xFF;
      int firstGreen = firstRgb >> 8 & 0xFF;
      int firstBlue = firstRgb & 0xFF;
      int secondRed = secondRgb >> 16 & 0xFF;
      int secondGreen = secondRgb >> 8 & 0xFF;
      int secondBlue = secondRgb & 0xFF;
      int red = Math.round(firstRed + (secondRed - firstRed) * amount);
      int green = Math.round(firstGreen + (secondGreen - firstGreen) * amount);
      int blue = Math.round(firstBlue + (secondBlue - firstBlue) * amount);
      return red << 16 | green << 8 | blue;
   }

   private static void drawPlayerHead(long vg, Minecraft minecraft, LivingEntity entity, float x, float y, float size) {
      if (!(entity instanceof AbstractClientPlayer player)) {
         return;
      }

      int image = 0;
      try {
         Texture skin = player.getSkin().body();
         if (skin != null) {
            AbstractTexture texture = minecraft.getTextureManager().getTexture(skin.texturePath());
            if (texture != null) {
               GpuTexture gpuTexture = texture.getTexture();
               if (gpuTexture != null) {
                  int textureId = RawFramebufferUtil.getGlId(gpuTexture);
                  if (textureId > 0) {
                     try {
                        GL11.glBindTexture(3553, textureId);
                        GL11.glTexParameteri(3553, 10241, 9728);
                        GL11.glTexParameteri(3553, 10240, 9728);
                     } catch (Throwable ignored) {
                        // Filtering is best-effort; keep using the game texture if GL rejects it.
                     }

                     Integer cachedImage = PLAYER_HEAD_IMAGE_CACHE.get(textureId);
                     if (cachedImage != null) {
                        image = cachedImage;
                     } else {
                        image = NanoVGGL3.nvglCreateImageFromHandle(vg, textureId, 64, 64, 32);
                        PLAYER_HEAD_IMAGE_CACHE.put(textureId, image);
                     }
                  }
               }
            }
         }
      } catch (Throwable ignored) {
         // Texture lookup and NanoVG handle creation are optional; draw the fallback below.
      }

      if (image <= 0) {
         setNvgColor(SCRATCH_COLOR, ThemeColors.getBorderRgb(), 1.0F);
         ClarityDraw.fillRRect(vg, x, y, size, size, size * 0.22F, SCRATCH_COLOR);
         return;
      }

      try (MemoryStack stack = MemoryStack.stackPush()) {
         NVGPaint paint = NVGPaint.malloc(stack);

         // The skin image is scaled by 8x; this origin places the front-face UV region in the box.
         NanoVG.nvgImagePattern(vg, x - size, y - size, size * 8.0F, size * 8.0F, 0.0F, image, 1.0F, paint);
         NanoVG.nvgBeginPath(vg);
         NanoVG.nvgRoundedRect(vg, x, y, size, size, size * 0.22F);
         NanoVG.nvgFillPaint(vg, paint);
         NanoVG.nvgFill(vg);

         // Shift the same pattern to the skin's hat/front overlay region.
         NanoVG.nvgImagePattern(vg, x - size * 5.0F, y - size, size * 8.0F, size * 8.0F, 0.0F, image, 1.0F, paint);
         NanoVG.nvgBeginPath(vg);
         NanoVG.nvgRoundedRect(vg, x, y, size, size, size * 0.22F);
         NanoVG.nvgFillPaint(vg, paint);
         NanoVG.nvgFill(vg);
      }
   }

   public static boolean backdropReady() {
      return BackdropBlur.textureId() != 0;
   }

   public static int backdropStrength() {
      int strength = 0;
      HUD hud = HUD.instance;
      if (hud != null && hud.isEnabled() && hud.isBackgroundEnabled() && hud.isBlurEnabled()) {
         strength = Math.max(strength, hud.getBlurStrength());
      }

      TargetHud targetHud = TargetHud.instance;
      if (targetHud != null && targetHud.isEnabled() && targetHud.isBlurEnabled() && (targetHudAnimation > 0.01F || Modules.aimAssistCurrentTarget() != null)) {
         strength = Math.max(strength, targetHud.getBlurStrength());
      }

      KeybindList keybindList = KeybindList.instance;
      if (keybindList != null && keybindList.isEnabled() && keybindList.isBackgroundEnabled() && keybindList.isBlurEnabled()) {
         strength = Math.max(strength, keybindList.getBlurStrength());
      }

      MusicPlayer musicPlayer = MusicPlayer.instance;
      if (musicPlayer != null && musicPlayer.isEnabled() && musicPlayer.backgroundEnabled() && musicPlayer.blurEnabled() && musicPlayerAnimation > 0.01F) {
         strength = Math.max(strength, musicPlayer.blurStrength());
      }

      if (Notifications.shouldRenderBlur()) {
         strength = Math.max(strength, Notifications.instance.blurStrength());
      }

      if (need.clarity.modules.visual.ArrayList.isBlurEnabled()) {
         strength = Math.max(strength, need.clarity.modules.visual.ArrayList.getBlurStrength());
      }

      return strength;
   }

   public static boolean fillBlurRRect(
      long vg,
      float x,
      float y,
      float width,
      float height,
      float topLeftRadius,
      float topRightRadius,
      float bottomRightRadius,
      float bottomLeftRadius,
      float imageX,
      float imageY,
      float imageWidth,
      float imageHeight,
      float alpha
   ) {
      int image = backdropImage(vg);
      if (image <= 0 || alpha <= 0.002F) {
         return false;
      }

      try (MemoryStack stack = MemoryStack.stackPush()) {
         NVGPaint paint = NVGPaint.malloc(stack);
         NanoVG.nvgImagePattern(vg, imageX, imageY, imageWidth, imageHeight, 0.0F, image, Math.min(1.0F, alpha), paint);
         NanoVG.nvgBeginPath(vg);
         NanoVG.nvgRoundedRectVarying(vg, x, y, width, height, topLeftRadius, topRightRadius, bottomRightRadius, bottomLeftRadius);
         NanoVG.nvgFillPaint(vg, paint);
         NanoVG.nvgFill(vg);
      }

      return true;
   }

   public static boolean fillBlurRRect(long vg, float x, float y, float width, float height, float radius, float alpha) {
      return fillBlurRRect(vg, x, y, width, height, radius, radius, radius, radius, 0.0F, 0.0F, canvasWidth, canvasHeight, alpha);
   }

   private static String formatMediaTime(double seconds) {
      int totalSeconds = (int)Math.max(0.0, Math.floor(seconds));
      int hours = totalSeconds / 3600;
      int minutes = totalSeconds % 3600 / 60;
      int remainingSeconds = totalSeconds % 60;
      if (hours > 0) {
         Object[] timeParts = new Object[]{hours, minutes, remainingSeconds};
         return String.format("%d:%02d:%02d", timeParts);
      } else {
         Object[] timeParts = new Object[]{minutes, remainingSeconds};
         return String.format("%d:%02d", timeParts);
      }
   }

   private static String ellipsizeText(long nanoVgContext, String font, float fontSize, String text, float maxWidth) {
      if (ClarityDraw.textWidth(nanoVgContext, font, fontSize, 0.0F, text) <= maxWidth) {
         return text;
      } else {
         int prefixLength = text.length();

         while (prefixLength > 1) {
            prefixLength--;
            String candidate = text.substring(0, prefixLength).stripTrailing() + "…";
            if (ClarityDraw.textWidth(nanoVgContext, font, fontSize, 0.0F, candidate) <= maxWidth) {
               return candidate;
            }
         }

         return "…";
      }
   }

   private static void drawOverflowText(
      long nanoVgContext,
      String font,
      float fontSize,
      int color,
      float x,
      float baselineY,
      float maxWidth,
      float clipHeight,
      String text,
      boolean scrollWhenOverflowing
   ) {
      float textWidth = ClarityDraw.textWidth(nanoVgContext, font, fontSize, 0.0F, text);
      if (textWidth <= maxWidth) {
         ClarityDraw.text(nanoVgContext, font, fontSize, 0.0F, color, 17, x, baselineY, text);
      } else if (!scrollWhenOverflowing) {
         String truncatedText = ellipsizeText(nanoVgContext, font, fontSize, text, maxWidth);
         ClarityDraw.text(nanoVgContext, font, fontSize, 0.0F, color, 17, x, baselineY, truncatedText);
      } else {
         double animationSeconds = System.nanoTime() / 1.0E9;
         float scrollDistance = textWidth - maxWidth + 14.0F;
         float scrollSpeed = 28.0F;
         float pauseSeconds = 1.6F;
         float travelSeconds = scrollDistance / scrollSpeed;
         double cyclePosition = animationSeconds % (pauseSeconds * 2.0F + travelSeconds * 2.0F);
         float scrollOffset;
         if (cyclePosition < pauseSeconds) {
            scrollOffset = 0.0F;
         } else if (cyclePosition < pauseSeconds + travelSeconds) {
            scrollOffset = (float)(cyclePosition - pauseSeconds) * scrollSpeed;
         } else if (cyclePosition < pauseSeconds * 2.0F + travelSeconds) {
            scrollOffset = scrollDistance;
         } else {
            scrollOffset = scrollDistance - (float)(cyclePosition - pauseSeconds * 2.0F - travelSeconds) * scrollSpeed;
         }

         NanoVG.nvgSave(nanoVgContext);
         NanoVG.nvgIntersectScissor(nanoVgContext, x, baselineY - clipHeight * 0.5F, maxWidth, clipHeight);
         float textX = x - scrollOffset;
         ClarityDraw.text(nanoVgContext, font, fontSize, 0.0F, color, 17, textX, baselineY, text);
         NanoVG.nvgRestore(nanoVgContext);
      }
   }

   private static void fillColorPath(long nanoVgContext, int color) {
      NanoVG.nvgFillColor(nanoVgContext, ClarityNvg.argb(color, SCRATCH_COLOR));
      NanoVG.nvgFill(nanoVgContext);
   }

   private static void drawMusicNote(long nanoVgContext, float centerX, float centerY, float size, int color) {
      NanoVG.nvgBeginPath(nanoVgContext);
      NanoVG.nvgEllipse(nanoVgContext, centerX - size * 0.16F, centerY + size * 0.28F, size * 0.2F, size * 0.15F);
      fillColorPath(nanoVgContext, color);
      ClarityDraw.fillRRect(nanoVgContext, centerX + size * 0.02F, centerY - size * 0.36F, size * 0.07F, size * 0.66F, size * 0.03F, color);
      NanoVG.nvgBeginPath(nanoVgContext);
      NanoVG.nvgMoveTo(nanoVgContext, centerX + size * 0.09F, centerY - size * 0.36F);
      NanoVG.nvgBezierTo(
         nanoVgContext,
         centerX + size * 0.36F,
         centerY - size * 0.28F,
         centerX + size * 0.4F,
         centerY - size * 0.02F,
         centerX + size * 0.26F,
         centerY + size * 0.12F
      );
      NanoVG.nvgBezierTo(
         nanoVgContext,
         centerX + size * 0.31F,
         centerY - size * 0.06F,
         centerX + size * 0.22F,
         centerY - size * 0.16F,
         centerX + size * 0.09F,
         centerY - size * 0.13F
      );
      NanoVG.nvgClosePath(nanoVgContext);
      fillColorPath(nanoVgContext, color);
   }

   private static void drawMusicArt(
      long nanoVgContext,
      float x,
      float y,
      float size,
      float cornerRadius,
      MediaBridge$Snapshot mediaSnapshot,
      int backgroundRgb,
      int accentRgb,
      float opacity,
      boolean isPlaying
   ) {
      if (mediaSnapshot.active && mediaSnapshot.artworkBytes != null && musicArtImage > 0) {
         float sourceWidth;
         float sourceHeight;
         try (MemoryStack imageSizeStack = MemoryStack.stackPush()) {
            IntBuffer widthBuffer = imageSizeStack.mallocInt(1);
            IntBuffer heightBuffer = imageSizeStack.mallocInt(1);
            NanoVG.nvgImageSize(nanoVgContext, musicArtImage, widthBuffer, heightBuffer);
            sourceWidth = Math.max(1, widthBuffer.get(0));
            sourceHeight = Math.max(1, heightBuffer.get(0));
         }

         float imageScale = Math.max(size / sourceWidth, size / sourceHeight);
         float drawnImageWidth = sourceWidth * imageScale;
         float drawnImageHeight = sourceHeight * imageScale;
         try (MemoryStack paintStack = MemoryStack.stackPush()) {
            NVGPaint imagePaint = NVGPaint.malloc(paintStack);
            float imageX = x - (drawnImageWidth - size) * 0.5F;
            float imageY = y - (drawnImageHeight - size) * 0.5F;
            NanoVG.nvgImagePattern(
               nanoVgContext,
               imageX,
               imageY,
               drawnImageWidth,
               drawnImageHeight,
               0.0F,
               musicArtImage,
               Math.min(1.0F, opacity),
               imagePaint
            );
            NanoVG.nvgBeginPath(nanoVgContext);
            NanoVG.nvgRoundedRect(nanoVgContext, x, y, size, size, cornerRadius);
            NanoVG.nvgFillPaint(nanoVgContext, imagePaint);
            NanoVG.nvgFill(nanoVgContext);
         }
      } else {
         ClarityDraw.fillRRect(nanoVgContext, x, y, size, size, cornerRadius, withAlpha(blendRgb(backgroundRgb, accentRgb, 0.22F), opacity));
         drawMusicNote(nanoVgContext, x + size * 0.5F, y + size * 0.5F, size * 0.5F, withAlpha(accentRgb, 0.9F * opacity));
      }

      if (isPlaying && mediaSnapshot.active) {
         float centerX = x + size * 0.5F;
         float centerY = y + size * 0.5F;
         float playIconRadius = size * 0.24F;
         ClarityDraw.fillRRect(
            nanoVgContext,
            centerX - playIconRadius,
            centerY - playIconRadius,
            playIconRadius * 2.0F,
            playIconRadius * 2.0F,
            playIconRadius,
            withAlpha(0, 0.55F * opacity)
         );
         float playBarWidth = playIconRadius * 0.28F;
         float playBarHeight = playIconRadius * 0.9F;
         float playBarRadius = playBarWidth * 0.3F;
         float playBarY = centerY - playBarHeight * 0.5F;
         ClarityDraw.fillRRect(
            nanoVgContext,
            centerX - playBarWidth * 1.45F,
            playBarY,
            playBarWidth,
            playBarHeight,
            playBarRadius,
            withAlpha(16777215, 0.95F * opacity)
         );
         ClarityDraw.fillRRect(
            nanoVgContext,
            centerX + playBarWidth * 0.45F,
            playBarY,
            playBarWidth,
            playBarHeight,
            playBarRadius,
            withAlpha(16777215, 0.95F * opacity)
         );
      }
   }

   private static void drawMusicPlayer(long nanoVgContext, Minecraft minecraft, float screenWidth, float screenHeight) {
      MusicPlayer musicPlayer = MusicPlayer.instance;
      if (musicPlayer == null || !musicPlayer.isEnabled()) {
         musicPlayerAnimation = 0.0F;
         return;
      }

      MediaBridge$Snapshot snapshot = MediaBridge.get();
      boolean isIdle = !snapshot.active;
      boolean isPaused = !isIdle && !snapshot.playing;
      boolean shouldShow = !(isIdle && musicPlayer.hideWhenIdle()) && !(isPaused && musicPlayer.hideWhenPaused());
      if (HudLayout.isEditing()) {
         shouldShow = true;
      }

      float animationTarget = shouldShow ? 1.0F : 0.0F;
      musicPlayerAnimation += (animationTarget - musicPlayerAnimation) * 0.18F;
      if (musicPlayerAnimation < 0.01F) {
         return;
      }

      if (snapshot.artworkVersion != musicArtVersion) {
         if (musicArtImage > 0) {
            NanoVG.nvgDeleteImage(nanoVgContext, musicArtImage);
         }

         musicArtImage = 0;
         musicArtVersion = snapshot.artworkVersion;
         if (snapshot.artworkBytes != null && snapshot.artworkBytes.length > 0) {
            try {
               ByteBuffer artworkBuffer = BufferUtils.createByteBuffer(snapshot.artworkBytes.length);
               artworkBuffer.put(snapshot.artworkBytes).flip();
               int createdImage = NanoVG.nvgCreateImageMem(nanoVgContext, 1, artworkBuffer);
               musicArtImage = createdImage > 0 ? createdImage : 0;
            } catch (Throwable ignored) {
               musicArtImage = 0;
            }
         }
      }

      float scale = musicPlayer.scale();
      float opacity = musicPlayer.opacity() * musicPlayerAnimation;
      boolean compactLayout = "Compact".equals(musicPlayer.layout());
      boolean useThemeColors = musicPlayer.useThemeColors();
      boolean showPauseOverlay = isPaused;
      float pausedContentOpacity = showPauseOverlay && musicPlayer.dimWhenPaused() ? 0.62F : 1.0F;
      int accentRgb = useThemeColors ? ThemeColors.getAccentRgb() : musicPlayer.accentColorRgb();
      int textRgb = useThemeColors ? ThemeColors.getTextRgb() : musicPlayer.textColorRgb();
      int mutedRgb = ThemeColors.getMutedRgb();
      int panelRgb = useThemeColors ? blendRgb(ThemeColors.getSurfaceRgb(), accentRgb, 0.02F) : musicPlayer.backgroundColorRgb();
      int borderRgb = ThemeColors.getBorderRgb();

      String title;
      String subtitle;
      if (isIdle) {
         title = "Nothing playing";
         subtitle = snapshot.error != null ? snapshot.error : "Play something in Spotify or SoundCloud";
      } else {
         title = snapshot.title != null && !snapshot.title.isBlank() ? snapshot.title : "Unknown title";
         subtitle = snapshot.artist == null ? "" : snapshot.artist;
         if (musicPlayer.showSource() && snapshot.applicationName != null && !snapshot.applicationName.isEmpty()) {
            subtitle = subtitle.isEmpty() ? snapshot.applicationName : subtitle + " · " + snapshot.applicationName;
         }
      }

      boolean showSubtitle = musicPlayer.showArtist() && !subtitle.isEmpty();
      boolean showProgress = musicPlayer.showProgressBar() && !isIdle;
      boolean showTimes = musicPlayer.showTimes() && !isIdle;
      float padding = (compactLayout ? 8.0F : 10.0F) * scale;
      float titleFontSize = (compactLayout ? 12.0F : 13.0F) * scale;
      float subtitleFontSize = (compactLayout ? 10.0F : 11.0F) * scale;
      float timeFontSize = 10.0F * scale;
      float titleLineHeight = (compactLayout ? 15.0F : 17.0F) * scale;
      float subtitleLineHeight = (compactLayout ? 13.0F : 14.0F) * scale;
      float progressHeight = 3.0F * scale;
      float textBlockHeight = titleLineHeight;
      if (compactLayout) {
         if (showSubtitle || showTimes) {
            textBlockHeight += subtitleLineHeight;
         }
      } else {
         if (showSubtitle) {
            textBlockHeight += subtitleLineHeight;
         }
         if (showProgress || showTimes) {
            textBlockHeight += 6.0F * scale;
            if (showProgress) {
               textBlockHeight += progressHeight;
            }
            if (showTimes) {
               textBlockHeight += (showProgress ? 4.0F * scale : 0.0F) + 11.0F * scale;
            }
         }
      }

      float artSize;
      if (musicPlayer.showArt()) {
         float minimumArtSize = (compactLayout ? 30.0F : 44.0F) * scale;
         artSize = Math.max(minimumArtSize, textBlockHeight);
      } else {
         artSize = 0.0F;
      }

      float contentHeight = Math.max(artSize, textBlockHeight);
      float panelWidth = musicPlayer.width() * scale;
      float panelHeight = padding * 2.0F + contentHeight;
      if (compactLayout && showProgress) {
         panelHeight += 4.0F * scale;
      }

      float horizontalOffset = musicPlayer.xOffset();
      float verticalOffset = musicPlayer.yOffset();
      String anchor = musicPlayer.anchor();
      float panelX;
      float panelY;
      switch (anchor) {
         case "Top Right" -> {
            panelX = screenWidth - panelWidth - horizontalOffset;
            panelY = verticalOffset;
         }
         case "Bottom Left" -> {
            panelX = horizontalOffset;
            panelY = screenHeight - panelHeight - verticalOffset;
         }
         case "Bottom Right" -> {
            panelX = screenWidth - panelWidth - horizontalOffset;
            panelY = screenHeight - panelHeight - verticalOffset;
         }
         default -> {
            panelX = horizontalOffset;
            panelY = verticalOffset;
         }
      }

      panelX = Math.round(panelX);
      panelY = Math.round(panelY);
      HudLayout.report("Music Player", panelX, panelY, panelWidth, panelHeight);
      float panelCornerRadius = musicPlayer.cornerRadius() * scale;
      if (musicPlayer.backgroundEnabled()) {
         boolean blurWasDrawn = musicPlayer.blurEnabled()
            && fillBlurRRect(nanoVgContext, panelX, panelY, panelWidth, panelHeight, panelCornerRadius, opacity);
         float backgroundOpacity = blurWasDrawn ? musicPlayer.blurTint() : musicPlayer.backgroundOpacity();
         ClarityDraw.fillRRect(
            nanoVgContext,
            panelX,
            panelY,
            panelWidth,
            panelHeight,
            panelCornerRadius,
            withAlpha(panelRgb, backgroundOpacity * opacity)
         );
         if (musicPlayer.borderEnabled()) {
            ClarityDraw.strokeRRect(
               nanoVgContext,
               panelX,
               panelY,
               panelWidth,
               panelHeight,
               panelCornerRadius,
               1.0F,
               withAlpha(blendRgb(borderRgb, accentRgb, 0.1F), opacity)
            );
         }

         if (musicPlayer.highlightEnabled()) {
            int highlightTargetRgb = ThemeColors.isLight() ? 0 : 16777215;
            int highlightRgb = blendRgb(ThemeColors.getSurfaceRgb(), highlightTargetRgb, 0.12F);
            ClarityDraw.topHighlight(
               nanoVgContext,
               panelX,
               panelY,
               panelWidth,
               panelHeight,
               panelCornerRadius,
               withAlpha(highlightRgb, 0.66F * opacity)
            );
         }
      }

      float contentX = panelX + padding;
      float contentY = panelY + padding;
      if (artSize > 0.0F) {
         float artY = panelY + padding + (contentHeight - artSize) * 0.5F;
         float artCornerRadius = Math.min(panelCornerRadius * 0.7F, artSize * 0.22F);
         drawMusicArt(
            nanoVgContext,
            contentX,
            artY,
            artSize,
            artCornerRadius,
            snapshot,
            panelRgb,
            accentRgb,
            opacity * pausedContentOpacity,
            showPauseOverlay
         );
         float artToTextGap = (compactLayout ? 8.0F : 10.0F) * scale;
         contentX += artSize + artToTextGap;
      }

      float textWidth = panelX + panelWidth - padding - contentX;
      float textTopY = panelY + padding + (contentHeight - textBlockHeight) * 0.5F;
      float titleBaselineY = textTopY + titleLineHeight * 0.5F;
      drawOverflowText(
         nanoVgContext,
         "inter-sb",
         titleFontSize,
         withAlpha(textRgb, opacity * pausedContentOpacity),
         contentX,
         titleBaselineY,
         textWidth,
         titleLineHeight,
         title,
         musicPlayer.scrollLongTitles()
      );

      if (compactLayout) {
         if (showSubtitle || showTimes) {
            float detailBaselineY = textTopY + titleLineHeight + subtitleLineHeight * 0.5F;
            String timeLabel = null;
            float timeLabelWidth = 0.0F;
            if (showTimes) {
               String comparisonTime;
               if ("Elapsed / Total".equals(musicPlayer.timeMode())) {
                  comparisonTime = snapshot.durationSeconds > 0.0 ? formatMediaTime(snapshot.durationSeconds) : "--:--";
               } else {
                  comparisonTime = snapshot.durationSeconds > 0.0 ? "-" + formatMediaTime(snapshot.remaining()) : "--:--";
               }

               timeLabel = formatMediaTime(snapshot.position()) + " / " + comparisonTime;
               timeLabelWidth = ClarityDraw.textWidth(nanoVgContext, "inter-med", timeFontSize, 0.0F, timeLabel);
            }

            if (showSubtitle) {
               float subtitleWidth = textWidth;
               if (timeLabelWidth > 0.0F) {
                  subtitleWidth = Math.max(10.0F * scale, textWidth - timeLabelWidth - 8.0F * scale);
               }

               ClarityDraw.text(
                  nanoVgContext,
                  "inter-med",
                  subtitleFontSize,
                  0.0F,
                  withAlpha(mutedRgb, opacity),
                  17,
                  contentX,
                  detailBaselineY,
                  ellipsizeText(nanoVgContext, "inter-med", subtitleFontSize, subtitle, subtitleWidth)
               );
            }

            if (timeLabel != null) {
               ClarityDraw.text(
                  nanoVgContext,
                  "inter-med",
                  timeFontSize,
                  0.0F,
                  withAlpha(mutedRgb, opacity),
                  20,
                  panelX + panelWidth - padding,
                  detailBaselineY,
                  timeLabel
               );
            }
         }

         if (showProgress) {
            float progressWidth = panelWidth - padding * 2.0F;
            float progressX = panelX + padding;
            float progressY = panelY + panelHeight - padding * 0.5F - progressHeight * 0.5F - 1.0F;
            float progressRatio = snapshot.durationSeconds > 0.0 ? (float)Math.min(1.0, snapshot.position() / snapshot.durationSeconds) : 0.0F;
            ClarityDraw.fillRRect(
               nanoVgContext,
               progressX,
               progressY,
               progressWidth,
               progressHeight * 0.8F,
               progressHeight * 0.4F,
               withAlpha(blendRgb(borderRgb, textRgb, 0.15F), 0.9F * opacity)
            );
            if (progressRatio > 0.0F) {
               ClarityDraw.fillRRect(
                  nanoVgContext,
                  progressX,
                  progressY,
                  Math.max(progressHeight, progressWidth * progressRatio),
                  progressHeight * 0.8F,
                  progressHeight * 0.4F,
                  withAlpha(accentRgb, opacity * pausedContentOpacity)
               );
            }
         }

         return;
      }

      float detailBaselineY = textTopY + titleLineHeight + subtitleLineHeight * 0.5F;
      if (showSubtitle) {
         ClarityDraw.text(
            nanoVgContext,
            "inter-med",
            subtitleFontSize,
            0.0F,
            withAlpha(mutedRgb, opacity),
            17,
            contentX,
            detailBaselineY,
            ellipsizeText(nanoVgContext, "inter-med", subtitleFontSize, subtitle, textWidth)
         );
         detailBaselineY += subtitleLineHeight;
      }

      if (!showProgress && !showTimes) {
         return;
      }

      float progressY = detailBaselineY + 6.0F * scale;
      if (showProgress) {
         float progressRatio = snapshot.durationSeconds > 0.0 ? (float)Math.min(1.0, snapshot.position() / snapshot.durationSeconds) : 0.0F;
         ClarityDraw.fillRRect(
            nanoVgContext,
            contentX,
            progressY,
            textWidth,
            progressHeight,
            progressHeight * 0.5F,
            withAlpha(blendRgb(borderRgb, textRgb, 0.15F), 0.9F * opacity)
         );
         if (progressRatio > 0.0F) {
            float filledWidth = Math.max(progressHeight, textWidth * progressRatio);
            ClarityDraw.fillRRect(
               nanoVgContext,
               contentX,
               progressY,
               filledWidth,
               progressHeight,
               progressHeight * 0.5F,
               withAlpha(accentRgb, opacity * pausedContentOpacity)
            );
            float progressKnobSize = progressHeight * 0.95F;
            ClarityDraw.fillRRect(
               nanoVgContext,
               contentX + filledWidth - progressKnobSize,
               progressY + progressHeight * 0.5F - progressKnobSize,
               progressKnobSize * 2.0F,
               progressKnobSize * 2.0F,
               progressKnobSize,
               withAlpha(textRgb, 0.95F * opacity * pausedContentOpacity)
            );
         }

         progressY += progressHeight + 4.0F * scale;
      }

      if (showTimes) {
         String comparisonTime;
         if ("Elapsed / Total".equals(musicPlayer.timeMode())) {
            comparisonTime = snapshot.durationSeconds > 0.0 ? formatMediaTime(snapshot.durationSeconds) : "--:--";
         } else {
            comparisonTime = snapshot.durationSeconds > 0.0 ? "-" + formatMediaTime(snapshot.remaining()) : "--:--";
         }

         float timeBaselineY = progressY + 5.5F * scale;
         ClarityDraw.text(
            nanoVgContext,
            "inter-med",
            timeFontSize,
            0.0F,
            withAlpha(mutedRgb, opacity),
            17,
            contentX,
            timeBaselineY,
            formatMediaTime(snapshot.position())
         );
         ClarityDraw.text(
            nanoVgContext,
            "inter-med",
            timeFontSize,
            0.0F,
            withAlpha(mutedRgb, opacity),
            20,
            contentX + textWidth,
            timeBaselineY,
            comparisonTime
         );
      }
   }

   private static void drawKeybindList(long nanoVgContext, float screenWidth, float screenHeight) {
      KeybindList keybindList = KeybindList.instance;
      if (keybindList == null || !keybindList.isEnabled()) {
         return;
      }

      List<KeybindEntry> entries = keybindList.getEntries();
      if (entries.isEmpty() && HudLayout.isEditing()) {
         entries = keybindList.getPreviewEntries();
      }

      int entryCount = entries.size();
      if (entryCount == 0) {
         return;
      }

      float scale = keybindList.getScale();
      float opacity = keybindList.getOpacity();
      float moduleNameFontSize = keybindList.getTextSize() * scale;
      float keyFontSize = Math.max(8.0F, keybindList.getTextSize() - 1.0F) * scale;
      float rowHeight = keybindList.getRowHeight() * scale;
      float rowGap = keybindList.getRowGap() * scale;
      float padding = keybindList.getPadding() * scale;
      boolean showTitle = keybindList.isTitleVisible();
      float titleFontSize = (keybindList.getTextSize() + 1.0F) * scale;
      float titleBlockHeight = showTitle ? titleFontSize + 12.0F * scale : 0.0F;
      String keyStyle = keybindList.getKeyStyle();
      boolean pillStyle = "Pill".equals(keyStyle);
      boolean bracketStyle = "Brackets".equals(keyStyle);
      boolean showStateDot = keybindList.isStateDotVisible();
      boolean dimDisabledEntries = keybindList.isDisabledEntriesDimmed();
      boolean showHoldMode = keybindList.isModeVisible();
      boolean alignKeysRight = !"Left".equals(keybindList.getKeyAlignment());
      boolean useThemeColors = keybindList.isThemeColorsEnabled();
      int accentRgb = ThemeColors.getAccentRgb();
      int moduleNameRgb = useThemeColors ? ThemeColors.getTextRgb() : keybindList.getNameColor();
      int keyRgb = useThemeColors ? accentRgb : keybindList.getKeyColor();
      int mutedRgb = ThemeColors.getMutedRgb();
      int enabledRgb = keybindList.getEnabledColor();
      int disabledRgb = keybindList.getDisabledColor();
      int panelRgb = useThemeColors ? blendRgb(ThemeColors.getSurfaceRgb(), accentRgb, 0.02F) : keybindList.getBackgroundColor();
      int borderRgb = ThemeColors.getBorderRgb();
      float stateDotColumnWidth = showStateDot ? 12.0F * scale : 0.0F;
      float titleToKeyGap = 16.0F * scale;
      String[] displayedKeys = new String[entryCount];
      float[] moduleNameWidths = new float[entryCount];
      float[] holdModeWidths = new float[entryCount];
      float[] keyWidths = new float[entryCount];
      float widestModuleName = 0.0F;
      float widestKey = 0.0F;

      for (int index = 0; index < entryCount; index++) {
         KeybindEntry entry = entries.get(index);
         String keyName = keybindList.isUppercaseKeys() ? entry.key.toUpperCase(Locale.ROOT) : entry.key;
         displayedKeys[index] = bracketStyle ? "[" + keyName + "]" : keyName;
         moduleNameWidths[index] = ClarityDraw.textWidth(nanoVgContext, "inter-med", moduleNameFontSize, 0.0F, entry.moduleName);
         if (showHoldMode && "hold".equals(entry.mode)) {
            holdModeWidths[index] = ClarityDraw.textWidth(nanoVgContext, "inter-med", moduleNameFontSize * 0.8F, 0.0F, " hold");
         }

         float keyTextWidth = ClarityDraw.textWidth(nanoVgContext, "inter-med", keyFontSize, 0.0F, displayedKeys[index]);
         float pillPadding = pillStyle ? 12.0F * scale : 0.0F;
         keyWidths[index] = keyTextWidth + pillPadding;
         widestModuleName = Math.max(widestModuleName, moduleNameWidths[index] + holdModeWidths[index]);
         widestKey = Math.max(widestKey, keyWidths[index]);
      }

      String titleText = keybindList.getTitleText();
      float titleWidth = showTitle ? ClarityDraw.textWidth(nanoVgContext, "inter-sb", titleFontSize, 0.0F, titleText) : 0.0F;
      float contentWidth = stateDotColumnWidth + widestModuleName + titleToKeyGap + widestKey;
      float panelWidth = Math.max(keybindList.getMinWidth() * scale, Math.max(contentWidth, titleWidth) + padding * 2.0F);
      float panelHeight = padding * 2.0F + titleBlockHeight + entryCount * rowHeight + (entryCount - 1) * rowGap;
      float horizontalOffset = keybindList.getXOffset();
      float verticalOffset = keybindList.getYOffset();
      String anchor = keybindList.getAnchor();
      float panelX;
      float panelY;
      switch (anchor) {
         case "Top Right" -> {
            panelX = screenWidth - panelWidth - horizontalOffset;
            panelY = verticalOffset;
         }
         case "Bottom Left" -> {
            panelX = horizontalOffset;
            panelY = screenHeight - panelHeight - verticalOffset;
         }
         case "Bottom Right" -> {
            panelX = screenWidth - panelWidth - horizontalOffset;
            panelY = screenHeight - panelHeight - verticalOffset;
         }
         default -> {
            panelX = horizontalOffset;
            panelY = verticalOffset;
         }
      }

      panelX = Math.round(panelX);
      panelY = Math.round(panelY);
      HudLayout.report("Keybind List", panelX, panelY, panelWidth, panelHeight);
      float panelCornerRadius = keybindList.getCornerRadius() * scale;
      if (keybindList.isBackgroundEnabled()) {
         boolean blurWasDrawn = keybindList.isBlurEnabled()
            && fillBlurRRect(nanoVgContext, panelX, panelY, panelWidth, panelHeight, panelCornerRadius, opacity);
         float backgroundOpacity = (blurWasDrawn ? keybindList.getBlurTint() : keybindList.getBackgroundOpacity()) * opacity;
         ClarityDraw.fillRRect(
            nanoVgContext,
            panelX,
            panelY,
            panelWidth,
            panelHeight,
            panelCornerRadius,
            withAlpha(panelRgb, backgroundOpacity)
         );
         if (keybindList.isBorderEnabled()) {
            ClarityDraw.strokeRRect(
               nanoVgContext,
               panelX,
               panelY,
               panelWidth,
               panelHeight,
               panelCornerRadius,
               1.0F,
               withAlpha(blendRgb(borderRgb, accentRgb, 0.1F), opacity)
            );
         }

         if (keybindList.isHighlightEnabled()) {
            int highlightTargetRgb = ThemeColors.isLight() ? 0 : 16777215;
            int highlightRgb = blendRgb(ThemeColors.getSurfaceRgb(), highlightTargetRgb, 0.12F);
            ClarityDraw.topHighlight(
               nanoVgContext,
               panelX,
               panelY,
               panelWidth,
               panelHeight,
               panelCornerRadius,
               withAlpha(highlightRgb, 0.66F * opacity)
            );
         }
      }

      if (showTitle) {
         float titleBaselineY = panelY + padding + titleFontSize * 0.5F;
         ClarityDraw.text(
            nanoVgContext,
            "inter-sb",
            titleFontSize,
            0.0F,
            withAlpha(keyRgb, opacity),
            17,
            panelX + padding,
            titleBaselineY,
            titleText
         );
         if (keybindList.isTitleDividerVisible()) {
            ClarityDraw.fillRRect(
               nanoVgContext,
               panelX + padding,
               panelY + padding + titleBlockHeight - 5.0F * scale,
               panelWidth - padding * 2.0F,
               1.0F,
               0.5F,
               withAlpha(blendRgb(borderRgb, accentRgb, 0.1F), 0.9F * opacity)
            );
         }
      }

      Set<String> visibleModuleNames = new HashSet<>();
      for (int index = 0; index < entryCount; index++) {
         KeybindEntry entry = entries.get(index);
         visibleModuleNames.add(entry.moduleName);
         float animationTarget = entry.enabled ? 1.0F : 0.0F;
         float currentAnimation = keybindAnimations.getOrDefault(entry.moduleName, animationTarget);
         float entryAnimation = currentAnimation + (animationTarget - currentAnimation) * 0.18F;
         keybindAnimations.put(entry.moduleName, entryAnimation);
         float rowY = panelY + padding + titleBlockHeight + index * (rowHeight + rowGap);
         float rowCenterY = rowY + rowHeight * 0.5F + 0.5F;
         if (keybindList.isRowHighlightEnabled() && entryAnimation > 0.02F) {
            ClarityDraw.fillRRect(
               nanoVgContext,
               panelX + padding * 0.5F,
               rowY,
               panelWidth - padding,
               rowHeight,
               Math.min(panelCornerRadius, rowHeight * 0.4F),
               withAlpha(enabledRgb, 0.1F * entryAnimation * opacity)
            );
         }

         float moduleNameX = panelX + padding;
         if (showStateDot) {
            float dotRadius = 3.5F * scale;
            ClarityDraw.fillRRect(
               nanoVgContext,
               moduleNameX + dotRadius,
               rowCenterY - dotRadius,
               dotRadius * 2.0F,
               dotRadius * 2.0F,
               dotRadius,
               withAlpha(blendRgb(disabledRgb, enabledRgb, entryAnimation), (0.55F + 0.45F * entryAnimation) * opacity)
            );
         }

         float moduleTextX = moduleNameX + stateDotColumnWidth;
         int moduleTextRgb = dimDisabledEntries ? blendRgb(mutedRgb, moduleNameRgb, entryAnimation) : moduleNameRgb;
         ClarityDraw.text(
            nanoVgContext,
            "inter-med",
            moduleNameFontSize,
            0.0F,
            withAlpha(moduleTextRgb, opacity),
            17,
            moduleTextX,
            rowCenterY,
            entry.moduleName
         );
         if (holdModeWidths[index] > 0.0F) {
            ClarityDraw.text(
               nanoVgContext,
               "inter-med",
               moduleNameFontSize * 0.8F,
               0.0F,
               withAlpha(mutedRgb, 0.8F * opacity),
               17,
               moduleTextX + moduleNameWidths[index],
               rowCenterY + 0.5F,
               " hold"
            );
         }

         int entryKeyRgb = dimDisabledEntries
            ? blendRgb(mutedRgb, keyRgb, 0.45F + 0.55F * entryAnimation)
            : keyRgb;
         float rightEdge = panelX + panelWidth - padding;
         float leftKeyColumnX = panelX + padding + stateDotColumnWidth + widestModuleName + titleToKeyGap;
         float keyX = alignKeysRight ? rightEdge - keyWidths[index] : leftKeyColumnX;
         if (pillStyle) {
            float pillHeight = Math.min(rowHeight - 4.0F * scale, keyFontSize + 8.0F * scale);
            float pillY = rowCenterY - pillHeight * 0.5F;
            float pillRadius = Math.min(6.0F * scale, pillHeight * 0.5F);
            ClarityDraw.fillRRect(
               nanoVgContext,
               keyX,
               pillY,
               keyWidths[index],
               pillHeight,
               pillRadius,
               withAlpha(entryKeyRgb, 0.14F * opacity)
            );
            ClarityDraw.strokeRRect(
               nanoVgContext,
               keyX,
               pillY,
               keyWidths[index],
               pillHeight,
               pillRadius,
               1.0F,
               withAlpha(entryKeyRgb, 0.35F * opacity)
            );
            ClarityDraw.text(
               nanoVgContext,
               "inter-med",
               keyFontSize,
               0.0F,
               withAlpha(entryKeyRgb, opacity),
               18,
               keyX + keyWidths[index] * 0.5F,
               rowCenterY,
               displayedKeys[index]
            );
         } else {
            int textAlignment = alignKeysRight ? 20 : 17;
            float keyTextX = alignKeysRight ? rightEdge : leftKeyColumnX;
            ClarityDraw.text(
               nanoVgContext,
               "inter-med",
               keyFontSize,
               0.0F,
               withAlpha(entryKeyRgb, opacity),
               textAlignment,
               keyTextX,
               rowCenterY,
               displayedKeys[index]
            );
         }
      }

      keybindAnimations.keySet().retainAll(visibleModuleNames);
   }

   public static void onContextDestroyed() {
      blurImage = 0;
      blurImageHeight = 0;
      blurImageWidth = 0;
      musicArtImage = 0;
      musicArtVersion = -1;
   }

   private static int backdropImage(long nanoVgContext) {
      int backdropTextureId = BackdropBlur.textureId();
      if (backdropTextureId == 0) {
         return 0;
      } else {
         int backdropWidth = BackdropBlur.width();
         int backdropHeight = BackdropBlur.height();
         if (blurImage != 0 && 0 == backdropTextureId && blurImageWidth == backdropWidth && blurImageHeight == backdropHeight) {
            return blurImage;
         } else {
            if (blurImage != 0) {
               NanoVG.nvgDeleteImage(nanoVgContext, blurImage);
            }

            blurImage = NanoVGGL3.nvglCreateImageFromHandle(nanoVgContext, backdropTextureId, backdropWidth, backdropHeight, 65544);
            blurImageWidth = backdropWidth;
            blurImageHeight = backdropHeight;
            return blurImage;
         }
      }
   }

   private static void statusIcon(
      long nanoVgContext,
      float centerX,
      float centerY,
      float size,
      boolean completed,
      int rgb,
      float opacity,
      float lineScale
   ) {
      ClarityDraw.fillRRect(
         nanoVgContext,
         centerX - size / 2.0F,
         centerY - size / 2.0F,
         size,
         size,
         size / 2.0F,
         withAlpha(rgb, 0.18F * opacity)
      );
      NanoVG.nvgLineCap(nanoVgContext, 1);
      NanoVG.nvgLineJoin(nanoVgContext, 1);
      NanoVG.nvgBeginPath(nanoVgContext);
      if (completed) {
         NanoVG.nvgMoveTo(nanoVgContext, centerX - size * 0.24F, centerY + size * 0.02F);
         NanoVG.nvgLineTo(nanoVgContext, centerX - size * 0.06F, centerY + size * 0.2F);
         NanoVG.nvgLineTo(nanoVgContext, centerX + size * 0.26F, centerY - size * 0.16F);
      } else {
         NanoVG.nvgMoveTo(nanoVgContext, centerX - size * 0.18F, centerY - size * 0.18F);
         NanoVG.nvgLineTo(nanoVgContext, centerX + size * 0.18F, centerY + size * 0.18F);
         NanoVG.nvgMoveTo(nanoVgContext, centerX + size * 0.18F, centerY - size * 0.18F);
         NanoVG.nvgLineTo(nanoVgContext, centerX - size * 0.18F, centerY + size * 0.18F);
      }

      setNvgColor(SCRATCH_COLOR, rgb, opacity);
      NanoVG.nvgStrokeColor(nanoVgContext, SCRATCH_COLOR);
      NanoVG.nvgStrokeWidth(nanoVgContext, Math.max(1.4F, 1.9F * lineScale));
      NanoVG.nvgStroke(nanoVgContext);
   }

   private static void drawNotifications(long nanoVgContext, Minecraft minecraft, float screenWidth, float screenHeight) {
      Notifications notifications = Notifications.instance;
      if (notifications == null || !notifications.isEnabled()) {
         return;
      }

      boolean editingLayout = HudLayout.isEditing();
      List<NotificationEntry> entries = editingLayout ? Notifications.previewEntries() : Notifications.activeEntries();
      if (entries.isEmpty()) {
         return;
      }

      float previewLeft = Float.MAX_VALUE;
      float previewTop = Float.MAX_VALUE;
      float previewRight = -Float.MAX_VALUE;
      float previewBottom = -Float.MAX_VALUE;
      String position = notifications.position();
      boolean centered = position.endsWith("Center");
      boolean alignedRight = position.endsWith("Right");
      boolean alignedBottom = position.startsWith("Bottom");
      String style = notifications.style();
      String animation = notifications.animation();
      boolean compact = notifications.compact();
      boolean showStatusBar = notifications.showStatusBar();
      boolean showProgressBar = notifications.showProgressBar();
      float scale = notifications.scale();
      float notificationOpacity = notifications.opacity();
      float horizontalOffset = notifications.xOffset();
      float verticalOffset = notifications.yOffset();
      int accentRgb = ThemeColors.getAccentRgb();
      boolean useThemeColors = notifications.useThemeColors();
      int enabledRgb = useThemeColors ? accentRgb : notifications.enabledColor();
      int disabledRgb = useThemeColors ? blendRgb(accentRgb, 0, 0.45F) : notifications.disabledColor();
      long currentTimeMillis = System.currentTimeMillis();
      int surfaceRgb = ThemeColors.getSurfaceRgb();
      int borderRgb = ThemeColors.getBorderRgb();
      int textRgb = ThemeColors.getTextRgb();
      boolean isLightTheme = ThemeColors.isLight();
      boolean classicStyle = "Classic".equals(style);
      boolean minimalStyle = "Minimal".equals(style);
      boolean modernStyle = "Modern".equals(style);
      boolean switchStyle = "Switch".equals(style);
      boolean blurStyle = "Blur".equals(style);
      byte blurImageId = blurStyle ? (byte)backdropImage(nanoVgContext) : 0;
      float titleFontSize = (minimalStyle ? 12.0F : 13.0F) * scale;
      float statusFontSize = 11.0F * scale;
      float notificationHeight;
      if (minimalStyle) {
         notificationHeight = 26.0F * scale;
      } else if (switchStyle) {
         notificationHeight = 34.0F * scale;
      } else if (classicStyle) {
         notificationHeight = (compact ? 28.0F : 40.0F) * scale;
      } else {
         notificationHeight = (compact ? 30.0F : 42.0F) * scale;
      }

      float notificationSpacing = (minimalStyle ? 5.0F : 6.0F) * scale;
      boolean showSecondaryStatusLine = !compact && !minimalStyle && !switchStyle;

      for (int reverseIndex = entries.size() - 1, visibleIndex = 0; reverseIndex >= 0; reverseIndex--, visibleIndex++) {
         NotificationEntry entry = entries.get(reverseIndex);
         float ageMillis = (float)(currentTimeMillis - entry.createdAtMillis);
         float entranceProgress = Math.min(1.0F, ageMillis / 220.0F);
         float remainingMillis = (float)entry.durationMillis - ageMillis;
         if (remainingMillis < 260.0F) {
            entranceProgress = Math.min(entranceProgress, Math.max(0.0F, remainingMillis / 260.0F));
         }

         float easedProgress = 1.0F - (1.0F - entranceProgress) * (1.0F - entranceProgress);
         float alpha = easedProgress * notificationOpacity;
         if (alpha <= 0.005F) {
            continue;
         }

         int statusRgb = entry.enabled ? enabledRgb : disabledRgb;
         String status = entry.status;
         float titleWidth = ClarityDraw.textWidth(nanoVgContext, "inter-sb", titleFontSize, 0.0F, entry.title);
         float inlineStatusWidth = ClarityDraw.textWidth(nanoVgContext, "inter-sb", titleFontSize, 0.0F, entry.title + "  " + status);
         float statusWidth = ClarityDraw.textWidth(nanoVgContext, "inter-med", statusFontSize, 0.0F, status);
         float statusBarWidth = notificationHeight - 16.0F * scale;
         float notificationWidth;
         if (minimalStyle) {
            notificationWidth = inlineStatusWidth + 38.0F * scale;
         } else if (switchStyle) {
            notificationWidth = titleWidth + 14.0F * scale + 16.0F * scale + 32.0F * scale + 12.0F * scale;
         } else if (classicStyle) {
            float minimumWidth = (compact ? 110.0F : 150.0F) * scale;
            float textWidth;
            if (showSecondaryStatusLine) {
               textWidth = Math.max(titleWidth, statusWidth);
            } else {
               textWidth = inlineStatusWidth;
            }

            float leadingInset = (showStatusBar ? 24.0F : 12.0F) * scale;
            float contentWidth = textWidth + leadingInset + 14.0F * scale;
            notificationWidth = Math.max(minimumWidth, contentWidth);
         } else {
            float minimumWidth = (compact ? 130.0F : 160.0F) * scale;
            float textWidth;
            if (showSecondaryStatusLine) {
               textWidth = Math.max(titleWidth, statusWidth);
            } else {
               textWidth = inlineStatusWidth;
            }

            float contentWidth = textWidth + 8.0F * scale + statusBarWidth + 9.0F * scale + 14.0F * scale;
            notificationWidth = Math.max(minimumWidth, contentWidth);
         }

         float baseX;
         if (centered) {
            baseX = (screenWidth - notificationWidth) * 0.5F;
         } else if (alignedRight) {
            baseX = screenWidth - notificationWidth - horizontalOffset;
         } else {
            baseX = horizontalOffset;
         }

         float slideDistance = "Slide".equals(animation) ? (1.0F - easedProgress) * 40.0F * scale : 0.0F;
         float animatedXOffset = centered ? 0.0F : slideDistance;
         float panelX = Math.round(baseX + animatedXOffset);
         float stackOffset = visibleIndex * (notificationHeight + notificationSpacing);
         float baseY = alignedBottom
            ? screenHeight - notificationHeight - verticalOffset - stackOffset
            : verticalOffset + stackOffset;
         float animatedYOffset = centered ? slideDistance : 0.0F;
         float panelY = Math.round(baseY + animatedYOffset);
         float centerY = panelY + notificationHeight * 0.5F;
         if (editingLayout) {
            float previewX = Math.round(baseX);
            float previewY = Math.round(baseY);
            previewLeft = Math.min(previewLeft, previewX);
            previewTop = Math.min(previewTop, previewY);
            previewRight = Math.max(previewRight, previewX + notificationWidth);
            previewBottom = Math.max(previewBottom, previewY + notificationHeight);
         }

         if (minimalStyle) {
            float cornerRadius = notificationHeight * 0.5F;
            float backgroundDarken = isLightTheme ? 0.0F : 0.25F;
            int backgroundRgb = blendRgb(surfaceRgb, 0, backgroundDarken);
            ClarityDraw.fillRRect(
               nanoVgContext,
               panelX,
               panelY,
               notificationWidth,
               notificationHeight,
               cornerRadius,
               withAlpha(backgroundRgb, 0.92F * alpha)
            );
            int outlineRgb = blendRgb(borderRgb, statusRgb, 0.25F);
            ClarityDraw.strokeRRect(
               nanoVgContext,
               panelX,
               panelY,
               notificationWidth,
               notificationHeight,
               cornerRadius,
               1.0F,
               withAlpha(outlineRgb, alpha)
            );
            float dotRadius = 4.0F * scale;
            float dotCenterX = panelX + 11.0F * scale;
            ClarityDraw.fillRRect(
               nanoVgContext,
               dotCenterX - dotRadius,
               centerY - dotRadius,
               dotRadius * 2.0F,
               dotRadius * 2.0F,
               dotRadius,
               withAlpha(statusRgb, alpha)
            );
            float textX = panelX + 22.0F * scale;
            float baselineY = centerY - titleFontSize * 0.5F;
            ClarityDraw.text(nanoVgContext, "inter-sb", titleFontSize, 0.0F, withAlpha(textRgb, alpha), 9, textX, baselineY, entry.title);
            float titleAndSpaceWidth = ClarityDraw.textWidth(nanoVgContext, "inter-sb", titleFontSize, 0.0F, entry.title + "  ");
            ClarityDraw.text(
               nanoVgContext,
               "inter-med",
               titleFontSize,
               0.0F,
               withAlpha(statusRgb, alpha),
               9,
               textX + titleAndSpaceWidth,
               baselineY,
               status
            );
            continue;
         }

         float cornerRadius = (switchStyle ? 10.0F : blurStyle ? 12.0F : 10.0F) * scale;
         if (blurStyle) {
            if (blurImageId > 0) {
               try (MemoryStack paintStack = MemoryStack.stackPush()) {
                  NVGPaint imagePaint = NVGPaint.malloc(paintStack);
                  NanoVG.nvgImagePattern(
                     nanoVgContext,
                     0.0F,
                     0.0F,
                     screenWidth,
                     screenHeight,
                     0.0F,
                     blurImageId,
                     alpha,
                     imagePaint
                  );
                  NanoVG.nvgBeginPath(nanoVgContext);
                  NanoVG.nvgRoundedRect(nanoVgContext, panelX, panelY, notificationWidth, notificationHeight, cornerRadius);
                  NanoVG.nvgFillPaint(nanoVgContext, imagePaint);
                  NanoVG.nvgFill(nanoVgContext);
               }

               float blurDarken = isLightTheme ? 0.0F : 0.35F;
               int blurTintRgb = blendRgb(surfaceRgb, 0, blurDarken);
               ClarityDraw.fillRRect(
                  nanoVgContext,
                  panelX,
                  panelY,
                  notificationWidth,
                  notificationHeight,
                  cornerRadius,
                  withAlpha(blurTintRgb, notifications.blurTint() * alpha)
               );
            } else {
               int fallbackBlurRgb = blendRgb(surfaceRgb, 0, 0.2F);
               ClarityDraw.fillRRect(
                  nanoVgContext,
                  panelX,
                  panelY,
                  notificationWidth,
                  notificationHeight,
                  cornerRadius,
                  withAlpha(fallbackBlurRgb, 0.72F * alpha)
               );
            }

            ClarityDraw.strokeRRect(
               nanoVgContext,
               panelX,
               panelY,
               notificationWidth,
               notificationHeight,
               cornerRadius,
               1.0F,
               withAlpha(16777215, 0.16F * alpha)
            );
            ClarityDraw.topHighlight(
               nanoVgContext,
               panelX,
               panelY,
               notificationWidth,
               notificationHeight,
               cornerRadius,
               withAlpha(16777215, 0.22F * alpha)
            );
            ClarityDraw.fillRRectLinear(
               nanoVgContext,
               panelX,
               panelY,
               notificationWidth,
               notificationHeight,
               cornerRadius,
               panelX,
               panelY,
               panelX + notificationWidth * 0.5F,
               panelY,
               withAlpha(statusRgb, 0.16F * alpha),
               withAlpha(statusRgb, 0.0F)
            );
         } else if (modernStyle) {
            int modernBackgroundRgb = blendRgb(surfaceRgb, statusRgb, 0.07F);
            int modernBorderRgb = blendRgb(borderRgb, statusRgb, 0.35F);
            ClarityDraw.fillRRect(
               nanoVgContext,
               panelX,
               panelY,
               notificationWidth,
               notificationHeight,
               cornerRadius,
               withAlpha(modernBackgroundRgb, alpha)
            );
            ClarityDraw.strokeRRect(
               nanoVgContext,
               panelX,
               panelY,
               notificationWidth,
               notificationHeight,
               cornerRadius,
               1.0F,
               withAlpha(modernBorderRgb, alpha)
            );
            ClarityDraw.fillRRectLinear(
               nanoVgContext,
               panelX,
               panelY,
               notificationWidth,
               notificationHeight,
               cornerRadius,
               panelX,
               panelY,
               panelX + notificationWidth * 0.55F,
               panelY,
               withAlpha(statusRgb, 0.2F * alpha),
               withAlpha(statusRgb, 0.0F)
            );
            int highlightTargetRgb = isLightTheme ? 0 : 16777215;
            int highlightRgb = blendRgb(surfaceRgb, highlightTargetRgb, 0.12F);
            ClarityDraw.topHighlight(
               nanoVgContext,
               panelX,
               panelY,
               notificationWidth,
               notificationHeight,
               cornerRadius,
               withAlpha(highlightRgb, 0.5F * alpha)
            );
         } else {
            int backgroundDarken = isLightTheme ? 0 : 16777215;
            int panelBackgroundRgb = blendRgb(surfaceRgb, accentRgb, 0.02F);
            ClarityDraw.fillRRect(
               nanoVgContext,
               panelX,
               panelY,
               notificationWidth,
               notificationHeight,
               cornerRadius,
               withAlpha(panelBackgroundRgb, alpha)
            );
            int panelBorderRgb = blendRgb(borderRgb, accentRgb, 0.1F);
            ClarityDraw.strokeRRect(
               nanoVgContext,
               panelX,
               panelY,
               notificationWidth,
               notificationHeight,
               cornerRadius,
               1.0F,
               withAlpha(panelBorderRgb, alpha)
            );
            int highlightRgb = blendRgb(surfaceRgb, backgroundDarken, 0.12F);
            ClarityDraw.topHighlight(
               nanoVgContext,
               panelX,
               panelY,
               notificationWidth,
               notificationHeight,
               cornerRadius,
               withAlpha(highlightRgb, 0.66F * alpha)
            );
         }

         if (classicStyle) {
            float statusBarInset = (compact ? 7.0F : 10.0F) * scale;
            if (showStatusBar) {
               ClarityDraw.fillRRect(
                  nanoVgContext,
                  panelX + 10.0F * scale,
                  panelY + statusBarInset,
                  4.0F * scale,
                  notificationHeight - statusBarInset * 2.0F,
                  2.0F * scale,
                  withAlpha(statusRgb, alpha)
               );
            }

            float titleX = panelX + (compact ? 24.0F : 12.0F) * scale;
            if (compact) {
               float baselineY = centerY - titleFontSize * 0.5F;
               ClarityDraw.text(nanoVgContext, "inter-sb", titleFontSize, 0.0F, withAlpha(accentRgb, alpha), 9, titleX, baselineY, entry.title);
               float titleAndSpaceWidth = ClarityDraw.textWidth(nanoVgContext, "inter-sb", titleFontSize, 0.0F, entry.title + "  ");
               ClarityDraw.text(
                  nanoVgContext,
                  "inter-med",
                  titleFontSize,
                  0.0F,
                  withAlpha(statusRgb, alpha),
                  9,
                  titleX + titleAndSpaceWidth,
                  baselineY,
                  status
               );
            } else {
               ClarityDraw.text(
                  nanoVgContext,
                  "inter-sb",
                  titleFontSize,
                  0.0F,
                  withAlpha(accentRgb, alpha),
                  9,
                  titleX,
                  panelY + 8.0F * scale,
                  entry.title
               );
               ClarityDraw.text(
                  nanoVgContext,
                  "inter-med",
                  statusFontSize,
                  0.0F,
                  withAlpha(statusRgb, alpha),
                  9,
                  titleX,
                  panelY + 23.0F * scale,
                  status
               );
            }
         } else if (switchStyle) {
            ClarityDraw.text(
               nanoVgContext,
               "inter-sb",
               titleFontSize,
               0.0F,
               withAlpha(textRgb, alpha),
               9,
               panelX + 14.0F * scale,
               centerY - titleFontSize * 0.5F,
               entry.title
            );
            float switchWidth = 32.0F * scale;
            float switchHeight = 18.0F * scale;
            float switchX = panelX + notificationWidth - switchWidth - 12.0F * scale;
            float switchY = centerY - switchHeight * 0.5F;
            float toggleProgress = Math.min(1.0F, ageMillis / 300.0F);
            float easedToggleProgress = 1.0F - (1.0F - toggleProgress) * (1.0F - toggleProgress) * (1.0F - toggleProgress);
            float toggleValue = entry.enabled ? easedToggleProgress : 1.0F - easedToggleProgress;
            int switchBackgroundRgb = blendRgb(blendRgb(borderRgb, 0, 0.1F), statusRgb, toggleValue);
            ClarityDraw.fillRRect(
               nanoVgContext,
               switchX,
               switchY,
               switchWidth,
               switchHeight,
               switchHeight * 0.5F,
               withAlpha(switchBackgroundRgb, alpha)
            );
            float knobSize = switchHeight - 4.0F * scale;
            float knobX = switchX + 2.0F * scale + toggleValue * (switchWidth - switchHeight);
            ClarityDraw.fillRRect(
               nanoVgContext,
               knobX,
               switchY + 2.0F * scale,
               knobSize,
               knobSize,
               knobSize * 0.5F,
               withAlpha(16777215, alpha)
            );
         } else {
            float statusIconX = panelX + 8.0F * scale + statusBarWidth * 0.5F;
            statusIcon(nanoVgContext, statusIconX, centerY, statusBarWidth, entry.enabled, statusRgb, alpha, scale);
            float textX = panelX + 8.0F * scale + statusBarWidth + 9.0F * scale;
            if (compact) {
               float baselineY = centerY - titleFontSize * 0.5F;
               ClarityDraw.text(nanoVgContext, "inter-sb", titleFontSize, 0.0F, withAlpha(textRgb, alpha), 9, textX, baselineY, entry.title);
               float titleAndSpaceWidth = ClarityDraw.textWidth(nanoVgContext, "inter-sb", titleFontSize, 0.0F, entry.title + "  ");
               ClarityDraw.text(
                  nanoVgContext,
                  "inter-med",
                  titleFontSize,
                  0.0F,
                  withAlpha(statusRgb, alpha),
                  9,
                  textX + titleAndSpaceWidth,
                  baselineY,
                  status
               );
            } else {
               ClarityDraw.text(
                  nanoVgContext,
                  "inter-sb",
                  titleFontSize,
                  0.0F,
                  withAlpha(textRgb, alpha),
                  9,
                  textX,
                  panelY + 8.0F * scale,
                  entry.title
               );
               ClarityDraw.text(
                  nanoVgContext,
                  "inter-med",
                  statusFontSize,
                  0.0F,
                  withAlpha(statusRgb, alpha),
                  9,
                  textX,
                  panelY + 24.0F * scale,
                  status
               );
            }
         }

         if (showProgressBar) {
            float remainingRatio = Math.max(0.0F, Math.min(1.0F, remainingMillis / (float)entry.durationMillis));
            float progressHeight = 2.0F * scale;
            float progressX = panelX + cornerRadius * 0.6F;
            float progressWidth = (notificationWidth - cornerRadius * 1.2F) * remainingRatio;
            float progressY = panelY + notificationHeight - progressHeight - 2.0F * scale;
            if (progressWidth > 1.0F) {
               ClarityDraw.fillRRect(
                  nanoVgContext,
                  progressX,
                  progressY,
                  progressWidth,
                  progressHeight,
                  progressHeight * 0.5F,
                  withAlpha(statusRgb, alpha * 0.85F)
               );
            }
         }

      }

      if (editingLayout && previewLeft < previewRight) {
         HudLayout.report("Notifications", previewLeft, previewTop, previewRight - previewLeft, previewBottom - previewTop);
      }
   }

   static float bottomCenterClear(Minecraft minecraft, float canvasWidth) {
      float framebufferToCanvasScale = minecraft.getWindow().getWidth() / Math.max(1.0F, canvasWidth);
      float guiScale = minecraft.getWindow().getGuiScale();
      float canvasScale = guiScale / Math.max(0.01F, framebufferToCanvasScale);
      boolean survivalLikeGameMode = false;
      try {
         survivalLikeGameMode = minecraft.gameMode != null && minecraft.gameMode.canHurtPlayer();
      } catch (Throwable ignored) {
      }

      float reservedHeight = survivalLikeGameMode ? 60.0F : 26.0F;
      return reservedHeight * canvasScale;
   }

   private static void drawTarget(long nanoVgContext, Minecraft minecraft, float screenWidth, float screenHeight) {
      TargetHud targetHud = TargetHud.instance;
      if (targetHud == null || !targetHud.isEnabled() || minecraft.player == null) {
         return;
      }

      LivingEntity target = null;
      try {
         target = (LivingEntity)Modules.aimAssistCurrentTarget();
      } catch (Throwable ignored) {
      }

      boolean hasTarget = target != null;
      boolean editingLayout = HudLayout.isEditing();
      float animationTarget = hasTarget || editingLayout ? 1.0F : 0.0F;
      targetHudAnimation += (animationTarget - targetHudAnimation) * 0.12F;
      if (!hasTarget && !editingLayout && targetHudAnimation < 0.01F) {
         return;
      }

      float opacity = editingLayout ? 1.0F : Math.max(0.0F, Math.min(1.0F, targetHudAnimation));
      String targetName;
      float healthRatio;
      int distanceMeters;
      String gearText;
      boolean showGear;
      boolean showDistance;
      boolean showHealth;
      if (!hasTarget && editingLayout) {
         targetName = "Target";
         healthRatio = 0.7F;
         distanceMeters = 4;
         gearText = "A10  Netherite Sword";
         showGear = targetHud.isGearVisible();
         showDistance = targetHud.isDistanceVisible();
         showHealth = targetHud.isHealthVisible();
      } else if (hasTarget) {
         targetName = target.getName().getString();
         float currentHealth = Math.max(0.0F, target.getHealth());
         float maximumHealth = Math.max(1.0F, target.getMaxHealth());
         healthRatio = Math.max(0.0F, Math.min(1.0F, currentHealth / maximumHealth));
         distanceMeters = (int)minecraft.player.distanceTo(target);
         int armorValue = 0;
         try {
            armorValue = target.getArmorValue();
         } catch (Throwable ignored) {
         }

         String heldItemName = target.getItemInHand(InteractionHand.MAIN_HAND).getHoverName().getString();
         if (heldItemName.length() > 14) {
            heldItemName = heldItemName.substring(0, 14);
         }

         gearText = "A" + armorValue + "  " + heldItemName;
         showGear = targetHud.isGearVisible();
         showDistance = targetHud.isDistanceVisible();
         showHealth = targetHud.isHealthVisible();
         cachedTargetName = targetName;
         cachedTargetHealthRatio = healthRatio;
         cachedTargetDistance = distanceMeters;
         cachedTargetGearText = gearText;
         cachedTargetShowGear = showGear;
         cachedTargetShowDistance = showDistance;
         cachedTargetShowHealth = showHealth;
      } else {
         targetName = cachedTargetName;
         healthRatio = cachedTargetHealthRatio;
         distanceMeters = cachedTargetDistance;
         gearText = cachedTargetGearText;
         showGear = cachedTargetShowGear;
         showDistance = cachedTargetShowDistance;
         showHealth = cachedTargetShowHealth;
      }

      float panelWidth = targetHud.getWidth();
      float panelHeight = 65.0F;
      float horizontalInset = targetHud.getHudX();
      float verticalInset = targetHud.getHudY();
      String anchor = targetHud.getAnchor();
      float panelX;
      float panelY;
      switch (anchor) {
         case "Top Left" -> {
            panelX = horizontalInset;
            panelY = verticalInset;
         }
         case "Top Right" -> {
            panelX = screenWidth - panelWidth - horizontalInset;
            panelY = verticalInset;
         }
         case "Bottom Left" -> {
            panelX = horizontalInset;
            panelY = screenHeight - panelHeight - verticalInset;
         }
         case "Bottom Center" -> {
            panelX = (screenWidth - panelWidth) * 0.5F;
            panelY = screenHeight - panelHeight - bottomCenterClear(minecraft, screenWidth) - verticalInset;
         }
         default -> {
            panelX = screenWidth - panelWidth - horizontalInset;
            panelY = screenHeight - panelHeight - verticalInset;
         }
      }

      boolean anchorOnRight = !anchor.endsWith("Left");
      boolean anchorAtBottom = anchor.startsWith("Bottom");
      boolean bottomCenterAnchor = "Bottom Center".equals(anchor);
      HudLayout.report("Target Hud", Math.round(panelX), Math.round(panelY), panelWidth, panelHeight);
      float horizontalAnimationOffset = bottomCenterAnchor
         ? 0.0F
         : (1.0F - opacity) * (anchorOnRight ? 28.0F : -28.0F);
      float animatedX = Math.round(panelX + horizontalAnimationOffset);
      float verticalAnimationOffset = (1.0F - opacity) * (anchorAtBottom ? 16.0F : -16.0F);
      float animatedY = Math.round(panelY + verticalAnimationOffset);
      int accentRgb = ThemeColors.getAccentRgb();
      int surfaceRgb = blendRgb(ThemeColors.getSurfaceRgb(), accentRgb, 0.02F);
      boolean blurWasDrawn = targetHud.isBlurEnabled()
         && fillBlurRRect(nanoVgContext, animatedX, animatedY, panelWidth, panelHeight, 12.0F, opacity);
      float backgroundOpacity = blurWasDrawn ? targetHud.getBlurTint() * opacity : opacity;
      ClarityDraw.fillRRect(nanoVgContext, animatedX, animatedY, panelWidth, panelHeight, 12.0F, withAlpha(surfaceRgb, backgroundOpacity));
      int borderRgb = blendRgb(ThemeColors.getBorderRgb(), accentRgb, 0.1F);
      ClarityDraw.strokeRRect(
         nanoVgContext,
         animatedX,
         animatedY,
         panelWidth,
         panelHeight,
         12.0F,
         1.0F,
         withAlpha(borderRgb, opacity)
      );
      int highlightTargetRgb = ThemeColors.isLight() ? 0 : 16777215;
      int panelHighlightRgb = blendRgb(ThemeColors.getSurfaceRgb(), highlightTargetRgb, 0.12F);
      ClarityDraw.topHighlight(nanoVgContext, animatedX, animatedY, panelWidth, panelHeight, 12.0F, withAlpha(panelHighlightRgb, 0.66F * opacity));

      float headSize = 34.0F;
      float headX = animatedX + 10.0F;
      float headY = Math.round(animatedY + (panelHeight - headSize) * 0.5F);
      if (hasTarget) {
         drawPlayerHead(nanoVgContext, minecraft, target, headX, headY, headSize);
      } else {
         ClarityDraw.fillRRect(nanoVgContext, headX, headY, headSize, headSize, headSize * 0.22F, withAlpha(1909293, opacity));
      }

      ClarityDraw.strokeRRect(
         nanoVgContext,
         headX,
         headY,
         headSize,
         headSize,
         headSize * 0.22F,
         1.0F,
         withAlpha(ThemeColors.getBorderRgb(), opacity)
      );
      float textX = headX + headSize + 9.0F;
      float distanceRightInset = 10.0F;
      ClarityDraw.text(
         nanoVgContext,
         "inter-sb",
         13.0F,
         0.0F,
         withAlpha(accentRgb, opacity),
         9,
         textX,
         animatedY + 10.0F,
         targetName
      );
      if (showDistance) {
         String distanceLabel = distanceMeters + "m";
         ClarityDraw.text(
            nanoVgContext,
            "inter-med",
            12.0F,
            0.0F,
            withAlpha(ThemeColors.getTextRgb(), opacity),
            12,
            animatedX + panelWidth - distanceRightInset,
            animatedY + 10.5F,
            distanceLabel
         );
      }

      if (showGear) {
         ClarityDraw.text(
            nanoVgContext,
            "inter-med",
            11.0F,
            0.0F,
            withAlpha(ThemeColors.getTextRgb(), opacity),
            9,
            textX,
            animatedY + 29.0F,
            gearText
         );
      }

      if (showHealth) {
         float healthBarY = animatedY + panelHeight - 15.0F;
         float healthBarWidth = Math.max(4.0F, animatedX + panelWidth - distanceRightInset - textX);
         float healthBarHeight = 5.0F;
         setNvgColor(SCRATCH_COLOR, ThemeColors.getBorderRgb(), opacity);
         ClarityDraw.fillRRect(nanoVgContext, textX, healthBarY, healthBarWidth, healthBarHeight, 2.5F, SCRATCH_COLOR);
         int healthRed = Math.round(220.0F - 160.0F * healthRatio);
         int healthGreen = Math.round(60.0F + 160.0F * healthRatio);
         int healthRgb = healthRed << 16 | healthGreen << 8 | 60;
         setNvgColor(SCRATCH_COLOR, healthRgb, opacity);
         ClarityDraw.fillRRect(nanoVgContext, textX, healthBarY, healthBarWidth * healthRatio, healthBarHeight, 2.5F, SCRATCH_COLOR);
         ClarityDraw.strokeRRect(nanoVgContext, textX, healthBarY, healthBarWidth, healthBarHeight, 2.5F, 1.0F, withAlpha(borderRgb, opacity));
         int healthHighlightTargetRgb = ThemeColors.isLight() ? 0 : 16777215;
         int healthHighlightRgb = blendRgb(ThemeColors.getSurfaceRgb(), healthHighlightTargetRgb, 0.2F);
         ClarityDraw.topHighlight(
            nanoVgContext,
            textX,
            healthBarY,
            healthBarWidth,
            healthBarHeight,
            2.5F,
            withAlpha(healthHighlightRgb, 0.66F * opacity)
         );
      }
   }

   private static int ping(Minecraft minecraft) {
      ClientPacketListener connection;
      try {
         connection = minecraft.getConnection();
      } catch (Throwable ignored) {
         return 0;
      }

      if (connection == null || minecraft.player == null) {
         return 0;
      }

      try {
         PlayerInfo playerInfo = connection.getPlayerInfo(minecraft.player.getUUID());
         return playerInfo == null ? 0 : playerInfo.getLatency();
      } catch (Throwable ignored) {
         return 0;
      }
   }

   private static void setNvgColor(NVGColor outputColor, int rgb, float alpha) {
      NanoVG.nvgRGBAf((rgb >> 16 & 0xFF) / 255.0F, (rgb >> 8 & 0xFF) / 255.0F, (rgb & 0xFF) / 255.0F, alpha, outputColor);
   }

   static {
      HUD_ANIMATIONS = new HashMap<>();
      PLAYER_HEAD_IMAGE_CACHE = new HashMap<>();
      keybindAnimations = new HashMap<>();
   }

}
