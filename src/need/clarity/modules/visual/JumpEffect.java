package need.clarity.modules.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import java.util.function.Consumer;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.modules.ModuleBase;
import need.clarity.render.Shader;
import need.clarity.render.worldfx.WorldFx;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import need.clarity.util.OpaqueControlFlow;

public class JumpEffect extends ModuleBase {
   public static JumpEffect a;
   public static final String[] b;
   private final List<JumpEffectSample> c;
   private final WorldRenderEvent$Listener d;
   private boolean e;
   private boolean f;
   private int g;
   private int h;

   public JumpEffect() {
      super("Jump Effect", "Visual");
      java.util.ArrayList var14 = new java.util.ArrayList();
      this.c = var14;
      this.d = this::a;
      this.e = false;
      this.f = true;
      this.g = 0;
      this.h = 0;
      a = this;
      if (this.isEnabled()) {
         this.a();
      }
   }

   @Override
   public void onEnable() {
      this.a();
   }

   @Override
   public void onDisable() {
      this.f = true;
      this.c.clear();
      this.b();
   }

   private void a() {
      if (!this.e) {
         this.e = true;
         WorldRenderEvent.register(this.d);
      }
   }

   private void b() {
      if (this.e) {
         this.e = false;
         WorldRenderEvent.unregister(this.d);
      }
   }

   @Override
   public void onTick() {
      Minecraft var8 = Minecraft.getInstance();
      if (var8 != null && var8.player != null && var8.level != null) {
         LocalPlayer var9 = var8.player;
         boolean var10 = var9.onGround();
         String var11 = this.getSetting("Trigger", "Jump");
         boolean var75;
         if (!var10 && this.f && var9.getDeltaMovement().y > 0.0) {
            var75 = true;
         } else {
            var75 = false;
         }

         boolean var74;
         if (var10 && !this.f && this.g > 3) {
            var74 = true;
         } else {
            var74 = false;
         }

         int var91;
         if (var10) {
            var91 = 0;
         } else {
            var91 = this.g + 1;
         }

         this.g = var91;
         this.f = var10;
         boolean var49;
         if ((!var75 || "Land".equals(var11)) && (!var74 || "Jump".equals(var11))) {
            var49 = false;
         } else {
            var49 = true;
         }

         if (var49) {
            if (!this.getSetting("Only Sprinting", false) || var9.isSprinting() || var74) {
               if (this.c() >= 0) {
                  int var83 = this.h;
                  int var97 = var83 + 1;
                  this.h = var97;
                  float var15 = var83 * 0.6180339F % 1.0F;
                  List var10000 = this.c;
                  double var103 = var9.getX();
                  double var105 = var9.getY();
                  double var107 = var9.getZ();
                  Vec3 var100 = new Vec3(var103, var105, var107);
                  long var101 = System.nanoTime();
                  JumpEffectSample var86 = new JumpEffectSample(var100, var101, var15);
                  var10000.add(var86);
                  if (this.c.size() > 32) {
                     this.c.remove(0);
                  }
               } else {
                  this.a(var8, var9);
               }
            }
         }
      }
   }

   private int c() {
      String var4 = this.getSetting("Particle", "Ripple");
      if ("Jump Circle".equals(var4)) {
         return 0;
      } else {
         for (int var5 = 0; var5 < b.length; var5++) {
            if (b[var5].equals(var4)) {
               return var5;
            }
         }

         return -1;
      }
   }

   private void a(PoseStack var1, float var2) {
      if (this.isEnabled() && !this.c.isEmpty()) {
         double var14 = Math.max(0.05, (double)this.getSetting("Circle Duration", 0.9F).floatValue());
         float var16 = Math.max(0.1F, this.getSetting("Circle Size", 1.6F));
         int var17 = ThemeColors.resolveRgb(this.getSetting("Circle Colour", "#6FC3FF"), 7324671, false) & 16777215;
         int var18 = ThemeColors.resolveRgb(this.getSetting("Circle Colour 2", "#C77DFF"), 13073919, true) & 16777215;
         boolean var19 = this.getSetting("Circle Through Walls", false);
         int var168 = this.c();
         int var20 = Math.max(0, var168);
         long var21 = System.nanoTime();
         this.c.removeIf(var4 -> {
            boolean var15;
            if ((var21 - var4.timestampNanos()) / 1.0E9 > var14) {
               var15 = true;
            } else {
               var15 = false;
            }

            return var15;
         });
         if (!this.c.isEmpty()) {
            Vec3 var23 = ClarityRenderUtils.getCameraPos();
            float var24 = (var17 >> 16 & 0xFF) / 255.0F;
            float var25 = (var17 >> 8 & 0xFF) / 255.0F;
            float var26 = (var17 & 0xFF) / 255.0F;
            WorldFx.begin();

            for (JumpEffectSample var324 : this.c) {
               float var325 = (float)Math.min(1.0, (var21 - var324.timestampNanos()) / 1.0E9 / var14);
               float var326 = (float)(var324.origin().x - var23.x);
               float var31 = (float)(var324.origin().y + 0.02 - var23.y);
               float var32 = (float)(var324.origin().z - var23.z);
               float var34 = var16 * 1.25F;
               WorldFx.vertex(var326 - var34, var31, var32 - var34, -1.25F, -1.25F, var24, var25, var26, 1.0F, var325, var324.seed());
               WorldFx.vertex(var326 + var34, var31, var32 - var34, 1.25F, -1.25F, var24, var25, var26, 1.0F, var325, var324.seed());
               WorldFx.vertex(var326 + var34, var31, var32 + var34, 1.25F, 1.25F, var24, var25, var26, 1.0F, var325, var324.seed());
               WorldFx.vertex(var326 - var34, var31, var32 - var34, -1.25F, -1.25F, var24, var25, var26, 1.0F, var325, var324.seed());
               WorldFx.vertex(var326 + var34, var31, var32 + var34, 1.25F, 1.25F, var24, var25, var26, 1.0F, var325, var324.seed());
               WorldFx.vertex(var326 - var34, var31, var32 + var34, -1.25F, 1.25F, var24, var25, var26, 1.0F, var325, var324.seed());
            }

            float var323 = (float)(var21 / 1.0E9 % 3600.0);
            float var10000 = (var18 >> 16 & 0xFF) / 255.0F;
            float var29 = (var18 >> 8 & 0xFF) / 255.0F;
            float var30 = (var18 & 0xFF) / 255.0F;
            String var110 = "jumpring";
            float var271 = var10000;
            Consumer<Shader> var219 = var5 -> {
               var5.setUniform1f("uTime", var323);
               var5.setUniform1i("uStyle", var20);
               var5.setUniform3f("uColor2", var271, var29, var30);
            };
            WorldFx.flush(var110, var19, var219);
         }
      }
   }

   private void a(Minecraft var1, Player var2) {
      ParticleOptions var16 = this.d();
      if (var16 != null) {
         float var17 = this.getSetting("Radius", 0.6F);
         int var18 = this.getSetting("Points", 16);
         double var19 = var2.getX();
         double var21 = var2.getY() + 0.05;
         double var23 = var2.getZ();

         for (int var25 = 0; var25 < var18; var25++) {
            double var26 = (Math.PI * 2) / var18 * var25;
            double var10000 = Math.cos(var26) * var17;
            double var30 = Math.sin(var26) * var17;
            ClientLevel var74 = var1.level;
            double var6 = var10000;
            double var97 = var19 + var6;
            double var101 = var23 + var30;
            double var103 = 0.0;
            double var12 = 0.02;
            double var14 = 0.0;
            var74.addParticle(var16, var97, var21, var101, var103, var12, var14);
         }
      }
   }

   private ParticleOptions d() {
      String var5 = this.getSetting("Particle", "Cloud");
      byte var6 = -1;
      int var39 = var5.hashCode() ^ 1868387115;
      switch (OpaqueControlFlow.transformSwitchKey(var39)) {
         case 22171162:
            if (var5.equals("End Rod")) {
               var6 = 0;
            }
            break;
         case 134433481:
            if (var5.equals("Crit")) {
               var6 = 1;
            }
            break;
         case 142056105:
            if (var5.equals("Happy Villager")) {
               var6 = 4;
            }
            break;
         case 169860296:
            if (var5.equals("Soul Flame")) {
               var6 = 3;
            }
            break;
         case 267278077:
            if (var5.equals("Flame")) {
               var6 = 2;
            }
      }

      var39 = var6 ^ 1728702013;

      return switch (OpaqueControlFlow.transformSwitchKey(var39)) {
         case 128141575 -> ParticleTypes.HAPPY_VILLAGER;
         case 128141585 -> ParticleTypes.SOUL_FIRE_FLAME;
         case 128141587 -> ParticleTypes.FLAME;
         case 128141597 -> ParticleTypes.CRIT;
         case 128141599 -> ParticleTypes.END_ROD;
         default -> ParticleTypes.CLOUD;
      };
   }

   static {
      String[] var3 = new String[7];
      String var2 = "Ripple";
      var3[0] = var2;
      String var10 = "Shockwave";
      var3[1] = var10;
      String var11 = "Rune";
      var3[2] = var11;
      String var12 = "Bloom";
      var3[3] = var12;
      String var13 = "Corona";
      var3[4] = var13;
      String var14 = "Vortex";
      var3[5] = var14;
      String var15 = "Spectrum";
      var3[6] = var15;
      b = var3;
   }
}
