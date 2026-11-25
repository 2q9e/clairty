package need.clarity.render;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.charset.StandardCharsets;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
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
   private static final int W = 512;
   private static final int H = 256;
   private static volatile int style = -1;
   private static int program = 0;
   private static int vao = 0;
   private static int vbo = 0;
   private static int tex = 0;
   private static int fbo = 0;
   private static int logoTex = 0;
   private static int locRes;
   private static int locTime;
   private static int locStyle;
   private static int locA;
   private static int locB;
   private static int locLogo;
   private static boolean failed = false;
   private static boolean registered = false;
   private static long lastDraw = 0L;
   private static final long START = System.nanoTime();

   private ShaderCapes() {
   }

   public static boolean isShaderCape(String var0) {
      return styleOf(var0) >= 0;
   }

   public static int styleOf(String var0) {
      for (int var1 = 0; var1 < IDS.length; var1++) {
         if (IDS[var1].equals(var0)) {
            return var1;
         }
      }

      return -1;
   }

   public static Identifier select(String var0) {
      style = styleOf(var0);
      return style >= 0 && !failed ? TEX_ID : null;
   }

   public static void frame() {
      if (style >= 0 && !failed) {
         long var0 = System.nanoTime();
         if (!registered || var0 - lastDraw >= 16000000L) {
            lastDraw = var0;

            try {
               draw(var0);
            } catch (Throwable var2) {
               failed = true;
            }
         }
      }
   }

   private static void draw(long var0) {
      RenderSystem.assertOnRenderThread();

      try (RawGlStateCapture var2 = RawGlStateCapture.capture()) {
         if (!ensure()) {
            return;
         }

         GL30.glBindFramebuffer(36160, fbo);
         GL11.glDrawBuffer(36064);
         GlStateManager._viewport(0, 0, 512, 256);
         GlStateManager._disableScissorTest();
         GlStateManager._disableDepthTest();
         GlStateManager._disableBlend();
         GlStateManager._disableCull();
         GL11.glColorMask(true, true, true, true);
         GlStateManager._activeTexture(33984);
         int var3 = GL11.glGetInteger(35097);
         GL33.glBindSampler(0, 0);
         GlStateManager._bindTexture(logoTex);
         GL20.glUseProgram(program);
         int var4 = ThemeColors.getAccentRgb();
         int var5 = ThemeColors.getAccent2Rgb();
         GL20.glUniform2f(locRes, 512.0F, 256.0F);
         GL20.glUniform1f(locTime, (float)((var0 - START) / 1.0E9 % 3600.0));
         GL20.glUniform1i(locStyle, style);
         GL20.glUniform3f(locA, (var4 >> 16 & 0xFF) / 255.0F, (var4 >> 8 & 0xFF) / 255.0F, (var4 & 0xFF) / 255.0F);
         GL20.glUniform3f(locB, (var5 >> 16 & 0xFF) / 255.0F, (var5 >> 8 & 0xFF) / 255.0F, (var5 & 0xFF) / 255.0F);
         GL20.glUniform1i(locLogo, 0);
         GL30.glBindVertexArray(vao);
         GL11.glDrawArrays(4, 0, 3);
         GL30.glBindVertexArray(0);
         GL33.glBindSampler(0, var3);
      }
   }

   private static boolean ensure() {
      if (program != 0 && registered) {
         return true;
      } else {
         if (program == 0) {
            program = link(read("shaders/cape/cape.vsh"), read("shaders/cape/cape.fsh"));
            locRes = GL20.glGetUniformLocation(program, "uRes");
            locTime = GL20.glGetUniformLocation(program, "uTime");
            locStyle = GL20.glGetUniformLocation(program, "uStyle");
            locA = GL20.glGetUniformLocation(program, "uA");
            locB = GL20.glGetUniformLocation(program, "uB");
            locLogo = GL20.glGetUniformLocation(program, "uLogo");
            vao = GL30.glGenVertexArrays();
            vbo = GL15.glGenBuffers();
            GL30.glBindVertexArray(vao);
            GL15.glBindBuffer(34962, vbo);
            GL15.glBufferData(34962, new float[]{-1.0F, -1.0F, 0.0F, 3.0F, -1.0F, 0.0F, -1.0F, 3.0F, 0.0F}, 35044);
            GL20.glEnableVertexAttribArray(0);
            GL20.glVertexAttribPointer(0, 3, 5126, false, 12, 0L);
            GL30.glBindVertexArray(0);
            logoTex = loadLogo();
         }

         tex = GL11.glGenTextures();
         GlStateManager._activeTexture(33984);
         GlStateManager._bindTexture(tex);
         GL11.glTexParameteri(3553, 33085, 0);
         int var0 = GL11.glGetInteger(35055);
         GL15.glBindBuffer(35052, 0);
         GL11.glTexImage2D(3553, 0, 32856, 512, 256, 0, 6408, 5121, (ByteBuffer)null);
         GL15.glBindBuffer(35052, var0);
         fbo = GL30.glGenFramebuffers();
         GL30.glBindFramebuffer(36160, fbo);
         GL30.glFramebufferTexture2D(36160, 36064, 3553, tex, 0);
         if (GL30.glCheckFramebufferStatus(36160) != 36053) {
            failed = true;
            return false;
         } else {
            ShaderCapes$BridgeGlTexture var1 = new ShaderCapes$BridgeGlTexture(tex);
            GpuTextureView var2 = RenderSystem.getDevice().createTextureView(var1);
            GpuSampler var3 = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
            Minecraft.getInstance().getTextureManager().register(TEX_ID, new ShaderCapes$BridgeTexture(var1, var2, var3));
            registered = true;
            return true;
         }
      }
   }

   private static int loadLogo() {
      byte[] var0;
      try {
         InputStream var1 = ShaderCapes.class.getResourceAsStream("/assets/clarity/textures/fx/clarity_logo.png");
         if (var1 == null) {
            boolean var36 = false;
            if (var1 != null) {
               var1.close();
            }

            return 0;
         }

         try {
            var0 = var1.readAllBytes();
         } catch (Throwable var31) {
            if (var1 != null) {
               try {
                  var1.close();
               } catch (Throwable var29) {
                  var31.addSuppressed(var29);
               }
            }

            throw var31;
         }

         if (var1 != null) {
            var1.close();
         }
      } catch (Exception var34) {
         return 0;
      }

      ByteBuffer var35 = MemoryUtil.memAlloc(var0.length);
      var35.put(var0).flip();

      try {
         MemoryStack var2 = MemoryStack.stackPush();

         label217: {
            int var11;
            try {
               IntBuffer var3 = var2.mallocInt(1);
               IntBuffer var4 = var2.mallocInt(1);
               IntBuffer var5 = var2.mallocInt(1);
               ByteBuffer var6 = STBImage.stbi_load_from_memory(var35, var3, var4, var5, 4);
               if (var6 == null) {
                  boolean var37 = false;
                  break label217;
               }

               try {
                  int var7 = GL11.glGenTextures();
                  GlStateManager._activeTexture(33984);
                  GlStateManager._bindTexture(var7);
                  GL11.glTexParameteri(3553, 10241, 9729);
                  GL11.glTexParameteri(3553, 10240, 9729);
                  GL11.glTexParameteri(3553, 10242, 33071);
                  GL11.glTexParameteri(3553, 10243, 33071);
                  GL11.glTexParameteri(3553, 33085, 0);
                  int var8 = GL11.glGetInteger(35055);
                  GL15.glBindBuffer(35052, 0);
                  int var9 = GL11.glGetInteger(3317);
                  int var10 = GL11.glGetInteger(3314);
                  GL11.glPixelStorei(3317, 4);
                  GL11.glPixelStorei(3314, 0);
                  GL11.glTexImage2D(3553, 0, 32856, var3.get(0), var4.get(0), 0, 6408, 5121, var6);
                  GL11.glPixelStorei(3317, var9);
                  GL11.glPixelStorei(3314, var10);
                  GL15.glBindBuffer(35052, var8);
                  var11 = var7;
               } finally {
                  STBImage.stbi_image_free(var6);
               }
            } catch (Throwable var32) {
               if (var2 != null) {
                  try {
                     var2.close();
                  } catch (Throwable var28) {
                     var32.addSuppressed(var28);
                  }
               }

               throw var32;
            }

            if (var2 != null) {
               var2.close();
            }

            return var11;
         }

         if (var2 != null) {
            var2.close();
         }

         return 0;
      } finally {
         MemoryUtil.memFree(var35);
      }
   }

   private static int link(String var0, String var1) {
      int var2 = compile(35633, var0);
      int var3 = compile(35632, var1);
      int var4 = GL20.glCreateProgram();
      GL20.glAttachShader(var4, var2);
      GL20.glAttachShader(var4, var3);
      GL20.glBindAttribLocation(var4, 0, "Position");
      GL20.glLinkProgram(var4);
      GL20.glDetachShader(var4, var2);
      GL20.glDetachShader(var4, var3);
      GL20.glDeleteShader(var2);
      GL20.glDeleteShader(var3);
      if (GL20.glGetProgrami(var4, 35714) == 0) {
         GL20.glDeleteProgram(var4);
         throw new RuntimeException("cape shader link failed");
      } else {
         return var4;
      }
   }

   private static int compile(int var0, String var1) {
      int var2 = GL20.glCreateShader(var0);
      GL20.glShaderSource(var2, var1);
      GL20.glCompileShader(var2);
      if (GL20.glGetShaderi(var2, 35713) == 0) {
         String var3 = GL20.glGetShaderInfoLog(var2);
         GL20.glDeleteShader(var2);
         throw new RuntimeException(var3);
      } else {
         return var2;
      }
   }

   private static String read(String var0) {
      try {
         String var2;
         try (InputStream var1 = ShaderCapes.class.getResourceAsStream("/assets/clarity/" + var0)) {
            if (var1 == null) {
               throw new RuntimeException("missing " + var0);
            }

            var2 = new String(var1.readAllBytes(), StandardCharsets.UTF_8);
         }

         return var2;
      } catch (IOException var6) {
         throw new RuntimeException(var6);
      }
   }
}
