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
   private final WorldRenderEvent$Listener a = this::a;
   private final float[] b = new float[32];
   private final float[] c = new float[32];
   private final float[] d = new float[4];
   private double e = 0.0;
   private long f = 0L;
   private boolean g = false;

   public MusicBeats() {
      super("Music Beats", "Visual");
      if (this.isEnabled()) {
         WorldRenderEvent.register(this.a);
      }
   }

   @Override
   public void onEnable() {
      WorldRenderEvent.register(this.a);
      this.g = false;
   }

   @Override
   public void onDisable() {
      WorldRenderEvent.unregister(this.a);
      BeatAnalyzer.stop();
   }

   @Override
   public void onTick() {
      if (this.isEnabled()) {
         BeatAnalyzer.setSensitivity(this.getSetting("Sensitivity", 1.0F));
         BeatAnalyzer.start(this.getSetting("Audio Device", ""));
      }
   }

   private void a(PoseStack var1, float var2) {
      if (this.isEnabled()) {
         Minecraft var23 = Minecraft.getInstance();
         if (var23 != null && var23.player != null) {
            boolean var62;
            if (var23.options.getCameraType().isFirstPerson() && !Freecam.a()) {
               var62 = true;
            } else {
               var62 = false;
            }

            if (!var62 || !this.getSetting("Hide In First Person", false)) {
               long var25 = System.nanoTime();
               double var74;
               if (this.f == 0L) {
                  var74 = 0.0;
               } else {
                  var74 = Math.min(0.1, (var25 - this.f) / 1.0E9);
               }

               this.f = var25;
               double var171 = this.e;
               double var175 = (var171 + var74) % 3600.0;
               this.e = var175;
               float var29;
               if (BeatAnalyzer.hasAudio()) {
                  BeatAnalyzer.copyBands(this.b, this.c);
                  BeatAnalyzer.beatAges(this.d, var25);
                  var29 = BeatAnalyzer.bass();
               } else {
                  for (byte var338 = 0; var338 < this.b.length; var338 += 1) {
                     this.b[var338] = 0.08F + 0.06F * (float)Math.sin(this.e * 2.0 + var338 * 0.5);
                     this.c[var338] = this.b[var338];
                  }

                  Arrays.fill(this.d, -1.0F);
                  var29 = 0.1F;
                  if (!this.g) {
                     this.g = true;
                  }
               }

               LocalPlayer var30 = var23.player;
               Vec3 var31 = ClarityRenderUtils.getCameraPos();
               double var10000 = var30.xOld + (var30.getX() - var30.xOld) * var2;
               double var34 = var30.yOld + (var30.getY() - var30.yOld) * var2;
               double var36 = var30.zOld + (var30.getZ() - var30.zOld) * var2;
               float var339 = (float)(var10000 - var31.x);
               float var39 = (float)(var34 - var31.y);
               float var40 = (float)(var36 - var31.z);
               int var243 = this.getSetting("Bars", 64);
               int var182 = Math.min(128, var243);
               int var41 = Math.max(16, var182) & -2;
               float var42 = this.getSetting("Radius", 1.1F);
               float var43 = this.getSetting("Bar Height", 1.0F);
               float var44 = this.getSetting("Spin", 0.15F);
               int var45 = ThemeColors.resolveRgb(this.getSetting("Color", "#4AD6FF"), 4904703, false) & 16777215;
               int var46 = ThemeColors.resolveRgb(this.getSetting("Second Color", "#B45CFF"), 11820287, true) & 16777215;
               boolean var47 = "Rainbow".equals(this.getSetting("Color Mode", "Gradient"));
               boolean var48 = this.getSetting("Ground Ring", true);
               float var49 = Math.max(0.05F, Math.min(1.0F, this.getSetting("Opacity", 1.0F)));
               float var50 = (float)this.e;
               float var51 = var29;
               String var153 = "beats";
               int var199 = var41 + 1;
               boolean var265 = this.getSetting("Through Walls", false);
               float var9 = var339;
               Consumer<Shader> var313 = var15 -> {
                  var15.setUniform3f("uCenter", var9, var39, var40);
                  var15.setUniform1f("uRadius", var42);
                  var15.setUniform1f("uBarH", var43);
                  var15.setUniform1f("uTime", var50);
                  var15.setUniform1f("uSpin", var44);
                  var15.setUniform1i("uN", var41);
                  var15.setUniform1fv("uBands", this.b);
                  var15.setUniform1fv("uPeaks", this.c);
                  var15.setUniform1fv("uBeatAges", this.d);
                  var15.setUniform1f("uBass", var51);
                  var15.setUniform3f("uColor1", (var45 >> 16 & 0xFF) / 255.0F, (var45 >> 8 & 0xFF) / 255.0F, (var45 & 0xFF) / 255.0F);
                  var15.setUniform3f("uColor2", (var46 >> 16 & 0xFF) / 255.0F, (var46 >> 8 & 0xFF) / 255.0F, (var46 & 0xFF) / 255.0F);
                  String var47x = "uRainbow";
                  byte var76;
                  if (var47) {
                     var76 = 1;
                  } else {
                     var76 = 0;
                  }

                  var15.setUniform1i(var47x, var76);
                  String var48x = "uGround";
                  byte var75;
                  if (var48) {
                     var75 = 1;
                  } else {
                     var75 = 0;
                  }

                  var15.setUniform1i(var48x, var75);
                  var15.setUniform1f("uOpacity", var49);
               };
               WorldFx.drawInstanced(var153, var199, var265, 0, var313);
            }
         }
      }
   }
}
