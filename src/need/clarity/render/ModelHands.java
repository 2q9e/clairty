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

   public static boolean apply(ModelPart var0, PoseStack var1) {
      boolean var2 = var0 == right;
      if (!var2 && var0 != left) {
         return false;
      } else {
         double[] var3 = PlayerModel.handPose(var2);
         if (var3 == null) {
            return false;
         } else {
            var1.translate(-var3[0], 1.501 - var3[1], -var3[2]);
            Matrix3f var4 = new Matrix3f(
               (float)var3[3], (float)var3[4], (float)var3[5], (float)var3[6], (float)var3[7], (float)var3[8], (float)var3[9], (float)var3[10], (float)var3[11]
            );
            var1.mulPose(new Quaternionf().setFromNormalized(var4));
            float var5 = var2 ? 1.0F : -1.0F;
            var1.translate(var5 / 16.0F, -0.625F, 0.125F);
            return true;
         }
      }
   }

   static {
      Hooks.bool0("ModelHands.active", () -> active);
      Hooks.act1("ModelHands.setActive", var0 -> active = Boolean.TRUE.equals(var0));
      Hooks.act1("ModelHands.setRight", var0 -> right = (ModelPart)var0);
      Hooks.act1("ModelHands.setLeft", var0 -> left = (ModelPart)var0);
      Hooks.bool1("ModelHands.apply", var0 -> {
         Object[] var1 = (Object[])var0;
         return apply((ModelPart)var1[0], (PoseStack)var1[1]);
      });
   }
}
