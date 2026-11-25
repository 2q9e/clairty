package need.clarity.modules.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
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

public class JumpEffect extends ModuleBase {
   public static JumpEffect instance;
   public static final String[] CIRCLE_STYLES = {"Ripple", "Shockwave", "Rune", "Bloom", "Corona", "Vortex", "Spectrum"};

   private final List<JumpEffectSample> samples = new ArrayList<>();
   private final WorldRenderEvent$Listener worldRenderListener = this::renderJumpCircles;
   private boolean renderListenerRegistered;
   private boolean wasOnGround = true;
   private int airborneTicks;
   private int ringSampleIndex;

   public JumpEffect() {
      super("Jump Effect", "Visual");
      instance = this;
      if (this.isEnabled()) {
         this.registerWorldRenderListener();
      }
   }

   @Override
   public void onEnable() {
      this.registerWorldRenderListener();
   }

   @Override
   public void onDisable() {
      this.wasOnGround = true;
      this.samples.clear();
      this.unregisterWorldRenderListener();
   }

   private void registerWorldRenderListener() {
      if (!this.renderListenerRegistered) {
         this.renderListenerRegistered = true;
         WorldRenderEvent.register(this.worldRenderListener);
      }
   }

   private void unregisterWorldRenderListener() {
      if (this.renderListenerRegistered) {
         this.renderListenerRegistered = false;
         WorldRenderEvent.unregister(this.worldRenderListener);
      }
   }

   @Override
   public void onTick() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft == null || minecraft.player == null || minecraft.level == null) {
         return;
      }

      LocalPlayer player = minecraft.player;
      boolean onGround = player.onGround();
      String trigger = this.getSetting("Trigger", "Jump");
      boolean jumped = !onGround && this.wasOnGround && player.getDeltaMovement().y > 0.0;
      boolean landed = onGround && !this.wasOnGround && this.airborneTicks > 3;

      this.airborneTicks = onGround ? 0 : this.airborneTicks + 1;
      this.wasOnGround = onGround;

      boolean shouldEmitEffect = jumped && !"Land".equals(trigger) || landed && !"Jump".equals(trigger);
      if (!shouldEmitEffect) {
         return;
      }

      if (this.getSetting("Only Sprinting", false) && !player.isSprinting() && !landed) {
         return;
      }

      if (this.circleStyleIndex() >= 0) {
         int sampleIndex = this.ringSampleIndex++;
         float seed = sampleIndex * 0.6180339F % 1.0F;
         Vec3 origin = new Vec3(player.getX(), player.getY(), player.getZ());
         this.samples.add(new JumpEffectSample(origin, System.nanoTime(), seed));
         if (this.samples.size() > 32) {
            this.samples.remove(0);
         }
      } else {
         this.spawnJumpParticles(minecraft, player);
      }
   }

   private int circleStyleIndex() {
      String selectedEffect = this.getSetting("Particle", "Ripple");
      if ("Jump Circle".equals(selectedEffect)) {
         return 0;
      }

      for (int index = 0; index < CIRCLE_STYLES.length; index++) {
         if (CIRCLE_STYLES[index].equals(selectedEffect)) {
            return index;
         }
      }

      return -1;
   }

   private void renderJumpCircles(PoseStack poseStack, float partialTick) {
      if (!this.isEnabled() || this.samples.isEmpty()) {
         return;
      }

      double durationSeconds = Math.max(0.05, (double)this.getSetting("Circle Duration", 0.9F).floatValue());
      float circleSize = Math.max(0.1F, this.getSetting("Circle Size", 1.6F));
      int primaryColor = ThemeColors.resolveRgb(this.getSetting("Circle Colour", "#6FC3FF"), 7324671, false) & 0xFFFFFF;
      int secondaryColor = ThemeColors.resolveRgb(this.getSetting("Circle Colour 2", "#C77DFF"), 13073919, true) & 0xFFFFFF;
      boolean throughWalls = this.getSetting("Circle Through Walls", false);
      int styleIndex = Math.max(0, this.circleStyleIndex());
      long currentTimeNanos = System.nanoTime();

      this.samples.removeIf(sample -> (currentTimeNanos - sample.timestampNanos()) / 1.0E9 > durationSeconds);
      if (this.samples.isEmpty()) {
         return;
      }

      Vec3 cameraPosition = ClarityRenderUtils.getCameraPos();
      float red = (primaryColor >> 16 & 0xFF) / 255.0F;
      float green = (primaryColor >> 8 & 0xFF) / 255.0F;
      float blue = (primaryColor & 0xFF) / 255.0F;
      WorldFx.begin();

      for (JumpEffectSample sample : this.samples) {
         float age = (float)Math.min(1.0, (currentTimeNanos - sample.timestampNanos()) / 1.0E9 / durationSeconds);
         float x = (float)(sample.origin().x - cameraPosition.x);
         float y = (float)(sample.origin().y + 0.02 - cameraPosition.y);
         float z = (float)(sample.origin().z - cameraPosition.z);
         float halfSize = circleSize * 1.25F;
         float seed = sample.seed();

         WorldFx.vertex(x - halfSize, y, z - halfSize, -1.25F, -1.25F, red, green, blue, 1.0F, age, seed);
         WorldFx.vertex(x + halfSize, y, z - halfSize, 1.25F, -1.25F, red, green, blue, 1.0F, age, seed);
         WorldFx.vertex(x + halfSize, y, z + halfSize, 1.25F, 1.25F, red, green, blue, 1.0F, age, seed);
         WorldFx.vertex(x - halfSize, y, z - halfSize, -1.25F, -1.25F, red, green, blue, 1.0F, age, seed);
         WorldFx.vertex(x + halfSize, y, z + halfSize, 1.25F, 1.25F, red, green, blue, 1.0F, age, seed);
         WorldFx.vertex(x - halfSize, y, z + halfSize, -1.25F, 1.25F, red, green, blue, 1.0F, age, seed);
      }

      float animationTime = (float)(currentTimeNanos / 1.0E9 % 3600.0);
      float secondaryRed = (secondaryColor >> 16 & 0xFF) / 255.0F;
      float secondaryGreen = (secondaryColor >> 8 & 0xFF) / 255.0F;
      float secondaryBlue = (secondaryColor & 0xFF) / 255.0F;
      Consumer<Shader> shaderUniforms = shader -> {
         shader.setUniform1f("uTime", animationTime);
         shader.setUniform1i("uStyle", styleIndex);
         shader.setUniform3f("uColor2", secondaryRed, secondaryGreen, secondaryBlue);
      };
      WorldFx.flush("jumpring", throughWalls, shaderUniforms);
   }

   private void spawnJumpParticles(Minecraft minecraft, Player player) {
      ParticleOptions particle = this.resolveParticle();
      if (particle == null) {
         return;
      }

      float radius = this.getSetting("Radius", 0.6F);
      int pointCount = this.getSetting("Points", 16);
      double centerX = player.getX();
      double particleY = player.getY() + 0.05;
      double centerZ = player.getZ();
      ClientLevel level = minecraft.level;

      for (int point = 0; point < pointCount; point++) {
         double angle = Math.PI * 2.0 / pointCount * point;
         double x = centerX + Math.cos(angle) * radius;
         double z = centerZ + Math.sin(angle) * radius;
         level.addParticle(particle, x, particleY, z, 0.0, 0.02, 0.0);
      }
   }

   private ParticleOptions resolveParticle() {
      String selectedParticle = this.getSetting("Particle", "Cloud");
      return switch (selectedParticle) {
         case "End Rod" -> ParticleTypes.END_ROD;
         case "Crit" -> ParticleTypes.CRIT;
         case "Flame" -> ParticleTypes.FLAME;
         case "Soul Flame" -> ParticleTypes.SOUL_FIRE_FLAME;
         case "Happy Villager" -> ParticleTypes.HAPPY_VILLAGER;
         default -> ParticleTypes.CLOUD;
      };
   }
}
