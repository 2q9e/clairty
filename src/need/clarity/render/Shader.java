package need.clarity.render;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL20;

public class Shader {
   private final int programId;
   private final String vertexPath;
   private final String fragmentPath;
   private final Map<String, Integer> uniformLocations = new HashMap<>();

   public Shader(String var1, String var2) {
      this.vertexPath = "/assets/clarity/shaders/" + var1 + "/" + var2 + ".vsh";
      this.fragmentPath = "/assets/clarity/shaders/" + var1 + "/" + var2 + ".fsh";
      int var3 = this.createShader(this.vertexPath, 35633);
      int var4 = this.createShader(this.fragmentPath, 35632);
      this.programId = GL20.glCreateProgram();
      GL20.glAttachShader(this.programId, var3);
      GL20.glAttachShader(this.programId, var4);
      GL20.glLinkProgram(this.programId);
      if (GL20.glGetProgrami(this.programId, 35714) == 0) {
         throw new RuntimeException("Failed to link shader program: " + GL20.glGetProgramInfoLog(this.programId));
      } else {
         GL20.glDeleteShader(var3);
         GL20.glDeleteShader(var4);
      }
   }

   private int createShader(String var1, int var2) {
      try {
         String var3 = this.readShaderFile(var1);
         int var4 = GL20.glCreateShader(var2);
         GL20.glShaderSource(var4, var3);
         GL20.glCompileShader(var4);
         if (GL20.glGetShaderi(var4, 35713) == 0) {
            throw new RuntimeException("Failed to compile shader: " + var1 + "\n" + GL20.glGetShaderInfoLog(var4));
         } else {
            return var4;
         }
      } catch (IOException var5) {
         throw new RuntimeException("Failed to load shader: " + var1, var5);
      }
   }

   private String readShaderFile(String var1) throws IOException {
      InputStream var2 = Shader.class.getResourceAsStream(var1);
      if (var2 == null) {
         throw new IOException("Shader file not found: " + var1);
      } else {
         StringBuilder var3 = new StringBuilder();

         String var5;
         try (BufferedReader var4 = new BufferedReader(new InputStreamReader(var2))) {
            while ((var5 = var4.readLine()) != null) {
               var3.append(var5).append("\n");
            }
         }

         return var3.toString();
      }
   }

   public void bind() {
      GL20.glUseProgram(this.programId);
   }

   public void unbind() {
      GL20.glUseProgram(0);
   }

   private int location(String var1) {
      Integer var2 = this.uniformLocations.get(var1);
      if (var2 != null) {
         return var2;
      } else {
         int var3 = GL20.glGetUniformLocation(this.programId, var1);
         this.uniformLocations.put(var1, var3);
         return var3;
      }
   }

   public void setUniform1i(String var1, int var2) {
      int var3 = this.location(var1);
      if (var3 != -1) {
         GL20.glUniform1i(var3, var2);
      }
   }

   public void setUniform1f(String var1, float var2) {
      int var3 = this.location(var1);
      if (var3 != -1) {
         GL20.glUniform1f(var3, var2);
      }
   }

   public void setUniform2f(String var1, float var2, float var3) {
      int var4 = this.location(var1);
      if (var4 != -1) {
         GL20.glUniform2f(var4, var2, var3);
      }
   }

   public void setUniform2f(String var1, Vector2f var2) {
      this.setUniform2f(var1, var2.x, var2.y);
   }

   public void setUniform3f(String var1, float var2, float var3, float var4) {
      int var5 = this.location(var1);
      if (var5 != -1) {
         GL20.glUniform3f(var5, var2, var3, var4);
      }
   }

   public void setUniform3f(String var1, Vector3f var2) {
      this.setUniform3f(var1, var2.x, var2.y, var2.z);
   }

   public void setUniform4f(String var1, float var2, float var3, float var4, float var5) {
      int var6 = this.location(var1);
      if (var6 != -1) {
         GL20.glUniform4f(var6, var2, var3, var4, var5);
      }
   }

   public void setUniform1fv(String var1, float[] var2) {
      int var3 = this.location(var1);
      if (var3 != -1) {
         GL20.glUniform1fv(var3, var2);
      }
   }

   public void setUniform4fv(String var1, float[] var2) {
      int var3 = this.location(var1);
      if (var3 != -1) {
         GL20.glUniform4fv(var3, var2);
      }
   }

   public void setUniformMatrix4f(String var1, float[] var2) {
      int var3 = this.location(var1);
      if (var3 != -1) {
         GL20.glUniformMatrix4fv(var3, false, var2);
      }
   }

   public void setUniformBool(String var1, boolean var2) {
      this.setUniform1i(var1, var2 ? 1 : 0);
   }

   public void delete() {
      GL20.glDeleteProgram(this.programId);
   }
}
