package need.clarity.modules.utility;

import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.ints.IntListIterator;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import need.clarity.EventStartAttack;
import need.clarity.PerAttackEvents;
import need.clarity.PerPacketEvents;
import need.clarity.PerPacketSendEvents;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.api.Bus;
import need.clarity.api.IOvertick;
import need.clarity.event.EventPacketReceive;
import need.clarity.event.EventPacketSend;
import need.clarity.keybind.KeybindHandler;
import need.clarity.modules.ModuleBase;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.LevelRenderState;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundPingPacket;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundRotateHeadPacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.syncher.SynchedEntityData.DataValue;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.WalkAnimationState;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;
import need.clarity.util.OpaqueControlFlow;

public class Overtick extends ModuleBase {
   private static final int PACKET_TYPE_NONE = 0;
   private static final int PACKET_TYPE_SYSTEM_CHAT = 1;
   private static final int PACKET_TYPE_PLAYER_CHAT = 2;
   private static final int PACKET_TYPE_DISCONNECT = 3;
   private static final int PACKET_TYPE_WORLD_FEEDBACK = 4;
   private static final int PACKET_TYPE_KEEP_ALIVE = 5;
   private static final int PACKET_TYPE_RESPAWN = 6;
   private static final int PACKET_TYPE_PLAYER_POSITION = 7;
   private static final int PACKET_TYPE_ENTITY_ANIMATION = 8;
   private static final int QUEUE_TRANSACTIONS_MASK = 1;
   private static final int QUEUE_ENTITY_MOVEMENT_MASK = 2;
   private static final int QUEUE_ENTITY_LIFECYCLE_MASK = 4;
   private static final int QUEUE_ENTITY_STATE_MASK = 8;
   private static final int QUEUE_VELOCITY_MASK = 16;
   private static final int QUEUE_BLOCKS_MASK = 32;
   private static final int QUEUE_GAME_STATE_MASK = 64;
   private static final int QUEUE_INVENTORY_MASK = 128;
   private static final int QUEUE_ENTITY_EVENTS_MASK = 256;
   private static final int QUEUE_HEALTH_MASK = 512;
   private static final int QUEUE_EXPERIENCE_MASK = 1024;
   private static final int QUEUE_COOLDOWNS_MASK = 2048;
   private static final int QUEUE_HELD_SLOT_MASK = 4096;
   private static final int QUEUE_CAMERA_MASK = 8192;
   private static final int QUEUE_COMBAT_EVENTS_MASK = 16384;
   private static final Map<Class<?>, Integer> PACKET_CLASSIFICATIONS;
   private final List<QueuedPacket> queuedPackets;
   private static final int A = 6;
   private static final float B = 6.0F;
   private final Object ghostStateLock;
   private final Map<Integer, GhostRenderSnapshot> ghostSnapshots;
   private final Map<Integer, double[]> ghostPositionsById;
   private final Map<Long, Object> observedBlockStates;
   private final Set<Integer> trackedGhostEntityIds;
   private volatile Set<EntityRenderState> ghostRenderStates;
   private volatile boolean processingQueuedPackets;
   private volatile boolean disabling;
   private volatile boolean ghostRenderingActive;
   private boolean flowReleaseActive;
   private long flowReleaseStartedAtMillis;
   private long firstQueuedPacketAtMillis;
   private int flowReleaseSpeedOverride;
   private boolean unusedReleaseFlag;
   private int lastAttackedEntityId;
   private int unusedCounter;
   private boolean tickReleaseActive;
   private int tickReleaseCounter;
   private boolean upDownReleaseActive;
   private int upDownReleaseCounter;
   private boolean jetpackReleaseKeyHeld;
   private int jetpackReleaseCounter;
   private boolean steadyReleaseActive;
   private boolean releaseKeyDown;
   private String previousReleaseMode;
   private long lastReleaseKeyActionMillis;
   private ClientPacketListener activeConnection;
   private ResourceKey<Level> activeDimension;
   private volatile int queuedPacketMask;
   private volatile int neverQueuePacketMask;
   private volatile String releaseMode;
   private volatile int localPlayerEntityId;
   private final WorldRenderEvent$Listener renderListener;
   static volatile Overtick instance;

   private static Class<?> findPacketClass(String className) {
      try {
         return Class.forName(className);
      } catch (Throwable ignored) {
         return null;
      }
   }

   private static void registerPacketClassification(Class<?> packetClass, int packetType, int queueMask) {
      if (packetClass != null) {
         PACKET_CLASSIFICATIONS.put(packetClass, packetType & 0xFF | queueMask << 8);
      }
   }

   /** Rethrows exceptions emitted by the original obfuscated handlers without
    * adding checked exceptions to this class's public API. */
   @SuppressWarnings("unchecked")
   private static <T extends Throwable> RuntimeException sneakyThrow(Throwable throwable) throws T {
      throw (T)throwable;
   }

   public Overtick() {
      super("Overtick", "utility");
      ArrayList<QueuedPacket> var46 = new ArrayList<>();
      this.queuedPackets = var46;
      Object var47 = new Object();
      this.ghostStateLock = var47;
      HashMap var48 = new HashMap();
      this.ghostSnapshots = var48;
      HashMap var49 = new HashMap();
      this.ghostPositionsById = var49;
      HashMap var50 = new HashMap();
      this.observedBlockStates = var50;
      this.trackedGhostEntityIds = ConcurrentHashMap.newKeySet();
      IdentityHashMap var52 = new IdentityHashMap();
      this.ghostRenderStates = Collections.newSetFromMap(var52);
      this.processingQueuedPackets = false;
      this.disabling = false;
      this.ghostRenderingActive = false;
      this.flowReleaseActive = false;
      this.flowReleaseStartedAtMillis = 0L;
      this.firstQueuedPacketAtMillis = 0L;
      this.flowReleaseSpeedOverride = 0;
      this.unusedReleaseFlag = false;
      this.lastAttackedEntityId = -1;
      this.unusedCounter = 0;
      this.tickReleaseActive = false;
      this.tickReleaseCounter = 0;
      this.upDownReleaseActive = false;
      this.upDownReleaseCounter = 0;
      this.jetpackReleaseKeyHeld = false;
      this.jetpackReleaseCounter = 0;
      this.steadyReleaseActive = false;
      this.releaseKeyDown = false;
      this.previousReleaseMode = "";
      this.lastReleaseKeyActionMillis = 0L;
      this.activeConnection = null;
      this.activeDimension = null;
      this.queuedPacketMask = 0;
      this.neverQueuePacketMask = 0;
      this.releaseMode = "Flow";
      this.localPlayerEntityId = -1;
      this.renderListener = this::renderOvertickWorldEffects;
      instance = this;
      OvertickApiAdapter apiAdapter = new OvertickApiAdapter();
      Bus.register(IOvertick.class, apiAdapter);
      PerPacketEvents.register(this::onPacketReceived);
      PerPacketSendEvents.register(this::onPacketSent);
      PerAttackEvents.register(this::onStartAttack);
   }

   private String releaseModeSetting() {
      return this.getSetting("Release Mode", "Flow");
   }

   private int flowSpeed() {
      return this.getSetting("Flow Speed", 3);
   }

   private int releaseSpeed() {
      return this.getSetting("Release Speed", 2);
   }

   private int releaseIntervalTicks() {
      return this.getSetting("Interval", 5);
   }

   private int releaseDelayTicks() {
      return this.getSetting("Delay", 10);
   }

   private boolean disableOnFlag() {
      return this.getSetting("Disable On Flag", true);
   }

   private boolean disableOnDeath() {
      return this.getSetting("Disable On Death", true);
   }

   private boolean disableOnConnect() {
      return this.getSetting("Disable On Connect", true);
   }

   private boolean disableOnDimensionChange() {
      return this.getSetting("Disable On Dimension Change", true);
   }

   private int queueTimeoutSeconds() {
      return this.getSetting("Queue Timeout", 29);
   }

   private boolean flushAllOnTimeout() {
      return this.getSetting("Flush All On Timeout", false);
   }

   private boolean safeReleaseOnTimeout() {
      return this.getSetting("Safe Release On Timeout", true);
   }

   private boolean ghostEntitiesEnabled() {
      return this.getSetting("Ghost Entities", true);
   }

   private boolean ghostEspEnabled() {
      return this.getSetting("Ghost ESP", true);
   }

   private int ghostAlpha() {
      return this.getSetting("Ghost Alpha", 60);
   }

   private float ghostOpacity() {
      return this.getSetting("Ghost Opacity", 0.6F);
   }

   private String ghostColor() {
      return this.getSetting("Ghost Color", "#64b4ff");
   }

   private boolean advancedPacketControlEnabled() {
      return this.getSetting("Advanced Packet Control", false);
   }

   private int releaseKeyCode() {
      String keyName = this.getSetting("Release Key", "NONE");
      return keyName != null && !keyName.isEmpty() && !keyName.equals("NONE") ? KeybindHandler.glfwKeyCode(keyName) : -1;
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   private void updatePacketQueuePolicy() {
      int var209 = 1206692290;
      var209 = 1917562049;
      short var4 = 0;
      if (this.advancedPacketControlEnabled()) {
         var209 = 16531048;
         if (this.getSetting("Queue Transactions", true)) {
            var209 = 1199102363;
            var4 = 1;
            var209 = 1299039804;
         } else {
            var209 = 1299039804;
         }

         if (this.getSetting("Queue Entity Movement", true)) {
            var209 = 149782027;
            var4 |= 2;
            var209 = 549384608;
         } else {
            var209 = 549384608;
         }

         if (this.getSetting("Queue Entity Lifecycle", true)) {
            var209 = 225138107;
            var4 |= 4;
            var209 = 975432670;
         } else {
            var209 = 975432670;
         }

         if (this.getSetting("Queue Entity State", true)) {
            var209 = 1879664093;
            var4 |= 8;
            var209 = 654866664;
         } else {
            var209 = 654866664;
         }

         if (this.getSetting("Queue Velocity", true)) {
            var209 = 618440280;
            var4 |= 16;
            var209 = 1339807424;
         } else {
            var209 = 1339807424;
         }

         if (this.getSetting("Queue Blocks", true)) {
            var209 = 145914400;
            var4 |= 32;
            var209 = 547719283;
         } else {
            var209 = 547719283;
         }

         if (this.getSetting("Queue Game State", true)) {
            var209 = 1997078046;
            var4 |= 64;
            var209 = 1980550320;
         } else {
            var209 = 1980550320;
         }

         if (this.getSetting("Queue Inventory", true)) {
            var209 = 485902566;
            var4 |= 128;
            var209 = 1042808843;
         } else {
            var209 = 1042808843;
         }

         if (this.getSetting("Queue Entity Events", true)) {
            var209 = 1764744965;
            var4 |= 256;
            var209 = 1947862158;
         } else {
            var209 = 1947862158;
         }

         if (this.getSetting("Queue Health", true)) {
            var209 = 1465223987;
            var4 |= 512;
            var209 = 597485115;
         } else {
            var209 = 597485115;
         }

         if (this.getSetting("Queue Experience", true)) {
            var209 = 177330838;
            var4 |= 1024;
            var209 = 1702529391;
         } else {
            var209 = 1702529391;
         }

         if (this.getSetting("Queue Cooldowns", true)) {
            var209 = 542313819;
            var4 |= 2048;
            var209 = 311449669;
         } else {
            var209 = 311449669;
         }

         if (this.getSetting("Queue Held Slot", true)) {
            var209 = 2139173068;
            var4 |= 4096;
            var209 = 382662901;
         } else {
            var209 = 382662901;
         }

         if (this.getSetting("Queue Camera", false)) {
            var209 = 1417389699;
            var4 |= 8192;
            var209 = 632964083;
         } else {
            var209 = 632964083;
         }

         if (this.getSetting("Queue Combat Events", false)) {
            var209 = 1138424997;
            var4 |= 16384;
            var209 = 1115013438;
            var209 = 1340577924;
            var209 = 199783032;
         } else {
            var209 = 199783032;
         }
      } else {
         var209 = 1914684796;
         var4 = 255;
         var209 = 199783032;
      }

      this.queuedPacketMask = var4;
      short var5 = 0;
      if (this.advancedPacketControlEnabled()) {
         var209 = 595176624;
         if (this.getSetting("Never Queue Inventory", false)) {
            var209 = 550725400;
            var5 = 128;
            var209 = 1436135075;
         } else {
            var209 = 1436135075;
         }

         if (this.getSetting("Never Queue Velocity", false)) {
            var209 = 1349390262;
            var5 |= 16;
            var209 = 123675243;
         } else {
            var209 = 123675243;
         }

         if (this.getSetting("Never Queue Blocks", false)) {
            var209 = 1075495026;
            var5 |= 32;
            var209 = 2004291640;
         } else {
            var209 = 2004291640;
         }
      } else {
         var209 = 2004291640;
      }

      this.neverQueuePacketMask = var5;
      this.releaseMode = this.releaseModeSetting();
      var209 = 1807613747;

      label198: {
         label176: {
            label175: {
               label174: {
                  label173: {
                     label172: {
                        Overtick var123;
                        int var171;
                        label171: {
                           label186: {
                              try {
                                 var123 = this;
                                 if (Minecraft.getInstance().player != null) {
                                    var209 = 1017500533;
                                    var171 = Minecraft.getInstance().player.getId();
                                    break label186;
                                 }
                              } catch (Exception var212) {
                                 switch (OpaqueControlFlow.transformStateKey(var209)) {
                                    case -557158230:
                                       break label174;
                                    case -449930327:
                                       break label172;
                                    case -334252070:
                                       break label173;
                                    case 1576008091:
                                       break label175;
                                    default:
                                       throw sneakyThrow(new IOException("Error in hash"));
                                 }
                              }

                              var209 = 1568831227;

                              try {
                                 var171 = -1;
                                 var209 = 1540967957;
                                 break label171;
                              } catch (Exception var211) {
                                 switch (OpaqueControlFlow.transformStateKey(var209)) {
                                    case -557158230:
                                       break label174;
                                    case -449930327:
                                       break label172;
                                    case -334252070:
                                       break label173;
                                    case 1576008091:
                                       break label175;
                                    default:
                                       throw sneakyThrow(new IOException("Error in hash"));
                                 }
                              }
                           }

                           var209 = 1156918052;
                           var209 = 596332064;
                           var209 = 1540967957;
                        }

                        try {
                           var123.localPlayerEntityId = var171;
                           var209 = 1616480389;
                           break label198;
                        } catch (Exception var210) {
                           switch (OpaqueControlFlow.transformStateKey(var209)) {
                              case -557158230:
                                 break label174;
                              case -449930327:
                                 break;
                              case -334252070:
                                 break label173;
                              case 1576008091:
                                 break label175;
                              default:
                                 throw sneakyThrow(new IOException("Error in hash"));
                           }
                        }
                     }

                     var209 = 768417273 ^ var209;
                     break label176;
                  }

                  var209 = 1290451063 ^ var209;
                  break label176;
               }

               var209 = xorControlState(var209, 1253146777);
               break label176;
            }

            var209 = xorControlState(var209, 2060792255);
         }

         this.localPlayerEntityId = (byte)(-292081293 ^ var209);
         if (OpaqueControlFlow.transformStateKey(var209) != -1958316960) {
            do {
               while (OpaqueControlFlow.transformStateKey(var209) != -1958316960) {
               }
            } while (OpaqueControlFlow.transformStateKey(var209) != (1322757599 ^ var209));

            throw sneakyThrow(new IOException("double"));
         }

         var209 = 1798962069 ^ var209;
         return;
      }

      var209 = 887294484;
      var209 = 288539495;
      var209 = 2052142361;
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   @Override
   public void onEnable() {
      List var5 = this.queuedPackets;
      synchronized (var5) {
         this.queuedPackets.clear();
      }

      this.clearGhostState();
      this.disabling = false;
      this.processingQueuedPackets = false;
      this.flowReleaseActive = false;
      this.flowReleaseStartedAtMillis = 0L;
      this.firstQueuedPacketAtMillis = 0L;
      this.flowReleaseSpeedOverride = 0;
      this.unusedReleaseFlag = false;
      this.lastAttackedEntityId = -1;
      this.steadyReleaseActive = false;
      this.upDownReleaseActive = false;
      this.tickReleaseActive = false;
      this.jetpackReleaseCounter = 0;
      this.upDownReleaseCounter = 0;
      this.tickReleaseCounter = 0;
      this.jetpackReleaseKeyHeld = false;
      this.releaseKeyDown = false;
      this.previousReleaseMode = "";
      this.lastReleaseKeyActionMillis = 0L;
      Minecraft var67 = Minecraft.getInstance();

      try {
         ClientPacketListener var53;
         if (var67 != null) {
            var53 = var67.getConnection();
         } else {
            var53 = null;
         }

         this.activeConnection = var53;
      } catch (Exception var71) {
         this.activeConnection = null;
      }

      label50: {
         Overtick var25;
         ResourceKey var60;
         try {
            var25 = this;
            if (var67 == null || var67.level == null) {
               var60 = null;
            } else {
               var60 = var67.level.dimension();
            }
         } catch (Exception var73) {
            this.activeDimension = null;
            break label50;
         }

         try {
            var25.activeDimension = var60;
         } catch (Exception var70) {
            this.activeDimension = null;
         }
      }

      this.updatePacketQueuePolicy();
      WorldRenderEvent.register(this.renderListener);
   }

   @Override
   public void onDisable() {
      int var32 = 1196895000;
      var32 = 1283557833;
      if (this.disabling) {
         var32 = 466109722;
      } else {
         var32 = 1700857346;
         this.disabling = true;
         WorldRenderEvent.unregister(this.renderListener);
         var32 = 450702185;

         label44: {
            label43: {
               try {
                  Minecraft var3 = Minecraft.getInstance();
                  if (var3.player != null) {
                     var32 = 1136015317;
                     var3.player.noPhysics = false;
                     var32 = 547208378;
                     break label43;
                  }
               } catch (Exception var33) {
                  var32 = switch (OpaqueControlFlow.transformStateKey(var32)) {
                     case -689349816 -> xorControlState(var32, 1839294042);
                     case 498187946 -> xorControlState(var32, 885684966);
                     default -> throw new RuntimeException("Error in hash");
                  };
                  if (OpaqueControlFlow.transformStateKey(var32) != -1142789733) {
                     do {
                        while (OpaqueControlFlow.transformStateKey(var32) != (925154732 ^ var32)) {
                        }
                     } while (OpaqueControlFlow.transformStateKey(var32) != 721956883 || OpaqueControlFlow.transformStateKey(var32) != (1987946843 ^ var32));

                     throw sneakyThrow(new IllegalAccessException("double"));
                  }

                  var32 = 1298110749 ^ var32;
                  break label44;
               }

               var32 = 547208378;
            }

            var32 = 112566680;
            var32 = 261089035;
            var32 = 975426606;
         }

         this.dispatchQueuedPackets();
         this.clearGhostState();
         this.processingQueuedPackets = (byte)(975426606 ^ var32) != 0;
         this.flowReleaseActive = (byte)(975426606 ^ var32) != 0;
         this.steadyReleaseActive = (byte)(975426606 ^ var32) != 0;
         this.flowReleaseSpeedOverride = (byte)(975426606 ^ var32);
         this.unusedReleaseFlag = (byte)(975426606 ^ var32) != 0;
         this.disabling = (byte)(975426606 ^ var32) != 0;
      }
   }

   @Override
   public void onTick() {
      Minecraft var5 = Minecraft.getInstance();
      if (var5.player != null && var5.level != null && var5.player.connection != null) {
         try {
            this.updatePacketQueuePolicy();
            if (this.disableOnDeath()) {
               try {
                  if (var5.player.isDeadOrDying()) {
                     this.setEnabled(false);
                     return;
                  }
               } catch (Exception var420) {
               }
            }

            try {
               ClientPacketListener var6 = var5.getConnection();
               if (var6 != this.activeConnection) {
                  if (this.disableOnConnect() && this.activeConnection != null) {
                     this.setEnabled(false);
                     return;
                  }

                  this.activeConnection = var6;
               }
            } catch (Exception var419) {
            }

            try {
               ResourceKey var376 = var5.level.dimension();
               if (!Objects.equals(var376, this.activeDimension)) {
                  if (this.disableOnDimensionChange() && this.activeDimension != null && var376 != null) {
                     this.setEnabled(false);
                     return;
                  }

                  this.activeDimension = var376;
               }
            } catch (Exception var418) {
            }

            this.updateReleaseKeyState(var5);
            List var57 = this.queuedPackets;
            synchronized (var57) {
               ;
            }

            List var66 = this.queuedPackets;
            boolean var380;
            synchronized (var66) {
               boolean var285;
               if (!this.queuedPackets.isEmpty()) {
                  var285 = true;
               } else {
                  var285 = false;
               }

               var380 = var285;
            }

            boolean var297;
            if (var380 && this.ghostEntitiesEnabled()) {
               var297 = true;
            } else {
               var297 = false;
            }

            this.ghostRenderingActive = var297;
            if (this.ghostRenderingActive) {
               this.updateGhostSnapshots();
            }

            if ("Jetpack".equals(this.releaseMode) && this.releaseKeyCode() != -1) {
               this.jetpackReleaseKeyHeld = this.releaseKeyDown;
            } else {
               this.jetpackReleaseKeyHeld = false;
            }

            if (this.steadyReleaseActive && "Steady".equals(this.releaseMode)) {
               int var383 = Math.max(1, this.releaseSpeed());
               ArrayList<QueuedPacket> var86 = new ArrayList<>();
               ArrayList<QueuedPacket> var8 = var86;
               List<QueuedPacket> var88 = this.queuedPackets;
               synchronized (var88) {
                  for (int var10 = 0; var10 < var383 && !this.queuedPackets.isEmpty(); var10++) {
                     var8.add(this.queuedPackets.remove(0));
                  }
               }

               if (!var8.isEmpty()) {
                  this.processingQueuedPackets = true;

                  for (QueuedPacket var397 : var8) {
                     this.dispatchPacketImmediately(var397.packet);
                  }

                  this.processingQueuedPackets = false;
                  List var109 = this.queuedPackets;
                  synchronized (var109) {
                     if (this.queuedPackets.isEmpty()) {
                        this.steadyReleaseActive = false;
                        this.clearTrackedGhostEntityIds();
                     }
                  }
               }
            }

            if (this.flowReleaseActive) {
               List var119 = this.queuedPackets;
               boolean var384;
               synchronized (var119) {
                  var384 = this.queuedPackets.isEmpty();
               }

               if (var384) {
                  this.flowReleaseActive = false;
                  this.flowReleaseSpeedOverride = 0;
                  this.clearTrackedGhostEntityIds();
               } else {
                  int var262;
                  if (this.flowReleaseSpeedOverride > 0) {
                     var262 = this.flowReleaseSpeedOverride;
                  } else {
                     var262 = Math.max(1, this.flowSpeed());
                  }

                  long var398 = (System.currentTimeMillis() - this.flowReleaseStartedAtMillis) * var262;
                  ArrayList<QueuedPacket> var215 = new ArrayList<>();
                  ArrayList<QueuedPacket> var402 = var215;
                  List<QueuedPacket> var217 = this.queuedPackets;
                  synchronized (var217) {
                     while (!this.queuedPackets.isEmpty() && this.queuedPackets.get(0).queuedAtMillis - this.firstQueuedPacketAtMillis <= var398) {
                        var402.add(this.queuedPackets.remove(0));
                     }
                  }

                  if (!var402.isEmpty()) {
                     this.processingQueuedPackets = true;

                     for (QueuedPacket var410 : var402) {
                        this.dispatchPacketImmediately(var410.packet);
                     }

                     this.processingQueuedPackets = false;
                     List var246 = this.queuedPackets;
                     synchronized (var246) {
                        if (this.queuedPackets.isEmpty()) {
                           this.flowReleaseActive = false;
                           this.flowReleaseSpeedOverride = 0;
                           this.clearTrackedGhostEntityIds();
                        }
                     }
                  }
               }
            }

            int var385 = this.queueTimeoutSeconds();
            if (var385 > 0 && var380) {
               long var387 = System.currentTimeMillis();
               long var395 = var385 * 1000L;
               List var140 = this.queuedPackets;
               QueuedPacket var12;
               synchronized (var140) {
                  QueuedPacket var284;
                  if (this.queuedPackets.isEmpty()) {
                     var284 = null;
                  } else {
                     var284 = this.queuedPackets.get(0);
                  }

                  var12 = var284;
               }

               if (var12 != null && var387 - var12.queuedAtMillis >= var395) {
                  if (this.safeReleaseOnTimeout()) {
                     if (!this.flowReleaseActive) {
                        this.beginFlowRelease(1);
                     }
                  } else if (this.flushAllOnTimeout()) {
                     this.releaseAllQueuedPackets();
                  } else {
                     ArrayList<QueuedPacket> var158 = new ArrayList<>();
                     ArrayList<QueuedPacket> var401 = var158;
                     List<QueuedPacket> var160 = this.queuedPackets;
                     synchronized (var160) {
                        while (!this.queuedPackets.isEmpty() && var387 - this.queuedPackets.get(0).queuedAtMillis >= var395) {
                           var401.add(this.queuedPackets.remove(0));
                        }
                     }

                     if (!var401.isEmpty()) {
                        this.processingQueuedPackets = true;
                        Iterator<QueuedPacket> var404 = var401.iterator();

                        while (var404.hasNext()) {
                           Packet<?> var320 = var404.next().packet;
                           this.dispatchPacketImmediately(var320);
                        }

                        this.processingQueuedPackets = false;
                        List var183 = this.queuedPackets;
                        synchronized (var183) {
                           if (this.queuedPackets.isEmpty()) {
                              this.clearTrackedGhostEntityIds();
                           }
                        }
                     }
                  }
               }
            }
         } catch (Exception var424) {
            this.flowReleaseActive = false;
            this.flowReleaseSpeedOverride = 0;
         }
      } else {
         if (this.isEnabled()) {
            this.setEnabled(false);
         }
      }
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   private void updateReleaseKeyState(Minecraft var1) {
      int var5 = this.releaseKeyCode();
      if (var5 > 0 && var5 != -1) {
         boolean var124;
         label158: {
            boolean var20;
            label157: {
               try {
                  if (GLFW.glfwGetKey(var1.getWindow().handle(), var5) == 1) {
                     var20 = true;
                     break label157;
                  }
               } catch (Exception var133) {
                  var124 = false;
                  break label158;
               }

               try {
                  var20 = false;
               } catch (Exception var132) {
                  var124 = false;
                  break label158;
               }
            }

            try {
               var124 = var20;
            } catch (Exception var131) {
               var124 = false;
            }
         }

         boolean var96;
         if (var124 && !this.releaseKeyDown) {
            var96 = true;
         } else {
            var96 = false;
         }

         boolean var27;
         if (!var124 && this.releaseKeyDown) {
            var27 = true;
         } else {
            var27 = false;
         }

         this.releaseKeyDown = var124;
         String var8 = this.releaseMode;
         if (!var8.equals(this.previousReleaseMode)) {
            this.resetReleaseModeState();
            this.previousReleaseMode = var8;
         }

         if (var96) {
            byte var10 = -1;
            int var130 = var8.hashCode() ^ 1189815666;
            switch (OpaqueControlFlow.transformSwitchKey(var130)) {
               case 135143797:
                  if (var8.equals("Up/Down")) {
                     var10 = 5;
                  }
                  break;
               case 143662771:
                  if (var8.equals("Steady")) {
                     var10 = 1;
                  }
                  break;
               case 153599422:
                  if (var8.equals("Flow")) {
                     var10 = 0;
                  }
                  break;
               case 153924957:
                  if (var8.equals("Tick")) {
                     var10 = 3;
                  }
                  break;
               case 192092668:
                  if (var8.equals("Jetpack")) {
                     var10 = 2;
                  }
                  break;
               case 252501019:
                  if (var8.equals("One by One")) {
                     var10 = 4;
                  }
            }

            var130 = var10 ^ 1614333197;
            switch (OpaqueControlFlow.transformSwitchKey(var130)) {
               case 174955911:
                  if (this.releaseKeyCooldownElapsed() && !this.upDownReleaseActive) {
                     this.handleUpDownReleaseRequest();
                     if (this.hasQueuedExplosion()) {
                        this.upDownReleaseActive = true;
                        this.upDownReleaseCounter = 0;
                     } else {
                        this.releaseAllQueuedPackets();
                     }
                  }
                  break;
               case 174956017:
                  this.startFlowRelease();
                  break;
               case 174956019:
                  boolean var123;
                  if (!this.tickReleaseActive) {
                     var123 = true;
                  } else {
                     var123 = false;
                  }

                  this.tickReleaseActive = var123;
                  this.tickReleaseCounter = 0;
                  break;
               case 174956021:
                  this.releaseAllQueuedPackets();
                  break;
               case 174956025:
                  if (this.releaseKeyCooldownElapsed()) {
                     if (!this.hasQueuedExplosion()) {
                        this.releaseAllQueuedPackets();
                     } else {
                        this.releaseThroughKeepAlive();
                        if (!this.hasQueuedExplosion()) {
                           this.releaseAllQueuedPackets();
                        }
                     }
                  }
                  break;
               case 174956031:
                  this.steadyReleaseActive = true;
                  break;
               default:
                  if (this.releaseKeyCooldownElapsed()) {
                     this.releaseAllQueuedPackets();
                  }
            }
         }

         if (var27) {
            if ("Flow".equals(var8)) {
               this.flowReleaseActive = false;
               this.flowReleaseSpeedOverride = 0;
               this.unusedReleaseFlag = false;
            }

            if ("Steady".equals(var8)) {
               this.steadyReleaseActive = false;
            }
         }
      } else {
         this.releaseKeyDown = false;
      }
   }

   private boolean releaseKeyCooldownElapsed() {
      long var6 = System.currentTimeMillis();
      if (var6 - this.lastReleaseKeyActionMillis < 250L) {
         return false;
      } else {
         this.lastReleaseKeyActionMillis = var6;
         return true;
      }
   }

   private void startFlowRelease() {
      this.beginFlowRelease(0);
   }

   private void beginFlowRelease(int speedOverride) {
      List var7 = this.queuedPackets;
      QueuedPacket var4;
      synchronized (var7) {
         QueuedPacket var25;
         if (this.queuedPackets.isEmpty()) {
            var25 = null;
         } else {
            var25 = this.queuedPackets.get(0);
         }

         var4 = var25;
      }

      if (var4 == null) {
         this.flowReleaseActive = false;
         this.flowReleaseSpeedOverride = 0;
      } else {
         this.flowReleaseActive = true;
         this.flowReleaseSpeedOverride = Math.max(0, speedOverride);
         this.flowReleaseStartedAtMillis = System.currentTimeMillis();
         this.firstQueuedPacketAtMillis = var4.queuedAtMillis;
      }
   }

   private void resetReleaseModeState() {
      this.tickReleaseActive = false;
      this.tickReleaseCounter = 0;
      this.upDownReleaseCounter = 0;
      this.jetpackReleaseCounter = 0;
      this.upDownReleaseActive = false;
   }

   private Vec3 ghostPosition(int var1) {
      Object var13 = this.ghostStateLock;
      synchronized (var13) {
         GhostRenderSnapshot var10 = this.ghostSnapshots.get(var1);
         if (var10 != null) {
            double var37 = var10.posX;
            double var42 = var10.posY;
            double var47 = var10.posZ;
            return new Vec3(var37, var42, var47);
         } else {
            double[] var11 = this.ghostPositionsById.get(var1);
            if (var11 != null) {
               double var40 = var11[0];
               double var45 = var11[1];
               double var50 = var11[2];
               return new Vec3(var40, var45, var50);
            } else {
               return null;
            }
         }
      }
   }

   private void onPacketReceived(EventPacketReceive event) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player == null || minecraft.level == null || !this.isEnabled() || this.processingQueuedPackets || this.disabling) {
         return;
      }

      Packet<?> packet = event.getPacket();
      if (packet instanceof net.minecraft.network.protocol.game.ClientboundBundlePacket bundle) {
         boolean hasPositionPacket = false;
         boolean hasQueueCandidate = false;

         for (Packet<?> child : bundle.subPackets()) {
            Integer childCode = PACKET_CLASSIFICATIONS.get(child.getClass());
            if (childCode == null) {
               continue;
            }

            int childType = childCode & 0xFF;
            int childMask = childCode >>> 8;
            if (childType == 7) {
               hasPositionPacket = true;
               break;
            }

            if (childType == 0 && childMask != 0 && (childMask & this.neverQueuePacketMask) == 0 && (childMask & this.queuedPacketMask) != 0) {
               hasQueueCandidate = true;
            }
         }

         if (hasPositionPacket) {
            this.handlePositionCorrection();
            return;
         }
         if (!hasQueueCandidate) {
            return;
         }

         event.cancel();
         for (Packet<?> child : bundle.subPackets()) {
            Integer childCode = PACKET_CLASSIFICATIONS.get(child.getClass());
            int childType = childCode == null ? -1 : childCode & 0xFF;
            int childMask = childCode == null ? 0 : childCode >>> 8;
            boolean queueChild = childType == 0 && childMask != 0
                  && (childMask & this.neverQueuePacketMask) == 0
                  && (childMask & this.queuedPacketMask) != 0;

            if (!queueChild) {
               this.dispatchPacketImmediately(child);
               continue;
            }

            if (child instanceof ClientboundAddEntityPacket addEntity) {
               this.trackEntitySpawn(addEntity);
            } else if (child instanceof ClientboundRemoveEntitiesPacket removeEntities) {
               this.trackEntityRemoval(removeEntities);
            }

            this.enqueuePacket(child);
            if (this.ghostEntitiesEnabled() || this.blockDiffEnabled()) {
               this.captureQueuedPacketState(child);
            }
            if (child instanceof ClientboundPingPacket) {
               this.advanceReleaseModeTick();
            }
         }
         return;
      }

      Integer code = PACKET_CLASSIFICATIONS.get(packet.getClass());
      if (code == null) {
         return;
      }

      int type = code & 0xFF;
      if (type != 0) {
         if (type == 6) {
            this.releaseAllQueuedPackets();
         } else if (type == 7) {
            this.handlePositionCorrection();
         } else if (type == 8 && (this.ghostEntitiesEnabled() || this.blockDiffEnabled())) {
            this.captureQueuedPacketState(packet);
         }
         return;
      }

      int mask = code >>> 8;
      if (mask == 0 || (mask & this.neverQueuePacketMask) != 0 || (mask & this.queuedPacketMask) == 0) {
         return;
      }

      if (packet instanceof ClientboundSetEntityDataPacket metadata && metadata.id() == this.localPlayerEntityId) {
         boolean hasQueuedMetadata = false;
         for (DataValue<?> value : metadata.packedItems()) {
            int id = value.id();
            if (id == 0 || id == 6 || id == 8) {
               hasQueuedMetadata = true;
            } else if (id == 15 && value.value() instanceof Number amount && minecraft.player != null) {
               minecraft.player.setAbsorptionAmount(amount.floatValue());
            }
         }

         if (!hasQueuedMetadata) {
            this.dispatchPacketImmediately(packet);
            return;
         }
      }

      if (packet instanceof net.minecraft.network.protocol.game.ClientboundEntityEventPacket entityEvent) {
         Entity target = entityEvent.getEntity(minecraft.level);
         if (target == minecraft.player && entityEvent.getEventId() != 9) {
            return;
         }
      }

      if (packet instanceof ClientboundAddEntityPacket addEntity) {
         this.trackEntitySpawn(addEntity);
      } else if (packet instanceof ClientboundRemoveEntitiesPacket removeEntities) {
         this.trackEntityRemoval(removeEntities);
      }

      event.cancel();
      this.enqueuePacket(packet);
      if (this.ghostEntitiesEnabled() || this.blockDiffEnabled()) {
         this.captureQueuedPacketState(packet);
      }
      if (packet instanceof ClientboundPingPacket) {
         this.advanceReleaseModeTick();
      }
   }

   // The ordinary packet flow was reconstructed from the original bytecode;
   // opaque obfuscation-only exception dispatch is intentionally not reproduced.

   private void trackEntitySpawn(ClientboundAddEntityPacket var1) {
      this.trackedGhostEntityIds.add(var1.getId());
      if (this.ghostEntitiesEnabled()) {
         Object var19 = this.ghostStateLock;
         synchronized (var19) {
            Map var10000 = this.ghostSnapshots;
            Integer var10001 = var1.getId();
            double var40 = var1.getX();
            double var53 = var1.getY();
            double var55 = var1.getZ();
            float var57 = var1.getYRot();
            float var58 = var1.getXRot();
            float var59 = var1.getYHeadRot();
            GhostRenderSnapshot var4 = new GhostRenderSnapshot(var40, var53, var55, var57, var58, var59);
            var10000.put(var10001, var4);
            var10000 = this.ghostPositionsById;
            var10001 = var1.getId();
            double[] var39 = new double[3];
            double var45 = var1.getX();
            var39[0] = var45;
            double var48 = var1.getY();
            var39[1] = var48;
            double var51 = var1.getZ();
            var39[2] = var51;
            var10000.put(var10001, var39);
         }
      }
   }

   private void trackEntityRemoval(ClientboundRemoveEntitiesPacket var1) {
      IntListIterator var4 = var1.getEntityIds().iterator();

      while (var4.hasNext()) {
         int var5 = (Integer)var4.next();
         this.trackedGhostEntityIds.add(var5);
         Object var20 = this.ghostStateLock;
         synchronized (var20) {
            this.ghostSnapshots.remove(var5);
         }
      }
   }

   private void handlePositionCorrection() {
      Minecraft var3 = Minecraft.getInstance();

      try {
         this.releaseAllQueuedPackets();
      } catch (Throwable var4) {
      }

      if (this.disableOnFlag()) {
         try {
            if (var3 != null && !var3.isSameThread()) {
               var3.execute(() -> this.setEnabled(false));
            } else {
               this.setEnabled(false);
            }
         } catch (Throwable var5) {
         }
      }
   }

   private void enqueuePacket(Packet<?> var1) {
      List<QueuedPacket> var6 = this.queuedPackets;
      synchronized (var6) {
         List<QueuedPacket> var10000 = this.queuedPackets;
         QueuedPacket var14 = new QueuedPacket(var1);
         var10000.add(var14);
      }
   }

   private void advanceReleaseModeTick() {
      String var4 = this.releaseMode;
      if (!var4.equals(this.previousReleaseMode)) {
         this.resetReleaseModeState();
         this.previousReleaseMode = var4;
      }

      if ("Tick".equals(var4) && this.tickReleaseActive) {
         int var49 = this.tickReleaseCounter + 1;
         this.tickReleaseCounter = var49;
         int var72 = this.releaseIntervalTicks();
         int var51 = Math.max(1, var72);
         if (var49 >= var51) {
            this.tickReleaseCounter = 0;
            if (!this.releaseThroughKeepAlive()) {
               this.tickReleaseActive = false;
               this.releaseAllQueuedPackets();
            }
         }
      } else if ("Jetpack".equals(var4)) {
         if (this.jetpackReleaseKeyHeld) {
            int var56 = this.jetpackReleaseCounter + 1;
            this.jetpackReleaseCounter = var56;
            int var75 = this.releaseIntervalTicks();
            int var58 = Math.max(1, var75);
            if (var56 >= var58) {
               this.jetpackReleaseCounter = 0;
               if (!this.releaseThroughKeepAlive()) {
                  this.releaseAllQueuedPackets();
               }
            }
         } else {
            this.jetpackReleaseCounter = 0;
         }
      } else if ("Up/Down".equals(var4) && this.upDownReleaseActive) {
         int var63 = this.upDownReleaseCounter + 1;
         this.upDownReleaseCounter = var63;
         int var78 = this.releaseDelayTicks();
         int var65 = Math.max(1, var78);
         if (var63 >= var65) {
            this.upDownReleaseActive = false;
            this.upDownReleaseCounter = 0;
            this.releaseAllQueuedPackets();
            Minecraft var5 = Minecraft.getInstance();
            if (var5 != null) {
               if (var5.isSameThread()) {
                  this.setEnabled(false);
               } else {
                  var5.execute(() -> this.setEnabled(false));
               }
            }
         }
      }
   }

   private void onPacketSent(EventPacketSend var1) {
      if (this.isEnabled()) {
         try {
            Packet<?> var3 = var1.getPacket();
            if (var3 instanceof ServerboundInteractPacket interactPacket && clarity$entityId(interactPacket) < 0) {
               var1.cancel();
               return;
            }
         } catch (Throwable var4) {
         }
      }
   }

   private static int clarity$entityId(ServerboundInteractPacket packet) {
      for (Field field : ServerboundInteractPacket.class.getDeclaredFields()) {
         if (field.getType() == int.class && !Modifier.isStatic(field.getModifiers())) {
            try {
               if (field.trySetAccessible()) {
                  return field.getInt(packet);
               }
            } catch (IllegalAccessException ignored) {
            }
         }
      }

      return Integer.MIN_VALUE;
   }

   private void onStartAttack(EventStartAttack var1) {
      if (var1 != null) {
         try {
            Entity var4 = var1.getTarget();
            if (var4 != null) {
               this.lastAttackedEntityId = var4.getId();
            }
         } catch (Exception var5) {
         }
      }
   }

   private boolean hasQueuedExplosion() {
      List<QueuedPacket> var6 = this.queuedPackets;
      synchronized (var6) {
         Iterator<QueuedPacket> var3 = this.queuedPackets.iterator();

         while (var3.hasNext()) {
            if (var3.next().packet instanceof ClientboundExplodePacket) {
               return true;
            }
         }

         return false;
      }
   }

   private boolean isKeepAlivePacket(Packet<?> var1) {
      return var1 instanceof ClientboundPingPacket;
   }

   private void dispatchPacketImmediately(Packet<?> var1) {
      Minecraft var4 = Minecraft.getInstance();
      if (var4.player != null && var4.player.connection != null) {
         try {
            dispatchPacketToClient(var1, var4);
         } catch (Exception var5) {
         }
      }
   }

   private static void dispatchPacketToClient(Packet<?> packet, Minecraft minecraft) {
      dispatchPacket(packet, minecraft.player.connection);
   }

   /**
    * Queued packets are handled by the active client connection. The wildcard
    * on Packet erases that listener relationship, so keep the unchecked cast
    * at this dispatch boundary and pass the listener through a typed helper.
    */
   @SuppressWarnings("unchecked")
   private static <T extends PacketListener> void dispatchPacket(Packet<?> packet, T listener) {
      ((Packet<T>)packet).handle(listener);
   }

   private void releaseAllQueuedPackets() {
      List<QueuedPacket> var6 = this.queuedPackets;
      ArrayList<QueuedPacket> var3;
      synchronized (var6) {
         if (this.queuedPackets.isEmpty()) {
            this.clearTrackedGhostEntityIds();
            return;
         }

         List<QueuedPacket> var44 = this.queuedPackets;
         ArrayList<QueuedPacket> var10 = new ArrayList<>(var44);
         var3 = var10;
         this.queuedPackets.clear();
      }

      this.clearTrackedGhostEntityIds();
      this.upDownReleaseActive = false;
      this.flowReleaseActive = false;
      this.flowReleaseSpeedOverride = 0;
      this.unusedReleaseFlag = false;
      this.steadyReleaseActive = false;
      this.processingQueuedPackets = true;
      Iterator<QueuedPacket> var45 = var3.iterator();

      while (var45.hasNext()) {
         Packet<?> var42 = var45.next().packet;
         this.dispatchPacketImmediately(var42);
      }

      this.processingQueuedPackets = false;
   }

   public void flushQueuedPackets() {
      this.releaseAllQueuedPackets();
   }

   public void prepareForDisable() {
   }

   public boolean hasQueuedPackets() {
      List var4 = this.queuedPackets;
      synchronized (var4) {
         boolean var11;
         if (!this.queuedPackets.isEmpty()) {
            var11 = true;
         } else {
            var11 = false;
         }

         return var11;
      }
   }

   private void dispatchQueuedPackets() {
      List<QueuedPacket> var6 = this.queuedPackets;
      ArrayList<QueuedPacket> var3;
      synchronized (var6) {
         List<QueuedPacket> var28 = this.queuedPackets;
         ArrayList<QueuedPacket> var7 = new ArrayList<>(var28);
         var3 = var7;
         this.queuedPackets.clear();
      }

      this.processingQueuedPackets = true;

      for (QueuedPacket var30 : var3) {
         this.dispatchPacketImmediately(var30.packet);
      }

      this.processingQueuedPackets = false;
   }

   private boolean releaseThroughKeepAlive() {
      ArrayList<QueuedPacket> var1 = new ArrayList<>();
      ArrayList<QueuedPacket> var5 = var1;
      List<QueuedPacket> var13 = this.queuedPackets;
      synchronized (var13) {
         int var7 = -1;

         for (int var8 = 0; var8 < this.queuedPackets.size(); var8++) {
            if (this.queuedPackets.get(var8).packet instanceof ClientboundExplodePacket) {
               var7 = var8;
               break;
            }
         }

         if (var7 < 0) {
            return false;
         }

         int var96 = -1;

         for (int var9 = var7 + 1; var9 < this.queuedPackets.size(); var9++) {
            if (this.isKeepAlivePacket(this.queuedPackets.get(var9).packet)) {
               var96 = var9;
               break;
            }
         }

         if (var96 < 0) {
            return false;
         }

         int var91 = var96 + 1;
         var5.addAll(this.queuedPackets.subList(0, var91));
         int var90 = var96 + 1;
         this.queuedPackets.subList(0, var90).clear();
      }

      this.processingQueuedPackets = true;

      for (QueuedPacket var95 : var1) {
         this.dispatchPacketImmediately(var95.packet);
      }

      this.processingQueuedPackets = false;
      List<QueuedPacket> var53 = this.queuedPackets;
      synchronized (var53) {
         if (this.queuedPackets.isEmpty()) {
            this.clearTrackedGhostEntityIds();
         }

         return true;
      }
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private void handleUpDownReleaseRequest() {
      int var115 = 121970914;
      var115 = 214431748;
      int var6 = 0;
      var115 = 635512699;

      while (true) {
         ArrayList<QueuedPacket> var13 = new ArrayList<>();
         ArrayList<QueuedPacket> var7 = var13;
         List<QueuedPacket> var15 = this.queuedPackets;
         List<QueuedPacket> var8 = var15;
         synchronized (var15){} // $VF: monitorenter 
         var115 = 278764736;

         label626: {
            label540: {
               label553: {
                  Throwable var10000;
                  label538: {
                     label554: {
                        int var9;
                        label536: {
                           label535: {
                              label534: {
                                 label533: {
                                    label532: {
                                       label531: {
                                          label555: {
                                             int var10;
                                             try {
                                                var9 = -1;
                                                var10 = 0;
                                                var115 = 1750801111;
                                             } catch (Throwable var130) {
                                                var10000 = var130;
                                                switch (OpaqueControlFlow.transformStateKey(var115)) {
                                                   case -2064849408:
                                                      break label532;
                                                   case -2009068134:
                                                      break label535;
                                                   case -1269728984:
                                                      break label555;
                                                   case 4473315:
                                                      break label554;
                                                   case 1100223160:
                                                      break label531;
                                                   case 1121507003:
                                                      break label533;
                                                   case 1166652282:
                                                      break label534;
                                                   default:
                                                      throw sneakyThrow(new IOException("Error in hash"));
                                                }
                                             }

                                             while (true) {
                                                label526: {
                                                   label525: {
                                                      try {
                                                         if (var10 >= this.queuedPackets.size()) {
                                                            break label525;
                                                         }

                                                         var115 = 137527895;
                                                         if (!(this.queuedPackets.get(var10).packet instanceof ClientboundExplodePacket)) {
                                                            break label526;
                                                         }

                                                         var115 = 1359479219;
                                                         var9 = var10;
                                                      } catch (Throwable var131) {
                                                         var10000 = var131;
                                                         switch (OpaqueControlFlow.transformStateKey(var115)) {
                                                            case -2064849408:
                                                               break label532;
                                                            case -2009068134:
                                                               break label535;
                                                            case -1269728984:
                                                               break label555;
                                                            case 4473315:
                                                               break label554;
                                                            case 1100223160:
                                                               break label531;
                                                            case 1121507003:
                                                               break label533;
                                                            case 1166652282:
                                                               break label534;
                                                            default:
                                                               throw sneakyThrow(new IOException("Error in hash"));
                                                         }
                                                      }

                                                      var115 = 144056760;
                                                      var115 = 722985702;
                                                      var115 = 1611171900;
                                                      break;
                                                   }

                                                   var115 = 1611171900;
                                                   break;
                                                }

                                                var115 = 1219573359;

                                                try {
                                                   var10++;
                                                } catch (Throwable var129) {
                                                   var10000 = var129;
                                                   switch (OpaqueControlFlow.transformStateKey(var115)) {
                                                      case -2064849408:
                                                         break label532;
                                                      case -2009068134:
                                                         break label535;
                                                      case -1269728984:
                                                         break label555;
                                                      case 4473315:
                                                         break label554;
                                                      case 1100223160:
                                                         break label531;
                                                      case 1121507003:
                                                         break label533;
                                                      case 1166652282:
                                                         break label534;
                                                      default:
                                                         throw sneakyThrow(new IOException("Error in hash"));
                                                   }
                                                }

                                                var115 = 67443303;
                                                var115 = 1356220406;
                                                var115 = 1750801111;
                                             }

                                             try {
                                                if (var9 < 0) {
                                                   var115 = 378154789;
                                                   // $VF: monitorexit
                                                   var115 = 1363218733;
                                                   break label553;
                                                }
                                                break label536;
                                             } catch (Throwable var128) {
                                                var10000 = var128;
                                                switch (OpaqueControlFlow.transformStateKey(var115)) {
                                                   case -2064849408:
                                                      break label532;
                                                   case -2009068134:
                                                      break label535;
                                                   case -1269728984:
                                                      break;
                                                   case 4473315:
                                                      break label554;
                                                   case 1100223160:
                                                      break label531;
                                                   case 1121507003:
                                                      break label533;
                                                   case 1166652282:
                                                      break label534;
                                                   default:
                                                      throw sneakyThrow(new IOException("Error in hash"));
                                                }
                                             }
                                          }

                                          var115 = xorControlState(var115, 1240479252);
                                          break label538;
                                       }

                                       var115 = xorControlState(var115, 1464376166);
                                       break label538;
                                    }

                                    var115 = 1340573169 ^ var115;
                                    break label538;
                                 }

                                 var115 = 924910566 ^ var115;
                                 break label538;
                              }

                              var115 = 399191902 ^ var115;
                              break label538;
                           }

                           var115 = 242358402 ^ var115;
                           break label538;
                        }

                        var115 = 762099153;

                        label460: {
                           label459: {
                              label558: {
                                 label457: {
                                    label456: {
                                       try {
                                          Optional var110 = ((ClientboundExplodePacket)this.queuedPackets.get(var9).packet).playerKnockback();
                                          if (!var110.isEmpty()) {
                                             var115 = 438346343;
                                             if (!(((Vec3)var110.get()).y <= 0.0)) {
                                                break label457;
                                             }

                                             var115 = 2039708352;
                                             break label456;
                                          }
                                       } catch (Exception var126) {
                                          var115 = switch (OpaqueControlFlow.transformStateKey(var115)) {
                                             case -788196552 -> 1053772553 ^ var115;
                                             case 1801825929 -> xorControlState(var115, 159603903);
                                             default -> throw sneakyThrow(new IOException("Error in hash"));
                                          };

                                          label587: {
                                             try {
                                                // $VF: monitorexit
                                                if (OpaqueControlFlow.transformStateKey(var115) != 662653809) {
                                                   break label587;
                                                }

                                                var115 ^= 999740648;
                                             } catch (Throwable var119) {
                                                var10000 = var119;
                                                switch (OpaqueControlFlow.transformStateKey(var115)) {
                                                   case -1095262285:
                                                      var115 = 682420935 ^ var115;
                                                      break label538;
                                                   case 662653809:
                                                      var115 = xorControlState(var115, 2073423967);
                                                      break label538;
                                                   default:
                                                      throw new RuntimeException("Error in hash");
                                                }
                                             }

                                             if (OpaqueControlFlow.transformStateKey(var115) == -70652880) {
                                                var115 = xorControlState(var115, 110104763);

                                                label317: {
                                                   label316: {
                                                      label315: {
                                                         try {
                                                            if (OpaqueControlFlow.transformSwitchKey(var115) != 36953679) {
                                                               throw null;
                                                            }
                                                         } catch (RuntimeException var118) {
                                                            switch (OpaqueControlFlow.transformStateKey(var115)) {
                                                               case -1606859608:
                                                                  break label316;
                                                               case -817272344:
                                                                  break label315;
                                                               default:
                                                                  throw sneakyThrow(new IllegalAccessException("Error in hash"));
                                                            }
                                                         }

                                                         try {
                                                            throw new RuntimeException();
                                                         } catch (RuntimeException var117) {
                                                            switch (OpaqueControlFlow.transformStateKey(var115)) {
                                                               case -1606859608:
                                                                  break label316;
                                                               case -817272344:
                                                                  break;
                                                               default:
                                                                  throw sneakyThrow(new IllegalAccessException("Error in hash"));
                                                            }
                                                         }
                                                      }

                                                      var115 = 62969653 ^ var115;
                                                      break label317;
                                                   }

                                                   var115 = 237949597 ^ var115;
                                                }

                                                if (OpaqueControlFlow.transformStateKey(var115) != -783298496) {
                                                   do {
                                                      while (OpaqueControlFlow.transformStateKey(var115) != -783298496) {
                                                      }
                                                   } while (OpaqueControlFlow.transformStateKey(var115) != (1368334852 ^ var115));

                                                   throw new RuntimeException("double");
                                                }

                                                var115 = xorControlState(var115, 798820431);
                                                break;
                                             }

                                             do {
                                                while (OpaqueControlFlow.transformStateKey(var115) != (1549740546 ^ var115)) {
                                                }
                                             } while (
                                                OpaqueControlFlow.transformStateKey(var115) != (70197730 ^ var115)
                                                   || OpaqueControlFlow.transformStateKey(var115) != 602577024
                                                   || OpaqueControlFlow.transformStateKey(var115) != (786856027 ^ var115)
                                                   || OpaqueControlFlow.transformStateKey(var115) != (1530131260 ^ var115)
                                                   || OpaqueControlFlow.transformStateKey(var115) != 377756833
                                                   || OpaqueControlFlow.transformStateKey(var115) != (975833797 ^ var115)
                                                   || OpaqueControlFlow.transformStateKey(var115) != (1348992958 ^ var115)
                                                   || OpaqueControlFlow.transformStateKey(var115) != (1192981940 ^ var115)
                                                   || OpaqueControlFlow.transformStateKey(var115) != (672917414 ^ var115)
                                                   || OpaqueControlFlow.transformStateKey(var115) != -788196552
                                                   || OpaqueControlFlow.transformStateKey(var115) != (1206091583 ^ var115)
                                                   || OpaqueControlFlow.transformStateKey(var115) != (168858268 ^ var115)
                                                   || OpaqueControlFlow.transformStateKey(var115) != (469852721 ^ var115)
                                                   || OpaqueControlFlow.transformStateKey(var115) != 1801825929
                                                   || OpaqueControlFlow.transformStateKey(var115) != (816952289 ^ var115)
                                                   || OpaqueControlFlow.transformStateKey(var115) != (1354172833 ^ var115)
                                                   || OpaqueControlFlow.transformStateKey(var115) != -54565070
                                                   || OpaqueControlFlow.transformStateKey(var115) != (921091723 ^ var115)
                                             );

                                             throw new RuntimeException();
                                          }

                                          do {
                                             while (OpaqueControlFlow.transformStateKey(var115) != (930247249 ^ var115)) {
                                             }
                                          } while (
                                             OpaqueControlFlow.transformStateKey(var115) != 662653809
                                                || OpaqueControlFlow.transformStateKey(var115) != (897749071 ^ var115)
                                                || OpaqueControlFlow.transformStateKey(var115) != -1269728984
                                                || OpaqueControlFlow.transformStateKey(var115) != (1552778143 ^ var115)
                                                || OpaqueControlFlow.transformStateKey(var115) != 141536867
                                                || OpaqueControlFlow.transformStateKey(var115) != (6944053 ^ var115)
                                                || OpaqueControlFlow.transformStateKey(var115) != 1011239160
                                                || OpaqueControlFlow.transformStateKey(var115) != (1462596011 ^ var115)
                                                || OpaqueControlFlow.transformStateKey(var115) != (1058880685 ^ var115)
                                                || OpaqueControlFlow.transformStateKey(var115) != 1488918321
                                                || OpaqueControlFlow.transformStateKey(var115) != (1338681497 ^ var115)
                                                || OpaqueControlFlow.transformStateKey(var115) != (514349971 ^ var115)
                                                || OpaqueControlFlow.transformStateKey(var115) != 1121507003
                                                || OpaqueControlFlow.transformStateKey(var115) != (328787638 ^ var115)
                                          );

                                          throw sneakyThrow(new IOException("double"));
                                       } catch (Throwable var127) {
                                          var10000 = var127;
                                          switch (OpaqueControlFlow.transformStateKey(var115)) {
                                             case -862202365:
                                                break label460;
                                             case -788196552:
                                                break label459;
                                             case 1801825929:
                                                break label558;
                                             default:
                                                throw sneakyThrow(new IllegalAccessException("Error in hash"));
                                          }
                                       }

                                       var115 = 2039708352;
                                    }

                                    try {
                                       // $VF: monitorexit
                                       var115 = 880285017;
                                       break label626;
                                    } catch (Throwable var125) {
                                       var10000 = var125;
                                       switch (OpaqueControlFlow.transformStateKey(var115)) {
                                          case -862202365:
                                             break label460;
                                          case -788196552:
                                             break label459;
                                          case 1801825929:
                                             break label558;
                                          default:
                                             throw sneakyThrow(new IllegalAccessException("Error in hash"));
                                       }
                                    }
                                 }

                                 var115 = 2010575862;
                                 var115 = 1129159590;
                                 var115 = 584090516;
                                 var115 = 559789186;

                                 label588: {
                                    int var111;
                                    label428: {
                                       label427: {
                                          label426: {
                                             label425: {
                                                label424: {
                                                   label423: {
                                                      label565: {
                                                         int var11;
                                                         try {
                                                            var111 = -1;
                                                            var11 = var9 + 1;
                                                            var115 = 75322128;
                                                         } catch (Throwable var123) {
                                                            var10000 = var123;
                                                            switch (OpaqueControlFlow.transformStateKey(var115)) {
                                                               case -1255666645:
                                                                  break label426;
                                                               case -285681927:
                                                                  break label423;
                                                               case -67834687:
                                                                  break label565;
                                                               case 183346193:
                                                                  break label427;
                                                               case 602577024:
                                                                  break label425;
                                                               case 731279577:
                                                                  break label588;
                                                               case 772319928:
                                                                  break label424;
                                                               default:
                                                                  throw sneakyThrow(new IllegalAccessException("Error in hash"));
                                                            }
                                                         }

                                                         while (true) {
                                                            label418: {
                                                               label417: {
                                                                  try {
                                                                     if (var11 >= this.queuedPackets.size()) {
                                                                        break label417;
                                                                     }

                                                                     var115 = 1065262488;
                                                                     if (!this.isKeepAlivePacket(this.queuedPackets.get(var11).packet)) {
                                                                        break label418;
                                                                     }

                                                                     var115 = 628280859;
                                                                     var111 = var11;
                                                                  } catch (Throwable var124) {
                                                                     var10000 = var124;
                                                                     switch (OpaqueControlFlow.transformStateKey(var115)) {
                                                                        case -1255666645:
                                                                           break label426;
                                                                        case -285681927:
                                                                           break label423;
                                                                        case -67834687:
                                                                           break label565;
                                                                        case 183346193:
                                                                           break label427;
                                                                        case 602577024:
                                                                           break label425;
                                                                        case 731279577:
                                                                           break label588;
                                                                        case 772319928:
                                                                           break label424;
                                                                        default:
                                                                           throw sneakyThrow(new IllegalAccessException("Error in hash"));
                                                                     }
                                                                  }

                                                                  var115 = 1575591425;
                                                                  var115 = 1198130266;
                                                                  var115 = 1990525317;
                                                                  break;
                                                               }

                                                               var115 = 1990525317;
                                                               break;
                                                            }

                                                            var115 = 96539991;

                                                            try {
                                                               var11++;
                                                            } catch (Throwable var122) {
                                                               var10000 = var122;
                                                               switch (OpaqueControlFlow.transformStateKey(var115)) {
                                                                  case -1255666645:
                                                                     break label426;
                                                                  case -285681927:
                                                                     break label423;
                                                                  case -67834687:
                                                                     break label565;
                                                                  case 183346193:
                                                                     break label427;
                                                                  case 602577024:
                                                                     break label425;
                                                                  case 731279577:
                                                                     break label588;
                                                                  case 772319928:
                                                                     break label424;
                                                                  default:
                                                                     throw sneakyThrow(new IllegalAccessException("Error in hash"));
                                                               }
                                                            }

                                                            var115 = 1673494201;
                                                            var115 = 1479207584;
                                                            var115 = 75322128;
                                                         }

                                                         try {
                                                            if (var111 < 0) {
                                                               var115 = 1038031583;
                                                               // $VF: monitorexit
                                                               var115 = 988451634;
                                                               break label540;
                                                            }
                                                            break label428;
                                                         } catch (Throwable var121) {
                                                            var10000 = var121;
                                                            switch (OpaqueControlFlow.transformStateKey(var115)) {
                                                               case -1255666645:
                                                                  break label426;
                                                               case -285681927:
                                                                  break label423;
                                                               case -67834687:
                                                                  break;
                                                               case 183346193:
                                                                  break label427;
                                                               case 602577024:
                                                                  break label425;
                                                               case 731279577:
                                                                  break label588;
                                                               case 772319928:
                                                                  break label424;
                                                               default:
                                                                  throw sneakyThrow(new IllegalAccessException("Error in hash"));
                                                            }
                                                         }
                                                      }

                                                      var115 = 1610908841 ^ var115;
                                                      break label538;
                                                   }

                                                   var115 = xorControlState(var115, 1654981614);
                                                   break label538;
                                                }

                                                var115 = xorControlState(var115, 1522207846);
                                                break label538;
                                             }

                                             var115 = 1527204385 ^ var115;
                                             break label538;
                                          }

                                          var115 = 702486708 ^ var115;
                                          break label538;
                                       }

                                       var115 = xorControlState(var115, 2116529587);
                                       break label538;
                                    }

                                    var115 = 2064203932;

                                    try {
                                       int var106 = var111 + 1;
                                       var7.addAll(this.queuedPackets.subList(0, var106));
                                       int var105 = var111 + 1;
                                       this.queuedPackets.subList(0, var105).clear();
                                       // $VF: monitorexit
                                       var115 = 1057305887;
                                    } catch (Throwable var120) {
                                       var10000 = var120;
                                       var115 = 1601837361;
                                       break label538;
                                    }

                                    var115 = 1128403973;
                                    var115 = 848150863;
                                    var115 = 1628304844;
                                    this.processingQueuedPackets = true;
                                    Iterator<QueuedPacket> var108 = var13.iterator();
                                    var115 = 990174986;

                                    while (var108.hasNext()) {
                                       var115 = 1618431950;
                                       QueuedPacket var109 = var108.next();
                                       this.dispatchPacketImmediately(var109.packet);
                                       var115 = 458552908;
                                       var115 = 126404895;
                                       var115 = 990174986;
                                    }

                                    var115 = 313495029;
                                    this.processingQueuedPackets = false;
                                    var6 += var13.size();
                                    var115 = 464617791;
                                    var115 = 1015828932;
                                    var115 = 635512699;
                                    continue;
                                 }

                                 var115 = 2047399722 ^ var115;
                                 break label538;
                              }

                              var115 = 1914088672 ^ var115;
                              break label538;
                           }

                           var115 = 1163574102 ^ var115;
                           break label538;
                        }

                        var115 = 652829681 ^ var115;
                        break label538;
                     }

                     var115 = 1064472845 ^ var115;
                  }

                  while (true) {
                     try {
                        Throwable var12 = var10000;
                        // $VF: monitorexit
                        if (OpaqueControlFlow.transformStateKey(var115) == -70202998) {
                           var115 ^= 2055586987;
                           throw var12;
                        }
                     } catch (Throwable var116) {
                        var10000 = var116;
                        switch (OpaqueControlFlow.transformStateKey(var115)) {
                           case -70202998:
                              var115 ^= 0;
                              continue;
                           default:
                              throw sneakyThrow(new IOException("Error in hash"));
                        }
                     }

                     do {
                        while (OpaqueControlFlow.transformStateKey(var115) != -70202998) {
                        }
                     } while (
                        OpaqueControlFlow.transformStateKey(var115) != (473350627 ^ var115)
                           || OpaqueControlFlow.transformStateKey(var115) != (1049847409 ^ var115)
                           || OpaqueControlFlow.transformStateKey(var115) != 190310499
                           || OpaqueControlFlow.transformStateKey(var115) != (779021575 ^ var115)
                           || OpaqueControlFlow.transformStateKey(var115) != 795760138
                           || OpaqueControlFlow.transformStateKey(var115) != (620226842 ^ var115)
                     );

                     throw sneakyThrow(new IllegalAccessException("double"));
                  }
               }

               var115 = 311880017;
               var115 = 2092212214;
               var115 = 901050951;
               break;
            }

            var115 = 2121353873;
            var115 = 1359541989;
            var115 = 901050951;
            break;
         }

         var115 = 1372653706;
         var115 = 1780243805;
         var115 = 901050951;
         break;
      }

      if (var6 > (901050951 ^ var115)) {
         if (OpaqueControlFlow.transformStateKey(var115) != -1381526983) {
            do {
               while (OpaqueControlFlow.transformStateKey(var115) != -1381526983) {
               }
            } while (
               OpaqueControlFlow.transformStateKey(var115) != (599843302 ^ var115)
                  || OpaqueControlFlow.transformStateKey(var115) != (547903655 ^ var115)
                  || OpaqueControlFlow.transformStateKey(var115) != -1903672238
                  || OpaqueControlFlow.transformStateKey(var115) != (258494342 ^ var115)
            );

            throw sneakyThrow(new IOException("double"));
         } else {
            var115 = 1271174998 ^ var115;
            this.clearTrackedGhostEntityIds();
            if (OpaqueControlFlow.transformStateKey(var115) != -209508213) {
               do {
                  while (OpaqueControlFlow.transformStateKey(var115) != -209508213) {
                  }
               } while (OpaqueControlFlow.transformStateKey(var115) != (2082303098 ^ var115));

               throw new RuntimeException("double");
            } else {
               var115 = 477535409 ^ var115;
            }
         }
      } else {
         while (true) {
            switch (OpaqueControlFlow.transformSwitchKey(var115)) {
               case 135176413:
                  var115 = 1471286247 ^ var115;
                  return;
               case 318400762:
                  break;
               case 320632900:
               default:
                  do {
                     while (OpaqueControlFlow.transformStateKey(var115) != (310742779 ^ var115)) {
                     }
                  } while (OpaqueControlFlow.transformStateKey(var115) != -442171469 || OpaqueControlFlow.transformStateKey(var115) != (1891439371 ^ var115));

                  throw sneakyThrow(new IOException("double"));
               case 966305521:
                  return;
            }
         }
      }
   }

   private void captureQueuedPacketState(Packet<?> var1) {
      Minecraft var9 = Minecraft.getInstance();
      if (var9.level != null) {
         try {
            if (var1 instanceof ClientboundBlockUpdatePacket var10) {
               Object var29 = this.ghostStateLock;
               synchronized (var29) {
                  this.observedBlockStates.put(var10.getPos().asLong(), var10.getBlockState());
                  if (this.observedBlockStates.size() > 20000) {
                     this.observedBlockStates.clear();
                  }

                  return;
               }
            }

            if (var1 instanceof ClientboundSectionBlocksUpdatePacket var439) {
               Object var48 = this.ghostStateLock;
               synchronized (var48) {
                  var439.runUpdates((var1x, var2) -> this.observedBlockStates.put(var1x.asLong(), var2));
                  if (this.observedBlockStates.size() > 20000) {
                     this.observedBlockStates.clear();
                  }

                  return;
               }
            }

            if (var1 instanceof ClientboundRemoveEntitiesPacket var447) {
               Object var257 = this.ghostStateLock;
               synchronized (var257) {
                  IntListIterator var464 = var447.getEntityIds().iterator();

                  while (var464.hasNext()) {
                     int var472 = (Integer)var464.next();
                     this.ghostSnapshots.remove(var472);
                  }

                  return;
               }
            }

            if (var1 instanceof ClientboundMoveEntityPacket var446) {
               Entity var455 = var446.getEntity(var9.level);
               if (var455 != null && var455 != var9.player) {
                  int var463 = var455.getId();
                  Object var235 = this.ghostStateLock;
                  synchronized (var235) {
                     GhostRenderSnapshot var475 = this.getOrCreateGhostSnapshot(var463, var455);
                     if (var475 == null) {
                        return;
                     }

                     if (var446.hasPosition()) {
                        double var366 = var475.serverX + var446.getXa() / 4096.0;
                        var475.serverX = var366;
                        double var370 = var475.serverY + var446.getYa() / 4096.0;
                        var475.serverY = var370;
                        double var374 = var475.serverZ + var446.getZa() / 4096.0;
                        var475.serverZ = var374;
                     }

                     if (var446.hasRotation()) {
                        var475.serverYaw = var446.getYRot();
                        var475.serverPitch = var446.getXRot();
                        var475.serverHeadYaw = var446.getYRot();
                     }

                     return;
                  }
               }

               return;
            }

            if (var1 instanceof ClientboundEntityPositionSyncPacket var440) {
               int var449 = var440.id();
               if (var449 == this.localPlayerEntityId) {
                  return;
               }

               Object var71 = this.ghostStateLock;
               synchronized (var71) {
                  GhostRenderSnapshot var465 = this.getOrCreateGhostSnapshot(var449, var9.level.getEntity(var449));
                  if (var465 == null) {
                     return;
                  }

                  PositionMoveRotation var14 = var440.values();
                  Vec3 var15 = var14.position();
                  var465.serverX = var15.x;
                  var465.serverY = var15.y;
                  var465.serverZ = var15.z;
                  var465.serverYaw = var14.yRot();
                  var465.serverPitch = var14.xRot();
                  var465.serverHeadYaw = var14.yRot();
                  return;
               }
            }

            if (var1 instanceof ClientboundTeleportEntityPacket var441) {
               int var450 = var441.id();
               if (var450 == this.localPlayerEntityId) {
                  return;
               }

               Object var98 = this.ghostStateLock;
               synchronized (var98) {
                  GhostRenderSnapshot var466 = this.getOrCreateGhostSnapshot(var450, var9.level.getEntity(var450));
                  if (var466 == null) {
                     return;
                  }

                  double var423 = var466.serverX;
                  double var434 = var466.serverY;
                  double var436 = var466.serverZ;
                  Vec3 var392 = new Vec3(var423, var434, var436);
                  Vec3 var404 = Vec3.ZERO;
                  float var426 = var466.serverYaw;
                  float var427 = var466.serverPitch;
                  PositionMoveRotation var102 = new PositionMoveRotation(var392, var404, var426, var427);
                  PositionMoveRotation var477 = PositionMoveRotation.calculateAbsolute(var102, var441.change(), var441.relatives());
                  Vec3 var480 = var477.position();
                  var466.serverX = var480.x;
                  var466.serverY = var480.y;
                  var466.serverZ = var480.z;
                  var466.serverYaw = var477.yRot();
                  var466.serverPitch = var477.xRot();
                  var466.serverHeadYaw = var477.yRot();
                  return;
               }
            }

            if (var1 instanceof ClientboundRotateHeadPacket var445) {
               Entity var454 = var445.getEntity(var9.level);
               if (var454 != null && var454 != var9.player) {
                  Object var217 = this.ghostStateLock;
                  synchronized (var217) {
                     GhostRenderSnapshot var470 = this.getOrCreateGhostSnapshot(var454.getId(), var454);
                     if (var470 != null) {
                        var470.serverHeadYaw = var445.getYHeadRot();
                     }

                     return;
                  }
               }

               return;
            }

            if (var1 instanceof ClientboundAnimatePacket var444) {
               Object var191 = this.ghostStateLock;
               synchronized (var191) {
                  GhostRenderSnapshot var461 = this.ghostSnapshots.get(var444.getId());
                  if (var461 == null) {
                     return;
                  }

                  int var469 = var444.getAction();
                  if (var469 == 0) {
                     this.startGhostSwing(var461, true);
                  } else if (var469 == 3) {
                     this.startGhostSwing(var461, false);
                  } else if (var469 == 1) {
                     var461.hurtTime = 10;
                  }

                  return;
               }
            }

            if (var1 instanceof ClientboundHurtAnimationPacket var442) {
               Object var127 = this.ghostStateLock;
               synchronized (var127) {
                  GhostRenderSnapshot var459 = this.ghostSnapshots.get(var442.id());
                  if (var459 != null) {
                     var459.hurtTime = 10;
                  }

                  return;
               }
            }

            if (var1 instanceof ClientboundSetEntityDataPacket var443) {
               if (var443.id() == this.localPlayerEntityId) {
                  return;
               }

               Object var145 = this.ghostStateLock;
               synchronized (var145) {
                  GhostRenderSnapshot var460 = this.ghostSnapshots.get(var443.id());
                  if (var460 == null) {
                     return;
                  }

                  try {
                     for (DataValue var474 : var443.packedItems()) {
                        int var478 = var474.id();
                        if (var478 == 0) {
                           Object var18 = var474.value();
                           if (var18 instanceof Byte) {
                              byte var483 = (Byte)var18;
                              boolean var340;
                              if ((var483 & 2) != 0) {
                                 var340 = true;
                              } else {
                                 var340 = false;
                              }

                              var460.crouching = var340;
                              boolean var339;
                              if ((var483 & 8) != 0) {
                                 var339 = true;
                              } else {
                                 var339 = false;
                              }

                              var460.metadataFlag8 = var339;
                              boolean var384;
                              if ((var483 & 16) != 0) {
                                 var384 = true;
                              } else {
                                 var384 = false;
                              }

                              var460.swimming = var384;
                              boolean var338;
                              if ((var483 & 128) != 0) {
                                 var338 = true;
                              } else {
                                 var338 = false;
                              }

                              var460.fallFlying = var338;
                              continue;
                           }
                        }

                        if (var478 == 6 && var474.value() instanceof Pose var482) {
                           var460.pose = var482;
                        }
                     }
                  } catch (Exception var495) {
                  }
               }
            }
         } catch (Exception var497) {
         }
      }
   }

   private void startGhostSwing(GhostRenderSnapshot snapshot, boolean rightArm) {
      if (!snapshot.swinging || snapshot.swingTicks >= 3 || snapshot.swingTicks < 0) {
         snapshot.swingTicks = -1;
         snapshot.swinging = true;
         HumanoidArm var16;
         if (rightArm) {
            var16 = HumanoidArm.RIGHT;
         } else {
            var16 = HumanoidArm.LEFT;
         }

         snapshot.attackArm = var16;
      }
   }

   private void updateGhostSnapshots() {
      Object var19 = this.ghostStateLock;
      synchronized (var19) {
         for (Entry var8 : this.ghostSnapshots.entrySet()) {
            GhostRenderSnapshot var9 = (GhostRenderSnapshot)var8.getValue();
            var9.previousYRot = var9.yRot;
            var9.previousHeadYaw = var9.headYaw;
            var9.previousXRot = var9.xRot;
            var9.previousX = var9.posX;
            var9.previousY = var9.posY;
            var9.previousZ = var9.posZ;
            var9.previousBodyYaw = var9.bodyYaw;
            if (var9.serverX != var9.lerpTargetX || var9.serverY != var9.lerpTargetY || var9.serverZ != var9.lerpTargetZ) {
               var9.lerpTargetX = var9.serverX;
               var9.lerpTargetY = var9.serverY;
               var9.lerpTargetZ = var9.serverZ;
               var9.positionLerpSteps = 3;
            }

            if (var9.positionLerpSteps > 0) {
               double var168 = var9.posX + (var9.lerpTargetX - var9.posX) / var9.positionLerpSteps;
               var9.posX = var168;
               double var172 = var9.posY + (var9.lerpTargetY - var9.posY) / var9.positionLerpSteps;
               var9.posY = var172;
               double var176 = var9.posZ + (var9.lerpTargetZ - var9.posZ) / var9.positionLerpSteps;
               var9.posZ = var176;
               int var179 = var9.positionLerpSteps - 1;
               var9.positionLerpSteps = var179;
            }

            if (var9.serverYaw != var9.targetYaw || var9.serverPitch != var9.targetPitch || var9.serverHeadYaw != var9.targetHeadYaw) {
               var9.targetYaw = var9.serverYaw;
               var9.targetPitch = var9.serverPitch;
               var9.targetHeadYaw = var9.serverHeadYaw;
               var9.rotationLerpSteps = 3;
            }

            if (var9.rotationLerpSteps > 0) {
               float var194 = var9.yRot + Mth.wrapDegrees(var9.targetYaw - var9.yRot) / var9.rotationLerpSteps;
               var9.yRot = var194;
               float var196 = var9.xRot + (var9.targetPitch - var9.xRot) / var9.rotationLerpSteps;
               var9.xRot = var196;
               float var198 = var9.headYaw + Mth.wrapDegrees(var9.targetHeadYaw - var9.headYaw) / var9.rotationLerpSteps;
               var9.headYaw = var198;
               int var200 = var9.rotationLerpSteps - 1;
               var9.rotationLerpSteps = var200;
            }

            float var10000 = Mth.wrapDegrees(var9.headYaw - var9.bodyYaw);
            float var203 = var9.bodyYaw;
            float var264 = var10000 * 0.3F;
            float var204 = var203 + var264;
            var9.bodyYaw = var204;
            float var11 = Mth.wrapDegrees(var9.headYaw - var9.bodyYaw);
            float var12 = 50.0F;
            if (Math.abs(var11) > var12) {
               float var209 = var9.bodyYaw + (var11 - Math.signum(var11) * var12);
               var9.bodyYaw = var209;
            }

            var9.bodyYaw = Mth.wrapDegrees(var9.bodyYaw);
            var9.lastUpdatedNanos = System.nanoTime();
            Map var371 = this.ghostPositionsById;
            Integer var10001 = (Integer)var8.getKey();
            double[] var268 = new double[3];
            double var362 = var9.posX;
            var268[0] = var362;
            double var365 = var9.posY;
            var268[1] = var365;
            double var368 = var9.posZ;
            var268[2] = var368;
            var371.put(var10001, var268);
            double var13 = var9.posX - var9.previousX;
            double var15 = var9.posZ - var9.previousZ;
            var10000 = (float)Math.sqrt(var13 * var13 + var15 * var15);
            WalkAnimationState var119 = var9.walkAnimation;
            float var220 = Math.min(var10000 * 4.0F, 1.0F);
            float var283 = 0.4F;
            float var332 = 1.0F;
            var119.update(var220, var283, var332);
            var9.previousAttackProgress = var9.attackProgress;
            if (var9.swinging) {
               int var235 = var9.swingTicks + 1;
               var9.swingTicks = var235;
               if (var9.swingTicks >= 6) {
                  var9.swingTicks = 0;
                  var9.swinging = false;
               }
            } else {
               var9.swingTicks = 0;
            }

            var9.attackProgress = var9.swingTicks / 6.0F;
            if (var9.hurtTime > 0) {
               int var229 = var9.hurtTime - 1;
               var9.hurtTime = var229;
            }

            float var230 = var9.swimAmount;
            float var291;
            if (var9.swimming) {
               var291 = 1.0F;
            } else {
               var291 = 0.0F;
            }

            float var334 = var9.swimAmount;
            float var289 = (var291 - var334) * 0.1F;
            float var231 = var230 + var289;
            var9.swimAmount = var231;
            int var233 = var9.tickCount + 1;
            var9.tickCount = var233;
         }
      }
   }

   private GhostRenderSnapshot getOrCreateGhostSnapshot(int entityId, Entity entity) {
      GhostRenderSnapshot var14 = this.ghostSnapshots.get(entityId);
      if (var14 == null) {
         if (entity == null) {
            return null;
         }

         double[] var15 = this.ghostPositionsById.get(entityId);
         if (var15 != null) {
            double var42 = var15[0];
            double var47 = var15[1];
            double var52 = var15[2];
            float var56 = entity.getYRot();
            float var59 = entity.getXRot();
            float var62 = entity.getYHeadRot();
            GhostRenderSnapshot var32 = new GhostRenderSnapshot(var42, var47, var52, var56, var59, var62);
            var14 = var32;
         } else {
            double var38 = entity.getX();
            double var44 = entity.getY();
            double var49 = entity.getZ();
            float var54 = entity.getYRot();
            float var57 = entity.getXRot();
            float var60 = entity.getYHeadRot();
            GhostRenderSnapshot var27 = new GhostRenderSnapshot(var38, var44, var49, var54, var57, var60);
            var14 = var27;
         }

         this.ghostSnapshots.put(entityId, var14);
      }

      return var14;
   }

   private void clearTrackedGhostEntityIds() {
      this.trackedGhostEntityIds.clear();
   }

   private void clearGhostState() {
      Object var4 = this.ghostStateLock;
      synchronized (var4) {
         this.ghostSnapshots.clear();
         this.ghostPositionsById.clear();
         this.observedBlockStates.clear();
      }

      this.trackedGhostEntityIds.clear();
      IdentityHashMap var18 = new IdentityHashMap();
      this.ghostRenderStates = Collections.newSetFromMap(var18);
   }

   public boolean isGhostEntity(int entityId) {
      if (this.trackedGhostEntityIds.contains(entityId)) {
         return true;
      } else {
         Object var10 = this.ghostStateLock;
         synchronized (var10) {
            return this.ghostSnapshots.containsKey(entityId);
         }
      }
   }

   public boolean isGhostState(Object renderState) {
      boolean var7;
      if (renderState != null && this.ghostRenderStates.contains(renderState)) {
         var7 = true;
      } else {
         var7 = false;
      }

      return var7;
   }

   public int ghostOpacityAlpha() {
      float var3 = this.ghostOpacity();
      if (var3 < 0.0F) {
         var3 = 0.0F;
      }

      if (var3 > 1.0F) {
         var3 = 1.0F;
      }

      return (int)(var3 * 255.0F + 0.5F);
   }

   private static float ghostInterpolationFraction(GhostRenderSnapshot ghost) {
      float var7 = (float)(System.nanoTime() - ghost.lastUpdatedNanos) / 5.0E7F;
      if (var7 < 0.0F) {
         return 0.0F;
      } else {
         return var7 > 1.0F ? 1.0F : var7;
      }
   }

   public void addGhostRenderStates(LevelRenderState param1, float param2) {
      if (!this.isEnabled() || !this.ghostEntitiesEnabled() || !this.ghostRenderingActive || param1 == null) {
         return;
      }

      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft == null || minecraft.level == null || minecraft.player == null) {
         return;
      }

      List<Entry<Integer, GhostRenderSnapshot>> ghosts;
      synchronized (this.ghostStateLock) {
         if (this.ghostSnapshots.isEmpty()) {
            this.ghostRenderStates = Collections.newSetFromMap(new IdentityHashMap<>());
            return;
         }

         ghosts = new ArrayList<>(this.ghostSnapshots.entrySet());
      }

      net.minecraft.client.renderer.entity.EntityRenderDispatcher dispatcher = minecraft.getEntityRenderDispatcher();
      double cameraX = 0.0;
      double cameraY = 0.0;
      double cameraZ = 0.0;
      try {
         net.minecraft.client.renderer.state.CameraRenderState cameraState = param1.cameraRenderState;
         if (cameraState != null && cameraState.pos != null) {
            cameraX = cameraState.pos.x;
            cameraY = cameraState.pos.y;
            cameraZ = cameraState.pos.z;
         }
      } catch (Exception ignored) {
      }

      Set<EntityRenderState> currentGhostStates = Collections.newSetFromMap(new IdentityHashMap<>());
      for (Entry<Integer, GhostRenderSnapshot> entry : ghosts) {
         Entity entity = minecraft.level.getEntity(entry.getKey().intValue());
         if (entity == null || entity == minecraft.player) {
            continue;
         }

         GhostRenderSnapshot ghost = entry.getValue();
         EntityRenderState renderState;
         try {
            renderState = dispatcher.extractEntity(entity, param2);
         } catch (Exception ignored) {
            continue;
         }

         if (renderState == null) {
            continue;
         }

         try {
            double x = Mth.lerp((double)param2, ghost.previousX, ghost.posX);
            double y = Mth.lerp((double)param2, ghost.previousY, ghost.posY);
            double ghostZ = Mth.lerp((double)param2, ghost.previousZ, ghost.posZ);
            renderState.x = x;
            renderState.y = y;
            renderState.z = ghostZ;
            renderState.nameTag = null;
            if (renderState instanceof net.minecraft.client.renderer.entity.state.AvatarRenderState avatarState) {
               avatarState.scoreText = null;
            }
            renderState.shadowRadius = 0.0F;
            try {
               renderState.shadowPieces.clear();
            } catch (Exception ignored) {
            }

            double dx = cameraX - x;
            double dy = cameraY - y;
            double dz = cameraZ - ghostZ;
            renderState.distanceToCameraSq = dx * dx + dy * dy + dz * dz;

            if (renderState instanceof net.minecraft.client.renderer.entity.state.LivingEntityRenderState livingState) {
               livingState.isInvisible = false;
               livingState.isInvisibleToPlayer = false;
               livingState.bodyRot = Mth.rotLerp(param2, ghost.previousBodyYaw, ghost.bodyYaw);
               livingState.yRot = Mth.wrapDegrees(Mth.rotLerp(param2, ghost.previousHeadYaw, ghost.headYaw) - livingState.bodyRot);
               livingState.xRot = Mth.lerp(param2, ghost.previousXRot, ghost.xRot);
               livingState.walkAnimationPos = ghost.walkAnimation.position(param2);
               livingState.walkAnimationSpeed = ghost.walkAnimation.speed(param2);
               livingState.ageInTicks = (float)ghost.tickCount + param2;
               livingState.hasRedOverlay = ghost.hurtTime > 0;
            }

            if (renderState instanceof net.minecraft.client.renderer.entity.state.HumanoidRenderState humanoidState) {
               humanoidState.isCrouching = ghost.crouching;
               humanoidState.isFallFlying = ghost.fallFlying;
               humanoidState.isVisuallySwimming = ghost.swimming;
               humanoidState.swimAmount = ghost.swimAmount;
               humanoidState.pose = ghost.pose;
               humanoidState.attackArm = ghost.attackArm;
            }

            if (renderState instanceof net.minecraft.client.renderer.entity.state.ArmedEntityRenderState armedState) {
               float attackProgress = ghost.attackProgress - ghost.previousAttackProgress;
               if (attackProgress < 0.0F) {
                  attackProgress += 1.0F;
               }

               armedState.attackTime = ghost.previousAttackProgress + attackProgress * param2;
            }

            currentGhostStates.add(renderState);
            param1.entityRenderStates.add(renderState);
         } catch (Exception ignored) {
         }
      }

      this.ghostRenderStates = currentGhostStates;
   }

   private boolean blockDiffEnabled() {
      return this.getSetting("Block Diff", true);
   }

   private String blockDiffColor() {
      return this.getSetting("Block Diff Color", "#FF4D4D");
   }

   private void renderOvertickWorldEffects(PoseStack poseStack, float partialTick) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft == null || minecraft.level == null) {
         return;
      }

      if (this.blockDiffEnabled()) {
         List<Long> positions;
         synchronized (this.ghostStateLock) {
            positions = new ArrayList<>(this.observedBlockStates.keySet());
         }

         List<net.minecraft.world.phys.AABB> changedBlocks = new ArrayList<>();
         for (Long packedPosition : positions) {
            Object recordedState;
            synchronized (this.ghostStateLock) {
               recordedState = this.observedBlockStates.get(packedPosition);
            }

            if (recordedState instanceof net.minecraft.world.level.block.state.BlockState blockState) {
               net.minecraft.core.BlockPos blockPos = net.minecraft.core.BlockPos.of(packedPosition.longValue());
               if (minecraft.level.getBlockState(blockPos) != blockState) {
                  changedBlocks.add(new net.minecraft.world.phys.AABB(
                     blockPos.getX(), blockPos.getY(), blockPos.getZ(),
                     blockPos.getX() + 1, blockPos.getY() + 1, blockPos.getZ() + 1
                  ));
               }
            }
         }

         if (!changedBlocks.isEmpty()) {
            int color = resolveRgbColor(this.blockDiffColor());
            need.clarity.util.ClarityRenderUtils.drawBoxes(poseStack, changedBlocks, 0x6E000000 | color, 0xFF000000 | color);
         }
      }

      if (!this.ghostEntitiesEnabled() || !this.ghostEspEnabled() || !this.ghostRenderingActive) {
         return;
      }

      List<Entry<Integer, GhostRenderSnapshot>> ghosts;
      synchronized (this.ghostStateLock) {
         if (this.ghostSnapshots.isEmpty()) {
            return;
         }

         ghosts = new ArrayList<>(this.ghostSnapshots.entrySet());
      }

      try {
         int color = resolveRgbColor(this.ghostColor());
         int alpha = Math.max(0, Math.min(255, this.ghostAlpha()));
         int fillColor = color | (Math.min(120, alpha) << 24);
         int outlineColor = color | (Math.min(255, alpha + 140) << 24);
         List<net.minecraft.world.phys.AABB> ghostBoxes = new ArrayList<>(ghosts.size());

         for (Entry<Integer, GhostRenderSnapshot> entry : ghosts) {
            Entity entity = minecraft.level.getEntity(entry.getKey().intValue());
            if (entity == null) {
               continue;
            }

            GhostRenderSnapshot ghost = entry.getValue();
            double x = Mth.lerp((double)partialTick, ghost.previousX, ghost.posX);
            double y = Mth.lerp((double)partialTick, ghost.previousY, ghost.posY);
            double ghostZ = Mth.lerp((double)partialTick, ghost.previousZ, ghost.posZ);
            ghostBoxes.add(entity.getBoundingBox().move(x - entity.getX(), y - entity.getY(), ghostZ - entity.getZ()));

            double halfHeight = (double)entity.getBbHeight() * 0.5;
            Vec3 entityCenter = new Vec3(entity.getX(), entity.getY() + halfHeight, entity.getZ());
            Vec3 ghostCenter = new Vec3(x, y + halfHeight, ghostZ);
            need.clarity.util.ClarityRenderUtils.drawWorldLine(poseStack, entityCenter, ghostCenter, outlineColor, 2.0F);
         }

         if (!ghostBoxes.isEmpty()) {
            need.clarity.util.ClarityRenderUtils.drawBoxes(poseStack, ghostBoxes, fillColor, outlineColor);
         }
      } catch (Exception ignored) {
         // The original renderer suppresses exceptions raised while building or drawing the ghost overlay.
      }
   }

   private static int resolveRgbColor(String colorValue) {
      return ThemeColors.resolveRgb(colorValue, 6599935, false);
   }

   static {
      HashMap var0 = new HashMap();
      PACKET_CLASSIFICATIONS = var0;
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundSystemChatPacket"), 1, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundPlayerChatPacket"), 2, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.common.ClientboundDisconnectPacket"), 3, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.common.ClientboundKeepAlivePacket"), 5, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundRespawnPacket"), 6, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket"), 7, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundAnimatePacket"), 8, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundSoundPacket"), 4, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundSoundEntityPacket"), 4, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundStopSoundPacket"), 4, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket"), 4, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundLevelEventPacket"), 4, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundBossEventPacket"), 4, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundTabListPacket"), 4, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket"), 4, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket"), 4, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket"), 4, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundClearTitlesPacket"), 4, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.common.ClientboundPingPacket"), 0, 1);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundMoveEntityPacket$Pos"), 0, 2);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundMoveEntityPacket$PosRot"), 0, 2);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundMoveEntityPacket$Rot"), 0, 2);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket"), 0, 2);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket"), 0, 2);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundRotateHeadPacket"), 0, 2);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundAddEntityPacket"), 0, 4);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket"), 0, 4);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundSetPassengersPacket"), 0, 4);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundSetEntityLinkPacket"), 0, 4);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket"), 0, 8);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket"), 0, 8);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket"), 0, 8);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundRemoveMobEffectPacket"), 0, 8);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket"), 0, 8);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket"), 0, 16);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundExplodePacket"), 0, 16);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket"), 0, 32);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket"), 0, 32);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket"), 0, 32);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundBlockEventPacket"), 0, 32);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundBlockChangedAckPacket"), 0, 32);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundGameEventPacket"), 0, 64);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundPlayerAbilitiesPacket"), 0, 64);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundSetCameraPacket"), 0, 8192);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket"), 0, 128);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket"), 0, 128);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket"), 0, 4096);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundCooldownPacket"), 0, 2048);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundEntityEventPacket"), 0, 256);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket"), 0, 256);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundSetHealthPacket"), 0, 512);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundSetExperiencePacket"), 0, 1024);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundPlayerCombatKillPacket"), 0, 16384);
   }

   private static int xorControlState(int var0, int var1) {
      return var1 ^ var0;
   }
}
