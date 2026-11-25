package need.clarity.render;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.textures.GpuTexture;
import need.clarity.api.Hooks;
import org.lwjgl.opengl.GL11;

public final class GLCompat {
   private static boolean forceColorMaskOff = false;

   private GLCompat() {
   }

   public static boolean isColorMaskForcedOff() {
      return forceColorMaskOff;
   }

   public static void forceColorMaskOff(boolean var0) {
      forceColorMaskOff = var0;
      GL11.glColorMask(!var0, !var0, !var0, !var0);
   }

   public static void enableBlend() {
      GlStateManager._enableBlend();
   }

   public static void disableBlend() {
      GlStateManager._disableBlend();
   }

   public static void defaultBlendFunc() {
      blendFuncSeparate(770, 771, 1, 0);
   }

   public static void blendFuncSeparate(int var0, int var1, int var2, int var3) {
      GlStateManager._blendFuncSeparate(var0, var1, var2, var3);
   }

   public static void enableDepthTest() {
      GlStateManager._enableDepthTest();
   }

   public static void disableDepthTest() {
      GlStateManager._disableDepthTest();
   }

   public static void activeTexture(int var0) {
      GlStateManager._activeTexture(var0);
   }

   public static void bindTexture(int var0) {
      GlStateManager._bindTexture(var0);
   }

   public static void bindTexture(GpuTexture var0) {
      bindTexture(RawFramebufferUtil.getGlId(var0));
   }

   public static void clearColor(float var0, float var1, float var2, float var3) {
      GL11.glClearColor(var0, var1, var2, var3);
   }

   public static void clear(int var0) {
      GL11.glClear(var0);
   }

   static {
      Hooks.act1("GLCompat.forceColorMaskOff", var0 -> forceColorMaskOff((Boolean)var0));
      Hooks.bool0("GLCompat.isColorMaskForcedOff", GLCompat::isColorMaskForcedOff);
   }
}
