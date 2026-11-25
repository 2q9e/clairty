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
      ArrayListRenderer$GlState var0 = new ArrayListRenderer$GlState();
      ArrayListRenderer$GlState var2 = var0;
      var0.program = GL33C.glGetInteger(35725);
      var0.vao = GL33C.glGetInteger(34229);
      var0.arrayBuffer = GL33C.glGetInteger(34964);
      var0.uniformBuffer = GL33C.glGetInteger(35368);
      var0.activeTexture = GL33C.glGetInteger(34016);
      var0.texture2d = GL33C.glGetInteger(32873);
      var0.framebuffer = GL33C.glGetInteger(36006);
      var0.pixelUnpackBuffer = GL33C.glGetInteger(35055);
      var0.pixelPackBuffer = GL33C.glGetInteger(35053);
      var0.unpackAlignment = GL33C.glGetInteger(3317);
      var0.unpackRowLength = GL33C.glGetInteger(3314);
      var0.unpackSkipPixels = GL33C.glGetInteger(3316);
      var0.unpackSkipRows = GL33C.glGetInteger(3315);
      GL33C.glActiveTexture(33984);
      var0.sampler0 = GL33C.glGetInteger(35097);
      GL33C.glActiveTexture(var0.activeTexture);
      MemoryStack var3 = MemoryStack.stackPush();

      try {
         IntBuffer var4 = var3.mallocInt(4);
         GL33C.glGetIntegerv(2978, var4);
         var2.vpX = var4.get(0);
         var2.vpY = var4.get(1);
         var2.vpW = var4.get(2);
         var2.vpH = var4.get(3);
      } catch (Throwable var169) {
         if (var3 != null) {
            try {
               var3.close();
            } catch (Throwable var167) {
               var169.addSuppressed(var167);
            }
         }

         throw var169;
      }

      if (var3 != null) {
         var3.close();
      }

      var0.blend = GL33C.glIsEnabled(3042);
      var0.depth = GL33C.glIsEnabled(2929);
      var0.cull = GL33C.glIsEnabled(2884);
      var0.stencil = GL33C.glIsEnabled(2960);
      var0.scissor = GL33C.glIsEnabled(3089);
      var0.blendSrcRgb = GL33C.glGetInteger(32969);
      var0.blendDstRgb = GL33C.glGetInteger(32968);
      var0.blendSrcA = GL33C.glGetInteger(32971);
      var0.blendDstA = GL33C.glGetInteger(32970);
      GL33C.glGetInteger(32777);
      var0.blendEqA = GL33C.glGetInteger(34877);
      var0.cullMode = GL33C.glGetInteger(2885);
      var0.frontFace = GL33C.glGetInteger(2886);
      var0.stencilWriteMask = GL33C.glGetInteger(2968);
      var0.stencilFunc = GL33C.glGetInteger(2962);
      GL33C.glGetInteger(2967);
      var0.stencilValueMask = GL33C.glGetInteger(2963);
      var0.stencilFail = GL33C.glGetInteger(2964);
      var0.stencilZFail = GL33C.glGetInteger(2965);
      var0.stencilZPass = GL33C.glGetInteger(2966);
      MemoryStack var161 = MemoryStack.stackPush();

      try {
         ByteBuffer var163 = var161.malloc(4);
         GL33C.glGetBooleanv(3107, var163);
         var163.get(var2.colorMask);
      } catch (Throwable var168) {
         if (var161 != null) {
            try {
               var161.close();
            } catch (Throwable var166) {
               var168.addSuppressed(var166);
            }
         }

         throw var168;
      }

      if (var161 != null) {
         var161.close();
      }

      return var0;
   }

   void restore() {
      int var47 = this.framebuffer;
      GL33C.glBindFramebuffer(36160, var47);
      GL33C.glViewport(this.vpX, this.vpY, this.vpW, this.vpH);
      GL33C.glUseProgram(this.program);
      GL33C.glBindVertexArray(this.vao);
      int var51 = this.arrayBuffer;
      GL33C.glBindBuffer(34962, var51);
      int var53 = this.uniformBuffer;
      GL33C.glBindBuffer(35345, var53);
      GL33C.glActiveTexture(this.activeTexture);
      int var55 = this.texture2d;
      GL33C.glBindTexture(3553, var55);
      int var57 = this.pixelUnpackBuffer;
      GL33C.glBindBuffer(35052, var57);
      int var59 = this.pixelPackBuffer;
      GL33C.glBindBuffer(35051, var59);
      int var61 = this.unpackAlignment;
      GL33C.glPixelStorei(3317, var61);
      int var63 = this.unpackRowLength;
      GL33C.glPixelStorei(3314, var63);
      int var65 = this.unpackSkipPixels;
      GL33C.glPixelStorei(3316, var65);
      int var67 = this.unpackSkipRows;
      GL33C.glPixelStorei(3315, var67);
      int var69 = this.sampler0;
      GL33C.glBindSampler(0, var69);
      boolean var71 = this.blend;
      toggle(3042, var71);
      boolean var73 = this.depth;
      toggle(2929, var73);
      boolean var75 = this.cull;
      toggle(2884, var75);
      boolean var77 = this.stencil;
      toggle(2960, var77);
      boolean var79 = this.scissor;
      toggle(3089, var79);
      GL33C.glBlendFuncSeparate(this.blendSrcRgb, this.blendDstRgb, this.blendSrcA, this.blendDstA);
      int var83 = this.blendEqA;
      GL33C.glBlendEquationSeparate(0, var83);
      GL33C.glCullFace(this.cullMode);
      GL33C.glFrontFace(this.frontFace);
      GL33C.glStencilMask(this.stencilWriteMask);
      int var97 = this.stencilValueMask;
      GL33C.glStencilFunc(this.stencilFunc, 0, var97);
      GL33C.glStencilOp(this.stencilFail, this.stencilZFail, this.stencilZPass);
      boolean var46;
      if (this.colorMask[0] != 0) {
         var46 = true;
      } else {
         var46 = false;
      }

      boolean var92;
      if (this.colorMask[1] != 0) {
         var92 = true;
      } else {
         var92 = false;
      }

      boolean var104;
      if (this.colorMask[2] != 0) {
         var104 = true;
      } else {
         var104 = false;
      }

      boolean var112;
      if (this.colorMask[3] != 0) {
         var112 = true;
      } else {
         var112 = false;
      }

      GL33C.glColorMask(var46, var92, var104, var112);
   }

   private static void toggle(int var0, boolean var1) {
      if (var1) {
         GL33C.glEnable(var0);
      } else {
         GL33C.glDisable(var0);
      }
   }
}
