package need.clarity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public class EventStartAttack {
   private final Player player;
   private final Entity target;

   public EventStartAttack(Player var1, Entity var2) {
      this.player = var1;
      this.target = var2;
   }

   public Player getPlayer() {
      return this.player;
   }

   public Entity getTarget() {
      return this.target;
   }
}
