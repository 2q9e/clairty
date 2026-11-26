package need.clarity.render;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.charset.StandardCharsets;

import need.clarity.util.ThemeColors;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL33;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

public final class ShaderCapes {
   public static final String[] IDS = new String[]{"clarity_aurora", "clarity_nebula", "clarity_flow", "clarity_circuit", "clarity_prism"};
   public static final Identifier TEX_ID = Identifier.fromNamespaceAndPath("clarity", "capes/shader_cape");
   private static final int CAPE_TEXTURE_WIDTH = 512;
   private static final int CAPE_TEXTURE_HEIGHT = 256;
   private static volatile int style = -1;
   private static int program = 0;
   private static int vertexArrayObject = 0;
   private static int vertexBufferObject = 0;
   private static int capeTextureId = 0;
   private static int capeFramebufferId = 0;
   private static int logoTextureId = 0;
   private static int resolutionUniformLocation;
   private static int timeUniformLocation;
   private static int styleUniformLocation;
   private static int primaryAccentUniformLocation;
   private static int secondaryAccentUniformLocation;
   private static int logoTextureUniformLocation;
   private static boolean failed = false;
   private static boolean registered = false;
   private static long lastDraw = 0L;
   private static final long START = System.nanoTime();

   private ShaderCapes() {
   }

   public static boolean isShaderCape(String styleId) {
      return styleOf(styleId) >= 0;
   }

   public static int styleOf(String styleId) {
      for (int styleIndex = 0; styleIndex < IDS.length; styleIndex++) {
         if (IDS[styleIndex].equals(styleId)) {
            return styleIndex;
         }
      }

      return -1;
   }

   public static Identifier select(String styleId) {
      style = styleOf(styleId);
      return style >= 0 && !failed ? TEX_ID : null;
   }

   public static void frame() {
      if (style >= 0 && !failed) {
         long frameTimestamp = System.nanoTime();
         if (!registered || frameTimestamp - lastDraw >= 16000000L) {
            lastDraw = frameTimestamp;

            try {
               draw(frameTimestamp);
            } catch (Throwable ignoredDrawFailure) {
               failed = true;
            }
         }
      }
   }

   private static void draw(long frameTimestamp) {
      RenderSystem.assertOnRenderThread();

      try (RawGlStateCapture glStateCapture = RawGlStateCapture.capture()) {
         if (!ensure()) {
            return;
         }

         GL30.glBindFramebuffer(36160, capeFramebufferId);
         GL11.glDrawBuffer(36064);
         GlStateManager._viewport(0, 0, CAPE_TEXTURE_WIDTH, CAPE_TEXTURE_HEIGHT);
         GlStateManager._disableScissorTest();
         GlStateManager._disableDepthTest();
         GlStateManager._disableBlend();
         GlStateManager._disableCull();
         GL11.glColorMask(true, true, true, true);
         GlStateManager._activeTexture(33984);
         int previousSamplerBinding = GL11.glGetInteger(35097);
         GL33.glBindSampler(0, 0);
         GlStateManager._bindTexture(logoTextureId);
         GL20.glUseProgram(program);
         int primaryAccentRgb = ThemeColors.getAccentRgb();
         int secondaryAccentRgb = ThemeColors.getAccent2Rgb();
         GL20.glUniform2f(resolutionUniformLocation, CAPE_TEXTURE_WIDTH, CAPE_TEXTURE_HEIGHT);
         GL20.glUniform1f(timeUniformLocation, (float)((frameTimestamp - START) / 1.0E9 % 3600.0));
         GL20.glUniform1i(styleUniformLocation, style);
         GL20.glUniform3f(primaryAccentUniformLocation, (primaryAccentRgb >> 16 & 0xFF) / 255.0F, (primaryAccentRgb >> 8 & 0xFF) / 255.0F, (primaryAccentRgb & 0xFF) / 255.0F);
         GL20.glUniform3f(secondaryAccentUniformLocation, (secondaryAccentRgb >> 16 & 0xFF) / 255.0F, (secondaryAccentRgb >> 8 & 0xFF) / 255.0F, (secondaryAccentRgb & 0xFF) / 255.0F);
         GL20.glUniform1i(logoTextureUniformLocation, 0);
         GL30.glBindVertexArray(vertexArrayObject);
         GL11.glDrawArrays(4, 0, 3);
         GL30.glBindVertexArray(0);
         GL33.glBindSampler(0, previousSamplerBinding);
      }
   }

   private static boolean ensure() {
      if (program != 0 && registered) {
         return true;
      } else {
         if (program == 0) {
            program = link(read("shaders/cape/cape.vsh"), read("shaders/cape/cape.fsh"));
            resolutionUniformLocation = GL20.glGetUniformLocation(program, "uRes");
            timeUniformLocation = GL20.glGetUniformLocation(program, "uTime");
            styleUniformLocation = GL20.glGetUniformLocation(program, "uStyle");
            primaryAccentUniformLocation = GL20.glGetUniformLocation(program, "uA");
            secondaryAccentUniformLocation = GL20.glGetUniformLocation(program, "uB");
            logoTextureUniformLocation = GL20.glGetUniformLocation(program, "uLogo");
            vertexArrayObject = GL30.glGenVertexArrays();
            vertexBufferObject = GL15.glGenBuffers();
            GL30.glBindVertexArray(vertexArrayObject);
            GL15.glBindBuffer(34962, vertexBufferObject);
            GL15.glBufferData(34962, new float[]{-1.0F, -1.0F, 0.0F, 3.0F, -1.0F, 0.0F, -1.0F, 3.0F, 0.0F}, 35044);
            GL20.glEnableVertexAttribArray(0);
            GL20.glVertexAttribPointer(0, 3, 5126, false, 12, 0L);
            GL30.glBindVertexArray(0);
            logoTextureId = loadLogo();
         }

         capeTextureId = GL11.glGenTextures();
         GlStateManager._activeTexture(33984);
         GlStateManager._bindTexture(capeTextureId);
         GL11.glTexParameteri(3553, 33085, 0);
         int previousPixelUnpackBuffer = GL11.glGetInteger(35055);
         GL15.glBindBuffer(35052, 0);
         GL11.glTexImage2D(3553, 0, 32856, CAPE_TEXTURE_WIDTH, CAPE_TEXTURE_HEIGHT, 0, 6408, 5121, (ByteBuffer)null);
         GL15.glBindBuffer(35052, previousPixelUnpackBuffer);
         capeFramebufferId = GL30.glGenFramebuffers();
         GL30.glBindFramebuffer(36160, capeFramebufferId);
         GL30.glFramebufferTexture2D(36160, 36064, 3553, capeTextureId, 0);
         if (GL30.glCheckFramebufferStatus(36160) != 36053) {
            failed = true;
            return false;
         } else {
            ShaderCapes.BridgeGlTexture bridgeTexture = new ShaderCapes.BridgeGlTexture(capeTextureId);
            GpuTextureView textureView = RenderSystem.getDevice().createTextureView(bridgeTexture);
            GpuSampler sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
            Minecraft.getInstance().getTextureManager().register(TEX_ID, new ShaderCapes.BridgeTexture(bridgeTexture, textureView, sampler));
            registered = true;
            return true;
         }
      }
   }

   private static int loadLogo() {
      byte[] imageBytes;
      try {
         InputStream imageStream = ShaderCapes.class.getResourceAsStream("/assets/clarity/textures/fx/clarity_logo.png");
         if (imageStream == null) {
            if (imageStream != null) {
               imageStream.close();
            }

            return 0;
         }

         try {
            imageBytes = imageStream.readAllBytes();
         } catch (Throwable imageReadFailure) {
            if (imageStream != null) {
               try {
                  imageStream.close();
               } catch (Throwable streamCloseFailure) {
                  imageReadFailure.addSuppressed(streamCloseFailure);
               }
            }

            throw imageReadFailure;
         }

         if (imageStream != null) {
            imageStream.close();
         }
      } catch (Exception imageLoadFailure) {
         return 0;
      }

      ByteBuffer imageBuffer = MemoryUtil.memAlloc(imageBytes.length);
      imageBuffer.put(imageBytes).flip();

      try {
         MemoryStack memoryStack = MemoryStack.stackPush();
         int logoTextureId = 0;
         ByteBuffer decodedImage = null;
         try {
            IntBuffer imageWidth = memoryStack.mallocInt(1);
            IntBuffer imageHeight = memoryStack.mallocInt(1);
            IntBuffer imageChannels = memoryStack.mallocInt(1);
            decodedImage = STBImage.stbi_load_from_memory(imageBuffer, imageWidth, imageHeight, imageChannels, 4);
            if (decodedImage != null) {
               try {
                  int textureId = GL11.glGenTextures();
                  GlStateManager._activeTexture(33984);
                  GlStateManager._bindTexture(textureId);
                  GL11.glTexParameteri(3553, 10241, 9729);
                  GL11.glTexParameteri(3553, 10240, 9729);
                  GL11.glTexParameteri(3553, 10242, 33071);
                  GL11.glTexParameteri(3553, 10243, 33071);
                  GL11.glTexParameteri(3553, 33085, 0);
                  int previousPixelUnpackBuffer = GL11.glGetInteger(35055);
                  GL15.glBindBuffer(35052, 0);
                  int previousUnpackAlignment = GL11.glGetInteger(3317);
                  int previousUnpackRowLength = GL11.glGetInteger(3314);
                  GL11.glPixelStorei(3317, 4);
                  GL11.glPixelStorei(3314, 0);
                  GL11.glTexImage2D(3553, 0, 32856, imageWidth.get(0), imageHeight.get(0), 0, 6408, 5121, decodedImage);
                  GL11.glPixelStorei(3317, previousUnpackAlignment);
                  GL11.glPixelStorei(3314, previousUnpackRowLength);
                  GL15.glBindBuffer(35052, previousPixelUnpackBuffer);
                  logoTextureId = textureId;
               } finally {
                  STBImage.stbi_image_free(decodedImage);
               }
            }
         } catch (Throwable textureUploadFailure) {
            if (memoryStack != null) {
               try {
                  memoryStack.close();
               } catch (Throwable memoryStackCloseFailure) {
                  textureUploadFailure.addSuppressed(memoryStackCloseFailure);
               }
            }

            throw textureUploadFailure;
         }

         if (memoryStack != null) {
            memoryStack.close();
         }

         return logoTextureId;
      } finally {
         MemoryUtil.memFree(imageBuffer);
      }
   }

   private static int link(String vertexShaderSource, String fragmentShaderSource) {
      int vertexShaderId = compile(35633, vertexShaderSource);
      int fragmentShaderId = compile(35632, fragmentShaderSource);
      int programId = GL20.glCreateProgram();
      GL20.glAttachShader(programId, vertexShaderId);
      GL20.glAttachShader(programId, fragmentShaderId);
      GL20.glBindAttribLocation(programId, 0, "Position");
      GL20.glLinkProgram(programId);
      GL20.glDetachShader(programId, vertexShaderId);
      GL20.glDetachShader(programId, fragmentShaderId);
      GL20.glDeleteShader(vertexShaderId);
      GL20.glDeleteShader(fragmentShaderId);
      if (GL20.glGetProgrami(programId, 35714) == 0) {
         GL20.glDeleteProgram(programId);
         throw new RuntimeException("cape shader link failed");
      } else {
         return programId;
      }
   }

   private static int compile(int shaderType, String shaderSource) {
      int shaderId = GL20.glCreateShader(shaderType);
      GL20.glShaderSource(shaderId, shaderSource);
      GL20.glCompileShader(shaderId);
      if (GL20.glGetShaderi(shaderId, 35713) == 0) {
         String compileLog = GL20.glGetShaderInfoLog(shaderId);
         GL20.glDeleteShader(shaderId);
         throw new RuntimeException(compileLog);
      } else {
         return shaderId;
      }
   }

   private static String read(String resourcePath) {
      try {
         String shaderSource;
         try (InputStream resourceStream = ShaderCapes.class.getResourceAsStream("/assets/clarity/" + resourcePath)) {
            if (resourceStream == null) {
               throw new RuntimeException("missing " + resourcePath);
            }

            shaderSource = new String(resourceStream.readAllBytes(), StandardCharsets.UTF_8);
         }

         return shaderSource;
      } catch (IOException resourceReadFailure) {
         throw new RuntimeException(resourceReadFailure);
      }
   }

   static final class BridgeGlTexture extends GlTexture {
      BridgeGlTexture(int textureId) {
         super(12, "clarity-shader-cape", TextureFormat.RGBA8, 512, 256, 1, 1, textureId);
      }

      public void close() {
      }
   }

   static final class BridgeTexture extends AbstractTexture {
      BridgeTexture(GpuTexture texture, GpuTextureView textureView, GpuSampler sampler) {
         this.texture = texture;
         this.textureView = textureView;
         this.sampler = sampler;
      }

      public void close() {
      }
   }
}
