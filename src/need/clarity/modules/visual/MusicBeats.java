package need.clarity.modules.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Arrays;
import java.util.function.Consumer;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.audio.BeatAnalyzer;
import need.clarity.modules.ModuleBase;
import need.clarity.render.Shader;
import need.clarity.render.worldfx.WorldFx;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

public class MusicBeats extends ModuleBase {
   private final WorldRenderEvent$Listener worldRenderListener = this::renderBeatBars;
   private final float[] frequencyBands = new float[32];
   private final float[] bandPeaks = new float[32];
   private final float[] beatAges = new float[4];
   private double animationTimeSeconds;
   private long previousRenderNanos;
   private boolean fallbackAudioWasUsed;

   public MusicBeats() {
      super("Music Beats", "Visual");
      if (this.isEnabled()) {
         WorldRenderEvent.register(this.worldRenderListener);
      }
   }

   @Override
   public void onEnable() {
      WorldRenderEvent.register(this.worldRenderListener);
      this.fallbackAudioWasUsed = false;
   }

   @Override
   public void onDisable() {
      WorldRenderEvent.unregister(this.worldRenderListener);
      BeatAnalyzer.stop();
   }

   @Override
   public void onTick() {
      if (this.isEnabled()) {
         BeatAnalyzer.setSensitivity(this.getSetting("Sensitivity", 1.0F));
         BeatAnalyzer.start(this.getSetting("Audio Device", ""));
      }
   }

   private void renderBeatBars(PoseStack poseStack, float partialTick) {
      if (!this.isEnabled()) {
         return;
      }

      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft == null || minecraft.player == null) {
         return;
      }

      boolean firstPerson = minecraft.options.getCameraType().isFirstPerson() && !Freecam.isActive();
      if (firstPerson && this.getSetting("Hide In First Person", false)) {
         return;
      }

      long currentTimeNanos = System.nanoTime();
      double deltaSeconds = this.previousRenderNanos == 0L
         ? 0.0
         : Math.min(0.1, (currentTimeNanos - this.previousRenderNanos) / 1.0E9);
      this.previousRenderNanos = currentTimeNanos;
      this.animationTimeSeconds = (this.animationTimeSeconds + deltaSeconds) % 3600.0;

      float bassLevel;
      if (BeatAnalyzer.hasAudio()) {
         BeatAnalyzer.copyBands(this.frequencyBands, this.bandPeaks);
         BeatAnalyzer.beatAges(this.beatAges, currentTimeNanos);
         bassLevel = BeatAnalyzer.bass();
      } else {
         for (int band = 0; band < this.frequencyBands.length; band++) {
            this.frequencyBands[band] = 0.08F + 0.06F * (float)Math.sin(this.animationTimeSeconds * 2.0 + band * 0.5);
            this.bandPeaks[band] = this.frequencyBands[band];
         }
         Arrays.fill(this.beatAges, -1.0F);
         bassLevel = 0.1F;
         if (!this.fallbackAudioWasUsed) {
            this.fallbackAudioWasUsed = true;
         }
      }

      LocalPlayer player = minecraft.player;
      Vec3 cameraPosition = ClarityRenderUtils.getCameraPos();
      double playerX = player.xOld + (player.getX() - player.xOld) * partialTick;
      double playerY = player.yOld + (player.getY() - player.yOld) * partialTick;
      double playerZ = player.zOld + (player.getZ() - player.zOld) * partialTick;
      float centerX = (float)(playerX - cameraPosition.x);
      float centerY = (float)(playerY - cameraPosition.y);
      float centerZ = (float)(playerZ - cameraPosition.z);
      int configuredBarCount = this.getSetting("Bars", 64);
      int barCount = Math.max(16, Math.min(128, configuredBarCount)) & -2;
      float radius = this.getSetting("Radius", 1.1F);
      float barHeight = this.getSetting("Bar Height", 1.0F);
      float spin = this.getSetting("Spin", 0.15F);
      int primaryColor = ThemeColors.resolveRgb(this.getSetting("Color", "#4AD6FF"), 4904703, false) & 0xFFFFFF;
      int secondaryColor = ThemeColors.resolveRgb(this.getSetting("Second Color", "#B45CFF"), 11820287, true) & 0xFFFFFF;
      boolean rainbowColors = "Rainbow".equals(this.getSetting("Color Mode", "Gradient"));
      boolean groundRing = this.getSetting("Ground Ring", true);
      float opacity = Math.max(0.05F, Math.min(1.0F, this.getSetting("Opacity", 1.0F)));
      float animationTime = (float)this.animationTimeSeconds;
      int instanceCount = barCount + 1;
      boolean throughWalls = this.getSetting("Through Walls", false);

      Consumer<Shader> uniforms = shader -> {
         shader.setUniform3f("uCenter", centerX, centerY, centerZ);
         shader.setUniform1f("uRadius", radius);
         shader.setUniform1f("uBarH", barHeight);
         shader.setUniform1f("uTime", animationTime);
         shader.setUniform1f("uSpin", spin);
         shader.setUniform1i("uN", barCount);
         shader.setUniform1fv("uBands", this.frequencyBands);
         shader.setUniform1fv("uPeaks", this.bandPeaks);
         shader.setUniform1fv("uBeatAges", this.beatAges);
         shader.setUniform1f("uBass", bassLevel);
         shader.setUniform3f(
            "uColor1",
            (primaryColor >> 16 & 0xFF) / 255.0F,
            (primaryColor >> 8 & 0xFF) / 255.0F,
            (primaryColor & 0xFF) / 255.0F
         );
         shader.setUniform3f(
            "uColor2",
            (secondaryColor >> 16 & 0xFF) / 255.0F,
            (secondaryColor >> 8 & 0xFF) / 255.0F,
            (secondaryColor & 0xFF) / 255.0F
         );
         shader.setUniform1i("uRainbow", rainbowColors ? 1 : 0);
         shader.setUniform1i("uGround", groundRing ? 1 : 0);
         shader.setUniform1f("uOpacity", opacity);
      };
      WorldFx.drawInstanced("beats", instanceCount, throughWalls, 0, uniforms);
   }
}
