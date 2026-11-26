package need.clarity.render;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

public final class RawGlStateCapture implements AutoCloseable {
   private static final int TRACKED_TEXTURE_UNITS = 3;
   private final int drawFramebuffer;
   private final int readFramebuffer;
   private final int viewportX;
   private final int viewportY;
   private final int viewportWidth;
   private final int viewportHeight;
   private final int scissorX;
   private final int scissorY;
   private final int scissorWidth;
   private final int scissorHeight;
   private final int shaderProgramId;
   private final int vertexArrayObjectId;
   private final int arrayBufferObjectId;
   private final int activeTextureUnit;
   private final int[] boundTextureIds = new int[3];
   private final boolean blendingEnabled;
   private final boolean depthTestEnabled;
   private final boolean faceCullingEnabled;
   private final boolean scissorEnabled;
   private final boolean depthWriteEnabled;
   private final boolean colorMaskRed;
   private final boolean colorMaskGreen;
   private final boolean colorMaskBlue;
   private final boolean colorMaskAlpha;
   private final int blendSourceRgbFactor;
   private final int blendDestinationRgbFactor;
   private final int blendSourceAlphaFactor;
   private final int blendDestinationAlphaFactor;
   private final int blendEquationRgbMode;
   private final int blendEquationAlphaMode;
   private final int depthComparisonFunction;
   private final int cullFaceMode;
   private final int frontFaceWinding;
   private final float clearRed;
   private final float clearGreen;
   private final float clearBlue;
   private final float clearAlpha;
   private final GpuTextureView outputColorOverride;
   private final GpuTextureView outputDepthOverride;
   private boolean closed;

   private RawGlStateCapture() {
      RenderSystem.assertOnRenderThread();
      this.drawFramebuffer = GL11.glGetInteger(36006);
      this.readFramebuffer = GL11.glGetInteger(36010);
      this.shaderProgramId = GL11.glGetInteger(35725);
      this.vertexArrayObjectId = GL11.glGetInteger(34229);
      this.arrayBufferObjectId = GL11.glGetInteger(34964);
      IntBuffer stateValues = BufferUtils.createIntBuffer(4);
      GL11.glGetIntegerv(2978, stateValues);
      this.viewportX = stateValues.get(0);
      this.viewportY = stateValues.get(1);
      this.viewportWidth = stateValues.get(2);
      this.viewportHeight = stateValues.get(3);
      stateValues.clear();
      GL11.glGetIntegerv(3088, stateValues);
      this.scissorX = stateValues.get(0);
      this.scissorY = stateValues.get(1);
      this.scissorWidth = stateValues.get(2);
      this.scissorHeight = stateValues.get(3);
      this.activeTextureUnit = GL11.glGetInteger(34016);

      for (int textureUnitOffset = 0; textureUnitOffset < 3; textureUnitOffset++) {
         GlStateManager._activeTexture(33984 + textureUnitOffset);
         this.boundTextureIds[textureUnitOffset] = GL11.glGetInteger(32873);
      }

      GlStateManager._activeTexture(this.activeTextureUnit);
      this.blendingEnabled = GL11.glIsEnabled(3042);
      this.depthTestEnabled = GL11.glIsEnabled(2929);
      this.faceCullingEnabled = GL11.glIsEnabled(2884);
      this.scissorEnabled = GL11.glIsEnabled(3089);
      this.depthWriteEnabled = GL11.glGetBoolean(2930);
      ByteBuffer colorMaskValues = BufferUtils.createByteBuffer(4);
      GL11.glGetBooleanv(3107, colorMaskValues);
      this.colorMaskRed = colorMaskValues.get(0) != 0;
      this.colorMaskGreen = colorMaskValues.get(1) != 0;
      this.colorMaskBlue = colorMaskValues.get(2) != 0;
      this.colorMaskAlpha = colorMaskValues.get(3) != 0;
      this.blendSourceRgbFactor = GL11.glGetInteger(32969);
      this.blendDestinationRgbFactor = GL11.glGetInteger(32968);
      this.blendSourceAlphaFactor = GL11.glGetInteger(32971);
      this.blendDestinationAlphaFactor = GL11.glGetInteger(32970);
      this.blendEquationRgbMode = GL11.glGetInteger(32777);
      this.blendEquationAlphaMode = GL11.glGetInteger(34877);
      this.depthComparisonFunction = GL11.glGetInteger(2932);
      this.cullFaceMode = GL11.glGetInteger(2885);
      this.frontFaceWinding = GL11.glGetInteger(2886);
      FloatBuffer clearColorValues = BufferUtils.createFloatBuffer(4);
      GL11.glGetFloatv(3106, clearColorValues);
      this.clearRed = clearColorValues.get(0);
      this.clearGreen = clearColorValues.get(1);
      this.clearBlue = clearColorValues.get(2);
      this.clearAlpha = clearColorValues.get(3);
      this.outputColorOverride = RenderSystem.outputColorTextureOverride;
      this.outputDepthOverride = RenderSystem.outputDepthTextureOverride;
   }

   public static RawGlStateCapture capture() {
      return new RawGlStateCapture();
   }

   @Override
   public void close() {
      if (!this.closed) {
         this.closed = true;
         GL30.glBindFramebuffer(36009, GL30.glIsFramebuffer(this.drawFramebuffer) ? this.drawFramebuffer : 0);
         GL30.glBindFramebuffer(36008, GL30.glIsFramebuffer(this.readFramebuffer) ? this.readFramebuffer : 0);
         GlStateManager._viewport(this.viewportX, this.viewportY, this.viewportWidth, this.viewportHeight);
         GlStateManager._scissorBox(this.scissorX, this.scissorY, this.scissorWidth, this.scissorHeight);

         for (int textureUnitOffset = 0; textureUnitOffset < 3; textureUnitOffset++) {
            GlStateManager._activeTexture(33984 + textureUnitOffset);
            GlStateManager._bindTexture(this.boundTextureIds[textureUnitOffset]);
         }

         GlStateManager._activeTexture(this.activeTextureUnit);
         GlStateManager._blendFuncSeparate(this.blendSourceRgbFactor, this.blendDestinationRgbFactor, this.blendSourceAlphaFactor, this.blendDestinationAlphaFactor);
         GL20.glBlendEquationSeparate(this.blendEquationRgbMode, this.blendEquationAlphaMode);
         GlStateManager._depthFunc(this.depthComparisonFunction);
         GlStateManager._depthMask(this.depthWriteEnabled);
         GL11.glColorMask(this.colorMaskRed, this.colorMaskGreen, this.colorMaskBlue, this.colorMaskAlpha);
         GL11.glCullFace(this.cullFaceMode);
         GL11.glFrontFace(this.frontFaceWinding);
         GL11.glClearColor(this.clearRed, this.clearGreen, this.clearBlue, this.clearAlpha);
         setBlend(this.blendingEnabled);
         setDepthTest(this.depthTestEnabled);
         setCull(this.faceCullingEnabled);
         setScissor(this.scissorEnabled);
         GL20.glUseProgram(this.shaderProgramId);
         GL30.glBindVertexArray(this.vertexArrayObjectId);
         GL15.glBindBuffer(34962, this.arrayBufferObjectId);
         RenderSystem.outputColorTextureOverride = this.outputColorOverride;
         RenderSystem.outputDepthTextureOverride = this.outputDepthOverride;
      }
   }

   private static void setBlend(boolean enabled) {
      if (enabled) {
         GlStateManager._enableBlend();
      } else {
         GlStateManager._disableBlend();
      }
   }

   private static void setDepthTest(boolean enabled) {
      if (enabled) {
         GlStateManager._enableDepthTest();
      } else {
         GlStateManager._disableDepthTest();
      }
   }

   private static void setCull(boolean enabled) {
      if (enabled) {
         GlStateManager._enableCull();
      } else {
         GlStateManager._disableCull();
      }
   }

   private static void setScissor(boolean enabled) {
      if (enabled) {
         GlStateManager._enableScissorTest();
      } else {
         GlStateManager._disableScissorTest();
      }
   }
}
