package need.clarity.modules.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.modules.ModuleBase;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ClarityRenderUtils$ESPEntry;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class Trajectories extends ModuleBase {
   public static Trajectories instance;
   private static final int MAX_SIMULATION_TICKS = 300;
   private static final double BOX_HALF_SIZE = 0.08;
   private final WorldRenderEvent$Listener renderListener = this::renderTrajectories;
   private boolean renderListenerRegistered;

   public Trajectories() {
      super("Trajectories", "Visual");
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
      this.unregisterWorldRenderListener();
   }

   private void registerWorldRenderListener() {
      if (!this.renderListenerRegistered) {
         this.renderListenerRegistered = true;
         WorldRenderEvent.register(this.renderListener);
      }
   }

   private void unregisterWorldRenderListener() {
      if (this.renderListenerRegistered) {
         this.renderListenerRegistered = false;
         WorldRenderEvent.unregister(this.renderListener);
      }
   }

   private void renderTrajectories(PoseStack poseStack, float partialTick) {
      if (!this.isEnabled()) {
         return;
      }

      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft == null || minecraft.level == null || minecraft.player == null) {
         return;
      }

      LocalPlayer player = minecraft.player;
      ProjectileFlightParameters parameters = this.getFlightParameters(player, partialTick);
      if (parameters == null) {
         return;
      }

      List<Vec3> trajectoryPoints = this.simulateTrajectory(minecraft, parameters);
      if (trajectoryPoints.size() < 2) {
         return;
      }

      String renderMode = renderMode();
      boolean renderBoxes = "Boxes".equals(renderMode) || "Both".equals(renderMode);
      boolean renderLine = "Line".equals(renderMode) || "Both".equals(renderMode);
      float boxOpacity = boxOpacity();
      float lineOpacity = lineOpacity();

      if (renderBoxes) {
         int boxColor = withOpacity(boxColorArgb(), boxOpacity);
         List<ClarityRenderUtils$ESPEntry> boxEntries = new ArrayList<>();
         for (Vec3 point : trajectoryPoints) {
            AABB bounds = new AABB(
               point.x - BOX_HALF_SIZE,
               point.y - BOX_HALF_SIZE,
               point.z - BOX_HALF_SIZE,
               point.x + BOX_HALF_SIZE,
               point.y + BOX_HALF_SIZE,
               point.z + BOX_HALF_SIZE
            );
            boxEntries.add(new ClarityRenderUtils$ESPEntry(bounds, boxColor));
         }

         ClarityRenderUtils.drawEspBoxes(poseStack, boxEntries, false, boxColor, true, true, false, 1.0F);
      }

      if (renderLine) {
         int lineColor = withOpacity(lineColorArgb(), lineOpacity);
         TrajectoryLineRenderer.render(poseStack, trajectoryPoints, lineColor, lineWidth());
      }
   }

   private List<Vec3> simulateTrajectory(Minecraft minecraft, ProjectileFlightParameters parameters) {
      List<Vec3> points = new ArrayList<>();
      Vec3 position = parameters.startPosition;
      Vec3 velocity = parameters.initialDirection.scale(parameters.initialSpeed);
      points.add(position);

      for (int tick = 0; tick < MAX_SIMULATION_TICKS; tick++) {
         position = position.add(velocity);
         velocity = velocity.scale(parameters.dragPerTick).add(0.0, -parameters.gravityPerTick, 0.0);
         BlockPos blockPosition = BlockPos.containing(position);
         if (!minecraft.level.getBlockState(blockPosition).isAir()) {
            points.add(position);
            break;
         }

         if (tick % 2 == 0) {
            points.add(position);
         }
      }

      return points;
   }

   private ProjectileFlightParameters getFlightParameters(Player player, float partialTick) {
      ItemStack mainHandStack = player.getMainHandItem();
      ItemStack offHandStack = player.getOffhandItem();
      ItemStack projectileStack = null;
      InteractionHand usingHand = InteractionHand.MAIN_HAND;

      if (isChargedProjectile(player, mainHandStack)) {
         projectileStack = mainHandStack;
      } else if (isChargedProjectile(player, offHandStack)) {
         projectileStack = offHandStack;
         usingHand = InteractionHand.OFF_HAND;
      } else if (isThrowableProjectile(mainHandStack)) {
         projectileStack = mainHandStack;
      } else if (isThrowableProjectile(offHandStack)) {
         projectileStack = offHandStack;
         usingHand = InteractionHand.OFF_HAND;
      }

      if (projectileStack == null) {
         return null;
      }

      Vec3 direction = player.getViewVector(partialTick).normalize();
      double eyeHeight = player.getEyeHeight();
      double startX = player.xOld + (player.getX() - player.xOld) * partialTick;
      double startY = player.yOld + (player.getY() - player.yOld) * partialTick + eyeHeight - 0.1;
      double startZ = player.zOld + (player.getZ() - player.zOld) * partialTick;
      Vec3 startPosition = new Vec3(startX, startY, startZ);

      if (projectileStack.is(Items.BOW)) {
         double speed = Math.min(bowDrawStrength(player, usingHand), 1.0) * 3.0;
         return new ProjectileFlightParameters(startPosition, direction, speed, 0.05, 0.99);
      }
      if (projectileStack.is(Items.CROSSBOW)) {
         return new ProjectileFlightParameters(startPosition, direction, 3.15, 0.05, 0.99);
      }
      if (projectileStack.is(Items.TRIDENT)) {
         return new ProjectileFlightParameters(startPosition, direction, 2.5, 0.05, 0.99);
      }
      return new ProjectileFlightParameters(startPosition, direction, 1.5, 0.03, 0.99);
   }

   private static boolean isChargedProjectile(Player player, ItemStack stack) {
      if (stack.isEmpty()) {
         return false;
      }
      return stack.is(Items.BOW) ? player.isUsingItem() : stack.is(Items.CROSSBOW) || stack.is(Items.TRIDENT);
   }

   private static boolean isThrowableProjectile(ItemStack stack) {
      return !stack.isEmpty()
         && (stack.is(Items.SNOWBALL)
            || stack.is(Items.EGG)
            || stack.is(Items.ENDER_PEARL)
            || stack.is(Items.SPLASH_POTION)
            || stack.is(Items.LINGERING_POTION)
            || stack.is(Items.EXPERIENCE_BOTTLE)
            || stack.is(Items.WIND_CHARGE));
   }

   private static float bowDrawStrength(Player player, InteractionHand hand) {
      if (player.isUsingItem() && player.getUsedItemHand() == hand) {
         float drawDurationSeconds = player.getTicksUsingItem() / 20.0F;
         return Math.min((drawDurationSeconds * drawDurationSeconds + drawDurationSeconds * 2.0F) / 3.0F, 1.0F);
      }
      return 0.15F;
   }

   public static String renderMode() {
      return instance.getSetting("Render", "Both");
   }

   public static int boxColorArgb() {
      return ThemeColors.resolveArgb(instance.getSetting("Box Color", ""), -16733441, true);
   }

   public static float boxOpacity() {
      return instance.getSetting("Box Opacity", 1.0F);
   }

   public static int lineColorArgb() {
      return ThemeColors.resolveArgb(instance.getSetting("Line Color", ""), -16733441, false);
   }

   public static float lineOpacity() {
      return instance.getSetting("Line Opacity", 1.0F);
   }

   public static float lineWidth() {
      return instance.getSetting("Line Width", 2.0F);
   }

   private static int withOpacity(int rgb, float opacity) {
      return Math.round(clampUnitInterval(opacity) * 255.0F) << 24 | rgb & 0xFFFFFF;
   }

   private static float clampUnitInterval(float value) {
      return Math.max(0.0F, Math.min(1.0F, value));
   }
}
