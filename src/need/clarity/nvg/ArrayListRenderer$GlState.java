package need.clarity.nvg;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import org.lwjgl.opengl.GL33C;
import org.lwjgl.system.MemoryStack;

final class ArrayListRenderer$GlState {
   int program;
   int vao;
   int arrayBuffer;
   int uniformBuffer;
   int activeTexture;
   int texture2d;
   int framebuffer;
   int pixelUnpackBuffer;
   int pixelPackBuffer;
   int sampler0;
   int unpackAlignment;
   int unpackRowLength;
   int unpackSkipPixels;
   int unpackSkipRows;
   int vpX;
   int vpY;
   int vpW;
   int vpH;
   boolean blend;
   boolean depth;
   boolean cull;
   boolean stencil;
   boolean scissor;
   int blendSrcRgb;
   int blendDstRgb;
   int blendSrcA;
   int blendDstA;
   int blendEqA;
   int cullMode;
   int frontFace;
   int stencilWriteMask;
   int stencilFunc;
   int stencilValueMask;
   int stencilFail;
   int stencilZFail;
   int stencilZPass;
   final byte[] colorMask = new byte[4];

   private ArrayListRenderer$GlState() {
   }

   static ArrayListRenderer$GlState capture() {
      ArrayListRenderer$GlState capturedState = new ArrayListRenderer$GlState();
      ArrayListRenderer$GlState state = capturedState;
      capturedState.program = GL33C.glGetInteger(35725);
      capturedState.vao = GL33C.glGetInteger(34229);
      capturedState.arrayBuffer = GL33C.glGetInteger(34964);
      capturedState.uniformBuffer = GL33C.glGetInteger(35368);
      capturedState.activeTexture = GL33C.glGetInteger(34016);
      capturedState.texture2d = GL33C.glGetInteger(32873);
      capturedState.framebuffer = GL33C.glGetInteger(36006);
      capturedState.pixelUnpackBuffer = GL33C.glGetInteger(35055);
      capturedState.pixelPackBuffer = GL33C.glGetInteger(35053);
      capturedState.unpackAlignment = GL33C.glGetInteger(3317);
      capturedState.unpackRowLength = GL33C.glGetInteger(3314);
      capturedState.unpackSkipPixels = GL33C.glGetInteger(3316);
      capturedState.unpackSkipRows = GL33C.glGetInteger(3315);
      GL33C.glActiveTexture(33984);
      capturedState.sampler0 = GL33C.glGetInteger(35097);
      GL33C.glActiveTexture(capturedState.activeTexture);
      MemoryStack viewportStack = MemoryStack.stackPush();

      try {
         IntBuffer viewportBuffer = viewportStack.mallocInt(4);
         GL33C.glGetIntegerv(2978, viewportBuffer);
         state.vpX = viewportBuffer.get(0);
         state.vpY = viewportBuffer.get(1);
         state.vpW = viewportBuffer.get(2);
         state.vpH = viewportBuffer.get(3);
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

      capturedState.blend = GL33C.glIsEnabled(3042);
      capturedState.depth = GL33C.glIsEnabled(2929);
      capturedState.cull = GL33C.glIsEnabled(2884);
      capturedState.stencil = GL33C.glIsEnabled(2960);
      capturedState.scissor = GL33C.glIsEnabled(3089);
      capturedState.blendSrcRgb = GL33C.glGetInteger(32969);
      capturedState.blendDstRgb = GL33C.glGetInteger(32968);
      capturedState.blendSrcA = GL33C.glGetInteger(32971);
      capturedState.blendDstA = GL33C.glGetInteger(32970);
      GL33C.glGetInteger(32777);
      capturedState.blendEqA = GL33C.glGetInteger(34877);
      capturedState.cullMode = GL33C.glGetInteger(2885);
      capturedState.frontFace = GL33C.glGetInteger(2886);
      capturedState.stencilWriteMask = GL33C.glGetInteger(2968);
      capturedState.stencilFunc = GL33C.glGetInteger(2962);
      GL33C.glGetInteger(2967);
      capturedState.stencilValueMask = GL33C.glGetInteger(2963);
      capturedState.stencilFail = GL33C.glGetInteger(2964);
      capturedState.stencilZFail = GL33C.glGetInteger(2965);
      capturedState.stencilZPass = GL33C.glGetInteger(2966);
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
      GL33C.glViewport(this.vpX, this.vpY, this.vpW, this.vpH);
      GL33C.glUseProgram(this.program);
      GL33C.glBindVertexArray(this.vao);
      int savedArrayBuffer = this.arrayBuffer;
      GL33C.glBindBuffer(34962, savedArrayBuffer);
      int savedUniformBuffer = this.uniformBuffer;
      GL33C.glBindBuffer(35345, savedUniformBuffer);
      GL33C.glActiveTexture(this.activeTexture);
      int savedTexture2d = this.texture2d;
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
      int savedSampler0 = this.sampler0;
      GL33C.glBindSampler(0, savedSampler0);
      boolean blendEnabled = this.blend;
      toggle(3042, blendEnabled);
      boolean depthEnabled = this.depth;
      toggle(2929, depthEnabled);
      boolean cullEnabled = this.cull;
      toggle(2884, cullEnabled);
      boolean stencilEnabled = this.stencil;
      toggle(2960, stencilEnabled);
      boolean scissorEnabled = this.scissor;
      toggle(3089, scissorEnabled);
      GL33C.glBlendFuncSeparate(this.blendSrcRgb, this.blendDstRgb, this.blendSrcA, this.blendDstA);
      int savedBlendEquation = this.blendEqA;
      GL33C.glBlendEquationSeparate(0, savedBlendEquation);
      GL33C.glCullFace(this.cullMode);
      GL33C.glFrontFace(this.frontFace);
      GL33C.glStencilMask(this.stencilWriteMask);
      int savedStencilValueMask = this.stencilValueMask;
      GL33C.glStencilFunc(this.stencilFunc, 0, savedStencilValueMask);
      GL33C.glStencilOp(this.stencilFail, this.stencilZFail, this.stencilZPass);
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
