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

   public Shader(String shaderDirectory, String shaderName) {
      this.vertexPath = "/assets/clarity/shaders/" + shaderDirectory + "/" + shaderName + ".vsh";
      this.fragmentPath = "/assets/clarity/shaders/" + shaderDirectory + "/" + shaderName + ".fsh";
      int vertexShaderId = this.createShader(this.vertexPath, 35633);
      int fragmentShaderId = this.createShader(this.fragmentPath, 35632);
      this.programId = GL20.glCreateProgram();
      GL20.glAttachShader(this.programId, vertexShaderId);
      GL20.glAttachShader(this.programId, fragmentShaderId);
      GL20.glLinkProgram(this.programId);
      if (GL20.glGetProgrami(this.programId, 35714) == 0) {
         throw new RuntimeException("Failed to link shader program: " + GL20.glGetProgramInfoLog(this.programId));
      } else {
         GL20.glDeleteShader(vertexShaderId);
         GL20.glDeleteShader(fragmentShaderId);
      }
   }

   private int createShader(String shaderPath, int shaderType) {
      try {
         String shaderSource = this.readShaderFile(shaderPath);
         int shaderId = GL20.glCreateShader(shaderType);
         GL20.glShaderSource(shaderId, shaderSource);
         GL20.glCompileShader(shaderId);
         if (GL20.glGetShaderi(shaderId, 35713) == 0) {
            throw new RuntimeException("Failed to compile shader: " + shaderPath + "\n" + GL20.glGetShaderInfoLog(shaderId));
         } else {
            return shaderId;
         }
      } catch (IOException loadFailure) {
         throw new RuntimeException("Failed to load shader: " + shaderPath, loadFailure);
      }
   }

   private String readShaderFile(String resourcePath) throws IOException {
      InputStream shaderStream = Shader.class.getResourceAsStream(resourcePath);
      if (shaderStream == null) {
         throw new IOException("Shader file not found: " + resourcePath);
      } else {
         StringBuilder sourceBuilder = new StringBuilder();

         String line;
         try (BufferedReader reader = new BufferedReader(new InputStreamReader(shaderStream))) {
            while ((line = reader.readLine()) != null) {
               sourceBuilder.append(line).append("\n");
            }
         }

         return sourceBuilder.toString();
      }
   }

   public void bind() {
      GL20.glUseProgram(this.programId);
   }

   public void unbind() {
      GL20.glUseProgram(0);
   }

   private int location(String uniformName) {
      Integer cachedLocation = this.uniformLocations.get(uniformName);
      if (cachedLocation != null) {
         return cachedLocation;
      } else {
         int uniformLocation = GL20.glGetUniformLocation(this.programId, uniformName);
         this.uniformLocations.put(uniformName, uniformLocation);
         return uniformLocation;
      }
   }

   public void setUniform1i(String uniformName, int value) {
      int uniformLocation = this.location(uniformName);
      if (uniformLocation != -1) {
         GL20.glUniform1i(uniformLocation, value);
      }
   }

   public void setUniform1f(String uniformName, float value) {
      int uniformLocation = this.location(uniformName);
      if (uniformLocation != -1) {
         GL20.glUniform1f(uniformLocation, value);
      }
   }

   public void setUniform2f(String uniformName, float valueX, float valueY) {
      int uniformLocation = this.location(uniformName);
      if (uniformLocation != -1) {
         GL20.glUniform2f(uniformLocation, valueX, valueY);
      }
   }

   public void setUniform2f(String uniformName, Vector2f vector) {
      this.setUniform2f(uniformName, vector.x, vector.y);
   }

   public void setUniform3f(String uniformName, float valueX, float valueY, float valueZ) {
      int uniformLocation = this.location(uniformName);
      if (uniformLocation != -1) {
         GL20.glUniform3f(uniformLocation, valueX, valueY, valueZ);
      }
   }

   public void setUniform3f(String uniformName, Vector3f vector) {
      this.setUniform3f(uniformName, vector.x, vector.y, vector.z);
   }

   public void setUniform4f(String uniformName, float valueX, float valueY, float valueZ, float valueW) {
      int uniformLocation = this.location(uniformName);
      if (uniformLocation != -1) {
         GL20.glUniform4f(uniformLocation, valueX, valueY, valueZ, valueW);
      }
   }

   public void setUniform1fv(String uniformName, float[] values) {
      int uniformLocation = this.location(uniformName);
      if (uniformLocation != -1) {
         GL20.glUniform1fv(uniformLocation, values);
      }
   }

   public void setUniform4fv(String uniformName, float[] values) {
      int uniformLocation = this.location(uniformName);
      if (uniformLocation != -1) {
         GL20.glUniform4fv(uniformLocation, values);
      }
   }

   public void setUniformMatrix4f(String uniformName, float[] matrixValues) {
      int uniformLocation = this.location(uniformName);
      if (uniformLocation != -1) {
         GL20.glUniformMatrix4fv(uniformLocation, false, matrixValues);
      }
   }

   public void setUniformBool(String uniformName, boolean value) {
      this.setUniform1i(uniformName, value ? 1 : 0);
   }

   public void delete() {
      GL20.glDeleteProgram(this.programId);
   }
}
