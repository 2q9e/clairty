package need.clarity;

import com.mojang.blaze3d.vertex.PoseStack;

public interface WorldRenderEvent$Listener {
   void onWorldRender(PoseStack poseStack, float partialTick);
}
