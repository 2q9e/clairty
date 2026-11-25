package need.clarity.render;

import com.mojang.blaze3d.vertex.PoseStack;
import need.clarity.api.Hooks;
import need.clarity.modules.visual.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Matrix3f;
import org.joml.Quaternionf;

public final class ModelHands {
   public static volatile boolean active = false;
   public static volatile ModelPart right;
   public static volatile ModelPart left;
   private static final double MODEL_FEET = 1.501;

   private ModelHands() {
   }

   public static boolean apply(ModelPart modelPart, PoseStack poseStack) {
      boolean isRightHand = modelPart == right;
      if (!isRightHand && modelPart != left) {
         return false;
      } else {
         double[] handPose = PlayerModel.handPose(isRightHand);
         if (handPose == null) {
            return false;
         } else {
            poseStack.translate(-handPose[0], 1.501 - handPose[1], -handPose[2]);
            Matrix3f handRotation = new Matrix3f(
               (float)handPose[3],
               (float)handPose[4],
               (float)handPose[5],
               (float)handPose[6],
               (float)handPose[7],
               (float)handPose[8],
               (float)handPose[9],
               (float)handPose[10],
               (float)handPose[11]
            );
            poseStack.mulPose(new Quaternionf().setFromNormalized(handRotation));
            float handSideOffset = isRightHand ? 1.0F : -1.0F;
            poseStack.translate(handSideOffset / 16.0F, -0.625F, 0.125F);
            return true;
         }
      }
   }

   static {
      Hooks.bool0("ModelHands.active", () -> active);
      Hooks.act1("ModelHands.setActive", enabled -> active = Boolean.TRUE.equals(enabled));
      Hooks.act1("ModelHands.setRight", rightHand -> right = (ModelPart)rightHand);
      Hooks.act1("ModelHands.setLeft", leftHand -> left = (ModelPart)leftHand);
      Hooks.bool1("ModelHands.apply", arguments -> {
         Object[] applyArguments = (Object[])arguments;
         return apply((ModelPart)applyArguments[0], (PoseStack)applyArguments[1]);
      });
   }
}
