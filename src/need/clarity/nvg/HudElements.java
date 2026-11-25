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
      } else if (KeybindList.a != null && KeybindList.a.isEnabled()) {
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
         drawKeybindList(nanoVgContext, minecraft, screenWidth, screenHeight);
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

      KeybindList keybindList = KeybindList.a;
      if (keybindList != null && keybindList.isEnabled() && keybindList.y() && keybindList.C()) {
         strength = Math.max(strength, keybindList.D());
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

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   private static void drawMusicPlayer(long var0, Minecraft var2, float var3, float var4) {
      int var884 = 1244933222;
      var884 = 2117265694;
      MusicPlayer var20 = MusicPlayer.instance;
      if (var20 == null) {
         var884 = 1752639799;
      } else {
         var884 = 852682127;
         if (var20.isEnabled()) {
            var884 = 183978618;
            MediaBridge$Snapshot var21 = MediaBridge.get();
            boolean var445;
            if (!var21.active) {
               var884 = 2133585786;
               var445 = true;
               var884 = 1742507926;
               var884 = 1430329631;
               var884 = 1641520109;
            } else {
               var884 = 1537558731;
               var445 = false;
               var884 = 1641520109;
            }

            boolean var437;
            label541: {
               label540: {
                  label549: {
                     if (var445) {
                        var884 = 338832631;
                        if (var20.hideWhenIdle()) {
                           var884 = 1135068909;
                           break label549;
                        }

                        var884 = 1448101295;
                     } else {
                        var884 = 1448101295;
                     }

                     if (var445) {
                        var884 = 299189734;
                        break label540;
                     }

                     var884 = 1879733108;
                     if (var21.playing) {
                        var884 = 299189734;
                        break label540;
                     }

                     var884 = 389662239;
                     if (!var20.hideWhenPaused()) {
                        var884 = 299189734;
                        break label540;
                     }

                     var884 = 1135068909;
                  }

                  var437 = false;
                  var884 = 1202049717;
                  break label541;
               }

               var437 = true;
               var884 = 918613550;
               var884 = 788011956;
               var884 = 1202049717;
            }

            boolean var23 = var437;
            if (HudLayout.isEditing()) {
               var884 = 1854260840;
               var23 = true;
               var884 = 1942300120;
            } else {
               var884 = 1942300120;
            }

            float var81 = musicPlayerAnimation;
            float var549;
            if (var23) {
               var884 = 1459087248;
               var549 = 1.0F;
               var884 = 1617395804;
               var884 = 1600265027;
               var884 = 1920354742;
            } else {
               var884 = 1832896952;
               var549 = 0.0F;
               var884 = 1920354742;
            }

            float var7 = musicPlayerAnimation;
            float var451 = (var549 - var7) * 0.18F;
            musicPlayerAnimation = var81 + var451;
            if (musicPlayerAnimation < 0.01F) {
               var884 = 447465049;
               return;
            }

            var884 = 410155692;
            if (var21.artVersion != musicArtVersion) {
               var884 = 147443421;
               if (musicArtImage > 0) {
                  var884 = 81521478;
                  NanoVG.nvgDeleteImage(var0, musicArtImage);
                  var884 = 910263367;
               } else {
                  var884 = 910263367;
               }

               musicArtImage = 0;
               musicArtVersion = var21.artVersion;
               if (var21.art != null) {
                  var884 = 1739468934;
                  label521:
                  if (var21.art.length > 0) {
                     var884 = 2086298412;

                     label518: {
                        label517: {
                           label516: {
                              label515: {
                                 int var436;
                                 label514: {
                                    label551: {
                                       try {
                                          ByteBuffer var24 = BufferUtils.createByteBuffer(var21.art.length);
                                          var24.put(var21.art).flip();
                                          int var25 = NanoVG.nvgCreateImageMem(var0, 1, var24);
                                          if (var25 > 0) {
                                             var884 = 2089059860;
                                             var436 = var25;
                                             break label551;
                                          }
                                       } catch (Throwable var889) {
                                          switch (OpaqueControlFlow.transformStateKey(var884)) {
                                             case -489481885:
                                                break label515;
                                             case -467390301:
                                             case 147633672:
                                             case 1704088195:
                                             default:
                                                break label516;
                                          }
                                       }

                                       var884 = 18454209;

                                       try {
                                          var436 = 0;
                                          var884 = 1823623760;
                                          break label514;
                                       } catch (Throwable var888) {
                                          switch (OpaqueControlFlow.transformStateKey(var884)) {
                                             case -489481885:
                                                break label515;
                                             case -467390301:
                                             case 147633672:
                                             case 1704088195:
                                             default:
                                                break label516;
                                          }
                                       }
                                    }

                                    var884 = 517375758;
                                    var884 = 342786874;
                                    var884 = 1823623760;
                                 }

                                 try {
                                    musicArtImage = var436;
                                    var884 = 1038645158;
                                    break label518;
                                 } catch (Throwable var887) {
                                    switch (OpaqueControlFlow.transformStateKey(var884)) {
                                       case -489481885:
                                          break;
                                       case -467390301:
                                       case 147633672:
                                       case 1704088195:
                                       default:
                                          break label516;
                                    }
                                 }
                              }

                              var884 = 136902599;
                              break label517;
                           }

                           var884 = 136902599;
                        }

                        musicArtImage = 0;
                        var884 = 1693816367;
                        break label521;
                     }

                     var884 = 1196628378;
                     var884 = 604402777;
                     var884 = 1693816367;
                  } else {
                     var884 = 1693816367;
                  }
               } else {
                  var884 = 1693816367;
               }
            } else {
               var884 = 1693816367;
            }

            boolean var26;
            boolean var27;
            boolean var449;
            float var860;
            float var862;
            label487: {
               var860 = var20.scale();
               var862 = var20.opacity() * musicPlayerAnimation;
               var26 = "Compact".equals(var20.layout());
               var27 = var20.useThemeColors();
               if (!var445) {
                  var884 = 1154624506;
                  if (!var21.playing) {
                     var884 = 813623051;
                     var449 = true;
                     var884 = 1553936639;
                     var884 = 727042409;
                     var884 = 613328509;
                     break label487;
                  }

                  var884 = 1154172659;
               } else {
                  var884 = 1154172659;
               }

               var449 = false;
               var884 = 613328509;
            }

            float var443;
            label481: {
               if (var449) {
                  var884 = 1604559438;
                  if (var20.dimWhenPaused()) {
                     var884 = 660621242;
                     var443 = 0.62F;
                     var884 = 1574390822;
                     var884 = 570488249;
                     var884 = 853716455;
                     break label481;
                  }

                  var884 = 1387839088;
               } else {
                  var884 = 1387839088;
               }

               var443 = 1.0F;
               var884 = 853716455;
            }

            int var448;
            if (var27) {
               var884 = 994232277;
               var448 = ThemeColors.getAccentRgb();
               var884 = 87922244;
               var884 = 1036156142;
               var884 = 1811766131;
            } else {
               var884 = 364962670;
               var448 = var20.accentColorRgb();
               var884 = 1811766131;
            }

            int var433;
            if (var27) {
               var884 = 659904919;
               var433 = ThemeColors.getTextRgb();
               var884 = 923498205;
               var884 = 1708482136;
               var884 = 254577153;
            } else {
               var884 = 1818441763;
               var433 = var20.textColorRgb();
               var884 = 254577153;
            }

            int var32 = ThemeColors.getMutedRgb();
            int var446;
            if (var27) {
               var884 = 1758266439;
               var446 = blendRgb(ThemeColors.getSurfaceRgb(), var448, 0.02F);
               var884 = 1458026922;
               var884 = 1811382458;
               var884 = 1542176380;
            } else {
               var884 = 2036892467;
               var446 = var20.backgroundColorRgb();
               var884 = 1542176380;
            }

            int var34 = ThemeColors.getBorderRgb();
            String var35;
            String var36;
            if (var445) {
               var884 = 599052925;
               var35 = "Nothing playing";
               String var430;
               if (var21.error != null) {
                  var884 = 24853171;
                  var430 = var21.error;
                  var884 = 343485528;
                  var884 = 1463246694;
                  var884 = 1492910493;
               } else {
                  var884 = 1153574477;
                  var430 = "Play something in Spotify or SoundCloud";
                  var884 = 1492910493;
               }

               var36 = var430;
               var884 = 1760894085;
               var884 = 1819800160;
               var884 = 979694707;
            } else {
               String var425;
               label472: {
                  var884 = 1481441342;
                  if (var21.title != null) {
                     var884 = 555706622;
                     if (!var21.title.isBlank()) {
                        var884 = 2007950571;
                        var425 = var21.title;
                        var884 = 601751883;
                        break label472;
                     }

                     var884 = 1701992218;
                  } else {
                     var884 = 1701992218;
                  }

                  var425 = "Unknown title";
                  var884 = 1098554005;
                  var884 = 1557218548;
                  var884 = 601751883;
               }

               var35 = var425;
               String var140;
               if (var21.artist == null) {
                  var884 = 180230551;
                  var140 = "";
                  var884 = 1380986709;
                  var884 = 858494573;
                  var884 = 1776737056;
               } else {
                  var884 = 1434862319;
                  var140 = var21.artist;
                  var884 = 1776737056;
               }

               var36 = var140;
               if (var20.showSource()) {
                  var884 = 1335522024;
                  if (var21.app != null) {
                     var884 = 1050783312;
                     if (!var21.app.isEmpty()) {
                        var884 = 1337170919;
                        String var151;
                        if (var140.isEmpty()) {
                           var884 = 139767141;
                           var151 = var21.app;
                           var884 = 439287539;
                           var884 = 197966365;
                           var884 = 1893424785;
                        } else {
                           var884 = 1361884364;
                           var151 = var140 + " · " + var21.app;
                           var884 = 1893424785;
                        }

                        var36 = var151;
                        var884 = 979694707;
                     } else {
                        var884 = 979694707;
                     }
                  } else {
                     var884 = 979694707;
                  }
               } else {
                  var884 = 979694707;
               }
            }

            boolean var442;
            label466: {
               if (var20.showArtist()) {
                  var884 = 553523126;
                  if (!var36.isEmpty()) {
                     var884 = 1319472749;
                     var442 = true;
                     var884 = 404693435;
                     var884 = 1889609834;
                     var884 = 1069585201;
                     break label466;
                  }

                  var884 = 1376485774;
               } else {
                  var884 = 1376485774;
               }

               var442 = false;
               var884 = 1069585201;
            }

            boolean var422;
            label460: {
               if (var20.showProgressBar()) {
                  var884 = 1719930907;
                  if (!var445) {
                     var884 = 186442702;
                     var422 = true;
                     var884 = 840028872;
                     var884 = 304547118;
                     var884 = 1477781532;
                     break label460;
                  }

                  var884 = 2122612738;
               } else {
                  var884 = 2122612738;
               }

               var422 = false;
               var884 = 1477781532;
            }

            boolean var444;
            label454: {
               if (var20.showTimes()) {
                  var884 = 646695919;
                  if (!var445) {
                     var884 = 373649123;
                     var444 = true;
                     var884 = 1253950100;
                     var884 = 1591752222;
                     var884 = 175403974;
                     break label454;
                  }

                  var884 = 1895735449;
               } else {
                  var884 = 1895735449;
               }

               var444 = false;
               var884 = 175403974;
            }

            float var421;
            if (var26) {
               var884 = 1304867168;
               var421 = 8.0F;
               var884 = 1337609163;
               var884 = 769593269;
               var884 = 935843680;
            } else {
               var884 = 693545225;
               var421 = 10.0F;
               var884 = 935843680;
            }

            float var40 = var421 * var860;
            float var420;
            if (var26) {
               var884 = 1137132846;
               var420 = 12.0F;
               var884 = 1380678743;
               var884 = 1761709221;
               var884 = 832650551;
            } else {
               var884 = 1203390780;
               var420 = 13.0F;
               var884 = 832650551;
            }

            float var41 = var420 * var860;
            float var167;
            if (var26) {
               var884 = 2053487664;
               var167 = 10.0F;
               var884 = 1033136681;
               var884 = 1794707590;
               var884 = 1261690718;
            } else {
               var884 = 1970970932;
               var167 = 11.0F;
               var884 = 1261690718;
            }

            float var42 = var167 * var860;
            float var43 = 10.0F * var860;
            float var447;
            if (var26) {
               var884 = 1437266733;
               var447 = 15.0F;
               var884 = 33151536;
               var884 = 1930339269;
               var884 = 1607918064;
            } else {
               var884 = 1059393886;
               var447 = 17.0F;
               var884 = 1607918064;
            }

            float var44 = var447 * var860;
            float var419;
            if (var26) {
               var884 = 1338425989;
               var419 = 13.0F;
               var884 = 368697767;
               var884 = 60015432;
               var884 = 577726065;
            } else {
               var884 = 97747277;
               var419 = 14.0F;
               var884 = 577726065;
            }

            float var45 = var419 * var860;
            float var46 = 3.0F * var860;
            float var863;
            if (var26) {
               float var541;
               label445: {
                  var884 = 298194477;
                  if (!var442) {
                     var884 = 740452430;
                     if (!var444) {
                        var884 = 166627630;
                        var541 = 0.0F;
                        var884 = 20556176;
                        break label445;
                     }

                     var884 = 486328167;
                  } else {
                     var884 = 486328167;
                  }

                  var541 = var45;
                  var884 = 595248399;
                  var884 = 1010866826;
                  var884 = 20556176;
               }

               var863 = var44 + var541;
               var884 = 837821412;
               var884 = 954027893;
               var884 = 106933633;
            } else {
               label553: {
                  var884 = 1787135025;
                  float var551;
                  if (var442) {
                     var884 = 1883234932;
                     var551 = var45;
                     var884 = 1951858081;
                     var884 = 2082428901;
                     var884 = 642100712;
                  } else {
                     var884 = 186745180;
                     var551 = 0.0F;
                     var884 = 642100712;
                  }

                  var863 = var44 + var551;
                  if (!var422) {
                     var884 = 335901006;
                     if (!var444) {
                        var884 = 106933633;
                        break label553;
                     }

                     var884 = 1766067425;
                  } else {
                     var884 = 1766067425;
                  }

                  float var544 = 6.0F * var860;
                  float var627;
                  if (var422) {
                     var884 = 117343083;
                     var627 = var46;
                     var884 = 1675464698;
                     var884 = 1155279974;
                     var884 = 1518966554;
                  } else {
                     var884 = 699973866;
                     var627 = 0.0F;
                     var884 = 1518966554;
                  }

                  float var545 = var544 + var627;
                  float var622;
                  if (var444) {
                     var884 = 821611128;
                     float var625;
                     if (var422) {
                        var884 = 555082176;
                        var625 = 4.0F * var860;
                        var884 = 1045080624;
                        var884 = 1923228876;
                        var884 = 738789883;
                     } else {
                        var884 = 1745233050;
                        var625 = 0.0F;
                        var884 = 738789883;
                     }

                     float var658 = 11.0F * var860;
                     var622 = var625 + var658;
                     var884 = 310777252;
                     var884 = 182626322;
                     var884 = 965620290;
                  } else {
                     var884 = 381414491;
                     var622 = 0.0F;
                     var884 = 965620290;
                  }

                  float var546 = var545 + var622;
                  var863 += var546;
                  var884 = 106933633;
               }
            }

            float var440;
            if (var20.showArt()) {
               var884 = 280315754;
               if (var26) {
                  var884 = 1303641887;
                  var440 = Math.max(30.0F * var860, var863);
                  var884 = 286299121;
                  var884 = 1895520870;
                  var884 = 444542272;
               } else {
                  var884 = 733938922;
                  var440 = Math.max(44.0F * var860, var863);
                  var884 = 1030469753;
                  var884 = 1522689919;
                  var884 = 444542272;
               }
            } else {
               var884 = 1536215566;
               var440 = 0.0F;
               var884 = 444542272;
            }

            float var48;
            float var49;
            float var189;
            float var550;
            label432: {
               var48 = Math.max(var440, var863);
               var49 = var20.width() * var860;
               var189 = var40 * 2.0F + var48;
               if (var26) {
                  var884 = 1062818386;
                  if (var422) {
                     var884 = 937487055;
                     var550 = 4.0F * var860;
                     var884 = 1632583849;
                     var884 = 1200084981;
                     var884 = 1755654862;
                     break label432;
                  }

                  var884 = 552680747;
               } else {
                  var884 = 552680747;
               }

               var550 = 0.0F;
               var884 = 1755654862;
            }

            float var50 = var189 + var550;
            float var51 = var20.xOffset();
            float var52 = var20.yOffset();
            String var53 = var20.anchor();
            byte var54 = -1;
            int var886 = var53.hashCode() ^ 1755654862;
            switch (OpaqueControlFlow.transformSwitchKey(var886)) {
               case 20545908:
                  var884 = 1022529532;
                  if (var53.equals("Bottom Left")) {
                     var884 = 239776213;
                     var54 = 1;
                     var884 = 1558520043;
                     var884 = 1452391216;
                     var884 = 1484968777;
                  } else {
                     var884 = 1484968777;
                  }
                  break;
               case 155143395:
                  var884 = 2096786121;
                  if (var53.equals("Bottom Right")) {
                     var884 = 1919812904;
                     var54 = 2;
                     var884 = 1484968777;
                  } else {
                     var884 = 1484968777;
                  }
                  break;
               case 192061473:
                  var884 = 1820900468;
                  if (var53.equals("Top Right")) {
                     var884 = 1190518486;
                     var54 = 0;
                     var884 = 863388750;
                     var884 = 608619470;
                     var884 = 1484968777;
                  } else {
                     var884 = 1484968777;
                  }
                  break;
               default:
                  var884 = 1484968777;
            }

            var886 = var54 ^ 1484968777;
            float var865;
            float var867;
            switch (OpaqueControlFlow.transformSwitchKey(var886)) {
               case 192750041:
                  var884 = 2015057937;
                  var865 = var51;
                  var867 = var4 - var50 - var52;
                  var884 = 1775469783;
                  var884 = 874859595;
                  var884 = 1634982029;
                  break;
               case 192750047:
                  var884 = 63461006;
                  var865 = var3 - var49 - var51;
                  var867 = var52;
                  var884 = 1078672878;
                  var884 = 1558917500;
                  var884 = 1634982029;
                  break;
               case 192750051:
                  var884 = 1408029600;
                  var865 = var3 - var49 - var51;
                  var867 = var4 - var50 - var52;
                  var884 = 1314839263;
                  var884 = 1454405430;
                  var884 = 1634982029;
                  break;
               default:
                  var884 = 1110682804;
                  var865 = var51;
                  var867 = var52;
                  var884 = 1634982029;
            }

            float var864 = Math.round(var865);
            float var866 = Math.round(var867);
            HudLayout.report("Music Player", var864, var866, var49, var50);
            float var868 = var20.cornerRadius() * var860;
            if (var20.backgroundEnabled()) {
               boolean var229;
               label423: {
                  var884 = 1658528796;
                  if (var20.blurEnabled()) {
                     var884 = 221893719;
                     if (fillBlurRRect(var0, var864, var866, var49, var50, var868, var862)) {
                        var884 = 2140205607;
                        var229 = true;
                        var884 = 406785892;
                        var884 = 439907513;
                        var884 = 1689703528;
                        break label423;
                     }

                     var884 = 1649073125;
                  } else {
                     var884 = 1649073125;
                  }

                  var229 = false;
                  var884 = 1689703528;
               }

               float var822;
               if (var229) {
                  var884 = 749276905;
                  var822 = var20.blurTint();
                  var884 = 401840273;
                  var884 = 1910296404;
                  var884 = 348066590;
               } else {
                  var884 = 903599418;
                  var822 = var20.backgroundOpacity();
                  var884 = 348066590;
               }

               float var790 = var822 * var862;
               int var757 = withAlpha(var446, var790);
               ClarityDraw.fillRRect(var0, var864, var866, var49, var50, var868, var757);
               if (var20.borderEnabled()) {
                  var884 = 370052046;
                  ClarityDraw.strokeRRect(var0, var864, var866, var49, var50, var868, 1.0F, withAlpha(blendRgb(var34, var448, 0.1F), var862));
                  var884 = 346700305;
               } else {
                  var884 = 346700305;
               }

               if (var20.highlightEnabled()) {
                  var884 = 1503494834;
                  int var238 = ThemeColors.getSurfaceRgb();
                  int var529;
                  if (ThemeColors.isLight()) {
                     var884 = 1921196697;
                     var529 = 0;
                     var884 = 1416016671;
                     var884 = 31023838;
                     var884 = 1019061456;
                  } else {
                     var884 = 2134438344;
                     var529 = 16777215;
                     var884 = 1019061456;
                  }

                  float var560 = 0.12F;
                  int var760 = withAlpha(blendRgb(var238, var529, var560), 0.66F * var862);
                  ClarityDraw.topHighlight(var0, var864, var866, var49, var50, var868, var760);
                  var884 = 2049373646;
               } else {
                  var884 = 2049373646;
               }
            } else {
               var884 = 2049373646;
            }

            float var870 = var864 + var40;
            float var871 = var866 + var40;
            if (var440 > 0.0F) {
               var884 = 1853149925;
               float var10000 = Math.min(var868 * 0.7F, var440 * 0.22F);
               float var564 = var864 + var40;
               float var635 = var871 + (var48 - var440) * 0.5F;
               float var699 = var10000;
               float var827 = var862 * var443;
               drawMusicArt(var0, var564, var635, var440, var699, var21, var446, var448, var827, var449);
               float var566;
               if (var26) {
                  var884 = 621490496;
                  var566 = 8.0F;
                  var884 = 1385803495;
                  var884 = 1356318727;
                  var884 = 535358702;
               } else {
                  var884 = 1606663915;
                  var566 = 10.0F;
                  var884 = 535358702;
               }

               float var567 = var566 * var860;
               float var490 = var440 + var567;
               var870 += var490;
               var884 = 1451506775;
            } else {
               var884 = 1451506775;
            }

            float var872 = var864 + var49 - var40 - var870;
            float var57 = var871 + (var48 - var863) * 0.5F;
            drawOverflowText(var0, "inter-sb", var41, withAlpha(var433, var862 * var443), var870, var57 + var44 * 0.5F, var872, var44, var35, var20.scrollLongTitles());
            if (var26) {
               var884 = 286985908;
               float var874 = var57 + var44 + var45 * 0.5F;
               String var876 = null;
               if (var444) {
                  var884 = 500626536;
                  String var383;
                  if ("Elapsed / Total".equals(var20.timeMode())) {
                     var884 = 1799993899;
                     if (var21.durSec > 0.0) {
                        var884 = 1625563493;
                        var383 = formatMediaTime(var21.durSec);
                        var884 = 423871841;
                        var884 = 1469597362;
                        var884 = 782350390;
                     } else {
                        var884 = 741243153;
                        var383 = "--:--";
                        var884 = 2077916851;
                        var884 = 1982806532;
                        var884 = 782350390;
                     }
                  } else {
                     var884 = 1836029864;
                     if (var21.durSec > 0.0) {
                        var884 = 396198252;
                        var383 = "-" + formatMediaTime(var21.remaining());
                        var884 = 1564967476;
                        var884 = 507582073;
                        var884 = 782350390;
                     } else {
                        var884 = 1002707197;
                        var383 = "--:--";
                        var884 = 782350390;
                     }
                  }

                  var876 = formatMediaTime(var21.position()) + " / " + var383;
                  var884 = 1891670102;
               } else {
                  var884 = 1891670102;
               }

               float var379;
               if (var876 != null) {
                  var884 = 330154185;
                  var379 = ClarityDraw.textWidth(var0, "inter-med", var43, 0.0F, var876);
                  var884 = 715931638;
                  var884 = 149229757;
                  var884 = 1105529514;
               } else {
                  var884 = 886869695;
                  var379 = 0.0F;
                  var884 = 1105529514;
               }

               if (var442) {
                  var884 = 2039758512;
                  float var344 = 10.0F;
                  float var626;
                  if (var379 > 0.0F) {
                     var884 = 398085709;
                     var626 = var379 + 8.0F * var860;
                     var884 = 1460457084;
                     var884 = 782077535;
                     var884 = 2077862288;
                  } else {
                     var884 = 1859934585;
                     var626 = 0.0F;
                     var884 = 2077862288;
                  }

                  float var518 = var872 - var626;
                  float var880 = Math.max(var344, var518);
                  ClarityDraw.text(var0, "inter-med", var42, 0.0F, withAlpha(var32, var862), 17, var870, var874, ellipsizeText(var0, "inter-med", var42, var36, var880));
                  var884 = 1348963993;
               } else {
                  var884 = 1348963993;
               }

               if (var876 != null) {
                  var884 = 1109430473;
                  ClarityDraw.text(var0, "inter-med", var43, 0.0F, withAlpha(var32, var862), 20, var864 + var49 - var40, var874, var876);
                  var884 = 110462772;
               } else {
                  var884 = 110462772;
               }

               if (var422) {
                  var884 = 244377673;
                  float var881 = var864 + var40;
                  float var62 = var49 - var40 * 2.0F;
                  float var63 = var866 + var50 - var40 * 0.5F - var46 * 0.5F - 1.0F;
                  float var439;
                  if (var21.durSec > 0.0) {
                     var884 = 496125593;
                     var439 = (float)Math.min(1.0, var21.position() / var21.durSec);
                     var884 = 949419824;
                     var884 = 561721722;
                     var884 = 2009919209;
                  } else {
                     var884 = 1212891648;
                     var439 = 0.0F;
                     var884 = 2009919209;
                  }

                  ClarityDraw.fillRRect(var0, var881, var63, var62, var46 * 0.8F, var46 * 0.4F, withAlpha(blendRgb(var34, var433, 0.15F), 0.9F * var862));
                  if (var439 > 0.0F) {
                     var884 = 801438434;
                     ClarityDraw.fillRRect(var0, var881, var63, Math.max(var46, var62 * var439), var46 * 0.8F, var46 * 0.4F, withAlpha(var448, var862 * var443));
                     var884 = 1141959485;
                  } else {
                     var884 = 1141959485;
                  }
               } else {
                  var884 = 1141959485;
               }

               return;
            }

            var884 = 1636540547;
            float var58 = var57 + var44;
            if (var442) {
               var884 = 2132456004;
               ClarityDraw.text(
                  var0, "inter-med", var42, 0.0F, withAlpha(var32, var862), 17, var870, var58 + var45 * 0.5F, ellipsizeText(var0, "inter-med", var42, var36, var872)
               );
               var58 += var45;
               var884 = 140804106;
            } else {
               var884 = 140804106;
            }

            if (!var422) {
               var884 = 915086902;
               if (!var444) {
                  var884 = 233173541;
                  return;
               }

               var884 = 955456579;
            } else {
               var884 = 955456579;
            }

            float var873 = var58 + 6.0F * var860;
            if (var422) {
               var884 = 2140913342;
               float var281;
               if (var21.durSec > 0.0) {
                  var884 = 514458321;
                  var281 = (float)Math.min(1.0, var21.position() / var21.durSec);
                  var884 = 980197535;
                  var884 = 1841848040;
                  var884 = 603625682;
               } else {
                  var884 = 1083298824;
                  var281 = 0.0F;
                  var884 = 603625682;
               }

               ClarityDraw.fillRRect(var0, var870, var873, var872, var46, var46 * 0.5F, withAlpha(blendRgb(var34, var433, 0.15F), 0.9F * var862));
               if (var281 > 0.0F) {
                  var884 = 469884215;
                  float var60 = Math.max(var46, var872 * var281);
                  ClarityDraw.fillRRect(var0, var870, var873, var60, var46, var46 * 0.5F, withAlpha(var448, var862 * var443));
                  float var61 = var46 * 0.95F;
                  ClarityDraw.fillRRect(
                     var0, var870 + var60 - var61, var873 + var46 * 0.5F - var61, var61 * 2.0F, var61 * 2.0F, var61, withAlpha(var433, 0.95F * var862 * var443)
                  );
                  var884 = 79813628;
               } else {
                  var884 = 79813628;
               }

               var873 += var46 + 4.0F * var860;
               var884 = 1069305741;
            } else {
               var884 = 1069305741;
            }

            if (var444) {
               var884 = 1165570184;
               String var441;
               if ("Elapsed / Total".equals(var20.timeMode())) {
                  var884 = 106568521;
                  if (var21.durSec > 0.0) {
                     var884 = 462717517;
                     var441 = formatMediaTime(var21.durSec);
                     var884 = 800328012;
                     var884 = 218089699;
                     var884 = 1472377006;
                  } else {
                     var884 = 222708354;
                     var441 = "--:--";
                     var884 = 276869135;
                     var884 = 488129368;
                     var884 = 1472377006;
                  }
               } else {
                  var884 = 923263399;
                  if (var21.durSec > 0.0) {
                     var884 = 609969411;
                     var441 = "-" + formatMediaTime(var21.remaining());
                     var884 = 102846185;
                     var884 = 802605721;
                     var884 = 1472377006;
                  } else {
                     var884 = 539318012;
                     var441 = "--:--";
                     var884 = 1472377006;
                  }
               }

               float var877 = var873 + 5.5F * var860;
               ClarityDraw.text(var0, "inter-med", var43, 0.0F, withAlpha(var32, var862), 17, var870, var877, formatMediaTime(var21.position()));
               ClarityDraw.text(var0, "inter-med", var43, 0.0F, withAlpha(var32, var862), 20, var870 + var872, var877, var441);
               var884 = 233173541;
            } else {
               var884 = 233173541;
            }

            return;
         }

         var884 = 1752639799;
      }

      musicPlayerAnimation = 0.0F;
   }

   private static void drawKeybindList(long var0, Minecraft var2, float var3, float var4) {
      KeybindList var16 = KeybindList.a;
      if (var16 != null && var16.isEnabled()) {
         List var17 = var16.M();
         if (var17.isEmpty() && HudLayout.isEditing()) {
            var17 = var16.L();
         }

         int var18 = var17.size();
         if (var18 != 0) {
            float var19 = var16.d();
            float var20 = var16.e();
            float var21 = var16.f() * var19;
            float var22 = Math.max(8.0F, var16.f() - 1.0F) * var19;
            float var23 = var16.g() * var19;
            float var24 = var16.h() * var19;
            float var25 = var16.i() * var19;
            boolean var26 = var16.o();
            float var27 = (var16.f() + 1.0F) * var19;
            float var353;
            if (var26) {
               var353 = var27 + 12.0F * var19;
            } else {
               var353 = 0.0F;
            }

            float var28 = var353;
            String var29 = var16.r();
            boolean var30 = "Pill".equals(var29);
            boolean var31 = "Brackets".equals(var29);
            boolean var32 = var16.v();
            boolean var33 = var16.x();
            boolean var34 = var16.u();
            boolean var127;
            if (!"Left".equals(var16.t())) {
               var127 = true;
            } else {
               var127 = false;
            }

            boolean var35 = var127;
            boolean var36 = var16.F();
            int var37 = ThemeColors.getAccentRgb();
            int var132;
            if (var36) {
               var132 = ThemeColors.getTextRgb();
            } else {
               var132 = var16.G();
            }

            int var38 = var132;
            int var355;
            if (var36) {
               var355 = var37;
            } else {
               var355 = var16.H();
            }

            int var39 = var355;
            int var40 = ThemeColors.getMutedRgb();
            int var41 = var16.J();
            int var42 = var16.K();
            int var142;
            if (var36) {
               var142 = blendRgb(ThemeColors.getSurfaceRgb(), var37, 0.02F);
            } else {
               var142 = var16.I();
            }

            int var44 = ThemeColors.getBorderRgb();
            String[] var45 = new String[var18];
            float[] var46 = new float[var18];
            float[] var47 = new float[var18];
            float[] var48 = new float[var18];
            float var49 = 0.0F;
            float var50 = 0.0F;
            float var354;
            if (var32) {
               var354 = 12.0F * var19;
            } else {
               var354 = 0.0F;
            }

            float var51 = var354;

            for (int var52 = 0; var52 < var18; var52++) {
               KeybindEntry var53 = (KeybindEntry)var17.get(var52);
               String var164;
               if (var16.s()) {
                  var164 = var53.b.toUpperCase(Locale.ROOT);
               } else {
                  var164 = var53.b;
               }

               String var483;
               if (var31) {
                  var483 = "[" + var164 + "]";
               } else {
                  var483 = var164;
               }

               var45[var52] = var483;
               var46[var52] = ClarityDraw.textWidth(var0, "inter-med", var21, 0.0F, var53.a);
               float var474;
               if (var34 && "hold".equals(var53.c)) {
                  var474 = ClarityDraw.textWidth(var0, "inter-med", var21 * 0.8F, 0.0F, " hold");
               } else {
                  var474 = 0.0F;
               }

               var47[var52] = var474;
               float var477 = ClarityDraw.textWidth(var0, "inter-med", var22, 0.0F, var45[var52]);
               float var536;
               if (var30) {
                  var536 = 12.0F * var19;
               } else {
                  var536 = 0.0F;
               }

               float var478 = var477 + var536;
               var48[var52] = var478;
               var49 = Math.max(var49, var46[var52] + var47[var52]);
               var50 = Math.max(var50, var48[var52]);
            }

            float var777 = 16.0F * var19;
            String var778 = var16.p();
            float var180;
            if (var26) {
               var180 = ClarityDraw.textWidth(var0, "inter-sb", var27, 0.0F, var778);
            } else {
               var180 = 0.0F;
            }

            float var55 = Math.max(var16.j() * var19, Math.max(var354 + var49 + var777 + var50, var180) + var25 * 2.0F);
            float var56 = var25 * 2.0F + var353 + var18 * var23 + (var18 - 1) * var24;
            float var57 = var16.b();
            float var58 = var16.c();
            String var59 = var16.a();
            byte var60 = -1;
            int var796 = var59.hashCode() ^ 1912587578;
            switch (OpaqueControlFlow.transformSwitchKey(var796)) {
               case 3299009:
                  if (var59.equals("Bottom Left")) {
                     var60 = 1;
                  }
                  break;
               case 153148234:
                  if (var59.equals("Bottom Right")) {
                     var60 = 2;
                  }
                  break;
               case 196122032:
                  if (var59.equals("Top Right")) {
                     var60 = 0;
                  }
            }

            var796 = var60 ^ 824610327;
            float var781;
            float var783;
            switch (OpaqueControlFlow.transformSwitchKey(var796)) {
               case 255492714:
                  var781 = var3 - var55 - var57;
                  var783 = var58;
                  break;
               case 255492716:
                  var781 = var57;
                  var783 = var4 - var56 - var58;
                  break;
               case 255492718:
                  var781 = var3 - var55 - var57;
                  var783 = var4 - var56 - var58;
                  break;
               default:
                  var781 = var57;
                  var783 = var58;
            }

            float var780 = Math.round(var781);
            float var782 = Math.round(var783);
            HudLayout.report("Keybind List", var780, var782, var55, var56);
            float var784 = var16.k() * var19;
            if (var16.y()) {
               boolean var226;
               if (var16.C() && fillBlurRRect(var0, var780, var782, var55, var56, var784, var20)) {
                  var226 = true;
               } else {
                  var226 = false;
               }

               float var710;
               if (var226) {
                  var710 = var16.E();
               } else {
                  var710 = var16.z();
               }

               float var711 = var710 * var20;
               int var675 = withAlpha(var142, var711);
               ClarityDraw.fillRRect(var0, var780, var782, var55, var56, var784, var675);
               if (var16.A()) {
                  ClarityDraw.strokeRRect(var0, var780, var782, var55, var56, var784, 1.0F, withAlpha(blendRgb(var44, var37, 0.1F), var20));
               }

               if (var16.B()) {
                  int var235 = ThemeColors.getSurfaceRgb();
                  int var408;
                  if (ThemeColors.isLight()) {
                     var408 = 0;
                  } else {
                     var408 = 16777215;
                  }

                  float var497 = 0.12F;
                  int var678 = withAlpha(blendRgb(var235, var408, var497), 0.66F * var20);
                  ClarityDraw.topHighlight(var0, var780, var782, var55, var56, var784, var678);
               }
            }

            if (var26) {
               float var786 = var782 + var25 + var27 * 0.5F;
               int var10004 = withAlpha(var355, var20);
               float var680 = var780 + var25;
               ClarityDraw.text(var0, "inter-sb", var27, 0.0F, var10004, 17, var680, var786, var778);
               if (var16.q()) {
                  ClarityDraw.fillRRect(
                     var0,
                     var780 + var25,
                     var782 + var25 + var353 - 5.0F * var19,
                     var55 - var25 * 2.0F,
                     1.0F,
                     0.5F,
                     withAlpha(blendRgb(var44, var37, 0.1F), 0.9F * var20)
                  );
               }
            }

            HashSet var250 = new HashSet();
            HashSet var787 = var250;

            for (byte var788 = 0; var788 < var18; var788 += 1) {
               KeybindEntry var62 = (KeybindEntry)var17.get(var788);
               var787.add(var62.a);
               Map<String, Float> var261 = keybindAnimations;
               String var418 = var62.a;
               float var530;
               if (var62.d) {
                  var530 = 1.0F;
               } else {
                  var530 = 0.0F;
               }

               Float var505 = var530;
               float var63 = var261.getOrDefault(var418, var505);
               float var453;
               if (var62.d) {
                  var453 = 1.0F;
               } else {
                  var453 = 0.0F;
               }

               float var422 = (var453 - var63) * 0.18F;
               float var789 = var63 + var422;
               keybindAnimations.put(var62.a, var789);
               float var64 = var782 + var25 + var28 + var788 * (var23 + var24);
               float var65 = var64 + var23 * 0.5F + 0.5F;
               if (var16.w() && var789 > 0.02F) {
                  ClarityDraw.fillRRect(
                     var0, var780 + var25 * 0.5F, var64, var55 - var25, var23, Math.min(var784, var23 * 0.4F), withAlpha(var41, 0.1F * var789 * var20)
                  );
               }

               float var66 = var780 + var25;
               if (var32) {
                  float var67 = 3.5F * var19;
                  ClarityDraw.fillRRect(
                     var0, var66 + var67, var65 - var67, var67 * 2.0F, var67 * 2.0F, var67, withAlpha(blendRgb(var42, var41, var789), (0.55F + 0.45F * var789) * var20)
                  );
               }

               float var790 = var66 + var51;
               int var352;
               if (var33) {
                  var352 = blendRgb(var40, var38, var789);
               } else {
                  var352 = var38;
               }

               int var798 = withAlpha(var352, var20);
               String var760 = var62.a;
               ClarityDraw.text(var0, "inter-med", var21, 0.0F, var798, 17, var790, var65, var760);
               if (var47[var788] > 0.0F) {
                  float var10002 = var21 * 0.8F;
                  var798 = withAlpha(var40, 0.8F * var20);
                  float var694 = var790 + var46[var788];
                  float var734 = var65 + 0.5F;
                  String var763 = " hold";
                  ClarityDraw.text(var0, "inter-med", var10002, 0.0F, var798, 17, var694, var734, var763);
               }

               int var350;
               if (var33) {
                  var350 = blendRgb(var40, var39, 0.45F + 0.55F * var789);
               } else {
                  var350 = var39;
               }

               float var69 = var780 + var55 - var25;
               float var70 = var780 + var25 + var51 + var49 + var777;
               float var351;
               if (var35) {
                  var351 = var69 - var48[var788];
               } else {
                  var351 = var70;
               }

               if (var30) {
                  float var72 = Math.min(var23 - 4.0F * var19, var22 + 8.0F * var19);
                  ClarityDraw.fillRRect(
                     var0, var351, var65 - var72 * 0.5F, var48[var788], var72, Math.min(6.0F * var19, var72 * 0.5F), withAlpha(var350, 0.14F * var20)
                  );
                  ClarityDraw.strokeRRect(
                     var0, var351, var65 - var72 * 0.5F, var48[var788], var72, Math.min(6.0F * var19, var72 * 0.5F), 1.0F, withAlpha(var350, 0.35F * var20)
                  );
                  var798 = withAlpha(var350, var20);
                  float var705 = var351 + var48[var788] * 0.5F;
                  String var770 = var45[var788];
                  ClarityDraw.text(var0, "inter-med", var22, 0.0F, var798, 18, var705, var65, var770);
               } else {
                  String var528 = "inter-med";
                  float var603 = 0.0F;
                  int var636 = withAlpha(var350, var20);
                  byte var668;
                  if (var35) {
                     var668 = 20;
                  } else {
                     var668 = 17;
                  }

                  float var707;
                  if (var35) {
                     var707 = var69;
                  } else {
                     var707 = var70;
                  }

                  String var772 = var45[var788];
                  ClarityDraw.text(var0, var528, var22, var603, var636, var668, var707, var65, var772);
               }
            }

            keybindAnimations.keySet().retainAll(var787);
         }
      }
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
