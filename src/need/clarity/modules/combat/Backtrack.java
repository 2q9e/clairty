package need.clarity.modules.combat;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import java.util.concurrent.ConcurrentLinkedDeque;
import need.clarity.EventStartAttack;
import need.clarity.PerAttackEvents;
import need.clarity.PerPacketEvents;
import need.clarity.WorldRenderEvent;
import need.clarity.event.EventPacketReceive;
import need.clarity.modules.ModuleBase;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundDisconnectPacket;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetHealthPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.network.protocol.game.ServerboundChatCommandPacket;
import net.minecraft.network.protocol.game.ServerboundChatPacket;
import net.minecraft.network.protocol.game.VecDeltaCodec;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class Backtrack extends ModuleBase {
   private final Queue<BacktrackPacket> queuedPackets;
   private final Random packetDelayRandom;
   private Entity c;
   private Vec3 d;
   private static volatile LivingEntity e = null;
   private VecDeltaCodec f;
   private float g;

   public static LivingEntity a() {
      return e;
   }

   public Backtrack() {
      super("Backtrack", "Combat");
      ConcurrentLinkedDeque var12 = new ConcurrentLinkedDeque();
      this.queuedPackets = var12;
      Random var13 = new Random();
      this.packetDelayRandom = var13;
      PerAttackEvents.register(this::a);
      PerPacketEvents.register(this::a);
      WorldRenderEvent.register(this::a);
   }

   @Override
   public void onEnable() {
      this.queuedPackets.clear();
      this.d();
   }

   @Override
   public void onDisable() {
      this.a(false);
      this.d();
   }

   private void a(EventStartAttack var1) {
      if (this.isEnabled()) {
         this.c = var1.getTarget();
         Entity var14 = this.c;
         LivingEntity var15;
         if (var14 instanceof LivingEntity) {
            var15 = (LivingEntity)var14;
         } else {
            var15 = null;
         }

         e = var15;
         this.d();
      }
   }

   private void a(EventPacketReceive var1) {
      if (this.isEnabled()) {
         Minecraft var8 = Minecraft.getInstance();
         if (var8.player != null && var8.level != null) {
            if (!var8.isSingleplayer()) {
               Packet var9 = var1.getPacket();
               if (var9 != null) {
                  if (!this.a(var8)) {
                     this.a(false);
                     this.d();
                  } else if (!(var9 instanceof ServerboundChatPacket)
                     && !(var9 instanceof ClientboundSystemChatPacket)
                     && !(var9 instanceof ServerboundChatCommandPacket)) {
                     if (var9 instanceof ClientboundPlayerPositionPacket || var9 instanceof ClientboundDisconnectPacket) {
                        this.a(false);
                        this.d();
                     } else if (var9 instanceof ClientboundSetHealthPacket && ((ClientboundSetHealthPacket)var9).getHealth() <= 0.0F) {
                        this.a(false);
                        this.d();
                     } else {
                        if (this.g <= 0.0F) {
                           float var123 = this.getSetting("Delay_lo", 150.0F);
                           float var11 = this.getSetting("Delay_hi", 250.0F);
                           float var95;
                           if (var11 > var123) {
                              var95 = var123 + this.packetDelayRandom.nextFloat() * (var11 - var123);
                           } else {
                              var95 = var123;
                           }

                           this.g = var95;
                        }

                        float var124 = this.g;
                        if (var124 <= 0.0F) {
                           this.a(false);
                        } else {
                           this.a(true);
                           if (this.a(var9, var8)) {
                              this.a(false);
                              this.d();
                           } else {
                              this.b(var9, var8);
                              Queue var10000 = this.queuedPackets;
                              long var6 = System.currentTimeMillis();
                              BacktrackPacket var100 = new BacktrackPacket(var9, var6);
                              var10000.add(var100);
                              var1.cancel();
                              BacktrackPacket var125 = this.queuedPackets.peek();
                              if (var125 != null && (float)(System.currentTimeMillis() - var125.enqueuedAtMs) > var124) {
                                 this.a(false);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void a(boolean var1) {
      ClientPacketListener var6 = Minecraft.getInstance().getConnection();
      if (var6 == null) {
         this.queuedPackets.clear();
         this.d();
      } else {
         long var7 = System.currentTimeMillis();

         while (true) {
            BacktrackPacket var9 = this.queuedPackets.peek();
            if (var9 == null || var1 && (float)(var7 - var9.enqueuedAtMs) < this.g) {
               if (!var1) {
                  this.queuedPackets.clear();
                  this.d();
                  return;
               } else {
                  if (this.queuedPackets.isEmpty()) {
                     this.d();
                  }

                  return;
               }
            }

            this.queuedPackets.poll();

            try {
               this.a(var9.packet, var6);
            } catch (Throwable var10) {
            }
         }
      }
   }

   private void a(Packet<?> var1, ClientPacketListener var2) {
      @SuppressWarnings("unchecked")
      Packet<? super ClientPacketListener> var3 = (Packet<? super ClientPacketListener>)var1;
      var3.handle(var2);
   }

   private void a(PoseStack var1, float var2) {
      if (this.isEnabled()) {
         if (this.getSetting("Render", true)) {
            if (!this.a(Minecraft.getInstance())) {
               this.d();
            } else {
               AABB var9 = this.c();
               if (var9 != null) {
                  boolean var10 = this.getSetting("Fill", true);
                  boolean var11 = this.getSetting("Outline", true);
                  if (var10 || var11) {
                     int var38;
                     if (var10) {
                        var38 = a(this.getSetting("Fill Color", "#3a7fcc"), 80, false);
                     } else {
                        var38 = 0;
                     }

                     byte var12 = (byte)var38;
                     int var44;
                     if (var11) {
                        var44 = a(this.getSetting("Outline Color", "#ffffff"), 255, true);
                     } else {
                        var44 = 0;
                     }

                     byte var10000 = (byte)var44;
                     List var54 = List.of(var9);
                     byte var6 = var10000;
                     ClarityRenderUtils.drawBoxes(var1, var54, var12, var6, var10, var11);
                  }
               }
            }
         }
      }
   }

   private boolean a(Packet<?> var1, Minecraft var2) {
      if (var2.player != null && var2.level != null && this.c != null) {
         Vec3 var12 = null;
         if (var1 instanceof ClientboundMoveEntityPacket var13) {
            if (!this.a(var13, var2)) {
               return false;
            }

            if (!var13.hasPosition()) {
               return false;
            }

            this.b();
            if (this.f == null) {
               return false;
            }

            var12 = this.f.decode(var13.getXa(), var13.getYa(), var13.getZa());
         } else if (var1 instanceof ClientboundEntityPositionSyncPacket var156) {
            if (var156.id() != this.c.getId()) {
               return false;
            }

            var12 = var156.values().position();
         } else if (var1 instanceof ClientboundTeleportEntityPacket var16) {
            if (var16.id() != this.c.getId()) {
               return false;
            }

            Vec3 var84;
            if (this.d != null) {
               var84 = this.d;
            } else {
               var84 = this.c.position();
            }

            Vec3 var19 = var16.change().position();
            double var94;
            if (var16.relatives().contains(Relative.X)) {
               var94 = var84.x + var19.x;
            } else {
               var94 = var19.x;
            }

            double var113;
            if (var16.relatives().contains(Relative.Y)) {
               var113 = var84.y + var19.y;
            } else {
               var113 = var19.y;
            }

            double var108;
            if (var16.relatives().contains(Relative.Z)) {
               var108 = var84.z + var19.z;
            } else {
               var108 = var19.z;
            }

            Vec3 var104 = new Vec3(var94, var113, var108);
            var12 = var104;
         }

         if (var12 == null) {
            return false;
         } else {
            Vec3 var155 = var2.player.position();
            double var10000 = var155.distanceToSqr(this.c.position());
            double var59 = var155.distanceToSqr(var12);
            double var136 = var10000;
            boolean var62;
            if (var59 > var136) {
               var62 = true;
            } else {
               var62 = false;
            }

            return var62;
         }
      } else {
         return false;
      }
   }

   private void b(Packet<?> var1, Minecraft var2) {
      if (this.a(var2)) {
         if (var2.level != null) {
            if (var1 instanceof ClientboundMoveEntityPacket var44) {
               if (this.a(var44, var2)) {
                  this.a(var44);
               }
            } else if (var1 instanceof ClientboundEntityPositionSyncPacket var6) {
               if (var6.id() == this.c.getId()) {
                  this.a(var6.values().position());
               }
            } else {
               if (var1 instanceof ClientboundTeleportEntityPacket var43) {
                  if (var43.id() != this.c.getId()) {
                     return;
                  }

                  this.a(var43);
               }
            }
         }
      }
   }

   private void a(ClientboundMoveEntityPacket var1) {
      this.b();
      if (this.f != null) {
         if (var1.hasPosition()) {
            Vec3 var6 = this.f.decode(var1.getXa(), var1.getYa(), var1.getZa());
            this.d = var6;
            this.f.setBase(var6);
         }
      }
   }

   private void a(ClientboundTeleportEntityPacket var1) {
      this.b();
      if (this.d != null) {
         Vec3 var11 = var1.change().position();
         double var52;
         if (var1.relatives().contains(Relative.X)) {
            var52 = this.d.x + var11.x;
         } else {
            var52 = var11.x;
         }

         double var49;
         if (var1.relatives().contains(Relative.Y)) {
            var49 = this.d.y + var11.y;
         } else {
            var49 = var11.y;
         }

         double var41;
         if (var1.relatives().contains(Relative.Z)) {
            var41 = this.d.z + var11.z;
         } else {
            var41 = var11.z;
         }

         Vec3 var56 = new Vec3(var52, var49, var41);
         this.a(var56);
      }
   }

   private void b() {
      if (this.d == null || this.f == null) {
         if (this.c != null) {
            this.a(this.c.getPositionCodec().getBase());
         }
      }
   }

   private void a(Vec3 var1) {
      this.d = var1;
      VecDeltaCodec var7 = new VecDeltaCodec();
      this.f = var7;
      this.f.setBase(var1);
   }

   private AABB c() {
      if (this.d != null && this.c != null) {
         Vec3 var10000 = this.d.subtract(this.c.position());
         AABB var12 = this.c.getBoundingBox();
         Vec3 var17 = var10000;
         return var12.move(var17);
      } else {
         return null;
      }
   }

   private boolean a(ClientboundMoveEntityPacket var1, Minecraft var2) {
      if (var2.level == null) {
         return false;
      } else {
         Entity var5 = var1.getEntity(var2.level);
         boolean var13;
         if (var5 != null && var5.getId() == this.c.getId()) {
            var13 = true;
         } else {
            var13 = false;
         }

         return var13;
      }
   }

   private void d() {
      this.d = null;
      this.f = null;
      this.g = 0.0F;
   }

   private boolean a(Minecraft var1) {
      if (this.c != null && var1.player != null) {
         if (!this.c.isAlive()) {
            return false;
         } else {
            int var6 = this.getSetting("Range", 6);
            boolean var22;
            if (var1.player.distanceToSqr(this.c) <= var6 * var6) {
               var22 = true;
            } else {
               var22 = false;
            }

            return var22;
         }
      } else {
         return false;
      }
   }

   private static int a(String var0, int var1, boolean var2) {
      int var10000 = ThemeColors.resolveRgb(var0, 3833804, var2);
      int var10 = (var1 & 0xFF) << 24;
      int var15 = var10000 & 16777215;
      return var10 | var15;
   }
}
