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

   public static void kennySetActive(boolean var0) {
      Hooks.run1("Kenny.setActive", var0);
   }

   public static void kennySetRight(Object var0) {
      Hooks.run1("Kenny.setRight", var0);
   }

   public static void kennySetLeft(Object var0) {
      Hooks.run1("Kenny.setLeft", var0);
   }

   public static boolean kennyApply(ModelPart var0, PoseStack var1) {
      Object[] var7 = new Object[]{var0, var1};
      return Hooks.bool1("Kenny.apply", var7, false);
   }

   public static boolean animApply(PoseStack var0, HumanoidArm var1, float var2) {
      Object[] var8 = new Object[]{var0, var1, null};
      Float var14 = var2;
      var8[2] = var14;
      return Hooks.bool1("Anim.apply", var8, false);
   }

   public static boolean animShouldAnimate(HumanoidArm var0) {
      return Hooks.bool1("Anim.shouldAnimate", var0, false);
   }

   public static RenderType throughWallsConvert(RenderType var0) {
      Object renderType = Hooks.obj1("ThroughWalls.convert", var0);
      return renderType instanceof RenderType ? (RenderType)renderType : var0;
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

   public static void forceColorMaskOff(boolean var0) {
      Hooks.run1("GLCompat.forceColorMaskOff", var0);
   }

   public static boolean isColorMaskForcedOff() {
      return Hooks.bool("GLCompat.isColorMaskForcedOff", false);
   }

   public static RenderType chamsModelRenderType(boolean var0) {
      Object renderType = Hooks.obj1("ChamsRenderer.modelRenderType", var0);
      return renderType instanceof RenderType ? (RenderType)renderType : null;
   }

   public static DepthTestFunction chamsThroughWallsDepthFunction() {
      Object depthFunction = Hooks.obj("ChamsRenderer.throughWallsDepthFunction");
      return depthFunction instanceof DepthTestFunction ? (DepthTestFunction)depthFunction : DepthTestFunction.NO_DEPTH_TEST;
   }

   public static boolean chamsActive() {
      return Hooks.bool("ChamsCollector.active", false);
   }

   public static void chamsSetActive(boolean var0) {
      Hooks.run1("ChamsCollector.setActive", var0);
   }

   public static boolean chamsHideArmour() {
      return Hooks.bool("ChamsCollector.hideArmour", false);
   }

   public static void chamsSetHideArmour(boolean var0) {
      Hooks.run1("ChamsCollector.setHideArmour", var0);
   }

   public static boolean chamsArmourThroughWalls() {
      return Hooks.bool("ChamsCollector.armourThroughWalls", true);
   }

   public static void chamsSetArmourThroughWalls(boolean var0) {
      Hooks.run1("ChamsCollector.setArmourThroughWalls", var0);
   }

   public static SubmitNodeCollector chamsWrap(SubmitNodeCollector var0) {
      Object collector = Hooks.obj1("ChamsCollector.wrap", var0);
      return collector instanceof SubmitNodeCollector ? (SubmitNodeCollector)collector : var0;
   }

   public static void arrayListRender(GuiGraphics var0, float var1, float var2, float var3, float var4) {
      Object[] var9 = new Object[5];
      var9[0] = var0;
      Float var15 = var1;
      var9[1] = var15;
      Float var17 = var2;
      var9[2] = var17;
      Float var19 = var3;
      var9[3] = var19;
      Float var21 = var4;
      var9[4] = var21;
      Hooks.run1("ArrayListRenderer.render", var9);
   }

   public static void shaderEspTagState(Object var0, Object var1) {
      Object[] var6 = new Object[]{var0, var1};
      Hooks.run1("ShaderEsp.tagState", var6);
   }

   public static void shaderEspAfterExtract(Object var0) {
      Hooks.run1("ShaderEsp.afterExtract", var0);
   }

   public static void shaderEspCaptureMask() {
      Hooks.run("ShaderEsp.captureMask");
   }

   public static boolean shaderEspOnDoEntityOutline() {
      return Hooks.bool("ShaderEsp.onDoEntityOutline", false);
   }

   public static void shaderEspRegisterOutlinePasses(Object var0) {
      Hooks.run1("ShaderEsp.registerOutlinePasses", var0);
   }

   public static boolean shaderEspOnOutlinePass(Object var0) {
      return Hooks.bool1("ShaderEsp.onOutlinePass", var0, false);
   }

   public static boolean shaderEspIsHidden(int var0) {
      return Hooks.bool1("ShaderEsp.isHidden", var0, false);
   }

   public static void motionBlurApply() {
      Hooks.run("MotionBlur.apply");
   }

   public static boolean crosshairRender(Object var0) {
      return Hooks.bool1("Crosshair.render", var0, false);
   }

   public static boolean spinBotClientMode() {
      return Hooks.bool("SpinBot.clientMode", false);
   }

   public static float spinBotYaw(float var0) {
      return (float)Hooks.dbl1("SpinBot.yaw", var0, 0.0);
   }

   public static boolean modelHandsActive() {
      return Hooks.bool("ModelHands.active", false);
   }

   public static void modelHandsSetActive(boolean var0) {
      Hooks.run1("ModelHands.setActive", var0);
   }

   public static void modelHandsSetRight(Object var0) {
      Hooks.run1("ModelHands.setRight", var0);
   }

   public static void modelHandsSetLeft(Object var0) {
      Hooks.run1("ModelHands.setLeft", var0);
   }

   public static boolean modelHandsApply(Object var0, Object var1) {
      Object[] var7 = new Object[]{var0, var1};
      return Hooks.bool1("ModelHands.apply", var7, false);
   }
}
