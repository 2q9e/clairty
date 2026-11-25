package need.clarity.modules.combat;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.utility.Targets;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public class Piercing extends ModuleBase {
   private static final double DEFAULT_ENTITY_INTERACTION_REACH = 3.0;
   private static Piercing instance;

   public Piercing() {
      super("Piercing", "Combat");
      instance = this;
      Hooks.bool0("Piercing.enabled", () -> instance != null && instance.isEnabled());
      Hooks.act1("Piercing.handleInput", minecraft -> {
         if (instance != null) {
            instance.handleInput((Minecraft)minecraft);
         }
      });
   }

   public static Piercing getInstance() {
      return instance;
   }

   public void handleInput(Minecraft minecraft) {
      if (minecraft.player == null || minecraft.level == null || minecraft.hitResult == null) {
         return;
      }

      PiercingRay ray = createViewRay(minecraft);
      if (minecraft.options.keyAttack.isDown()) {
         PiercingTargetHit targetHit = findHitTarget(minecraft, ray);
         if (targetHit != null) {
            setTargetHitResult(minecraft, targetHit);
         }
         return;
      }

      if (this.getSetting("Interact", false)
         && minecraft.options.keyUse.isDown()
         && findBlockPlacementHand(minecraft) != null) {
         BlockHitResult blockHit = raycastForBlockInteraction(minecraft);
         if (blockHit.getType() == Type.BLOCK) {
            minecraft.hitResult = blockHit;
            return;
         }
      }

      restoreBlockHitIfTargetIsInvalid(minecraft, ray);
   }

   public LivingEntity getTarget(Minecraft minecraft) {
      if (minecraft.player == null || minecraft.level == null) {
         return null;
      }

      PiercingTargetHit hit = findHitTarget(minecraft, createViewRay(minecraft));
      return hit == null ? null : hit.target();
   }

   private PiercingRay createViewRay(Minecraft minecraft) {
      LocalPlayer player = minecraft.player;
      float partialTick = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false);
      Vec3 start = player.getEyePosition(partialTick);
      Vec3 direction = player.getViewVector(partialTick);
      Vec3 end = start.add(direction.scale(getMaxRayDistance(minecraft)));
      return new PiercingRay(player, start, end);
   }

   private double getMaxRayDistance(Minecraft minecraft) {
      LocalPlayer player = minecraft.player;
      return Math.max(getEntityInteractionRange(player), player.blockInteractionRange());
   }

   private static double getEntityInteractionRange(Player player) {
      try {
         Holder<Attribute> interactionRange = Attributes.ENTITY_INTERACTION_RANGE;
         AttributeMap attributes = player.getAttributes();
         AttributeInstance instance = attributes.getInstance(interactionRange);
         if (instance != null) {
            return instance.getValue();
         }
      } catch (Throwable ignored) {
      }

      return DEFAULT_ENTITY_INTERACTION_REACH;
   }

   private double getRayRangeSquared(Minecraft minecraft, PiercingRay ray) {
      double entityReach = getEntityInteractionRange(minecraft.player);
      double entityReachSquared = entityReach * entityReach;
      if (this.getSetting("Blocks", true)) {
         return entityReachSquared;
      }

      BlockHitResult blockHit = raycastBlocks(minecraft, ray);
      return blockHit.getType() == Type.MISS
         ? entityReachSquared
         : Math.min(ray.start().distanceToSqr(blockHit.getLocation()), entityReachSquared);
   }

   private PiercingTargetHit findHitTarget(Minecraft minecraft, PiercingRay ray) {
      double maxDistanceSquared = getRayRangeSquared(minecraft, ray);
      List<PiercingTargetHit> candidates = findHitCandidates(minecraft, ray, maxDistanceSquared);
      return candidates.isEmpty() ? null : selectHitTarget(candidates);
   }

   private List<PiercingTargetHit> findHitCandidates(Minecraft minecraft, PiercingRay ray, double maxDistanceSquared) {
      List<PiercingTargetHit> candidates = new ArrayList<>();
      int targetCategoryMask = getTargetCategoryMask();
      AABB searchBounds = minecraft.player.getBoundingBox()
         .expandTowards(ray.end().subtract(ray.start()))
         .inflate(1.0, 1.0, 1.0);
      ClientLevel level = minecraft.level;
      LocalPlayer player = minecraft.player;
      Predicate<Entity> canBePicked = EntitySelector.CAN_BE_PICKED;

      for (Entity entity : level.getEntities(player, searchBounds, canBePicked)) {
         if (entity instanceof LivingEntity livingEntity
            && Targets.matchesEntityCategory(livingEntity, targetCategoryMask)
            && Targets.canTarget(livingEntity, player)) {
            Optional<Vec3> hitLocation = entity.getBoundingBox()
               .inflate(entity.getPickRadius())
               .clip(ray.start(), ray.end());
            if (hitLocation.isPresent()) {
               Vec3 location = hitLocation.get();
               if (ray.start().distanceToSqr(location) <= maxDistanceSquared) {
                  candidates.add(new PiercingTargetHit(livingEntity, location));
               }
            }
         }
      }

      return candidates;
   }

   private PiercingTargetHit selectHitTarget(List<PiercingTargetHit> candidates) {
      if (candidates.size() == 1) {
         return candidates.get(0);
      }

      String sortMode = this.getSetting("Sort Targets By", "Hurt Time");
      if (sortMode.equals("Health")) {
         candidates.sort(Comparator.comparingDouble(hit -> hit.target().getHealth()));
      } else {
         candidates.sort(Comparator.comparingInt(hit -> hit.target().hurtTime));
      }

      return candidates.get(0);
   }

   private int getTargetCategoryMask() {
      int categoryMask = 0;
      if (this.getSetting("Players", true)) {
         categoryMask |= Targets.TARGET_PLAYERS;
      }

      if (this.getSetting("Hostile Mobs", false)) {
         categoryMask |= Targets.TARGET_MONSTERS;
      }

      if (this.getSetting("Passive Mobs", false)) {
         categoryMask |= Targets.TARGET_PASSIVE;
      }

      return categoryMask == 0 ? Targets.TARGET_PLAYERS : categoryMask;
   }

   private BlockHitResult raycastBlocks(Minecraft minecraft, PiercingRay ray) {
      ClipContext context = new ClipContext(ray.start(), ray.end(), Block.OUTLINE, Fluid.NONE, minecraft.player);
      return minecraft.level.clip(context);
   }

   private BlockHitResult raycastForBlockInteraction(Minecraft minecraft) {
      LocalPlayer player = minecraft.player;
      Vec3 start = player.getEyePosition();
      double yaw = Math.toRadians(player.getYRot() * -1.0);
      double pitch = Math.toRadians(player.getXRot() * -1.0);
      double directionX = Math.sin(yaw) * Math.cos(pitch);
      double directionY = Math.sin(pitch);
      double directionZ = Math.cos(yaw) * Math.cos(pitch);
      Vec3 end = start.add(new Vec3(directionX, directionY, directionZ).scale(player.blockInteractionRange()));
      return raycastBlocks(minecraft, new PiercingRay(player, start, end));
   }

   private void setTargetHitResult(Minecraft minecraft, PiercingTargetHit targetHit) {
      LivingEntity target = targetHit.target();
      Vec3 location = targetHit.location();
      minecraft.hitResult = new EntityHitResult(target, location);
      minecraft.crosshairPickEntity = target;
   }

   private void restoreBlockHitIfTargetIsInvalid(Minecraft minecraft, PiercingRay ray) {
      if (minecraft.hitResult instanceof EntityHitResult entityHit) {
         Entity target = entityHit.getEntity();
         if (!(target instanceof LivingEntity livingTarget) || !Targets.canTarget(livingTarget, minecraft.player)) {
            BlockHitResult blockHit = raycastBlocks(minecraft, ray);
            double blockReach = minecraft.player.blockInteractionRange();
            double blockReachSquared = blockReach * blockReach;
            if (blockHit.getType() != Type.MISS
               && blockHit.getLocation().distanceToSqr(ray.start()) <= blockReachSquared) {
               minecraft.hitResult = blockHit;
            }

            minecraft.crosshairPickEntity = null;
         }
      }
   }

   private InteractionHand findBlockPlacementHand(Minecraft minecraft) {
      if (minecraft.player.getMainHandItem().getItem() instanceof BlockItem) {
         return InteractionHand.MAIN_HAND;
      }
      return minecraft.player.getOffhandItem().getItem() instanceof BlockItem ? InteractionHand.OFF_HAND : null;
   }
}
