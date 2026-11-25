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
   private static final NVGColor COL = NVGColor.create();
   private static final Map<String, Float> HUD_ANIM;
   private static final Map<Integer, Integer> HEAD_IMAGE_CACHE;
   private static float CANVAS_W = 1.0F;
   private static float CANVAS_H = 1.0F;
   private static final Map<String, Float> KB_ANIM;
   private static float MUSIC_ANIM = 0.0F;
   private static int musicImg = 0;
   private static int musicImgVer = -1;
   private static int blurImg = 0;
   private static int blurImgW = 0;
   private static int blurImgH = 0;
   private static float TGT_ANIM = 0.0F;
   private static String C_NAME = "";
   private static float C_RATIO = 1.0F;
   private static int C_DIST;
   private static String C_GEAR = "";
   private static boolean C_SHOWGEAR;
   private static boolean C_SHOWDIST;
   private static boolean C_SHOWHEALTH;

   private HudElements() {
   }

   public static boolean enabled() {
      HUD var1 = HUD.instance;
      TargetHud var2 = TargetHud.instance;
      Nametags var3 = Nametags.instance;
      ItemTags var4 = ItemTags.instance;
      TNTTimer var5 = TNTTimer.instance;
      if (HudLayout.isEditing()) {
         return true;
      } else if (Notifications.hasActiveNotifications()) {
         return true;
      } else if (KeybindList.a != null && KeybindList.a.isEnabled()) {
         return true;
      } else if (MusicPlayer.instance != null && MusicPlayer.instance.isEnabled()) {
         return true;
      } else {
         boolean var38;
         if ((var1 == null || !var1.isEnabled())
            && (var2 == null || !var2.isEnabled())
            && (var3 == null || !var3.isEnabled())
            && (var4 == null || !var4.isEnabled())
            && (var5 == null || !var5.isEnabled())
            && !Tracers.isArrowStyleActive()) {
            var38 = false;
         } else {
            var38 = true;
         }

         return var38;
      }
   }

   public static void draw(long var0, float var2, float var3) {
      Minecraft var8 = Minecraft.getInstance();
      if (var8 != null && var8.player != null) {
         CANVAS_W = var2;
         CANVAS_H = var3;
         drawInfo(var0, var8);
         drawKeybindList(var0, var8, var2, var3);
         drawMusicPlayer(var0, var8, var2, var3);
         drawNametags(var0, var8, var2, var3);
         drawMobOwners(var0, var8, var2, var3);
         drawItemTags(var0, var8, var2, var3);
         drawTntTimers(var0, var8, var2, var3);
         drawTarget(var0, var8, var2, var3);
         drawNotifications(var0, var8, var2, var3);
         drawTracerArrows(var0, var8, var2, var3);
         HudLayout.drawOverlay(var0, var2, var3);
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
                                                var398 = pqzaylkgfnvqprnk(var398, 384256795);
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
                                                                  var398 = pqzaylkgfnvqprnk(var398, 284898089);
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
                                                               var398 = pqzaylkgfnvqprnk(var398, 1659092687);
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

                                                      var398 = pqzaylkgfnvqprnk(var398, 524744304);
                                                      break label472;
                                                   }

                                                   var398 ^= 1223835867;
                                                } else {
                                                   var398 = pqzaylkgfnvqprnk(var398, 297525774);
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

                                          var398 = pqzaylkgfnvqprnk(var398, 1823749670);

                                          try {
                                             if (OpaqueControlFlow.transformSwitchKey(var398) != 248916751) {
                                                throw null;
                                             }

                                             throw new IllegalAccessException();
                                          } catch (IllegalAccessException var402) {
                                             switch (OpaqueControlFlow.transformStateKey(var398)) {
                                                case -1146054301:
                                                   var398 = pqzaylkgfnvqprnk(var398, 1629488577);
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

                                       var398 = pqzaylkgfnvqprnk(var398, 2093850781);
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
                                                var398 = pqzaylkgfnvqprnk(var398, 58492527);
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

               var398 = pqzaylkgfnvqprnk(var398, 1622994244);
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

   private static void drawTntTimers(long var0, Minecraft var2, float var3, float var4) {
      if (TNTTimer.isModuleEnabled() && var2.level != null) {
         for (Entity var17 : var2.level.entitiesForRendering()) {
            if (var17 instanceof PrimedTnt var18) {
               Vec3 var19;
               try {
                  GameRenderer var10000 = var2.gameRenderer;
                  double var112 = var18.getX();
                  double var146 = var18.getY() + 1.1;
                  double var160 = var18.getZ();
                  Vec3 var6 = new Vec3(var112, var146, var160);
                  var19 = var10000.projectPointToScreen(var6);
               } catch (Throwable var173) {
                  continue;
               }

               if (var19 != null && !(var19.z <= 0.0) && !(var19.z >= 1.0)) {
                  float var172 = (float)((var19.x * 0.5 + 0.5) * var3);
                  float var21 = (float)((1.0 - (var19.y * 0.5 + 0.5)) * var4);
                  Object[] var82 = new Object[1];
                  Float var133 = var18.getFuse() / 20.0F;
                  var82[0] = var133;
                  String var22 = String.format("%.1fs", var82);
                  float var23 = ClarityDraw.textWidth(var0, "inter-sb", 8.0F, 0.0F, var22);
                  float var10001 = var172 - var23 / 2.0F - 4.0F;
                  float var10002 = var21 - 6.0F;
                  float var10003 = var23 + 8.0F;
                  int var166 = ThemeColors.getSurfaceRgb() & 16777215;
                  ClarityDraw.fillRRect(var0, var10001, var10002, var10003, 12.0F, 3.0F, -687865856 | var166);
                  var10001 = var172 - var23 / 2.0F - 4.0F;
                  var10002 = var21 - 6.0F;
                  var10003 = var23 + 8.0F;
                  int var170 = ThemeColors.getBorderRgb();
                  ClarityDraw.strokeRRect(var0, var10001, var10002, var10003, 12.0F, 3.0F, 1.0F, 0xFF000000 | var170);
                  int var157 = ThemeColors.getTextRgb();
                  ClarityDraw.text(var0, "inter-sb", 8.0F, 0.0F, 0xFF000000 | var157, 18, var172, var21, var22);
               }
            }
         }
      }
   }

   private static void drawItemTags(long var0, Minecraft var2, float var3, float var4) {
      ItemTags var17 = ItemTags.instance;
      if (var17 != null && var17.isEnabled() && var2.level != null) {
         float var18 = var17.getScaleFactor();
         NanoVG.nvgSave(var0);
         NanoVG.nvgScale(var0, var18, var18);

         for (Entity var20 : var2.level.entitiesForRendering()) {
            if (var20 instanceof ItemEntity var21 && !(var2.player.distanceTo(var21) > var17.getMaxDistance())) {
               Vec3 var22;
               try {
                  GameRenderer var10000 = var2.gameRenderer;
                  double var164 = var21.getX();
                  double var192 = var21.getY() + 0.4;
                  double var203 = var21.getZ();
                  Vec3 var121 = new Vec3(var164, var192, var203);
                  var22 = var10000.projectPointToScreen(var121);
               } catch (Throwable var211) {
                  continue;
               }

               if (var22 != null && !(var22.z <= 0.0) && !(var22.z >= 1.0)) {
                  float var23 = (float)((var22.x * 0.5 + 0.5) * var3) / var18;
                  float var24 = (float)((1.0 - (var22.y * 0.5 + 0.5)) * var4) / var18;
                  ItemStack var25 = var21.getItem();
                  String var26 = var25.getHoverName().getString();
                  if (var26.length() > 16) {
                     var26 = var26.substring(0, 16);
                  }

                  if (var17.isCountVisible() && var25.getCount() > 1) {
                     var26 = var26 + " x" + var25.getCount();
                  }

                  float var27 = ClarityDraw.textWidth(var0, "inter-med", 6.5F, 0.0F, var26);
                  if (var17.isBackgroundEnabled()) {
                     setARGB(COL, ThemeColors.getSurfaceRgb(), 0.65F);
                     ClarityDraw.fillRRect(var0, var23 - var27 / 2.0F - 3.0F, var24 - 5.0F, var27 + 6.0F, 10.0F, 2.0F, COL);
                     float var10001 = var23 - var27 / 2.0F - 3.0F;
                     float var10002 = var24 - 5.0F;
                     float var10003 = var27 + 6.0F;
                     int var16 = ThemeColors.getBorderRgb();
                     ClarityDraw.strokeRRect(var0, var10001, var10002, var10003, 10.0F, 2.0F, 1.0F, 0xFF000000 | var16);
                  }

                  setARGB(COL, ThemeColors.getTextRgb(), 0.95F);
                  ClarityDraw.text(var0, "inter-med", 6.5F, 0.0F, COL, 18, var23, var24, var26);
               }
            }
         }

         NanoVG.nvgRestore(var0);
      }
   }

   private static void drawNametags(long var0, Minecraft var2, float var3, float var4) {
      Nametags var15 = Nametags.instance;
      if (var15 != null && var15.isEnabled() && var2.level != null) {
         float var16 = var15.getScaleFactor();
         NanoVG.nvgSave(var0);
         NanoVG.nvgScale(var0, var16, var16);
         int var17 = ThemeColors.getAccentRgb();

         for (Player var19 : var2.level.players()) {
            if ((var19 != var2.player || !var15.isSelfHidden()) && !(var2.player.distanceTo(var19) > var15.getMaxDistance())) {
               double var201 = var19.getX();
               double var247 = var19.getY() + var19.getBbHeight() + 0.4;
               double var278 = var19.getZ();
               Vec3 var62 = new Vec3(var201, var247, var278);
               Vec3 var20 = var62;

               Vec3 var21;
               try {
                  var21 = var2.gameRenderer.projectPointToScreen(var20);
               } catch (Throwable var316) {
                  continue;
               }

               if (var21 != null && !(var21.z <= 0.0) && !(var21.z >= 1.0)) {
                  float var22 = (float)((var21.x * 0.5 + 0.5) * var3) / var16;
                  float var23 = (float)((1.0 - (var21.y * 0.5 + 0.5)) * var4) / var16;
                  ArrayList var94 = new ArrayList();
                  if (var15.isHealthVisible()) {
                     Object[] var225 = new Object[1];
                     Float var261 = var19.getHealth();
                     var225[0] = var261;
                     var94.add(String.format("%.0f HP", var225));
                  }

                  if (var15.isDistanceVisible()) {
                     var94.add((int)var2.player.distanceTo(var19) + "m");
                  }

                  if (var15.isPingVisible() && var2.getConnection() != null) {
                     PlayerInfo var25 = var2.getConnection().getPlayerInfo(var19.getUUID());
                     if (var25 != null) {
                        var94.add(var25.getLatency() + "ms");
                     }
                  }

                  if (var15.isArmorVisible()) {
                     var94.add("A" + var19.getArmorValue());
                  }

                  if (var15.isHeldItemVisible()) {
                     ItemStack var313 = var19.getItemInHand(InteractionHand.MAIN_HAND);
                     if (!var313.isEmpty()) {
                        String var26 = var313.getHoverName().getString();
                        String var193;
                        if (var26.length() > 14) {
                           var193 = var26.substring(0, 14);
                        } else {
                           var193 = var26;
                        }

                        var94.add(var193);
                     }
                  }

                  String var314 = String.join("  ", var94);
                  float var315 = ClarityDraw.textWidth(var0, "inter-sb", 7.0F, 0.0F, var19.getName().getString());
                  float var135;
                  if (var314.isEmpty()) {
                     var135 = 0.0F;
                  } else {
                     var135 = ClarityDraw.textWidth(var0, "inter-med", 6.5F, 0.0F, var314);
                  }

                  float var28 = Math.max(var315, var135) + 8.0F;
                  float var166;
                  if (var314.isEmpty()) {
                     var166 = 12.0F;
                  } else {
                     var166 = 21.0F;
                  }

                  float var30 = Math.round(var22 - var28 / 2.0F);
                  float var31 = Math.round(var23 - 17.0F);
                  if (var15.isBackgroundEnabled()) {
                     int var294 = ThemeColors.getSurfaceRgb() & 16777215;
                     ClarityDraw.fillRRect(var0, var30, var31, var28, var166, 3.0F, -1023410176 | var294);
                     int var305 = ThemeColors.getBorderRgb();
                     ClarityDraw.strokeRRect(var0, var30, var31, var28, var166, 3.0F, 1.0F, 0xFF000000 | var305);
                  }

                  int var10004 = 0xFF000000 | var17;
                  float var290 = Math.round(var22);
                  float var300 = Math.round(var23) - 14.0F;
                  String var309 = var19.getName().getString();
                  ClarityDraw.text(var0, "inter-sb", 7.0F, 0.0F, var10004, 10, var290, var300, var309);
                  if (!var314.isEmpty()) {
                     int var284 = ThemeColors.getTextRgb();
                     var10004 = 0xFF000000 | var284;
                     float var293 = Math.round(var22);
                     float var304 = Math.round(var23) - 6.0F;
                     ClarityDraw.text(var0, "inter-med", 6.5F, 0.0F, var10004, 10, var293, var304, var314);
                  }
               }
            }
         }

         NanoVG.nvgRestore(var0);
      }
   }

   private static void drawMobOwners(long var0, Minecraft var2, float var3, float var4) {
      Nametags var16 = Nametags.instance;
      if (var16 != null && var16.isEnabled() && var16.isMobOwnersEnabled() && var2.level != null) {
         float var17 = var16.getScaleFactor();
         NanoVG.nvgSave(var0);
         NanoVG.nvgScale(var0, var17, var17);
         int var18 = ThemeColors.getAccentRgb();

         for (Entity var20 : var2.level.entitiesForRendering()) {
            if (var20 instanceof TamableAnimal var21 && var21.isTame() && !(var2.player.distanceTo(var21) > var16.getMaxDistance())) {
               String var22 = "?";

               try {
                  LivingEntity var24 = EntityReference.getLivingEntity(var21.getOwnerReference(), var2.level);
                  if (var24 != null) {
                     var22 = var24.getName().getString();
                  }
               } catch (Throwable var221) {
               }

               Vec3 var217;
               try {
                  GameRenderer var10000 = var2.gameRenderer;
                  double var163 = var21.getX();
                  double var193 = var21.getY() + var21.getBbHeight() + 0.4;
                  double var209 = var21.getZ();
                  Vec3 var125 = new Vec3(var163, var193, var209);
                  var217 = var10000.projectPointToScreen(var125);
               } catch (Throwable var222) {
                  continue;
               }

               if (var217 != null && !(var217.z <= 0.0) && !(var217.z >= 1.0)) {
                  float var220 = (float)((var217.x * 0.5 + 0.5) * var3) / var17;
                  float var25 = (float)((1.0 - (var217.y * 0.5 + 0.5)) * var4) / var17;
                  String var26 = var21.getName().getString() + "  " + var22;
                  float var27 = ClarityDraw.textWidth(var0, "inter-med", 6.5F, 0.0F, var26);
                  setARGB(COL, ThemeColors.getSurfaceRgb(), 0.65F);
                  ClarityDraw.fillRRect(var0, var220 - var27 / 2.0F - 3.0F, var25 - 5.0F, var27 + 6.0F, 10.0F, 2.0F, COL);
                  ClarityDraw.strokeRRect(
                     var0, var220 - var27 / 2.0F - 3.0F, var25 - 5.0F, var27 + 6.0F, 10.0F, 2.0F, 1.0F, 0xFF000000 | ThemeColors.getBorderRgb()
                  );
                  setARGB(COL, var18, 1.0F);
                  ClarityDraw.text(var0, "inter-med", 6.5F, 0.0F, COL, 18, var220, var25, var26);
               }
            }
         }

         NanoVG.nvgRestore(var0);
      }
   }

   private static void drawInfo(long var0, Minecraft var2) {
      HUD var16 = HUD.instance;
      if (var16 != null && var16.isEnabled()) {
         float var17 = var16.getScaleFactor();
         NanoVG.nvgSave(var0);
         NanoVG.nvgScale(var0, var17, var17);
         ArrayList var57 = new ArrayList();
         ArrayList var18 = var57;
         if (var16.isFpsVisible()) {
            String[] var251 = new String[2];
            String var6 = "FPS";
            var251[0] = var6;
            String var419 = String.valueOf(var2.getFps());
            var251[1] = var419;
            var57.add(var251);
         }

         if (var16.isPingVisible()) {
            String[] var253 = new String[2];
            String var420 = "Ping";
            var253[0] = var420;
            String var423 = ping(var2) + "ms";
            var253[1] = var423;
            var57.add(var253);
         }

         if (var16.isCoordinatesVisible()) {
            String[] var255 = new String[2];
            String var424 = "XYZ";
            var255[0] = var424;
            Object[] var443 = new Object[3];
            Double var498 = var2.player.getX();
            var443[0] = var498;
            Double var503 = var2.player.getY();
            var443[1] = var503;
            Double var508 = var2.player.getZ();
            var443[2] = var508;
            String var426 = String.format("%.0f %.0f %.0f", var443);
            var255[1] = var426;
            var57.add(var255);
         }

         boolean var19 = var16.isWatermarkEnabled();
         if (!var19 && var57.isEmpty()) {
            NanoVG.nvgRestore(var0);
         } else {
            int var20 = ThemeColors.getAccentRgb();
            int var21 = ThemeColors.getTextRgb();
            int var22 = ThemeColors.getMutedRgb();
            float var23 = 13.0F;
            float var24 = 12.0F;
            float var25 = 4.0F;
            float var26 = var16.getItemGap();
            float var27 = var16.getHorizontalPadding();
            var16.getVerticalPadding();
            float var29 = var16.getCornerRadius();
            float var248;
            if (var19) {
               var248 = ClarityDraw.textWidth(var0, "inter-sb", var23, 0.0F, var16.getWatermarkText());
            } else {
               var248 = 0.0F;
            }

            float[] var31 = new float[var57.size()];
            float[] var32 = new float[var57.size()];

            for (int var33 = 0; var33 < var18.size(); var33++) {
               var31[var33] = ClarityDraw.textWidth(var0, "inter-med", var24, 0.0F, ((String[])var18.get(var33))[0]);
               var32[var33] = ClarityDraw.textWidth(var0, "inter-med", var24, 0.0F, ((String[])var18.get(var33))[1]);
            }

            LinkedHashSet var102 = new LinkedHashSet();
            LinkedHashSet var545 = var102;
            if (var19) {
               var102.add("wm");
            }

            Iterator var34 = var18.iterator();

            while (var34.hasNext()) {
               String var260 = ((String[])var34.next())[0];
               var545.add(var260);
            }

            Set<String> var328 = HUD_ANIM.keySet();
            LinkedHashSet<String> var115 = new LinkedHashSet<>(var328);
            var115.addAll(var545);

            for (String var36 : var115) {
               boolean var37 = var545.contains(var36);
               float var38 = HUD_ANIM.getOrDefault(var36, 0.0F);
               float var324;
               if (var37) {
                  var324 = 1.0F;
               } else {
                  var324 = 0.0F;
               }

               float var266 = (var324 - var38) * 0.12F;
               float var39 = var38 + var266;
               if (!var37 && var39 < 0.01F) {
                  HUD_ANIM.remove(var36);
               } else {
                  HUD_ANIM.put(var36, var39);
               }
            }

            float var249;
            if (var19) {
               var249 = HUD_ANIM.getOrDefault("wm", 0.0F);
            } else {
               var249 = 0.0F;
            }

            float var549 = 0.0F;
            byte var550 = 0;
            if (var19 && var249 > 0.005F) {
               var549 += var248 * var249;
               var550 = 1;
            }

            for (byte var551 = 0; var551 < var18.size(); var551 += 1) {
               float var553 = HUD_ANIM.getOrDefault(((String[])var18.get(var551))[0], 0.0F);
               if (var553 > 0.005F) {
                  var549 += (var31[var551] + var25 + var32[var551]) * var553;
                  var550 += 1;
               }
            }

            float var10000 = var27 * 2.0F + var549;
            int var346 = var550 - 1;
            float var552 = var10000 + Math.max(0, var346) * var26;
            float var554 = 30.0F;
            int var40 = Math.round((float)var16.getHudX());
            int var41 = Math.round((float)var16.getHudY());
            HudLayout.report("HUD", var40 * var17, var41 * var17, var552 * var17, var554 * var17);
            if (var16.isBackgroundEnabled()) {
               int var42 = mix(ThemeColors.getSurfaceRgb(), var20, 0.02F);
               boolean var242;
               if (var16.isBlurEnabled()
                  && fillBlurRRect(var0, var40, var41, var552, var554, var29, var29, var29, var29, 0.0F, 0.0F, CANVAS_W / var17, CANVAS_H / var17, 1.0F)) {
                  var242 = true;
               } else {
                  var242 = false;
               }

               float var356 = var40;
               float var404 = var41;
               int var494;
               if (var242) {
                  var494 = tintA(var42, var16.getBlurTint());
               } else {
                  var494 = 0xFF000000 | var42;
               }

               ClarityDraw.fillRRect(var0, var356, var404, var552, var554, var29, var494);
               if (var16.isBorderEnabled()) {
                  float var10001 = var40;
                  float var10002 = var41;
                  int var524 = mix(ThemeColors.getBorderRgb(), var20, 0.1F);
                  ClarityDraw.strokeRRect(var0, var10001, var10002, var552, var554, var29, 1.0F, 0xFF000000 | var524);
               }

               if (var16.isHighlightEnabled()) {
                  int var189 = ThemeColors.getSurfaceRgb();
                  int var320;
                  if (ThemeColors.isLight()) {
                     var320 = 0;
                  } else {
                     var320 = 16777215;
                  }

                  float var359 = 0.12F;
                  int var559 = mix(var189, var320, var359);
                  float var361 = var40;
                  float var408 = var41;
                  int var514 = var559;
                  int var480 = 1711276032 | var514;
                  ClarityDraw.topHighlight(var0, var361, var408, var552, var554, var29, var480);
               }
            }

            float var555 = Math.round(var41 + var554 * 0.5F + 1.0F);
            float var556 = var40 + var27;
            int var301 = mix(ThemeColors.getBorderRgb(), var20, 0.1F);
            int var558 = -939524096 | var301;
            boolean var45 = true;
            if (var19 && var249 > 0.005F) {
               int var10004 = tintA(var20, var249);
               String var526 = var16.getWatermarkText();
               ClarityDraw.text(var0, "inter-sb", var23, 0.0F, var10004, 17, var556, var555, var526);
               var556 += var248 * var249;
               var45 = false;
            }

            for (int var46 = 0; var46 < var18.size(); var46++) {
               float var47 = HUD_ANIM.getOrDefault(((String[])var18.get(var46))[0], 0.0F);
               if (!(var47 <= 0.005F)) {
                  if (!var45) {
                     var556 += var26;
                     if (var16.areSeparatorsEnabled()) {
                        ClarityDraw.fillRRect(var0, Math.round(var556 - var26 * 0.5F), var555 - 7.0F, 1.0F, 14.0F, 0.5F, var558);
                     }
                  }

                  var45 = false;
                  int var560 = tintA(var21, var47);
                  String var530 = ((String[])var18.get(var46))[0];
                  ClarityDraw.text(var0, "inter-med", var24, 0.0F, var560, 17, var556, var555, var530);
                  float var557 = var556 + (var31[var46] + var25) * var47;
                  var560 = tintA(var22, var47);
                  String var534 = ((String[])var18.get(var46))[1];
                  ClarityDraw.text(var0, "inter-med", var24, 0.0F, var560, 17, var557, var555, var534);
                  var556 = var557 + var32[var46] * var47;
               }
            }

            NanoVG.nvgRestore(var0);
         }
      }
   }

   private static int tintA(int var0, float var1) {
      return Math.round(Math.max(0.0F, Math.min(1.0F, var1)) * 255.0F) << 24 | var0 & 16777215;
   }

   private static int mix(int var0, int var1, float var2) {
      int var7 = var0 >> 16 & 0xFF;
      int var8 = var0 >> 8 & 0xFF;
      int var9 = var0 & 0xFF;
      int var10000 = var1 >> 16 & 0xFF;
      int var11 = var1 >> 8 & 0xFF;
      int var12 = var1 & 0xFF;
      float var29 = var7;
      float var47 = (var10000 - var7) * var2;
      return Math.round(var29 + var47) << 16 | Math.round(var8 + (var11 - var8) * var2) << 8 | Math.round(var9 + (var12 - var9) * var2);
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

                     Integer cachedImage = HEAD_IMAGE_CACHE.get(textureId);
                     if (cachedImage != null) {
                        image = cachedImage;
                     } else {
                        image = NanoVGGL3.nvglCreateImageFromHandle(vg, textureId, 64, 64, 32);
                        HEAD_IMAGE_CACHE.put(textureId, image);
                     }
                  }
               }
            }
         }
      } catch (Throwable ignored) {
         // Texture lookup and NanoVG handle creation are optional; draw the fallback below.
      }

      if (image <= 0) {
         setARGB(COL, ThemeColors.getBorderRgb(), 1.0F);
         ClarityDraw.fillRRect(vg, x, y, size, size, size * 0.22F, COL);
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
      if (targetHud != null && targetHud.isEnabled() && targetHud.isBlurEnabled() && (TGT_ANIM > 0.01F || Modules.aimAssistCurrentTarget() != null)) {
         strength = Math.max(strength, targetHud.getBlurStrength());
      }

      KeybindList keybindList = KeybindList.a;
      if (keybindList != null && keybindList.isEnabled() && keybindList.y() && keybindList.C()) {
         strength = Math.max(strength, keybindList.D());
      }

      MusicPlayer musicPlayer = MusicPlayer.instance;
      if (musicPlayer != null && musicPlayer.isEnabled() && musicPlayer.backgroundEnabled() && musicPlayer.blurEnabled() && MUSIC_ANIM > 0.01F) {
         strength = Math.max(strength, musicPlayer.blurStrength());
      }

      if (Notifications.shouldRenderBlur()) {
         strength = Math.max(strength, Notifications.instance.blurStrength());
      }

      if (need.clarity.modules.visual.ArrayList.a()) {
         strength = Math.max(strength, need.clarity.modules.visual.ArrayList.b());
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
      return fillBlurRRect(vg, x, y, width, height, radius, radius, radius, radius, 0.0F, 0.0F, CANVAS_W, CANVAS_H, alpha);
   }

   private static String fmtTime(double var0) {
      int var9 = (int)Math.max(0.0, Math.floor(var0));
      int var10 = var9 / 3600;
      int var11 = var9 % 3600 / 60;
      int var12 = var9 % 60;
      String var26;
      if (var10 > 0) {
         Object[] var33 = new Object[3];
         Integer var44 = var10;
         var33[0] = var44;
         Integer var46 = var11;
         var33[1] = var46;
         Integer var48 = var12;
         var33[2] = var48;
         var26 = String.format("%d:%02d:%02d", var33);
      } else {
         Object[] var31 = new Object[2];
         Integer var40 = var11;
         var31[0] = var40;
         Integer var42 = var12;
         var31[1] = var42;
         var26 = String.format("%d:%02d", var31);
      }

      return var26;
   }

   private static String ellipsize(long var0, String var2, float var3, String var4, float var5) {
      if (ClarityDraw.textWidth(var0, var2, var3, 0.0F, var4) <= var5) {
         return var4;
      } else {
         int var13 = var4.length();

         while (var13 > 1) {
            var13 += -1;
            String var14 = var4.substring(0, var13).stripTrailing() + "…";
            if (ClarityDraw.textWidth(var0, var2, var3, 0.0F, var14) <= var5) {
               return var14;
            }
         }

         return "…";
      }
   }

   private static void drawScrollText(long var0, String var2, float var3, int var4, float var5, float var6, float var7, float var8, String var9, boolean var10) {
      float var27 = ClarityDraw.textWidth(var0, var2, var3, 0.0F, var9);
      if (var27 <= var7) {
         ClarityDraw.text(var0, var2, var3, 0.0F, var4, 17, var5, var6, var9);
      } else if (!var10) {
         String var173 = ellipsize(var0, var2, var3, var9, var7);
         ClarityDraw.text(var0, var2, var3, 0.0F, var4, 17, var5, var6, var173);
      } else {
         double var10000 = System.nanoTime() / 1.0E9;
         float var30 = var27 - var7 + 14.0F;
         float var31 = 28.0F;
         float var32 = 1.6F;
         float var33 = var30 / var31;
         double var36 = var10000 % (var32 * 2.0F + var33 * 2.0F);
         float var176;
         if (var36 < var32) {
            var176 = 0.0F;
         } else if (var36 < var32 + var33) {
            var176 = (float)(var36 - var32) * var31;
         } else if (var36 < var32 * 2.0F + var33) {
            var176 = var30;
         } else {
            var176 = var30 - (float)(var36 - var32 * 2.0F - var33) * var31;
         }

         NanoVG.nvgSave(var0);
         NanoVG.nvgIntersectScissor(var0, var5, var6 - var8 * 0.5F, var7, var8);
         float var168 = var5 - var176;
         ClarityDraw.text(var0, var2, var3, 0.0F, var4, 17, var168, var6, var9);
         NanoVG.nvgRestore(var0);
      }
   }

   private static void fillCol(long var0, int var2) {
      NanoVG.nvgFillColor(var0, ClarityNvg.argb(var2, COL));
      NanoVG.nvgFill(var0);
   }

   private static void drawNote(long var0, float var2, float var3, float var4, int var5) {
      NanoVG.nvgBeginPath(var0);
      NanoVG.nvgEllipse(var0, var2 - var4 * 0.16F, var3 + var4 * 0.28F, var4 * 0.2F, var4 * 0.15F);
      fillCol(var0, var5);
      ClarityDraw.fillRRect(var0, var2 + var4 * 0.02F, var3 - var4 * 0.36F, var4 * 0.07F, var4 * 0.66F, var4 * 0.03F, var5);
      NanoVG.nvgBeginPath(var0);
      NanoVG.nvgMoveTo(var0, var2 + var4 * 0.09F, var3 - var4 * 0.36F);
      NanoVG.nvgBezierTo(var0, var2 + var4 * 0.36F, var3 - var4 * 0.28F, var2 + var4 * 0.4F, var3 - var4 * 0.02F, var2 + var4 * 0.26F, var3 + var4 * 0.12F);
      NanoVG.nvgBezierTo(var0, var2 + var4 * 0.31F, var3 - var4 * 0.06F, var2 + var4 * 0.22F, var3 - var4 * 0.16F, var2 + var4 * 0.09F, var3 - var4 * 0.13F);
      NanoVG.nvgClosePath(var0);
      fillCol(var0, var5);
   }

   private static void drawMusicArt(
      long var0, float var2, float var3, float var4, float var5, MediaBridge$Snapshot var6, int var7, int var8, float var9, boolean var10
   ) {
      if (var6.active && var6.art != null && musicImg > 0) {
         MemoryStack var23 = MemoryStack.stackPush();

         float var242;
         float var244;
         try {
            IntBuffer var24 = var23.mallocInt(1);
            IntBuffer var25 = var23.mallocInt(1);
            NanoVG.nvgImageSize(var0, musicImg, var24, var25);
            int var110 = var24.get(0);
            var242 = Math.max(1, var110);
            int var112 = var25.get(0);
            var244 = Math.max(1, var112);
         } catch (Throwable var258) {
            if (var23 != null) {
               try {
                  var23.close();
               } catch (Throwable var256) {
                  var258.addSuppressed(var256);
               }
            }

            throw var258;
         }

         if (var23 != null) {
            var23.close();
         }

         float var246 = Math.max(var4 / var242, var4 / var244);
         float var249 = var242 * var246;
         float var252 = var244 * var246;
         MemoryStack var26 = MemoryStack.stackPush();

         try {
            NVGPaint var27 = NVGPaint.malloc(var26);
            NanoVG.nvgImagePattern(
               var0, var2 - (var249 - var4) * 0.5F, var3 - (var252 - var4) * 0.5F, var249, var252, 0.0F, musicImg, Math.min(1.0F, var9), var27
            );
            NanoVG.nvgBeginPath(var0);
            NanoVG.nvgRoundedRect(var0, var2, var3, var4, var4, var5);
            NanoVG.nvgFillPaint(var0, var27);
            NanoVG.nvgFill(var0);
         } catch (Throwable var257) {
            if (var26 != null) {
               try {
                  var26.close();
               } catch (Throwable var255) {
                  var257.addSuppressed(var255);
               }
            }

            throw var257;
         }

         if (var26 != null) {
            var26.close();
         }
      } else {
         ClarityDraw.fillRRect(var0, var2, var3, var4, var4, var5, tintA(mix(var7, var8, 0.22F), var9));
         drawNote(var0, var2 + var4 * 0.5F, var3 + var4 * 0.5F, var4 * 0.5F, tintA(var8, 0.9F * var9));
      }

      if (var10 && var6.active) {
         float var243 = var2 + var4 * 0.5F;
         float var245 = var3 + var4 * 0.5F;
         float var247 = var4 * 0.24F;
         float var10001 = var243 - var247;
         float var10002 = var245 - var247;
         float var10003 = var247 * 2.0F;
         float var10004 = var247 * 2.0F;
         float var230 = 0.55F * var9;
         ClarityDraw.fillRRect(var0, var10001, var10002, var10003, var10004, var247, tintA(0, var230));
         float var250 = var247 * 0.28F;
         float var253 = var247 * 0.9F;
         var10001 = var243 - var250 * 1.45F;
         var10002 = var245 - var253 * 0.5F;
         float var10005 = var250 * 0.3F;
         float var232 = 0.95F * var9;
         ClarityDraw.fillRRect(var0, var10001, var10002, var250, var253, var10005, tintA(16777215, var232));
         var10001 = var243 + var250 * 0.45F;
         var10002 = var245 - var253 * 0.5F;
         var10005 = var250 * 0.3F;
         float var234 = 0.95F * var9;
         ClarityDraw.fillRRect(var0, var10001, var10002, var250, var253, var10005, tintA(16777215, var234));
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

            float var81 = MUSIC_ANIM;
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

            float var7 = MUSIC_ANIM;
            float var451 = (var549 - var7) * 0.18F;
            MUSIC_ANIM = var81 + var451;
            if (MUSIC_ANIM < 0.01F) {
               var884 = 447465049;
               return;
            }

            var884 = 410155692;
            if (var21.artVersion != musicImgVer) {
               var884 = 147443421;
               if (musicImg > 0) {
                  var884 = 81521478;
                  NanoVG.nvgDeleteImage(var0, musicImg);
                  var884 = 910263367;
               } else {
                  var884 = 910263367;
               }

               musicImg = 0;
               musicImgVer = var21.artVersion;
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
                                    musicImg = var436;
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

                        musicImg = 0;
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
               var862 = var20.opacity() * MUSIC_ANIM;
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
               var446 = mix(ThemeColors.getSurfaceRgb(), var448, 0.02F);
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
               int var757 = tintA(var446, var790);
               ClarityDraw.fillRRect(var0, var864, var866, var49, var50, var868, var757);
               if (var20.borderEnabled()) {
                  var884 = 370052046;
                  ClarityDraw.strokeRRect(var0, var864, var866, var49, var50, var868, 1.0F, tintA(mix(var34, var448, 0.1F), var862));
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
                  int var760 = tintA(mix(var238, var529, var560), 0.66F * var862);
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
            drawScrollText(var0, "inter-sb", var41, tintA(var433, var862 * var443), var870, var57 + var44 * 0.5F, var872, var44, var35, var20.scrollLongTitles());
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
                        var383 = fmtTime(var21.durSec);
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
                        var383 = "-" + fmtTime(var21.remaining());
                        var884 = 1564967476;
                        var884 = 507582073;
                        var884 = 782350390;
                     } else {
                        var884 = 1002707197;
                        var383 = "--:--";
                        var884 = 782350390;
                     }
                  }

                  var876 = fmtTime(var21.position()) + " / " + var383;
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
                  ClarityDraw.text(var0, "inter-med", var42, 0.0F, tintA(var32, var862), 17, var870, var874, ellipsize(var0, "inter-med", var42, var36, var880));
                  var884 = 1348963993;
               } else {
                  var884 = 1348963993;
               }

               if (var876 != null) {
                  var884 = 1109430473;
                  ClarityDraw.text(var0, "inter-med", var43, 0.0F, tintA(var32, var862), 20, var864 + var49 - var40, var874, var876);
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

                  ClarityDraw.fillRRect(var0, var881, var63, var62, var46 * 0.8F, var46 * 0.4F, tintA(mix(var34, var433, 0.15F), 0.9F * var862));
                  if (var439 > 0.0F) {
                     var884 = 801438434;
                     ClarityDraw.fillRRect(var0, var881, var63, Math.max(var46, var62 * var439), var46 * 0.8F, var46 * 0.4F, tintA(var448, var862 * var443));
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
                  var0, "inter-med", var42, 0.0F, tintA(var32, var862), 17, var870, var58 + var45 * 0.5F, ellipsize(var0, "inter-med", var42, var36, var872)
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

               ClarityDraw.fillRRect(var0, var870, var873, var872, var46, var46 * 0.5F, tintA(mix(var34, var433, 0.15F), 0.9F * var862));
               if (var281 > 0.0F) {
                  var884 = 469884215;
                  float var60 = Math.max(var46, var872 * var281);
                  ClarityDraw.fillRRect(var0, var870, var873, var60, var46, var46 * 0.5F, tintA(var448, var862 * var443));
                  float var61 = var46 * 0.95F;
                  ClarityDraw.fillRRect(
                     var0, var870 + var60 - var61, var873 + var46 * 0.5F - var61, var61 * 2.0F, var61 * 2.0F, var61, tintA(var433, 0.95F * var862 * var443)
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
                     var441 = fmtTime(var21.durSec);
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
                     var441 = "-" + fmtTime(var21.remaining());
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
               ClarityDraw.text(var0, "inter-med", var43, 0.0F, tintA(var32, var862), 17, var870, var877, fmtTime(var21.position()));
               ClarityDraw.text(var0, "inter-med", var43, 0.0F, tintA(var32, var862), 20, var870 + var872, var877, var441);
               var884 = 233173541;
            } else {
               var884 = 233173541;
            }

            return;
         }

         var884 = 1752639799;
      }

      MUSIC_ANIM = 0.0F;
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
               var142 = mix(ThemeColors.getSurfaceRgb(), var37, 0.02F);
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
               int var675 = tintA(var142, var711);
               ClarityDraw.fillRRect(var0, var780, var782, var55, var56, var784, var675);
               if (var16.A()) {
                  ClarityDraw.strokeRRect(var0, var780, var782, var55, var56, var784, 1.0F, tintA(mix(var44, var37, 0.1F), var20));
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
                  int var678 = tintA(mix(var235, var408, var497), 0.66F * var20);
                  ClarityDraw.topHighlight(var0, var780, var782, var55, var56, var784, var678);
               }
            }

            if (var26) {
               float var786 = var782 + var25 + var27 * 0.5F;
               int var10004 = tintA(var355, var20);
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
                     tintA(mix(var44, var37, 0.1F), 0.9F * var20)
                  );
               }
            }

            HashSet var250 = new HashSet();
            HashSet var787 = var250;

            for (byte var788 = 0; var788 < var18; var788 += 1) {
               KeybindEntry var62 = (KeybindEntry)var17.get(var788);
               var787.add(var62.a);
               Map<String, Float> var261 = KB_ANIM;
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
               KB_ANIM.put(var62.a, var789);
               float var64 = var782 + var25 + var28 + var788 * (var23 + var24);
               float var65 = var64 + var23 * 0.5F + 0.5F;
               if (var16.w() && var789 > 0.02F) {
                  ClarityDraw.fillRRect(
                     var0, var780 + var25 * 0.5F, var64, var55 - var25, var23, Math.min(var784, var23 * 0.4F), tintA(var41, 0.1F * var789 * var20)
                  );
               }

               float var66 = var780 + var25;
               if (var32) {
                  float var67 = 3.5F * var19;
                  ClarityDraw.fillRRect(
                     var0, var66 + var67, var65 - var67, var67 * 2.0F, var67 * 2.0F, var67, tintA(mix(var42, var41, var789), (0.55F + 0.45F * var789) * var20)
                  );
               }

               float var790 = var66 + var51;
               int var352;
               if (var33) {
                  var352 = mix(var40, var38, var789);
               } else {
                  var352 = var38;
               }

               int var798 = tintA(var352, var20);
               String var760 = var62.a;
               ClarityDraw.text(var0, "inter-med", var21, 0.0F, var798, 17, var790, var65, var760);
               if (var47[var788] > 0.0F) {
                  float var10002 = var21 * 0.8F;
                  var798 = tintA(var40, 0.8F * var20);
                  float var694 = var790 + var46[var788];
                  float var734 = var65 + 0.5F;
                  String var763 = " hold";
                  ClarityDraw.text(var0, "inter-med", var10002, 0.0F, var798, 17, var694, var734, var763);
               }

               int var350;
               if (var33) {
                  var350 = mix(var40, var39, 0.45F + 0.55F * var789);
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
                     var0, var351, var65 - var72 * 0.5F, var48[var788], var72, Math.min(6.0F * var19, var72 * 0.5F), tintA(var350, 0.14F * var20)
                  );
                  ClarityDraw.strokeRRect(
                     var0, var351, var65 - var72 * 0.5F, var48[var788], var72, Math.min(6.0F * var19, var72 * 0.5F), 1.0F, tintA(var350, 0.35F * var20)
                  );
                  var798 = tintA(var350, var20);
                  float var705 = var351 + var48[var788] * 0.5F;
                  String var770 = var45[var788];
                  ClarityDraw.text(var0, "inter-med", var22, 0.0F, var798, 18, var705, var65, var770);
               } else {
                  String var528 = "inter-med";
                  float var603 = 0.0F;
                  int var636 = tintA(var350, var20);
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

            KB_ANIM.keySet().retainAll(var787);
         }
      }
   }

   public static void onContextDestroyed() {
      blurImg = 0;
      blurImgH = 0;
      blurImgW = 0;
      musicImg = 0;
      musicImgVer = -1;
   }

   private static int backdropImage(long var0) {
      int var8 = BackdropBlur.textureId();
      if (var8 == 0) {
         return 0;
      } else {
         int var9 = BackdropBlur.width();
         int var10 = BackdropBlur.height();
         if (blurImg != 0 && 0 == var8 && blurImgW == var9 && blurImgH == var10) {
            return blurImg;
         } else {
            if (blurImg != 0) {
               NanoVG.nvgDeleteImage(var0, blurImg);
            }

            blurImg = NanoVGGL3.nvglCreateImageFromHandle(var0, var8, var9, var10, 65544);
            blurImgW = var9;
            blurImgH = var10;
            return blurImg;
         }
      }
   }

   private static void statusIcon(long var0, float var2, float var3, float var4, boolean var5, int var6, float var7, float var8) {
      ClarityDraw.fillRRect(var0, var2 - var4 / 2.0F, var3 - var4 / 2.0F, var4, var4, var4 / 2.0F, tintA(var6, 0.18F * var7));
      NanoVG.nvgLineCap(var0, 1);
      NanoVG.nvgLineJoin(var0, 1);
      NanoVG.nvgBeginPath(var0);
      if (var5) {
         NanoVG.nvgMoveTo(var0, var2 - var4 * 0.24F, var3 + var4 * 0.02F);
         NanoVG.nvgLineTo(var0, var2 - var4 * 0.06F, var3 + var4 * 0.2F);
         NanoVG.nvgLineTo(var0, var2 + var4 * 0.26F, var3 - var4 * 0.16F);
      } else {
         NanoVG.nvgMoveTo(var0, var2 - var4 * 0.18F, var3 - var4 * 0.18F);
         NanoVG.nvgLineTo(var0, var2 + var4 * 0.18F, var3 + var4 * 0.18F);
         NanoVG.nvgMoveTo(var0, var2 + var4 * 0.18F, var3 - var4 * 0.18F);
         NanoVG.nvgLineTo(var0, var2 - var4 * 0.18F, var3 + var4 * 0.18F);
      }

      setARGB(COL, var6, var7);
      NanoVG.nvgStrokeColor(var0, COL);
      NanoVG.nvgStrokeWidth(var0, Math.max(1.4F, 1.9F * var8));
      NanoVG.nvgStroke(var0);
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
               var483 = mix(var41, 0, var7);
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

                     int var1032 = tintA(mix(var47, 0, var1157), 0.92F * var67);
                     ClarityDraw.fillRRect(var0, var78, var81, var1188, var1187, var1190, var1032);
                     ClarityDraw.strokeRRect(var0, var78, var81, var1188, var1187, var1190, 1.0F, tintA(mix(var48, var468, 0.25F), var67));
                     float var1198 = 4.0F * var35;
                     ClarityDraw.fillRRect(
                        var0, var78 + 11.0F * var35 - var1198, var82 - var1198, var1198 * 2.0F, var1198 * 2.0F, var1198, tintA(var468, var67)
                     );
                     float var1205 = var82 - var57 * 0.5F;
                     float var1210 = var78 + 22.0F * var35;
                     int var10004 = tintA(var49, var67);
                     String var1155 = var62.title;
                     ClarityDraw.text(var0, "inter-sb", var57, 0.0F, var10004, 9, var1210, var1205, var1155);
                     float var1213 = ClarityDraw.textWidth(var0, "inter-sb", var57, 0.0F, var62.title + "  ");
                     var10004 = tintA(var468, var67);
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

                           int var979 = tintA(mix(var47, 0, var1105), var19.blurTint() * var67);
                           ClarityDraw.fillRRect(var0, var78, var81, var1188, var1187, var1189, var979);
                        } else {
                           float var1138 = 0.2F;
                           ClarityDraw.fillRRect(var0, var78, var81, var1188, var1187, var1189, tintA(mix(var47, 0, var1138), 0.72F * var67));
                        }

                        float var1108 = 0.16F * var67;
                        ClarityDraw.strokeRRect(var0, var78, var81, var1188, var1187, var1189, 1.0F, tintA(16777215, var1108));
                        float var1046 = 0.22F * var67;
                        ClarityDraw.topHighlight(var0, var78, var81, var1188, var1187, var1189, tintA(16777215, var1046));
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
                           tintA(var468, 0.16F * var67),
                           tintA(var468, 0.0F)
                        );
                     } else if (var53) {
                        ClarityDraw.fillRRect(var0, var78, var81, var1188, var1187, var1189, tintA(mix(var47, var468, 0.07F), var67));
                        ClarityDraw.strokeRRect(var0, var78, var81, var1188, var1187, var1189, 1.0F, tintA(mix(var48, var468, 0.35F), var67));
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
                           tintA(var468, 0.2F * var67),
                           tintA(var468, 0.0F)
                        );
                        int var590;
                        if (var50) {
                           var590 = 0;
                        } else {
                           var590 = 16777215;
                        }

                        float var708 = 0.12F;
                        int var1196 = mix(var47, var590, var708);
                        ClarityDraw.topHighlight(var0, var78, var81, var1188, var1187, var1189, tintA(var1196, 0.5F * var67));
                     } else {
                        ClarityDraw.fillRRect(var0, var78, var81, var1188, var1187, var1189, tintA(mix(var47, var41, 0.02F), var67));
                        ClarityDraw.strokeRRect(var0, var78, var81, var1188, var1187, var1189, 1.0F, tintA(mix(var48, var41, 0.1F), var67));
                        int var637;
                        if (var50) {
                           var637 = 0;
                        } else {
                           var637 = 16777215;
                        }

                        float var712 = 0.12F;
                        int var1197 = mix(var47, var637, var712);
                        ClarityDraw.topHighlight(var0, var78, var81, var1188, var1187, var1189, tintA(var1197, 0.66F * var67));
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
                              var0, var78 + 10.0F * var35, var81 + var488, 4.0F * var35, var1187 - var488 * 2.0F, 2.0F * var35, tintA(var468, var67)
                           );
                        }

                        if (var32) {
                           float var1204 = var82 - var57 * 0.5F;
                           int var1218 = tintA(var41, var67);
                           float var1010 = var78 + var1195;
                           String var1136 = var62.title;
                           ClarityDraw.text(var0, "inter-sb", var57, 0.0F, var1218, 9, var1010, var1204, var1136);
                           float var1209 = ClarityDraw.textWidth(var0, "inter-sb", var57, 0.0F, var62.title + "  ");
                           var1218 = tintA(var468, var67);
                           float var1013 = var78 + var1195 + var1209;
                           ClarityDraw.text(var0, "inter-med", var57, 0.0F, var1218, 9, var1013, var1204, var70);
                        } else {
                           int var1220 = tintA(var41, var67);
                           float var1006 = var78 + var1195;
                           float var1067 = var81 + 8.0F * var35;
                           String var1131 = var62.title;
                           ClarityDraw.text(var0, "inter-sb", var57, 0.0F, var1220, 9, var1006, var1067, var1131);
                           var1220 = tintA(var468, var67);
                           float var1008 = var78 + var1195;
                           float var1070 = var81 + 23.0F * var35;
                           ClarityDraw.text(var0, "inter-med", var58, 0.0F, var1220, 9, var1008, var1070, var70);
                        }
                     } else if (var54) {
                        int var1222 = tintA(var49, var67);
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
                        int var10000 = mix(mix(var48, 0, var672), var468, var489);
                        float var935 = var1200 * 0.5F;
                        int var988 = tintA(var10000, var67);
                        ClarityDraw.fillRRect(var0, var1206, var87, var1192, var1200, var935, var988);
                        float var91 = var1200 - 4.0F * var35;
                        float var679 = var1206 + 2.0F * var35 + var489 * (var1192 - var1200);
                        float var759 = var87 + 2.0F * var35;
                        float var937 = var91 * 0.5F;
                        int var991 = tintA(16777215, var67);
                        ClarityDraw.fillRRect(var0, var679, var759, var91, var91, var937, var991);
                     } else {
                        float var1194 = var78 + 8.0F * var35 + var75 * 0.5F;
                        statusIcon(var0, var1194, var82, var75, var68, var468, var67, var35);
                        float var1202 = var78 + 8.0F * var35 + var75 + 9.0F * var35;
                        if (var32) {
                           float var1208 = var82 - var57 * 0.5F;
                           int var1223 = tintA(var49, var67);
                           String var1119 = var62.title;
                           ClarityDraw.text(var0, "inter-sb", var57, 0.0F, var1223, 9, var1202, var1208, var1119);
                           float var1212 = ClarityDraw.textWidth(var0, "inter-sb", var57, 0.0F, var62.title + "  ");
                           var1223 = tintA(var468, var67);
                           float var998 = var1202 + var1212;
                           ClarityDraw.text(var0, "inter-med", var57, 0.0F, var1223, 9, var998, var1208, var70);
                        } else {
                           int var1225 = tintA(var49, var67);
                           float var1061 = var81 + 8.0F * var35;
                           String var1124 = var62.title;
                           ClarityDraw.text(var0, "inter-sb", var57, 0.0F, var1225, 9, var1202, var1061, var1124);
                           var1225 = tintA(var468, var67);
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
                              var0, var1207, var81 + var1187 - var1201 - 2.0F * var35, var1211, var1201, var1201 * 0.5F, tintA(var468, var67 * 0.85F)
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

                                 var38 = pqzaylkgfnvqprnk(var38, 501085983);
                                 break label196;
                              }

                              var38 = pqzaylkgfnvqprnk(var38, 798265674);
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
               var38 = pqzaylkgfnvqprnk(var38, 647687222);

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
            var38 = pqzaylkgfnvqprnk(var38, 1350175234);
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

   private static void drawTarget(long var0, Minecraft var2, float var3, float var4) {
      TargetHud var16 = TargetHud.instance;
      if (var16 != null && var16.isEnabled() && var2.player != null) {
         LivingEntity var17 = null;

         try {
            var17 = (LivingEntity)Modules.aimAssistCurrentTarget();
         } catch (Throwable var534) {
         }

         boolean var62;
         if (var17 != null) {
            var62 = true;
         } else {
            var62 = false;
         }

         boolean var19 = HudLayout.isEditing();
         float var64 = TGT_ANIM;
         float var343;
         if (!var62 && !var19) {
            var343 = 0.0F;
         } else {
            var343 = 1.0F;
         }

         float var7 = TGT_ANIM;
         float var274 = (var343 - var7) * 0.12F;
         TGT_ANIM = var64 + var274;
         if (var62 || var19 || !(TGT_ANIM < 0.01F)) {
            float var72;
            if (var19) {
               var72 = 1.0F;
            } else {
               var72 = Math.max(0.0F, Math.min(1.0F, TGT_ANIM));
            }

            String var21;
            float var22;
            int var23;
            String var24;
            boolean var25;
            boolean var26;
            boolean var27;
            if (!var62 && var19) {
               var21 = "Target";
               var22 = 0.7F;
               var23 = 4;
               var24 = "A10  Netherite Sword";
               var25 = var16.isGearVisible();
               var26 = var16.isDistanceVisible();
               var27 = var16.isHealthVisible();
            } else if (var62) {
               var21 = var17.getName().getString();
               float var519 = Math.max(0.0F, var17.getHealth());
               float var520 = Math.max(1.0F, var17.getMaxHealth());
               var22 = Math.max(0.0F, Math.min(1.0F, var519 / var520));
               var23 = (int)var2.player.distanceTo(var17);
               int var521 = 0;

               try {
                  var521 = var17.getArmorValue();
               } catch (Throwable var533) {
               }

               String var523 = var17.getItemInHand(InteractionHand.MAIN_HAND).getHoverName().getString();
               if (var523.length() > 14) {
                  var523 = var523.substring(0, 14);
               }

               var24 = "A" + var521 + "  " + var523;
               var25 = var16.isGearVisible();
               var26 = var16.isDistanceVisible();
               var27 = var16.isHealthVisible();
               C_NAME = var21;
               C_RATIO = var22;
               C_DIST = var23;
               C_GEAR = var24;
               C_SHOWGEAR = var25;
               C_SHOWDIST = var26;
               C_SHOWHEALTH = var27;
            } else {
               var21 = C_NAME;
               var22 = C_RATIO;
               var23 = C_DIST;
               var24 = C_GEAR;
               var25 = C_SHOWGEAR;
               var26 = C_SHOWDIST;
               var27 = C_SHOWHEALTH;
            }

            float var28 = var16.getWidth();
            float var29 = 65.0F;
            float var30 = var16.getHudX();
            float var31 = var16.getHudY();
            String var32 = var16.getAnchor();
            boolean var33 = "Bottom Center".equals(var32);
            byte var35 = -1;
            int var532 = var32.hashCode() ^ 22848936;
            switch (OpaqueControlFlow.transformSwitchKey(var532)) {
               case 32574239:
                  if (var32.equals("Bottom Left")) {
                     var35 = 2;
                  }
                  break;
               case 54779386:
                  if (var32.equals("Top Left")) {
                     var35 = 0;
                  }
                  break;
               case 92424610:
                  if (var32.equals("Bottom Center")) {
                     var35 = 3;
                  }
                  break;
               case 267418878:
                  if (var32.equals("Top Right")) {
                     var35 = 1;
                  }
            }

            var532 = var35 ^ 1571353104;
            float var524;
            float var525;
            switch (OpaqueControlFlow.transformSwitchKey(var532)) {
               case 91687080:
                  var524 = var3 - var28 - var30;
                  var525 = var31;
                  break;
               case 91687082:
                  var524 = var30;
                  var525 = var4 - var29 - var31;
                  break;
               case 91687084:
                  var524 = (var3 - var28) * 0.5F;
                  var525 = var4 - var29 - bottomCenterClear(var2, var3) - var31;
                  break;
               case 91687255:
                  var524 = var30;
                  var525 = var31;
                  break;
               default:
                  var524 = var3 - var28 - var30;
                  var525 = var4 - var29 - var31;
            }

            boolean var191;
            if (!var32.endsWith("Left")) {
               var191 = true;
            } else {
               var191 = false;
            }

            boolean var527 = var32.startsWith("Bottom");
            HudLayout.report("Target Hud", Math.round(var524), Math.round(var525), var28, var29);
            float var288;
            if (var33) {
               var288 = 0.0F;
            } else {
               float var287 = 1.0F - var72;
               float var388;
               if (var191) {
                  var388 = 28.0F;
               } else {
                  var388 = -28.0F;
               }

               var288 = var287 * var388;
            }

            float var36 = Math.round(var524 + var288);
            float var290 = 1.0F - var72;
            float var387;
            if (var527) {
               var387 = 16.0F;
            } else {
               var387 = -16.0F;
            }

            float var291 = var290 * var387;
            float var37 = Math.round(var525 + var291);
            int var38 = ThemeColors.getAccentRgb();
            int var39 = mix(ThemeColors.getSurfaceRgb(), var38, 0.02F);
            boolean var271;
            if (var16.isBlurEnabled() && fillBlurRRect(var0, var36, var37, var28, var29, 12.0F, var72)) {
               var271 = true;
            } else {
               var271 = false;
            }

            float var437 = 12.0F;
            float var476;
            if (var271) {
               var476 = var16.getBlurTint() * var72;
            } else {
               var476 = var72;
            }

            int var456 = tintA(var39, var476);
            ClarityDraw.fillRRect(var0, var36, var37, var28, var29, var437, var456);
            ClarityDraw.strokeRRect(var0, var36, var37, var28, var29, 12.0F, 1.0F, tintA(mix(ThemeColors.getBorderRgb(), var38, 0.1F), var72));
            int var134 = ThemeColors.getSurfaceRgb();
            int var344;
            if (ThemeColors.isLight()) {
               var344 = 0;
            } else {
               var344 = 16777215;
            }

            float var358 = 0.12F;
            int var10000 = mix(var134, var344, var358);
            float var439 = 12.0F;
            int var459 = tintA(var10000, 0.66F * var72);
            ClarityDraw.topHighlight(var0, var36, var37, var28, var29, var439, var459);
            float var42 = 34.0F;
            float var43 = var36 + 10.0F;
            float var44 = Math.round(var37 + (var29 - var42) * 0.5F);
            if (var62) {
               drawPlayerHead(var0, var2, var17, var43, var44, var42);
            } else {
               ClarityDraw.fillRRect(var0, var43, var44, var42, var42, var42 * 0.22F, tintA(1909293, var72));
            }

            ClarityDraw.strokeRRect(var0, var43, var44, var42, var42, var42 * 0.22F, 1.0F, tintA(ThemeColors.getBorderRgb(), var72));
            float var45 = var43 + var42 + 9.0F;
            float var46 = 10.0F;
            int var10004 = tintA(var38, var72);
            float var485 = var37 + 10.0F;
            ClarityDraw.text(var0, "inter-sb", 13.0F, 0.0F, var10004, 9, var45, var485, var21);
            if (var26) {
               var10004 = tintA(ThemeColors.getTextRgb(), var72);
               float var465 = var36 + var28 - var46;
               float var489 = var37 + 10.5F;
               String var509 = var23 + "m";
               ClarityDraw.text(var0, "inter-med", 12.0F, 0.0F, var10004, 12, var465, var489, var509);
            }

            if (var25) {
               var10004 = tintA(ThemeColors.getTextRgb(), var72);
               float var491 = var37 + 29.0F;
               ClarityDraw.text(var0, "inter-med", 11.0F, 0.0F, var10004, 9, var45, var491, var24);
            }

            if (var27) {
               float var48 = var37 + var29 - 15.0F;
               float var49 = Math.max(4.0F, var36 + var28 - var46 - var45);
               float var50 = 5.0F;
               setARGB(COL, ThemeColors.getBorderRgb(), var72);
               ClarityDraw.fillRRect(var0, var45, var48, var49, var50, 2.5F, COL);
               var10000 = Math.round(220.0F + -160.0F * var22);
               int var52 = Math.round(60.0F + 160.0F * var22);
               NVGColor var182 = COL;
               int var314 = var10000 << 16 | var52 << 8 | 60;
               setARGB(var182, var314, var72);
               ClarityDraw.fillRRect(var0, var45, var48, var49 * var22, var50, 2.5F, COL);
               ClarityDraw.strokeRRect(var0, var45, var48, var49, var50, 2.5F, 1.0F, tintA(mix(ThemeColors.getBorderRgb(), var38, 0.1F), var72));
               float var452 = 2.5F;
               int var470 = ThemeColors.getSurfaceRgb();
               int var501;
               if (ThemeColors.isLight()) {
                  var501 = 0;
               } else {
                  var501 = 16777215;
               }

               float var514 = 0.2F;
               int var472 = tintA(mix(var470, var501, var514), 0.66F * var72);
               ClarityDraw.topHighlight(var0, var45, var48, var49, var50, var452, var472);
            }
         }
      }
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   private static int ping(Minecraft var0) {
      int var20 = 1368876824;
      var20 = 742175712;

      ClientPacketListener var3;
      try {
         var3 = var0.getConnection();
         if (var3 == null) {
            var20 = 2072515026;
            var20 = 1077608422;
            return 0;
         }
      } catch (Throwable var23) {
         var20 = 141873417;
         return (byte)(141873417 ^ var20);
      }

      var20 = 1997675238;

      label87: {
         label88: {
            int var32;
            label89: {
               label69: {
                  PlayerInfo var4;
                  try {
                     var4 = var3.getPlayerInfo(var0.player.getUUID());
                     if (var4 == null) {
                        var20 = 1100982008;
                        var32 = 0;
                        break label89;
                     }
                  } catch (Throwable var22) {
                     switch (OpaqueControlFlow.transformStateKey(var20)) {
                        case -1198467277:
                           break label87;
                        case 217921474:
                           break label69;
                        case 391440184:
                           break label88;
                        default:
                           throw new RuntimeException("Error in hash");
                     }
                  }

                  var20 = 48930023;

                  try {
                     var32 = var4.getLatency();
                     var20 = 969093626;
                     return var32;
                  } catch (Throwable var21) {
                     switch (OpaqueControlFlow.transformStateKey(var20)) {
                        case -1198467277:
                           break label87;
                        case 217921474:
                           break;
                        case 391440184:
                           break label88;
                        default:
                           throw new RuntimeException("Error in hash");
                     }
                  }
               }

               var20 = 1240168433 ^ var20;
               return (byte)(141873417 ^ var20);
            }

            var20 = 1406631862;
            var20 = 2024739547;
            var20 = 969093626;
            return var32;
         }

         var20 = 178146798 ^ var20;
         return (byte)(141873417 ^ var20);
      }

      var20 = 2137443311 ^ var20;
      return (byte)(141873417 ^ var20);
   }

   private static void setARGB(NVGColor var0, int var1, float var2) {
      NanoVG.nvgRGBAf((var1 >> 16 & 0xFF) / 255.0F, (var1 >> 8 & 0xFF) / 255.0F, (var1 & 0xFF) / 255.0F, var2, var0);
   }

   static {
      HashMap var1 = new HashMap();
      HUD_ANIM = var1;
      HashMap var2 = new HashMap();
      HEAD_IMAGE_CACHE = var2;
      HashMap var5 = new HashMap();
      KB_ANIM = var5;
   }

   private static int pqzaylkgfnvqprnk(int var0, int var1) {
      return var1 ^ var0;
   }
}
