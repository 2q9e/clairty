package need.clarity.nvg;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import org.lwjgl.opengl.GL33C;
import org.lwjgl.system.MemoryStack;

final class ArrayListRenderer$GlState {
   int program;
   int vertexArrayObject;
   int arrayBuffer;
   int uniformBuffer;
   int activeTexture;
   int texture2D;
   int framebuffer;
   int pixelUnpackBuffer;
   int pixelPackBuffer;
   int samplerBinding;
   int unpackAlignment;
   int unpackRowLength;
   int unpackSkipPixels;
   int unpackSkipRows;
   int viewportX;
   int viewportY;
   int viewportWidth;
   int viewportHeight;
   boolean blendEnabled;
   boolean depthTestEnabled;
   boolean cullFaceEnabled;
   boolean stencilTestEnabled;
   boolean scissorTestEnabled;
   int blendSourceRgb;
   int blendDestinationRgb;
   int blendSourceAlpha;
   int blendDestinationAlpha;
   int blendEquationAlpha;
   int cullMode;
   int frontFace;
   int stencilWriteMask;
   int stencilFunc;
   int stencilValueMask;
   int stencilFailOperation;
   int stencilDepthFailOperation;
   int stencilDepthPassOperation;
   final byte[] colorMask = new byte[4];

   private ArrayListRenderer$GlState() {
   }

   static ArrayListRenderer$GlState capture() {
      ArrayListRenderer$GlState capturedState = new ArrayListRenderer$GlState();
      ArrayListRenderer$GlState state = capturedState;
      capturedState.program = GL33C.glGetInteger(35725);
      capturedState.vertexArrayObject = GL33C.glGetInteger(34229);
      capturedState.arrayBuffer = GL33C.glGetInteger(34964);
      capturedState.uniformBuffer = GL33C.glGetInteger(35368);
      capturedState.activeTexture = GL33C.glGetInteger(34016);
      capturedState.texture2D = GL33C.glGetInteger(32873);
      capturedState.framebuffer = GL33C.glGetInteger(36006);
      capturedState.pixelUnpackBuffer = GL33C.glGetInteger(35055);
      capturedState.pixelPackBuffer = GL33C.glGetInteger(35053);
      capturedState.unpackAlignment = GL33C.glGetInteger(3317);
      capturedState.unpackRowLength = GL33C.glGetInteger(3314);
      capturedState.unpackSkipPixels = GL33C.glGetInteger(3316);
      capturedState.unpackSkipRows = GL33C.glGetInteger(3315);
      GL33C.glActiveTexture(33984);
      capturedState.samplerBinding = GL33C.glGetInteger(35097);
      GL33C.glActiveTexture(capturedState.activeTexture);
      MemoryStack viewportStack = MemoryStack.stackPush();

      try {
         IntBuffer viewportBuffer = viewportStack.mallocInt(4);
         GL33C.glGetIntegerv(2978, viewportBuffer);
         state.viewportX = viewportBuffer.get(0);
         state.viewportY = viewportBuffer.get(1);
         state.viewportWidth = viewportBuffer.get(2);
         state.viewportHeight = viewportBuffer.get(3);
      } catch (Throwable viewportCaptureFailure) {
         if (viewportStack != null) {
            try {
               viewportStack.close();
            } catch (Throwable viewportStackCloseFailure) {
               viewportCaptureFailure.addSuppressed(viewportStackCloseFailure);
            }
         }

         throw viewportCaptureFailure;
      }

      if (viewportStack != null) {
         viewportStack.close();
      }

      capturedState.blendEnabled = GL33C.glIsEnabled(3042);
      capturedState.depthTestEnabled = GL33C.glIsEnabled(2929);
      capturedState.cullFaceEnabled = GL33C.glIsEnabled(2884);
      capturedState.stencilTestEnabled = GL33C.glIsEnabled(2960);
      capturedState.scissorTestEnabled = GL33C.glIsEnabled(3089);
      capturedState.blendSourceRgb = GL33C.glGetInteger(32969);
      capturedState.blendDestinationRgb = GL33C.glGetInteger(32968);
      capturedState.blendSourceAlpha = GL33C.glGetInteger(32971);
      capturedState.blendDestinationAlpha = GL33C.glGetInteger(32970);
      GL33C.glGetInteger(32777);
      capturedState.blendEquationAlpha = GL33C.glGetInteger(34877);
      capturedState.cullMode = GL33C.glGetInteger(2885);
      capturedState.frontFace = GL33C.glGetInteger(2886);
      capturedState.stencilWriteMask = GL33C.glGetInteger(2968);
      capturedState.stencilFunc = GL33C.glGetInteger(2962);
      GL33C.glGetInteger(2967);
      capturedState.stencilValueMask = GL33C.glGetInteger(2963);
      capturedState.stencilFailOperation = GL33C.glGetInteger(2964);
      capturedState.stencilDepthFailOperation = GL33C.glGetInteger(2965);
      capturedState.stencilDepthPassOperation = GL33C.glGetInteger(2966);
      MemoryStack colorMaskStack = MemoryStack.stackPush();

      try {
         ByteBuffer colorMaskBuffer = colorMaskStack.malloc(4);
         GL33C.glGetBooleanv(3107, colorMaskBuffer);
         colorMaskBuffer.get(state.colorMask);
      } catch (Throwable colorMaskCaptureFailure) {
         if (colorMaskStack != null) {
            try {
               colorMaskStack.close();
            } catch (Throwable colorMaskStackCloseFailure) {
               colorMaskCaptureFailure.addSuppressed(colorMaskStackCloseFailure);
            }
         }

         throw colorMaskCaptureFailure;
      }

      if (colorMaskStack != null) {
         colorMaskStack.close();
      }

      return capturedState;
   }

   void restore() {
      int savedFramebuffer = this.framebuffer;
      GL33C.glBindFramebuffer(36160, savedFramebuffer);
      GL33C.glViewport(this.viewportX, this.viewportY, this.viewportWidth, this.viewportHeight);
      GL33C.glUseProgram(this.program);
      GL33C.glBindVertexArray(this.vertexArrayObject);
      int savedArrayBuffer = this.arrayBuffer;
      GL33C.glBindBuffer(34962, savedArrayBuffer);
      int savedUniformBuffer = this.uniformBuffer;
      GL33C.glBindBuffer(35345, savedUniformBuffer);
      GL33C.glActiveTexture(this.activeTexture);
      int savedTexture2d = this.texture2D;
      GL33C.glBindTexture(3553, savedTexture2d);
      int savedPixelUnpackBuffer = this.pixelUnpackBuffer;
      GL33C.glBindBuffer(35052, savedPixelUnpackBuffer);
      int savedPixelPackBuffer = this.pixelPackBuffer;
      GL33C.glBindBuffer(35051, savedPixelPackBuffer);
      int savedUnpackAlignment = this.unpackAlignment;
      GL33C.glPixelStorei(3317, savedUnpackAlignment);
      int savedUnpackRowLength = this.unpackRowLength;
      GL33C.glPixelStorei(3314, savedUnpackRowLength);
      int savedUnpackSkipPixels = this.unpackSkipPixels;
      GL33C.glPixelStorei(3316, savedUnpackSkipPixels);
      int savedUnpackSkipRows = this.unpackSkipRows;
      GL33C.glPixelStorei(3315, savedUnpackSkipRows);
      int savedSampler0 = this.samplerBinding;
      GL33C.glBindSampler(0, savedSampler0);
      boolean blendEnabled = this.blendEnabled;
      toggle(3042, blendEnabled);
      boolean depthEnabled = this.depthTestEnabled;
      toggle(2929, depthEnabled);
      boolean cullEnabled = this.cullFaceEnabled;
      toggle(2884, cullEnabled);
      boolean stencilEnabled = this.stencilTestEnabled;
      toggle(2960, stencilEnabled);
      boolean scissorEnabled = this.scissorTestEnabled;
      toggle(3089, scissorEnabled);
      GL33C.glBlendFuncSeparate(this.blendSourceRgb, this.blendDestinationRgb, this.blendSourceAlpha, this.blendDestinationAlpha);
      int savedBlendEquation = this.blendEquationAlpha;
      GL33C.glBlendEquationSeparate(0, savedBlendEquation);
      GL33C.glCullFace(this.cullMode);
      GL33C.glFrontFace(this.frontFace);
      GL33C.glStencilMask(this.stencilWriteMask);
      int savedStencilValueMask = this.stencilValueMask;
      GL33C.glStencilFunc(this.stencilFunc, 0, savedStencilValueMask);
      GL33C.glStencilOp(this.stencilFailOperation, this.stencilDepthFailOperation, this.stencilDepthPassOperation);
      boolean redWriteEnabled;
      if (this.colorMask[0] != 0) {
         redWriteEnabled = true;
      } else {
         redWriteEnabled = false;
      }

      boolean greenWriteEnabled;
      if (this.colorMask[1] != 0) {
         greenWriteEnabled = true;
      } else {
         greenWriteEnabled = false;
      }

      boolean blueWriteEnabled;
      if (this.colorMask[2] != 0) {
         blueWriteEnabled = true;
      } else {
         blueWriteEnabled = false;
      }

      boolean alphaWriteEnabled;
      if (this.colorMask[3] != 0) {
         alphaWriteEnabled = true;
      } else {
         alphaWriteEnabled = false;
      }

      GL33C.glColorMask(redWriteEnabled, greenWriteEnabled, blueWriteEnabled, alphaWriteEnabled);
   }

   private static void toggle(int capability, boolean enabled) {
      if (enabled) {
         GL33C.glEnable(capability);
      } else {
         GL33C.glDisable(capability);
      }
   }
}
