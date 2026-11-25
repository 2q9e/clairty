package need.clarity.api;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.phys.Vec3;

public final class Modules {
   private Modules() {
   }

   public static boolean noSwingActive() {
      return Hooks.bool("NoSwing.isActive", false);
   }

   public static boolean noHurtCamActive() {
      return Hooks.bool("NoHurtCam.isActive", false);
   }

   public static boolean antiPushShouldCancel() {
      return Hooks.bool("AntiPush.shouldCancel", false);
   }

   public static boolean crystalOptimizerActive() {
      return Hooks.bool("CrystalOptimizer.isActive", false);
   }

   public static boolean aspectActive() {
      return Hooks.bool("Aspect.isActive", false);
   }

   public static float aspectFactor() {
      return (float)Hooks.dbl("Aspect.factor", 1.0);
   }

   public static float reachBlock() {
      return (float)Hooks.dbl("Reach.block", 0.0);
   }

   public static float reachEntity() {
      return (float)Hooks.dbl("Reach.entity", 0.0);
   }

   public static boolean antiHungerSpoof() {
      return Hooks.bool("AntiHunger.spoof", false);
   }

   public static boolean antiPowderEnabled() {
      return Hooks.bool("AntiPowderSnow.enabled", false);
   }

   public static boolean zoomActive() {
      return Hooks.bool("Zoom.isActive", false);
   }

   public static void zoomScroll(double scrollAmount) {
      Hooks.run1("Zoom.scroll", scrollAmount);
   }

   public static boolean flyActive() {
      return Hooks.bool("Fly.isActive", false);
   }

   public static boolean flyJumpDown(Minecraft minecraftClient) {
      return Hooks.bool1("Fly.isJumpDown", minecraftClient, false);
   }

   public static boolean flyDescendDown(Minecraft minecraftClient) {
      return Hooks.bool1("Fly.isDescendDown", minecraftClient, false);
   }

   public static boolean flyHasPending() {
      return Hooks.bool("Fly.hasPending", false);
   }

   public static String flyMode() {
      Object modeValue = Hooks.obj("Fly.mode");
      String modeName;
      if (modeValue == null) {
         modeName = "";
      } else {
         modeName = modeValue.toString();
      }

      return modeName;
   }

   public static double flyPendingX() {
      return Hooks.dbl("Fly.pendingVelX", 0.0);
   }

   public static double flyPendingY() {
      return Hooks.dbl("Fly.pendingVelY", 0.0);
   }

   public static double flyPendingZ() {
      return Hooks.dbl("Fly.pendingVelZ", 0.0);
   }

   public static void flyClearPending() {
      Hooks.run("Fly.clearPending");
   }

   public static boolean piercingEnabled() {
      return Hooks.bool("Piercing.enabled", false);
   }

   public static void piercingHandleInput(Minecraft minecraftClient) {
      Hooks.run1("Piercing.handleInput", minecraftClient);
   }

   public static boolean viewModelActive() {
      return Hooks.bool("ViewModel.isActive", false);
   }

   public static float viewModelPosX(InteractionHand hand) {
      return (float)Hooks.dbl1("ViewModel.posX", hand, 0.0);
   }

   public static float viewModelPosY(InteractionHand hand) {
      return (float)Hooks.dbl1("ViewModel.posY", hand, 0.0);
   }

   public static float viewModelPosZ(InteractionHand hand) {
      return (float)Hooks.dbl1("ViewModel.posZ", hand, 0.0);
   }

   public static float viewModelRotX(InteractionHand hand) {
      return (float)Hooks.dbl1("ViewModel.rotX", hand, 0.0);
   }

   public static float viewModelRotY(InteractionHand hand) {
      return (float)Hooks.dbl1("ViewModel.rotY", hand, 0.0);
   }

   public static float viewModelRotZ(InteractionHand hand) {
      return (float)Hooks.dbl1("ViewModel.rotZ", hand, 0.0);
   }

   public static float viewModelScale(InteractionHand hand) {
      return (float)Hooks.dbl1("ViewModel.scale", hand, 1.0);
   }

   public static boolean animationsOverrideSwing() {
      return Hooks.bool("Animations.overrideSwing", false);
   }

   public static int animationsSwingSpeed() {
      return (int)Hooks.dbl("Animations.swingSpeed", 6.0);
   }

   public static boolean nametagsActive() {
      return Hooks.bool("Nametags.active", false);
   }

   public static boolean nametagsHideVanilla() {
      return Hooks.bool("Nametags.hideVanilla", false);
   }

   public static boolean healthTagsEnabled() {
      return Hooks.bool("HealthTags.enabled", false);
   }

   public static int healthTagsDisplayHp(Object target) {
      return (int)Hooks.dbl1("HealthTags.displayHp", target, 0.0);
   }

   public static int healthTagsColor(float health, float maxHealth) {
      Object colorValue = Hooks.obj2("HealthTags.color", health, maxHealth);
      int colorRgb;
      if (colorValue instanceof Number) {
         colorRgb = ((Number)colorValue).intValue();
      } else {
         colorRgb = 16777215;
      }

      return colorRgb;
   }

   public static boolean skinChangerEnabled() {
      return Hooks.bool("SkinChanger.enabled", false);
   }

   public static PlayerSkin skinChangerOverride(PlayerSkin currentSkin) {
      Object override = Hooks.obj1("SkinChanger.override", currentSkin);
      return override instanceof PlayerSkin ? (PlayerSkin)override : null;
   }

   public static String skinChangerCopyName() {
      Object copyNameValue = Hooks.obj("SkinChanger.copyName");
      String copyName;
      if (copyNameValue == null) {
         copyName = "";
      } else {
         copyName = copyNameValue.toString();
      }

      return copyName;
   }

   public static String skinChangerSkinId() {
      Object skinIdValue = Hooks.obj("SkinChanger.skinId");
      String skinId;
      if (skinIdValue == null) {
         skinId = "default";
      } else {
         skinId = skinIdValue.toString();
      }

      return skinId;
   }

   public static Object skinChangerTexture() {
      return Hooks.obj("SkinChanger.texture");
   }

   public static boolean capesEnabled() {
      return Hooks.bool("Capes.enabled", false);
   }

   public static Object capesTexture() {
      return Hooks.obj("Capes.texture");
   }

   public static boolean noRenderHideExplosionAt(double explosionX, double explosionY, double explosionZ) {
      double[] explosionPosition = new double[]{explosionX, explosionY, explosionZ};
      return Hooks.bool1("NoRender.hideExplosionAt", explosionPosition, false);
   }

   public static boolean crystalViewActive() {
      return Hooks.bool("CrystalView.active", false);
   }

   public static boolean crystalViewShouldMute(Object crystal) {
      return Hooks.bool1("CrystalView.shouldMute", crystal, false);
   }

   public static boolean chestStealerTryCapture() {
      return Hooks.bool("ChestStealer.tryCapture", false);
   }

   public static boolean clientSpooferEnabled() {
      return Hooks.bool("ClientSpoofer.enabled", false);
   }

   public static String clientSpooferBrand() {
      Object brandValue = Hooks.obj("ClientSpoofer.brand");
      String brand;
      if (brandValue == null) {
         brand = "";
      } else {
         brand = brandValue.toString();
      }

      return brand;
   }

   public static boolean ghostHandEnabled() {
      return Hooks.bool("GhostHand.enabled", false);
   }

   public static void ghostHandPick(Minecraft minecraftClient) {
      Hooks.run1("GhostHand.pick", minecraftClient);
   }

   public static boolean noRenderNausea() {
      return Hooks.bool("NoRender.nausea", false);
   }

   public static boolean noRenderPortal() {
      return Hooks.bool("NoRender.portal", false);
   }

   public static boolean noRenderSpyglass() {
      return Hooks.bool("NoRender.spyglass", false);
   }

   public static boolean noRenderScoreboard() {
      return Hooks.bool("NoRender.scoreboard", false);
   }

   public static boolean noRenderVignette() {
      return Hooks.bool("NoRender.vignette", false);
   }

   public static boolean noRenderFire() {
      return Hooks.bool("NoRender.fire", false);
   }

   public static boolean noRenderTotem() {
      return Hooks.bool("NoRender.totem", false);
   }

   public static boolean noRenderExplosion() {
      return Hooks.bool("NoRender.explosion", false);
   }

   public static boolean serverRotationsApply() {
      return Hooks.bool("ServerRotations.shouldApply", false);
   }

   public static float serverRotationsPitchLerp(float partialTick) {
      return (float)Hooks.dbl1("ServerRotations.pitchLerp", partialTick, 0.0);
   }

   public static void serverRotationsCaptureLast(float pitch) {
      Hooks.run1("ServerRotations.captureLast", pitch);
   }

   public static void serverRotationsCaptureCurrent(float pitch) {
      Hooks.run1("ServerRotations.captureCurrent", pitch);
   }

   public static boolean rotationGcdEnabled() {
      return Hooks.bool("RotationGcd.enabled", false);
   }

   public static float rotationGcdSnapYaw(float yaw, float rotationStep) {
      return (float)Hooks.dbl2("RotationGcd.snapYaw", yaw, rotationStep, rotationStep);
   }

   public static float rotationGcdSnapPitch(float pitch, float rotationStep) {
      return (float)Hooks.dbl2("RotationGcd.snapPitch", pitch, rotationStep, rotationStep);
   }

   public static boolean themeTexturesShouldRecolor(String resourcePath) {
      return Hooks.bool1("ThemeTextures.shouldRecolor", resourcePath, false);
   }

   public static void themeTexturesRecolor(Object texture) {
      Hooks.run1("ThemeTextures.recolor", texture);
   }

   public static boolean cameraTweaksActive() {
      return Hooks.bool("CameraTweaks.isActive", false);
   }

   public static boolean cameraTweaksCustomEnabled() {
      return Hooks.bool("CameraTweaks.customDistanceEnabled", false);
   }

   public static float cameraTweaksCustomDistance() {
      return (float)Hooks.dbl("CameraTweaks.customDistance", 4.0);
   }

   public static boolean cameraTweaksNoClip() {
      return Hooks.bool("CameraTweaks.noCameraClip", false);
   }

   public static boolean ambienceOverrideTime() {
      return Hooks.bool("Ambience.overrideTime", false);
   }

   public static long ambienceDayTime() {
      return (long)Hooks.dbl("Ambience.dayTime", 0.0);
   }

   public static boolean ambienceOverrideWeather() {
      return Hooks.bool("Ambience.overrideWeather", false);
   }

   public static String ambienceWeatherMode() {
      Object weatherModeValue = Hooks.obj("Ambience.weatherMode");
      String weatherMode;
      if (weatherModeValue == null) {
         weatherMode = "";
      } else {
         weatherMode = weatherModeValue.toString();
      }

      return weatherMode;
   }

   public static boolean ambienceOverrideFogColour() {
      return Hooks.bool("Ambience.overrideFogColour", false);
   }

   public static float[] ambienceFogColour() {
      Object colour = Hooks.obj("Ambience.fogColour");
      if (colour instanceof float[]) {
         return (float[])colour;
      }

      return new float[]{0.0F, 0.0F, 0.0F};
   }

   public static boolean ambienceOverrideFogDistance() {
      return Hooks.bool("Ambience.overrideFogDistance", false);
   }

   public static float ambienceFogDistanceChunks() {
      return (float)Hooks.dbl("Ambience.fogDistanceChunks", 0.0);
   }

   public static boolean ambienceOverrideLightmap() {
      return Hooks.bool("Ambience.overrideLightmap", false);
   }

   public static float[] ambienceLightmapColour() {
      Object colour = Hooks.obj("Ambience.lightmapColour");
      if (colour instanceof float[]) {
         return (float[])colour;
      }

      return new float[]{1.0F, 1.0F, 1.0F};
   }

   public static boolean ambienceOverrideSkyColour() {
      return Hooks.bool("Ambience.overrideSkyColour", false);
   }

   public static float[] ambienceSkyColour() {
      Object colour = Hooks.obj("Ambience.skyColour");
      if (colour instanceof float[]) {
         return (float[])colour;
      }

      return new float[]{0.0F, 0.0F, 0.0F};
   }

   public static boolean ambienceSkyGradient() {
      return Hooks.bool("Ambience.skyGradient", false);
   }

   public static float[] ambienceSkyGradientColour2() {
      Object colour = Hooks.obj("Ambience.skyGradientColour2");
      if (colour instanceof float[]) {
         return (float[])colour;
      }

      return new float[]{0.0F, 0.0F, 0.0F};
   }

   public static boolean handShadersActive() {
      return Hooks.bool("HandShaders.enabled", false);
   }

   public static String handShadersShader() {
      Object shaderValue = Hooks.obj("HandShaders.shader");
      String shaderName;
      if (shaderValue == null) {
         shaderName = "";
      } else {
         shaderName = shaderValue.toString();
      }

      return shaderName;
   }

   public static boolean handShadersGlowApplyToArm() {
      return Hooks.bool("HandShaders.glowArm", false);
   }

   public static boolean handShadersGlowApplyToItems() {
      return Hooks.bool("HandShaders.glowItems", false);
   }

   public static int handShadersGlowColor() {
      return (int)Hooks.dbl("HandShaders.glowColor", 1.6777215E7);
   }

   public static float handShadersGlowOpacity() {
      return (float)Hooks.dbl("HandShaders.glowOpacity", 1.0);
   }

   public static boolean handShadersGlowTextured() {
      return Hooks.bool("HandShaders.glowTextured", false);
   }

   public static boolean handShadersGlowFullbright() {
      return Hooks.bool("HandShaders.glowFullbright", false);
   }

   public static boolean handShadersGlowOutline() {
      return Hooks.bool("HandShaders.glowOutline", false);
   }

   public static int handShadersGlowOutlineColor() {
      return (int)Hooks.dbl("HandShaders.glowOutlineColor", 1.6777215E7);
   }

   public static float handShadersGlowOutlineWidth() {
      return (float)Hooks.dbl("HandShaders.glowOutlineWidth", 1.0);
   }

   public static boolean handShadersGlowBloom() {
      return Hooks.bool("HandShaders.glowBloom", true);
   }

   public static float handShadersGlowSpread() {
      return (float)Hooks.dbl("HandShaders.glowSpread", 0.0);
   }

   public static boolean handShadersGlowAntialiasing() {
      return Hooks.bool("HandShaders.glowAA", false);
   }

   public static boolean handShadersInvertHideHand() {
      return Hooks.bool("HandShaders.invertHideHand", false);
   }

   public static void handShadersRender() {
      Hooks.run("HandShaders.render");
   }

   public static boolean nameProtectEnabled() {
      return Hooks.bool("NameProtect.enabled", false);
   }

   public static Component nameProtectReplaceInTree(Component component) {
      Object replacement = Hooks.obj1("NameProtect.replaceInTree", component);
      return replacement instanceof Component ? (Component)replacement : component;
   }

   public static String nameProtectMaybeReplace(String originalName) {
      Object replacementValue = Hooks.obj1("NameProtect.maybeReplace", originalName);
      String resolvedName;
      if (replacementValue == null) {
         resolvedName = originalName;
      } else {
         resolvedName = replacementValue.toString();
      }

      return resolvedName;
   }

   public static String nameProtectSpoofName() {
      Object spoofNameValue = Hooks.obj("NameProtect.spoofName");
      String spoofName;
      if (spoofNameValue == null) {
         spoofName = "";
      } else {
         spoofName = spoofNameValue.toString();
      }

      return spoofName;
   }

   public static float handShadersChromaSpeed() {
      return (float)Hooks.dbl("HandShaders.chromaSpeed", 0.3);
   }

   public static float handShadersChromaSaturation() {
      return (float)Hooks.dbl("HandShaders.chromaSat", 1.0);
   }

   public static float handShadersChromaBrightness() {
      return (float)Hooks.dbl("HandShaders.chromaBright", 1.0);
   }

   public static float handShadersInvertIntensity() {
      return (float)Hooks.dbl("HandShaders.invertIntensity", 1.0);
   }

   public static boolean handShadersInvertHue() {
      return Hooks.bool("HandShaders.invertHue", false);
   }

   public static boolean handShadersInvertSaturation() {
      return Hooks.bool("HandShaders.invertSat", false);
   }

   public static boolean handShadersInvertBrightness() {
      return Hooks.bool("HandShaders.invertBright", false);
   }

   public static float handShadersInvertEdgeGlow() {
      return (float)Hooks.dbl("HandShaders.invertEdgeGlow", 0.5);
   }

   public static int handShadersInvertGlowColor() {
      return (int)Hooks.dbl("HandShaders.invertGlowColor", -1.6776961E7);
   }

   public static int handShadersOutlineColor() {
      return (int)Hooks.dbl("HandShaders.outlineColor", -1.0);
   }

   public static float handShadersOutlineThickness() {
      return (float)Hooks.dbl("HandShaders.outlineThickness", 1.5);
   }

   public static boolean handShadersTintEnabled() {
      return Hooks.bool("HandShaders.tintEnabled", false);
   }

   public static int handShadersTintColor() {
      return (int)Hooks.dbl("HandShaders.tintColor", -65536.0);
   }

   public static float handShadersTintAmount() {
      return (float)Hooks.dbl("HandShaders.tintAmount", 0.4);
   }

   public static String playerEspMode() {
      Object modeValue = Hooks.obj("PlayerESP.mode");
      String modeName;
      if (modeValue == null) {
         modeName = "Outline";
      } else {
         modeName = modeValue.toString();
      }

      return modeName;
   }

   public static String playerEspBoxStyle() {
      Object styleValue = Hooks.obj("PlayerESP.boxStyle");
      String boxStyle;
      if (styleValue == null) {
         boxStyle = "Full";
      } else {
         boxStyle = styleValue.toString();
      }

      return boxStyle;
   }

   public static boolean playerEspOutlineEnabled() {
      return Hooks.bool("PlayerESP.outlineEnabled", true);
   }

   public static float playerEspOutlineThickness() {
      return (float)Hooks.dbl("PlayerESP.outlineThickness", 2.0);
   }

   public static boolean playerEspFillEnabled() {
      return Hooks.bool("PlayerESP.fillEnabled", false);
   }

   public static int playerEspFillColor() {
      return (int)Hooks.dbl("PlayerESP.fillColor", -1.6733441E7);
   }

   public static float playerEspFillOpacity() {
      return (float)Hooks.dbl("PlayerESP.fillOpacity", 0.25);
   }

   public static boolean playerEspThroughWalls() {
      return Hooks.bool("PlayerESP.throughWalls", true);
   }

   public static float renderAnimationsFactor() {
      return (float)Hooks.dbl("RenderAnimations.factor", 1.0);
   }

   public static boolean hudLayoutIsEditing() {
      return Hooks.bool("HudLayout.isEditing", false);
   }

   public static void hudLayoutEnter() {
      Hooks.run("HudLayout.enter");
   }

   public static void hudLayoutExit() {
      Hooks.run("HudLayout.exit");
   }

   public static void hudLayoutExitNoGrab() {
      Hooks.run("HudLayout.exitNoGrab");
   }

   public static void hudLayoutOnMouseButton(int buttonCode, int action) {
      int[] mouseInputData = new int[]{buttonCode, action};
      Hooks.run1("HudLayout.onMouseButton", mouseInputData);
   }

   public static boolean animationsEnabled() {
      return Hooks.bool("Animations.enabled", false);
   }

   public static String animationsMode() {
      Object modeValue = Hooks.obj("Animations.mode");
      String modeName;
      if (modeValue == null) {
         modeName = "Mode 1";
      } else {
         modeName = modeValue.toString();
      }

      return modeName;
   }

   public static int animationsStrength() {
      return (int)Hooks.dbl("Animations.strength", 50.0);
   }

   public static Object aimAssistCurrentTarget() {
      return Hooks.obj("AimAssist.currentTarget");
   }

   public static float[] smoothCameraSmooth(float yaw, float pitch) {
      Object smooth = Hooks.obj2("SmoothCamera.smooth", yaw, pitch);
      return smooth instanceof float[] ? (float[])smooth : null;
   }

   public static Vec3 smoothCameraPosition(Object currentPosition, Object cameraEntity, float partialTick) {
      Object[] hookArguments = new Object[]{currentPosition, cameraEntity, null};
      Float partialTickValue = partialTick;
      hookArguments[2] = partialTickValue;
      Object position = Hooks.obj1("SmoothCamera.position", hookArguments);
      return position instanceof Vec3 ? (Vec3)position : null;
   }
}
