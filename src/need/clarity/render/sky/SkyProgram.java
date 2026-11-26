package need.clarity.render.sky;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import org.lwjgl.opengl.GL20;

final class SkyProgram {
   private static final String DIR = "/assets/clarity/shaders/sky/";
   final int programId;
   private final Map<String, Integer> locations = new HashMap<>();

   private SkyProgram(int programId) {
      this.programId = programId;
   }

   static SkyProgram preset(String presetName) {
      String fragmentSource = "#version 330 core\n" + read("common.glsl") + "\n" + read(presetName + ".fsh");
      return link(read("sky.vsh"), fragmentSource, presetName);
   }

   static SkyProgram upscale() {
      return link(read("upscale.vsh"), read("upscale.fsh"), "upscale");
   }

   private static SkyProgram link(String vertexSource, String fragmentSource, String sourceName) {
      int vertexShader = compile(35633, vertexSource, sourceName + ".vsh");

      int fragmentShader;
      try {
         fragmentShader = compile(35632, fragmentSource, sourceName + ".fsh");
      } catch (RuntimeException fragmentCompileFailure) {
         GL20.glDeleteShader(vertexShader);
         throw fragmentCompileFailure;
      }

      int programId = GL20.glCreateProgram();
      GL20.glAttachShader(programId, vertexShader);
      GL20.glAttachShader(programId, fragmentShader);
      GL20.glBindAttribLocation(programId, 0, "Position");
      GL20.glLinkProgram(programId);
      GL20.glDetachShader(programId, vertexShader);
      GL20.glDetachShader(programId, fragmentShader);
      GL20.glDeleteShader(vertexShader);
      GL20.glDeleteShader(fragmentShader);
      if (GL20.glGetProgrami(programId, 35714) == 0) {
         String programInfoLog = GL20.glGetProgramInfoLog(programId);
         GL20.glDeleteProgram(programId);
         throw new RuntimeException("link failed (" + sourceName + "): " + programInfoLog);
      } else {
         return new SkyProgram(programId);
      }
   }

   private static int compile(int shaderType, String shaderSource, String sourceName) {
      int shaderId = GL20.glCreateShader(shaderType);
      GL20.glShaderSource(shaderId, shaderSource);
      GL20.glCompileShader(shaderId);
      if (GL20.glGetShaderi(shaderId, 35713) == 0) {
         String shaderInfoLog = GL20.glGetShaderInfoLog(shaderId);
         GL20.glDeleteShader(shaderId);
         throw new RuntimeException("compile failed (" + sourceName + "): " + shaderInfoLog);
      } else {
         return shaderId;
      }
   }

   private static String read(String resourceName) {
      String shaderSource;
      try (InputStream shaderStream = SkyProgram.class.getResourceAsStream("/assets/clarity/shaders/sky/" + resourceName)) {
         if (shaderStream == null) {
            throw new IOException("missing shader /assets/clarity/shaders/sky/" + resourceName);
         }

         shaderSource = new String(shaderStream.readAllBytes(), StandardCharsets.UTF_8);
      } catch (IOException shaderReadFailure) {
         throw sneakyThrow(shaderReadFailure);
      }

      return shaderSource;
   }

   private static RuntimeException sneakyThrow(Throwable failure) {
      SkyProgram.<RuntimeException>throwUnchecked(failure);
      return null;
   }

   @SuppressWarnings("unchecked")
   private static <T extends Throwable> void throwUnchecked(Throwable failure) throws T {
      throw (T)failure;
   }

   int loc(String uniformName) {
      Integer uniformLocation = this.locations.get(uniformName);
      if (uniformLocation == null) {
         uniformLocation = GL20.glGetUniformLocation(this.programId, uniformName);
         this.locations.put(uniformName, uniformLocation);
      }

      return uniformLocation;
   }

   void set1i(String uniformName, int value) {
      int uniformLocation = this.loc(uniformName);
      if (uniformLocation >= 0) {
         GL20.glUniform1i(uniformLocation, value);
      }
   }

   void set1f(String uniformName, float value) {
      int uniformLocation = this.loc(uniformName);
      if (uniformLocation >= 0) {
         GL20.glUniform1f(uniformLocation, value);
      }
   }

   void set3f(String uniformName, float x, float y, float z) {
      int uniformLocation = this.loc(uniformName);
      if (uniformLocation >= 0) {
         GL20.glUniform3f(uniformLocation, x, y, z);
      }
   }

   void setMat3(String uniformName, float[] matrixValues) {
      int uniformLocation = this.loc(uniformName);
      if (uniformLocation >= 0) {
         GL20.glUniformMatrix3fv(uniformLocation, false, matrixValues);
      }
   }

   void setMat4(String uniformName, float[] matrixValues) {
      int uniformLocation = this.loc(uniformName);
      if (uniformLocation >= 0) {
         GL20.glUniformMatrix4fv(uniformLocation, false, matrixValues);
      }
   }

   void delete() {
      GL20.glDeleteProgram(this.programId);
   }
}
