package need.clarity.clickgui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class ClickGuiScreen extends Screen {
   private final ClickGui gui;
   private final long openedAt = System.nanoTime();
   private boolean shiftArmed = false;

   public ClickGuiScreen() {
      super(Component.literal("Clarity"));
      GuiData var1 = GuiData.get();
      this.gui = new ClickGui(var1, new ConfigStore(var1));
      ClickGuiRenderer.resetScene();
   }

   public ClickGui gui() {
      return this.gui;
   }

   private float dx(double var1) {
      Minecraft var3 = Minecraft.getInstance();
      return (float)(var1 * var3.getWindow().getGuiScale() / ClickGuiRenderer.designScale(this.gui));
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      ClickGuiRenderer.render(var1, this.gui);
      if (ClickGuiRenderer.hasFailed()) {
         Minecraft var6 = Minecraft.getInstance();
         var6.execute(
            () -> {
               if (var6.screen == this) {
                  var6.setScreen(null);
               }

               try {
                  new ConfigStore(GuiData.get()).switchToWebGui();
               } catch (Throwable var2x) {
               }

               if (var6.player != null) {
                  var6.player
                     .displayClientMessage(Component.literal("§c[Clarity] The ClickGUI failed to draw, so GUI was switched to Web and opened in your browser."), false);
               }
            }
         );
      } else {
         if (this.gui.isClosed()) {
            Minecraft var5 = Minecraft.getInstance();
            var5.execute(() -> {
               if (var5.screen == this) {
                  var5.setScreen(null);
               }
            });
         }
      }
   }

   public void renderBackground(GuiGraphics var1, int var2, int var3, float var4) {
   }

   public void mouseMoved(double var1, double var3) {
      this.gui.mouseMove(this.dx(var1), this.dx(var3));
   }

   public boolean mouseClicked(MouseButtonEvent var1, boolean var2) {
      this.gui.mouseDown(this.dx(var1.x()), this.dx(var1.y()), var1.button());
      return true;
   }

   public boolean mouseReleased(MouseButtonEvent var1) {
      this.gui.mouseUp(this.dx(var1.x()), this.dx(var1.y()), var1.button());
      return true;
   }

   public boolean mouseDragged(MouseButtonEvent var1, double var2, double var4) {
      this.gui.mouseMove(this.dx(var1.x()), this.dx(var1.y()));
      return true;
   }

   public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
      this.gui.scroll(this.dx(var1), this.dx(var3), (float)var7);
      return true;
   }

   public boolean keyPressed(KeyEvent var1) {
      if (var1.key() != 344 || this.shiftArmed && System.nanoTime() - this.openedAt >= 250000000L) {
         this.gui.key(var1.key(), var1.modifiers());
         return true;
      } else {
         return true;
      }
   }

   public boolean keyReleased(KeyEvent var1) {
      if (var1.key() == 344) {
         this.shiftArmed = true;
      }

      return true;
   }

   public boolean charTyped(CharacterEvent var1) {
      this.gui.chars(var1.codepointAsString());
      return true;
   }

   public boolean shouldCloseOnEsc() {
      return false;
   }

   public boolean isPauseScreen() {
      return false;
   }

   public void onClose() {
      this.gui.close();
   }
}
