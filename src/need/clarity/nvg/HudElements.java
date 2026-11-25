package need.clarity.nvg;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.textures.GpuTexture;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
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
import need.clarity.util.OpaqueControlFlow;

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

   private static void drawTracerArrows(long var0, Minecraft var2, float var3, float var4) {
      int var398 = 1404893343;
      var398 = 1990349647;
      if (Tracers.isArrowStyleActive()) {
         var398 = 266800081;
         if (var2.level != null) {
            var398 = 941911086;
            if (var2.player != null) {
               var398 = 1899253582;
               Tracers var19 = Tracers.getInstance();
               int var20 = ClarityImages.get(var0, var19.getArrowTextureKey());
               if (var20 <= 0) {
                  var398 = 1208860021;
                  return;
               }

               var398 = 399414478;
               float var21 = var2.getDeltaTracker().getGameTimeDeltaPartialTick(false);
               Camera var22 = var2.gameRenderer.getMainCamera();
               if (var22 == null) {
                  var398 = 666040799;
                  return;
               }

               var398 = 1822969092;
               Vec3 var23 = ClarityRenderUtils.getCameraPos();
               double var24 = Math.toRadians(var22.yRot());
               double var26 = Math.toRadians(var22.xRot());
               double var28 = Math.cos(var26);
               double var30 = Math.sin(var26);
               double var32 = Math.cos(var24);
               double var34 = Math.sin(var24);
               new Vec3(-var34 * var28, -var30, var32 * var28);
               double var283 = -var32;
               double var348 = 0.0;
               double var371 = -var34;
               Vec3 var112 = new Vec3(var283, var348, var371);
               Vec3 var37 = var112;
               double var289 = -var34 * var30;
               double var375 = var32 * var30;
               Vec3 var113 = new Vec3(var289, var28, var375);
               double var247 = 1.0;
               Vec3 var38 = var113.scale(var247);
               Window var39 = var2.getWindow();
               int var250 = var39.getGuiScaledWidth();
               int var40 = Math.max(1, var250);
               int var252 = var39.getGuiScaledHeight();
               int var41 = Math.max(1, var252);
               float var42 = ((var40 - 15) / 2 + 7.5F) / var40 * var3;
               float var43 = ((var41 - 15) / 2 + 7.5F) / var41 * var4;
               float var44 = var19.getArrowDistance();
               float var45 = var19.getArrowImageScale() * var19.getArrowScale();
               float var46 = var19.getArrowScale();
               Iterator var47 = var19.getHudMarkers(var21).iterator();
               var398 = 831795219;

               label459:
               while (var47.hasNext() != ((831795219 ^ var398) != 0)) {
                  label513: {
                     label501: {
                        label502: {
                           label503: {
                              label504: {
                                 label397:
                                 if (OpaqueControlFlow.transformStateKey(var398) == -1935572839) {
                                    var398 ^= 288855498;
                                    TracerMarker var48 = (TracerMarker)var47.next();
                                    Vec3 var49 = null;
                                    if (OpaqueControlFlow.transformStateKey(var398) != 85798601) {
                                       break label504;
                                    }

                                    var398 ^= 511866580;

                                    label469: {
                                       try {
                                          Vec3 var153 = var2.gameRenderer.projectPointToScreen(var48.pos());
                                          if (OpaqueControlFlow.transformStateKey(var398) != -250701719) {
                                             break label504;
                                          }

                                          var398 ^= 1828825402;
                                          var49 = var153;
                                          if (OpaqueControlFlow.transformStateKey(var398) != -1727802950) {
                                             break label503;
                                          }

                                          var398 ^= 139013850;
                                       } catch (Throwable var404) {
                                          var398 = switch (OpaqueControlFlow.transformStateKey(var398)) {
                                             case -1727802950 -> 525325807;
                                             case -250701719 -> 1917746389;
                                             default -> 0;
                                          };
                                          if (OpaqueControlFlow.transformStateKey(var398) != 1669168834) {
                                             break label504;
                                          }

                                          var398 ^= 675031131;
                                          break label469;
                                       }

                                       if (OpaqueControlFlow.transformStateKey(var398) != -615864470) {
                                          break label504;
                                       }

                                       label440:
                                       while (true) {
                                          switch (OpaqueControlFlow.transformSwitchKey(var398)) {
                                             case 18632674:
                                                var398 ^= 833372860;
                                             case 544935592:
                                                break label440;
                                             case 647256242:
                                                break;
                                             case 1777505897:
                                             default:
                                                break label504;
                                          }
                                       }

                                       try {
                                          if (OpaqueControlFlow.transformSwitchKey(var398) != 249410041) {
                                             throw null;
                                          }

                                          throw new IllegalAccessException();
                                       } catch (IllegalAccessException var403) {
                                          switch (OpaqueControlFlow.transformStateKey(var398)) {
                                             case -1222995277:
                                                var398 = xorStateKeys(var398, 384256795);
                                                break;
                                             case 1445507723:
                                                var398 ^= 180424476;
                                                break;
                                             default:
                                                throw new RuntimeException("Error in hash");
                                          }
                                       }

                                       if (OpaqueControlFlow.transformStateKey(var398) != 2148971) {
                                          break label397;
                                       }

                                       label433:
                                       while (true) {
                                          switch (OpaqueControlFlow.transformSwitchKey(var398)) {
                                             case 168268033:
                                                var398 ^= 72851150;
                                                break label433;
                                             case 537679750:
                                             default:
                                                break label513;
                                             case 805990127:
                                                break;
                                             case 1695217893:
                                                break label433;
                                          }
                                       }
                                    }

                                    double var388;
                                    double var390;
                                    label472: {
                                       if (var49 != null) {
                                          if (OpaqueControlFlow.transformStateKey(var398) != 580664347) {
                                             break label397;
                                          }

                                          var398 ^= 852965430;
                                          double var423;
                                          if (((var423 = var49.z - 0.0) == 0.0 ? 0 : (var423 < 0.0 ? -1 : 1)) > (1451540405 ^ var398)) {
                                             if (OpaqueControlFlow.transformStateKey(var398) != -1272578646) {
                                                break label504;
                                             }

                                             var398 ^= 1723633992;
                                             double var424;
                                             if (((var424 = var49.z - 1.0) == 0.0 ? 0 : (var424 < 0.0 ? -1 : 1)) < (808988413 ^ var398)) {
                                                if (OpaqueControlFlow.transformStateKey(var398) != -2118027287) {
                                                   break label501;
                                                }

                                                var398 ^= 466842377;
                                                if (Double.isFinite(var49.x) != ((736845300 ^ var398) != 0)) {
                                                   if (OpaqueControlFlow.transformStateKey(var398) != 1599795105) {
                                                      break label502;
                                                   }

                                                   var398 ^= 1497998037;
                                                   if (Double.isFinite(var49.y) != ((1923284769 ^ var398) != 0)) {
                                                      if (OpaqueControlFlow.transformStateKey(var398) != -1793591029) {
                                                         break label513;
                                                      }

                                                      var398 ^= 1380762329;
                                                      double var10000 = (var49.x * 0.5 + 0.5) * var3;
                                                      double var54 = (1.0 - (var49.y * 0.5 + 0.5)) * var4;
                                                      double var58 = var10000 - var42;
                                                      double var62 = var54 - var43;
                                                      double var64 = Math.hypot(var58, var62);
                                                      double var425;
                                                      if (((var425 = var64 - 0.25) == 0.0 ? 0 : (var425 < 0.0 ? -1 : 1)) < (552484344 ^ var398)) {
                                                         if (OpaqueControlFlow.transformStateKey(var398) == 124907457) {
                                                            var398 ^= 670741638;
                                                            if (OpaqueControlFlow.transformStateKey(var398) != 950291440) {
                                                               break label513;
                                                            }

                                                            label340:
                                                            while (true) {
                                                               switch (OpaqueControlFlow.transformSwitchKey(var398)) {
                                                                  case 111364082:
                                                                     var398 ^= 1559755138;
                                                                     break label340;
                                                                  case 260762162:
                                                                     break;
                                                                  case 1036753389:
                                                                     break label340;
                                                                  case 1999484437:
                                                                  default:
                                                                     break label503;
                                                               }
                                                            }

                                                            try {
                                                               if (OpaqueControlFlow.transformSwitchKey(var398) != 34140427) {
                                                                  throw null;
                                                               }

                                                               throw new IOException();
                                                            } catch (IOException var399) {
                                                               var398 = switch (OpaqueControlFlow.transformStateKey(var398)) {
                                                                  case -551843870 -> 2056025030;
                                                                  case 340164842 -> 1676137255;
                                                                  default -> throw new RuntimeException("Error in hash");
                                                               };
                                                               if (OpaqueControlFlow.transformStateKey(var398) == 192420305) {
                                                                  var398 = xorStateKeys(var398, 284898089);
                                                                  continue;
                                                               }
                                                               break label513;
                                                            }
                                                         }
                                                         break label397;
                                                      }

                                                      var398 ^= 911856822;
                                                      var388 = var58 / var64;
                                                      var390 = var62 / var64;
                                                      if (OpaqueControlFlow.transformStateKey(var398) != -1245754768) {
                                                         break label397;
                                                      }

                                                      var398 = 18029143 ^ var398;

                                                      try {
                                                         if (OpaqueControlFlow.transformSwitchKey(var398) != 231702692) {
                                                            throw null;
                                                         }

                                                         throw new IOException();
                                                      } catch (IOException var401) {
                                                         switch (OpaqueControlFlow.transformStateKey(var398)) {
                                                            case -1958452910:
                                                               var398 = xorStateKeys(var398, 1659092687);
                                                               break;
                                                            case -1121478456:
                                                               var398 = 607109628 ^ var398;
                                                               break;
                                                            default:
                                                               throw new RuntimeException("Error in hash");
                                                         }
                                                      }

                                                      if (OpaqueControlFlow.transformStateKey(var398) != -1671850199) {
                                                         break label504;
                                                      }

                                                      var398 = xorStateKeys(var398, 524744304);
                                                      break label472;
                                                   }

                                                   var398 ^= 1223835867;
                                                } else {
                                                   var398 = xorStateKeys(var398, 297525774);
                                                }
                                             } else {
                                                label404:
                                                while (true) {
                                                   switch (OpaqueControlFlow.transformSwitchKey(var398)) {
                                                      case 225241906:
                                                         var398 ^= 174625031;
                                                         break label404;
                                                      case 939176433:
                                                         break;
                                                      case 1427694150:
                                                         break label404;
                                                      case 1615754287:
                                                      default:
                                                         do {
                                                            while (OpaqueControlFlow.transformStateKey(var398) != -1958452910) {
                                                            }
                                                         } while (
                                                            OpaqueControlFlow.transformStateKey(var398) != (2103686919 ^ var398)
                                                               || OpaqueControlFlow.transformStateKey(var398) != 1033359097
                                                               || OpaqueControlFlow.transformStateKey(var398) != (1635079501 ^ var398)
                                                         );

                                                         return;
                                                   }
                                                }
                                             }
                                          } else {
                                             var398 ^= 1825833039;
                                          }
                                       } else {
                                          label420:
                                          while (true) {
                                             switch (OpaqueControlFlow.transformSwitchKey(var398)) {
                                                case 30676959:
                                                default:
                                                   break label502;
                                                case 39957214:
                                                   var398 ^= 1577269369;
                                                   break label420;
                                                case 1410156308:
                                                   break;
                                                case 1468751965:
                                                   break label420;
                                             }
                                          }
                                       }

                                       Vec3 var393 = var48.pos().subtract(var23);
                                       double var395 = var393.dot(var37);
                                       double var56 = var393.dot(var38);
                                       double var60 = Math.hypot(var395, var56);
                                       double var426;
                                       if (((var426 = var60 - 1.0E-6) == 0.0 ? 0 : (var426 < 0.0 ? -1 : 1)) < (978370554 ^ var398)) {
                                          if (OpaqueControlFlow.transformStateKey(var398) != -762970159) {
                                             break label504;
                                          }

                                          var398 ^= 1009099749;
                                          if (OpaqueControlFlow.transformStateKey(var398) != 866705656) {
                                             break label503;
                                          }

                                          var398 = xorStateKeys(var398, 1823749670);

                                          try {
                                             if (OpaqueControlFlow.transformSwitchKey(var398) != 248916751) {
                                                throw null;
                                             }

                                             throw new IllegalAccessException();
                                          } catch (IllegalAccessException var402) {
                                             switch (OpaqueControlFlow.transformStateKey(var398)) {
                                                case -1146054301:
                                                   var398 = xorStateKeys(var398, 1629488577);
                                                   break;
                                                case 1443451339:
                                                   var398 = 2090286292 ^ var398;
                                                   break;
                                                default:
                                                   return;
                                             }
                                          }

                                          if (OpaqueControlFlow.transformStateKey(var398) == -1297041560) {
                                             while (true) {
                                                switch (OpaqueControlFlow.transformSwitchKey(var398)) {
                                                   case 189192765:
                                                      var398 ^= 667035390;
                                                   case 538763383:
                                                      continue label459;
                                                   case 742704012:
                                                      break;
                                                   case 2106462998:
                                                   default:
                                                      break label397;
                                                }
                                             }
                                          }
                                          break label397;
                                       }

                                       var398 = xorStateKeys(var398, 2093850781);
                                       var388 = var395 / var60;
                                       var390 = -var56 / var60;
                                       if (OpaqueControlFlow.transformStateKey(var398) != 887683898) {
                                          do {
                                             while (OpaqueControlFlow.transformStateKey(var398) != 887683898) {
                                             }
                                          } while (OpaqueControlFlow.transformStateKey(var398) != (406690094 ^ var398));

                                          throw new RuntimeException("double");
                                       }

                                       var398 = 1783684082 ^ var398;
                                    }

                                    float var422 = (float)Math.atan2(var388, -var390);
                                    double var52 = var44 + var45;
                                    float var343 = (float)(var42 + var388 * var52);
                                    float var363 = (float)(var43 + var390 * var52);
                                    float var381 = var422;
                                    int var383 = var48.argb();
                                    ClarityImages.draw(var0, var20, var343, var363, var46, var381, var383);
                                    if (OpaqueControlFlow.transformStateKey(var398) == 1718494377) {
                                       var398 = 827368885 ^ var398;

                                       try {
                                          if (OpaqueControlFlow.transformSwitchKey(var398) != 157348275) {
                                             throw null;
                                          }

                                          throw new IllegalAccessException();
                                       } catch (IllegalAccessException var400) {
                                          switch (OpaqueControlFlow.transformStateKey(var398)) {
                                             case -320141056:
                                                var398 = xorStateKeys(var398, 58492527);
                                                break;
                                             case 1772541986:
                                                var398 = 1406483531 ^ var398;
                                                break;
                                             default:
                                                return;
                                          }
                                       }

                                       if (OpaqueControlFlow.transformStateKey(var398) != -149996936) {
                                          break label513;
                                       }

                                       while (true) {
                                          switch (OpaqueControlFlow.transformSwitchKey(var398)) {
                                             case 122358431:
                                                break;
                                             case 198553288:
                                                var398 ^= 796251996;
                                                continue label459;
                                             case 1552052414:
                                             default:
                                                break label501;
                                             case 2113786171:
                                                continue label459;
                                          }
                                       }
                                    }
                                    break label504;
                                 }

                                 do {
                                    while (OpaqueControlFlow.transformStateKey(var398) != (1074327262 ^ var398)) {
                                    }
                                 } while (
                                    OpaqueControlFlow.transformStateKey(var398) != (938169556 ^ var398)
                                       || OpaqueControlFlow.transformStateKey(var398) != (2008704089 ^ var398)
                                       || OpaqueControlFlow.transformStateKey(var398) != (1422157109 ^ var398)
                                       || OpaqueControlFlow.transformStateKey(var398) != 580664347
                                       || OpaqueControlFlow.transformStateKey(var398) != (1964380784 ^ var398)
                                       || OpaqueControlFlow.transformStateKey(var398) != -1245754768
                                       || OpaqueControlFlow.transformStateKey(var398) != (169872755 ^ var398)
                                       || OpaqueControlFlow.transformStateKey(var398) != (2062236090 ^ var398)
                                       || OpaqueControlFlow.transformStateKey(var398) != (1640294154 ^ var398)
                                       || OpaqueControlFlow.transformStateKey(var398) != (1506623463 ^ var398)
                                       || OpaqueControlFlow.transformStateKey(var398) != (1529465301 ^ var398)
                                       || OpaqueControlFlow.transformStateKey(var398) != 1698850851
                                       || OpaqueControlFlow.transformStateKey(var398) != (1902119869 ^ var398)
                                 );

                                 return;
                              }

                              do {
                                 while (OpaqueControlFlow.transformStateKey(var398) != (1496352360 ^ var398)) {
                                 }
                              } while (
                                 OpaqueControlFlow.transformStateKey(var398) != (2000713373 ^ var398)
                                    || OpaqueControlFlow.transformStateKey(var398) != 340164842
                                    || OpaqueControlFlow.transformStateKey(var398) != (815745477 ^ var398)
                                    || OpaqueControlFlow.transformStateKey(var398) != (1642419326 ^ var398)
                                    || OpaqueControlFlow.transformStateKey(var398) != (1489807336 ^ var398)
                                    || OpaqueControlFlow.transformStateKey(var398) != (1628661265 ^ var398)
                                    || OpaqueControlFlow.transformStateKey(var398) != (275397304 ^ var398)
                                    || OpaqueControlFlow.transformStateKey(var398) != -615864470
                                    || OpaqueControlFlow.transformStateKey(var398) != (591696783 ^ var398)
                                    || OpaqueControlFlow.transformStateKey(var398) != -1671850199
                                    || OpaqueControlFlow.transformStateKey(var398) != (201753336 ^ var398)
                                    || OpaqueControlFlow.transformStateKey(var398) != (1627401055 ^ var398)
                                    || OpaqueControlFlow.transformStateKey(var398) != (453988469 ^ var398)
                                    || OpaqueControlFlow.transformStateKey(var398) != (816323644 ^ var398)
                                    || OpaqueControlFlow.transformStateKey(var398) != (2137032843 ^ var398)
                                    || OpaqueControlFlow.transformStateKey(var398) != (1709179062 ^ var398)
                                    || OpaqueControlFlow.transformStateKey(var398) != (788411237 ^ var398)
                              );

                              return;
                           }

                           do {
                              while (OpaqueControlFlow.transformStateKey(var398) != -1727802950) {
                              }
                           } while (
                              OpaqueControlFlow.transformStateKey(var398) != (2119700332 ^ var398)
                                 || OpaqueControlFlow.transformStateKey(var398) != 866705656
                                 || OpaqueControlFlow.transformStateKey(var398) != (312346477 ^ var398)
                           );

                           return;
                        }

                        do {
                           while (OpaqueControlFlow.transformStateKey(var398) != (1791173569 ^ var398)) {
                           }
                        } while (OpaqueControlFlow.transformStateKey(var398) != 1599795105 || OpaqueControlFlow.transformStateKey(var398) != (1792177891 ^ var398));

                        return;
                     }

                     do {
                        while (OpaqueControlFlow.transformStateKey(var398) != (1557634267 ^ var398)) {
                        }
                     } while (OpaqueControlFlow.transformStateKey(var398) != -1222995277 || OpaqueControlFlow.transformStateKey(var398) != (1809819312 ^ var398));

                     throw new RuntimeException("double");
                  }

                  do {
                     while (OpaqueControlFlow.transformStateKey(var398) != (1475135257 ^ var398)) {
                     }
                  } while (
                     OpaqueControlFlow.transformStateKey(var398) != (776851966 ^ var398)
                        || OpaqueControlFlow.transformStateKey(var398) != (62047451 ^ var398)
                        || OpaqueControlFlow.transformStateKey(var398) != (1767222843 ^ var398)
                        || OpaqueControlFlow.transformStateKey(var398) != (853611790 ^ var398)
                        || OpaqueControlFlow.transformStateKey(var398) != (1444575393 ^ var398)
                        || OpaqueControlFlow.transformStateKey(var398) != (1941809045 ^ var398)
                        || OpaqueControlFlow.transformStateKey(var398) != (1223044285 ^ var398)
                        || OpaqueControlFlow.transformStateKey(var398) != -149996936
                        || OpaqueControlFlow.transformStateKey(var398) != (1003268059 ^ var398)
                  );

                  return;
               }

               var398 = xorStateKeys(var398, 1622994244);
               return;
            }

            var398 = 320851987;
         } else {
            var398 = 320851987;
         }
      } else {
         var398 = 320851987;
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
      if (mediaSnapshot.active && mediaSnapshot.art != null && musicArtImage > 0) {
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

      if (snapshot.artVersion != musicArtVersion) {
         if (musicArtImage > 0) {
            NanoVG.nvgDeleteImage(nanoVgContext, musicArtImage);
         }

         musicArtImage = 0;
         musicArtVersion = snapshot.artVersion;
         if (snapshot.art != null && snapshot.art.length > 0) {
            try {
               ByteBuffer artBuffer = BufferUtils.createByteBuffer(snapshot.art.length);
               artBuffer.put(snapshot.art).flip();
               int createdImage = NanoVG.nvgCreateImageMem(nanoVgContext, 1, artBuffer);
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
         if (musicPlayer.showSource() && snapshot.app != null && !snapshot.app.isEmpty()) {
            subtitle = subtitle.isEmpty() ? snapshot.app : subtitle + " · " + snapshot.app;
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
                  comparisonTime = snapshot.durSec > 0.0 ? formatMediaTime(snapshot.durSec) : "--:--";
               } else {
                  comparisonTime = snapshot.durSec > 0.0 ? "-" + formatMediaTime(snapshot.remaining()) : "--:--";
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
            float progressRatio = snapshot.durSec > 0.0 ? (float)Math.min(1.0, snapshot.position() / snapshot.durSec) : 0.0F;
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
         float progressRatio = snapshot.durSec > 0.0 ? (float)Math.min(1.0, snapshot.position() / snapshot.durSec) : 0.0F;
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
            comparisonTime = snapshot.durSec > 0.0 ? formatMediaTime(snapshot.durSec) : "--:--";
         } else {
            comparisonTime = snapshot.durSec > 0.0 ? "-" + formatMediaTime(snapshot.remaining()) : "--:--";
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

   private static void drawNotifications(long var0, Minecraft var2, float var3, float var4) {
      Notifications var19 = Notifications.instance;
      if (var19 != null && var19.isEnabled()) {
         boolean var20 = HudLayout.isEditing();
         List var487;
         if (var20) {
            var487 = Notifications.previewEntries();
         } else {
            var487 = Notifications.activeEntries();
         }

         List var21 = var487;
         if (!var487.isEmpty()) {
            float var22 = Float.MAX_VALUE;
            float var23 = Float.MAX_VALUE;
            float var24 = -Float.MAX_VALUE;
            float var25 = -Float.MAX_VALUE;
            String var26 = var19.position();
            boolean var27 = var26.endsWith("Center");
            boolean var28 = var26.endsWith("Right");
            boolean var29 = var26.startsWith("Bottom");
            String var30 = var19.style();
            String var31 = var19.animation();
            boolean var32 = var19.compact();
            boolean var33 = var19.showStatusBar();
            boolean var34 = var19.showProgressBar();
            float var35 = var19.scale();
            float var36 = var19.opacity();
            float var37 = var19.xOffset();
            float var38 = var19.yOffset();
            int var41 = ThemeColors.getAccentRgb();
            boolean var42 = var19.useThemeColors();
            int var485;
            if (var42) {
               var485 = var41;
            } else {
               var485 = var19.enabledColor();
            }

            int var43 = var485;
            int var483;
            if (var42) {
               float var7 = 0.45F;
               var483 = blendRgb(var41, 0, var7);
            } else {
               var483 = var19.disabledColor();
            }

            int var44 = var483;
            long var45 = System.currentTimeMillis();
            int var47 = ThemeColors.getSurfaceRgb();
            int var48 = ThemeColors.getBorderRgb();
            int var49 = ThemeColors.getTextRgb();
            boolean var50 = ThemeColors.isLight();
            boolean var51 = "Classic".equals(var30);
            boolean var52 = "Minimal".equals(var30);
            boolean var53 = "Modern".equals(var30);
            boolean var54 = "Switch".equals(var30);
            boolean var55 = "Blur".equals(var30);
            int var160;
            if (var55) {
               var160 = backdropImage(var0);
            } else {
               var160 = 0;
            }

            byte var56 = (byte)var160;
            float var486;
            if (var52) {
               var486 = 12.0F;
            } else {
               var486 = 13.0F;
            }

            float var57 = var486 * var35;
            float var58 = 11.0F * var35;
            float var1187;
            if (var52) {
               var1187 = 26.0F * var35;
            } else if (var54) {
               var1187 = 34.0F * var35;
            } else if (var51) {
               float var490;
               if (var32) {
                  var490 = 28.0F;
               } else {
                  var490 = 40.0F;
               }

               var1187 = var490 * var35;
            } else {
               float var479;
               if (var32) {
                  var479 = 30.0F;
               } else {
                  var479 = 42.0F;
               }

               var1187 = var479 * var35;
            }

            float var473;
            if (var52) {
               var473 = 5.0F;
            } else {
               var473 = 6.0F;
            }

            float var59 = var473 * var35;
            int var60 = var487.size() - 1;

            for (int var61 = 0; var60 >= 0; var61++) {
               NotificationEntry var62 = (NotificationEntry)var21.get(var60);
               float var63 = (float)(var45 - var62.createdAtMillis);
               float var64 = Math.min(1.0F, var63 / 220.0F);
               float var65 = (float)var62.durationMillis - var63;
               if (var65 < 260.0F) {
                  var64 = Math.min(var64, Math.max(0.0F, var65 / 260.0F));
               }

               float var66 = 1.0F - (1.0F - var64) * (1.0F - var64);
               float var67 = var66 * var36;
               if (!(var67 <= 0.005F)) {
                  boolean var68 = var62.enabled;
                  int var468;
                  if (var68) {
                     var468 = var43;
                  } else {
                     var468 = var44;
                  }

                  String var70 = var62.status;
                  float var71 = ClarityDraw.textWidth(var0, "inter-sb", var57, 0.0F, var62.title);
                  float var72 = ClarityDraw.textWidth(var0, "inter-sb", var57, 0.0F, var62.title + "  " + var70);
                  float var73 = ClarityDraw.textWidth(var0, "inter-med", var58, 0.0F, var70);
                  boolean var484;
                  if (!var32 && !var52 && !var54) {
                     var484 = true;
                  } else {
                     var484 = false;
                  }

                  float var75 = var1187 - 16.0F * var35;
                  float var1188;
                  if (var52) {
                     var1188 = var72 + 38.0F * var35;
                  } else if (var54) {
                     var1188 = var71 + 14.0F * var35 + 16.0F * var35 + 32.0F * var35 + 12.0F * var35;
                  } else if (var51) {
                     float var462;
                     if (var32) {
                        var462 = 110.0F * var35;
                     } else {
                        var462 = 150.0F * var35;
                     }

                     float var622;
                     if (var484) {
                        var622 = Math.max(var71, var73);
                     } else {
                        var622 = var72;
                     }

                     float var737;
                     if (var33) {
                        var737 = 24.0F;
                     } else {
                        var737 = 12.0F;
                     }

                     float var734 = var737 * var35;
                     float var621 = var622 + var734 + 14.0F * var35;
                     var1188 = Math.max(var462, var621);
                  } else {
                     float var455;
                     if (var32) {
                        var455 = 130.0F * var35;
                     } else {
                        var455 = 160.0F * var35;
                     }

                     float var615;
                     if (var484) {
                        var615 = Math.max(var71, var73);
                     } else {
                        var615 = var72;
                     }

                     float var726 = 8.0F * var35;
                     float var614 = var615 + var726 + var75 + 9.0F * var35 + 14.0F * var35;
                     var1188 = Math.max(var455, var614);
                  }

                  float var226;
                  if (var27) {
                     var226 = (var3 - var1188) * 0.5F;
                  } else if (var28) {
                     var226 = var3 - var1188 - var37;
                  } else {
                     var226 = var37;
                  }

                  float var229;
                  if ("Slide".equals(var31)) {
                     var229 = (1.0F - var66) * 40.0F * var35;
                  } else {
                     var229 = 0.0F;
                  }

                  float var602;
                  if (var27) {
                     var602 = 0.0F;
                  } else if (var28) {
                     var602 = var229;
                  } else {
                     var602 = var229;
                  }

                  float var78 = Math.round(var226 + var602);
                  float var79 = var61 * (var1187 + var59);
                  float var239;
                  if (var29) {
                     var239 = var4 - var1187 - var38 - var79;
                  } else {
                     var239 = var38 + var79;
                  }

                  float var598;
                  if (var27) {
                     if (var29) {
                        var598 = var229;
                     } else {
                        var598 = var229;
                     }
                  } else {
                     var598 = 0.0F;
                  }

                  float var81 = Math.round(var239 + var598);
                  float var82 = var81 + var1187 * 0.5F;
                  if (var20) {
                     float var83 = Math.round(var226);
                     float var84 = Math.round(var239);
                     var22 = Math.min(var22, var83);
                     var23 = Math.min(var23, var84);
                     var24 = Math.max(var24, var83 + var1188);
                     var25 = Math.max(var25, var84 + var1187);
                  }

                  if (var52) {
                     float var1190 = var1187 * 0.5F;
                     float var1157;
                     if (var50) {
                        var1157 = 0.0F;
                     } else {
                        var1157 = 0.25F;
                     }

                     int var1032 = withAlpha(blendRgb(var47, 0, var1157), 0.92F * var67);
                     ClarityDraw.fillRRect(var0, var78, var81, var1188, var1187, var1190, var1032);
                     ClarityDraw.strokeRRect(var0, var78, var81, var1188, var1187, var1190, 1.0F, withAlpha(blendRgb(var48, var468, 0.25F), var67));
                     float var1198 = 4.0F * var35;
                     ClarityDraw.fillRRect(
                        var0, var78 + 11.0F * var35 - var1198, var82 - var1198, var1198 * 2.0F, var1198 * 2.0F, var1198, withAlpha(var468, var67)
                     );
                     float var1205 = var82 - var57 * 0.5F;
                     float var1210 = var78 + 22.0F * var35;
                     int var10004 = withAlpha(var49, var67);
                     String var1155 = var62.title;
                     ClarityDraw.text(var0, "inter-sb", var57, 0.0F, var10004, 9, var1210, var1205, var1155);
                     float var1213 = ClarityDraw.textWidth(var0, "inter-sb", var57, 0.0F, var62.title + "  ");
                     var10004 = withAlpha(var468, var67);
                     float var1038 = var1210 + var1213;
                     ClarityDraw.text(var0, "inter-med", var57, 0.0F, var10004, 9, var1038, var1205, var70);
                  } else {
                     float var491;
                     if (var54) {
                        var491 = 10.0F;
                     } else if (var55) {
                        var491 = 12.0F;
                     } else {
                        var491 = 10.0F;
                     }

                     float var1189 = var491 * var35;
                     if (var55) {
                        if (var56 > 0) {
                           MemoryStack var1191 = MemoryStack.stackPush();

                           try {
                              NVGPaint var85 = NVGPaint.malloc(var1191);
                              NanoVG.nvgImagePattern(var0, 0.0F, 0.0F, var3, var4, 0.0F, var56, var67, var85);
                              NanoVG.nvgBeginPath(var0);
                              NanoVG.nvgRoundedRect(var0, var78, var81, var1188, var1187, var1189);
                              NanoVG.nvgFillPaint(var0, var85);
                              NanoVG.nvgFill(var0);
                           } catch (Throwable var1216) {
                              if (var1191 != null) {
                                 try {
                                    var1191.close();
                                 } catch (Throwable var1215) {
                                    var1216.addSuppressed(var1215);
                                 }
                              }

                              throw var1216;
                           }

                           if (var1191 != null) {
                              var1191.close();
                           }

                           float var1105;
                           if (var50) {
                              var1105 = 0.0F;
                           } else {
                              var1105 = 0.35F;
                           }

                           int var979 = withAlpha(blendRgb(var47, 0, var1105), var19.blurTint() * var67);
                           ClarityDraw.fillRRect(var0, var78, var81, var1188, var1187, var1189, var979);
                        } else {
                           float var1138 = 0.2F;
                           ClarityDraw.fillRRect(var0, var78, var81, var1188, var1187, var1189, withAlpha(blendRgb(var47, 0, var1138), 0.72F * var67));
                        }

                        float var1108 = 0.16F * var67;
                        ClarityDraw.strokeRRect(var0, var78, var81, var1188, var1187, var1189, 1.0F, withAlpha(16777215, var1108));
                        float var1046 = 0.22F * var67;
                        ClarityDraw.topHighlight(var0, var78, var81, var1188, var1187, var1189, withAlpha(16777215, var1046));
                        ClarityDraw.fillRRectLinear(
                           var0,
                           var78,
                           var81,
                           var1188,
                           var1187,
                           var1189,
                           var78,
                           var81,
                           var78 + var1188 * 0.5F,
                           var81,
                           withAlpha(var468, 0.16F * var67),
                           withAlpha(var468, 0.0F)
                        );
                     } else if (var53) {
                        ClarityDraw.fillRRect(var0, var78, var81, var1188, var1187, var1189, withAlpha(blendRgb(var47, var468, 0.07F), var67));
                        ClarityDraw.strokeRRect(var0, var78, var81, var1188, var1187, var1189, 1.0F, withAlpha(blendRgb(var48, var468, 0.35F), var67));
                        ClarityDraw.fillRRectLinear(
                           var0,
                           var78,
                           var81,
                           var1188,
                           var1187,
                           var1189,
                           var78,
                           var81,
                           var78 + var1188 * 0.55F,
                           var81,
                           withAlpha(var468, 0.2F * var67),
                           withAlpha(var468, 0.0F)
                        );
                        int var590;
                        if (var50) {
                           var590 = 0;
                        } else {
                           var590 = 16777215;
                        }

                        float var708 = 0.12F;
                        int var1196 = blendRgb(var47, var590, var708);
                        ClarityDraw.topHighlight(var0, var78, var81, var1188, var1187, var1189, withAlpha(var1196, 0.5F * var67));
                     } else {
                        ClarityDraw.fillRRect(var0, var78, var81, var1188, var1187, var1189, withAlpha(blendRgb(var47, var41, 0.02F), var67));
                        ClarityDraw.strokeRRect(var0, var78, var81, var1188, var1187, var1189, 1.0F, withAlpha(blendRgb(var48, var41, 0.1F), var67));
                        int var637;
                        if (var50) {
                           var637 = 0;
                        } else {
                           var637 = 16777215;
                        }

                        float var712 = 0.12F;
                        int var1197 = blendRgb(var47, var637, var712);
                        ClarityDraw.topHighlight(var0, var78, var81, var1188, var1187, var1189, withAlpha(var1197, 0.66F * var67));
                     }

                     if (var51) {
                        float var372;
                        if (var33) {
                           var372 = 24.0F;
                        } else {
                           var372 = 12.0F;
                        }

                        float var1195 = var372 * var35;
                        if (var33) {
                           float var488;
                           if (var32) {
                              var488 = 7.0F * var35;
                           } else {
                              var488 = 10.0F * var35;
                           }

                           ClarityDraw.fillRRect(
                              var0, var78 + 10.0F * var35, var81 + var488, 4.0F * var35, var1187 - var488 * 2.0F, 2.0F * var35, withAlpha(var468, var67)
                           );
                        }

                        if (var32) {
                           float var1204 = var82 - var57 * 0.5F;
                           int var1218 = withAlpha(var41, var67);
                           float var1010 = var78 + var1195;
                           String var1136 = var62.title;
                           ClarityDraw.text(var0, "inter-sb", var57, 0.0F, var1218, 9, var1010, var1204, var1136);
                           float var1209 = ClarityDraw.textWidth(var0, "inter-sb", var57, 0.0F, var62.title + "  ");
                           var1218 = withAlpha(var468, var67);
                           float var1013 = var78 + var1195 + var1209;
                           ClarityDraw.text(var0, "inter-med", var57, 0.0F, var1218, 9, var1013, var1204, var70);
                        } else {
                           int var1220 = withAlpha(var41, var67);
                           float var1006 = var78 + var1195;
                           float var1067 = var81 + 8.0F * var35;
                           String var1131 = var62.title;
                           ClarityDraw.text(var0, "inter-sb", var57, 0.0F, var1220, 9, var1006, var1067, var1131);
                           var1220 = withAlpha(var468, var67);
                           float var1008 = var78 + var1195;
                           float var1070 = var81 + 23.0F * var35;
                           ClarityDraw.text(var0, "inter-med", var58, 0.0F, var1220, 9, var1008, var1070, var70);
                        }
                     } else if (var54) {
                        int var1222 = withAlpha(var49, var67);
                        float var985 = var78 + 14.0F * var35;
                        float var1051 = var82 - var57 * 0.5F;
                        String var1116 = var62.title;
                        ClarityDraw.text(var0, "inter-sb", var57, 0.0F, var1222, 9, var985, var1051, var1116);
                        float var1192 = 32.0F * var35;
                        float var1200 = 18.0F * var35;
                        float var1206 = var78 + var1188 - var1192 - 12.0F * var35;
                        float var87 = var82 - var1200 * 0.5F;
                        float var88 = Math.min(1.0F, var63 / 300.0F);
                        float var1214 = 1.0F - (1.0F - var88) * (1.0F - var88) * (1.0F - var88);
                        float var489;
                        if (var68) {
                           var489 = var1214;
                        } else {
                           var489 = 1.0F - var1214;
                        }

                        float var672 = 0.1F;
                        int var10000 = blendRgb(blendRgb(var48, 0, var672), var468, var489);
                        float var935 = var1200 * 0.5F;
                        int var988 = withAlpha(var10000, var67);
                        ClarityDraw.fillRRect(var0, var1206, var87, var1192, var1200, var935, var988);
                        float var91 = var1200 - 4.0F * var35;
                        float var679 = var1206 + 2.0F * var35 + var489 * (var1192 - var1200);
                        float var759 = var87 + 2.0F * var35;
                        float var937 = var91 * 0.5F;
                        int var991 = withAlpha(16777215, var67);
                        ClarityDraw.fillRRect(var0, var679, var759, var91, var91, var937, var991);
                     } else {
                        float var1194 = var78 + 8.0F * var35 + var75 * 0.5F;
                        statusIcon(var0, var1194, var82, var75, var68, var468, var67, var35);
                        float var1202 = var78 + 8.0F * var35 + var75 + 9.0F * var35;
                        if (var32) {
                           float var1208 = var82 - var57 * 0.5F;
                           int var1223 = withAlpha(var49, var67);
                           String var1119 = var62.title;
                           ClarityDraw.text(var0, "inter-sb", var57, 0.0F, var1223, 9, var1202, var1208, var1119);
                           float var1212 = ClarityDraw.textWidth(var0, "inter-sb", var57, 0.0F, var62.title + "  ");
                           var1223 = withAlpha(var468, var67);
                           float var998 = var1202 + var1212;
                           ClarityDraw.text(var0, "inter-med", var57, 0.0F, var1223, 9, var998, var1208, var70);
                        } else {
                           int var1225 = withAlpha(var49, var67);
                           float var1061 = var81 + 8.0F * var35;
                           String var1124 = var62.title;
                           ClarityDraw.text(var0, "inter-sb", var57, 0.0F, var1225, 9, var1202, var1061, var1124);
                           var1225 = withAlpha(var468, var67);
                           float var1063 = var81 + 24.0F * var35;
                           ClarityDraw.text(var0, "inter-med", var58, 0.0F, var1225, 9, var1202, var1063, var70);
                        }
                     }

                     if (var34) {
                        float var1193 = Math.max(0.0F, Math.min(1.0F, var65 / (float)var62.durationMillis));
                        float var1201 = 2.0F * var35;
                        float var1207 = var78 + var1189 * 0.6F;
                        float var1211 = (var1188 - var1189 * 1.2F) * var1193;
                        if (var1211 > 1.0F) {
                           ClarityDraw.fillRRect(
                              var0, var1207, var81 + var1187 - var1201 - 2.0F * var35, var1211, var1201, var1201 * 0.5F, withAlpha(var468, var67 * 0.85F)
                           );
                        }
                     }
                  }
               }

               var60 += -1;
            }

            if (var20 && var22 < var24) {
               HudLayout.report("Notifications", var22, var23, var24 - var22, var25 - var23);
            }
         }
      }
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   static float bottomCenterClear(Minecraft var0, float var1) {
      int var38 = 452736668;
      var38 = 1180926275;
      float var10000 = var0.getWindow().getWidth() / Math.max(1.0F, var1);
      float var16 = var0.getWindow().getGuiScale();
      float var30 = 0.01F;
      float var35 = var10000;
      float var31 = Math.max(var30, var35);
      float var6 = var16 / var31;
      byte var7 = 0;
      var38 = 855985418;

      label218: {
         label198: {
            label206: {
               label196: {
                  label195: {
                     label194: {
                        label193: {
                           label192: {
                              label191: {
                                 label190: {
                                    byte var28;
                                    label189: {
                                       label188: {
                                          label187: {
                                             label186: {
                                                try {
                                                   if (var0.gameMode != null) {
                                                      var38 = 120171644;
                                                      if (!var0.gameMode.canHurtPlayer()) {
                                                         break label186;
                                                      }

                                                      var38 = 707925830;
                                                      var28 = 1;
                                                      break label188;
                                                   }
                                                } catch (Throwable var43) {
                                                   switch (OpaqueControlFlow.transformStateKey(var38)) {
                                                      case -1742051247:
                                                         break label195;
                                                      case -37741175:
                                                         break label191;
                                                      case 290347649:
                                                         break label194;
                                                      case 961373152:
                                                         break label193;
                                                      case 1368439345:
                                                         break label192;
                                                      case 1871392544:
                                                         break label190;
                                                      default:
                                                         throw new RuntimeException("Error in hash");
                                                   }
                                                }

                                                var38 = 573164368;
                                                break label187;
                                             }

                                             var38 = 573164368;
                                          }

                                          try {
                                             var28 = 0;
                                             var38 = 1069024177;
                                             break label189;
                                          } catch (Throwable var42) {
                                             switch (OpaqueControlFlow.transformStateKey(var38)) {
                                                case -1742051247:
                                                   break label195;
                                                case -37741175:
                                                   break label191;
                                                case 290347649:
                                                   break label194;
                                                case 961373152:
                                                   break label193;
                                                case 1368439345:
                                                   break label192;
                                                case 1871392544:
                                                   break label190;
                                                default:
                                                   throw new RuntimeException("Error in hash");
                                             }
                                          }
                                       }

                                       var38 = 340272027;
                                       var38 = 1894835743;
                                       var38 = 1069024177;
                                    }

                                    try {
                                       var38 = 233924068;
                                       var7 = var28;
                                       var38 = 1322754501;
                                       break label206;
                                    } catch (Throwable var41) {
                                       switch (OpaqueControlFlow.transformStateKey(var38)) {
                                          case -1742051247:
                                             break label195;
                                          case -37741175:
                                             break label191;
                                          case 290347649:
                                             break label194;
                                          case 961373152:
                                             break label193;
                                          case 1368439345:
                                             break label192;
                                          case 1871392544:
                                             break;
                                          default:
                                             throw new RuntimeException("Error in hash");
                                       }
                                    }
                                 }

                                 var38 = xorStateKeys(var38, 501085983);
                                 break label196;
                              }

                              var38 = xorStateKeys(var38, 798265674);
                              break label196;
                           }

                           var38 = 975078845 ^ var38;
                           break label196;
                        }

                        var38 = 386219655 ^ var38;
                        break label196;
                     }

                     var38 = 839211435 ^ var38;
                     break label196;
                  }

                  var38 = 589946865 ^ var38;
               }

               if (OpaqueControlFlow.transformStateKey(var38) != -2124113960) {
                  break label218;
               }

               var38 ^= 1555967576;
               break label198;
            }

            var38 = 1030307419;
            var38 = 899269386;
            var38 = 1284684963;
         }

         float var24 = 22.0F;
         if (var7 != (1284684963 ^ var38)) {
            if (OpaqueControlFlow.transformStateKey(var38) != 1687545114) {
               break label218;
            }

            var38 = 63276993 ^ var38;
            float var33 = 38.0F;
            if (OpaqueControlFlow.transformStateKey(var38) == 2059000594) {
               var38 = xorStateKeys(var38, 647687222);

               label125: {
                  label124: {
                     label123: {
                        try {
                           if (OpaqueControlFlow.transformSwitchKey(var38) != 218020095) {
                              throw null;
                           }
                        } catch (NullPointerException var40) {
                           switch (OpaqueControlFlow.transformStateKey(var38)) {
                              case 1315879587:
                                 break label124;
                              case 1927456576:
                                 break label123;
                              default:
                                 return 0.0F;
                           }
                        }

                        try {
                           throw new IOException();
                        } catch (IOException var39) {
                           switch (OpaqueControlFlow.transformStateKey(var38)) {
                              case 1315879587:
                                 break label124;
                              case 1927456576:
                                 break;
                              default:
                                 return 0.0F;
                           }
                        }
                     }

                     var38 = 257291743 ^ var38;
                     break label125;
                  }

                  var38 = 1757705827 ^ var38;
               }

               if (OpaqueControlFlow.transformStateKey(var38) != 139266488) {
                  do {
                     while (OpaqueControlFlow.transformStateKey(var38) != (1381641312 ^ var38)) {
                     }
                  } while (OpaqueControlFlow.transformStateKey(var38) != 139266488 || OpaqueControlFlow.transformStateKey(var38) != (1607620160 ^ var38));

                  return 0.0F;
               }

               var38 = 1882264054 ^ var38;
               return (var24 + var33) * var6;
            }
         } else {
            var38 = xorStateKeys(var38, 1350175234);
            float var56 = 4.0F;
            if (OpaqueControlFlow.transformStateKey(var38) == -414862072) {
               var38 = 1842349664 ^ var38;
               return (var24 + var56) * var6;
            }
         }

         do {
            while (OpaqueControlFlow.transformStateKey(var38) != (491612170 ^ var38)) {
            }
         } while (
            OpaqueControlFlow.transformStateKey(var38) != (1642312299 ^ var38)
               || OpaqueControlFlow.transformStateKey(var38) != -414862072
               || OpaqueControlFlow.transformStateKey(var38) != (1337417164 ^ var38)
         );

         return 0.0F;
      }

      do {
         while (OpaqueControlFlow.transformStateKey(var38) != (424618162 ^ var38)) {
         }
      } while (
         OpaqueControlFlow.transformStateKey(var38) != (2030600413 ^ var38)
            || OpaqueControlFlow.transformStateKey(var38) != (1422865641 ^ var38)
            || OpaqueControlFlow.transformStateKey(var38) != -673073952
            || OpaqueControlFlow.transformStateKey(var38) != (982559783 ^ var38)
            || OpaqueControlFlow.transformStateKey(var38) != (568608232 ^ var38)
            || OpaqueControlFlow.transformStateKey(var38) != 961373152
            || OpaqueControlFlow.transformStateKey(var38) != (1927286894 ^ var38)
            || OpaqueControlFlow.transformStateKey(var38) != (412062986 ^ var38)
            || OpaqueControlFlow.transformStateKey(var38) != (335895185 ^ var38)
            || OpaqueControlFlow.transformStateKey(var38) != (841806382 ^ var38)
            || OpaqueControlFlow.transformStateKey(var38) != (324188470 ^ var38)
      );

      return 0.0F;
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

   private static int xorStateKeys(int stateKey, int mask) {
      return mask ^ stateKey;
   }
}
