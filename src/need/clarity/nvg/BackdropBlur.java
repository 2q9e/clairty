package need.clarity.nvg;

import java.nio.ByteBuffer;
import org.lwjgl.opengl.GL33C;

public final class BackdropBlur {
   private static final String VERT = "#version 330 core\nout vec2 uv;\nvoid main() {\n    vec2 p = vec2((gl_VertexID << 1) & 2, gl_VertexID & 2);\n    uv = p;\n    gl_Position = vec4(p * 2.0 - 1.0, 0.0, 1.0);\n}\n";
   private static final String FRAG_DOWN = "#version 330 core\nuniform sampler2D uTex;\nuniform vec2 uTexel;\nin vec2 uv;\nout vec4 fragColor;\nvoid main() {\n    vec3 c = texture(uTex, uv + uTexel * vec2(-1.0, -1.0)).rgb\n           + texture(uTex, uv + uTexel * vec2( 1.0, -1.0)).rgb\n           + texture(uTex, uv + uTexel * vec2(-1.0,  1.0)).rgb\n           + texture(uTex, uv + uTexel * vec2( 1.0,  1.0)).rgb;\n    fragColor = vec4(c * 0.25, 1.0);\n}\n";
   private static final String FRAG_BLUR = "#version 330 core\nuniform sampler2D uTex;\nuniform vec2 uDir;\nin vec2 uv;\nout vec4 fragColor;\nvoid main() {\n    const float w0 = 0.2270270270;\n    const float w1 = 0.1945945946;\n    const float w2 = 0.1216216216;\n    const float w3 = 0.0540540541;\n    const float w4 = 0.0162162162;\n    vec3 c = texture(uTex, uv).rgb * w0;\n    c += (texture(uTex, uv + uDir)       .rgb + texture(uTex, uv - uDir)       .rgb) * w1;\n    c += (texture(uTex, uv + uDir * 2.0) .rgb + texture(uTex, uv - uDir * 2.0) .rgb) * w2;\n    c += (texture(uTex, uv + uDir * 3.0) .rgb + texture(uTex, uv - uDir * 3.0) .rgb) * w3;\n    c += (texture(uTex, uv + uDir * 4.0) .rgb + texture(uTex, uv - uDir * 4.0) .rgb) * w4;\n    fragColor = vec4(c, 1.0);\n}\n";
   private static final int DOWNSCALE = 4;
   private static boolean failed;
   private static int downsampleProgram;
   private static int blurProgram;
   private static int vertexArrayObject;
   private static int textureSampler;
   private static int downsampleTextureUniformLocation;
   private static int blurTextureUniformLocation;
   private static int blurDirectionUniformLocation;
   private static final int[] framebuffers = new int[2];
   private static final int[] textures = new int[2];
   private static int blurTargetWidth;
   private static int blurTargetHeight;
   private static int resultTexture;

   private BackdropBlur() {
   }

   public static int textureId() {
      return resultTexture;
   }

   public static int width() {
      return blurTargetWidth;
   }

   public static int height() {
      return blurTargetHeight;
   }

   public static void invalidate() {
      resultTexture = 0;
   }

   public static int capture(int sourceTexture, int sourceWidth, int sourceHeight, int requestedPassCount) {
      resultTexture = 0;
      if (failed || sourceTexture == 0 || sourceWidth <= 0 || sourceHeight <= 0) {
         return 0;
      }

      try {
         if (!init()) {
            return 0;
         }
      } catch (Throwable initializationFailure) {
         failed = true;
         resultTexture = 0;
         return 0;
      }

      try {
         int downscaledWidth = sourceWidth / 4;
         int targetWidth = Math.max(1, downscaledWidth);
         int downscaledHeight = sourceHeight / 4;
         if (!ensureTargets(targetWidth, Math.max(1, downscaledHeight))) {
            return 0;
         }
      } catch (Throwable targetAllocationFailure) {
         failed = true;
         resultTexture = 0;
         return 0;
      }

      int passCount;
      int passIndex;
      int previousTexture;
      try {
         GL33C.glActiveTexture(33984);
         previousTexture = GL33C.glGetInteger(32873);
         GL33C.glDisable(3042);
         GL33C.glDisable(2929);
         GL33C.glDisable(2884);
         GL33C.glDisable(3089);
         GL33C.glDisable(2960);
         GL33C.glColorMask(true, true, true, true);
         GL33C.glBindVertexArray(vertexArrayObject);
         int boundSampler = textureSampler;
         GL33C.glBindSampler(0, boundSampler);
         int boundFramebuffer = framebuffers[0];
         GL33C.glBindFramebuffer(36160, boundFramebuffer);
         int blurWidth = blurTargetWidth;
         int blurHeight = blurTargetHeight;
         GL33C.glViewport(0, 0, blurWidth, blurHeight);
         GL33C.glUseProgram(downsampleProgram);
         GL33C.glUniform1i(downsampleTextureUniformLocation, 0);
         float texelWidth = 1.0F / sourceWidth;
         float texelHeight = 1.0F / sourceHeight;
         GL33C.glUniform2f(0, texelWidth, texelHeight);
         GL33C.glBindTexture(3553, sourceTexture);
         GL33C.glDrawArrays(4, 0, 3);
         int limitedPassCount = Math.min(4, requestedPassCount);
         passCount = Math.max(1, limitedPassCount);
         GL33C.glUseProgram(blurProgram);
         GL33C.glUniform1i(blurTextureUniformLocation, 0);
         passIndex = 0;
      } catch (Throwable setupFailure) {
         failed = true;
         resultTexture = 0;
         return 0;
      }

      while (true) {
         try {
            if (passIndex < passCount) {
               float blurOffsetScale = 1.0F + passIndex * 0.9F;
               int verticalFramebuffer = framebuffers[1];
               GL33C.glBindFramebuffer(36160, verticalFramebuffer);
               int verticalTexture = textures[0];
               GL33C.glBindTexture(3553, verticalTexture);
               GL33C.glUniform2f(blurDirectionUniformLocation, blurOffsetScale / blurTargetWidth, 0.0F);
               GL33C.glDrawArrays(4, 0, 3);
               int horizontalFramebuffer = framebuffers[0];
               GL33C.glBindFramebuffer(36160, horizontalFramebuffer);
               int horizontalTexture = textures[1];
               GL33C.glBindTexture(3553, horizontalTexture);
               GL33C.glUniform2f(blurDirectionUniformLocation, 0.0F, blurOffsetScale / blurTargetHeight);
               GL33C.glDrawArrays(4, 0, 3);
               passIndex++;
            } else {
               break;
            }
         } catch (Throwable blurPassFailure) {
            failed = true;
            resultTexture = 0;
            return 0;
         }
      }

      try {
         GL33C.glBindTexture(3553, previousTexture);
         GL33C.glBindSampler(0, 0);
         resultTexture = textures[0];
         int capturedResultTexture = resultTexture;
         return capturedResultTexture;
      } catch (Throwable restoreFailure) {
         failed = true;
         resultTexture = 0;
         return 0;
      }
   }

   public static void dispose() {
      resultTexture = 0;
      try {
         for (int resourceIndex = 0; resourceIndex < 2; resourceIndex++) {
            if (framebuffers[resourceIndex] != 0) {
               GL33C.glDeleteFramebuffers(framebuffers[resourceIndex]);
            }

            if (textures[resourceIndex] != 0) {
               GL33C.glDeleteTextures(textures[resourceIndex]);
            }

            framebuffers[resourceIndex] = 0;
            textures[resourceIndex] = 0;
         }

         if (downsampleProgram != 0) {
            GL33C.glDeleteProgram(downsampleProgram);
         }

         if (blurProgram != 0) {
            GL33C.glDeleteProgram(blurProgram);
         }

         if (vertexArrayObject != 0) {
            GL33C.glDeleteVertexArrays(vertexArrayObject);
         }

         if (textureSampler != 0) {
            GL33C.glDeleteSamplers(textureSampler);
         }
      } catch (Throwable ignoredCleanupFailure) {
      }

      textureSampler = 0;
      vertexArrayObject = 0;
      blurProgram = 0;
      downsampleProgram = 0;
      blurTargetHeight = 0;
      blurTargetWidth = 0;
   }

   private static boolean init() {
      if (downsampleProgram != 0) {
         return true;
      } else {
         int vertexShader = compile(35633, VERT);
         int downsampleShader = compile(35632, FRAG_DOWN);
         int blurShader = compile(35632, FRAG_BLUR);
         if (vertexShader != 0 && downsampleShader != 0 && blurShader != 0) {
            downsampleProgram = link(vertexShader, downsampleShader);
            blurProgram = link(vertexShader, blurShader);
            GL33C.glDeleteShader(vertexShader);
            GL33C.glDeleteShader(downsampleShader);
            GL33C.glDeleteShader(blurShader);
            if (downsampleProgram != 0 && blurProgram != 0) {
               downsampleTextureUniformLocation = GL33C.glGetUniformLocation(downsampleProgram, "uTex");
               GL33C.glGetUniformLocation(downsampleProgram, "uTexel");
               blurTextureUniformLocation = GL33C.glGetUniformLocation(blurProgram, "uTex");
               blurDirectionUniformLocation = GL33C.glGetUniformLocation(blurProgram, "uDir");
               vertexArrayObject = GL33C.glGenVertexArrays();
               textureSampler = GL33C.glGenSamplers();
               GL33C.glSamplerParameteri(textureSampler, 10241, 9729);
               GL33C.glSamplerParameteri(textureSampler, 10240, 9729);
               GL33C.glSamplerParameteri(textureSampler, 10242, 33071);
               GL33C.glSamplerParameteri(textureSampler, 10243, 33071);
               return true;
            } else {
               failed = true;
               return false;
            }
         } else {
            failed = true;
            return false;
         }
      }
   }

   private static boolean ensureTargets(int targetWidth, int targetHeight) {
      if (blurTargetWidth == targetWidth && blurTargetHeight == targetHeight && framebuffers[0] != 0) {
         return true;
      } else {
         for (int targetIndex = 0; targetIndex < 2; targetIndex++) {
            if (framebuffers[targetIndex] != 0) {
               GL33C.glDeleteFramebuffers(framebuffers[targetIndex]);
            }

            if (textures[targetIndex] != 0) {
               GL33C.glDeleteTextures(textures[targetIndex]);
            }

            textures[targetIndex] = GL33C.glGenTextures();
            GL33C.glActiveTexture(33984);
            int previousBinding = GL33C.glGetInteger(32873);
            int textureId = textures[targetIndex];
            GL33C.glBindTexture(3553, textureId);
            ByteBuffer emptyPixels = (ByteBuffer)null;
            GL33C.glTexImage2D(3553, 0, 32856, targetWidth, targetHeight, 0, 6408, 5121, emptyPixels);
            GL33C.glTexParameteri(3553, 10241, 9729);
            GL33C.glTexParameteri(3553, 10240, 9729);
            GL33C.glTexParameteri(3553, 10242, 33071);
            GL33C.glTexParameteri(3553, 10243, 33071);
            int previousTexture = previousBinding;
            GL33C.glBindTexture(3553, previousTexture);
            framebuffers[targetIndex] = GL33C.glGenFramebuffers();
            previousBinding = GL33C.glGetInteger(36006);
            int framebufferId = framebuffers[targetIndex];
            GL33C.glBindFramebuffer(36160, framebufferId);
            int framebufferTexture = textures[targetIndex];
            GL33C.glFramebufferTexture2D(36160, 36064, 3553, framebufferTexture, 0);
            int framebufferStatus = GL33C.glCheckFramebufferStatus(36160);
            int previousFramebuffer = previousBinding;
            GL33C.glBindFramebuffer(36160, previousFramebuffer);
            if (framebufferStatus != 36053) {
               failed = true;
               return false;
            }
         }

         blurTargetWidth = targetWidth;
         blurTargetHeight = targetHeight;
         return true;
      }
   }

   private static int compile(int shaderType, String shaderSource) {
      int shaderId = GL33C.glCreateShader(shaderType);
      GL33C.glShaderSource(shaderId, shaderSource);
      GL33C.glCompileShader(shaderId);
      if (GL33C.glGetShaderi(shaderId, 35713) == 0) {
         GL33C.glDeleteShader(shaderId);
         return 0;
      } else {
         return shaderId;
      }
   }

   private static int link(int vertexShader, int fragmentShader) {
      int programId = GL33C.glCreateProgram();
      GL33C.glAttachShader(programId, vertexShader);
      GL33C.glAttachShader(programId, fragmentShader);
      GL33C.glLinkProgram(programId);
      if (GL33C.glGetProgrami(programId, 35714) == 0) {
         GL33C.glDeleteProgram(programId);
         return 0;
      } else {
         return programId;
      }
   }
}
