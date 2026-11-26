package need.clarity.nvg;

import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.List;

import need.clarity.api.Hooks;
import need.clarity.config.ClarityConfig;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.ModuleRegistry;
import need.clarity.modules.visual.ArrayList;
import need.clarity.modules.visual.VisualSettingLookup;
import need.clarity.render.RawFramebufferUtil;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;

import org.lwjgl.nanovg.NVGLUFramebuffer;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.nanovg.NanoVGGL3;
import org.lwjgl.opengl.GL33C;
import org.lwjgl.system.MemoryStack;

public final class ArrayListRenderer {
   private static final ArrayListRenderer INSTANCE;
   private static final Identifier OVERLAY_ID = Identifier.fromNamespaceAndPath("clarity", "arraylist-overlay");
   private long nanoVgContext;
   private boolean disabled;
   private NVGLUFramebuffer framebuffer;
   private int framebufferWidth;
   private int framebufferHeight;
   private GpuTextureView bridgeView;
   private boolean framebufferValid;
   private int lastEnabledHash;
   private boolean animationsSettled;

   private ArrayListRenderer() {
   }

   public static void render(GuiGraphics graphics, float guiWidth, float guiHeight, float screenWidth, float screenHeight) {
      if (INSTANCE.disabled) {
         return;
      }

      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft == null) {
         return;
      }

      HudLayout.validate();
      if (minecraft.options.hideGui) {
         return;
      }

      ArrayList arrayList = ArrayList.instance;
      boolean arrayListEnabled = arrayList != null && arrayList.isEnabled();
      boolean hudElementsEnabled = HudElements.enabled();
      if (!arrayListEnabled && !hudElementsEnabled) {
         INSTANCE.framebufferValid = false;
         return;
      }

      try {
         INSTANCE.ensureContext();
         int supersampleFactor = need.clarity.modules.visual.HudScalePolicy.getSupersampleFactor();
         int framebufferWidth = Math.max(1, (int)(screenWidth * supersampleFactor));
         int framebufferHeight = Math.max(1, (int)(screenHeight * supersampleFactor));
         INSTANCE.ensureFramebuffer(framebufferWidth, framebufferHeight, minecraft);
         int backdropStrength = HudElements.backdropStrength();

         boolean redraw = !INSTANCE.framebufferValid
            || !INSTANCE.animationsSettled
            || hudElementsEnabled
            || backdropStrength > 0
            || INSTANCE.hasStateChanged(arrayList, framebufferWidth, framebufferHeight);
         if (redraw) {
            ArrayListRenderer.GlState glState = ArrayListRenderer.GlState.capture();
            try {
               if (backdropStrength > 0) {
                  com.mojang.blaze3d.pipeline.RenderTarget mainTarget = minecraft.getMainRenderTarget();
                  BackdropBlur.capture(
                     RawFramebufferUtil.getColorTextureId(mainTarget), mainTarget.width, mainTarget.height, backdropStrength
                  );
               } else {
                  BackdropBlur.invalidate();
               }

               NanoVGGL3.nvgluBindFramebuffer(INSTANCE.nanoVgContext, INSTANCE.framebuffer);
               GL33C.glViewport(0, 0, INSTANCE.framebufferWidth, INSTANCE.framebufferHeight);
               GL33C.glDisable(3089);
               GL33C.glColorMask(true, true, true, true);
               GL33C.glStencilMask(255);
               GL33C.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
               GL33C.glClearStencil(0);
               GL33C.glClear(17408);
               GL33C.glDisable(2929);
               GL33C.glBindBuffer(35052, 0);
               GL33C.glBindBuffer(35051, 0);
               GL33C.glPixelStorei(3317, 1);
               GL33C.glPixelStorei(3314, 0);
               GL33C.glPixelStorei(3316, 0);
               GL33C.glPixelStorei(3315, 0);
               GL33C.glBindSampler(0, 0);

               float framebufferScale = need.clarity.modules.visual.HudScalePolicy.getFramebufferScale(screenHeight);
               float pixelScale = framebufferScale * supersampleFactor;
               float logicalWidth = screenWidth / framebufferScale;
               float logicalHeight = screenHeight / framebufferScale;
               NanoVG.nvgBeginFrame(INSTANCE.nanoVgContext, INSTANCE.framebufferWidth, INSTANCE.framebufferHeight, 1.0F);
               NanoVG.nvgSave(INSTANCE.nanoVgContext);
               NanoVG.nvgScale(INSTANCE.nanoVgContext, pixelScale, pixelScale);
               HudLayout.beginFrame(logicalWidth, logicalHeight);
               if (arrayListEnabled) {
                  ArrayList.render(INSTANCE.nanoVgContext, logicalWidth, logicalHeight);
               }

               if (hudElementsEnabled) {
                  HudElements.draw(INSTANCE.nanoVgContext, logicalWidth, logicalHeight);
               }

               NanoVG.nvgRestore(INSTANCE.nanoVgContext);
               NanoVG.nvgEndFrame(INSTANCE.nanoVgContext);
            } finally {
               glState.restore();
            }

            INSTANCE.framebufferValid = true;
            INSTANCE.animationsSettled = arrayListEnabled ? INSTANCE.checkAnimationsSettled(arrayList) : true;
            INSTANCE.lastEnabledHash = buildEnabledHash();
         }

         graphics.blit(
            net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA,
            OVERLAY_ID,
            0,
            0,
            0.0F,
            INSTANCE.framebufferHeight,
            (int)guiWidth,
            (int)guiHeight,
            INSTANCE.framebufferWidth,
            -INSTANCE.framebufferHeight,
            INSTANCE.framebufferWidth,
            INSTANCE.framebufferHeight
         );
      } catch (Throwable failure) {
         INSTANCE.disabled = true;
      }
   }

   public static void dispose() {
      BackdropBlur.dispose();
      HudElements.onContextDestroyed();
      if (INSTANCE.nanoVgContext != 0L) {
         if (INSTANCE.framebuffer != null) {
            NanoVGGL3.nvgluDeleteFramebuffer(INSTANCE.nanoVgContext, INSTANCE.framebuffer);
            INSTANCE.framebuffer = null;
         }

         ClarityFonts.free();
         ClarityImages.clear();
         NanoVGGL3.nvgDelete(INSTANCE.nanoVgContext);
         INSTANCE.nanoVgContext = 0L;
      }

      INSTANCE.framebufferValid = false;
   }

   private boolean hasStateChanged(ArrayList arrayList, float framebufferWidth, float framebufferHeight) {
      return (int)framebufferWidth != this.framebufferWidth || (int)framebufferHeight != this.framebufferHeight ? true : buildEnabledHash() != this.lastEnabledHash;
   }

   private static int buildEnabledHash() {
      List<ModuleBase> modules = ModuleRegistry.all();
      int enabledModulesHash = 0;
      int enabledModuleIndex = 0;

      for (int moduleIndex = 0; moduleIndex < modules.size(); moduleIndex++) {
         ModuleBase module = modules.get(moduleIndex);
         if (module.isEnabled() && !(module instanceof ArrayList)) {
            enabledModulesHash ^= module.getName().hashCode() * 31 + enabledModuleIndex;
            String visualSetting = VisualSettingLookup.lookupVisualSetting(module.getName());
            if (visualSetting != null) {
               enabledModulesHash ^= visualSetting.hashCode() * 17 + enabledModuleIndex * 7;
            }

            enabledModuleIndex++;
         }
      }

      return enabledModulesHash ^ ClarityConfig.valuesHash("ArrayList") * 131;
   }

   private boolean checkAnimationsSettled(ArrayList arrayList) {
      return ArrayList.areAnimationsSettled();
   }

   private void ensureContext() {
      if (this.nanoVgContext == 0L) {
         this.nanoVgContext = NanoVGGL3.nvgCreate(3);
         if (this.nanoVgContext == 0L) {
            String failureMessage = "[clarity/ArrayList] nvgCreate failed";
            IllegalStateException contextCreationFailure = new IllegalStateException(failureMessage);
            throw contextCreationFailure;
         } else {
            ClarityFonts.loadAll(this.nanoVgContext);
         }
      }
   }

   private void ensureFramebuffer(int framebufferWidth, int framebufferHeight, Minecraft minecraft) {
      if (this.framebuffer == null || this.framebufferWidth != framebufferWidth || this.framebufferHeight != framebufferHeight) {
         if (this.framebuffer != null) {
            NanoVGGL3.nvgluDeleteFramebuffer(this.nanoVgContext, this.framebuffer);
            this.framebuffer = null;
         }

         this.framebuffer = NanoVGGL3.nvgluCreateFramebuffer(this.nanoVgContext, framebufferWidth, framebufferHeight, 0);
         if (this.framebuffer == null) {
            String failureMessage = "[clarity/ArrayList] nvgluCreateFramebuffer failed at " + framebufferWidth + "×" + framebufferHeight;
            IllegalStateException framebufferCreationFailure = new IllegalStateException(failureMessage);
            throw framebufferCreationFailure;
         } else {
            this.framebufferWidth = framebufferWidth;
            this.framebufferHeight = framebufferHeight;
            this.framebufferValid = false;
            int previousFramebuffer = GL33C.glGetInteger(36006);
            NanoVGGL3.nvgluBindFramebuffer(this.nanoVgContext, this.framebuffer);
            GL33C.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
            GL33C.glClearStencil(0);
            GL33C.glClear(17408);
            GL33C.glBindFramebuffer(36160, previousFramebuffer);
            this.registerBridge(minecraft);
         }
      }
   }

   private void registerBridge(Minecraft minecraft) {
      int framebufferTextureId = this.framebuffer.texture();
      int framebufferWidth = this.framebufferWidth;
      int framebufferHeight = this.framebufferHeight;
      ArrayListRenderer.BridgeGlTexture bridgeGlTexture = new ArrayListRenderer.BridgeGlTexture(
         framebufferTextureId, framebufferWidth, framebufferHeight
      );
      this.bridgeView = RenderSystem.getDevice().createTextureView(bridgeGlTexture);
      GpuSampler sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
      GpuTextureView textureView = this.bridgeView;
      ArrayListRenderer.BridgeTexture bridgeTexture = new ArrayListRenderer.BridgeTexture(bridgeGlTexture, textureView, sampler);
      TextureManager textureManager = minecraft.getTextureManager();
      Identifier overlayId = OVERLAY_ID;
      textureManager.register(overlayId, bridgeTexture);
   }

   static {
      Hooks.act1("ArrayListRenderer.render", hookArguments -> {
         Object[] arguments = (Object[])hookArguments;
         render((GuiGraphics)arguments[0], (Float)arguments[1], (Float)arguments[2], (Float)arguments[3], (Float)arguments[4]);
      });
      ArrayListRenderer renderer = new ArrayListRenderer();
      INSTANCE = renderer;
   }

   static final class BridgeGlTexture extends GlTexture {
      BridgeGlTexture(int textureId, int width, int height) {
         super(12, "clarity-arraylist-overlay", TextureFormat.RGBA8, width, height, 1, 1, textureId);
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

   static final class GlState {
      int program;
      int vertexArrayObject;
      int arrayBuffer;
      int uniformBuffer;
      int activeTexture;
      int texture2D;
      int framebuffer;
      int pixelUnpackBuffer;
      int pixelPackBuffer;
      int samplerBinding;
      int unpackAlignment;
      int unpackRowLength;
      int unpackSkipPixels;
      int unpackSkipRows;
      int viewportX;
      int viewportY;
      int viewportWidth;
      int viewportHeight;
      boolean blendEnabled;
      boolean depthTestEnabled;
      boolean cullFaceEnabled;
      boolean stencilTestEnabled;
      boolean scissorTestEnabled;
      int blendSourceRgb;
      int blendDestinationRgb;
      int blendSourceAlpha;
      int blendDestinationAlpha;
      int blendEquationAlpha;
      int cullMode;
      int frontFace;
      int stencilWriteMask;
      int stencilFunc;
      int stencilValueMask;
      int stencilFailOperation;
      int stencilDepthFailOperation;
      int stencilDepthPassOperation;
      final byte[] colorMask = new byte[4];

      private GlState() {
      }

      static GlState capture() {
         GlState capturedState = new GlState();
         GlState state = capturedState;
         capturedState.program = GL33C.glGetInteger(35725);
         capturedState.vertexArrayObject = GL33C.glGetInteger(34229);
         capturedState.arrayBuffer = GL33C.glGetInteger(34964);
         capturedState.uniformBuffer = GL33C.glGetInteger(35368);
         capturedState.activeTexture = GL33C.glGetInteger(34016);
         capturedState.texture2D = GL33C.glGetInteger(32873);
         capturedState.framebuffer = GL33C.glGetInteger(36006);
         capturedState.pixelUnpackBuffer = GL33C.glGetInteger(35055);
         capturedState.pixelPackBuffer = GL33C.glGetInteger(35053);
         capturedState.unpackAlignment = GL33C.glGetInteger(3317);
         capturedState.unpackRowLength = GL33C.glGetInteger(3314);
         capturedState.unpackSkipPixels = GL33C.glGetInteger(3316);
         capturedState.unpackSkipRows = GL33C.glGetInteger(3315);
         GL33C.glActiveTexture(33984);
         capturedState.samplerBinding = GL33C.glGetInteger(35097);
         GL33C.glActiveTexture(capturedState.activeTexture);
         MemoryStack viewportStack = MemoryStack.stackPush();

         try {
            IntBuffer viewportBuffer = viewportStack.mallocInt(4);
            GL33C.glGetIntegerv(2978, viewportBuffer);
            state.viewportX = viewportBuffer.get(0);
            state.viewportY = viewportBuffer.get(1);
            state.viewportWidth = viewportBuffer.get(2);
            state.viewportHeight = viewportBuffer.get(3);
         } catch (Throwable viewportCaptureFailure) {
            if (viewportStack != null) {
               try {
                  viewportStack.close();
               } catch (Throwable viewportStackCloseFailure) {
                  viewportCaptureFailure.addSuppressed(viewportStackCloseFailure);
               }
            }

            throw viewportCaptureFailure;
         }

         if (viewportStack != null) {
            viewportStack.close();
         }

         capturedState.blendEnabled = GL33C.glIsEnabled(3042);
         capturedState.depthTestEnabled = GL33C.glIsEnabled(2929);
         capturedState.cullFaceEnabled = GL33C.glIsEnabled(2884);
         capturedState.stencilTestEnabled = GL33C.glIsEnabled(2960);
         capturedState.scissorTestEnabled = GL33C.glIsEnabled(3089);
         capturedState.blendSourceRgb = GL33C.glGetInteger(32969);
         capturedState.blendDestinationRgb = GL33C.glGetInteger(32968);
         capturedState.blendSourceAlpha = GL33C.glGetInteger(32971);
         capturedState.blendDestinationAlpha = GL33C.glGetInteger(32970);
         GL33C.glGetInteger(32777);
         capturedState.blendEquationAlpha = GL33C.glGetInteger(34877);
         capturedState.cullMode = GL33C.glGetInteger(2885);
         capturedState.frontFace = GL33C.glGetInteger(2886);
         capturedState.stencilWriteMask = GL33C.glGetInteger(2968);
         capturedState.stencilFunc = GL33C.glGetInteger(2962);
         GL33C.glGetInteger(2967);
         capturedState.stencilValueMask = GL33C.glGetInteger(2963);
         capturedState.stencilFailOperation = GL33C.glGetInteger(2964);
         capturedState.stencilDepthFailOperation = GL33C.glGetInteger(2965);
         capturedState.stencilDepthPassOperation = GL33C.glGetInteger(2966);
         MemoryStack colorMaskStack = MemoryStack.stackPush();

         try {
            ByteBuffer colorMaskBuffer = colorMaskStack.malloc(4);
            GL33C.glGetBooleanv(3107, colorMaskBuffer);
            colorMaskBuffer.get(state.colorMask);
         } catch (Throwable colorMaskCaptureFailure) {
            if (colorMaskStack != null) {
               try {
                  colorMaskStack.close();
               } catch (Throwable colorMaskStackCloseFailure) {
                  colorMaskCaptureFailure.addSuppressed(colorMaskStackCloseFailure);
               }
            }

            throw colorMaskCaptureFailure;
         }

         if (colorMaskStack != null) {
            colorMaskStack.close();
         }

         return capturedState;
      }

      void restore() {
         int savedFramebuffer = this.framebuffer;
         GL33C.glBindFramebuffer(36160, savedFramebuffer);
         GL33C.glViewport(this.viewportX, this.viewportY, this.viewportWidth, this.viewportHeight);
         GL33C.glUseProgram(this.program);
         GL33C.glBindVertexArray(this.vertexArrayObject);
         int savedArrayBuffer = this.arrayBuffer;
         GL33C.glBindBuffer(34962, savedArrayBuffer);
         int savedUniformBuffer = this.uniformBuffer;
         GL33C.glBindBuffer(35345, savedUniformBuffer);
         GL33C.glActiveTexture(this.activeTexture);
         int savedTexture2d = this.texture2D;
         GL33C.glBindTexture(3553, savedTexture2d);
         int savedPixelUnpackBuffer = this.pixelUnpackBuffer;
         GL33C.glBindBuffer(35052, savedPixelUnpackBuffer);
         int savedPixelPackBuffer = this.pixelPackBuffer;
         GL33C.glBindBuffer(35051, savedPixelPackBuffer);
         int savedUnpackAlignment = this.unpackAlignment;
         GL33C.glPixelStorei(3317, savedUnpackAlignment);
         int savedUnpackRowLength = this.unpackRowLength;
         GL33C.glPixelStorei(3314, savedUnpackRowLength);
         int savedUnpackSkipPixels = this.unpackSkipPixels;
         GL33C.glPixelStorei(3316, savedUnpackSkipPixels);
         int savedUnpackSkipRows = this.unpackSkipRows;
         GL33C.glPixelStorei(3315, savedUnpackSkipRows);
         int savedSampler0 = this.samplerBinding;
         GL33C.glBindSampler(0, savedSampler0);
         boolean blendEnabled = this.blendEnabled;
         toggle(3042, blendEnabled);
         boolean depthEnabled = this.depthTestEnabled;
         toggle(2929, depthEnabled);
         boolean cullEnabled = this.cullFaceEnabled;
         toggle(2884, cullEnabled);
         boolean stencilEnabled = this.stencilTestEnabled;
         toggle(2960, stencilEnabled);
         boolean scissorEnabled = this.scissorTestEnabled;
         toggle(3089, scissorEnabled);
         GL33C.glBlendFuncSeparate(this.blendSourceRgb, this.blendDestinationRgb, this.blendSourceAlpha, this.blendDestinationAlpha);
         int savedBlendEquation = this.blendEquationAlpha;
         GL33C.glBlendEquationSeparate(0, savedBlendEquation);
         GL33C.glCullFace(this.cullMode);
         GL33C.glFrontFace(this.frontFace);
         GL33C.glStencilMask(this.stencilWriteMask);
         int savedStencilValueMask = this.stencilValueMask;
         GL33C.glStencilFunc(this.stencilFunc, 0, savedStencilValueMask);
         GL33C.glStencilOp(this.stencilFailOperation, this.stencilDepthFailOperation, this.stencilDepthPassOperation);
         boolean redWriteEnabled;
         if (this.colorMask[0] != 0) {
            redWriteEnabled = true;
         } else {
            redWriteEnabled = false;
         }

         boolean greenWriteEnabled;
         if (this.colorMask[1] != 0) {
            greenWriteEnabled = true;
         } else {
            greenWriteEnabled = false;
         }

         boolean blueWriteEnabled;
         if (this.colorMask[2] != 0) {
            blueWriteEnabled = true;
         } else {
            blueWriteEnabled = false;
         }

         boolean alphaWriteEnabled;
         if (this.colorMask[3] != 0) {
            alphaWriteEnabled = true;
         } else {
            alphaWriteEnabled = false;
         }

         GL33C.glColorMask(redWriteEnabled, greenWriteEnabled, blueWriteEnabled, alphaWriteEnabled);
      }

      private static void toggle(int capability, boolean enabled) {
         if (enabled) {
            GL33C.glEnable(capability);
         } else {
            GL33C.glDisable(capability);
         }
      }
   }
}
