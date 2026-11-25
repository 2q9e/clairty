package need.clarity.render;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import need.clarity.api.Hooks;
import need.clarity.modules.visual.CustomCrosshair;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.HitResult.Type;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

public final class CrosshairRenderer {
   private static final Identifier TEX_ID = Identifier.fromNamespaceAndPath("clarity", "crosshair_overlay");
   private static int program = 0;
   private static int vao = 0;
   private static int vbo = 0;
   private static int tex = 0;
   private static int fbo = 0;
   private static int size = 0;
   private static boolean failed = false;
   private static final Map<String, Integer> loc = new HashMap<>();
   private static float spread = 0.0F;
   private static float target = 0.0F;
   private static float spinAngle = 0.0F;
   private static long lastNanos = 0L;
   private static final long START = System.nanoTime();

   private CrosshairRenderer() {
   }

   public static boolean render(GuiGraphics var0) {
      CustomCrosshair var1 = CustomCrosshair.instance;
      if (var1 != null && var1.isEnabled() && !failed) {
         try {
            return draw(var0, var1);
         } catch (Throwable var2) {
            failed = true;
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean draw(GuiGraphics var0, CustomCrosshair var1) {
      Minecraft var2 = Minecraft.getInstance();
      LocalPlayer var3 = var2.player;
      if (var3 == null) {
         return true;
      } else if (var2.options.getCameraType().isFirstPerson() && !var3.isSpectator()) {
         long var4 = System.nanoTime();
         float var6 = lastNanos == 0L ? 0.016F : Math.min(0.1F, (float)(var4 - lastNanos) / 1.0E9F);
         lastNanos = var4;
         int var7 = var2.getWindow().getWidth();
         int var8 = var2.getWindow().getHeight();
         double var9 = var2.getWindow().getGuiScale();
         float var11 = Math.max(0.75F, var8 / 1080.0F);
         float var12 = 0.0F;
         if (var1.dynamicSpreadEnabled()) {
            double var13 = Math.hypot(var3.getDeltaMovement().x, var3.getDeltaMovement().z) * 20.0;
            var12 = (float)Math.min(4.0, var13 * 0.45) + (var3.onGround() ? 0.0F : 2.5F);
         }

         spread = spread + (var12 - spread) * Math.min(1.0F, var6 * 12.0F);
         boolean var31 = var2.hitResult != null && var2.hitResult.getType() == Type.ENTITY;
         target = target + ((var1.targetHighlightEnabled() && var31 ? 1.0F : 0.0F) - target) * Math.min(1.0F, var6 * 14.0F);
         spinAngle = (spinAngle + var1.spinSpeed() * 90.0F * var6) % 360.0F;
         float var14 = var1.cooldownRingEnabled() ? var3.getAttackStrengthScale(0.0F) : 1.0F;
         float var15 = var1.hitAgeSeconds(var4);
         float var16 = var1.killAgeSeconds(var4);
         float var17 = (var1.gap() + var1.size() + 22.0F + var1.glow() * 8.0F + 4.0F) * var11;
         int var18 = (int)Math.ceil(2.0F * var17 / var9);
         int var19 = (int)Math.round(var18 * var9);
         if (!ensure(var19)) {
            return false;
         } else {
            try (RawGlStateCapture var20 = RawGlStateCapture.capture()) {
               GL30.glBindFramebuffer(36160, fbo);
               GL11.glDrawBuffer(36064);
               GlStateManager._viewport(0, 0, var19, var19);
               GlStateManager._disableScissorTest();
               GlStateManager._disableDepthTest();
               GlStateManager._disableBlend();
               GlStateManager._disableCull();
               GL11.glColorMask(true, true, true, true);
               GL11.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
               GL11.glClear(16384);
               GL20.glUseProgram(program);
               int var21 = var2.getWindow().getGuiScaledWidth();
               int var22 = var2.getWindow().getGuiScaledHeight();
               int var23 = (var21 - var18) / 2;
               int var24 = (var22 - var18) / 2;
               float var25 = (float)(var7 / 2.0 - (var23 * var9 + var19 / 2.0));
               float var26 = (float)(-(var8 / 2.0 - (var24 * var9 + var19 / 2.0)));
               u2("uRes", var19, var19);
               u2("uOffset", var25, var26);
               u1("uK", var11);
               u1i("uStyle", styleIndex(var1.style()));
               u1("uLen", var1.size());
               u1("uGap", var1.gap());
               u1("uThick", var1.thickness());
               u1("uDot", var1.dotSize());
               u1("uRot", var1.rotation() + spinAngle);
               u1("uOutline", var1.outlineEnabled() ? var1.outlineThickness() : 0.0F);
               u1("uGlow", var1.glow());
               u1("uTime", (float)((var4 - START) / 1.0E9 % 3600.0));
               u1("uSpread", spread);
               String var27 = var1.colorMode();

               u1i("uColorMode", switch (var27) {
                  case "Gradient" -> 1;
                  case "Chroma" -> 2;
                  default -> 0;
               });
               argb("uCol1", ThemeColors.resolveArgb(var1.primaryColor(), -1, false));
               argb("uCol2", ThemeColors.resolveArgb(var1.secondaryColor(), -8745729, true));
               GL20.glUniform3f(loc("uOutCol"), 0.02F, 0.02F, 0.03F);
               rgb("uHitCol", var1.hitColor());
               rgb("uTargetCol", var1.targetColor());
               if (ThemeColors.isThemeValue(var1.hitColor())) {
                  argb("uHitCol", ThemeColors.resolveArgb(var1.hitColor(), -50373, false));
               }

               if (ThemeColors.isThemeValue(var1.targetColor())) {
                  argb("uTargetCol", ThemeColors.resolveArgb(var1.targetColor(), -44976, true));
               }

               u1("uTarget", target);
               u1("uHitAge", var15);
               u1("uKillAge", var16);
               u1i("uHitmarker", var1.hitmarkerEnabled() ? 1 : 0);
               u1i("uExpand", var1.expandOnHit() ? 1 : 0);
               u1i("uFlash", var1.hitFlashEnabled() ? 1 : 0);
               u1i("uShock", var1.shockwaveEnabled() ? 1 : 0);
               u1("uCooldown", var14);
               GL30.glBindVertexArray(vao);
               GL11.glDrawArrays(4, 0, 3);
               GL30.glBindVertexArray(0);
               var0.blit(RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA, TEX_ID, var23, var24, 0.0F, var19, var18, var18, var19, -var19, var19, var19);
            }

            return true;
         }
      } else {
         return true;
      }
   }

   private static int styleIndex(String var0) {
      return switch (var0) {
         case "Dot" -> 1;
         case "Circle" -> 2;
         case "Cross + Dot" -> 3;
         case "Segments" -> 4;
         case "Chevron" -> 5;
         case "Diamond" -> 6;
         case "Brackets" -> 7;
         default -> 0;
      };
   }

   private static int loc(String var0) {
      return loc.computeIfAbsent(var0, var0x -> GL20.glGetUniformLocation(program, var0x));
   }

   private static void u1(String var0, float var1) {
      GL20.glUniform1f(loc(var0), var1);
   }

   private static void u1i(String var0, int var1) {
      GL20.glUniform1i(loc(var0), var1);
   }

   private static void u2(String var0, float var1, float var2) {
      GL20.glUniform2f(loc(var0), var1, var2);
   }

   private static void argb(String var0, int var1) {
      GL20.glUniform3f(loc(var0), (var1 >> 16 & 0xFF) / 255.0F, (var1 >> 8 & 0xFF) / 255.0F, (var1 & 0xFF) / 255.0F);
   }

   private static void rgb(String var0, String var1) {
      int var2 = 16777215;

      try {
         String var3 = var1.startsWith("#") ? var1.substring(1) : var1;
         var2 = (int)Long.parseLong(var3.length() > 6 ? var3.substring(var3.length() - 6) : var3, 16);
      } catch (Throwable var4) {
      }

      GL20.glUniform3f(loc(var0), (var2 >> 16 & 0xFF) / 255.0F, (var2 >> 8 & 0xFF) / 255.0F, (var2 & 0xFF) / 255.0F);
   }

   private static boolean ensure(int var0) {
      if (program == 0 && !build()) {
         return false;
      } else if (tex != 0 && size == var0) {
         return true;
      } else {
         if (tex == 0) {
            tex = GL11.glGenTextures();
         }

         GlStateManager._activeTexture(33984);
         int var10000 = GL11.glGetInteger(32873);
         GlStateManager._bindTexture(tex);
         GL11.glTexParameteri(3553, 10241, 9729);
         GL11.glTexParameteri(3553, 10240, 9729);
         GL11.glTexParameteri(3553, 33085, 0);
         int var2 = GL11.glGetInteger(35055);
         GL15.glBindBuffer(35052, 0);
         GL11.glTexImage2D(3553, 0, 32856, var0, var0, 0, 6408, 5121, (ByteBuffer)null);
         GL15.glBindBuffer(35052, var2);
         GlStateManager._bindTexture(var10000);
         if (fbo == 0) {
            fbo = GL30.glGenFramebuffers();
         }

         int var3 = GL11.glGetInteger(36006);
         GL30.glBindFramebuffer(36160, fbo);
         GL30.glFramebufferTexture2D(36160, 36064, 3553, tex, 0);
         boolean var8 = GL30.glCheckFramebufferStatus(36160) == 36053;
         GL30.glBindFramebuffer(36160, var3);
         if (!var8) {
            return false;
         } else {
            size = var0;
            CrosshairRenderer$BridgeGlTexture var5 = new CrosshairRenderer$BridgeGlTexture(tex, var0);
            GpuTextureView var6 = RenderSystem.getDevice().createTextureView(var5);
            GpuSampler var7 = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
            Minecraft.getInstance().getTextureManager().register(TEX_ID, new CrosshairRenderer$BridgeTexture(var5, var6, var7));
            return true;
         }
      }
   }

   private static boolean build() {
      try {
         int var0 = compile(35633, read("crosshair.vsh"));
         int var1 = compile(35632, read("crosshair.fsh"));
         int var2 = GL20.glCreateProgram();
         GL20.glAttachShader(var2, var0);
         GL20.glAttachShader(var2, var1);
         GL20.glBindAttribLocation(var2, 0, "Position");
         GL20.glLinkProgram(var2);
         GL20.glDetachShader(var2, var0);
         GL20.glDetachShader(var2, var1);
         GL20.glDeleteShader(var0);
         GL20.glDeleteShader(var1);
         if (GL20.glGetProgrami(var2, 35714) == 0) {
            GL20.glDeleteProgram(var2);
            failed = true;
            return false;
         } else {
            program = var2;
            vao = GL30.glGenVertexArrays();
            vbo = GL15.glGenBuffers();
            int var10000 = GL11.glGetInteger(34229);
            int var4 = GL11.glGetInteger(34964);
            GL30.glBindVertexArray(vao);
            GL15.glBindBuffer(34962, vbo);
            GL15.glBufferData(34962, new float[]{-1.0F, -1.0F, 0.0F, 3.0F, -1.0F, 0.0F, -1.0F, 3.0F, 0.0F}, 35044);
            GL20.glEnableVertexAttribArray(0);
            GL20.glVertexAttribPointer(0, 3, 5126, false, 12, 0L);
            GL30.glBindVertexArray(var10000);
            GL15.glBindBuffer(34962, var4);
            return true;
         }
      } catch (Throwable var5) {
         failed = true;
         return false;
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

   private static String read(String var0) throws IOException {
      String var2;
      try (InputStream var1 = CrosshairRenderer.class.getResourceAsStream("/assets/clarity/shaders/crosshair/" + var0)) {
         if (var1 == null) {
            throw new IOException("missing " + var0);
         }

         var2 = new String(var1.readAllBytes(), StandardCharsets.UTF_8);
      }

      return var2;
   }

   static {
      Hooks.bool1("Crosshair.render", var0 -> render((GuiGraphics)var0));
   }
}
