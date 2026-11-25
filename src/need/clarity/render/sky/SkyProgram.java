package need.clarity.render.sky;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import org.lwjgl.opengl.GL20;

final class SkyProgram {
   private static final String DIR = "/assets/clarity/shaders/sky/";
   final int id;
   private final Map<String, Integer> locations = new HashMap<>();

   private SkyProgram(int var1) {
      this.id = var1;
   }

   static SkyProgram preset(String var0) {
      String var1 = "#version 330 core\n" + read("common.glsl") + "\n" + read(var0 + ".fsh");
      return link(read("sky.vsh"), var1, var0);
   }

   static SkyProgram upscale() {
      return link(read("upscale.vsh"), read("upscale.fsh"), "upscale");
   }

   private static SkyProgram link(String var0, String var1, String var2) {
      int var3 = compile(35633, var0, var2 + ".vsh");

      int var4;
      try {
         var4 = compile(35632, var1, var2 + ".fsh");
      } catch (RuntimeException var7) {
         GL20.glDeleteShader(var3);
         throw var7;
      }

      int var5 = GL20.glCreateProgram();
      GL20.glAttachShader(var5, var3);
      GL20.glAttachShader(var5, var4);
      GL20.glBindAttribLocation(var5, 0, "Position");
      GL20.glLinkProgram(var5);
      GL20.glDetachShader(var5, var3);
      GL20.glDetachShader(var5, var4);
      GL20.glDeleteShader(var3);
      GL20.glDeleteShader(var4);
      if (GL20.glGetProgrami(var5, 35714) == 0) {
         String var6 = GL20.glGetProgramInfoLog(var5);
         GL20.glDeleteProgram(var5);
         throw new RuntimeException("link failed (" + var2 + "): " + var6);
      } else {
         return new SkyProgram(var5);
      }
   }

   private static int compile(int var0, String var1, String var2) {
      int var3 = GL20.glCreateShader(var0);
      GL20.glShaderSource(var3, var1);
      GL20.glCompileShader(var3);
      if (GL20.glGetShaderi(var3, 35713) == 0) {
         String var4 = GL20.glGetShaderInfoLog(var3);
         GL20.glDeleteShader(var3);
         throw new RuntimeException("compile failed (" + var2 + "): " + var4);
      } else {
         return var3;
      }
   }

   private static String read(String var0) {
      String var2;
      try (InputStream var1 = SkyProgram.class.getResourceAsStream("/assets/clarity/shaders/sky/" + var0)) {
         if (var1 == null) {
            throw new IOException("missing shader /assets/clarity/shaders/sky/" + var0);
         }

         var2 = new String(var1.readAllBytes(), StandardCharsets.UTF_8);
      } catch (IOException var3) {
         throw sneakyThrow(var3);
      }

      return var2;
   }

   private static RuntimeException sneakyThrow(Throwable var0) {
      SkyProgram.<RuntimeException>throwUnchecked(var0);
      return null;
   }

   @SuppressWarnings("unchecked")
   private static <T extends Throwable> void throwUnchecked(Throwable var0) throws T {
      throw (T)var0;
   }

   int loc(String var1) {
      Integer var2 = this.locations.get(var1);
      if (var2 == null) {
         var2 = GL20.glGetUniformLocation(this.id, var1);
         this.locations.put(var1, var2);
      }

      return var2;
   }

   void set1i(String var1, int var2) {
      int var3 = this.loc(var1);
      if (var3 >= 0) {
         GL20.glUniform1i(var3, var2);
      }
   }

   void set1f(String var1, float var2) {
      int var3 = this.loc(var1);
      if (var3 >= 0) {
         GL20.glUniform1f(var3, var2);
      }
   }

   void set3f(String var1, float var2, float var3, float var4) {
      int var5 = this.loc(var1);
      if (var5 >= 0) {
         GL20.glUniform3f(var5, var2, var3, var4);
      }
   }

   void setMat3(String var1, float[] var2) {
      int var3 = this.loc(var1);
      if (var3 >= 0) {
         GL20.glUniformMatrix3fv(var3, false, var2);
      }
   }

   void setMat4(String var1, float[] var2) {
      int var3 = this.loc(var1);
      if (var3 >= 0) {
         GL20.glUniformMatrix4fv(var3, false, var2);
      }
   }

   void delete() {
      GL20.glDeleteProgram(this.id);
   }
}
