package need.clarity.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;

public final class ClarityRenderUtils$TexBatch {
   private final BufferSource bufferSource;
   private final RenderType renderType;
   private final VertexConsumer vertexConsumer;
   private final Pose pose;
   private final Vec3 cameraPosition;

   ClarityRenderUtils$TexBatch(BufferSource bufferSource, RenderType renderType, PoseStack poseStack, Vec3 cameraPosition) {
      this.bufferSource = bufferSource;
      this.renderType = renderType;
      this.vertexConsumer = bufferSource.getBuffer(renderType);
      this.pose = poseStack.last();
      this.cameraPosition = cameraPosition;
   }

   public void quad(Vec3 firstCorner, Vec3 secondCorner, Vec3 thirdCorner, Vec3 fourthCorner, int color) {
      int animatedColor = ClarityRenderUtils.anim(color);
      boolean frontFacing = secondCorner.subtract(firstCorner)
         .cross(thirdCorner.subtract(firstCorner))
         .dot(this.cameraPosition.subtract(firstCorner)) >= 0.0;

      if (frontFacing) {
         this.vert(firstCorner, 0.0F, 0.0F, animatedColor);
         this.vert(secondCorner, 1.0F, 0.0F, animatedColor);
         this.vert(thirdCorner, 1.0F, 1.0F, animatedColor);
         this.vert(fourthCorner, 0.0F, 1.0F, animatedColor);
      } else {
         this.vert(fourthCorner, 0.0F, 1.0F, animatedColor);
         this.vert(thirdCorner, 1.0F, 1.0F, animatedColor);
         this.vert(secondCorner, 1.0F, 0.0F, animatedColor);
         this.vert(firstCorner, 0.0F, 0.0F, animatedColor);
      }
   }

   public void billboard(Vec3 center, double halfWidth, double halfHeight, double rollRadians, int color) {
      Vec3 cameraOffset = this.cameraPosition.subtract(center);
      double cameraDistance = cameraOffset.length();
      if (!(cameraDistance < 1.0E-4)) {
         Vec3 viewDirection = cameraOffset.scale(1.0 / cameraDistance);
         double worldUpX = 0.0;
         double worldUpY = 1.0;
         double worldUpZ = 0.0;
         Vec3 worldUp = new Vec3(worldUpX, worldUpY, worldUpZ);
         Vec3 rightVectorCandidate = worldUp.cross(viewDirection);
         double rightVectorLength = rightVectorCandidate.length();
         Vec3 rightVector;
         if (rightVectorLength < 1.0E-4) {
            double fallbackRightX = 1.0;
            double fallbackRightY = 0.0;
            double fallbackRightZ = 0.0;
            rightVector = new Vec3(fallbackRightX, fallbackRightY, fallbackRightZ);
         } else {
            rightVector = rightVectorCandidate.scale(1.0 / rightVectorLength);
         }

         Vec3 rolledRightVector = rightVector;
         Vec3 upVector = viewDirection.cross(rightVector);
         if (rollRadians != 0.0) {
            double rollCosine = Math.cos(rollRadians);
            double rollSine = Math.sin(rollRadians);
            Vec3 rotatedRightVector = rightVector.scale(rollCosine).add(upVector.scale(rollSine));
            Vec3 rotatedUpVector = upVector.scale(rollCosine).subtract(rightVector.scale(rollSine));
            rolledRightVector = rotatedRightVector;
            upVector = rotatedUpVector;
         }

         Vec3 halfWidthVector = rolledRightVector.scale(halfWidth);
         Vec3 halfHeightVector = upVector.scale(halfHeight);
         this.quad(
            center.subtract(halfWidthVector).add(halfHeightVector),
            center.add(halfWidthVector).add(halfHeightVector),
            center.add(halfWidthVector).subtract(halfHeightVector),
            center.subtract(halfWidthVector).subtract(halfHeightVector),
            color
         );
      }
   }

   public void flat(Vec3 center, double radius, double rotationRadians, int color) {
      double cosineScaledRadius = Math.cos(rotationRadians) * radius;
      double sineScaledRadius = Math.sin(rotationRadians) * radius;
      Vec3 firstCorner = center.add(-cosineScaledRadius + sineScaledRadius, 0.0, -sineScaledRadius - cosineScaledRadius);
      Vec3 secondCorner = center.add(cosineScaledRadius + sineScaledRadius, 0.0, sineScaledRadius - cosineScaledRadius);
      Vec3 thirdCorner = center.add(cosineScaledRadius - sineScaledRadius, 0.0, sineScaledRadius + cosineScaledRadius);
      Vec3 fourthCorner = center.add(-cosineScaledRadius - sineScaledRadius, 0.0, -sineScaledRadius + cosineScaledRadius);
      this.quad(firstCorner, secondCorner, thirdCorner, fourthCorner, color);
   }

   private void vert(Vec3 position, float textureU, float textureV, int color) {
      this.vertexConsumer
         .addVertex(
            this.pose,
            (float)(position.x - this.cameraPosition.x),
            (float)(position.y - this.cameraPosition.y),
            (float)(position.z - this.cameraPosition.z)
         )
         .setColor(color)
         .setUv(textureU, textureV)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(15728880)
         .setNormal(this.pose, 0.0F, 1.0F, 0.0F);
   }

   public void end() {
      this.bufferSource.endBatch(this.renderType);
   }
}
