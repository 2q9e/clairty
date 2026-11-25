package need.clarity.api;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.platform.DepthTestFunction;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.entity.HumanoidArm;

public final class RenderApi {
   private RenderApi() {
   }

   public static boolean kennyActive() {
      return Hooks.bool("Kenny.active", false);
   }

   public static void kennySetActive(boolean active) {
      Hooks.run1("Kenny.setActive", active);
   }

   public static void kennySetRight(Object rightModelPart) {
      Hooks.run1("Kenny.setRight", rightModelPart);
   }

   public static void kennySetLeft(Object leftModelPart) {
      Hooks.run1("Kenny.setLeft", leftModelPart);
   }

   public static boolean kennyApply(ModelPart modelPart, PoseStack poseStack) {
      Object[] hookArguments = new Object[]{modelPart, poseStack};
      return Hooks.bool1("Kenny.apply", hookArguments, false);
   }

   public static boolean animApply(PoseStack poseStack, HumanoidArm arm, float swingProgress) {
      Object[] hookArguments = new Object[]{poseStack, arm, null};
      Float boxedSwingProgress = swingProgress;
      hookArguments[2] = boxedSwingProgress;
      return Hooks.bool1("Anim.apply", hookArguments, false);
   }

   public static boolean animShouldAnimate(HumanoidArm arm) {
      return Hooks.bool1("Anim.shouldAnimate", arm, false);
   }

   public static RenderType throughWallsConvert(RenderType originalRenderType) {
      Object convertedRenderType = Hooks.obj1("ThroughWalls.convert", originalRenderType);
      return convertedRenderType instanceof RenderType ? (RenderType)convertedRenderType : originalRenderType;
   }

   public static boolean shaderIsInitialized() {
      return Hooks.bool("Shader.isInitialized", false);
   }

   public static void shaderInitIfNeeded() {
      Hooks.run("Shader.initIfNeeded");
   }

   public static void shaderCheckFramebuffers() {
      Hooks.run("Shader.checkFramebuffers");
   }

   public static void shaderCaptureBackground() {
      Hooks.run("Shader.captureBackground");
   }

   public static void forceColorMaskOff(boolean forceOff) {
      Hooks.run1("GLCompat.forceColorMaskOff", forceOff);
   }

   public static boolean isColorMaskForcedOff() {
      return Hooks.bool("GLCompat.isColorMaskForcedOff", false);
   }

   public static RenderType chamsModelRenderType(boolean throughWalls) {
      Object renderType = Hooks.obj1("ChamsRenderer.modelRenderType", throughWalls);
      return renderType instanceof RenderType ? (RenderType)renderType : null;
   }

   public static DepthTestFunction chamsThroughWallsDepthFunction() {
      Object depthFunction = Hooks.obj("ChamsRenderer.throughWallsDepthFunction");
      return depthFunction instanceof DepthTestFunction ? (DepthTestFunction)depthFunction : DepthTestFunction.NO_DEPTH_TEST;
   }

   public static boolean chamsActive() {
      return Hooks.bool("ChamsCollector.active", false);
   }

   public static void chamsSetActive(boolean active) {
      Hooks.run1("ChamsCollector.setActive", active);
   }

   public static boolean chamsHideArmour() {
      return Hooks.bool("ChamsCollector.hideArmour", false);
   }

   public static void chamsSetHideArmour(boolean hideArmour) {
      Hooks.run1("ChamsCollector.setHideArmour", hideArmour);
   }

   public static boolean chamsArmourThroughWalls() {
      return Hooks.bool("ChamsCollector.armourThroughWalls", true);
   }

   public static void chamsSetArmourThroughWalls(boolean throughWalls) {
      Hooks.run1("ChamsCollector.setArmourThroughWalls", throughWalls);
   }

   public static SubmitNodeCollector chamsWrap(SubmitNodeCollector collector) {
      Object wrappedCollector = Hooks.obj1("ChamsCollector.wrap", collector);
      return wrappedCollector instanceof SubmitNodeCollector ? (SubmitNodeCollector)wrappedCollector : collector;
   }

   public static void arrayListRender(GuiGraphics guiGraphics, float scaledWidth, float scaledHeight, float windowWidth, float windowHeight) {
      Object[] hookArguments = new Object[5];
      hookArguments[0] = guiGraphics;
      Float boxedScaledWidth = scaledWidth;
      hookArguments[1] = boxedScaledWidth;
      Float boxedScaledHeight = scaledHeight;
      hookArguments[2] = boxedScaledHeight;
      Float boxedWindowWidth = windowWidth;
      hookArguments[3] = boxedWindowWidth;
      Float boxedWindowHeight = windowHeight;
      hookArguments[4] = boxedWindowHeight;
      Hooks.run1("ArrayListRenderer.render", hookArguments);
   }

   public static void shaderEspTagState(Object entity, Object renderState) {
      Object[] hookArguments = new Object[]{entity, renderState};
      Hooks.run1("ShaderEsp.tagState", hookArguments);
   }

   public static void shaderEspAfterExtract(Object renderState) {
      Hooks.run1("ShaderEsp.afterExtract", renderState);
   }

   public static void shaderEspCaptureMask() {
      Hooks.run("ShaderEsp.captureMask");
   }

   public static boolean shaderEspOnDoEntityOutline() {
      return Hooks.bool("ShaderEsp.onDoEntityOutline", false);
   }

   public static void shaderEspRegisterOutlinePasses(Object passes) {
      Hooks.run1("ShaderEsp.registerOutlinePasses", passes);
   }

   public static boolean shaderEspOnOutlinePass(Object outlinePass) {
      return Hooks.bool1("ShaderEsp.onOutlinePass", outlinePass, false);
   }

   public static boolean shaderEspIsHidden(int entityId) {
      return Hooks.bool1("ShaderEsp.isHidden", entityId, false);
   }

   public static void motionBlurApply() {
      Hooks.run("MotionBlur.apply");
   }

   public static boolean crosshairRender(Object guiGraphics) {
      return Hooks.bool1("Crosshair.render", guiGraphics, false);
   }

   public static boolean spinBotClientMode() {
      return Hooks.bool("SpinBot.clientMode", false);
   }

   public static float spinBotYaw(float partialTick) {
      return (float)Hooks.dbl1("SpinBot.yaw", partialTick, 0.0);
   }

   public static boolean modelHandsActive() {
      return Hooks.bool("ModelHands.active", false);
   }

   public static void modelHandsSetActive(boolean active) {
      Hooks.run1("ModelHands.setActive", active);
   }

   public static void modelHandsSetRight(Object rightArm) {
      Hooks.run1("ModelHands.setRight", rightArm);
   }

   public static void modelHandsSetLeft(Object leftArm) {
      Hooks.run1("ModelHands.setLeft", leftArm);
   }

   public static boolean modelHandsApply(Object modelPart, Object poseStack) {
      Object[] hookArguments = new Object[]{modelPart, poseStack};
      return Hooks.bool1("ModelHands.apply", hookArguments, false);
   }
}
