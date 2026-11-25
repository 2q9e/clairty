package need.clarity.clickgui;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import org.lwjgl.opengl.GL33C;
import org.lwjgl.system.MemoryStack;

final class RawGlState implements AutoCloseable {
   private static final int UNITS = 4;
   private int program;
   private int vao;
   private int arrayBuffer;
   private int uniformBuffer;
   private int activeTexture;
   private int readFb;
   private int drawFb;
   private int pixelUnpackBuffer;
   private int pixelPackBuffer;
   private final int[] tex2d = new int[4];
   private final int[] samplers = new int[4];
   private int unpackAlignment;
   private int unpackRowLength;
   private int unpackSkipPixels;
   private int unpackSkipRows;
   private int vpX;
   private int vpY;
   private int vpW;
   private int vpH;
   private boolean blend;
   private boolean depth;
   private boolean cull;
   private boolean stencil;
   private boolean scissor;
   private int blendSrcRgb;
   private int blendDstRgb;
   private int blendSrcA;
   private int blendDstA;
   private int blendEqA;
   private int cullMode;
   private int frontFace;
   private int depthFunc;
   private boolean depthMask;
   private int stencilWriteMask;
   private int stencilFunc;
   private int stencilValueMask;
   private int stencilFail;
   private int stencilZFail;
   private int stencilZPass;
   private final byte[] colorMask = new byte[4];
   private int ubo0;
   private long ubo0Start;
   private long ubo0Size;
   private final float[] clearColor = new float[4];
   private int clearStencil;

   static RawGlState capture() {
      RawGlState state = new RawGlState();
      state.program = GL33C.glGetInteger(35725);
      state.vao = GL33C.glGetInteger(34229);
      state.arrayBuffer = GL33C.glGetInteger(34964);
      state.uniformBuffer = GL33C.glGetInteger(35368);
      state.activeTexture = GL33C.glGetInteger(34016);
      state.readFb = GL33C.glGetInteger(36010);
      state.drawFb = GL33C.glGetInteger(36006);
      state.pixelUnpackBuffer = GL33C.glGetInteger(35055);
      state.pixelPackBuffer = GL33C.glGetInteger(35053);
      state.unpackAlignment = GL33C.glGetInteger(3317);
      state.unpackRowLength = GL33C.glGetInteger(3314);
      state.unpackSkipPixels = GL33C.glGetInteger(3316);
      state.unpackSkipRows = GL33C.glGetInteger(3315);

      for (int textureUnitIndex = 0; textureUnitIndex < 4; textureUnitIndex++) {
         GL33C.glActiveTexture(33984 + textureUnitIndex);
         state.tex2d[textureUnitIndex] = GL33C.glGetInteger(32873);
         state.samplers[textureUnitIndex] = GL33C.glGetInteger(35097);
      }

      GL33C.glActiveTexture(state.activeTexture);
      MemoryStack memoryStack = MemoryStack.stackPush();

      try {
         IntBuffer viewportValues = memoryStack.mallocInt(4);
         GL33C.glGetIntegerv(2978, viewportValues);
         state.vpX = viewportValues.get(0);
         state.vpY = viewportValues.get(1);
         state.vpW = viewportValues.get(2);
         state.vpH = viewportValues.get(3);
         ByteBuffer colorMaskValues = memoryStack.malloc(4);
         GL33C.glGetBooleanv(3107, colorMaskValues);
         colorMaskValues.get(state.colorMask);
         ByteBuffer depthMaskValues = memoryStack.malloc(1);
         GL33C.glGetBooleanv(2930, depthMaskValues);
         state.depthMask = depthMaskValues.get(0) != 0;
      } catch (Throwable captureFailure) {
         if (memoryStack != null) {
            try {
               memoryStack.close();
            } catch (Throwable stackCloseFailure) {
               captureFailure.addSuppressed(stackCloseFailure);
            }
         }

         throw captureFailure;
      }

      if (memoryStack != null) {
         memoryStack.close();
      }

      state.ubo0 = GL33C.glGetIntegeri(35368, 0);
      state.ubo0Start = GL33C.glGetInteger64i(35369, 0);
      state.ubo0Size = GL33C.glGetInteger64i(35370, 0);
      GL33C.glGetFloatv(3106, state.clearColor);
      state.clearStencil = GL33C.glGetInteger(2961);
      state.blend = GL33C.glIsEnabled(3042);
      state.depth = GL33C.glIsEnabled(2929);
      state.cull = GL33C.glIsEnabled(2884);
      state.stencil = GL33C.glIsEnabled(2960);
      state.scissor = GL33C.glIsEnabled(3089);
      state.blendSrcRgb = GL33C.glGetInteger(32969);
      state.blendDstRgb = GL33C.glGetInteger(32968);
      state.blendSrcA = GL33C.glGetInteger(32971);
      state.blendDstA = GL33C.glGetInteger(32970);
      GL33C.glGetInteger(32777);
      state.blendEqA = GL33C.glGetInteger(34877);
      state.cullMode = GL33C.glGetInteger(2885);
      state.frontFace = GL33C.glGetInteger(2886);
      state.depthFunc = GL33C.glGetInteger(2932);
      state.stencilWriteMask = GL33C.glGetInteger(2968);
      state.stencilFunc = GL33C.glGetInteger(2962);
      GL33C.glGetInteger(2967);
      state.stencilValueMask = GL33C.glGetInteger(2963);
      state.stencilFail = GL33C.glGetInteger(2964);
      state.stencilZFail = GL33C.glGetInteger(2965);
      state.stencilZPass = GL33C.glGetInteger(2966);
      return state;
   }

   @Override
   public void close() {
      GL33C.glBindFramebuffer(36008, this.readFb);
      GL33C.glBindFramebuffer(36009, this.drawFb);
      GL33C.glViewport(this.vpX, this.vpY, this.vpW, this.vpH);
      GL33C.glUseProgram(this.program);
      GL33C.glBindVertexArray(this.vao);
      GL33C.glBindBuffer(34962, this.arrayBuffer);
      if (this.ubo0 != 0 && this.ubo0Size > 0L) {
         GL33C.glBindBufferRange(35345, 0, this.ubo0, this.ubo0Start, this.ubo0Size);
      } else {
         GL33C.glBindBufferBase(35345, 0, this.ubo0);
      }

      GL33C.glBindBuffer(35345, this.uniformBuffer);

      for (int textureUnitIndex = 0; textureUnitIndex < 4; textureUnitIndex++) {
         GL33C.glActiveTexture(33984 + textureUnitIndex);
         GL33C.glBindTexture(3553, this.tex2d[textureUnitIndex]);
         GL33C.glBindSampler(textureUnitIndex, this.samplers[textureUnitIndex]);
      }

      GL33C.glActiveTexture(this.activeTexture);
      GL33C.glBindBuffer(35052, this.pixelUnpackBuffer);
      GL33C.glBindBuffer(35051, this.pixelPackBuffer);
      GL33C.glPixelStorei(3317, this.unpackAlignment);
      GL33C.glPixelStorei(3314, this.unpackRowLength);
      GL33C.glPixelStorei(3316, this.unpackSkipPixels);
      GL33C.glPixelStorei(3315, this.unpackSkipRows);
      toggle(3042, this.blend);
      toggle(2929, this.depth);
      toggle(2884, this.cull);
      toggle(2960, this.stencil);
      toggle(3089, this.scissor);
      GL33C.glBlendFuncSeparate(this.blendSrcRgb, this.blendDstRgb, this.blendSrcA, this.blendDstA);
      GL33C.glBlendEquationSeparate(0, this.blendEqA);
      GL33C.glCullFace(this.cullMode);
      GL33C.glFrontFace(this.frontFace);
      GL33C.glDepthFunc(this.depthFunc);
      GL33C.glDepthMask(this.depthMask);
      GL33C.glStencilMask(this.stencilWriteMask);
      GL33C.glStencilFunc(this.stencilFunc, 0, this.stencilValueMask);
      GL33C.glStencilOp(this.stencilFail, this.stencilZFail, this.stencilZPass);
      GL33C.glColorMask(this.colorMask[0] != 0, this.colorMask[1] != 0, this.colorMask[2] != 0, this.colorMask[3] != 0);
      GL33C.glClearColor(this.clearColor[0], this.clearColor[1], this.clearColor[2], this.clearColor[3]);
      GL33C.glClearStencil(this.clearStencil);
   }

   private static void toggle(int capability, boolean enabled) {
      if (enabled) {
         GL33C.glEnable(capability);
      } else {
         GL33C.glDisable(capability);
      }
   }
}
