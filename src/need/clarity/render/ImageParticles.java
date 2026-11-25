package need.clarity.render;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ClarityRenderUtils$TexBatch;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import need.clarity.util.OpaqueControlFlow;

public final class ImageParticles {
   public static final String GLOW = "particle_glow";
   public static final String SNOWFLAKE = "particle_snowflake";
   private static final int MAX = 3000;
   private static final List<ImageParticles$P> LIST;
   private static final WorldRenderEvent$Listener LISTENER = ImageParticles::onRender;
   private static boolean registered = false;
   private static long lastNanos = 0L;

   private ImageParticles() {
   }

   public static String textureFor(String var0) {
      if (var0 == null) {
         return null;
      } else {
         byte var4 = -1;
         int var23 = var0.hashCode() ^ 584832346;
         switch (OpaqueControlFlow.transformSwitchKey(var23)) {
            case 62774918:
               if (var0.equals("Image Snowflake")) {
                  var4 = 1;
               }
               break;
            case 188819280:
               if (var0.equals("Image Glow")) {
                  var4 = 0;
               }
         }

         var23 = var4 ^ 1596617821;

         return switch (OpaqueControlFlow.transformSwitchKey(var23)) {
            case 140648024 -> "particle_snowflake";
            case 140648030 -> "particle_glow";
            default -> null;
         };
      }
   }

   public static void spawn(
      String var0,
      double var1,
      double var3,
      double var5,
      double var7,
      double var9,
      double var11,
      float var13,
      float var14,
      float var15,
      int var16,
      boolean var17
   ) {
      if (LIST.size() < 3000) {
         if (!registered) {
            registered = true;
            WorldRenderEvent.register(LISTENER);
         }

         ImageParticles$P var26 = new ImageParticles$P();
         var26.x = var1;
         var26.y = var3;
         var26.z = var5;
         var26.vx = var7;
         var26.vy = var9;
         var26.vz = var11;
         var26.life = Math.max(0.05F, var13);
         var26.size = var14;
         var26.gravity = var15;
         var26.rgb = var16 & 16777215;
         var26.tex = var0;
         var26.collide = var17;
         LIST.add(var26);
      }
   }

   public static void clear() {
      LIST.clear();
   }

   private static void onRender(PoseStack var0, float var1) {
      if (LIST.isEmpty()) {
         lastNanos = 0L;
      } else {
         Minecraft var14 = Minecraft.getInstance();
         if (var14 != null && var14.level != null && var14.player != null) {
            long var15 = System.nanoTime();
            float var143;
            if (lastNanos == 0L) {
               var143 = 0.0F;
            } else {
               var143 = (float)(var15 - lastNanos) / 1.0E9F;
            }

            float var17 = var143;
            lastNanos = var15;
            if (var143 > 0.1F) {
               var17 = 0.1F;
            }

            for (int var18 = LIST.size() - 1; var18 >= 0; var18 += -1) {
               ImageParticles$P var253 = LIST.get(var18);
               float var168 = var253.age + var17;
               var253.age = var168;
               if (var253.age >= var253.life) {
                  LIST.remove(var18);
               } else {
                  double var173 = var253.vy - var253.gravity * var17;
                  var253.vy = var173;
                  double var177 = var253.x + var253.vx * var17;
                  var253.x = var177;
                  double var181 = var253.y + var253.vy * var17;
                  var253.y = var181;
                  double var185 = var253.z + var253.vz * var17;
                  var253.z = var185;
                  if (var253.collide && !var14.level.getBlockState(BlockPos.containing(var253.x, var253.y, var253.z)).isAir()) {
                     LIST.remove(var18);
                  }
               }
            }

            if (!LIST.isEmpty()) {
               Vec3 var252 = ClarityRenderUtils.getCameraPos();
               Map<String, List<ImageParticles$P>> var19 = new HashMap<>();

               for (ImageParticles$P var21 : LIST) {
                  var19.computeIfAbsent(var21.tex, var0x -> new ArrayList<>()).add(var21);
               }

               for (Entry<String, List<ImageParticles$P>> var255 : var19.entrySet()) {
                  Identifier var22 = FxTextures.get(var255.getKey());
                  if (var22 != null) {
                     List<ImageParticles$P> var23 = var255.getValue();
                     var23.sort(Comparator.comparingDouble((ImageParticles$P var1x) -> -distSq(var1x, var252)));
                     ClarityRenderUtils$TexBatch var24 = ClarityRenderUtils.beginTextured(var0, var22);

                     for (ImageParticles$P var26 : var23) {
                        float var10000 = Math.min(1.0F, var26.age / 0.15F);
                        float var10001 = Math.min(1.0F, (var26.life - var26.age) / (var26.life * 0.35F));
                        float var99 = 0.0F;
                        float var160 = Math.min(var10000, var10001);
                        int var256 = Math.round(Math.max(var99, var160) * 255.0F) << 24 | var26.rgb;
                        double var31 = var26.size * 0.5;
                        double var210 = var26.x;
                        double var236 = var26.y;
                        double var250 = var26.z;
                        Vec3 var165 = new Vec3(var210, var236, var250);
                        double var10 = 0.0;
                        int var13 = var256;
                        var24.billboard(var165, var31, var31, var10, var13);
                     }

                     var24.end();
                  }
               }
            }
         } else {
            LIST.clear();
         }
      }
   }

   private static double distSq(ImageParticles$P var0, Vec3 var1) {
      double var6 = var0.x - var1.x;
      double var8 = var0.y - var1.y;
      double var10 = var0.z - var1.z;
      return var6 * var6 + var8 * var8 + var10 * var10;
   }

   static {
      ArrayList var0 = new ArrayList();
      LIST = var0;
   }
}
