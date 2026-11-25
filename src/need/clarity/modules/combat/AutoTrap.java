package need.clarity.modules.combat;

import com.mojang.blaze3d.vertex.PoseStack;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import need.clarity.WorldRenderEvent;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.utility.Targets;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.InventoryHelper;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public class AutoTrap extends ModuleBase {
   private static AutoTrap instance;
   private static final long RENDER_FADE_DURATION_MS = 750L;
   private static final int MAX_RENDER_ALPHA = 90;
   private BlockPos currentTargetBlockPos = null;
   private int lastPlacementGameTick = -1;
   private static final int RIGHT_CLICK_DELAY_TICKS = 4;
   private boolean waitingForSwapDelay = false;
   private int nextActionGameTick = 0;
   private int previousHotbarSlot = -1;
   private boolean waitingForSwapBack = false;
   private final List<AutoTrapPlacedBlock> placedBlocks;
   private static final Field RIGHT_CLICK_DELAY_FIELD;
   private int autoSelectedSlot;

   public AutoTrap() {
      super("Auto Trap", "Combat");
      this.placedBlocks = new CopyOnWriteArrayList<>();
      this.autoSelectedSlot = -1;
      instance = this;
      WorldRenderEvent.register(this::renderPlacedBlocks);
   }

   public static AutoTrap getInstance() {
      return instance;
   }

   @Override
   public void onDisable() {
      Minecraft minecraft = Minecraft.getInstance();
      this.restoreHotbarSlot(minecraft);
      AimAssist.clearSilentRotation();
      this.resetState();
   }

   private void resetState() {
      this.currentTargetBlockPos = null;
      this.lastPlacementGameTick = -1;
      this.nextActionGameTick = 0;
      this.waitingForSwapDelay = false;
      this.waitingForSwapBack = false;
      this.autoSelectedSlot = -1;
      this.placedBlocks.clear();
   }

   @Override
   public void onTick() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null && minecraft.level != null && minecraft.screen == null) {
         int currentGameTick = (int)minecraft.level.getGameTime();
         if (this.waitingForSwapBack) {
            if (this.hasUserChangedHotbarSlot(minecraft)) {
               this.previousHotbarSlot = -1;
               this.waitingForSwapBack = false;
               AimAssist.clearSilentRotation();
            } else {
               if (currentGameTick >= this.nextActionGameTick) {
                  this.restoreHotbarSlot(minecraft);
                  AimAssist.clearSilentRotation();
                  this.waitingForSwapBack = false;
               }
            }
         } else if (currentGameTick >= this.nextActionGameTick) {
            Player target = findNearestTarget(minecraft);
            if (target == null) {
               this.cancelTargeting(minecraft);
            } else {
               boolean useBlockWhitelist = this.getSetting("Block Whitelist", false);
               Set<String> blockWhitelist;
               if (useBlockWhitelist) {
                  blockWhitelist = this.getBlockWhitelist();
               } else {
                  blockWhitelist = Collections.emptySet();
               }

               boolean pierceBlocks = this.getSetting("Piercing", false);
               List<AutoTrapPlacementCandidate> candidates = this.findPlacementCandidates(
                  minecraft, target, useBlockWhitelist, blockWhitelist, pierceBlocks
               );
               if (candidates.isEmpty()) {
                  if (isTrapComplete(minecraft, target)) {
                     if (this.previousHotbarSlot != -1 && !this.waitingForSwapBack) {
                        this.scheduleHotbarRestore(minecraft, currentGameTick);
                     }

                     this.currentTargetBlockPos = null;
                     this.lastPlacementGameTick = -1;
                  }
               } else {
                  String mode = this.getSetting("Mode", "Instant");
                  if (mode.equals("Legit")) {
                     this.placeNextCandidateLegit(minecraft, candidates, currentGameTick);
                  } else {
                     this.placeAllCandidatesInstantly(minecraft, candidates, currentGameTick);
                  }
               }
            }
         }
      }
   }

   private void placeAllCandidatesInstantly(Minecraft minecraft, List<AutoTrapPlacementCandidate> candidates, int currentTick) {
      for (AutoTrapPlacementCandidate candidate : candidates) {
         this.selectHotbarSlot(minecraft, candidate.slot());
         this.placeCandidate(minecraft, candidate);
      }

      this.scheduleHotbarRestore(minecraft, currentTick);
      this.currentTargetBlockPos = null;
      this.waitingForSwapDelay = false;
   }

   private void placeNextCandidateLegit(Minecraft minecraft, List<AutoTrapPlacementCandidate> candidates, int currentTick) {
      if (this.previousHotbarSlot != -1 && this.hasUserChangedHotbarSlot(minecraft)) {
         this.previousHotbarSlot = -1;
         this.waitingForSwapDelay = false;
      }

      AutoTrapPlacementCandidate candidate = null;
      if (this.currentTargetBlockPos != null) {
         for (AutoTrapPlacementCandidate possibleCandidate : candidates) {
            if (possibleCandidate.pos().equals(this.currentTargetBlockPos)) {
               candidate = possibleCandidate;
               break;
            }
         }

         if (candidate != null) {
            if (this.lastPlacementGameTick >= 0 && currentTick - this.lastPlacementGameTick > 4) {
               candidate = null;
               this.currentTargetBlockPos = null;
               this.lastPlacementGameTick = -1;
               this.waitingForSwapDelay = false;
               if (!candidates.isEmpty()) {
                  candidate = candidates.get(0);
               }

               if (candidate == null) {
                  return;
               }
            }
         } else {
            this.waitingForSwapDelay = false;
            this.lastPlacementGameTick = -1;
         }
      }

      if (candidate == null) {
         candidate = candidates.get(0);
         this.waitingForSwapDelay = false;
         this.lastPlacementGameTick = -1;
      }

      this.currentTargetBlockPos = candidate.pos();
      float[] rotation = rotationTo(minecraft.player.getEyePosition(), candidate.hit().getLocation());
      AimAssist.setSilentRotation(rotation[0], rotation[1]);
      this.selectHotbarSlot(minecraft, candidate.slot());
      if (!this.waitingForSwapDelay) {
         int delayTicks = millisecondsToTicksCeiling(randomBetween(this.getSetting("Swap Delay_lo", 0), this.getSetting("Swap Delay_hi", 0)));
         this.waitingForSwapDelay = true;
         if (delayTicks > 0) {
            this.nextActionGameTick = currentTick + delayTicks;
            return;
         }
      }

      this.placeCandidate(minecraft, candidate);
      this.lastPlacementGameTick = currentTick;
      this.nextActionGameTick = currentTick + 1;
      this.waitingForSwapDelay = false;
   }

   private void scheduleHotbarRestore(Minecraft minecraft, int currentTick) {
      if (this.previousHotbarSlot != -1) {
         if (!this.getSetting("Swap Back", true)) {
            this.previousHotbarSlot = -1;
         } else {
            int delayTicks = millisecondsToTicksCeiling(randomBetween(this.getSetting("Swap Back Delay_lo", 50), this.getSetting("Swap Back Delay_hi", 150)));
            this.nextActionGameTick = currentTick + Math.max(1, delayTicks);
            this.waitingForSwapBack = true;
         }
      }
   }

   private static boolean isTrapComplete(Minecraft minecraft, Player target) {
      for (BlockPos position : getTrapPositions(target)) {
         if (minecraft.level.getBlockState(position).canBeReplaced()) {
            return false;
         }
      }

      return true;
   }

   private List<AutoTrapPlacementCandidate> findPlacementCandidates(Minecraft minecraft, Player target, boolean useWhitelist, Set<String> whitelist, boolean pierceBlocks) {
      List<AutoTrapPlacementCandidate> candidates = new ArrayList<>();
      Set<BlockPos> plannedPositions = new HashSet<>();

      for (BlockPos position : getTrapPositions(target)) {
         if (minecraft.level.getBlockState(position).canBeReplaced()) {
            int blockSlot = findPlaceableBlockSlot(minecraft, useWhitelist, whitelist);
            if (blockSlot != -1) {
               BlockHitResult hitResult = createPlacementHit(minecraft, position, plannedPositions, pierceBlocks);
               if (hitResult != null) {
                  candidates.add(new AutoTrapPlacementCandidate(position, hitResult, blockSlot));
                  plannedPositions.add(position);
               }
            }
         }
      }

      return candidates;
   }

   private static List<BlockPos> getTrapPositions(Player target) {
      BlockPos playerPosition = BlockPos.containing(target.getX(), target.getY(), target.getZ());
      return List.of(
         playerPosition.below(),
         playerPosition.north(),
         playerPosition.south(),
         playerPosition.east(),
         playerPosition.west(),
         playerPosition.north().above(),
         playerPosition.south().above(),
         playerPosition.east().above(),
         playerPosition.west().above(),
         playerPosition.above(),
         playerPosition.above(2)
      );
   }

   private static BlockHitResult createPlacementHit(Minecraft minecraft, BlockPos targetPosition, Set<BlockPos> plannedPositions, boolean pierceBlocks) {
      double reach = minecraft.player.blockInteractionRange();
      double reachSquared = reach * reach;
      Vec3 eyePosition = minecraft.player.getEyePosition();
      Vec3 targetCenter = Vec3.atCenterOf(targetPosition);

      for (Direction direction : Direction.values()) {
         BlockPos neighborPosition = targetPosition.relative(direction);
         boolean solidNeighbor = minecraft.level.getBlockState(neighborPosition).isSolid();
         boolean plannedNeighbor = plannedPositions.contains(neighborPosition);
         if (solidNeighbor || plannedNeighbor) {
            Direction hitFace = direction.getOpposite();
            Vec3 faceOffset = new Vec3(hitFace.getStepX(), hitFace.getStepY(), hitFace.getStepZ());
            Vec3 hitLocation = Vec3.atCenterOf(neighborPosition).add(faceOffset.scale(0.5));
            if (eyePosition.distanceToSqr(hitLocation) <= reachSquared) {
               if (pierceBlocks || plannedNeighbor) {
                  return new BlockHitResult(hitLocation, hitFace, neighborPosition, false);
               }

               ClipContext context = new ClipContext(eyePosition, targetCenter, Block.OUTLINE, Fluid.NONE, minecraft.player);
               BlockHitResult rayHit = minecraft.level.clip(context);
               if (rayHit.getType() == Type.BLOCK
                  && rayHit.getBlockPos().equals(neighborPosition)
                  && rayHit.getDirection() == hitFace) {
                  return new BlockHitResult(rayHit.getLocation(), hitFace, neighborPosition, false);
               }
            }
         }
      }

      return null;
   }

   private static int findPlaceableBlockSlot(Minecraft minecraft, boolean useWhitelist, Set<String> whitelist) {
      Inventory inventory = minecraft.player.getInventory();

      for (int slot = 0; slot < 9; slot++) {
         ItemStack stack = inventory.getItem(slot);
         if (!stack.isEmpty() && stack.getItem() instanceof BlockItem) {
            if (!useWhitelist || whitelist.isEmpty()) {
               return slot;
            }

            String blockId = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
            if (whitelist.contains(blockId)) {
               return slot;
            }
         }
      }

      return -1;
   }

   private Set<String> getBlockWhitelist() {
      List<?> configuredBlocks = this.getSetting("Whitelist Blocks", new ArrayList<>());
      Set<String> whitelist = new HashSet<>();

      for (Object configuredBlock : configuredBlocks) {
         if (configuredBlock instanceof String blockId) {
            whitelist.add(blockId);
         } else if (configuredBlock instanceof Map<?, ?> blockData) {
            Object blockId = blockData.get("id");
            if (blockId != null) {
               whitelist.add(blockId.toString());
            }
         }
      }

      return whitelist;
   }

   private void placeCandidate(Minecraft minecraft, AutoTrapPlacementCandidate candidate) {
      if (minecraft.gameMode.useItemOn(minecraft.player, InteractionHand.MAIN_HAND, candidate.hit()).consumesAction()) {
         minecraft.player.swing(InteractionHand.MAIN_HAND);
         this.setRightClickDelay(minecraft, RIGHT_CLICK_DELAY_TICKS);
         if (this.getSetting("Render", false)) {
            this.placedBlocks.add(new AutoTrapPlacedBlock(candidate.pos(), System.currentTimeMillis()));
         }
      }
   }

   private static Player findNearestTarget(Minecraft minecraft) {
      Player nearestPlayer = null;
      double nearestDistanceSquared = Double.MAX_VALUE;

      for (Player player : minecraft.level.players()) {
         if (Targets.canTarget(player, minecraft.player)) {
            double distanceSquared = minecraft.player.distanceToSqr(player);
            if (distanceSquared < nearestDistanceSquared) {
               nearestDistanceSquared = distanceSquared;
               nearestPlayer = player;
            }
         }
      }

      return nearestPlayer;
   }

   private boolean hasUserChangedHotbarSlot(Minecraft minecraft) {
      return this.autoSelectedSlot != -1
         && minecraft.player != null
         && InventoryHelper.getSelected(minecraft.player.getInventory()) != this.autoSelectedSlot;
   }

   private void selectHotbarSlot(Minecraft minecraft, int slot) {
      if (this.getSetting("Swap", true)) {
         int selectedSlot = InventoryHelper.getSelected(minecraft.player.getInventory());
         if (selectedSlot == slot) {
            this.autoSelectedSlot = slot;
         } else {
            if (this.previousHotbarSlot == -1) {
               this.previousHotbarSlot = selectedSlot;
            }

            InventoryHelper.setSelected(minecraft.player.getInventory(), slot);
            this.autoSelectedSlot = slot;
         }
      }
   }

   private void restoreHotbarSlot(Minecraft minecraft) {
      if (this.previousHotbarSlot >= 0 && minecraft.player != null) {
         InventoryHelper.setSelected(minecraft.player.getInventory(), this.previousHotbarSlot);
      }

      this.previousHotbarSlot = -1;
      this.autoSelectedSlot = -1;
   }

   private void cancelTargeting(Minecraft minecraft) {
      AimAssist.clearSilentRotation();
      this.currentTargetBlockPos = null;
      this.waitingForSwapDelay = false;
      this.nextActionGameTick = 0;
   }

   private void renderPlacedBlocks(PoseStack poseStack, float partialTick) {
      if (this.isEnabled() && this.getSetting("Render", false)) {
         long now = System.currentTimeMillis();
         this.placedBlocks.removeIf(block -> now - block.placedAtMs() > RENDER_FADE_DURATION_MS);
         if (!this.placedBlocks.isEmpty()) {
            int color = resolveColorRgb(this.getSetting("Render Color", "#3a7fcc"));

            for (AutoTrapPlacedBlock placedBlock : this.placedBlocks) {
               float opacity = 1.0F - (float)(now - placedBlock.placedAtMs()) / RENDER_FADE_DURATION_MS;
               if (opacity > 0.0F) {
                  int fadedColor = ((int)(opacity * MAX_RENDER_ALPHA) & 0xFF) << 24 | color & 16777215;
                  BlockPos position = placedBlock.pos();
                  AABB bounds = new AABB(
                     position.getX(),
                     position.getY(),
                     position.getZ(),
                     position.getX() + 1,
                     position.getY() + 1,
                     position.getZ() + 1
                  );
                  ClarityRenderUtils.drawBoxes(poseStack, List.of(bounds), fadedColor, 0, true, false);
               }
            }
         }
      }
   }

   private static float[] rotationTo(Vec3 origin, Vec3 target) {
      Vec3 delta = target.subtract(origin);
      double horizontalDistance = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
      float yaw = (float)(Math.atan2(-delta.x, delta.z) * 180.0 / Math.PI);
      float pitch = (float)(Math.atan2(delta.y, horizontalDistance) * -180.0 / Math.PI);
      return new float[] {yaw, pitch};
   }

   private void setRightClickDelay(Minecraft minecraft, int delayTicks) {
      if (RIGHT_CLICK_DELAY_FIELD != null) {
         try {
            RIGHT_CLICK_DELAY_FIELD.setInt(minecraft, delayTicks);
         } catch (IllegalAccessException ignored) {
         }
      }
   }

   private static int randomBetween(int minimum, int maximum) {
      return minimum >= maximum ? minimum : minimum + (int)(Math.random() * (maximum - minimum + 1));
   }

   private static int millisecondsToTicksCeiling(int milliseconds) {
      return Math.max(0, (milliseconds + 49) / 50);
   }

   private static int resolveColorRgb(String color) {
      return ThemeColors.resolveRgb(color, 3833804, false);
   }

   static {
      Field rightClickDelayField = null;

      try {
         rightClickDelayField = Minecraft.class.getDeclaredField("rightClickDelay");
         rightClickDelayField.setAccessible(true);
      } catch (NoSuchFieldException ignored) {
      }

      RIGHT_CLICK_DELAY_FIELD = rightClickDelayField;
   }
}
