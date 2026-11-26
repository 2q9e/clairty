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

   public static String textureFor(String settingName) {
      if (settingName == null) {
         return null;
      } else {
         byte textureVariant = -1;
         int transformedVariantKey = settingName.hashCode() ^ 584832346;
         switch (OpaqueControlFlow.transformSwitchKey(transformedVariantKey)) {
            case 62774918:
               if (settingName.equals("Image Snowflake")) {
                  textureVariant = 1;
               }
               break;
            case 188819280:
               if (settingName.equals("Image Glow")) {
                  textureVariant = 0;
               }
         }

         transformedVariantKey = textureVariant ^ 1596617821;

         return switch (OpaqueControlFlow.transformSwitchKey(transformedVariantKey)) {
            case 140648024 -> "particle_snowflake";
            case 140648030 -> "particle_glow";
            default -> null;
         };
      }
   }

   public static void spawn(
      String textureKey,
      double x,
      double y,
      double z,
      double velocityX,
      double velocityY,
      double velocityZ,
      float lifetimeSeconds,
      float size,
      float gravity,
      int rgbColor,
      boolean collideWithBlocks
   ) {
      if (LIST.size() < 3000) {
         if (!registered) {
            registered = true;
            WorldRenderEvent.register(LISTENER);
         }

         ImageParticles$P particle = new ImageParticles$P();
         particle.x = x;
         particle.y = y;
         particle.z = z;
         particle.velocityX = velocityX;
         particle.velocityY = velocityY;
         particle.velocityZ = velocityZ;
         particle.life = Math.max(0.05F, lifetimeSeconds);
         particle.size = size;
         particle.gravity = gravity;
         particle.rgb = rgbColor & 16777215;
         particle.textureKey = textureKey;
         particle.collide = collideWithBlocks;
         LIST.add(particle);
      }
   }

   public static void clear() {
      LIST.clear();
   }

   private static void onRender(PoseStack poseStack, float partialTick) {
      if (LIST.isEmpty()) {
         lastNanos = 0L;
      } else {
         Minecraft minecraftClient = Minecraft.getInstance();
         if (minecraftClient != null && minecraftClient.level != null && minecraftClient.player != null) {
            long currentNanos = System.nanoTime();
            float frameDeltaSeconds;
            if (lastNanos == 0L) {
               frameDeltaSeconds = 0.0F;
            } else {
               frameDeltaSeconds = (float)(currentNanos - lastNanos) / 1.0E9F;
            }

            float simulationDeltaSeconds = frameDeltaSeconds;
            lastNanos = currentNanos;
            if (frameDeltaSeconds > 0.1F) {
               simulationDeltaSeconds = 0.1F;
            }

            for (int particleIndex = LIST.size() - 1; particleIndex >= 0; particleIndex += -1) {
               ImageParticles$P particle = LIST.get(particleIndex);
               float updatedAge = particle.age + simulationDeltaSeconds;
               particle.age = updatedAge;
               if (particle.age >= particle.life) {
                  LIST.remove(particleIndex);
               } else {
                  double updatedVelocityY = particle.velocityY - particle.gravity * simulationDeltaSeconds;
                  particle.velocityY = updatedVelocityY;
                  double updatedX = particle.x + particle.velocityX * simulationDeltaSeconds;
                  particle.x = updatedX;
                  double updatedY = particle.y + particle.velocityY * simulationDeltaSeconds;
                  particle.y = updatedY;
                  double updatedZ = particle.z + particle.velocityZ * simulationDeltaSeconds;
                  particle.z = updatedZ;
                  if (particle.collide && !minecraftClient.level.getBlockState(BlockPos.containing(particle.x, particle.y, particle.z)).isAir()) {
                     LIST.remove(particleIndex);
                  }
               }
            }

            if (!LIST.isEmpty()) {
               Vec3 cameraPosition = ClarityRenderUtils.getCameraPos();
               Map<String, List<ImageParticles$P>> particlesByTexture = new HashMap<>();

               for (ImageParticles$P particleEntry : LIST) {
                  particlesByTexture.computeIfAbsent(particleEntry.textureKey, textureKey -> new ArrayList<>()).add(particleEntry);
               }

               for (Entry<String, List<ImageParticles$P>> textureEntry : particlesByTexture.entrySet()) {
                  Identifier textureIdentifier = FxTextures.get(textureEntry.getKey());
                  if (textureIdentifier != null) {
                     List<ImageParticles$P> texturedParticles = textureEntry.getValue();
                     texturedParticles.sort(Comparator.comparingDouble((ImageParticles$P particle) -> -distSq(particle, cameraPosition)));
                     ClarityRenderUtils$TexBatch textureBatch = ClarityRenderUtils.beginTextured(poseStack, textureIdentifier);

                     for (ImageParticles$P particle : texturedParticles) {
                        float fadeInAlpha = Math.min(1.0F, particle.age / 0.15F);
                        float fadeOutAlpha = Math.min(1.0F, (particle.life - particle.age) / (particle.life * 0.35F));
                        float minimumAlpha = 0.0F;
                        float particleAlpha = Math.min(fadeInAlpha, fadeOutAlpha);
                        int billboardColor = Math.round(Math.max(minimumAlpha, particleAlpha) * 255.0F) << 24 | particle.rgb;
                        double halfSize = particle.size * 0.5;
                        double particleX = particle.x;
                        double particleY = particle.y;
                        double particleZ = particle.z;
                        Vec3 particlePosition = new Vec3(particleX, particleY, particleZ);
                        double billboardRotation = 0.0;
                        int color = billboardColor;
                        textureBatch.billboard(particlePosition, halfSize, halfSize, billboardRotation, color);
                     }

                     textureBatch.end();
                  }
               }
            }
         } else {
            LIST.clear();
         }
      }
   }

   private static double distSq(ImageParticles$P particle, Vec3 cameraPosition) {
      double deltaX = particle.x - cameraPosition.x;
      double deltaY = particle.y - cameraPosition.y;
      double deltaZ = particle.z - cameraPosition.z;
      return deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ;
   }

   static {
      ArrayList particles = new ArrayList();
      LIST = particles;
   }
}
