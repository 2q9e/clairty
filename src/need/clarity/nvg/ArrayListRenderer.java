package need.clarity.nvg;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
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
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import org.lwjgl.nanovg.NVGLUFramebuffer;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.nanovg.NanoVGGL3;
import org.lwjgl.opengl.GL33C;

public final class ArrayListRenderer {
   private static final ArrayListRenderer INSTANCE;
   private static final Identifier OVERLAY_ID = Identifier.fromNamespaceAndPath("clarity", "arraylist-overlay");
   private long vg;
   private boolean disabled;
   private NVGLUFramebuffer fb;
   private int fbW;
   private int fbH;
   private GpuTextureView bridgeView;
   private boolean fbValid;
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
         INSTANCE.fbValid = false;
         return;
      }

      try {
         INSTANCE.ensureContext();
         int supersampleFactor = need.clarity.modules.visual.HudScalePolicy.getSupersampleFactor();
         int framebufferWidth = Math.max(1, (int)(screenWidth * supersampleFactor));
         int framebufferHeight = Math.max(1, (int)(screenHeight * supersampleFactor));
         INSTANCE.ensureFramebuffer(framebufferWidth, framebufferHeight, minecraft);
         int backdropStrength = HudElements.backdropStrength();

         boolean redraw = !INSTANCE.fbValid
            || !INSTANCE.animationsSettled
            || hudElementsEnabled
            || backdropStrength > 0
            || INSTANCE.hasStateChanged(arrayList, framebufferWidth, framebufferHeight);
         if (redraw) {
            ArrayListRenderer$GlState glState = ArrayListRenderer$GlState.capture();
            try {
               if (backdropStrength > 0) {
                  com.mojang.blaze3d.pipeline.RenderTarget mainTarget = minecraft.getMainRenderTarget();
                  BackdropBlur.capture(
                     RawFramebufferUtil.getColorTextureId(mainTarget), mainTarget.width, mainTarget.height, backdropStrength
                  );
               } else {
                  BackdropBlur.invalidate();
               }

               NanoVGGL3.nvgluBindFramebuffer(INSTANCE.vg, INSTANCE.fb);
               GL33C.glViewport(0, 0, INSTANCE.fbW, INSTANCE.fbH);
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
               NanoVG.nvgBeginFrame(INSTANCE.vg, INSTANCE.fbW, INSTANCE.fbH, 1.0F);
               NanoVG.nvgSave(INSTANCE.vg);
               NanoVG.nvgScale(INSTANCE.vg, pixelScale, pixelScale);
               HudLayout.beginFrame(logicalWidth, logicalHeight);
               if (arrayListEnabled) {
                  ArrayList.render(INSTANCE.vg, logicalWidth, logicalHeight);
               }

               if (hudElementsEnabled) {
                  HudElements.draw(INSTANCE.vg, logicalWidth, logicalHeight);
               }

               NanoVG.nvgRestore(INSTANCE.vg);
               NanoVG.nvgEndFrame(INSTANCE.vg);
            } finally {
               glState.restore();
            }

            INSTANCE.fbValid = true;
            INSTANCE.animationsSettled = arrayListEnabled ? INSTANCE.checkAnimationsSettled(arrayList) : true;
            INSTANCE.lastEnabledHash = buildEnabledHash();
         }

         graphics.blit(
            net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA,
            OVERLAY_ID,
            0,
            0,
            0.0F,
            INSTANCE.fbH,
            (int)guiWidth,
            (int)guiHeight,
            INSTANCE.fbW,
            -INSTANCE.fbH,
            INSTANCE.fbW,
            INSTANCE.fbH
         );
      } catch (Throwable failure) {
         INSTANCE.disabled = true;
      }
   }

   public static void dispose() {
      BackdropBlur.dispose();
      HudElements.onContextDestroyed();
      if (INSTANCE.vg != 0L) {
         if (INSTANCE.fb != null) {
            NanoVGGL3.nvgluDeleteFramebuffer(INSTANCE.vg, INSTANCE.fb);
            INSTANCE.fb = null;
         }

         ClarityFonts.free();
         ClarityImages.clear();
         NanoVGGL3.nvgDelete(INSTANCE.vg);
         INSTANCE.vg = 0L;
      }

      INSTANCE.fbValid = false;
   }

   private boolean hasStateChanged(ArrayList arrayList, float framebufferWidth, float framebufferHeight) {
      return (int)framebufferWidth != this.fbW || (int)framebufferHeight != this.fbH ? true : buildEnabledHash() != this.lastEnabledHash;
   }

   private static int buildEnabledHash() {
      List modules = ModuleRegistry.all();
      int enabledModulesHash = 0;
      int enabledModuleIndex = 0;

      for (int moduleIndex = 0; moduleIndex < modules.size(); moduleIndex++) {
         ModuleBase module = (ModuleBase)modules.get(moduleIndex);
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
      if (this.vg == 0L) {
         this.vg = NanoVGGL3.nvgCreate(3);
         if (this.vg == 0L) {
            String failureMessage = "[clarity/ArrayList] nvgCreate failed";
            IllegalStateException contextCreationFailure = new IllegalStateException(failureMessage);
            throw contextCreationFailure;
         } else {
            ClarityFonts.loadAll(this.vg);
         }
      }
   }

   private void ensureFramebuffer(int framebufferWidth, int framebufferHeight, Minecraft minecraft) {
      if (this.fb == null || this.fbW != framebufferWidth || this.fbH != framebufferHeight) {
         if (this.fb != null) {
            NanoVGGL3.nvgluDeleteFramebuffer(this.vg, this.fb);
            this.fb = null;
         }

         this.fb = NanoVGGL3.nvgluCreateFramebuffer(this.vg, framebufferWidth, framebufferHeight, 0);
         if (this.fb == null) {
            String failureMessage = "[clarity/ArrayList] nvgluCreateFramebuffer failed at " + framebufferWidth + "×" + framebufferHeight;
            IllegalStateException framebufferCreationFailure = new IllegalStateException(failureMessage);
            throw framebufferCreationFailure;
         } else {
            this.fbW = framebufferWidth;
            this.fbH = framebufferHeight;
            this.fbValid = false;
            int previousFramebuffer = GL33C.glGetInteger(36006);
            NanoVGGL3.nvgluBindFramebuffer(this.vg, this.fb);
            GL33C.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
            GL33C.glClearStencil(0);
            GL33C.glClear(17408);
            GL33C.glBindFramebuffer(36160, previousFramebuffer);
            this.registerBridge(minecraft);
         }
      }
   }

   private void registerBridge(Minecraft minecraft) {
      int framebufferTextureId = this.fb.texture();
      int framebufferWidth = this.fbW;
      int framebufferHeight = this.fbH;
      ArrayListRenderer$BridgeGlTexture bridgeGlTexture = new ArrayListRenderer$BridgeGlTexture(
         framebufferTextureId, framebufferWidth, framebufferHeight
      );
      this.bridgeView = RenderSystem.getDevice().createTextureView(bridgeGlTexture);
      GpuSampler sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
      GpuTextureView textureView = this.bridgeView;
      ArrayListRenderer$BridgeTexture bridgeTexture = new ArrayListRenderer$BridgeTexture(bridgeGlTexture, textureView, sampler);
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

   private static int wuxjkwucvgtqxpfe(int leftOperand, int rightOperand) {
      return rightOperand ^ leftOperand;
   }
}
