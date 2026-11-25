package need.clarity.modules.utility;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import need.clarity.EventStartAttack;
import need.clarity.PerAttackEvents;
import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class FakePlayer extends ModuleBase {
   private static final int FAKE_PLAYER_ID = -1337420;
   private static final UUID FAKE_PLAYER_PROFILE_ID = UUID.fromString("c1a7f00d-0000-4000-8000-00000000fa4e");
   public static FakePlayer instance;
   private RemotePlayer fakePlayer;
   private ClientLevel fakePlayerLevel;
   private double spawnX;
   private double spawnY;
   private double spawnZ;
   private int ticksSinceSpawn;
   private int lastAttackTick = -100;
   private int deathResetTicks = -1;
   private double offsetX;
   private double offsetY;
   private double offsetZ;
   private double velocityX;
   private double velocityY;
   private double velocityZ;

   public FakePlayer() {
      super("Fake Player", "Utility");
      instance = this;
      PerAttackEvents.register(this::handleAttack);
   }

   public static boolean isFakePlayer(Entity entity) {
      FakePlayer fakePlayerModule = instance;
      return fakePlayerModule != null && fakePlayerModule.fakePlayer != null && entity == fakePlayerModule.fakePlayer;
   }

   @Override
   public void onEnable() {
      this.spawnFakePlayer();
   }

   @Override
   public void onDisable() {
      this.removeFakePlayer();
   }

   private void spawnFakePlayer() {
      Minecraft minecraft = Minecraft.getInstance();
      LocalPlayer localPlayer = minecraft.player;
      ClientLevel level = minecraft.level;
      if (localPlayer == null || level == null) {
         return;
      }

      this.removeFakePlayer();
      String profileName = this.getSetting("Name", "FakePlayer");
      if (profileName == null || profileName.isBlank()) {
         profileName = "FakePlayer";
      }
      if (profileName.length() > 16) {
         profileName = profileName.substring(0, 16);
      }

      RemotePlayer fakePlayer = new RemotePlayer(level, new GameProfile(FAKE_PLAYER_PROFILE_ID, profileName));
      fakePlayer.setId(FAKE_PLAYER_ID);
      this.spawnX = localPlayer.getX();
      this.spawnY = localPlayer.getY();
      this.spawnZ = localPlayer.getZ();
      fakePlayer.snapTo(this.spawnX, this.spawnY, this.spawnZ, localPlayer.getYRot(), localPlayer.getXRot());
      fakePlayer.yHeadRotO = localPlayer.getYRot();
      fakePlayer.yHeadRot = localPlayer.getYRot();
      fakePlayer.yBodyRotO = localPlayer.getYRot();
      fakePlayer.yBodyRot = localPlayer.getYRot();
      fakePlayer.setOldPosAndRot();

      if (this.getSetting("Copy Gear", true)) {
         for (EquipmentSlot equipmentSlot : EquipmentSlot.values()) {
            try {
               fakePlayer.setItemSlot(equipmentSlot, localPlayer.getItemBySlot(equipmentSlot).copy());
            } catch (Throwable ignored) {
            }
         }
      }

      fakePlayer.setHealth(fakePlayer.getMaxHealth());
      level.addEntity(fakePlayer);
      this.fakePlayer = fakePlayer;
      this.fakePlayerLevel = level;
      this.ticksSinceSpawn = 0;
      this.lastAttackTick = -100;
      this.deathResetTicks = -1;
      this.offsetX = 0.0;
      this.offsetY = 0.0;
      this.offsetZ = 0.0;
      this.velocityX = 0.0;
      this.velocityY = 0.0;
      this.velocityZ = 0.0;
   }

   private void removeFakePlayer() {
      Minecraft minecraft = Minecraft.getInstance();
      if (this.fakePlayer != null && minecraft.level != null && minecraft.level == this.fakePlayerLevel) {
         try {
            minecraft.level.removeEntity(FAKE_PLAYER_ID, RemovalReason.DISCARDED);
         } catch (Throwable ignored) {
         }
      }

      this.fakePlayer = null;
      this.fakePlayerLevel = null;
   }

   @Override
   public void onTick() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player == null || minecraft.level == null) {
         this.fakePlayer = null;
         this.fakePlayerLevel = null;
         return;
      }

      if (this.fakePlayer == null || minecraft.level != this.fakePlayerLevel || this.fakePlayer.isRemoved()) {
         this.spawnFakePlayer();
         return;
      }

      this.ticksSinceSpawn++;
      if (this.deathResetTicks >= 0) {
         this.deathResetTicks++;
         if (this.deathResetTicks > 30) {
            this.fakePlayer.setHealth(this.fakePlayer.getMaxHealth());
            this.fakePlayer.deathTime = 0;
            this.deathResetTicks = -1;
         }
         return;
      }

      this.fakePlayer.setOldPosAndRot();
      this.fakePlayer.yBodyRotO = this.fakePlayer.yBodyRot;
      this.fakePlayer.yHeadRotO = this.fakePlayer.yHeadRot;

      double targetX = this.spawnX;
      double targetZ = this.spawnZ;
      double targetY = this.spawnY;
      float speed = this.getSetting("Speed", 1.0F);
      double movementPhase = this.ticksSinceSpawn * 0.05 * speed;
      String movementPattern = String.valueOf(this.getSetting("Movement", "Still"));
      switch (movementPattern) {
         case "Random" -> {
            targetX += Math.cos(movementPhase * 2.2) * 2.5;
            targetZ += Math.sin(movementPhase * 2.2) * 2.5;
         }
         case "Strafe" -> targetX += Math.sin(movementPhase * 3.0) * 2.0;
         case "Circle" -> {
            targetX += Math.sin(movementPhase * 2.1) * 1.6 + Math.sin(movementPhase * 5.3 + 1.7) * 0.6;
            targetZ += Math.cos(movementPhase * 1.7) * 1.6 + Math.sin(movementPhase * 4.1 + 0.4) * 0.6;
         }
      }

      if (this.getSetting("Jump", false)) {
         double jumpPhase = this.ticksSinceSpawn % 12 / 12.0;
         targetY += Math.max(0.0, Math.sin(jumpPhase * Math.PI)) * 1.1;
      }

      this.advanceKnockbackMotion();
      this.fakePlayer.setPos(targetX + this.offsetX, targetY + this.offsetY, targetZ + this.offsetZ);
      double horizontalDeltaX = this.fakePlayer.getX() - this.fakePlayer.xo;
      double horizontalDeltaZ = this.fakePlayer.getZ() - this.fakePlayer.zo;
      if (this.getSetting("Face You", true)) {
         LocalPlayer localPlayer = minecraft.player;
         double deltaX = localPlayer.getX() - this.fakePlayer.getX();
         double deltaZ = localPlayer.getZ() - this.fakePlayer.getZ();
         double deltaY = localPlayer.getEyeY() - this.fakePlayer.getEyeY();
         float yaw = (float)Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90.0F;
         float pitch = (float)(-Math.toDegrees(Math.atan2(deltaY, Math.hypot(deltaX, deltaZ))));
         this.fakePlayer.setYRot(yaw);
         this.fakePlayer.setXRot(Mth.clamp(pitch, -90.0F, 90.0F));
         this.fakePlayer.yHeadRot = yaw;
         this.fakePlayer.yBodyRot = Mth.approachDegrees(this.fakePlayer.yBodyRot, yaw, 20.0F);
      } else if (horizontalDeltaX * horizontalDeltaX + horizontalDeltaZ * horizontalDeltaZ > 1.0E-5) {
         float yaw = (float)Math.toDegrees(Math.atan2(horizontalDeltaZ, horizontalDeltaX)) - 90.0F;
         this.fakePlayer.setYRot(yaw);
         this.fakePlayer.yHeadRot = yaw;
         this.fakePlayer.yBodyRot = Mth.approachDegrees(this.fakePlayer.yBodyRot, yaw, 25.0F);
      }

      if (this.ticksSinceSpawn % 40 == 0 && this.fakePlayer.getHealth() < this.fakePlayer.getMaxHealth()) {
         this.fakePlayer.setHealth(Math.min(this.fakePlayer.getMaxHealth(), this.fakePlayer.getHealth() + 1.0F));
      }
   }

   private void advanceKnockbackMotion() {
      if (this.velocityX == 0.0 && this.velocityY == 0.0 && this.velocityZ == 0.0 && this.offsetY == 0.0) {
         return;
      }

      this.offsetX += this.velocityX;
      this.offsetY += this.velocityY;
      this.offsetZ += this.velocityZ;
      boolean onGround = this.offsetY <= 0.0;
      if (onGround) {
         this.offsetY = 0.0;
         this.velocityY = 0.0;
      } else {
         this.velocityY = (this.velocityY - 0.08) * 0.98;
      }

      double horizontalFriction = onGround ? 0.546 : 0.91;
      this.velocityX *= horizontalFriction;
      this.velocityZ *= horizontalFriction;
      if (onGround && Math.abs(this.velocityX) < 0.003 && Math.abs(this.velocityZ) < 0.003) {
         this.velocityX = 0.0;
         this.velocityZ = 0.0;
      }
   }

   private void applyKnockback(LocalPlayer localPlayer) {
      double strength = 0.4 * this.getSetting("KB Multiplier", 1.0F).floatValue();
      if (localPlayer.isSprinting()) {
         strength += 0.5 * this.getSetting("KB Multiplier", 1.0F).floatValue();
      }

      double directionX = localPlayer.getX() - this.fakePlayer.getX();
      double directionZ = localPlayer.getZ() - this.fakePlayer.getZ();
      double horizontalDistance = Math.hypot(directionX, directionZ);
      if (horizontalDistance < 1.0E-4) {
         directionX = Math.random() - 0.5;
         directionZ = Math.random() - 0.5;
         horizontalDistance = Math.hypot(directionX, directionZ);
      }

      directionX /= horizontalDistance;
      directionZ /= horizontalDistance;
      this.velocityX = this.velocityX / 2.0 - directionX * strength;
      this.velocityZ = this.velocityZ / 2.0 - directionZ * strength;
      if (this.offsetY <= 0.0) {
         this.velocityY = Math.min(0.4, this.velocityY / 2.0 + strength);
      }
   }

   private void handleAttack(EventStartAttack event) {
      if (!this.isEnabled() || this.fakePlayer == null || event.getTarget() != this.fakePlayer || this.deathResetTicks >= 0) {
         return;
      }
      if (this.ticksSinceSpawn - this.lastAttackTick < 10) {
         return;
      }

      this.lastAttackTick = this.ticksSinceSpawn;
      if (!this.getSetting("Take Damage", true)) {
         this.fakePlayer.animateHurt(0.0F);
         if (this.getSetting("Take KB", false)) {
            this.applyKnockback(Minecraft.getInstance().player);
         }
         return;
      }

      Minecraft minecraft = Minecraft.getInstance();
      float damage = 1.0F;
      try {
         damage = (float)minecraft.player.getAttributeValue(Attributes.ATTACK_DAMAGE)
            * Math.max(0.2F, minecraft.player.getAttackStrengthScale(0.5F));
         if (minecraft.player.fallDistance > 0.0 && !minecraft.player.onGround()) {
            damage *= 1.5F;
         }
      } catch (Throwable ignored) {
      }

      float hurtYaw = (float)Math.toDegrees(
         Math.atan2(minecraft.player.getZ() - this.fakePlayer.getZ(), minecraft.player.getX() - this.fakePlayer.getX())
      ) - this.fakePlayer.getYRot();
      this.fakePlayer.animateHurt(hurtYaw);
      if (this.getSetting("Take KB", false)) {
         this.applyKnockback(minecraft.player);
      }

      this.fakePlayer.hurtDuration = 10;
      this.fakePlayer.hurtTime = 10;
      float remainingHealth = this.fakePlayer.getHealth() - damage;
      boolean playHitSounds = this.getSetting("Sounds", true);
      if (remainingHealth <= 0.0F) {
         this.fakePlayer.setHealth(0.0F);
         this.deathResetTicks = 0;
         if (playHitSounds) {
            minecraft.level.playLocalSound(
               this.fakePlayer.getX(),
               this.fakePlayer.getY(),
               this.fakePlayer.getZ(),
               SoundEvents.PLAYER_DEATH,
               SoundSource.PLAYERS,
               1.0F,
               1.0F,
               false
            );
         }
      } else {
         this.fakePlayer.setHealth(remainingHealth);
         if (playHitSounds) {
            minecraft.level.playLocalSound(
               this.fakePlayer.getX(),
               this.fakePlayer.getY(),
               this.fakePlayer.getZ(),
               SoundEvents.PLAYER_HURT,
               SoundSource.PLAYERS,
               1.0F,
               1.0F,
               false
            );
         }
      }
   }
}
