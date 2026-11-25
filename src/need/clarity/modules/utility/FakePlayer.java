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
import need.clarity.util.OpaqueControlFlow;

public class FakePlayer extends ModuleBase {
   private static final int b = -1337420;
   private static final UUID c = UUID.fromString("c1a7f00d-0000-4000-8000-00000000fa4e");
   public static FakePlayer a;
   private RemotePlayer d;
   private ClientLevel e;
   private double f;
   private double g;
   private double h;
   private int i;
   private int j = -100;
   private int k = -1;
   private double l;
   private double m;
   private double n;
   private double o;
   private double p;
   private double q;

   public FakePlayer() {
      super("Fake Player", "Utility");
      a = this;
      PerAttackEvents.register(this::a);
   }

   public static boolean isFakePlayer(Entity var0) {
      FakePlayer var3 = a;
      boolean var8;
      if (var3 != null && var3.d != null && var0 == var3.d) {
         var8 = true;
      } else {
         var8 = false;
      }

      return var8;
   }

   @Override
   public void onEnable() {
      this.a();
   }

   @Override
   public void onDisable() {
      this.b();
   }

   private void a() {
      Minecraft var9 = Minecraft.getInstance();
      LocalPlayer var10 = var9.player;
      ClientLevel var11 = var9.level;
      if (var10 != null && var11 != null) {
         this.b();
         String var12 = this.getSetting("Name", "FakePlayer");
         if (var12 == null || var12.isBlank()) {
            var12 = "FakePlayer";
         }

         if (var12.length() > 16) {
            var12 = var12.substring(0, 16);
         }

         UUID var5 = c;
         GameProfile var4 = new GameProfile(var5, var12);
         RemotePlayer var37 = new RemotePlayer(var11, var4);
         RemotePlayer var13 = var37;
         var37.setId(-1337420);
         this.f = var10.getX();
         this.g = var10.getY();
         this.h = var10.getZ();
         var37.snapTo(this.f, this.g, this.h, var10.getYRot(), var10.getXRot());
         float var100 = var10.getYRot();
         var37.yHeadRotO = var100;
         var37.yHeadRot = var100;
         float var102 = var10.getYRot();
         var37.yBodyRotO = var102;
         var37.yBodyRot = var102;
         var37.setOldPosAndRot();
         if (this.getSetting("Copy Gear", true)) {
            for (EquipmentSlot var17 : EquipmentSlot.values()) {
               try {
                  var13.setItemSlot(var17, var10.getItemBySlot(var17).copy());
               } catch (Throwable var121) {
               }
            }
         }

         var13.setHealth(var13.getMaxHealth());
         var11.addEntity(var13);
         this.d = var13;
         this.e = var11;
         this.i = 0;
         this.j = -100;
         this.k = -1;
         double var119 = 0.0;
         this.q = var119;
         this.p = var119;
         this.o = var119;
         this.n = var119;
         this.m = var119;
         this.l = var119;
      }
   }

   private void b() {
      Minecraft var4 = Minecraft.getInstance();
      if (this.d != null && var4.level != null && var4.level == this.e) {
         try {
            RemovalReason var3 = RemovalReason.DISCARDED;
            var4.level.removeEntity(-1337420, var3);
         } catch (Throwable var5) {
         }
      }

      this.d = null;
      this.e = null;
   }

   @Override
   public void onTick() {
      Minecraft var10 = Minecraft.getInstance();
      if (var10.player != null && var10.level != null) {
         if (this.d != null && var10.level == this.e && !this.d.isRemoved()) {
            int var227 = this.i + 1;
            this.i = var227;
            if (this.k >= 0) {
               int var229 = this.k + 1;
               this.k = var229;
               if (var229 > 30) {
                  this.d.setHealth(this.d.getMaxHealth());
                  this.d.deathTime = 0;
                  this.k = -1;
               }
            } else {
               this.d.setOldPosAndRot();
               this.d.yBodyRotO = this.d.yBodyRot;
               this.d.yHeadRotO = this.d.yHeadRot;
               double var11 = this.f;
               double var13 = this.h;
               double var15 = this.g;
               float var10000 = this.getSetting("Speed", 1.0F);
               double var76 = this.i * 0.05;
               double var286 = var10000;
               double var18 = var76 * var286;
               String var20 = String.valueOf(this.getSetting("Movement", "Still"));
               byte var21 = -1;
               int var478 = var20.hashCode() ^ 1861567447;
               switch (OpaqueControlFlow.transformSwitchKey(var478)) {
                  case 5948110:
                     if (var20.equals("Random")) {
                        var21 = 2;
                     }
                     break;
                  case 12693303:
                     if (var20.equals("Strafe")) {
                        var21 = 1;
                     }
                     break;
                  case 199201087:
                     if (var20.equals("Circle")) {
                        var21 = 0;
                     }
               }

               var478 = var21 ^ 1004210962;
               switch (OpaqueControlFlow.transformSwitchKey(var478)) {
                  case 66608809:
                     var11 += Math.cos(var18 * 2.2) * 2.5;
                     var13 += Math.sin(var18 * 2.2) * 2.5;
                     break;
                  case 66608815:
                     var11 += Math.sin(var18 * 3.0) * 2.0;
                     break;
                  case 66608820:
                     var11 += Math.sin(var18 * 2.1) * 1.6 + Math.sin(var18 * 5.3 + 1.7) * 0.6;
                     var13 += Math.cos(var18 * 1.7) * 1.6 + Math.sin(var18 * 4.1 + 0.4) * 0.6;
               }

               if (this.getSetting("Jump", false)) {
                  double var469 = this.i % 12 / 12.0;
                  var15 += Math.max(0.0, Math.sin(var469 * Math.PI)) * 1.1;
               }

               this.c();
               this.d.setPos(var11 + this.l, var15 + this.m, var13 + this.n);
               double var471 = this.d.getX() - this.d.xo;
               double var22 = this.d.getZ() - this.d.zo;
               if (this.getSetting("Face You", true)) {
                  LocalPlayer var473 = var10.player;
                  double var25 = var473.getX() - this.d.getX();
                  double var27 = var473.getZ() - this.d.getZ();
                  double var480 = var473.getEyeY() - this.d.getEyeY();
                  float var31 = (float)Math.toDegrees(Math.atan2(var27, var25)) - 90.0F;
                  var10000 = (float)(-Math.toDegrees(Math.atan2(var480, Math.hypot(var25, var27))));
                  this.d.setYRot(var31);
                  RemotePlayer var195 = this.d;
                  float var270 = Mth.clamp(var10000, -90.0F, 90.0F);
                  var195.setXRot(var270);
                  this.d.yHeadRot = var31;
                  this.d.yBodyRot = Mth.approachDegrees(this.d.yBodyRot, var31, 20.0F);
               } else if (var471 * var471 + var22 * var22 > 1.0E-5) {
                  float var24 = (float)Math.toDegrees(Math.atan2(var22, var471)) - 90.0F;
                  this.d.setYRot(var24);
                  this.d.yHeadRot = var24;
                  this.d.yBodyRot = Mth.approachDegrees(this.d.yBodyRot, var24, 25.0F);
               }

               if (this.i % 40 == 0 && this.d.getHealth() < this.d.getMaxHealth()) {
                  this.d.setHealth(Math.min(this.d.getMaxHealth(), this.d.getHealth() + 1.0F));
               }
            }
         } else {
            this.a();
         }
      } else {
         this.d = null;
         this.e = null;
      }
   }

   private void c() {
      if (this.o != 0.0 || this.p != 0.0 || this.q != 0.0 || this.m != 0.0) {
         double var57 = this.l + this.o;
         this.l = var57;
         double var61 = this.m + this.p;
         this.m = var61;
         double var65 = this.n + this.q;
         this.n = var65;
         boolean var52;
         if (this.m <= 0.0) {
            var52 = true;
         } else {
            var52 = false;
         }

         if (var52) {
            this.m = 0.0;
            this.p = 0.0;
         } else {
            this.p = (this.p - 0.08) * 0.98;
         }

         double var53;
         if (var52) {
            var53 = 0.546;
         } else {
            var53 = 0.91;
         }

         double var76 = this.o * var53;
         this.o = var76;
         double var80 = this.q * var53;
         this.q = var80;
         if (var52 && Math.abs(this.o) < 0.003 && Math.abs(this.q) < 0.003) {
            this.o = 0.0;
            this.q = 0.0;
         }
      }
   }

   private void a(LocalPlayer var1) {
      double var10 = 0.4 * this.getSetting("KB Multiplier", 1.0F).floatValue();
      if (var1.isSprinting()) {
         var10 += 0.5 * this.getSetting("KB Multiplier", 1.0F).floatValue();
      }

      double var12 = var1.getX() - this.d.getX();
      double var14 = var1.getZ() - this.d.getZ();
      double var16 = Math.hypot(var12, var14);
      if (var16 < 1.0E-4) {
         var12 = Math.random() - 0.5;
         var14 = Math.random() - 0.5;
         var16 = Math.hypot(var12, var14);
      }

      double var155 = var12 / var16;
      double var10000 = var14 / var16;
      this.o = this.o / 2.0 - var155 * var10;
      double var79 = this.q / 2.0;
      double var130 = var10000 * var10;
      double var81 = var79 - var130;
      this.q = var81;
      if (this.m <= 0.0) {
         this.p = Math.min(0.4, this.p / 2.0 + var10);
      }
   }

   private void a(EventStartAttack var1) {
      if (this.isEnabled() && this.d != null && var1.getTarget() == this.d && this.k < 0) {
         if (this.i - this.j >= 10) {
            this.j = this.i;
            if (!this.getSetting("Take Damage", true)) {
               this.d.animateHurt(0.0F);
               if (this.getSetting("Take KB", false)) {
                  this.a(Minecraft.getInstance().player);
               }
            } else {
               Minecraft var13 = Minecraft.getInstance();
               float var14 = 1.0F;

               try {
                  var14 = (float)var13.player.getAttributeValue(Attributes.ATTACK_DAMAGE) * Math.max(0.2F, var13.player.getAttackStrengthScale(0.5F));
                  if (var13.player.fallDistance > 0.0 && !var13.player.onGround()) {
                     var14 *= 1.5F;
                  }
               } catch (Throwable var120) {
               }

               float var10000 = (float)Math.toDegrees(Math.atan2(var13.player.getZ() - this.d.getZ(), var13.player.getX() - this.d.getX())) - this.d.getYRot();
               RemotePlayer var71 = this.d;
               float var119 = var10000;
               var71.animateHurt(var119);
               if (this.getSetting("Take KB", false)) {
                  this.a(var13.player);
               }

               RemotePlayer var121 = this.d;
               this.d.hurtDuration = 10;
               var121.hurtTime = 10;
               float var16 = this.d.getHealth() - var14;
               boolean var17 = this.getSetting("Sounds", true);
               if (var16 <= 0.0F) {
                  this.d.setHealth(0.0F);
                  this.k = 0;
                  if (var17) {
                     var13.level.playLocalSound(this.d.getX(), this.d.getY(), this.d.getZ(), SoundEvents.PLAYER_DEATH, SoundSource.PLAYERS, 1.0F, 1.0F, false);
                  }
               } else {
                  this.d.setHealth(var16);
                  if (var17) {
                     var13.level.playLocalSound(this.d.getX(), this.d.getY(), this.d.getZ(), SoundEvents.PLAYER_HURT, SoundSource.PLAYERS, 1.0F, 1.0F, false);
                  }
               }
            }
         }
      }
   }
}
