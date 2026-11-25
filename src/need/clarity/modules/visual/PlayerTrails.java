package need.clarity.modules.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.modules.ModuleBase;
import need.clarity.render.worldfx.WorldFx;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.phys.Vec3;

public class PlayerTrails extends ModuleBase {
   public static final String[] TRAIL_STYLES = {"Energy", "Ribbon", "Lightning", "Comet", "Wind", "Aurora", "Silk", "Ethereal"};

   private static final int SPLINE_STEPS_PER_SEGMENT = 4;
   private static final float RIBBON_SCALE = 1.4F;
   private static final long ANIMATION_START_NANOS = System.nanoTime();

   private final Map<Integer, ArrayDeque<PlayerTrailSample>> trailsByPlayerId;
   private final WorldRenderEvent$Listener worldRenderListener;
   private double[] pointX = new double[64];
   private double[] pointY = new double[64];
   private double[] pointZ = new double[64];
   private double[] pointProgress = new double[64];
   private float[] interpolatedX = new float[256];
   private float[] interpolatedY = new float[256];
   private float[] interpolatedZ = new float[256];
   private float[] interpolatedProgress = new float[256];

   public PlayerTrails() {
      super("Player Trails", "Visual");
      this.trailsByPlayerId = new HashMap<>();
      this.worldRenderListener = this::renderTrails;
      if (this.isEnabled()) {
         WorldRenderEvent.register(this.worldRenderListener);
      }
   }

   @Override
   public void onEnable() {
      WorldRenderEvent.register(this.worldRenderListener);
   }

   @Override
   public void onDisable() {
      WorldRenderEvent.unregister(this.worldRenderListener);
      this.trailsByPlayerId.clear();
   }

   private float trailDurationSeconds() {
      int lengthSetting = this.getSetting("Length", 30);
      return Math.max(5, lengthSetting) / 20.0F;
   }

   private double trailVerticalOffset() {
      return this.getSetting("Height", 0.1F).floatValue();
   }

   private boolean shouldTrackPlayer(AbstractClientPlayer player, Minecraft minecraft) {
      if (!player.isAlive() || player.isSpectator()) {
         return false;
      }

      return player == minecraft.player ? this.getSetting("Self", true) : this.getSetting("Others", true);
   }

   @Override
   public void onTick() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level != null && minecraft.player != null) {
         long currentTimeNanos = System.nanoTime();
         long trailLifetimeNanos = (long)(this.trailDurationSeconds() * 1.0E9);
         double verticalOffset = this.trailVerticalOffset();
         HashSet<Integer> activePlayerIds = new HashSet<>();

         for (AbstractClientPlayer player : minecraft.level.players()) {
            if (this.shouldTrackPlayer(player, minecraft)) {
               int playerId = player.getId();
               activePlayerIds.add(playerId);
               ArrayDeque<PlayerTrailSample> trail = this.trailsByPlayerId.computeIfAbsent(playerId, ignored -> new ArrayDeque<>());
               double x = player.getX();
               double y = player.getY() + verticalOffset;
               double z = player.getZ();
               PlayerTrailSample newestSample = trail.peekFirst();

               if (newestSample == null
                  || square(newestSample.x - x) + square(newestSample.y - y) + square(newestSample.z - z) > 9.0E-4) {
                  trail.addFirst(new PlayerTrailSample(x, y, z, currentTimeNanos));
               }

               while (!trail.isEmpty() && currentTimeNanos - trail.peekLast().timestampNanos > trailLifetimeNanos) {
                  trail.removeLast();
               }

               while (trail.size() > 120) {
                  trail.removeLast();
               }
            }
         }

         this.trailsByPlayerId.keySet().removeIf(playerId -> !activePlayerIds.contains(playerId));
      }
   }

   private void renderTrails(PoseStack poseStack, float partialTick) {
      if (!this.isEnabled() || this.trailsByPlayerId.isEmpty()) {
         return;
      }

      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level == null) {
         return;
      }

      String selectedStyle = this.getSetting("Style", "Energy");
      int styleIndex = styleIndex(selectedStyle);
      String colorMode = this.getSetting("Color Mode", "Custom");
      float[] primaryColor = rgbToFloats(ThemeColors.resolveRgb(this.getSetting("Colour", "#00AAFF"), 43775, false));
      float[] secondaryColor = rgbToFloats(ThemeColors.resolveRgb(this.getSetting("Second Colour", "#B45CFF"), 11820287, true));
      float trailWidth = Math.max(0.02F, this.getSetting("Trail Width", 0.3F));
      if (styleIndex == 2) {
         trailWidth *= 1.6F;
      }
      if (styleIndex == 4 || styleIndex == 7) {
         trailWidth *= 1.8F;
      }

      float opacity = clamp(this.getSetting("Opacity", 0.9F), 0.0F, 1.0F);
      float speed = Math.max(0.0F, this.getSetting("Speed", 1.0F));
      boolean throughWalls = this.getSetting("Through Walls", false);
      double elapsedSeconds = (System.nanoTime() - ANIMATION_START_NANOS) / 1.0E9;
      float animationTime = (float)(elapsedSeconds * speed % 3600.0);
      float trailDuration = this.trailDurationSeconds();
      long currentTimeNanos = System.nanoTime();
      Vec3 cameraPosition = ClarityRenderUtils.getCameraPos();
      double verticalOffset = this.trailVerticalOffset();
      WorldFx.begin();

      for (AbstractClientPlayer player : minecraft.level.players()) {
         ArrayDeque<PlayerTrailSample> trail = this.trailsByPlayerId.get(player.getId());
         if (trail == null || trail.isEmpty() || !this.shouldTrackPlayer(player, minecraft)) {
            continue;
         }

         int pointCount = trail.size() + 1;
         this.ensurePointCapacity(pointCount);

         double playerX = player.xo + (player.getX() - player.xo) * partialTick;
         double playerY = player.yo + (player.getY() - player.yo) * partialTick + verticalOffset;
         double playerZ = player.zo + (player.getZ() - player.zo) * partialTick;
         this.pointX[0] = playerX - cameraPosition.x;
         this.pointY[0] = playerY - cameraPosition.y;
         this.pointZ[0] = playerZ - cameraPosition.z;
         this.pointProgress[0] = 0.0;

         int validPointCount = 1;
         for (PlayerTrailSample sample : trail) {
            double sampleAge = (currentTimeNanos - sample.timestampNanos) / 1.0E9 / trailDuration;
            if (sampleAge >= 1.0) {
               break;
            }

            double x = sample.x - cameraPosition.x;
            double y = sample.y - cameraPosition.y;
            double z = sample.z - cameraPosition.z;
            boolean duplicatesPlayerPosition = validPointCount == 1
               && square(x - this.pointX[0]) + square(y - this.pointY[0]) + square(z - this.pointZ[0]) < 4.0E-4;
            if (!duplicatesPlayerPosition) {
               this.pointX[validPointCount] = x;
               this.pointY[validPointCount] = y;
               this.pointZ[validPointCount] = z;
               this.pointProgress[validPointCount] = Math.max(sampleAge, this.pointProgress[validPointCount - 1] + 1.0E-4);
               validPointCount++;
            }
         }

         if (validPointCount >= 2) {
            int interpolatedPointCount = this.resampleTrailPoints(validPointCount);
            float playerHue = playerHue(player.getId());
            this.drawTrail(
               interpolatedPointCount,
               trailWidth,
               colorMode,
               primaryColor,
               secondaryColor,
               animationTime,
               playerHue
            );
         }
      }

      if (!WorldFx.isEmpty()) {
         WorldFx.flush("trail", throughWalls, shader -> {
            shader.setUniform1f("uTime", animationTime);
            shader.setUniform1i("uStyle", styleIndex);
            shader.setUniform1f("uOpacity", opacity);
         });
      }
   }

   private int resampleTrailPoints(int pointCount) {
      int requiredVertexCount = (pointCount - 1) * SPLINE_STEPS_PER_SEGMENT + 1;
      if (this.interpolatedX.length < requiredVertexCount) {
         int capacity = requiredVertexCount * 2;
         this.interpolatedX = new float[capacity];
         this.interpolatedY = new float[capacity];
         this.interpolatedZ = new float[capacity];
         this.interpolatedProgress = new float[capacity];
      }

      int outputIndex = 0;
      for (int segment = 0; segment < pointCount - 1; segment++) {
         int previous = Math.max(segment - 1, 0);
         int next = segment + 1;
         int following = Math.min(segment + 2, pointCount - 1);

         for (int step = 0; step < SPLINE_STEPS_PER_SEGMENT; step++) {
            double amount = step / (double)SPLINE_STEPS_PER_SEGMENT;
            double amountSquared = amount * amount;
            double amountCubed = amountSquared * amount;
            this.interpolatedX[outputIndex] = (float)catmullRom(
               this.pointX[previous], this.pointX[segment], this.pointX[next], this.pointX[following], amount, amountSquared, amountCubed
            );
            this.interpolatedY[outputIndex] = (float)catmullRom(
               this.pointY[previous], this.pointY[segment], this.pointY[next], this.pointY[following], amount, amountSquared, amountCubed
            );
            this.interpolatedZ[outputIndex] = (float)catmullRom(
               this.pointZ[previous], this.pointZ[segment], this.pointZ[next], this.pointZ[following], amount, amountSquared, amountCubed
            );
            this.interpolatedProgress[outputIndex] = (float)(
               this.pointProgress[segment] + (this.pointProgress[next] - this.pointProgress[segment]) * amount
            );
            outputIndex++;
         }
      }

      int lastPoint = pointCount - 1;
      this.interpolatedX[outputIndex] = (float)this.pointX[lastPoint];
      this.interpolatedY[outputIndex] = (float)this.pointY[lastPoint];
      this.interpolatedZ[outputIndex] = (float)this.pointZ[lastPoint];
      this.interpolatedProgress[outputIndex] = (float)this.pointProgress[lastPoint];
      return outputIndex + 1;
   }

   private static double catmullRom(double p0, double p1, double p2, double p3, double amount, double amountSquared, double amountCubed) {
      return 0.5
         * (2.0 * p1 + (-p0 + p2) * amount + (2.0 * p0 - 5.0 * p1 + 4.0 * p2 - p3) * amountSquared
            + (-p0 + 3.0 * p1 - 3.0 * p2 + p3) * amountCubed);
   }

   private void drawTrail(
      int pointCount,
      float trailWidth,
      String colorMode,
      float[] primaryColor,
      float[] secondaryColor,
      float animationTime,
      float playerHue
   ) {
      float previousNormalX = 0.0F;
      float previousNormalY = 1.0F;
      float previousNormalZ = 0.0F;
      float totalDistance = 0.0F;
      float[] previousLeft = new float[3];
      float[] previousRight = new float[3];
      float[] currentLeft = new float[3];
      float[] currentRight = new float[3];
      float[] previousColor = new float[3];
      float[] currentColor = new float[3];
      float previousDistance = 0.0F;

      for (int index = 0; index < pointCount; index++) {
         if (index > 0) {
            double deltaX = this.interpolatedX[index] - this.interpolatedX[index - 1];
            double deltaY = this.interpolatedY[index] - this.interpolatedY[index - 1];
            double deltaZ = this.interpolatedZ[index] - this.interpolatedZ[index - 1];
            totalDistance += (float)Math.sqrt(square(deltaX) + square(deltaY) + square(deltaZ));
         }

         int tangentStart = Math.max(index - 1, 0);
         int tangentEnd = Math.min(index + 1, pointCount - 1);
         float tangentX = this.interpolatedX[tangentEnd] - this.interpolatedX[tangentStart];
         float tangentY = this.interpolatedY[tangentEnd] - this.interpolatedY[tangentStart];
         float tangentZ = this.interpolatedZ[tangentEnd] - this.interpolatedZ[tangentStart];
         float positionX = this.interpolatedX[index];
         float positionY = this.interpolatedY[index];
         float positionZ = this.interpolatedZ[index];
         float normalX = tangentY * positionZ - tangentZ * positionY;
         float normalY = tangentZ * positionX - tangentX * positionZ;
         float normalZ = tangentX * positionY - tangentY * positionX;
         float normalLength = (float)Math.sqrt(normalX * normalX + normalY * normalY + normalZ * normalZ);

         if (normalLength > 1.0E-6F) {
            normalX /= normalLength;
            normalY /= normalLength;
            normalZ /= normalLength;
            previousNormalX = normalX;
            previousNormalY = normalY;
            previousNormalZ = normalZ;
         } else {
            normalX = previousNormalX;
            normalY = previousNormalY;
            normalZ = previousNormalZ;
         }

         float progress = this.interpolatedProgress[index];
         float halfWidth = trailWidth * 0.5F * (1.0F - 0.55F * progress) * RIBBON_SCALE;
         currentLeft[0] = positionX + normalX * halfWidth;
         currentLeft[1] = positionY + normalY * halfWidth;
         currentLeft[2] = positionZ + normalZ * halfWidth;
         currentRight[0] = positionX - normalX * halfWidth;
         currentRight[1] = positionY - normalY * halfWidth;
         currentRight[2] = positionZ - normalZ * halfWidth;
         colorAtProgress(colorMode, primaryColor, secondaryColor, progress, totalDistance, animationTime, playerHue, currentColor);

         if (index > 0) {
            float previousProgress = this.interpolatedProgress[index - 1];
            addTrailVertex(previousLeft, previousProgress, RIBBON_SCALE, previousColor, previousDistance, playerHue);
            addTrailVertex(previousRight, previousProgress, -RIBBON_SCALE, previousColor, previousDistance, playerHue);
            addTrailVertex(currentLeft, progress, RIBBON_SCALE, currentColor, totalDistance, playerHue);
            addTrailVertex(previousRight, previousProgress, -RIBBON_SCALE, previousColor, previousDistance, playerHue);
            addTrailVertex(currentRight, progress, -RIBBON_SCALE, currentColor, totalDistance, playerHue);
            addTrailVertex(currentLeft, progress, RIBBON_SCALE, currentColor, totalDistance, playerHue);
         }

         System.arraycopy(currentLeft, 0, previousLeft, 0, 3);
         System.arraycopy(currentRight, 0, previousRight, 0, 3);
         System.arraycopy(currentColor, 0, previousColor, 0, 3);
         previousDistance = totalDistance;
      }
   }

   private static void addTrailVertex(float[] position, float u, float v, float[] color, float distance, float playerHue) {
      WorldFx.vertex(position[0], position[1], position[2], u, v, color[0], color[1], color[2], 1.0F, distance, playerHue);
   }

   private static void colorAtProgress(
      String colorMode,
      float[] primaryColor,
      float[] secondaryColor,
      float progress,
      float distance,
      float animationTime,
      float playerHue,
      float[] outputColor
   ) {
      switch (colorMode) {
         case "Rainbow" -> hsvToRgb(distance * 0.07F - animationTime * 0.25F + playerHue, 0.75F, 1.0F, outputColor);
         case "Gradient" -> {
            for (int channel = 0; channel < 3; channel++) {
               outputColor[channel] = primaryColor[channel] + (secondaryColor[channel] - primaryColor[channel]) * progress;
            }
         }
         default -> System.arraycopy(primaryColor, 0, outputColor, 0, 3);
      }
   }

   private void ensurePointCapacity(int requiredPointCount) {
      if (this.pointX.length < requiredPointCount) {
         int capacity = requiredPointCount * 2;
         this.pointX = new double[capacity];
         this.pointY = new double[capacity];
         this.pointZ = new double[capacity];
         this.pointProgress = new double[capacity];
      }
   }

   private static float playerHue(int playerId) {
      float hue = playerId * 0.6180339F;
      return hue - (float)Math.floor(hue);
   }

   private static double square(double value) {
      return value * value;
   }

   private static float clamp(float value, float minimum, float maximum) {
      return Math.max(minimum, Math.min(maximum, value));
   }

   private static int styleIndex(String style) {
      return switch (style) {
         case "Ribbon" -> 1;
         case "Lightning" -> 2;
         case "Comet" -> 3;
         case "Wind" -> 4;
         case "Aurora" -> 5;
         case "Silk" -> 6;
         case "Ethereal" -> 7;
         default -> 0;
      };
   }

   private static float[] rgbToFloats(int rgb) {
      return new float[] {(rgb >> 16 & 0xFF) / 255.0F, (rgb >> 8 & 0xFF) / 255.0F, (rgb & 0xFF) / 255.0F};
   }

   private static void hsvToRgb(float hue, float saturation, float value, float[] output) {
      float normalizedHue = hue - (float)Math.floor(hue);
      float redComponent = Math.abs(normalizedHue * 6.0F - 3.0F) - 1.0F;
      float greenComponent = 2.0F - Math.abs(normalizedHue * 6.0F - 2.0F);
      float blueComponent = 2.0F - Math.abs(normalizedHue * 6.0F - 4.0F);
      output[0] = value * (1.0F - saturation + saturation * clamp(redComponent, 0.0F, 1.0F));
      output[1] = value * (1.0F - saturation + saturation * clamp(greenComponent, 0.0F, 1.0F));
      output[2] = value * (1.0F - saturation + saturation * clamp(blueComponent, 0.0F, 1.0F));
   }
}
