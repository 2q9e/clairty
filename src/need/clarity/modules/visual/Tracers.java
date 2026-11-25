package need.clarity.modules.visual;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.config.ClarityConfig;
import need.clarity.modules.ModuleBase;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import need.clarity.util.OpaqueControlFlow;

public class Tracers extends ModuleBase {
   private static Tracers b;
   private final WorldRenderEvent$Listener c = this::a;
   public static final String a = "Arrows";
   private static final String d = "Crosshair Arrows";

   @SuppressWarnings("unchecked")
   private static <T extends Throwable> RuntimeException sneakyThrow(Throwable throwable) throws T {
      throw (T)throwable;
   }

   public Tracers() {
      super("Tracers", "Visual");
      b = this;
   }

   @Override
   public void onEnable() {
      WorldRenderEvent.register(this.c);
   }

   @Override
   public void onDisable() {
      WorldRenderEvent.unregister(this.c);
   }

   public static boolean a() {
      Tracers var3 = b;
      if (var3 != null && var3.isEnabled()) {
         String var4 = var3.getSetting("Style", "Lines");
         boolean var16;
         if (!"Arrows".equals(var4) && !"Crosshair Arrows".equals(var4)) {
            var16 = false;
         } else {
            var16 = true;
         }

         return var16;
      } else {
         return false;
      }
   }

   public String b() {
      String var4 = this.getSetting("Arrow Image", "Smooth");
      byte var5 = -1;
      int var25 = var4.hashCode() ^ 2122671736;
      switch (OpaqueControlFlow.transformSwitchKey(var25)) {
         case 32417189:
            if (var4.equals("Triangle 1")) {
               var5 = 0;
            }
            break;
         case 32417191:
            if (var4.equals("Triangle 2")) {
               var5 = 1;
            }
      }

      var25 = var5 ^ 899187894;

      return switch (OpaqueControlFlow.transformSwitchKey(var25)) {
         case 131577016 -> "arrow_triangle1";
         case 131577018 -> "arrow_triangle2";
         default -> "arrow_smooth";
      };
   }

   public float c() {
      String var4 = this.getSetting("Arrow Image", "Smooth");
      byte var5 = -1;
      int var25 = var4.hashCode() ^ 1749315493;
      switch (OpaqueControlFlow.transformSwitchKey(var25)) {
         case 11799854:
            if (var4.equals("Triangle 2")) {
               var5 = 1;
            }
            break;
         case 11799891:
            if (var4.equals("Triangle 1")) {
               var5 = 0;
            }
      }

      var25 = var5 ^ 636411302;

      return switch (OpaqueControlFlow.transformSwitchKey(var25)) {
         case 159312029 -> 0.071F;
         case 159312031 -> 0.052F;
         default -> 0.098F;
      };
   }

   public float d() {
      return this.getSetting("Arrow Distance", 60.0F);
   }

   public float e() {
      return this.getSetting("Arrow Scale", 22.0F);
   }

   private TracerSnapshot b(float var1) {
      Minecraft var13 = Minecraft.getInstance();
      int var14 = this.getSetting("Alpha", 200);
      int var15 = a(this.getSetting("Player Colour", "#ff4444"), var14, false);
      int var16 = a(this.getSetting("Mob Colour", "#44ff44"), var14, true);
      int var17 = a(this.getSetting("Tracer Colour", "#ffb52e"), var14, false);
      boolean var18 = this.a("Players");
      boolean var19 = this.a("Mobs");
      boolean var20 = this.a("Entities");
      java.util.ArrayList var49 = new java.util.ArrayList();
      java.util.ArrayList var21 = var49;
      java.util.ArrayList var50 = new java.util.ArrayList();
      java.util.ArrayList var22 = var50;
      java.util.ArrayList var51 = new java.util.ArrayList();
      java.util.ArrayList var23 = var51;

      for (Entity var25 : var13.level.entitiesForRendering()) {
         if (var25 != var13.player && var25.isAlive()) {
            double var105 = var25.xOld + (var25.getX() - var25.xOld) * var1;
            double var119 = var25.yOld + (var25.getY() - var25.yOld) * var1 + var25.getBbHeight() * 0.5;
            double var143 = var25.zOld + (var25.getZ() - var25.zOld) * var1;
            Vec3 var64 = new Vec3(var105, var119, var143);
            if (var18 && var25 instanceof Player) {
               var21.add(var64);
            } else if (var19 && var25 instanceof Mob) {
               var22.add(var64);
            } else if (var20 && !(var25 instanceof LivingEntity)) {
               var23.add(var64);
            }
         }
      }

      int var146 = a(var17, var14 / 2);
      return new TracerSnapshot(var21, var22, var23, var15, var16, var146);
   }

   public List<TracerMarker> a(float var1) {
      Minecraft var5 = Minecraft.getInstance();
      java.util.ArrayList var10 = new java.util.ArrayList();
      java.util.ArrayList var6 = var10;
      if (var5.level != null && var5.player != null) {
         TracerSnapshot var7 = this.b(var1);

         for (Vec3 var3 : var7.players()) {
            int var61 = var7.playerArgb();
            TracerMarker var52 = new TracerMarker(var3, var61);
            var6.add(var52);
         }

         for (Vec3 var70 : var7.mobs()) {
            int var65 = var7.mobArgb();
            TracerMarker var58 = new TracerMarker(var70, var65);
            var6.add(var58);
         }

         for (Vec3 var69 : var7.entities()) {
            int var63 = var7.entityArgb();
            TracerMarker var53 = new TracerMarker(var69, var63);
            var6.add(var53);
         }

         Vec3 var68 = ClarityRenderUtils.getCameraPos();
         var6.sort(Comparator.<TracerMarker>comparingDouble(marker -> marker.pos().distanceToSqr(var68)).reversed());
         return var6;
      } else {
         return var10;
      }
   }

   private void a(PoseStack var1, float var2) {
      Minecraft var9 = Minecraft.getInstance();
      if (var9.level != null && var9.player != null) {
         if (!a()) {
            int var10 = this.getSetting("Alpha", 200);
            float var11 = this.getSetting("Thickness", 2.0F);
            TracerSnapshot var12 = this.b(var2);
            int var13 = var12.playerArgb();
            int var14 = var12.mobArgb();
            int var15 = a(var12.entityArgb(), var10);
            List var16 = var12.players();
            List var17 = var12.mobs();
            List var18 = var12.entities();
            if (!var16.isEmpty()) {
               ClarityRenderUtils.drawTracers(var1, var2, var16, var13, var11);
            }

            if (!var17.isEmpty()) {
               ClarityRenderUtils.drawTracers(var1, var2, var17, var14, var11);
            }

            if (!var18.isEmpty()) {
               ClarityRenderUtils.drawTracers(var1, var2, var18, a(var15, var10 / 2), var11);
            }
         }
      }
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   private boolean a(String var1) {
      int var45 = 1174159480;
      var45 = 144830361;

      JsonObject var4;
      try {
         var4 = ClarityConfig.getCurrent().getAsJsonObject("Tracers");
         if (var4 == null) {
            var45 = 603439914;
            var45 = 1753040100;
            return true;
         }
      } catch (Exception var48) {
         var45 = 2110367574;
         return ((byte)(2110367575 ^ var45)) != 0;
      }

      var45 = 1904118957;

      JsonObject var5;
      try {
         var5 = var4.getAsJsonObject("values");
         if (var5 == null) {
            var45 = 1419695101;
            var45 = 174873698;
            return true;
         }
      } catch (Exception var51) {
         var45 = 2110367574;
         return ((byte)(2110367575 ^ var45)) != 0;
      }

      var45 = 1693832711;

      label184: {
         label185: {
            label152: {
               JsonElement var6;
               label134: {
                  label133: {
                     try {
                        var6 = var5.get("Tracer Mode");
                        if (var6 != null) {
                           var45 = 616570538;
                           if (var6.isJsonArray()) {
                              break label134;
                           }

                           var45 = 1143686488;
                           break label133;
                        }
                     } catch (Exception var50) {
                        switch (OpaqueControlFlow.transformStateKey(var45)) {
                           case 559557314:
                              break label152;
                           case 637597009:
                              break label185;
                           case 665759803:
                              break label184;
                           default:
                              throw sneakyThrow(new IllegalAccessException("Error in hash"));
                        }
                     }

                     var45 = 1143686488;
                  }

                  try {
                     var45 = 115028427;
                     return true;
                  } catch (Exception var49) {
                     switch (OpaqueControlFlow.transformStateKey(var45)) {
                        case 559557314:
                           break label152;
                        case 637597009:
                           break label185;
                        case 665759803:
                           break label184;
                        default:
                           throw sneakyThrow(new IllegalAccessException("Error in hash"));
                     }
                  }
               }

               var45 = 638943195;

               label186: {
                  label187: {
                     label188: {
                        label189: {
                           label190: {
                              label93: {
                                 Iterator var7;
                                 try {
                                    var7 = var6.getAsJsonArray().iterator();
                                    var45 = 1417028306;
                                 } catch (Exception var47) {
                                    switch (OpaqueControlFlow.transformStateKey(var45)) {
                                       case -1934299120:
                                          break label189;
                                       case -1548675438:
                                          break label187;
                                       case 816578265:
                                          break label93;
                                       case 1336525408:
                                          break label188;
                                       case 1708252097:
                                          break label190;
                                       default:
                                          throw new RuntimeException("Error in hash");
                                    }
                                 }

                                 label90:
                                 while (true) {
                                    label88: {
                                       label87: {
                                          try {
                                             if (!var7.hasNext()) {
                                                break label186;
                                             }

                                             var45 = 167065676;
                                             JsonElement var8 = (JsonElement)var7.next();
                                             if (var8.isJsonPrimitive()) {
                                                var45 = 750402424;
                                                if (!var8.getAsString().equals(var1)) {
                                                   break label87;
                                                }

                                                var45 = 295083522;
                                                var45 = 13293350;
                                                return true;
                                             }
                                          } catch (Exception var46) {
                                             switch (OpaqueControlFlow.transformStateKey(var45)) {
                                                case -1934299120:
                                                   break label189;
                                                case -1548675438:
                                                   break label187;
                                                case 816578265:
                                                   break label90;
                                                case 1336525408:
                                                   break label188;
                                                case 1708252097:
                                                   break label190;
                                                default:
                                                   throw new RuntimeException("Error in hash");
                                             }
                                          }

                                          var45 = 425060261;
                                          break label88;
                                       }

                                       var45 = 425060261;
                                    }

                                    var45 = 1909010006;
                                    var45 = 1200668634;
                                    var45 = 1417028306;
                                 }
                              }

                              var45 = 1541200013 ^ var45;
                              return ((byte)(2110367575 ^ var45)) != 0;
                           }

                           var45 = zfyrbrtpnruylmhk(var45, 1366531118);
                           return ((byte)(2110367575 ^ var45)) != 0;
                        }

                        var45 = zfyrbrtpnruylmhk(var45, 1818179924);
                        return ((byte)(2110367575 ^ var45)) != 0;
                     }

                     var45 = 1950129946 ^ var45;
                     return ((byte)(2110367575 ^ var45)) != 0;
                  }

                  var45 = 700417412 ^ var45;
                  return ((byte)(2110367575 ^ var45)) != 0;
               }

               var45 = 228678116;
               var45 = 1029473284;
               return false;
            }

            var45 = 971170318 ^ var45;
            return ((byte)(2110367575 ^ var45)) != 0;
         }

         var45 = 1493809660 ^ var45;
         return ((byte)(2110367575 ^ var45)) != 0;
      }

      var45 = zfyrbrtpnruylmhk(var45, 423391569);
      return ((byte)(2110367575 ^ var45)) != 0;
   }

   private static int a(String var0, int var1, boolean var2) {
      int var10000 = ThemeColors.resolveRgb(var0, 16758062, var2);
      int var10 = (var1 & 0xFF) << 24;
      int var15 = var10000 & 16777215;
      return var10 | var15;
   }

   private static int a(int var0, int var1) {
      return var0 & 16777215 | (var1 & 0xFF) << 24;
   }

   public static Tracers f() {
      return b;
   }

   private static int zfyrbrtpnruylmhk(int var0, int var1) {
      return var0 ^ var1;
   }
}
